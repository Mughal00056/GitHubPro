package com.example.media.decoder

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

data class ProbedMediaInfo(
    val displayName: String,
    val width: Int,
    val height: Int,
    val durationMs: Long,
    val hasAudio: Boolean
)

class MediaProbeAndCache(private val context: Context) {

    private val bitmapCache = object : LruCache<String, Bitmap>(24 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int =
            (value.allocationByteCount / 1024).coerceAtLeast(1)
    }

    suspend fun probeMedia(uriString: String, isImage: Boolean): ProbedMediaInfo = withContext(Dispatchers.IO) {
        val uri = Uri.parse(uriString)
        val displayName = resolveDisplayName(uri) ?: if (isImage) "Image" else "Clip"
        if (isImage) {
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
            }
            return@withContext ProbedMediaInfo(
                displayName = displayName,
                width = opts.outWidth.takeIf { it > 0 } ?: 1080,
                height = opts.outHeight.takeIf { it > 0 } ?: 1920,
                durationMs = 5000L,
                hasAudio = false
            )
        }

        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, uri)
            val w = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull() ?: 1080
            val h = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull() ?: 1920
            val dur = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 5000L
            val hasAudioStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_AUDIO)
            val hasAudio = hasAudioStr == null || hasAudioStr.equals("yes", ignoreCase = true)
            ProbedMediaInfo(
                displayName = displayName,
                width = w.coerceAtLeast(16),
                height = h.coerceAtLeast(16),
                durationMs = dur.coerceAtLeast(500L),
                hasAudio = hasAudio
            )
        } catch (_: Exception) {
            ProbedMediaInfo(displayName, 1080, 1920, 5000L, false)
        } finally {
            runCatching { retriever.release() }
        }
    }

    suspend fun getVideoThumbnail(uriString: String, timeUs: Long, maxSize: Int): Bitmap? = withContext(Dispatchers.IO) {
        val stepUs = (timeUs / 250_000L) * 250_000L
        val key = "v_${uriString}_${stepUs}_$maxSize"
        bitmapCache.get(key)?.let { return@withContext it }

        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, Uri.parse(uriString))
            val raw = retriever.getFrameAtTime(timeUs.coerceAtLeast(0L), MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                ?: retriever.frameAtTime
                ?: return@withContext null
            val scaled = scaleBitmap(raw, maxSize)
            if (scaled != raw) raw.recycle()
            bitmapCache.put(key, scaled)
            scaled
        } catch (_: Exception) {
            null
        } finally {
            runCatching { retriever.release() }
        }
    }

    suspend fun getImageThumbnail(uriString: String, maxSize: Int): Bitmap? = withContext(Dispatchers.IO) {
        val key = "i_${uriString}_$maxSize"
        bitmapCache.get(key)?.let { return@withContext it }
        try {
            val uri = Uri.parse(uriString)
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            var sample = 1
            while (bounds.outWidth / sample > maxSize * 2 || bounds.outHeight / sample > maxSize * 2) {
                sample *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
            val decoded = context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, decodeOpts)
            } ?: return@withContext null
            val scaled = scaleBitmap(decoded, maxSize)
            if (scaled != decoded) decoded.recycle()
            bitmapCache.put(key, scaled)
            scaled
        } catch (_: Exception) {
            null
        }
    }

    suspend fun saveProjectThumbnailFromUri(projectId: String, uriString: String, isImage: Boolean): String? =
        withContext(Dispatchers.IO) {
            val bmp = if (isImage) getImageThumbnail(uriString, 480) else getVideoThumbnail(uriString, 0L, 480)
            if (bmp == null) return@withContext null
            val dir = File(context.filesDir, "thumbnails").apply { mkdirs() }
            val out = File(dir, "$projectId.jpg")
            runCatching {
                FileOutputStream(out).use { fos -> bmp.compress(Bitmap.CompressFormat.JPEG, 86, fos) }
                out.absolutePath
            }.getOrNull()
        }

    suspend fun extractWaveform(uriString: String, barCount: Int): List<Float> = withContext(Dispatchers.IO) {
        val extractor = MediaExtractor()
        try {
            extractor.setDataSource(context, Uri.parse(uriString), null)
            var audioTrack = -1
            for (i in 0 until extractor.trackCount) {
                val fmt = extractor.getTrackFormat(i)
                val mime = fmt.getString(MediaFormat.KEY_MIME).orEmpty()
                if (mime.startsWith("audio/")) {
                    audioTrack = i
                    break
                }
            }
            if (audioTrack < 0) return@withContext generateSmoothWaveform(barCount, 140f)
            extractor.selectTrack(audioTrack)
            val sizes = mutableListOf<Int>()
            val buf = java.nio.ByteBuffer.allocate(8192)
            while (sizes.size < 256) {
                val read = extractor.readSampleData(buf, 0)
                if (read <= 0) break
                sizes.add(read)
                extractor.advance()
            }
            if (sizes.isEmpty()) return@withContext generateSmoothWaveform(barCount, 180f)
            val maxS = (sizes.maxOrNull() ?: 1).toFloat()
            List(barCount) { idx ->
                val srcIdx = ((idx / barCount.toFloat()) * sizes.size).toInt().coerceIn(0, sizes.lastIndex)
                (0.2f + 0.8f * (sizes[srcIdx] / maxS)).coerceIn(0.15f, 1f)
            }
        } catch (_: Exception) {
            generateSmoothWaveform(barCount, 160f)
        } finally {
            runCatching { extractor.release() }
        }
    }

    fun generateSmoothWaveform(barCount: Int, baseFreqHz: Float): List<Float> {
        val count = barCount.coerceAtLeast(8)
        return List(count) { i ->
            val phase = i * 0.35f + baseFreqHz * 0.01f
            val env = abs(sin(phase * PI.toFloat() * 0.4f)) * 0.65f + 0.25f
            env.coerceIn(0.15f, 1f)
        }
    }

    fun clearCache() {
        bitmapCache.evictAll()
    }

    private fun scaleBitmap(src: Bitmap, maxSize: Int): Bitmap {
        val w = src.width
        val h = src.height
        if (w <= maxSize && h <= maxSize) return src
        val ratio = maxSize.toFloat() / maxOf(w, h).toFloat()
        val nw = (w * ratio).toInt().coerceAtLeast(1)
        val nh = (h * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(src, nw, nh, true)
    }

    private fun resolveDisplayName(uri: Uri): String? {
        if (uri.scheme == "file") return uri.lastPathSegment
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) c.getString(0) else null
            }
        }.getOrNull() ?: uri.lastPathSegment
    }
}
