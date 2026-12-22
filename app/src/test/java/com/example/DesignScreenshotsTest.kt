package com.example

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
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.local.UserSettings
import com.example.model.AppLanguage
import com.example.model.ThematicCatalog
import com.example.model.ThematicVerseRef
import com.example.prayer.PrayerTimesResult
import com.example.ui.components.FloatingQuranNavBar
import com.example.ui.components.NavTabSpec
import com.example.ui.screens.AcademyScreen
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.PrayerScreen
import com.example.ui.screens.SettingsSheet
import com.example.ui.screens.SpiritualScreen
import com.example.ui.screens.StudyHubScreen
import com.example.ui.state.ExploreUiState
import com.example.ui.state.LibraryUiState
import com.example.ui.state.MainTab
import com.example.ui.state.PrayerUiState
import com.example.ui.state.stringsFor
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.QuranAppTheme
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Renders each major screen at phone width (360x800dp) in the new
 * emerald/gold identity and writes PNGs to screenshots-out/ for visual
 * comparison against سفيان's references. Rendered previews, not device
 * screenshots.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h800dp")
class DesignScreenshotsTest {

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

    private fun drawRoot(): android.graphics.Bitmap {
        composeRule.mainClock.advanceTimeBy(900)
        val view = composeRule.activity.window.decorView
        val w = (360 * view.resources.displayMetrics.density).toInt()
        val h = (800 * view.resources.displayMetrics.density).toInt()
        view.measure(
            android.view.View.MeasureSpec.makeMeasureSpec(w, android.view.View.MeasureSpec.EXACTLY),
            android.view.View.MeasureSpec.makeMeasureSpec(h, android.view.View.MeasureSpec.EXACTLY)
        )
        view.layout(0, 0, w, h)
        val bitmap = android.graphics.Bitmap.createBitmap(w, h, android.graphics.Bitmap.Config.ARGB_8888)
        view.draw(android.graphics.Canvas(bitmap))
        return bitmap
    }

    private fun capture(name: String, fontScale: Float = 1f, content: @Composable () -> Unit) {
        // Infinite animations (countdown pulse etc.) never reach idle:
        // drive the clock manually and capture a settled frame.
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(baseDensity.density, fontScale)
            ) {
            QuranAppTheme(themeMode = AppThemeMode.DARK, isArabicUi = true) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Box(
                        Modifier
                            .width(360.dp).height(800.dp)
                            .background(androidx.compose.ui.graphics.Color(0xFF04150F))
                            .testTag("shot_root")
                    ) { content() }
                }
            }
            }
        }
        val bitmap = drawRoot()
        val dir = File("screenshots-out").apply { mkdirs() }
        FileOutputStream(File(dir, "$name.png")).use { out ->
            bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, out)
        }
    }

    private fun navSpecs() = listOf(
        NavTabSpec(MainTab.HOME, "الرئيسية", Icons.Filled.Home, Icons.Filled.Home, "nav_home", com.example.R.drawable.ic_ref_home),
        NavTabSpec(MainTab.MUSHAF, "المصحف", Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Filled.MenuBook, "nav_mushaf", com.example.R.drawable.ic_ref_book),
        NavTabSpec(MainTab.PRAYER, "الصلاة", Icons.Filled.Mosque, Icons.Filled.Mosque, "nav_prayer", com.example.R.drawable.ic_ref_mosque_nav),
        NavTabSpec(MainTab.SPIRITUAL, "الأذكار", Icons.Filled.Spa, Icons.Filled.Spa, "nav_spiritual", com.example.R.drawable.ic_ref_tasbih_nav),
        NavTabSpec(MainTab.STUDY, "التعلم", Icons.Filled.School, Icons.Filled.School, "nav_study", com.example.R.drawable.ic_ref_cap_nav)
    )

    @Test fun homeWithNav() = capture("01-home-nav") {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f)) {
                HomeDashboardScreen(
                    settings = settings, strings = strings, isArabicUi = true,
                    dailyVerse = verse, prayerTimes = prayerTimes,
                    nextPrayerNameAr = "المغرب", nextPrayerNameEn = "Maghrib",
                    prayerCountdownFlow = MutableStateFlow("00:22:12"),
                    adhkarCounts = emptyMap(), hasUpdate = true,
                    onOpenSettings = {}, onOpenNotifications = {},
                    onOpenPrayerTab = {}, onOpenSpiritualTab = {},
                    onOpenStudyTab = {}, onOpenLibraryTab = {},
                    onOpenSurah = { _, _ -> }
                )
            }
            FloatingQuranNavBar(navSpecs(), MainTab.HOME, onSelect = {})
        }
    }

    @Test fun mushaf() = capture("02-mushaf") {
        HomeScreen(
            settings = settings, strings = strings, isArabicUi = true,
            searchQuery = "", downloadedSurahs = emptySet(),
            dailyVerse = verse,
            dailyHadith = com.example.model.DailyHadithCatalog.hadithOfDay(),
            timeOfDayReflection = ThematicCatalog.ayahForTimeOfDay(17),
            isFriday = false, isRamadan = false,
            prayerTimes = prayerTimes,
            nextPrayerNameAr = "المغرب", nextPrayerNameEn = "Maghrib",
            prayerCountdownFlow = MutableStateFlow("00:22:12"),
            onSearchQueryChange = {}, onVoiceSearchQuery = {},
            onOpenSurah = { _, _ -> }, onOpenSettings = {},
            onOpenSpiritualTab = {}, onListenSurah = {},
            onLogTaraweeh = {}, onTriggerRandomAyah = {}
        )
    }

    @Test fun prayer() = capture("03-prayer") {
        PrayerScreen(
            settings = settings,
            prayerState = PrayerUiState(
                prayerTimes = prayerTimes, nextPrayerNameAr = "المغرب",
                nextPrayerNameEn = "Maghrib", countdownText = "00:22:12"
            ),
            strings = strings, isArabicUi = true, isRamadan = false,
            onRequestGpsLocation = {}, onSelectCity = {}, onRefreshTimes = {},
            onToggleAdhan = {}, onToggleAdhanSound = {}, onAdhanVoiceChange = {},
            onLogTaraweeh = {}
        )
    }

    @Test fun adhkar() = capture("04-adhkar") {
        SpiritualScreen(
            settings = settings, adhkarCounts = emptyMap(),
            strings = strings, isArabicUi = true,
            onTapDhikr = { _, _ -> }, onResetDhikr = {},
            onTapTasbih = {}, onResetTasbih = {},
            onSetTasbihTarget = {}, onSetTasbihPreset = {},
            onPlayAyahRange = { _, _, _, _ -> }, onOpenVerse = { _, _ -> }
        )
    }

    @Test fun study() = capture("05-study") {
        StudyHubScreen(
            settings = settings, strings = strings, isArabicUi = true,
            hifzProgress = emptyList(),
            onStartHifzSurah = {}, onSetDailyGoal = {}, onMarkReviewed = {},
            onListenVerse = { _, _ -> }, onPlayAyahRange = { _, _, _, _ -> },
            onOpenVerseInReader = { _, _ -> }, onQuizScoreSaved = {},
            onSetKhatmahDays = {}, onLogKhatmahPages = {}, onResetKhatmah = {},
            onOpenKhatmahPortion = {}, onToggleKidsSurah = {}
        )
    }

    @Test fun library() = capture("06-library") {
        LibraryScreen(
            settings = settings, exploreState = ExploreUiState(),
            bookmarks = emptyList(), downloadedSurahs = emptySet(),
            downloadedAudio = emptyList(), libraryState = LibraryUiState(),
            strings = strings, isArabicUi = true,
            onQueryChange = {}, onVoiceSearchQuery = {}, onSearchSubmit = {},
            onOpenVerse = { _, _ -> }, onSaveBookmarkNote = { _, _ -> },
            onDeleteBookmark = {}, onDownloadSurahText = {},
            onRemoveOfflineSurahText = {}, onDownloadJuzAmma = {},
            onClearAllDownloads = {}, onDownloadSurahAudio = { _, _ -> },
            onDeleteSurahAudio = { _, _ -> }, onReciterSelected = {}
        )
    }

    @Test fun academyFlow() {
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            QuranAppTheme(themeMode = AppThemeMode.DARK, isArabicUi = true) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Box(
                        Modifier.width(360.dp).height(800.dp)
                            .background(androidx.compose.ui.graphics.Color(0xFF04150F))
                            .testTag("shot_root")
                    ) {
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
                }
            }
        }
        fun shot(name: String) {
            composeRule.mainClock.autoAdvance = false
            val bitmap = drawRoot()
            composeRule.mainClock.autoAdvance = true
            val dir = File("screenshots-out").apply { mkdirs() }
            FileOutputStream(File(dir, "$name.png")).use { out ->
                bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, out)
            }
        }
        shot("07-academy-home")
        composeRule.onNodeWithTag("academy_category_FIQH").performScrollTo().performClick()
        shot("08-academy-category")
        composeRule.onNodeWithTag("academy_back").performClick()
        composeRule.onNodeWithTag("academy_path_BEGINNER").performScrollTo().performClick()
        shot("09-academy-path")
        composeRule.onNodeWithTag("academy_back").performClick()
        composeRule.onNodeWithTag("academy_dashboard_btn").performScrollTo().performClick()
        shot("10-academy-dashboard")
    }

    @Test fun homeLargeFont() = capture("15-home-largefont", fontScale = 1.3f) {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f)) {
                HomeDashboardScreen(
                    settings = settings, strings = strings, isArabicUi = true,
                    dailyVerse = verse, prayerTimes = prayerTimes,
                    nextPrayerNameAr = "المغرب", nextPrayerNameEn = "Maghrib",
                    prayerCountdownFlow = MutableStateFlow("01:27:02"),
                    adhkarCounts = emptyMap(), hasUpdate = true,
                    onOpenSettings = {}, onOpenNotifications = {},
                    onOpenPrayerTab = {}, onOpenSpiritualTab = {},
                    onOpenStudyTab = {}, onOpenLibraryTab = {},
                    onOpenSurah = { _, _ -> }
                )
            }
            FloatingQuranNavBar(navSpecs(), MainTab.HOME, onSelect = {})
        }
    }

    @Test fun homeHugeFont() = capture("17-home-hugefont", fontScale = 1.5f) {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f)) {
                HomeDashboardScreen(
                    settings = settings, strings = strings, isArabicUi = true,
                    dailyVerse = verse, prayerTimes = prayerTimes,
                    nextPrayerNameAr = "المغرب", nextPrayerNameEn = "Maghrib",
                    prayerCountdownFlow = MutableStateFlow("00:24:00"),
                    adhkarCounts = emptyMap(), hasUpdate = true,
                    onOpenSettings = {}, onOpenNotifications = {},
                    onOpenPrayerTab = {}, onOpenSpiritualTab = {},
                    onOpenStudyTab = {}, onOpenLibraryTab = {},
                    onOpenSurah = { _, _ -> }
                )
            }
            FloatingQuranNavBar(navSpecs(), MainTab.HOME, onSelect = {})
        }
    }

    @Test fun prayerLargeFont() = capture("16-prayer-largefont", fontScale = 1.3f) {
        PrayerScreen(
            settings = settings,
            prayerState = PrayerUiState(
                prayerTimes = prayerTimes, nextPrayerNameAr = "المغرب",
                nextPrayerNameEn = "Maghrib", countdownText = "01:26:30",
                errorMessage = "تعذّر تحديد الموقع. فعّل خدمة الموقع (GPS) أو اختر المدينة يدويًا."
            ),
            strings = strings, isArabicUi = true, isRamadan = false,
            onRequestGpsLocation = {}, onSelectCity = {}, onRefreshTimes = {},
            onToggleAdhan = {}, onToggleAdhanSound = {}, onAdhanVoiceChange = {},
            onLogTaraweeh = {}
        )
    }

    @Test fun settings() = capture("14-settings") {
        SettingsSheet(
            settings = settings, strings = strings, isArabicUi = true,
            onDismiss = {}, onThemeModeChange = {}, onAccentStyleChange = {},
            onMushafPageStyleChange = {}, onLanguageChange = {},
            onReadingModeChange = {}, onScriptChange = {},
            onArabicSizeChange = {}, onTranslationSizeChange = {},
            onShowTranslationChange = {}, onShowInlineTafsirChange = {},
            onTajweedColorsChange = {}, onPrimaryTranslationChange = {},
            onDualTranslationChange = {}, onSecondaryTranslationChange = {},
            onTafsirChange = {}, onReciterChange = {}, onAutoScrollChange = {},
            onPageTurnSoundChange = {}, onButtonClickSoundChange = {},
            onAdhanSoundChange = {}, onAdhanVoiceChange = {}
        )
    }

    @Test fun adminPanel() {
        val ctx = androidx.test.core.app.ApplicationProvider
            .getApplicationContext<android.content.Context>()
        if (com.google.firebase.FirebaseApp.getApps(ctx).isEmpty()) {
            com.google.firebase.FirebaseApp.initializeApp(
                ctx,
                com.google.firebase.FirebaseOptions.Builder()
                    .setApplicationId("1:0:android:0")
                    .setApiKey("test")
                    .setProjectId("test")
                    .build()
            )
        }
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            QuranAppTheme(themeMode = AppThemeMode.DARK, isArabicUi = true) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Box(
                        Modifier.width(360.dp).height(800.dp)
                            .background(androidx.compose.ui.graphics.Color(0xFF04150F))
                            .testTag("shot_root")
                    ) { AdminPanelScreen(onClose = {}) }
                }
            }
        }
        val bitmap = drawRoot()
        val dir = File("screenshots-out").apply { mkdirs() }
        FileOutputStream(File(dir, "13-admin-panel.png")).use { out ->
            bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, out)
        }
    }
}
