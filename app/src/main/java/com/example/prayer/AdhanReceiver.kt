package com.example.prayer

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R

class AdhanReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ACTION_COUNTDOWN_DISMISSED) {
            // سفيان 2026-12-21: clear-all / manual swipe must NOT remove
            // the prayer notification for good — re-post it IMMEDIATELY.
            // The only permanent off switch is the in-app toggle:
            // refreshCountdown() checks countdownEnabled() and stays
            // silent when the user turned it off inside the app.
            PrayerAlarmStore.refreshCountdown(context)
            // Backup restore in case the immediate re-post was dropped
            // by the OEM shade while the clear-all animation ran.
            AdhanScheduler.scheduleCountdownRestore(context)
            return
        }
        if (intent.action == ACTION_WATCHDOG) {
            PrayerAlarmStore.restoreAll(context)
            return
        }
        if (intent.action == ACTION_STOP_ADHAN) {
            AdhanDirectPlayer.stop()
            runCatching {
                context.stopService(Intent(context, AdhanPlaybackService::class.java))
            }
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.cancel(intent.getIntExtra(EXTRA_NOTIF_ID, 1001))
            return
        }
        if (intent.action == ACTION_COUNTDOWN_REFRESH) {
            // Watchdog while app/phone closed: re-arm adhan alarms too,
            // not only the countdown, so a killed alarm self-heals.
            PrayerAlarmStore.restoreAll(context)
            return
        }
        val prayerNameAr = intent.getStringExtra(EXTRA_PRAYER_AR) ?: "الصلاة"
        val prayerNameEn = intent.getStringExtra(EXTRA_PRAYER_EN) ?: "Prayer"
        val prayerTime = intent.getStringExtra(EXTRA_PRAYER_TIME) ?: ""
        val notifId = intent.getIntExtra(EXTRA_NOTIF_ID, 1001)
        val isTest = intent.getBooleanExtra(EXTRA_TEST, false)
        AdhanDiagnostics.fired(context, prayerNameAr)

        // Re-arm the whole week FIRST, before any enabled check:
        // returning early used to kill the alarm chain permanently.
        if (!isTest) PrayerAlarmStore.restoreAll(context)
        PrayerAlarmStore.refreshCountdown(context)
        if (!isTest && !PrayerAlarmStore.adhanEnabled(context)) return
        if (!isTest && !PrayerAlarmStore.prayerAdhanEnabled(context, notifId)) return

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        ensureChannel(manager)

        val launchIntent = Intent(context, AdhanActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_PRAYER_AR, prayerNameAr)
            putExtra(EXTRA_PRAYER_EN, prayerNameEn)
            putExtra(EXTRA_PRAYER_TIME, prayerTime)
            putExtra(EXTRA_NOTIF_ID, notifId)
            putExtra(EXTRA_TEST, isTest)
            putExtra(EXTRA_CLAIMED, true)
        }
        val pending = PendingIntent.getActivity(
            context,
            notifId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val soundEnabled = context
            .getSharedPreferences("adhan_prefs", Context.MODE_PRIVATE)
            .getBoolean("adhan_sound_enabled", true)

        if (soundEnabled) {
            // Claim here so the service and the direct fallback can
            // never both play; duplicates from the 7-day arming stop.
            if (!isTest && !AdhanIdempotency.claim(context, notifId)) return
            val triggerMs = System.currentTimeMillis()
            val pendingResult = goAsync()
            val claimed = Intent(intent).putExtra(EXTRA_CLAIMED, true)
            runCatching { AdhanPlaybackService.start(context, claimed) }
            // HiOS/Tecno can silently block a background FGS start:
            // startForegroundService() "succeeds" yet the service
            // never runs, which was total silence. Handshake: the
            // service stamps its start; if no stamp within 4s, play
            // the bundled adhan directly from this receiver.
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                val startedMs = context
                    .getSharedPreferences("adhan_prefs", Context.MODE_PRIVATE)
                    .getLong("adhan_service_started_ms", 0L)
                if (startedMs >= triggerMs) {
                    runCatching { pendingResult.finish() }
                } else {
                    AdhanDirectPlayer.playBundled(context, pendingResult)
                }
            }, 4_000L)
            // fall through: post the visible notification immediately
        }

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(if (PrayerAlarmStore.isArabicUi(context)) "حان وقت صلاة $prayerNameAr" else "Time for $prayerNameEn prayer")
            .setContentText(if (PrayerAlarmStore.isArabicUi(context)) "حيّ على الصلاة — $prayerTime" else "Come to prayer — $prayerTime")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setVibrate(longArrayOf(0, 400, 200, 400))
            .setFullScreenIntent(pending, true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(pending)
            .addAction(
                0,
                if (PrayerAlarmStore.isArabicUi(context)) "إيقاف الأذان" else "Stop adhan",
                PendingIntent.getBroadcast(
                    context, notifId + 700,
                    Intent(context, AdhanReceiver::class.java)
                        .setAction(ACTION_STOP_ADHAN)
                        .putExtra(EXTRA_NOTIF_ID, notifId),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )

        manager.notify(notifId, builder.build())
    }

    companion object {
        const val CHANNEL_ID = "adhan_prayer_channel_v2"
        const val ACTION_COUNTDOWN_REFRESH = "com.example.prayer.COUNTDOWN_REFRESH"
        const val ACTION_COUNTDOWN_DISMISSED = "com.example.prayer.COUNTDOWN_DISMISSED"
        const val ACTION_WATCHDOG = "com.example.prayer.ADHAN_WATCHDOG"
        const val ACTION_STOP_ADHAN = "com.example.prayer.STOP_ADHAN_DIRECT"
        const val EXTRA_CLAIMED = "adhan_claimed"
        const val EXTRA_PRAYER_AR = "prayer_ar"
        const val EXTRA_PRAYER_EN = "prayer_en"
        const val EXTRA_PRAYER_TIME = "prayer_time"
        const val EXTRA_NOTIF_ID = "notif_id"
        const val EXTRA_TEST = "adhan_test"

        fun ensureChannel(manager: NotificationManager) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Adhan & Prayer Reminders",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Notifications at the start of daily Islamic prayer times"
                    // The adhan itself is played by AdhanPlaybackService;
                    // the channel stays silent so no default tone overlaps it.
                    setSound(null, AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .build())
                    enableVibration(true)
                    // Bypass Do Not Disturb when the user granted it.
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) setBypassDnd(true)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }
}
