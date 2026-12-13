package com.lastwave.app.util

import android.app.ActivityManager
import android.content.Context

/**
 * `ActivityManager.isLowRamDevice` only flags truly tiny devices, so a normal
 * 4 GB phone still gets the full blur/lens stack even when three decoders or a
 * large artwork cache would push it into swapping. Treat 4 GB and below as
 * constrained for caches, serial probes and the cheaper glass recipe.
 */
object DevicePerformance {
    private const val CONSTRAINED_TOTAL_MEMORY_BYTES = 4_500_000_000L
    // 8 GB phones report ~6.9-7.8 GB to ActivityManager; 6 GB phones ~5.5-5.9 GB.
    private const val HIGH_END_TOTAL_MEMORY_BYTES = 6_800_000_000L

    enum class Tier {
        /** 2-4 GB: static glass, no live backdrop capture, lean caches. */
        LOW,

        /** 6 GB: reduced glass recipe, live glass only where it is the focus. */
        MID,

        /** 8 GB and up: full live glass + lens. */
        HIGH,
    }

    fun tier(context: Context): Tier {
        val manager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            ?: return Tier.HIGH
        if (manager.isLowRamDevice) return Tier.LOW
        val info = ActivityManager.MemoryInfo()
        manager.getMemoryInfo(info)
        val total = info.totalMem
        return when {
            total <= 0L -> Tier.MID
            total <= CONSTRAINED_TOTAL_MEMORY_BYTES -> Tier.LOW
            total <= HIGH_END_TOTAL_MEMORY_BYTES -> Tier.MID
            else -> Tier.HIGH
        }
    }

    fun isMemoryConstrained(context: Context): Boolean = tier(context) == Tier.LOW
}
