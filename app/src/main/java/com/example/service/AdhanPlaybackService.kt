package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.seed.RaqeemStaticData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Foreground Adhan Audio Service:
 * - Plays offline-cached Muezzin Adhan MP3 (or bundled Hijaz-Maqam sanctuary chime if not cached yet)
 * - Mosque-safe: automatically respects Android Silent & Vibrate ringer modes (never blasts in a mosque)
 * - Holds a bounded PARTIAL_WAKE_LOCK (max 4 min) + AudioFocus so playback completes reliably with screen off
 * - Provides a one-tap "إيقاف الأذان" (Stop Adhan) action right in the lockscreen/shade notification
 */
class AdhanPlaybackService : Service() {

    companion object {
        const val ADHAN_LIVE_CHANNEL_ID = "raqeem_adhan_live_playback_channel"
        const val ACTION_PLAY_ADHAN = "com.example.action.PLAY_ADHAN"
        const val ACTION_STOP_ADHAN = "com.example.action.STOP_ADHAN"

        const val EXTRA_PRAYER_TITLE = "extra_prayer_title"
        const val EXTRA_CITY_NAME = "extra_city_name"
        const val EXTRA_MUEZZIN_ID = "extra_muezzin_id"
        const val EXTRA_ALARM_TYPE = "extra_alarm_type"

        const val ALARM_TYPE_ADHAN = "adhan"
        const val ALARM_TYPE_IMSAK = "imsak"
        const val ALARM_TYPE_SELF_TEST = "self_test"

        private const val FOREGROUND_NOTIF_ID = 2901
        private const val SILENT_FALLBACK_NOTIF_ID = 2902
        private const val MAX_ADHAN_DURATION_MS = 240_000L // Hard 4-minute battery-safety cap

        fun start(
            context: Context,
            prayerTitle: String,
            cityName: String,
            muezzinId: String,
            alarmType: String = ALARM_TYPE_ADHAN
        ): Boolean {
            val intent = Intent(context.applicationContext, AdhanPlaybackService::class.java).apply {
                action = ACTION_PLAY_ADHAN
                putExtra(EXTRA_PRAYER_TITLE, prayerTitle)
                putExtra(EXTRA_CITY_NAME, cityName)
                putExtra(EXTRA_MUEZZIN_ID, muezzinId)
                putExtra(EXTRA_ALARM_TYPE, alarmType)
            }
            return runCatching {
                ContextCompat.startForegroundService(context.applicationContext, intent)
                true
            }.getOrDefault(false)
        }

        fun stop(context: Context) {
            val intent = Intent(context.applicationContext, AdhanPlaybackService::class.java).apply {
                action = ACTION_STOP_ADHAN
            }
            runCatching { context.applicationContext.startService(intent) }
        }

        fun ensureLiveChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                if (nm.getNotificationChannel(ADHAN_LIVE_CHANNEL_ID) == null) {
                    val channel = NotificationChannel(
                        ADHAN_LIVE_CHANNEL_ID,
                        "تشغيل صوت الأذان المباشر",
                        NotificationManager.IMPORTANCE_HIGH
                    ).apply {
                        description = "إشعار تشغيل صوت الأذان مع زر الإيقاف الفوري"
                        setSound(null, null) // Audio is played cleanly by MediaPlayer — avoid double system beep
                        enableVibration(false)
                    }
                    nm.createNotificationChannel(channel)
                }
            }
        }
    }

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var mediaPlayer: MediaPlayer? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private var focusRequest: AudioFocusRequest? = null
    private var fadeInJob: Job? = null
    private var safetyTimeoutJob: Job? = null

    private val alarmAudioAttributes: AudioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_ALARM)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()

    private val focusChangeListener = AudioManager.OnAudioFocusChangeListener { focusChange ->
        if (focusChange == AudioManager.AUDIOFOCUS_LOSS || focusChange == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) {
            stopAndFinish()
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP_ADHAN) {
            stopAndFinish()
            return START_NOT_STICKY
        }

        val prayerTitle = intent?.getStringExtra(EXTRA_PRAYER_TITLE) ?: "الصلاة"
        val cityName = intent?.getStringExtra(EXTRA_CITY_NAME) ?: ""
        val muezzinId = intent?.getStringExtra(EXTRA_MUEZZIN_ID) ?: "alkafeel"
        val alarmType = intent?.getStringExtra(EXTRA_ALARM_TYPE) ?: ALARM_TYPE_ADHAN

        ensureLiveChannel(this)
        AdhanScheduler.ensureChannel(this)

        val muezzin = RaqeemStaticData.muezzins.firstOrNull { it.id == muezzinId }
        val ringerMode = (getSystemService(Context.AUDIO_SERVICE) as? AudioManager)?.ringerMode
            ?: AudioManager.RINGER_MODE_NORMAL

        // Always enter foreground immediately to satisfy Android 12+/14+ startForegroundService contract
        val liveNotif = buildLiveNotification(
            prayerTitle = prayerTitle,
            cityName = cityName,
            muezzinName = muezzin?.nameAr,
            alarmType = alarmType,
            isSilentMode = ringerMode != AudioManager.RINGER_MODE_NORMAL
        )
        runCatching {
            val fgsType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            } else {
                0
            }
            ServiceCompat.startForeground(this, FOREGROUND_NOTIF_ID, liveNotif, fgsType)
        }

        // Mosque-safe respect for Silent & Vibrate phone profiles
        if (ringerMode == AudioManager.RINGER_MODE_SILENT) {
            postQuietSummaryNotification(prayerTitle, cityName, alarmType, "الهاتف صامت — إشعار بدون صوت")
            stopAndFinish()
            return START_NOT_STICKY
        }
        if (ringerMode == AudioManager.RINGER_MODE_VIBRATE) {
            triggerGentleVibration()
            postQuietSummaryNotification(prayerTitle, cityName, alarmType, "الهاتف على الهزاز — تنبيه بالاهتزاز فقط")
            stopAndFinish()
            return START_NOT_STICKY
        }

        startAdhanPlayback(muezzinId = muezzinId, alarmType = alarmType)
        return START_NOT_STICKY
    }

    private fun startAdhanPlayback(muezzinId: String, alarmType: String) {
        releasePlaybackResources()
        acquireBoundedWakeLock()
        requestTransientAlarmFocus()

        val cachedFile = if (alarmType == ALARM_TYPE_ADHAN) {
            AdhanAudioCache.resolveOfflineAlarmFile(this, muezzinId)
        } else {
            null
        }

        val player = runCatching {
            MediaPlayer().apply {
                setAudioAttributes(alarmAudioAttributes)
                if (cachedFile != null) {
                    setDataSource(this@AdhanPlaybackService, Uri.fromFile(cachedFile))
                } else {
                    val rawUri = Uri.parse("android.resource://$packageName/${R.raw.raqeem_adhan_chime}")
                    setDataSource(this@AdhanPlaybackService, rawUri)
                }
            }
        }.getOrNull()

        if (player == null) {
            stopAndFinish()
            return
        }

        mediaPlayer = player
        player.setOnPreparedListener { mp ->
            runCatching {
                mp.setVolume(0.18f, 0.18f)
                mp.start()
            }.onFailure {
                stopAndFinish()
                return@setOnPreparedListener
            }

            // Gentle 1.5s fade-in so Fajr Adhan never startles the user
            fadeInJob?.cancel()
            fadeInJob = serviceScope.launch {
                val steps = 10
                for (step in 1..steps) {
                    delay(150L)
                    val v = 0.18f + (0.82f * step / steps)
                    runCatching { mp.setVolume(v, v) }
                }
            }

            safetyTimeoutJob?.cancel()
            safetyTimeoutJob = serviceScope.launch {
                delay(MAX_ADHAN_DURATION_MS)
                stopAndFinish()
            }
        }
        player.setOnCompletionListener {
            stopAndFinish()
        }
        player.setOnErrorListener { _, _, _ ->
            // If a cached MP3 failed to decode, fall back once to bundled offline chime
            if (cachedFile != null) {
                playBundledChimeFallback()
            } else {
                stopAndFinish()
            }
            true
        }

        runCatching { player.prepareAsync() }.onFailure {
            if (cachedFile != null) {
                playBundledChimeFallback()
            } else {
                stopAndFinish()
            }
        }
    }

    private fun playBundledChimeFallback() {
        releaseMediaPlayerOnly()
        val fallback = runCatching {
            MediaPlayer().apply {
                setAudioAttributes(alarmAudioAttributes)
                val rawUri = Uri.parse("android.resource://$packageName/${R.raw.raqeem_adhan_chime}")
                setDataSource(this@AdhanPlaybackService, rawUri)
                setOnPreparedListener { mp ->
                    runCatching {
                        mp.setVolume(0.85f, 0.85f)
                        mp.start()
                    }.onFailure { stopAndFinish() }
                }
                setOnCompletionListener { stopAndFinish() }
                setOnErrorListener { _, _, _ ->
                    stopAndFinish()
                    true
                }
                prepareAsync()
            }
        }.getOrNull()
        mediaPlayer = fallback
        if (fallback == null) stopAndFinish()
    }

    private fun buildLiveNotification(
        prayerTitle: String,
        cityName: String,
        muezzinName: String?,
        alarmType: String,
        isSilentMode: Boolean
    ): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPending = PendingIntent.getActivity(
            this,
            FOREGROUND_NOTIF_ID,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, AdhanPlaybackService::class.java).apply {
            action = ACTION_STOP_ADHAN
        }
        val stopPending = PendingIntent.getService(
            this,
            FOREGROUND_NOTIF_ID + 1,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val (title, body) = when (alarmType) {
            ALARM_TYPE_SELF_TEST -> "نجح اختبار منبه الأذان — رقيم" to
                "استيقظ النظام بدقة مع نغمة الأذان لمدينة $cityName."
            ALARM_TYPE_IMSAK -> "تنبيه الإمساك — شهر رمضان المبارك" to
                "تبقّت ١٠ دقائق على أذان الفجر في $cityName — تقبّل الله صيامكم."
            else -> {
                val sub = buildString {
                    if (!muezzinName.isNullOrBlank()) append(muezzinName)
                    if (cityName.isNotBlank()) {
                        if (isNotEmpty()) append(" • ")
                        append(cityName)
                    }
                    if (isEmpty()) append("حيّ على الصلاة — حيّ على الفلاح")
                }
                "حان الآن موعد أذان $prayerTitle" to sub
            }
        }

        val builder = NotificationCompat.Builder(this, ADHAN_LIVE_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(!isSilentMode)
            .setAutoCancel(true)
            .setContentIntent(contentPending)
            .setDeleteIntent(stopPending)

        if (!isSilentMode) {
            builder.addAction(
                android.R.drawable.ic_media_pause,
                "إيقاف الأذان",
                stopPending
            )
        }
        return builder.build()
    }

    private fun postQuietSummaryNotification(
        prayerTitle: String,
        cityName: String,
        alarmType: String,
        silentHint: String
    ) {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPending = PendingIntent.getActivity(
            this,
            SILENT_FALLBACK_NOTIF_ID,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val title = when (alarmType) {
            ALARM_TYPE_SELF_TEST -> "نجح اختبار منبه الأذان — رقيم"
            ALARM_TYPE_IMSAK -> "تنبيه الإمساك — شهر رمضان المبارك"
            else -> "حان الآن موعد أذان $prayerTitle"
        }
        val body = if (cityName.isNotBlank()) "$cityName • $silentHint" else silentHint
        val notif = NotificationCompat.Builder(this, ADHAN_LIVE_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setContentIntent(contentPending)
            .build()
        nm.notify(SILENT_FALLBACK_NOTIF_ID, notif)
    }

    private fun triggerGentleVibration() {
        runCatching {
            val pattern = longArrayOf(0, 320, 180, 320, 180, 420)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator?.vibrate(VibrationEffect.createWaveform(pattern, -1))
            } else {
                @Suppress("DEPRECATION")
                val v = getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    v?.vibrate(VibrationEffect.createWaveform(pattern, -1))
                } else {
                    @Suppress("DEPRECATION")
                    v?.vibrate(pattern, -1)
                }
            }
        }
    }

    private fun acquireBoundedWakeLock() {
        runCatching {
            val pm = getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return
            if (wakeLock == null) {
                wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "Raqeem:AdhanPlaybackWakeLock").apply {
                    setReferenceCounted(false)
                }
            }
            wakeLock?.acquire(MAX_ADHAN_DURATION_MS + 10_000L)
        }
    }

    private fun requestTransientAlarmFocus() {
        val am = getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val req = focusRequest ?: AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                    .setAudioAttributes(alarmAudioAttributes)
                    .setOnAudioFocusChangeListener(focusChangeListener)
                    .build()
                    .also { focusRequest = it }
                am.requestAudioFocus(req)
            } else {
                @Suppress("DEPRECATION")
                am.requestAudioFocus(
                    focusChangeListener,
                    AudioManager.STREAM_ALARM,
                    AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK
                )
            }
        }
    }

    private fun abandonAlarmFocus() {
        val am = getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                focusRequest?.let { am.abandonAudioFocusRequest(it) }
            } else {
                @Suppress("DEPRECATION")
                am.abandonAudioFocus(focusChangeListener)
            }
        }
    }

    private fun releaseMediaPlayerOnly() {
        fadeInJob?.cancel()
        fadeInJob = null
        val mp = mediaPlayer
        mediaPlayer = null
        if (mp != null) {
            runCatching { if (mp.isPlaying) mp.stop() }
            runCatching { mp.release() }
        }
    }

    private fun releasePlaybackResources() {
        safetyTimeoutJob?.cancel()
        safetyTimeoutJob = null
        releaseMediaPlayerOnly()
        abandonAlarmFocus()
        runCatching {
            if (wakeLock?.isHeld == true) wakeLock?.release()
        }
    }

    private fun stopAndFinish() {
        releasePlaybackResources()
        runCatching {
            ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        }
        stopSelf()
    }

    override fun onDestroy() {
        releasePlaybackResources()
        serviceScope.cancel()
        super.onDestroy()
    }
}
