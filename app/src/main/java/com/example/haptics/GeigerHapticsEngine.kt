package com.example.haptics

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/**
 * Handles tactile haptic feedback matching Geiger clicks and emergency alarm sirens.
 */
class GeigerHapticsEngine(context: Context) {
    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        vibratorManager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    private var isHapticsEnabled = true

    fun setHapticsEnabled(enabled: Boolean) {
        isHapticsEnabled = enabled
    }

    /**
     * Sharp subtle tick for individual Geiger click.
     */
    fun triggerClickVibration() {
        if (!isHapticsEnabled || vibrator?.hasVibrator() != true) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(10L)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Heavy warning vibration for threshold spikes.
     */
    fun triggerWarningVibration() {
        if (!isHapticsEnabled || vibrator?.hasVibrator() != true) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_HEAVY_CLICK))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(40L)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Pulsing emergency siren vibration pattern (Repeats while alarm active).
     */
    fun startSirenVibration() {
        if (!isHapticsEnabled || vibrator?.hasVibrator() != true) return
        try {
            val timings = longArrayOf(0, 150, 100, 150, 100, 300)
            val amplitudes = intArrayOf(0, 255, 0, 255, 0, 255)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val effect = VibrationEffect.createWaveform(timings, amplitudes, 0)
                vibrator.vibrate(effect)
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(timings, 0)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun stopSirenVibration() {
        try {
            vibrator?.cancel()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
