package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.QuranCatalog
import com.example.model.ReciterAudioMode
import com.example.model.ReciterEdition
import com.example.ui.state.AppStrings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReciterPickerSheet(
    selectedReciterId: String,
    isArabicUi: Boolean,
    strings: AppStrings,
    onSelectReciter: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val allReciters = QuranCatalog.reciters
    var query by remember { mutableStateOf("") }
    // 0 = All, 1 = Ayah-by-Ayah, 2 = Full Surah, 3 = Warsh/Qalun/Other Rewayat
    var filterTab by remember { mutableIntStateOf(0) }

    // Built lazily on first search keystroke, never on sheet open:
    // normalizing 170+ names up front delayed the sheet appearing.
    val reciterIndex = remember(allReciters, query.isNotEmpty()) {
        if (query.isEmpty()) emptyList() else allReciters.map {
            com.example.model.SearchNormalize.indexText(it.nameAr, it.nameEn, it.rewayaAr, it.rewayaEn, it.style)
        }
    }
    val filtered = remember(allReciters, query, filterTab) {
        val q = query.trim()
        allReciters.filterIndexed { idx, r ->
            val modeMatch = when (filterTab) {
                1 -> r.audioMode == ReciterAudioMode.AYAH_BY_AYAH
                2 -> r.audioMode == ReciterAudioMode.FULL_SURAH
                3 -> !r.rewayaEn.contains("Hafs", ignoreCase = true)
                else -> true
            }
            if (!modeMatch) return@filterIndexed false
            if (q.isEmpty()) return@filterIndexed true
            reciterIndex.getOrNull(idx)?.let { com.example.model.SearchNormalize.matchesNormalized(q, it) } ?: true
        }
    }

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
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Headphones,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = strings.reciterLabel,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = if (isArabicUi) "${filtered.size} قارئ" else "${filtered.size} reciters",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
                TextButton(onClick = onDismiss) {
                    Text(if (isArabicUi) "إغلاق" else "Close")
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Filled.Clear, contentDescription = "Clear")
                        }
                    }
                },
                placeholder = {
                    Text(
                        text = if (isArabicUi) "ابحث عن أي قارئ بالعربية أو الإنجليزية..." else "Search 100+ reciters (Arabic / English)...",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reciter_search_input")
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clipToBounds()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val tabs = if (isArabicUi) {
                    listOf("الكل (${allReciters.size})", "آية بآية", "سورة كاملة", "روايات أخرى")
                } else {
                    listOf("All (${allReciters.size})", "Ayah-by-Ayah", "Full Surah", "Other Riwayat")
                }
                tabs.forEachIndexed { idx, label ->
                    FilterChip(
                        selected = filterTab == idx,
                        onClick = { filterTab = idx },
                        label = { Text(label, maxLines = 1, softWrap = false) }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(
                    items = filtered,
                    key = { it.identifier },
                    contentType = { "reciter_row" }
                ) { reciter ->
                    ReciterRow(
                        reciter = reciter,
                        isSelected = reciter.identifier == selectedReciterId,
                        isArabicUi = isArabicUi,
                        onClick = {
                            onSelectReciter(reciter.identifier)
                            onDismiss()
                        }
                    )
                }
            }
        }
        }
    }
}

@Composable
private fun ReciterRow(
    reciter: ReciterEdition,
    isSelected: Boolean,
    isArabicUi: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("reciter_row_${reciter.identifier}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isArabicUi) reciter.nameAr else reciter.nameEn,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                val modeBadge = if (reciter.audioMode == ReciterAudioMode.FULL_SURAH) {
                    if (isArabicUi) "سورة كاملة متواصلة" else "Full Surah Continuous"
                } else {
                    if (isArabicUi) "تلاوة آية بآية" else "Ayah-by-Ayah"
                }
                val secondaryName = if (isArabicUi) reciter.nameEn else reciter.nameAr
                val rewaya = if (isArabicUi) reciter.rewayaAr else reciter.rewayaEn
                Text(
                    text = "$secondaryName • $modeBadge • $rewaya",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            if (isSelected) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Selected",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
