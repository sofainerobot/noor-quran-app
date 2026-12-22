package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.prayer.CityOption
import com.example.prayer.CountryOption
import com.example.prayer.DivisionOption
import com.example.prayer.LocationDataset
import com.example.prayer.PrayerLocationsCatalog
import com.example.ui.state.AppStrings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/**
 * Country -> division (wilaya / governorate / state / region, named per each
 * country's own system) -> municipality / city. Offline dataset split per
 * country, parsed in background only for the opened country.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerLocationPickerSheet(
    isArabicUi: Boolean,
    strings: AppStrings,
    onSelectCity: (CityOption) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var selectedCountry by remember { mutableStateOf<CountryOption?>(null) }
    var selectedDivision by remember { mutableStateOf<DivisionOption?>(null) }
    var query by remember { mutableStateOf("") }
    var counts by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var countryData by remember { mutableStateOf<LocationDataset.CountryData?>(null) }
    var loading by remember { mutableStateOf(false) }
    var searchResults by remember { mutableStateOf<List<CityOption>>(emptyList()) }
    var divisionResults by remember { mutableStateOf<List<DivisionOption>>(emptyList()) }
    var globalDivisionHits by remember { mutableStateOf<List<LocationDataset.DivisionHit>>(emptyList()) }
    var pendingDivisionCode by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        counts = LocationDataset.placeCounts(context)
        LocationDataset.divisionIndex(context)
    }

    LaunchedEffect(selectedCountry) {
        val country = selectedCountry
        countryData = null
        selectedDivision = null
        query = ""
        if (country != null) {
            loading = true
            val data = LocationDataset.loadCountry(context, country)
            countryData = data
            val pending = pendingDivisionCode
            if (pending != null) {
                selectedDivision = data.divisions.firstOrNull { it.code == pending }
                pendingDivisionCode = null
            }
            loading = false
        }
    }

    // Debounced background search: divisions first, then ranked places.
    // At the country step, divisions of ALL countries are searchable by name
    // (typing a wilaya name finds it directly).
    LaunchedEffect(query, countryData, selectedDivision, selectedCountry) {
        val q = LocationDataset.normalize(query)
        if (q.length < 2) {
            searchResults = emptyList(); divisionResults = emptyList(); globalDivisionHits = emptyList()
            return@LaunchedEffect
        }
        delay(150L)
        if (selectedCountry == null) {
            val index = LocationDataset.divisionIndex(context)
            globalDivisionHits = withContext(Dispatchers.Default) {
                LocationDataset.searchDivisions(index, q)
            }
            searchResults = emptyList(); divisionResults = emptyList()
        } else {
            val data = countryData ?: return@LaunchedEffect
            val (divs, places) = withContext(Dispatchers.Default) {
                val d = if (selectedDivision == null) LocationDataset.searchCountryDivisions(data, q) else emptyList()
                val pl = LocationDataset.searchPlaces(
                    data, q, selectedDivision?.code,
                    matchedDivisionCodes = d.map { it.code }.toSet()
                )
                d to pl
            }
            divisionResults = divs; searchResults = places; globalDivisionHits = emptyList()
        }
    }

    val filteredCountries = remember(query, selectedCountry) {
        if (selectedCountry != null) emptyList()
        else {
            val q = LocationDataset.cleanQuery(LocationDataset.normalize(query))
            if (q.isEmpty()) PrayerLocationsCatalog.countries
            else PrayerLocationsCatalog.countries.filter {
                LocationDataset.normalize(it.nameAr).contains(q) ||
                    LocationDataset.normalize(it.nameEn).contains(q) || it.code.lowercase() == q
            }
        }
    }

    val labels = selectedCountry?.let { LocationDataset.divisionLabels(it.code) }
    val divLabel = if (isArabicUi) labels?.get(0) ?: "" else labels?.get(2) ?: ""
    val placeLabel = if (isArabicUi) labels?.get(1) ?: "" else labels?.get(3) ?: ""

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
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)
                .statusBarsPadding().navigationBarsPadding()
                .padding(top = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                if (selectedCountry != null) {
                    IconButton(
                        onClick = {
                            if (selectedDivision != null) selectedDivision = null
                            else selectedCountry = null
                            query = ""
                        },
                        modifier = Modifier.testTag("prayer_picker_back")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                } else {
                    Icon(Icons.Filled.Public, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    Spacer(Modifier.width(8.dp))
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        text = when {
                            selectedCountry == null -> if (isArabicUi) "اختر الدولة" else "Choose country"
                            selectedDivision == null -> {
                                val c = selectedCountry!!
                                if (isArabicUi) "${c.flagEmoji} ${c.nameAr} — اختر $divLabel"
                                else "${c.flagEmoji} ${c.nameEn} — choose $divLabel"
                            }
                            else -> {
                                val d = selectedDivision!!
                                if (isArabicUi) "$divLabel ${d.nameAr} — اختر $placeLabel"
                                else "$divLabel ${d.nameEn} — choose $placeLabel"
                            }
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = when {
                            selectedCountry == null ->
                                if (isArabicUi) "${PrayerLocationsCatalog.countries.size} دولة" else "${PrayerLocationsCatalog.countries.size} countries"
                            countryData != null ->
                                if (isArabicUi) "${countryData!!.divisions.size} $divLabel · ${countryData!!.places.size} $placeLabel"
                                else "${countryData!!.divisions.size} ${divLabel}s · ${countryData!!.places.size} places"
                            else -> ""
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                if (loading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                TextButton(onClick = onDismiss) {
                    Text(if (isArabicUi) "إغلاق" else "Close")
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) IconButton(onClick = { query = "" }) {
                        Icon(Icons.Filled.Clear, contentDescription = "Clear")
                    }
                },
                placeholder = {
                    Text(
                        if (selectedCountry == null) {
                            if (isArabicUi) "ابحث عن دولة..." else "Search country..."
                        } else if (isArabicUi) "ابحث عن $placeLabel أو $divLabel (بالعربية أو الإنجليزية)..."
                        else "Search $placeLabel or $divLabel...",
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("prayer_location_search")
            )

            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f)
                    .testTag("prayer_picker_list"),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                when {
                    // STEP 1: countries
                    selectedCountry == null -> {
                        items(filteredCountries, key = { it.code }, contentType = { "row" }) { country ->
                            PickerRow(
                                title = if (isArabicUi) "${country.flagEmoji}  ${country.nameAr}" else "${country.flagEmoji}  ${country.nameEn}",
                                subtitle = if (isArabicUi) country.nameEn else country.nameAr,
                                trailing = counts[country.code]?.let {
                                    if (isArabicUi) "$it مكان" else "$it places"
                                } ?: "",
                                onClick = { selectedCountry = country }
                            )
                        }
                        if (query.trim().length >= 2) {
                            items(globalDivisionHits, key = { "hit_${it.countryCode}_${it.divisionCode}" }, contentType = { "row" }) { hit ->
                                val country = PrayerLocationsCatalog.countries.firstOrNull { it.code == hit.countryCode }
                                val hitLabels = LocationDataset.divisionLabels(hit.countryCode)
                                PickerRow(
                                    title = if (isArabicUi) "${hitLabels[0]} ${hit.nameAr}" else "${hitLabels[2]} ${hit.nameEn}",
                                    subtitle = if (isArabicUi) "${country?.flagEmoji ?: ""} ${country?.nameAr ?: hit.countryCode} · ${hit.nameEn}"
                                               else "${country?.flagEmoji ?: ""} ${country?.nameEn ?: hit.countryCode} · ${hit.nameAr}",
                                    trailing = "",
                                    onClick = {
                                        if (country != null) {
                                            pendingDivisionCode = hit.divisionCode
                                            selectedCountry = country
                                        }
                                    }
                                )
                            }
                            if (filteredCountries.isEmpty() && globalDivisionHits.isEmpty()) {
                                item(key = "none_country") { EmptyNote(isArabicUi) }
                            }
                        }
                    }
                    // Search results inside country
                    query.trim().length >= 2 -> {
                        if (searchResults.isEmpty() && divisionResults.isEmpty() && !loading) {
                            item(key = "none") { EmptyNote(isArabicUi) }
                        }
                        items(divisionResults, key = { "div_${it.code}" }, contentType = { "row" }) { division ->
                            PickerRow(
                                title = if (isArabicUi) "$divLabel ${division.nameAr}" else "$divLabel ${division.nameEn}",
                                subtitle = if (isArabicUi) division.nameEn else division.nameAr,
                                trailing = if (isArabicUi) "${division.placeCount} $placeLabel" else "${division.placeCount}",
                                onClick = { selectedDivision = division; query = "" }
                            )
                        }
                        items(searchResults, key = { "${it.divisionCode}_${it.cityEn}_${it.latitude}_${it.longitude}" }, contentType = { "row" }) { place ->
                            CityPickerRow(place, isArabicUi, divLabel) {
                                onSelectCity(place); onDismiss()
                            }
                        }
                    }
                    // STEP 2: divisions
                    selectedDivision == null -> {
                        val divisions = countryData?.divisions ?: emptyList()
                        if (divisions.isEmpty() && !loading) {
                            // No division data: fall back to flat place list
                            val places = countryData?.places ?: emptyList()
                            items(places.take(200), key = { "${it.cityEn}_${it.latitude}" }, contentType = { "row" }) { place ->
                                CityPickerRow(place, isArabicUi, divLabel) {
                                    onSelectCity(place); onDismiss()
                                }
                            }
                        }
                        items(divisions, key = { it.code }, contentType = { "row" }) { division ->
                            PickerRow(
                                title = if (isArabicUi) "$divLabel ${division.nameAr}" else "$divLabel ${division.nameEn}",
                                subtitle = if (isArabicUi) division.nameEn else division.nameAr,
                                trailing = if (isArabicUi) "${division.placeCount} $placeLabel" else "${division.placeCount}",
                                onClick = { selectedDivision = division }
                            )
                        }
                    }
                    // STEP 3: places in division
                    else -> {
                        val places = countryData?.placesByDivision?.get(selectedDivision!!.code) ?: emptyList()
                        items(places, key = { "${it.cityEn}_${it.latitude}_${it.longitude}" }, contentType = { "row" }) { place ->
                            CityPickerRow(place, isArabicUi, divLabel) {
                                onSelectCity(place); onDismiss()
                            }
                        }
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun EmptyNote(isArabicUi: Boolean) {
    Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
        Text(
            if (isArabicUi) "لا توجد نتائج — جرّب كتابة أخرى" else "No results — try another spelling",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PickerRow(title: String, subtitle: String, trailing: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(62.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (subtitle.isNotBlank()) Text(subtitle, style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (trailing.isNotBlank()) Text(trailing, style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun CityPickerRow(city: CityOption, isArabicUi: Boolean, divLabel: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(62.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(Icons.Filled.LocationCity, contentDescription = null,
            tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
        Column(Modifier.weight(1f)) {
            Text(
                if (isArabicUi) city.cityAr else city.cityEn,
                style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            val sub = remember(city, isArabicUi, divLabel) {
                if (isArabicUi) {
                    listOf(city.cityEn, if (city.divisionAr.isNotBlank()) "$divLabel ${city.divisionAr}" else "")
                        .filter { it.isNotBlank() }.joinToString(" · ")
                } else {
                    listOf(city.cityAr, if (city.divisionEn.isNotBlank()) "$divLabel ${city.divisionEn}" else "")
                        .filter { it.isNotBlank() }.joinToString(" · ")
                }
            }
            if (sub.isNotBlank()) Text(sub, style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
