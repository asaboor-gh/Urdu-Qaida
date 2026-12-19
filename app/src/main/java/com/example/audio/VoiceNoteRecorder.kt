package com.example.audio

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import java.io.File

/**
 * Minimal, privacy-safe voice recorder for sending short child Urdu speech clips directly to Gemini.
 * - Records AAC-LC mono 16 kHz / 32 kbps into app cache (`gup_shup_voice.m4a`).
 * - Immediately deletes the temp file after reading its bytes or cancelling.
 */
class VoiceNoteRecorder(context: Context) {
    private val appContext = context.applicationContext
    private var recorder: MediaRecorder? = null
    private var outputFile: File? = null
    private var startedAtMs: Long = 0L

    val isRecording: Boolean
        get() = recorder != null

    fun start(): Boolean {
        if (recorder != null) return true
        return runCatching {
            val file = File(appContext.cacheDir, "gup_shup_voice_${System.currentTimeMillis()}.m4a")
            val mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(appContext)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            mediaRecorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioChannels(1)
                setAudioSamplingRate(16_000)
                setAudioEncodingBitRate(32_000)
                setMaxDuration(MAX_DURATION_MS)
                setOutputFile(file.absolutePath)
                prepare()
                start()
            }
            recorder = mediaRecorder
            outputFile = file
            startedAtMs = System.currentTimeMillis()
            true
        }.getOrElse {
            cancel()
            false
        }
    }

    /**
     * Stops recording, reads the encoded bytes, deletes the temp cache file immediately,
     * and returns null if the clip was too short or failed.
     */
    fun stopAndReadBytes(): ByteArray? {
        val active = recorder ?: return null
        val file = outputFile
        val durationMs = System.currentTimeMillis() - startedAtMs
        recorder = null
        outputFile = null
        return try {
            runCatching { active.stop() }
            runCatching { active.reset() }
            runCatching { active.release() }
            if (durationMs < MIN_DURATION_MS || file == null || !file.exists()) {
                null
            } else {
                val bytes = file.readBytes()
                if (bytes.size < MIN_AUDIO_BYTES || bytes.size > MAX_AUDIO_BYTES) null else bytes
            }
        } catch (_: Exception) {
            null
        } finally {
            runCatching { file?.delete() }
        }
    }

    fun cancel() {
        val active = recorder
        val file = outputFile
        recorder = null
        outputFile = null
        active?.let {
            runCatching { it.stop() }
            runCatching { it.reset() }
            runCatching { it.release() }
        }
        runCatching { file?.delete() }
    }

    companion object {
        const val MIME_TYPE = "audio/mp4"
        const val MAX_DURATION_MS = 20_000
        private const val MIN_DURATION_MS = 350L
        private const val MIN_AUDIO_BYTES = 512
        private const val MAX_AUDIO_BYTES = 1_500_000
    }
}
