package com.example.prayer

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R

/**
 * «وضع الحماية» keep-alive foreground service, the same approach working
 * adhan apps offer: a permanent low-importance notification keeps the
 * process resident so HiOS/Phone Master cannot freeze the app between
 * prayers. A frozen app never receives its alarm broadcast — that is
 * why the adhan was silent while other (allowed/kept-alive) apps rang.
 */
class PrayerKeepAliveService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ID,
                    "Adhan protection",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Keeps the adhan alarms alive in the background"
                    setSound(null, null)
                    enableVibration(false)
                    setShowBadge(false)
                }
            )
        }
        val arabic = PrayerAlarmStore.isArabicUi(this)
        val next = PrayerAlarmStore.nextSlot(this)
        val text = if (next != null) {
            if (arabic) "الصلاة القادمة: ${next.first.ar} • ${next.first.hhmm}"
            else "Next prayer: ${next.first.en} • ${next.first.hhmm}"
        } else {
            if (arabic) "منبهات الأذان مفعّلة" else "Adhan alarms are armed"
        }
        val pending = PendingIntent.getActivity(
            this, NOTIFICATION_ID,
            Intent(this, MainActivity::class.java).apply {
                this.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(if (arabic) "نور القرآن — وضع حماية الأذان" else "Noor Quran — adhan protection")
            .setContentText(text)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setOngoing(true)
            .setSilent(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(pending)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .build()
        runCatching {
            if (Build.VERSION.SDK_INT >= 34) {
                startForeground(
                    NOTIFICATION_ID, notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
                )
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
        }.onFailure { e ->
            AdhanDiagnostics.error(this, "keepalive: ${e.message}")
            stopSelf()
            return START_NOT_STICKY
        }
        return START_STICKY
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        // Swiping the app away must not kill adhan protection.
        if (PrayerAlarmStore.keepAliveEnabled(this)) start(this)
    }

    companion object {
        const val CHANNEL_ID = "adhan_keepalive_channel"
        const val NOTIFICATION_ID = 9044
        const val ACTION_STOP = "com.example.prayer.STOP_KEEPALIVE"

        fun start(context: Context) {
            runCatching {
                val intent = Intent(context, PrayerKeepAliveService::class.java)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(intent)
                } else {
                    context.startService(intent)
                }
            }.onFailure { e ->
                AdhanDiagnostics.error(context, "keepalive start: ${e.message}")
            }
        }

        fun stop(context: Context) {
            runCatching {
                context.startService(
                    Intent(context, PrayerKeepAliveService::class.java).setAction(ACTION_STOP)
                )
            }
            runCatching { context.stopService(Intent(context, PrayerKeepAliveService::class.java)) }
        }
    }
}
