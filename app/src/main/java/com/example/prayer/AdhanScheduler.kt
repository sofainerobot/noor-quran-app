package com.example.prayer

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar
import com.example.MainActivity

object AdhanScheduler {

    private data class PrayerSlot(val id: Int, val ar: String, val en: String, val hhmm: String)

    fun scheduleDailyAdhanAlerts(context: Context, result: PrayerTimesResult) {
        PrayerAlarmStore.saveTimes(context, result)
        // Guarantee the selected voice is on disk BEFORE prayer time.
        // Previously it was only downloaded when the user changed the
        // voice, so the default voice streamed 2-4MB from GitHub at
        // prayer time and died after a few buffered seconds on a weak
        // connection / screen-off. Download once, in background.
        Thread {
            runCatching {
                val voice = AdhanVoices.byId(
                    context.getSharedPreferences("adhan_prefs", Context.MODE_PRIVATE)
                        .getString("adhan_voice_id", null)
                )
                AdhanAudioStore.ensureDownloaded(context.applicationContext, voice)
            }
        }.start()
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        AdhanReceiver.ensureChannel(manager)

        // Arm the full week + watchdog from stored state.
        PrayerAlarmStore.restoreAll(context)
        val slots = listOf(
            PrayerSlot(201, "الفجر", "Fajr", result.fajr),
            PrayerSlot(202, "الظهر", "Dhuhr", result.dhuhr),
            PrayerSlot(203, "العصر", "Asr", result.asr),
            PrayerSlot(204, "المغرب", "Maghrib", result.maghrib),
            PrayerSlot(205, "العشاء", "Isha", result.isha)
        )

        for (slot in slots) {
            if (!PrayerAlarmStore.prayerAdhanEnabled(context, slot.id)) {
                cancelAdhanAlert(context, slot.id)
                continue
            }
            var clean = slot.hhmm.substringBefore(" ").trim()
            val parts = clean.split(":")
            if (parts.size < 2) continue
            val hour = parts[0].toIntOrNull() ?: continue
            val min = parts[1].toIntOrNull() ?: continue

            val target = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, min)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            if (target.timeInMillis <= System.currentTimeMillis()) {
                // Already passed today: arm tomorrow at tomorrow's
                // calculated time, not today's clock time repeated.
                val tomorrow = Calendar.getInstance().apply {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
                PrayerAlarmStore.computeForDate(context, tomorrow)?.let { t ->
                    val tomorrowTime = when (slot.id) {
                        201 -> t.fajr
                        202 -> t.dhuhr
                        203 -> t.asr
                        204 -> t.maghrib
                        205 -> t.isha
                        else -> clean
                    }.substringBefore(" ").trim()
                    val tp = tomorrowTime.split(":")
                    val th = tp.getOrNull(0)?.toIntOrNull()
                    val tm = tp.getOrNull(1)?.toIntOrNull()
                    if (th != null && tm != null) {
                        clean = tomorrowTime
                        target.set(Calendar.HOUR_OF_DAY, th)
                        target.set(Calendar.MINUTE, tm)
                    }
                }
                target.add(Calendar.DAY_OF_YEAR, 1)
            }
            arm(context, slot.id, slot.ar, slot.en, clean, target.timeInMillis)
        }
    }

    /** Called by the receiver when a prayer fires: same prayer, tomorrow,
     *  at tomorrow's calculated time (not today's clock time repeated). */
    fun rescheduleTomorrow(context: Context, fired: Intent) {
        val id = fired.getIntExtra(AdhanReceiver.EXTRA_NOTIF_ID, -1)
        var time = fired.getStringExtra(AdhanReceiver.EXTRA_PRAYER_TIME) ?: return
        val tomorrow = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }
        PrayerAlarmStore.computeForDate(context, tomorrow)?.let { t ->
            time = when (id) {
                201 -> t.fajr
                202 -> t.dhuhr
                203 -> t.asr
                204 -> t.maghrib
                205 -> t.isha
                else -> time
            }
        }
        if (id < 0) return
        val parts = time.split(":")
        if (parts.size < 2) return
        val hour = parts[0].toIntOrNull() ?: return
        val min = parts[1].toIntOrNull() ?: return
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, min)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_YEAR, 1)
        }
        arm(
            context,
            id,
            fired.getStringExtra(AdhanReceiver.EXTRA_PRAYER_AR) ?: "الصلاة",
            fired.getStringExtra(AdhanReceiver.EXTRA_PRAYER_EN) ?: "Prayer",
            time,
            target.timeInMillis
        )
    }

    /** Test alarm in 1 minute through the exact same path as a prayer. */
    fun scheduleTestInOneMinute(context: Context) {
        val at = System.currentTimeMillis() + 60_000L
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AdhanReceiver::class.java).apply {
            putExtra(AdhanReceiver.EXTRA_PRAYER_AR, "اختبار الأذان")
            putExtra(AdhanReceiver.EXTRA_PRAYER_EN, "Adhan test")
            putExtra(AdhanReceiver.EXTRA_PRAYER_TIME, "")
            putExtra(AdhanReceiver.EXTRA_NOTIF_ID, 999)
            putExtra(AdhanReceiver.EXTRA_TEST, true)
        }
        val pending = PendingIntent.getBroadcast(
            context, 9999, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val showPending = PendingIntent.getActivity(
            context, 999 + 900,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        runCatching {
            alarmManager.setAlarmClock(AlarmManager.AlarmClockInfo(at, showPending), pending)
        }.onFailure { e -> AdhanDiagnostics.error(context, "test schedule: ${e.message}") }
        AdhanDiagnostics.scheduled(context, "اختبار الأذان", at)
    }

    fun arm(context: Context, id: Int, ar: String, en: String, time: String, atMillis: Long, requestCode: Int = id) {
        AdhanDiagnostics.scheduled(context, ar, atMillis)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AdhanReceiver::class.java).apply {
            putExtra(AdhanReceiver.EXTRA_PRAYER_AR, ar)
            putExtra(AdhanReceiver.EXTRA_PRAYER_EN, en)
            putExtra(AdhanReceiver.EXTRA_PRAYER_TIME, time)
            putExtra(AdhanReceiver.EXTRA_NOTIF_ID, id)
        }
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        // setAlarmClock is the strongest scheduling class Android offers:
        // never deferred by Doze or OEM battery savers (Tecno/HiOS killed
        // the plain exact alarms), shows in the system alarm UI, and
        // grants the foreground-service start exemption Android 12+
        // requires for playing the adhan from the background.
        val showPending = PendingIntent.getActivity(
            context,
            id + 900,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        runCatching {
            alarmManager.setAlarmClock(AlarmManager.AlarmClockInfo(atMillis, showPending), pending)
        }.onFailure {
            val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
                alarmManager.canScheduleExactAlarms()
            runCatching {
                if (canExact) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, pending)
                } else {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, pending)
                }
            }.onFailure {
                runCatching {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, pending)
                }
            }
        }
    }

    /**
     * Rollover alarm for the persistent countdown: fires just after the
     * target prayer so the notification switches to the following prayer
     * even when the app process is dead. Without it the system
     * chronometer kept counting past zero (-01:07, -02:00, ...).
     */
    fun scheduleCountdownRefresh(context: Context, targetEpochMs: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AdhanReceiver::class.java).apply {
            action = AdhanReceiver.ACTION_COUNTDOWN_REFRESH
        }
        val pending = PendingIntent.getBroadcast(
            context,
            206,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        // Wake at prayer rollover, and at least every 5 minutes as a
        // watchdog: if the user/OEM dismissed the ongoing notification,
        // the refresh re-posts it so it returns within 5 minutes.
        val at = minOf(targetEpochMs + 1_500L, System.currentTimeMillis() + 2 * 60 * 1000L)
        armRollover(context, alarmManager, pending, at)
    }

    /** Backup restore 30s after a dismissal (immediate re-post is primary). */
    fun scheduleCountdownRestore(context: Context) {
        if (!PrayerAlarmStore.countdownEnabled(context)) return
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AdhanReceiver::class.java).apply {
            action = AdhanReceiver.ACTION_COUNTDOWN_REFRESH
        }
        val pending = PendingIntent.getBroadcast(
            context, 207, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val at = System.currentTimeMillis() + 30 * 1000L
        armRollover(context, alarmManager, pending, at)
    }

    /**
     * Rollover via setAlarmClock: exact alarms were deferred/killed by
     * OEM battery savers, leaving the countdown stale on Fajr until
     * the app was opened. AlarmClock is never deferred.
     */
    private fun armRollover(
        context: Context,
        alarmManager: AlarmManager,
        pending: PendingIntent,
        at: Long
    ) {
        val showPending = PendingIntent.getActivity(
            context,
            209,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        runCatching {
            alarmManager.setAlarmClock(AlarmManager.AlarmClockInfo(at, showPending), pending)
        }.onFailure {
            val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
                alarmManager.canScheduleExactAlarms()
            runCatching {
                if (canExact) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
                } else {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
                }
            }.onFailure {
                runCatching {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
                }
            }
        }
    }

    /**
     * Independent watchdog: re-arms everything every 15 minutes even
     * when the countdown notification is OFF. Before this, the only
     * self-healing alarm was tied to the countdown, so with it off a
     * single OEM-dropped alarm meant silence until the app was opened.
     */
    fun scheduleWatchdog(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AdhanReceiver::class.java).apply {
            action = AdhanReceiver.ACTION_WATCHDOG
        }
        val pending = PendingIntent.getBroadcast(
            context, 208, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val at = System.currentTimeMillis() + 15 * 60 * 1000L
        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            alarmManager.canScheduleExactAlarms()
        runCatching {
            if (canExact) alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
            else alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
        }.onFailure {
            runCatching { alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending) }
        }
    }

    /** Request code for the multi-day arming (dayOffset 0..6). */
    fun weekRequestCode(prayerId: Int, dayOffset: Int): Int =
        3000 + dayOffset * 10 + (prayerId - 201)

    fun cancelCountdownRefresh(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AdhanReceiver::class.java).apply {
            action = AdhanReceiver.ACTION_COUNTDOWN_REFRESH
        }
        val pending = PendingIntent.getBroadcast(
            context, 206, intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pending != null) {
            alarmManager.cancel(pending)
            pending.cancel()
        }
        val restore = PendingIntent.getBroadcast(
            context, 207, intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (restore != null) {
            alarmManager.cancel(restore)
            restore.cancel()
        }
    }

    fun cancelAdhanAlert(context: Context, id: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AdhanReceiver::class.java)
        for (code in listOf(id) + (0..6).map { weekRequestCode(id, it) }) {
            val pending = PendingIntent.getBroadcast(
                context, code, intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pending != null) {
                alarmManager.cancel(pending)
                pending.cancel()
            }
        }
    }

    fun cancelAllAdhanAlerts(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        for (id in 201..205) cancelAdhanAlert(context, id)
    }
}
