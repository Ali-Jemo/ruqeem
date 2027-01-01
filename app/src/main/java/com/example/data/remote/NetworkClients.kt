package com.example.data.remote

import android.content.Context
import com.squareup.moshi.Moshi
import okhttp3.Cache
import okhttp3.ConnectionPool
import okhttp3.OkHttpClient
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * Shared singleton networking stack for Raqeem.
 * Reuses a single HTTP/2 connection pool, thread dispatcher, and 12MB HTTP disk cache
 * across Quran API, Aladhan verification, and Coil image loading — drastically reducing
 * memory footprint, socket overhead, and battery consumption on low-end devices.
 */
object NetworkClients {

    @Volatile
    private var appContext: Context? = null

    @Volatile
    private var httpClientInitialized = false

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    val okHttpClient: OkHttpClient by lazy {
        httpClientInitialized = true
        val builder = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .connectionPool(ConnectionPool(5, 3, TimeUnit.MINUTES))

        appContext?.let { ctx ->
            val cacheDir = File(ctx.cacheDir, "raqeem_http_cache")
            builder.cache(Cache(cacheDir, 12L * 1024L * 1024L))
        }
        builder.build()
    }

    /** Evicts idle HTTP/2 sockets on background/low-memory without eagerly creating OkHttpClient. */
    fun trimIdleConnections() {
        if (httpClientInitialized) {
            runCatching { okHttpClient.connectionPool.evictAll() }
        }
    }

    /**
     * Dedicated audio streaming & download client sharing the underlying connection pool:
     * - Longer connect/read timeouts (20s / 45s) so weak cellular networks and live radios do not drop
     * - Disables the 12MB API disk cache so large MP3/AAC streams never evict Quran/Aladhan responses
     * - Follows HTTP/HTTPS redirects transparently (common on MP3Quran & radio mirrors)
     */
    val streamingOkHttpClient: OkHttpClient by lazy {
        okHttpClient.newBuilder()
            .cache(null)
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .retryOnConnectionFailure(true)
            .build()
    }

    /**
     * Dedicated offline download client sharing the underlying connection pool & dispatcher:
     * avoids constructing a new OkHttpClient instance on every Surah/Dua/Adhan download.
     */
    val downloadOkHttpClient: OkHttpClient by lazy {
        streamingOkHttpClient.newBuilder()
            .readTimeout(120, TimeUnit.SECONDS)
            .build()
    }

    /**
     * Zero-reflection Moshi instance: all DTOs use KSP @JsonClass(generateAdapter = true),
     * avoiding expensive KotlinJsonAdapterFactory reflection loading at runtime.
     */
    val moshi: Moshi by lazy {
        Moshi.Builder().build()
    }
}
