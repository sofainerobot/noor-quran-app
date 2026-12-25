package com.example.prayer

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings

/**
 * Manufacturer-aware adhan reliability setup for ALL Android phones.
 * Every OEM freezes third-party alarm apps differently (dontkillmyapp
 * paths): autostart managers, protected-apps lists, sleeping-apps,
 * battery labs. There is no API to grant these from code, so the app
 * detects the brand, deep-links the correct OEM screen, and shows the
 * exact steps in Fusha/English. Standard Android permissions (exact
 * alarm, notifications, full-screen, battery exemption) are handled
 * in the settings checklist for every brand.
 */
object AdhanSetupIntents {

    enum class Brand { TRANSSION, XIAOMI, SAMSUNG, HUAWEI, OPPO, VIVO, OTHER }

    fun brand(): Brand {
        val m = (Build.MANUFACTURER + " " + Build.BRAND).lowercase()
        return when {
            listOf("tecno", "infinix", "itel", "transsion").any { it in m } -> Brand.TRANSSION
            listOf("xiaomi", "redmi", "poco").any { it in m } -> Brand.XIAOMI
            "samsung" in m -> Brand.SAMSUNG
            listOf("huawei", "honor").any { it in m } -> Brand.HUAWEI
            listOf("oppo", "realme", "oneplus").any { it in m } -> Brand.OPPO
            listOf("vivo", "iqoo").any { it in m } -> Brand.VIVO
            else -> Brand.OTHER
        }
    }

    private fun autostartCandidates(): List<ComponentName> = when (brand()) {
        Brand.TRANSSION -> listOf(
            ComponentName("com.transsion.phonemaster", "com.transsion.phonemaster.autostart.AutoStartActivity"),
            ComponentName("com.transsion.phonemaster", "com.cyin.himgr.autostart.AutoStartActivity"),
            ComponentName("com.transsion.phonemaster", "com.transsion.phonemaster.activity.AutoStartActivity")
        )
        Brand.XIAOMI -> listOf(
            ComponentName("com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity")
        )
        Brand.HUAWEI -> listOf(
            ComponentName("com.huawei.systemmanager", "com.huawei.systemmanager.startupmgr.ui.StartupNormalAppListActivity"),
            ComponentName("com.huawei.systemmanager", "com.huawei.systemmanager.optimize.process.ProtectActivity"),
            ComponentName("com.hihonor.systemmanager", "com.hihonor.systemmanager.startupmgr.ui.StartupNormalAppListActivity")
        )
        Brand.OPPO -> listOf(
            ComponentName("com.coloros.safecenter", "com.coloros.safecenter.permission.startup.StartupAppListActivity"),
            ComponentName("com.coloros.safecenter", "com.coloros.safecenter.startupapp.StartupAppListActivity"),
            ComponentName("com.oppo.safe", "com.oppo.safe.permission.startup.StartupAppListActivity"),
            ComponentName("com.oneplus.security", "com.oneplus.security.chainlaunch.view.ChainLaunchAppListActivity")
        )
        Brand.VIVO -> listOf(
            ComponentName("com.vivo.permissionmanager", "com.vivo.permissionmanager.activity.BgStartUpManagerActivity"),
            ComponentName("com.iqoo.secure", "com.iqoo.secure.ui.phoneoptimize.AddWhiteListActivity")
        )
        Brand.SAMSUNG, Brand.OTHER -> emptyList()
    }

    private fun tryOpen(context: Context, candidates: List<ComponentName>): Boolean {
        for (cn in candidates) {
            val intent = Intent().setComponent(cn).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            val resolves = runCatching {
                context.packageManager.resolveActivity(intent, 0) != null
            }.getOrDefault(false)
            if (resolves && runCatching { context.startActivity(intent) }.isSuccess) return true
        }
        return false
    }

    /** Open the brand's autostart / protected-apps screen. */
    fun openAutostart(context: Context): Boolean {
        if (tryOpen(context, autostartCandidates())) return true
        // Transsion fallback: Phone Master itself (Toolbox path in steps).
        if (brand() == Brand.TRANSSION) {
            val launch = context.packageManager
                .getLaunchIntentForPackage("com.transsion.phonemaster")
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                if (runCatching { context.startActivity(launch) }.isSuccess) return true
            }
        }
        // Samsung: battery / sleeping apps live in system battery settings.
        if (brand() == Brand.SAMSUNG) return openBatteryLab(context)
        return openAppDetails(context)
    }

    /** Open battery settings (Battery Lab on HiOS, sleeping apps on Samsung). */
    fun openBatteryLab(context: Context): Boolean {
        val candidates = when (brand()) {
            Brand.TRANSSION -> listOf(
                ComponentName("com.transsion.phonemaster", "com.cyin.himgr.battery.BatteryActivity")
            )
            Brand.SAMSUNG -> listOf(
                ComponentName("com.samsung.android.lool", "com.samsung.android.sm.ui.battery.BatteryActivity"),
                ComponentName("com.samsung.android.sm", "com.samsung.android.sm.ui.battery.BatteryActivity")
            )
            else -> emptyList()
        }
        if (tryOpen(context, candidates)) return true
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

    fun autostartButtonAr(): String = when (brand()) {
        Brand.TRANSSION -> "فتح إدارة التشغيل التلقائي في Phone Master — فعّل نور القرآن هناك"
        Brand.XIAOMI -> "فتح التشغيل التلقائي — فعّل نور القرآن هناك"
        Brand.HUAWEI -> "فتح تشغيل التطبيقات — اسمح لنور القرآن بالتشغيل في الخلفية"
        Brand.OPPO -> "فتح التشغيل التلقائي — اسمح لنور القرآن بالبدء التلقائي"
        Brand.VIVO -> "فتح التشغيل التلقائي في الخلفية — فعّل نور القرآن هناك"
        Brand.SAMSUNG -> "فتح إعدادات البطارية — أزل نور القرآن من التطبيقات النائمة"
        Brand.OTHER -> "فتح إعدادات التطبيق — اسمح بالنشاط في الخلفية"
    }

    fun autostartButtonEn(): String = when (brand()) {
        Brand.TRANSSION -> "Open Phone Master Auto-start management — enable Noor Quran there"
        Brand.XIAOMI -> "Open Autostart — enable Noor Quran there"
        Brand.HUAWEI -> "Open App launch — allow Noor Quran to run in background"
        Brand.OPPO -> "Open Auto startup — allow Noor Quran to auto-start"
        Brand.VIVO -> "Open Background autostart — enable Noor Quran there"
        Brand.SAMSUNG -> "Open battery settings — remove Noor Quran from sleeping apps"
        Brand.OTHER -> "Open app settings — allow background activity"
    }

    fun wizardTextAr(): String =
        "لكي يؤذن التطبيق في وقته حتى والهاتف مغلق، فعّل الأذونات في الإعدادات، واتبع خطوات هاتفك في «إعداد الأذان» داخل الإعدادات، واقفل التطبيق في التطبيقات الأخيرة."

    fun wizardTextEn(): String =
        "So the adhan sounds on time with the phone closed, grant the permissions in Settings, follow your phone's steps under Adhan setup in Settings, and lock the app in Recents."

    private fun recentsAr() =
        "اقفل التطبيق في الشاشة الأخيرة: افتح «نور القرآن»، ثم افتح زر التطبيقات الأخيرة (المربع)، واضغط مطولًا على بطاقة «نور القرآن» أو على السهم فوقها، ثم اضغط أيقونة القفل حتى لا يحذفه منظف الذاكرة."

    private fun recentsEn() =
        "Lock the app in Recents: open Noor Quran, open recent apps (square button), long-press the Noor Quran card or tap the arrow above it, then tap the lock icon so the cleaner cannot remove it."

    fun stepsAr(): String {
        val brandSteps = when (brand()) {
            Brand.TRANSSION -> listOf(
                "١. افتح تطبيق Phone Master، ثم «صندوق الأدوات» (Toolbox)، ثم «إدارة التشغيل التلقائي» (Auto-start management)، وفعّل «نور القرآن». وفي Phone Master افتح القائمة ثم «الإعدادات» ثم «التطبيقات المحمية» (Protected apps) وأضف «نور القرآن».",
                "٢. افتح «الإعدادات» ثم «مختبر البطارية» (Battery Lab) ثم «إعدادات توفير البطارية» (Battery Saving Settings)، وأوقف «إدارة توفير الطاقة للتطبيقات» (Power Saving Management For Apps) عن «نور القرآن»، وأوقف أيضًا «حظر الإشعارات عند إطفاء الشاشة» و«النوم عند إطفاء الشاشة» إن وجدا.",
                "٣. افتح «الإعدادات» ثم «إدارة التطبيقات» ثم «نور القرآن» ثم «البطارية»، واختر «غير مقيد» (Unrestricted)، وفعّل «السماح بالنشاط في الخلفية»، وأوقف «إيقاف التطبيق عند الخمول»."
            )
            Brand.XIAOMI -> listOf(
                "١. افتح «الإعدادات» ثم «التطبيقات» ثم «إدارة التطبيقات» ثم «نور القرآن»، وفعّل «التشغيل التلقائي» (Autostart).",
                "٢. في صفحة التطبيق نفسها افتح «توفير البطارية» واختر «لا قيود» (No restrictions).",
                "٣. افتح «الأمان» ثم «تعزيز السرعة» ثم إعداداته، وأضف «نور القرآن» إلى قفل التطبيقات حتى لا يُغلق عند التنظيف."
            )
            Brand.SAMSUNG -> listOf(
                "١. افتح «الإعدادات» ثم «البطارية» ثم «حدود استخدام الخلفية»، وأزل «نور القرآن» من «التطبيقات النائمة» و«التطبيقات النائمة بعمق»، وأضفه إلى «التطبيقات التي لن تنام أبدًا».",
                "٢. افتح «الإعدادات» ثم «التطبيقات» ثم «نور القرآن» ثم «البطارية»، واختر «غير مقيد» (Unrestricted).",
                "٣. أوقف «وضع توفير الطاقة» عند وقت الصلاة أو استثنِ التطبيق منه."
            )
            Brand.HUAWEI -> listOf(
                "١. افتح «الإعدادات» ثم «البطارية» ثم «تشغيل التطبيقات» (App launch)، وابحث عن «نور القرآن» وأوقف «الإدارة التلقائية»، ثم فعّل «التشغيل التلقائي» و«التشغيل الثانوي» و«التشغيل في الخلفية» كلها.",
                "٢. افتح «الإعدادات» ثم «التطبيقات» ثم «نور القرآن» ثم «البطارية»، واختر «غير مقيد» إن وجد."
            )
            Brand.OPPO -> listOf(
                "١. افتح «الإعدادات» ثم «إدارة التطبيقات» ثم «نور القرآن»، وفعّل «السماح بالبدء التلقائي» (Allow auto startup) و«السماح بالتشغيل في الخلفية».",
                "٢. في صفحة التطبيق افتح «استخدام البطارية» واختر «السماح بالنشاط في الخلفية» أو «غير مقيد».",
                "٣. افتح «مدير الهاتف» ثم «تنظيف التخزين» واستثنِ «نور القرآن» من التنظيف التلقائي إن وجد الخيار."
            )
            Brand.VIVO -> listOf(
                "١. افتح «الإعدادات» ثم «التطبيقات» ثم «التشغيل التلقائي في الخلفية» (Background autostart)، وفعّل «نور القرآن».",
                "٢. افتح «الإعدادات» ثم «البطارية» ثم «إدارة استهلاك الطاقة في الخلفية»، واسمح لـ«نور القرآن» بالاستهلاك العالي في الخلفية.",
                "٣. في «مدير الهاتف» أضف «نور القرآن» إلى القائمة البيضاء إن وجدت."
            )
            Brand.OTHER -> listOf(
                "١. افتح «الإعدادات» ثم «التطبيقات» ثم «نور القرآن» ثم «البطارية»، واختر «غير مقيد» (Unrestricted).",
                "٢. إن كان في هاتفك «التشغيل التلقائي» أو «التطبيقات المحمية» ففعّل «نور القرآن» هناك."
            )
        }
        return (brandSteps + "٤. " + recentsAr()).joinToString("\n\n")
    }

    fun stepsEn(): String {
        val brandSteps = when (brand()) {
            Brand.TRANSSION -> listOf(
                "1. Open Phone Master, then Toolbox, then Auto-start management, and turn on Noor Quran. In Phone Master also open the menu, then Settings, then Protected apps, and add Noor Quran.",
                "2. Open Settings, then Battery Lab, then Battery Saving Settings, and turn off Power Saving Management For Apps for Noor Quran; also turn off Screen off push block and Screen off sleep if present.",
                "3. Open Settings, then App management, then Noor Quran, then Battery; choose Unrestricted, turn on Allow background activity, and turn off Stop app when idle."
            )
            Brand.XIAOMI -> listOf(
                "1. Open Settings, then Apps, then Manage apps, then Noor Quran, and turn on Autostart.",
                "2. On the same app page open Battery saver and choose No restrictions.",
                "3. Open Security, then Speed boost settings, and lock Noor Quran so cleaning does not close it."
            )
            Brand.SAMSUNG -> listOf(
                "1. Open Settings, then Battery, then Background usage limits; remove Noor Quran from Sleeping apps and Deep sleeping apps, and add it to Never sleeping apps.",
                "2. Open Settings, then Apps, then Noor Quran, then Battery, and choose Unrestricted.",
                "3. Keep Power saving mode off at prayer times or exempt the app from it."
            )
            Brand.HUAWEI -> listOf(
                "1. Open Settings, then Battery, then App launch; find Noor Quran, turn off Manage automatically, then turn on Auto-launch, Secondary launch and Run in background.",
                "2. Open Settings, then Apps, then Noor Quran, then Battery, and choose Unrestricted if present."
            )
            Brand.OPPO -> listOf(
                "1. Open Settings, then App management, then Noor Quran; turn on Allow auto startup and Allow background running.",
                "2. On the app page open Battery usage and choose Allow background activity or Unrestricted.",
                "3. In Phone Manager storage cleanup, exempt Noor Quran from automatic cleaning if the option exists."
            )
            Brand.VIVO -> listOf(
                "1. Open Settings, then Apps, then Background autostart, and turn on Noor Quran.",
                "2. Open Settings, then Battery, then Background power consumption management, and allow Noor Quran high background consumption.",
                "3. In Phone Manager, add Noor Quran to the whitelist if present."
            )
            Brand.OTHER -> listOf(
                "1. Open Settings, then Apps, then Noor Quran, then Battery, and choose Unrestricted.",
                "2. If your phone has Autostart or Protected apps, enable Noor Quran there."
            )
        }
        return (brandSteps + "4. " + recentsEn()).joinToString("\n\n")
    }
}
