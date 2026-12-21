package com.example

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Spa
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.LayoutDirection
import com.example.data.local.UserSettings
import com.example.model.AppLanguage
import com.example.model.ThematicVerseRef
import com.example.prayer.PrayerTimesResult
import com.example.ui.components.FloatingQuranNavBar
import com.example.ui.components.NavTabSpec
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.state.MainTab
import com.example.ui.state.stringsFor
import com.example.ui.theme.QuranAppTheme
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * سفيان's requirement: every bottom-nav button is an independent clickable
 * Compose element (own icon/label/arch shape) with animated gold glow on
 * the active tab — never the reference image as a whole nav-bar picture.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35])
class HomeDesignNavTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun specs() = listOf(
        NavTabSpec(MainTab.HOME, "الرئيسية", Icons.Filled.Home, Icons.Filled.Home, "nav_home"),
        NavTabSpec(MainTab.MUSHAF, "المصحف", Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Filled.MenuBook, "nav_mushaf"),
        NavTabSpec(MainTab.PRAYER, "الصلاة", Icons.Filled.Mosque, Icons.Filled.Mosque, "nav_prayer"),
        NavTabSpec(MainTab.SPIRITUAL, "الأذكار", Icons.Filled.Spa, Icons.Filled.Spa, "nav_spiritual"),
        NavTabSpec(MainTab.STUDY, "التعلم", Icons.Filled.School, Icons.Filled.School, "nav_study")
    )

    @Test
    fun eachBottomNavButton_isIndependentlyClickable_andMovesActiveTab() {
        var selected by mutableStateOf(MainTab.HOME)
        composeRule.setContent {
            QuranAppTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    FloatingQuranNavBar(
                        items = specs(),
                        selectedTab = selected,
                        onSelect = { selected = it }
                    )
                }
            }
        }
        val tagsToTabs = listOf(
            "nav_mushaf" to MainTab.MUSHAF,
            "nav_prayer" to MainTab.PRAYER,
            "nav_spiritual" to MainTab.SPIRITUAL,
            "nav_study" to MainTab.STUDY,
            "nav_home" to MainTab.HOME
        )
        tagsToTabs.forEach { (tag, tab) ->
            composeRule.onNodeWithTag(tag).assertIsDisplayed().performClick()
            composeRule.waitForIdle()
            assertEquals(tab, selected)
        }
    }

    @Test
    fun homeDashboard_rendersReferenceSections_andTilesNavigate() {
        var opened = ""
        composeRule.setContent {
            QuranAppTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    HomeDashboardScreen(
                        settings = UserSettings(),
                        strings = stringsFor(AppLanguage.ARABIC),
                        isArabicUi = true,
                        dailyVerse = ThematicVerseRef(
                            surahNumber = 94, ayahNumber = 6,
                            titleEn = "Ease", titleAr = "اليسر",
                            arabicSnippet = "إِنَّ مَعَ الْعُسْرِ يُسْرًا",
                            translationSnippet = "Indeed, with hardship comes ease."
                        ),
                        prayerTimes = PrayerTimesResult(
                            fajr = "06:20", sunrise = "07:45", dhuhr = "12:43",
                            asr = "15:14", maghrib = "17:32", isha = "19:00",
                            hijriDateAr = "12 رجب 1448 هـ", hijriDateEn = "12 Rajab 1448 AH",
                            gregorianDate = "21 December 2026", cityLabel = "الجزائر",
                            isFromApi = false
                        ),
                        nextPrayerNameAr = "المغرب",
                        nextPrayerNameEn = "Maghrib",
                        prayerCountdownFlow = MutableStateFlow("00:22:12"),
                        adhkarCounts = emptyMap(),
                        hasUpdate = false,
                        onOpenSettings = { opened = "settings" },
                        onOpenNotifications = { opened = "notifications" },
                        onOpenPrayerTab = { opened = "prayer" },
                        onOpenSpiritualTab = { opened = "spiritual" },
                        onOpenStudyTab = { opened = "study" },
                        onOpenLibraryTab = { opened = "library" },
                        onOpenSurah = { _, _ -> opened = "surah" }
                    )
                }
            }
        }
        composeRule.onNodeWithTag("home_hero").assertIsDisplayed()
        composeRule.onNodeWithTag("home_next_prayer_card").assertIsDisplayed()
        composeRule.onNodeWithTag("home_ayah_of_day").assertIsDisplayed()
        composeRule.onNodeWithTag("home_open_settings").performClick()
        composeRule.waitForIdle()
        assertEquals("settings", opened)
    }
}
