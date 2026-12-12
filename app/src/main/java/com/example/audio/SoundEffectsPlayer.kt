package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Offline synthesized playful classroom sound effects using PCM AudioTrack.
 * Requires zero external audio assets and fails silently if audio hardware is unavailable.
 */
class SoundEffectsPlayer {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    fun playSpinTicks(enabled: Boolean) {
        if (!enabled) return
        scope.launch {
            val delaysMs = listOf(50L, 80L, 90L, 105L, 120L, 140L, 165L, 195L, 225L, 250L)
            delaysMs.forEachIndexed { index, waitMs ->
                delay(waitMs)
                playPcmTone(
                    frequencyHz = 480.0 + index * 28.0,
                    durationMs = 36,
                    volume = 0.20f,
                    triangleWave = true
                )
            }
        }
    }

    fun playSuccessChime(enabled: Boolean) {
        if (!enabled) return
        scope.launch {
            playPcmTone(frequencyHz = 523.25, durationMs = 115, volume = 0.30f) // C5
            delay(95)
            playPcmTone(frequencyHz = 659.25, durationMs = 115, volume = 0.30f) // E5
            delay(95)
            playPcmTone(frequencyHz = 783.99, durationMs = 230, volume = 0.34f) // G5
        }
    }

    fun playTryAgainTone(enabled: Boolean) {
        if (!enabled) return
        scope.launch {
            playPcmTone(frequencyHz = 290.0, durationMs = 130, volume = 0.22f, triangleWave = true)
            delay(110)
            playPcmTone(frequencyHz = 230.0, durationMs = 180, volume = 0.22f, triangleWave = true)
        }
    }

    fun playVictoryFanfare(enabled: Boolean) {
        if (!enabled) return
        scope.launch {
            val notes = listOf(
                523.25 to 110,
                659.25 to 110,
                783.99 to 110,
                1046.50 to 320
            )
            notes.forEachIndexed { idx, (freq, dur) ->
                if (idx > 0) delay(95)
                playPcmTone(frequencyHz = freq, durationMs = dur, volume = 0.34f)
            }
        }
    }

    private fun playPcmTone(
        frequencyHz: Double,
        durationMs: Int,
        volume: Float,
        triangleWave: Boolean = false
    ) {
        val sampleRate = 22050
        val sampleCount = (sampleRate * durationMs) / 1000
        if (sampleCount <= 0) return

        val pcmBuffer = ShortArray(sampleCount)
        val angularFreq = 2.0 * PI * frequencyHz / sampleRate
        val attackSamples = (sampleCount * 0.08).toInt().coerceAtLeast(1)

        for (i in 0 until sampleCount) {
            val progress = i.toDouble() / sampleCount
            val envelope = if (i < attackSamples) {
                i.toDouble() / attackSamples
            } else {
                exp(-3.8 * progress)
            }

            val rawWave = if (triangleWave) {
                val phase = (i * frequencyHz / sampleRate) % 1.0
                if (phase < 0.5) 4.0 * phase - 1.0 else 3.0 - 4.0 * phase
            } else {
                sin(angularFreq * i)
            }

            val sample = (rawWave * envelope * volume * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            pcmBuffer[i] = sample.toShort()
        }

        var track: AudioTrack? = null
        try {
            val byteSize = pcmBuffer.size * 2
            track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(byteSize)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(pcmBuffer, 0, pcmBuffer.size)
            track.play()
            Thread.sleep(durationMs.toLong() + 30L)
        } catch (_: Throwable) {
            // Gracefully ignore audio errors on headless/restricted environments
        } finally {
            try {
                track?.stop()
                track?.release()
            } catch (_: Throwable) {
                // Ignore cleanup exceptions
            }
        }
    }
}
