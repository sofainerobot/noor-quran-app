package com.example.ui.screens

import com.example.ui.components.RegisterScrollToTop

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.UserSettings
import com.example.model.AdhkarCategory
import com.example.model.AdhkarData
import com.example.model.AllahNameItem
import com.example.model.AsmaUlHusnaData
import com.example.model.DhikrItem
import com.example.model.ProphetStory
import com.example.model.ProphetsData
import com.example.model.QuranCatalog
import com.example.model.RuqyahData
import com.example.model.RuqyahItem
import com.example.model.TasbihCatalog
import com.example.ui.components.PremiumButton
import com.example.ui.components.PremiumButtonStyle
import com.example.ui.components.PremiumGradientCard
import com.example.ui.components.PremiumSectionHeader
import com.example.ui.components.RubElHizbBadge
import com.example.ui.state.AppStrings
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CairoFontFamily
import com.example.ui.components.NoorChip
import com.example.ui.components.NoorDivider
import com.example.ui.components.NoorEyebrow
import com.example.ui.components.NoorHero
import com.example.ui.components.NoorListRow
import com.example.ui.components.NoorPalette
import com.example.ui.components.NoorProgressRing
import com.example.ui.components.NoorScreenHeader
import com.example.ui.components.NoorSectionTitle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material3.LinearProgressIndicator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpiritualScreen(
    settings: UserSettings,
    adhkarCounts: Map<String, Int>,
    strings: AppStrings,
    isArabicUi: Boolean,
    onTapDhikr: (id: String, targetCount: Int) -> Unit,
    onResetDhikr: (id: String) -> Unit,
    onTapTasbih: () -> Unit,
    onResetTasbih: () -> Unit,
    onSetTasbihTarget: (Int) -> Unit,
    onSetTasbihPreset: (Int) -> Unit,
    onPlayAyahRange: (surahNumber: Int, startAyah: Int, endAyah: Int, repeatEach: Int) -> Unit,
    onOpenVerse: (surahNumber: Int, ayahNumber: Int) -> Unit,
    onToggleFavoriteDhikr: (String) -> Unit = {},
    scrollToTopBus: com.example.ui.components.ScrollToTopBus? = null,
    modifier: Modifier = Modifier
) {
    // 0 = Adhkar, 1 = Tasbih, 2 = Ruqyah, 3 = 99 Names, 4 = Prophets
    var selectedSubTab by rememberSaveable { mutableIntStateOf(0) }
    var selectedAdhkarCategory by remember { mutableStateOf(
        when (java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)) {
            in 4..11 -> AdhkarCategory.MORNING
            in 12..18 -> AdhkarCategory.AFTER_PRAYER
            in 19..22 -> AdhkarCategory.EVENING
            else -> AdhkarCategory.SLEEP
        }) }
    var prophetSearchQuery by remember { mutableStateOf("") }
    var namesSearchQuery by remember { mutableStateOf("") }

    val filteredAdhkar = remember(selectedAdhkarCategory) {
        AdhkarData.items.filter { it.category == selectedAdhkarCategory }
    }

    // Normalised search indexes built once (prophet stories are long; never
    // re-normalise them on every keystroke).
    // Built ONLY when that sub-tab is opened: indexing 25 long prophet
    // stories on first composition froze the adhkar tab entry.
    val prophetIndex = remember(selectedSubTab == 4) {
        if (selectedSubTab != 4) emptyList()
        else ProphetsData.stories.map {
            com.example.model.SearchNormalize.indexText(it.nameAr, it.nameEn, it.titleAr, it.storyAr)
        }
    }
    val namesIndex = remember(selectedSubTab == 3) {
        if (selectedSubTab != 3) emptyList()
        else AsmaUlHusnaData.names.map {
            com.example.model.SearchNormalize.indexText(it.arabic, it.meaningAr, it.transliteration, it.meaningEn)
        }
    }
    val filteredProphets = remember(prophetSearchQuery, prophetIndex) {
        val q = prophetSearchQuery.trim()
        if (q.isEmpty()) ProphetsData.stories
        else ProphetsData.stories.filterIndexed { i, _ ->
            prophetIndex.getOrNull(i)?.let { com.example.model.SearchNormalize.matchesNormalized(q, it) } ?: true
        }
    }

    val filteredNames = remember(namesSearchQuery, namesIndex) {
        val q = namesSearchQuery.trim()
        if (q.isEmpty()) AsmaUlHusnaData.names
        else AsmaUlHusnaData.names.filterIndexed { i, it ->
            (namesIndex.getOrNull(i)?.let { com.example.model.SearchNormalize.matchesNormalized(q, it) } ?: true) ||
                it.number.toString() == q
        }
    }

    val screenTitle = when (selectedSubTab) {
        0 -> strings.adhkarTitle
        1 -> strings.tasbihTitle
        2 -> strings.ruqyahTitle
        3 -> strings.names99Title
        else -> strings.prophetsTitle
    }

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
NoorScreenHeader(screenTitle, if (isArabicUi) "سكينة يومية بتصميم يليق بالذكر" else "Daily serenity, beautifully designed", isArabicUi)
            }

            item {
                PrimaryTabRow(
                    selectedTabIndex = selectedSubTab,
                    containerColor = Color.Transparent,
                    modifier = Modifier.clipToBounds()
                ) {
                    Tab(
                        selected = selectedSubTab == 0,
                        onClick = { selectedSubTab = 0 },
                        text = {
                            Text(
                                text = strings.adhkarTitle,
                                fontSize = 10.5.sp,
                                lineHeight = 14.sp,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                softWrap = true,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        icon = { Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        modifier = Modifier.testTag("spiritual_tab_adhkar")
                    )
                    Tab(
                        selected = selectedSubTab == 1,
                        onClick = { selectedSubTab = 1 },
                        text = {
                            Text(
                                text = strings.tasbihTitle,
                                fontSize = 10.5.sp,
                                lineHeight = 14.sp,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                softWrap = true,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        icon = { Icon(Icons.Filled.Fingerprint, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        modifier = Modifier.testTag("spiritual_tab_tasbih")
                    )
                    Tab(
                        selected = selectedSubTab == 2,
                        onClick = { selectedSubTab = 2 },
                        text = {
                            Text(
                                text = strings.ruqyahTitle,
                                fontSize = 10.5.sp,
                                lineHeight = 14.sp,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                softWrap = true,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        icon = { Icon(Icons.Filled.Healing, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        modifier = Modifier.testTag("spiritual_tab_ruqyah")
                    )
                    Tab(
                        selected = selectedSubTab == 3,
                        onClick = { selectedSubTab = 3 },
                        text = {
                            Text(
                                text = strings.names99Title,
                                fontSize = 10.5.sp,
                                lineHeight = 14.sp,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                softWrap = true,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        icon = { Icon(Icons.Filled.Stars, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        modifier = Modifier.testTag("spiritual_tab_names99")
                    )
                    Tab(
                        selected = selectedSubTab == 4,
                        onClick = { selectedSubTab = 4 },
                        text = {
                            Text(
                                text = strings.prophetsTitle,
                                fontSize = 10.5.sp,
                                lineHeight = 14.sp,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                softWrap = true,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        icon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        modifier = Modifier.testTag("spiritual_tab_prophets")
                    )
                }
            }

            when (selectedSubTab) {
                0 -> {
                    item {
                        val doneCount = filteredAdhkar.count { (adhkarCounts[it.id] ?: 0) >= it.targetCount }
                        val sessionProgress = if (filteredAdhkar.isEmpty()) 0f else doneCount.toFloat() / filteredAdhkar.size
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            NoorHero(Modifier.fillMaxWidth()) {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        NoorEyebrow(if (isArabicUi) "جلسة الذكر" else "DHIKR SESSION")
                                        Text(if (isArabicUi) selectedAdhkarCategory.titleAr else selectedAdhkarCategory.titleEn,
                                            style = MaterialTheme.typography.headlineSmall, fontFamily = AmiriFontFamily,
                                            fontWeight = FontWeight.ExtraBold, color = Color.White)
                                        Text(if (isArabicUi) "أتممت $doneCount من ${filteredAdhkar.size} • اضغط على الذكر للعدّ"
                                             else "Completed $doneCount of ${filteredAdhkar.size} • Tap a dhikr to count",
                                            style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.82f))
                                        if (doneCount > 0) {
                                            Text(if (isArabicUi) "تصفير الجلسة" else "Reset session",
                                                color = NoorPalette.Champagne, style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.clickable { filteredAdhkar.forEach { onResetDhikr(it.id) } }.padding(vertical = 6.dp))
                                        }
                                    }
                                    NoorProgressRing(sessionProgress, Modifier.size(92.dp), stroke = 9.dp) {
                                        Text("$doneCount/${filteredAdhkar.size}", color = Color.White, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium)
                                    }
                                }
                            }
                            // 2x2 category tiles, each with its own completion
                            AdhkarCategory.entries.chunked(2).forEach { pair ->
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    pair.forEach { cat ->
                                        val catItems = AdhkarData.items.filter { it.category == cat }
                                        val catDone = catItems.count { (adhkarCounts[it.id] ?: 0) >= it.targetCount }
                                        val selected = selectedAdhkarCategory == cat
                                        val icon = when (cat) {
                                            AdhkarCategory.MORNING -> Icons.Filled.WbSunny
                                            AdhkarCategory.EVENING -> Icons.Filled.Nightlight
                                            AdhkarCategory.AFTER_PRAYER -> Icons.Filled.Mosque
                                            AdhkarCategory.SLEEP -> Icons.Filled.Bedtime
                                        }
                                        Column(
                                            Modifier.weight(1f).clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp, bottomStart = 18.dp, bottomEnd = 18.dp))
                                                .background(if (selected) NoorPalette.EmeraldBright else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)).border(if (selected) 1.5.dp else 0.dp, NoorPalette.Champagne, RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp, bottomStart = 18.dp, bottomEnd = 18.dp))
                                                .clickable { selectedAdhkarCategory = cat }
                                                .padding(16.dp)
                                                .testTag("adhkar_cat_${cat.name.lowercase()}"),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(icon, null, tint = NoorPalette.Champagne, modifier = Modifier.size(28.dp))
                                            Text(if (isArabicUi) cat.titleAr else cat.titleEn, style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.ExtraBold, color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface, maxLines = 2)
                                            LinearProgressIndicator(
                                                progress = { if (catItems.isEmpty()) 0f else catDone.toFloat() / catItems.size },
                                                modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),
                                                color = NoorPalette.Champagne,
                                                trackColor = if (selected) Color.White.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant)
                                            Text("$catDone/${catItems.size}", style = MaterialTheme.typography.labelSmall,
                                                color = if (selected) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    items(filteredAdhkar, key = { it.id }, contentType = { "adhkar_row" }) { dhikr ->
                        val currentCount = adhkarCounts[dhikr.id] ?: 0
                        DhikrCounterCard(
                            dhikr = dhikr,
                            currentCount = currentCount,
                            isArabicUi = isArabicUi,
                            onTap = { onTapDhikr(dhikr.id, dhikr.targetCount) },
                            onReset = { onResetDhikr(dhikr.id) },
                            isFavorite = dhikr.id in settings.favoriteAdhkarIds,
                            onToggleFavorite = { onToggleFavoriteDhikr(dhikr.id) }
                        )
                    }
                }

                1 -> {
                    item(key = "tasbih_section") {
                        TasbihSection(
                            settings = settings,
                            isArabicUi = isArabicUi,
                            onTapTasbih = onTapTasbih,
                            onResetTasbih = onResetTasbih,
                            onSetTasbihTarget = onSetTasbihTarget,
                            onSetTasbihPreset = onSetTasbihPreset
                        )
                    }
                }

                2 -> {
                    item(key = "ruqyah_intro") {
                        PremiumGradientCard(isHighlighted = true) {
                            Text(
                                text = if (isArabicUi) {
                                    "آيات وأدعية الرقية الشرعية الصحيحة مع إمكانية الاستماع المباشر"
                                } else {
                                    "Authentic Quranic verses & Prophetic supplications for Ruqyah with audio recitation"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White
                            )
                        }
                    }

                    items(RuqyahData.items, key = { it.id }) { item ->
                        RuqyahCard(
                            item = item,
                            strings = strings,
                            isArabicUi = isArabicUi,
                            onPlayAudio = {
                                if (item.surahNumber != null) {
                                    onPlayAyahRange(item.surahNumber, item.startAyah, item.endAyah, 1)
                                }
                            },
                            onOpenInReader = {
                                if (item.surahNumber != null) {
                                    onOpenVerse(item.surahNumber, item.startAyah)
                                }
                            }
                        )
                    }
                }

                3 -> {
                    item {
                        OutlinedTextField(
                            value = namesSearchQuery,
                            onValueChange = { namesSearchQuery = it },
                            placeholder = {
                                Text(if (isArabicUi) "ابحث في أسماء الله الحسنى..." else "Search the 99 Names of Allah...")
                            },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                            trailingIcon = {
                                if (namesSearchQuery.isNotEmpty()) {
                                    IconButton(onClick = { namesSearchQuery = "" }) {
                                        Icon(Icons.Filled.Clear, contentDescription = "Clear")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(999.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("names99_search_input")
                        )
                    }

                    items(filteredNames.chunked(3), key = { it.first().number }, contentType = { "name_row" }) { trio ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            trio.forEach { item -> Box(Modifier.weight(1f)) { AllahNameCard(item, isArabicUi) } }
                            repeat(3 - trio.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }

                else -> {
                    item {
                        OutlinedTextField(
                            value = prophetSearchQuery,
                            onValueChange = { prophetSearchQuery = it },
                            placeholder = { Text(strings.searchProphetsHint) },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                            trailingIcon = {
                                if (prophetSearchQuery.isNotEmpty()) {
                                    IconButton(onClick = { prophetSearchQuery = "" }) {
                                        Icon(Icons.Filled.Clear, contentDescription = "Clear")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(999.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("prophets_search_input")
                        )
                    }

                    items(filteredProphets, key = { it.id }, contentType = { "prophet_row" }) { prophet ->
                        ProphetStoryCard(
                            story = prophet,
                            isArabicUi = isArabicUi,
                            onOpenVerse = onOpenVerse
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(88.dp)) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TasbihSection(
    settings: UserSettings,
    isArabicUi: Boolean,
    onTapTasbih: () -> Unit,
    onResetTasbih: () -> Unit,
    onSetTasbihTarget: (Int) -> Unit,
    onSetTasbihPreset: (Int) -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val presets = TasbihCatalog.presets
    val currentPreset = presets.getOrElse(settings.tasbihPresetIndex) { presets.first() }
    val target = settings.tasbihTarget
    val count = settings.tasbihCount
    val isDone = target > 0 && count >= target
    val progress = if (target > 0) (count.toFloat() / target.toFloat()).coerceIn(0f, 1f) else 1f
    val goldColor = MaterialTheme.colorScheme.secondary
    val emeraldColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Preset Dhikr selector
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(presets.size, key = { it }) { index ->
                val preset = presets[index]
NoorChip(if (isArabicUi) preset.textAr else preset.transliteration, index == settings.tasbihPresetIndex, { onSetTasbihPreset(index) }, Modifier.testTag("tasbih_preset_$index"))
            }
        }

        PremiumGradientCard(isHighlighted = isDone) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = currentPreset.textAr,
                        fontFamily = AmiriFontFamily,
                        fontSize = 30.sp,
                        lineHeight = 46.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                }

                Text(
                    text = if (isArabicUi) currentPreset.virtueAr else "${currentPreset.transliteration} • ${currentPreset.virtueEn}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                // Circular interactive tap bead ring
                Box(
                    modifier = Modifier
                        .size(220.dp)
                        .clip(CircleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = false, color = goldColor),
                            onClick = {
                                val nextCount = count + 1
                                val hitTarget = target > 0 && nextCount == target
                                pulseVibrator(context, isCompletion = hitTarget)
                                haptic.performHapticFeedback(
                                    if (hitTarget) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
                                )
                                onTapTasbih()
                            }
                        )
                        .testTag("tasbih_tap_circle"),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                        val stroke = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                        drawArc(
                            color = trackColor,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = stroke
                        )
                        drawArc(
                            brush = Brush.sweepGradient(
                                listOf(emeraldColor, goldColor, emeraldColor)
                            ),
                            startAngle = -90f,
                            sweepAngle = 360f * progress,
                            useCenter = false,
                            style = stroke
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(164.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                                        MaterialTheme.colorScheme.surface
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = count.toString(),
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontSize = 46.sp,
                                    fontFeatureSettings = "tnum"
                                ),
                                fontWeight = FontWeight.ExtraBold,
                                color = goldColor
                            )
                            Text(
                                text = if (target > 0) {
                                    if (isArabicUi) "من $target" else "of $target"
                                } else {
                                    "∞"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isArabicUi) "اضغط للتسبيح" else "Tap to count",
                                style = MaterialTheme.typography.labelSmall,
                                color = emeraldColor,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // Target presets + Reset button
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(33 to "33", 99 to "99", 100 to "100", 0 to "∞").forEach { (tgt, label) ->
NoorChip(label, settings.tasbihTarget == tgt, { onSetTasbihTarget(tgt) }, Modifier.testTag("tasbih_target_$tgt"))
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = if (isArabicUi) {
                                "المجموع الكلي: ${QuranCatalog.toArabicDigits(settings.tasbihLifetimeTotal.coerceAtMost(Int.MAX_VALUE.toLong()).toInt())}"
                            } else {
                                "Lifetime total: ${settings.tasbihLifetimeTotal}"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = goldColor,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }

                    PremiumButton(
                        text = if (isArabicUi) "تصفير" else "Reset",
                        icon = Icons.Filled.Refresh,
                        style = PremiumButtonStyle.OUTLINED_GLASS,
                        onClick = onResetTasbih,
                        modifier = Modifier.testTag("tasbih_reset_button")
                    )
                }
            }
        }
    }
}

private fun pulseVibrator(context: Context, isCompletion: Boolean) {
    runCatching {
        val duration = if (isCompletion) 55L else 18L
        val amplitude = if (isCompletion) 220 else VibrationEffect.DEFAULT_AMPLITUDE
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator?.vibrate(VibrationEffect.createOneShot(duration, amplitude))
        } else {
            @Suppress("DEPRECATION")
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(duration, amplitude))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(duration)
            }
        }
    }
}

@Composable
private fun RuqyahCard(
    item: RuqyahItem,
    strings: AppStrings,
    isArabicUi: Boolean,
    onPlayAudio: () -> Unit,
    onOpenInReader: () -> Unit
) {
    PremiumGradientCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ruqyah_card_${item.id}")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isArabicUi) item.titleAr else item.titleEn,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = if (isArabicUi) item.repeatHintAr else item.repeatHintEn,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = item.textArabic,
                    fontFamily = AmiriFontFamily,
                    fontSize = 21.sp,
                    lineHeight = 36.sp,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (!isArabicUi) {
                Text(
                    text = item.translationEn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = if (isArabicUi) item.benefitAr else item.benefitEn,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )

            if (item.surahNumber != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PremiumButton(
                        text = strings.playFromHere,
                        icon = Icons.Filled.PlayArrow,
                        style = PremiumButtonStyle.EMERALD_PRIMARY,
                        onClick = onPlayAudio,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ruqyah_play_${item.id}")
                    )
                    PremiumButton(
                        text = strings.readNow,
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        style = PremiumButtonStyle.OUTLINED_GLASS,
                        onClick = onOpenInReader,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ruqyah_open_${item.id}")
                    )
                }
            }
        }
    }
}

@Composable
private fun AllahNameCard(item: AllahNameItem, isArabicUi: Boolean) {
    var expanded by remember { mutableStateOf(false) }
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp, bottomStart = 16.dp, bottomEnd = 16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .clickable { expanded = !expanded }
            .padding(12.dp).testTag("name99_card_${item.number}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(if (isArabicUi) QuranCatalog.toArabicDigits(item.number) else item.number.toString(),
            style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
        Text(item.arabic, fontFamily = AmiriFontFamily, fontSize = 21.sp, fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center, maxLines = 1)
        Text(item.transliteration, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (expanded) Text(if (isArabicUi) item.meaningAr else item.meaningEn,
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center)
    }
}

@Composable
private fun DhikrCounterCard(
    dhikr: DhikrItem,
    currentCount: Int,
    isArabicUi: Boolean,
    onTap: () -> Unit,
    onReset: () -> Unit,
    isFavorite: Boolean = false,
    onToggleFavorite: () -> Unit = {}
) {
    val haptic = LocalHapticFeedback.current
    val isDone = currentCount >= dhikr.targetCount
    val progress = (currentCount.toFloat() / dhikr.targetCount.toFloat()).coerceIn(0f, 1f)
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp, bottomStart = 20.dp, bottomEnd = 20.dp))
            .background(if (isDone) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
            .testTag("dhikr_card_${dhikr.id}")
            .padding(horizontal = 20.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onToggleFavorite, modifier = Modifier.size(48.dp).testTag("dhikr_fav_${dhikr.id}")) {
                Icon(if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    if (isArabicUi) "المفضلة" else "Favorite",
                    tint = if (isFavorite) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(if (isDone) (if (isArabicUi) "اكتمل ✓" else "Completed ✓")
                 else (if (isArabicUi) "يُكرر ${dhikr.targetCount} مرة" else "Repeat ${dhikr.targetCount}×"),
                style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold,
                color = if (isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary)
            if (currentCount > 0) {
                IconButton(onClick = onReset, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Filled.Refresh, if (isArabicUi) "تصفير" else "Reset", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else Spacer(Modifier.size(48.dp))
        }
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Text(dhikr.textArabic, fontFamily = AmiriFontFamily, fontSize = 25.sp, lineHeight = 44.sp,
                textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.fillMaxWidth())
        }
        if (!isArabicUi) Text(dhikr.translationEn, style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        Text(if (isArabicUi) dhikr.virtueAr else dhikr.virtueEn, style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        // Immersive counter dial: whole dial is the tap target
        Box(
            Modifier.size(104.dp).clip(CircleShape)
                .background(if (isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                .clickable {
                    haptic.performHapticFeedback(if (isDone) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove)
                    if (!isDone) onTap()
                }
                .testTag("dhikr_counter_${dhikr.id}"),
            contentAlignment = Alignment.Center
        ) {
            NoorProgressRing(progress, Modifier.fillMaxSize(), stroke = 7.dp) {
                if (isDone) Icon(Icons.Filled.CheckCircle, "Completed", tint = NoorPalette.Champagne, modifier = Modifier.size(38.dp))
                else Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$currentCount", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                    Text(if (isArabicUi) "من ${dhikr.targetCount}" else "of ${dhikr.targetCount}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),
            color = MaterialTheme.colorScheme.secondary, trackColor = MaterialTheme.colorScheme.surfaceVariant)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProphetStoryCard(
    story: ProphetStory,
    isArabicUi: Boolean,
    onOpenVerse: (surahNumber: Int, ayahNumber: Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    PremiumGradientCard(
        onClick = { expanded = !expanded },
        modifier = Modifier
            .fillMaxWidth()
            .testTag("prophet_card_${story.id}")
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isArabicUi) story.nameAr else story.nameEn,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (isArabicUi) story.titleAr else story.titleEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = if (expanded) "▲" else "▼",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Text(
                text = if (isArabicUi) story.storyAr else story.storyEn,
                style = MaterialTheme.typography.bodyMedium,
                lineHeight = 22.sp,
                maxLines = if (expanded) Int.MAX_VALUE else 3
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = story.keyVerseArabic,
                        fontFamily = AmiriFontFamily,
                        fontSize = 20.sp,
                        lineHeight = 34.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    )
                }
            }

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                story.relatedVerses.forEach { (surahNum, ayahNum) ->
                    val meta = QuranCatalog.getSurah(surahNum)
                    AssistChip(
                        onClick = { onOpenVerse(surahNum, ayahNum) },
                        label = {
                            Text(
                                text = if (isArabicUi) {
                                    "${meta.nameArabic} (${QuranCatalog.toArabicDigits(ayahNum)})"
                                } else {
                                    "${meta.nameEnglish} $surahNum:$ayahNum"
                                }
                            )
                        }
                    )
                }
            }
        }
    }
}
