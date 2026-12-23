package com.example.admin

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.Timestamp
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

/** The only account allowed into the admin panel. */
const val OWNER_EMAIL = "longermillk@gmail.com"

/**
 * Remotely editable app content, stored in Firestore doc `config/app`.
 * Empty strings mean "use the built-in default".
 */
data class AppRemoteConfig(
    val appTitle: String = "",
    val appSubtitle: String = "",
    val announcement: String = "",
    val announcementEnabled: Boolean = false,
    /** Optional banner image URL shown with the announcement on Home. */
    val announcementImageUrl: String = "",
    val primaryColorHex: String = "",
    val updateMessage: String = "",
    val updateLink: String = "",
    /** In-app update prompt (admin panel "التحديثات" section). 0/blank = off. */
    val updateVersionCode: Long = 0L,
    val updateVersionName: String = "",
    val updateApkUrl: String = "",
    val updateMandatory: Boolean = false,
    /** Small full-width message at the very top of Home only. */
    val topBannerText: String = "",
    val topBannerEnabled: Boolean = false,
    /** Epoch ms when the top banner stops showing; 0 = always. */
    val topBannerUntilMs: Long = 0L,
    val welcomeText: String = "",
    val welcomeEnabled: Boolean = false,
    val homeButtonText: String = "",
    val homeButtonUrl: String = "",
    val homeButtonEnabled: Boolean = false,
    val maintenanceEnabled: Boolean = false,
    val maintenanceMessage: String = "",
    val dailyText: String = "",
    val bannedDeviceIds: List<String> = emptyList(),
    /** Owner-edited app lines (admin panel "كل سطر في التطبيق"),
     *  key -> replacement text. Blank/absent = built-in default. */
    val texts: Map<String, String> = emptyMap(),
    /** Home hero mosque image URL (admin, validated 1680×640). */
    val heroImageUrl: String = "",
    /** Launcher icon choice: "blue" or "emerald" (bundled aliases). */
    val iconChoice: String = "",
    /** Custom icon artwork URL (validated square), shown in-app. */
    val iconImageUrl: String = "",
    /** Lantern rain over the app (admin toggle, default on). */
    val lanternRainEnabled: Boolean = true,
    /** Swaying lantern in the prayer notification (admin toggle). */
    val notificationLanternEnabled: Boolean = true
)

/** Live listener on `config/app`; falls back to defaults when offline/absent. */
object RemoteConfigStore {
    private val _config = MutableStateFlow(AppRemoteConfig())
    val config: StateFlow<AppRemoteConfig> = _config.asStateFlow()

    private var registration: ListenerRegistration? = null
    private var appContext: Context? = null

    private const val CACHE_PREFS = "remote_config_cache"
    private const val KEY_TEXTS_JSON = "texts_json"
    private const val KEY_LANTERN_RAIN = "lantern_rain_enabled"
    private const val KEY_LANTERN_NOTIF = "notification_lantern_enabled"

    /** Apply owner-edited lines immediately on this device (admin save
     *  success) and persist them, so the edit shows in the app at once
     *  and survives restarts/offline until Firestore confirms. */
    /**
     * Apply admin lantern toggles immediately on this device AND persist
     * them. Persistence is essential: the prayer notification is often
     * re-posted from a receiver in a fresh process where the Firestore
     * listener never ran, so an in-memory-only toggle fell back to the
     * default (on) and the lantern kept showing after being turned off.
     */
    fun applyLanternToggles(rain: Boolean, notification: Boolean, context: Context? = null) {
        if (context != null) appContext = context.applicationContext
        _config.value = _config.value.copy(
            lanternRainEnabled = rain,
            notificationLanternEnabled = notification
        )
        appContext?.let { ctx ->
            runCatching {
                ctx.getSharedPreferences(CACHE_PREFS, Context.MODE_PRIVATE).edit()
                    .putBoolean(KEY_LANTERN_RAIN, rain)
                    .putBoolean(KEY_LANTERN_NOTIF, notification)
                    .apply()
            }
        }
    }

    /** Persisted lantern toggles, readable from any process/receiver. */
    fun lanternToggles(context: Context): Pair<Boolean, Boolean> {
        val prefs = context.getSharedPreferences(CACHE_PREFS, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_LANTERN_RAIN, _config.value.lanternRainEnabled) to
            prefs.getBoolean(KEY_LANTERN_NOTIF, _config.value.notificationLanternEnabled)
    }

    private fun loadCachedLanternToggles() {
        val ctx = appContext ?: return
        val (rain, notif) = lanternToggles(ctx)
        _config.value = _config.value.copy(
            lanternRainEnabled = rain, notificationLanternEnabled = notif
        )
    }

    /** Apply admin-picked hero/icon images immediately on this device. */
    fun applyImages(heroImageUrl: String, iconImageUrl: String) {
        _config.value = _config.value.copy(
            heroImageUrl = heroImageUrl.trim(),
            iconImageUrl = iconImageUrl.trim()
        )
    }

    fun applyTexts(texts: Map<String, String>) {
        val clean = texts.mapValues { it.value.trim() }.filterValues { it.isNotEmpty() }
        _config.value = _config.value.copy(texts = clean)
        persistTexts(clean)
    }

    private fun persistTexts(texts: Map<String, String>) {
        val ctx = appContext ?: return
        runCatching {
            val json = org.json.JSONObject(texts).toString()
            ctx.getSharedPreferences(CACHE_PREFS, Context.MODE_PRIVATE)
                .edit().putString(KEY_TEXTS_JSON, json).apply()
        }
    }

    private fun loadCachedTexts(): Map<String, String> {
        val ctx = appContext ?: return emptyMap()
        return runCatching {
            val raw = ctx.getSharedPreferences(CACHE_PREFS, Context.MODE_PRIVATE)
                .getString(KEY_TEXTS_JSON, null) ?: return emptyMap()
            val json = org.json.JSONObject(raw)
            buildMap {
                json.keys().forEach { key ->
                    json.optString(key).trim().takeIf { it.isNotEmpty() }
                        ?.let { put(key, it) }
                }
            }
        }.getOrDefault(emptyMap())
    }

    fun start(context: Context? = null) {
        if (context != null) appContext = context.applicationContext
        loadCachedLanternToggles()
        if (_config.value.texts.isEmpty()) {
            val cached = loadCachedTexts()
            if (cached.isNotEmpty()) _config.value = _config.value.copy(texts = cached)
        }
        if (registration != null) return
        registration = runCatching {
            FirebaseFirestore.getInstance()
                .collection("config").document("app")
                .addSnapshotListener { snapshot, _ ->
                    if (snapshot != null && snapshot.exists()) {
                        val previousNotifLantern = _config.value.notificationLanternEnabled
                        _config.value = AppRemoteConfig(
                            appTitle = snapshot.getString("appTitle").orEmpty(),
                            appSubtitle = snapshot.getString("appSubtitle").orEmpty(),
                            announcement = snapshot.getString("announcement").orEmpty(),
                            announcementEnabled = snapshot.getBoolean("announcementEnabled") ?: false,
                            announcementImageUrl = snapshot.getString("announcementImageUrl").orEmpty(),
                            primaryColorHex = snapshot.getString("primaryColorHex").orEmpty(),
                            updateMessage = snapshot.getString("updateMessage").orEmpty(),
                            updateLink = snapshot.getString("updateLink").orEmpty(),
                            updateVersionCode = snapshot.getLong("updateVersionCode") ?: 0L,
                            updateVersionName = snapshot.getString("updateVersionName").orEmpty(),
                            updateApkUrl = snapshot.getString("updateApkUrl").orEmpty(),
                            updateMandatory = snapshot.getBoolean("updateMandatory") ?: false,
                            topBannerText = snapshot.getString("topBannerText").orEmpty(),
                            topBannerEnabled = snapshot.getBoolean("topBannerEnabled") ?: false,
                            topBannerUntilMs = snapshot.getLong("topBannerUntilMs") ?: 0L,
                            welcomeText = snapshot.getString("welcomeText").orEmpty(),
                            welcomeEnabled = snapshot.getBoolean("welcomeEnabled") ?: false,
                            homeButtonText = snapshot.getString("homeButtonText").orEmpty(),
                            homeButtonUrl = snapshot.getString("homeButtonUrl").orEmpty(),
                            homeButtonEnabled = snapshot.getBoolean("homeButtonEnabled") ?: false,
                            maintenanceEnabled = snapshot.getBoolean("maintenanceEnabled") ?: false,
                            maintenanceMessage = snapshot.getString("maintenanceMessage").orEmpty(),
                            dailyText = snapshot.getString("dailyText").orEmpty(),
                            bannedDeviceIds = (snapshot.get("bannedDeviceIds") as? List<*>)
                                ?.mapNotNull { it as? String } ?: emptyList(),
                            texts = (snapshot.get("texts") as? Map<*, *>)
                                ?.entries
                                ?.mapNotNull { (k, v) ->
                                    val key = k as? String ?: return@mapNotNull null
                                    val value = (v as? String)?.trim()
                                        ?.takeIf { it.isNotEmpty() }
                                        ?: return@mapNotNull null
                                    key to value
                                }?.toMap() ?: emptyMap(),
                            heroImageUrl = snapshot.getString("heroImageUrl").orEmpty(),
                            iconChoice = snapshot.getString("iconChoice").orEmpty(),
                            iconImageUrl = snapshot.getString("iconImageUrl").orEmpty(),
                            lanternRainEnabled = snapshot.getBoolean("lanternRainEnabled") ?: true,
                            notificationLanternEnabled =
                                snapshot.getBoolean("notificationLanternEnabled") ?: true
                        ).also {
                            persistTexts(it.texts)
                            // Keep the persisted copy (read by receivers in
                            // fresh processes) in sync with Firestore.
                            applyLanternToggles(it.lanternRainEnabled, it.notificationLanternEnabled)
                            // Turning the notification lantern off/on must
                            // show at once, not at the next prayer: re-post.
                            if (it.notificationLanternEnabled != previousNotifLantern) {
                                appContext?.let { ctx ->
                                    runCatching {
                                        com.example.prayer.PrayerAlarmStore.refreshCountdown(ctx)
                                    }
                                }
                            }
                        }
                    }
                }
        }.getOrNull()
    }
}

/**
 * Owner notifications, two delivery paths with shared dedupe:
 * 1. Real FCM push (data-only, high priority) so notifications arrive
 *    even when the app process is killed. Every install subscribes to
 *    topic [ALL_USERS_TOPIC] and registers its FCM token in `devices`
 *    for targeted sends. See [NoorMessagingService] and [FcmSender].
 * 2. Firestore listener fallback: the admin also writes docs to
 *    `notifications`; each app listens for newer docs aimed at all
 *    devices or at its own install id. Missed ones are picked up on
 *    the next app start via the stored last-seen time.
 * Both paths carry the same notification id and [showNotification]
 * dedupes by id (persisted), so nothing shows twice.
 */
object AdminNotifications {
    private const val PREFS = "admin_notifications"
    private const val KEY_DEVICE_ID = "device_id"
    private const val KEY_REGISTERED = "registered_once"
    private const val KEY_LAST_SEEN_MS = "last_seen_notification_ms"
    private const val KEY_SHOWN_IDS = "shown_notification_ids"
    private const val CHANNEL_ID = "admin_notifications"

    /** FCM topic every install subscribes to for broadcast sends. */
    const val ALL_USERS_TOPIC = "all_users"

    private var registration: ListenerRegistration? = null

    fun deviceId(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs.getString(KEY_DEVICE_ID, null)?.let { return it }
        val id = UUID.randomUUID().toString()
        prefs.edit().putString(KEY_DEVICE_ID, id).apply()
        return id
    }

    fun start(context: Context) {
        val appContext = context.applicationContext
        runCatching {
            FirebaseMessaging.getInstance().subscribeToTopic(ALL_USERS_TOPIC)
        }
        registerDevice(appContext)
        listen(appContext)
    }

    /** Called by [NoorMessagingService] when FCM rotates the token. */
    fun updateFcmToken(context: Context, token: String) {
        val appContext = context.applicationContext
        runCatching {
            FirebaseMessaging.getInstance().subscribeToTopic(ALL_USERS_TOPIC)
        }
        writeDevice(appContext, token)
    }

    private fun registerDevice(context: Context) {
        // Fetch the current FCM token, then register with it. If the
        // token fetch fails (no Play services etc.) still register so
        // the Firestore fallback and device list keep working.
        val fetched = runCatching {
            FirebaseMessaging.getInstance().token
                .addOnCompleteListener { task ->
                    writeDevice(context, if (task.isSuccessful) task.result else null)
                }
        }
        if (fetched.isFailure) writeDevice(context, null)
    }

    private fun writeDevice(context: Context, fcmToken: String?) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val firstTime = !prefs.getBoolean(KEY_REGISTERED, false)
        val versionName = runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull() ?: ""
        val data = mutableMapOf<String, Any>(
            "model" to "${Build.MANUFACTURER} ${Build.MODEL}".trim(),
            "androidVersion" to (Build.VERSION.RELEASE ?: ""),
            "appVersion" to versionName,
            "lastSeen" to FieldValue.serverTimestamp()
        )
        if (!fcmToken.isNullOrBlank()) data["fcmToken"] = fcmToken
        if (firstTime) data["createdAt"] = FieldValue.serverTimestamp()
        runCatching {
            FirebaseFirestore.getInstance()
                .collection("devices").document(deviceId(context))
                .set(data, com.google.firebase.firestore.SetOptions.merge())
                .addOnSuccessListener {
                    prefs.edit().putBoolean(KEY_REGISTERED, true).apply()
                }
        }
    }

    private fun listen(context: Context) {
        if (registration != null) return
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        // First run: start from now so old notifications don't flood in.
        if (!prefs.contains(KEY_LAST_SEEN_MS)) {
            prefs.edit().putLong(KEY_LAST_SEEN_MS, System.currentTimeMillis()).apply()
        }
        var lastSeenMs = prefs.getLong(KEY_LAST_SEEN_MS, System.currentTimeMillis())
        val myId = deviceId(context)

        registration = runCatching {
            FirebaseFirestore.getInstance()
                .collection("notifications")
                .whereGreaterThan("createdAt", Timestamp(lastSeenMs / 1000, ((lastSeenMs % 1000) * 1_000_000).toInt()))
                .orderBy("createdAt")
                .addSnapshotListener { snapshot, _ ->
                    if (snapshot == null) return@addSnapshotListener
                    var maxSeenMs = lastSeenMs
                    for (change in snapshot.documentChanges) {
                        if (change.type != DocumentChange.Type.ADDED) continue
                        val doc = change.document
                        val createdMs = doc.getTimestamp("createdAt")?.toDate()?.time
                            ?: System.currentTimeMillis()
                        if (createdMs > maxSeenMs) maxSeenMs = createdMs
                        if (createdMs <= lastSeenMs) continue
                        val target = doc.get("target")
                        val forMe = target == "all" ||
                            (target is List<*> && target.contains(myId))
                        val scheduledMs = doc.getLong("scheduledAtMs") ?: 0L
                        if (forMe && scheduledMs > System.currentTimeMillis()) {
                            scheduleNotification(
                                context, doc.id,
                                doc.getString("title").orEmpty(),
                                doc.getString("body").orEmpty(),
                                doc.getString("link").orEmpty(), scheduledMs
                            )
                        } else if (forMe) {
                            showNotification(
                                context,
                                doc.id,
                                doc.getString("title").orEmpty(),
                                doc.getString("body").orEmpty(),
                                doc.getString("link").orEmpty()
                            )
                        }
                    }
                    if (maxSeenMs > lastSeenMs) {
                        lastSeenMs = maxSeenMs
                        prefs.edit().putLong(KEY_LAST_SEEN_MS, maxSeenMs).apply()
                    }
                }
        }.getOrNull()
    }

    fun scheduleNotification(
        context: Context, docId: String, title: String, body: String, link: String, atMs: Long
    ) {
        runCatching {
            val intent = Intent(context, AdminScheduledReceiver::class.java).apply {
                putExtra("id", docId); putExtra("title", title)
                putExtra("body", body); putExtra("link", link)
            }
            val pending = PendingIntent.getBroadcast(
                context, docId.hashCode(), intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val am = context.getSystemService(Context.ALARM_SERVICE) as android.app.AlarmManager
            am.setAndAllowWhileIdle(android.app.AlarmManager.RTC_WAKEUP, atMs, pending)
        }
    }

    /**
     * Posts a local notification unless this id was already shown via
     * either delivery path (FCM or Firestore listener). Shown ids are
     * persisted (capped) so dedupe survives process death.
     */
    fun showNotification(
        context: Context,
        docId: String,
        title: String,
        body: String,
        link: String
    ) {
        if (title.isBlank() && body.isBlank()) return
        if (docId.isNotBlank() && !markShownIfNew(context, docId)) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            nm.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ID,
                    "إشعارات نور القرآن",
                    NotificationManager.IMPORTANCE_HIGH
                )
            )
        }
        val intent = if (link.isNotBlank()) {
            Intent(Intent.ACTION_VIEW, Uri.parse(link))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        } else {
            Intent(context, com.example.MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        val pending = PendingIntent.getActivity(
            context, docId.hashCode(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(com.example.R.mipmap.ic_launcher)
            .setContentTitle(title.ifBlank { "نور القرآن" })
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(pending)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()
        runCatching {
            NotificationManagerCompat.from(context).notify(docId.hashCode(), notification)
        }
    }

    @Synchronized
    private fun markShownIfNew(context: Context, id: String): Boolean {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val shown = prefs.getStringSet(KEY_SHOWN_IDS, emptySet())?.toMutableSet()
            ?: mutableSetOf()
        if (id in shown) return false
        shown.add(id)
        // Keep the set bounded; ids are only needed around delivery time.
        val trimmed = if (shown.size > 200) shown.toList().takeLast(100).toSet() else shown
        prefs.edit().putStringSet(KEY_SHOWN_IDS, trimmed).apply()
        return true
    }
}


class AdminScheduledReceiver : android.content.BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        AdminNotifications.showNotification(
            context,
            intent.getStringExtra("id").orEmpty(),
            intent.getStringExtra("title").orEmpty(),
            intent.getStringExtra("body").orEmpty(),
            intent.getStringExtra("link").orEmpty()
        )
    }
}
