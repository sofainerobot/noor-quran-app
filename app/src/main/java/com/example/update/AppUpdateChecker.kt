package com.example.update

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.core.content.FileProvider
import java.io.File
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class UpdateDownloadProgress(
    val fraction: Float?,
    val downloadedBytes: Long,
    val totalBytes: Long,
    val bytesPerSecond: Long
)

data class AppUpdateInfo(val versionCode: Long, val versionName: String, val apkUrl: String = AppUpdateChecker.APK_URL, val notes: List<String> = emptyList(), val notesEn: List<String> = emptyList(), val mandatory: Boolean = false)

/**
 * Update check against version.json in the app's GitHub repo. When a newer
 * versionCode exists, the user is prompted in-app and by notification;
 * tapping downloads the APK from GitHub inside the app (progress shown)
 * and triggers the system installer directly — in-app only.
 * To ship an update: bump versionCode/versionName in app/build.gradle.kts
 * AND version.json (apk field = GitHub release asset).
 */
object AppUpdateChecker {
    const val APK_URL =
        "https://github.com/sofainerobot/noor-quran-app/releases/download/apk-latest/noor-quran.apk"
    const val EXTRA_OPEN_UPDATE = "open_update"
    private const val VERSION_URL =
        "https://raw.githubusercontent.com/sofainerobot/noor-quran-app/professional-redesign/version.json"
    private const val PREFS = "app_update"
    private const val KEY_LAST_CHECK = "last_check_ms"
    private const val KEY_NOTIFIED_CODE = "notified_code"
    private const val NOTIFICATION_ID = 7701
    private const val NOTIF_CHANNEL = "app_updates"

    /**
     * Only GitHub-hosted APKs are ever downloaded/installed, even if
     * version.json were tampered with. Redirect targets of GitHub release
     * assets live on the two asset hosts below.
     */
    fun isAllowedApkUrl(url: String): Boolean = runCatching {
        val parsed = URL(url)
        parsed.protocol == "https" && parsed.host in setOf(
            "github.com",
            "objects.githubusercontent.com",
            "release-assets.githubusercontent.com"
        )
    }.getOrDefault(false)

    private fun isPlausibleApk(file: File): Boolean =
        file.exists() && file.length() > 1_000_000L && runCatching {
            file.inputStream().use { it.read() == 'P'.code && it.read() == 'K'.code }
        }.getOrDefault(false)

    fun currentVersionCode(context: Context): Long = runCatching {
        val info = context.packageManager.getPackageInfo(context.packageName, 0)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) info.longVersionCode
        else @Suppress("DEPRECATION") info.versionCode.toLong()
    }.getOrDefault(1L)

    fun currentVersionName(context: Context): String = runCatching {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0"
    }.getOrDefault("1.0")

    /** Blocking network fetch; call from IO. Returns update info or null (also null on failure/no update). */
    fun fetchUpdate(context: Context): AppUpdateInfo? = runCatching {
        // Cache-buster: raw CDN can serve a stale version.json for minutes.
        val conn = (URL("$VERSION_URL?t=${System.currentTimeMillis()}").openConnection() as HttpURLConnection).apply {
            connectTimeout = 10_000
            readTimeout = 10_000
            setRequestProperty("User-Agent", "NoorQuran-Android")
            setRequestProperty("Cache-Control", "no-cache")
        }
        val body = conn.inputStream.bufferedReader().use { it.readText() }
        val json = JSONObject(body)
        val code = json.optLong("versionCode", 0L)
        if (code <= currentVersionCode(context)) return null
        AppUpdateInfo(
            versionCode = code,
            versionName = json.optString("versionName", code.toString()),
            apkUrl = json.optString("apk", APK_URL).ifBlank { APK_URL }
                .takeIf { isAllowedApkUrl(it) } ?: APK_URL,
            notes = json.optJSONArray("notes")?.let { arr ->
                List(arr.length()) { arr.optString(it) }.filter { it.isNotBlank() }
            } ?: emptyList(),
            notesEn = json.optJSONArray("notesEn")?.let { arr ->
                List(arr.length()) { arr.optString(it) }.filter { it.isNotBlank() }
            } ?: emptyList()
        )
    }.getOrNull()

    suspend fun check(context: Context, force: Boolean = false): AppUpdateInfo? {
        // Always check on app open: the old 6h throttle hid a release
        // published after the previous check, so no prompt appeared.
        var update = withContext(Dispatchers.IO) { fetchUpdate(context) }
        if (update == null) {
            // One retry for a weak connection / transient failure.
            kotlinx.coroutines.delay(2_500)
            update = withContext(Dispatchers.IO) { fetchUpdate(context) }
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putLong(KEY_LAST_CHECK, System.currentTimeMillis()).apply()
        if (update != null) notifyIfNew(context, update)
        return update
    }

    @Synchronized
    fun notifyIfNew(context: Context, update: AppUpdateInfo) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (prefs.getLong(KEY_NOTIFIED_CODE, 0L) >= update.versionCode) return
        // commit (not apply): parallel background/app-open checks must
        // not all read the old value and notify for the same version.
        prefs.edit().putLong(KEY_NOTIFIED_CODE, update.versionCode).commit()
        showNotification(context, update)
    }

    fun showNotification(context: Context, update: AppUpdateInfo) {
        val arabic = com.example.prayer.PrayerAlarmStore.isArabicUi(context)
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            nm.createNotificationChannel(
                NotificationChannel(
                    NOTIF_CHANNEL,
                    if (arabic) "تحديثات التطبيق" else "App updates",
                    NotificationManager.IMPORTANCE_DEFAULT
                )
            )
        }
        val openIntent = Intent(context, com.example.MainActivity::class.java)
            .putExtra(EXTRA_OPEN_UPDATE, true)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val pending = PendingIntent.getActivity(
            context, NOTIFICATION_ID, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, NOTIF_CHANNEL)
            .setSmallIcon(com.example.R.mipmap.ic_launcher)
            .setContentTitle(if (arabic) "🌙 تحديث جديد لتطبيق نور القرآن" else "🌙 New Noor Quran update")
            // Standing rule (2026-12-22): the notification only says an
            // update exists; what was fixed («واش جديد») shows only in
            // the in-app update card, never in the notification.
            .setContentText(
                if (arabic) "يوجد تحديث جديد، افتح التطبيق وحمّله من داخله."
                else "A new update is available. Open the app to download it."
            )
            .setContentIntent(pending)
            .setAutoCancel(true)
            .build()
        runCatching { NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification) }
    }

    /**
     * Background check every 15 minutes via inexact alarm (no extra
     * dependency), so an update notification arrives right after a new
     * release is ready instead of up to a day later. notifyIfNew still
     * notifies only once per version.
     */
    fun schedulePeriodicCheck(context: Context) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AppUpdateReceiver::class.java)
        val pending = PendingIntent.getBroadcast(
            context, 7702, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        runCatching {
            // One-shot allow-while-idle chain (rescheduled by the receiver):
            // inexact repeating alarms are batched/delayed for hours by
            // Doze, so the update message only appeared after opening app.
            val at = System.currentTimeMillis() + 5 * 60 * 1000L
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || am.canScheduleExactAlarms()) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
            } else {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
            }
        }
    }


    enum class InstallResult { STARTED, NEED_PERMISSION, FAILED }

    /** APK size in bytes via HEAD (follows GitHub redirect), 0 if unknown. */
    suspend fun fetchApkSize(update: AppUpdateInfo): Long = withContext(Dispatchers.IO) {
        runCatching {
            val conn = (URL(update.apkUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                requestMethod = "HEAD"
                connectTimeout = 10_000
                readTimeout = 10_000
                setRequestProperty("User-Agent", "NoorQuran-Android")
            }
            try { conn.contentLengthLong.coerceAtLeast(0L) } finally { conn.disconnect() }
        }.getOrDefault(0L)
    }

    /**
     * Downloads the update APK from GitHub inside the app, reporting
     * progress 0f..1f (null = unknown total). Returns the downloaded file.
     */
    suspend fun downloadApk(
        context: Context,
        update: AppUpdateInfo,
        onProgress: (UpdateDownloadProgress) -> Unit
    ): File = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "updates").apply { mkdirs() }
        require(isAllowedApkUrl(update.apkUrl)) { "Update URL host is not allowed" }
        val target = File(dir, "noor-quran-${update.versionCode}.apk")
        if (target.exists() && !isPlausibleApk(target)) {
            // Corrupt/truncated cache must not loop install failures forever.
            target.delete()
        }
        if (isPlausibleApk(target)) {
            withContext(Dispatchers.Main) {
                onProgress(UpdateDownloadProgress(1f, target.length(), target.length(), 0L))
            }
            return@withContext target
        }
        val part = File(dir, target.name + ".part")
        part.delete()
        var conn: HttpURLConnection? = null
        try {
            conn = (URL(update.apkUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = 15_000
                readTimeout = 30_000
                setRequestProperty("User-Agent", "NoorQuran-Android")
            }
            if (conn.responseCode !in 200..299) error("HTTP ${conn.responseCode}")
            val total = conn.contentLengthLong
            var done = 0L
            val startMs = System.currentTimeMillis()
            var lastEmitMs = 0L
            conn.inputStream.use { input ->
                part.outputStream().use { out ->
                    val buf = ByteArray(64 * 1024)
                    while (true) {
                        val n = input.read(buf)
                        if (n <= 0) break
                        out.write(buf, 0, n)
                        done += n
                        val nowMs = System.currentTimeMillis()
                        if (nowMs - lastEmitMs >= 150L || (total > 0 && done >= total)) {
                            lastEmitMs = nowMs
                            val elapsed = (nowMs - startMs).coerceAtLeast(1L)
                            val speed = done * 1000L / elapsed
                            withContext(Dispatchers.Main) {
                                onProgress(
                                    UpdateDownloadProgress(
                                        fraction = if (total > 0) (done.toFloat() / total).coerceIn(0f, 1f) else null,
                                        downloadedBytes = done,
                                        totalBytes = if (total > 0) total else 0L,
                                        bytesPerSecond = speed
                                    )
                                )
                            }
                        }
                    }
                }
            }
            if (part.length() < 1_000_000L) error("download too small")
            // APK is a zip: verify magic before offering install.
            part.inputStream().use { if (it.read() != 'P'.code || it.read() != 'K'.code) error("not an apk") }
            if (target.exists()) target.delete()
            if (!part.renameTo(target)) { part.copyTo(target, overwrite = true); part.delete() }
            withContext(Dispatchers.Main) {
                onProgress(UpdateDownloadProgress(1f, target.length(), target.length(), 0L))
            }
            target
        } catch (e: Exception) {
            part.delete()
            throw e
        } finally {
            conn?.disconnect()
        }
    }

    fun canInstall(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.O ||
            context.packageManager.canRequestPackageInstalls()

    /** Opens system settings so the user allows installing from this app. */
    fun requestInstallPermission(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        runCatching {
            context.startActivity(
                Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:${context.packageName}")
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }

    /** Triggers the system installer for the downloaded APK. */
    fun installApk(context: Context, file: File): InstallResult {
        if (!canInstall(context)) {
            requestInstallPermission(context)
            return InstallResult.NEED_PERMISSION
        }
        return runCatching {
            val uri = FileProvider.getUriForFile(
                context, context.packageName + ".fileprovider", file
            )
            context.startActivity(
                Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, "application/vnd.android.package-archive")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )
            InstallResult.STARTED
        }.getOrDefault(InstallResult.FAILED)
    }

}

class AppUpdateReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        AppUpdateChecker.schedulePeriodicCheck(context)
        // The 5-minute wake-up also re-arms adhan alarms, so a prayer
        // is never missed because an OEM killer dropped them.
        runCatching { com.example.prayer.PrayerAlarmStore.restoreAll(context) }
        val pending = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            runCatching {
                AppUpdateChecker.fetchUpdate(context)?.let {
                    AppUpdateChecker.notifyIfNew(context, it)
                }
            }
            pending.finish()
        }
    }
}
