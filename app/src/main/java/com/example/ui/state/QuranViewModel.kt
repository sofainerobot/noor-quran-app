package com.example.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AppSoundManager
import com.example.audio.AudioPlaybackState
import com.example.audio.AudioProgressState
import com.example.audio.AudioRecitationController
import com.example.data.local.QuranDatabase
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.UserSettings
import com.example.data.remote.QuranApiService
import com.example.data.remote.QuranComApiService
import com.example.data.repository.QuranRepository
import com.example.model.AccentStyle
import com.example.model.AppLanguage
import com.example.model.ArabicScriptStyle
import com.example.model.AyahItem
import com.example.model.BookmarkItem
import com.example.model.DailyHadithCatalog
import com.example.model.DownloadedAudioInfo
import com.example.model.HadithItem
import com.example.model.HifzSurahProgress
import com.example.model.KhatmahHelper
import com.example.model.MushafPageStyle
import com.example.model.QuranCatalog
import com.example.model.ReadingMode
import com.example.model.SearchHit
import com.example.model.ThematicCatalog
import com.example.model.ThematicVerseRef
import com.example.model.WordDictionary
import com.example.model.WordMeaningItem
import com.example.prayer.AdhanScheduler
import com.example.prayer.AppBadgeHelper
import com.example.prayer.CityOption
import com.example.prayer.HijriCalendarHelper
import com.example.prayer.IpLocationDetector
import com.example.prayer.LocationAndCompassHelper
import com.example.prayer.PrayerApiService
import com.example.prayer.PrayerLocationsCatalog
import com.example.prayer.PrayerTimesResult
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

enum class MainTab {
    HOME,
    MUSHAF,
    STUDY,
    PRAYER,
    SPIRITUAL,
    LIBRARY
}

sealed interface SurahLoadState {
    data object Loading : SurahLoadState
    data class Success(val ayahs: List<AyahItem>) : SurahLoadState
    data class Error(val message: String) : SurahLoadState
}

data class ReaderScreenState(
    val isOpen: Boolean = false,
    val surahNumber: Int = 1,
    val targetAyahNumber: Int = 1,
    val scrollSignal: Int = 0,
    val loadState: SurahLoadState = SurahLoadState.Loading,
    val selectedTafsirAyah: AyahItem? = null,
    val selectedMushafAyah: AyahItem? = null,
    val selectedWordPopup: Pair<String, WordMeaningItem>? = null,
    val hifzModeActive: Boolean = false,
    val hideWordsActive: Boolean = false,
    val revealedWordKeys: Set<String> = emptySet(),
    val hifzRepeatCount: Int = 3,
    val hifzPauseSeconds: Int = 1,
    val hifzRangeStart: Int = 1,
    val hifzRangeEnd: Int = 5
)

data class ExploreUiState(
    val query: String = "",
    val isSearching: Boolean = false,
    val results: List<SearchHit> = emptyList(),
    val searchError: String? = null
)

data class LibraryUiState(
    val isDownloadingBatch: Boolean = false,
    val downloadingTextSurah: Int? = null,
    val downloadingAudioKey: String? = null,
    val audioDownloadProgress: Pair<Int, Int>? = null,
    val isDownloadingAll: Boolean = false,
    val downloadAllProgress: Pair<Int, Int>? = null,
    val downloadAllLabel: String? = null,
    val statusMessage: String? = null
)

data class PrayerUiState(
    val isLoading: Boolean = false,
    val isFetchingGps: Boolean = false,
    val prayerTimes: PrayerTimesResult? = null,
    val nextPrayerNameAr: String = "الفجر",
    val nextPrayerNameEn: String = "Fajr",
    val countdownText: String = "00:00:00",
    val qiblaBearingDeg: Double = 136.0,
    val distanceToMakkahKm: Int = 0,
    val isAutoDetectedLocation: Boolean = false,
    val errorMessage: String? = null,
    val gpsStatus: String? = null
)

class QuranViewModel(application: Application) : AndroidViewModel(application) {

    private val db = QuranDatabase.getInstance(application)
    private val api = QuranApiService.create()
    private val wordApi = QuranComApiService.create()
    private val prayerApi = PrayerApiService.create()
    private val repository = QuranRepository(application, api, wordApi, db.quranDao())
    private val prefs = UserPreferencesRepository(application)

    val settings: StateFlow<UserSettings> = prefs.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = UserSettings()
    )

    val bookmarks: StateFlow<List<BookmarkItem>> = repository.bookmarksFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val downloadedSurahs: StateFlow<Set<Int>> = repository.downloadedSurahsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptySet()
    )

    val downloadedAudio: StateFlow<List<DownloadedAudioInfo>> = repository.downloadedAudioFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val hifzProgress: StateFlow<List<HifzSurahProgress>> = repository.hifzProgressFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _selectedTab = MutableStateFlow(MainTab.HOME)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _homeSearchQuery = MutableStateFlow("")
    val homeSearchQuery: StateFlow<String> = _homeSearchQuery.asStateFlow()

    private val _readerState = MutableStateFlow(ReaderScreenState())
    val readerState: StateFlow<ReaderScreenState> = _readerState.asStateFlow()

    private val _exploreState = MutableStateFlow(ExploreUiState())
    val exploreState: StateFlow<ExploreUiState> = _exploreState.asStateFlow()

    private val _libraryState = MutableStateFlow(LibraryUiState())
    val libraryState: StateFlow<LibraryUiState> = _libraryState.asStateFlow()

    private val _prayerState = MutableStateFlow(PrayerUiState())
    val prayerState: StateFlow<PrayerUiState> = _prayerState.asStateFlow()

    private val _prayerCountdownText = MutableStateFlow("00:00:00")
    val prayerCountdownText: StateFlow<String> = _prayerCountdownText.asStateFlow()

    private val _adhkarCounts = MutableStateFlow<Map<String, Int>>(emptyMap())
    val adhkarCounts: StateFlow<Map<String, Int>> = _adhkarCounts.asStateFlow()

    private val _showSettingsSheet = MutableStateFlow(false)
    val showSettingsSheet: StateFlow<Boolean> = _showSettingsSheet.asStateFlow()

    private val _celebrationMessage = MutableStateFlow<String?>(null)
    val celebrationMessage: StateFlow<String?> = _celebrationMessage.asStateFlow()

    private val _randomAyahPopup = MutableStateFlow<ThematicVerseRef?>(null)
    val randomAyahPopup: StateFlow<ThematicVerseRef?> = _randomAyahPopup.asStateFlow()

    private val audioController = AudioRecitationController(
        scope = viewModelScope,
        localFileProvider = { reciterId, surah, ayah ->
            repository.getLocalAyahAudioFile(reciterId, surah, ayah)
        },
        localFullSurahProvider = { reciterId, surah ->
            repository.getLocalFullSurahAudioFile(reciterId, surah)
        },
        cachedStreamProvider = { reciterId, surah, ayah ->
            repository.getCachedStreamAyahFile(reciterId, surah, ayah)
        },
        onPrefetchNext = { reciterId, surah, ayah ->
            viewModelScope.launch { repository.prefetchAyahAudio(reciterId, surah, ayah) }
        },
        onAyahAdvanced = { surah, ayah ->
            viewModelScope.launch { prefs.updateLastRead(surah, ayah) }
            val currentReader = _readerState.value
            if (currentReader.isOpen && currentReader.surahNumber != surah) {
                openSurah(surah, ayah, playPageTurnSound = true)
            } else if (currentReader.isOpen && settings.value.autoScrollAudio) {
                _readerState.update {
                    it.copy(targetAyahNumber = ayah, scrollSignal = it.scrollSignal + 1)
                }
            }
        }
    )

    val audioState: StateFlow<AudioPlaybackState> = audioController.state
    val audioProgressState: StateFlow<AudioProgressState> = audioController.progressState

    val dailyVerse: ThematicVerseRef = run {
        val dayIndex = (System.currentTimeMillis() / (1000L * 60 * 60 * 24)).toInt()
        ThematicCatalog.dailyFeaturedVerses[dayIndex.mod(ThematicCatalog.dailyFeaturedVerses.size)]
    }

    val dailyHadith: HadithItem = DailyHadithCatalog.hadithOfDay()

    fun currentTimeOfDayReflection(): ThematicCatalog.TimeOfDayReflection {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return ThematicCatalog.ayahForTimeOfDay(hour)
    }

    fun isFridayMode(): Boolean = Calendar.getInstance().get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY

    fun isRamadanMode(): Boolean {
        val cal = Calendar.getInstance()
        val hijri = HijriCalendarHelper.gregorianToHijri(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
        return hijri.month == 9
    }

    init {
        // First frame must already show the real next prayer: seed from
        // stored calculation (saved city) computed offline synchronously,
        // never the Fajr/00:00:00/loading placeholder while network loads.
        seedPrayerStateSync()
        viewModelScope.launch {
            var lastKey = ""
            settings.collectLatest { current ->
                val newKey = "${current.scriptStyle.editionId}|${current.primaryTranslation}|${current.showSecondaryTranslation}|${current.secondaryTranslation}|${current.tafsirEdition}"
                if (newKey != lastKey && lastKey.isNotEmpty() && _readerState.value.isOpen) {
                    loadSurah(_readerState.value.surahNumber, current)
                }
                lastKey = newKey
            }
        }

        // Load cached/live 100-400+ reciters catalog on IO without blocking startup.
        // Deferred past first frames: not needed for the home screen, and its
        // network/JSON work competed with first composition on low-end phones.
        viewModelScope.launch {
            delay(1500L)
            repository.syncAndLoadCachedReciters()
        }

        // Prefetch user's last-read Surah + Surah Al-Kahf on Fridays for instant opening
        viewModelScope.launch {
            delay(1500L)
            val s = prefs.settingsFlow.first()
            repository.prefetchSurah(s.lastReadSurah, s)
            if (isFridayMode()) {
                repository.prefetchSurah(18, s)
            }
        }

        // Keep launcher app icon badge synced with memorization streak
        viewModelScope.launch {
            settings
                .map { it.hifzStreakDays to (it.appLanguage == AppLanguage.ARABIC) }
                .distinctUntilChanged()
                .collectLatest { (streak, isAr) ->
                    AppBadgeHelper.updateMemorizationStreakBadge(getApplication(), streak, isAr)
                }
        }

        // Load prayer times for saved city OR auto-detect visitor's real city by TimeZone + IP (NO Makkah default!)
        viewModelScope.launch {
            val s = prefs.settingsFlow.first()
            if (s.hasSavedPrayerLocation) {
                refreshPrayerTimes(s.prayerLatitude, s.prayerLongitude, s.prayerCityName, autoDetected = false)
            } else {
                // Step 1: Instant local timezone/locale city (zero lag, offline safe)
                val tzCity = PrayerLocationsCatalog.detectCityFromTimezoneAndLocale()
                val tzLabel = "${tzCity.cityAr} / ${tzCity.cityEn}"
                refreshPrayerTimes(tzCity.latitude, tzCity.longitude, tzLabel, autoDetected = true)

                // Step 2: Refine via IP geolocation without asking GPS permission
                val ipLoc = IpLocationDetector.detectLocationByIp()
                if (ipLoc != null) {
                    val label = if (ipLoc.country.isNotBlank()) "${ipLoc.city}, ${ipLoc.country}" else ipLoc.city
                    // IP location is a display fallback only: never saved,
                    // so it can never overwrite a chosen city (بغلية→الجزائر).
                    refreshPrayerTimes(ipLoc.latitude, ipLoc.longitude, label, autoDetected = true)
                }
            }
        }

        // Live next-prayer countdown ticker
        viewModelScope.launch {
            while (true) {
                updateNextPrayerCountdown()
                delay(1000L)
            }
        }
    }

    fun selectTab(tab: MainTab) {
        _selectedTab.value = tab
    }

    fun updateHomeSearch(query: String) {
        _homeSearchQuery.value = query
    }

    fun openSettings(show: Boolean) {
        _showSettingsSheet.value = show
    }

    fun showRandomAyah() {
        _randomAyahPopup.value = ThematicCatalog.randomCuratedVerse()
    }

    fun dismissRandomAyah() {
        _randomAyahPopup.value = null
    }

    fun triggerCelebration(message: String) {
        _celebrationMessage.value = message
    }

    fun clearCelebration() {
        _celebrationMessage.value = null
    }

    fun handleVoiceQuery(spoken: String, fromLibrary: Boolean = false) {
        val directJump = QuranCatalog.findSurahOrAyahFromVoice(spoken)
        if (directJump != null) {
            openSurah(directJump.first, directJump.second, playPageTurnSound = true)
            return
        }
        if (fromLibrary) {
            updateExploreQuery(spoken)
            submitSearch()
        } else {
            updateHomeSearch(spoken)
        }
    }

    fun openSurah(
        surahNumber: Int,
        ayahNumber: Int = 1,
        enableHifzMode: Boolean = false,
        playPageTurnSound: Boolean = false
    ) {
        val wasOpen = _readerState.value.isOpen
        if (playPageTurnSound || wasOpen) {
            AppSoundManager.playPageTurn(settings.value.pageTurnSoundEnabled)
        }
        val surah = QuranCatalog.getSurah(surahNumber)
        val clampedAyah = ayahNumber.coerceIn(1, surah.ayahCount)
        _readerState.update {
            it.copy(
                isOpen = true,
                surahNumber = surahNumber,
                targetAyahNumber = clampedAyah,
                scrollSignal = it.scrollSignal + 1,
                loadState = SurahLoadState.Loading,
                selectedTafsirAyah = null,
                selectedMushafAyah = null,
                selectedWordPopup = null,
                hifzModeActive = enableHifzMode,
                hideWordsActive = enableHifzMode,
                revealedWordKeys = emptySet(),
                hifzRangeStart = clampedAyah,
                hifzRangeEnd = (clampedAyah + 4).coerceAtMost(surah.ayahCount)
            )
        }
        viewModelScope.launch {
            val currentSettings = settings.value
            prefs.updateLastRead(surahNumber, clampedAyah)
            prefs.recordRecentSurah(surahNumber)
            loadSurah(surahNumber, currentSettings)
            // Warm the first ayahs so tapping play starts instantly (local file).
            launch { repository.prefetchAyahAudio(currentSettings.reciterEdition, surahNumber, clampedAyah) }
            if (clampedAyah < surah.ayahCount) {
                launch { repository.prefetchAyahAudio(currentSettings.reciterEdition, surahNumber, clampedAyah + 1) }
            }
            if (surahNumber < 114) {
                repository.prefetchSurah(surahNumber + 1, currentSettings)
            }
        }
    }

    fun notifySurahCompleted(surahNumber: Int) {
        val s = QuranCatalog.getSurah(surahNumber)
        val isAr = settings.value.appLanguage == AppLanguage.ARABIC
        val msg = if (isAr) {
            "ما شاء الله! أتممت سورة ${s.nameArabic}"
        } else {
            "MashaAllah! Completed Surah ${s.nameEnglish}"
        }
        triggerCelebration(msg)
    }

    fun closeReader() {
        _readerState.update {
            it.copy(
                isOpen = false,
                selectedTafsirAyah = null,
                selectedMushafAyah = null,
                selectedWordPopup = null
            )
        }
    }

    fun retryLoadCurrentSurah() {
        val surahNum = _readerState.value.surahNumber
        _readerState.update { it.copy(loadState = SurahLoadState.Loading) }
        viewModelScope.launch {
            loadSurah(surahNum, settings.value, forceRefresh = true)
        }
    }

    private suspend fun loadSurah(
        surahNumber: Int,
        currentSettings: UserSettings,
        forceRefresh: Boolean = false
    ) {
        val result = repository.loadSurahAyahs(surahNumber, currentSettings, forceRefresh)
        _readerState.update { state ->
            if (state.surahNumber != surahNumber) state
            else state.copy(
                loadState = result.fold(
                    onSuccess = { SurahLoadState.Success(it) },
                    onFailure = { SurahLoadState.Error(it.localizedMessage ?: "Failed to load Surah") }
                )
            )
        }
    }

    fun openTafsirSheet(ayah: AyahItem?) {
        _readerState.update { it.copy(selectedTafsirAyah = ayah) }
    }

    fun selectMushafAyah(ayah: AyahItem?) {
        _readerState.update { it.copy(selectedMushafAyah = ayah) }
    }

    fun onWordTapped(ayah: AyahItem, wordIndex: Int, rawArabicWord: String) {
        val cleaned = rawArabicWord.trim()
        val apiWord = ayah.words.getOrNull(wordIndex)
        val dict = WordDictionary.lookup(cleaned)
        val resolved = WordMeaningItem(
            position = wordIndex + 1,
            textArabic = apiWord?.textArabic?.ifBlank { cleaned } ?: cleaned,
            translationEn = apiWord?.translationEn?.ifBlank { dict?.meaningEn ?: "" }
                ?: (dict?.meaningEn ?: ""),
            transliteration = apiWord?.transliteration?.ifBlank { dict?.transliteration ?: "" }
                ?: (dict?.transliteration ?: "")
        )
        _readerState.update {
            it.copy(selectedWordPopup = (dict?.meaningAr ?: "") to resolved)
        }
    }

    fun dismissWordPopup() {
        _readerState.update { it.copy(selectedWordPopup = null) }
    }

    // --- Hifz Controls ---
    fun toggleHifzMode() {
        _readerState.update {
            val next = !it.hifzModeActive
            it.copy(
                hifzModeActive = next,
                hideWordsActive = next,
                revealedWordKeys = emptySet()
            )
        }
    }

    fun toggleHideWords() {
        _readerState.update {
            it.copy(hideWordsActive = !it.hideWordsActive, revealedWordKeys = emptySet())
        }
    }

    fun toggleRevealWord(wordKey: String) {
        _readerState.update {
            val next = if (wordKey in it.revealedWordKeys) {
                it.revealedWordKeys - wordKey
            } else {
                it.revealedWordKeys + wordKey
            }
            it.copy(revealedWordKeys = next)
        }
    }

    fun revealAllWords(ayahs: List<AyahItem>) {
        val allKeys = buildSet {
            ayahs.forEach { ayah ->
                ayah.textArabic.split(" ").filter { it.isNotBlank() }.forEachIndexed { idx, _ ->
                    add("${ayah.numberInSurah}:$idx")
                }
            }
        }
        _readerState.update { it.copy(revealedWordKeys = allKeys) }
    }

    fun hideAllWords() {
        _readerState.update { it.copy(hideWordsActive = true, revealedWordKeys = emptySet()) }
    }

    fun setHifzRepeatParams(repeatCount: Int, pauseSeconds: Int, startAyah: Int, endAyah: Int) {
        _readerState.update {
            it.copy(
                hifzRepeatCount = repeatCount,
                hifzPauseSeconds = pauseSeconds,
                hifzRangeStart = startAyah,
                hifzRangeEnd = endAyah
            )
        }
    }

    fun startHifzLoop() {
        val st = _readerState.value
        val s = settings.value
        audioController.startHifzRangeLoop(
            surahNumber = st.surahNumber,
            startAyah = st.hifzRangeStart,
            endAyah = st.hifzRangeEnd,
            repeatPerAyah = st.hifzRepeatCount,
            pauseSeconds = st.hifzPauseSeconds,
            reciterId = s.reciterEdition,
            speed = s.playbackSpeed
        )
    }

    fun playAyahRange(surahNumber: Int, startAyah: Int, endAyah: Int, repeatEach: Int = 1) {
        val s = settings.value
        audioController.startHifzRangeLoop(
            surahNumber = surahNumber,
            startAyah = startAyah,
            endAyah = endAyah,
            repeatPerAyah = repeatEach,
            pauseSeconds = if (repeatEach > 1) 1 else 0,
            reciterId = s.reciterEdition,
            speed = s.playbackSpeed
        )
    }

    fun recordMemorizedAyahs(surahNumber: Int, ayahCountMemorized: Int) {
        viewModelScope.launch {
            prefs.recordHifzAyahs(ayahCountMemorized)
            repository.markSurahHifzProgress(surahNumber, ayahCountMemorized, masteryStage = 1)
            val s = QuranCatalog.getSurah(surahNumber)
            val isAr = settings.value.appLanguage == AppLanguage.ARABIC
            triggerCelebration(
                if (isAr) "مبارك! تم تسجيل حفظ سورة ${s.nameArabic}"
                else "Well done! Saved ${s.nameEnglish} to Hifz"
            )
        }
    }

    fun markSurahReviewed(progress: HifzSurahProgress) {
        viewModelScope.launch {
            repository.markSurahReviewed(progress.surahNumber, progress)
            prefs.recordHifzAyahs(progress.memorizedAyahs.coerceAtMost(5))
        }
    }

    fun setHifzDailyGoal(goal: Int) = viewModelScope.launch { prefs.setHifzDailyGoal(goal) }
    fun saveBestTajweedScore(score: Int) = viewModelScope.launch { prefs.updateBestTajweedQuizScore(score) }

    // --- Khatmah & Ramadan Taraweeh ---
    fun setKhatmahDays(days: Int) = viewModelScope.launch { prefs.setKhatmahDays(days) }
    fun logKhatmahPages(pages: Int) = viewModelScope.launch {
        val beforePage = settings.value.khatmahCurrentPage
        prefs.logKhatmahPages(pages)
        val afterPage = (beforePage + pages).coerceIn(1, 604)
        val isAr = settings.value.appLanguage == AppLanguage.ARABIC
        if (afterPage == 604 && beforePage < 604) {
            triggerCelebration(if (isAr) "تقبل الله! أتممت الختمة المباركة" else "Alhamdulillah! You completed the Khatmah!")
        } else if (pages >= 10) {
            triggerCelebration(if (isAr) "بارك الله فيك! أتممت ورد الختمة اليوم" else "Daily Khatmah milestone logged!")
        }
    }

    fun logTaraweehRakahs(rakahs: Int) = viewModelScope.launch {
        prefs.logTaraweehRakahs(rakahs)
        if (rakahs >= 20 || rakahs == 8) {
            val isAr = settings.value.appLanguage == AppLanguage.ARABIC
            triggerCelebration(
                if (isAr) "تقبل الله قيامك! تم تسجيل $rakahs ركعة"
                else "May Allah accept your Qiyam! Logged $rakahs rakahs"
            )
        }
    }

    fun resetKhatmah() = viewModelScope.launch { prefs.resetKhatmah() }
    fun openKhatmahCurrentPortion() {
        val page = settings.value.khatmahCurrentPage
        val (surah, ayah) = KhatmahHelper.surahAyahForPage(page)
        openSurah(surah, ayah)
    }

    // --- Kids ---
    fun toggleKidsMemorizedSurah(surahNumber: Int) = viewModelScope.launch {
        val wasMemorized = surahNumber in settings.value.kidsMemorizedSurahs
        prefs.toggleKidsMemorizedSurah(surahNumber)
        if (!wasMemorized) {
            val s = QuranCatalog.getSurah(surahNumber)
            val isAr = settings.value.appLanguage == AppLanguage.ARABIC
            triggerCelebration(
                if (isAr) "أحسنت يا بطل! حفظت سورة ${s.nameArabic}"
                else "Bravo! Memorized Surah ${s.nameEnglish}"
            )
        }
    }

    // --- Tasbih ---
    fun incrementTasbih() = viewModelScope.launch { prefs.incrementTasbih() }
    fun resetTasbih() = viewModelScope.launch { prefs.resetTasbih() }
    fun setTasbihTarget(target: Int) = viewModelScope.launch { prefs.setTasbihTarget(target) }
    fun setTasbihPreset(index: Int) = viewModelScope.launch { prefs.setTasbihPreset(index) }

    // --- Bookmarks ---
    fun toggleBookmark(ayah: AyahItem) {
        viewModelScope.launch {
            repository.toggleBookmark(
                surahNumber = ayah.surahNumber,
                ayahNumber = ayah.numberInSurah,
                arabicPreview = ayah.textArabic
            )
        }
    }

    fun saveBookmarkNote(bookmark: BookmarkItem, note: String) {
        viewModelScope.launch {
            repository.updateBookmarkNote(
                surahNumber = bookmark.surahNumber,
                ayahNumber = bookmark.ayahNumber,
                arabicPreview = bookmark.arabicPreview,
                note = note
            )
        }
    }

    fun deleteBookmark(id: Long) {
        viewModelScope.launch { repository.deleteBookmarkById(id) }
    }

    // --- Audio ---
    fun playFromAyah(surahNumber: Int, ayahNumber: Int) {
        val currentSettings = settings.value
        audioController.configureHifzRepeat(
            repeatPerAyah = 1,
            pauseSeconds = 0,
            rangeEnabled = false,
            startAyah = ayahNumber,
            endAyah = ayahNumber
        )
        audioController.playAyah(
            surahNumber = surahNumber,
            ayahNumber = ayahNumber,
            reciterId = currentSettings.reciterEdition,
            speed = currentSettings.playbackSpeed
        )
    }

    fun togglePlayPause() = audioController.togglePlayPause()
    fun nextAyahAudio() = audioController.nextAyah()
    fun prevAyahAudio() = audioController.previousAyah()
    fun toggleRepeatAyah() = audioController.toggleRepeatAyah()
    fun stopAudio() = audioController.stop()

    fun setPlaybackSpeed(speed: Float) {
        viewModelScope.launch { prefs.setPlaybackSpeed(speed) }
        audioController.setSpeed(speed)
    }

    fun setReciter(reciterId: String) {
        viewModelScope.launch { prefs.setReciterEdition(reciterId) }
        audioController.changeReciter(reciterId)
    }

    // --- Search ---
    fun updateExploreQuery(query: String) {
        _exploreState.update { it.copy(query = query, searchError = null) }
    }

    fun submitSearch() {
        val query = _exploreState.value.query.trim()
        QuranCatalog.parseJumpToAyah(query)?.let { (surah, ayah) ->
            openSurah(surah, ayah)
            return
        }
        if (query.length < 2) {
            _exploreState.update { it.copy(results = emptyList(), searchError = null) }
            return
        }
        viewModelScope.launch {
            prefs.addSearchHistory(query)
            _exploreState.update { it.copy(isSearching = true, searchError = null) }
            val result = repository.searchQuran(query, settings.value.primaryTranslation)
            _exploreState.update { state ->
                result.fold(
                    onSuccess = { hits ->
                        state.copy(isSearching = false, results = hits, searchError = null)
                    },
                    onFailure = { err ->
                        state.copy(
                            isSearching = false,
                            searchError = err.localizedMessage ?: "Search error"
                        )
                    }
                )
            }
        }
    }

    // --- Offline Text & Audio Downloads ---
    fun downloadSurah(surahNumber: Int) {
        viewModelScope.launch {
            _libraryState.update { it.copy(downloadingTextSurah = surahNumber, statusMessage = null) }
            val res = repository.downloadSurahOffline(surahNumber, settings.value)
            _libraryState.update {
                it.copy(
                    downloadingTextSurah = null,
                    statusMessage = if (res.isFailure) "Download failed. Check internet connection." else null
                )
            }
        }
    }

    fun removeOfflineSurah(surahNumber: Int) {
        viewModelScope.launch { repository.removeOfflineSurah(surahNumber) }
    }

    fun downloadJuzAmma() {
        viewModelScope.launch {
            _libraryState.update { it.copy(isDownloadingBatch = true, statusMessage = null) }
            val currentSettings = settings.value
            var failures = 0
            for (surah in 78..114) {
                val res = repository.downloadSurahOffline(surah, currentSettings)
                if (res.isFailure) failures++
            }
            _libraryState.update {
                it.copy(
                    isDownloadingBatch = false,
                    statusMessage = if (failures > 0) "Some Surahs could not be downloaded." else null
                )
            }
        }
    }

    fun clearAllDownloads() {
        viewModelScope.launch { repository.clearAllDownloads() }
    }

    fun downloadSurahAudio(reciterId: String, surahNumber: Int) {
        viewModelScope.launch {
            val key = "$reciterId:$surahNumber"
            val total = QuranCatalog.getSurah(surahNumber).ayahCount
            _libraryState.update {
                it.copy(
                    downloadingAudioKey = key,
                    audioDownloadProgress = 0 to total,
                    statusMessage = null
                )
            }
            val res = repository.downloadSurahAudio(reciterId, surahNumber) { done, tot ->
                _libraryState.update { it.copy(audioDownloadProgress = done to tot) }
            }
            _libraryState.update {
                it.copy(
                    downloadingAudioKey = null,
                    audioDownloadProgress = null,
                    statusMessage = if (res.isFailure) "Audio download failed. Check network." else null
                )
            }
        }
    }

    private var downloadAllJob: kotlinx.coroutines.Job? = null

    /**
     * One-tap full offline download (user order 2026-12-25): every surah's
     * audio for the selected reciter + all surah texts + every adhan voice.
     * Skips already-downloaded items, reports progress, cancellable.
     * Per-item download buttons remain available separately.
     */
    fun downloadEverythingOffline() {
        if (downloadAllJob?.isActive == true) return
        downloadAllJob = viewModelScope.launch {
            val reciterId = settings.value.reciterEdition
            val total = 114 + 114 + com.example.prayer.AdhanVoices.all.size
            var done = 0
            var failures = 0
            _libraryState.update { it.copy(isDownloadingAll = true, downloadAllProgress = 0 to total, statusMessage = null) }
            try {
                for (surah in 1..114) {
                    if (downloadAllJob?.isCancelled == true) throw kotlinx.coroutines.CancellationException()
                    _libraryState.update { it.copy(downloadAllLabel = "audio:$surah", downloadAllProgress = done to total) }
                    val res = repository.downloadSurahAudio(reciterId, surah) { _, _ -> }
                    if (res.isFailure) failures++
                    done++
                }
                for (surah in 1..114) {
                    if (downloadAllJob?.isCancelled == true) throw kotlinx.coroutines.CancellationException()
                    _libraryState.update { it.copy(downloadAllLabel = "text:$surah", downloadAllProgress = done to total) }
                    val res = repository.downloadSurahOffline(surah, settings.value)
                    if (res.isFailure) failures++
                    done++
                }
                for (voice in com.example.prayer.AdhanVoices.all) {
                    if (downloadAllJob?.isCancelled == true) throw kotlinx.coroutines.CancellationException()
                    _libraryState.update { it.copy(downloadAllLabel = "adhan:${voice.id}", downloadAllProgress = done to total) }
                    val f = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                        com.example.prayer.AdhanAudioStore.ensureDownloaded(getApplication(), voice)
                    }
                    if (f == null) failures++
                    done++
                }
                _libraryState.update {
                    it.copy(
                        isDownloadingAll = false, downloadAllProgress = null, downloadAllLabel = null,
                        statusMessage = if (failures > 0) "download_all_partial:$failures" else "download_all_done"
                    )
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                _libraryState.update {
                    it.copy(isDownloadingAll = false, downloadAllProgress = null, downloadAllLabel = null,
                        statusMessage = "download_all_cancelled")
                }
                throw e
            }
        }
    }

    fun cancelDownloadEverything() {
        downloadAllJob?.cancel()
    }

    fun deleteSurahAudio(reciterId: String, surahNumber: Int) {
        viewModelScope.launch { repository.deleteSurahAudio(reciterId, surahNumber) }
    }

    // --- Prayer Times, GPS, & Adhan ---
    fun fetchPrayerWithGps() {
        viewModelScope.launch {
            val isAr0 = settings.value.appLanguage == AppLanguage.ARABIC
            _prayerState.update {
                it.copy(
                    isFetchingGps = true, errorMessage = null,
                    gpsStatus = if (isAr0) "جارٍ تحديد الموقع…" else "Locating…"
                )
            }
            val gpsRes = LocationAndCompassHelper.fetchCurrentGpsLocation(getApplication())
            gpsRes.fold(
                onSuccess = { loc ->
                    val label = if (loc.countryName.isNotBlank()) "${loc.cityName}, ${loc.countryName}" else loc.cityName
                    prefs.savePrayerLocation(loc.cityName, loc.countryName, loc.latitude, loc.longitude, isGps = true)
                    val isAr1 = settings.value.appLanguage == AppLanguage.ARABIC
                    _prayerState.update {
                        it.copy(gpsStatus = if (isAr1) {
                            "تم تحديد الموقع: ${loc.cityName} (الدقة ${loc.accuracyM.toInt()} م، المزوّد ${loc.provider.ifBlank { "النظام" }}، عمر الموقع ${loc.ageSec / 60} دقيقة)"
                        } else {
                            "Located: ${loc.cityName} (accuracy ${loc.accuracyM.toInt()} m, ${loc.provider})"
                        })
                    }
                    refreshPrayerTimes(loc.latitude, loc.longitude, label, autoDetected = false)
                },
                onFailure = {
                    // Failed GPS keeps the saved city untouched; message
                    // follows the app language (فصحى in Arabic UI).
                    val isAr = settings.value.appLanguage == AppLanguage.ARABIC
                    _prayerState.update {
                        it.copy(
                            isFetchingGps = false,
                            gpsStatus = null,
                            errorMessage = if (!LocationAndCompassHelper.isLocationEnabled(getApplication())) {
                                if (isAr) "خدمة الموقع مغلقة. فعّلها من الإعدادات ثم أعد المحاولة."
                                else "Location services are off. Enable them in Settings and retry."
                            } else if (isAr) {
                                "تعذّر تحديد الموقع. اقترب من نافذة أو اختر المدينة يدويًا."
                            } else {
                                "Location unavailable. Move near a window or choose a city manually."
                            }
                        )
                    }
                }
            )
            _prayerState.update { it.copy(isFetchingGps = false) }
        }
    }

    fun selectManualCity(city: CityOption) {
        viewModelScope.launch {
            val label = "${city.cityAr} / ${city.cityEn}"
            prefs.savePrayerLocation(label, city.countryEn, city.latitude, city.longitude, isGps = false)
            refreshPrayerTimes(city.latitude, city.longitude, label, autoDetected = false)
        }
    }

    fun refreshCurrentPrayerTimes() {
        val s = settings.value
        viewModelScope.launch {
            refreshPrayerTimes(s.prayerLatitude, s.prayerLongitude, s.prayerCityName, autoDetected = !s.hasSavedPrayerLocation)
        }
    }


    private fun seedPrayerStateSync() {
        val app = getApplication<Application>()
        val stored = com.example.prayer.PrayerAlarmStore.computeForDate(app, Calendar.getInstance())
        val seeded = stored ?: run {
            val tzCity = PrayerLocationsCatalog.detectCityFromTimezoneAndLocale()
            PrayerLocationsCatalog.computeOfflineFallback(
                tzCity.latitude, tzCity.longitude,
                "${tzCity.cityAr} / ${tzCity.cityEn}"
            )
        }
        _prayerState.update { it.copy(prayerTimes = seeded) }
        updateNextPrayerCountdown()
    }

    private suspend fun refreshPrayerTimes(
        lat: Double,
        lon: Double,
        cityLabel: String,
        autoDetected: Boolean
    ) {
        val bearing = PrayerLocationsCatalog.calculateQiblaBearing(lat, lon)
        val distKm = PrayerLocationsCatalog.distanceToMakkahKm(lat, lon)
        _prayerState.update {
            it.copy(
                isLoading = true,
                qiblaBearingDeg = bearing,
                distanceToMakkahKm = distKm,
                isAutoDetectedLocation = autoDetected,
                errorMessage = null
            )
        }

        // Read the persisted calculation convention directly: settings.value
        // may still be defaults while DataStore loads on app start.
        val calcSettings = prefs.settingsFlow.first()
        val calcMethod = calcSettings.prayerCalculationMethod
        val asrMadhab = calcSettings.asrMadhab

        // Offline result on screen immediately; API only refines it.
        // Waiting for the network left Fajr/00:00:00/loading on home.
        val offline = PrayerLocationsCatalog.computeOfflineFallback(
            lat, lon, cityLabel, calcMethod, asrMadhab
        )
        _prayerState.update { it.copy(prayerTimes = offline) }
        updateNextPrayerCountdown()

        val resolved: PrayerTimesResult = try {
            val tsSec = System.currentTimeMillis() / 1000L
            val resp = prayerApi.getTimingsByCoords(
                tsSec, lat, lon,
                method = calcMethod.apiMethod,
                school = asrMadhab.apiSchool
            )
            val data = resp.data
            val t = data?.timings
            if (t != null) {
                val hijri = data.date?.hijri
                val hijriAr = listOfNotNull(
                    hijri?.weekday?.ar,
                    hijri?.day,
                    hijri?.month?.ar,
                    hijri?.year
                ).filter { it.isNotBlank() }.joinToString(" ")
                val hijriEn = listOfNotNull(
                    hijri?.weekday?.en,
                    hijri?.day,
                    hijri?.month?.en,
                    hijri?.year
                ).filter { it.isNotBlank() }.joinToString(" ")

                PrayerTimesResult(
                    fajr = t.Fajr.substringBefore(" "),
                    sunrise = t.Sunrise.substringBefore(" "),
                    dhuhr = t.Dhuhr.substringBefore(" "),
                    asr = t.Asr.substringBefore(" "),
                    maghrib = t.Maghrib.substringBefore(" "),
                    isha = t.Isha.substringBefore(" "),
                    hijriDateAr = hijriAr.ifBlank { hijri?.date ?: "" },
                    hijriDateEn = hijriEn.ifBlank { hijri?.date ?: "" },
                    gregorianDate = data.date?.readable ?: "",
                    cityLabel = cityLabel,
                    isFromApi = true
                )
            } else {
                PrayerLocationsCatalog.computeOfflineFallback(lat, lon, cityLabel, calcMethod, asrMadhab)
            }
        } catch (_: Exception) {
            PrayerLocationsCatalog.computeOfflineFallback(lat, lon, cityLabel, calcMethod, asrMadhab)
        }

        _prayerState.update { it.copy(isLoading = false, prayerTimes = resolved) }
        updateNextPrayerCountdown()

        // Persist for receivers, then (re)arm everything from stored
        // state so alarms/countdown survive process death and reboot.
        com.example.prayer.PrayerAlarmStore.saveTimes(getApplication(), resolved)
        com.example.prayer.PrayerAlarmStore.saveCalculation(
            getApplication(), lat, lon, calcMethod, asrMadhab
        )
        // Read persisted settings directly: settings.value may still be
        // the initial (all-off) value while DataStore loads, which used
        // to silently skip scheduling the adhan on app start.
        val persisted = prefs.settingsFlow.first()
        com.example.prayer.PrayerAlarmStore.saveToggles(
            getApplication(),
            persisted.adhanNotificationsEnabled,
            persisted.countdownNotificationEnabled,
            persisted.appLanguage == AppLanguage.ARABIC
        )
        if (persisted.adhanNotificationsEnabled) {
            AdhanScheduler.scheduleDailyAdhanAlerts(getApplication(), resolved)
        }
        com.example.prayer.PrayerAlarmStore.refreshCountdown(getApplication())
    }

    private var lastCountdownNotifKey = ""

    fun setPrayerCalculationMethod(method: com.example.prayer.PrayerCalculationMethod) {
        viewModelScope.launch {
            prefs.setPrayerCalculationMethod(method)
            refreshCurrentPrayerTimes()
        }
    }

    fun setAsrMadhab(madhab: com.example.prayer.AsrMadhab) {
        viewModelScope.launch {
            prefs.setAsrMadhab(madhab)
            refreshCurrentPrayerTimes()
        }
    }

    fun setCountdownNotificationEnabled(enabled: Boolean) {
        // Persist to adhan_prefs NOW: receivers read only that store.
        // Without this, refreshCountdown() in the receiver saw the old
        // (disabled) value and the notification stayed stale on Fajr
        // until the app was opened again.
        com.example.prayer.PrayerAlarmStore.saveToggles(
            getApplication(), null, enabled,
            settings.value.appLanguage == AppLanguage.ARABIC
        )
        viewModelScope.launch {
            prefs.setCountdownNotificationEnabled(enabled)
            lastCountdownNotifKey = ""
            if (enabled) {
                updateNextPrayerCountdown()
                com.example.prayer.PrayerAlarmStore.refreshCountdown(getApplication())
            } else {
                com.example.prayer.PrayerCountdownNotification.cancel(getApplication())
                com.example.prayer.AdhanScheduler.cancelCountdownRefresh(getApplication())
            }
        }
    }

    fun setAdhanNotificationsEnabled(enabled: Boolean) {
        com.example.prayer.PrayerAlarmStore.saveToggles(
            getApplication(), enabled, null,
            settings.value.appLanguage == AppLanguage.ARABIC
        )
        viewModelScope.launch {
            prefs.setAdhanNotificationsEnabled(enabled)
            if (enabled) {
                val pt = _prayerState.value.prayerTimes
                if (pt != null) {
                    AdhanScheduler.scheduleDailyAdhanAlerts(getApplication(), pt)
                } else {
                    // Times not loaded yet: arm from last stored times.
                    com.example.prayer.PrayerAlarmStore.restoreAll(getApplication())
                }
            } else {
                AdhanScheduler.cancelAllAdhanAlerts(getApplication())
            }
        }
    }

    private fun updateNextPrayerCountdown() {
        val pt = _prayerState.value.prayerTimes ?: return
        val now = Calendar.getInstance()
        val nowSec = now.get(Calendar.HOUR_OF_DAY) * 3600 +
            now.get(Calendar.MINUTE) * 60 +
            now.get(Calendar.SECOND)

        data class Slot(val ar: String, val en: String, val hhmm: String)
        val slots = listOf(
            Slot("الفجر", "Fajr", pt.fajr),
            Slot("الشروق", "Sunrise", pt.sunrise),
            Slot("الظهر", "Dhuhr", pt.dhuhr),
            Slot("العصر", "Asr", pt.asr),
            Slot("المغرب", "Maghrib", pt.maghrib),
            Slot("العشاء", "Isha", pt.isha)
        )

        var chosen: Slot? = null
        var diffSec = 0
        for (slot in slots) {
            val parts = slot.hhmm.split(":")
            if (parts.size < 2) continue
            val h = parts[0].toIntOrNull() ?: continue
            val m = parts[1].toIntOrNull() ?: continue
            val slotSec = h * 3600 + m * 60
            if (slotSec > nowSec) {
                chosen = slot
                diffSec = slotSec - nowSec
                break
            }
        }

        if (chosen == null) {
            // After Isha: tomorrow's Fajr at tomorrow's calculated time,
            // not today's Fajr clock time repeated.
            val tomorrowFajr = com.example.prayer.PrayerAlarmStore.computeForDate(
                getApplication(),
                Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }
            )?.fajr?.substringBefore(" ")?.trim()?.takeIf { it.contains(":") } ?: pt.fajr
            val parts = tomorrowFajr.split(":")
            val h = parts.getOrNull(0)?.toIntOrNull() ?: 5
            val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
            val fajrSec = h * 3600 + m * 60
            chosen = slots.first().copy(hhmm = tomorrowFajr)
            diffSec = (86400 - nowSec) + fajrSec
        }

        val hrs = diffSec / 3600
        val mins = (diffSec % 3600) / 60
        val secs = diffSec % 60
        val countdown = String.format(Locale.US, "%02d:%02d:%02d", hrs, mins, secs)

        _prayerCountdownText.value = countdown

        if (settings.value.countdownNotificationEnabled) {
            val key = "${chosen.en}|${diffSec / 60}"
            if (key != lastCountdownNotifKey) {
                lastCountdownNotifKey = key
                com.example.prayer.PrayerCountdownNotification.show(
                    getApplication(),
                    chosen.ar,
                    chosen.en,
                    System.currentTimeMillis() + diffSec * 1000L,
                    settings.value.appLanguage == AppLanguage.ARABIC,
                    chosen.hhmm
                )
            }
        }
        val currentPrayer = _prayerState.value
        if (currentPrayer.nextPrayerNameEn != chosen.en) {
            _prayerState.update {
                it.copy(
                    nextPrayerNameAr = chosen.ar,
                    nextPrayerNameEn = chosen.en,
                    countdownText = countdown
                )
            }
        }
    }

    // --- Islamic Academy ---
    fun academyOpenLesson(lessonId: String) = viewModelScope.launch { prefs.academyOpenLesson(lessonId) }

    fun academyCompleteLesson(lessonId: String, quizScorePercent: Int, lessonPoints: Int) =
        viewModelScope.launch { prefs.academyCompleteLesson(lessonId, quizScorePercent, lessonPoints) }

    fun academyToggleFavorite(lessonId: String) =
        viewModelScope.launch { prefs.academyToggleFavorite(lessonId) }

    /** Offline download: writes the lesson text to internal storage. */
    fun academySetDownloaded(lesson: com.example.model.AcademyLesson, downloaded: Boolean) =
        viewModelScope.launch {
            val dir = java.io.File(getApplication<android.app.Application>().filesDir, "academy")
            val file = java.io.File(dir, "${lesson.id}.txt")
            if (downloaded) {
                dir.mkdirs()
                val text = buildString {
                    appendLine(lesson.titleAr)
                    appendLine(lesson.titleEn)
                    appendLine()
                    lesson.sections.forEach { section ->
                        appendLine(section.headingAr)
                        appendLine(section.textAr)
                        appendLine(section.headingEn)
                        appendLine(section.textEn)
                        appendLine()
                    }
                    appendLine("المصادر / Sources:")
                    lesson.sources.forEach { appendLine("- $it") }
                }
                runCatching { file.writeText(text) }
            } else {
                runCatching { file.delete() }
            }
            prefs.academySetDownloaded(lesson.id, downloaded && file.exists())
        }

    fun academySetPlacementLevel(level: String) =
        viewModelScope.launch { prefs.academySetPlacementLevel(level) }

    fun academySetDailyGoal(lessons: Int) =
        viewModelScope.launch { prefs.academySetDailyGoal(lessons) }

    fun academySetReminder(enabled: Boolean) = viewModelScope.launch {
        prefs.academySetReminder(enabled)
        val app = getApplication<android.app.Application>()
        if (enabled) com.example.prayer.AcademyReminder.schedule(app)
        else com.example.prayer.AcademyReminder.cancel(app)
    }

    // --- Adhkar tap counters ---
    fun tapDhikr(id: String, targetCount: Int) {
        _adhkarCounts.update { map ->
            val current = map[id] ?: 0
            val next = if (current >= targetCount) targetCount else current + 1
            map + (id to next)
        }
    }

    fun resetDhikr(id: String) {
        _adhkarCounts.update { it - id }
    }

    fun toggleFavoriteDhikr(id: String) = viewModelScope.launch { prefs.toggleFavoriteDhikr(id) }
    fun clearSearchHistory() = viewModelScope.launch { prefs.clearSearchHistory() }
    fun togglePrayerDone(index: Int) = viewModelScope.launch { prefs.togglePrayerDone(index) }

    // --- Settings updates ---
    fun setThemeMode(mode: AppThemeMode) = viewModelScope.launch { prefs.setThemeMode(mode) }
    fun setAccentStyle(style: AccentStyle) = viewModelScope.launch { prefs.setAccentStyle(style) }
    fun setMushafPageStyle(style: MushafPageStyle) = viewModelScope.launch { prefs.setMushafPageStyle(style) }
    fun setAppLanguage(language: AppLanguage) = viewModelScope.launch {
        prefs.setAppLanguage(language)
        // Keep notification language in sync and re-post the prayer
        // notification immediately in the newly chosen language.
        com.example.prayer.PrayerAlarmStore.saveToggles(
            getApplication(), null, null, language == AppLanguage.ARABIC
        )
        com.example.prayer.PrayerAlarmStore.refreshCountdown(getApplication())
    }
    fun setReadingMode(mode: ReadingMode) = viewModelScope.launch { prefs.setReadingMode(mode) }
    fun setScriptStyle(style: ArabicScriptStyle) = viewModelScope.launch { prefs.setScriptStyle(style) }
    fun setArabicFontSize(sizeSp: Float) = viewModelScope.launch { prefs.setArabicFontSize(sizeSp) }
    fun setTranslationFontSize(sizeSp: Float) = viewModelScope.launch { prefs.setTranslationFontSize(sizeSp) }
    fun setShowTranslation(show: Boolean) = viewModelScope.launch { prefs.setShowTranslation(show) }
    fun setShowInlineTafsir(show: Boolean) = viewModelScope.launch { prefs.setShowInlineTafsir(show) }
    fun setTajweedColorsInVerseMode(enabled: Boolean) = viewModelScope.launch { prefs.setTajweedColorsInVerseMode(enabled) }
    fun setPrimaryTranslation(id: String) = viewModelScope.launch { prefs.setPrimaryTranslation(id) }
    fun setShowSecondaryTranslation(show: Boolean) = viewModelScope.launch { prefs.setShowSecondaryTranslation(show) }
    fun setSecondaryTranslation(id: String) = viewModelScope.launch { prefs.setSecondaryTranslation(id) }
    fun setTafsirEdition(id: String) = viewModelScope.launch { prefs.setTafsirEdition(id) }
    fun setAutoScrollAudio(enabled: Boolean) = viewModelScope.launch { prefs.setAutoScrollAudio(enabled) }

    fun setPageTurnSound(enabled: Boolean) {
        viewModelScope.launch { prefs.setPageTurnSound(enabled) }
        if (enabled) AppSoundManager.playPageTurn(true)
    }

    fun setButtonClickSound(enabled: Boolean) {
        viewModelScope.launch { prefs.setButtonClickSound(enabled) }
        if (enabled) AppSoundManager.playButtonClick(true)
    }

    fun setAdhanSound(enabled: Boolean) {
        viewModelScope.launch { prefs.setAdhanSound(enabled) }
    }

    fun setAdhanVoice(voiceId: String) {
        viewModelScope.launch {
            prefs.setAdhanVoice(voiceId)
            // Download the chosen voice once so prayer-time playback is
            // instant and works offline.
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                com.example.prayer.AdhanAudioStore.ensureDownloaded(
                    getApplication(),
                    com.example.prayer.AdhanVoices.byId(voiceId)
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioController.release()
    }
}
