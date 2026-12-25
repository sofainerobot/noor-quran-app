package com.example.prayer

import android.content.Context
import java.util.Calendar

/**
 * Persists the last known prayer times + toggles in SharedPreferences so
 * alarms and the countdown notification can be rebuilt by broadcast
 * receivers (boot, app update, prayer firing) without the app process
 * or ViewModel being alive. Previously everything depended on the
 * ViewModel ticker: once Android killed the process, the chronometer
 * ran past zero into negative time and nothing re-armed the adhan.
 */
object PrayerAlarmStore {
    private const val PREFS = "adhan_prefs"

    data class Slot(val id: Int, val ar: String, val en: String, val hhmm: String, val isAdhan: Boolean)

    private fun todayKey(cal: Calendar = Calendar.getInstance()): String =
        "%04d-%02d-%02d".format(
            cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH)
        )

    /** Persist where/how times are calculated so receivers can recompute
     *  fresh times for a new day without the app being opened. */
    fun saveCalculation(
        context: Context,
        latitude: Double,
        longitude: Double,
        method: PrayerCalculationMethod,
        madhab: AsrMadhab
    ) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putFloat("calc_lat", latitude.toFloat())
            .putFloat("calc_lon", longitude.toFloat())
            .putString("calc_method", method.name)
            .putString("calc_madhab", madhab.name)
            .apply()
    }

    private fun storedCalculation(context: Context): Triple<Double, Double, Pair<PrayerCalculationMethod, AsrMadhab>>? {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!p.contains("calc_lat") || !p.contains("calc_lon")) return null
        val lat = p.getFloat("calc_lat", 0f).toDouble()
        val lon = p.getFloat("calc_lon", 0f).toDouble()
        if (lat == 0.0 && lon == 0.0) return null
        return Triple(
            lat, lon,
            PrayerCalculationMethod.fromName(p.getString("calc_method", null)) to
                AsrMadhab.fromName(p.getString("calc_madhab", null))
        )
    }

    /** Offline times for [calendar]'s date from stored calculation inputs, or null. */
    fun computeForDate(context: Context, calendar: Calendar): PrayerTimesResult? {
        val (lat, lon, convention) = storedCalculation(context) ?: return null
        return PrayerLocationsCatalog.computeOfflineFallback(
            lat, lon, cityLabel(context), convention.first, convention.second, calendar
        )
    }

    /**
     * If stored times belong to a previous day, recompute today's offline
     * and store them. Without this, alarms/countdown re-armed yesterday's
     * clock times forever when the app was not opened (drift, DST, travel).
     */
    fun recomputeIfStale(context: Context) {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (p.getString("times_date", "") == todayKey()) return
        computeForDate(context, Calendar.getInstance())?.let { saveTimes(context, it) }
    }

    fun saveTimes(context: Context, result: PrayerTimesResult) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("time_fajr", result.fajr)
            .putString("time_sunrise", result.sunrise)
            .putString("time_dhuhr", result.dhuhr)
            .putString("time_asr", result.asr)
            .putString("time_maghrib", result.maghrib)
            .putString("time_isha", result.isha)
            .putString("city_label", result.cityLabel)
            .putString("hijri_ar", result.hijriDateAr)
            .putString("hijri_en", result.hijriDateEn)
            .putString("times_date", todayKey())
            .apply()
    }

    fun saveToggles(context: Context, adhanEnabled: Boolean?, countdownEnabled: Boolean?, isArabicUi: Boolean?) {
        val e = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
        if (adhanEnabled != null) e.putBoolean("adhan_notifications_enabled", adhanEnabled)
        if (countdownEnabled != null) e.putBoolean("countdown_notification_enabled", countdownEnabled)
        if (isArabicUi != null) e.putBoolean("is_arabic_ui", isArabicUi)
        e.apply()
    }

    fun adhanEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean("adhan_notifications_enabled", true)

    fun countdownEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean("countdown_notification_enabled", true)

    /** Per-prayer adhan switch (201..205), default on. Stored in
     *  adhan_prefs so receivers/scheduler read it without DataStore. */
    /** «وضع الحماية» keep-alive FGS, default ON like working adhan apps. */
    fun keepAliveEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean("adhan_keep_alive_enabled", true)

    fun setKeepAliveEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean("adhan_keep_alive_enabled", enabled).apply()
        if (enabled) PrayerKeepAliveService.start(context)
        else PrayerKeepAliveService.stop(context)
    }

    fun prayerAdhanEnabled(context: Context, prayerId: Int): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean("adhan_prayer_enabled_$prayerId", true)

    fun setPrayerAdhanEnabled(context: Context, prayerId: Int, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean("adhan_prayer_enabled_$prayerId", enabled).apply()
        if (enabled) restoreAll(context)
        else AdhanScheduler.cancelAdhanAlert(context, prayerId)
    }

    /** Adhan playback volume 0f..1f, default full. */
    fun adhanVolume(context: Context): Float =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getFloat("adhan_volume", 1f).coerceIn(0f, 1f)

    fun setAdhanVolume(context: Context, volume: Float) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putFloat("adhan_volume", volume.coerceIn(0f, 1f)).apply()
    }

    fun cityLabel(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("city_label", "").orEmpty()

    fun hijriLabel(context: Context, arabic: Boolean): String {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val stored = prefs.getString(if (arabic) "hijri_ar" else "hijri_en", "").orEmpty()
        // Stored Hijri label is only valid for the day it was saved.
        if (stored.isNotBlank() && prefs.getString("times_date", "") == todayKey()) return stored
            .replace("الاربعاء", "الأربعاء")
            .replace("الاثنين", "الإثنين")
        val cal = Calendar.getInstance()
        val h = HijriCalendarHelper.gregorianToHijri(
            cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH)
        )
        return if (arabic) "%02d %s %d".format(h.day, HijriCalendarHelper.monthNameAr(h.month), h.year)
        else "%02d %s %d".format(h.day, HijriCalendarHelper.monthNameEn(h.month), h.year)
    }

    private fun hhmmForSlot(result: PrayerTimesResult, id: Int): String = when (id) {
        201 -> result.fajr
        200 -> result.sunrise
        202 -> result.dhuhr
        203 -> result.asr
        204 -> result.maghrib
        205 -> result.isha
        else -> ""
    }.substringBefore(" ").trim()

    private fun epochOnDay(day: Calendar, hhmm: String): Long? {
        val parts = hhmm.substringBefore(" ").trim().split(":")
        if (parts.size < 2) return null
        val hour = parts[0].toIntOrNull() ?: return null
        val min = parts[1].toIntOrNull() ?: return null
        return (day.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, min)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    /**
     * Next occurrence of [slot] with the clock time actually used: when
     * today's time already passed, tomorrow's *calculated* time (not
     * today's repeated), falling back to today's time only if no stored
     * calculation inputs exist.
     */
    fun nextOccurrenceForSlot(
        context: Context,
        slot: Slot,
        nowMs: Long = System.currentTimeMillis()
    ): Pair<String, Long>? {
        val today = Calendar.getInstance().apply { timeInMillis = nowMs }
        epochOnDay(today, slot.hhmm)?.let { at ->
            if (at > nowMs) return slot.hhmm to at
        }
        val tomorrow = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
        val tomorrowHhmm = computeForDate(context, tomorrow)
            ?.let { hhmmForSlot(it, slot.id) }
            ?.takeIf { it.contains(":") }
        if (tomorrowHhmm != null) {
            epochOnDay(tomorrow, tomorrowHhmm)?.let { return tomorrowHhmm to it }
        }
        return nextOccurrenceMs(slot.hhmm, nowMs)?.let { slot.hhmm to it }
    }

    /** Most recent slot that already entered (for the +elapsed timer),
     *  using yesterday's calculated time before today's first prayer. */
    fun lastSlot(context: Context, nowMs: Long = System.currentTimeMillis()): Pair<Slot, Long>? {
        val today = Calendar.getInstance().apply { timeInMillis = nowMs }
        val yesterday = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -1) }
        val yesterdayTimes = computeForDate(context, yesterday)
        return slots(context).mapNotNull { slot ->
            val todayAt = epochOnDay(today, slot.hhmm)
            when {
                todayAt != null && todayAt <= nowMs -> slot to todayAt
                yesterdayTimes != null -> {
                    val yHhmm = hhmmForSlot(yesterdayTimes, slot.id)
                    epochOnDay(yesterday, yHhmm)?.let { slot.copy(hhmm = yHhmm) to it }
                }
                else -> nextOccurrenceMs(slot.hhmm, nowMs)
                    ?.let { slot to (it - 24L * 60 * 60 * 1000) }
            }
        }.filter { it.second <= nowMs }.maxByOrNull { it.second }
    }

    fun isArabicUi(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean("is_arabic_ui", true)

    fun slots(context: Context): List<Slot> {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        fun t(key: String) = p.getString(key, null)?.substringBefore(" ")?.trim().orEmpty()
        val all = listOf(
            Slot(201, "الفجر", "Fajr", t("time_fajr"), true),
            Slot(200, "الشروق", "Sunrise", t("time_sunrise"), false),
            Slot(202, "الظهر", "Dhuhr", t("time_dhuhr"), true),
            Slot(203, "العصر", "Asr", t("time_asr"), true),
            Slot(204, "المغرب", "Maghrib", t("time_maghrib"), true),
            Slot(205, "العشاء", "Isha", t("time_isha"), true)
        )
        return all.filter { it.hhmm.contains(":") }
    }

    /** Epoch ms of this slot's next occurrence (today if still ahead, else tomorrow). */
    fun nextOccurrenceMs(hhmm: String, nowMs: Long = System.currentTimeMillis()): Long? {
        val parts = hhmm.substringBefore(" ").trim().split(":")
        if (parts.size < 2) return null
        val hour = parts[0].toIntOrNull() ?: return null
        val min = parts[1].toIntOrNull() ?: return null
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMs
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, min)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= nowMs) add(Calendar.DAY_OF_YEAR, 1)
        }
        return cal.timeInMillis
    }

    /** The genuinely next slot (countdown includes Sunrise, like the UI).
     *  After Isha this is tomorrow's Fajr at tomorrow's calculated time. */
    fun nextSlot(context: Context, nowMs: Long = System.currentTimeMillis()): Pair<Slot, Long>? =
        slots(context)
            .mapNotNull { slot ->
                nextOccurrenceForSlot(context, slot, nowMs)
                    ?.let { (hhmm, at) -> slot.copy(hhmm = hhmm) to at }
            }
            .minByOrNull { it.second }

    /**
     * Pure next-prayer choice (unit-tested): first slot still ahead
     * today, else tomorrow's earliest slot at tomorrow's calculated
     * time. [tomorrowHhmm] maps slot id to tomorrow's HH:mm.
     */
    fun nextSlotPure(
        slots: List<Slot>,
        nowMs: Long,
        tomorrowHhmm: Map<Int, String> = emptyMap()
    ): Pair<Slot, Long>? {
        val today = Calendar.getInstance().apply { timeInMillis = nowMs }
        val tomorrow = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
        return slots.mapNotNull { slot ->
            val todayAt = epochOnDay(today, slot.hhmm)
            when {
                todayAt != null && todayAt > nowMs -> slot to todayAt
                tomorrowHhmm[slot.id] != null -> {
                    val hhmm = tomorrowHhmm.getValue(slot.id)
                    epochOnDay(tomorrow, hhmm)?.let { slot.copy(hhmm = hhmm) to it }
                }
                else -> nextOccurrenceMs(slot.hhmm, nowMs)?.let { slot to it }
            }
        }.minByOrNull { it.second }
    }

    /**
     * Rebuild everything from stored state: adhan alarms + countdown.
     * Arms every prayer for the NEXT 7 DAYS, not only its next
     * occurrence: on Tecno/HiOS a single dropped/frozen alarm meant
     * silence until the user opened the app again. With a week armed,
     * one lost alarm cannot silence the following prayers, and every
     * trigger/boot/watchdog/app-open re-arms the whole week.
     */
    fun restoreAll(context: Context) {
        recomputeIfStale(context)
        val all = slots(context)
        if (all.isEmpty()) return
        if (adhanEnabled(context)) {
            val now = System.currentTimeMillis()
            for (slot in all.filter { it.isAdhan && prayerAdhanEnabled(context, it.id) }) {
                for (offset in 0..6) {
                    val day = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, offset) }
                    val hhmm = computeForDate(context, day)
                        ?.let { hhmmForSlot(it, slot.id) }
                        ?.takeIf { it.contains(":") } ?: slot.hhmm
                    val at = epochOnDay(day, hhmm) ?: continue
                    if (at <= now) continue
                    AdhanScheduler.arm(
                        context, slot.id, slot.ar, slot.en, hhmm, at,
                        AdhanScheduler.weekRequestCode(slot.id, offset)
                    )
                }
            }
        }
        if (adhanEnabled(context) || countdownEnabled(context)) {
            AdhanScheduler.scheduleWatchdog(context)
        }
        if (adhanEnabled(context) && keepAliveEnabled(context)) {
            PrayerKeepAliveService.start(context)
        }
        refreshCountdown(context)
    }

    /** Re-post the countdown for the next prayer and arm its rollover alarm. */
    fun refreshCountdown(context: Context) {
        if (!countdownEnabled(context)) return
        // New day without opening the app: recompute today's times
        // offline before choosing the next prayer.
        recomputeIfStale(context)
        val (slot, at) = nextSlot(context) ?: return
        PrayerCountdownNotification.show(context, slot.ar, slot.en, at, isArabicUi(context), slot.hhmm)
    }
}
