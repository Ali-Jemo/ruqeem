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

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    val okHttpClient: OkHttpClient by lazy {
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

    /**
     * Zero-reflection Moshi instance: all DTOs use KSP @JsonClass(generateAdapter = true),
     * avoiding expensive KotlinJsonAdapterFactory reflection loading at runtime.
     */
    val moshi: Moshi by lazy {
        Moshi.Builder().build()
    }
}
