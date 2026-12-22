package com.example

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.LayoutDirection
import com.example.data.local.UserSettings
import com.example.model.AppLanguage
import com.example.model.DailyHadithCatalog
import com.example.model.SearchNormalize
import com.example.model.ThematicCatalog
import com.example.model.ThematicVerseRef
import com.example.prayer.PrayerTimesResult
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsSheet
import com.example.ui.state.stringsFor
import com.example.ui.theme.QuranAppTheme
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * سفيان 2026-12-22: mushaf surah search "does not search", and the
 * wilaya picker + settings scroll stutter (scroll a little, stop,
 * continue). Search: «سورة الكهف» / Arabic-Indic digits must match.
 * Scroll: sheets no longer drag (sheetGesturesEnabled=false), so the
 * list owns the gesture; settings list scrolls to deep items.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35])
class SearchAndScrollTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun searchNormalize_surahPrefixDigitsAndArticle() {
        val index = SearchNormalize.indexText("الكهف", "Al-Kahf", "The Cave", "18")
        assertTrue(SearchNormalize.matchesNormalized("سورة الكهف", index))
        assertTrue(SearchNormalize.matchesNormalized("كهف", index))
        assertTrue(SearchNormalize.matchesNormalized("الكهف", index))
        assertTrue(SearchNormalize.matchesNormalized("١٨", index))
        assertTrue(SearchNormalize.matchesNormalized("kahf", index))
        assertFalse(SearchNormalize.matchesNormalized("البقرة", index))
        assertEquals("18", SearchNormalize.normalize("١٨"))
    }

    @Test
    fun mushafSearch_typingFiltersAndTapOpens() {
        var query by mutableStateOf("")
        var opened = -1
        composeRule.setContent {
            QuranAppTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    HomeScreen(
                        settings = UserSettings(),
                        strings = stringsFor(AppLanguage.ARABIC),
                        isArabicUi = true,
                        searchQuery = query,
                        downloadedSurahs = emptySet(),
                        dailyVerse = ThematicVerseRef(
                            94, 6, "Ease", "اليسر", "إِنَّ مَعَ الْعُسْرِ يُسْرًا",
                            "Indeed, with hardship comes ease."
                        ),
                        dailyHadith = DailyHadithCatalog.hadithOfDay(),
                        timeOfDayReflection = ThematicCatalog.ayahForTimeOfDay(17),
                        isFriday = false, isRamadan = false,
                        prayerTimes = PrayerTimesResult(
                            fajr = "06:20", sunrise = "07:45", dhuhr = "12:43",
                            asr = "15:14", maghrib = "17:32", isha = "19:00",
                            hijriDateAr = "12 رجب 1448 هـ", hijriDateEn = "12 Rajab 1448 AH",
                            gregorianDate = "22 December 2026", cityLabel = "بغلية",
                            isFromApi = false
                        ),
                        nextPrayerNameAr = "المغرب", nextPrayerNameEn = "Maghrib",
                        prayerCountdownFlow = MutableStateFlow("00:22:12"),
                        onSearchQueryChange = { query = it },
                        onVoiceSearchQuery = {},
                        onOpenSurah = { surah, _ -> opened = surah },
                        onOpenSettings = {}, onOpenSpiritualTab = {},
                        onListenSurah = {}, onLogTaraweeh = {},
                        onTriggerRandomAyah = {}
                    )
                }
            }
        }
        composeRule.onNodeWithTag("home_surah_filter_input")
            .performClick().performTextInput("سورة الكهف")
        composeRule.waitForIdle()
        assertEquals("سورة الكهف", query)
        composeRule.onNodeWithTag("surah_item_18").assertIsDisplayed()
        composeRule.onNodeWithTag("surah_item_2").assertDoesNotExist()
        composeRule.onNodeWithTag("surah_item_18").performClick()
        composeRule.waitForIdle()
        assertEquals(18, opened)
    }

    @Test
    fun settingsList_scrollsToDeepItems() {
        composeRule.setContent {
            QuranAppTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    SettingsSheet(
                        settings = UserSettings(),
                        strings = stringsFor(AppLanguage.ARABIC),
                        isArabicUi = true,
                        onDismiss = {},
                        onThemeModeChange = {}, onAccentStyleChange = {},
                        onMushafPageStyleChange = {}, onLanguageChange = {},
                        onReadingModeChange = {}, onScriptChange = {},
                        onArabicSizeChange = {}, onTranslationSizeChange = {},
                        onShowTranslationChange = {}, onShowInlineTafsirChange = {},
                        onTajweedColorsChange = {}, onPrimaryTranslationChange = {},
                        onDualTranslationChange = {}, onSecondaryTranslationChange = {},
                        onTafsirChange = {}, onReciterChange = {},
                        onAutoScrollChange = {}, onPageTurnSoundChange = {},
                        onButtonClickSoundChange = {}, onAdhanSoundChange = {},
                        onAdhanVoiceChange = {}
                    )
                }
            }
        }
        composeRule.mainClock.advanceTimeBy(900)
        // Deep scroll in one go: the list (not the sheet) owns scrolling.
        composeRule.onNodeWithTag("settings_list").performScrollToIndex(30)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_close_button").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_list").performScrollToIndex(0)
        composeRule.waitForIdle()
    }
}
