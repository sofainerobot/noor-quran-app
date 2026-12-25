package com.example.ui.screens

import com.example.ui.components.RegisterScrollToTop

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.UserSettings
import com.example.model.BookmarkItem
import com.example.model.DownloadedAudioInfo
import com.example.model.QuranCatalog
import com.example.model.ThematicCatalog
import com.example.ui.components.PremiumButton
import com.example.ui.components.PremiumButtonStyle
import com.example.ui.components.PremiumGradientCard
import com.example.ui.components.PremiumSectionHeader
import com.example.ui.components.RubElHizbBadge
import com.example.ui.components.ShimmerListSkeleton
import com.example.ui.components.rememberVoiceSearchLauncher
import com.example.ui.state.AppStrings
import com.example.ui.state.ExploreUiState
import com.example.ui.state.LibraryUiState
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CairoFontFamily
import com.example.ui.components.NoorChip
import com.example.ui.components.NoorDivider
import com.example.ui.components.NoorEmptyState
import com.example.ui.components.NoorHero
import com.example.ui.components.NoorListRow
import com.example.ui.components.NoorPalette
import com.example.ui.components.NoorProgressRing
import com.example.ui.components.NoorScreenHeader
import com.example.ui.components.NoorSectionTitle
import com.example.model.AdhkarData
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.foundation.background

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LibraryScreen(
    settings: UserSettings,
    exploreState: ExploreUiState,
    bookmarks: List<BookmarkItem>,
    downloadedSurahs: Set<Int>,
    downloadedAudio: List<DownloadedAudioInfo>,
    libraryState: LibraryUiState,
    strings: AppStrings,
    isArabicUi: Boolean,
    onQueryChange: (String) -> Unit,
    onVoiceSearchQuery: (String) -> Unit,
    onSearchSubmit: () -> Unit,
    onOpenVerse: (surahNumber: Int, ayahNumber: Int) -> Unit,
    onSaveBookmarkNote: (BookmarkItem, String) -> Unit,
    onDeleteBookmark: (Long) -> Unit,
    onDownloadSurahText: (Int) -> Unit,
    onRemoveOfflineSurahText: (Int) -> Unit,
    onDownloadJuzAmma: () -> Unit,
    onClearAllDownloads: () -> Unit,
    onDownloadSurahAudio: (reciterId: String, surahNumber: Int) -> Unit,
    onDeleteSurahAudio: (reciterId: String, surahNumber: Int) -> Unit,
    onReciterSelected: (String) -> Unit,
    onDownloadEverything: () -> Unit = {},
    onCancelDownloadEverything: () -> Unit = {},
    onClearSearchHistory: () -> Unit = {},
    onToggleFavoriteDhikr: (String) -> Unit = {},
    scrollToTopBus: com.example.ui.components.ScrollToTopBus? = null,
    modifier: Modifier = Modifier
) {
    val launchVoiceSearch = rememberVoiceSearchLauncher(
        isArabicUi = isArabicUi,
        promptHint = strings.voiceSearchHint,
        onResult = onVoiceSearchQuery
    )
    var selectedSubTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Search, 1 = Bookmarks, 2 = Downloads
    var downloadsMode by rememberSaveable { mutableIntStateOf(0) } // 0 = Offline Audio, 1 = Offline Text
    var editingBookmark by remember { mutableStateOf<BookmarkItem?>(null) }
    var audioReciterMenu by remember { mutableStateOf(false) }

    val selectedReciter = QuranCatalog.getReciter(settings.reciterEdition)
    val downloadedAudioMap = remember(downloadedAudio, selectedReciter.identifier) {
        downloadedAudio.filter { it.reciterId == selectedReciter.identifier }
            .associateBy { it.surahNumber }
    }
    val totalAudioBytes = remember(downloadedAudio) { downloadedAudio.sumOf { it.sizeBytes } }
    val jumpTarget = remember(exploreState.query) { QuranCatalog.parseJumpToAyah(exploreState.query) }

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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                NoorScreenHeader(if (isArabicUi) "المكتبة" else "Library",
                    if (isArabicUi) "بحثك ومحفوظاتك وتحميلاتك في مكان واحد" else "Search, saved verses and downloads in one place", isArabicUi)
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NoorChip(strings.searchQuranTitle, selectedSubTab == 0, { selectedSubTab = 0 }, Modifier.weight(1f).testTag("library_tab_search"), Icons.Filled.Search)
                    NoorChip(strings.bookmarksTitle, selectedSubTab == 1, { selectedSubTab = 1 }, Modifier.weight(1f).testTag("library_tab_bookmarks"), Icons.Filled.Bookmark)
                    NoorChip(if (isArabicUi) "التحميلات" else "Downloads", selectedSubTab == 2, { selectedSubTab = 2 }, Modifier.weight(1f).testTag("library_tab_downloads"), Icons.Filled.Download)
                }
            }
            item {
                PrimaryTabRow(
                    selectedTabIndex = selectedSubTab,
                    containerColor = Color.Transparent,
                    modifier = Modifier.height(0.dp).clipToBounds()
                ) {
                    Tab(
                        selected = selectedSubTab == 0,
                        onClick = { selectedSubTab = 0 },
                        text = {
                            Text(
                                text = strings.searchQuranTitle,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        modifier = Modifier.testTag("library_tab_search")
                    )
                    Tab(
                        selected = selectedSubTab == 1,
                        onClick = { selectedSubTab = 1 },
                        text = {
                            Text(
                                text = strings.bookmarksTitle,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        modifier = Modifier.testTag("library_tab_bookmarks")
                    )
                    Tab(
                        selected = selectedSubTab == 2,
                        onClick = { selectedSubTab = 2 },
                        text = {
                            Text(
                                text = if (isArabicUi) "التحميلات" else "Downloads",
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        modifier = Modifier.testTag("library_tab_downloads")
                    )
                }
            }

            when (selectedSubTab) {
                0 -> {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = exploreState.query,
                                onValueChange = onQueryChange,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("quran_search_field"),
                                placeholder = { Text(strings.searchQuranPlaceholder) },
                                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                                trailingIcon = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (exploreState.query.isNotEmpty()) {
                                            IconButton(onClick = { onQueryChange("") }) {
                                                Icon(Icons.Filled.Clear, contentDescription = "Clear")
                                            }
                                        }
                                        IconButton(
                                            onClick = launchVoiceSearch,
                                            modifier = Modifier.testTag("library_voice_search_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Mic,
                                                contentDescription = strings.voiceSearchHint,
                                                tint = MaterialTheme.colorScheme.secondary
                                            )
                                        }
                                        IconButton(
                                            onClick = onSearchSubmit,
                                            modifier = Modifier.testTag("quran_search_submit")
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                                contentDescription = strings.searchQuranTitle,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(onSearch = { onSearchSubmit() }),
                                shape = RoundedCornerShape(999.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    focusedBorderColor = MaterialTheme.colorScheme.secondary,
                                    unfocusedBorderColor = Color.Transparent
                                )
                            )

                            jumpTarget?.let { (surahNum, ayahNum) ->
                                val surahMeta = QuranCatalog.getSurah(surahNum)
                                PremiumGradientCard(
                                    isHighlighted = true,
                                    onClick = { onOpenVerse(surahNum, ayahNum) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("library_jump_ayah_card")
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = strings.jumpToAyahLabel,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                            Text(
                                                text = if (isArabicUi) {
                                                    "سورة ${surahMeta.nameArabic} • آية ${QuranCatalog.toArabicDigits(ayahNum)}"
                                                } else {
                                                    "${surahMeta.nameEnglish} ($surahNum:$ayahNum)"
                                                },
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold, color = Color.White
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        PremiumButton(
                                            text = strings.readNow,
                                            style = PremiumButtonStyle.GOLD_HIGHLIGHT,
                                            onClick = { onOpenVerse(surahNum, ayahNum) }
                                        )
                                    }
                                }
                            }

                            if (settings.searchHistory.isNotEmpty() && exploreState.query.isEmpty()) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    NoorSectionTitle(if (isArabicUi) "عمليات بحث سابقة" else "Recent searches")
                                    Text(if (isArabicUi) "مسح" else "Clear", color = MaterialTheme.colorScheme.error, maxLines = 1, softWrap = false,
                                        style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold,
                                        modifier = Modifier.clickable { onClearSearchHistory() }.padding(8.dp))
                                }
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    settings.searchHistory.forEach { q ->
                                        NoorChip(q, false, { onQueryChange(q); onSearchSubmit() }, icon = Icons.Filled.History)
                                    }
                                }
                            }
                            // Quick Ayah shortcuts
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val shortcuts = listOf(
                                    Triple(2, 255, if (isArabicUi) "آية الكرسي ٢:٢٥٥" else "Ayat al-Kursi 2:255"),
                                    Triple(2, 286, if (isArabicUi) "خواتيم البقرة ٢:٢٨٦" else "2:286"),
                                    Triple(18, 1, if (isArabicUi) "سورة الكهف ١٨:١" else "Al-Kahf 18:1"),
                                    Triple(36, 1, if (isArabicUi) "سورة يس ٣٦:١" else "Ya-Sin 36:1"),
                                    Triple(67, 1, if (isArabicUi) "سورة الملك ٦٧:١" else "Al-Mulk 67:1")
                                )
                                shortcuts.forEach { (s, a, label) ->
NoorChip(label, false, { onOpenVerse(s, a) })
                                }
                            }
                        }
                    }

                    if (exploreState.isSearching) {
                        item {
                            ShimmerListSkeleton(itemCount = 4)
                        }
                    } else if (exploreState.searchError != null) {
                        item {
                            Text(
                                text = exploreState.searchError,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    } else if (exploreState.results.isNotEmpty()) {
                        items(exploreState.results, key = { "${it.surahNumber}:${it.ayahNumber}" }) { hit ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenVerse(hit.surahNumber, hit.ayahNumber) }
                                    .testTag("search_hit_${hit.surahNumber}_${hit.ayahNumber}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = if (isArabicUi) {
                                            "سورة ${hit.surahNameArabic} • آية ${QuranCatalog.toArabicDigits(hit.ayahNumber)}"
                                        } else {
                                            "${hit.surahNameEnglish} • ${hit.surahNumber}:${hit.ayahNumber}"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    CompositionLocalProvider(
                                        LocalLayoutDirection provides if (hit.isArabicMatch) LayoutDirection.Rtl else LayoutDirection.Ltr
                                    ) {
                                        Text(
                                            text = hit.matchedText,
                                            fontFamily = if (hit.isArabicMatch) AmiriFontFamily else null,
                                            fontSize = if (hit.isArabicMatch) 20.sp else 15.sp,
                                            lineHeight = if (hit.isArabicMatch) 34.sp else 22.sp,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        // Thematic Quran Verses directory when idle
                        item {
NoorSectionTitle(if (isArabicUi) "آيات مختارة حسب الموضوع" else "Curated Quran Topics")
                        }
                        items(ThematicCatalog.topics, key = { it.id }) { topic ->
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = if (isArabicUi) topic.titleAr else topic.titleEn,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = if (isArabicUi) topic.subtitleAr else topic.subtitleEn,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    topic.verses.forEach { v ->
                                        Surface(
                                            onClick = { onOpenVerse(v.surahNumber, v.ayahNumber) },
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(10.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = "${if (isArabicUi) v.titleAr else v.titleEn} (${v.surahNumber}:${v.ayahNumber})",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Text(
                                                    text = v.arabicSnippet,
                                                    fontFamily = AmiriFontFamily,
                                                    fontSize = 18.sp,
                                                    lineHeight = 30.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    if (settings.recentSurahs.isNotEmpty()) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                NoorSectionTitle(if (isArabicUi) "تابعت مؤخراً" else "Recently read")
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    settings.recentSurahs.forEach { num ->
                                        val meta = QuranCatalog.getSurah(num)
                                        NoorChip(if (isArabicUi) meta.nameArabic else meta.nameEnglish, false, { onOpenVerse(num, 1) }, icon = Icons.Filled.History)
                                    }
                                }
                            }
                        }
                    }
                    val favoriteAdhkar = AdhkarData.items.filter { it.id in settings.favoriteAdhkarIds }
                    if (favoriteAdhkar.isNotEmpty()) {
                        item { NoorSectionTitle(if (isArabicUi) "أذكارك المفضلة" else "Favorite adhkar") }
                        items(favoriteAdhkar, key = { "fav_" + it.id }) { dhikr ->
                            NoorListRow(
                                title = dhikr.textArabic.take(60),
                                subtitle = if (isArabicUi) dhikr.category.titleAr else dhikr.category.titleEn,
                                icon = Icons.Filled.Favorite,
                                trailing = {
                                    IconButton(onClick = { onToggleFavoriteDhikr(dhikr.id) }, modifier = Modifier.size(48.dp)) {
                                        Icon(Icons.Filled.DeleteOutline, "Remove", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            )
                        }
                    }
                    item { NoorSectionTitle(strings.bookmarksTitle, if (isArabicUi) "${bookmarks.size} آية محفوظة" else "${bookmarks.size} saved verses") }
                    if (bookmarks.isEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(22.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_empty_bookmarks),
                                        contentDescription = strings.noBookmarksTitle,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(170.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                    )
                                    Text(
                                        text = strings.noBookmarksTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontFamily = if (isArabicUi) CairoFontFamily else null,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = strings.noBookmarksSubtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    } else {
                        items(bookmarks, key = { it.id }) { bm ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { onOpenVerse(bm.surahNumber, bm.ayahNumber) }
                                    .testTag("bookmark_card_${bm.surahNumber}_${bm.ayahNumber}"),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Filled.Bookmark,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (isArabicUi) {
                                                    "${bm.surahNameArabic} • آية ${QuranCatalog.toArabicDigits(bm.ayahNumber)}"
                                                } else {
                                                    "${bm.surahNameEnglish} ${bm.surahNumber}:${bm.ayahNumber}"
                                                },
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                        Row {
                                            IconButton(
                                                onClick = { editingBookmark = bm },
                                                modifier = Modifier.testTag("bookmark_edit_note_${bm.id}")
                                            ) {
                                                Icon(Icons.Filled.EditNote, contentDescription = strings.saveNote)
                                            }
                                            IconButton(
                                                onClick = { onDeleteBookmark(bm.id) },
                                                modifier = Modifier.testTag("bookmark_delete_${bm.id}")
                                            ) {
                                                Icon(
                                                    Icons.Filled.DeleteOutline,
                                                    contentDescription = "Delete",
                                                    tint = MaterialTheme.colorScheme.error
                                                )
                                            }
                                        }
                                    }

                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                        Text(
                                            text = bm.arabicPreview,
                                            fontFamily = AmiriFontFamily,
                                            fontSize = 21.sp,
                                            lineHeight = 35.sp,
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }

                                    if (bm.note.isNotBlank()) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                                        ) {
                                            Text(
                                                text = bm.note,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(10.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                else -> {
                    item {
                        PremiumGradientCard(modifier = Modifier.fillMaxWidth().testTag("download_all_card")) {
                            val prog = libraryState.downloadAllProgress
                            Text(
                                if (isArabicUi) "تحميل الكل للعمل دون اتصال" else "Download everything for offline use",
                                style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold,
                                color = NoorPalette.Champagne
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                if (isArabicUi) "بضغطة واحدة: صوت السور الـ114 بصوت القارئ المختار، ونصوص السور كاملة، وأصوات الأذان كلها. بعدها يعمل التطبيق دون إنترنت. ويمكنك أيضًا تحميل كل سورة على حدة من القائمة أسفل."
                                else "One tap: all 114 surah audios for the selected reciter, all surah texts, and every adhan voice. The app then works fully offline. Per-surah downloads remain below.",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                if (isArabicUi) "المساحة المستخدمة الآن: ${QuranCatalog.formatFileSize(totalAudioBytes)} • المحمّلة: ${downloadedAudio.size}/114 سورة صوتية"
                                else "Storage used now: ${QuranCatalog.formatFileSize(totalAudioBytes)} • Downloaded: ${downloadedAudio.size}/114 audio surahs",
                                style = MaterialTheme.typography.labelMedium, color = NoorPalette.Champagne
                            )
                            if (libraryState.isDownloadingAll && prog != null) {
                                Spacer(Modifier.height(10.dp))
                                LinearProgressIndicator(
                                    progress = { if (prog.second == 0) 0f else prog.first.toFloat() / prog.second },
                                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                                    color = NoorPalette.Champagne, trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    if (isArabicUi) "جارٍ التحميل… ${prog.first} من ${prog.second}" else "Downloading… ${prog.first} of ${prog.second}",
                                    style = MaterialTheme.typography.labelMedium
                                )
                                Spacer(Modifier.height(10.dp))
                                PremiumButton(
                                    text = if (isArabicUi) "إلغاء التحميل" else "Cancel download",
                                    icon = Icons.Filled.Close,
                                    style = PremiumButtonStyle.OUTLINED_GLASS,
                                    onClick = onCancelDownloadEverything,
                                    modifier = Modifier.fillMaxWidth().testTag("download_all_cancel")
                                )
                            } else {
                                Spacer(Modifier.height(10.dp))
                                PremiumButton(
                                    text = if (isArabicUi) "تحميل الكل الآن" else "Download everything now",
                                    icon = Icons.Filled.CloudDownload,
                                    style = PremiumButtonStyle.GOLD_HIGHLIGHT,
                                    onClick = onDownloadEverything,
                                    modifier = Modifier.fillMaxWidth().testTag("download_all_button")
                                )
                            }
                            libraryState.statusMessage?.let { msg ->
                                val friendly = when {
                                    msg == "download_all_done" -> if (isArabicUi) "اكتمل تحميل الكل، التطبيق جاهز دون اتصال" else "All downloaded, ready offline"
                                    msg == "download_all_cancelled" -> if (isArabicUi) "أُلغي التحميل، ما تم تحميله يبقى محفوظًا" else "Cancelled; downloaded items are kept"
                                    msg.startsWith("download_all_partial:") -> if (isArabicUi) "اكتمل مع تعذر تحميل بعض العناصر، أعد المحاولة لاحقًا" else "Finished with some failures; retry later"
                                    else -> null
                                }
                                if (friendly != null) {
                                    Spacer(Modifier.height(8.dp))
                                    Text(friendly, style = MaterialTheme.typography.labelMedium, color = NoorPalette.Champagne)
                                }
                            }
                            if (downloadedAudio.isNotEmpty()) {
                                Spacer(Modifier.height(10.dp))
                                PremiumButton(
                                    text = if (isArabicUi) "حذف كل التحميلات" else "Delete all downloads",
                                    icon = Icons.Filled.Delete,
                                    style = PremiumButtonStyle.OUTLINED_GLASS,
                                    onClick = onClearAllDownloads,
                                    modifier = Modifier.fillMaxWidth().testTag("download_all_delete")
                                )
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            NoorChip(strings.offlineAudioTitle, downloadsMode == 0, { downloadsMode = 0 }, Modifier.weight(1f).testTag("downloads_audio_chip"), Icons.Filled.Headphones)
                            NoorChip(strings.offlineTextTitle, downloadsMode == 1, { downloadsMode = 1 }, Modifier.weight(1f).testTag("downloads_text_chip"), Icons.Filled.CloudDownload)
                        }
                    }

                    libraryState.statusMessage?.let { msg ->
                        item {
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }

                    if (downloadsMode == 0) {
                        // Offline Audio Downloads
                        item {
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                        NoorProgressRing(
                                            if (downloadedAudio.isEmpty()) 0f else (downloadedAudio.size / 114f).coerceIn(0f, 1f),
                                            Modifier.size(72.dp)) {
                                            Text("${downloadedAudio.size}", fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                                        }
                                        Spacer(Modifier.width(14.dp))
                                        Column(Modifier.weight(1f)) {
                                            Text(if (isArabicUi) "مكتبتك دون اتصال" else "Your offline library", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                                            Text(if (isArabicUi) "${downloadedAudio.size} سورة صوتية • ${downloadedSurahs.size} سورة نصية"
                                                 else "${downloadedAudio.size} audio surahs • ${downloadedSurahs.size} text surahs",
                                                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = strings.reciterLabel,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = if (isArabicUi) {
                                                "المساحة المستخدمة: ${QuranCatalog.formatFileSize(totalAudioBytes)}"
                                            } else {
                                                "Saved audio: ${QuranCatalog.formatFileSize(totalAudioBytes)}"
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    PremiumButton(
                                        text = if (isArabicUi) {
                                            "${selectedReciter.nameAr} • ${selectedReciter.kbps} kbps"
                                        } else {
                                            "${selectedReciter.nameEn} • ${selectedReciter.kbps} kbps"
                                        },
                                        icon = Icons.Filled.Headphones,
                                        style = PremiumButtonStyle.OUTLINED_GLASS,
                                        onClick = { audioReciterMenu = true },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    if (audioReciterMenu) {
                                        com.example.ui.components.ReciterPickerSheet(
                                            selectedReciterId = selectedReciter.identifier,
                                            isArabicUi = isArabicUi,
                                            strings = strings,
                                            onSelectReciter = onReciterSelected,
                                            onDismiss = { audioReciterMenu = false }
                                        )
                                    }
                                }
                            }
                        }

                        items(QuranCatalog.surahs, key = { "audio_${it.number}" }, contentType = { "surah_audio_row" }) { surah ->
                            val downloadedInfo = downloadedAudioMap[surah.number]
                            val audioKey = "${selectedReciter.identifier}:${surah.number}"
                            val isDownloadingThis = libraryState.downloadingAudioKey == audioKey
                            val estBytes = QuranCatalog.estimatedSurahSizeBytes(surah.number, selectedReciter.identifier)

                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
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
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = if (downloadedInfo != null) {
                                                    if (isArabicUi) {
                                                        "محملة أوفلاين • ${QuranCatalog.formatFileSize(downloadedInfo.sizeBytes)}"
                                                    } else {
                                                        "Downloaded • ${QuranCatalog.formatFileSize(downloadedInfo.sizeBytes)}"
                                                    }
                                                } else {
                                                    if (isArabicUi) {
                                                        "${surah.ayahCount} آية • الحجم التقديري ${QuranCatalog.formatFileSize(estBytes)}"
                                                    } else {
                                                        "${surah.ayahCount} ayahs • Est. ${QuranCatalog.formatFileSize(estBytes)}"
                                                    }
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (downloadedInfo != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        if (isDownloadingThis) {
                                            CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                                        } else if (downloadedInfo != null) {
                                            IconButton(
                                                onClick = { onDeleteSurahAudio(selectedReciter.identifier, surah.number) },
                                                modifier = Modifier.testTag("delete_audio_${surah.number}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.DeleteOutline,
                                                    contentDescription = "Delete offline audio",
                                                    tint = MaterialTheme.colorScheme.error
                                                )
                                            }
                                        } else {
                                            IconButton(
                                                onClick = { onDownloadSurahAudio(selectedReciter.identifier, surah.number) },
                                                modifier = Modifier.testTag("download_audio_${surah.number}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Download,
                                                    contentDescription = "Download audio",
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                    }

                                    if (isDownloadingThis && libraryState.audioDownloadProgress != null) {
                                        val (done, total) = libraryState.audioDownloadProgress
                                        val ratio = if (total > 0) done.toFloat() / total.toFloat() else 0f
                                        LinearProgressIndicator(
                                            progress = { ratio.coerceIn(0f, 1f) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(4.dp)
                                        )
                                        Text(
                                            text = if (isArabicUi) "جاري التحميل: $done / $total آية" else "Downloading: $done / $total ayahs",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        // Offline Text Surahs
                        item {
                            PremiumGradientCard(isHighlighted = true) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    PremiumButton(
                                        text = strings.downloadJuzAmma,
                                        icon = Icons.Filled.CloudDownload,
                                        style = PremiumButtonStyle.EMERALD_PRIMARY,
                                        enabled = !libraryState.isDownloadingBatch,
                                        isLoading = libraryState.isDownloadingBatch,
                                        onClick = onDownloadJuzAmma,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("download_juz_amma_button")
                                    )

                                    if (downloadedSurahs.isNotEmpty()) {
                                        PremiumButton(
                                            text = strings.clearCache,
                                            style = PremiumButtonStyle.OUTLINED_GLASS,
                                            onClick = onClearAllDownloads,
                                            modifier = Modifier.testTag("clear_downloads_button")
                                        )
                                    }
                                }
                            }
                        }

                        items(QuranCatalog.surahs, key = { "text_${it.number}" }, contentType = { "surah_text_row" }) { surah ->
                            val isDownloaded = surah.number in downloadedSurahs
                            val isDownloadingThis = libraryState.downloadingTextSurah == surah.number

                            PremiumGradientCard(
                                onClick = { onOpenVerse(surah.number, 1) },
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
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
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "${surah.ayahCount} ${strings.ayahsLabel}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (isDownloadingThis) {
                                        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                                    } else if (isDownloaded) {
                                        IconButton(
                                            onClick = { onRemoveOfflineSurahText(surah.number) },
                                            modifier = Modifier.testTag("remove_offline_${surah.number}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.CloudDone,
                                                contentDescription = strings.downloadedBadge,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    } else {
                                        IconButton(
                                            onClick = { onDownloadSurahText(surah.number) },
                                            modifier = Modifier.testTag("download_surah_${surah.number}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.CloudDownload,
                                                contentDescription = "Download",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(88.dp)) }
        }
    }

    editingBookmark?.let { bm ->
        var noteText by remember(bm.id) { mutableStateOf(bm.note) }
        AlertDialog(
            onDismissRequest = { editingBookmark = null },
            title = { Text("${bm.surahNameEnglish} ${bm.surahNumber}:${bm.ayahNumber}") },
            text = {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    placeholder = { Text(strings.addNoteHint) },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                PremiumButton(
                    text = strings.saveNote,
                    style = PremiumButtonStyle.EMERALD_PRIMARY,
                    onClick = {
                        onSaveBookmarkNote(bm, noteText.trim())
                        editingBookmark = null
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { editingBookmark = null }) {
                    Text(strings.close)
                }
            }
        )
    }
}
