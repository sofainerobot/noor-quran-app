package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.admin.AdminNotifications
import com.example.admin.FcmSender
import com.example.admin.OWNER_EMAIL
import com.example.admin.AppIconManager
import com.example.admin.AdminImageUpload
import com.example.admin.ImageRequirements
import com.example.admin.RemoteConfigStore
import com.example.ui.state.allAdminTextLines
import com.example.ui.components.NoorCardShape
import com.example.ui.components.NoorEyebrow
import com.example.ui.components.NoorHero
import com.example.ui.components.NoorPalette
import com.example.ui.components.NoorPillShape
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

private data class AdminDevice(
    val id: String,
    val model: String,
    val appVersion: String,
    val lastSeenMs: Long,
    val fcmToken: String
)

/**
 * Owner-only admin panel, in the Noor redesign language (arch hero,
 * emerald/champagne, card/pill shapes, Arabic RTL). Entry is a subtle
 * settings row; content is shown only when the signed-in Firebase
 * user's email is the owner. Any other account is signed out at once.
 * Firestore schema matches the live rules: devices/{uuid},
 * notifications/{id}, config/app, config/fcm_sender.
 */
@Composable
fun AdminPanelScreen(onClose: () -> Unit) {
    val auth = remember { FirebaseAuth.getInstance() }
    var signedInEmail by remember { mutableStateOf(auth.currentUser?.email) }
    val isOwner = signedInEmail.equals(OWNER_EMAIL, ignoreCase = true)

    // A leftover non-owner session never sees panel content.
    LaunchedEffect(Unit) {
        if (signedInEmail != null && !isOwner) {
            auth.signOut()
            signedInEmail = null
        }
    }
    BackHandler { onClose() }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            if (isOwner) {
                AdminPanelContent(
                    onClose = onClose,
                    onSignOut = {
                        auth.signOut()
                        signedInEmail = null
                    }
                )
            } else {
                AdminLoginContent(
                    onClose = onClose,
                    onSignedIn = { email -> signedInEmail = email }
                )
            }
        }
    }
}

@Composable
private fun AdminHeroHeader(title: String, subtitle: String, onClose: () -> Unit) {
    NoorHero(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NoorEyebrow("نور القرآن")
            IconButton(onClick = onClose) {
                Icon(
                    Icons.Filled.Close,
                    contentDescription = "إغلاق",
                    tint = NoorPalette.Champagne
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Filled.Lock,
                contentDescription = null,
                tint = NoorPalette.Champagne,
                modifier = Modifier.size(26.dp)
            )
            Spacer(Modifier.size(10.dp))
            Text(
                title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
        }
        Image(
            painter = painterResource(id = R.drawable.img_nav_mosque_silhouette),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().height(44.dp)
        )
        Spacer(Modifier.height(4.dp))
        Text(
            subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.85f)
        )
    }
}

@Composable
private fun AdminSection(
    title: String,
    subtitle: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        shape = NoorCardShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, NoorPalette.Champagne.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            content()
        }
    }
}

@Composable
private fun AdminField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    singleLine: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text,
    password: Boolean = false,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = singleLine,
        shape = NoorCardShape,
        visualTransformation = if (password) PasswordVisualTransformation()
        else androidx.compose.ui.text.input.VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
private fun AdminSwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun AdminPrimaryButton(
    text: String,
    enabled: Boolean,
    busy: Boolean = false,
    onClick: () -> Unit
) {
    Button(
        enabled = enabled,
        shape = NoorPillShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = NoorPalette.Champagne,
            contentColor = Color(0xFF3A2A05)
        ),
        modifier = Modifier.fillMaxWidth().height(52.dp),
        onClick = onClick
    ) {
        if (busy) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = NoorPalette.Champagne,
                strokeWidth = 2.dp
            )
            Spacer(Modifier.size(10.dp))
        }
        Text(text, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun AdminLoginContent(
    onClose: () -> Unit,
    onSignedIn: (String?) -> Unit
) {
    val auth = remember { FirebaseAuth.getInstance() }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        AdminHeroHeader("لوحة الإدارة", "الدخول لمالك التطبيق فقط", onClose)
        AdminSection("تسجيل الدخول") {
            AdminField(
                value = email,
                onValueChange = { email = it },
                label = "البريد الإلكتروني",
                keyboardType = KeyboardType.Email
            )
            AdminField(
                value = password,
                onValueChange = { password = it },
                label = "كلمة المرور",
                keyboardType = KeyboardType.Password,
                password = true
            )
            error?.let {
                Text(
                    it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            AdminPrimaryButton(
                text = "دخول",
                enabled = !busy && email.isNotBlank() && password.isNotBlank(),
                busy = busy
            ) {
                busy = true
                error = null
                auth.signInWithEmailAndPassword(email.trim(), password)
                    .addOnCompleteListener { task ->
                        busy = false
                        if (task.isSuccessful) {
                            val userEmail = auth.currentUser?.email
                            if (userEmail.equals(OWNER_EMAIL, ignoreCase = true)) {
                                onSignedIn(userEmail)
                            } else {
                                auth.signOut()
                                error = "هذا الحساب غير مصرّح له بالدخول."
                            }
                        } else {
                            error = "تعذّر تسجيل الدخول. تحقق من البريد وكلمة المرور."
                        }
                    }
            }
            TextButton(onClick = onClose, modifier = Modifier.fillMaxWidth()) {
                Text("رجوع")
            }
        }
    }
}

@Composable
private fun AdminPanelContent(
    onClose: () -> Unit,
    onSignOut: () -> Unit
) {
    val db = remember { FirebaseFirestore.getInstance() }
    val scope = rememberCoroutineScope()
    val adminContext = LocalContext.current

    // Notification form
    var notifTitle by remember { mutableStateOf("") }
    var notifBody by remember { mutableStateOf("") }
    var notifLink by remember { mutableStateOf("") }
    var sendToAll by remember { mutableStateOf(true) }
    var devices by remember { mutableStateOf<List<AdminDevice>>(emptyList()) }
    var devicesLoading by remember { mutableStateOf(true) }
    var selectedIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var sending by remember { mutableStateOf(false) }
    var notifStatus by remember { mutableStateOf<String?>(null) }

    // FCM sender key (service-account JSON, owner-only Firestore doc)
    var fcmKeyConfigured by remember { mutableStateOf<Boolean?>(null) }
    var fcmKeyInput by remember { mutableStateOf("") }
    var savingFcmKey by remember { mutableStateOf(false) }
    var fcmKeyStatus by remember { mutableStateOf<String?>(null) }

    // Remote config form
    var cfgTitle by remember { mutableStateOf("") }
    var cfgSubtitle by remember { mutableStateOf("") }
    var cfgAnnouncement by remember { mutableStateOf("") }
    var cfgAnnouncementOn by remember { mutableStateOf(false) }
    var cfgAnnouncementImageUrl by remember { mutableStateOf("") }
    var cfgColorHex by remember { mutableStateOf("") }
    var cfgUpdateMessage by remember { mutableStateOf("") }
    var cfgUpdateLink by remember { mutableStateOf("") }
    var cfgUpdateVersionCode by remember { mutableStateOf("") }
    var cfgUpdateVersionName by remember { mutableStateOf("") }
    var cfgUpdateApkUrl by remember { mutableStateOf("") }
    var cfgUpdateMandatory by remember { mutableStateOf(false) }
    var cfgTopBanner by remember { mutableStateOf("") }
    var cfgTopBannerOn by remember { mutableStateOf(false) }
    var cfgTopBannerHours by remember { mutableStateOf("") }
    var cfgWelcome by remember { mutableStateOf("") }
    var cfgWelcomeOn by remember { mutableStateOf(false) }
    var cfgHomeBtnText by remember { mutableStateOf("") }
    var cfgHomeBtnUrl by remember { mutableStateOf("") }
    var cfgHomeBtnOn by remember { mutableStateOf(false) }
    var cfgMaintenanceOn by remember { mutableStateOf(false) }
    var cfgMaintenanceMsg by remember { mutableStateOf("") }
    var cfgDailyText by remember { mutableStateOf("") }
    var cfgBanned by remember { mutableStateOf("") }
    var backupText by remember { mutableStateOf("") }
    var notifDelayHours by remember { mutableStateOf("") }
    var cfgTexts by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var cfgHeroImageUrl by remember { mutableStateOf("") }
    var cfgIconChoice by remember { mutableStateOf(AppIconManager.CHOICE_BLUE) }
    var cfgIconImageUrl by remember { mutableStateOf("") }
    var cfgLanternRain by remember { mutableStateOf(true) }
    var cfgNotificationLantern by remember { mutableStateOf(true) }
    var textSearch by remember { mutableStateOf("") }
    var uploadingImage by remember { mutableStateOf<String?>(null) }
    var savingConfig by remember { mutableStateOf(false) }
    var configStatus by remember { mutableStateOf<String?>(null) }

    // Gallery pickers for hero/icon images: dimension check first
    // (unsuitable size is rejected and never uploaded), then upload
    // to Firebase Storage and apply live via remote config.
    fun applyPickedImage(kind: String, uri: android.net.Uri?) {
        if (uri == null) return
        scope.launch {
            uploadingImage = kind
            configStatus = "جارٍ التحقق من أبعاد الصورة…"
            val dims = AdminImageUpload.localDimensions(adminContext, uri)
            val error = if (kind == "hero") {
                ImageRequirements.heroError(dims?.first ?: 0, dims?.second ?: 0)
            } else {
                ImageRequirements.iconError(dims?.first ?: 0, dims?.second ?: 0)
            }
            if (error != null) {
                uploadingImage = null
                configStatus = error
                return@launch
            }
            configStatus = "جارٍ رفع الصورة…"
            val url = AdminImageUpload.upload(adminContext, uri, kind)
            uploadingImage = null
            if (url == null) {
                configStatus = "فشل رفع الصورة. تحقق من الاتصال وحاول مرة أخرى."
                return@launch
            }
            if (kind == "hero") cfgHeroImageUrl = url else cfgIconImageUrl = url
            RemoteConfigStore.applyImages(cfgHeroImageUrl, cfgIconImageUrl)
            db.collection("config").document("app").set(
                mapOf((if (kind == "hero") "heroImageUrl" else "iconImageUrl") to url),
                SetOptions.merge()
            )
            configStatus = "تم رفع الصورة وتطبيقها ✅"
        }
    }
    fun clearPickedImage(kind: String) {
        if (kind == "hero") cfgHeroImageUrl = "" else cfgIconImageUrl = ""
        RemoteConfigStore.applyImages(cfgHeroImageUrl, cfgIconImageUrl)
        db.collection("config").document("app").set(
            mapOf((if (kind == "hero") "heroImageUrl" else "iconImageUrl") to ""),
            SetOptions.merge()
        )
        configStatus = "تمت إزالة الصورة والرجوع إلى الأصلية ✅"
    }
    val heroImagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri -> applyPickedImage("hero", uri) }
    val iconImagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri -> applyPickedImage("icon", uri) }

    LaunchedEffect(Unit) {
        db.collection("devices")
            .orderBy("lastSeen", Query.Direction.DESCENDING)
            .limit(200)
            .get()
            .addOnSuccessListener { snapshot ->
                devices = snapshot.documents.map { doc ->
                    AdminDevice(
                        id = doc.id,
                        model = doc.getString("model").orEmpty().ifBlank { "جهاز" },
                        appVersion = doc.getString("appVersion").orEmpty(),
                        lastSeenMs = doc.getTimestamp("lastSeen")?.toDate()?.time ?: 0L,
                        fcmToken = doc.getString("fcmToken").orEmpty()
                    )
                }
                devicesLoading = false
            }
            .addOnFailureListener { devicesLoading = false }

        db.collection("config").document("fcm_sender").get()
            .addOnSuccessListener { doc ->
                fcmKeyConfigured = doc.exists() &&
                    !doc.getString("serviceAccountJson").isNullOrBlank()
            }
            .addOnFailureListener { fcmKeyConfigured = false }

        db.collection("config").document("app").get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    cfgTitle = doc.getString("appTitle").orEmpty()
                    cfgSubtitle = doc.getString("appSubtitle").orEmpty()
                    cfgAnnouncement = doc.getString("announcement").orEmpty()
                    cfgAnnouncementOn = doc.getBoolean("announcementEnabled") ?: false
                    cfgAnnouncementImageUrl = doc.getString("announcementImageUrl").orEmpty()
                    cfgColorHex = doc.getString("primaryColorHex").orEmpty()
                    cfgUpdateMessage = doc.getString("updateMessage").orEmpty()
                    cfgUpdateLink = doc.getString("updateLink").orEmpty()
                    cfgUpdateVersionCode =
                        (doc.getLong("updateVersionCode") ?: 0L).takeIf { it > 0L }?.toString() ?: ""
                    cfgUpdateVersionName = doc.getString("updateVersionName").orEmpty()
                    cfgUpdateApkUrl = doc.getString("updateApkUrl").orEmpty()
                    cfgUpdateMandatory = doc.getBoolean("updateMandatory") ?: false
                    cfgTopBanner = doc.getString("topBannerText").orEmpty()
                    cfgTopBannerOn = doc.getBoolean("topBannerEnabled") ?: false
                    cfgWelcome = doc.getString("welcomeText").orEmpty()
                    cfgWelcomeOn = doc.getBoolean("welcomeEnabled") ?: false
                    cfgHomeBtnText = doc.getString("homeButtonText").orEmpty()
                    cfgHomeBtnUrl = doc.getString("homeButtonUrl").orEmpty()
                    cfgHomeBtnOn = doc.getBoolean("homeButtonEnabled") ?: false
                    cfgMaintenanceOn = doc.getBoolean("maintenanceEnabled") ?: false
                    cfgMaintenanceMsg = doc.getString("maintenanceMessage").orEmpty()
                    cfgDailyText = doc.getString("dailyText").orEmpty()
                    cfgBanned = ((doc.get("bannedDeviceIds") as? List<*>)
                        ?.mapNotNull { it as? String } ?: emptyList()).joinToString(",")
                    cfgHeroImageUrl = doc.getString("heroImageUrl").orEmpty()
                    cfgIconChoice = doc.getString("iconChoice").orEmpty()
                        .ifBlank { AppIconManager.CHOICE_BLUE }
                    cfgIconImageUrl = doc.getString("iconImageUrl").orEmpty()
                    cfgLanternRain = doc.getBoolean("lanternRainEnabled") ?: true
                    cfgNotificationLantern = doc.getBoolean("notificationLanternEnabled") ?: true
                    cfgTexts = (doc.get("texts") as? Map<*, *>)?.entries
                        ?.mapNotNull { (k, v) ->
                            val key = k as? String ?: return@mapNotNull null
                            val value = v as? String ?: return@mapNotNull null
                            key to value
                        }?.toMap() ?: emptyMap()
                }
            }
    }

    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US) }

    fun doSaveConfig() {
            savingConfig = true
            configStatus = null
            val cleanTexts = cfgTexts.mapValues { it.value.trim() }
                .filterValues { it.isNotEmpty() }
            val data = mapOf<String, Any>(
                "appTitle" to cfgTitle.trim(),
                "appSubtitle" to cfgSubtitle.trim(),
                "announcement" to cfgAnnouncement.trim(),
                "announcementEnabled" to cfgAnnouncementOn,
                "announcementImageUrl" to cfgAnnouncementImageUrl.trim(),
                "primaryColorHex" to cfgColorHex.trim().removePrefix("#"),
                "updateMessage" to cfgUpdateMessage.trim(),
                "updateLink" to cfgUpdateLink.trim(),
                "updateVersionCode" to (cfgUpdateVersionCode.trim().toLongOrNull() ?: 0L),
                "updateVersionName" to cfgUpdateVersionName.trim(),
                "updateApkUrl" to cfgUpdateApkUrl.trim(),
                "updateMandatory" to cfgUpdateMandatory,
                "topBannerText" to cfgTopBanner.trim(),
                "topBannerEnabled" to cfgTopBannerOn,
                "topBannerUntilMs" to (cfgTopBannerHours.trim().toLongOrNull()
                    ?.takeIf { it > 0L }
                    ?.let { System.currentTimeMillis() + it * 3_600_000L } ?: 0L),
                "welcomeText" to cfgWelcome.trim(),
                "welcomeEnabled" to cfgWelcomeOn,
                "homeButtonText" to cfgHomeBtnText.trim(),
                "homeButtonUrl" to cfgHomeBtnUrl.trim(),
                "homeButtonEnabled" to cfgHomeBtnOn,
                "maintenanceEnabled" to cfgMaintenanceOn,
                "maintenanceMessage" to cfgMaintenanceMsg.trim(),
                "dailyText" to cfgDailyText.trim(),
                "bannedDeviceIds" to cfgBanned.split(",")
                    .map { it.trim() }.filter { it.isNotEmpty() },
                "texts" to cleanTexts,
        "heroImageUrl" to cfgHeroImageUrl.trim(),
        "iconChoice" to cfgIconChoice,
        "iconImageUrl" to cfgIconImageUrl.trim(),
        "lanternRainEnabled" to cfgLanternRain,
        "notificationLanternEnabled" to cfgNotificationLantern
            )
            // Full replace (no merge): a cleared text field must really
            // disappear from Firestore, merge would keep the old line.
            db.collection("config").document("app")
                .set(data)
                .addOnSuccessListener {
                    savingConfig = false
                    // Reflect on this device immediately, even before the
                    // Firestore listener round-trips.
                    RemoteConfigStore.applyTexts(cleanTexts)
            RemoteConfigStore.applyLanternToggles(cfgLanternRain, cfgNotificationLantern, adminContext)
            com.example.prayer.PrayerAlarmStore.refreshCountdown(adminContext)
            AppIconManager.apply(
                // context captured from composition below via LocalContext
                // is unavailable here; the app applies the choice live
                // from remote config on every install.
                db.app.applicationContext, cfgIconChoice
            )
                    configStatus = "تم الحفظ ✅ يصل التغيير للمستخدمين مباشرة."
                }
                .addOnFailureListener {
                    savingConfig = false
                    configStatus = "فشل الحفظ. تحقق من الاتصال وقواعد Firestore."
                }
    }

    fun saveConfig() {
        // Validate image dimensions BEFORE saving: an unsuitable size
        // cannot be set, and the error shows the required size.
        val heroUrl = cfgHeroImageUrl.trim()
        val iconUrl = cfgIconImageUrl.trim()
        if (heroUrl.isEmpty() && iconUrl.isEmpty()) {
            doSaveConfig()
            return
        }
        savingConfig = true
        configStatus = "جارٍ التحقق من أبعاد الصور…"
        scope.launch {
            if (heroUrl.isNotEmpty()) {
                val dims = ImageRequirements.fetchDimensions(heroUrl)
                val error = ImageRequirements.heroError(dims?.first ?: 0, dims?.second ?: 0)
                if (error != null) {
                    savingConfig = false
                    configStatus = error
                    return@launch
                }
            }
            if (iconUrl.isNotEmpty()) {
                val dims = ImageRequirements.fetchDimensions(iconUrl)
                val error = ImageRequirements.iconError(dims?.first ?: 0, dims?.second ?: 0)
                if (error != null) {
                    savingConfig = false
                    configStatus = error
                    return@launch
                }
            }
            doSaveConfig()
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        item {
            AdminHeroHeader(
                "لوحة الإدارة",
                "الإشعارات والمحتوى والتحديثات — للمالك فقط",
                onClose
            )
        }

        item {
            AdminSection("إحصائيات") {
                val now = System.currentTimeMillis()
                val activeToday = devices.count { it.lastSeenMs > now - 86_400_000L }
                val byVersion = devices.groupingBy { it.appVersion.ifBlank { "?" } }
                    .eachCount().entries.sortedByDescending { it.value }
                Text(
                    "الأجهزة المسجلة: ${devices.size} • النشطة آخر 24 ساعة: $activeToday",
                    style = MaterialTheme.typography.bodyMedium
                )
                byVersion.forEach { (version, count) ->
                    Text("نسخة $version: $count جهاز", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        item {
            AdminSection("إرسال إشعار") {
                AdminField(notifTitle, { notifTitle = it }, "عنوان الإشعار")
                AdminField(notifBody, { notifBody = it }, "نص الإشعار", singleLine = false)
                AdminField(
                    notifLink, { notifLink = it }, "رابط عند الضغط (اختياري)",
                    keyboardType = KeyboardType.Uri
                )
                AdminField(
                    notifDelayHours,
                    { notifDelayHours = it.filter { c -> c.isDigit() } },
                    "جدولة الإرسال بعد كم ساعة (فارغ = الآن)",
                    keyboardType = KeyboardType.Number
                )
                AdminSwitchRow("إرسال إلى الكل", sendToAll) { sendToAll = it }
                if (!sendToAll) {
                    Text(
                        when {
                            devicesLoading -> "جارٍ تحميل الأجهزة…"
                            devices.isEmpty() -> "لا توجد أجهزة مسجلة بعد."
                            else -> "اختر الأجهزة (${selectedIds.size} محدد من ${devices.size}):"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (!sendToAll) {
            items(devices, key = { it.id }) { device ->
                Surface(
                    shape = NoorCardShape,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, NoorPalette.Champagne.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = device.id in selectedIds,
                            onCheckedChange = { checked ->
                                selectedIds = if (checked) selectedIds + device.id
                                else selectedIds - device.id
                            }
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(device.model, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                "آخر ظهور: " +
                                    (if (device.lastSeenMs > 0) dateFormat.format(Date(device.lastSeenMs)) else "—") +
                                    " • ${device.id.take(8)}" +
                                    (if (device.appVersion.isNotBlank()) " • v${device.appVersion}" else ""),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AdminPrimaryButton(
                    text = if (sending) "جارٍ الإرسال…" else "إرسال الإشعار",
                    enabled = !sending && notifTitle.isNotBlank() && notifBody.isNotBlank() &&
                        (sendToAll || selectedIds.isNotEmpty()),
                    busy = sending
                ) {
                    sending = true
                    notifStatus = null
                    val title = notifTitle.trim()
                    val body = notifBody.trim()
                    val link = notifLink.trim()
                    val toAll = sendToAll
                    val selected = devices.filter { it.id in selectedIds }
                    // Pre-create the doc so its id can ride in the FCM
                    // payload for dedupe against the Firestore listener.
                    val docRef = db.collection("notifications").document()
                    val data = mapOf<String, Any>(
                        "title" to title,
                        "body" to body,
                        "link" to link,
                        "target" to if (toAll) "all" else selectedIds.toList(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "scheduledAtMs" to (notifDelayHours.trim().toLongOrNull()
                            ?.takeIf { it > 0L }
                            ?.let { System.currentTimeMillis() + it * 3_600_000L } ?: 0L),
                        "sentBy" to OWNER_EMAIL
                    )
                    val scheduled = (data["scheduledAtMs"] as Long) > 0L
                    docRef.set(data)
                        .addOnSuccessListener {
                            if (scheduled) {
                                sending = false
                                notifStatus = "تمت جدولة الإشعار ✅ سيظهر للمستخدمين في وقته."
                                notifTitle = ""; notifBody = ""; notifLink = ""; notifDelayHours = ""
                                return@addOnSuccessListener
                            }
                            // Firestore doc is the fallback/history;
                            // now the real FCM push that arrives with
                            // the app process killed.
                            db.collection("config").document("fcm_sender").get()
                                .addOnSuccessListener { keyDoc ->
                                    val keyJson = keyDoc.getString("serviceAccountJson")
                                    if (keyJson.isNullOrBlank()) {
                                        sending = false
                                        notifStatus = "حُفظ الإشعار لكن مفتاح الإرسال FCM غير محفوظ، " +
                                            "فسيصل فقط عند فتح التطبيق. احفظ المفتاح في قسم الإعداد أعلاه."
                                    } else {
                                        scope.launch {
                                            val tokens = if (toAll) emptyList()
                                            else selected.map { it.fcmToken }
                                                .filter { it.isNotBlank() }
                                            val missing = if (toAll) 0
                                            else selected.size - tokens.size
                                            val result = FcmSender.send(
                                                serviceAccountJson = keyJson,
                                                title = title,
                                                body = body,
                                                link = link,
                                                notificationId = docRef.id,
                                                topic = if (toAll)
                                                    AdminNotifications.ALL_USERS_TOPIC
                                                else null,
                                                tokens = tokens
                                            )
                                            sending = false
                                            notifStatus = buildString {
                                                if (result.success > 0) {
                                                    append(
                                                        if (toAll) "تم الإرسال الفوري إلى كل المستخدمين ✅"
                                                        else "تم الإرسال الفوري إلى ${result.success} جهاز ✅"
                                                    )
                                                }
                                                if (result.failure > 0) {
                                                    append(" فشل الإرسال إلى ${result.failure}.")
                                                }
                                                if (missing > 0) {
                                                    append(" $missing جهاز بلا رمز إشعارات بعد، سيصله عند فتح التطبيق.")
                                                }
                                                if (result.errors.isNotEmpty()) {
                                                    append(" ")
                                                    append(result.errors.joinToString(" | "))
                                                }
                                            }
                                            if (result.success > 0) {
                                                notifTitle = ""
                                                notifBody = ""
                                                notifLink = ""
                                            }
                                        }
                                    }
                                }
                                .addOnFailureListener {
                                    sending = false
                                    notifStatus = "حُفظ الإشعار لكن تعذّرت قراءة مفتاح الإرسال FCM."
                                }
                        }
                        .addOnFailureListener {
                            sending = false
                            notifStatus = "فشل الإرسال. تحقق من الاتصال وقواعد Firestore."
                        }
                }
                notifStatus?.let {
                    Text(it, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }


        item {
            AdminSection("إعداد الإشعارات الفورية (FCM)") {
                Text(
                    when (fcmKeyConfigured) {
                        true -> "مفتاح الإرسال محفوظ ✅ الإشعارات تصل حتى والتطبيق مغلق تمامًا."
                        false -> "مفتاح الإرسال غير محفوظ بعد. بدونه يصل الإشعار فقط عند فتح التطبيق. " +
                            "للحصول عليه: افتح Firebase Console ثم إعدادات المشروع (⚙️) ثم " +
                            "حسابات الخدمة Service accounts ثم «إنشاء مفتاح خاص جديد» " +
                            "Generate new private key، وافتح الملف المحمّل وانسخ محتواه كاملًا والصقه هنا."
                        null -> "جارٍ التحقق من مفتاح الإرسال…"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                AdminField(
                    value = fcmKeyInput,
                    onValueChange = { fcmKeyInput = it },
                    label = if (fcmKeyConfigured == true) "استبدال مفتاح الإرسال (الصق JSON هنا)"
                    else "الصق محتوى ملف المفتاح JSON هنا",
                    singleLine = false,
                    modifier = Modifier.height(110.dp)
                )
                OutlinedButton(
                    enabled = !savingFcmKey && fcmKeyInput.isNotBlank(),
                    shape = NoorPillShape,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        val pasted = fcmKeyInput.trim()
                        if (!FcmSender.isValidServiceAccount(pasted)) {
                            fcmKeyStatus = "المحتوى الملصق ليس ملف مفتاح صالحًا. انسخ محتوى الملف كاملًا كما هو."
                        } else {
                            savingFcmKey = true
                            fcmKeyStatus = null
                            db.collection("config").document("fcm_sender")
                                .set(
                                    mapOf<String, Any>(
                                        "serviceAccountJson" to pasted,
                                        "updatedAt" to FieldValue.serverTimestamp()
                                    ),
                                    SetOptions.merge()
                                )
                                .addOnSuccessListener {
                                    savingFcmKey = false
                                    fcmKeyConfigured = true
                                    fcmKeyInput = ""
                                    fcmKeyStatus = "تم حفظ مفتاح الإرسال ✅"
                                }
                                .addOnFailureListener {
                                    savingFcmKey = false
                                    fcmKeyStatus = "فشل الحفظ. تحقق من الاتصال وقواعد Firestore."
                                }
                        }
                    }
                ) {
                    Text(if (savingFcmKey) "جارٍ الحفظ…" else "حفظ مفتاح الإرسال")
                }
                fcmKeyStatus?.let {
                    Text(it, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        item {
            AdminSection(
                "التحكم في محتوى التطبيق",
                "اترك الحقل فارغًا لاستعمال النص الأصلي في التطبيق. أيقونة التطبيق لا يمكن تغييرها عن بُعد."
            ) {
                AdminField(cfgTitle, { cfgTitle = it }, "سطر الترحيب في الواجهة (السلام عليكم)")
                AdminField(cfgSubtitle, { cfgSubtitle = it }, "السطر تحت الترحيب (نور القرآن • يومك مع كتاب الله)")
                AdminField(
                    cfgTopBanner, { cfgTopBanner = it },
                    "رسالة صغيرة أعلى الواجهة فقط (كامل العرض)", singleLine = false
                )
                AdminSwitchRow("إظهار الرسالة العلوية", cfgTopBannerOn) {
                    cfgTopBannerOn = it
                }
                AdminField(
                    cfgTopBannerHours,
                    { cfgTopBannerHours = it.filter { c -> c.isDigit() } },
                    "مدة ظهور الرسالة العلوية بالساعات (فارغ = دائمًا)",
                    keyboardType = KeyboardType.Number
                )
                AdminField(
                    cfgAnnouncement, { cfgAnnouncement = it },
                    "شريط إعلان في الشاشة الرئيسية", singleLine = false
                )
                AdminSwitchRow("إظهار شريط الإعلان", cfgAnnouncementOn) {
                    cfgAnnouncementOn = it
                }
                AdminField(
                    cfgAnnouncementImageUrl, { cfgAnnouncementImageUrl = it },
                    "رابط صورة الإعلان (اختياري)",
                    keyboardType = KeyboardType.Uri
                )
                AdminField(cfgWelcome, { cfgWelcome = it }, "رسالة ترحيب للمستخدم الجديد (مرة واحدة)", singleLine = false)
                AdminSwitchRow("إظهار رسالة الترحيب", cfgWelcomeOn) { cfgWelcomeOn = it }
                AdminField(cfgDailyText, { cfgDailyText = it }, "آية أو حديث اليوم في الواجهة", singleLine = false)
                AdminField(cfgHomeBtnText, { cfgHomeBtnText = it }, "نص زر الواجهة (قناتك أو بوتك)")
                AdminField(cfgHomeBtnUrl, { cfgHomeBtnUrl = it }, "رابط زر الواجهة", keyboardType = KeyboardType.Uri)
                AdminSwitchRow("إظهار زر الواجهة", cfgHomeBtnOn) { cfgHomeBtnOn = it }
                AdminField(cfgMaintenanceMsg, { cfgMaintenanceMsg = it }, "رسالة وضع الصيانة", singleLine = false)
                AdminSwitchRow("تفعيل وضع الصيانة لكل المستخدمين", cfgMaintenanceOn) { cfgMaintenanceOn = it }
                AdminField(cfgBanned, { cfgBanned = it }, "أجهزة محظورة (معرفات مفصولة بفاصلة)", singleLine = false)
                AdminField(
                    cfgColorHex, { cfgColorHex = it },
                    "اللون الأساسي بصيغة HEX مثال: 0E5A47"
                )
            }
        }

        item {
            AdminSection(
                "أيقونة التطبيق وصورة المسجد في الواجهة",
                "المقاسات المطلوبة: صورة المسجد في الواجهة ${ImageRequirements.HERO_REQUIRED} بكسل " +
                    "(بانوراما 21:8)، وأيقونة التطبيق ${ImageRequirements.ICON_REQUIRED} بكسل (مربعة). " +
                    "الصورة ذات المقاس غير المناسب لا يمكن تعيينها، وسيظهر لك المقاس المطلوب. " +
                    "أيقونة المشغّل يغيّرها الاختيار بين الأيقونات المدمجة أدناه فعليًا على هواتف المستخدمين، " +
                    "لأن أندرويد لا يسمح بأيقونة مشغّل من صورة خارجية؛ والصورة المخصصة تظهر داخل التطبيق."
            ) {
                Text("أيقونة المشغّل:", style = MaterialTheme.typography.bodyMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        AppIconManager.CHOICE_BLUE to "الأزرق الليلي",
                        AppIconManager.CHOICE_EMERALD to "الزمردي الذهبي"
                    ).forEach { (choice, label) ->
                        FilterChip(
                            selected = cfgIconChoice == choice,
                            onClick = { cfgIconChoice = choice },
                            label = { Text(label) }
                        )
                    }
                }
                Text(
                    "صورة المسجد في الواجهة (${ImageRequirements.HERO_REQUIRED} بكسل):",
                    style = MaterialTheme.typography.bodyMedium
                )
                if (cfgHeroImageUrl.isNotBlank()) {
                    coil.compose.AsyncImage(
                        model = cfgHeroImageUrl.trim(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(90.dp)
                    )
                }
                OutlinedButton(
                    onClick = { heroImagePicker.launch("image/*") },
                    enabled = uploadingImage == null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (uploadingImage == "hero") "جارٍ رفع صورة المسجد…"
                        else "اختيار صورة المسجد من المعرض"
                    )
                }
                if (cfgHeroImageUrl.isNotBlank()) {
                    TextButton(onClick = { clearPickedImage("hero") }) {
                        Text("إزالة صورة المسجد والرجوع إلى الأصلية")
                    }
                }
                Text(
                    "صورة أيقونة مخصصة داخل التطبيق (${ImageRequirements.ICON_REQUIRED} بكسل مربعة، اختياري):",
                    style = MaterialTheme.typography.bodyMedium
                )
                if (cfgIconImageUrl.isNotBlank()) {
                    coil.compose.AsyncImage(
                        model = cfgIconImageUrl.trim(),
                        contentDescription = null,
                        modifier = Modifier.size(72.dp)
                    )
                }
                OutlinedButton(
                    onClick = { iconImagePicker.launch("image/*") },
                    enabled = uploadingImage == null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (uploadingImage == "icon") "جارٍ رفع صورة الأيقونة…"
                        else "اختيار صورة الأيقونة من المعرض"
                    )
                }
                if (cfgIconImageUrl.isNotBlank()) {
                    TextButton(onClick = { clearPickedImage("icon") }) {
                        Text("إزالة صورة الأيقونة")
                    }
                }
                // Lantern switches apply AT ONCE on toggle (no save
                // button): persist locally, re-post the prayer
                // notification without/with the lantern immediately,
                // and merge the two fields into Firestore for users.
                fun applyLanternSwitches(rain: Boolean, notif: Boolean) {
                    RemoteConfigStore.applyLanternToggles(rain, notif, adminContext)
                    com.example.prayer.PrayerAlarmStore.refreshCountdown(adminContext)
                    db.collection("config").document("app").set(
                        mapOf(
                            "lanternRainEnabled" to rain,
                            "notificationLanternEnabled" to notif
                        ),
                        SetOptions.merge()
                    )
                }
                AdminSwitchRow("مطر الفوانيس في التطبيق", cfgLanternRain) {
                    cfgLanternRain = it
                    applyLanternSwitches(it, cfgNotificationLantern)
                }
                AdminSwitchRow("فانوس إشعار الصلاة المتأرجح", cfgNotificationLantern) {
                    cfgNotificationLantern = it
                    applyLanternSwitches(cfgLanternRain, it)
                }
                AdminPrimaryButton(
                    text = if (savingConfig) "جارٍ الحفظ…" else "حفظ الأيقونة والصورة وتطبيقهما",
                    enabled = !savingConfig,
                    busy = savingConfig
                ) { saveConfig() }
                configStatus?.let {
                    Text(it, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        item {
            AdminSection(
                "التحكم في كل سطر في التطبيق",
                "كل سطر ظاهر في التطبيق له حقل هنا: الصلاة على النبي، الترحيب، " +
                    "بطاقات الواجهة، أسماء الأقسام وشريط التنقل وعناوين الشاشات. " +
                    "اترك الحقل فارغًا لاستعمال النص الأصلي، ثم اضغط حفظ التغييرات " +
                    "فيطبق مباشرة دون تحديث التطبيق."
            ) {
                AdminField(
                    textSearch, { textSearch = it },
                    "ابحث عن سطر (مثال: الصلاة على النبي أو الرئيسية)"
                )
                AdminPrimaryButton(
                    text = if (savingConfig) "جارٍ الحفظ…" else "حفظ التغييرات وتطبيقها",
                    enabled = !savingConfig,
                    busy = savingConfig
                ) { saveConfig() }
                configStatus?.let {
                    Text(it, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        items(
            allAdminTextLines().filter { line ->
                textSearch.isBlank() ||
                    line.label.contains(textSearch.trim()) ||
                    line.defaultAr.contains(textSearch.trim()) ||
                    line.key.contains(textSearch.trim(), ignoreCase = true)
            },
            key = { it.key }
        ) { line ->
            AdminField(
                value = cfgTexts[line.key] ?: "",
                onValueChange = { value ->
                    cfgTexts = cfgTexts + (line.key to value)
                },
                label = "${line.label} — الأصلي: ${line.defaultAr}"
            )
        }

        item {
            val ctx = LocalContext.current
            AdminSection(
                "التحديثات",
                "عند إدخال رقم إصدار أكبر من إصدار المستخدم مع رابط APK على GitHub، تظهر له نافذة " +
                    "«يتوفر تحديث جديد» عند فتح التطبيق ويحمّل التحديث من داخله. " +
                    "إصدار هذا التطبيق الحالي: " +
                    "${com.example.update.AppUpdateChecker.currentVersionName(ctx)} " +
                    "(رقم ${com.example.update.AppUpdateChecker.currentVersionCode(ctx)}). " +
                    "اترك رقم الإصدار فارغًا لإيقاف نافذة التحديث."
            ) {
                AdminField(
                    cfgUpdateVersionCode,
                    { cfgUpdateVersionCode = it.filter { c -> c.isDigit() } },
                    "رقم إصدار التحديث (versionCode)",
                    keyboardType = KeyboardType.Number
                )
                AdminField(
                    cfgUpdateVersionName, { cfgUpdateVersionName = it },
                    "اسم إصدار التحديث مثال: 1.19"
                )
                AdminField(
                    cfgUpdateApkUrl, { cfgUpdateApkUrl = it },
                    "رابط تحميل APK (GitHub)",
                    keyboardType = KeyboardType.Uri
                )
                AdminField(
                    cfgUpdateMessage, { cfgUpdateMessage = it },
                    "ما الجديد في هذا التحديث (سطر لكل نقطة)", singleLine = false
                )
                AdminSwitchRow("تحديث إجباري (لا يمكن تأجيله)", cfgUpdateMandatory) {
                    cfgUpdateMandatory = it
                }
                AdminField(
                    cfgUpdateLink, { cfgUpdateLink = it },
                    "رابط إضافي في الإعدادات (اختياري)",
                    keyboardType = KeyboardType.Uri
                )
                AdminPrimaryButton(
                    text = if (savingConfig) "جارٍ الحفظ…" else "حفظ التغييرات",
                    enabled = !savingConfig,
                    busy = savingConfig
                ) {
                    saveConfig()
                }
                configStatus?.let {
                    Text(it, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        item {
            val ctx = LocalContext.current
            AdminSection(
                "نسخة احتياطية من الإعدادات",
                "انسخ الإعدادات الحالية واحتفظ بها، أو الصق نسخة سابقة واستعدها."
            ) {
                AdminField(backupText, { backupText = it }, "نص النسخة الاحتياطية", singleLine = false)
                AdminPrimaryButton(text = "نسخ الإعدادات الحالية", enabled = true, busy = false) {
                    val json = org.json.JSONObject(
                        mapOf(
                            "appTitle" to cfgTitle, "appSubtitle" to cfgSubtitle,
                            "announcement" to cfgAnnouncement, "topBannerText" to cfgTopBanner,
                            "welcomeText" to cfgWelcome, "dailyText" to cfgDailyText,
                            "homeButtonText" to cfgHomeBtnText, "homeButtonUrl" to cfgHomeBtnUrl,
                            "maintenanceMessage" to cfgMaintenanceMsg,
                            "primaryColorHex" to cfgColorHex,
                            "texts" to org.json.JSONObject(cfgTexts)
                        )
                    ).toString()
                    backupText = json
                    val clipboard = ctx.getSystemService(android.content.Context.CLIPBOARD_SERVICE)
                        as android.content.ClipboardManager
                    clipboard.setPrimaryClip(android.content.ClipData.newPlainText("noor-admin-backup", json))
                    configStatus = "تم نسخ النسخة الاحتياطية ✅"
                }
                AdminPrimaryButton(text = "استعادة النسخة الملصقة", enabled = backupText.isNotBlank(), busy = false) {
                    runCatching {
                        val json = org.json.JSONObject(backupText)
                        cfgTitle = json.optString("appTitle")
                        cfgSubtitle = json.optString("appSubtitle")
                        cfgAnnouncement = json.optString("announcement")
                        cfgTopBanner = json.optString("topBannerText")
                        cfgWelcome = json.optString("welcomeText")
                        cfgDailyText = json.optString("dailyText")
                        cfgHomeBtnText = json.optString("homeButtonText")
                        cfgHomeBtnUrl = json.optString("homeButtonUrl")
                        cfgMaintenanceMsg = json.optString("maintenanceMessage")
                        cfgColorHex = json.optString("primaryColorHex")
                        json.optJSONObject("texts")?.let { textsJson ->
                            cfgTexts = buildMap {
                                textsJson.keys().forEach { key ->
                                    put(key, textsJson.optString(key))
                                }
                            }
                        }
                        configStatus = "تمت الاستعادة في الحقول، اضغط حفظ التغييرات لتطبيقها."
                    }.onFailure { configStatus = "نص النسخة غير صالح." }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onSignOut,
                shape = NoorPillShape,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("تسجيل الخروج")
            }
        }
    }
}
