package com.example.ui.screens

import com.example.ui.components.RegisterScrollToTop

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.UserSettings
import com.example.prayer.CityOption
import com.example.prayer.HijriCalendarHelper
import com.example.prayer.AsrMadhab
import com.example.prayer.LocationAndCompassHelper
import com.example.prayer.PrayerCalculationMethod
import com.example.ui.components.PremiumButton
import com.example.ui.components.PremiumButtonStyle
import com.example.ui.components.PremiumGradientCard
import com.example.ui.components.PremiumSectionHeader
import com.example.ui.components.NoorChip
import com.example.ui.components.NoorEyebrow
import com.example.ui.components.NoorHero
import com.example.ui.components.NoorPalette
import com.example.ui.components.NoorScreenHeader
import com.example.ui.components.NoorSectionTitle
import com.example.ui.components.RamadanCompanionCard
import com.example.ui.state.AppStrings
import com.example.ui.state.PrayerUiState
import com.example.ui.theme.CairoFontFamily
import androidx.compose.material3.HorizontalDivider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.Calendar
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * When the user enables adhan alerts, ask once for a battery-optimization
 * exemption (if not already granted) so OEM battery managers do not kill
 * the adhan playback/countdown in the background.
 */
private fun requestBatteryExemptionIfNeeded(context: android.content.Context) {
    runCatching {
        val pm = context.getSystemService(
            android.content.Context.POWER_SERVICE
        ) as android.os.PowerManager
        if (!pm.isIgnoringBatteryOptimizations(context.packageName)) {
            context.startActivity(
                android.content.Intent(
                    android.provider.Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                    android.net.Uri.parse("package:" + context.packageName)
                )
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerScreen(
    settings: UserSettings,
    prayerState: PrayerUiState,
    countdownTextFlow: StateFlow<String> = remember(prayerState.countdownText) { MutableStateFlow(prayerState.countdownText) },
    strings: AppStrings,
    isArabicUi: Boolean,
    isRamadan: Boolean,
    onRequestGpsLocation: () -> Unit,
    onSelectCity: (CityOption) -> Unit,
    onRefreshTimes: () -> Unit,
    onToggleAdhan: (Boolean) -> Unit,
    onToggleCountdownNotification: (Boolean) -> Unit = {},
    onToggleAdhanSound: (Boolean) -> Unit,
    onAdhanVoiceChange: (String) -> Unit,
    onLogTaraweeh: (Int) -> Unit,
    onCalculationMethodChange: (PrayerCalculationMethod) -> Unit = {},
    onAsrMadhabChange: (AsrMadhab) -> Unit = {},
    scrollToTopBus: com.example.ui.components.ScrollToTopBus? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedSubTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Prayer & Qibla, 1 = Hijri Calendar
    var showCityPicker by remember { mutableStateOf(false) }

    // Azimuth is collected inside QiblaCompassCard only (quantized). Collecting
    // it here recomposed the whole PrayerScreen at sensor rate (~15-60x/sec),
    // even with the compass off-screen or on the Hijri tab.
    val azimuthFlow = remember(context) {
        LocationAndCompassHelper.observeDeviceAzimuthDegrees(context)
    }

    // Auto-location: permission is requested once on the first prayer-screen
    // open; on grant GPS runs immediately, and later opens refresh GPS when
    // permission is granted (unless the user picked a city manually).
    // Refusal never forces the manual picker: the ViewModel's timezone/IP
    // fallback location stays in effect.
    val locationPrefs = remember(context) {
        context.getSharedPreferences("prayer_location", android.content.Context.MODE_PRIVATE)
    }
    var gpsExplicitPress by remember { mutableStateOf(false) }
    var gpsDenied by remember { mutableStateOf(false) }
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val explicit = gpsExplicitPress
        gpsExplicitPress = false
        if (LocationAndCompassHelper.shouldRunGpsAfterPermission(
                granted, explicit, locationPrefs.getBoolean("manual_city_chosen", false)
            )
        ) {
            gpsDenied = false
            locationPrefs.edit().putBoolean("manual_city_chosen", false).apply()
            onRequestGpsLocation()
        } else if (!granted && explicit) {
            // Explicit press + denied: say so in Fusha, offer app settings;
            // the saved city stays untouched.
            gpsDenied = true
        }
    }

    var pendingNotifAction by androidx.compose.runtime.remember {
        androidx.compose.runtime.mutableStateOf<((Boolean) -> Unit)?>(null)
    }
    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val action = pendingNotifAction
        (action ?: onToggleAdhan)(granted)
        pendingNotifAction = null
        // Adhan just enabled (default action): request battery exemption.
        if (granted && action == null) requestBatteryExemptionIfNeeded(context)
    }

    LaunchedEffect(Unit) {
        val hasLocation = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        when {
            // A saved city (manual, GPS or chosen) is never overwritten by
            // auto-GPS on open: GPS runs only from its button. This kept
            // replacing بغلية with الجزائر when geocoding failed/coarsened.
            hasLocation -> Unit
            settings.hasSavedPrayerLocation -> Unit
            !locationPrefs.getBoolean("location_permission_asked", false) -> {
                locationPrefs.edit()
                    .putBoolean("location_permission_asked", true).apply()
                locationPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_COARSE_LOCATION,
                        Manifest.permission.ACCESS_FINE_LOCATION
                    )
                )
            }
            // Asked before and refused: stay on IP/timezone fallback.
        }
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
                NoorScreenHeader(
                    title = if (selectedSubTab == 0) strings.prayerTitle else strings.hijriCalendarTitle,
                    subtitle = if (isArabicUi) "مواقيت دقيقة وأذان موثوق" else "Accurate times, reliable adhan",
                    isArabicUi = isArabicUi,
                    trailing = {
                        IconButton(onClick = onRefreshTimes) {
                            Icon(Icons.Filled.Refresh, contentDescription = strings.retry, tint = com.example.ui.components.NoorPalette.Champagne)
                        }
                    }
                )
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
                        text = { Text(strings.prayerTitle, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                        icon = { Icon(Icons.Filled.Mosque, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        modifier = Modifier.testTag("prayer_tab_times")
                    )
                    Tab(
                        selected = selectedSubTab == 1,
                        onClick = { selectedSubTab = 1 },
                        text = { Text(strings.hijriCalendarTitle, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                        icon = { Icon(Icons.Filled.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        modifier = Modifier.testTag("prayer_tab_hijri")
                    )
                }
            }

            if (selectedSubTab == 0) {
                // Location controls: GPS button + Manual City picker
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PremiumButton(
                            text = strings.useGpsBtn,
                            icon = Icons.Filled.MyLocation,
                            style = PremiumButtonStyle.EMERALD_PRIMARY,
                            isLoading = prayerState.isFetchingGps,
                            onClick = {
                                gpsDenied = false
                                val hasFine = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.ACCESS_FINE_LOCATION
                                ) == PackageManager.PERMISSION_GRANTED
                                val hasCoarse = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                ) == PackageManager.PERMISSION_GRANTED
                                if (hasFine) {
                                    locationPrefs.edit()
                                        .putBoolean("manual_city_chosen", false).apply()
                                    onRequestGpsLocation()
                                } else {
                                    // No permission, or approximate-only:
                                    // (re)request so GPS can actually fix;
                                    // explicit flag survives the callback.
                                    gpsExplicitPress = true
                                    locationPermissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_COARSE_LOCATION,
                                            Manifest.permission.ACCESS_FINE_LOCATION
                                        )
                                    )
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("prayer_gps_button")
                        )

                        PremiumButton(
                            text = strings.chooseCityBtn,
                            icon = Icons.Filled.LocationCity,
                            style = PremiumButtonStyle.OUTLINED_GLASS,
                            onClick = { showCityPicker = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("prayer_city_picker_button")
                        )
                    }
                }

                prayerState.gpsStatus?.let { status ->
                    item {
                        Text(
                            text = status,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.testTag("prayer_gps_status")
                        )
                    }
                }

                if (gpsDenied) {
                    item {
                        Column {
                            Text(
                                text = if (isArabicUi)
                                    "لم يُمنح إذن الموقع. فعّله من إعدادات التطبيق ثم اضغط زر تحديد الموقع مجددًا، ومدينتك المحفوظة لم تتغير."
                                else
                                    "Location permission was not granted. Enable it in app settings, then press the GPS button again. Your saved city is unchanged.",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.testTag("prayer_gps_denied")
                            )
                            PremiumButton(
                                text = if (isArabicUi) "فتح إعدادات التطبيق" else "Open app settings",
                                icon = Icons.Filled.MyLocation,
                                style = PremiumButtonStyle.OUTLINED_GLASS,
                                onClick = {
                                    runCatching {
                                        context.startActivity(
                                            android.content.Intent(
                                                android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                                android.net.Uri.fromParts("package", context.packageName, null)
                                            )
                                        )
                                    }
                                },
                                modifier = Modifier.testTag("prayer_open_app_settings")
                            )
                        }
                    }
                }

                prayerState.errorMessage?.let { err ->
                    item {
                        Column {
                            Text(
                                text = err,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                            PremiumButton(
                                text = if (isArabicUi) "فتح إعدادات الموقع" else "Open location settings",
                                icon = Icons.Filled.MyLocation,
                                style = PremiumButtonStyle.OUTLINED_GLASS,
                                onClick = {
                                    runCatching {
                                        context.startActivity(
                                            android.content.Intent(
                                                android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS
                                            )
                                        )
                                    }
                                },
                                modifier = Modifier.testTag("prayer_open_location_settings")
                            )
                        }
                    }
                }

                // Ramadan Iftar / Suhoor countdown & Taraweeh tracker (auto-activated during Ramadan)
                if (isRamadan) {
                    item {
                        RamadanCompanionCard(
                            prayerTimes = prayerState.prayerTimes,
                            taraweehRakahs = settings.taraweehRakahsToday,
                            strings = strings,
                            isArabicUi = isArabicUi,
                            onLogTaraweeh = onLogTaraweeh
                        )
                    }
                }

                // Next Prayer Countdown Hero Card (Large Gold Digits)
                item {
                    val pt = prayerState.prayerTimes
                    PremiumGradientCard(isHighlighted = true) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = pt?.cityLabel ?: settings.prayerCityName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    if (prayerState.isAutoDetectedLocation) {
                                        Text(
                                            text = if (isArabicUi) "موقع مكتشف تلقائياً" else "Auto-detected location",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.8f)
                                        )
                                    }
                                }
                                Text(
                                    text = if (isArabicUi) (pt?.hijriDateAr ?: "") else (pt?.hijriDateEn ?: ""),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NoorPalette.Champagne
                                )
                            }

                            NoorEyebrow(strings.nextPrayerLabel)
                            Text(
                                text = if (isArabicUi) prayerState.nextPrayerNameAr else prayerState.nextPrayerNameEn,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )

                            val liveCountdown by countdownTextFlow.collectAsStateWithLifecycle()
                            Text(
                                text = liveCountdown,
                                style = TextStyle(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 44.sp,
                                    lineHeight = 50.sp,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = Color(0xFFDFB96B)
                            )
                            Text(
                                text = if (isArabicUi) "متبقي حتى الأذان" else "until the adhan",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            if (pt != null) {
                                val chips = listOf(
                                    Triple("الفجر", "Fajr", pt.fajr),
                                    Triple("الظهر", "Dhuhr", pt.dhuhr),
                                    Triple("العصر", "Asr", pt.asr),
                                    Triple("المغرب", "Maghrib", pt.maghrib),
                                    Triple("العشاء", "Isha", pt.isha)
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    chips.forEach { (ar, en, time) ->
                                        val isNext = en == prayerState.nextPrayerNameEn
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(
                                                    if (isNext) Color(0xFFF3D38A)
                                                    else Color.White.copy(alpha = 0.10f)
                                                )
                                                .padding(vertical = 8.dp, horizontal = 2.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = if (isArabicUi) ar else en,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isNext) Color(0xFF3A2A05) else Color.White,
                                                maxLines = 1
                                            )
                                            Text(
                                                text = time,
                                                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (isNext) Color(0xFF3A2A05) else Color(0xFFDFB96B),
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Prayer Times Table
                item {
                    val pt = prayerState.prayerTimes
                    if (pt != null) {
                        val rows = listOf(
                            Triple("الفجر", "Fajr", pt.fajr),
                            Triple("الشروق", "Sunrise", pt.sunrise),
                            Triple("الظهر", "Dhuhr", pt.dhuhr),
                            Triple("العصر", "Asr", pt.asr),
                            Triple("المغرب", "Maghrib", pt.maghrib),
                            Triple("العشاء", "Isha", pt.isha)
                        )
                        PremiumGradientCard(contentPadding = PaddingValues(14.dp)) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                rows.forEach { (ar, en, time) ->
                                    val isNext = en == prayerState.nextPrayerNameEn
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (isNext) {
                                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                                        } else {
                                            Color.Transparent
                                        },
                                        border = if (isNext) BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f)) else null
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 11.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Box(Modifier.size(if (isNext) 12.dp else 8.dp).clip(CircleShape)
                                                    .background(if (isNext) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline))
                                                Spacer(Modifier.width(12.dp))
                                            Text(
                                                text = if (isArabicUi) ar else en,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = if (isNext) FontWeight.ExtraBold else FontWeight.SemiBold,
                                                color = if (isNext) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface
                                            )
                                            }
                                            Text(
                                                text = time,
                                                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                                                fontWeight = FontWeight.Bold,
                                                color = if (isNext) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }


                // Calculation method & Asr madhab
                item {
                    PremiumGradientCard {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
NoorSectionTitle(if (isArabicUi) "طريقة الحساب والمذهب" else "Calculation & madhab")
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(PrayerCalculationMethod.entries) { method ->
                                    NoorChip(
                                        label = if (isArabicUi) method.labelAr else method.labelEn,
                                        selected = settings.prayerCalculationMethod == method,
                                        onClick = { onCalculationMethodChange(method) },
                                        modifier = Modifier.testTag("prayer_method_${method.name}")
                                    )
                                }
                            }
                            Text(
                                text = if (isArabicUi) "مذهب حساب العصر" else "Asr calculation (madhab)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                AsrMadhab.entries.forEach { madhab ->
                                    NoorChip(
                                        label = if (isArabicUi) madhab.labelAr else madhab.labelEn,
                                        selected = settings.asrMadhab == madhab,
                                        onClick = { onAsrMadhabChange(madhab) },
                                        modifier = Modifier.testTag("asr_madhab_${madhab.name}")
                                    )
                                }
                            }
                            Text(
                                text = if (isArabicUi) {
                                    "تُطبَّق الطريقة والمذهب على المواقيت والأذان، وتعمل دون اتصال أيضًا."
                                } else {
                                    "Method and madhab apply to prayer times and adhan, and work offline too."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Adhan Notifications & Sound Toggle
                item {
                    PremiumGradientCard {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.NotificationsActive,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(strings.adhanAlertsLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = if (isArabicUi) "إشعار يومي عند دخول وقت كل صلاة" else "Daily notification when each prayer begins",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Switch(
                                    checked = settings.adhanNotificationsEnabled,
                                    onCheckedChange = { enable ->
                                        if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                            val granted = ContextCompat.checkSelfPermission(
                                                context,
                                                Manifest.permission.POST_NOTIFICATIONS
                                            ) == PackageManager.PERMISSION_GRANTED
                                            if (granted) {
                                                onToggleAdhan(true)
                                                requestBatteryExemptionIfNeeded(context)
                                            } else notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        } else {
                                            onToggleAdhan(enable)
                                            if (enable) requestBatteryExemptionIfNeeded(context)
                                        }
                                    },
                                    modifier = Modifier.testTag("adhan_notifications_switch")
                                )
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isArabicUi) "إشعار ثابت: الوقت المتبقي للصلاة" else "Persistent notification: time to next prayer",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = if (isArabicUi) "يبقى في الإشعارات ويعدّ تنازليًا للصلاة القادمة" else "Stays in notifications, counting down to the next prayer",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = settings.countdownNotificationEnabled,
                                    onCheckedChange = { enable ->
                                        if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                            val granted = ContextCompat.checkSelfPermission(
                                                context,
                                                Manifest.permission.POST_NOTIFICATIONS
                                            ) == PackageManager.PERMISSION_GRANTED
                                            if (granted) onToggleCountdownNotification(true)
                                            else { pendingNotifAction = onToggleCountdownNotification; notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }
                                        } else {
                                            onToggleCountdownNotification(enable)
                                        }
                                    },
                                    modifier = Modifier.testTag("countdown_notification_switch")
                                )
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = strings.adhanSoundLabel,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.weight(1f)
                                )
                                Switch(
                                    checked = settings.adhanSoundEnabled,
                                    onCheckedChange = onToggleAdhanSound,
                                    modifier = Modifier.testTag("prayer_adhan_sound_switch")
                                )
                            }

                            if (settings.adhanSoundEnabled) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                                AdhanVoicePicker(
                                    selectedVoiceId = settings.adhanVoiceId,
                                    isArabicUi = isArabicUi,
                                    onVoiceSelected = onAdhanVoiceChange
                                )
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                            // Per-prayer adhan switches + volume + real test.
                            // State lives in adhan_prefs (receivers read it).
                            var adhanVolume by remember {
                                mutableFloatStateOf(
                                    com.example.prayer.PrayerAlarmStore.adhanVolume(context)
                                )
                            }
                            Text(
                                text = if (isArabicUi) "الأذان لكل صلاة" else "Adhan per prayer",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                            val prayerToggles = listOf(
                                201 to if (isArabicUi) "الفجر" else "Fajr",
                                202 to if (isArabicUi) "الظهر" else "Dhuhr",
                                203 to if (isArabicUi) "العصر" else "Asr",
                                204 to if (isArabicUi) "المغرب" else "Maghrib",
                                205 to if (isArabicUi) "العشاء" else "Isha"
                            )
                            prayerToggles.forEach { (prayerId, label) ->
                                var prayerOn by remember(prayerId) {
                                    mutableStateOf(
                                        com.example.prayer.PrayerAlarmStore
                                            .prayerAdhanEnabled(context, prayerId)
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(label, style = MaterialTheme.typography.bodyMedium)
                                    Switch(
                                        checked = prayerOn,
                                        onCheckedChange = { on ->
                                            prayerOn = on
                                            com.example.prayer.PrayerAlarmStore
                                                .setPrayerAdhanEnabled(context, prayerId, on)
                                        },
                                        modifier = Modifier.testTag("adhan_prayer_switch_$prayerId")
                                    )
                                }
                            }

                            Text(
                                text = if (isArabicUi) {
                                    "مستوى صوت الأذان: ${(adhanVolume * 100).roundToInt()}٪"
                                } else {
                                    "Adhan volume: ${(adhanVolume * 100).roundToInt()}%"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Slider(
                                value = adhanVolume,
                                onValueChange = { v ->
                                    adhanVolume = v
                                    com.example.prayer.PrayerAlarmStore
                                        .setAdhanVolume(context, v)
                                },
                                valueRange = 0f..1f,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("adhan_volume_slider")
                            )

                            // Permission health: adhan cannot sound if any
                            // of these is off — show state + fix buttons.
                            val notifGranted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                                ContextCompat.checkSelfPermission(
                                    context, Manifest.permission.POST_NOTIFICATIONS
                                ) == PackageManager.PERMISSION_GRANTED
                            val alarmManager = context.getSystemService(
                                android.content.Context.ALARM_SERVICE
                            ) as android.app.AlarmManager
                            val exactGranted = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
                                alarmManager.canScheduleExactAlarms()
                            val powerManager = context.getSystemService(
                                android.content.Context.POWER_SERVICE
                            ) as android.os.PowerManager
                            val batteryOk = powerManager
                                .isIgnoringBatteryOptimizations(context.packageName)
                            Text(
                                text = if (isArabicUi) {
                                    "حالة أذونات الأذان: الإشعارات " +
                                        (if (notifGranted) "مفعّلة" else "معطّلة") +
                                        " • المنبه الدقيق " +
                                        (if (exactGranted) "مفعّل" else "معطّل") +
                                        " • البطارية " +
                                        (if (batteryOk) "مستثناة" else "غير مستثناة")
                                } else {
                                    "Adhan permissions: notifications " +
                                        (if (notifGranted) "on" else "off") +
                                        " • exact alarm " +
                                        (if (exactGranted) "on" else "off") +
                                        " • battery " +
                                        (if (batteryOk) "exempt" else "not exempt")
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.testTag("adhan_permission_status")
                            )
                            if (!exactGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                PremiumButton(
                                    text = if (isArabicUi) "تفعيل المنبه الدقيق" else "Enable exact alarms",
                                    onClick = {
                                        runCatching {
                                            context.startActivity(
                                                android.content.Intent(
                                                    android.provider.Settings
                                                        .ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                                    android.net.Uri.parse("package:" + context.packageName)
                                                )
                                            )
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                        .testTag("adhan_exact_alarm_button")
                                )
                            }
                            if (!batteryOk) {
                                PremiumButton(
                                    text = if (isArabicUi) {
                                        "استثناء التطبيق من توفير البطارية"
                                    } else {
                                        "Exempt app from battery saving"
                                    },
                                    onClick = { requestBatteryExemptionIfNeeded(context) },
                                    modifier = Modifier.fillMaxWidth()
                                        .testTag("adhan_battery_button")
                                )
                            }

                            PremiumButton(
                                text = if (isArabicUi) "اختبار الأذان الآن" else "Test adhan now",
                                onClick = {
                                    com.example.prayer.AdhanPlaybackService.startTest(context)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("adhan_test_button")
                            )
                            Text(
                                text = if (isArabicUi) {
                                    "يشغّل الأذان الحقيقي فورًا للتأكد من الصوت. لإيقافه استعمل زر «إيقاف الأذان» في الإشعار."
                                } else {
                                    "Plays the real adhan immediately to verify sound. Stop it from the notification."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Qibla Compass
                item {
                    QiblaCompassCard(
                        qiblaBearingDeg = prayerState.qiblaBearingDeg,
                        azimuthFlow = azimuthFlow,
                        distanceKm = prayerState.distanceToMakkahKm,
                        strings = strings,
                        isArabicUi = isArabicUi
                    )
                }
            } else {
                // Hijri Calendar + Islamic Events
                item {
                    HijriCalendarSection(isArabicUi = isArabicUi)
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (showCityPicker) {
        PrayerLocationPickerSheet(
            isArabicUi = isArabicUi,
            strings = strings,
            onSelectCity = { city ->
                locationPrefs.edit().putBoolean("manual_city_chosen", true).apply()
                onSelectCity(city)
            },
            onDismiss = { showCityPicker = false }
        )
    }
}

@Composable
private fun HijriCalendarSection(isArabicUi: Boolean) {
    val todayCal = remember { Calendar.getInstance() }
    val todayHijri = remember {
        HijriCalendarHelper.gregorianToHijri(
            todayCal.get(Calendar.YEAR),
            todayCal.get(Calendar.MONTH) + 1,
            todayCal.get(Calendar.DAY_OF_MONTH)
        )
    }

    var viewYear by remember { mutableIntStateOf(todayHijri.year) }
    var viewMonth by remember { mutableIntStateOf(todayHijri.month) }

    val daysInMonth = HijriCalendarHelper.daysInHijriMonth(viewYear, viewMonth)
    val startOffset = HijriCalendarHelper.startDayOfWeekForHijriMonth(viewYear, viewMonth)
    val weekHeaders = if (isArabicUi) {
        listOf("أح", "إث", "ثل", "أر", "خم", "جم", "سب")
    } else {
        listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        PremiumGradientCard(isHighlighted = true) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        if (viewMonth == 1) {
                            viewMonth = 12
                            viewYear--
                        } else {
                            viewMonth--
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous month")
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (isArabicUi) {
                                "${HijriCalendarHelper.monthNameAr(viewMonth)} $viewYear هـ"
                            } else {
                                "${HijriCalendarHelper.monthNameEn(viewMonth)} $viewYear AH"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = NoorPalette.Champagne
                        )
                        Text(
                            text = if (isArabicUi) {
                                "اليوم: ${todayHijri.day} ${HijriCalendarHelper.monthNameAr(todayHijri.month)} ${todayHijri.year} هـ"
                            } else {
                                "Today: ${todayHijri.day} ${HijriCalendarHelper.monthNameEn(todayHijri.month)} ${todayHijri.year}"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }

                    IconButton(onClick = {
                        if (viewMonth == 12) {
                            viewMonth = 1
                            viewYear++
                        } else {
                            viewMonth++
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next month")
                    }
                }

                // Weekday headers
                Row(modifier = Modifier.fillMaxWidth()) {
                    weekHeaders.forEach { header ->
                        Text(
                            text = header,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Calendar cells grid
                val totalCells = startOffset + daysInMonth
                val rowsCount = (totalCells + 6) / 7
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (r in 0 until rowsCount) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            for (c in 0 until 7) {
                                val cellIndex = r * 7 + c
                                val dayNum = cellIndex - startOffset + 1
                                if (dayNum in 1..daysInMonth) {
                                    val isToday = viewYear == todayHijri.year && viewMonth == todayHijri.month && dayNum == todayHijri.day
                                    val isWhiteDay = dayNum in 13..15
                                    val hasEvent = HijriCalendarHelper.islamicEvents.any {
                                        it.hijriMonth == viewMonth && it.hijriDay == dayNum
                                    }

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                when {
                                                    isToday -> Color(0xFFDFB96B)
                                                    hasEvent -> MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                                                    isWhiteDay -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                                                    else -> Color.Transparent
                                                }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = dayNum.toString(),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = if (isToday || hasEvent) FontWeight.ExtraBold else FontWeight.Medium,
                                                color = if (isToday) Color(0xFF1A1304) else MaterialTheme.colorScheme.onSurface
                                            )
                                            if (isWhiteDay || hasEvent) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(4.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            if (hasEvent) MaterialTheme.colorScheme.primary
                                                            else MaterialTheme.colorScheme.secondary
                                                        )
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                Text(
                    text = if (isArabicUi) {
                        "• الأيام البيض (١٣، ١٤، ١٥)   • مناسبة إسلامية"
                    } else {
                        "• White Days (13, 14, 15)   • Islamic Event"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

NoorSectionTitle(if (isArabicUi) "المناسبات الإسلامية السنوية" else "Islamic Events & Milestones")

        HijriCalendarHelper.islamicEvents.forEach { ev ->
            val isThisMonth = ev.hijriMonth == viewMonth
            PremiumGradientCard(isHighlighted = isThisMonth) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = ev.hijriDay.toString(),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = if (isArabicUi) HijriCalendarHelper.monthNameAr(ev.hijriMonth) else HijriCalendarHelper.monthNameEn(ev.hijriMonth),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isArabicUi) ev.titleAr else ev.titleEn,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isThisMonth) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isArabicUi) ev.descAr else ev.descEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isThisMonth) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QiblaCompassCard(
    qiblaBearingDeg: Double,
    azimuthFlow: kotlinx.coroutines.flow.Flow<Float>,
    distanceKm: Int,
    strings: AppStrings,
    isArabicUi: Boolean
) {
    // Quantize to 0.5 degrees and drop duplicates so a still phone emits nothing.
    val quantizedAzimuth = remember(azimuthFlow) {
        azimuthFlow
            .let { flow ->
                kotlinx.coroutines.flow.flow {
                    var last = Float.NaN
                    flow.collect { deg ->
                        val q = (deg * 2f).roundToInt() / 2f
                        if (q != last) {
                            last = q
                            emit(q)
                        }
                    }
                }
            }
    }
    val deviceAzimuthDeg by quantizedAzimuth.collectAsStateWithLifecycle(initialValue = 0f)
    val needleAngle = (qiblaBearingDeg.toFloat() - deviceAzimuthDeg + 360f) % 360f
    val isFacingQibla = abs(((needleAngle + 180f) % 360f) - 180f) <= 8f
    val primary = MaterialTheme.colorScheme.primary
    val gold = MaterialTheme.colorScheme.secondary
    val outline = MaterialTheme.colorScheme.outline

    PremiumGradientCard(isHighlighted = isFacingQibla) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = strings.qiblaCompassTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isFacingQibla) Color.White else MaterialTheme.colorScheme.onSurface
            )

            Box(
                modifier = Modifier.size(248.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val r = size.minDimension / 2f
                    val center = Offset(size.width / 2f, size.height / 2f)

                    drawCircle(
                        color = outline.copy(alpha = 0.5f),
                        radius = r - 6.dp.toPx(),
                        style = Stroke(width = 2.dp.toPx())
                    )
                    drawCircle(
                        color = primary.copy(alpha = 0.1f),
                        radius = r - 14.dp.toPx()
                    )

                    rotate(degrees = -deviceAzimuthDeg, pivot = center) {
                        for (deg in 0 until 360 step 30) {
                            rotate(degrees = deg.toFloat(), pivot = center) {
                                val tickLen = if (deg % 90 == 0) 14.dp.toPx() else 7.dp.toPx()
                                drawLine(
                                    color = if (deg == 0) Color(0xFFE11D48) else outline,
                                    start = Offset(center.x, center.y - r + 8.dp.toPx()),
                                    end = Offset(center.x, center.y - r + 8.dp.toPx() + tickLen),
                                    strokeWidth = if (deg % 90 == 0) 3.dp.toPx() else 1.5.dp.toPx()
                                )
                            }
                        }
                    }

                    rotate(degrees = needleAngle, pivot = center) {
                        val arrow = Path().apply {
                            moveTo(center.x, center.y - r + 24.dp.toPx())
                            lineTo(center.x - 12.dp.toPx(), center.y + 12.dp.toPx())
                            lineTo(center.x, center.y + 2.dp.toPx())
                            lineTo(center.x + 12.dp.toPx(), center.y + 12.dp.toPx())
                            close()
                        }
                        drawPath(
                            path = arrow,
                            color = if (isFacingQibla) Color(0xFF10B981) else gold
                        )
                        drawRect(
                            color = Color(0xFF1B1B1B),
                            topLeft = Offset(center.x - 7.dp.toPx(), center.y - r + 10.dp.toPx()),
                            size = androidx.compose.ui.geometry.Size(14.dp.toPx(), 14.dp.toPx())
                        )
                        drawLine(
                            color = gold,
                            start = Offset(center.x - 7.dp.toPx(), center.y - r + 15.dp.toPx()),
                            end = Offset(center.x + 7.dp.toPx(), center.y - r + 15.dp.toPx()),
                            strokeWidth = 2.dp.toPx()
                        )
                    }

                    drawCircle(color = primary, radius = 6.dp.toPx(), center = center)
                }
            }

            Text(
                text = if (isArabicUi) {
                    "زاوية القبلة: ${qiblaBearingDeg.roundToInt()}°" + if (isFacingQibla) " • أنت متجه نحو القبلة" else ""
                } else {
                    "Qibla Bearing: ${qiblaBearingDeg.roundToInt()}°" + if (isFacingQibla) " • Aligned with Qibla" else ""
                },
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = if (isFacingQibla) Color(0xFF10B981) else MaterialTheme.colorScheme.secondary
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Text(if (isArabicUi) "شمال" else "N", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                Text(if (isArabicUi) "شرق" else "E", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(if (isArabicUi) "جنوب" else "S", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(if (isArabicUi) "غرب" else "W", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(
                text = if (isArabicUi) "للمعايرة: حرّك الهاتف على شكل رقم ٨ بعيداً عن المعادن والمغناطيس"
                       else "To calibrate: wave the phone in a figure-8, away from metal and magnets",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            Text(
                text = "${strings.distanceToMakkahLabel}: $distanceKm km",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
