package com.example.audio

import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.sin

class GameSoundPlayer {

    private val scope = CoroutineScope(Dispatchers.Default)
    private var isMuted = false

    fun setMuted(muted: Boolean) {
        this.isMuted = muted
    }

    fun playCoin() {
        if (isMuted) return
        scope.launch {
            // High double-beep for coins
            generateBeep(880f, 60)
            generateBeep(1320f, 90)
        }
    }

    fun playGem() {
        if (isMuted) return
        scope.launch {
            // Crystal chime arpeggio
            generateBeep(1046f, 50)
            generateBeep(1318f, 50)
            generateBeep(1568f, 100)
        }
    }

    fun playJump() {
        if (isMuted) return
        scope.launch {
            // Ascending pitch sweep
            generateSweep(300f, 800f, 150)
        }
    }

    fun playSlide() {
        if (isMuted) return
        scope.launch {
            // Descending pitch rumble
            generateSweep(600f, 200f, 180)
        }
    }

    fun playPowerUp() {
        if (isMuted) return
        scope.launch {
            // Heroic arpeggio
            generateBeep(523f, 80)
            generateBeep(659f, 80)
            generateBeep(784f, 80)
            generateBeep(1046f, 150)
        }
    }

    fun playShieldBreak() {
        if (isMuted) return
        scope.launch {
            // Glass shatter sound
            generateSweep(1200f, 400f, 100)
            generateSweep(1000f, 200f, 150)
        }
    }

    fun playCrash() {
        if (isMuted) return
        scope.launch {
            // Low explosion rumble
            generateNoise(150, 0.4f)
        }
    }

    fun playGameOver() {
        if (isMuted) return
        scope.launch {
            // Sad descending notes
            generateBeep(392f, 150)
            generateBeep(349f, 150)
            generateBeep(311f, 150)
            generateSweep(294f, 147f, 300)
        }
    }

    private fun generateBeep(frequency: Float, durationMs: Int) {
        try {
            val sampleRate = 22050
            val numSamples = (sampleRate * (durationMs / 1000f)).toInt()
            val samples = DoubleArray(numSamples)
            val buffer = ShortArray(numSamples)

            for (i in 0 until numSamples) {
                samples[i] = sin(2.0 * Math.PI * i / (sampleRate / frequency))
                buffer[i] = (samples[i] * 16383).toInt().toShort() // Keep amplitude clean to avoid clipping
            }

            val audioTrack = AudioTrack(
                AudioManager.STREAM_MUSIC,
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                numSamples * 2,
                AudioTrack.MODE_STATIC
            )

            audioTrack.write(buffer, 0, numSamples)
            audioTrack.play()
            
            // Clean up static track
            scope.launch {
                kotlinx.coroutines.delay(durationMs + 200L)
                try {
                    audioTrack.stop()
                    audioTrack.release()
                } catch (e: Exception) {
                    // Ignore release fails
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun generateSweep(startFreq: Float, endFreq: Float, durationMs: Int) {
        try {
            val sampleRate = 22050
            val numSamples = (sampleRate * (durationMs / 1000f)).toInt()
            val buffer = ShortArray(numSamples)

            var phase = 0.0
            for (i in 0 until numSamples) {
                val t = i.toDouble() / numSamples
                val currentFreq = startFreq + (endFreq - startFreq) * t
                phase += 2.0 * Math.PI * currentFreq / sampleRate
                buffer[i] = (sin(phase) * 12000).toInt().toShort()
            }

            val audioTrack = AudioTrack(
                AudioManager.STREAM_MUSIC,
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                numSamples * 2,
                AudioTrack.MODE_STATIC
            )

            audioTrack.write(buffer, 0, numSamples)
            audioTrack.play()

            scope.launch {
                kotlinx.coroutines.delay(durationMs + 200L)
                try {
                    audioTrack.stop()
                    audioTrack.release()
                } catch (e: Exception) {
                    // Ignore
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun generateNoise(durationMs: Int, volumeScale: Float) {
        try {
            val sampleRate = 22050
            val numSamples = (sampleRate * (durationMs / 1000f)).toInt()
            val buffer = ShortArray(numSamples)

            for (i in 0 until numSamples) {
                // Generate simple pseudo-random noise with amplitude envelope
                val rand = (-32768..32767).random()
                val envelope = 1.0f - (i.toFloat() / numSamples) // Decay envelope
                buffer[i] = (rand * volumeScale * envelope).toInt().toShort()
            }

            val audioTrack = AudioTrack(
                AudioManager.STREAM_MUSIC,
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                numSamples * 2,
                AudioTrack.MODE_STATIC
            )

            audioTrack.write(buffer, 0, numSamples)
            audioTrack.play()

            scope.launch {
                kotlinx.coroutines.delay(durationMs + 200L)
                try {
                    audioTrack.stop()
                    audioTrack.release()
                } catch (e: Exception) {
                    // Ignore
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
