package com.example.prayer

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
import android.media.RingtoneManager
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R

/**
 * Plays the full selected adhan at prayer time. A foreground service keeps
 * playback alive for the whole recording; the notification carries a stop
 * button. Uses the downloaded copy when present, streams otherwise, and
 * falls back to the system notification tone if both fail.
 */
class AdhanPlaybackService : Service() {

    private var player: MediaPlayer? = null
    private val handler = android.os.Handler(android.os.Looper.getMainLooper())
    private var prepareTimeout: Runnable? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private var audioManager: AudioManager? = null
    private var focusRequest: AudioFocusRequest? = null
    private var playingNotifId: Int = -1
    private var fallbackTried = false
    @Volatile private var pausedForFocus = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopPlayback()
            releaseWakeAndFocus()
            stopSelf()
            return START_NOT_STICKY
        }

        // Handshake stamp for the receiver's silent-block fallback.
        getSharedPreferences("adhan_prefs", Context.MODE_PRIVATE).edit()
            .putLong("adhan_service_started_ms", System.currentTimeMillis()).commit()
        val prayerAr = intent?.getStringExtra(AdhanReceiver.EXTRA_PRAYER_AR) ?: "الصلاة"
        val prayerEn = intent?.getStringExtra(AdhanReceiver.EXTRA_PRAYER_EN) ?: "Prayer"
        val prayerTime = intent?.getStringExtra(AdhanReceiver.EXTRA_PRAYER_TIME) ?: ""
        val notifId = intent?.getIntExtra(AdhanReceiver.EXTRA_NOTIF_ID, 1001) ?: 1001

        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        AdhanReceiver.ensureChannel(manager)

        val launchPending = PendingIntent.getActivity(
            this,
            notifId,
            Intent(this, AdhanActivity::class.java).apply {
                this.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(AdhanReceiver.EXTRA_PRAYER_AR, prayerAr)
                putExtra(AdhanReceiver.EXTRA_PRAYER_EN, prayerEn)
                putExtra(AdhanReceiver.EXTRA_PRAYER_TIME, prayerTime)
                putExtra(AdhanReceiver.EXTRA_NOTIF_ID, notifId)
                putExtra(AdhanReceiver.EXTRA_CLAIMED, true)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val stopPending = PendingIntent.getService(
            this,
            notifId + 500,
            Intent(this, AdhanPlaybackService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, AdhanReceiver.CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(if (PrayerAlarmStore.isArabicUi(this)) "حان وقت صلاة $prayerAr" else "Time for $prayerEn prayer")
            .setContentText(if (PrayerAlarmStore.isArabicUi(this)) "حيّ على الصلاة — $prayerTime" else "Come to prayer — $prayerTime")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setContentIntent(launchPending)
            // Heads-up banner from the top with a stop button: high
            // priority + vibration + full-screen intent (not silent).
            .setVibrate(longArrayOf(0, 400, 200, 400))
            .setFullScreenIntent(launchPending, true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .addAction(0, if (PrayerAlarmStore.isArabicUi(this)) "إيقاف الأذان" else "Stop adhan", stopPending)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                notifId,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            )
        } else {
            startForeground(notifId, notification)
        }

        // Duplicate trigger for the prayer already playing: ignore it.
        // Restarting here cut the adhan and replayed from zero.
        if (player != null && playingNotifId == notifId) return START_NOT_STICKY
        val isTest = intent?.getBooleanExtra(AdhanReceiver.EXTRA_TEST, false) == true
        val alreadyClaimed = intent?.getBooleanExtra(AdhanReceiver.EXTRA_CLAIMED, false) == true
        if (!isTest && !alreadyClaimed && !AdhanIdempotency.claim(this, notifId)) {
            stopSelf()
            return START_NOT_STICKY
        }
        playingNotifId = notifId
        fallbackTried = false
        acquireWakeLock()
        requestAudioFocus()
        playSelectedAdhan()
        return START_NOT_STICKY
    }

    private fun playSelectedAdhan() {
        stopPlayback()
        val prefs = getSharedPreferences("adhan_prefs", Context.MODE_PRIVATE)
        val voice = AdhanVoices.byId(prefs.getString("adhan_voice_id", null))
        val local = AdhanAudioStore.localFile(this, voice)
        if (!AdhanAudioStore.isDownloaded(this, voice)) {
            // No internet dependency at prayer time: the bundled full
            // adhan plays offline, phone/app closed. Streaming the
            // selected voice here died on weak/no connection.
            playFallbackTone()
            return
        }
        val source = local.absolutePath

        val mp = MediaPlayer()
        player = mp
        runCatching {
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            mp.setWakeMode(applicationContext, PowerManager.PARTIAL_WAKE_LOCK)
            val volume = PrayerAlarmStore.adhanVolume(this)
            mp.setVolume(volume, volume)
            mp.setDataSource(source)
            mp.setOnPreparedListener {
                prepareTimeout?.let { r -> handler.removeCallbacks(r) }
                AdhanDiagnostics.raiseAlarmVolume(this)
                it.start()
                AdhanDiagnostics.played(this, voice.nameAr)
            }
            mp.setOnCompletionListener {
                stopPlayback()
                stopSelf()
            }
            mp.setOnErrorListener { _, _, _ ->
                if (!fallbackTried) { fallbackTried = true; playFallbackTone() }
                true
            }
            // Streaming on a weak connection can hang in prepare forever
            // with no sound at all: fall back to the bundled recording.
            val timeout = Runnable { playFallbackTone() }
            prepareTimeout = timeout
            handler.postDelayed(timeout, 8_000L)
            mp.prepareAsync()
        }.onFailure { AdhanDiagnostics.error(this, "service: ${it.message}"); playFallbackTone() }
    }

    private fun playFallbackTone() {
        runCatching {
            stopPlayback()
            // Bundled FULL adhan (257s, works offline) — never the
            // 12-20s picker preview, which cut prayer-time playback
            // short whenever streaming failed. System tone only if
            // even the bundled file fails.
            val bundled = runCatching {
                val voice = AdhanVoices.byId(
                    getSharedPreferences("adhan_prefs", Context.MODE_PRIVATE)
                        .getString("adhan_voice_id", null)
                )
                // Direct R reference: getIdentifier-only resources are
                // stripped by R8 resource shrinking (verified in APK).
                android.net.Uri.parse(
                    "android.resource://$packageName/" + R.raw.adhan_full_alafasy
                )
            }.getOrNull()
            val uri = bundled ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val mp = MediaPlayer()
            player = mp
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            mp.setWakeMode(applicationContext, PowerManager.PARTIAL_WAKE_LOCK)
            val volume = PrayerAlarmStore.adhanVolume(this)
            mp.setVolume(volume, volume)
            mp.setDataSource(this, uri)
            mp.setOnPreparedListener {
                AdhanDiagnostics.raiseAlarmVolume(this)
                it.start()
                AdhanDiagnostics.played(this, "bundled")
            }
            mp.setOnCompletionListener {
                stopPlayback()
                stopSelf()
            }
            mp.prepareAsync()
        }.onFailure {
            stopSelf()
        }
    }

    private fun stopPlayback() {
        prepareTimeout?.let { handler.removeCallbacks(it) }
        prepareTimeout = null
        runCatching { player?.stop() }
        runCatching { player?.release() }
        player = null
    }

    private fun acquireWakeLock() {
        runCatching {
            val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
            wakeLock?.release()
            wakeLock = pm.newWakeLock(
                PowerManager.PARTIAL_WAKE_LOCK, "NoorQuran:AdhanPlayback"
            ).apply {
                setReferenceCounted(false)
                // Full adhan is under 5 minutes; 10 is a hard ceiling
                // so a stuck player can never drain the battery.
                acquire(10 * 60 * 1000L)
            }
        }
    }

    private fun requestAudioFocus() {
        runCatching {
            val am = getSystemService(Context.AUDIO_SERVICE) as AudioManager
            audioManager = am
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()
            val listener = AudioManager.OnAudioFocusChangeListener { change ->
                when (change) {
                    AudioManager.AUDIOFOCUS_LOSS_TRANSIENT,
                    AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                        // e.g. a call: pause, resume when focus returns.
                        if (player?.isPlaying == true) {
                            pausedForFocus = true
                            runCatching { player?.pause() }
                        }
                    }
                    AudioManager.AUDIOFOCUS_GAIN -> {
                        if (pausedForFocus) {
                            pausedForFocus = false
                            runCatching { player?.start() }
                        }
                    }
                    // AUDIOFOCUS_LOSS (permanent): an alarm keeps
                    // playing; the user stops it with إيقاف الأذان.
                }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val req = AudioFocusRequest.Builder(
                    AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_EXCLUSIVE
                ).setAudioAttributes(attrs)
                    .setOnAudioFocusChangeListener(listener)
                    .setWillPauseWhenDucked(false)
                    .build()
                focusRequest = req
                am.requestAudioFocus(req)
            } else {
                @Suppress("DEPRECATION")
                am.requestAudioFocus(
                    listener, AudioManager.STREAM_ALARM,
                    AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_EXCLUSIVE
                )
            }
        }
    }

    private fun releaseWakeAndFocus() {
        runCatching { if (wakeLock?.isHeld == true) wakeLock?.release() }
        wakeLock = null
        runCatching {
            val am = audioManager
            val req = focusRequest
            if (am != null && req != null &&
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
            ) am.abandonAudioFocusRequest(req)
        }
        focusRequest = null
    }

    /** Swiping the app away must not stop the adhan. */
    override fun onTaskRemoved(rootIntent: Intent?) {
        // Keep playing: foreground service + wake lock own playback,
        // not the activity/task.
    }

    override fun onDestroy() {
        stopPlayback()
        releaseWakeAndFocus()
        super.onDestroy()
    }

    companion object {
        const val ACTION_STOP = "com.example.prayer.STOP_ADHAN"

        /** User-pressed practical test: plays the real adhan now,
         *  bypassing idempotency, with the stop notification. */
        fun startTest(context: Context) {
            val intent = Intent(context, AdhanPlaybackService::class.java).apply {
                putExtra(AdhanReceiver.EXTRA_PRAYER_AR, "اختبار الأذان")
                putExtra(AdhanReceiver.EXTRA_PRAYER_EN, "Adhan test")
                putExtra(AdhanReceiver.EXTRA_PRAYER_TIME, "")
                putExtra(AdhanReceiver.EXTRA_NOTIF_ID, 299)
                putExtra(AdhanReceiver.EXTRA_TEST, true)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun start(context: Context, source: Intent) {
            val intent = Intent(context, AdhanPlaybackService::class.java).apply {
                putExtra(AdhanReceiver.EXTRA_PRAYER_AR, source.getStringExtra(AdhanReceiver.EXTRA_PRAYER_AR))
                putExtra(AdhanReceiver.EXTRA_PRAYER_EN, source.getStringExtra(AdhanReceiver.EXTRA_PRAYER_EN))
                putExtra(AdhanReceiver.EXTRA_PRAYER_TIME, source.getStringExtra(AdhanReceiver.EXTRA_PRAYER_TIME))
                putExtra(AdhanReceiver.EXTRA_NOTIF_ID, source.getIntExtra(AdhanReceiver.EXTRA_NOTIF_ID, 1001))
                putExtra(AdhanReceiver.EXTRA_TEST, source.getBooleanExtra(AdhanReceiver.EXTRA_TEST, false))
                putExtra(AdhanReceiver.EXTRA_CLAIMED, source.getBooleanExtra(AdhanReceiver.EXTRA_CLAIMED, false))
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
    }
}
