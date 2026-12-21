package com.example.model

/**
 * Islamic Academy seed catalogue.
 *
 * Credibility rules followed by every lesson below:
 * - Qur'an and hadith quotations are kept in [AcademySectionKind.REVELATION]
 *   sections, separate from explanation, and are quoted accurately; an
 *   excerpt is marked with an ellipsis.
 * - Hadith are limited to well-known authenticated reports and are always
 *   attributed to their collection(s); no hadith numbers are given.
 * - Explanation sections summarise the classical references named in
 *   [AcademyLesson.sources]; nothing is attributed to a scholar or a
 *   collection without a real source behind it.
 * - Where the schools of law validly differ, the difference is stated as a
 *   difference; no single school's ruling is presented as the only view,
 *   and no undocumented fatwa is presented as definitive.
 *
 * [AcademyLesson.order] is the position of the lesson within its level
 * path (1-based per level), not a global sequence.
 */
enum class AcademyCategory(
    val titleAr: String,
    val titleEn: String,
    val descAr: String,
    val descEn: String
) {
    QURAN_TAJWEED(
        "القرآن والتجويد", "Qur'an & Tajweed",
        "تلاوة القرآن الكريم وحفظه وأحكام تجويده.",
        "Reciting and memorising the Qur'an, and the rules of tajweed."
    ),
    TAFSIR(
        "التفسير", "Tafsir",
        "فهم معاني آيات القرآن الكريم من كتب التفسير المعتمدة.",
        "Understanding the meanings of the Qur'an from recognised works of tafsir."
    ),
    HADITH(
        "الحديث", "Hadith",
        "أحاديث نبوية صحيحة موثقة بشرح موجز.",
        "Authenticated Prophetic hadith with brief explanation."
    ),
    SEERAH(
        "السيرة النبوية", "Seerah",
        "سيرة النبي محمد صلى الله عليه وسلم من مصادرها المعروفة.",
        "The life of the Prophet Muhammad ﷺ from its well-known sources."
    ),
    PROPHETS_COMPANIONS(
        "الأنبياء والصحابة", "Prophets & Companions",
        "قصص الأنبياء عليهم السلام وسير صحابة رسول الله صلى الله عليه وسلم.",
        "Stories of the prophets and biographies of the Prophet's Companions."
    ),
    FIQH(
        "الفقه", "Fiqh",
        "أحكام العبادات اليومية مع بيان مواضع الخلاف المعتبر بين المذاهب.",
        "Rulings of everyday worship, noting where the schools validly differ."
    ),
    AQEEDAH(
        "العقيدة", "Aqeedah",
        "أصول الإيمان كما جاءت في القرآن والسنة.",
        "The foundations of faith as taught in the Qur'an and Sunnah."
    ),
    AKHLAQ(
        "الأخلاق", "Akhlaq",
        "الأخلاق الإسلامية في التعامل مع الله والناس.",
        "Islamic character in dealing with Allah and with people."
    ),
    TAZKIYAH(
        "التزكية", "Tazkiyah",
        "تزكية النفس وإصلاح القلب والإخلاص لله تعالى.",
        "Purifying the soul, reforming the heart and sincerity to Allah."
    ),
    DAILY(
        "يوميات المسلم", "Daily Life",
        "أذكار وأعمال يومية تقرب المسلم من ربه.",
        "Daily remembrances and practices that draw a Muslim closer to Allah."
    )
}

enum class AcademyLevel(val titleAr: String, val titleEn: String) {
    BEGINNER("مبتدئ", "Beginner"),
    INTERMEDIATE("متوسط", "Intermediate"),
    ADVANCED("متقدم", "Advanced")
}

enum class AcademyAge(val titleAr: String, val titleEn: String) {
    CHILDREN("للأطفال", "Children"),
    BEGINNERS("للمبتدئين", "Beginners"),
    ADULTS("للكبار", "Adults"),
    ALL("للجميع", "All ages")
}

/** In-app destination a lesson can deep-link to. */
enum class AcademyLink { NONE, MUSHAF, PRAYER, ADHKAR, LIBRARY, HIFZ }

/**
 * REVELATION sections quote the Qur'an or an authenticated hadith exactly;
 * EXPLANATION sections are human summary and must never be read as revealed
 * text.
 */
enum class AcademySectionKind { REVELATION, EXPLANATION }

data class AcademySection(
    val headingAr: String,
    val headingEn: String,
    val textAr: String,
    val textEn: String,
    val kind: AcademySectionKind
)

data class AcademyQuizQuestion(
    val questionAr: String,
    val questionEn: String,
    val optionsAr: List<String>,
    val optionsEn: List<String>,
    val correctIndex: Int,
    val explanationAr: String,
    val explanationEn: String
)

data class AcademyLesson(
    val id: String,
    val category: AcademyCategory,
    val level: AcademyLevel,
    val age: AcademyAge,
    val unitAr: String,
    val unitEn: String,
    val order: Int,
    val titleAr: String,
    val titleEn: String,
    val summaryAr: String,
    val summaryEn: String,
    val minutes: Int,
    val points: Int,
    val sections: List<AcademySection>,
    val sources: List<String>,
    val ayahRefs: List<Pair<Int, Int>>,
    val link: AcademyLink,
    val quiz: List<AcademyQuizQuestion>
)

object AcademyCatalog {

    val lessons: List<AcademyLesson> = listOf(

        // ---------------------------------------------------------------
        // Beginner path
        // ---------------------------------------------------------------

        AcademyLesson(
            id = "virtue-learning-quran",
            category = AcademyCategory.QURAN_TAJWEED,
            level = AcademyLevel.BEGINNER,
            age = AcademyAge.CHILDREN,
            unitAr = "فضل القرآن", unitEn = "Virtues of the Qur'an",
            order = 1,
            titleAr = "فضل تعلُّم القرآن وتعليمه",
            titleEn = "The Virtue of Learning and Teaching the Qur'an",
            summaryAr = "أول ما نزل من القرآن أمرٌ بالقراءة، وخير الناس من تعلَّم القرآن وعلَّمه.",
            summaryEn = "The first revealed word was a command to read, and the best people learn the Qur'an and teach it.",
            minutes = 5, points = 10,
            sections = listOf(
                AcademySection(
                    headingAr = "من القرآن الكريم", headingEn = "From the Qur'an",
                    textAr = "قال الله تعالى: ﴿اقْرَأْ بِاسْمِ رَبِّكَ الَّذِي خَلَقَ﴾ [العلق: 1]. وهذه أول آية نزلت من القرآن على النبي صلى الله عليه وسلم في غار حراء.",
                    textEn = "Allah says: \"Read, in the name of your Lord who created\" [Al-'Alaq 96:1]. This was the first verse revealed to the Prophet ﷺ in the cave of Hira.",
                    kind = AcademySectionKind.REVELATION
                ),
                AcademySection(
                    headingAr = "من السنة النبوية", headingEn = "From the Sunnah",
                    textAr = "قال رسول الله صلى الله عليه وسلم: «خَيْرُكُمْ مَنْ تَعَلَّمَ الْقُرْآنَ وَعَلَّمَهُ». رواه البخاري في صحيحه، في كتاب فضائل القرآن.",
                    textEn = "The Messenger of Allah ﷺ said: \"The best of you are those who learn the Qur'an and teach it.\" Narrated by al-Bukhari in his Sahih, in the Book of the Virtues of the Qur'an.",
                    kind = AcademySectionKind.REVELATION
                ),
                AcademySection(
                    headingAr = "شرح موجز", headingEn = "Brief explanation",
                    textAr = "يبيّن الحديث أن تعلُّم القرآن يشمل قراءته وحفظه وفهم معانيه والعمل به، وأن تعليمه لغيرك من أعظم أبواب الخير. فابدأ بحفظ قصار السور، واقرأ كل يوم ولو آيات قليلة، وعلِّم غيرك ما تعلَّمته.",
                    textEn = "Learning the Qur'an includes reading it, memorising it, understanding its meanings and acting upon it; teaching it to others is among the greatest doors of good. Start with the short surahs, read a few verses daily, and teach what you learn.",
                    kind = AcademySectionKind.EXPLANATION
                )
            ),
            sources = listOf(
                "القرآن الكريم، سورة العلق، الآية 1 (Qur'an, Surah Al-'Alaq, verse 1)",
                "صحيح البخاري، كتاب فضائل القرآن (Sahih al-Bukhari, Book of the Virtues of the Qur'an)"
            ),
            ayahRefs = listOf(96 to 1),
            link = AcademyLink.HIFZ,
            quiz = listOf(
                AcademyQuizQuestion(
                    questionAr = "ما أول كلمة نزلت من القرآن الكريم؟",
                    questionEn = "What was the first word revealed of the Qur'an?",
                    optionsAr = listOf("اقْرَأْ", "قُلْ", "الْحَمْدُ", "يَا أَيُّهَا"),
                    optionsEn = listOf("\"Read\" (Iqra')", "\"Say\" (Qul)", "\"All praise\" (Alhamdu)", "\"O you who...\""),
                    correctIndex = 0,
                    explanationAr = "أول ما نزل قوله تعالى: ﴿اقْرَأْ بِاسْمِ رَبِّكَ الَّذِي خَلَقَ﴾ [العلق: 1].",
                    explanationEn = "The first revelation began: \"Read, in the name of your Lord who created\" [96:1]."
                ),
                AcademyQuizQuestion(
                    questionAr = "من خير الناس بحسب الحديث الوارد في الدرس؟",
                    questionEn = "According to the hadith in the lesson, who are the best of people?",
                    optionsAr = listOf("أكثرهم مالًا", "من تعلَّم القرآن وعلَّمه", "أطولهم عمرًا", "أقواهم جسمًا"),
                    optionsEn = listOf("Those with the most wealth", "Those who learn the Qur'an and teach it", "Those who live longest", "Those strongest in body"),
                    correctIndex = 1,
                    explanationAr = "قال صلى الله عليه وسلم: «خَيْرُكُمْ مَنْ تَعَلَّمَ الْقُرْآنَ وَعَلَّمَهُ» رواه البخاري.",
                    explanationEn = "The Prophet ﷺ said: \"The best of you are those who learn the Qur'an and teach it\" (al-Bukhari)."
                ),
                AcademyQuizQuestion(
                    questionAr = "أين نزلت أول آيات القرآن على النبي صلى الله عليه وسلم؟",
                    questionEn = "Where were the first verses of the Qur'an revealed to the Prophet ﷺ?",
                    optionsAr = listOf("في المسجد الحرام", "في غار ثور", "في غار حراء", "في المدينة المنورة"),
                    optionsEn = listOf("In al-Masjid al-Haram", "In the cave of Thawr", "In the cave of Hira", "In Madinah"),
                    correctIndex = 2,
                    explanationAr = "نزل الوحي أول مرة على النبي صلى الله عليه وسلم وهو يتعبد في غار حراء قرب مكة.",
                    explanationEn = "Revelation first came to the Prophet ﷺ while he was in retreat in the cave of Hira near Makkah."
                )
            )
        ),

        AcademyLesson(
            id = "seerah-birth-prophethood",
            category = AcademyCategory.SEERAH,
            level = AcademyLevel.BEGINNER,
            age = AcademyAge.BEGINNERS,
            unitAr = "بداية السيرة", unitEn = "The Beginning of the Seerah",
            order = 2,
            titleAr = "مولد النبي صلى الله عليه وسلم وبعثته",
            titleEn = "The Birth and Prophethood of the Prophet ﷺ",
            summaryAr = "نشأ النبي صلى الله عليه وسلم يتيمًا في مكة، وعُرف بالصادق الأمين، وبُعث بالوحي وهو في الأربعين.",
            summaryEn = "The Prophet ﷺ grew up an orphan in Makkah, known as the Truthful and Trustworthy, and received revelation at forty.",
            minutes = 7, points = 15,
            sections = listOf(
                AcademySection(
                    headingAr = "من القرآن الكريم", headingEn = "From the Qur'an",
                    textAr = "قال الله تعالى: ﴿وَمَا أَرْسَلْنَاكَ إِلَّا رَحْمَةً لِلْعَالَمِينَ﴾ [الأنبياء: 107].",
                    textEn = "Allah says: \"And We have not sent you, [O Muhammad], except as a mercy to the worlds\" [Al-Anbiya 21:107].",
                    kind = AcademySectionKind.REVELATION
                ),
                AcademySection(
                    headingAr = "نشأته صلى الله عليه وسلم", headingEn = "His upbringing ﷺ",
                    textAr = "وُلد النبي محمد صلى الله عليه وسلم في مكة المكرمة في عام الفيل، وقد توفي أبوه عبد الله قبل مولده، وتوفيت أمه آمنة وهو صغير، فكفله جده عبد المطلب، ثم عمه أبو طالب بعد وفاة جده. ونشأ على أكمل الأخلاق حتى لقَّبه قومه قبل البعثة بالصادق الأمين. وقد اختلف المؤرخون في تحديد يوم مولده وشهره، فلا يُجزم بتاريخ معيَّن.",
                    textEn = "The Prophet Muhammad ﷺ was born in Makkah in the Year of the Elephant. His father 'Abdullah died before his birth and his mother Aminah died while he was young, so his grandfather 'Abd al-Muttalib cared for him, then his uncle Abu Talib. He grew up with the finest character, and his people called him \"the Truthful, the Trustworthy\" before prophethood. Historians differ over the exact day and month of his birth, so no specific date is asserted.",
                    kind = AcademySectionKind.EXPLANATION
                ),
                AcademySection(
                    headingAr = "بداية الوحي", headingEn = "The beginning of revelation",
                    textAr = "كان النبي صلى الله عليه وسلم يخلو بنفسه للعبادة والتفكر في غار حراء، فلما بلغ الأربعين نزل عليه جبريل عليه السلام بأول آيات سورة العلق: ﴿اقْرَأْ بِاسْمِ رَبِّكَ الَّذِي خَلَقَ﴾. ثم تتابع نزول الوحي، ودعا الناس إلى توحيد الله وترك عبادة الأصنام، فبدأت بذلك رسالته التي غيَّرت وجه التاريخ.",
                    textEn = "The Prophet ﷺ would retreat to the cave of Hira for worship and reflection. At the age of forty, Jibril (Gabriel) came to him with the first verses of Surah Al-'Alaq: \"Read, in the name of your Lord who created.\" Revelation then continued, and he called people to worship Allah alone and abandon idols.",
                    kind = AcademySectionKind.EXPLANATION
                )
            ),
            sources = listOf(
                "القرآن الكريم، سورة الأنبياء، الآية 107 (Qur'an, Surah Al-Anbiya, verse 107)",
                "السيرة النبوية لابن هشام (As-Seerah an-Nabawiyyah by Ibn Hisham)",
                "الرحيق المختوم لصفي الرحمن المباركفوري (Ar-Raheeq Al-Makhtum by Safiur Rahman Mubarakpuri)"
            ),
            ayahRefs = listOf(21 to 107, 96 to 1),
            link = AcademyLink.LIBRARY,
            quiz = listOf(
                AcademyQuizQuestion(
                    questionAr = "في أي مدينة وُلد النبي صلى الله عليه وسلم؟",
                    questionEn = "In which city was the Prophet ﷺ born?",
                    optionsAr = listOf("المدينة المنورة", "مكة المكرمة", "الطائف", "القدس"),
                    optionsEn = listOf("Madinah", "Makkah", "Ta'if", "Jerusalem"),
                    correctIndex = 1,
                    explanationAr = "وُلد النبي صلى الله عليه وسلم في مكة المكرمة في عام الفيل.",
                    explanationEn = "The Prophet ﷺ was born in Makkah in the Year of the Elephant."
                ),
                AcademyQuizQuestion(
                    questionAr = "بمَ لُقِّب النبي صلى الله عليه وسلم قبل البعثة؟",
                    questionEn = "What was the Prophet ﷺ called before prophethood?",
                    optionsAr = listOf("الصادق الأمين", "سيف الله", "أمين الأمة", "حبر الأمة"),
                    optionsEn = listOf("The Truthful, the Trustworthy", "The Sword of Allah", "Trustee of the Ummah", "Scholar of the Ummah"),
                    correctIndex = 0,
                    explanationAr = "عُرف صلى الله عليه وسلم قبل البعثة بالصادق الأمين لصدقه وأمانته.",
                    explanationEn = "He ﷺ was known before prophethood as \"the Truthful, the Trustworthy.\""
                ),
                AcademyQuizQuestion(
                    questionAr = "كم كان عمر النبي صلى الله عليه وسلم حين نزل عليه الوحي أول مرة؟",
                    questionEn = "How old was the Prophet ﷺ when revelation first came to him?",
                    optionsAr = listOf("ثلاثون سنة", "خمس وثلاثون سنة", "أربعون سنة", "خمسون سنة"),
                    optionsEn = listOf("Thirty years", "Thirty-five years", "Forty years", "Fifty years"),
                    correctIndex = 2,
                    explanationAr = "بُعث النبي صلى الله عليه وسلم وهو في الأربعين من عمره، في غار حراء.",
                    explanationEn = "The Prophet ﷺ received revelation at the age of forty, in the cave of Hira."
                )
            )
        ),

        AcademyLesson(
            id = "prophet-nuh",
            category = AcademyCategory.PROPHETS_COMPANIONS,
            level = AcademyLevel.BEGINNER,
            age = AcademyAge.CHILDREN,
            unitAr = "قصص الأنبياء", unitEn = "Stories of the Prophets",
            order = 3,
            titleAr = "نوح عليه السلام: صبرٌ ودعوة",
            titleEn = "Prophet Nuh (Noah) ﷺ: Patience and Calling to Allah",
            summaryAr = "دعا نوح عليه السلام قومه إلى عبادة الله وحده زمنًا طويلًا بصبر، فنجَّاه الله ومن آمن معه في السفينة.",
            summaryEn = "Nuh ﷺ patiently called his people to worship Allah alone for a very long time, and Allah saved him and the believers in the ark.",
            minutes = 6, points = 10,
            sections = listOf(
                AcademySection(
                    headingAr = "من القرآن الكريم", headingEn = "From the Qur'an",
                    textAr = "قال الله تعالى: ﴿وَلَقَدْ أَرْسَلْنَا نُوحًا إِلَىٰ قَوْمِهِ إِنِّي لَكُمْ نَذِيرٌ مُبِينٌ * أَنْ لَا تَعْبُدُوا إِلَّا اللَّهَ﴾ [هود: 25-26]. وقال تعالى: ﴿وَلَقَدْ أَرْسَلْنَا نُوحًا إِلَىٰ قَوْمِهِ فَلَبِثَ فِيهِمْ أَلْفَ سَنَةٍ إِلَّا خَمْسِينَ عَامًا...﴾ [العنكبوت: 14].",
                    textEn = "Allah says: \"And We certainly sent Nuh to his people, [saying], 'Indeed, I am to you a clear warner — that you not worship except Allah'\" [Hud 11:25-26]. And He says: \"And We certainly sent Nuh to his people, and he remained among them a thousand years minus fifty years...\" [Al-'Ankabut 29:14].",
                    kind = AcademySectionKind.REVELATION
                ),
                AcademySection(
                    headingAr = "شرح موجز", headingEn = "Brief explanation",
                    textAr = "نوح عليه السلام من أولي العزم من الرسل. دعا قومه ليلًا ونهارًا، سرًّا وعلانية، إلى ترك عبادة الأصنام وعبادة الله وحده، فلم يؤمن معه إلا قليل. فأوحى الله إليه أن يصنع السفينة، فلما جاء الطوفان نجَّى الله نوحًا ومن آمن معه، وغرق الكافرون. ونتعلم من قصته الصبر الطويل على الدعوة، وأن النجاة في الإيمان والطاعة لا في القرابة؛ فقد غرق ابن نوح الذي رفض الإيمان كما في سورة هود.",
                    textEn = "Nuh ﷺ is among the resolute messengers (Ulul-'Azm). He called his people night and day, secretly and openly, to abandon idols and worship Allah alone, but only a few believed. Allah commanded him to build the ark; when the flood came, Allah saved Nuh and the believers, while the disbelievers drowned. His story teaches long patience in calling to Allah, and that salvation lies in faith and obedience, not kinship — Nuh's own son who refused faith drowned, as told in Surah Hud.",
                    kind = AcademySectionKind.EXPLANATION
                )
            ),
            sources = listOf(
                "القرآن الكريم، سورة هود، الآيات 25-49 (Qur'an, Surah Hud, verses 25-49)",
                "القرآن الكريم، سورة العنكبوت، الآية 14، وسورة نوح (Qur'an, Surah Al-'Ankabut, verse 14, and Surah Nuh)",
                "قصص الأنبياء لابن كثير (Qasas al-Anbiya by Ibn Kathir)"
            ),
            ayahRefs = listOf(11 to 25, 29 to 14),
            link = AcademyLink.MUSHAF,
            quiz = listOf(
                AcademyQuizQuestion(
                    questionAr = "إلى ماذا دعا نوح عليه السلام قومه؟",
                    questionEn = "What did Nuh ﷺ call his people to?",
                    optionsAr = listOf("عبادة الأصنام", "عبادة الله وحده", "جمع المال", "بناء المدن"),
                    optionsEn = listOf("Worshipping idols", "Worshipping Allah alone", "Gathering wealth", "Building cities"),
                    correctIndex = 1,
                    explanationAr = "قال لقومه: ﴿أَنْ لَا تَعْبُدُوا إِلَّا اللَّهَ﴾ [هود: 26].",
                    explanationEn = "He told his people: \"that you not worship except Allah\" [11:26]."
                ),
                AcademyQuizQuestion(
                    questionAr = "كم لبث نوح عليه السلام في قومه يدعوهم؟",
                    questionEn = "How long did Nuh ﷺ remain among his people calling them?",
                    optionsAr = listOf("مائة سنة", "خمسمائة سنة", "ألف سنة إلا خمسين عامًا", "سبعون سنة"),
                    optionsEn = listOf("One hundred years", "Five hundred years", "A thousand years minus fifty", "Seventy years"),
                    correctIndex = 2,
                    explanationAr = "قال تعالى: ﴿فَلَبِثَ فِيهِمْ أَلْفَ سَنَةٍ إِلَّا خَمْسِينَ عَامًا﴾ [العنكبوت: 14].",
                    explanationEn = "Allah says he remained among them \"a thousand years minus fifty years\" [29:14]."
                ),
                AcademyQuizQuestion(
                    questionAr = "ما الدرس الأهم من قصة نوح عليه السلام؟",
                    questionEn = "What is the main lesson of Nuh's story?",
                    optionsAr = listOf("الصبر على الدعوة وأن النجاة بالإيمان", "أن القرابة تنفع بلا إيمان", "ترك الدعوة عند أول رفض", "أن الطوفان لا يضر أحدًا"),
                    optionsEn = listOf("Patience in calling to Allah; salvation is through faith", "Kinship benefits without faith", "Giving up at the first rejection", "That the flood harmed no one"),
                    correctIndex = 0,
                    explanationAr = "صبر نوح عليه السلام زمنًا طويلًا، ونجا المؤمنون وغرق الكافرون ولو كانوا أقرباء.",
                    explanationEn = "Nuh ﷺ was patient for a very long time; the believers were saved and the disbelievers drowned, even close relatives."
                )
            )
        ),

        AcademyLesson(
            id = "purity-wudu",
            category = AcademyCategory.FIQH,
            level = AcademyLevel.BEGINNER,
            age = AcademyAge.BEGINNERS,
            unitAr = "الطهارة", unitEn = "Purification",
            order = 4,
            titleAr = "الطهارة والوضوء",
            titleEn = "Purity and Wudu (Ablution)",
            summaryAr = "الوضوء شرط لصحة الصلاة، وقد بيَّنت آية المائدة أعضاءه، واختلف الفقهاء في بعض تفاصيله.",
            summaryEn = "Wudu is a condition for prayer; the verse in Al-Ma'idah names its limbs, and jurists differ on some details.",
            minutes = 7, points = 15,
            sections = listOf(
                AcademySection(
                    headingAr = "من القرآن الكريم", headingEn = "From the Qur'an",
                    textAr = "قال الله تعالى: ﴿يَا أَيُّهَا الَّذِينَ آمَنُوا إِذَا قُمْتُمْ إِلَى الصَّلَاةِ فَاغْسِلُوا وُجُوهَكُمْ وَأَيْدِيَكُمْ إِلَى الْمَرَافِقِ وَامْسَحُوا بِرُءُوسِكُمْ وَأَرْجُلَكُمْ إِلَى الْكَعْبَيْنِ...﴾ [المائدة: 6].",
                    textEn = "Allah says: \"O you who have believed, when you rise to [perform] prayer, wash your faces and your forearms to the elbows and wipe over your heads and wash your feet to the ankles...\" [Al-Ma'idah 5:6].",
                    kind = AcademySectionKind.REVELATION
                ),
                AcademySection(
                    headingAr = "شرح موجز", headingEn = "Brief explanation",
                    textAr = "ذكرت الآية أربعة أعضاء: غسل الوجه، وغسل اليدين إلى المرفقين، ومسح الرأس، وغسل الرجلين إلى الكعبين. وقد ثبت في السنة أن النبي صلى الله عليه وسلم كان يتوضأ ثلاثًا ثلاثًا غالبًا، ويبدأ باليمين، ويستنشق ويستنثر ويتمضمض. والوضوء شرط لصحة الصلاة، فلا تصح الصلاة بدونه لمن وجد الماء وقدر على استعماله.",
                    textEn = "The verse names four limbs: washing the face, washing the arms to the elbows, wiping the head, and washing the feet to the ankles. The Sunnah shows the Prophet ﷺ usually washing each limb three times, beginning with the right, and rinsing the mouth and nose. Wudu is a condition for the validity of prayer for one who finds water and is able to use it.",
                    kind = AcademySectionKind.EXPLANATION
                ),
                AcademySection(
                    headingAr = "مواضع خلاف معتبر بين المذاهب", headingEn = "Points of valid scholarly difference",
                    textAr = "اختلف الفقهاء في تفاصيل، منها: مقدار ما يُمسح من الرأس، وحكم الترتيب والموالاة بين الأعضاء، وحكم النية والتسمية في الوضوء. فكل مذهب له أدلته، ولا يُنكر على من عمل بأحد الأقوال المعتبرة. ومن أراد التفصيل فليرجع إلى كتب الفقه المقارن أو يسأل أهل العلم.",
                    textEn = "Jurists differ on details such as how much of the head must be wiped, whether order and continuity between limbs are obligatory, and the ruling on intention and saying Bismillah. Each school has its evidence, and one who follows a recognised view is not to be denounced. For detail, consult works of comparative fiqh or qualified scholars.",
                    kind = AcademySectionKind.EXPLANATION
                )
            ),
            sources = listOf(
                "القرآن الكريم، سورة المائدة، الآية 6 (Qur'an, Surah Al-Ma'idah, verse 6)",
                "صحيح مسلم، كتاب الطهارة (Sahih Muslim, Book of Purification)",
                "بداية المجتهد ونهاية المقتصد لابن رشد (Bidayat al-Mujtahid by Ibn Rushd)",
                "الفقه على المذاهب الأربعة لعبد الرحمن الجزيري (Al-Fiqh 'ala al-Madhahib al-Arba'ah by 'Abd al-Rahman al-Jaziri)"
            ),
            ayahRefs = listOf(5 to 6),
            link = AcademyLink.PRAYER,
            quiz = listOf(
                AcademyQuizQuestion(
                    questionAr = "كم عضوًا ذكرت آية الوضوء في سورة المائدة؟",
                    questionEn = "How many limbs does the wudu verse in Al-Ma'idah mention?",
                    optionsAr = listOf("عضوان", "ثلاثة أعضاء", "أربعة أعضاء", "ستة أعضاء"),
                    optionsEn = listOf("Two", "Three", "Four", "Six"),
                    correctIndex = 2,
                    explanationAr = "الوجه، واليدان إلى المرفقين، والرأس مسحًا، والرجلان إلى الكعبين [المائدة: 6].",
                    explanationEn = "The face, arms to the elbows, wiping the head, and feet to the ankles [5:6]."
                ),
                AcademyQuizQuestion(
                    questionAr = "ما حكم الوضوء بالنسبة إلى الصلاة؟",
                    questionEn = "What is the status of wudu in relation to prayer?",
                    optionsAr = listOf("مستحب فقط", "شرط لصحة الصلاة", "لا علاقة له بالصلاة", "يُفعل بعد الصلاة"),
                    optionsEn = listOf("Merely recommended", "A condition for the prayer's validity", "Unrelated to prayer", "Done after prayer"),
                    correctIndex = 1,
                    explanationAr = "لا تصح الصلاة بغير طهارة لمن وجد الماء وقدر على استعماله.",
                    explanationEn = "Prayer is not valid without purification for one who finds water and can use it."
                ),
                AcademyQuizQuestion(
                    questionAr = "ما الموقف الصحيح من اختلاف المذاهب في تفاصيل الوضوء؟",
                    questionEn = "What is the right attitude to the schools' differences on wudu details?",
                    optionsAr = listOf("إنكار كل قول مخالف", "ترك الوضوء كله", "احترام الأقوال المعتبرة وعدم الإنكار على من عمل بها", "القول بأن الخلاف لا وجود له"),
                    optionsEn = listOf("Denouncing every differing view", "Abandoning wudu altogether", "Respecting recognised views and not denouncing those who follow them", "Claiming no difference exists"),
                    correctIndex = 2,
                    explanationAr = "اختلف الفقهاء في تفاصيل كمسح الرأس والترتيب، ولكل مذهب أدلته المعتبرة.",
                    explanationEn = "Jurists differ on details like wiping the head and order; each school has recognised evidence."
                )
            )
        ),

        AcademyLesson(
            id = "six-pillars-iman",
            category = AcademyCategory.AQEEDAH,
            level = AcademyLevel.BEGINNER,
            age = AcademyAge.BEGINNERS,
            unitAr = "أصول الإيمان", unitEn = "Foundations of Faith",
            order = 5,
            titleAr = "أركان الإيمان الستة",
            titleEn = "The Six Pillars of Iman (Faith)",
            summaryAr = "بيَّن النبي صلى الله عليه وسلم أركان الإيمان الستة في حديث جبريل عليه السلام.",
            summaryEn = "The Prophet ﷺ explained the six pillars of faith in the Hadith of Jibril.",
            minutes = 6, points = 15,
            sections = listOf(
                AcademySection(
                    headingAr = "من السنة النبوية: حديث جبريل", headingEn = "From the Sunnah: the Hadith of Jibril",
                    textAr = "سأل جبريل عليه السلام النبيَّ صلى الله عليه وسلم عن الإيمان، فقال صلى الله عليه وسلم: «أَنْ تُؤْمِنَ بِاللَّهِ وَمَلَائِكَتِهِ وَكُتُبِهِ وَرُسُلِهِ وَالْيَوْمِ الْآخِرِ وَتُؤْمِنَ بِالْقَدَرِ خَيْرِهِ وَشَرِّهِ». رواه مسلم في صحيحه، في كتاب الإيمان.",
                    textEn = "Jibril (Gabriel) asked the Prophet ﷺ about iman (faith), and he ﷺ said: \"It is to believe in Allah, His angels, His books, His messengers, the Last Day, and to believe in divine decree, its good and its bad.\" Narrated by Muslim in his Sahih, in the Book of Faith.",
                    kind = AcademySectionKind.REVELATION
                ),
                AcademySection(
                    headingAr = "شرح موجز", headingEn = "Brief explanation",
                    textAr = "أركان الإيمان ستة: الإيمان بالله ربًّا ومعبودًا وحده، وبملائكته المخلوقين من نور المطيعين له، وبكتبه المنزلة على رسله وآخرها القرآن الكريم، وبرسله جميعًا وخاتمهم محمد صلى الله عليه وسلم، وباليوم الآخر وما فيه من بعث وحساب وجزاء، وبالقدر خيره وشره وأن كل شيء بعلم الله ومشيئته. ولا يكتمل إيمان العبد حتى يؤمن بها جميعًا.",
                    textEn = "The pillars of faith are six: belief in Allah as the only Lord worthy of worship; in His angels, created from light and obedient to Him; in His books revealed to His messengers, the last being the Qur'an; in all His messengers, the final one being Muhammad ﷺ; in the Last Day with its resurrection, reckoning and recompense; and in divine decree, its good and its bad, that all things occur by Allah's knowledge and will. Faith is incomplete without all six.",
                    kind = AcademySectionKind.EXPLANATION
                )
            ),
            sources = listOf(
                "صحيح مسلم، كتاب الإيمان، حديث جبريل عليه السلام (Sahih Muslim, Book of Faith, the Hadith of Jibril)",
                "شرح صحيح مسلم للإمام النووي (Sharh Sahih Muslim by Imam an-Nawawi)"
            ),
            ayahRefs = listOf(2 to 285),
            link = AcademyLink.NONE,
            quiz = listOf(
                AcademyQuizQuestion(
                    questionAr = "كم عدد أركان الإيمان؟",
                    questionEn = "How many pillars of iman are there?",
                    optionsAr = listOf("خمسة", "ستة", "سبعة", "أربعة"),
                    optionsEn = listOf("Five", "Six", "Seven", "Four"),
                    correctIndex = 1,
                    explanationAr = "أركان الإيمان ستة كما في حديث جبريل عليه السلام رواه مسلم.",
                    explanationEn = "There are six pillars of faith, as in the Hadith of Jibril narrated by Muslim."
                ),
                AcademyQuizQuestion(
                    questionAr = "أيُّ مما يلي ليس من أركان الإيمان؟",
                    questionEn = "Which of the following is NOT a pillar of iman?",
                    optionsAr = listOf("الإيمان بالملائكة", "الإيمان بالقدر", "إقامة الصلاة", "الإيمان باليوم الآخر"),
                    optionsEn = listOf("Belief in the angels", "Belief in divine decree", "Establishing prayer", "Belief in the Last Day"),
                    correctIndex = 2,
                    explanationAr = "الصلاة من أركان الإسلام الخمسة، وليست من أركان الإيمان الستة.",
                    explanationEn = "Prayer is one of the five pillars of Islam, not one of the six pillars of iman."
                ),
                AcademyQuizQuestion(
                    questionAr = "من سأل النبي صلى الله عليه وسلم عن الإيمان في هذا الحديث؟",
                    questionEn = "Who asked the Prophet ﷺ about iman in this hadith?",
                    optionsAr = listOf("أبو بكر رضي الله عنه", "جبريل عليه السلام", "عمر رضي الله عنه", "معاذ رضي الله عنه"),
                    optionsEn = listOf("Abu Bakr (may Allah be pleased with him)", "Jibril (Gabriel)", "'Umar (may Allah be pleased with him)", "Mu'adh (may Allah be pleased with him)"),
                    correctIndex = 1,
                    explanationAr = "جاء جبريل عليه السلام في صورة رجل وسأل النبي صلى الله عليه وسلم عن الإسلام والإيمان والإحسان.",
                    explanationEn = "Jibril came in the form of a man and asked the Prophet ﷺ about Islam, iman and ihsan."
                )
            )
        ),

        AcademyLesson(
            id = "truthfulness",
            category = AcademyCategory.AKHLAQ,
            level = AcademyLevel.BEGINNER,
            age = AcademyAge.CHILDREN,
            unitAr = "مكارم الأخلاق", unitEn = "Noble Character",
            order = 6,
            titleAr = "الصدق",
            titleEn = "Truthfulness",
            summaryAr = "أمر الله المؤمنين أن يكونوا مع الصادقين، والصدق يهدي إلى البر والجنة.",
            summaryEn = "Allah commanded the believers to be with the truthful; truthfulness leads to righteousness and Paradise.",
            minutes = 5, points = 10,
            sections = listOf(
                AcademySection(
                    headingAr = "من القرآن الكريم", headingEn = "From the Qur'an",
                    textAr = "قال الله تعالى: ﴿يَا أَيُّهَا الَّذِينَ آمَنُوا اتَّقُوا اللَّهَ وَكُونُوا مَعَ الصَّادِقِينَ﴾ [التوبة: 119].",
                    textEn = "Allah says: \"O you who have believed, fear Allah and be with those who are true\" [At-Tawbah 9:119].",
                    kind = AcademySectionKind.REVELATION
                ),
                AcademySection(
                    headingAr = "من السنة النبوية", headingEn = "From the Sunnah",
                    textAr = "قال رسول الله صلى الله عليه وسلم: «عَلَيْكُمْ بِالصِّدْقِ، فَإِنَّ الصِّدْقَ يَهْدِي إِلَى الْبِرِّ، وَإِنَّ الْبِرَّ يَهْدِي إِلَى الْجَنَّةِ...». متفق عليه: رواه البخاري ومسلم في صحيحيهما.",
                    textEn = "The Messenger of Allah ﷺ said: \"You must be truthful, for truthfulness leads to righteousness, and righteousness leads to Paradise...\" Agreed upon: narrated by al-Bukhari and Muslim in their Sahihs.",
                    kind = AcademySectionKind.REVELATION
                ),
                AcademySection(
                    headingAr = "شرح موجز", headingEn = "Brief explanation",
                    textAr = "الصدق أن يقول المسلم الحق ولا يكذب، وأن يوافق قوله عمله. وهو من أعظم الأخلاق؛ به يثق الناس ببعضهم، وبه ينجو العبد عند الله. والكذب يقود إلى الفجور ثم إلى النار كما جاء في تمام الحديث. فعوِّد نفسك الصدق في كلامك ووعدك، ولو كان الصدق صعبًا في بعض المواقف.",
                    textEn = "Truthfulness means speaking what is true, never lying, and matching one's words with one's deeds. It builds trust between people and brings salvation with Allah, while lying leads to wickedness and then to the Fire, as the rest of the hadith states. Train yourself to be truthful in speech and promises, even when it is hard.",
                    kind = AcademySectionKind.EXPLANATION
                )
            ),
            sources = listOf(
                "القرآن الكريم، سورة التوبة، الآية 119 (Qur'an, Surah At-Tawbah, verse 119)",
                "صحيح البخاري وصحيح مسلم، حديث الحث على الصدق (Sahih al-Bukhari and Sahih Muslim, the hadith urging truthfulness)"
            ),
            ayahRefs = listOf(9 to 119),
            link = AcademyLink.NONE,
            quiz = listOf(
                AcademyQuizQuestion(
                    questionAr = "ماذا أمر الله المؤمنين في آية سورة التوبة؟",
                    questionEn = "What did Allah command the believers in the verse of At-Tawbah?",
                    optionsAr = listOf("أن يكونوا مع الأغنياء", "أن يتقوا الله ويكونوا مع الصادقين", "أن يسافروا كثيرًا", "أن يصمتوا دائمًا"),
                    optionsEn = listOf("To be with the wealthy", "To fear Allah and be with the truthful", "To travel often", "To always remain silent"),
                    correctIndex = 1,
                    explanationAr = "قال تعالى: ﴿اتَّقُوا اللَّهَ وَكُونُوا مَعَ الصَّادِقِينَ﴾ [التوبة: 119].",
                    explanationEn = "Allah says: \"Fear Allah and be with those who are true\" [9:119]."
                ),
                AcademyQuizQuestion(
                    questionAr = "إلى ماذا يهدي الصدق بحسب الحديث؟",
                    questionEn = "According to the hadith, what does truthfulness lead to?",
                    optionsAr = listOf("إلى البر ثم إلى الجنة", "إلى المال", "إلى الشهرة", "إلى النوم"),
                    optionsEn = listOf("To righteousness, then to Paradise", "To wealth", "To fame", "To sleep"),
                    correctIndex = 0,
                    explanationAr = "«فَإِنَّ الصِّدْقَ يَهْدِي إِلَى الْبِرِّ، وَإِنَّ الْبِرَّ يَهْدِي إِلَى الْجَنَّةِ» متفق عليه.",
                    explanationEn = "\"Truthfulness leads to righteousness, and righteousness leads to Paradise\" (agreed upon)."
                ),
                AcademyQuizQuestion(
                    questionAr = "أيُّ تصرف يدل على الصدق؟",
                    questionEn = "Which action shows truthfulness?",
                    optionsAr = listOf("إخفاء الحقيقة خوفًا من اللوم", "الاعتراف بالخطأ وقول الحق", "الوعد دون نية الوفاء", "نقل كلام لم تتأكد منه"),
                    optionsEn = listOf("Hiding the truth for fear of blame", "Admitting a mistake and speaking the truth", "Promising with no intention to fulfil", "Repeating unverified talk"),
                    correctIndex = 1,
                    explanationAr = "الصادق يقول الحق ويعترف بخطئه، ويوافق قوله عمله.",
                    explanationEn = "The truthful person speaks the truth, admits mistakes, and matches words with deeds."
                )
            )
        ),

        AcademyLesson(
            id = "morning-evening-adhkar",
            category = AcademyCategory.DAILY,
            level = AcademyLevel.BEGINNER,
            age = AcademyAge.ALL,
            unitAr = "أذكار اليوم والليلة", unitEn = "Daily Remembrances",
            order = 7,
            titleAr = "فضل أذكار الصباح والمساء",
            titleEn = "The Virtue of Morning and Evening Adhkar",
            summaryAr = "أمر الله بذكره كثيرًا وتسبيحه بكرة وأصيلًا، والأذكار حصن المسلم في يومه وليلته.",
            summaryEn = "Allah commanded abundant remembrance and glorification morning and evening; adhkar are a Muslim's fortress.",
            minutes = 5, points = 10,
            sections = listOf(
                AcademySection(
                    headingAr = "من القرآن الكريم", headingEn = "From the Qur'an",
                    textAr = "قال الله تعالى: ﴿يَا أَيُّهَا الَّذِينَ آمَنُوا اذْكُرُوا اللَّهَ ذِكْرًا كَثِيرًا * وَسَبِّحُوهُ بُكْرَةً وَأَصِيلًا﴾ [الأحزاب: 41-42]. والبكرة أول النهار، والأصيل آخره قبل غروب الشمس.",
                    textEn = "Allah says: \"O you who have believed, remember Allah with much remembrance, and exalt Him morning and afternoon\" [Al-Ahzab 33:41-42]. \"Morning\" is the start of the day and \"afternoon\" (asil) is its end before sunset.",
                    kind = AcademySectionKind.REVELATION
                ),
                AcademySection(
                    headingAr = "شرح موجز", headingEn = "Brief explanation",
                    textAr = "كان النبي صلى الله عليه وسلم يحافظ على أذكار مخصوصة في الصباح والمساء، كآية الكرسي والمعوذات وسيد الاستغفار، وقد جمعها العلماء في كتب الأذكار. وهي سبب لحفظ الله للعبد وطمأنينة قلبه وبداية يومه وختامه بذكر ربه. وقد اختلف العلماء في تحديد أول وقت أذكار المساء وآخره اختلافًا يسيرًا، والأمر فيه واسع؛ فالمهم المحافظة عليها كل يوم.",
                    textEn = "The Prophet ﷺ regularly recited specific remembrances in the morning and evening, such as Ayat al-Kursi, the Mu'awwidhat (the last three surahs) and Sayyid al-Istighfar; scholars collected them in books of adhkar. They are a means of Allah's protection and of tranquillity of heart. Scholars differ slightly over the exact start and end of the evening adhkar time; the matter is flexible, and what matters is keeping them up daily.",
                    kind = AcademySectionKind.EXPLANATION
                )
            ),
            sources = listOf(
                "القرآن الكريم، سورة الأحزاب، الآيتان 41-42 (Qur'an, Surah Al-Ahzab, verses 41-42)",
                "الأذكار للإمام النووي (Al-Adhkar by Imam an-Nawawi)",
                "حصن المسلم لسعيد بن وهف القحطاني (Hisn al-Muslim by Sa'id ibn Wahf al-Qahtani)"
            ),
            ayahRefs = listOf(33 to 41, 33 to 42),
            link = AcademyLink.ADHKAR,
            quiz = listOf(
                AcademyQuizQuestion(
                    questionAr = "ما معنى «بُكْرَةً وَأَصِيلًا» في الآية؟",
                    questionEn = "What does \"morning and afternoon\" (bukratan wa asila) mean in the verse?",
                    optionsAr = listOf("أول النهار وآخره", "وسط الليل فقط", "يوم الجمعة فقط", "أول الشهر وآخره"),
                    optionsEn = listOf("The beginning and end of the day", "Only the middle of the night", "Only on Friday", "The start and end of the month"),
                    correctIndex = 0,
                    explanationAr = "البكرة أول النهار، والأصيل آخره قبل غروب الشمس [الأحزاب: 42].",
                    explanationEn = "Bukrah is the start of the day and asil its end before sunset [33:42]."
                ),
                AcademyQuizQuestion(
                    questionAr = "أيُّ مما يلي من أذكار الصباح والمساء المعروفة؟",
                    questionEn = "Which of these is a well-known morning and evening remembrance?",
                    optionsAr = listOf("آية الكرسي", "سورة الكهف كاملة", "دعاء السفر", "تلبية الحج"),
                    optionsEn = listOf("Ayat al-Kursi", "The whole of Surah Al-Kahf", "The travel supplication", "The Talbiyah of Hajj"),
                    correctIndex = 0,
                    explanationAr = "من أذكار الصباح والمساء آية الكرسي والمعوذات وسيد الاستغفار.",
                    explanationEn = "Morning and evening adhkar include Ayat al-Kursi, the Mu'awwidhat and Sayyid al-Istighfar."
                ),
                AcademyQuizQuestion(
                    questionAr = "ما فائدة المحافظة على أذكار الصباح والمساء؟",
                    questionEn = "What is the benefit of keeping up morning and evening adhkar?",
                    optionsAr = listOf("حفظ الله وطمأنينة القلب", "الغنى المضمون", "ترك الصلاة", "لا فائدة منها"),
                    optionsEn = listOf("Allah's protection and tranquillity of heart", "Guaranteed wealth", "Leaving prayer", "No benefit at all"),
                    correctIndex = 0,
                    explanationAr = "الأذكار حصن للمسلم وسبب لحفظ الله له وطمأنينة قلبه.",
                    explanationEn = "Adhkar are a fortress for the Muslim, a means of Allah's protection and inner peace."
                )
            )
        ),

        // ---------------------------------------------------------------
        // Intermediate path
        // ---------------------------------------------------------------

        AcademyLesson(
            id = "tajweed-articulation-points",
            category = AcademyCategory.QURAN_TAJWEED,
            level = AcademyLevel.INTERMEDIATE,
            age = AcademyAge.BEGINNERS,
            unitAr = "أساسيات التجويد", unitEn = "Foundations of Tajweed",
            order = 1,
            titleAr = "مدخل إلى مخارج الحروف",
            titleEn = "Introduction to the Articulation Points (Makharij)",
            summaryAr = "لكل حرف مخرج يخرج منه، ومعرفة المخارج أول خطوات إتقان تلاوة القرآن.",
            summaryEn = "Every letter has a point of articulation; knowing the makharij is the first step to precise recitation.",
            minutes = 7, points = 15,
            sections = listOf(
                AcademySection(
                    headingAr = "مثال من القرآن الكريم", headingEn = "An example from the Qur'an",
                    textAr = "قال الله تعالى: ﴿بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ﴾ [الفاتحة: 1]. تأمل مخارج حروفها: الباء من الشفتين، والسين من طرف اللسان، والحاء من وسط الحلق، والميم من الشفتين مع غنة من الخيشوم.",
                    textEn = "Allah says: \"In the name of Allah, the Most Merciful, the Especially Merciful\" [Al-Fatihah 1:1]. Notice its letters' articulation points: ba from the lips, sin from the tip of the tongue, ha from the middle of the throat, and mim from the lips with nasal resonance (ghunnah) from the nasal passage.",
                    kind = AcademySectionKind.REVELATION
                ),
                AcademySection(
                    headingAr = "شرح موجز", headingEn = "Brief explanation",
                    textAr = "المخرج هو الموضع الذي يخرج منه الحرف ويتميز به عن غيره. وقد عدَّ الإمام ابن الجزري في منظومته «المقدمة الجزرية» مخارج الحروف سبعة عشر مخرجًا، ترجع إلى خمسة مخارج عامة: الجوف، والحلق، واللسان، والشفتان، والخيشوم. وبعض العلماء المتقدمين عدّوها ستة عشر أو أربعة عشر بحسب اعتبارهم بعض المخارج؛ فالخلاف في العدّ لا في نطق الحروف نفسها. ولا تُتقن المخارج إلا بالتلقي والمشافهة عن شيخ متقن.",
                    textEn = "The makhraj is the place from which a letter is produced and by which it is distinguished. Imam Ibn al-Jazari counted seventeen articulation points in his poem al-Muqaddimah al-Jazariyyah, grouped under five general areas: the oral cavity (jawf), the throat, the tongue, the lips, and the nasal passage. Some earlier scholars counted sixteen or fourteen depending on how they grouped certain points; the difference is in counting, not in how the letters are pronounced. Makharij are only mastered by learning directly from a qualified teacher.",
                    kind = AcademySectionKind.EXPLANATION
                )
            ),
            sources = listOf(
                "القرآن الكريم، سورة الفاتحة، الآية 1 (Qur'an, Surah Al-Fatihah, verse 1)",
                "المقدمة الجزرية للإمام محمد بن الجزري، باب مخارج الحروف (Al-Muqaddimah al-Jazariyyah by Imam Ibn al-Jazari, chapter on articulation points)"
            ),
            ayahRefs = listOf(1 to 1),
            link = AcademyLink.MUSHAF,
            quiz = listOf(
                AcademyQuizQuestion(
                    questionAr = "ما المخرج في علم التجويد؟",
                    questionEn = "What is a makhraj in tajweed?",
                    optionsAr = listOf("سرعة القراءة", "الموضع الذي يخرج منه الحرف", "عدد آيات السورة", "موضع الوقف"),
                    optionsEn = listOf("The speed of reading", "The place from which a letter is produced", "The number of verses in a surah", "The place of pausing"),
                    correctIndex = 1,
                    explanationAr = "المخرج هو موضع خروج الحرف الذي يتميز به عن غيره من الحروف.",
                    explanationEn = "The makhraj is the point of production that distinguishes a letter from others."
                ),
                AcademyQuizQuestion(
                    questionAr = "كم عدد المخارج عند الإمام ابن الجزري؟",
                    questionEn = "How many articulation points did Imam Ibn al-Jazari count?",
                    optionsAr = listOf("عشرة", "أربعة عشر", "سبعة عشر", "ثمانية وعشرون"),
                    optionsEn = listOf("Ten", "Fourteen", "Seventeen", "Twenty-eight"),
                    correctIndex = 2,
                    explanationAr = "عدَّها ابن الجزري في الجزرية سبعة عشر مخرجًا، وبعض العلماء عدّوها ستة عشر أو أربعة عشر.",
                    explanationEn = "Ibn al-Jazari counted seventeen in al-Jazariyyah; some scholars counted sixteen or fourteen."
                ),
                AcademyQuizQuestion(
                    questionAr = "من أين تخرج الغنة؟",
                    questionEn = "From where does the ghunnah (nasal resonance) come?",
                    optionsAr = listOf("من الشفتين", "من الخيشوم", "من أقصى الحلق", "من طرف اللسان"),
                    optionsEn = listOf("From the lips", "From the nasal passage (khayshum)", "From the deepest part of the throat", "From the tip of the tongue"),
                    correctIndex = 1,
                    explanationAr = "الغنة صوت يخرج من الخيشوم، وهو أحد المخارج العامة الخمسة.",
                    explanationEn = "Ghunnah is a sound produced from the nasal passage, one of the five general areas."
                )
            )
        ),

        AcademyLesson(
            id = "tafsir-al-fatihah",
            category = AcademyCategory.TAFSIR,
            level = AcademyLevel.INTERMEDIATE,
            age = AcademyAge.BEGINNERS,
            unitAr = "تفسير قصار السور", unitEn = "Tafsir of the Short Surahs",
            order = 2,
            titleAr = "تفسير سورة الفاتحة: نظرة عامة",
            titleEn = "Tafsir of Surah Al-Fatihah: An Overview",
            summaryAr = "الفاتحة أعظم سورة في القرآن، جمعت الثناء على الله والعبادة والدعاء بالهداية.",
            summaryEn = "Al-Fatihah is the greatest surah, combining praise of Allah, worship, and the plea for guidance.",
            minutes = 8, points = 20,
            sections = listOf(
                AcademySection(
                    headingAr = "من القرآن الكريم", headingEn = "From the Qur'an",
                    textAr = "قال الله تعالى: ﴿الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ * الرَّحْمَٰنِ الرَّحِيمِ * مَالِكِ يَوْمِ الدِّينِ * إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ * اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ﴾ [الفاتحة: 2-6]. وقال تعالى: ﴿وَلَقَدْ آتَيْنَاكَ سَبْعًا مِنَ الْمَثَانِي وَالْقُرْآنَ الْعَظِيمَ﴾ [الحجر: 87].",
                    textEn = "Allah says: \"All praise is due to Allah, Lord of the worlds — the Most Merciful, the Especially Merciful — Master of the Day of Judgement. It is You we worship and You we ask for help. Guide us along the Straight Path\" [Al-Fatihah 1:2-6]. And He says: \"And We have certainly given you seven of the oft-repeated verses and the great Qur'an\" [Al-Hijr 15:87].",
                    kind = AcademySectionKind.REVELATION
                ),
                AcademySection(
                    headingAr = "شرح موجز", headingEn = "Brief explanation",
                    textAr = "سورة الفاتحة مكية، آياتها سبع، وهي ركن في كل ركعة من الصلاة، وتسمى أم الكتاب والسبع المثاني. بدأت بالثناء على الله بأسمائه وصفاته: فهو رب العالمين، الرحمن الرحيم، مالك يوم الدين يوم الحساب والجزاء. ثم جاء قوله: ﴿إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ﴾ جامعًا للعبادة والاستعانة بالله وحده، وهو قلب السورة. ثم دعاء العبد ربه أن يهديه الصراط المستقيم، صراط الذين أنعم الله عليهم من النبيين والصديقين والشهداء والصالحين، لا صراط المغضوب عليهم ولا الضالين. هذا ملخص ما ذكره ابن كثير في تفسيره والتفسير الميسر.",
                    textEn = "Al-Fatihah is a Makkan surah of seven verses, a pillar in every rak'ah of prayer, called Umm al-Kitab (Mother of the Book) and the Seven Oft-Repeated Verses. It opens with praise of Allah by His names and attributes: Lord of the worlds, the Most Merciful, Master of the Day of Judgement. Then \"It is You we worship and You we ask for help\" gathers worship and seeking help in Allah alone — the heart of the surah. Then comes the servant's plea for guidance to the Straight Path, the path of those Allah blessed among the prophets, the truthful, the martyrs and the righteous, not the path of those who earned anger or went astray. This summarises Ibn Kathir's tafsir and al-Tafsir al-Muyassar.",
                    kind = AcademySectionKind.EXPLANATION
                )
            ),
            sources = listOf(
                "القرآن الكريم، سورة الفاتحة، وسورة الحجر، الآية 87 (Qur'an, Surah Al-Fatihah, and Surah Al-Hijr, verse 87)",
                "تفسير القرآن العظيم لابن كثير، تفسير سورة الفاتحة (Tafsir al-Qur'an al-'Azim by Ibn Kathir, on Surah Al-Fatihah)",
                "التفسير الميسر، مجمع الملك فهد لطباعة المصحف الشريف (Al-Tafsir al-Muyassar, King Fahd Complex)"
            ),
            ayahRefs = listOf(1 to 2, 1 to 5, 15 to 87),
            link = AcademyLink.MUSHAF,
            quiz = listOf(
                AcademyQuizQuestion(
                    questionAr = "كم عدد آيات سورة الفاتحة؟",
                    questionEn = "How many verses does Surah Al-Fatihah have?",
                    optionsAr = listOf("خمس آيات", "ست آيات", "سبع آيات", "عشر آيات"),
                    optionsEn = listOf("Five", "Six", "Seven", "Ten"),
                    correctIndex = 2,
                    explanationAr = "آيات الفاتحة سبع، وهي السبع المثاني المذكورة في سورة الحجر.",
                    explanationEn = "Al-Fatihah has seven verses; it is the Seven Oft-Repeated Verses mentioned in Al-Hijr."
                ),
                AcademyQuizQuestion(
                    questionAr = "ما معنى «مَالِكِ يَوْمِ الدِّينِ»؟",
                    questionEn = "What does \"Master of the Day of Judgement\" mean?",
                    optionsAr = listOf("مالك يوم الجمعة", "المتصرف وحده في يوم الحساب والجزاء", "مالك أيام السنة", "صاحب يوم العيد"),
                    optionsEn = listOf("Owner of Friday", "The One who alone disposes affairs on the Day of Reckoning and Recompense", "Owner of the days of the year", "Master of the day of Eid"),
                    correctIndex = 1,
                    explanationAr = "يوم الدين هو يوم الحساب والجزاء، والله وحده المتصرف فيه.",
                    explanationEn = "The Day of Judgement is the Day of reckoning and recompense, disposed by Allah alone."
                ),
                AcademyQuizQuestion(
                    questionAr = "ما قلب سورة الفاتحة الجامع للعبادة والاستعانة؟",
                    questionEn = "Which verse is the heart of Al-Fatihah, gathering worship and seeking help?",
                    optionsAr = listOf("﴿الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ﴾", "﴿إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ﴾", "﴿اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ﴾", "﴿مَالِكِ يَوْمِ الدِّينِ﴾"),
                    optionsEn = listOf("\"All praise is due to Allah, Lord of the worlds\"", "\"It is You we worship and You we ask for help\"", "\"Guide us along the Straight Path\"", "\"Master of the Day of Judgement\""),
                    correctIndex = 1,
                    explanationAr = "جمعت الآية إفراد الله بالعبادة والاستعانة به وحده.",
                    explanationEn = "This verse singles out Allah for worship and for seeking help."
                )
            )
        ),

        AcademyLesson(
            id = "hadith-intention",
            category = AcademyCategory.HADITH,
            level = AcademyLevel.INTERMEDIATE,
            age = AcademyAge.ALL,
            unitAr = "أحاديث جامعة", unitEn = "Comprehensive Hadith",
            order = 3,
            titleAr = "حديث النية: إنما الأعمال بالنيات",
            titleEn = "The Hadith of Intention: Actions Are but by Intentions",
            summaryAr = "حديث عظيم جعله العلماء أحد أصول الإسلام؛ فالعمل لا يُقبل إلا بنية صالحة.",
            summaryEn = "A great hadith counted by scholars among the foundations of Islam: deeds are accepted only with a sound intention.",
            minutes = 6, points = 15,
            sections = listOf(
                AcademySection(
                    headingAr = "من السنة النبوية", headingEn = "From the Sunnah",
                    textAr = "قال رسول الله صلى الله عليه وسلم: «إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى...». متفق عليه: رواه البخاري ومسلم في صحيحيهما، وهو أول حديث في صحيح البخاري.",
                    textEn = "The Messenger of Allah ﷺ said: \"Actions are but by intentions, and every person shall have only that which he intended...\" Agreed upon: narrated by al-Bukhari and Muslim in their Sahihs; it is the first hadith in Sahih al-Bukhari.",
                    kind = AcademySectionKind.REVELATION
                ),
                AcademySection(
                    headingAr = "شرح موجز", headingEn = "Brief explanation",
                    textAr = "النية هي قصد القلب للعمل؛ بها يتميز العمل الصالح من العادة، وبها يخلص العمل لله أو يُصرف لغيره. فمن صلى أو تصدق أو تعلَّم يبتغي وجه الله قُبل عمله وأُجر عليه، ومن قصد رياء الناس لم ينفعه عمله عند الله. ولذلك عدَّ كثير من العلماء هذا الحديث أحد الأحاديث التي يدور عليها الإسلام. والنية محلها القلب، فلا يُشترط التلفظ بها عند جمهور العلماء.",
                    textEn = "Intention is the heart's purpose behind an act; by it worship is distinguished from habit, and a deed is made sincere for Allah or directed to others. Whoever prays, gives charity or learns seeking Allah's Face has his deed accepted and rewarded; whoever seeks people's praise gains nothing with Allah. Many scholars therefore counted this hadith among those around which Islam revolves. Intention resides in the heart; uttering it aloud is not required according to the majority of scholars.",
                    kind = AcademySectionKind.EXPLANATION
                )
            ),
            sources = listOf(
                "صحيح البخاري، أول حديث فيه، كتاب بدء الوحي (Sahih al-Bukhari, its first hadith, Book of the Beginning of Revelation)",
                "صحيح مسلم، كتاب الإمارة (Sahih Muslim, Book of Government)",
                "جامع العلوم والحكم لابن رجب الحنبلي، شرح الحديث الأول (Jami' al-'Ulum wa'l-Hikam by Ibn Rajab, commentary on the first hadith)"
            ),
            ayahRefs = listOf(98 to 5),
            link = AcademyLink.NONE,
            quiz = listOf(
                AcademyQuizQuestion(
                    questionAr = "أين ورد حديث النية؟",
                    questionEn = "Where is the hadith of intention narrated?",
                    optionsAr = listOf("في صحيح البخاري وصحيح مسلم", "في كتب التاريخ فقط", "في سنن أبي داود فقط", "لم يرد في كتب الحديث"),
                    optionsEn = listOf("In Sahih al-Bukhari and Sahih Muslim", "Only in history books", "Only in Sunan Abi Dawud", "It is not in hadith books"),
                    correctIndex = 0,
                    explanationAr = "الحديث متفق عليه، وهو أول حديث في صحيح البخاري.",
                    explanationEn = "The hadith is agreed upon and is the first hadith in Sahih al-Bukhari."
                ),
                AcademyQuizQuestion(
                    questionAr = "ما فائدة النية في العمل؟",
                    questionEn = "What is the role of intention in a deed?",
                    optionsAr = listOf("لا أثر لها", "تميّز العبادة من العادة وتجعل العمل خالصًا لله", "تغني عن العمل نفسه", "تُقال باللسان فقط"),
                    optionsEn = listOf("It has no effect", "It distinguishes worship from habit and makes the deed sincere for Allah", "It replaces the deed itself", "It is only spoken aloud"),
                    correctIndex = 1,
                    explanationAr = "بالنية يتميز العمل الصالح من العادة، وبها يكون الإخلاص لله تعالى.",
                    explanationEn = "Intention distinguishes worship from habit and makes the deed sincere for Allah."
                ),
                AcademyQuizQuestion(
                    questionAr = "أين محل النية عند جمهور العلماء؟",
                    questionEn = "Where does intention reside, according to the majority of scholars?",
                    optionsAr = listOf("في اللسان", "في القلب", "في الكتابة", "في الإشارة"),
                    optionsEn = listOf("On the tongue", "In the heart", "In writing", "In gesture"),
                    correctIndex = 1,
                    explanationAr = "النية قصد القلب، ولا يُشترط التلفظ بها عند جمهور العلماء.",
                    explanationEn = "Intention is the heart's purpose; uttering it is not required by the majority."
                )
            )
        ),

        AcademyLesson(
            id = "abu-bakr-as-siddiq",
            category = AcademyCategory.PROPHETS_COMPANIONS,
            level = AcademyLevel.INTERMEDIATE,
            age = AcademyAge.ALL,
            unitAr = "سير الصحابة", unitEn = "Biographies of the Companions",
            order = 4,
            titleAr = "أبو بكر الصديق رضي الله عنه",
            titleEn = "Abu Bakr as-Siddiq (may Allah be pleased with him)",
            summaryAr = "صاحب النبي صلى الله عليه وسلم في الغار، وأول الخلفاء الراشدين، وأفضل هذه الأمة بعد نبيها عند أهل السنة.",
            summaryEn = "The Prophet's companion in the cave and the first of the Rightly Guided Caliphs.",
            minutes = 7, points = 15,
            sections = listOf(
                AcademySection(
                    headingAr = "من القرآن الكريم", headingEn = "From the Qur'an",
                    textAr = "قال الله تعالى في شأن الهجرة: ﴿...إِذْ هُمَا فِي الْغَارِ إِذْ يَقُولُ لِصَاحِبِهِ لَا تَحْزَنْ إِنَّ اللَّهَ مَعَنَا...﴾ [التوبة: 40]. وصاحبه في الغار هو أبو بكر رضي الله عنه باتفاق المفسرين.",
                    textEn = "Allah says concerning the Hijrah: \"...when they were in the cave and he said to his companion, 'Do not grieve; indeed Allah is with us'...\" [At-Tawbah 9:40]. His companion in the cave was Abu Bakr, by agreement of the commentators.",
                    kind = AcademySectionKind.REVELATION
                ),
                AcademySection(
                    headingAr = "شرح موجز", headingEn = "Brief explanation",
                    textAr = "أبو بكر عبد الله بن أبي قحافة رضي الله عنه من أوائل من أسلم، ولُقِّب بالصديق لتصديقه النبي صلى الله عليه وسلم وتصديقه خبر الإسراء حين كذَّبه الناس. رافق النبي صلى الله عليه وسلم في الهجرة إلى المدينة، وبذل ماله في نصرة الإسلام وعتق المستضعفين. وبعد وفاة النبي صلى الله عليه وسلم بويع خليفةً للمسلمين، فثبَّت الله به الأمة، وحارب المرتدين ومانعي الزكاة، وجُمع القرآن في عهده جمعًا أول. توفي رضي الله عنه سنة ثلاث عشرة للهجرة ودُفن بجوار النبي صلى الله عليه وسلم في المدينة.",
                    textEn = "Abu Bakr 'Abdullah ibn Abi Quhafah was among the earliest to embrace Islam and was titled as-Siddiq (the Affirmer of Truth) for believing the Prophet ﷺ, including the report of the Isra' when others denied it. He accompanied the Prophet ﷺ on the Hijrah to Madinah and spent his wealth supporting Islam and freeing the oppressed. After the Prophet's death he was given allegiance as caliph; through him Allah steadied the ummah, he fought the apostates and those withholding zakah, and the Qur'an was first compiled in his era. He died in 13 AH and was buried beside the Prophet ﷺ in Madinah.",
                    kind = AcademySectionKind.EXPLANATION
                )
            ),
            sources = listOf(
                "القرآن الكريم، سورة التوبة، الآية 40 (Qur'an, Surah At-Tawbah, verse 40)",
                "صحيح البخاري، كتاب فضائل أصحاب النبي صلى الله عليه وسلم (Sahih al-Bukhari, Book of the Virtues of the Prophet's Companions)",
                "البداية والنهاية لابن كثير (Al-Bidayah wa'n-Nihayah by Ibn Kathir)"
            ),
            ayahRefs = listOf(9 to 40),
            link = AcademyLink.LIBRARY,
            quiz = listOf(
                AcademyQuizQuestion(
                    questionAr = "من صاحب النبي صلى الله عليه وسلم في غار ثور؟",
                    questionEn = "Who was the Prophet's companion in the cave of Thawr?",
                    optionsAr = listOf("عمر بن الخطاب", "أبو بكر الصديق", "علي بن أبي طالب", "عثمان بن عفان"),
                    optionsEn = listOf("'Umar ibn al-Khattab", "Abu Bakr as-Siddiq", "'Ali ibn Abi Talib", "'Uthman ibn 'Affan"),
                    correctIndex = 1,
                    explanationAr = "صاحبه في الغار أبو بكر رضي الله عنه كما في آية سورة التوبة.",
                    explanationEn = "His companion in the cave was Abu Bakr, as in the verse of At-Tawbah."
                ),
                AcademyQuizQuestion(
                    questionAr = "لماذا لُقِّب أبو بكر بالصديق؟",
                    questionEn = "Why was Abu Bakr titled as-Siddiq?",
                    optionsAr = listOf("لكثرة صدقته فقط", "لتصديقه النبي صلى الله عليه وسلم وخبر الإسراء", "لأنه أول من هاجر", "لأنه كتب القرآن بيده"),
                    optionsEn = listOf("Only for his much charity", "For affirming the Prophet ﷺ and the report of the Isra'", "Because he was first to emigrate", "Because he wrote the Qur'an by hand"),
                    correctIndex = 1,
                    explanationAr = "لُقِّب بالصديق لتصديقه النبي صلى الله عليه وسلم، ومن ذلك تصديقه خبر الإسراء.",
                    explanationEn = "He was titled as-Siddiq for affirming the Prophet ﷺ, including the Isra' report."
                ),
                AcademyQuizQuestion(
                    questionAr = "ما أبرز أعمال أبي بكر رضي الله عنه في خلافته؟",
                    questionEn = "What were Abu Bakr's most notable acts as caliph?",
                    optionsAr = listOf("فتح الأندلس", "تثبيت الأمة وقتال المرتدين وجمع القرآن جمعًا أول", "بناء مدينة بغداد", "تدوين صحيح البخاري"),
                    optionsEn = listOf("Conquering al-Andalus", "Steadying the ummah, fighting the apostates, and the first compilation of the Qur'an", "Building Baghdad", "Compiling Sahih al-Bukhari"),
                    correctIndex = 1,
                    explanationAr = "في خلافته ثبَّت الله الأمة، وقاتل المرتدين ومانعي الزكاة، وجُمع القرآن.",
                    explanationEn = "In his caliphate the ummah was steadied, apostates were fought, and the Qur'an was compiled."
                )
            )
        ),

        AcademyLesson(
            id = "pillars-of-prayer",
            category = AcademyCategory.FIQH,
            level = AcademyLevel.INTERMEDIATE,
            age = AcademyAge.ADULTS,
            unitAr = "أحكام الصلاة", unitEn = "Rulings of Prayer",
            order = 5,
            titleAr = "أركان الصلاة",
            titleEn = "The Pillars of Prayer",
            summaryAr = "أفعال وأقوال لا تصح الصلاة بدونها، مع بيان اختلاف المذاهب في عدّها وتسميتها.",
            summaryEn = "Acts and words without which prayer is invalid, noting how the schools differ in counting and naming them.",
            minutes = 8, points = 20,
            sections = listOf(
                AcademySection(
                    headingAr = "من القرآن والسنة", headingEn = "From the Qur'an and Sunnah",
                    textAr = "قال الله تعالى: ﴿وَأَقِيمُوا الصَّلَاةَ وَآتُوا الزَّكَاةَ وَارْكَعُوا مَعَ الرَّاكِعِينَ﴾ [البقرة: 43]. وقال رسول الله صلى الله عليه وسلم: «صَلُّوا كَمَا رَأَيْتُمُونِي أُصَلِّي». رواه البخاري في صحيحه.",
                    textEn = "Allah says: \"And establish prayer and give zakah and bow with those who bow\" [Al-Baqarah 2:43]. And the Messenger of Allah ﷺ said: \"Pray as you have seen me pray.\" Narrated by al-Bukhari in his Sahih.",
                    kind = AcademySectionKind.REVELATION
                ),
                AcademySection(
                    headingAr = "شرح موجز", headingEn = "Brief explanation",
                    textAr = "أركان الصلاة هي أجزاؤها التي لا تصح الصلاة إلا بها، ومنها عند جمهور الفقهاء: القيام في الفرض للقادر، وتكبيرة الإحرام، وقراءة الفاتحة، والركوع، والرفع منه، والسجود، والجلوس بين السجدتين، والتشهد الأخير والجلوس له، والتسليم، والطمأنينة في الأركان، والترتيب بينها. فمن ترك ركنًا عمدًا بطلت صلاته، ومن تركه سهوًا وجب عليه الإتيان به على التفصيل المعروف في كتب الفقه.",
                    textEn = "The pillars of prayer are its parts without which it is invalid. According to the majority of jurists they include: standing in the obligatory prayer for one who is able, the opening takbir, reciting Al-Fatihah, bowing, rising from bowing, prostration, sitting between the two prostrations, the final tashahhud and sitting for it, the closing salam, tranquillity in each pillar, and performing them in order. Deliberately omitting a pillar invalidates the prayer; omitting one forgetfully requires making it up as detailed in fiqh books.",
                    kind = AcademySectionKind.EXPLANATION
                ),
                AcademySection(
                    headingAr = "مواضع خلاف معتبر بين المذاهب", headingEn = "Points of valid scholarly difference",
                    textAr = "اختلفت المذاهب في عدّ الأركان وتسميتها؛ فالحنفية يفرقون بين الفرض والواجب، فيعدّون بعض ما يسميه غيرهم ركنًا واجبًا يُجبر بسجود السهو، واختلفوا أيضًا في حكم قراءة الفاتحة خلف الإمام وفي بعض هيئات الصلاة. فلا يُنكر على من صلى على مذهب معتبر، ومن أراد التفصيل فليرجع إلى كتب الفقه المقارن.",
                    textEn = "The schools differ in counting and naming the pillars: the Hanafis distinguish between fard (obligatory) and wajib, counting some acts others call pillars as wajib that are remedied by the prostration of forgetfulness; they also differ on reciting Al-Fatihah behind the imam and on some postures. One who prays according to a recognised school is not to be denounced; for detail, consult works of comparative fiqh.",
                    kind = AcademySectionKind.EXPLANATION
                )
            ),
            sources = listOf(
                "القرآن الكريم، سورة البقرة، الآية 43 (Qur'an, Surah Al-Baqarah, verse 43)",
                "صحيح البخاري، كتاب الأذان (Sahih al-Bukhari, Book of the Call to Prayer)",
                "بداية المجتهد ونهاية المقتصد لابن رشد (Bidayat al-Mujtahid by Ibn Rushd)",
                "الفقه على المذاهب الأربعة لعبد الرحمن الجزيري (Al-Fiqh 'ala al-Madhahib al-Arba'ah by 'Abd al-Rahman al-Jaziri)"
            ),
            ayahRefs = listOf(2 to 43),
            link = AcademyLink.PRAYER,
            quiz = listOf(
                AcademyQuizQuestion(
                    questionAr = "ما المراد بأركان الصلاة؟",
                    questionEn = "What is meant by the pillars of prayer?",
                    optionsAr = listOf("سنن مستحبة", "أجزاء لا تصح الصلاة إلا بها", "أدعية بعد الصلاة", "أوقات الصلاة"),
                    optionsEn = listOf("Recommended sunnahs", "Parts without which prayer is invalid", "Supplications after prayer", "The prayer times"),
                    correctIndex = 1,
                    explanationAr = "الركن جزء من الصلاة لا تصح بدونه، بخلاف السنة المستحبة.",
                    explanationEn = "A pillar is part of the prayer without which it is invalid, unlike a recommended sunnah."
                ),
                AcademyQuizQuestion(
                    questionAr = "أيُّ مما يلي من أركان الصلاة عند جمهور الفقهاء؟",
                    questionEn = "Which of these is a pillar of prayer according to the majority?",
                    optionsAr = listOf("رفع اليدين عند الركوع", "الركوع والطمأنينة فيه", "قراءة سورة بعد الفاتحة", "الجهر بالبسملة"),
                    optionsEn = listOf("Raising the hands when bowing", "Bowing with tranquillity", "Reciting a surah after Al-Fatihah", "Reciting the Basmalah aloud"),
                    correctIndex = 1,
                    explanationAr = "الركوع ركن، والطمأنينة فيه ركن عند جمهور الفقهاء.",
                    explanationEn = "Bowing is a pillar, and tranquillity in it is a pillar according to the majority."
                ),
                AcademyQuizQuestion(
                    questionAr = "ما الموقف الصحيح من اختلاف المذاهب في عدّ أركان الصلاة؟",
                    questionEn = "What is the right attitude to the schools' differences in counting prayer's pillars?",
                    optionsAr = listOf("إنكار صلاة المخالف", "احترام المذاهب المعتبرة وعدم الإنكار على من عمل بها", "ترك الصلاة حتى يتفق العلماء", "القول بأنه لا خلاف أصلًا"),
                    optionsEn = listOf("Declaring the other's prayer invalid", "Respecting recognised schools and not denouncing those who follow them", "Leaving prayer until scholars agree", "Claiming there is no difference at all"),
                    correctIndex = 1,
                    explanationAr = "اختلفت المذاهب في العدّ والتسمية، كتفريق الحنفية بين الفرض والواجب، ولكل أدلته.",
                    explanationEn = "Schools differ in counting and naming, e.g. the Hanafi fard/wajib distinction, each with evidence."
                )
            )
        ),

        AcademyLesson(
            id = "reflecting-ash-sharh",
            category = AcademyCategory.DAILY,
            level = AcademyLevel.INTERMEDIATE,
            age = AcademyAge.ALL,
            unitAr = "تدبر وتأمل", unitEn = "Reflection and Contemplation",
            order = 6,
            titleAr = "تدبر سورة الشرح: مع العسر يسرًا",
            titleEn = "Reflecting on Surah Ash-Sharh: With Hardship Comes Ease",
            summaryAr = "سورة قصيرة عظيمة المعنى: شرح الصدر، ووضع الوزر، وبشارة أن مع العسر يسرًا.",
            summaryEn = "A short surah of great meaning: the expanded chest, the lifted burden, and the promise that with hardship comes ease.",
            minutes = 6, points = 15,
            sections = listOf(
                AcademySection(
                    headingAr = "من القرآن الكريم", headingEn = "From the Qur'an",
                    textAr = "قال الله تعالى: ﴿أَلَمْ نَشْرَحْ لَكَ صَدْرَكَ * وَوَضَعْنَا عَنكَ وِزْرَكَ * الَّذِي أَنقَضَ ظَهْرَكَ * وَرَفَعْنَا لَكَ ذِكْرَكَ * فَإِنَّ مَعَ الْعُسْرِ يُسْرًا * إِنَّ مَعَ الْعُسْرِ يُسْرًا * فَإِذَا فَرَغْتَ فَانصَبْ * وَإِلَىٰ رَبِّكَ فَارْغَبْ﴾ [الشرح: 1-8].",
                    textEn = "Allah says: \"Did We not expand for you your chest? And We removed from you your burden which had weighed upon your back, and raised high for you your repute. For indeed, with hardship comes ease; indeed, with hardship comes ease. So when you have finished, then stand up for worship, and to your Lord direct your longing\" [Ash-Sharh 94:1-8].",
                    kind = AcademySectionKind.REVELATION
                ),
                AcademySection(
                    headingAr = "تدبر موجز", headingEn = "Brief reflection",
                    textAr = "يذكّر الله نبيه صلى الله عليه وسلم بنعمه عليه: شرح الصدر بالإيمان والنبوة، ووضع الوزر، ورفع الذكر فلا يُذكر الله إلا ويُذكر معه رسوله في الأذان والتشهد. ثم يبشّره أن اليسر مصاحب للعسر لا بعده فقط، فقال: ﴿مَعَ الْعُسْرِ﴾ ولم يقل بعد العسر، وكرر البشارة تأكيدًا. ويلاحظ المفسرون أن «العسر» جاء معرفة و«يسرًا» نكرة، فالعسر الواحد لا يغلب يسرين. وخُتمت السورة بالأمر بالاجتهاد في العبادة بعد الفراغ من الأشغال، وتوجيه الرغبة والرجاء إلى الله وحده. هذا ملخص ما في تفسير ابن كثير والتفسير الميسر.",
                    textEn = "Allah reminds His Prophet ﷺ of His favours: expanding his chest with faith and prophethood, removing his burden, and raising his repute, so that Allah is not mentioned without His Messenger being mentioned in the adhan and tashahhud. Then He gives glad tidings that ease accompanies hardship, not merely follows it — \"with hardship\" — repeating the promise for emphasis. Commentators note that \"hardship\" is definite while \"ease\" is indefinite, so one hardship cannot overcome two eases. The surah closes by commanding earnest worship after finishing one's tasks and directing longing and hope to Allah alone. This summarises Ibn Kathir's tafsir and al-Tafsir al-Muyassar.",
                    kind = AcademySectionKind.EXPLANATION
                )
            ),
            sources = listOf(
                "القرآن الكريم، سورة الشرح (Qur'an, Surah Ash-Sharh)",
                "تفسير القرآن العظيم لابن كثير، تفسير سورة الشرح (Tafsir al-Qur'an al-'Azim by Ibn Kathir, on Surah Ash-Sharh)",
                "التفسير الميسر، مجمع الملك فهد لطباعة المصحف الشريف (Al-Tafsir al-Muyassar, King Fahd Complex)"
            ),
            ayahRefs = listOf(94 to 5, 94 to 6),
            link = AcademyLink.MUSHAF,
            quiz = listOf(
                AcademyQuizQuestion(
                    questionAr = "ما البشارة المكررة في سورة الشرح؟",
                    questionEn = "What promise is repeated in Surah Ash-Sharh?",
                    optionsAr = listOf("أن المال يأتي مع العسر", "أن مع العسر يسرًا", "أن العسر لا ينتهي", "أن الراحة في النوم"),
                    optionsEn = listOf("That wealth comes with hardship", "That with hardship comes ease", "That hardship never ends", "That rest is in sleep"),
                    correctIndex = 1,
                    explanationAr = "قال تعالى: ﴿فَإِنَّ مَعَ الْعُسْرِ يُسْرًا * إِنَّ مَعَ الْعُسْرِ يُسْرًا﴾ [الشرح: 5-6].",
                    explanationEn = "\"For indeed, with hardship comes ease; indeed, with hardship comes ease\" [94:5-6]."
                ),
                AcademyQuizQuestion(
                    questionAr = "ما دلالة قوله «مَعَ الْعُسْرِ» دون «بعد العسر»؟",
                    questionEn = "What is the significance of \"with hardship\" rather than \"after hardship\"?",
                    optionsAr = listOf("أن اليسر مصاحب للعسر لا بعده فقط", "أنه لا يسر أصلًا", "أن العسر أطول من اليسر", "لا دلالة لها"),
                    optionsEn = listOf("Ease accompanies hardship, not only follows it", "There is no ease at all", "Hardship is longer than ease", "It has no significance"),
                    correctIndex = 0,
                    explanationAr = "اليسر مصاحب للعسر وملازم له، وهذا من عظيم البشارة في السورة.",
                    explanationEn = "Ease accompanies and stays with hardship — part of the surah's great glad tidings."
                ),
                AcademyQuizQuestion(
                    questionAr = "بمَ خُتمت سورة الشرح؟",
                    questionEn = "How does Surah Ash-Sharh conclude?",
                    optionsAr = listOf("بالأمر بالاجتهاد في العبادة وتوجيه الرغبة إلى الله", "بذكر قصص الأمم السابقة", "بأحكام الصيام", "بوصف الجنة"),
                    optionsEn = listOf("With the command to strive in worship and direct longing to Allah", "With stories of past nations", "With rulings of fasting", "With a description of Paradise"),
                    correctIndex = 0,
                    explanationAr = "قال تعالى: ﴿فَإِذَا فَرَغْتَ فَانصَبْ * وَإِلَىٰ رَبِّكَ فَارْغَبْ﴾ [الشرح: 7-8].",
                    explanationEn = "\"So when you have finished, stand up for worship, and to your Lord direct your longing\" [94:7-8]."
                )
            )
        ),

        // ---------------------------------------------------------------
        // Advanced path
        // ---------------------------------------------------------------

        AcademyLesson(
            id = "sincerity-muraqabah",
            category = AcademyCategory.TAZKIYAH,
            level = AcademyLevel.ADVANCED,
            age = AcademyAge.ADULTS,
            unitAr = "إصلاح القلب", unitEn = "Reforming the Heart",
            order = 1,
            titleAr = "الإخلاص والمراقبة",
            titleEn = "Sincerity and Muraqabah (Awareness of Allah)",
            summaryAr = "أمر الله بعبادته مخلصين له الدين، والإحسان أن تعبد الله كأنك تراه.",
            summaryEn = "Allah commanded worship with sincere devotion, and ihsan is to worship Allah as though you see Him.",
            minutes = 8, points = 20,
            sections = listOf(
                AcademySection(
                    headingAr = "من القرآن الكريم", headingEn = "From the Qur'an",
                    textAr = "قال الله تعالى: ﴿وَمَا أُمِرُوا إِلَّا لِيَعْبُدُوا اللَّهَ مُخْلِصِينَ لَهُ الدِّينَ حُنَفَاءَ...﴾ [البينة: 5].",
                    textEn = "Allah says: \"And they were not commanded except to worship Allah, sincere to Him in religion, inclining to truth...\" [Al-Bayyinah 98:5].",
                    kind = AcademySectionKind.REVELATION
                ),
                AcademySection(
                    headingAr = "من السنة النبوية: مقام الإحسان", headingEn = "From the Sunnah: the station of ihsan",
                    textAr = "سأل جبريل عليه السلام النبيَّ صلى الله عليه وسلم عن الإحسان، فقال صلى الله عليه وسلم: «أَنْ تَعْبُدَ اللَّهَ كَأَنَّكَ تَرَاهُ، فَإِنْ لَمْ تَكُنْ تَرَاهُ فَإِنَّهُ يَرَاكَ». رواه مسلم في صحيحه، في كتاب الإيمان.",
                    textEn = "Jibril asked the Prophet ﷺ about ihsan (excellence), and he ﷺ said: \"It is to worship Allah as though you see Him, for though you do not see Him, He sees you.\" Narrated by Muslim in his Sahih, in the Book of Faith.",
                    kind = AcademySectionKind.REVELATION
                ),
                AcademySection(
                    headingAr = "شرح موجز", headingEn = "Brief explanation",
                    textAr = "الإخلاص أن يقصد العبد بعمله وجه الله وحده، لا رياء الناس ولا ثناءهم، وهو شرط قبول العمل مع متابعة النبي صلى الله عليه وسلم. والمراقبة دوام علم العبد وتيقنه باطلاع الله على ظاهره وباطنه، فيستحيي أن يراه ربه حيث نهاه، ويجتهد أن يراه حيث أمره. وهذان المقامان من أعظم أعمال القلوب، وبفسادهما تفسد الأعمال وإن كثرت صورتها. ومن وسائل تحصيلهما: تجديد النية قبل العمل، والإكثار من العمل الخفي، ومحاسبة النفس، وتذكر الوقوف بين يدي الله. هذا ملخص ما قرره ابن رجب في جامع العلوم والحكم عند شرح حديث جبريل وحديث النية.",
                    textEn = "Sincerity is intending Allah's Face alone by one's deed, not people's praise; together with following the Prophet ﷺ it is a condition for a deed's acceptance. Muraqabah is the servant's constant awareness that Allah sees his outward and inward states, so he is shy that his Lord should see him where He forbade him and strives to be seen where He commanded him. These two stations are among the greatest deeds of the heart; when they are corrupted, deeds are corrupted however many they appear. Means to attain them include renewing intention before acting, doing hidden deeds, self-accounting, and remembering standing before Allah. This summarises Ibn Rajab's Jami' al-'Ulum wa'l-Hikam on the Hadith of Jibril and the hadith of intention.",
                    kind = AcademySectionKind.EXPLANATION
                )
            ),
            sources = listOf(
                "القرآن الكريم، سورة البينة، الآية 5 (Qur'an, Surah Al-Bayyinah, verse 5)",
                "صحيح مسلم، كتاب الإيمان، حديث جبريل عليه السلام (Sahih Muslim, Book of Faith, the Hadith of Jibril)",
                "جامع العلوم والحكم لابن رجب الحنبلي (Jami' al-'Ulum wa'l-Hikam by Ibn Rajab)"
            ),
            ayahRefs = listOf(98 to 5),
            link = AcademyLink.NONE,
            quiz = listOf(
                AcademyQuizQuestion(
                    questionAr = "ما الإخلاص؟",
                    questionEn = "What is sincerity (ikhlas)?",
                    optionsAr = listOf("قصد وجه الله وحده بالعمل", "إظهار العمل للناس", "كثرة العمل بلا نية", "ترك العمل خوف الرياء مطلقًا"),
                    optionsEn = listOf("Intending Allah's Face alone by the deed", "Showing deeds to people", "Many deeds without intention", "Abandoning deeds entirely for fear of showing off"),
                    correctIndex = 0,
                    explanationAr = "الإخلاص إفراد الله بالقصد في العمل، كما في آية سورة البينة.",
                    explanationEn = "Sincerity is singling out Allah in the intention behind a deed, as in Al-Bayyinah."
                ),
                AcademyQuizQuestion(
                    questionAr = "ما تعريف الإحسان في حديث جبريل عليه السلام؟",
                    questionEn = "How is ihsan defined in the Hadith of Jibril?",
                    optionsAr = listOf("الإحسان إلى الجيران فقط", "أن تعبد الله كأنك تراه، فإن لم تكن تراه فإنه يراك", "كثرة الصدقة", "حسن الصوت بالقرآن"),
                    optionsEn = listOf("Kindness to neighbours only", "To worship Allah as though you see Him; though you do not see Him, He sees you", "Giving much charity", "A beautiful voice in recitation"),
                    correctIndex = 1,
                    explanationAr = "هذا نص تعريف الإحسان في حديث جبريل رواه مسلم.",
                    explanationEn = "This is the exact definition of ihsan in the Hadith of Jibril narrated by Muslim."
                ),
                AcademyQuizQuestion(
                    questionAr = "أيُّ مما يلي من وسائل تحصيل الإخلاص والمراقبة؟",
                    questionEn = "Which of these is a means to sincerity and muraqabah?",
                    optionsAr = listOf("نشر كل عمل صالح", "تجديد النية والإكثار من العمل الخفي ومحاسبة النفس", "انتظار ثناء الناس", "ترك محاسبة النفس"),
                    optionsEn = listOf("Publicising every good deed", "Renewing intention, hidden deeds, and self-accounting", "Waiting for people's praise", "Abandoning self-accounting"),
                    correctIndex = 1,
                    explanationAr = "من وسائل الإخلاص والمراقبة تجديد النية والعمل الخفي ومحاسبة النفس.",
                    explanationEn = "Means include renewing intention, hidden deeds, and holding oneself to account."
                )
            )
        )
    )

    /**
     * Six placement questions in difficulty order: the first two are
     * beginner level, the next two intermediate, the last two advanced.
     * The UI may use the number answered correctly to suggest a starting
     * [AcademyLevel]; the learner can always change level manually.
     */
    val placementQuestions: List<AcademyQuizQuestion> = listOf(
        // Beginner difficulty (1-2)
        AcademyQuizQuestion(
            questionAr = "كم عدد أركان الإسلام؟",
            questionEn = "How many pillars of Islam are there?",
            optionsAr = listOf("ثلاثة", "أربعة", "خمسة", "ستة"),
            optionsEn = listOf("Three", "Four", "Five", "Six"),
            correctIndex = 2,
            explanationAr = "أركان الإسلام خمسة: الشهادتان، والصلاة، والزكاة، والصوم، والحج، كما في حديث جبريل رواه مسلم.",
            explanationEn = "Islam has five pillars: the two testimonies, prayer, zakah, fasting and Hajj, as in the Hadith of Jibril (Muslim)."
        ),
        AcademyQuizQuestion(
            questionAr = "ما أول سورة في المصحف؟",
            questionEn = "What is the first surah in the Mushaf?",
            optionsAr = listOf("سورة البقرة", "سورة الفاتحة", "سورة الإخلاص", "سورة العلق"),
            optionsEn = listOf("Surah Al-Baqarah", "Surah Al-Fatihah", "Surah Al-Ikhlas", "Surah Al-'Alaq"),
            correctIndex = 1,
            explanationAr = "أول سور المصحف سورة الفاتحة، وتسمى أم الكتاب والسبع المثاني.",
            explanationEn = "The first surah in the Mushaf is Al-Fatihah, called Umm al-Kitab and the Seven Oft-Repeated Verses."
        ),
        // Intermediate difficulty (3-4)
        AcademyQuizQuestion(
            questionAr = "ما حكم النون الساكنة إذا جاء بعدها حرف الباء؟",
            questionEn = "What is the rule for noon sakinah when followed by the letter ba?",
            optionsAr = listOf("الإظهار", "الإدغام", "الإقلاب", "الإخفاء"),
            optionsEn = listOf("Izhar (clear pronunciation)", "Idgham (merging)", "Iqlab (conversion to a hidden mim)", "Ikhfa (concealment)"),
            correctIndex = 2,
            explanationAr = "تُقلب النون الساكنة أو التنوين ميمًا مخفاة بغنة عند الباء، وهو الإقلاب.",
            explanationEn = "Noon sakinah or tanween converts into a concealed mim with ghunnah before ba; this is iqlab."
        ),
        AcademyQuizQuestion(
            questionAr = "من راوي حديث «إنما الأعمال بالنيات»؟",
            questionEn = "Who narrated the hadith \"Actions are but by intentions\"?",
            optionsAr = listOf("عمر بن الخطاب رضي الله عنه", "أبو هريرة رضي الله عنه", "أنس بن مالك رضي الله عنه", "عائشة رضي الله عنها"),
            optionsEn = listOf("'Umar ibn al-Khattab", "Abu Hurayrah", "Anas ibn Malik", "'A'ishah"),
            correctIndex = 0,
            explanationAr = "روى الحديث عمر بن الخطاب رضي الله عنه، وهو متفق عليه وأول حديث في صحيح البخاري.",
            explanationEn = "'Umar ibn al-Khattab narrated it; it is agreed upon and is the first hadith in Sahih al-Bukhari."
        ),
        // Advanced difficulty (5-6)
        AcademyQuizQuestion(
            questionAr = "أيُّ عبارة تصف اختلاف المذاهب في مسح الرأس في الوضوء وصفًا صحيحًا؟",
            questionEn = "Which statement correctly describes the schools' difference over wiping the head in wudu?",
            optionsAr = listOf(
                "اتفقوا على مسح شعرة واحدة فقط",
                "اختلفوا في مقدار ما يُمسح من الرأس، ولكل مذهب أدلته",
                "اتفقوا على غسل الرأس بدل مسحه",
                "لا ذكر لمسح الرأس في القرآن"
            ),
            optionsEn = listOf(
                "They agreed only one hair must be wiped",
                "They differ on how much of the head must be wiped, each school with its evidence",
                "They agreed the head is washed instead of wiped",
                "Wiping the head is not mentioned in the Qur'an"
            ),
            correctIndex = 1,
            explanationAr = "ذكرت آية المائدة مسح الرأس، واختلف الفقهاء في مقدار المسح الواجب، ولكل مذهب أدلته المعتبرة.",
            explanationEn = "Al-Ma'idah mentions wiping the head; jurists differ on the obligatory amount, each school with recognised evidence."
        ),
        AcademyQuizQuestion(
            questionAr = "ما الفرق بين أركان الإيمان وأركان الإسلام في حديث جبريل عليه السلام؟",
            questionEn = "In the Hadith of Jibril, what distinguishes the pillars of iman from the pillars of Islam?",
            optionsAr = listOf(
                "لا فرق بينهما",
                "الإسلام أعمال ظاهرة خمسة، والإيمان اعتقادات قلبية ستة",
                "الإيمان خمسة والإسلام ستة",
                "كلاهما أعمال ظاهرة فقط"
            ),
            optionsEn = listOf(
                "There is no difference",
                "Islam is five outward acts; iman is six beliefs of the heart",
                "Iman is five and Islam is six",
                "Both are outward acts only"
            ),
            correctIndex = 1,
            explanationAr = "فرَّق حديث جبريل بين الإسلام بأركانه الخمسة الظاهرة والإيمان بأركانه الستة القلبية، رواه مسلم.",
            explanationEn = "The Hadith of Jibril distinguishes Islam's five outward pillars from iman's six pillars of belief (Muslim)."
        )
    )

    fun lesson(id: String): AcademyLesson? = lessons.firstOrNull { it.id == id }

    fun byCategory(c: AcademyCategory): List<AcademyLesson> =
        lessons.filter { it.category == c }
            .sortedWith(compareBy({ it.level.ordinal }, { it.order }))

    fun byLevel(l: AcademyLevel): List<AcademyLesson> =
        lessons.filter { it.level == l }.sortedBy { it.order }

    // Pre-normalised search text per lesson, built once (see SearchNormalize).
    private val searchIndex: List<Pair<AcademyLesson, String>> = lessons.map { lesson ->
        lesson to SearchNormalize.indexText(
            lesson.titleAr, lesson.titleEn,
            lesson.summaryAr, lesson.summaryEn,
            lesson.unitAr, lesson.unitEn,
            lesson.category.titleAr, lesson.category.titleEn,
            lesson.level.titleAr, lesson.level.titleEn
        )
    }

    /** Arabic-aware search over titles, summaries, units and categories.
     *  A blank query returns every lesson. */
    fun search(query: String): List<AcademyLesson> =
        searchIndex.filter { (_, indexText) ->
            SearchNormalize.matchesNormalized(query, indexText)
        }.map { it.first }
}
