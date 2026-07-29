package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Real-time Audio Synthesizer for Geiger Counter clicks and Siren Alarm.
 * Uses Android AudioTrack to generate PCM sound spikes dynamically without audio file assets.
 */
class GeigerAudioEngine {
    private val sampleRate = 44100
    private var isMuted = false
    private var audioTrack: AudioTrack? = null
    
    private var tickingJob: Job? = null
    private var sirenJob: Job? = null
    
    private val scope = CoroutineScope(Dispatchers.Default)

    init {
        initAudioTrack()
    }

    private fun initAudioTrack() {
        try {
            val minBufferSize = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )

            audioTrack = AudioTrack.Builder()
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
                .setBufferSizeInBytes(minBufferSize.coerceAtLeast(4096))
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()

            audioTrack?.play()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun setMuted(muted: Boolean) {
        isMuted = muted
    }

    /**
     * Synthesizes a single metallic Geiger click PCM burst.
     */
    fun playSingleClick() {
        if (isMuted) return
        scope.launch {
            val clickBuffer = generateClickPcm(durationMs = 2.5f)
            audioTrack?.write(clickBuffer, 0, clickBuffer.size)
        }
    }

    /**
     * Starts continuous ticking thread based on current CPM (Counts Per Minute).
     */
    fun startTicking(getCpm: () -> Float) {
        tickingJob?.cancel()
        tickingJob = scope.launch {
            while (isActive) {
                if (!isMuted) {
                    val currentCpm = getCpm().coerceAtLeast(10f)
                    // Calculate mean interval in ms
                    val intervalMs = ((60.0f / currentCpm) * 1000.0f).toLong()
                    // Add slight random Poisson variation for realistic geiger click irregularity
                    val jitter = (intervalMs * 0.35f * (Random.nextFloat() - 0.5f)).toLong()
                    val actualDelay = (intervalMs + jitter).coerceAtLeast(12L)

                    playSingleClick()
                    delay(actualDelay)
                } else {
                    delay(200)
                }
            }
        }
    }

    fun stopTicking() {
        tickingJob?.cancel()
        tickingJob = null
    }

    /**
     * Synthesizes continuous emergency radiation leak siren alarm sound.
     */
    fun startSirenAlarm() {
        if (sirenJob?.isActive == true) return
        sirenJob = scope.launch {
            var phase = 0.0
            val bufferSize = 1024
            val shortBuffer = ShortArray(bufferSize)
            
            while (isActive) {
                if (!isMuted) {
                    val timeSec = System.currentTimeMillis() / 1000.0
                    // Sweeping siren frequency between 700 Hz and 1300 Hz
                    val freq = 1000.0 + 300.0 * sin(2.0 * PI * 1.5 * timeSec)

                    for (i in 0 until bufferSize) {
                        phase += 2.0 * PI * freq / sampleRate
                        if (phase > 2.0 * PI) phase -= 2.0 * PI
                        
                        // Square-ish sine wave for sharp alarm siren
                        val sample = sin(phase)
                        val clipped = if (sample > 0) 0.65f else -0.65f
                        shortBuffer[i] = (clipped * Short.MAX_VALUE).toInt().toShort()
                    }
                    audioTrack?.write(shortBuffer, 0, bufferSize)
                } else {
                    delay(100)
                }
            }
        }
    }

    fun stopSirenAlarm() {
        sirenJob?.cancel()
        sirenJob = null
    }

    /**
     * Synthesizes short warning beep tone.
     */
    fun playBeepTone(freqHz: Double = 880.0, durationMs: Int = 120) {
        if (isMuted) return
        scope.launch {
            val numSamples = (sampleRate * durationMs / 1000)
            val buffer = ShortArray(numSamples)
            var phase = 0.0
            for (i in 0 until numSamples) {
                phase += 2.0 * PI * freqHz / sampleRate
                val env = (1.0 - i.toDouble() / numSamples) // Fade out
                buffer[i] = (sin(phase) * env * Short.MAX_VALUE * 0.5).toInt().toShort()
            }
            audioTrack?.write(buffer, 0, numSamples)
        }
    }

    private fun generateClickPcm(durationMs: Float): ShortArray {
        val numSamples = (sampleRate * durationMs / 1000f).toInt().coerceAtLeast(32)
        val buffer = ShortArray(numSamples)
        for (i in 0 until numSamples) {
            val env = Math.exp(-6.0 * i / numSamples) // Sharp decay envelope
            // High frequency click spike + metallic impulse
            val noise = Random.nextFloat() * 2f - 1f
            val metallicTone = sin(2.0 * PI * 2400.0 * i / sampleRate)
            val mixed = (noise * 0.7f + metallicTone * 0.3f) * env
            buffer[i] = (mixed * Short.MAX_VALUE * 0.75f).toInt().toShort()
        }
        return buffer
    }

    fun release() {
        stopTicking()
        stopSirenAlarm()
        try {
            audioTrack?.stop()
            audioTrack?.release()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        audioTrack = null
    }
}
