package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.drawable.Icon
import android.media.MediaMetadata
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.net.wifi.WifiManager
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.os.SystemClock
import android.util.LruCache
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs

/**
 * Resilient Background Media Playback Foreground Service for Raqeem Audio Studio & Quran/Dua Readers:
 * - Holds both PARTIAL_WAKE_LOCK and WifiLock strictly while playing, buffering, or reconnecting
 *   so screen-off streaming and auto-advance between Surahs/Duas never stall from Wi-Fi Doze
 * - Tracks live service state (`isServiceRunning`) so background track switches update in-place
 *   without tripping Android 12+ `ForegroundServiceStartNotAllowedException`
 * - Supports lockscreen/Bluetooth Play, Pause, Next, Previous, Seek, Rewind 10s, Fast-Forward 10s
 */
class RaqeemMediaService : Service() {

    companion object {
        const val MEDIA_CHANNEL_ID = "raqeem_media_playback_channel"
        private const val MEDIA_NOTIF_ID = 3101
        private const val WAKE_LOCK_TIMEOUT_MS = 2 * 60 * 60 * 1000L

        const val ACTION_START_OR_SYNC = "com.example.action.MEDIA_START_OR_SYNC"
        const val ACTION_TOGGLE_PLAY_PAUSE = "com.example.action.MEDIA_TOGGLE_PLAY_PAUSE"
        const val ACTION_NEXT = "com.example.action.MEDIA_NEXT"
        const val ACTION_PREVIOUS = "com.example.action.MEDIA_PREVIOUS"
        const val ACTION_REWIND_10 = "com.example.action.MEDIA_REWIND_10"
        const val ACTION_FORWARD_10 = "com.example.action.MEDIA_FORWARD_10"
        const val ACTION_STOP = "com.example.action.MEDIA_STOP"

        @Volatile
        private var isServiceRunning: Boolean = false

        fun startOrSync(context: Context): Boolean {
            // If already running, StateFlow observers inside the service react immediately without
            // needing a potentially background-restricted startForegroundService() call.
            if (isServiceRunning) return true
            val appCtx = context.applicationContext
            val intent = Intent(appCtx, RaqeemMediaService::class.java).apply {
                action = ACTION_START_OR_SYNC
            }
            return runCatching {
                ContextCompat.startForegroundService(appCtx, intent)
                true
            }.recoverCatching {
                // Fallback when called from background on Android 12+ where FGS launch is restricted
                appCtx.startService(intent)
                true
            }.getOrDefault(false)
        }

        fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                if (nm.getNotificationChannel(MEDIA_CHANNEL_ID) == null) {
                    val channel = NotificationChannel(
                        MEDIA_CHANNEL_ID,
                        "مشغّل رقيم الصوتي",
                        NotificationManager.IMPORTANCE_LOW
                    ).apply {
                        description = "أزرار التحكم بالصوت والتلاوات في شاشة القفل وشريط الإشعارات"
                        setShowBadge(false)
                        setSound(null, null)
                        enableVibration(false)
                    }
                    nm.createNotificationChannel(channel)
                }
            }
        }
    }

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var mediaSession: MediaSession
    private var wakeLock: PowerManager.WakeLock? = null
    private var wifiLock: WifiManager.WifiLock? = null
    private var isInForeground: Boolean = false
    private var lastSyncedPositionMs: Long = -1L
    private var lastSyncedDurationMs: Long = -1L
    private var lastMetadataKey: String = ""

    private val artworkCache = LruCache<Int, Bitmap>(4)

    private val audioController: AudioPlayerController
        get() = RaqeemAudioRuntime.getOrCreate(applicationContext)

    override fun onCreate() {
        super.onCreate()
        isServiceRunning = true
        ensureChannel(this)

        mediaSession = MediaSession(this, "RaqeemAudioStudioSession").apply {
            setCallback(object : MediaSession.Callback() {
                override fun onPlay() {
                    audioController.resume()
                }

                override fun onPause() {
                    audioController.pause()
                }

                override fun onSkipToNext() {
                    audioController.nextTrack()
                }

                override fun onSkipToPrevious() {
                    audioController.previousTrack()
                }

                override fun onFastForward() {
                    audioController.seekByDeltaMs(10_000L)
                }

                override fun onRewind() {
                    audioController.seekByDeltaMs(-10_000L)
                }

                override fun onSeekTo(pos: Long) {
                    audioController.seekTo(pos)
                }

                override fun onStop() {
                    audioController.stop()
                }
            })
            isActive = true
        }

        // Observe AudioPlayerController state + queue to update MediaSession, WakeLock/WifiLock, and Notification
        serviceScope.launch {
            combine(audioController.state, audioController.queue) { state, queue -> state to queue }
                .collect { (state, queue) ->
                    handleStateUpdate(state, queue, audioController.timeline.value)
                }
        }

        // Observe timeline for duration discovery & user seeks without spamming notifications
        serviceScope.launch {
            audioController.timeline.collect { timeline ->
                val state = audioController.state.value
                if (!state.isActive) return@collect
                val durationChanged = timeline.durationMs != lastSyncedDurationMs && timeline.durationMs > 0L
                val jumped = lastSyncedPositionMs >= 0L && abs(timeline.positionMs - lastSyncedPositionMs) > 3_500L
                if (durationChanged || jumped) {
                    updateMediaSessionState(state, audioController.queue.value, timeline)
                    if (durationChanged) {
                        val artRes = audioController.queue.value.currentTrack?.artworkRes
                            ?: R.drawable.img_raqeem_icon_clean
                        updateMediaSessionMetadata(state, timeline, artworkCache.get(artRes))
                    }
                }
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action ?: ACTION_START_OR_SYNC

        // Satisfy Android 12+/14+ startForegroundService 5-second contract immediately
        if (action == ACTION_START_OR_SYNC && !isInForeground) {
            val state = audioController.state.value
            val queue = audioController.queue.value
            val art = artworkCache.get(queue.currentTrack?.artworkRes ?: R.drawable.img_raqeem_icon_clean)
            enterForeground(buildMediaNotification(state, queue, art))
            if (!state.isActive) {
                teardownAndStopSelf()
                return START_NOT_STICKY
            }
        }

        when (action) {
            ACTION_TOGGLE_PLAY_PAUSE -> audioController.togglePauseResume()
            ACTION_NEXT -> audioController.nextTrack()
            ACTION_PREVIOUS -> audioController.previousTrack()
            ACTION_REWIND_10 -> audioController.seekByDeltaMs(-10_000L)
            ACTION_FORWARD_10 -> audioController.seekByDeltaMs(10_000L)
            ACTION_STOP -> {
                audioController.stop()
                teardownAndStopSelf()
            }
            ACTION_START_OR_SYNC -> {
                serviceScope.launch {
                    handleStateUpdate(
                        audioController.state.value,
                        audioController.queue.value,
                        audioController.timeline.value
                    )
                }
            }
        }
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onTaskRemoved(rootIntent: Intent?) {
        super.onTaskRemoved(rootIntent)
        val state = audioController.state.value
        // Keep playing/reconnecting when swiped from recents; cleanly exit only when paused/idle
        if (!state.isPlaying && !state.isBuffering && !state.isWaitingForNetwork) {
            audioController.stop()
            teardownAndStopSelf()
        }
    }

    private suspend fun handleStateUpdate(
        state: AudioPlaybackState,
        queue: AudioQueueState,
        timeline: AudioTimelineState
    ) {
        if (!state.isActive) {
            teardownAndStopSelf()
            return
        }

        val track = queue.currentTrack
        val artRes = track?.artworkRes ?: R.drawable.img_raqeem_icon_clean
        val artwork = loadScaledArtwork(artRes, track?.artworkUrl)

        mediaSession.isActive = true
        updateMediaSessionMetadata(state, timeline, artwork)
        updateMediaSessionState(state, queue, timeline)

        val notification = buildMediaNotification(state, queue, artwork)
        if (state.isPlaying || state.isBuffering || state.isWaitingForNetwork) {
            acquireLocks(needsNetwork = state.isOnlineStream || state.isWaitingForNetwork)
            if (isInForeground) {
                val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                nm?.notify(MEDIA_NOTIF_ID, notification)
            } else {
                enterForeground(notification)
            }
        } else if (state.isPaused) {
            releaseLocks()
            // Keep notification live without repeatedly detaching/re-promoting foreground on every
            // brief pause, preventing Android 12+ background FGS promotion failures on lockscreen resume.
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            nm?.notify(MEDIA_NOTIF_ID, notification)
        }
    }

    private fun updateMediaSessionMetadata(
        state: AudioPlaybackState,
        timeline: AudioTimelineState,
        artwork: Bitmap?
    ) {
        val metaKey = "${state.activeKey}|${state.titleAr}|${state.artistAr}|${timeline.durationMs}|${artwork != null}"
        if (metaKey == lastMetadataKey) return
        lastMetadataKey = metaKey
        lastSyncedDurationMs = timeline.durationMs

        val builder = MediaMetadata.Builder()
            .putString(MediaMetadata.METADATA_KEY_TITLE, state.titleAr.ifBlank { "رقيم — المشغّل الصوتي" })
            .putString(MediaMetadata.METADATA_KEY_ARTIST, state.artistAr.ifBlank { "تطبيق رقيم" })
            .putString(MediaMetadata.METADATA_KEY_ALBUM, "ستوديو رقيم الصوتي")
            .putLong(
                MediaMetadata.METADATA_KEY_DURATION,
                if (timeline.isLiveStream) -1L else timeline.durationMs
            )
        if (artwork != null) {
            builder.putBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART, artwork)
        }
        mediaSession.setMetadata(builder.build())
    }

    private fun updateMediaSessionState(
        state: AudioPlaybackState,
        queue: AudioQueueState,
        timeline: AudioTimelineState
    ) {
        lastSyncedPositionMs = timeline.positionMs
        val pbState = when {
            state.isWaitingForNetwork || state.isReconnecting -> PlaybackState.STATE_CONNECTING
            state.isBuffering -> PlaybackState.STATE_BUFFERING
            state.isPlaying -> PlaybackState.STATE_PLAYING
            state.isPaused -> PlaybackState.STATE_PAUSED
            else -> PlaybackState.STATE_STOPPED
        }
        var actions = PlaybackState.ACTION_PLAY or
            PlaybackState.ACTION_PAUSE or
            PlaybackState.ACTION_PLAY_PAUSE or
            PlaybackState.ACTION_STOP
        if (queue.tracks.size > 1) {
            actions = actions or PlaybackState.ACTION_SKIP_TO_NEXT or PlaybackState.ACTION_SKIP_TO_PREVIOUS
        }
        if (!timeline.isLiveStream && timeline.durationMs > 0L) {
            actions = actions or
                PlaybackState.ACTION_SEEK_TO or
                PlaybackState.ACTION_REWIND or
                PlaybackState.ACTION_FAST_FORWARD
        }
        val speed = if (state.isPlaying) state.playbackSpeed else 0f
        val playbackState = PlaybackState.Builder()
            .setActions(actions)
            .setState(pbState, timeline.positionMs, speed, SystemClock.elapsedRealtime())
            .build()
        mediaSession.setPlaybackState(playbackState)
    }

    private fun buildMediaNotification(
        state: AudioPlaybackState,
        queue: AudioQueueState,
        artwork: Bitmap?
    ): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(MainActivity.EXTRA_OPEN_AUDIO_STUDIO, true)
        }
        val contentPending = PendingIntent.getActivity(
            this,
            MEDIA_NOTIF_ID,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val prevPending = serviceActionPendingIntent(ACTION_PREVIOUS, 1)
        val togglePending = serviceActionPendingIntent(ACTION_TOGGLE_PLAY_PAUSE, 2)
        val nextPending = serviceActionPendingIntent(ACTION_NEXT, 3)
        val stopPending = serviceActionPendingIntent(ACTION_STOP, 4)

        val hasQueueControls = queue.tracks.size > 1

        val prevAction = Notification.Action.Builder(
            Icon.createWithResource(this, android.R.drawable.ic_media_previous),
            "السابق",
            prevPending
        ).build()

        val playPauseAction = Notification.Action.Builder(
            Icon.createWithResource(
                this,
                if (state.isPlaying || state.isBuffering || state.isWaitingForNetwork) android.R.drawable.ic_media_pause
                else android.R.drawable.ic_media_play
            ),
            if (state.isPlaying || state.isBuffering || state.isWaitingForNetwork) "إيقاف مؤقت" else "تشغيل",
            togglePending
        ).build()

        val nextAction = Notification.Action.Builder(
            Icon.createWithResource(this, android.R.drawable.ic_media_next),
            "التالي",
            nextPending
        ).build()

        val stopAction = Notification.Action.Builder(
            Icon.createWithResource(this, android.R.drawable.ic_menu_close_clear_cancel),
            "إغلاق",
            stopPending
        ).build()

        val title = state.titleAr.ifBlank { "ستوديو رقيم الصوتي" }
        val subtitle = when {
            state.isWaitingForNetwork -> "بانتظار عودة الاتصال بالإنترنت..."
            state.isReconnecting -> "جاري إعادة الاتصال تلقائياً..."
            state.isBuffering -> "جاري التحضير والتشغيل..."
            state.artistAr.isNotBlank() -> state.artistAr
            else -> "تطبيق رقيم"
        }

        val mediaStyle = Notification.MediaStyle()
            .setMediaSession(mediaSession.sessionToken)
            .apply {
                if (hasQueueControls) {
                    setShowActionsInCompactView(0, 1, 2)
                } else {
                    setShowActionsInCompactView(0, 1)
                }
            }

        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, MEDIA_CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }

        builder
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(subtitle)
            .setContentIntent(contentPending)
            .setDeleteIntent(stopPending)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setOngoing(state.isPlaying || state.isBuffering || state.isWaitingForNetwork)
            .setOnlyAlertOnce(true)
            .setStyle(mediaStyle)

        if (hasQueueControls) {
            builder
                .addAction(prevAction)
                .addAction(playPauseAction)
                .addAction(nextAction)
                .addAction(stopAction)
        } else {
            builder
                .addAction(playPauseAction)
                .addAction(stopAction)
        }

        if (artwork != null) {
            builder.setLargeIcon(artwork)
        }
        return builder.build()
    }

    private fun serviceActionPendingIntent(action: String, reqCode: Int): PendingIntent {
        val intent = Intent(this, RaqeemMediaService::class.java).apply { this.action = action }
        return PendingIntent.getService(
            this,
            MEDIA_NOTIF_ID + reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private val remoteArtworkCache = LruCache<String, Bitmap>(6)

    private suspend fun loadScaledArtwork(resId: Int, artworkUrl: String? = null): Bitmap? {
        if (!artworkUrl.isNullOrBlank()) {
            remoteArtworkCache.get(artworkUrl)?.let { return it }
            val fetched = withContext(Dispatchers.IO) {
                runCatching {
                    val bytes: ByteArray? = when {
                        artworkUrl.startsWith("file://") -> {
                            RaqeemSecurityGuard.resolveConfinedAppFile(applicationContext, artworkUrl)
                                ?.takeIf { it.length() <= RaqeemSecurityGuard.MAX_ARTWORK_BYTES }
                                ?.inputStream()
                                ?.use { RaqeemSecurityGuard.readBoundedBytes(it, RaqeemSecurityGuard.MAX_ARTWORK_BYTES) }
                        }
                        artworkUrl.startsWith("http://", ignoreCase = true) ||
                            artworkUrl.startsWith("https://", ignoreCase = true) -> {
                            val safeUrl = RaqeemSecurityGuard.validateSafeRemoteUrl(
                                rawUrl = artworkUrl,
                                allowHttpUpgrade = true
                            ) ?: return@runCatching null
                            com.example.data.remote.NetworkClients.init(applicationContext)
                            val req = okhttp3.Request.Builder().url(safeUrl).get().build()
                            com.example.data.remote.NetworkClients.okHttpClient.newCall(req).execute().use { resp ->
                                if (!resp.isSuccessful) return@use null
                                val body = resp.body ?: return@use null
                                if (body.contentLength() > RaqeemSecurityGuard.MAX_ARTWORK_BYTES) return@use null
                                body.byteStream().use { stream ->
                                    RaqeemSecurityGuard.readBoundedBytes(stream, RaqeemSecurityGuard.MAX_ARTWORK_BYTES)
                                }
                            }
                        }
                        else -> null
                    }
                    if (bytes == null || bytes.isEmpty()) return@runCatching null
                    val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
                    var sample = 1
                    while (opts.outWidth / sample > 256 || opts.outHeight / sample > 256) {
                        sample *= 2
                    }
                    val decodeOpts = BitmapFactory.Options().apply {
                        inSampleSize = sample
                        inPreferredConfig = Bitmap.Config.RGB_565
                    }
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOpts)
                }.getOrNull()
            }
            if (fetched != null) {
                remoteArtworkCache.put(artworkUrl, fetched)
                return fetched
            }
        }
        artworkCache.get(resId)?.let { return it }
        val decoded = withContext(Dispatchers.IO) {
            runCatching {
                val opts = BitmapFactory.Options().apply {
                    inJustDecodeBounds = true
                }
                BitmapFactory.decodeResource(resources, resId, opts)
                var sample = 1
                while (opts.outWidth / sample > 256 || opts.outHeight / sample > 256) {
                    sample *= 2
                }
                val decodeOpts = BitmapFactory.Options().apply {
                    inSampleSize = sample
                    inPreferredConfig = Bitmap.Config.RGB_565
                }
                BitmapFactory.decodeResource(resources, resId, decodeOpts)
            }.getOrNull()
        }
        if (decoded != null) {
            artworkCache.put(resId, decoded)
        }
        return decoded
    }

    private fun enterForeground(notification: Notification) {
        val fgsType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
        } else {
            0
        }
        runCatching {
            ServiceCompat.startForeground(this, MEDIA_NOTIF_ID, notification, fgsType)
            isInForeground = true
        }.onFailure {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            nm?.notify(MEDIA_NOTIF_ID, notification)
        }
    }

    private fun acquireLocks(needsNetwork: Boolean) {
        runCatching {
            val pm = getSystemService(Context.POWER_SERVICE) as? PowerManager
            if (pm != null) {
                if (wakeLock == null) {
                    wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "Raqeem:MediaPlaybackWakeLock").apply {
                        setReferenceCounted(false)
                    }
                }
                if (wakeLock?.isHeld != true) {
                    wakeLock?.acquire(WAKE_LOCK_TIMEOUT_MS)
                }
            }
        }
        if (needsNetwork) {
            runCatching {
                val wm = applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
                if (wm != null) {
                    if (wifiLock == null) {
                        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            WifiManager.WIFI_MODE_FULL_LOW_LATENCY
                        } else {
                            @Suppress("DEPRECATION")
                            WifiManager.WIFI_MODE_FULL_HIGH_PERF
                        }
                        wifiLock = wm.createWifiLock(mode, "Raqeem:MediaWifiLock").apply {
                            setReferenceCounted(false)
                        }
                    }
                    if (wifiLock?.isHeld != true) {
                        wifiLock?.acquire()
                    }
                }
            }
        }
    }

    private fun releaseLocks() {
        runCatching {
            if (wakeLock?.isHeld == true) wakeLock?.release()
        }
        runCatching {
            if (wifiLock?.isHeld == true) wifiLock?.release()
        }
    }

    private fun teardownAndStopSelf() {
        releaseLocks()
        runCatching { mediaSession.isActive = false }
        if (isInForeground) {
            runCatching {
                ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
            }
            isInForeground = false
        }
        isServiceRunning = false
        stopSelf()
    }

    override fun onDestroy() {
        isServiceRunning = false
        releaseLocks()
        artworkCache.evictAll()
        remoteArtworkCache.evictAll()
        runCatching {
            mediaSession.isActive = false
            mediaSession.release()
        }
        serviceScope.cancel()
        super.onDestroy()
    }
}
