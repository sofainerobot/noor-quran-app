package com.example

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.LayoutDirection
import com.example.admin.AppRemoteConfig
import com.example.admin.ImageRequirements
import com.example.admin.RemoteConfigStore
import com.example.data.local.UserSettings
import com.example.model.AppLanguage
import com.example.model.ThematicVerseRef
import com.example.prayer.PrayerTimesResult
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.state.allAdminTextLines
import com.example.ui.state.stringsFor
import com.example.ui.state.withTextOverrides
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
 * سفيان 2026-12-22: he edited the salawat in the admin panel and it
 * never changed in the app (the line was hardcoded and no admin field
 * reached the dashboard). These tests pin the edit -> app path: admin
 * texts override home lines and every AppStrings line (nav included),
 * blank keeps the built-in, and applyTexts reflects immediately.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35])
class AdminTextsTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun catalog_coversSalawatHomeAndNavLines() {
        val keys = allAdminTextLines().map { it.key }.toSet()
        assertTrue("salawat" in keys)
        assertTrue("greeting" in keys)
        assertTrue("ayahOfDay" in keys)
        assertTrue("tileStudy" in keys)
        assertTrue("dailyTasks" in keys)
        assertTrue("homeTab" in keys)
        assertTrue("mushafTab" in keys)
        assertTrue("prayerTab" in keys)
        assertTrue("settingsTitle" in keys)
        assertTrue(keys.size > 130)
    }

    @Test
    fun textOverrides_applyToAppStrings_blankKeepsBuiltIn() {
        val base = stringsFor(AppLanguage.ARABIC)
        val edited = base.withTextOverrides(
            mapOf("homeTab" to "بيتي", "prayerTab" to "  ", "settingsTitle" to "ضبطي")
        )
        assertEquals("بيتي", edited.homeTab)
        assertEquals(base.prayerTab, edited.prayerTab)
        assertEquals("ضبطي", edited.settingsTitle)
        assertEquals(base.mushafTab, edited.mushafTab)
    }

    @Test
    fun applyTexts_reflectsImmediatelyInConfigFlow() {
        RemoteConfigStore.applyTexts(mapOf("salawat" to "صلاة معدلة", "greeting" to ""))
        assertEquals("صلاة معدلة", RemoteConfigStore.config.value.texts["salawat"])
        assertTrue("greeting" !in RemoteConfigStore.config.value.texts)
        RemoteConfigStore.applyTexts(emptyMap())
        assertTrue(RemoteConfigStore.config.value.texts.isEmpty())
    }

    @Test
    fun dashboard_showsAdminEditedSalawatGreetingAndTile() {
        val config = AppRemoteConfig(
            texts = mapOf(
                "salawat" to "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ ﷺ معدلة",
                "greeting" to "أهلاً بك يا سفيان",
                "tileLibrary" to "مكتبتي"
            )
        )
        composeRule.setContent {
            QuranAppTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    HomeDashboardScreen(
                        remoteConfig = config,
                        settings = UserSettings(),
                        strings = stringsFor(AppLanguage.ARABIC)
                            .withTextOverrides(config.texts),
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
                            gregorianDate = "22 December 2026", cityLabel = "بغلية",
                            isFromApi = false
                        ),
                        nextPrayerNameAr = "المغرب",
                        nextPrayerNameEn = "Maghrib",
                        prayerCountdownFlow = MutableStateFlow("00:22:12"),
                        adhkarCounts = emptyMap(),
                        hasUpdate = false,
                        onOpenSettings = {},
                        onOpenNotifications = {},
                        onOpenPrayerTab = {},
                        onOpenSpiritualTab = {},
                        onOpenStudyTab = {},
                        onOpenLibraryTab = {},
                        onOpenSurah = { _, _ -> }
                    )
                }
            }
        }
        composeRule.onNodeWithTag("home_salawat").assertIsDisplayed()
        composeRule.onNodeWithText("اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ ﷺ معدلة").assertIsDisplayed()
        composeRule.onNodeWithText("أهلاً بك يا سفيان").assertIsDisplayed()
        composeRule.onNodeWithText("مكتبتي").assertIsDisplayed()
    }

    @Test
    fun dashboard_legacyTopBannerEdit_becomesSalawat() {
        // The edit سفيان already saved in the old top-banner field must
        // show as the salawat line without re-entering it.
        val config = AppRemoteConfig(
            topBannerText = "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ ﷺ",
            topBannerEnabled = true
        )
        composeRule.setContent {
            QuranAppTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    HomeDashboardScreen(
                        remoteConfig = config,
                        settings = UserSettings(),
                        strings = stringsFor(AppLanguage.ARABIC),
                        isArabicUi = true,
                        dailyVerse = ThematicVerseRef(
                            surahNumber = 94, ayahNumber = 6,
                            titleEn = "Ease", titleAr = "اليسر",
                            arabicSnippet = "إِنَّ مَعَ الْعُسْرِ يُسْرًا",
                            translationSnippet = "Indeed, with hardship comes ease."
                        ),
                        prayerTimes = null,
                        nextPrayerNameAr = "",
                        nextPrayerNameEn = "",
                        prayerCountdownFlow = null,
                        adhkarCounts = emptyMap(),
                        hasUpdate = false,
                        onOpenSettings = {},
                        onOpenNotifications = {},
                        onOpenPrayerTab = {},
                        onOpenSpiritualTab = {},
                        onOpenStudyTab = {},
                        onOpenLibraryTab = {},
                        onOpenSurah = { _, _ -> }
                    )
                }
            }
        }
        composeRule.onNodeWithText("اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ ﷺ")
            .assertIsDisplayed()
    }

    @Test
    fun imageRequirements_rejectUnsuitableSizesWithRequiredSize() {
        assertEquals(null, ImageRequirements.heroError(1680, 640))
        assertEquals(null, ImageRequirements.heroError(1344, 512))
        val heroBad = ImageRequirements.heroError(1024, 1024)
        assertTrue(heroBad != null && "1680×640" in heroBad)
        assertTrue(ImageRequirements.heroError(800, 305) != null)
        assertEquals(null, ImageRequirements.iconError(1024, 1024))
        assertEquals(null, ImageRequirements.iconError(512, 512))
        val iconBad = ImageRequirements.iconError(1024, 768)
        assertTrue(iconBad != null && "1024×1024" in iconBad)
        assertTrue(ImageRequirements.iconError(256, 256) != null)
    }

    @Test
    fun adminPickedImages_applyImmediately() {
        com.example.admin.RemoteConfigStore.applyImages(
            "https://example.com/hero.jpg", "https://example.com/icon.png"
        )
        val cfg = com.example.admin.RemoteConfigStore.config.value
        assertEquals("https://example.com/hero.jpg", cfg.heroImageUrl)
        assertEquals("https://example.com/icon.png", cfg.iconImageUrl)
        com.example.admin.RemoteConfigStore.applyImages("", "")
        assertEquals("", com.example.admin.RemoteConfigStore.config.value.heroImageUrl)
    }
}
