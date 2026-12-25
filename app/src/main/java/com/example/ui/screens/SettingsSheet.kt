package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import com.example.data.local.UserSettings
import com.example.model.AccentStyle
import com.example.model.AppLanguage
import com.example.model.ArabicScriptStyle
import com.example.model.MushafPageStyle
import com.example.model.QuranCatalog
import com.example.model.ReadingMode
import com.example.ui.state.AppStrings
import com.example.ui.components.NoorChip
import com.example.ui.components.NoorHero
import com.example.ui.components.NoorPalette
import com.example.ui.components.NoorSectionTitle
import com.example.ui.theme.AppThemeMode
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsSheet(
    settings: UserSettings,
    strings: AppStrings,
    isArabicUi: Boolean,
    onDismiss: () -> Unit,
    onThemeModeChange: (AppThemeMode) -> Unit,
    onAccentStyleChange: (AccentStyle) -> Unit,
    onMushafPageStyleChange: (MushafPageStyle) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onReadingModeChange: (ReadingMode) -> Unit,
    onScriptChange: (ArabicScriptStyle) -> Unit,
    onArabicSizeChange: (Float) -> Unit,
    onTranslationSizeChange: (Float) -> Unit,
    onShowTranslationChange: (Boolean) -> Unit,
    onShowInlineTafsirChange: (Boolean) -> Unit,
    onTajweedColorsChange: (Boolean) -> Unit,
    onPrimaryTranslationChange: (String) -> Unit,
    onDualTranslationChange: (Boolean) -> Unit,
    onSecondaryTranslationChange: (String) -> Unit,
    onTafsirChange: (String) -> Unit,
    onReciterChange: (String) -> Unit,
    onAutoScrollChange: (Boolean) -> Unit,
    onPageTurnSoundChange: (Boolean) -> Unit,
    onButtonClickSoundChange: (Boolean) -> Unit,
    onAdhanSoundChange: (Boolean) -> Unit,
    onAdhanVoiceChange: (String) -> Unit,
    onOpenAdminPanel: () -> Unit = {},
    remoteUpdateMessage: String = "",
    remoteUpdateLink: String = ""
) {
    var showReciterSheet by remember { mutableStateOf(false) }

    // Full-screen dialog, NOT a bottom sheet: sheet drag intercepted
    // list scrolling (scroll a little, stop, continue). Close button only.
    Dialog(
        onDismissRequest = { /* only the close button dismisses */ },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = false,
            dismissOnClickOutside = false
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
        Column(Modifier.fillMaxSize()) {
        // Sticky header: «إغلاق» must stay visible however deep the user
        // scrolls — it is the only exit (swipe/back/outside are disabled).
        // Top inset + padding: fully expanded, the sheet reaches the top
        // edge, so without this the header sat too high and showed poorly
        // under the status bar.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(top = 16.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = strings.settingsTitle,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("settings_close_button")
            ) {
                Text(strings.close)
            }
        }
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .testTag("settings_list"),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 24.dp)
        ) {
            item(key = "settings_1") {
                NoorHero {
                    Text(if (isArabicUi) "نور القرآن" else "Noor Quran", color = NoorPalette.Champagne,
                        style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                    Text(if (isArabicUi) "خصّص تجربتك: اللغة والمظهر والقراءة والصوت" else "Make it yours: language, appearance, reading and sound",
                        color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall)
                }
            }
            item(key = "settings_2") { NoorSectionTitle(if (isArabicUi) "اللغة والمظهر" else "Language & appearance") }
            item(key = "settings_3") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = strings.languageLabel, style = MaterialTheme.typography.titleSmall)
                }
            }
            item(key = "settings_4") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppLanguage.entries.forEach { lang ->
                        NoorChip(lang.label, settings.appLanguage == lang, { onLanguageChange(lang) }, Modifier.testTag("lang_chip_${lang.code}"))
                    }
                }

                }
            }
            item(key = "settings_5") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Theme Mode
                }
            }
            item(key = "settings_6") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = strings.themeLabel, style = MaterialTheme.typography.titleSmall)
                }
            }
            item(key = "settings_7") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val themes = listOf(
                        AppThemeMode.SYSTEM to (if (isArabicUi) "حسب النظام" else "System default"),
                        AppThemeMode.LIGHT to (if (isArabicUi) "فاتح" else "Light"),
                        AppThemeMode.SEPIA to (if (isArabicUi) "ورق المصحف" else "Sepia"),
                        AppThemeMode.DARK to (if (isArabicUi) "داكن" else "Dark")
                    )
                    themes.forEach { (mode, label) ->
                        NoorChip(label, settings.themeMode == mode, { onThemeModeChange(mode) }, Modifier.testTag("theme_chip_${mode.name.lowercase()}"))
                    }
                }

                }
            }
            item(key = "settings_8") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Accent Color Personalization
                }
            }
            item(key = "settings_9") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = strings.accentColorLabel, style = MaterialTheme.typography.titleSmall)
                }
            }
            item(key = "settings_10") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AccentStyle.entries.forEach { accent ->
                        val swatch = when (accent) {
                            AccentStyle.EMERALD -> Color(0xFF148F77)
                            AccentStyle.GOLD -> Color(0xFFDFB96B)
                            AccentStyle.TEAL -> Color(0xFF0F8E9B)
                        }
                        FilterChip(
                            selected = settings.accentStyle == accent,
                            onClick = { onAccentStyleChange(accent) },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(swatch)
                                )
                            },
                            label = { Text(if (isArabicUi) accent.labelAr else accent.labelEn) },
                            modifier = Modifier.testTag("accent_chip_${accent.name.lowercase()}")
                        )
                    }
                }

                }
            }
            item(key = "settings_11") { NoorSectionTitle(if (isArabicUi) "القراءة والمصحف" else "Reading & mushaf") }
            item(key = "settings_12") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = strings.mushafPageStyleLabel, style = MaterialTheme.typography.titleSmall)
                }
            }
            item(key = "settings_13") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MushafPageStyle.entries.forEach { style ->
                        NoorChip(if (isArabicUi) style.labelAr else style.labelEn, settings.mushafPageStyle == style, { onMushafPageStyleChange(style) }, Modifier.testTag("mushaf_style_${style.name.lowercase()}"))
                    }
                }

                }
            }
            item(key = "settings_14") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Reading Mode
                }
            }
            item(key = "settings_15") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = strings.readingModeLabel, style = MaterialTheme.typography.titleSmall)
                }
            }
            item(key = "settings_16") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val modes = listOf(
                        ReadingMode.VERSE_BY_VERSE to strings.verseByVerseMode,
                        ReadingMode.TAJWEED_MUSHAF to strings.tajweedMode,
                        ReadingMode.MUSHAF_FLOW to strings.mushafMode,
                        ReadingMode.TRANSLATION_ONLY to strings.translationOnlyMode
                    )
                    modes.forEach { (mode, label) ->
                        NoorChip(label, settings.readingMode == mode, { onReadingModeChange(mode) }, Modifier.testTag("reading_mode_${mode.name.lowercase()}"))
                    }
                }

                }
            }
            item(key = "settings_17") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Arabic Script Style
                }
            }
            item(key = "settings_18") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = strings.scriptLabel, style = MaterialTheme.typography.titleSmall)
                }
            }
            item(key = "settings_19") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ArabicScriptStyle.entries.forEach { script ->
                        NoorChip(if (isArabicUi) script.labelAr else script.labelEn, settings.scriptStyle == script, { onScriptChange(script) }, Modifier.testTag("script_chip_${script.name.lowercase()}"))
                    }
                }

                }
            }
            item(key = "settings_20") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HorizontalDivider()

                }
            }
            item(key = "settings_21") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                NoorSectionTitle(if (isArabicUi) "حجم الخط" else "Font size")
                Column {
                    var localArabicSize by remember(settings.arabicFontSizeSp) {
                        mutableFloatStateOf(settings.arabicFontSizeSp)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(strings.arabicFontSizeLabel, style = MaterialTheme.typography.titleSmall)
                        Text("${localArabicSize.roundToInt()} sp", style = MaterialTheme.typography.labelLarge)
                    }
                    Slider(
                        value = localArabicSize,
                        onValueChange = { localArabicSize = it },
                        onValueChangeFinished = { onArabicSizeChange(localArabicSize) },
                        valueRange = 20f..44f,
                        modifier = Modifier.testTag("arabic_size_slider")
                    )
                }

                Column {
                    var localTranslationSize by remember(settings.translationFontSizeSp) {
                        mutableFloatStateOf(settings.translationFontSizeSp)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(strings.translationFontSizeLabel, style = MaterialTheme.typography.titleSmall)
                        Text("${localTranslationSize.roundToInt()} sp", style = MaterialTheme.typography.labelLarge)
                    }
                    Slider(
                        value = localTranslationSize,
                        onValueChange = { localTranslationSize = it },
                        onValueChangeFinished = { onTranslationSizeChange(localTranslationSize) },
                        valueRange = 12f..24f,
                        modifier = Modifier.testTag("translation_size_slider")
                    )
                }

                }
            }
            item(key = "settings_22") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HorizontalDivider()

                }
            }
            item(key = "settings_23") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                NoorSectionTitle(if (isArabicUi) "الترجمة والتفسير" else "Translation & tafsir")
                }
            }
            item(key = "settings_24") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.showTranslationLabel, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                    Switch(
                        checked = settings.showTranslation,
                        onCheckedChange = onShowTranslationChange,
                        modifier = Modifier.testTag("show_translation_switch")
                    )
                }

                }
            }
            item(key = "settings_25") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Show Inline Tafsir switch
                }
            }
            item(key = "settings_26") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.showInlineTafsirLabel, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                    Switch(
                        checked = settings.showInlineTafsir,
                        onCheckedChange = onShowInlineTafsirChange,
                        modifier = Modifier.testTag("show_inline_tafsir_switch")
                    )
                }

                }
            }
            item(key = "settings_27") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Tajweed colors in Verse mode switch
                }
            }
            item(key = "settings_28") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.tajweedColorsLabel, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                    Switch(
                        checked = settings.tajweedColorsInVerseMode,
                        onCheckedChange = onTajweedColorsChange,
                        modifier = Modifier.testTag("tajweed_verse_colors_switch")
                    )
                }

                }
            }
            item(key = "settings_29") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Primary translation dropdown
                var primaryMenu by remember { mutableStateOf(false) }
                val currentPrimary = QuranCatalog.translationEditions.firstOrNull {
                    it.identifier == settings.primaryTranslation
                } ?: QuranCatalog.translationEditions.first()

                Column {
                    Text(strings.primaryTranslationLabel, style = MaterialTheme.typography.labelMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = { primaryMenu = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("${currentPrimary.language} — ${currentPrimary.name}")
                    }
                    DropdownMenu(
                        expanded = primaryMenu,
                        onDismissRequest = { primaryMenu = false }
                    ) {
                        QuranCatalog.translationEditions.forEach { ed ->
                            DropdownMenuItem(
                                text = { Text("${ed.language} — ${ed.name}") },
                                onClick = {
                                    onPrimaryTranslationChange(ed.identifier)
                                    primaryMenu = false
                                }
                            )
                        }
                    }
                }

                }
            }
            item(key = "settings_30") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Dual side-by-side translation toggle
                }
            }
            item(key = "settings_31") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.dualTranslationLabel, style = MaterialTheme.typography.titleSmall)
                    Switch(
                        checked = settings.showSecondaryTranslation,
                        onCheckedChange = onDualTranslationChange,
                        modifier = Modifier.testTag("dual_translation_switch")
                    )
                }

                }
            }
            item(key = "settings_32") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (settings.showSecondaryTranslation) {
                    var secMenu by remember { mutableStateOf(false) }
                    val currentSec = QuranCatalog.translationEditions.firstOrNull {
                        it.identifier == settings.secondaryTranslation
                    } ?: QuranCatalog.translationEditions[4]

                    Column {
                        Text(strings.secondaryTranslationLabel, style = MaterialTheme.typography.labelMedium)
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedButton(
                            onClick = { secMenu = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("${currentSec.language} — ${currentSec.name}")
                        }
                        DropdownMenu(
                            expanded = secMenu,
                            onDismissRequest = { secMenu = false }
                        ) {
                            QuranCatalog.translationEditions.forEach { ed ->
                                DropdownMenuItem(
                                    text = { Text("${ed.language} — ${ed.name}") },
                                    onClick = {
                                        onSecondaryTranslationChange(ed.identifier)
                                        secMenu = false
                                    }
                                )
                            }
                        }
                    }
                }

                }
            }
            item(key = "settings_33") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Tafsir Edition
                var tafsirMenu by remember { mutableStateOf(false) }
                val currentTafsir = QuranCatalog.tafsirEditions.firstOrNull {
                    it.identifier == settings.tafsirEdition
                } ?: QuranCatalog.tafsirEditions.first()

                Column {
                    Text(strings.tafsirEditionLabel, style = MaterialTheme.typography.labelMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = { tafsirMenu = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (isArabicUi) currentTafsir.nameAr else currentTafsir.nameEn)
                    }
                    DropdownMenu(
                        expanded = tafsirMenu,
                        onDismissRequest = { tafsirMenu = false }
                    ) {
                        QuranCatalog.tafsirEditions.forEach { ed ->
                            DropdownMenuItem(
                                text = { Text(if (isArabicUi) ed.nameAr else ed.nameEn) },
                                onClick = {
                                    onTafsirChange(ed.identifier)
                                    tafsirMenu = false
                                }
                            )
                        }
                    }
                }

                }
            }
            item(key = "settings_34") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                NoorSectionTitle(if (isArabicUi) "الصوت والتلاوة" else "Audio & recitation")
                val currentReciter = QuranCatalog.getReciter(settings.reciterEdition)

                Column {
                    Text(strings.reciterLabel, style = MaterialTheme.typography.labelMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = { showReciterSheet = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (isArabicUi) currentReciter.nameAr else currentReciter.nameEn,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                        )
                    }
                }

                }
            }
            item(key = "settings_35") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Auto scroll
                }
            }
            item(key = "settings_36") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.autoScrollLabel, style = MaterialTheme.typography.titleSmall)
                    Switch(
                        checked = settings.autoScrollAudio,
                        onCheckedChange = onAutoScrollChange,
                        modifier = Modifier.testTag("auto_scroll_switch")
                    )
                }

                }
            }
            item(key = "settings_37") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HorizontalDivider()

                }
            }
            item(key = "settings_38") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Sound Design (Page Turn, Gentle Click, Adhan)
                }
            }
            item(key = "settings_39") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = strings.soundsTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
                }
            }
            item(key = "settings_40") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.pageTurnSoundLabel, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    Switch(
                        checked = settings.pageTurnSoundEnabled,
                        onCheckedChange = onPageTurnSoundChange,
                        modifier = Modifier.testTag("page_turn_sound_switch")
                    )
                }
                }
            }
            item(key = "settings_41") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.buttonClickSoundLabel, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    Switch(
                        checked = settings.buttonClickSoundEnabled,
                        onCheckedChange = onButtonClickSoundChange,
                        modifier = Modifier.testTag("button_click_sound_switch")
                    )
                }
                }
            }
            item(key = "settings_42") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.adhanSoundLabel, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    Switch(
                        checked = settings.adhanSoundEnabled,
                        onCheckedChange = onAdhanSoundChange,
                        modifier = Modifier.testTag("adhan_sound_switch")
                    )
                }
                if (settings.adhanSoundEnabled) {
                    AdhanVoicePicker(
                        selectedVoiceId = settings.adhanVoiceId,
                        isArabicUi = isArabicUi,
                        onVoiceSelected = onAdhanVoiceChange
                    )
                    // Battery managers (Tecno/HiOS etc.) can kill
                    // background playback; let the user exempt the app
                    // so the full adhan always completes.
                    val batteryCtx = LocalContext.current
                    TextButton(onClick = {
                        runCatching {
                            val pm = batteryCtx.getSystemService(
                                android.content.Context.POWER_SERVICE
                            ) as android.os.PowerManager
                            if (!pm.isIgnoringBatteryOptimizations(batteryCtx.packageName)) {
                                batteryCtx.startActivity(
                                    android.content.Intent(
                                        android.provider.Settings
                                            .ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                                        android.net.Uri.parse("package:" + batteryCtx.packageName)
                                    )
                                )
                            }
                        }
                    }) {
                        Text(
                            if (isArabicUi) "السماح بتشغيل الأذان كاملًا في الخلفية (استثناء من توفير البطارية)"
                            else "Allow the full adhan in the background (battery exemption)"
                        )
                    }

                    // --- Adhan setup checklist + diagnostics (2026-12-25) ---
                    run {
                        val ctx = LocalContext.current
                        var refresh by remember { mutableStateOf(0) }
                        val am = ctx.getSystemService(android.content.Context.ALARM_SERVICE) as android.app.AlarmManager
                        val nm = ctx.getSystemService(android.content.Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
                        val pm = ctx.getSystemService(android.content.Context.POWER_SERVICE) as android.os.PowerManager
                        val exactOk = android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.S || am.canScheduleExactAlarms()
                        val notifOk = nm.areNotificationsEnabled()
                        val batteryOk = pm.isIgnoringBatteryOptimizations(ctx.packageName)
                        val fsiOk = android.os.Build.VERSION.SDK_INT < 34 || nm.canUseFullScreenIntent()
                        @Composable fun row(ok: Boolean, labelAr: String, labelEn: String, action: () -> Unit) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text(if (ok) "✓" else "✗", color = if (ok) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error, fontWeight = FontWeight.ExtraBold)
                                Spacer(Modifier.size(8.dp))
                                Text(if (isArabicUi) labelAr else labelEn, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                if (!ok) TextButton(onClick = { action(); refresh++ }) {
                                    Text(if (isArabicUi) "إصلاح" else "Fix")
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            if (isArabicUi) "إعداد الأذان ليعمل والهاتف مغلق" else "Adhan setup so it sounds with the phone closed",
                            style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        // refresh read so rows re-check after returning from settings
                        @Suppress("UNUSED_EXPRESSION") refresh
                        row(exactOk, "إذن المنبهات الدقيقة", "Exact alarm permission") {
                            runCatching {
                                ctx.startActivity(android.content.Intent(
                                    android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                    android.net.Uri.parse("package:" + ctx.packageName)))
                            }
                        }
                        row(notifOk, "إذن الإشعارات", "Notifications permission") {
                            runCatching {
                                ctx.startActivity(android.content.Intent(
                                    android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                    .putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, ctx.packageName))
                            }
                        }
                        row(batteryOk, "استثناء من توفير البطارية", "Battery optimization exemption") {
                            runCatching {
                                ctx.startActivity(android.content.Intent(
                                    android.provider.Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                                    android.net.Uri.parse("package:" + ctx.packageName)))
                            }
                        }
                        row(fsiOk, "إذن الشاشة الكاملة عند الأذان", "Full-screen intent permission") {
                            runCatching {
                                ctx.startActivity(android.content.Intent(
                                    "android.settings.MANAGE_APP_USE_FULL_SCREEN_INTENT",
                                    android.net.Uri.parse("package:" + ctx.packageName)))
                            }
                        }
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                if (isArabicUi) "وضع حماية الأذان (يبقي التطبيق حيًا حتى يؤذن في وقته)"
                                else "Adhan protection mode (keeps the app alive so it sounds on time)",
                                style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f)
                            )
                            Switch(
                                checked = com.example.prayer.PrayerAlarmStore.keepAliveEnabled(ctx),
                                onCheckedChange = { on ->
                                    com.example.prayer.PrayerAlarmStore.setKeepAliveEnabled(ctx, on); refresh++
                                },
                                modifier = Modifier.testTag("adhan_keepalive_switch")
                            )
                        }
                        TextButton(onClick = {
                            com.example.prayer.AdhanSetupIntents.openAutostart(ctx); refresh++
                        }) {
                            Text(if (isArabicUi) "فتح إدارة التشغيل التلقائي في Phone Master — فعّل نور القرآن هناك" else "Open Phone Master Auto-start management — enable Noor Quran there")
                        }
                        TextButton(onClick = {
                            com.example.prayer.AdhanSetupIntents.openBatteryLab(ctx); refresh++
                        }) {
                            Text(if (isArabicUi) "فتح مختبر البطارية (Battery Lab) — أوقف إدارة توفير الطاقة عن نور القرآن" else "Open Battery Lab — turn off power saving management for Noor Quran")
                        }
                        Text(
                            if (isArabicUi) com.example.prayer.AdhanSetupIntents.stepsAr()
                            else com.example.prayer.AdhanSetupIntents.stepsEn(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.testTag("adhan_setup_steps")
                        )
                        OutlinedButton(
                            onClick = { com.example.prayer.AdhanScheduler.scheduleTestInOneMinute(ctx); refresh++ },
                            modifier = Modifier.fillMaxWidth().testTag("adhan_test_1min")
                        ) {
                            Text(if (isArabicUi) "اختبار الأذان بعد دقيقة — أغلق الشاشة وانتظر" else "Test adhan in 1 minute — lock the screen and wait")
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            com.example.prayer.AdhanDiagnostics.summary(ctx, isArabicUi),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.testTag("adhan_diagnostics")
                        )
                    }
                }
                }
            }
            item(key = "settings_43") {
                val ctx = LocalContext.current
                val scope = rememberCoroutineScope()
                var checking by remember { mutableStateOf(false) }
                var updateStatus by remember { mutableStateOf<String?>(null) }
                var versionTaps by remember { mutableStateOf(0) }
                NoorSectionTitle(if (isArabicUi) "حول التطبيق" else "About")
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isArabicUi) "تحديث التطبيق" else "App update",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = (if (isArabicUi) "النسخة الحالية: " else "Current version: ") +
                            com.example.update.AppUpdateChecker.currentVersionName(ctx),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.clickable {
                            versionTaps++
                            if (versionTaps >= 5) { versionTaps = 0; onOpenAdminPanel() }
                        }
                    )
                    OutlinedButton(
                        onClick = {
                            checking = true
                            updateStatus = null
                            scope.launch {
                                val update = com.example.update.AppUpdateChecker.check(ctx, force = true)
                                if (update != null) {
                                    updateStatus = if (isArabicUi)
                                        "توجد نسخة جديدة ${update.versionName} — جارٍ تنزيلها هنا…"
                                    else "Version ${update.versionName} available — downloading here…"
                                    runCatching {
                                        com.example.update.AppUpdateChecker.downloadApk(ctx, update) { pr ->
                                            updateStatus = (if (isArabicUi) "جارٍ تنزيل التحديث… " else "Downloading update… ") +
                                                (pr.fraction?.let { (it * 100).toInt().toString() + "%" } ?: "")
                                        }
                                    }.onSuccess { file ->
                                        when (com.example.update.AppUpdateChecker.installApk(ctx, file)) {
                                            com.example.update.AppUpdateChecker.InstallResult.NEED_PERMISSION ->
                                                updateStatus = if (isArabicUi) "اسمح بالتثبيت من الإعدادات ثم اضغط مجددًا" else "Allow installs in settings, then tap again"
                                            com.example.update.AppUpdateChecker.InstallResult.STARTED ->
                                                updateStatus = if (isArabicUi) "اكتمل التنزيل ✅ جارٍ التثبيت" else "Downloaded ✅ installing"
                                            com.example.update.AppUpdateChecker.InstallResult.FAILED ->
                                                updateStatus = if (isArabicUi) "تعذّر بدء التثبيت" else "Could not start install"
                                        }
                                    }.onFailure {
                                        updateStatus = if (isArabicUi) "فشل التنزيل، تحقق من الاتصال وحاول مجددًا" else "Download failed, check connection and retry"
                                    }
                                    checking = false
                                } else {
                                    checking = false
                                    updateStatus = if (isArabicUi)
                                        "أنت على أحدث إصدار ✅" else "You are on the latest version ✅"
                                }
                            }
                        },
                        enabled = !checking,
                        modifier = Modifier.fillMaxWidth().testTag("check_update_button")
                    ) {
                        Text(
                            when {
                                checking -> if (isArabicUi) "يتحقق…" else "Checking…"
                                else -> if (isArabicUi) "التحقق من التحديثات" else "Check for updates"
                            }
                        )
                    }
                    updateStatus?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                    if (remoteUpdateMessage.isNotBlank()) {
                        Text(
                            text = remoteUpdateMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (remoteUpdateLink.isNotBlank()) {
                        TextButton(onClick = {
                            runCatching {
                                ctx.startActivity(
                                    android.content.Intent(
                                        android.content.Intent.ACTION_VIEW,
                                        android.net.Uri.parse(remoteUpdateLink)
                                    )
                                )
                            }
                        }) {
                            Text(if (isArabicUi) "رابط التحديث" else "Update link")
                        }
                    }
                    // No visible admin entry: normal users must not see it.
                    // Owner opens it by tapping the current-version line
                    // above five times, then signs in with his Gmail.
                }
            }
        }
        }
        }
    }
    if (showReciterSheet) {
        com.example.ui.components.ReciterPickerSheet(
            selectedReciterId = settings.reciterEdition,
            isArabicUi = isArabicUi,
            strings = strings,
            onSelectReciter = onReciterChange,
            onDismiss = { showReciterSheet = false }
        )
    }
}
