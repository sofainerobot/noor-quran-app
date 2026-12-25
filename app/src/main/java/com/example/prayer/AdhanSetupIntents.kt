package com.example.prayer

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings

/**
 * Deep links + exact steps for the OEM screens that silently freeze
 * third-party alarm apps on Tecno/HiOS. Phone Master blocks autostart
 * by default; Battery Lab power-saving management overrides the app's
 * own battery choice. Working adhan apps guide the user through these
 * exact screens — there is no API to grant them from code.
 */
object AdhanSetupIntents {

    /** Phone Master auto-start management (Transsion: Tecno/Infinix/itel). */
    fun openAutostart(context: Context): Boolean {
        val candidates = listOf(
            ComponentName(
                "com.transsion.phonemaster",
                "com.transsion.phonemaster.autostart.AutoStartActivity"
            ),
            ComponentName(
                "com.transsion.phonemaster",
                "com.cyin.himgr.autostart.AutoStartActivity"
            ),
            ComponentName(
                "com.transsion.phonemaster",
                "com.transsion.phonemaster.activity.AutoStartActivity"
            ),
            ComponentName(
                "com.huawei.systemmanager",
                "com.huawei.systemmanager.startupmgr.ui.StartupNormalAppListActivity"
            ),
            ComponentName(
                "com.miui.securitycenter",
                "com.miui.permcenter.autostart.AutoStartManagementActivity"
            )
        )
        for (cn in candidates) {
            val intent = Intent().setComponent(cn)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            val resolves = runCatching {
                context.packageManager.resolveActivity(intent, 0) != null
            }.getOrDefault(false)
            if (resolves && runCatching { context.startActivity(intent) }.isSuccess) {
                return true
            }
        }
        // Fallback: open Phone Master itself so the user can follow
        // Toolbox → Auto-start management from the steps below.
        val launch = context.packageManager
            .getLaunchIntentForPackage("com.transsion.phonemaster")
        if (launch != null) {
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (runCatching { context.startActivity(launch) }.isSuccess) return true
        }
        return openAppDetails(context)
    }

    /** Battery Lab / battery settings. No stable public component on
     *  HiOS, so open system battery settings; steps name the exact path. */
    fun openBatteryLab(context: Context): Boolean {
        val candidates = listOf(
            ComponentName(
                "com.transsion.phonemaster",
                "com.cyin.himgr.battery.BatteryActivity"
            ),
            ComponentName(
                "com.android.settings",
                "com.android.settings.Settings\$BatterySaverSettingsActivity"
            )
        )
        for (cn in candidates) {
            val intent = Intent().setComponent(cn)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            val resolves = runCatching {
                context.packageManager.resolveActivity(intent, 0) != null
            }.getOrDefault(false)
            if (resolves && runCatching { context.startActivity(intent) }.isSuccess) {
                return true
            }
        }
        return runCatching {
            context.startActivity(
                Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }.isSuccess || openAppDetails(context)
    }

    fun openAppDetails(context: Context): Boolean = runCatching {
        context.startActivity(
            Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:" + context.packageName)
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }.isSuccess

    fun stepsAr(): String = listOf(
        "١. افتح تطبيق Phone Master، ثم «صندوق الأدوات» (Toolbox)، ثم «إدارة التشغيل التلقائي» (Auto-start management)، وفعّل «نور القرآن». وفي Phone Master افتح القائمة ثم «الإعدادات» ثم «التطبيقات المحمية» (Protected apps) وأضف «نور القرآن».",
        "٢. افتح «الإعدادات» ثم «مختبر البطارية» (Battery Lab) ثم «إعدادات توفير البطارية» (Battery Saving Settings)، وأوقف «إدارة توفير الطاقة للتطبيقات» (Power Saving Management For Apps) عن «نور القرآن»، وأوقف أيضًا «حظر الإشعارات عند إطفاء الشاشة» و«النوم عند إطفاء الشاشة» إن وجدا.",
        "٣. افتح «الإعدادات» ثم «إدارة التطبيقات» ثم «نور القرآن» ثم «البطارية»، واختر «غير مقيد» (Unrestricted)، وفعّل «السماح بالنشاط في الخلفية»، وأوقف «إيقاف التطبيق عند الخمول».",
        "٤. اقفل التطبيق في الشاشة الأخيرة: افتح «نور القرآن»، ثم افتح زر التطبيقات الأخيرة (المربع)، واضغط مطولًا على بطاقة «نور القرآن» أو على السهم فوقها، ثم اضغط أيقونة القفل حتى لا يحذفه منظف الذاكرة."
    ).joinToString("\n\n")

    fun stepsEn(): String = listOf(
        "1. Open Phone Master, then Toolbox, then Auto-start management, and turn on Noor Quran. In Phone Master also open the menu, then Settings, then Protected apps, and add Noor Quran.",
        "2. Open Settings, then Battery Lab, then Battery Saving Settings, and turn off Power Saving Management For Apps for Noor Quran; also turn off Screen off push block and Screen off sleep if present.",
        "3. Open Settings, then App management, then Noor Quran, then Battery; choose Unrestricted, turn on Allow background activity, and turn off Stop app when idle.",
        "4. Lock the app in Recents: open Noor Quran, open recent apps (square button), long-press the Noor Quran card or tap the arrow above it, then tap the lock icon so the cleaner cannot remove it."
    ).joinToString("\n\n")
}
