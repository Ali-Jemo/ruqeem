package com.example.ui.components

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.PowerManager
import androidx.compose.runtime.Immutable
import com.example.domain.BlurQualityMode

enum class RaqeemDeviceTier {
    HIGH,
    BALANCED,
    LITE
}

@Immutable
data class RaqeemRenderSpec(
    val tier: RaqeemDeviceTier,
    val animateAmbient: Boolean,
    val liveBlurEnabled: Boolean
)

/**
 * Classifies the active device & user blur preference into a concrete rendering tier
 * so GPU ambient meshes and glass layers stay smooth on budget phones and crisp on flagships.
 */
object RaqeemPerformanceProfile {

    fun currentSpec(mode: BlurQualityMode, context: Context): RaqeemRenderSpec {
        val tier = when (mode) {
            BlurQualityMode.HIGH -> RaqeemDeviceTier.HIGH
            BlurQualityMode.BALANCED -> RaqeemDeviceTier.BALANCED
            BlurQualityMode.LITE -> RaqeemDeviceTier.LITE
            BlurQualityMode.AUTO -> detectAutoTier(context)
        }
        return when (tier) {
            RaqeemDeviceTier.HIGH -> RaqeemRenderSpec(
                tier = RaqeemDeviceTier.HIGH,
                animateAmbient = true,
                liveBlurEnabled = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
            )
            RaqeemDeviceTier.BALANCED -> RaqeemRenderSpec(
                tier = RaqeemDeviceTier.BALANCED,
                animateAmbient = true,
                liveBlurEnabled = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
            )
            RaqeemDeviceTier.LITE -> RaqeemRenderSpec(
                tier = RaqeemDeviceTier.LITE,
                animateAmbient = false,
                liveBlurEnabled = false
            )
        }
    }

    private fun detectAutoTier(context: Context): RaqeemDeviceTier {
        val am = context.getSystemService(ActivityManager::class.java)
        val pm = context.getSystemService(PowerManager::class.java)
        if (pm?.isPowerSaveMode == true || am?.isLowRamDevice == true) {
            return RaqeemDeviceTier.LITE
        }
        val memInfo = ActivityManager.MemoryInfo()
        if (am != null) {
            am.getMemoryInfo(memInfo)
            val totalGb = memInfo.totalMem / (1024L * 1024L * 1024L)
            if (totalGb in 1L..3L) return RaqeemDeviceTier.LITE
            if (totalGb in 4L..6L) return RaqeemDeviceTier.BALANCED
        }
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            RaqeemDeviceTier.HIGH
        } else {
            RaqeemDeviceTier.BALANCED
        }
    }
}
