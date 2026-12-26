package com.couplenumber.app.ui

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

/** Moments in the game that make a sound and/or vibrate. */
enum class Cue {
    JOINED,     // partner joined the room
    START,      // game started
    YOUR_TURN,  // it's now your turn
    TIMEOUT,    // your turn was skipped
    WIN,
    LOSE,
    MESSAGE,    // chat message from partner
    REACTION,   // emoji from partner
    TICK,       // time is almost up
    PREVIEW,    // played when you switch sound/vibration on
}

/**
 * Plays short sounds and vibrations. No sound files are needed: the tones are generated
 * in code. Sounds stay silent when the phone is on silent/vibrate mode.
 */
class Feedback(context: Context) {
    private val app = context.applicationContext
    private val audio = app.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val vibrator: Vibrator? = findVibrator()
    private val executor = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())
    private val cache = HashMap<String, ShortArray>() // only touched on [executor]

    @Volatile
    var soundOn: Boolean = true

    @Volatile
    var vibrationOn: Boolean = true

    fun play(cue: Cue) {
        playNotes(cue.name, notesFor(cue))
        vibrate(vibrationFor(cue))
    }

    /** Feedback for your own guess: the more digits correct, the higher the note. */
    fun guessMine(correct: Int, digits: Int) {
        val ratio = if (digits > 0) correct.toDouble() / digits else 0.0
        val hz = if (correct == 0) 262.0 else 330.0 * 2.0.pow(ratio)
        playNotes("guess-$correct-$digits", listOf(Note(hz, 160)))
        vibrate(longArrayOf(0, if (correct == 0) 20 else 30))
    }

    fun shutdown() {
        executor.shutdown()
    }

    // ---------------------------------------------------------------- vibration

    private fun vibrationFor(cue: Cue): LongArray = when (cue) {
        Cue.JOINED -> longArrayOf(0, 40, 60, 40)
        Cue.START -> longArrayOf(0, 40, 60, 40)
        Cue.YOUR_TURN -> longArrayOf(0, 60)
        Cue.TIMEOUT -> longArrayOf(0, 200, 80, 200)
        Cue.WIN -> longArrayOf(0, 80, 60, 80, 60, 200)
        Cue.LOSE -> longArrayOf(0, 300)
        Cue.MESSAGE -> longArrayOf(0, 30)
        Cue.REACTION -> longArrayOf(0, 30, 40, 30)
        Cue.TICK -> longArrayOf(0, 20)
        Cue.PREVIEW -> longArrayOf(0, 40)
    }

    private fun vibrate(pattern: LongArray) {
        if (!vibrationOn) return
        val v = vibrator ?: return
        try {
            if (v.hasVibrator()) v.vibrate(VibrationEffect.createWaveform(pattern, -1))
        } catch (_: Exception) {
            // vibration is a bonus; never crash because of it
        }
    }

    @Suppress("DEPRECATION")
    private fun findVibrator(): Vibrator? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            app.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            app.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }

    // -------------------------------------------------------------------- sound

    private data class Note(val hz: Double, val ms: Int)

    private fun notesFor(cue: Cue): List<Note> = when (cue) {
        Cue.JOINED -> listOf(Note(523.25, 90), Note(659.25, 90), Note(783.99, 160))
        Cue.START -> listOf(Note(783.99, 100), Note(1046.5, 220))
        Cue.YOUR_TURN -> listOf(Note(659.25, 110), Note(880.0, 220))
        Cue.TIMEOUT -> listOf(Note(220.0, 220), Note(174.6, 320))
        Cue.WIN -> listOf(Note(523.25, 120), Note(659.25, 120), Note(783.99, 120), Note(1046.5, 420))
        Cue.LOSE -> listOf(Note(392.0, 170), Note(329.63, 170), Note(261.63, 380))
        Cue.MESSAGE -> listOf(Note(880.0, 50), Note(1174.7, 90))
        Cue.REACTION -> listOf(Note(1046.5, 70), Note(1318.5, 110))
        Cue.TICK -> listOf(Note(1000.0, 45))
        Cue.PREVIEW -> listOf(Note(784.0, 80), Note(988.0, 120))
    }

    private fun playNotes(key: String, notes: List<Note>) {
        if (!soundOn || audio.ringerMode != AudioManager.RINGER_MODE_NORMAL) return
        executor.execute {
            try {
                val pcm = cache.getOrPut(key) { synth(notes) }
                val attributes = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                val format = AudioFormat.Builder()
                    .setSampleRate(SAMPLE_RATE)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
                val track = AudioTrack(
                    attributes, format, pcm.size * 2,
                    AudioTrack.MODE_STATIC, AudioManager.AUDIO_SESSION_ID_GENERATE,
                )
                track.write(pcm, 0, pcm.size)
                track.play()
                val lengthMs = pcm.size * 1000L / SAMPLE_RATE
                main.postDelayed({ runCatching { track.release() } }, lengthMs + 200)
            } catch (_: Exception) {
                // sound is a bonus; never crash because of it
            }
        }
    }

    /** Builds a soft bell-like tone sequence as 16-bit mono PCM. */
    private fun synth(notes: List<Note>): ShortArray {
        val total = notes.sumOf { it.ms * SAMPLE_RATE / 1000 }
        val out = ShortArray(total)
        var pos = 0
        for (note in notes) {
            val count = note.ms * SAMPLE_RATE / 1000
            for (i in 0 until count) {
                val t = i.toDouble() / SAMPLE_RATE
                val progress = i.toDouble() / count
                val attack = min(1.0, i / (0.004 * SAMPLE_RATE))
                val release = min(1.0, (count - i) / (0.01 * SAMPLE_RATE))
                val envelope = attack * release * exp(-3.0 * progress)
                val wave = (sin(2 * PI * note.hz * t) + 0.3 * sin(4 * PI * note.hz * t)) / 1.3
                out[pos++] = (wave * envelope * 0.45 * Short.MAX_VALUE).toInt().toShort()
            }
        }
        return out
    }

    private companion object {
        const val SAMPLE_RATE = 22_050
    }
}
