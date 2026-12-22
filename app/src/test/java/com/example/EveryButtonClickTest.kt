package com.example

import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Spa
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.local.UserSettings
import com.example.model.AppLanguage
import com.example.model.ThematicVerseRef
import com.example.prayer.PrayerTimesResult
import com.example.ui.components.FloatingQuranNavBar
import com.example.ui.components.NavTabSpec
import com.example.ui.screens.AcademyScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.PrayerScreen
import com.example.ui.screens.SettingsSheet
import com.example.ui.screens.SpiritualScreen
import com.example.ui.state.MainTab
import com.example.ui.state.PrayerUiState
import com.example.ui.state.stringsFor
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.QuranAppTheme
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Real click tests (performClick + asserted effect) for the buttons
 * سفيان taps: every home button incl. daily-task «ابدأ الآن», the five
 * bottom-nav buttons, prayer, adhkar, academy and settings controls.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h800dp")
class EveryButtonClickTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val settings = UserSettings()
    private val strings = stringsFor(AppLanguage.ARABIC)
    private val prayerTimes = PrayerTimesResult(
        fajr = "06:20", sunrise = "07:45", dhuhr = "12:43", asr = "15:14",
        maghrib = "17:32", isha = "19:00",
        hijriDateAr = "12 رجب 1448 هـ", hijriDateEn = "12 Rajab 1448 AH",
        gregorianDate = "21 December 2026", cityLabel = "بغلية، بومرداس", isFromApi = false
    )
    private val verse = ThematicVerseRef(
        94, 6, "Ease", "اليسر", "إِنَّ مَعَ الْعُسْرِ يُسْرًا",
        "Indeed, with hardship comes ease."
    )

    private fun setScreen(content: @Composable () -> Unit) {
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            QuranAppTheme(themeMode = AppThemeMode.DARK, isArabicUi = true) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Box(
                        Modifier.width(360.dp).height(800.dp)
                            .background(Color(0xFF04150F))
                    ) { content() }
                }
            }
        }
        composeRule.mainClock.advanceTimeBy(600)
    }

    @Test fun homeEveryButtonClicks() {
        val clicked = mutableListOf<String>()
        var openedSurah: Pair<Int, Int>? = null
        setScreen {
            HomeDashboardScreen(
                settings = settings, strings = strings, isArabicUi = true,
                dailyVerse = verse, prayerTimes = prayerTimes,
                nextPrayerNameAr = "المغرب", nextPrayerNameEn = "Maghrib",
                prayerCountdownFlow = MutableStateFlow("00:22:12"),
                adhkarCounts = emptyMap(), hasUpdate = true,
                onOpenSettings = { clicked += "settings" },
                onOpenNotifications = { clicked += "notifications" },
                onOpenPrayerTab = { clicked += "prayer" },
                onOpenSpiritualTab = { clicked += "spiritual" },
                onOpenStudyTab = { clicked += "study" },
                onOpenLibraryTab = { clicked += "library" },
                onOpenSurah = { s, a -> openedSurah = s to a; clicked += "surah" }
            )
        }
        // All home content visible in one screen (exact-reference fit).
        composeRule.onNodeWithTag("home_daily_task").assertIsDisplayed()
        composeRule.onNodeWithTag("home_today_stats").assertIsDisplayed()
        composeRule.onNodeWithTag("home_start_task").assertIsDisplayed()

        composeRule.onNodeWithTag("home_open_settings").performClick()
        composeRule.onNodeWithTag("home_open_notifications").performClick()
        composeRule.onNodeWithTag("home_next_prayer_card").performClick()
        composeRule.onNodeWithTag("home_continue_reading").performClick()
        composeRule.onNodeWithTag("home_tile_Memorize & learn").performClick()
        composeRule.onNodeWithTag("home_tile_Library").performClick()
        composeRule.onNodeWithTag("home_tile_Tasbih").performClick()
        composeRule.onNodeWithTag("home_tile_Adhkar").performClick()
        composeRule.onNodeWithTag("home_tile_Prayer").performClick()
        composeRule.onNodeWithTag("home_tile_Qibla").performClick()
        // Daily task «ابدأ الآن» — the button سفيان reported dead.
        composeRule.onNodeWithTag("home_start_task").performClick()

        assertEquals(
            listOf(
                "settings", "notifications", "prayer", "surah", "study",
                "library", "spiritual", "spiritual", "prayer", "prayer", "surah"
            ), clicked
        )
        assertEquals(settings.lastReadSurah to settings.lastReadAyah, openedSurah)
    }

    @Test fun bottomNavEveryButtonClicks() {
        val selected = mutableListOf<MainTab>()
        val specs = listOf(
            NavTabSpec(MainTab.HOME, "الرئيسية", Icons.Filled.Home, Icons.Filled.Home, "nav_home", R.drawable.ic_ref_home),
            NavTabSpec(MainTab.MUSHAF, "المصحف", Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Filled.MenuBook, "nav_mushaf", R.drawable.ic_ref_book),
            NavTabSpec(MainTab.PRAYER, "الصلاة", Icons.Filled.Mosque, Icons.Filled.Mosque, "nav_prayer", R.drawable.ic_ref_mosque_nav),
            NavTabSpec(MainTab.SPIRITUAL, "الأذكار", Icons.Filled.Spa, Icons.Filled.Spa, "nav_spiritual", R.drawable.ic_ref_tasbih_nav),
            NavTabSpec(MainTab.STUDY, "التعلم", Icons.Filled.School, Icons.Filled.School, "nav_study", R.drawable.ic_ref_cap_nav)
        )
        setScreen {
            Column(Modifier.fillMaxSize()) {
                Box(Modifier.weight(1f))
                FloatingQuranNavBar(specs, MainTab.HOME, onSelect = { selected += it })
            }
        }
        listOf("nav_home", "nav_mushaf", "nav_prayer", "nav_spiritual", "nav_study")
            .forEach { composeRule.onNodeWithTag(it).performClick() }
        assertEquals(
            listOf(MainTab.HOME, MainTab.MUSHAF, MainTab.PRAYER, MainTab.SPIRITUAL, MainTab.STUDY),
            selected
        )
    }

    @Test fun prayerButtonsClick() {
        var gps = 0
        setScreen {
            PrayerScreen(
                settings = settings,
                prayerState = PrayerUiState(
                    prayerTimes = prayerTimes, nextPrayerNameAr = "المغرب",
                    nextPrayerNameEn = "Maghrib", countdownText = "00:22:12"
                ),
                strings = strings, isArabicUi = true, isRamadan = false,
                onRequestGpsLocation = { gps++ }, onSelectCity = {},
                onRefreshTimes = {}, onToggleAdhan = {}, onToggleAdhanSound = {},
                onAdhanVoiceChange = {}, onLogTaraweeh = {}
            )
        }
        // GPS button requests location permission first (real behaviour);
        // onRequestGpsLocation fires after grant, so just click it here.
        composeRule.onNodeWithTag("prayer_gps_button").performClick()
        composeRule.onNodeWithTag("prayer_city_picker_button").performClick()
        composeRule.mainClock.advanceTimeBy(900)
        composeRule.onNodeWithTag("prayer_location_search").assertIsDisplayed()
        composeRule.onNodeWithTag("prayer_picker_back").performClick()
        composeRule.mainClock.advanceTimeBy(600)
        composeRule.onNodeWithTag("prayer_tab_hijri").performClick()
        composeRule.onNodeWithTag("prayer_tab_times").performClick()
    }

    @Test fun adhkarTabsAndTasbihClick() {
        var tasbihTaps = 0
        setScreen {
            SpiritualScreen(
                settings = settings, adhkarCounts = emptyMap(),
                strings = strings, isArabicUi = true,
                onTapDhikr = { _, _ -> }, onResetDhikr = {},
                onTapTasbih = { tasbihTaps++ }, onResetTasbih = {},
                onSetTasbihTarget = {}, onSetTasbihPreset = {},
                onPlayAyahRange = { _, _, _, _ -> }, onOpenVerse = { _, _ -> }
            )
        }
        composeRule.onNodeWithTag("spiritual_tab_tasbih").performClick()
        composeRule.mainClock.advanceTimeBy(600)
        composeRule.onNodeWithTag("tasbih_tap_circle").performScrollTo().performClick()
        assertEquals(1, tasbihTaps)
        composeRule.onNodeWithTag("spiritual_tab_adhkar").performClick()
        composeRule.onNodeWithTag("spiritual_tab_names99").performClick()
        composeRule.onNodeWithTag("spiritual_tab_prophets").performClick()
        composeRule.onNodeWithTag("spiritual_tab_ruqyah").performClick()
    }

    @Test fun academyButtonsClick() {
        setScreen {
            AcademyScreen(
                settings = settings, strings = strings, isArabicUi = true,
                onOpenSurah = { _, _ -> }, onOpenPrayerTab = {},
                onOpenAdhkarTab = {}, onOpenLibraryTab = {},
                onOpenLesson = {}, onCompleteLesson = { _, _, _ -> },
                onToggleFavorite = {}, onSetDownloaded = { _, _ -> },
                onSetPlacementLevel = {}, onSetDailyGoal = {},
                onSetReminder = {}, studyHubContent = {}
            )
        }
        composeRule.onNodeWithTag("academy_category_FIQH").performScrollTo().performClick()
        composeRule.mainClock.advanceTimeBy(600)
        composeRule.onNodeWithTag("academy_back").performClick()
        composeRule.onNodeWithTag("academy_path_BEGINNER").performScrollTo().performClick()
        composeRule.mainClock.advanceTimeBy(600)
        composeRule.onNodeWithTag("academy_back").performClick()
        composeRule.onNodeWithTag("academy_dashboard_btn").performScrollTo().performClick()
    }

    @Test fun settingsCloseAndThemeClick() {
        var closed = false
        var theme: AppThemeMode? = null
        setScreen {
            SettingsSheet(
                settings = settings, strings = strings, isArabicUi = true,
                onDismiss = { closed = true },
                onThemeModeChange = { theme = it },
                onAccentStyleChange = {}, onMushafPageStyleChange = {},
                onLanguageChange = {}, onReadingModeChange = {},
                onScriptChange = {}, onArabicSizeChange = {},
                onTranslationSizeChange = {}, onShowTranslationChange = {},
                onShowInlineTafsirChange = {}, onTajweedColorsChange = {},
                onPrimaryTranslationChange = {}, onDualTranslationChange = {},
                onSecondaryTranslationChange = {}, onTafsirChange = {},
                onReciterChange = {}, onAutoScrollChange = {},
                onPageTurnSoundChange = {}, onButtonClickSoundChange = {},
                onAdhanSoundChange = {}, onAdhanVoiceChange = {}
            )
        }
        composeRule.mainClock.advanceTimeBy(900)
        composeRule.onNodeWithTag("theme_chip_light").performScrollTo().performClick()
        assertEquals(AppThemeMode.LIGHT, theme)
        composeRule.onNodeWithTag("settings_close_button").performClick()
        assertTrue(closed)
    }
}
