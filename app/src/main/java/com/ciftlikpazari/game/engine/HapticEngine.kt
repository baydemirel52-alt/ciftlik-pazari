package com.ciftlikpazari.game.engine

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

class HapticEngine(context: Context) {
    @Volatile
    var enabled: Boolean = true

    private val vibrator: Vibrator? = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    } catch (_: Exception) {
        null
    }

    private var lastTickMs = 0L

    fun lightTick() {
        if (!enabled) return
        val now = System.currentTimeMillis()
        if (now - lastTickMs < 45L) return
        lastTickMs = now
        vibrate(14L, 55)
    }

    fun mediumPulse() {
        if (!enabled) return
        vibrate(28L, 120)
    }

    fun celebrationPulse() {
        if (!enabled) return
        try {
            vibrator?.vibrate(
                VibrationEffect.createWaveform(longArrayOf(0, 28, 40, 45), intArrayOf(0, 140, 0, 210), -1)
            )
        } catch (_: Exception) {
        }
    }

    private fun vibrate(ms: Long, amplitude: Int) {
        try {
            vibrator?.vibrate(VibrationEffect.createOneShot(ms, amplitude))
        } catch (_: Exception) {
        }
    }
}
