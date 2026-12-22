package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.UserSettings
import com.example.model.AcademyAge
import com.example.model.AcademyCatalog
import com.example.model.AcademyCategory
import com.example.model.AcademyLesson
import com.example.model.AcademyLevel
import com.example.model.AcademyLink
import com.example.model.AcademyQuizQuestion
import com.example.model.AcademySectionKind
import com.example.ui.components.NoorPalette
import com.example.ui.state.AppStrings
import com.example.ui.theme.CairoFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * أكاديمية التعلّم الإسلامي — full academy system inside Noor Quran:
 * categories, level paths, lessons with sourced sections, quiz after each
 * lesson, points/badges/certificates (in-app only), favorites, history,
 * search, offline downloads, placement test, personal plan, dashboard.
 * Existing study features (hifz/khatmah/kids/tajweed) stay reachable via
 * [studyHubContent]; nothing was removed.
 */
private sealed interface AcademyRoute {
    data object Home : AcademyRoute
    data class Category(val category: AcademyCategory) : AcademyRoute
    data class Path(val level: AcademyLevel) : AcademyRoute
    data class Lesson(val lessonId: String) : AcademyRoute
    data class Quiz(val lessonId: String) : AcademyRoute
    data object Dashboard : AcademyRoute
    data object Search : AcademyRoute
    data object Placement : AcademyRoute
    data object StudyHub : AcademyRoute
}

@Composable
fun AcademyScreen(
    settings: UserSettings,
    strings: AppStrings,
    isArabicUi: Boolean,
    onOpenSurah: (surahNumber: Int, ayahNumber: Int) -> Unit,
    onOpenPrayerTab: () -> Unit,
    onOpenAdhkarTab: () -> Unit,
    onOpenLibraryTab: () -> Unit,
    onOpenLesson: (String) -> Unit,
    onCompleteLesson: (lessonId: String, quizScorePercent: Int, points: Int) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onSetDownloaded: (AcademyLesson, Boolean) -> Unit,
    onSetPlacementLevel: (String) -> Unit,
    onSetDailyGoal: (Int) -> Unit,
    onSetReminder: (Boolean) -> Unit,
    studyHubContent: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    var route by androidx.compose.runtime.remember { mutableStateOf<AcademyRoute>(AcademyRoute.Home) }
    val gold = NoorPalette.Champagne

    Box(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        AnimatedContent(
            targetState = route,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "academy_route",
            modifier = Modifier.fillMaxSize().widthIn(max = 720.dp)
        ) { current ->
            when (current) {
                AcademyRoute.Home -> AcademyHome(
                    settings = settings, isArabicUi = isArabicUi,
                    onCategory = { route = AcademyRoute.Category(it) },
                    onPath = { route = AcademyRoute.Path(it) },
                    onLesson = { onOpenLesson(it); route = AcademyRoute.Lesson(it) },
                    onDashboard = { route = AcademyRoute.Dashboard },
                    onSearch = { route = AcademyRoute.Search },
                    onPlacement = { route = AcademyRoute.Placement },
                    onStudyHub = { route = AcademyRoute.StudyHub }
                )
                is AcademyRoute.Category -> LessonListScreen(
                    title = if (isArabicUi) current.category.titleAr else current.category.titleEn,
                    subtitle = if (isArabicUi) current.category.descAr else current.category.descEn,
                    lessons = AcademyCatalog.byCategory(current.category),
                    settings = settings, isArabicUi = isArabicUi,
                    onBack = { route = AcademyRoute.Home },
                    onLesson = { onOpenLesson(it); route = AcademyRoute.Lesson(it) }
                )
                is AcademyRoute.Path -> LessonListScreen(
                    title = if (isArabicUi) "مسار ${current.level.titleAr}" else "${current.level.titleEn} path",
                    subtitle = if (isArabicUi) "دروس مرتبة في وحدات، أكملها بالترتيب" else "Ordered lessons in units",
                    lessons = AcademyCatalog.byLevel(current.level),
                    settings = settings, isArabicUi = isArabicUi,
                    onBack = { route = AcademyRoute.Home },
                    onLesson = { onOpenLesson(it); route = AcademyRoute.Lesson(it) }
                )
                is AcademyRoute.Lesson -> {
                    val lesson = AcademyCatalog.lesson(current.lessonId)
                    if (lesson == null) {
                        route = AcademyRoute.Home
                    } else {
                        LessonScreen(
                            lesson = lesson, settings = settings, isArabicUi = isArabicUi,
                            onBack = { route = AcademyRoute.Home },
                            onStartQuiz = { route = AcademyRoute.Quiz(lesson.id) },
                            onToggleFavorite = { onToggleFavorite(lesson.id) },
                            onToggleDownload = {
                                onSetDownloaded(lesson, lesson.id !in settings.academyDownloadedLessons)
                            },
                            onOpenSurah = onOpenSurah,
                            onOpenPrayerTab = onOpenPrayerTab,
                            onOpenAdhkarTab = onOpenAdhkarTab,
                            onOpenLibraryTab = onOpenLibraryTab,
                            onOpenStudyHub = { route = AcademyRoute.StudyHub }
                        )
                    }
                }
                is AcademyRoute.Quiz -> {
                    val lesson = AcademyCatalog.lesson(current.lessonId)
                    if (lesson == null) {
                        route = AcademyRoute.Home
                    } else {
                        QuizScreen(
                            title = if (isArabicUi) "اختبار: ${lesson.titleAr}" else "Quiz: ${lesson.titleEn}",
                            questions = lesson.quiz,
                            isArabicUi = isArabicUi,
                            onBack = { route = AcademyRoute.Lesson(lesson.id) },
                            onFinished = { scorePercent ->
                                onCompleteLesson(lesson.id, scorePercent, lesson.points)
                            },
                            onDone = { route = AcademyRoute.Dashboard }
                        )
                    }
                }
                AcademyRoute.Dashboard -> DashboardScreen(
                    settings = settings, isArabicUi = isArabicUi,
                    onBack = { route = AcademyRoute.Home },
                    onLesson = { onOpenLesson(it); route = AcademyRoute.Lesson(it) },
                    onSetDailyGoal = onSetDailyGoal,
                    onSetReminder = onSetReminder,
                    onPlacement = { route = AcademyRoute.Placement }
                )
                AcademyRoute.Search -> SearchScreen(
                    settings = settings, isArabicUi = isArabicUi,
                    onBack = { route = AcademyRoute.Home },
                    onLesson = { onOpenLesson(it); route = AcademyRoute.Lesson(it) }
                )
                AcademyRoute.Placement -> PlacementScreen(
                    isArabicUi = isArabicUi,
                    onBack = { route = AcademyRoute.Home },
                    onPlaced = { level ->
                        onSetPlacementLevel(level.name)
                        route = AcademyRoute.Path(level)
                    }
                )
                AcademyRoute.StudyHub -> Column(Modifier.fillMaxSize()) {
                    AcademyTopBar(
                        title = if (isArabicUi) "الحفظ والختمة والتجويد" else "Hifz, khatmah & tajweed",
                        isArabicUi = isArabicUi,
                        onBack = { route = AcademyRoute.Home }
                    )
                    Box(Modifier.weight(1f)) { studyHubContent() }
                }
            }
        }
    }
}

// ---------------------------------------------------------------- home

@Composable
private fun AcademyHome(
    settings: UserSettings,
    isArabicUi: Boolean,
    onCategory: (AcademyCategory) -> Unit,
    onPath: (AcademyLevel) -> Unit,
    onLesson: (String) -> Unit,
    onDashboard: () -> Unit,
    onSearch: () -> Unit,
    onPlacement: () -> Unit,
    onStudyHub: () -> Unit
) {
    val lessons = AcademyCatalog.lessons
    val completed = settings.academyCompletedLessons
    val progress = if (lessons.isEmpty()) 0f else completed.count { id -> lessons.any { it.id == id } }.toFloat() / lessons.size
    val placementLevel = AcademyLevel.entries.firstOrNull { it.name == settings.academyPlacementLevel }
    val nextLesson = remember(settings) {
        val pool = if (placementLevel != null) AcademyCatalog.byLevel(placementLevel) else lessons
        pool.firstOrNull { it.id !in completed } ?: lessons.firstOrNull { it.id !in completed }
    }
    val lastLesson = settings.academyLastLessonId.takeIf { it.isNotBlank() }
        ?.let { AcademyCatalog.lesson(it) }
    val dailyLesson = remember {
        val dayIndex = (System.currentTimeMillis() / (1000L * 60 * 60 * 24)).toInt()
        if (lessons.isEmpty()) null else lessons[dayIndex.mod(lessons.size)]
    }
    val todayDone = remember(settings) {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        settings.academyHistory.count {
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(it.second)) == today &&
                it.first in completed
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header hero
        Column(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF0E4D30), Color(0xFF052417))))
                .border(1.dp, NoorPalette.Champagne.copy(alpha = 0.55f), RoundedCornerShape(26.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.AutoStories, null, tint = NoorPalette.Champagne, modifier = Modifier.size(30.dp))
                Spacer(Modifier.width(10.dp))
                Text(
                    text = if (isArabicUi) "أكاديمية التعلّم الإسلامي" else "Islamic Learning Academy",
                    fontFamily = CairoFontFamily, fontSize = 23.sp,
                    fontWeight = FontWeight.ExtraBold, color = Color(0xFFFFF8E7)
                )
            }
            Text(
                text = if (isArabicUi) {
                    "تعلّم منظّم وموثّق بالمصادر، من الأساسيات إلى التعمّق"
                } else {
                    "Structured, source-documented learning, from basics to depth"
                },
                fontFamily = CairoFontFamily, fontSize = 13.sp,
                color = Color(0xFFFFF8E7).copy(alpha = 0.85f)
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (isArabicUi) {
                        "تقدمك ${(progress * 100).toInt()}% • ${settings.academyPoints} نقطة"
                    } else {
                        "Your progress ${(progress * 100).toInt()}% • ${settings.academyPoints} points"
                    },
                    fontFamily = CairoFontFamily, fontSize = 13.sp,
                    fontWeight = FontWeight.Bold, color = NoorPalette.Champagne,
                    modifier = Modifier.weight(1f)
                )
                GoldChip(if (isArabicUi) "لوحة تقدمي" else "My dashboard", onDashboard, "academy_dashboard_btn")
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(999.dp)),
                color = NoorPalette.Champagne,
                trackColor = Color.White.copy(alpha = 0.15f)
            )
            Text(
                text = if (isArabicUi) {
                    "هدف اليوم: $todayDone/${settings.academyDailyGoalLessons} درس • هدف الأسبوع: ${settings.academyDailyGoalLessons * 7} دروس"
                } else {
                    "Today: $todayDone/${settings.academyDailyGoalLessons} lessons • Weekly goal: ${settings.academyDailyGoalLessons * 7}"
                },
                fontFamily = CairoFontFamily, fontSize = 12.sp,
                color = Color(0xFFFFF8E7).copy(alpha = 0.8f)
            )
        }

        // Search + placement
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ActionTile(
                icon = Icons.Filled.Search,
                title = if (isArabicUi) "بحث في الأكاديمية" else "Search academy",
                modifier = Modifier.weight(1f), testTag = "academy_search_btn", onClick = onSearch
            )
            ActionTile(
                icon = Icons.Filled.EmojiEvents,
                title = if (isArabicUi) {
                    if (placementLevel == null) "اختبار تحديد المستوى" else "مستواك: ${placementLevel.titleAr}"
                } else {
                    if (placementLevel == null) "Placement test" else "Level: ${placementLevel.titleEn}"
                },
                modifier = Modifier.weight(1f), testTag = "academy_placement_btn", onClick = onPlacement
            )
        }

        // Continue last lesson / next suggested
        val continueLesson = lastLesson?.takeIf { it.id !in completed } ?: nextLesson
        if (continueLesson != null) {
            SectionTitle(if (isArabicUi) "واصل من حيث توقفت" else "Continue where you left off")
            LessonCard(continueLesson, settings, isArabicUi) { onLesson(continueLesson.id) }
        }
        if (dailyLesson != null) {
            SectionTitle(if (isArabicUi) "درس اليوم" else "Lesson of the day")
            LessonCard(dailyLesson, settings, isArabicUi) { onLesson(dailyLesson.id) }
        }

        // Learning paths
        SectionTitle(if (isArabicUi) "مسارات التعلّم" else "Learning paths")
        AcademyLevel.entries.forEach { level ->
            val levelLessons = AcademyCatalog.byLevel(level)
            val done = levelLessons.count { it.id in completed }
            Row(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, NoorPalette.Champagne.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                    .clickable { onPath(level) }
                    .padding(16.dp)
                    .testTag("academy_path_${level.name}"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (isArabicUi) "مسار ${level.titleAr}" else "${level.titleEn} path",
                        fontFamily = CairoFontFamily, fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isArabicUi) "$done/${levelLessons.size} دروس مكتملة"
                        else "$done/${levelLessons.size} lessons completed",
                        fontFamily = CairoFontFamily, fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LinearProgressIndicator(
                        progress = { if (levelLessons.isEmpty()) 0f else done.toFloat() / levelLessons.size },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(999.dp)),
                        color = NoorPalette.Champagne,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
                if (placementLevel == level) {
                    Spacer(Modifier.width(10.dp))
                    GoldChip(if (isArabicUi) "مسارك" else "Your path", { onPath(level) }, "academy_your_path")
                }
            }
        }

        // Categories grid
        SectionTitle(if (isArabicUi) "العلوم الشرعية" else "Islamic sciences")
        AcademyCategory.entries.chunked(2).forEach { rowCategories ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                rowCategories.forEach { category ->
                    val count = AcademyCatalog.byCategory(category).size
                    val done = AcademyCatalog.byCategory(category).count { it.id in completed }
                    Column(
                        modifier = Modifier.weight(1f).heightIn(min = 118.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Brush.verticalGradient(listOf(Color(0xFF0A3D27), Color(0xFF052417))))
                            .border(1.dp, NoorPalette.Champagne.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                            .clickable { onCategory(category) }
                            .padding(14.dp)
                            .testTag("academy_category_${category.name}"),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(categoryIcon(category), null, tint = NoorPalette.Champagne, modifier = Modifier.size(28.dp))
                        Column {
                            Text(
                                text = if (isArabicUi) category.titleAr else category.titleEn,
                                fontFamily = CairoFontFamily, fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold, color = Color(0xFFFFF8E7),
                                maxLines = 2, overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isArabicUi) "$done/$count دروس" else "$done/$count lessons",
                                fontFamily = CairoFontFamily, fontSize = 11.sp,
                                color = Color(0xFFFFF8E7).copy(alpha = 0.75f)
                            )
                        }
                    }
                }
                if (rowCategories.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        // Existing study features stay reachable
        ActionTile(
            icon = Icons.AutoMirrored.Filled.MenuBook,
            title = if (isArabicUi) "الحفظ والختمة والتجويد والمسابقات" else "Hifz, khatmah, tajweed & quizzes",
            modifier = Modifier.fillMaxWidth(), testTag = "academy_study_hub_btn", onClick = onStudyHub
        )
        Spacer(Modifier.height(16.dp))
    }
}

private fun categoryIcon(category: AcademyCategory): ImageVector = when (category) {
    AcademyCategory.QURAN_TAJWEED -> Icons.AutoMirrored.Filled.MenuBook
    AcademyCategory.TAFSIR -> Icons.Filled.AutoStories
    AcademyCategory.HADITH -> Icons.Filled.FormatQuote
    AcademyCategory.SEERAH -> Icons.Filled.History
    AcademyCategory.PROPHETS_COMPANIONS -> Icons.Filled.Groups
    AcademyCategory.FIQH -> Icons.Filled.Balance
    AcademyCategory.AQEEDAH -> Icons.Filled.Shield
    AcademyCategory.AKHLAQ -> Icons.Filled.Spa
    AcademyCategory.TAZKIYAH -> Icons.Filled.SelfImprovement
    AcademyCategory.DAILY -> Icons.Filled.WbSunny
}

// ---------------------------------------------------------------- lists

@Composable
private fun LessonListScreen(
    title: String,
    subtitle: String,
    lessons: List<AcademyLesson>,
    settings: UserSettings,
    isArabicUi: Boolean,
    onBack: () -> Unit,
    onLesson: (String) -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        AcademyTopBar(title, isArabicUi, onBack)
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (subtitle.isNotBlank()) {
                Text(
                    subtitle, fontFamily = CairoFontFamily, fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            var lastUnit = ""
            lessons.sortedWith(compareBy({ it.level.ordinal }, { it.order })).forEach { lesson ->
                val unit = if (isArabicUi) lesson.unitAr else lesson.unitEn
                if (unit != lastUnit) {
                    lastUnit = unit
                    SectionTitle(unit)
                }
                LessonCard(lesson, settings, isArabicUi) { onLesson(lesson.id) }
            }
            if (lessons.isEmpty()) {
                Text(
                    if (isArabicUi) "لا توجد دروس بعد في هذا القسم" else "No lessons yet in this section",
                    fontFamily = CairoFontFamily, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun LessonCard(
    lesson: AcademyLesson,
    settings: UserSettings,
    isArabicUi: Boolean,
    onClick: () -> Unit
) {
    val done = lesson.id in settings.academyCompletedLessons
    val score = settings.academyQuizBestScores[lesson.id]
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, NoorPalette.Champagne.copy(alpha = if (done) 0.8f else 0.4f), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(16.dp)
            .testTag("academy_lesson_${lesson.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(46.dp).clip(CircleShape)
                .background(Brush.verticalGradient(listOf(Color(0xFF0E4D30), Color(0xFF052417)))),
            contentAlignment = Alignment.Center
        ) {
            Icon(categoryIcon(lesson.category), null, tint = NoorPalette.Champagne, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = if (isArabicUi) lesson.titleAr else lesson.titleEn,
                fontFamily = CairoFontFamily, fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2, overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (isArabicUi) lesson.summaryAr else lesson.summaryEn,
                fontFamily = CairoFontFamily, fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2, overflow = TextOverflow.Ellipsis
            )
            Text(
                text = buildString {
                    append(if (isArabicUi) lesson.level.titleAr else lesson.level.titleEn)
                    append(" • ")
                    append(if (isArabicUi) lesson.age.titleAr else lesson.age.titleEn)
                    append(" • ${lesson.minutes} ")
                    append(if (isArabicUi) "دقائق" else "min")
                    append(" • ${lesson.points} ")
                    append(if (isArabicUi) "نقطة" else "pts")
                    if (score != null) append(" • $score%")
                },
                fontFamily = CairoFontFamily, fontSize = 11.sp,
                color = NoorPalette.Champagne
            )
        }
        if (done) {
            Icon(Icons.Filled.CheckCircle, null, tint = Color(0xFF35D07F), modifier = Modifier.size(24.dp))
        }
        if (lesson.id in settings.academyFavoriteLessons) {
            Spacer(Modifier.width(6.dp))
            Icon(Icons.Filled.Star, null, tint = NoorPalette.Champagne, modifier = Modifier.size(20.dp))
        }
        if (lesson.id in settings.academyDownloadedLessons) {
            Spacer(Modifier.width(6.dp))
            Icon(Icons.Filled.Download, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        }
    }
}

// ---------------------------------------------------------------- lesson

@Composable
private fun LessonScreen(
    lesson: AcademyLesson,
    settings: UserSettings,
    isArabicUi: Boolean,
    onBack: () -> Unit,
    onStartQuiz: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleDownload: () -> Unit,
    onOpenSurah: (Int, Int) -> Unit,
    onOpenPrayerTab: () -> Unit,
    onOpenAdhkarTab: () -> Unit,
    onOpenLibraryTab: () -> Unit,
    onOpenStudyHub: () -> Unit
) {
    val isFavorite = lesson.id in settings.academyFavoriteLessons
    val isDownloaded = lesson.id in settings.academyDownloadedLessons
    val done = lesson.id in settings.academyCompletedLessons
    Column(Modifier.fillMaxSize()) {
        AcademyTopBar(
            title = if (isArabicUi) lesson.titleAr else lesson.titleEn,
            isArabicUi = isArabicUi, onBack = onBack
        )
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = if (isArabicUi) lesson.summaryAr else lesson.summaryEn,
                fontFamily = CairoFontFamily, fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GoldChip(
                    text = if (isFavorite) {
                        if (isArabicUi) "★ في المفضلة" else "★ Favorited"
                    } else {
                        if (isArabicUi) "☆ أضف للمفضلة" else "☆ Favorite"
                    },
                    onClick = onToggleFavorite, testTag = "academy_favorite_btn"
                )
                GoldChip(
                    text = if (isDownloaded) {
                        if (isArabicUi) "محمّل دون اتصال ✓" else "Downloaded ✓"
                    } else {
                        if (isArabicUi) "تحميل دون اتصال" else "Download offline"
                    },
                    onClick = onToggleDownload, testTag = "academy_download_btn"
                )
            }

            lesson.sections.forEach { section ->
                Column(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(
                            1.dp,
                            if (section.kind == AcademySectionKind.REVELATION) {
                                NoorPalette.Champagne.copy(alpha = 0.85f)
                            } else {
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                            },
                            RoundedCornerShape(20.dp)
                        )
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (isArabicUi) section.headingAr else section.headingEn,
                            fontFamily = CairoFontFamily, fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = when (section.kind) {
                                AcademySectionKind.REVELATION ->
                                    if (isArabicUi) "نص شرعي" else "Revealed text"
                                AcademySectionKind.EXPLANATION ->
                                    if (isArabicUi) "شرح تعليمي" else "Explanation"
                            },
                            fontFamily = CairoFontFamily, fontSize = 11.sp,
                            fontWeight = FontWeight.Bold, color = NoorPalette.Champagne,
                            modifier = Modifier.clip(RoundedCornerShape(999.dp))
                                .border(1.dp, NoorPalette.Champagne.copy(alpha = 0.6f), RoundedCornerShape(999.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = if (isArabicUi) section.textAr else section.textEn,
                        fontFamily = CairoFontFamily, fontSize = 15.sp, lineHeight = 26.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Sources
            Column(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (isArabicUi) "المصادر والمراجع" else "Sources & references",
                    fontFamily = CairoFontFamily, fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface
                )
                lesson.sources.forEach { source ->
                    Text(
                        text = "• $source",
                        fontFamily = CairoFontFamily, fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Related ayahs / sections
            if (lesson.ayahRefs.isNotEmpty()) {
                SectionTitle(if (isArabicUi) "آيات مرتبطة في المصحف" else "Related ayahs in the mushaf")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    lesson.ayahRefs.forEach { (surah, ayah) ->
                        GoldChip(
                            text = if (isArabicUi) "سورة $surah : $ayah" else "Surah $surah:$ayah",
                            onClick = { onOpenSurah(surah, ayah) },
                            testTag = "academy_ayah_${surah}_$ayah"
                        )
                    }
                }
            }
            when (lesson.link) {
                AcademyLink.PRAYER -> GoldButton(
                    if (isArabicUi) "افتح قسم الصلاة والقبلة" else "Open prayer & qibla",
                    onOpenPrayerTab, "academy_link_prayer"
                )
                AcademyLink.ADHKAR -> GoldButton(
                    if (isArabicUi) "افتح قسم الأذكار" else "Open adhkar",
                    onOpenAdhkarTab, "academy_link_adhkar"
                )
                AcademyLink.LIBRARY -> GoldButton(
                    if (isArabicUi) "افتح المكتبة" else "Open library",
                    onOpenLibraryTab, "academy_link_library"
                )
                AcademyLink.HIFZ -> GoldButton(
                    if (isArabicUi) "افتح خطط الحفظ والمراجعة" else "Open hifz plans & review",
                    onOpenStudyHub, "academy_link_hifz"
                )
                AcademyLink.MUSHAF -> lesson.ayahRefs.firstOrNull()?.let { (surah, ayah) ->
                    GoldButton(
                        if (isArabicUi) "افتح في المصحف" else "Open in mushaf",
                        { onOpenSurah(surah, ayah) }, "academy_link_mushaf"
                    )
                }
                AcademyLink.NONE -> Unit
            }

            GoldButton(
                text = if (done) {
                    if (isArabicUi) "أعد الاختبار للمراجعة" else "Retake quiz for review"
                } else {
                    if (isArabicUi) "ابدأ اختبار الدرس" else "Start lesson quiz"
                },
                onClick = onStartQuiz, testTag = "academy_start_quiz"
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

// ---------------------------------------------------------------- quiz

@Composable
private fun QuizScreen(
    title: String,
    questions: List<AcademyQuizQuestion>,
    isArabicUi: Boolean,
    onBack: () -> Unit,
    onFinished: (scorePercent: Int) -> Unit,
    onDone: () -> Unit
) {
    var index by rememberSaveable { mutableIntStateOf(0) }
    var selected by rememberSaveable { mutableIntStateOf(-1) }
    var correctCount by rememberSaveable { mutableIntStateOf(0) }
    var finished by rememberSaveable { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        AcademyTopBar(title, isArabicUi, onBack)
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (finished) {
                val percent = if (questions.isEmpty()) 100 else correctCount * 100 / questions.size
                Column(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF0E4D30), Color(0xFF052417))))
                        .border(1.dp, NoorPalette.Champagne.copy(alpha = 0.7f), RoundedCornerShape(24.dp))
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Filled.EmojiEvents, null, tint = NoorPalette.Champagne, modifier = Modifier.size(48.dp))
                    Text(
                        text = if (isArabicUi) "نتيجتك: $percent%" else "Your score: $percent%",
                        fontFamily = CairoFontFamily, fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold, color = Color(0xFFFFF8E7)
                    )
                    Text(
                        text = if (isArabicUi) {
                            "أجبت عن $correctCount من ${questions.size} أسئلة إجابة صحيحة"
                        } else {
                            "You answered $correctCount of ${questions.size} correctly"
                        },
                        fontFamily = CairoFontFamily, fontSize = 14.sp,
                        color = Color(0xFFFFF8E7).copy(alpha = 0.85f),
                        textAlign = TextAlign.Center
                    )
                }
                GoldButton(
                    if (isArabicUi) "إلى لوحة تقدمي" else "To my dashboard",
                    onDone, "academy_quiz_done"
                )
            } else if (questions.isNotEmpty()) {
                val question = questions[index]
                Text(
                    text = if (isArabicUi) "السؤال ${index + 1} من ${questions.size}"
                    else "Question ${index + 1} of ${questions.size}",
                    fontFamily = CairoFontFamily, fontSize = 13.sp,
                    fontWeight = FontWeight.Bold, color = NoorPalette.Champagne
                )
                LinearProgressIndicator(
                    progress = { (index + 1).toFloat() / questions.size },
                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(999.dp)),
                    color = NoorPalette.Champagne,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Text(
                    text = if (isArabicUi) question.questionAr else question.questionEn,
                    fontFamily = CairoFontFamily, fontSize = 19.sp, lineHeight = 28.sp,
                    fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface
                )
                val options = if (isArabicUi) question.optionsAr else question.optionsEn
                options.forEachIndexed { optionIndex, option ->
                    val isCorrect = optionIndex == question.correctIndex
                    val isSelected = optionIndex == selected
                    val answered = selected >= 0
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                            .background(
                                when {
                                    answered && isCorrect -> Color(0xFF14532D)
                                    answered && isSelected -> Color(0xFF5B1F1F)
                                    else -> MaterialTheme.colorScheme.surface
                                }
                            )
                            .border(
                                1.dp,
                                when {
                                    answered && isCorrect -> Color(0xFF35D07F)
                                    answered && isSelected -> Color(0xFFE53935)
                                    else -> NoorPalette.Champagne.copy(alpha = 0.4f)
                                },
                                RoundedCornerShape(18.dp)
                            )
                            .clickable(enabled = !answered) {
                                selected = optionIndex
                                if (isCorrect) correctCount++
                            }
                            .padding(16.dp)
                            .testTag("academy_option_$optionIndex"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = option,
                            fontFamily = CairoFontFamily, fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (answered && (isCorrect || isSelected)) {
                                Color(0xFFFFF8E7)
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            modifier = Modifier.weight(1f)
                        )
                        if (answered && isCorrect) {
                            Icon(Icons.Filled.CheckCircle, null, tint = Color(0xFF35D07F))
                        }
                    }
                }
                if (selected >= 0) {
                    Column(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (selected == question.correctIndex) {
                                if (isArabicUi) "إجابة صحيحة ✓" else "Correct ✓"
                            } else {
                                if (isArabicUi) "الإجابة الصحيحة موضحة أعلاه" else "The correct answer is highlighted above"
                            },
                            fontFamily = CairoFontFamily, fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (selected == question.correctIndex) Color(0xFF35D07F) else NoorPalette.Champagne
                        )
                        Text(
                            text = if (isArabicUi) question.explanationAr else question.explanationEn,
                            fontFamily = CairoFontFamily, fontSize = 14.sp, lineHeight = 22.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    GoldButton(
                        text = if (index == questions.lastIndex) {
                            if (isArabicUi) "إنهاء الاختبار" else "Finish quiz"
                        } else {
                            if (isArabicUi) "السؤال التالي" else "Next question"
                        },
                        onClick = {
                            if (index == questions.lastIndex) {
                                finished = true
                                onFinished(
                                    if (questions.isEmpty()) 100
                                    else correctCount * 100 / questions.size
                                )
                            } else {
                                index++
                                selected = -1
                            }
                        },
                        testTag = "academy_quiz_next"
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

// ---------------------------------------------------------------- dashboard

@Composable
private fun DashboardScreen(
    settings: UserSettings,
    isArabicUi: Boolean,
    onBack: () -> Unit,
    onLesson: (String) -> Unit,
    onSetDailyGoal: (Int) -> Unit,
    onSetReminder: (Boolean) -> Unit,
    onPlacement: () -> Unit
) {
    val lessons = AcademyCatalog.lessons
    val completed = settings.academyCompletedLessons.filter { id -> lessons.any { it.id == id } }
    val progress = if (lessons.isEmpty()) 0f else completed.size.toFloat() / lessons.size
    val favorites = lessons.filter { it.id in settings.academyFavoriteLessons }
    val history = settings.academyHistory.mapNotNull { (id, time) ->
        AcademyCatalog.lesson(id)?.let { it to time }
    }
    val review = lessons.filter { lesson ->
        lesson.id in completed && (settings.academyQuizBestScores[lesson.id] ?: 0) < 100
    }.ifEmpty {
        history.map { it.first }.filter { it.id in completed }.take(3)
    }
    val badges = listOf(
        Triple("أول درس", "First lesson", completed.isNotEmpty()),
        Triple("خمسة دروس", "Five lessons", completed.size >= 5),
        Triple("عشرة دروس", "Ten lessons", completed.size >= 10),
        Triple("نتيجة كاملة", "Perfect quiz", settings.academyQuizBestScores.values.any { it >= 100 }),
        Triple("100 نقطة", "100 points", settings.academyPoints >= 100),
        Triple("مسار كامل", "Full path", AcademyLevel.entries.any { level ->
            val levelLessons = AcademyCatalog.byLevel(level)
            levelLessons.isNotEmpty() && levelLessons.all { it.id in completed }
        })
    )

    Column(Modifier.fillMaxSize()) {
        AcademyTopBar(
            if (isArabicUi) "لوحة تقدمي وإنجازاتي" else "My progress & achievements",
            isArabicUi, onBack
        )
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF0E4D30), Color(0xFF052417))))
                    .border(1.dp, NoorPalette.Champagne.copy(alpha = 0.6f), RoundedCornerShape(24.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (isArabicUi) {
                        "أكملت ${completed.size} من ${lessons.size} دروس • ${(progress * 100).toInt()}%"
                    } else {
                        "Completed ${completed.size} of ${lessons.size} lessons • ${(progress * 100).toInt()}%"
                    },
                    fontFamily = CairoFontFamily, fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold, color = Color(0xFFFFF8E7)
                )
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(9.dp).clip(RoundedCornerShape(999.dp)),
                    color = NoorPalette.Champagne,
                    trackColor = Color.White.copy(alpha = 0.15f)
                )
                Text(
                    text = if (isArabicUi) {
                        "النقاط: ${settings.academyPoints} • المتبقي: ${lessons.size - completed.size} دروس"
                    } else {
                        "Points: ${settings.academyPoints} • Remaining: ${lessons.size - completed.size} lessons"
                    },
                    fontFamily = CairoFontFamily, fontSize = 13.sp,
                    color = Color(0xFFFFF8E7).copy(alpha = 0.85f)
                )
                AcademyCategory.entries.forEach { category ->
                    val categoryLessons = AcademyCatalog.byCategory(category)
                    val done = categoryLessons.count { it.id in completed }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (isArabicUi) category.titleAr else category.titleEn,
                            fontFamily = CairoFontFamily, fontSize = 12.sp,
                            color = Color(0xFFFFF8E7).copy(alpha = 0.9f),
                            modifier = Modifier.weight(1f), maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$done/${categoryLessons.size}",
                            fontFamily = CairoFontFamily, fontSize = 12.sp,
                            fontWeight = FontWeight.Bold, color = NoorPalette.Champagne
                        )
                    }
                }
            }

            SectionTitle(if (isArabicUi) "شاراتي" else "My badges")
            badges.chunked(3).forEach { rowBadges ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    rowBadges.forEach { (ar, en, earned) ->
                        Column(
                            modifier = Modifier.weight(1f).height(92.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .border(
                                    1.dp,
                                    if (earned) NoorPalette.Champagne else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                    RoundedCornerShape(18.dp)
                                )
                                .padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                if (earned) Icons.Filled.EmojiEvents else Icons.Filled.Lock,
                                null,
                                tint = if (earned) NoorPalette.Champagne else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = if (isArabicUi) ar else en,
                                fontFamily = CairoFontFamily, fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center, maxLines = 2
                            )
                        }
                    }
                }
            }

            SectionTitle(if (isArabicUi) "شهادات الإتمام داخل التطبيق" else "In-app completion certificates")
            AcademyLevel.entries.forEach { level ->
                val levelLessons = AcademyCatalog.byLevel(level)
                val earned = levelLessons.isNotEmpty() && levelLessons.all { it.id in completed }
                Column(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                        .background(
                            if (earned) Brush.linearGradient(listOf(Color(0xFF0E4D30), Color(0xFF052417)))
                            else Brush.linearGradient(listOf(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.surface))
                        )
                        .border(1.dp, NoorPalette.Champagne.copy(alpha = if (earned) 0.85f else 0.3f), RoundedCornerShape(20.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (earned) Icons.Filled.EmojiEvents else Icons.Filled.Lock, null,
                            tint = NoorPalette.Champagne, modifier = Modifier.size(26.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = if (isArabicUi) "شهادة إتمام مسار ${level.titleAr}"
                            else "${level.titleEn} path completion certificate",
                            fontFamily = CairoFontFamily, fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (earned) Color(0xFFFFF8E7) else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = if (isArabicUi) {
                            "شهادة تحفيزية داخل التطبيق فقط، وليست شهادة علمية رسمية"
                        } else {
                            "Motivational in-app certificate only, not an official scholarly certificate"
                        },
                        fontFamily = CairoFontFamily, fontSize = 12.sp,
                        color = if (earned) Color(0xFFFFF8E7).copy(alpha = 0.8f)
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            SectionTitle(if (isArabicUi) "خطتي وأهدافي" else "My plan & goals")
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (isArabicUi) "هدف يومي (دروس)" else "Daily goal (lessons)",
                    fontFamily = CairoFontFamily, fontSize = 14.sp,
                    fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                (1..3).forEach { goal ->
                    Box(
                        Modifier.size(42.dp).clip(CircleShape)
                            .background(
                                if (settings.academyDailyGoalLessons == goal) NoorPalette.Champagne
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .clickable { onSetDailyGoal(goal) }
                            .testTag("academy_goal_$goal"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "$goal", fontFamily = CairoFontFamily, fontWeight = FontWeight.ExtraBold,
                            color = if (settings.academyDailyGoalLessons == goal) Color(0xFF3A2A05)
                            else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = if (isArabicUi) "تذكير يومي بالدروس غير المكتملة" else "Daily reminder for unfinished lessons",
                        fontFamily = CairoFontFamily, fontSize = 14.sp,
                        fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isArabicUi) "إشعار كل يوم على الساعة 19:00" else "Notification daily at 19:00",
                        fontFamily = CairoFontFamily, fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = settings.academyReminderEnabled,
                    onCheckedChange = onSetReminder,
                    modifier = Modifier.testTag("academy_reminder_switch")
                )
            }
            GoldButton(
                if (isArabicUi) "إعادة اختبار تحديد المستوى" else "Retake placement test",
                onPlacement, "academy_retake_placement"
            )

            if (review.isNotEmpty()) {
                SectionTitle(if (isArabicUi) "مراجعة ذكية لدروس سابقة" else "Smart review of previous lessons")
                review.take(4).forEach { lesson ->
                    LessonCard(lesson, settings, isArabicUi) { onLesson(lesson.id) }
                }
            }
            if (favorites.isNotEmpty()) {
                SectionTitle(if (isArabicUi) "دروسي المفضلة" else "My favorite lessons")
                favorites.forEach { lesson ->
                    LessonCard(lesson, settings, isArabicUi) { onLesson(lesson.id) }
                }
            }
            if (history.isNotEmpty()) {
                SectionTitle(if (isArabicUi) "سجل الدروس" else "Lesson history")
                history.take(10).forEach { (lesson, time) ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .clickable { onLesson(lesson.id) }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = if (isArabicUi) lesson.titleAr else lesson.titleEn,
                                fontFamily = CairoFontFamily, fontSize = 14.sp,
                                fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date(time)),
                                fontFamily = CairoFontFamily, fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (lesson.id in completed) {
                            Icon(Icons.Filled.CheckCircle, null, tint = Color(0xFF35D07F))
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

// ---------------------------------------------------------------- search/placement

@Composable
private fun SearchScreen(
    settings: UserSettings,
    isArabicUi: Boolean,
    onBack: () -> Unit,
    onLesson: (String) -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    val results = remember(query) {
        if (query.isBlank()) AcademyCatalog.lessons else AcademyCatalog.search(query)
    }
    Column(Modifier.fillMaxSize()) {
        AcademyTopBar(
            if (isArabicUi) "بحث في الأكاديمية" else "Search academy",
            isArabicUi, onBack
        )
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = {
                    Text(if (isArabicUi) "ابحث عن درس أو علم..." else "Search a lesson or science...")
                },
                leadingIcon = { Icon(Icons.Filled.Search, null) },
                singleLine = true,
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier.fillMaxWidth().testTag("academy_search_input")
            )
            if (results.isEmpty()) {
                Text(
                    if (isArabicUi) "لا توجد نتائج مطابقة" else "No matching results",
                    fontFamily = CairoFontFamily, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            results.forEach { lesson ->
                LessonCard(lesson, settings, isArabicUi) { onLesson(lesson.id) }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun PlacementScreen(
    isArabicUi: Boolean,
    onBack: () -> Unit,
    onPlaced: (AcademyLevel) -> Unit
) {
    var index by rememberSaveable { mutableIntStateOf(0) }
    var selected by rememberSaveable { mutableIntStateOf(-1) }
    var correctCount by rememberSaveable { mutableIntStateOf(0) }
    var finished by rememberSaveable { mutableStateOf(false) }
    val questions = AcademyCatalog.placementQuestions

    Column(Modifier.fillMaxSize()) {
        AcademyTopBar(
            if (isArabicUi) "اختبار تحديد المستوى" else "Placement test",
            isArabicUi, onBack
        )
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (finished) {
                val level = when {
                    correctCount >= 5 -> AcademyLevel.ADVANCED
                    correctCount >= 3 -> AcademyLevel.INTERMEDIATE
                    else -> AcademyLevel.BEGINNER
                }
                Text(
                    text = if (isArabicUi) {
                        "مستواك المقترح: ${level.titleAr} ($correctCount/${questions.size})"
                    } else {
                        "Your suggested level: ${level.titleEn} ($correctCount/${questions.size})"
                    },
                    fontFamily = CairoFontFamily, fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface
                )
                GoldButton(
                    if (isArabicUi) "ابدأ مسار ${level.titleAr}" else "Start ${level.titleEn} path",
                    { onPlaced(level) }, "academy_placement_start"
                )
            } else if (questions.isNotEmpty()) {
                val question = questions[index]
                Text(
                    text = if (isArabicUi) "السؤال ${index + 1} من ${questions.size}"
                    else "Question ${index + 1} of ${questions.size}",
                    fontFamily = CairoFontFamily, fontSize = 13.sp,
                    fontWeight = FontWeight.Bold, color = NoorPalette.Champagne
                )
                Text(
                    text = if (isArabicUi) question.questionAr else question.questionEn,
                    fontFamily = CairoFontFamily, fontSize = 19.sp, lineHeight = 28.sp,
                    fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface
                )
                val options = if (isArabicUi) question.optionsAr else question.optionsEn
                options.forEachIndexed { optionIndex, option ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                            .background(
                                if (optionIndex == selected) Color(0xFF0E4D30)
                                else MaterialTheme.colorScheme.surface
                            )
                            .border(1.dp, NoorPalette.Champagne.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                            .clickable { selected = optionIndex }
                            .padding(16.dp)
                            .testTag("academy_placement_option_$optionIndex")
                    ) {
                        Text(
                            option, fontFamily = CairoFontFamily, fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (optionIndex == selected) Color(0xFFFFF8E7)
                            else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                if (selected >= 0) {
                    GoldButton(
                        text = if (index == questions.lastIndex) {
                            if (isArabicUi) "عرض نتيجتي" else "Show my result"
                        } else {
                            if (isArabicUi) "السؤال التالي" else "Next question"
                        },
                        onClick = {
                            if (selected == question.correctIndex) correctCount++
                            if (index == questions.lastIndex) finished = true
                            else { index++; selected = -1 }
                        },
                        testTag = "academy_placement_next"
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

// ---------------------------------------------------------------- shared

@Composable
private fun AcademyTopBar(title: String, isArabicUi: Boolean, onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth()
            .background(Brush.linearGradient(listOf(Color(0xFF0E4D30), Color(0xFF052417))))
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(44.dp).clip(CircleShape)
                .border(1.dp, NoorPalette.Champagne.copy(alpha = 0.6f), CircleShape)
                .clickable(onClick = onBack)
                .testTag("academy_back"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = if (isArabicUi) "رجوع" else "Back",
                tint = NoorPalette.Champagne
            )
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = title,
            fontFamily = CairoFontFamily, fontSize = 19.sp,
            fontWeight = FontWeight.ExtraBold, color = Color(0xFFFFF8E7),
            maxLines = 2, overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        fontFamily = CairoFontFamily, fontSize = 18.sp,
        fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface
    )
}

@Composable
private fun GoldChip(text: String, onClick: () -> Unit, testTag: String) {
    Text(
        text = text,
        fontFamily = CairoFontFamily, fontSize = 12.sp,
        fontWeight = FontWeight.ExtraBold, color = Color(0xFF3A2A05),
        maxLines = 1,
        modifier = Modifier.clip(RoundedCornerShape(999.dp))
            .background(Brush.linearGradient(listOf(Color(0xFFF3D38A), NoorPalette.Champagne)))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .testTag(testTag)
    )
}

@Composable
private fun GoldButton(text: String, onClick: () -> Unit, testTag: String) {
    Box(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(999.dp))
            .background(Brush.linearGradient(listOf(Color(0xFFF3D38A), NoorPalette.Champagne)))
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontFamily = CairoFontFamily, fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold, color = Color(0xFF3A2A05),
            maxLines = 1
        )
    }
}

@Composable
private fun ActionTile(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier.heightIn(min = 58.dp).clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, NoorPalette.Champagne.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = NoorPalette.Champagne, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(10.dp))
        Text(
            text = title,
            fontFamily = CairoFontFamily, fontSize = 14.sp,
            fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2, overflow = TextOverflow.Ellipsis
        )
    }
}
