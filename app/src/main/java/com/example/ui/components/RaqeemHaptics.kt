package com.example.ui.components

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalView
import com.example.ui.theme.LocalHapticsEnabled

/**
 * Tactile haptic signatures tuned for Raqeem's borderless Liquid-Glass controls,
 * Tasbeeh beads, Rakaat milestones, and Audio Studio transport interactions.
 * Automatically respects the user's global [LocalHapticsEnabled] preference.
 */
enum class RaqeemHapticStyle {
    LIGHT_TAP,
    SELECTION,
    CONFIRM,
    TASBEEH_BEAD,
    MILESTONE_COMPLETE,
    WARNING
}

object RaqeemHaptics {

    fun perform(view: View?, enabled: Boolean, style: RaqeemHapticStyle) {
        if (!enabled || view == null) return
        val constant = when (style) {
            RaqeemHapticStyle.LIGHT_TAP -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                HapticFeedbackConstants.TEXT_HANDLE_MOVE
            } else {
                HapticFeedbackConstants.KEYBOARD_TAP
            }
            RaqeemHapticStyle.SELECTION -> HapticFeedbackConstants.CLOCK_TICK
            RaqeemHapticStyle.CONFIRM -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                HapticFeedbackConstants.CONFIRM
            } else {
                HapticFeedbackConstants.KEYBOARD_TAP
            }
            RaqeemHapticStyle.TASBEEH_BEAD -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                HapticFeedbackConstants.GESTURE_START
            } else {
                HapticFeedbackConstants.CLOCK_TICK
            }
            RaqeemHapticStyle.MILESTONE_COMPLETE -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                HapticFeedbackConstants.CONFIRM
            } else {
                HapticFeedbackConstants.LONG_PRESS
            }
            RaqeemHapticStyle.WARNING -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                HapticFeedbackConstants.REJECT
            } else {
                HapticFeedbackConstants.LONG_PRESS
            }
        }
        runCatching {
            view.performHapticFeedback(constant)
        }
    }
}

/**
 * Remembers a zero-allocation tactile callback bound to the current Compose [LocalView]
 * and [LocalHapticsEnabled] setting.
 */
@Composable
fun rememberRaqeemHapticTrigger(): (RaqeemHapticStyle) -> Unit {
    val view = LocalView.current
    val enabled = LocalHapticsEnabled.current
    return remember(view, enabled) {
        { style: RaqeemHapticStyle ->
            RaqeemHaptics.perform(view, enabled, style)
        }
    }
}
