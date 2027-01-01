package com.example

import android.app.Application
import android.content.ComponentCallbacks2
import coil.Coil
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.example.data.remote.NetworkClients
import com.example.data.seed.DuasCatalog
import com.example.domain.RaqeemBlockCatalog
import com.example.ui.components.RaqeemDeviceTier
import com.example.ui.components.RaqeemPerformanceProfile

/**
 * Custom Application tuning Coil image memory budgets, RGB_565 bitmap decoding,
 * device-adaptive Liquid Glass v3 performance profiling, shared OkHttp connection pooling,
 * and low-memory trimming so Raqeem stays fast, cool, and crash-free across 2GB RAM budget
 * phones and flagship devices alike.
 */
class RaqeemApplication : Application(), ImageLoaderFactory {

    override fun onCreate() {
        super.onCreate()
        RaqeemPerformanceProfile.init(this)
        NetworkClients.init(this)
        DuasCatalog.prewarmAsync(this)
        RaqeemBlockCatalog.prewarmWisdomsAsync(this)
    }

    override fun newImageLoader(): ImageLoader {
        val tier = RaqeemPerformanceProfile.detectedHardwareTier(this)
        val memoryPercent = when (tier) {
            RaqeemDeviceTier.LITE -> 0.11
            RaqeemDeviceTier.BALANCED -> 0.15
            RaqeemDeviceTier.ULTRA -> 0.18
        }
        val diskBytes = when (tier) {
            RaqeemDeviceTier.LITE -> 16L * 1024L * 1024L
            RaqeemDeviceTier.BALANCED -> 24L * 1024L * 1024L
            RaqeemDeviceTier.ULTRA -> 32L * 1024L * 1024L
        }

        return ImageLoader.Builder(this)
            .okHttpClient { NetworkClients.okHttpClient }
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(memoryPercent)
                    .weakReferencesEnabled(true)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("raqeem_image_cache"))
                    .maxSizeBytes(diskBytes)
                    .build()
            }
            .allowRgb565(true)
            .crossfade(false)
            .respectCacheHeaders(false)
            .build()
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW) {
            runCatching {
                Coil.imageLoader(this).memoryCache?.clear()
                com.example.ui.screens.mochy.MochyPreBlurredCoverCache.clear()
            }
        }
    }

    override fun onLowMemory() {
        super.onLowMemory()
        runCatching {
            Coil.imageLoader(this).memoryCache?.clear()
            com.example.ui.screens.mochy.MochyPreBlurredCoverCache.clear()
        }
    }
}
