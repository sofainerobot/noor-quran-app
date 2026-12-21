package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AccentStyle
import com.example.model.AppLanguage
import com.example.model.ArabicScriptStyle
import com.example.model.MushafPageStyle
import com.example.model.ReadingMode
import com.example.prayer.AsrMadhab
import com.example.prayer.PrayerCalculationMethod
import com.example.prayer.PrayerLocationsCatalog
import com.example.ui.theme.AppThemeMode
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "quran_settings")

data class UserSettings(
    val themeMode: AppThemeMode = AppThemeMode.DARK,
    val accentStyle: AccentStyle = AccentStyle.EMERALD,
    val mushafPageStyle: MushafPageStyle = MushafPageStyle.MADINAH,
    val appLanguage: AppLanguage = AppLanguage.ARABIC,
    val readingMode: ReadingMode = ReadingMode.VERSE_BY_VERSE,
    val scriptStyle: ArabicScriptStyle = ArabicScriptStyle.UTHMANI,
    val arabicFontSizeSp: Float = 28f,
    val translationFontSizeSp: Float = 15f,
    val showTranslation: Boolean = true,
    val showInlineTafsir: Boolean = true,
    val tajweedColorsInVerseMode: Boolean = false,
    val primaryTranslation: String = "en.sahih",
    val showSecondaryTranslation: Boolean = false,
    val secondaryTranslation: String = "fr.hamidullah",
    val tafsirEdition: String = "ar.muyassar",
    val reciterEdition: String = "ar.alafasy",
    val playbackSpeed: Float = 1.0f,
    val autoScrollAudio: Boolean = true,
    val lastReadSurah: Int = 1,
    val lastReadAyah: Int = 1,
    // Sound design settings (off by default except Adhan)
    val pageTurnSoundEnabled: Boolean = false,
    val buttonClickSoundEnabled: Boolean = false,
    val adhanSoundEnabled: Boolean = true,
    val adhanVoiceId: String = "alafasy",
    // Reading streak & weekly ring
    val readingStreakDays: Int = 0,
    val readingLastDateKey: String = "",
    val weeklyReadDaysMask: Int = 0,
    // Hifz goals & streak
    val hifzDailyGoal: Int = 5,
    val hifzCompletedToday: Int = 0,
    val hifzLastDateKey: String = "",
    val hifzStreakDays: Int = 0,
    val bestTajweedQuizScore: Int = 0,
    // Prayer location & Adhan (auto-detected via timezone/IP on first launch, no Makkah hardcode)
    val hasSavedPrayerLocation: Boolean = false,
    val prayerCityName: String = "",
    val prayerCountryName: String = "",
    val prayerLatitude: Double = 0.0,
    val prayerLongitude: Double = 0.0,
    val isGpsLocation: Boolean = false,
    val prayerCalculationMethod: PrayerCalculationMethod = PrayerCalculationMethod.MWL,
    val asrMadhab: AsrMadhab = AsrMadhab.STANDARD,
    val adhanNotificationsEnabled: Boolean = true,
    val countdownNotificationEnabled: Boolean = false,
    // Ramadan Taraweeh tracker (0..20 rakahs)
    val taraweehRakahsToday: Int = 0,
    // Tasbih digital counter
    val tasbihCount: Int = 0,
    val tasbihTarget: Int = 33,
    val tasbihPresetIndex: Int = 0,
    val tasbihLifetimeTotal: Long = 0L,
    // Khatmah tracker
    val khatmahTotalDays: Int = 30,
    val khatmahCurrentPage: Int = 1,
    val khatmahPagesReadToday: Int = 0,
    val khatmahLastDateKey: String = "",
    // Kids memorized short surahs
    val kidsMemorizedSurahs: Set<Int> = emptySet(),
    // Ultimate redesign: real persisted personal data
    val searchHistory: List<String> = emptyList(),
    val favoriteAdhkarIds: Set<String> = emptySet(),
    val recentSurahs: List<Int> = emptyList(),
    val prayersDoneMaskToday: Int = 0,
    // Islamic Academy progress (persisted, extensible)
    val academyCompletedLessons: Set<String> = emptySet(),
    val academyFavoriteLessons: Set<String> = emptySet(),
    val academyDownloadedLessons: Set<String> = emptySet(),
    val academyQuizBestScores: Map<String, Int> = emptyMap(),
    val academyHistory: List<Pair<String, Long>> = emptyList(),
    val academyPoints: Int = 0,
    val academyPlacementLevel: String = "",
    val academyDailyGoalLessons: Int = 1,
    val academyLastLessonId: String = "",
    val academyReminderEnabled: Boolean = false
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT_STYLE = stringPreferencesKey("accent_style")
        val MUSHAF_PAGE_STYLE = stringPreferencesKey("mushaf_page_style")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val READING_MODE = stringPreferencesKey("reading_mode")
        val SCRIPT_STYLE = stringPreferencesKey("script_style")
        val ARABIC_FONT_SIZE = floatPreferencesKey("arabic_font_size")
        val TRANSLATION_FONT_SIZE = floatPreferencesKey("translation_font_size")
        val SHOW_TRANSLATION = booleanPreferencesKey("show_translation")
        val SHOW_INLINE_TAFSIR = booleanPreferencesKey("show_inline_tafsir")
        val TAJWEED_COLORS_IN_VERSE = booleanPreferencesKey("tajweed_colors_in_verse")
        val PRIMARY_TRANSLATION = stringPreferencesKey("primary_translation")
        val SHOW_SECONDARY_TRANSLATION = booleanPreferencesKey("show_secondary_translation")
        val SECONDARY_TRANSLATION = stringPreferencesKey("secondary_translation")
        val TAFSIR_EDITION = stringPreferencesKey("tafsir_edition")
        val RECITER_EDITION = stringPreferencesKey("reciter_edition")
        val PLAYBACK_SPEED = floatPreferencesKey("playback_speed")
        val AUTO_SCROLL_AUDIO = booleanPreferencesKey("auto_scroll_audio")
        val LAST_READ_SURAH = intPreferencesKey("last_read_surah")
        val LAST_READ_AYAH = intPreferencesKey("last_read_ayah")

        val SOUND_PAGE_TURN = booleanPreferencesKey("sound_page_turn")
        val SOUND_BUTTON_CLICK = booleanPreferencesKey("sound_button_click")
        val SOUND_ADHAN = booleanPreferencesKey("sound_adhan")
        val ADHAN_VOICE = stringPreferencesKey("adhan_voice_id")

        val READING_STREAK_DAYS = intPreferencesKey("reading_streak_days")
        val READING_LAST_DATE = stringPreferencesKey("reading_last_date")
        val WEEKLY_READ_MASK = intPreferencesKey("weekly_read_mask")
        val WEEKLY_READ_YEAR_WEEK = intPreferencesKey("weekly_read_year_week")

        val HIFZ_DAILY_GOAL = intPreferencesKey("hifz_daily_goal")
        val HIFZ_COMPLETED_TODAY = intPreferencesKey("hifz_completed_today")
        val HIFZ_LAST_DATE = stringPreferencesKey("hifz_last_date")
        val HIFZ_STREAK_DAYS = intPreferencesKey("hifz_streak_days")
        val BEST_TAJWEED_QUIZ = intPreferencesKey("best_tajweed_quiz")

        val HAS_SAVED_PRAYER_LOC = booleanPreferencesKey("has_saved_prayer_location")
        val PRAYER_CITY = stringPreferencesKey("prayer_city")
        val PRAYER_COUNTRY = stringPreferencesKey("prayer_country")
        val PRAYER_LAT = doublePreferencesKey("prayer_lat")
        val PRAYER_LON = doublePreferencesKey("prayer_lon")
        val IS_GPS_LOCATION = booleanPreferencesKey("is_gps_location")
        val PRAYER_METHOD = stringPreferencesKey("prayer_calculation_method")
        val ASR_MADHAB = stringPreferencesKey("asr_madhab")
        val ADHAN_NOTIFICATIONS = booleanPreferencesKey("adhan_notifications_v2")
        val COUNTDOWN_NOTIFICATION = booleanPreferencesKey("countdown_notification")

        val TARAWEEH_RAKAHS = intPreferencesKey("taraweeh_rakahs")
        val TARAWEEH_LAST_DATE = stringPreferencesKey("taraweeh_last_date")

        val TASBIH_COUNT = intPreferencesKey("tasbih_count")
        val TASBIH_TARGET = intPreferencesKey("tasbih_target")
        val TASBIH_PRESET = intPreferencesKey("tasbih_preset")
        val TASBIH_LIFETIME = longPreferencesKey("tasbih_lifetime")

        val KHATMAH_DAYS = intPreferencesKey("khatmah_days")
        val KHATMAH_PAGE = intPreferencesKey("khatmah_page")
        val KHATMAH_TODAY_PAGES = intPreferencesKey("khatmah_today_pages")
        val KHATMAH_LAST_DATE = stringPreferencesKey("khatmah_last_date")

        val KIDS_MEMORIZED = stringPreferencesKey("kids_memorized_surahs")
        val SEARCH_HISTORY = stringPreferencesKey("search_history")
        val FAVORITE_ADHKAR = stringPreferencesKey("favorite_adhkar_ids")
        val RECENT_SURAHS = stringPreferencesKey("recent_surahs")
        val PRAYERS_DONE_MASK = intPreferencesKey("prayers_done_mask")
        val PRAYERS_DONE_DATE = stringPreferencesKey("prayers_done_date")
        val ACADEMY_COMPLETED = stringPreferencesKey("academy_completed")
        val ACADEMY_FAVORITES = stringPreferencesKey("academy_favorites")
        val ACADEMY_DOWNLOADED = stringPreferencesKey("academy_downloaded")
        val ACADEMY_QUIZ_SCORES = stringPreferencesKey("academy_quiz_scores")
        val ACADEMY_HISTORY = stringPreferencesKey("academy_history")
        val ACADEMY_POINTS = intPreferencesKey("academy_points")
        val ACADEMY_PLACEMENT = stringPreferencesKey("academy_placement_level")
        val ACADEMY_DAILY_GOAL = intPreferencesKey("academy_daily_goal")
        val ACADEMY_LAST_LESSON = stringPreferencesKey("academy_last_lesson")
        val ACADEMY_REMINDER = booleanPreferencesKey("academy_reminder")
    }

    private fun todayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun currentYearWeek(): Int {
        val cal = Calendar.getInstance()
        return cal.get(Calendar.YEAR) * 100 + cal.get(Calendar.WEEK_OF_YEAR)
    }

    private fun currentDayBit(): Int {
        val cal = Calendar.getInstance()
        // Sunday = 1 .. Saturday = 7 -> map to 0..6
        val idx = (cal.get(Calendar.DAY_OF_WEEK) - 1).coerceIn(0, 6)
        return 1 shl idx
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data
        // A corrupt preferences file must not crash the app: fall back to
        // empty preferences (defaults) and keep collecting.
        .catch { e ->
            if (e is IOException) emit(androidx.datastore.preferences.core.emptyPreferences())
            else throw e
        }
        .map { prefs ->
        val today = todayKey()
        val storedDate = prefs[Keys.HIFZ_LAST_DATE] ?: ""
        val completedToday = if (storedDate == today) (prefs[Keys.HIFZ_COMPLETED_TODAY] ?: 0) else 0

        val khatmahDate = prefs[Keys.KHATMAH_LAST_DATE] ?: ""
        val khatmahToday = if (khatmahDate == today) (prefs[Keys.KHATMAH_TODAY_PAGES] ?: 0) else 0

        val taraweehDate = prefs[Keys.TARAWEEH_LAST_DATE] ?: ""
        val taraweehToday = if (taraweehDate == today) (prefs[Keys.TARAWEEH_RAKAHS] ?: 0) else 0

        val weekKey = prefs[Keys.WEEKLY_READ_YEAR_WEEK] ?: -1
        val weeklyMask = if (weekKey == currentYearWeek()) (prefs[Keys.WEEKLY_READ_MASK] ?: 0) else 0

        val fallbackCity = PrayerLocationsCatalog.cachedDefaultDetectedCity
        val hasSavedLocation = prefs[Keys.HAS_SAVED_PRAYER_LOC] ?: false

        val kidsSet = (prefs[Keys.KIDS_MEMORIZED] ?: "")
            .split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .toSet()

        UserSettings(
            themeMode = prefs[Keys.THEME_MODE]?.let { runCatching { AppThemeMode.valueOf(it) }.getOrNull() }
                ?: AppThemeMode.DARK,
            accentStyle = prefs[Keys.ACCENT_STYLE]?.let { runCatching { AccentStyle.valueOf(it) }.getOrNull() }
                ?: AccentStyle.EMERALD,
            mushafPageStyle = prefs[Keys.MUSHAF_PAGE_STYLE]?.let { runCatching { MushafPageStyle.valueOf(it) }.getOrNull() }
                ?: MushafPageStyle.MADINAH,
            appLanguage = prefs[Keys.APP_LANGUAGE]?.let { runCatching { AppLanguage.valueOf(it) }.getOrNull() }
                ?: AppLanguage.ARABIC,
            readingMode = prefs[Keys.READING_MODE]?.let { runCatching { ReadingMode.valueOf(it) }.getOrNull() }
                ?: ReadingMode.VERSE_BY_VERSE,
            scriptStyle = prefs[Keys.SCRIPT_STYLE]?.let { runCatching { ArabicScriptStyle.valueOf(it) }.getOrNull() }
                ?: ArabicScriptStyle.UTHMANI,
            arabicFontSizeSp = prefs[Keys.ARABIC_FONT_SIZE] ?: 28f,
            translationFontSizeSp = prefs[Keys.TRANSLATION_FONT_SIZE] ?: 15f,
            showTranslation = prefs[Keys.SHOW_TRANSLATION] ?: true,
            showInlineTafsir = prefs[Keys.SHOW_INLINE_TAFSIR] ?: true,
            tajweedColorsInVerseMode = prefs[Keys.TAJWEED_COLORS_IN_VERSE] ?: false,
            primaryTranslation = prefs[Keys.PRIMARY_TRANSLATION] ?: "en.sahih",
            showSecondaryTranslation = prefs[Keys.SHOW_SECONDARY_TRANSLATION] ?: false,
            secondaryTranslation = prefs[Keys.SECONDARY_TRANSLATION] ?: "fr.hamidullah",
            tafsirEdition = prefs[Keys.TAFSIR_EDITION] ?: "ar.muyassar",
            reciterEdition = prefs[Keys.RECITER_EDITION] ?: "ar.alafasy",
            playbackSpeed = prefs[Keys.PLAYBACK_SPEED] ?: 1.0f,
            autoScrollAudio = prefs[Keys.AUTO_SCROLL_AUDIO] ?: true,
            lastReadSurah = prefs[Keys.LAST_READ_SURAH] ?: 1,
            lastReadAyah = prefs[Keys.LAST_READ_AYAH] ?: 1,
            pageTurnSoundEnabled = prefs[Keys.SOUND_PAGE_TURN] ?: false,
            buttonClickSoundEnabled = prefs[Keys.SOUND_BUTTON_CLICK] ?: false,
            adhanSoundEnabled = prefs[Keys.SOUND_ADHAN] ?: true,
            adhanVoiceId = prefs[Keys.ADHAN_VOICE] ?: "alafasy",
            readingStreakDays = prefs[Keys.READING_STREAK_DAYS] ?: 0,
            readingLastDateKey = prefs[Keys.READING_LAST_DATE] ?: "",
            weeklyReadDaysMask = weeklyMask,
            hifzDailyGoal = prefs[Keys.HIFZ_DAILY_GOAL] ?: 5,
            hifzCompletedToday = completedToday,
            hifzLastDateKey = storedDate,
            hifzStreakDays = prefs[Keys.HIFZ_STREAK_DAYS] ?: 0,
            bestTajweedQuizScore = prefs[Keys.BEST_TAJWEED_QUIZ] ?: 0,
            hasSavedPrayerLocation = hasSavedLocation,
            prayerCityName = if (hasSavedLocation) (prefs[Keys.PRAYER_CITY] ?: fallbackCity.cityEn) else "${fallbackCity.cityAr} / ${fallbackCity.cityEn}",
            prayerCountryName = if (hasSavedLocation) (prefs[Keys.PRAYER_COUNTRY] ?: fallbackCity.countryEn) else fallbackCity.countryEn,
            prayerLatitude = if (hasSavedLocation) (prefs[Keys.PRAYER_LAT] ?: fallbackCity.latitude) else fallbackCity.latitude,
            prayerLongitude = if (hasSavedLocation) (prefs[Keys.PRAYER_LON] ?: fallbackCity.longitude) else fallbackCity.longitude,
            isGpsLocation = prefs[Keys.IS_GPS_LOCATION] ?: false,
            prayerCalculationMethod = PrayerCalculationMethod.fromName(prefs[Keys.PRAYER_METHOD]),
            asrMadhab = AsrMadhab.fromName(prefs[Keys.ASR_MADHAB]),
            adhanNotificationsEnabled = prefs[Keys.ADHAN_NOTIFICATIONS] ?: true,
            countdownNotificationEnabled = prefs[Keys.COUNTDOWN_NOTIFICATION] ?: false,
            taraweehRakahsToday = taraweehToday,
            tasbihCount = prefs[Keys.TASBIH_COUNT] ?: 0,
            tasbihTarget = prefs[Keys.TASBIH_TARGET] ?: 33,
            tasbihPresetIndex = prefs[Keys.TASBIH_PRESET] ?: 0,
            tasbihLifetimeTotal = prefs[Keys.TASBIH_LIFETIME] ?: 0L,
            khatmahTotalDays = prefs[Keys.KHATMAH_DAYS] ?: 30,
            khatmahCurrentPage = prefs[Keys.KHATMAH_PAGE] ?: 1,
            khatmahPagesReadToday = khatmahToday,
            khatmahLastDateKey = khatmahDate,
            kidsMemorizedSurahs = kidsSet,
            searchHistory = (prefs[Keys.SEARCH_HISTORY] ?: "").split("\u0001").filter { it.isNotBlank() },
            favoriteAdhkarIds = (prefs[Keys.FAVORITE_ADHKAR] ?: "").split(",").filter { it.isNotBlank() }.toSet(),
            recentSurahs = (prefs[Keys.RECENT_SURAHS] ?: "").split(",").mapNotNull { it.trim().toIntOrNull() },
            prayersDoneMaskToday = if ((prefs[Keys.PRAYERS_DONE_DATE] ?: "") == today) (prefs[Keys.PRAYERS_DONE_MASK] ?: 0) else 0,
            academyCompletedLessons = (prefs[Keys.ACADEMY_COMPLETED] ?: "").split(",").filter { it.isNotBlank() }.toSet(),
            academyFavoriteLessons = (prefs[Keys.ACADEMY_FAVORITES] ?: "").split(",").filter { it.isNotBlank() }.toSet(),
            academyDownloadedLessons = (prefs[Keys.ACADEMY_DOWNLOADED] ?: "").split(",").filter { it.isNotBlank() }.toSet(),
            academyQuizBestScores = (prefs[Keys.ACADEMY_QUIZ_SCORES] ?: "").split(";").mapNotNull {
                val parts = it.split(":")
                if (parts.size == 2) parts[0] to (parts[1].toIntOrNull() ?: return@mapNotNull null) else null
            }.toMap(),
            academyHistory = (prefs[Keys.ACADEMY_HISTORY] ?: "").split(";").mapNotNull {
                val parts = it.split(":")
                if (parts.size == 2) parts[0] to (parts[1].toLongOrNull() ?: return@mapNotNull null) else null
            },
            academyPoints = prefs[Keys.ACADEMY_POINTS] ?: 0,
            academyPlacementLevel = prefs[Keys.ACADEMY_PLACEMENT] ?: "",
            academyDailyGoalLessons = prefs[Keys.ACADEMY_DAILY_GOAL] ?: 1,
            academyLastLessonId = prefs[Keys.ACADEMY_LAST_LESSON] ?: "",
            academyReminderEnabled = prefs[Keys.ACADEMY_REMINDER] ?: false
        )
        }

    suspend fun setThemeMode(mode: AppThemeMode) = context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    suspend fun setAccentStyle(style: AccentStyle) = context.dataStore.edit { it[Keys.ACCENT_STYLE] = style.name }
    suspend fun setMushafPageStyle(style: MushafPageStyle) = context.dataStore.edit { it[Keys.MUSHAF_PAGE_STYLE] = style.name }
    suspend fun setAppLanguage(language: AppLanguage) = context.dataStore.edit { it[Keys.APP_LANGUAGE] = language.name }
    suspend fun setReadingMode(mode: ReadingMode) = context.dataStore.edit { it[Keys.READING_MODE] = mode.name }
    suspend fun setScriptStyle(style: ArabicScriptStyle) = context.dataStore.edit { it[Keys.SCRIPT_STYLE] = style.name }
    suspend fun setArabicFontSize(sizeSp: Float) = context.dataStore.edit { it[Keys.ARABIC_FONT_SIZE] = sizeSp.coerceIn(20f, 44f) }
    suspend fun setTranslationFontSize(sizeSp: Float) = context.dataStore.edit { it[Keys.TRANSLATION_FONT_SIZE] = sizeSp.coerceIn(12f, 24f) }
    suspend fun setShowTranslation(show: Boolean) = context.dataStore.edit { it[Keys.SHOW_TRANSLATION] = show }
    suspend fun setShowInlineTafsir(show: Boolean) = context.dataStore.edit { it[Keys.SHOW_INLINE_TAFSIR] = show }
    suspend fun setTajweedColorsInVerseMode(enabled: Boolean) = context.dataStore.edit { it[Keys.TAJWEED_COLORS_IN_VERSE] = enabled }
    suspend fun setPrimaryTranslation(editionId: String) = context.dataStore.edit { it[Keys.PRIMARY_TRANSLATION] = editionId }
    suspend fun setShowSecondaryTranslation(show: Boolean) = context.dataStore.edit { it[Keys.SHOW_SECONDARY_TRANSLATION] = show }
    suspend fun setSecondaryTranslation(editionId: String) = context.dataStore.edit { it[Keys.SECONDARY_TRANSLATION] = editionId }
    suspend fun setTafsirEdition(editionId: String) = context.dataStore.edit { it[Keys.TAFSIR_EDITION] = editionId }
    suspend fun setReciterEdition(editionId: String) = context.dataStore.edit { it[Keys.RECITER_EDITION] = editionId }
    suspend fun setPlaybackSpeed(speed: Float) = context.dataStore.edit { it[Keys.PLAYBACK_SPEED] = speed }
    suspend fun setAutoScrollAudio(enabled: Boolean) = context.dataStore.edit { it[Keys.AUTO_SCROLL_AUDIO] = enabled }
    suspend fun setPrayerCalculationMethod(method: PrayerCalculationMethod) =
        context.dataStore.edit { it[Keys.PRAYER_METHOD] = method.name }
    suspend fun setAsrMadhab(madhab: AsrMadhab) =
        context.dataStore.edit { it[Keys.ASR_MADHAB] = madhab.name }

    suspend fun setPageTurnSound(enabled: Boolean) = context.dataStore.edit { it[Keys.SOUND_PAGE_TURN] = enabled }
    suspend fun setButtonClickSound(enabled: Boolean) = context.dataStore.edit { it[Keys.SOUND_BUTTON_CLICK] = enabled }
    suspend fun setAdhanVoice(voiceId: String) {
        context.dataStore.edit { it[Keys.ADHAN_VOICE] = voiceId }
        // Mirror for the prayer-time receiver/service (no DataStore there).
        context.getSharedPreferences("adhan_prefs", Context.MODE_PRIVATE)
            .edit()
            .putString("adhan_voice_id", voiceId)
            .apply()
    }

    suspend fun setAdhanSound(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SOUND_ADHAN] = enabled }
        context.getSharedPreferences("adhan_prefs", Context.MODE_PRIVATE)
            .edit()
            .putBoolean("adhan_sound_enabled", enabled)
            .apply()
    }

    suspend fun updateLastRead(surahNumber: Int, ayahNumber: Int) {
        val today = todayKey()
        val yesterday = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(System.currentTimeMillis() - 86_400_000L))
        val yWeek = currentYearWeek()
        val dayBit = currentDayBit()

        context.dataStore.edit { prefs ->
            prefs[Keys.LAST_READ_SURAH] = surahNumber
            prefs[Keys.LAST_READ_AYAH] = ayahNumber

            val lastDate = prefs[Keys.READING_LAST_DATE] ?: ""
            val prevStreak = prefs[Keys.READING_STREAK_DAYS] ?: 0
            val newStreak = when (lastDate) {
                today -> prevStreak.coerceAtLeast(1)
                yesterday -> prevStreak + 1
                else -> 1
            }
            prefs[Keys.READING_STREAK_DAYS] = newStreak
            prefs[Keys.READING_LAST_DATE] = today

            val storedWeek = prefs[Keys.WEEKLY_READ_YEAR_WEEK] ?: -1
            val baseMask = if (storedWeek == yWeek) (prefs[Keys.WEEKLY_READ_MASK] ?: 0) else 0
            prefs[Keys.WEEKLY_READ_YEAR_WEEK] = yWeek
            prefs[Keys.WEEKLY_READ_MASK] = baseMask or dayBit
        }
    }

    suspend fun logTaraweehRakahs(rakahs: Int) {
        val today = todayKey()
        context.dataStore.edit {
            it[Keys.TARAWEEH_RAKAHS] = rakahs.coerceIn(0, 20)
            it[Keys.TARAWEEH_LAST_DATE] = today
        }
    }

    suspend fun setHifzDailyGoal(goal: Int) = context.dataStore.edit {
        it[Keys.HIFZ_DAILY_GOAL] = goal.coerceIn(1, 50)
    }

    suspend fun recordHifzAyahs(count: Int) {
        val today = todayKey()
        val yesterday = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(System.currentTimeMillis() - 86_400_000L))
        context.dataStore.edit { prefs ->
            val lastDate = prefs[Keys.HIFZ_LAST_DATE] ?: ""
            val prevCompleted = if (lastDate == today) (prefs[Keys.HIFZ_COMPLETED_TODAY] ?: 0) else 0
            val prevStreak = prefs[Keys.HIFZ_STREAK_DAYS] ?: 0
            val newStreak = when (lastDate) {
                today -> prevStreak.coerceAtLeast(1)
                yesterday -> prevStreak + 1
                else -> 1
            }
            prefs[Keys.HIFZ_COMPLETED_TODAY] = prevCompleted + count
            prefs[Keys.HIFZ_LAST_DATE] = today
            prefs[Keys.HIFZ_STREAK_DAYS] = newStreak
        }
    }

    suspend fun updateBestTajweedQuizScore(score: Int) {
        context.dataStore.edit { prefs ->
            val existing = prefs[Keys.BEST_TAJWEED_QUIZ] ?: 0
            if (score > existing) {
                prefs[Keys.BEST_TAJWEED_QUIZ] = score
            }
        }
    }

    suspend fun savePrayerLocation(
        city: String,
        country: String,
        lat: Double,
        lon: Double,
        isGps: Boolean
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.HAS_SAVED_PRAYER_LOC] = true
            prefs[Keys.PRAYER_CITY] = city
            prefs[Keys.PRAYER_COUNTRY] = country
            prefs[Keys.PRAYER_LAT] = lat
            prefs[Keys.PRAYER_LON] = lon
            prefs[Keys.IS_GPS_LOCATION] = isGps
        }
    }

    suspend fun setAdhanNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.ADHAN_NOTIFICATIONS] = enabled }
        // Mirror for broadcast receivers (boot / prayer firing).
        context.getSharedPreferences("adhan_prefs", Context.MODE_PRIVATE)
            .edit().putBoolean("adhan_notifications_enabled", enabled).apply()
    }

    suspend fun setCountdownNotificationEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.COUNTDOWN_NOTIFICATION] = enabled }
        context.getSharedPreferences("adhan_prefs", Context.MODE_PRIVATE)
            .edit().putBoolean("countdown_notification_enabled", enabled).apply()
    }

    // --- Tasbih ---
    suspend fun incrementTasbih() {
        context.dataStore.edit { prefs ->
            val target = prefs[Keys.TASBIH_TARGET] ?: 33
            val current = prefs[Keys.TASBIH_COUNT] ?: 0
            val next = if (target > 0 && current >= target) 1 else current + 1
            prefs[Keys.TASBIH_COUNT] = next
            prefs[Keys.TASBIH_LIFETIME] = (prefs[Keys.TASBIH_LIFETIME] ?: 0L) + 1L
        }
    }

    suspend fun resetTasbih() = context.dataStore.edit { it[Keys.TASBIH_COUNT] = 0 }

    suspend fun setTasbihTarget(target: Int) = context.dataStore.edit {
        it[Keys.TASBIH_TARGET] = target
        it[Keys.TASBIH_COUNT] = 0
    }

    suspend fun setTasbihPreset(index: Int) = context.dataStore.edit {
        it[Keys.TASBIH_PRESET] = index
        it[Keys.TASBIH_COUNT] = 0
    }

    // --- Khatmah ---
    suspend fun setKhatmahDays(days: Int) = context.dataStore.edit {
        it[Keys.KHATMAH_DAYS] = days.coerceIn(7, 365)
    }

    suspend fun logKhatmahPages(pagesAdded: Int) {
        val today = todayKey()
        context.dataStore.edit { prefs ->
            val currentPage = prefs[Keys.KHATMAH_PAGE] ?: 1
            val newPage = (currentPage + pagesAdded).coerceIn(1, 604)
            val prevToday = if ((prefs[Keys.KHATMAH_LAST_DATE] ?: "") == today) (prefs[Keys.KHATMAH_TODAY_PAGES] ?: 0) else 0
            prefs[Keys.KHATMAH_PAGE] = newPage
            prefs[Keys.KHATMAH_TODAY_PAGES] = prevToday + pagesAdded
            prefs[Keys.KHATMAH_LAST_DATE] = today
        }
    }

    suspend fun resetKhatmah() = context.dataStore.edit {
        it[Keys.KHATMAH_PAGE] = 1
        it[Keys.KHATMAH_TODAY_PAGES] = 0
    }

    // --- Kids Memorization ---
    suspend fun toggleKidsMemorizedSurah(surahNumber: Int) {
        context.dataStore.edit { prefs ->
            val current = (prefs[Keys.KIDS_MEMORIZED] ?: "")
                .split(",")
                .mapNotNull { it.trim().toIntOrNull() }
                .toMutableSet()
            if (surahNumber in current) current.remove(surahNumber) else current.add(surahNumber)
            prefs[Keys.KIDS_MEMORIZED] = current.sorted().joinToString(",")
        }
    }

    suspend fun addSearchHistory(query: String) {
        val q = query.trim(); if (q.length < 2) return
        context.dataStore.edit { prefs ->
            val cur = (prefs[Keys.SEARCH_HISTORY] ?: "").split("\u0001").filter { it.isNotBlank() && !it.equals(q, true) }
            prefs[Keys.SEARCH_HISTORY] = (listOf(q) + cur).take(12).joinToString("\u0001")
        }
    }
    suspend fun clearSearchHistory() = context.dataStore.edit { it[Keys.SEARCH_HISTORY] = "" }
    suspend fun toggleFavoriteDhikr(id: String) = context.dataStore.edit { prefs ->
        val cur = (prefs[Keys.FAVORITE_ADHKAR] ?: "").split(",").filter { it.isNotBlank() }.toMutableSet()
        if (!cur.add(id)) cur.remove(id)
        prefs[Keys.FAVORITE_ADHKAR] = cur.joinToString(",")
    }
    suspend fun recordRecentSurah(surah: Int) = context.dataStore.edit { prefs ->
        val cur = (prefs[Keys.RECENT_SURAHS] ?: "").split(",").mapNotNull { it.trim().toIntOrNull() }.filter { it != surah }
        prefs[Keys.RECENT_SURAHS] = (listOf(surah) + cur).take(10).joinToString(",")
    }
    suspend fun togglePrayerDone(index: Int) = context.dataStore.edit { prefs ->
        val today = todayKey()
        val mask = if ((prefs[Keys.PRAYERS_DONE_DATE] ?: "") == today) (prefs[Keys.PRAYERS_DONE_MASK] ?: 0) else 0
        prefs[Keys.PRAYERS_DONE_MASK] = mask xor (1 shl index.coerceIn(0, 4))
        prefs[Keys.PRAYERS_DONE_DATE] = today
    }

    // --- Islamic Academy ---
    suspend fun academyOpenLesson(lessonId: String) = context.dataStore.edit { prefs ->
        prefs[Keys.ACADEMY_LAST_LESSON] = lessonId
        val history = (prefs[Keys.ACADEMY_HISTORY] ?: "").split(";").filter { it.isNotBlank() }.toMutableList()
        history.removeAll { it.startsWith("$lessonId:") }
        history.add(0, "$lessonId:${System.currentTimeMillis()}")
        prefs[Keys.ACADEMY_HISTORY] = history.take(100).joinToString(";")
    }

    /** Returns points actually awarded (0 if already completed). */
    suspend fun academyCompleteLesson(lessonId: String, quizScorePercent: Int, lessonPoints: Int): Int {
        var awarded = 0
        context.dataStore.edit { prefs ->
            val completed = (prefs[Keys.ACADEMY_COMPLETED] ?: "").split(",").filter { it.isNotBlank() }.toMutableSet()
            val scores = (prefs[Keys.ACADEMY_QUIZ_SCORES] ?: "").split(";").mapNotNull {
                val parts = it.split(":")
                if (parts.size == 2) parts[0] to (parts[1].toIntOrNull() ?: return@mapNotNull null) else null
            }.toMap().toMutableMap()
            val previousBest = scores[lessonId] ?: 0
            if (quizScorePercent > previousBest) scores[lessonId] = quizScorePercent
            prefs[Keys.ACADEMY_QUIZ_SCORES] = scores.entries.joinToString(";") { "${it.key}:${it.value}" }
            if (lessonId !in completed) {
                completed.add(lessonId)
                prefs[Keys.ACADEMY_COMPLETED] = completed.joinToString(",")
                awarded = lessonPoints + if (quizScorePercent >= 100) 5 else 0
                prefs[Keys.ACADEMY_POINTS] = (prefs[Keys.ACADEMY_POINTS] ?: 0) + awarded
            }
            prefs[Keys.ACADEMY_LAST_LESSON] = lessonId
        }
        return awarded
    }

    suspend fun academyToggleFavorite(lessonId: String) = context.dataStore.edit { prefs ->
        val favs = (prefs[Keys.ACADEMY_FAVORITES] ?: "").split(",").filter { it.isNotBlank() }.toMutableSet()
        if (lessonId in favs) favs.remove(lessonId) else favs.add(lessonId)
        prefs[Keys.ACADEMY_FAVORITES] = favs.joinToString(",")
    }

    suspend fun academySetDownloaded(lessonId: String, downloaded: Boolean) = context.dataStore.edit { prefs ->
        val set = (prefs[Keys.ACADEMY_DOWNLOADED] ?: "").split(",").filter { it.isNotBlank() }.toMutableSet()
        if (downloaded) set.add(lessonId) else set.remove(lessonId)
        prefs[Keys.ACADEMY_DOWNLOADED] = set.joinToString(",")
    }

    suspend fun academySetPlacementLevel(level: String) =
        context.dataStore.edit { it[Keys.ACADEMY_PLACEMENT] = level }

    suspend fun academySetDailyGoal(lessons: Int) =
        context.dataStore.edit { it[Keys.ACADEMY_DAILY_GOAL] = lessons.coerceIn(1, 5) }

    suspend fun academySetReminder(enabled: Boolean) =
        context.dataStore.edit { it[Keys.ACADEMY_REMINDER] = enabled }
}
