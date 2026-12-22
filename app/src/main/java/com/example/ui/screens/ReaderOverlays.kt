package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AyahItem
import com.example.model.QuranCatalog
import com.example.model.TajweedRule
import com.example.model.WordMeaningItem
import com.example.ui.components.PremiumButton
import com.example.ui.components.PremiumButtonStyle
import com.example.ui.components.PremiumGradientCard
import com.example.ui.state.AppStrings
import com.example.ui.state.ReaderScreenState
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CairoFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TajweedLegendCard(
    isArabicUi: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = if (isArabicUi) "دليل ألوان التجويد" else "Tajweed Color Legend",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TajweedRule.entries.forEach { rule ->
                    val color = Color(rule.colorHex)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = color.copy(alpha = 0.14f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(color)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isArabicUi) rule.nameAr else rule.nameEn,
                                style = MaterialTheme.typography.labelSmall,
                                color = color,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HifzControlPanel(
    readerState: ReaderScreenState,
    totalAyahsInSurah: Int,
    strings: AppStrings,
    isArabicUi: Boolean,
    onToggleHideWords: () -> Unit,
    onRevealAll: () -> Unit,
    onHideAll: () -> Unit,
    onUpdateRepeatParams: (repeatCount: Int, pauseSec: Int, start: Int, end: Int) -> Unit,
    onStartRangeLoop: () -> Unit,
    onMarkMemorized: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.hifzModeToggle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = readerState.hideWordsActive,
                        onClick = onToggleHideWords,
                        leadingIcon = {
                            Icon(
                                imageVector = if (readerState.hideWordsActive) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text(strings.hideWordsLabel, style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.testTag("hifz_hide_words_toggle")
                    )
                }
            }

            if (readerState.hideWordsActive) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PremiumButton(
                        text = strings.revealAllWords,
                        style = PremiumButtonStyle.OUTLINED_GLASS,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        onClick = onRevealAll,
                        modifier = Modifier.testTag("hifz_reveal_all")
                    )
                    PremiumButton(
                        text = strings.hideAllWords,
                        style = PremiumButtonStyle.OUTLINED_GLASS,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        onClick = onHideAll,
                        modifier = Modifier.testTag("hifz_hide_all")
                    )
                }
            }

            // Repeat N times
            Text(strings.repeatCountLabel, style = MaterialTheme.typography.labelMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(1 to "1x", 2 to "2x", 3 to "3x", 5 to "5x", 7 to "7x", 0 to "∞").forEach { (count, label) ->
                    FilterChip(
                        selected = readerState.hifzRepeatCount == count,
                        onClick = {
                            onUpdateRepeatParams(
                                count,
                                readerState.hifzPauseSeconds,
                                readerState.hifzRangeStart,
                                readerState.hifzRangeEnd
                            )
                        },
                        label = { Text(label) }
                    )
                }
            }

            // Pause between repeats
            Text(strings.pauseSecondsLabel, style = MaterialTheme.typography.labelMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(0, 1, 2, 3, 5).forEach { sec ->
                    FilterChip(
                        selected = readerState.hifzPauseSeconds == sec,
                        onClick = {
                            onUpdateRepeatParams(
                                readerState.hifzRepeatCount,
                                sec,
                                readerState.hifzRangeStart,
                                readerState.hifzRangeEnd
                            )
                        },
                        label = { Text(if (isArabicUi) "${sec} ث" else "${sec}s") }
                    )
                }
            }

            // Range Start..End
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (isArabicUi) "من:" else "From:", style = MaterialTheme.typography.labelMedium)
                    IconButton(onClick = {
                        val nextS = (readerState.hifzRangeStart - 1).coerceAtLeast(1)
                        onUpdateRepeatParams(readerState.hifzRepeatCount, readerState.hifzPauseSeconds, nextS, readerState.hifzRangeEnd)
                    }) { Text("-", fontWeight = FontWeight.Bold) }
                    Text("${readerState.hifzRangeStart}", fontWeight = FontWeight.Bold)
                    IconButton(onClick = {
                        val nextS = (readerState.hifzRangeStart + 1).coerceAtMost(readerState.hifzRangeEnd)
                        onUpdateRepeatParams(readerState.hifzRepeatCount, readerState.hifzPauseSeconds, nextS, readerState.hifzRangeEnd)
                    }) { Text("+", fontWeight = FontWeight.Bold) }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (isArabicUi) "إلى:" else "To:", style = MaterialTheme.typography.labelMedium)
                    IconButton(onClick = {
                        val nextE = (readerState.hifzRangeEnd - 1).coerceAtLeast(readerState.hifzRangeStart)
                        onUpdateRepeatParams(readerState.hifzRepeatCount, readerState.hifzPauseSeconds, readerState.hifzRangeStart, nextE)
                    }) { Text("-", fontWeight = FontWeight.Bold) }
                    Text("${readerState.hifzRangeEnd}", fontWeight = FontWeight.Bold)
                    IconButton(onClick = {
                        val nextE = (readerState.hifzRangeEnd + 1).coerceAtMost(totalAyahsInSurah)
                        onUpdateRepeatParams(readerState.hifzRepeatCount, readerState.hifzPauseSeconds, readerState.hifzRangeStart, nextE)
                    }) { Text("+", fontWeight = FontWeight.Bold) }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PremiumButton(
                    text = strings.startLoopBtn,
                    icon = Icons.Filled.Repeat,
                    style = PremiumButtonStyle.EMERALD_PRIMARY,
                    onClick = onStartRangeLoop,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hifz_start_loop_button")
                )

                PremiumButton(
                    text = strings.markMemorizedBtn,
                    icon = Icons.Filled.CheckCircle,
                    style = PremiumButtonStyle.GOLD_HIGHLIGHT,
                    onClick = onMarkMemorized,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hifz_save_surah_button")
                )
            }
        }
    }
}

@Composable
fun WordMeaningDialog(
    arabicExplanation: String,
    word: WordMeaningItem,
    strings: AppStrings,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.wordMeaningTitle) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = word.textArabic,
                        fontFamily = AmiriFontFamily,
                        fontSize = 36.sp,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                }
                if (word.transliteration.isNotBlank()) {
                    Text(
                        text = word.transliteration,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                if (word.translationEn.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = word.translationEn,
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
                if (arabicExplanation.isNotBlank()) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = arabicExplanation,
                            style = MaterialTheme.typography.bodyMedium,
                            fontFamily = CairoFontFamily,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                if (word.translationEn.isBlank() && arabicExplanation.isBlank()) {
                    Text(
                        text = "Connect once to load full word-by-word meanings for this Surah.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.close)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TafsirBottomSheet(
    ayah: AyahItem,
    strings: AppStrings,
    isArabicUi: Boolean,
    onDismiss: () -> Unit
) {
    val surah = QuranCatalog.getSurah(ayah.surahNumber)
    ModalBottomSheet(
        dragHandle = null,
        // No sheet drag: it intercepted list scrolling (stutter).
        sheetGesturesEnabled = false,
        onDismissRequest = { /* only the close button dismisses */ },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true, confirmValueChange = { it != SheetValue.Hidden }),
        properties = ModalBottomSheetProperties(
            shouldDismissOnBackPress = false
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${strings.tafsirTitle} • ${if (isArabicUi) surah.nameArabic else surah.nameEnglish} (${ayah.numberInSurah})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onDismiss) {
                    Text(strings.close)
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = ayah.textArabic,
                        fontFamily = AmiriFontFamily,
                        fontSize = 23.sp,
                        lineHeight = 38.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    )
                }
            }

            val tafsirContent = ayah.tafsirText?.takeIf { it.isNotBlank() } ?: strings.noTafsirAvailable
            val isArabicTafsir = tafsirContent.any { it in '\u0600'..'\u06FF' }
            CompositionLocalProvider(
                LocalLayoutDirection provides if (isArabicTafsir) LayoutDirection.Rtl else LayoutDirection.Ltr
            ) {
                Text(
                    text = tafsirContent,
                    style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 26.sp),
                    fontFamily = if (isArabicTafsir) CairoFontFamily else null,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MushafAyahActionSheet(
    ayah: AyahItem,
    isBookmarked: Boolean,
    strings: AppStrings,
    isArabicUi: Boolean,
    onDismiss: () -> Unit,
    onPlay: () -> Unit,
    onOpenTafsir: () -> Unit,
    onShareImage: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    val surah = QuranCatalog.getSurah(ayah.surahNumber)
    ModalBottomSheet(
        dragHandle = null,
        // No sheet drag: it intercepted list scrolling (stutter).
        sheetGesturesEnabled = false,
        onDismissRequest = { /* only the close button dismisses */ },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true, confirmValueChange = { it != SheetValue.Hidden }),
        properties = ModalBottomSheetProperties(
            shouldDismissOnBackPress = false
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isArabicUi) {
                        "سورة ${surah.nameArabic} • آية ${QuranCatalog.toArabicDigits(ayah.numberInSurah)}"
                    } else {
                        "${surah.nameEnglish} • Ayah ${ayah.numberInSurah}"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onDismiss) {
                    Text(strings.close)
                }
            }
            if (ayah.primaryTranslation.isNotBlank()) {
                Text(
                    text = ayah.primaryTranslation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PremiumButton(
                    text = strings.playFromHere,
                    icon = Icons.Filled.PlayArrow,
                    style = PremiumButtonStyle.EMERALD_PRIMARY,
                    onClick = onPlay,
                    modifier = Modifier.weight(1f)
                )
                PremiumButton(
                    text = strings.tafsirAction,
                    icon = Icons.Filled.MenuBook,
                    style = PremiumButtonStyle.GOLD_HIGHLIGHT,
                    onClick = onOpenTafsir,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PremiumButton(
                    text = strings.shareImageAction,
                    icon = Icons.Filled.Image,
                    style = PremiumButtonStyle.OUTLINED_GLASS,
                    onClick = onShareImage,
                    modifier = Modifier.weight(1f)
                )
                PremiumButton(
                    text = strings.bookmarkAction,
                    icon = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                    style = PremiumButtonStyle.OUTLINED_GLASS,
                    onClick = onToggleBookmark,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
