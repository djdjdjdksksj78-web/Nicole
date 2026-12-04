package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Self-contained synthesizer for optional gentle Christmas music-box ambiance
 * and delicate chime/unlock sound effects. Uses Android AudioTrack with zero
 * external audio dependencies or network access.
 */
class GiftAudioController {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var musicJob: Job? = null
    private var musicEnabled = false
    private var sfxEnabled = true
    private var isForeground = true

    fun updateSettings(musicEnabled: Boolean, soundEffectsEnabled: Boolean) {
        this.sfxEnabled = soundEffectsEnabled
        if (this.musicEnabled != musicEnabled) {
            this.musicEnabled = musicEnabled
            syncMusicPlayback()
        }
    }

    fun setForeground(foreground: Boolean) {
        isForeground = foreground
        syncMusicPlayback()
    }

    private fun syncMusicPlayback() {
        if (musicEnabled && isForeground) {
            startMusicLoop()
        } else {
            stopMusicLoop()
        }
    }

    private fun startMusicLoop() {
        if (musicJob?.isActive == true) return
        musicJob = scope.launch {
            // Gentle music-box arpeggio in F major / romantic winter waltz
            val notesHz = listOf(
                523.25, 659.25, 783.99, 659.25, // C5 E5 G5 E5
                587.33, 698.46, 880.00, 698.46, // D5 F5 A5 F5
                523.25, 659.25, 783.99, 1046.50, // C5 E5 G5 C6
                587.33, 659.25, 523.25, 392.00  // D5 E5 C5 G4
            )
            var index = 0
            while (isActive && musicEnabled && isForeground) {
                playTone(frequencyHz = notesHz[index % notesHz.size], durationMs = 460, volume = 0.085)
                index++
                delay(520L)
            }
        }
    }

    private fun stopMusicLoop() {
        musicJob?.cancel()
        musicJob = null
    }

    fun playDoorOpenChime() {
        if (!sfxEnabled) return
        scope.launch {
            playTone(659.25, 160, 0.14)
            delay(70L)
            playTone(880.00, 220, 0.14)
            delay(70L)
            playTone(1046.50, 320, 0.12)
        }
    }

    fun playGiftUnwrapSparkle() {
        if (!sfxEnabled) return
        scope.launch {
            val sparkle = listOf(523.25, 659.25, 783.99, 1046.50, 1318.51)
            for (freq in sparkle) {
                playTone(freq, 150, 0.12)
                delay(65L)
            }
        }
    }

    fun playLockedTap() {
        if (!sfxEnabled) return
        scope.launch {
            playTone(329.63, 90, 0.08)
        }
    }

    private fun playTone(frequencyHz: Double, durationMs: Int, volume: Double) {
        val sampleRate = 22050
        val count = (sampleRate * (durationMs / 1000.0)).toInt().coerceAtLeast(1)
        val samples = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            // Music-box envelope: quick soft attack, warm exponential decay
            val attack = (i.toDouble() / (sampleRate * 0.012)).coerceAtMost(1.0)
            val decay = exp(-4.2 * t / (durationMs / 1000.0))
            val fundamental = sin(2.0 * PI * frequencyHz * t)
            val harmonic = 0.25 * sin(2.0 * PI * frequencyHz * 2.0 * t)
            val value = (fundamental + harmonic) * attack * decay * volume
            samples[i] = (value.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }

        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(samples.size * 2)

        runCatching {
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(minBuf)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(samples, 0, samples.size)
            track.play()
            Thread.sleep(durationMs.toLong() + 30L)
            track.stop()
            track.release()
        }
    }

    fun release() {
        stopMusicLoop()
    }
}
