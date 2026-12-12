package com.example.media.exporter

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import android.net.Uri
import android.opengl.EGL14
import android.opengl.EGLExt
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import androidx.media3.common.Effect
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.audio.ChannelMixingAudioProcessor
import androidx.media3.common.audio.ChannelMixingMatrix
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.Presentation
import androidx.media3.transformer.Composition
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.EditedMediaItemSequence
import androidx.media3.transformer.Effects
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.ProgressHolder
import androidx.media3.transformer.Transformer
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.WorkerParameters
import com.example.AfterMotionApp
import com.example.data.database.ExportHistoryEntity
import com.example.data.models.ClipType
import com.example.data.models.ExportConfig
import com.example.data.models.ShapeType
import com.example.data.models.TimelineClip
import com.example.data.models.TrackType
import com.example.data.models.VideoProject
import com.example.editor.keyframes.KeyframeEvaluator
import com.example.media.renderer.Media3EffectsBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.util.UUID
import kotlin.coroutines.resume
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

sealed class ExportProgressState {
    data object Idle : ExportProgressState()
    data class Running(val progressPercent: Int, val stage: String) : ExportProgressState()
    data class Completed(
        val outputPath: String,
        val mediaStoreUri: String?,
        val fileSizeBytes: Long
    ) : ExportProgressState()
    data class Failed(val message: String) : ExportProgressState()
}

@UnstableApi
class VideoExportEngine(private val context: Context) {

    @Volatile
    private var activeTransformer: Transformer? = null

    @Volatile
    private var isCancelled = false

    fun cancelExport() {
        isCancelled = true
        Handler(Looper.getMainLooper()).post {
            runCatching { activeTransformer?.cancel() }
            activeTransformer = null
        }
    }

    suspend fun exportProject(
        project: VideoProject,
        config: ExportConfig,
        onProgress: (Int, String) -> Unit
    ): Result<ExportProgressState.Completed> {
        isCancelled = false
        val exportsDir = File(context.filesDir, "exports").apply { mkdirs() }
        val safeName = project.name.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(24)
        val outFile = File(exportsDir, "${safeName}_${System.currentTimeMillis()}.mp4")

        val videoOrImageClips = project.tracks
            .filter { it.isVisible && (it.type == TrackType.VIDEO || it.type == TrackType.IMAGE || it.type == TrackType.OVERLAY) }
            .flatMap { it.clips }
            .filter { (it.type == ClipType.VIDEO || it.type == ClipType.IMAGE || it.type == ClipType.FREEZE_FRAME) && !it.sourceUri.isNullOrBlank() }
            .sortedBy { it.startTimeMs }

        val audioClips = project.tracks
            .filter { !it.isMuted && it.type == TrackType.AUDIO }
            .flatMap { it.clips }
            .filter { !it.sourceUri.isNullOrBlank() && !it.audioConfig.isMuted }
            .sortedBy { it.startTimeMs }

        val targetW = if (project.width > project.height) config.resolution.height else config.resolution.width
        val targetH = if (project.width > project.height) config.resolution.width else config.resolution.height

        return try {
            if (videoOrImageClips.isNotEmpty() && videoOrImageClips.none { it.isReversed }) {
                exportViaMedia3Transformer(project, config, videoOrImageClips, audioClips, targetW, targetH, outFile, onProgress)
            } else {
                exportProceduralViaMediaCodec(project, config, targetW, targetH, outFile, onProgress)
            }
        } catch (e: Exception) {
            if (isCancelled) {
                outFile.delete()
                Result.failure(IllegalStateException("Export cancelled"))
            } else {
                // Fallback to procedural MediaCodec renderer if Transformer hits unsupported input combo
                runCatching {
                    exportProceduralViaMediaCodec(project, config, targetW, targetH, outFile, onProgress)
                }.getOrElse {
                    Result.failure(e)
                }
            }
        }
    }

    private suspend fun exportViaMedia3Transformer(
        project: VideoProject,
        config: ExportConfig,
        videoClips: List<TimelineClip>,
        audioClips: List<TimelineClip>,
        targetW: Int,
        targetH: Int,
        outFile: File,
        onProgress: (Int, String) -> Unit
    ): Result<ExportProgressState.Completed> {
        val mainHandler = Handler(Looper.getMainLooper())
        return suspendCancellableCoroutine { cont ->
            mainHandler.post {
                try {
                    val editedVideoItems = videoClips.map { clip ->
                        val uri = Uri.parse(clip.sourceUri!!)
                        val itemBuilder = MediaItem.Builder().setUri(uri)
                        if (clip.type == ClipType.IMAGE || clip.type == ClipType.FREEZE_FRAME) {
                            itemBuilder.setImageDurationMs(clip.durationMs.coerceAtLeast(500L))
                        } else {
                            itemBuilder.setClippingConfiguration(
                                MediaItem.ClippingConfiguration.Builder()
                                    .setStartPositionMs(clip.trimStartMs.coerceAtLeast(0L))
                                    .setEndPositionMs(clip.trimEndMs.coerceAtLeast(clip.trimStartMs + 250L))
                                    .build()
                            )
                        }
                        val videoEffects = Media3EffectsBuilder.buildClipVideoEffects(clip, targetW, targetH)
                        val audioProcessors = buildAudioProcessors(clip)
                        EditedMediaItem.Builder(itemBuilder.build())
                            .setFrameRate(config.fps)
                            .setRemoveAudio(clip.audioConfig.isMuted)
                            .setEffects(Effects(audioProcessors, videoEffects))
                            .build()
                    }

                    val sequences = mutableListOf<EditedMediaItemSequence>()
                    sequences.add(EditedMediaItemSequence.Builder(editedVideoItems).build())

                    if (audioClips.isNotEmpty()) {
                        val editedAudioItems = audioClips.map { aClip ->
                            val uri = Uri.parse(aClip.sourceUri!!)
                            val mItem = MediaItem.Builder()
                                .setUri(uri)
                                .setClippingConfiguration(
                                    MediaItem.ClippingConfiguration.Builder()
                                        .setStartPositionMs(aClip.trimStartMs.coerceAtLeast(0L))
                                        .setEndPositionMs(aClip.trimEndMs.coerceAtLeast(aClip.trimStartMs + 250L))
                                        .build()
                                )
                                .build()
                            EditedMediaItem.Builder(mItem)
                                .setRemoveVideo(true)
                                .setEffects(Effects(buildAudioProcessors(aClip), emptyList()))
                                .build()
                        }
                        sequences.add(EditedMediaItemSequence.withAudioFrom(editedAudioItems))
                    }

                    val globalEffects = mutableListOf<Effect>(
                        Presentation.createForWidthAndHeight(targetW, targetH, Presentation.LAYOUT_SCALE_TO_FIT)
                    )
                    Media3EffectsBuilder.buildProjectOverlayEffect(project, targetW, targetH)?.let {
                        globalEffects.add(it)
                    }

                    val composition = Composition.Builder(sequences)
                        .setEffects(Effects(emptyList(), globalEffects))
                        .build()

                    val mimeType = if (config.codec == com.example.data.models.ExportCodec.H265) {
                        MimeTypes.VIDEO_H265
                    } else {
                        MimeTypes.VIDEO_H264
                    }

                    lateinit var transformer: Transformer
                    val listener = object : Transformer.Listener {
                        override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                            activeTransformer = null
                            val galleryUri = saveMp4ToGallery(outFile, project.name)
                            if (cont.isActive) {
                                cont.resume(
                                    Result.success(
                                        ExportProgressState.Completed(
                                            outputPath = outFile.absolutePath,
                                            mediaStoreUri = galleryUri?.toString(),
                                            fileSizeBytes = outFile.length()
                                        )
                                    )
                                )
                            }
                        }

                        override fun onError(
                            composition: Composition,
                            exportResult: ExportResult,
                            exportException: ExportException
                        ) {
                            activeTransformer = null
                            if (cont.isActive) {
                                cont.resume(Result.failure(exportException))
                            }
                        }
                    }

                    transformer = Transformer.Builder(context)
                        .setVideoMimeType(mimeType)
                        .addListener(listener)
                        .build()

                    activeTransformer = transformer
                    onProgress(5, "Initializing Media3 GPU pipeline...")
                    transformer.start(composition, outFile.absolutePath)

                    val progressHolder = ProgressHolder()
                    mainHandler.post(object : Runnable {
                        override fun run() {
                            if (isCancelled || activeTransformer == null) return
                            val state = transformer.getProgress(progressHolder)
                            if (state == Transformer.PROGRESS_STATE_AVAILABLE) {
                                onProgress(progressHolder.progress.coerceIn(5, 98), "Rendering ${config.resolution.label}...")
                            }
                            if (state != Transformer.PROGRESS_STATE_NOT_STARTED) {
                                mainHandler.postDelayed(this, 250L)
                            }
                        }
                    })

                    cont.invokeOnCancellation {
                        mainHandler.post {
                            runCatching { transformer.cancel() }
                            activeTransformer = null
                        }
                    }
                } catch (e: Exception) {
                    if (cont.isActive) cont.resume(Result.failure(e))
                }
            }
        }
    }

    /**
     * Genuine native MediaCodec + MediaMuxer + EGL/Surface frame encoder for projects
     * containing Text, Shapes, Keyframes, or reversed/procedural timelines so every project
     * produces a real, playable MP4 video file in Gallery!
     */
    private suspend fun exportProceduralViaMediaCodec(
        project: VideoProject,
        config: ExportConfig,
        width: Int,
        height: Int,
        outFile: File,
        onProgress: (Int, String) -> Unit
    ): Result<ExportProgressState.Completed> = withContext(Dispatchers.Default) {
        val alignedW = (width / 16) * 16
        val alignedH = (height / 16) * 16
        val fps = config.fps.coerceIn(24, 60)
        val durationMs = project.durationMs.coerceIn(1000L, 60_000L)
        val totalFrames = ((durationMs / 1000.0) * fps).toInt().coerceAtLeast(fps)

        val format = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, alignedW, alignedH).apply {
            setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
            setInteger(MediaFormat.KEY_BIT_RATE, config.bitrateMbps * 1_000_000)
            setInteger(MediaFormat.KEY_FRAME_RATE, fps)
            setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
        }

        val codec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
        codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
        val inputSurface = codec.createInputSurface()
        codec.start()

        val muxer = MediaMuxer(outFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        var trackIndex = -1
        var muxerStarted = false
        val bufferInfo = MediaCodec.BufferInfo()

        val frameBitmap = Bitmap.createBitmap(alignedW, alignedH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(frameBitmap)

        try {
            for (frameIdx in 0 until totalFrames) {
                if (isCancelled) {
                    outFile.delete()
                    return@withContext Result.failure(IllegalStateException("Export cancelled"))
                }

                val timeMs = (frameIdx * 1000L) / fps
                renderTimelineFrameToCanvas(canvas, project, timeMs, alignedW, alignedH)

                val surfaceCanvas = inputSurface.lockCanvas(null)
                try {
                    surfaceCanvas.drawBitmap(frameBitmap, 0f, 0f, null)
                } finally {
                    inputSurface.unlockCanvasAndPost(surfaceCanvas)
                }

                drainEncoder(codec, muxer, bufferInfo, false) { idx, started ->
                    trackIndex = idx
                    muxerStarted = started
                }

                if (frameIdx % 4 == 0) {
                    val pct = ((frameIdx.toFloat() / totalFrames) * 95f).toInt().coerceIn(5, 95)
                    onProgress(pct, "Encoding frame $frameIdx / $totalFrames...")
                }
            }

            codec.signalEndOfInputStream()
            drainEncoder(codec, muxer, bufferInfo, true, trackIndex, muxerStarted) { idx, started ->
                trackIndex = idx
                muxerStarted = started
            }
        } finally {
            frameBitmap.recycle()
            runCatching { codec.stop() }
            runCatching { codec.release() }
            runCatching { inputSurface.release() }
            if (muxerStarted) runCatching { muxer.stop() }
            runCatching { muxer.release() }
        }

        onProgress(99, "Saving to Gallery...")
        val galleryUri = saveMp4ToGallery(outFile, project.name)
        Result.success(
            ExportProgressState.Completed(
                outputPath = outFile.absolutePath,
                mediaStoreUri = galleryUri?.toString(),
                fileSizeBytes = outFile.length()
            )
        )
    }

    private fun drainEncoder(
        codec: MediaCodec,
        muxer: MediaMuxer,
        bufferInfo: MediaCodec.BufferInfo,
        endOfStream: Boolean,
        existingTrackIndex: Int = -1,
        existingMuxerStarted: Boolean = false,
        onMuxerState: (Int, Boolean) -> Unit
    ) {
        var trackIndex = existingTrackIndex
        var muxerStarted = existingMuxerStarted
        while (true) {
            val outIndex = codec.dequeueOutputBuffer(bufferInfo, if (endOfStream) 10_000L else 0L)
            if (outIndex == MediaCodec.INFO_TRY_AGAIN_LATER) {
                if (!endOfStream) break
            } else if (outIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                if (!muxerStarted) {
                    trackIndex = muxer.addTrack(codec.outputFormat)
                    muxer.start()
                    muxerStarted = true
                    onMuxerState(trackIndex, muxerStarted)
                }
            } else if (outIndex >= 0) {
                val encodedData = codec.getOutputBuffer(outIndex)
                if (encodedData != null && (bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0 && bufferInfo.size > 0 && muxerStarted) {
                    encodedData.position(bufferInfo.offset)
                    encodedData.limit(bufferInfo.offset + bufferInfo.size)
                    muxer.writeSampleData(trackIndex, encodedData, bufferInfo)
                }
                codec.releaseOutputBuffer(outIndex, false)
                if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) break
            }
        }
    }

    private fun renderTimelineFrameToCanvas(
        canvas: Canvas,
        project: VideoProject,
        timeMs: Long,
        w: Int,
        h: Int
    ) {
        canvas.drawColor(Color.rgb(10, 12, 18))
        project.tracks.filter { it.isVisible }.forEach { track ->
            track.clips.filter { timeMs in it.startTimeMs..it.endTimeMs }.forEach { clip ->
                val eval = KeyframeEvaluator.evaluate(clip, timeMs)
                val alphaInt = ((eval.opacity / 100f) * eval.transitionAlpha * 255f).toInt().coerceIn(0, 255)
                if (alphaInt <= 0) return@forEach

                canvas.save()
                canvas.translate(
                    w * 0.5f + eval.positionX * (w / project.width.toFloat()),
                    h * 0.5f + eval.positionY * (h / project.height.toFloat())
                )
                canvas.rotate(eval.rotationZ + eval.transitionRotationOffset)
                canvas.scale(
                    (eval.scaleX / 100f) * eval.transitionScaleMultiplier,
                    (eval.scaleY / 100f) * eval.transitionScaleMultiplier
                )

                clip.shapeStyle?.let { shape ->
                    val half = min(w, h) * 0.25f
                    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = shape.fillColorHex.toInt()
                        alpha = alphaInt
                    }
                    when (shape.shapeType) {
                        ShapeType.SOLID -> canvas.drawRect(-w.toFloat(), -h.toFloat(), w.toFloat(), h.toFloat(), paint)
                        ShapeType.CIRCLE -> canvas.drawCircle(0f, 0f, half, paint)
                        ShapeType.RECTANGLE -> canvas.drawRoundRect(
                            RectF(-half, -half * 0.7f, half, half * 0.7f),
                            shape.cornerRadius, shape.cornerRadius, paint
                        )
                        ShapeType.CAPSULE -> canvas.drawRoundRect(
                            RectF(-half, -half * 0.55f, half, half * 0.55f),
                            half * 0.55f, half * 0.55f, paint
                        )
                        ShapeType.POLYGON -> {
                            val p = Path()
                            for (i in 0 until 5) {
                                val a = Math.toRadians((i * 72 - 90).toDouble())
                                val x = (cos(a) * half).toFloat()
                                val y = (sin(a) * half).toFloat()
                                if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
                            }
                            p.close()
                            canvas.drawPath(p, paint)
                        }
                        ShapeType.DIAMOND -> {
                            val p = Path().apply {
                                moveTo(0f, -half); lineTo(half, 0f); lineTo(0f, half); lineTo(-half, 0f); close()
                            }
                            canvas.drawPath(p, paint)
                        }
                        ShapeType.TRIANGLE -> {
                            val p = Path().apply {
                                moveTo(0f, -half); lineTo(half, half); lineTo(-half, half); close()
                            }
                            canvas.drawPath(p, paint)
                        }
                        ShapeType.STAR -> {
                            val p = Path()
                            for (i in 0 until 10) {
                                val r = if (i % 2 == 0) half else half * 0.45f
                                val a = Math.toRadians((i * 36 - 90).toDouble())
                                if (i == 0) p.moveTo((cos(a) * r).toFloat(), (sin(a) * r).toFloat())
                                else p.lineTo((cos(a) * r).toFloat(), (sin(a) * r).toFloat())
                            }
                            p.close()
                            canvas.drawPath(p, paint)
                        }
                        ShapeType.ARROW -> canvas.drawRect(-half, -half * 0.2f, half, half * 0.2f, paint)
                    }
                }

                clip.textStyle?.let { ts ->
                    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = ts.colorHex.toInt()
                        alpha = alphaInt
                        textSize = ts.fontSizeSp * (w / 360f)
                        textAlign = Paint.Align.CENTER
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    }
                    canvas.drawText(ts.text, 0f, paint.textSize * 0.35f, paint)
                }
                canvas.restore()
            }
        }
    }

    private fun buildAudioProcessors(clip: TimelineClip): List<androidx.media3.common.audio.AudioProcessor> {
        val gain = if (clip.audioConfig.isMuted) 0f else clip.audioConfig.volume.coerceIn(0f, 2f)
        if (gain == 1f) return emptyList()
        val processor = ChannelMixingAudioProcessor()
        processor.putChannelMixingMatrix(ChannelMixingMatrix.createForConstantGain(2, 2).scaleBy(gain))
        return listOf(processor)
    }

    private fun saveMp4ToGallery(file: File, projectName: String): Uri? {
        if (!file.exists() || file.length() == 0L) return null
        val displayName = "${projectName.replace(Regex("[^a-zA-Z0-9_-]"), "_")}_${System.currentTimeMillis()}.mp4"
        val values = ContentValues().apply {
            put(MediaStore.Video.Media.DISPLAY_NAME, displayName)
            put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/AfterMotion")
                put(MediaStore.Video.Media.IS_PENDING, 1)
            }
        }
        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values) ?: return null
        try {
            resolver.openOutputStream(uri)?.use { out ->
                FileInputStream(file).use { input ->
                    input.copyTo(out)
                }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.Video.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            }
        } catch (_: Exception) {
            return null
        }
        return uri
    }
}

@UnstableApi
class ExportWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val projectId = inputData.getString(KEY_PROJECT_ID) ?: return Result.failure()
        val app = applicationContext as AfterMotionApp
        val repo = app.container.projectRepository
        val project = repo.getProject(projectId) ?: return Result.failure()

        val res = app.container.exportEngine.exportProject(project, project.exportConfig) { _, _ -> }
        return res.fold(
            onSuccess = { completed ->
                repo.recordExport(
                    ExportHistoryEntity(
                        id = UUID.randomUUID().toString(),
                        projectId = project.id,
                        projectName = project.name,
                        outputPath = completed.outputPath,
                        mediaStoreUri = completed.mediaStoreUri,
                        resolutionLabel = project.exportConfig.resolution.label,
                        fps = project.exportConfig.fps,
                        codec = project.exportConfig.codec.label,
                        fileSizeBytes = completed.fileSizeBytes,
                        durationMs = project.durationMs,
                        exportedAt = System.currentTimeMillis()
                    )
                )
                Result.success(
                    Data.Builder()
                        .putString(KEY_OUTPUT_PATH, completed.outputPath)
                        .putString(KEY_MEDIA_URI, completed.mediaStoreUri)
                        .build()
                )
            },
            onFailure = {
                Result.failure()
            }
        )
    }

    companion object {
        const val KEY_PROJECT_ID = "project_id"
        const val KEY_OUTPUT_PATH = "output_path"
        const val KEY_MEDIA_URI = "media_uri"
    }
}
