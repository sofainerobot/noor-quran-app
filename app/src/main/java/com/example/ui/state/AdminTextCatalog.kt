package com.example.ui.state

import com.example.model.AppLanguage

/** One editable line in the admin panel: stable [key] stored in
 *  Firestore config/app `texts`, Arabic [label] for the owner, and the
 *  built-in defaults shown as the field hint. Blank = built-in. */
data class AdminTextLine(
    val key: String,
    val label: String,
    val defaultAr: String,
    val defaultEn: String
)

val HOME_TEXT_LINES: List<AdminTextLine> = listOf(
    AdminTextLine("salawat", "سطر الصلاة على النبي ﷺ أعلى الواجهة", "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى مُحَمَّدٍ ﷺ", "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى مُحَمَّدٍ ﷺ"),
    AdminTextLine("greeting", "سطر الترحيب في الواجهة", "مرحباً بك، مستخدمنا الكريم", "Welcome, our dear user"),
    AdminTextLine("untilAdhan", "سطر متبقي حتى الأذان", "متبقي حتى الأذان", "until the adhan"),
    AdminTextLine("ayahOfDay", "عنوان بطاقة آية اليوم", "آية اليوم", "Ayah of the day"),
    AdminTextLine("tileStudy", "قسم الحفظ والتعلم", "الحفظ والتعلم", "Memorize & learn"),
    AdminTextLine("tileStudySub", "وصف قسم الحفظ والتعلم", "طوّر معرفتك", "Grow your knowledge"),
    AdminTextLine("tileLibrary", "قسم المكتبة", "المكتبة", "Library"),
    AdminTextLine("tileLibrarySub", "وصف قسم المكتبة", "كتب نافعة", "Beneficial books"),
    AdminTextLine("tileTasbih", "قسم التسبيح", "التسبيح", "Tasbih"),
    AdminTextLine("tileTasbihSub", "وصف قسم التسبيح", "اذكر الله دائماً", "Remember Allah always"),
    AdminTextLine("tileAdhkar", "قسم الأذكار", "الأذكار", "Adhkar"),
    AdminTextLine("tileAdhkarSub", "وصف قسم الأذكار", "أذكار يومية", "Daily remembrances"),
    AdminTextLine("tilePrayer", "قسم الصلاة", "الصلاة", "Prayer"),
    AdminTextLine("tilePrayerSub", "وصف قسم الصلاة", "مواقيت وأذان", "Times & adhan"),
    AdminTextLine("tileQibla", "قسم القبلة", "القبلة", "Qibla"),
    AdminTextLine("tileQiblaSub", "وصف قسم القبلة", "اتجاه القبلة بدقة", "Accurate qibla direction"),
    AdminTextLine("dailyTasks", "عنوان مهامك اليومية", "مهامك اليومية", "Your daily tasks"),
    AdminTextLine("dailyTaskRead", "نص المهمة اليومية", "قراءة 10 آيات من القرآن", "Read 10 ayahs of the Quran"),
    AdminTextLine("startNow", "زر ابدأ الآن", "ابدأ الآن", "Start now"),
    AdminTextLine("statsToday", "عنوان إحصائياتك اليوم", "إحصائياتك اليوم", "Your stats today"),
    AdminTextLine("adhkarCompleted", "سطر الأذكار المكتملة", "الأذكار المكتملة", "Adhkar completed"),
    AdminTextLine("ayahsRead", "سطر الآيات المقروءة", "آيات المقروءة", "Ayahs read"),
    AdminTextLine("prayerFajr", "اسم صلاة الفجر", "الفجر", "Fajr"),
    AdminTextLine("prayerSunrise", "اسم الشروق", "الشروق", "Sunrise"),
    AdminTextLine("prayerDhuhr", "اسم صلاة الظهر", "الظهر", "Dhuhr"),
    AdminTextLine("prayerAsr", "اسم صلاة العصر", "العصر", "Asr"),
    AdminTextLine("prayerMaghrib", "اسم صلاة المغرب", "المغرب", "Maghrib"),
    AdminTextLine("prayerIsha", "اسم صلاة العشاء", "العشاء", "Isha"),
    AdminTextLine("homeLoading", "سطر جارٍ التحميل في بطاقة الصلاة", "جارٍ التحميل…", "Loading…"),
)
/** Every line the owner can control: home dashboard lines first, then
 *  every AppStrings line used across the app (nav labels, titles,
 *  settings, prayer, adhkar, library, academy...). */
fun allAdminTextLines(): List<AdminTextLine> {
    val ar = stringsFor(AppLanguage.ARABIC).asTextMap()
    val en = stringsFor(AppLanguage.ENGLISH).asTextMap()
    val homeKeys = HOME_TEXT_LINES.map { it.key }.toSet()
    val appLines = ar.entries
        .filter { it.key !in homeKeys }
        .map { (key, value) ->
            AdminTextLine(key, "سطر في التطبيق: $value", value, en[key] ?: value)
        }
    return HOME_TEXT_LINES + appLines
}

/** Resolve an editable line: admin override wins, else built-in. */
fun Map<String, String>.adminText(key: String, ar: String, en: String, isArabicUi: Boolean): String =
    this[key]?.trim()?.takeIf { it.isNotEmpty() } ?: if (isArabicUi) ar else en
