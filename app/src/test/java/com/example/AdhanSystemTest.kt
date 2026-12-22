package com.example

import android.app.AlarmManager
import android.content.Context
import com.example.prayer.AdhanIdempotency
import com.example.prayer.AdhanScheduler
import com.example.prayer.PrayerAlarmStore
import com.example.prayer.PrayerTimesResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows

/**
 * Adhan system: per-prayer switches, volume, scheduling of enabled
 * prayers only, duplicate protection. Real sound output cannot be
 * verified in this environment — that stays a device check.
 */
@RunWith(RobolectricTestRunner::class)
class AdhanSystemTest {

    private val context: Context get() = RuntimeEnvironment.getApplication()

    private fun result() = PrayerTimesResult(
        fajr = "06:21", sunrise = "07:52", dhuhr = "12:43",
        asr = "15:14", maghrib = "17:32", isha = "19:00",
        hijriDateAr = "", hijriDateEn = "", gregorianDate = "",
        cityLabel = "بغلية", isFromApi = false
    )

    @Test
    fun perPrayerSwitches_defaultOnAndPersist() {
        for (id in 201..205) {
            assertTrue(PrayerAlarmStore.prayerAdhanEnabled(context, id))
        }
        PrayerAlarmStore.setPrayerAdhanEnabled(context, 203, false)
        assertFalse(PrayerAlarmStore.prayerAdhanEnabled(context, 203))
        assertTrue(PrayerAlarmStore.prayerAdhanEnabled(context, 201))
        PrayerAlarmStore.setPrayerAdhanEnabled(context, 203, true)
        assertTrue(PrayerAlarmStore.prayerAdhanEnabled(context, 203))
    }

    @Test
    fun volume_defaultsFullAndClamps() {
        assertEquals(1f, PrayerAlarmStore.adhanVolume(context), 0.001f)
        PrayerAlarmStore.setAdhanVolume(context, 0.4f)
        assertEquals(0.4f, PrayerAlarmStore.adhanVolume(context), 0.001f)
        PrayerAlarmStore.setAdhanVolume(context, 5f)
        assertEquals(1f, PrayerAlarmStore.adhanVolume(context), 0.001f)
        PrayerAlarmStore.setAdhanVolume(context, -1f)
        assertEquals(0f, PrayerAlarmStore.adhanVolume(context), 0.001f)
    }

    @Test
    fun schedule_armsEnabledPrayersOnly() {
        PrayerAlarmStore.setPrayerAdhanEnabled(context, 204, false)
        AdhanScheduler.cancelAllAdhanAlerts(context)
        AdhanScheduler.cancelCountdownRefresh(context)
        AdhanScheduler.scheduleDailyAdhanAlerts(context, result())
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val scheduled = Shadows.shadowOf(am).scheduledAlarms
        val armedIds = scheduled.mapNotNull { alarm ->
            Shadows.shadowOf(alarm.operation).savedIntent
                ?.getIntExtra(com.example.prayer.AdhanReceiver.EXTRA_NOTIF_ID, -1)
        }.toSet()
        // Enabled prayers armed; disabled Maghrib (204) is not.
        assertTrue(armedIds.containsAll(setOf(201, 202, 203, 205)))
        assertFalse(armedIds.contains(204))
        PrayerAlarmStore.setPrayerAdhanEnabled(context, 204, true)
    }

    @Test
    fun idempotency_samePrayerSameDayPlaysOnce() {
        val now = System.currentTimeMillis()
        assertTrue(AdhanIdempotency.claim(context, 201, now))
        assertFalse(AdhanIdempotency.claim(context, 201, now + 60_000))
        // A different prayer is a different event.
        assertTrue(AdhanIdempotency.claim(context, 202, now + 60_000))
    }

    @Test
    fun bundledAdhanResourceExists() {
        val id = context.resources.getIdentifier(
            "adhan_full_alafasy", "raw", context.packageName
        )
        assertTrue(id != 0)
        val size = context.resources.openRawResource(id).use { it.available() }
        assertTrue("bundled adhan too small: $size", size > 1_000_000)
    }
}
