package com.couplenumber.app.ui

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import java.io.File

/** Result of a finished recording: AAC (m4a) bytes and length in milliseconds. */
class Recording(val bytes: ByteArray, val durationMs: Int)

/** Records short voice messages (low bitrate so they stay small). */
class VoiceRecorder(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var file: File? = null
    private var startedAt = 0L

    /** Why the last start() failed (shown to help find the problem). */
    var lastError: String? = null
        private set

    @Suppress("DEPRECATION")
    fun start(): Boolean {
        cancel()
        return try {
            val f = File(context.cacheDir, "rec_${System.nanoTime()}.m4a")
            val r = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) MediaRecorder(context) else MediaRecorder()
            r.setAudioSource(MediaRecorder.AudioSource.MIC)
            r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            r.setAudioChannels(1)
            r.setAudioSamplingRate(16_000)
            r.setAudioEncodingBitRate(24_000)
            r.setMaxDuration(MAX_MS)
            r.setOutputFile(f.absolutePath)
            r.prepare()
            r.start()
            recorder = r
            file = f
            startedAt = System.currentTimeMillis()
            true
        } catch (e: Exception) {
            lastError = e.javaClass.simpleName + ": " + (e.message ?: "")
            cancel()
            false
        }
    }

    /** Stops and returns the recording, or null if it failed or was too short. */
    fun stop(): Recording? {
        val r = recorder ?: return null
        val f = file
        val ms = (System.currentTimeMillis() - startedAt).toInt()
        recorder = null
        file = null
        return try {
            r.stop()
            r.release()
            val bytes = f?.readBytes()
            f?.delete()
            if (bytes == null || ms < MIN_MS) null else Recording(bytes, ms.coerceAtMost(MAX_MS))
        } catch (e: Exception) {
            runCatching { r.release() }
            f?.delete()
            null
        }
    }

    fun cancel() {
        val r = recorder
        recorder = null
        if (r != null) {
            runCatching { r.stop() }
            runCatching { r.release() }
        }
        file?.delete()
        file = null
    }

    companion object {
        const val MAX_MS = 20_000
        const val MIN_MS = 600
    }
}

/** Plays one voice message at a time. */
class VoicePlayer(private val context: Context) {
    private var player: MediaPlayer? = null
    private var file: File? = null

    fun play(bytes: ByteArray, onDone: () -> Unit): Boolean {
        stop()
        return try {
            val f = File(context.cacheDir, "play_${System.nanoTime()}.m4a")
            f.writeBytes(bytes)
            val p = MediaPlayer()
            p.setDataSource(f.absolutePath)
            p.setOnCompletionListener { stop(); onDone() }
            p.setOnErrorListener { _, _, _ -> stop(); onDone(); true }
            p.prepare()
            p.start()
            player = p
            file = f
            true
        } catch (e: Exception) {
            stop()
            false
        }
    }

    fun stop() {
        player?.let { p ->
            runCatching { p.stop() }
            runCatching { p.release() }
        }
        player = null
        file?.delete()
        file = null
    }
}
