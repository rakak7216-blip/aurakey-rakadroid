package com.example.haptics

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import android.view.View
import com.example.data.model.KeyType

/**
 * 100% standard, non-root Android hardware haptic engine.
 * Combines View HapticFeedbackConstants (KEYBOARD_TAP / CLOCK_TICK) with
 * VibratorManager / VibrationEffect.createPredefined (EFFECT_CLICK / EFFECT_TICK)
 * so every standard Android device delivers crisp, zero-lag tactile feedback.
 */
class HapticFeedbackEngine(context: Context) {

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        manager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    fun triggerKeyDown(
        keyType: KeyType,
        strength: Float,
        hostView: View? = null
    ) {
        if (strength <= 0.05f) return

        // Prefer hardware View haptic constant when a host view is attached and strength is near default
        if (hostView != null && strength >= 0.65f) {
            val constant = when (keyType) {
                KeyType.CHAR, KeyType.PUNCTUATION, KeyType.SPACE -> HapticFeedbackConstants.KEYBOARD_TAP
                else -> HapticFeedbackConstants.CLOCK_TICK
            }
            if (hostView.performHapticFeedback(constant)) {
                return
            }
        }

        val vib = vibrator ?: return
        if (!vib.hasVibrator()) return

        when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> {
                if (vib.hasAmplitudeControl() && strength < 0.85f) {
                    val durationMs = when (keyType) {
                        KeyType.SPACE, KeyType.ENTER -> 10L
                        KeyType.BACKSPACE, KeyType.SHIFT -> 8L
                        else -> 6L
                    }
                    val amp = (strength * 195).toInt().coerceIn(24, 255)
                    vib.vibrate(VibrationEffect.createOneShot(durationMs, amp))
                } else {
                    val effectId = when (keyType) {
                        KeyType.ENTER, KeyType.SPACE, KeyType.BACKSPACE -> VibrationEffect.EFFECT_CLICK
                        else -> VibrationEffect.EFFECT_TICK
                    }
                    vib.vibrate(VibrationEffect.createPredefined(effectId))
                }
            }
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.O -> {
                val amp = (strength * 195).toInt().coerceIn(24, 255)
                vib.vibrate(VibrationEffect.createOneShot(7L, amp))
            }
            else -> {
                @Suppress("DEPRECATION")
                vib.vibrate(7L)
            }
        }
    }

    fun triggerKeyUp(strength: Float, hostView: View? = null) {
        if (strength <= 0.2f) return
        if (hostView != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            if (hostView.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_RELEASE)) {
                return
            }
        }
        val vib = vibrator ?: return
        if (!vib.hasVibrator()) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (vib.hasAmplitudeControl()) {
                val amp = (strength * 75).toInt().coerceIn(15, 110)
                vib.vibrate(VibrationEffect.createOneShot(3L, amp))
            } else {
                vib.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK))
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val amp = (strength * 75).toInt().coerceIn(15, 110)
            vib.vibrate(VibrationEffect.createOneShot(3L, amp))
        }
    }

    fun triggerTick(hostView: View? = null) {
        if (hostView != null && hostView.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)) {
            return
        }
        val vib = vibrator ?: return
        if (!vib.hasVibrator()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            vib.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK))
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vib.vibrate(VibrationEffect.createOneShot(4L, 90))
        }
    }
}
