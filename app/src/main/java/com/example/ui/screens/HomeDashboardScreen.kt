package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.UserSettings
import com.example.model.AdhkarCategory
import com.example.model.AdhkarData
import com.example.model.QuranCatalog
import com.example.model.ThematicVerseRef
import com.example.prayer.HijriCalendarHelper
import com.example.prayer.PrayerTimesResult
import com.example.ui.components.RegisterScrollToTop
import com.example.ui.components.ScrollToTopBus
import com.example.ui.state.AppStrings
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CairoFontFamily
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.StateFlow

/**
 * Home dashboard matching سفيان's reference design (2026-12-21):
 * mosque hero + salawat, greeting/dates, next-prayer card with live
 * countdown and the five prayers, ayah of the day, six section tiles,
 * daily task + today's statistics. All values are real: prayer engine,
 * daily verse, persisted progress. Arabic RTL primary; English mirrors.
 */
private val DeepBg = Color(0xFF04150F)
private val CardGreen = Color(0xFF07301F)
private val CardGreen2 = Color(0xFF0A3D27)
private val Gold = Color(0xFFE8C476)
private val GoldLight = Color(0xFFF3D38A)
private val GoldBorder = Color(0xFFC9A44C)
private val Cream = Color(0xFFFFF8E7)

/** Font-scale factor (1.0 normal, ~1.3 on سفيان's Tecno): fixed card
 *  heights grow with it so nothing clips at large system font. */
@Composable
private fun fontScaleFactor(): Float =
    LocalDensity.current.fontScale.coerceIn(1f, 1.5f)

private fun scaled(base: Float, m: Float, weight: Float): Float =
    base * (1f - weight + weight * m)

@Composable
fun HomeDashboardScreen(
    settings: UserSettings,
    strings: AppStrings,
    isArabicUi: Boolean,
    dailyVerse: ThematicVerseRef,
    prayerTimes: PrayerTimesResult?,
    nextPrayerNameAr: String,
    nextPrayerNameEn: String,
    prayerCountdownFlow: StateFlow<String>?,
    adhkarCounts: Map<String, Int>,
    hasUpdate: Boolean,
    isVisible: Boolean = true,
    onOpenSettings: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenPrayerTab: () -> Unit,
    onOpenSpiritualTab: () -> Unit,
    onOpenStudyTab: () -> Unit,
    onOpenLibraryTab: () -> Unit,
    onOpenSurah: (surahNumber: Int, ayahNumber: Int) -> Unit,
    scrollToTopBus: ScrollToTopBus? = null,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    RegisterScrollToTop(scrollToTopBus, scrollState)

    Box(
        modifier = modifier.fillMaxSize().background(DeepBg),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .verticalScroll(scrollState)
                .padding(horizontal = 8.dp)
                .padding(bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            HeroHeader(
                settings = settings,
                prayerTimes = prayerTimes,
                isArabicUi = isArabicUi,
                hasUpdate = hasUpdate,
                onOpenSettings = onOpenSettings,
                onOpenNotifications = onOpenNotifications
            )
            NextPrayerCard(
                prayerTimes = prayerTimes,
                nextPrayerNameAr = nextPrayerNameAr,
                nextPrayerNameEn = nextPrayerNameEn,
                prayerCountdownFlow = prayerCountdownFlow,
                isArabicUi = isArabicUi,
                isVisible = isVisible,
                onClick = onOpenPrayerTab
            )
            AyahOfDayCard(
                settings = settings,
                dailyVerse = dailyVerse,
                isArabicUi = isArabicUi,
                onContinueReading = { onOpenSurah(settings.lastReadSurah, settings.lastReadAyah) },
                onOpenVerse = { onOpenSurah(dailyVerse.surahNumber, dailyVerse.ayahNumber) }
            )
            SectionTiles(
                isArabicUi = isArabicUi,
                onOpenStudyTab = onOpenStudyTab,
                onOpenLibraryTab = onOpenLibraryTab,
                onOpenSpiritualTab = onOpenSpiritualTab,
                onOpenPrayerTab = onOpenPrayerTab
            )
            TaskAndStatsRow(
                settings = settings,
                adhkarCounts = adhkarCounts,
                isArabicUi = isArabicUi,
                onStartTask = { onOpenSurah(settings.lastReadSurah, settings.lastReadAyah) }
            )
        }
    }
}

@Composable
private fun HeroHeader(
    settings: UserSettings,
    prayerTimes: PrayerTimesResult?,
    isArabicUi: Boolean,
    hasUpdate: Boolean,
    onOpenSettings: () -> Unit,
    onOpenNotifications: () -> Unit
) {
    val today = remember(isArabicUi) {
        val cal = Calendar.getInstance()
        val hijri = HijriCalendarHelper.gregorianToHijri(
            cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH)
        )
        val weekdayAr = listOf("الأحد", "الاثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت")[
            (cal.get(Calendar.DAY_OF_WEEK) - 1).coerceIn(0, 6)
        ]
        val hijriRaw = prayerTimes?.hijriDateAr?.takeIf { it.isNotBlank() }
            ?: "${hijri.day} ${HijriCalendarHelper.monthNameAr(hijri.month)} ${hijri.year} هـ"
        // Source string may already start with the weekday: never duplicate it.
        val hijriAr = listOf("الأحد", "الاثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت")
            .fold(hijriRaw) { acc, day -> acc.removePrefix(day).trim() }
            .map { ch -> if (ch in '٠'..'٩') '0' + (ch - '٠') else ch }.joinToString("")
        val gregMonths = listOf("يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
            "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر")
        val gregAr = "${cal.get(Calendar.DAY_OF_MONTH)} ${gregMonths[cal.get(Calendar.MONTH)]} ${cal.get(Calendar.YEAR)} م"
        val hijriEn = prayerTimes?.hijriDateEn?.takeIf { it.isNotBlank() }
            ?: "${hijri.day} ${HijriCalendarHelper.monthNameEn(hijri.month)} ${hijri.year} AH"
        val gregEn = SimpleDateFormat("d MMMM yyyy", Locale.ENGLISH).format(Date())
        Triple("$weekdayAr $hijriAr", gregAr, hijriEn to gregEn)
    }

    val m = fontScaleFactor()
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(scaled(166f, m, 1.2f).dp)
            .clip(RoundedCornerShape(bottomStart = 26.dp, bottomEnd = 26.dp))
            .testTag("home_hero")
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_home_hero_mosque),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.CenterStart,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            Modifier.fillMaxSize().background(
                Brush.horizontalGradient(
                    0f to Color.Transparent,
                    0.52f to Color.Transparent,
                    0.82f to DeepBg.copy(alpha = 0.82f),
                    1f to DeepBg
                )
            )
        )

        // Top row is physical: gear left, salawat centre, bell right.
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                verticalAlignment = Alignment.Top
            ) {
                CircleIconButton(
                    iconVector = Icons.Filled.Settings,
                    description = if (isArabicUi) "الإعدادات" else "Settings",
                    onClick = onOpenSettings,
                    testTag = "home_open_settings"
                )
                Text(
                    text = "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى مُحَمَّدٍ",
                    fontFamily = AmiriFontFamily,
                    fontSize = 17.sp,
                    lineHeight = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldLight,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    modifier = Modifier.weight(1f).padding(top = 8.dp)
                )
                Box {
                    CircleIconButton(
                        iconRes = R.drawable.ic_ref_bell,
                        description = if (isArabicUi) "الإشعارات والتحديثات" else "Notifications and updates",
                        onClick = onOpenNotifications,
                        testTag = "home_open_notifications"
                    )
                    if (hasUpdate) {
                        Box(
                            Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 1.dp, end = 1.dp)
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE53935))
                                .border(1.5.dp, DeepBg, CircleShape)
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                // Right-hand text block only, clear of the salawat line
                // above and the minaret artwork on the left.
                .fillMaxWidth(0.60f)
                .padding(start = 12.dp, end = 12.dp, top = scaled(58f, m, 0.65f).dp),
            horizontalAlignment = if (isArabicUi) Alignment.End else Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = if (isArabicUi) "مرحباً بك،" else "Welcome,",
                fontFamily = if (isArabicUi) AmiriFontFamily else CairoFontFamily,
                fontSize = 14.sp,
                lineHeight = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Cream,
                maxLines = 1
            )
            Text(
                text = if (isArabicUi) "مستخدمنا الكريم" else "our dear user",
                fontFamily = if (isArabicUi) AmiriFontFamily else CairoFontFamily,
                fontSize = 17.5.sp,
                lineHeight = 21.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Cream,
                maxLines = 1
            )
            Box(
                Modifier.width(124.dp).height(2.dp).clip(RoundedCornerShape(999.dp))
                    .background(Brush.horizontalGradient(listOf(Color.Transparent, GoldLight, Color.Transparent)))
            )
            DateLine(
                text = if (isArabicUi) today.first else today.third.first,
                isArabicUi = isArabicUi
            )
            DateLine(
                text = if (isArabicUi) today.second else today.third.second,
                isArabicUi = isArabicUi
            )
        }
    }
}

@Composable
private fun DateLine(text: String, isArabicUi: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (isArabicUi) {
            Icon(
                Icons.Filled.CalendarMonth, contentDescription = null,
                tint = Gold, modifier = Modifier.size(15.dp)
            )
            Spacer(Modifier.width(5.dp))
        }
        if (!isArabicUi) {
            Icon(
                Icons.Filled.CalendarMonth, contentDescription = null,
                tint = Gold, modifier = Modifier.size(17.dp)
            )
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = text,
            fontFamily = CairoFontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = Cream.copy(alpha = 0.92f),
            maxLines = 1
        )
    }
}

@Composable
private fun CircleIconButton(
    iconRes: Int? = null,
    iconVector: ImageVector? = null,
    description: String,
    onClick: () -> Unit,
    testTag: String
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(Color(0xFF06281A).copy(alpha = 0.88f))
            .border(1.2.dp, GoldBorder.copy(alpha = 0.8f), CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        if (iconVector != null) {
            Icon(iconVector, contentDescription = description, tint = GoldLight, modifier = Modifier.size(27.dp))
        } else if (iconRes != null) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = description,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(29.dp)
            )
        }
    }
}

@Composable
private fun NextPrayerCard(
    prayerTimes: PrayerTimesResult?,
    nextPrayerNameAr: String,
    nextPrayerNameEn: String,
    prayerCountdownFlow: StateFlow<String>?,
    isArabicUi: Boolean,
    isVisible: Boolean,
    onClick: () -> Unit
) {
    val prayers = if (prayerTimes == null) emptyList() else listOf(
        PrayerRow("الفجر", "Fajr", prayerTimes.fajr, Icons.Filled.WbTwilight),
        PrayerRow("الظهر", "Dhuhr", prayerTimes.dhuhr, Icons.Filled.WbSunny),
        PrayerRow("العصر", "Asr", prayerTimes.asr, Icons.Filled.WbSunny),
        PrayerRow("المغرب", "Maghrib", prayerTimes.maghrib, Icons.Filled.WbTwilight),
        PrayerRow("العشاء", "Isha", prayerTimes.isha, Icons.Filled.Bedtime)
    )
    val m = fontScaleFactor()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(scaled(142f, m, 1.05f).dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(CardGreen2, CardGreen)))
            .border(1.dp, GoldBorder.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag("home_next_prayer_card")
    ) {
        // Prayers column (right in RTL, as the reference)
        Column(
            modifier = Modifier.width(scaled(112f, m, 0.55f).dp).fillMaxHeight().padding(vertical = 5.dp, horizontal = 8.dp),
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            if (prayers.isEmpty()) {
                Text(
                    text = if (isArabicUi) "جارٍ التحميل…" else "Loading…",
                    color = Cream.copy(alpha = 0.8f),
                    fontFamily = CairoFontFamily,
                    fontSize = 13.sp
                )
            }
            prayers.forEach { p ->
                val isNext = p.en == nextPrayerNameEn
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (isNext) Brush.linearGradient(listOf(GoldLight, Gold)) else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent)))
                        .padding(horizontal = 9.dp, vertical = 1.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Reference order (RTL): gold icon at right edge, name, time at left.
                    Icon(
                        p.icon, contentDescription = null,
                        tint = if (isNext) Color(0xFF3A2A05) else GoldLight,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = if (isArabicUi) p.ar else p.en,
                        fontFamily = CairoFontFamily,
                        fontSize = (11.5f / kotlin.math.sqrt(m)).sp,
                        lineHeight = (14f / kotlin.math.sqrt(m)).sp,
                        fontWeight = if (isNext) FontWeight.ExtraBold else FontWeight.SemiBold,
                        color = if (isNext) Color(0xFF3A2A05) else Cream.copy(alpha = 0.95f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = p.time,
                        fontFamily = CairoFontFamily,
                        fontSize = (11.5f / kotlin.math.sqrt(m)).sp,
                        lineHeight = (14f / kotlin.math.sqrt(m)).sp,
                        softWrap = false,
                        fontWeight = FontWeight.Bold,
                        color = if (isNext) Color(0xFF3A2A05) else Cream,
                        maxLines = 1
                    )
                }
            }
        }

        Box(
            Modifier.width(1.dp).fillMaxHeight().padding(vertical = 16.dp)
                .background(GoldBorder.copy(alpha = 0.4f))
        )

        // Centre: next prayer + countdown
        Column(
            modifier = Modifier.weight(1f).fillMaxHeight().padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = if (isArabicUi) "الصلاة القادمة" else "Next prayer",
                fontFamily = CairoFontFamily,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = Cream.copy(alpha = 0.92f),
                maxLines = 1
            )
            Text(
                text = if (isArabicUi) nextPrayerNameAr.ifBlank { "—" } else nextPrayerNameEn.ifBlank { "—" },
                fontFamily = CairoFontFamily,
                fontSize = (20f / kotlin.math.sqrt(m)).sp,
                lineHeight = (23f / kotlin.math.sqrt(m)).sp,
                fontWeight = FontWeight.ExtraBold,
                color = Cream,
                maxLines = 1
            )
            if (prayerCountdownFlow != null && isVisible) {
                val countdown by prayerCountdownFlow.collectAsStateWithLifecycle()
                Text(
                    text = countdown,
                    fontFamily = CairoFontFamily,
                    fontSize = (20f / kotlin.math.sqrt(m)).sp,
                    lineHeight = (23f / kotlin.math.sqrt(m)).sp,
                    softWrap = false,
                    fontWeight = FontWeight.ExtraBold,
                    color = GoldLight,
                    maxLines = 1,
                    modifier = Modifier.testTag("home_prayer_countdown")
                )
            } else {
                Text(
                    text = "--:--:--",
                    fontFamily = CairoFontFamily,
                    fontSize = (20f / kotlin.math.sqrt(m)).sp,
                    lineHeight = (23f / kotlin.math.sqrt(m)).sp,
                    softWrap = false,
                    fontWeight = FontWeight.ExtraBold,
                    color = GoldLight,
                    maxLines = 1
                )
            }
            Text(
                text = if (isArabicUi) "متبقي حتى الأذان" else "until the adhan",
                fontFamily = CairoFontFamily,
                fontSize = 12.sp,
                lineHeight = 15.sp,
                color = Cream.copy(alpha = 0.85f),
                maxLines = 1
            )
        }

        Image(
            painter = painterResource(id = R.drawable.img_home_praying_arch),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.width(scaled(84f, m, -0.35f).dp).fillMaxHeight()
        )
    }
}

private data class PrayerRow(val ar: String, val en: String, val time: String, val icon: ImageVector)

@Composable
private fun AyahOfDayCard(
    settings: UserSettings,
    dailyVerse: ThematicVerseRef,
    isArabicUi: Boolean,
    onContinueReading: () -> Unit,
    onOpenVerse: () -> Unit
) {
    val surah = QuranCatalog.getSurah(dailyVerse.surahNumber)
    val m = fontScaleFactor()
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(scaled(102f, m, 1.3f).dp)
            .clip(RoundedCornerShape(24.dp))
            .border(1.dp, GoldBorder.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
            .clickable(onClick = onOpenVerse)
            .testTag("home_ayah_of_day")
    ) {
        // Full-bleed scenic background (mushaf, light rays, pattern) as the
        // reference; darkened toward the text side, never plain green.
        Image(
            painter = painterResource(id = R.drawable.img_ayah_card_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            Modifier.fillMaxSize().background(
                Brush.horizontalGradient(
                    0f to Color.Transparent,
                    0.38f to Color(0xFF052417).copy(alpha = 0.25f),
                    0.62f to Color(0xFF052417).copy(alpha = 0.88f),
                    1f to Color(0xFF052417).copy(alpha = 0.96f)
                )
            )
        )
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Box(Modifier.fillMaxSize()) {
                // Compact gold pill under the mushaf, bottom-left, as reference.
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 12.dp, bottom = 10.dp)
                        .width(scaled(134f, m, -0.25f).dp)
                        .height(scaled(34f, m, 0.5f).dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Brush.linearGradient(listOf(GoldLight, Gold)))
                        .clickable(onClick = onContinueReading)
                        .padding(horizontal = 10.dp)
                        .testTag("home_continue_reading"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = if (isArabicUi) "متابعة القراءة" else "Continue reading",
                        fontFamily = CairoFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF3A2A05),
                        maxLines = 1
                    )
                    Spacer(Modifier.width(5.dp))
                    Box(
                        Modifier.size(19.dp).clip(CircleShape)
                            .border(1.4.dp, Color(0xFF3A2A05), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = Color(0xFF3A2A05),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .fillMaxWidth(if (m > 1.1f) 0.56f else 0.68f)
                        .fillMaxHeight()
                        .padding(end = 14.dp, top = 9.dp, bottom = scaled(8f, m, 1.6f).dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color(0xFF052417).copy(alpha = 0.55f))
                            .border(1.dp, GoldBorder.copy(alpha = 0.75f), RoundedCornerShape(999.dp))
                            .padding(horizontal = 16.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isArabicUi) "آية اليوم" else "Ayah of the day",
                            fontFamily = CairoFontFamily,
                            fontSize = 14.5.sp,
                            lineHeight = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldLight,
                            maxLines = 1
                        )
                        Spacer(Modifier.width(7.dp))
                        Icon(
                            Icons.AutoMirrored.Filled.MenuBook, contentDescription = null,
                            tint = GoldLight, modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = "﴿ ${dailyVerse.arabicSnippet} ﴾",
                            fontFamily = AmiriFontFamily,
                            fontSize = (14.5f / kotlin.math.sqrt(m)).sp,
                            lineHeight = (19f / kotlin.math.sqrt(m)).sp,
                            fontWeight = FontWeight.Bold,
                            color = Cream,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Text(
                        text = if (isArabicUi) {
                            "سورة ${surah.nameArabic} - الآية ${dailyVerse.ayahNumber}"
                        } else {
                            "${surah.nameEnglish} - Ayah ${dailyVerse.ayahNumber}"
                        },
                        fontFamily = CairoFontFamily,
                        fontSize = 12.5.sp,
                        color = Cream.copy(alpha = 0.88f),
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionTiles(
    isArabicUi: Boolean,
    onOpenStudyTab: () -> Unit,
    onOpenLibraryTab: () -> Unit,
    onOpenSpiritualTab: () -> Unit,
    onOpenPrayerTab: () -> Unit
) {
    val tiles = listOf(
        Tile("الحفظ والتعلم", "Memorize & learn", "طوّر معرفتك", "Grow your knowledge", R.drawable.ic_ref_cap_nav, onOpenStudyTab),
        Tile("المكتبة", "Library", "كتب نافعة", "Beneficial books", R.drawable.ic_ref_books, onOpenLibraryTab),
        Tile("التسبيح", "Tasbih", "اذكر الله دائماً", "Remember Allah always", R.drawable.ic_ref_tasbih, onOpenSpiritualTab),
        Tile("الأذكار", "Adhkar", "أذكار يومية", "Daily remembrances", R.drawable.ic_ref_tasbih_nav, onOpenSpiritualTab),
        Tile("الصلاة", "Prayer", "مواقيت وأذان", "Times & adhan", R.drawable.ic_ref_mosque_nav, onOpenPrayerTab),
        Tile("القبلة", "Qibla", "اتجاه القبلة بدقة", "Accurate qibla direction", R.drawable.ic_ref_kaaba, onOpenPrayerTab)
    )
    val m = fontScaleFactor()
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        tiles.chunked(3).forEach { rowTiles ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                rowTiles.forEach { tile ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(scaled(76f, m, 0.95f).dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Brush.verticalGradient(listOf(CardGreen2, CardGreen)))
                            .border(1.dp, GoldBorder.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                            .clickable(onClick = tile.onClick)
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                            .testTag("home_tile_${tile.en}")
                    ) {
                        // Reference: ">" on the physical left edge of each tile.
                        Icon(
                            Icons.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = Cream.copy(alpha = 0.8f),
                            modifier = Modifier.align(Alignment.CenterEnd).size(16.dp)
                        )
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                        Image(
                            painter = painterResource(id = tile.iconRes),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (isArabicUi) tile.ar else tile.en,
                            fontFamily = CairoFontFamily,
                            fontSize = 12.5.sp,
                            lineHeight = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Cream,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isArabicUi) tile.subAr else tile.subEn,
                            fontFamily = CairoFontFamily,
                            fontSize = 9.5.sp,
                            lineHeight = 12.sp,
                            color = Cream.copy(alpha = 0.75f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        }
                    }
                }
            }
        }
    }
}

private data class Tile(
    val ar: String, val en: String, val subAr: String, val subEn: String,
    val iconRes: Int, val onClick: () -> Unit
)

@Composable
private fun TaskAndStatsRow(
    settings: UserSettings,
    adhkarCounts: Map<String, Int>,
    isArabicUi: Boolean,
    onStartTask: () -> Unit
) {
    val adhkarDone = remember(adhkarCounts) {
        AdhkarCategory.entries.count { category ->
            val items = AdhkarData.items.filter { it.category == category }
            items.isNotEmpty() && items.all { (adhkarCounts[it.id] ?: 0) >= it.targetCount }
        }
    }
    val ayahsToday = settings.hifzCompletedToday
    val ayahGoal = 20
    val prayersDone = Integer.bitCount(settings.prayersDoneMaskToday and 0b11111)
    val progress = ((adhkarDone / 4f) + (ayahsToday.toFloat() / ayahGoal).coerceIn(0f, 1f) +
        (prayersDone / 5f)) / 3f
    val taskDone = ayahsToday >= 10

    val m = fontScaleFactor()
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Daily task (right in RTL)
        Column(
            modifier = Modifier
                .weight(1f)
                .height(scaled(106f, m, 1.05f).dp)
                .clip(RoundedCornerShape(22.dp))
                .background(Brush.verticalGradient(listOf(CardGreen2, CardGreen)))
                .border(1.dp, GoldBorder.copy(alpha = 0.5f), RoundedCornerShape(22.dp))
                .padding(11.dp)
                .testTag("home_daily_task"),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Star, contentDescription = null, tint = GoldLight, modifier = Modifier.size(19.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (isArabicUi) "مهامك اليومية" else "Your daily tasks",
                    fontFamily = CairoFontFamily,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Cream,
                    maxLines = 1
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    if (taskDone) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (taskDone) Color(0xFF35D07F) else Cream.copy(alpha = 0.7f),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    text = if (isArabicUi) "قراءة 10 آيات من القرآن" else "Read 10 ayahs of the Quran",
                    fontFamily = CairoFontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Cream,
                    maxLines = 2
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(999.dp))
                    .background(Brush.linearGradient(listOf(GoldLight, Gold)))
                    .clickable(onClick = onStartTask)
                    .padding(vertical = 7.dp)
                    .testTag("home_start_task"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = if (isArabicUi) "ابدأ الآن" else "Start now",
                    fontFamily = CairoFontFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF3A2A05),
                    maxLines = 1
                )
                Spacer(Modifier.width(5.dp))
                Icon(
                    Icons.Filled.PlayArrow, contentDescription = null,
                    tint = Color(0xFF3A2A05), modifier = Modifier.size(18.dp)
                )
            }
        }

        // Today's statistics
        Column(
            modifier = Modifier
                .weight(1f)
                .height(scaled(106f, m, 1.05f).dp)
                .clip(RoundedCornerShape(22.dp))
                .background(Brush.verticalGradient(listOf(CardGreen2, CardGreen)))
                .border(1.dp, GoldBorder.copy(alpha = 0.5f), RoundedCornerShape(22.dp))
                .padding(11.dp)
                .testTag("home_today_stats"),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.BarChart, contentDescription = null, tint = GoldLight, modifier = Modifier.size(19.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (isArabicUi) "إحصائياتك اليوم" else "Your stats today",
                    fontFamily = CairoFontFamily,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Cream,
                    maxLines = 1
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    StatLine(
                        label = if (isArabicUi) "الأذكار المكتملة" else "Adhkar completed",
                        value = "$adhkarDone / 4",
                        icon = Icons.Filled.CheckCircle,
                        iconTint = Color(0xFF35D07F)
                    )
                    StatLine(
                        label = if (isArabicUi) "آيات المقروءة" else "Ayahs read",
                        value = "$ayahsToday / $ayahGoal",
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        iconTint = GoldLight
                    )
                }
                ProgressRing(progress = progress, sizeDp = scaled(50f, m, -0.75f))
            }
        }
    }
}

@Composable
private fun StatLine(label: String, value: String, icon: ImageVector, iconTint: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(4.dp))
        Text(label, fontFamily = CairoFontFamily, fontSize = 9.5.sp, lineHeight = 12.sp,
            color = Cream.copy(alpha = 0.9f), maxLines = 1,
            overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
        Spacer(Modifier.width(5.dp))
        Text(value, fontFamily = CairoFontFamily, fontSize = 10.sp, lineHeight = 12.sp,
            fontWeight = FontWeight.Bold, color = GoldLight, maxLines = 1)
    }
}

@Composable
private fun ProgressRing(progress: Float, sizeDp: Float = 54f) {
    val clamped = progress.coerceIn(0f, 1f)
    Box(modifier = Modifier.size(sizeDp.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 9.dp.toPx()
            val inset = stroke / 2f
            val arcSize = Size(size.width - stroke, size.height - stroke)
            drawArc(
                color = Color.White.copy(alpha = 0.14f),
                startAngle = 0f, sweepAngle = 360f, useCenter = false,
                topLeft = Offset(inset, inset), size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            drawArc(
                brush = Brush.sweepGradient(listOf(Color(0xFF35D07F), GoldLight, Color(0xFF35D07F))),
                startAngle = -90f, sweepAngle = 360f * clamped, useCenter = false,
                topLeft = Offset(inset, inset), size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Text(
            text = "${(clamped * 100).toInt()}%",
            fontFamily = CairoFontFamily,
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Cream,
            maxLines = 1
        )
    }
}
