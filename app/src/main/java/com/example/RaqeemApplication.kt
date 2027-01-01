package com.example

import android.app.ActivityManager
import android.app.Application
import android.content.ComponentCallbacks2
import android.content.Context
import coil.Coil
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.example.data.local.OfflineCitiesStore
import com.example.data.local.OfflineQuranStore
import com.example.data.remote.NetworkClients

/**
 * Custom Application tuning Coil image memory budgets, RGB_565 bitmap decoding,
 * shared OkHttp connection pooling, and multi-tier memory trimming so Raqeem stays fast,
 * lightweight, and crash-free across 2GB RAM budget phones and flagship devices alike.
 */
class RaqeemApplication : Application(), ImageLoaderFactory {

    override fun onCreate() {
        super.onCreate()
        NetworkClients.init(this)
    }

    override fun newImageLoader(): ImageLoader {
        val activityManager = getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val isLowRam = activityManager?.isLowRamDevice == true
        val memoryPercent = if (isLowRam) 0.10 else 0.16
        val diskBytes = if (isLowRam) 14L * 1024L * 1024L else 28L * 1024L * 1024L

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
            .crossfade(120)
            .respectCacheHeaders(false)
            .build()
    }

    @Suppress("DEPRECATION")
    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN) {
            OfflineCitiesStore.trimMemory()
            OfflineQuranStore.trimMemory(releaseAll = false)
            NetworkClients.trimIdleConnections()
            com.example.service.ExportUtils.pruneStaleExports(this)
            com.example.service.OfflineAudioDownloadManager.pruneStaleTempFiles(this)
        }
        if (level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW || level >= ComponentCallbacks2.TRIM_MEMORY_BACKGROUND) {
            OfflineQuranStore.trimMemory(releaseAll = true)
            runCatching {
                Coil.imageLoader(this).memoryCache?.clear()
            }
        }
    }

    override fun onLowMemory() {
        super.onLowMemory()
        OfflineCitiesStore.trimMemory()
        OfflineQuranStore.trimMemory(releaseAll = true)
        NetworkClients.trimIdleConnections()
        com.example.service.ExportUtils.pruneStaleExports(this)
        com.example.service.OfflineAudioDownloadManager.pruneStaleTempFiles(this)
        runCatching {
            Coil.imageLoader(this).memoryCache?.clear()
        }
    }
}
