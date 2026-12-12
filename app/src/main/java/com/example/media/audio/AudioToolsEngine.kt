package com.example.media.audio

import android.content.Context
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import com.example.data.models.MusicTrackAsset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.sin

class AudioToolsEngine(private val context: Context) {

    private var recorder: MediaRecorder? = null
    private var recordingFile: File? = null

    suspend fun ensureBuiltInAudioFile(asset: MusicTrackAsset): File = withContext(Dispatchers.IO) {
        val dir = File(context.filesDir, "audio_library").apply { mkdirs() }
        val outFile = File(dir, "${asset.id}.wav")
        if (outFile.exists() && outFile.length() > 44L) return@withContext outFile

        val sampleRate = 22050
        val totalSamples = ((asset.durationMs / 1000.0) * sampleRate).toInt().coerceAtLeast(sampleRate)
        val pcmBytes = totalSamples * 2
        FileOutputStream(outFile).use { fos ->
            fos.write(createWavHeader(pcmBytes, sampleRate, 1, 16))
            val chunk = ByteBuffer.allocate(4096).order(ByteOrder.LITTLE_ENDIAN)
            for (i in 0 until totalSamples) {
                val t = i.toDouble() / sampleRate
                val env = when {
                    i < sampleRate / 10 -> i / (sampleRate / 10.0)
                    i > totalSamples - sampleRate / 5 -> (totalSamples - i).coerceAtLeast(0) / (sampleRate / 5.0)
                    else -> 1.0
                }
                val tone = sin(2.0 * PI * asset.baseFreqHz * t) * 0.5 +
                    sin(2.0 * PI * (asset.baseFreqHz * 1.5) * t) * 0.25
                val sample = (tone * env * 12000.0).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                chunk.putShort(sample)
                if (!chunk.hasRemaining()) {
                    fos.write(chunk.array())
                    chunk.clear()
                }
            }
            if (chunk.position() > 0) {
                fos.write(chunk.array(), 0, chunk.position())
            }
        }
        outFile
    }

    fun startVoiceRecording(): File? {
        stopVoiceRecording()
        val dir = File(context.filesDir, "voiceover").apply { mkdirs() }
        val file = File(dir, "voice_${System.currentTimeMillis()}.m4a")
        return try {
            val rec = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            rec.setAudioSource(MediaRecorder.AudioSource.MIC)
            rec.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            rec.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            rec.setAudioSamplingRate(44100)
            rec.setAudioEncodingBitRate(128000)
            rec.setOutputFile(file.absolutePath)
            rec.prepare()
            rec.start()
            recorder = rec
            recordingFile = file
            file
        } catch (_: Exception) {
            runCatching { recorder?.release() }
            recorder = null
            recordingFile = null
            null
        }
    }

    fun stopVoiceRecording(): File? {
        val rec = recorder ?: return null
        val file = recordingFile
        recorder = null
        recordingFile = null
        return try {
            rec.stop()
            rec.release()
            file?.takeIf { it.exists() && it.length() > 0L }
        } catch (_: Exception) {
            runCatching { rec.release() }
            null
        }
    }

    suspend fun extractAudioFromVideo(uriString: String, title: String): File? = withContext(Dispatchers.IO) {
        val extractor = MediaExtractor()
        var muxer: MediaMuxer? = null
        try {
            extractor.setDataSource(context, Uri.parse(uriString), null)
            var audioIndex = -1
            var audioFormat: MediaFormat? = null
            for (i in 0 until extractor.trackCount) {
                val fmt = extractor.getTrackFormat(i)
                val mime = fmt.getString(MediaFormat.KEY_MIME).orEmpty()
                if (mime.startsWith("audio/")) {
                    audioIndex = i
                    audioFormat = fmt
                    break
                }
            }
            if (audioIndex < 0 || audioFormat == null) return@withContext null

            val dir = File(context.filesDir, "extracted_audio").apply { mkdirs() }
            val safe = title.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(20)
            val outFile = File(dir, "${safe}_${System.currentTimeMillis()}.m4a")
            extractor.selectTrack(audioIndex)

            muxer = MediaMuxer(outFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            val muxTrack = muxer.addTrack(audioFormat)
            muxer.start()

            val buf = ByteBuffer.allocate(256 * 1024)
            val info = MediaCodec.BufferInfo()
            while (true) {
                val sampleSize = extractor.readSampleData(buf, 0)
                if (sampleSize < 0) break
                info.offset = 0
                info.size = sampleSize
                info.presentationTimeUs = extractor.sampleTime
                info.flags = if ((extractor.sampleFlags and MediaExtractor.SAMPLE_FLAG_SYNC) != 0) {
                    MediaCodec.BUFFER_FLAG_KEY_FRAME
                } else 0
                muxer.writeSampleData(muxTrack, buf, info)
                extractor.advance()
            }
            muxer.stop()
            outFile.takeIf { it.exists() && it.length() > 0L }
        } catch (_: Exception) {
            null
        } finally {
            runCatching { muxer?.release() }
            runCatching { extractor.release() }
        }
    }

    private fun createWavHeader(
        pcmDataSize: Int,
        sampleRate: Int,
        channels: Int,
        bitsPerSample: Int
    ): ByteArray {
        val totalDataLen = pcmDataSize + 36
        val byteRate = sampleRate * channels * bitsPerSample / 8
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN)
        header.put("RIFF".toByteArray(Charsets.US_ASCII))
        header.putInt(totalDataLen)
        header.put("WAVE".toByteArray(Charsets.US_ASCII))
        header.put("fmt ".toByteArray(Charsets.US_ASCII))
        header.putInt(16)
        header.putShort(1.toShort())
        header.putShort(channels.toShort())
        header.putInt(sampleRate)
        header.putInt(byteRate)
        header.putShort((channels * bitsPerSample / 8).toShort())
        header.putShort(bitsPerSample.toShort())
        header.put("data".toByteArray(Charsets.US_ASCII))
        header.putInt(pcmDataSize)
        return header.array()
    }
}
