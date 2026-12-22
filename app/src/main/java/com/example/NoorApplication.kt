package com.example

import android.app.Application
import com.example.admin.AdminNotifications
import com.example.admin.RemoteConfigStore

class NoorApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Firebase auto-initializes from google-services.json via its
        // ContentProvider; these listeners must never crash app startup
        // (e.g. before Firestore rules are published they just stay silent).
        runCatching { RemoteConfigStore.start(this) }
        runCatching { AdminNotifications.start(this) }
        runCatching { com.example.update.AppUpdateChecker.schedulePeriodicCheck(this) }
        // Re-arm adhan alarms on every process start, not only when the
        // main screen opens: after an update/OEM kill the alarms could
        // be gone and a prayer passed with no adhan.
        runCatching { com.example.prayer.PrayerAlarmStore.restoreAll(this) }
    }
}
