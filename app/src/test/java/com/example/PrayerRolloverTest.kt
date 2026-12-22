package com.example

import com.example.prayer.PrayerAlarmStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

/**
 * Next-prayer rollover must advance without opening the app:
 * before Fajr, after Fajr, after Isha -> tomorrow Fajr, midnight.
 */
class PrayerRolloverTest {

    private val slots = listOf(
        PrayerAlarmStore.Slot(201, "الفجر", "Fajr", "06:21", true),
        PrayerAlarmStore.Slot(200, "الشروق", "Sunrise", "07:52", false),
        PrayerAlarmStore.Slot(202, "الظهر", "Dhuhr", "12:43", true),
        PrayerAlarmStore.Slot(203, "العصر", "Asr", "15:14", true),
        PrayerAlarmStore.Slot(204, "المغرب", "Maghrib", "17:32", true),
        PrayerAlarmStore.Slot(205, "العشاء", "Isha", "19:00", true)
    )
    private val tomorrow = mapOf(
        201 to "06:22", 200 to "07:53", 202 to "12:43",
        203 to "15:15", 204 to "17:33", 205 to "19:01"
    )

    private fun at(hour: Int, minute: Int): Long =
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

    @Test
    fun beforeFajr_nextIsFajrToday() {
        val (slot, epoch) = PrayerAlarmStore.nextSlotPure(slots, at(3, 0), tomorrow)!!
        assertEquals("Fajr", slot.en)
        assertEquals("06:21", slot.hhmm)
        assertTrue(epoch > at(3, 0))
    }

    @Test
    fun afterFajr_nextAdvancesPastFajr() {
        val (slot, _) = PrayerAlarmStore.nextSlotPure(slots, at(6, 30), tomorrow)!!
        assertEquals("Sunrise", slot.en)
    }

    @Test
    fun afterIsha_nextIsTomorrowFajrAtTomorrowTime() {
        val (slot, epoch) = PrayerAlarmStore.nextSlotPure(slots, at(21, 0), tomorrow)!!
        assertEquals("Fajr", slot.en)
        assertEquals("06:22", slot.hhmm)
        val cal = Calendar.getInstance().apply { timeInMillis = epoch }
        assertEquals(6, cal.get(Calendar.HOUR_OF_DAY))
        assertEquals(22, cal.get(Calendar.MINUTE))
        assertTrue(epoch > at(21, 0))
    }

    @Test
    fun midnight_nextIsFajr() {
        val (slot, _) = PrayerAlarmStore.nextSlotPure(slots, at(0, 0), tomorrow)!!
        assertEquals("Fajr", slot.en)
    }

    @Test
    fun exactlyAtPrayer_nextIsFollowingPrayer() {
        val (slot, _) = PrayerAlarmStore.nextSlotPure(slots, at(12, 43), tomorrow)!!
        assertEquals("Asr", slot.en)
    }
}
