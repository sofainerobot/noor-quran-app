package com.example

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Mosque
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.LocalButtonSoundEnabled
import com.example.model.AppLanguage
import com.example.ui.components.AudioPlayerBar
import com.example.ui.components.FloatingQuranNavBar
import com.example.ui.components.LightConfettiOverlay
import com.example.ui.components.NavTabSpec
import com.example.ui.components.LanternRain
import com.example.ui.components.NoorQuranSplashOverlay
import com.example.ui.components.RandomAyahDialog
import com.example.ui.screens.AcademyScreen
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.PrayerScreen
import com.example.ui.screens.ReaderScreen
import com.example.ui.screens.SettingsSheet
import com.example.ui.screens.SpiritualScreen
import com.example.ui.screens.StudyHubScreen
import com.example.ui.state.MainTab
import com.example.ui.state.QuranViewModel
import com.example.ui.state.stringsFor
import com.example.ui.state.withTextOverrides
import com.example.ui.theme.QuranAppTheme
import com.example.update.AppUpdateChecker
import com.example.update.AppUpdateInfo
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.update.UpdateDownloadProgress
import kotlin.math.sqrt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Re-arm adhan alarms + persistent prayer notification on every
        // entry, so they are always showing/scheduled.
        runCatching { com.example.prayer.PrayerAlarmStore.restoreAll(this) }
        enableEdgeToEdge()
        setContent {
            QuranAppRoot()
        }
    }

    override fun onResume() {
        super.onResume()
        runCatching { com.example.prayer.PrayerAlarmStore.restoreAll(this) }
    }
}

@Composable
fun QuranAppRoot(
    viewModel: QuranViewModel = viewModel()
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val scrollToTopBus = remember { com.example.ui.components.ScrollToTopBus() }
    val homeSearch by viewModel.homeSearchQuery.collectAsStateWithLifecycle()
    val readerState by viewModel.readerState.collectAsStateWithLifecycle()
    val exploreState by viewModel.exploreState.collectAsStateWithLifecycle()
    val libraryState by viewModel.libraryState.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val downloadedSurahs by viewModel.downloadedSurahs.collectAsStateWithLifecycle()
    val downloadedAudio by viewModel.downloadedAudio.collectAsStateWithLifecycle()
    val hifzProgress by viewModel.hifzProgress.collectAsStateWithLifecycle()
    val prayerState by viewModel.prayerState.collectAsStateWithLifecycle()
    val adhkarCounts by viewModel.adhkarCounts.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val showSettings by viewModel.showSettingsSheet.collectAsStateWithLifecycle()
    val celebrationMessage by viewModel.celebrationMessage.collectAsStateWithLifecycle()
    val randomAyahPopup by viewModel.randomAyahPopup.collectAsStateWithLifecycle()

    val isArabicUi = settings.appLanguage == AppLanguage.ARABIC
    val remoteConfig by com.example.admin.RemoteConfigStore.config.collectAsStateWithLifecycle()
    // Admin-panel line edits apply live to every AppStrings line
    // (nav labels, titles, settings...) without a rebuild.
    val strings = remember(settings.appLanguage, remoteConfig.texts) {
        stringsFor(settings.appLanguage).withTextOverrides(remoteConfig.texts)
    }
    val layoutDirection = if (isArabicUi) LayoutDirection.Rtl else LayoutDirection.Ltr
    val context = LocalContext.current
    var showSplash by rememberSaveable { mutableStateOf(true) }
    var availableUpdate by remember { mutableStateOf<AppUpdateInfo?>(null) }
    // Session-only dismissal of the optional update prompt; it returns
    // on the next launch. Mandatory updates cannot be dismissed.
    var dismissedUpdateCode by remember {
        mutableStateOf(
            context.getSharedPreferences("app_update", Context.MODE_PRIVATE)
                .getLong("dismissed_code", 0L)
        )
    }
    var showAdminPanel by remember { mutableStateOf(false) }
    // Admin launcher-icon choice applies live on every install.
    LaunchedEffect(remoteConfig.iconChoice) {
        if (remoteConfig.iconChoice.isNotBlank()) {
            com.example.admin.AppIconManager.apply(context, remoteConfig.iconChoice)
        }
    }
    val remotePrimary = remember(remoteConfig.primaryColorHex) {
        val hex = remoteConfig.primaryColorHex.trim().removePrefix("#")
        if (hex.length == 6) {
            runCatching {
                androidx.compose.ui.graphics.Color(
                    android.graphics.Color.parseColor("#$hex")
                )
            }.getOrNull()
        } else null
    }
    // Ask for notification permission once (owner pushes + adhan need it);
    // never nag again — the prayer toggles re-ask in context if needed.
    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            val prefs = context.getSharedPreferences("admin_notifications", Context.MODE_PRIVATE)
            if (!prefs.getBoolean("notif_permission_asked", false)) {
                prefs.edit().putBoolean("notif_permission_asked", true).apply()
                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
    // First-open adhan setup: working adhan apps ask for every
    // permission up front with a clear screen. Show once per version
    // while any of exact-alarm / notifications / full-screen /
    // battery exemption is missing.
    var showAdhanSetup by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as android.app.AlarmManager
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        val pm = context.getSystemService(Context.POWER_SERVICE) as android.os.PowerManager
        val missing = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !am.canScheduleExactAlarms()) ||
            !nm.areNotificationsEnabled() ||
            (Build.VERSION.SDK_INT >= 34 && !nm.canUseFullScreenIntent()) ||
            !pm.isIgnoringBatteryOptimizations(context.packageName)
        val prefs = context.getSharedPreferences("adhan_prefs", Context.MODE_PRIVATE)
        val shownFor = prefs.getInt("adhan_setup_shown_code", 0)
        val code = AppUpdateChecker.currentVersionCode(context).toInt()
        if (missing && shownFor < code) {
            prefs.edit().putInt("adhan_setup_shown_code", code).apply()
            showAdhanSetup = true
        }
        if (com.example.prayer.PrayerAlarmStore.keepAliveEnabled(context)) {
            com.example.prayer.PrayerKeepAliveService.start(context)
        }
    }
    if (showAdhanSetup) {
        AlertDialog(
            onDismissRequest = { showAdhanSetup = false },
            title = { Text(if (isArabicUi) "إعداد الأذان ليعمل والهاتف مغلق" else "Set up the adhan so it sounds with the phone closed") },
            text = {
                Text(
                    if (isArabicUi)
                        com.example.prayer.AdhanSetupIntents.wizardTextAr()
                    else
                        com.example.prayer.AdhanSetupIntents.wizardTextEn()
                )
            },
            confirmButton = {
                TextButton(onClick = { showAdhanSetup = false; viewModel.openSettings(true) }) {
                    Text(if (isArabicUi) "فتح الإعدادات" else "Open settings")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAdhanSetup = false }) {
                    Text(if (isArabicUi) "لاحقًا" else "Later")
                }
            }
        )
    }
    LaunchedEffect(Unit) {
        AppUpdateChecker.schedulePeriodicCheck(context)
        availableUpdate = AppUpdateChecker.check(context)
    }
    // Admin-panel update (config/app) takes precedence over the GitHub
    // version.json check; both feed the same dialog/download flow.
    // The professional branch only installs GitHub-hosted APKs, so a
    // remote update pointing elsewhere is ignored rather than trapping
    // the user in a mandatory prompt that can never download.
    val remoteUpdate = remember(remoteConfig, context) {
        if (remoteConfig.updateVersionCode > AppUpdateChecker.currentVersionCode(context) &&
            AppUpdateChecker.isAllowedApkUrl(remoteConfig.updateApkUrl.trim())
        ) {
            AppUpdateInfo(
                versionCode = remoteConfig.updateVersionCode,
                versionName = remoteConfig.updateVersionName
                    .ifBlank { remoteConfig.updateVersionCode.toString() },
                apkUrl = remoteConfig.updateApkUrl.trim(),
                notes = remoteConfig.updateMessage.lines()
                    .map { it.trim() }.filter { it.isNotEmpty() },
                mandatory = remoteConfig.updateMandatory
            )
        } else null
    }
    // Maintenance / banned-device / welcome (admin remote config).
    val myDeviceId = remember(context) {
        com.example.admin.AdminNotifications.deviceId(context)
    }
    val isBanned = myDeviceId in remoteConfig.bannedDeviceIds
    var welcomeShown by remember { mutableStateOf(false) }
    LaunchedEffect(remoteConfig.welcomeEnabled, remoteConfig.welcomeText) {
        val prefs = context.getSharedPreferences("admin_notifications", Context.MODE_PRIVATE)
        if (remoteConfig.welcomeEnabled && remoteConfig.welcomeText.isNotBlank() &&
            !prefs.getBoolean("welcome_shown", false)
        ) {
            welcomeShown = true
            prefs.edit().putBoolean("welcome_shown", true).apply()
        }
    }
    val effectiveUpdate = (remoteUpdate ?: availableUpdate)
        ?.takeIf { it.mandatory || it.versionCode != dismissedUpdateCode }

    val timeOfDayReflection = remember(isArabicUi) { viewModel.currentTimeOfDayReflection() }
    val isFriday = remember { viewModel.isFridayMode() }
    val isRamadan = remember { viewModel.isRamadanMode() }

    // Hardware accelerometer shake detector for Random Ayah.
    // Lifecycle-gated: registered only while resumed, so it cannot drain
    // battery or trigger while the app is backgrounded.
    LifecycleResumeEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val accelSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        var lastShakeMs = 0L
        var currentAccel = SensorManager.GRAVITY_EARTH
        var prevAccel = SensorManager.GRAVITY_EARTH
        var netAccel = 0f

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]
                prevAccel = currentAccel
                currentAccel = sqrt(x * x + y * y + z * z)
                val delta = currentAccel - prevAccel
                netAccel = netAccel * 0.85f + delta
                val now = System.currentTimeMillis()
                if (netAccel > 13.5f && now - lastShakeMs > 1500L) {
                    lastShakeMs = now
                    viewModel.showRandomAyah()
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        if (accelSensor != null) {
            sensorManager.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_NORMAL)
        }
        onPauseOrDispose {
            sensorManager?.unregisterListener(listener)
        }
    }

    QuranAppTheme(
        themeMode = settings.themeMode,
        accentStyle = settings.accentStyle,
        isArabicUi = isArabicUi,
        remotePrimary = remotePrimary
    ) {
        CompositionLocalProvider(
            LocalLayoutDirection provides layoutDirection,
            LocalButtonSoundEnabled provides settings.buttonClickSoundEnabled
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .clipToBounds()
            ) {
                // Lantern rain BEHIND all content (سفيان: في الخلفية،
                // لا تزعج القراءة): drawn first, cards/screens cover
                // it, it only shows in the gaps. No touch handling.
                if (remoteConfig.lanternRainEnabled) LanternRain()
                if (readerState.isOpen) {
                    ReaderScreen(
                        readerState = readerState,
                        settings = settings,
                        strings = strings,
                        isArabicUi = isArabicUi,
                        bookmarks = bookmarks,
                        audioState = audioState,
                        audioProgressFlow = viewModel.audioProgressState,
                        onBack = { viewModel.closeReader() },
                        onOpenSurah = { surah, ayah ->
                            viewModel.openSurah(surah, ayah, playPageTurnSound = true)
                        },
                        onRetry = { viewModel.retryLoadCurrentSurah() },
                        onCycleReadingMode = { viewModel.setReadingMode(it) },
                        onOpenSettings = { viewModel.openSettings(true) },
                        onPlayFromAyah = { surah, ayah -> viewModel.playFromAyah(surah, ayah) },
                        onTogglePlayPause = { viewModel.togglePlayPause() },
                        onNextAyahAudio = { viewModel.nextAyahAudio() },
                        onPrevAyahAudio = { viewModel.prevAyahAudio() },
                        onToggleRepeat = { viewModel.toggleRepeatAyah() },
                        onSpeedSelected = { viewModel.setPlaybackSpeed(it) },
                        onReciterSelected = { viewModel.setReciter(it) },
                        onStopAudio = { viewModel.stopAudio() },
                        onToggleBookmark = { viewModel.toggleBookmark(it) },
                        onOpenTafsir = { viewModel.openTafsirSheet(it) },
                        onSelectMushafAyah = { viewModel.selectMushafAyah(it) },
                        onWordTapped = { ayah, idx, word -> viewModel.onWordTapped(ayah, idx, word) },
                        onDismissWordPopup = { viewModel.dismissWordPopup() },
                        onToggleHifzMode = { viewModel.toggleHifzMode() },
                        onToggleHideWords = { viewModel.toggleHideWords() },
                        onToggleRevealWord = { viewModel.toggleRevealWord(it) },
                        onRevealAllWords = { viewModel.revealAllWords(it) },
                        onHideAllWords = { viewModel.hideAllWords() },
                        onUpdateHifzRepeatParams = { repeat, pause, start, end ->
                            viewModel.setHifzRepeatParams(repeat, pause, start, end)
                        },
                        onStartHifzLoop = { viewModel.startHifzLoop() },
                        onMarkSurahMemorized = { surahNum, count ->
                            viewModel.recordMemorizedAyahs(surahNum, count)
                        },
                        onSurahCompleted = { surahNum ->
                            viewModel.notifySurahCompleted(surahNum)
                        },
                        onTriggerRandomAyah = { viewModel.showRandomAyah() }
                    )
                } else {
                    val navTabs = remember(strings) { listOf(
                        NavTabSpec(
                            tab = MainTab.HOME,
                            label = strings.homeTab,
                            activeIcon = Icons.Filled.Home,
                            inactiveIcon = Icons.Outlined.Home,
                            testTag = "nav_home",
                            iconRes = R.drawable.ic_ref_home
                        ),
                        NavTabSpec(
                            tab = MainTab.MUSHAF,
                            label = strings.mushafTab,
                            activeIcon = Icons.AutoMirrored.Filled.MenuBook,
                            inactiveIcon = Icons.AutoMirrored.Outlined.MenuBook,
                            testTag = "nav_mushaf",
                            iconRes = R.drawable.ic_ref_book
                        ),
                        NavTabSpec(
                            tab = MainTab.PRAYER,
                            label = strings.prayerTab,
                            activeIcon = Icons.Filled.Mosque,
                            inactiveIcon = Icons.Outlined.Mosque,
                            testTag = "nav_prayer",
                            iconRes = R.drawable.ic_ref_mosque_nav
                        ),
                        NavTabSpec(
                            tab = MainTab.SPIRITUAL,
                            label = strings.spiritualTab,
                            activeIcon = Icons.Filled.Spa,
                            inactiveIcon = Icons.Outlined.Spa,
                            testTag = "nav_spiritual",
                            iconRes = R.drawable.ic_ref_tasbih_nav
                        ),
                        NavTabSpec(
                            tab = MainTab.STUDY,
                            label = strings.studyTab,
                            activeIcon = Icons.Filled.School,
                            inactiveIcon = Icons.Outlined.School,
                            testTag = "nav_study",
                            iconRes = R.drawable.ic_ref_cap_nav
                        )
                    ) }

                    Scaffold(
                        contentWindowInsets = WindowInsets.safeDrawing,
                        containerColor = androidx.compose.ui.graphics.Color.Transparent,
                        bottomBar = {
                            Column {
                                AudioPlayerBar(
                                    audioState = audioState,
                                    progressFlow = viewModel.audioProgressState,
                                    strings = strings,
                                    isArabicUi = isArabicUi,
                                    onTogglePlayPause = { viewModel.togglePlayPause() },
                                    onPrevious = { viewModel.prevAyahAudio() },
                                    onNext = { viewModel.nextAyahAudio() },
                                    onToggleRepeat = { viewModel.toggleRepeatAyah() },
                                    onSpeedSelected = { viewModel.setPlaybackSpeed(it) },
                                    onReciterSelected = { viewModel.setReciter(it) },
                                    onClose = { viewModel.stopAudio() },
                                    onOpenCurrentSurah = { surah, ayah -> viewModel.openSurah(surah, ayah) }
                                )
                                FloatingQuranNavBar(
                                    items = navTabs,
                                    selectedTab = if (selectedTab == MainTab.LIBRARY) MainTab.HOME else selectedTab,
                                    onSelect = { tab ->
                                        // Re-tapping the current tab scrolls its list back to top
                                        if (tab == selectedTab) scrollToTopBus.trigger()
                                        else viewModel.selectTab(tab)
                                    }
                                )
                            }
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                                .clipToBounds()
                        ) {
                            // Mushaf (HOME) stays composed while hidden so tapping its
                            // bottom-nav button returns instantly instead of rebuilding
                            // the whole index screen. Other tabs behave as before.
                            val mushafVisible = selectedTab == MainTab.MUSHAF
                            HomeScreen(
                                    scrollToTopBus = if (mushafVisible) scrollToTopBus else null,
                                    modifier = if (mushafVisible) Modifier else Modifier
                                        .drawWithContent { }
                                        .clearAndSetSemantics { }
                                        .pointerInput(Unit) {
                                            awaitPointerEventScope {
                                                while (true) {
                                                    awaitPointerEvent(PointerEventPass.Initial)
                                                        .changes.forEach { it.consume() }
                                                }
                                            }
                                        },
                                    settings = settings,
                                    strings = strings,
                                    isArabicUi = isArabicUi,
                                    remoteConfig = remoteConfig,
                                    searchQuery = homeSearch,
                                    downloadedSurahs = downloadedSurahs,
                                    dailyVerse = viewModel.dailyVerse,
                                    dailyHadith = viewModel.dailyHadith,
                                    timeOfDayReflection = timeOfDayReflection,
                                    isFriday = isFriday,
                                    isRamadan = isRamadan,
                                    prayerTimes = prayerState.prayerTimes,
                                    nextPrayerNameAr = prayerState.nextPrayerNameAr,
                                    nextPrayerNameEn = prayerState.nextPrayerNameEn,
                                    prayerCountdownFlow = viewModel.prayerCountdownText,
                                    onOpenPrayerTab = { viewModel.selectTab(MainTab.PRAYER) },
                                    isVisible = mushafVisible,
                                    onSearchQueryChange = { viewModel.updateHomeSearch(it) },
                                    onVoiceSearchQuery = { spoken ->
                                        viewModel.handleVoiceQuery(spoken, fromLibrary = false)
                                    },
                                    onOpenSurah = { surah, ayah -> viewModel.openSurah(surah, ayah) },
                                    onOpenSettings = { viewModel.openSettings(true) },
                                    onOpenSpiritualTab = { viewModel.selectTab(MainTab.SPIRITUAL) },
                                    onListenSurah = { surahNum -> viewModel.playFromAyah(surahNum, 1) },
                                    onDownloadSurah = { surahNum ->
                                        viewModel.downloadSurah(surahNum)
                                        viewModel.downloadSurahAudio(settings.reciterEdition, surahNum)
                                    },
                                    onLogTaraweeh = { rakahs -> viewModel.logTaraweehRakahs(rakahs) },
                                    onTriggerRandomAyah = { viewModel.showRandomAyah() },
                                    onTogglePrayerDone = { viewModel.togglePrayerDone(it) },
                                    onOpenStudyTab = { viewModel.selectTab(MainTab.STUDY) },
                                    onOpenLibraryTab = { viewModel.selectTab(MainTab.LIBRARY) }
                            )
                            when (selectedTab) {
                                MainTab.HOME -> HomeDashboardScreen(
                                    remoteConfig = remoteConfig,
                                    settings = settings,
                                    strings = strings,
                                    isArabicUi = isArabicUi,
                                    dailyVerse = viewModel.dailyVerse,
                                    prayerTimes = prayerState.prayerTimes,
                                    nextPrayerNameAr = prayerState.nextPrayerNameAr,
                                    nextPrayerNameEn = prayerState.nextPrayerNameEn,
                                    prayerCountdownFlow = viewModel.prayerCountdownText,
                                    adhkarCounts = adhkarCounts,
                                    hasUpdate = (remoteUpdate ?: availableUpdate) != null,
                                    isVisible = true,
                                    onOpenSettings = { viewModel.openSettings(true) },
                                    onOpenNotifications = {
                                        // Re-show the update prompt if one is
                                        // available; otherwise open settings
                                        // (notifications/adhan controls).
                                        if ((remoteUpdate ?: availableUpdate) != null) {
                                            dismissedUpdateCode = 0L
                                        } else {
                                            viewModel.openSettings(true)
                                        }
                                    },
                                    onOpenPrayerTab = { viewModel.selectTab(MainTab.PRAYER) },
                                    onOpenSpiritualTab = { viewModel.selectTab(MainTab.SPIRITUAL) },
                                    onOpenStudyTab = { viewModel.selectTab(MainTab.STUDY) },
                                    onOpenLibraryTab = { viewModel.selectTab(MainTab.LIBRARY) },
                                    onOpenSurah = { surah, ayah -> viewModel.openSurah(surah, ayah) },
                                    scrollToTopBus = scrollToTopBus
                                )
                                MainTab.MUSHAF -> Unit
                                MainTab.STUDY -> AcademyScreen(
                                    settings = settings,
                                    strings = strings,
                                    isArabicUi = isArabicUi,
                                    onOpenSurah = { surah, ayah -> viewModel.openSurah(surah, ayah) },
                                    onOpenPrayerTab = { viewModel.selectTab(MainTab.PRAYER) },
                                    onOpenAdhkarTab = { viewModel.selectTab(MainTab.SPIRITUAL) },
                                    onOpenLibraryTab = { viewModel.selectTab(MainTab.LIBRARY) },
                                    onOpenLesson = { viewModel.academyOpenLesson(it) },
                                    onCompleteLesson = { id, score, points ->
                                        viewModel.academyCompleteLesson(id, score, points)
                                    },
                                    onToggleFavorite = { viewModel.academyToggleFavorite(it) },
                                    onSetDownloaded = { lesson, downloaded ->
                                        viewModel.academySetDownloaded(lesson, downloaded)
                                    },
                                    onSetPlacementLevel = { viewModel.academySetPlacementLevel(it) },
                                    onSetDailyGoal = { viewModel.academySetDailyGoal(it) },
                                    onSetReminder = { viewModel.academySetReminder(it) },
                                    studyHubContent = {
                                StudyHubScreen(
                                    scrollToTopBus = scrollToTopBus,
                                    settings = settings,
                                    strings = strings,
                                    isArabicUi = isArabicUi,
                                    hifzProgress = hifzProgress,
                                    onStartHifzSurah = { surahNum ->
                                        viewModel.openSurah(surahNum, 1, enableHifzMode = true)
                                    },
                                    onSetDailyGoal = { goal -> viewModel.setHifzDailyGoal(goal) },
                                    onMarkReviewed = { prog -> viewModel.markSurahReviewed(prog) },
                                    onListenVerse = { surah, ayah -> viewModel.playFromAyah(surah, ayah) },
                                    onPlayAyahRange = { surah, start, end, repeat ->
                                        viewModel.playAyahRange(surah, start, end, repeat)
                                    },
                                    onOpenVerseInReader = { surah, ayah -> viewModel.openSurah(surah, ayah) },
                                    onQuizScoreSaved = { score -> viewModel.saveBestTajweedScore(score) },
                                    onSetKhatmahDays = { days -> viewModel.setKhatmahDays(days) },
                                    onLogKhatmahPages = { pages -> viewModel.logKhatmahPages(pages) },
                                    onResetKhatmah = { viewModel.resetKhatmah() },
                                    onOpenKhatmahPortion = { viewModel.openKhatmahCurrentPortion() },
                                    onToggleKidsSurah = { surah -> viewModel.toggleKidsMemorizedSurah(surah) }
                                )
                                    }
                                )

                                MainTab.PRAYER -> PrayerScreen(
                                    scrollToTopBus = scrollToTopBus,
                                    settings = settings,
                                    prayerState = prayerState,
                                    countdownTextFlow = viewModel.prayerCountdownText,
                                    strings = strings,
                                    isArabicUi = isArabicUi,
                                    isRamadan = isRamadan,
                                    onRequestGpsLocation = { viewModel.fetchPrayerWithGps() },
                                    onSelectCity = { city -> viewModel.selectManualCity(city) },
                                    onRefreshTimes = { viewModel.refreshCurrentPrayerTimes() },
                                    onToggleAdhan = { enabled -> viewModel.setAdhanNotificationsEnabled(enabled) },
                                    onToggleCountdownNotification = { enabled -> viewModel.setCountdownNotificationEnabled(enabled) },
                                    onToggleAdhanSound = { enabled -> viewModel.setAdhanSound(enabled) },
                                    onAdhanVoiceChange = { voiceId -> viewModel.setAdhanVoice(voiceId) },
                                    onLogTaraweeh = { rakahs -> viewModel.logTaraweehRakahs(rakahs) },
                                    onCalculationMethodChange = { viewModel.setPrayerCalculationMethod(it) },
                                    onAsrMadhabChange = { viewModel.setAsrMadhab(it) }
                                )

                                MainTab.SPIRITUAL -> SpiritualScreen(
                                    scrollToTopBus = scrollToTopBus,
                                    settings = settings,
                                    adhkarCounts = adhkarCounts,
                                    strings = strings,
                                    isArabicUi = isArabicUi,
                                    onTapDhikr = { id, target -> viewModel.tapDhikr(id, target) },
                                    onResetDhikr = { id -> viewModel.resetDhikr(id) },
                                    onTapTasbih = { viewModel.incrementTasbih() },
                                    onResetTasbih = { viewModel.resetTasbih() },
                                    onSetTasbihTarget = { tgt -> viewModel.setTasbihTarget(tgt) },
                                    onSetTasbihPreset = { idx -> viewModel.setTasbihPreset(idx) },
                                    onPlayAyahRange = { surah, start, end, repeat ->
                                        viewModel.playAyahRange(surah, start, end, repeat)
                                    },
                                    onOpenVerse = { surah, ayah -> viewModel.openSurah(surah, ayah) },
                                    onToggleFavoriteDhikr = { viewModel.toggleFavoriteDhikr(it) }
                                )

                                MainTab.LIBRARY -> LibraryScreen(
                                    scrollToTopBus = scrollToTopBus,
                                    settings = settings,
                                    exploreState = exploreState,
                                    bookmarks = bookmarks,
                                    downloadedSurahs = downloadedSurahs,
                                    downloadedAudio = downloadedAudio,
                                    libraryState = libraryState,
                                    strings = strings,
                                    isArabicUi = isArabicUi,
                                    onQueryChange = { viewModel.updateExploreQuery(it) },
                                    onVoiceSearchQuery = { spoken ->
                                        viewModel.handleVoiceQuery(spoken, fromLibrary = true)
                                    },
                                    onSearchSubmit = { viewModel.submitSearch() },
                                    onOpenVerse = { surah, ayah -> viewModel.openSurah(surah, ayah) },
                                    onSaveBookmarkNote = { bm, note -> viewModel.saveBookmarkNote(bm, note) },
                                    onDeleteBookmark = { viewModel.deleteBookmark(it) },
                                    onDownloadSurahText = { viewModel.downloadSurah(it) },
                                    onRemoveOfflineSurahText = { viewModel.removeOfflineSurah(it) },
                                    onDownloadJuzAmma = { viewModel.downloadJuzAmma() },
                                    onClearAllDownloads = { viewModel.clearAllDownloads() },
                                    onDownloadSurahAudio = { reciterId, surahNum ->
                                        viewModel.downloadSurahAudio(reciterId, surahNum)
                                    },
                                    onDeleteSurahAudio = { reciterId, surahNum ->
                                        viewModel.deleteSurahAudio(reciterId, surahNum)
                                    },
                                    onReciterSelected = { viewModel.setReciter(it) },
                                    onDownloadEverything = { viewModel.downloadEverythingOffline() },
                                    onCancelDownloadEverything = { viewModel.cancelDownloadEverything() },
                                    onClearSearchHistory = { viewModel.clearSearchHistory() },
                                    onToggleFavoriteDhikr = { viewModel.toggleFavoriteDhikr(it) }
                                )
                            }
                        }
                    }
                }

                if (showSettings) {
                    SettingsSheet(
                        settings = settings,
                        strings = strings,
                        isArabicUi = isArabicUi,
                        onDismiss = { viewModel.openSettings(false) },
                        onThemeModeChange = { viewModel.setThemeMode(it) },
                        onAccentStyleChange = { viewModel.setAccentStyle(it) },
                        onMushafPageStyleChange = { viewModel.setMushafPageStyle(it) },
                        onLanguageChange = { viewModel.setAppLanguage(it) },
                        onReadingModeChange = { viewModel.setReadingMode(it) },
                        onScriptChange = { viewModel.setScriptStyle(it) },
                        onArabicSizeChange = { viewModel.setArabicFontSize(it) },
                        onTranslationSizeChange = { viewModel.setTranslationFontSize(it) },
                        onShowTranslationChange = { viewModel.setShowTranslation(it) },
                        onShowInlineTafsirChange = { viewModel.setShowInlineTafsir(it) },
                        onTajweedColorsChange = { viewModel.setTajweedColorsInVerseMode(it) },
                        onPrimaryTranslationChange = { viewModel.setPrimaryTranslation(it) },
                        onDualTranslationChange = { viewModel.setShowSecondaryTranslation(it) },
                        onSecondaryTranslationChange = { viewModel.setSecondaryTranslation(it) },
                        onTafsirChange = { viewModel.setTafsirEdition(it) },
                        onReciterChange = { viewModel.setReciter(it) },
                        onAutoScrollChange = { viewModel.setAutoScrollAudio(it) },
                        onPageTurnSoundChange = { viewModel.setPageTurnSound(it) },
                        onButtonClickSoundChange = { viewModel.setButtonClickSound(it) },
                        onAdhanSoundChange = { viewModel.setAdhanSound(it) },
                        onAdhanVoiceChange = { viewModel.setAdhanVoice(it) },
                        onOpenAdminPanel = {
                            viewModel.openSettings(false)
                            showAdminPanel = true
                        },
                        remoteUpdateMessage = remoteConfig.updateMessage,
                        remoteUpdateLink = remoteConfig.updateLink.ifBlank { remoteConfig.updateApkUrl },
                        isDownloadingAll = libraryState.isDownloadingAll,
                        downloadAllProgress = libraryState.downloadAllProgress,
                        downloadedAudioCount = downloadedAudio.size,
                        downloadAllStatus = libraryState.statusMessage,
                        onDownloadEverything = { viewModel.downloadEverythingOffline() },
                        onCancelDownloadEverything = { viewModel.cancelDownloadEverything() }
                    )
                }

                if (welcomeShown && remoteConfig.welcomeText.isNotBlank()) {
                    androidx.compose.material3.AlertDialog(
                        onDismissRequest = { welcomeShown = false },
                        title = { Text(if (isArabicUi) "🌙 أهلًا بك في نور القرآن" else "🌙 Welcome to Noor Quran") },
                        text = { Text(remoteConfig.welcomeText) },
                        confirmButton = {
                            androidx.compose.material3.TextButton(onClick = { welcomeShown = false }) {
                                Text(if (isArabicUi) "بارك الله فيك" else "OK")
                            }
                        }
                    )
                }
                if ((remoteConfig.maintenanceEnabled || isBanned) && !showAdminPanel) {
                    Box(
                        modifier = Modifier.fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                            .padding(28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("🌙", style = MaterialTheme.typography.headlineLarge)
                            Text(
                                if (isBanned) {
                                    if (isArabicUi) "هذا الجهاز محظور من استعمال التطبيق."
                                    else "This device is banned from using the app."
                                } else remoteConfig.maintenanceMessage.ifBlank {
                                    if (isArabicUi) "التطبيق في صيانة مؤقتة، عد قريبًا بإذن الله."
                                    else "The app is under temporary maintenance."
                                },
                                style = MaterialTheme.typography.titleMedium,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
                if (showAdminPanel) {
                    AdminPanelScreen(onClose = { showAdminPanel = false })
                }

                randomAyahPopup?.let { verse ->
                    RandomAyahDialog(
                        verse = verse,
                        strings = strings,
                        isArabicUi = isArabicUi,
                        onDismiss = { viewModel.dismissRandomAyah() },
                        onAnother = { viewModel.showRandomAyah() },
                        onOpenInReader = { s, a -> viewModel.openSurah(s, a) },
                        onListen = { s, a -> viewModel.playFromAyah(s, a) }
                    )
                }

                LightConfettiOverlay(
                    message = celebrationMessage,
                    onFinished = { viewModel.clearCelebration() }
                )

                effectiveUpdate?.let { update ->
                    var downloading by remember(update.versionCode) { mutableStateOf(false) }
                    var progress by remember(update.versionCode) { mutableStateOf<UpdateDownloadProgress?>(null) }
                    var apkSize by remember(update.versionCode) { mutableStateOf(0L) }
                    var downloadedFile by remember(update.versionCode) { mutableStateOf<java.io.File?>(null) }
                    var updateError by remember(update.versionCode) { mutableStateOf(false) }
                    var needPermission by remember(update.versionCode) { mutableStateOf(false) }
                    val updateScope = rememberCoroutineScope()
                    LaunchedEffect(update.versionCode) {
                        apkSize = AppUpdateChecker.fetchApkSize(update)
                    }
                    fun fmtMb(bytes: Long): String =
                        if (bytes <= 0L) "—" else String.format(java.util.Locale.US, "%.1f MB", bytes / 1048576.0)
                    fun fmtSpeed(bps: Long): String = when {
                        bps <= 0L -> "—"
                        bps < 1024L -> "$bps B/s"
                        bps < 1048576L -> String.format(java.util.Locale.US, "%.0f KB/s", bps / 1024.0)
                        else -> String.format(java.util.Locale.US, "%.1f MB/s", bps / 1048576.0)
                    }
                    Dialog(
                        onDismissRequest = {
                            if (!downloading && !update.mandatory) {
                                dismissedUpdateCode = update.versionCode
                                context.getSharedPreferences("app_update", Context.MODE_PRIVATE)
                                    .edit().putLong("dismissed_code", update.versionCode).apply()
                            }
                        },
                        properties = DialogProperties(
                            dismissOnBackPress = !update.mandatory,
                            dismissOnClickOutside = !update.mandatory
                        )
                    ) {
                        Card(
                            shape = RoundedCornerShape(28.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier.size(64.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("🌙", style = MaterialTheme.typography.headlineMedium)
                                }
                                Spacer(Modifier.height(14.dp))
                                Text(
                                    if (isArabicUi) "تحديث جديد" else "New update",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        "v${AppUpdateChecker.currentVersionName(context)}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        if (isArabicUi) "  ←  " else "  →  ",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.secondary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        "v${update.versionName}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                val statusText = when {
                                    needPermission -> if (isArabicUi)
                                        "اسمح للتطبيق بتثبيت التحديثات من الإعدادات، ثم اضغط «تثبيت الآن»."
                                    else "Allow this app to install updates in settings, then tap Install now."
                                    updateError -> if (isArabicUi)
                                        "تعذّر تنزيل التحديث. تحقق من الاتصال وحاول مجددًا."
                                    else "Download failed. Check your connection and retry."
                                    downloading -> if (isArabicUi) "جارٍ تنزيل التحديث…"
                                    else "Downloading the update…"
                                    else -> null
                                }
                                if (statusText != null) {
                                    Spacer(Modifier.height(10.dp))
                                    Text(
                                        statusText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                                val changeNotes = if (isArabicUi) update.notes else update.notesEn.ifEmpty { update.notes }
                                if (changeNotes.isNotEmpty() && !downloading) {
                                    Spacer(Modifier.height(14.dp))
                                    Column(
                                        modifier = Modifier.fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(MaterialTheme.colorScheme.surfaceVariant)
                                            .padding(14.dp)
                                    ) {
                                        Text(
                                            if (isArabicUi) "ما الجديد في هذا التحديث؟" else "What's new in this update?",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        changeNotes.forEach { note ->
                                            Row(modifier = Modifier.padding(vertical = 2.dp)) {
                                                Text(
                                                    "•  ",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.secondary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    note,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                                Spacer(Modifier.height(18.dp))
                                if (downloading || downloadedFile != null) {
                                    val frac = progress?.fraction
                                    Box(contentAlignment = Alignment.Center) {
                                        if (frac != null) CircularProgressIndicator(
                                            progress = { frac },
                                            modifier = Modifier.size(132.dp),
                                            strokeWidth = 10.dp,
                                            color = MaterialTheme.colorScheme.secondary,
                                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                                        ) else CircularProgressIndicator(
                                            modifier = Modifier.size(132.dp),
                                            strokeWidth = 10.dp,
                                            color = MaterialTheme.colorScheme.secondary,
                                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                                        )
                                        Text(
                                            frac?.let { "${(it * 100).toInt()}%" } ?: "…",
                                            style = MaterialTheme.typography.headlineMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Spacer(Modifier.height(14.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            (if (isArabicUi) "السرعة: " else "Speed: ") +
                                                fmtSpeed(progress?.bytesPerSecond ?: 0L),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            fmtMb(progress?.downloadedBytes ?: 0L) + " / " +
                                                fmtMb(if ((progress?.totalBytes ?: 0L) > 0L) progress!!.totalBytes else apkSize),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                } else {
                                    Text(
                                        (if (isArabicUi) "حجم التحديث: " else "Update size: ") + fmtMb(apkSize),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(Modifier.height(22.dp))
                                Button(
                                    enabled = !downloading,
                                    modifier = Modifier.fillMaxWidth().height(52.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    onClick = {
                                        val ready = downloadedFile
                                        if (ready != null) {
                                            when (AppUpdateChecker.installApk(context, ready)) {
                                                AppUpdateChecker.InstallResult.NEED_PERMISSION -> needPermission = true
                                                AppUpdateChecker.InstallResult.STARTED -> { needPermission = false; dismissedUpdateCode = update.versionCode
                                context.getSharedPreferences("app_update", Context.MODE_PRIVATE)
                                    .edit().putLong("dismissed_code", update.versionCode).apply() }
                                                AppUpdateChecker.InstallResult.FAILED -> updateError = true
                                            }
                                        } else {
                                            downloading = true; updateError = false; progress = null
                                            updateScope.launch {
                                                runCatching {
                                                    AppUpdateChecker.downloadApk(context, update) { progress = it }
                                                }.onSuccess { file ->
                                                    downloadedFile = file; downloading = false
                                                    when (AppUpdateChecker.installApk(context, file)) {
                                                        AppUpdateChecker.InstallResult.NEED_PERMISSION -> needPermission = true
                                                        AppUpdateChecker.InstallResult.STARTED -> {
                                                            dismissedUpdateCode = update.versionCode
                                                            context.getSharedPreferences("app_update", Context.MODE_PRIVATE)
                                                                .edit().putLong("dismissed_code", update.versionCode).apply()
                                                        }
                                                        AppUpdateChecker.InstallResult.FAILED -> updateError = true
                                                    }
                                                }.onFailure {
                                                    downloading = false; updateError = true
                                                }
                                            }
                                        }
                                    }
                                ) {
                                    Text(
                                        when {
                                            downloading -> if (isArabicUi) "جارٍ التنزيل…" else "Downloading…"
                                            downloadedFile != null -> if (isArabicUi) "تثبيت الآن" else "Install now"
                                            updateError -> if (isArabicUi) "إعادة التنزيل" else "Retry"
                                            else -> if (isArabicUi) "تحديث الآن" else "Update now"
                                        },
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                if (!downloading && !update.mandatory) {
                                    Spacer(Modifier.height(6.dp))
                                    TextButton(onClick = { dismissedUpdateCode = update.versionCode
                                context.getSharedPreferences("app_update", Context.MODE_PRIVATE)
                                    .edit().putLong("dismissed_code", update.versionCode).apply() }) {
                                        Text(if (isArabicUi) "لاحقًا" else "Later")
                                    }
                                }
                            }
                        }
                    }
                }

                if (showSplash) {
                    NoorQuranSplashOverlay(
                        isArabicUi = isArabicUi,
                        onDismiss = { showSplash = false }
                    )
                }
            }
        }
    }
}
