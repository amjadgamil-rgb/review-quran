package com.example.data.repository

import com.example.data.model.QuranQuestion

/**
 * يمثل النطاق القرآني الدقيق لمقطع سؤال واحد (قد يكون ضمن سورة واحدة أو ممتداً عبر عدة سور قصيرة).
 */
data class QuranPassageRange(
    val startSurahNumber: Int,
    val startSurahName: String,
    val startAyah: Int,
    val endSurahNumber: Int,
    val endSurahName: String,
    val endAyah: Int
) {
    val isMultiSurah: Boolean
        get() = startSurahNumber != endSurahNumber
}

/**
 * محلّل نطاقات السور والآيات من بيانات الأسئلة المعتمدة بدقة كاملة (يشمل جميع السور الـ 114).
 */
object QuranRangeParser {

    /** أسماء جميع سور القرآن الكريم الـ 114 مرتبةً من الفاتحة (1) إلى الناس (114). */
    val surahDisplayNames: Map<Int, String> = mapOf(
        1 to "سورة الفاتحة",
        2 to "سورة البقرة",
        3 to "سورة آل عمران",
        4 to "سورة النساء",
        5 to "سورة المائدة",
        6 to "سورة الأنعام",
        7 to "سورة الأعراف",
        8 to "سورة الأنفال",
        9 to "سورة التوبة",
        10 to "سورة يونس",
        11 to "سورة هود",
        12 to "سورة يوسف",
        13 to "سورة الرعد",
        14 to "سورة إبراهيم",
        15 to "سورة الحجر",
        16 to "سورة النحل",
        17 to "سورة الإسراء",
        18 to "سورة الكهف",
        19 to "سورة مريم",
        20 to "سورة طه",
        21 to "سورة الأنبياء",
        22 to "سورة الحج",
        23 to "سورة المؤمنون",
        24 to "سورة النور",
        25 to "سورة الفرقان",
        26 to "سورة الشعراء",
        27 to "سورة النمل",
        28 to "سورة القصص",
        29 to "سورة العنكبوت",
        30 to "سورة الروم",
        31 to "سورة لقمان",
        32 to "سورة السجدة",
        33 to "سورة الأحزاب",
        34 to "سورة سبأ",
        35 to "سورة فاطر",
        36 to "سورة يس",
        37 to "سورة الصافات",
        38 to "سورة ص",
        39 to "سورة الزمر",
        40 to "سورة غافر",
        41 to "سورة فصلت",
        42 to "سورة الشورى",
        43 to "سورة الزخرف",
        44 to "سورة الدخان",
        45 to "سورة الجاثية",
        46 to "سورة الأحقاف",
        47 to "سورة محمد",
        48 to "سورة الفتح",
        49 to "سورة الحجرات",
        50 to "سورة ق",
        51 to "سورة الذاريات",
        52 to "سورة الطور",
        53 to "سورة النجم",
        54 to "سورة القمر",
        55 to "سورة الرحمن",
        56 to "سورة الواقعة",
        57 to "سورة الحديد",
        58 to "سورة المجادلة",
        59 to "سورة الحشر",
        60 to "سورة الممتحنة",
        61 to "سورة الصف",
        62 to "سورة الجمعة",
        63 to "سورة المنافقون",
        64 to "سورة التغابن",
        65 to "سورة الطلاق",
        66 to "سورة التحريم",
        67 to "سورة الملك",
        68 to "سورة القلم",
        69 to "سورة الحاقة",
        70 to "سورة المعارج",
        71 to "سورة نوح",
        72 to "سورة الجن",
        73 to "سورة المزمل",
        74 to "سورة المدثر",
        75 to "سورة القيامة",
        76 to "سورة الإنسان",
        77 to "سورة المرسلات",
        78 to "سورة النبأ",
        79 to "سورة النازعات",
        80 to "سورة عبس",
        81 to "سورة التكوير",
        82 to "سورة الانفطار",
        83 to "سورة المطففين",
        84 to "سورة الانشقاق",
        85 to "سورة البروج",
        86 to "سورة الطارق",
        87 to "سورة الأعلى",
        88 to "سورة الغاشية",
        89 to "سورة الفجر",
        90 to "سورة البلد",
        91 to "سورة الشمس",
        92 to "سورة الليل",
        93 to "سورة الضحى",
        94 to "سورة الشرح",
        95 to "سورة التين",
        96 to "سورة العلق",
        97 to "سورة القدر",
        98 to "سورة البينة",
        99 to "سورة الزلزلة",
        100 to "سورة العاديات",
        101 to "سورة القارعة",
        102 to "سورة التكاثر",
        103 to "سورة العصر",
        104 to "سورة الهمزة",
        105 to "سورة الفيل",
        106 to "سورة قريش",
        107 to "سورة الماعون",
        108 to "سورة الكوثر",
        109 to "سورة الكافرون",
        110 to "سورة النصر",
        111 to "سورة المسد",
        112 to "سورة الإخلاص",
        113 to "سورة الفلق",
        114 to "سورة الناس"
    )

    private val normalizedNameToNumber: Map<String, Int> by lazy {
        buildMap {
            surahDisplayNames.forEach { (number, fullName) ->
                val bare = fullName.removePrefix("سورة ").trim()
                put(normalizeArabicName(bare), number)
                put(normalizeArabicName(fullName), number)
            }
            // أسماء بديلة شائعة لبعض السور
            put(normalizeArabicName("الانشراح"), 94)
            put(normalizeArabicName("الإنسان"), 76)
            put(normalizeArabicName("الدهر"), 76)
            put(normalizeArabicName("اللهب"), 111)
            put(normalizeArabicName("تبت"), 111)
            put(normalizeArabicName("المجادله"), 58)
            put(normalizeArabicName("الممتحنه"), 60)
            put(normalizeArabicName("الزلزله"), 99)
            put(normalizeArabicName("القارعه"), 101)
            put(normalizeArabicName("الهمزه"), 104)
            put(normalizeArabicName("البينه"), 98)
            put(normalizeArabicName("الحاقه"), 69)
            put(normalizeArabicName("القيامه"), 75)
            put(normalizeArabicName("الغاشيه"), 88)
            put(normalizeArabicName("الواقعه"), 56)
            put(normalizeArabicName("الجاثيه"), 45)
            put(normalizeArabicName("الجمعه"), 62)
        }
    }

    private val multiSurahTitleRegex = Regex("""من\s+سورة\s+(.+?)\s+إلى\s+سورة\s+(.+)""")
    private val labelSurahRegex = Regex("""سورة\s+([^\s(]+)""")
    private val numberRegex = Regex("""[0-9٠-٩۰-۹]+""")
    private val diacriticsRegex = Regex("""[\u064B-\u065F\u0670\u0640]""")

    /**
     * يحلل سؤالاً قرآنياً إلى نطاق دقيق يشمل رقم سورة البداية وآيتها ورقم سورة النهاية وآيتها.
     */
    fun parse(question: QuranQuestion): QuranPassageRange? {
        val startAyah = extractFirstNumber(question.fromLabel) ?: return null
        val endAyah = extractFirstNumber(question.toLabel) ?: return null

        val multiMatch = multiSurahTitleRegex.find(question.surahTitle.trim())
        if (multiMatch != null) {
            val startRaw = multiMatch.groupValues[1].trim()
            val endRaw = multiMatch.groupValues[2].trim()
            val startNum = resolveSurahNumber(startRaw) ?: return null
            val endNum = resolveSurahNumber(endRaw) ?: return null
            return QuranPassageRange(
                startSurahNumber = startNum,
                startSurahName = surahDisplayNames[startNum] ?: "سورة $startRaw",
                startAyah = startAyah,
                endSurahNumber = endNum,
                endSurahName = surahDisplayNames[endNum] ?: "سورة $endRaw",
                endAyah = endAyah
            )
        }

        // محاولة استخراج أسماء السور من الملصقات إن وُجدت، وإلا من عنوان السورة
        val fromLabelSurah = labelSurahRegex.find(question.fromLabel)?.groupValues?.get(1)
        val toLabelSurah = labelSurahRegex.find(question.toLabel)?.groupValues?.get(1)
        if (fromLabelSurah != null && toLabelSurah != null) {
            val startNum = resolveSurahNumber(fromLabelSurah)
            val endNum = resolveSurahNumber(toLabelSurah)
            if (startNum != null && endNum != null) {
                return QuranPassageRange(
                    startSurahNumber = startNum,
                    startSurahName = surahDisplayNames[startNum] ?: "سورة $fromLabelSurah",
                    startAyah = startAyah,
                    endSurahNumber = endNum,
                    endSurahName = surahDisplayNames[endNum] ?: "سورة $toLabelSurah",
                    endAyah = endAyah
                )
            }
        }

        val singleSurahNum = resolveSurahNumber(question.surahTitle) ?: return null
        val displayName = surahDisplayNames[singleSurahNum] ?: question.surahTitle.trim()
        return QuranPassageRange(
            startSurahNumber = singleSurahNum,
            startSurahName = displayName,
            startAyah = startAyah,
            endSurahNumber = singleSurahNum,
            endSurahName = displayName,
            endAyah = endAyah
        )
    }

    fun resolveSurahNumber(rawSurahName: String): Int? {
        val cleaned = rawSurahName
            .replace("ســورة", "")
            .replace("سورة", "")
            .trim()
        val key = normalizeArabicName(cleaned)
        return normalizedNameToNumber[key]
    }

    fun extractFirstNumber(text: String): Int? {
        val match = numberRegex.find(text) ?: return null
        val ascii = match.value.map { ch ->
            when (ch) {
                in '٠'..'٩' -> ('0'.code + (ch.code - '٠'.code)).toChar()
                in '۰'..'۹' -> ('0'.code + (ch.code - '۰'.code)).toChar()
                else -> ch
            }
        }.joinToString("")
        return ascii.toIntOrNull()
    }

    fun toArabicIndicDigits(number: Int): String {
        return number.toString().map { ch ->
            if (ch in '0'..'9') ('٠'.code + (ch.code - '0'.code)).toChar() else ch
        }.joinToString("")
    }

    private fun normalizeArabicName(input: String): String {
        return input
            .replace(diacriticsRegex, "")
            .replace("أ", "ا")
            .replace("إ", "ا")
            .replace("آ", "ا")
            .replace("ٱ", "ا")
            .replace("ى", "ي")
            .replace("ة", "ه")
            .replace("ؤ", "و")
            .replace("ئ", "ي")
            .replace(Regex("""\s+"""), " ")
            .trim()
    }
}
