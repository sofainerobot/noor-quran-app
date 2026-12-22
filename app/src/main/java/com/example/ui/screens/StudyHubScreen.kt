package com.example.ui.screens

import com.example.ui.components.RegisterScrollToTop

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.UserSettings
import com.example.model.HifzSurahProgress
import com.example.model.KhatmahHelper
import com.example.model.KidsSurahsCatalog
import com.example.model.QuranCatalog
import com.example.model.TajweedLessonsData
import com.example.model.TajweedParser
import com.example.ui.components.PremiumButton
import com.example.ui.components.PremiumButtonStyle
import com.example.ui.components.PremiumGradientCard
import com.example.ui.components.NoorChip
import com.example.ui.components.NoorHero
import com.example.ui.components.NoorPalette
import com.example.ui.components.NoorProgressRing
import com.example.ui.components.NoorScreenHeader
import com.example.ui.components.NoorSectionTitle
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import com.example.ui.components.PremiumSectionHeader
import com.example.ui.components.RubElHizbBadge
import com.example.ui.state.AppStrings
import com.example.ui.theme.AmiriFontFamily

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun StudyHubScreen(
    settings: UserSettings,
    strings: AppStrings,
    isArabicUi: Boolean,
    hifzProgress: List<HifzSurahProgress>,
    onStartHifzSurah: (surahNumber: Int) -> Unit,
    onSetDailyGoal: (Int) -> Unit,
    onMarkReviewed: (HifzSurahProgress) -> Unit,
    onListenVerse: (surahNumber: Int, ayahNumber: Int) -> Unit,
    onPlayAyahRange: (surahNumber: Int, startAyah: Int, endAyah: Int, repeatEach: Int) -> Unit,
    onOpenVerseInReader: (surahNumber: Int, ayahNumber: Int) -> Unit,
    onQuizScoreSaved: (Int) -> Unit,
    onSetKhatmahDays: (Int) -> Unit,
    onLogKhatmahPages: (Int) -> Unit,
    onResetKhatmah: () -> Unit,
    onOpenKhatmahPortion: () -> Unit,
    onToggleKidsSurah: (Int) -> Unit,
    scrollToTopBus: com.example.ui.components.ScrollToTopBus? = null,
    modifier: Modifier = Modifier
) {
    var selectedSubTab by rememberSaveable { mutableIntStateOf(0) } // 0=Hifz, 1=Khatmah, 2=Kids, 3=Tajweed, 4=Quiz

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
    val mainListState = rememberLazyListState()
    RegisterScrollToTop(scrollToTopBus, mainListState)

        LazyColumn(
            state = mainListState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                NoorScreenHeader(
                    when (selectedSubTab) {
                        0 -> strings.hifzTitle
                        1 -> strings.khatmahTitle
                        2 -> strings.kidsTitle
                        3 -> strings.tajweedLessonsTitle
                        else -> strings.tajweedQuizTitle
                    },
                    if (isArabicUi) "حفظ وختمة وتجويد بخطوات ثابتة" else "Memorize, complete and recite beautifully", isArabicUi)
            }

            item {
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NoorChip(strings.hifzTitle, selectedSubTab == 0, { selectedSubTab = 0 }, Modifier.testTag("study_tab_hifz"), Icons.Filled.Psychology)
                    NoorChip(strings.khatmahTitle, selectedSubTab == 1, { selectedSubTab = 1 }, Modifier.testTag("study_tab_khatmah"), Icons.AutoMirrored.Filled.MenuBook)
                    NoorChip(strings.kidsTitle, selectedSubTab == 2, { selectedSubTab = 2 }, Modifier.testTag("study_tab_kids"), Icons.Filled.ChildCare)
                    NoorChip(strings.tajweedLessonsTitle, selectedSubTab == 3, { selectedSubTab = 3 }, Modifier.testTag("study_tab_tajweed"), Icons.Filled.School)
                    NoorChip(strings.tajweedQuizTitle, selectedSubTab == 4, { selectedSubTab = 4 }, Modifier.testTag("study_tab_quiz"), Icons.Filled.Quiz)
                }
            }
            item {
                PrimaryScrollableTabRow(
                    selectedTabIndex = selectedSubTab,
                    containerColor = Color.Transparent,
                    edgePadding = 0.dp,
                    modifier = Modifier.height(0.dp).clipToBounds()
                ) {
                    Tab(
                        selected = selectedSubTab == 0,
                        onClick = { selectedSubTab = 0 },
                        text = {
                            Text(
                                text = strings.hifzTitle,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        icon = { Icon(Icons.Filled.Psychology, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    )
                    Tab(
                        selected = selectedSubTab == 1,
                        onClick = { selectedSubTab = 1 },
                        text = {
                            Text(
                                text = strings.khatmahTitle,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        icon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    )
                    Tab(
                        selected = selectedSubTab == 2,
                        onClick = { selectedSubTab = 2 },
                        text = {
                            Text(
                                text = strings.kidsTitle,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        icon = { Icon(Icons.Filled.ChildCare, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    )
                    Tab(
                        selected = selectedSubTab == 3,
                        onClick = { selectedSubTab = 3 },
                        text = {
                            Text(
                                text = strings.tajweedLessonsTitle,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        icon = { Icon(Icons.Filled.School, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    )
                    Tab(
                        selected = selectedSubTab == 4,
                        onClick = { selectedSubTab = 4 },
                        text = {
                            Text(
                                text = strings.tajweedQuizTitle,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        icon = { Icon(Icons.Filled.Quiz, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    )
                }
            }

            when (selectedSubTab) {
                0 -> {
                    item {
                        val goal = settings.hifzDailyGoal.coerceAtLeast(1)
                        val done = settings.hifzCompletedToday
                        val ratio = (done.toFloat() / goal.toFloat()).coerceIn(0f, 1f)

                        PremiumGradientCard(isHighlighted = true) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = strings.dailyGoalLabel,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold, color = Color.White
                                        )
                                        Text(
                                            text = if (isArabicUi) "$done من $goal آيات اليوم" else "$done of $goal Ayahs today",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.85f)
                                        )
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.LocalFireDepartment,
                                                contentDescription = strings.streakLabel,
                                                tint = MaterialTheme.colorScheme.secondary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (isArabicUi) "${settings.hifzStreakDays} يوم" else "${settings.hifzStreakDays}d streak",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                LinearProgressIndicator(
                                    progress = { ratio },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(CircleShape),
                                    color = MaterialTheme.colorScheme.secondary
                                )

                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(3, 5, 10, 15, 20).forEach { target ->
NoorChip(if (isArabicUi) "$target آيات" else "$target/day", settings.hifzDailyGoal == target, { onSetDailyGoal(target) })
                                    }
                                }
                            }
                        }
                    }

                    item {
NoorSectionTitle(if (isArabicUi) "ابدأ جلسة حفظ" else "Start Hifz Session")
                    }

                    item {
                        val starterSurahs = listOf(1, 67, 78, 87, 93, 97, 112, 113, 114)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            starterSurahs.forEach { num ->
                                val meta = QuranCatalog.getSurah(num)
                                PremiumButton(
                                    text = if (isArabicUi) "سورة ${meta.nameArabic}" else meta.nameEnglish,
                                    onClick = { onStartHifzSurah(num) },
                                    style = PremiumButtonStyle.OUTLINED_GLASS,
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                    modifier = Modifier.testTag("hifz_quick_surah_$num")
                                )
                            }
                        }
                    }

                    item {
NoorSectionTitle(strings.reviewQueueTitle)
                    }

                    if (hifzProgress.isEmpty()) {
                        item {
                            PremiumGradientCard {
                                Text(
                                    text = if (isArabicUi) {
                                        "لم تسجل أي سورة في قائمة المراجعة بعد. افتح أي سورة في وضع الحفظ ثم اضغط «تسجيل حفظ السورة» ليظهر تذكير المراجعة هنا."
                                    } else {
                                        "No memorized surahs logged yet. Open any Surah in Hifz Mode and tap 'Save Surah to Hifz' to schedule automatic spaced reviews."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        items(hifzProgress, key = { it.surahNumber }) { prog ->
                            val surah = QuranCatalog.getSurah(prog.surahNumber)
                            val isDue = prog.nextReviewDueAt <= System.currentTimeMillis()
                            PremiumGradientCard(
                                isHighlighted = isDue,
                                onClick = { onStartHifzSurah(prog.surahNumber) }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RubElHizbBadge(
                                        numberText = if (isArabicUi) QuranCatalog.toArabicDigits(surah.number) else surah.number.toString(),
                                        size = 38.dp
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isArabicUi) "سورة ${surah.nameArabic}" else surah.nameEnglish,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = if (isArabicUi) {
                                                "${prog.memorizedAyahs}/${prog.totalAyahs} آية • " +
                                                    if (isDue) "مستحقة للمراجعة الآن" else "المرحلة ${prog.masteryStage}/3"
                                            } else {
                                                "${prog.memorizedAyahs}/${prog.totalAyahs} ayahs • " +
                                                    if (isDue) "Due for review now" else "Stage ${prog.masteryStage}/3"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (isDue) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    PremiumButton(
                                        text = strings.markReviewedBtn,
                                        icon = Icons.Filled.CheckCircle,
                                        style = PremiumButtonStyle.EMERALD_PRIMARY,
                                        onClick = { onMarkReviewed(prog) },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // Khatmah Tracker
                    item {
                        val dailyPages = KhatmahHelper.dailyPagesForPlan(settings.khatmahTotalDays)
                        val progressRatio = (settings.khatmahCurrentPage.toFloat() / KhatmahHelper.TOTAL_MUSHAF_PAGES.toFloat()).coerceIn(0f, 1f)
                        val currentJuz = KhatmahHelper.juzForPage(settings.khatmahCurrentPage)
                        val remainingPages = (KhatmahHelper.TOTAL_MUSHAF_PAGES - settings.khatmahCurrentPage).coerceAtLeast(0)

                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            PremiumGradientCard(isHighlighted = true) {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = if (isArabicUi) "خطة الختمة (${settings.khatmahTotalDays} يوماً)" else "${settings.khatmahTotalDays}-Day Khatmah Plan",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.ExtraBold, color = Color.White
                                            )
                                            Text(
                                                text = if (isArabicUi) {
                                                    "الورد اليومي: $dailyPages صفحة • قرأت اليوم: ${settings.khatmahPagesReadToday}"
                                                } else {
                                                    "Daily Wird: $dailyPages pages • Today: ${settings.khatmahPagesReadToday} pages"
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color.White.copy(alpha = 0.85f)
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = MaterialTheme.colorScheme.secondaryContainer
                                        ) {
                                            Text(
                                                text = "${(progressRatio * 100).toInt()}%",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = MaterialTheme.colorScheme.secondary,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                            )
                                        }
                                    }

                                    LinearProgressIndicator(
                                        progress = { progressRatio },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(10.dp)
                                            .clip(CircleShape),
                                        color = MaterialTheme.colorScheme.secondary
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = if (isArabicUi) {
                                                "الصفحة ${settings.khatmahCurrentPage} من ٦٠٤ (الجزء $currentJuz)"
                                            } else {
                                                "Page ${settings.khatmahCurrentPage}/604 (Juz $currentJuz)"
                                            },
                                            style = MaterialTheme.typography.labelLarge,
                                            color = NoorPalette.Champagne
                                        )
                                        Text(
                                            text = if (isArabicUi) "المتبقي: $remainingPages ص" else "$remainingPages left",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White.copy(alpha = 0.8f)
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        PremiumButton(
                                            text = if (isArabicUi) "تسجيل +$dailyPages ص" else "+$dailyPages Pages",
                                            icon = Icons.Filled.Add,
                                            style = PremiumButtonStyle.EMERALD_PRIMARY,
                                            onClick = { onLogKhatmahPages(dailyPages) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("khatmah_log_daily")
                                        )
                                        PremiumButton(
                                            text = if (isArabicUi) "اقرأ وردك" else "Read Portion",
                                            icon = Icons.AutoMirrored.Filled.MenuBook,
                                            style = PremiumButtonStyle.GOLD_HIGHLIGHT,
                                            onClick = onOpenKhatmahPortion,
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("khatmah_open_portion")
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        listOf(1, 5, 10).forEach { quickPages ->
                                            PremiumButton(
                                                text = "+$quickPages",
                                                style = PremiumButtonStyle.OUTLINED_GLASS,
                                                onClick = { onLogKhatmahPages(quickPages) },
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        PremiumButton(
                                            text = if (isArabicUi) "تصفير" else "Reset",
                                            icon = Icons.Filled.Refresh,
                                            style = PremiumButtonStyle.OUTLINED_GLASS,
                                            onClick = onResetKhatmah,
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }

                            PremiumGradientCard {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = if (isArabicUi) "اختر مدة الختمة" else "Choose Khatmah Duration",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf(7, 15, 30, 60, 90).forEach { days ->
NoorChip(
                                                if (isArabicUi) "$days يوم (${KhatmahHelper.dailyPagesForPlan(days)} ص/يوم)"
                                                else "${days}d (${KhatmahHelper.dailyPagesForPlan(days)}p/day)",
                                                settings.khatmahTotalDays == days, { onSetKhatmahDays(days) })
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    // Kids Short Surahs Memorization Section
                    item {
                        PremiumGradientCard(isHighlighted = true) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isArabicUi) "رحلة الحافظ الصغير ⭐" else "Little Hafiz Journey ⭐",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold, color = Color.White
                                    )
                                    Text(
                                        text = if (isArabicUi) {
                                            "حفظت ${settings.kidsMemorizedSurahs.size} من ${KidsSurahsCatalog.surahs.size} سورة قصيرة"
                                        } else {
                                            "Memorized ${settings.kidsMemorizedSurahs.size} of ${KidsSurahsCatalog.surahs.size} short Surahs"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xFFDFB96B)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Filled.Star, contentDescription = null, tint = Color(0xFF1A1304), modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "${settings.kidsMemorizedSurahs.size}",
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFF1A1304)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    items(KidsSurahsCatalog.surahs, key = { "kids_${it.surahNumber}" }) { card ->
                        val surah = QuranCatalog.getSurah(card.surahNumber)
                        val isStarred = card.surahNumber in settings.kidsMemorizedSurahs
                        val accent = Color(card.accentColorHex)

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(22.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            accent.copy(alpha = 0.24f),
                                            MaterialTheme.colorScheme.surface
                                        )
                                    )
                                )
                                .clickable { onOpenVerseInReader(surah.number, 1) }
                                .padding(16.dp)
                                .testTag("kids_card_${surah.number}")
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(CircleShape)
                                                .background(accent.copy(alpha = 0.28f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = if (isArabicUi) QuranCatalog.toArabicDigits(surah.number) else surah.number.toString(),
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = accent
                                            )
                                        }
                                        Column {
                                            Text(
                                                text = if (isArabicUi) "سورة ${surah.nameArabic}" else "Surah ${surah.nameEnglish}",
                                                style = MaterialTheme.typography.titleLarge,
                                                fontFamily = if (isArabicUi) AmiriFontFamily else null,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                            Text(
                                                text = if (isArabicUi) {
                                                    "${card.subtitleAr} • ${surah.ayahCount} آيات"
                                                } else {
                                                    "${card.subtitleEn} • ${surah.ayahCount} ayahs"
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    IconButton(
                                        onClick = { onToggleKidsSurah(surah.number) },
                                        modifier = Modifier.testTag("kids_star_${surah.number}")
                                    ) {
                                        Icon(
                                            imageVector = if (isStarred) Icons.Filled.Star else Icons.Filled.CheckCircle,
                                            contentDescription = "Mark memorized",
                                            tint = if (isStarred) Color(0xFFF59E0B) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                            modifier = Modifier.size(30.dp)
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    PremiumButton(
                                        text = if (isArabicUi) "استماع وتكرار ٣×" else "Listen & Repeat 3x",
                                        icon = Icons.Filled.PlayArrow,
                                        style = PremiumButtonStyle.EMERALD_PRIMARY,
                                        onClick = { onPlayAyahRange(surah.number, 1, surah.ayahCount, 3) },
                                        modifier = Modifier.weight(1.3f)
                                    )
                                    PremiumButton(
                                        text = strings.readNow,
                                        style = PremiumButtonStyle.GOLD_HIGHLIGHT,
                                        onClick = { onStartHifzSurah(surah.number) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                3 -> {
                    // Tajweed Lessons
                    items(TajweedLessonsData.lessons, key = { it.id }, contentType = { "lesson_row" }) { lesson ->
                        val ruleColor = Color(lesson.rule.colorHex)
                        val coloredExample = remember(lesson.exampleVerseArabic) {
                            TajweedParser.buildTajweedAnnotatedString(
                                text = lesson.exampleVerseArabic,
                                defaultColor = Color.Unspecified,
                                darkSurface = true
                            )
                        }

                        PremiumGradientCard {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clip(CircleShape)
                                            .background(ruleColor)
                                    )
                                    Text(
                                        text = if (isArabicUi) lesson.titleAr else lesson.titleEn,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = ruleColor,
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = ruleColor.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = if (isArabicUi) "الحروف: ${lesson.lettersAr}" else "Letters: ${lesson.lettersAr}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = ruleColor,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }

                                Text(
                                    text = if (isArabicUi) lesson.explanationAr else lesson.explanationEn,
                                    style = MaterialTheme.typography.bodyMedium
                                )

                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                                Text(
                                                    text = coloredExample,
                                                    fontFamily = AmiriFontFamily,
                                                    fontSize = 24.sp,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                            IconButton(
                                                onClick = { onListenVerse(lesson.exampleSurah, lesson.exampleAyah) }
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                                    contentDescription = strings.playFromHere,
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                        Text(
                                            text = if (isArabicUi) lesson.exampleNoteAr else lesson.exampleNoteEn,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = if (isArabicUi) "افتح في المصحف ←" else "Open in Reader →",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.clickable {
                                                onOpenVerseInReader(lesson.exampleSurah, lesson.exampleAyah)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                else -> {
                    item {
                        TajweedQuizSection(
                            bestScore = settings.bestTajweedQuizScore,
                            isArabicUi = isArabicUi,
                            onSaveScore = onQuizScoreSaved
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun TajweedQuizSection(
    bestScore: Int,
    isArabicUi: Boolean,
    onSaveScore: (Int) -> Unit
) {
    val questions = TajweedLessonsData.quizQuestions
    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedAnswer by remember { mutableStateOf<Int?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var quizFinished by remember { mutableStateOf(false) }

    PremiumGradientCard {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isArabicUi) "اختبار أحكام التجويد" else "Tajweed Mastery Quiz",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isArabicUi) "أفضل نتيجة: $bestScore/${questions.size}" else "Best: $bestScore/${questions.size}",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }

            if (quizFinished) {
                Text(
                    text = if (isArabicUi) "نتيجتك: $score من ${questions.size}" else "Your Score: $score / ${questions.size}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                PremiumButton(
                    text = if (isArabicUi) "إعادة الاختبار" else "Retake Quiz",
                    icon = Icons.Filled.Refresh,
                    style = PremiumButtonStyle.GOLD_HIGHLIGHT,
                    onClick = {
                        currentIndex = 0
                        selectedAnswer = null
                        score = 0
                        quizFinished = false
                    },
                    modifier = Modifier.testTag("tajweed_quiz_restart")
                )
            } else {
                val q = questions[currentIndex]
                Text(
                    text = if (isArabicUi) "السؤال ${currentIndex + 1} من ${questions.size}" else "Question ${currentIndex + 1} of ${questions.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = if (isArabicUi) q.questionAr else q.questionEn,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = q.verseSnippet,
                            fontFamily = AmiriFontFamily,
                            fontSize = 24.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                        )
                    }
                }

                val opts = if (isArabicUi) q.optionsAr else q.optionsEn
                opts.forEachIndexed { idx, optText ->
                    val isChosen = selectedAnswer == idx
                    val isCorrect = idx == q.correctIndex
                    val border = when {
                        selectedAnswer == null -> BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        isCorrect -> BorderStroke(1.5.dp, Color(0xFF10B981))
                        isChosen -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.error)
                        else -> BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                    }

                    OutlinedButton(
                        onClick = {
                            if (selectedAnswer == null) {
                                selectedAnswer = idx
                                if (idx == q.correctIndex) score++
                            }
                        },
                        border = border,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quiz_option_$idx")
                    ) {
                        Text(optText, modifier = Modifier.fillMaxWidth())
                    }
                }

                if (selectedAnswer != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                    ) {
                        Text(
                            text = if (isArabicUi) q.explanationAr else q.explanationEn,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    PremiumButton(
                        text = if (currentIndex < questions.lastIndex) {
                            if (isArabicUi) "السؤال التالي" else "Next Question"
                        } else {
                            if (isArabicUi) "عرض النتيجة" else "Finish Quiz"
                        },
                        style = PremiumButtonStyle.EMERALD_PRIMARY,
                        onClick = {
                            if (currentIndex < questions.lastIndex) {
                                currentIndex++
                                selectedAnswer = null
                            } else {
                                quizFinished = true
                                onSaveScore(score)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
