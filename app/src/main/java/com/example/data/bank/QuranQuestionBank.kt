package com.example.data.bank

import com.example.data.model.GeneratedExamModel
import com.example.data.model.JuzInfo
import com.example.data.model.QuranQuestion
import kotlin.random.Random

object QuranQuestionBank {

    const val TRACK_JUZ_29_AND_30 = 2930
    const val TRACK_JUZ_27_AND_28 = 2728
    const val TRACK_JUZ_25_AND_26 = 2526
    const val TRACK_JUZ_30_ONLY = 30
    const val TRACK_JUZ_29_ONLY = 29
    const val TRACK_JUZ_28_ONLY = 28
    const val TOTAL_MODELS_PER_TRACK = 13

    val allJuzInfo: List<JuzInfo> = listOf(
        JuzInfo(
            juzNumber = TRACK_JUZ_29_AND_30,
            badgeLabel = "٢٩-٣٠",
            arabicOrdinal = "الجزئان التاسع والعشرون والثلاثون",
            famousName = "جزء تبارك وجزء عمّ",
            surahRange = "من سورة الملك إلى سورة الناس",
            totalModelsCount = 13,
            categoryId = JuzInfo.CATEGORY_TWO_JUZ,
            categoryTitle = "فئة الجزئين"
        ),
        JuzInfo(
            juzNumber = TRACK_JUZ_27_AND_28,
            badgeLabel = "٢٧-٢٨",
            arabicOrdinal = "الجزئان السابع والعشرون والثامن والعشرون",
            famousName = "جزء الذاريات وقد سمع",
            surahRange = "من سورة الذاريات إلى سورة التحريم",
            totalModelsCount = 15,
            categoryId = JuzInfo.CATEGORY_TWO_JUZ,
            categoryTitle = "فئة الجزئين"
        ),
        JuzInfo(
            juzNumber = TRACK_JUZ_25_AND_26,
            badgeLabel = "٢٥-٢٦",
            arabicOrdinal = "الجزئان الخامس والعشرون والسادس والعشرون",
            famousName = "جزء إليه يُردّ وجزء حم",
            surahRange = "من سورة فصلت إلى سورة الذاريات",
            totalModelsCount = 29,
            categoryId = JuzInfo.CATEGORY_TWO_JUZ,
            categoryTitle = "فئة الجزئين"
        ),
        JuzInfo(
            juzNumber = TRACK_JUZ_30_ONLY,
            badgeLabel = "٣٠",
            arabicOrdinal = "الجزء الثلاثون",
            famousName = "جزء عمّ",
            surahRange = "من سورة النبأ إلى سورة الناس",
            totalModelsCount = 13,
            categoryId = JuzInfo.CATEGORY_SINGLE_JUZ,
            categoryTitle = "فئة الجزء"
        ),
        JuzInfo(
            juzNumber = TRACK_JUZ_29_ONLY,
            badgeLabel = "٢٩",
            arabicOrdinal = "الجزء التاسع والعشرون",
            famousName = "جزء تبارك",
            surahRange = "من سورة الملك إلى سورة المرسلات",
            totalModelsCount = 15,
            categoryId = JuzInfo.CATEGORY_SINGLE_JUZ,
            categoryTitle = "فئة الجزء"
        ),
        JuzInfo(
            juzNumber = TRACK_JUZ_28_ONLY,
            badgeLabel = "٢٨",
            arabicOrdinal = "الجزء الثامن والعشرون",
            famousName = "جزء قد سمع",
            surahRange = "من سورة المجادلة إلى سورة التحريم",
            totalModelsCount = 32,
            categoryId = JuzInfo.CATEGORY_SINGLE_JUZ,
            categoryTitle = "فئة الجزء"
        )
    )

    val totalApprovedModelsCount: Int
        get() = allJuzInfo.sumOf { it.totalModelsCount }

    private val modelOrdinalNames = mapOf(
        1 to "النموذج الأول",
        2 to "النموذج الثاني",
        3 to "النموذج الثالث",
        4 to "النموذج الرابع",
        5 to "النموذج الخامس",
        6 to "النموذج السادس",
        7 to "النموذج السابع",
        8 to "النموذج الثامن",
        9 to "النموذج التاسع",
        10 to "النموذج العاشر",
        11 to "النموذج الحادي عشر",
        12 to "النموذج الثاني عشر",
        13 to "النموذج الثالث عشر",
        14 to "النموذج الرابع عشر",
        15 to "النموذج الخامس عشر",
        16 to "النموذج السادس عشر",
        17 to "النموذج السابع عشر",
        18 to "النموذج الثامن عشر",
        19 to "النموذج التاسع عشر",
        20 to "النموذج العشرون",
        21 to "النموذج الحادي والعشرون",
        22 to "النموذج الثاني والعشرون",
        23 to "النموذج الثالث والعشرون",
        24 to "النموذج الرابع والعشرون",
        25 to "النموذج الخامس والعشرون",
        26 to "النموذج السادس والعشرون",
        27 to "النموذج السابع والعشرون",
        28 to "النموذج الثامن والعشرون",
        29 to "النموذج التاسع والعشرون",
        30 to "النموذج الثلاثون",
        31 to "النموذج الحادي والثلاثون",
        32 to "النموذج الثاني والثلاثون"
    )

    fun getModelArabicTitle(buttonModelNumber: Int): String {
        return modelOrdinalNames[buttonModelNumber] ?: "النموذج $buttonModelNumber"
    }

    fun getTotalModelsForTrack(juzNumber: Int): Int {
        return getJuzInfo(juzNumber).totalModelsCount
    }

    private fun q(
        id: String,
        order: Int,
        surahTitle: String,
        fromLabel: String,
        fromText: String,
        toLabel: String,
        toText: String
    ): QuranQuestion {
        val orderTitle = when (order) {
            1 -> "السؤال الأول"
            2 -> "السؤال الثاني"
            else -> "السؤال الثالث"
        }
        return QuranQuestion(
            id = id,
            questionOrder = order,
            questionTitle = orderTitle,
            surahTitle = surahTitle,
            fromLabel = fromLabel,
            fromText = fromText,
            toLabel = toLabel,
            toText = toText
        )
    }

    // ==================== مجموعات الأسئلة الفعلية للجزئين ٢٩ و ٣٠ (13 مجموعة أسئلة - ٦ أسطر لكل سؤال) ====================
    private val questionSetsJuz29And30: Map<Int, List<QuranQuestion>> = mapOf(
        1 to listOf(
            q(
                id = "t2930_s1_q1",
                order = 1,
                surahTitle = "سورة الملك",
                fromLabel = "من الآية (٢٤)",
                fromText = "قُلْ هُوَ الَّذِي ذَرَأَكُمْ فِي الْأَرْضِ وَإِلَيْهِ تُحْشَرُونَ",
                toLabel = "إلى الآية (٣٠)",
                toText = "قُلْ أَرَأَيْتُمْ إِنْ أَصْبَحَ مَاؤُكُمْ غَوْرًا فَمَنْ يَأْتِيكُمْ بِمَاءٍ مَعِينٍ"
            ),
            q(
                id = "t2930_s1_q2",
                order = 2,
                surahTitle = "سورة نوح",
                fromLabel = "من الآية (٦)",
                fromText = "فَلَمْ يَزِدْهُمْ دُعَائِي إِلَّا فِرَارًا",
                toLabel = "إلى الآية (١٤)",
                toText = "وَقَدْ خَلَقَكُمْ أَطْوَارًا"
            ),
            q(
                id = "t2930_s1_q3",
                order = 3,
                surahTitle = "سورة البلد",
                fromLabel = "من الآية (١)",
                fromText = "لَا أُقْسِمُ بِهَذَا الْبَلَدِ",
                toLabel = "إلى الآية (٢٠)",
                toText = "عَلَيْهِمْ نَارٌ مُؤْصَدَةٌ"
            )
        ),
        2 to listOf(
            q(
                id = "t2930_s2_q1",
                order = 1,
                surahTitle = "سورة المعارج",
                fromLabel = "من الآية (١٤)",
                fromText = "وَمَنْ فِي الْأَرْضِ جَمِيعًا ثُمَّ يُنْجِيهِ",
                toLabel = "إلى الآية (٢٨)",
                toText = "إِنَّ عَذَابَ رَبِّهِمْ غَيْرُ مَأْمُونٍ"
            ),
            q(
                id = "t2930_s2_q2",
                order = 2,
                surahTitle = "سورة القيامة",
                fromLabel = "من الآية (٢٦)",
                fromText = "كَلَّا إِذَا بَلَغَتِ التَّرَاقِيَ",
                toLabel = "إلى الآية (٤٠)",
                toText = "أَلَيْسَ ذَلِكَ بِقَادِرٍ عَلَى أَنْ يُحْيِيَ الْمَوْتَى"
            ),
            q(
                id = "t2930_s2_q3",
                order = 3,
                surahTitle = "سورة الطارق",
                fromLabel = "من الآية (١)",
                fromText = "وَالسَّمَاءِ وَالطَّارِقِ",
                toLabel = "إلى الآية (١٧)",
                toText = "فَمَهِّلِ الْكَافِرِينَ أَمْهِلْهُمْ رُوَيْدًا"
            )
        ),
        3 to listOf(
            q(
                id = "t2930_s3_q1",
                order = 1,
                surahTitle = "سورة الملك",
                fromLabel = "من الآية (٢)",
                fromText = "الَّذِي خَلَقَ الْمَوْتَ وَالْحَيَاةَ لِيَبْلُوَكُمْ أَيُّكُمْ أَحْسَنُ عَمَلًا وَهُوَ الْعَزِيزُ الْغَفُورُ",
                toLabel = "إلى الآية (٦)",
                toText = "وَلِلَّذِينَ كَفَرُوا بِرَبِّهِمْ عَذَابُ جَهَنَّمَ وَبِئْسَ الْمَصِيرُ"
            ),
            q(
                id = "t2930_s3_q2",
                order = 2,
                surahTitle = "سورة المدثر",
                fromLabel = "من الآية (٣٦)",
                fromText = "نَذِيرًا لِلْبَشَرِ",
                toLabel = "إلى الآية (٥١)",
                toText = "فَرَّتْ مِنْ قَسْوَرَةٍ"
            ),
            q(
                id = "t2930_s3_q3",
                order = 3,
                surahTitle = "سورة البلد",
                fromLabel = "من الآية (٥)",
                fromText = "أَيَحْسَبُ أَنْ لَنْ يَقْدِرَ عَلَيْهِ أَحَدٌ",
                toLabel = "إلى الآية (٢٠)",
                toText = "عَلَيْهِمْ نَارٌ مُؤْصَدَةٌ"
            )
        ),
        4 to listOf(
            q(
                id = "t2930_s4_q1",
                order = 1,
                surahTitle = "سورة الملك",
                fromLabel = "من الآية (٦)",
                fromText = "وَلِلَّذِينَ كَفَرُوا بِرَبِّهِمْ عَذَابُ جَهَنَّمَ وَبِئْسَ الْمَصِيرُ",
                toLabel = "إلى الآية (١٤)",
                toText = "أَلَا يَعْلَمُ مَنْ خَلَقَ وَهُوَ اللَّطِيفُ الْخَبِيرُ"
            ),
            q(
                id = "t2930_s4_q2",
                order = 2,
                surahTitle = "سورة نوح",
                fromLabel = "من الآية (١٣)",
                fromText = "مَا لَكُمْ لَا تَرْجُونَ لِلَّهِ وَقَارًا",
                toLabel = "إلى الآية (٢٣)",
                toText = "وَقَالُوا لَا تَذَرُنَّ آلِهَتَكُمْ وَلَا تَذَرُنَّ وَدًّا وَلَا سُوَاعًا وَلَا يَغُوثَ وَيَعُوقَ وَنَسْرًا"
            ),
            q(
                id = "t2930_s4_q3",
                order = 3,
                surahTitle = "سورة النبأ",
                fromLabel = "من الآية (٦)",
                fromText = "أَلَمْ نَجْعَلِ الْأَرْضَ مِهَادًا",
                toLabel = "إلى الآية (٢٠)",
                toText = "وَسُيِّرَتِ الْجِبَالُ فَكَانَتْ سَرَابًا"
            )
        ),
        5 to listOf(
            q(
                id = "t2930_s5_q1",
                order = 1,
                surahTitle = "سورة القلم",
                fromLabel = "من الآية (١٧)",
                fromText = "إِنَّا بَلَوْنَاهُمْ كَمَا بَلَوْنَا أَصْحَابَ الْجَنَّةِ إِذْ أَقْسَمُوا لَيَصْرِمُنَّهَا مُصْبِحِينَ",
                toLabel = "إلى الآية (٣٠)",
                toText = "فَأَقْبَلَ بَعْضُهُمْ عَلَى بَعْضٍ يَتَلَاوَمُونَ"
            ),
            q(
                id = "t2930_s5_q2",
                order = 2,
                surahTitle = "سورة الإنسان",
                fromLabel = "من الآية (٢٣)",
                fromText = "إِنَّا نَحْنُ نَزَّلْنَا عَلَيْكَ الْقُرْآنَ تَنْزِيلًا",
                toLabel = "إلى الآية (٣١)",
                toText = "يُدْخِلُ مَنْ يَشَاءُ فِي رَحْمَتِهِ وَالظَّالِمِينَ أَعَدَّ لَهُمْ عَذَابًا أَلِيمًا"
            ),
            q(
                id = "t2930_s5_q3",
                order = 3,
                surahTitle = "سورة النازعات",
                fromLabel = "من الآية (١٥)",
                fromText = "هَلْ أَتَاكَ حَدِيثُ مُوسَى",
                toLabel = "إلى الآية (٣٠)",
                toText = "وَالْأَرْضَ بَعْدَ ذَلِكَ دَحَاهَا"
            )
        ),
        6 to listOf(
            q(
                id = "t2930_s6_q1",
                order = 1,
                surahTitle = "سورة الحاقة",
                fromLabel = "من الآية (١٩)",
                fromText = "فَأَمَّا مَنْ أُوتِيَ كِتَابَهُ بِيَمِينِهِ فَيَقُولُ هَاؤُمُ اقْرَءُوا كِتَابِيَهْ",
                toLabel = "إلى الآية (٣٣)",
                toText = "إِنَّهُ كَانَ لَا يُؤْمِنُ بِاللَّهِ الْعَظِيمِ"
            ),
            q(
                id = "t2930_s6_q2",
                order = 2,
                surahTitle = "سورة الجن",
                fromLabel = "من الآية (٢٠)",
                fromText = "قُلْ إِنَّمَا أَدْعُو رَبِّي وَلَا أُشْرِكُ بِهِ أَحَدًا",
                toLabel = "إلى الآية (٢٧)",
                toText = "إِلَّا مَنِ ارْتَضَى مِنْ رَسُولٍ فَإِنَّهُ يَسْلُكُ مِنْ بَيْنِ يَدَيْهِ وَمِنْ خَلْفِهِ رَصَدًا"
            ),
            q(
                id = "t2930_s6_q3",
                order = 3,
                surahTitle = "سورة عبس",
                fromLabel = "من الآية (٢٤)",
                fromText = "فَلْيَنْظُرِ الْإِنْسَانُ إِلَى طَعَامِهِ",
                toLabel = "إلى الآية (٤٢)",
                toText = "أُولَئِكَ هُمُ الْكَفَرَةُ الْفَجَرَةُ"
            )
        ),
        7 to listOf(
            q(
                id = "t2930_s7_q1",
                order = 1,
                surahTitle = "سورة المعارج",
                fromLabel = "من الآية (٢٧)",
                fromText = "وَالَّذِينَ هُمْ مِنْ عَذَابِ رَبِّهِمْ مُشْفِقُونَ",
                toLabel = "إلى الآية (٣٩)",
                toText = "كَلَّا إِنَّا خَلَقْنَاهُمْ مِمَّا يَعْلَمُونَ"
            ),
            q(
                id = "t2930_s7_q2",
                order = 2,
                surahTitle = "سورة المدثر",
                fromLabel = "من الآية (٤٣)",
                fromText = "قَالُوا لَمْ نَكُ مِنَ الْمُصَلِّينَ",
                toLabel = "إلى الآية (٥٦)",
                toText = "وَمَا يَذْكُرُونَ إِلَّا أَنْ يَشَاءَ اللَّهُ هُوَ أَهْلُ التَّقْوَى وَأَهْلُ الْمَغْفِرَةِ"
            ),
            q(
                id = "t2930_s7_q3",
                order = 3,
                surahTitle = "سورة التكوير",
                fromLabel = "من الآية (١٥)",
                fromText = "فَلَا أُقْسِمُ بِالْخُنَّسِ",
                toLabel = "إلى الآية (٢٩)",
                toText = "وَمَا تَشَاءُونَ إِلَّا أَنْ يَشَاءَ اللَّهُ رَبُّ الْعَالَمِينَ"
            )
        ),
        8 to listOf(
            q(
                id = "t2930_s8_q1",
                order = 1,
                surahTitle = "سورة الجن",
                fromLabel = "من الآية (٨)",
                fromText = "وَأَنَّا لَمَسْنَا السَّمَاءَ فَوَجَدْنَاهَا مُلِئَتْ حَرَسًا شَدِيدًا وَشُهُبًا",
                toLabel = "إلى الآية (١٧)",
                toText = "لِنَفْتِنَهُمْ فِيهِ وَمَنْ يُعْرِضْ عَنْ ذِكْرِ رَبِّهِ يَسْلُكْهُ عَذَابًا صَعَدًا"
            ),
            q(
                id = "t2930_s8_q2",
                order = 2,
                surahTitle = "سورة القلم",
                fromLabel = "من الآية (٤٣)",
                fromText = "خَاشِعَةً أَبْصَارُهُمْ تَرْهَقُهُمْ ذِلَّةٌ وَقَدْ كَانُوا يُدْعَوْنَ إِلَى السُّجُودِ وَهُمْ سَالِمُونَ",
                toLabel = "إلى الآية (٥٢)",
                toText = "وَمَا هُوَ إِلَّا ذِكْرٌ لِلْعَالَمِينَ"
            ),
            q(
                id = "t2930_s8_q3",
                order = 3,
                surahTitle = "سورة المطففين",
                fromLabel = "من الآية (١٨)",
                fromText = "كَلَّا إِنَّ كِتَابَ الْأَبْرَارِ لَفِي عِلِّيِّينَ",
                toLabel = "إلى الآية (٣٢)",
                toText = "وَإِذَا رَأَوْهُمْ قَالُوا إِنَّ هَؤُلَاءِ لَضَالُّونَ"
            )
        ),
        9 to listOf(
            q(
                id = "t2930_s9_q1",
                order = 1,
                surahTitle = "سورة المزمل",
                fromLabel = "من الآية (٨)",
                fromText = "وَاذْكُرِ اسْمَ رَبِّكَ وَتَبَتَّلْ إِلَيْهِ تَبْتِيلًا",
                toLabel = "إلى الآية (١٩)",
                toText = "إِنَّ هَذِهِ تَذْكِرَةٌ فَمَنْ شَاءَ اتَّخَذَ إِلَى رَبِّهِ سَبِيلًا"
            ),
            q(
                id = "t2930_s9_q2",
                order = 2,
                surahTitle = "سورة الحاقة",
                fromLabel = "من الآية (٤)",
                fromText = "كَذَّبَتْ ثَمُودُ وَعَادٌ بِالْقَارِعَةِ",
                toLabel = "إلى الآية (١٥)",
                toText = "فَيَوْمَئِذٍ وَقَعَتِ الْوَاقِعَةُ"
            ),
            q(
                id = "t2930_s9_q3",
                order = 3,
                surahTitle = "سورة الانشقاق",
                fromLabel = "من الآية (٦)",
                fromText = "يَا أَيُّهَا الْإِنْسَانُ إِنَّكَ كَادِحٌ إِلَى رَبِّكَ كَدْحًا فَمُلَاقِيهِ",
                toLabel = "إلى الآية (١٩)",
                toText = "لَتَرْكَبُنَّ طَبَقًا عَنْ طَبَقٍ"
            )
        ),
        10 to listOf(
            q(
                id = "t2930_s10_q1",
                order = 1,
                surahTitle = "سورة المدثر",
                fromLabel = "من الآية (١١)",
                fromText = "ذَرْنِي وَمَنْ خَلَقْتُ وَحِيدًا",
                toLabel = "إلى الآية (٢٨)",
                toText = "لَا تُبْقِي وَلَا تَذَرُ"
            ),
            q(
                id = "t2930_s10_q2",
                order = 2,
                surahTitle = "سورة الملك",
                fromLabel = "من الآية (١٥)",
                fromText = "هُوَ الَّذِي جَعَلَ لَكُمُ الْأَرْضَ ذَلُولًا فَامْشُوا فِي مَنَاكِبِهَا وَكُلُوا مِنْ رِزْقِهِ وَإِلَيْهِ النُّشُورُ",
                toLabel = "إلى الآية (٢١)",
                toText = "أَمَّنْ هَذَا الَّذِي يَرْزُقُكُمْ إِنْ أَمْسَكَ رِزْقَهُ بَلْ لَجُّوا فِي عُتُوٍّ وَنُفُورٍ"
            ),
            q(
                id = "t2930_s10_q3",
                order = 3,
                surahTitle = "سورة البروج",
                fromLabel = "من الآية (١٠)",
                fromText = "إِنَّ الَّذِينَ فَتَنُوا الْمُؤْمِنِينَ وَالْمُؤْمِنَاتِ ثُمَّ لَمْ يَتُوبُوا فَلَهُمْ عَذَابُ جَهَنَّمَ وَلَهُمْ عَذَابُ الْحَرِيقِ",
                toLabel = "إلى الآية (٢٢)",
                toText = "فِي لَوْحٍ مَحْفُوظٍ"
            )
        ),
        11 to listOf(
            q(
                id = "t2930_s11_q1",
                order = 1,
                surahTitle = "سورة القيامة",
                fromLabel = "من الآية (٧)",
                fromText = "فَإِذَا بَرِقَ الْبَصَرُ",
                toLabel = "إلى الآية (٢٥)",
                toText = "تَظُنُّ أَنْ يُفْعَلَ بِهَا فَاقِرَةٌ"
            ),
            q(
                id = "t2930_s11_q2",
                order = 2,
                surahTitle = "سورة المعارج",
                fromLabel = "من الآية (٣٢)",
                fromText = "وَالَّذِينَ هُمْ لِأَمَانَاتِهِمْ وَعَهْدِهِمْ رَاعُونَ",
                toLabel = "إلى الآية (٤٤)",
                toText = "خَاشِعَةً أَبْصَارُهُمْ تَرْهَقُهُمْ ذِلَّةٌ ذَلِكَ الْيَوْمُ الَّذِي كَانُوا يُوعَدُونَ"
            ),
            q(
                id = "t2930_s11_q3",
                order = 3,
                surahTitle = "سورة الأعلى",
                fromLabel = "من الآية (٤)",
                fromText = "وَالَّذِي أَخْرَجَ الْمَرْعَى",
                toLabel = "إلى الآية (١٩)",
                toText = "صُحُفِ إِبْرَاهِيمَ وَمُوسَى"
            )
        ),
        12 to listOf(
            q(
                id = "t2930_s12_q1",
                order = 1,
                surahTitle = "سورة الإنسان",
                fromLabel = "من الآية (١٢)",
                fromText = "وَجَزَاهُمْ بِمَا صَبَرُوا جَنَّةً وَحَرِيرًا",
                toLabel = "إلى الآية (٢٢)",
                toText = "إِنَّ هَذَا كَانَ لَكُمْ جَزَاءً وَكَانَ سَعْيُكُمْ مَشْكُورًا"
            ),
            q(
                id = "t2930_s12_q2",
                order = 2,
                surahTitle = "سورة المرسلات",
                fromLabel = "من الآية (١)",
                fromText = "وَالْمُرْسَلَاتِ عُرْفًا",
                toLabel = "إلى الآية (١٨)",
                toText = "كَذَلِكَ نَفْعَلُ بِالْمُجْرِمِينَ"
            ),
            q(
                id = "t2930_s12_q3",
                order = 3,
                surahTitle = "سورة الغاشية",
                fromLabel = "من الآية (١١)",
                fromText = "لَا تَسْمَعُ فِيهَا لَاغِيَةً",
                toLabel = "إلى الآية (٢٦)",
                toText = "ثُمَّ إِنَّ عَلَيْنَا حِسَابَهُمْ"
            )
        ),
        13 to listOf(
            q(
                id = "t2930_s13_q1",
                order = 1,
                surahTitle = "سورة المرسلات",
                fromLabel = "من الآية (٢٠)",
                fromText = "أَلَمْ نَخْلُقْكُمْ مِنْ مَاءٍ مَهِينٍ",
                toLabel = "إلى الآية (٣٦)",
                toText = "وَلَا يُؤْذَنُ لَهُمْ فَيَعْتَذِرُونَ"
            ),
            q(
                id = "t2930_s13_q2",
                order = 2,
                surahTitle = "سورة القيامة",
                fromLabel = "من الآية (١)",
                fromText = "لَا أُقْسِمُ بِيَوْمِ الْقِيَامَةِ",
                toLabel = "إلى الآية (١٥)",
                toText = "وَلَوْ أَلْقَى مَعَاذِيرَهُ"
            ),
            q(
                id = "t2930_s13_q3",
                order = 3,
                surahTitle = "سورة الفجر",
                fromLabel = "من الآية (١٧)",
                fromText = "كَلَّا بَلْ لَا تُكْرِمُونَ الْيَتِيمَ",
                toLabel = "إلى الآية (٣٠)",
                toText = "وَادْخُلِي جَنَّتِي"
            )
        )
    )

    // ==================== مجموعات الأسئلة الفعلية للجزء الثلاثين (13 مجموعة أسئلة - ٦ أسطر لكل سؤال) ====================
    private val questionSetsJuz30: Map<Int, List<QuranQuestion>> = mapOf(
        1 to listOf(
            q(
                id = "t30_s1_q1",
                order = 1,
                surahTitle = "سورة النبأ",
                fromLabel = "من الآية (١٧)",
                fromText = "إِنَّ يَوْمَ الْفَصْلِ كَانَ مِيقَاتًا",
                toLabel = "إلى الآية (٣٤)",
                toText = "وَكَأْسًا دِهَاقًا"
            ),
            q(
                id = "t30_s1_q2",
                order = 2,
                surahTitle = "سورة الطارق",
                fromLabel = "من الآية (١)",
                fromText = "وَالسَّمَاءِ وَالطَّارِقِ",
                toLabel = "إلى الآية (١٧)",
                toText = "فَمَهِّلِ الْكَافِرِينَ أَمْهِلْهُمْ رُوَيْدًا"
            ),
            q(
                id = "t30_s1_q3",
                order = 3,
                surahTitle = "من سورة القدر إلى سورة البينة",
                fromLabel = "من سورة القدر (آية ١)",
                fromText = "إِنَّا أَنْزَلْنَاهُ فِي لَيْلَةِ الْقَدْرِ",
                toLabel = "إلى سورة البينة (آية ٥)",
                toText = "وَمَا أُمِرُوا إِلَّا لِيَعْبُدُوا اللَّهَ مُخْلِصِينَ لَهُ الدِّينَ حُنَفَاءَ وَيُقِيمُوا الصَّلَاةَ وَيُؤْتُوا الزَّكَاةَ وَذَلِكَ دِينُ الْقَيِّمَةِ"
            )
        ),
        2 to listOf(
            q(
                id = "t30_s2_q1",
                order = 1,
                surahTitle = "سورة النازعات",
                fromLabel = "من الآية (١)",
                fromText = "وَالنَّازِعَاتِ غَرْقًا",
                toLabel = "إلى الآية (١٩)",
                toText = "وَأَهْدِيَكَ إِلَى رَبِّكَ فَتَخْشَى"
            ),
            q(
                id = "t30_s2_q2",
                order = 2,
                surahTitle = "من سورة الضحى إلى سورة الشرح",
                fromLabel = "من سورة الضحى (آية ١)",
                fromText = "وَالضُّحَى",
                toLabel = "إلى سورة الشرح (آية ٨)",
                toText = "وَإِلَى رَبِّكَ فَارْغَبْ"
            ),
            q(
                id = "t30_s2_q3",
                order = 3,
                surahTitle = "من سورة الكوثر إلى سورة النصر",
                fromLabel = "من سورة الكوثر (آية ١)",
                fromText = "إِنَّا أَعْطَيْنَاكَ الْكَوْثَرَ",
                toLabel = "إلى سورة النصر (آية ٣)",
                toText = "فَسَبِّحْ بِحَمْدِ رَبِّكَ وَاسْتَغْفِرْهُ إِنَّهُ كَانَ تَوَّابًا"
            )
        ),
        3 to listOf(
            q(
                id = "t30_s3_q1",
                order = 1,
                surahTitle = "سورة عبس",
                fromLabel = "من الآية (١)",
                fromText = "عَبَسَ وَتَوَلَّى",
                toLabel = "إلى الآية (٢٣)",
                toText = "كَلَّا لَمَّا يَقْضِ مَا أَمَرَهُ"
            ),
            q(
                id = "t30_s3_q2",
                order = 2,
                surahTitle = "سورة الفجر",
                fromLabel = "من الآية (١)",
                fromText = "وَالْفَجْرِ",
                toLabel = "إلى الآية (١٦)",
                toText = "وَأَمَّا إِذَا مَا ابْتَلَاهُ فَقَدَرَ عَلَيْهِ رِزْقَهُ فَيَقُولُ رَبِّي أَهَانَنِ"
            ),
            q(
                id = "t30_s3_q3",
                order = 3,
                surahTitle = "من سورة التكاثر إلى سورة الهمزة",
                fromLabel = "من سورة التكاثر (آية ١)",
                fromText = "أَلْهَاكُمُ التَّكَاثُرُ",
                toLabel = "إلى سورة الهمزة (آية ٩)",
                toText = "فِي عَمَدٍ مُمَدَّدَةٍ"
            )
        ),
        4 to listOf(
            q(
                id = "t30_s4_q1",
                order = 1,
                surahTitle = "سورة التكوير",
                fromLabel = "من الآية (١)",
                fromText = "إِذَا الشَّمْسُ كُوِّرَتْ",
                toLabel = "إلى الآية (٢٠)",
                toText = "ذِي قُوَّةٍ عِنْدَ ذِي الْعَرْشِ مَكِينٍ"
            ),
            q(
                id = "t30_s4_q2",
                order = 2,
                surahTitle = "سورة المطففين",
                fromLabel = "من الآية (٢٥)",
                fromText = "يُسْقَوْنَ مِنْ رَحِيقٍ مَخْتُومٍ",
                toLabel = "إلى الآية (٣٦)",
                toText = "هَلْ ثُوِّبَ الْكُفَّارُ مَا كَانُوا يَفْعَلُونَ"
            ),
            q(
                id = "t30_s4_q3",
                order = 3,
                surahTitle = "من سورة القارعة إلى سورة التكاثر",
                fromLabel = "من سورة القارعة (آية ١)",
                fromText = "الْقَارِعَةُ",
                toLabel = "إلى سورة التكاثر (آية ٨)",
                toText = "ثُمَّ لَتُسْأَلُنَّ يَوْمَئِذٍ عَنِ النَّعِيمِ"
            )
        ),
        5 to listOf(
            q(
                id = "t30_s5_q1",
                order = 1,
                surahTitle = "سورة الانفطار",
                fromLabel = "من الآية (١)",
                fromText = "إِذَا السَّمَاءُ انْفَطَرَتْ",
                toLabel = "إلى الآية (١٩)",
                toText = "يَوْمَ لَا تَمْلِكُ نَفْسٌ لِنَفْسٍ شَيْئًا وَالْأَمْرُ يَوْمَئِذٍ لِلَّهِ"
            ),
            q(
                id = "t30_s5_q2",
                order = 2,
                surahTitle = "سورة النبأ",
                fromLabel = "من الآية (٢٨)",
                fromText = "وَكَذَّبُوا بِآيَاتِنَا كِذَّابًا",
                toLabel = "إلى الآية (٤٠)",
                toText = "إِنَّا أَنْذَرْنَاكُمْ عَذَابًا قَرِيبًا يَوْمَ يَنْظُرُ الْمَرْءُ مَا قَدَّمَتْ يَدَاهُ وَيَقُولُ الْكَافِرُ يَا لَيْتَنِي كُنْتُ تُرَابًا"
            ),
            q(
                id = "t30_s5_q3",
                order = 3,
                surahTitle = "من سورة قريش إلى سورة الكوثر",
                fromLabel = "من سورة قريش (آية ١)",
                fromText = "لِإِيلَافِ قُرَيْشٍ",
                toLabel = "إلى سورة الكوثر (آية ٣)",
                toText = "إِنَّ شَانِئَكَ هُوَ الْأَبْتَرُ"
            )
        ),
        6 to listOf(
            q(
                id = "t30_s6_q1",
                order = 1,
                surahTitle = "سورة المطففين",
                fromLabel = "من الآية (١)",
                fromText = "وَيْلٌ لِلْمُطَفِّفِينَ",
                toLabel = "إلى الآية (١٧)",
                toText = "ثُمَّ يُقَالُ هَذَا الَّذِي كُنْتُمْ بِهِ تُكَذِّبُونَ"
            ),
            q(
                id = "t30_s6_q2",
                order = 2,
                surahTitle = "سورة الليل",
                fromLabel = "من الآية (٨)",
                fromText = "وَأَمَّا مَنْ بَخِلَ وَاسْتَغْنَى",
                toLabel = "إلى الآية (٢١)",
                toText = "وَلَسَوْفَ يَرْضَى"
            ),
            q(
                id = "t30_s6_q3",
                order = 3,
                surahTitle = "من سورة العاديات إلى سورة القارعة",
                fromLabel = "من سورة العاديات (آية ١)",
                fromText = "وَالْعَادِيَاتِ ضَبْحًا",
                toLabel = "إلى سورة القارعة (آية ١١)",
                toText = "نَارٌ حَامِيَةٌ"
            )
        ),
        7 to listOf(
            q(
                id = "t30_s7_q1",
                order = 1,
                surahTitle = "سورة الانشقاق",
                fromLabel = "من الآية (١)",
                fromText = "إِذَا السَّمَاءُ انْشَقَّتْ",
                toLabel = "إلى الآية (١٥)",
                toText = "بَلَى إِنَّ رَبَّهُ كَانَ بِهِ بَصِيرًا"
            ),
            q(
                id = "t30_s7_q2",
                order = 2,
                surahTitle = "سورة النازعات",
                fromLabel = "من الآية (٢٧)",
                fromText = "أَأَنْتُمْ أَشَدُّ خَلْقًا أَمِ السَّمَاءُ بَنَاهَا",
                toLabel = "إلى الآية (٤١)",
                toText = "فَإِنَّ الْجَنَّةَ هِيَ الْمَأْوَى"
            ),
            q(
                id = "t30_s7_q3",
                order = 3,
                surahTitle = "من سورة النصر إلى سورة الفلق",
                fromLabel = "من سورة النصر (آية ١)",
                fromText = "إِذَا جَاءَ نَصْرُ اللَّهِ وَالْفَتْحُ",
                toLabel = "إلى سورة الفلق (آية ٥)",
                toText = "وَمِنْ شَرِّ حَاسِدٍ إِذَا حَسَدَ"
            )
        ),
        8 to listOf(
            q(
                id = "t30_s8_q1",
                order = 1,
                surahTitle = "سورة البروج",
                fromLabel = "من الآية (٥)",
                fromText = "النَّارِ ذَاتِ الْوَقُودِ",
                toLabel = "إلى الآية (١٦)",
                toText = "فَعَّالٌ لِمَا يُرِيدُ"
            ),
            q(
                id = "t30_s8_q2",
                order = 2,
                surahTitle = "سورة عبس",
                fromLabel = "من الآية (٢٤)",
                fromText = "فَلْيَنْظُرِ الْإِنْسَانُ إِلَى طَعَامِهِ",
                toLabel = "إلى الآية (٤٢)",
                toText = "أُولَئِكَ هُمُ الْكَفَرَةُ الْفَجَرَةُ"
            ),
            q(
                id = "t30_s8_q3",
                order = 3,
                surahTitle = "من سورة المسد إلى سورة الناس",
                fromLabel = "من سورة المسد (آية ١)",
                fromText = "تَبَّتْ يَدَا أَبِي لَهَبٍ وَتَبَّ",
                toLabel = "إلى سورة الناس (آية ٦)",
                toText = "مِنَ الْجِنَّةِ وَالنَّاسِ"
            )
        ),
        9 to listOf(
            q(
                id = "t30_s9_q1",
                order = 1,
                surahTitle = "سورة الغاشية",
                fromLabel = "من الآية (١)",
                fromText = "هَلْ أَتَاكَ حَدِيثُ الْغَاشِيَةِ",
                toLabel = "إلى الآية (١٩)",
                toText = "وَإِلَى الْجِبَالِ كَيْفَ نُصِبَتْ"
            ),
            q(
                id = "t30_s9_q2",
                order = 2,
                surahTitle = "سورة البلد",
                fromLabel = "من الآية (١)",
                fromText = "لَا أُقْسِمُ بِهَذَا الْبَلَدِ",
                toLabel = "إلى الآية (١٦)",
                toText = "أَوْ مِسْكِينًا ذَا مَتْرَبَةٍ"
            ),
            q(
                id = "t30_s9_q3",
                order = 3,
                surahTitle = "من سورة البينة إلى سورة الزلزلة",
                fromLabel = "من سورة البينة (آية ٦)",
                fromText = "إِنَّ الَّذِينَ كَفَرُوا مِنْ أَهْلِ الْكِتَابِ وَالْمُشْرِكِينَ فِي نَارِ جَهَنَّمَ خَالِدِينَ فِيهَا أُولَئِكَ هُمْ شَرُّ الْبَرِيَّةِ",
                toLabel = "إلى سورة الزلزلة (آية ٨)",
                toText = "وَمَنْ يَعْمَلْ مِثْقَالَ ذَرَّةٍ شَرًّا يَرَهُ"
            )
        ),
        10 to listOf(
            q(
                id = "t30_s10_q1",
                order = 1,
                surahTitle = "سورة الفجر",
                fromLabel = "من الآية (١٥)",
                fromText = "فَأَمَّا الْإِنْسَانُ إِذَا مَا ابْتَلَاهُ رَبُّهُ فَأَكْرَمَهُ وَنَعَّمَهُ فَيَقُولُ رَبِّي أَكْرَمَنِ",
                toLabel = "إلى الآية (٣٠)",
                toText = "وَادْخُلِي جَنَّتِي"
            ),
            q(
                id = "t30_s10_q2",
                order = 2,
                surahTitle = "سورة التكوير",
                fromLabel = "من الآية (١٥)",
                fromText = "فَلَا أُقْسِمُ بِالْخُنَّسِ",
                toLabel = "إلى الآية (٢٩)",
                toText = "وَمَا تَشَاءُونَ إِلَّا أَنْ يَشَاءَ اللَّهُ رَبُّ الْعَالَمِينَ"
            ),
            q(
                id = "t30_s10_q3",
                order = 3,
                surahTitle = "سورة العلق",
                fromLabel = "من الآية (١)",
                fromText = "اقْرَأْ بِاسْمِ رَبِّكَ الَّذِي خَلَقَ",
                toLabel = "إلى الآية (١٩)",
                toText = "كَلَّا لَا تُطِعْهُ وَاسْجُدْ وَاقْتَرِبْ"
            )
        ),
        11 to listOf(
            q(
                id = "t30_s11_q1",
                order = 1,
                surahTitle = "سورة الشمس",
                fromLabel = "من الآية (١)",
                fromText = "وَالشَّمْسِ وَضُحَاهَا",
                toLabel = "إلى الآية (١٥)",
                toText = "وَلَا يَخَافُ عُقْبَاهَا"
            ),
            q(
                id = "t30_s11_q2",
                order = 2,
                surahTitle = "سورة الانشقاق",
                fromLabel = "من الآية (١٢)",
                fromText = "وَيَصْلَى سَعِيرًا",
                toLabel = "إلى الآية (٢٥)",
                toText = "إِلَّا الَّذِينَ آمَنُوا وَعَمِلُوا الصَّالِحَاتِ لَهُمْ أَجْرٌ غَيْرُ مَمْنُونٍ"
            ),
            q(
                id = "t30_s11_q3",
                order = 3,
                surahTitle = "من سورة الهمزة إلى سورة الفيل",
                fromLabel = "من سورة الهمزة (آية ١)",
                fromText = "وَيْلٌ لِكُلِّ هُمَزَةٍ لُمَزَةٍ",
                toLabel = "إلى سورة الفيل (آية ٥)",
                toText = "فَجَعَلَهُمْ كَعَصْفٍ مَأْكُولٍ"
            )
        ),
        12 to listOf(
            q(
                id = "t30_s12_q1",
                order = 1,
                surahTitle = "سورة الليل",
                fromLabel = "من الآية (١)",
                fromText = "وَاللَّيْلِ إِذَا يَغْشَى",
                toLabel = "إلى الآية (١٨)",
                toText = "الَّذِي يُؤْتِي مَالَهُ يَتَزَكَّى"
            ),
            q(
                id = "t30_s12_q2",
                order = 2,
                surahTitle = "سورة البروج",
                fromLabel = "من الآية (١)",
                fromText = "وَالسَّمَاءِ ذَاتِ الْبُرُوجِ",
                toLabel = "إلى الآية (١١)",
                toText = "إِنَّ الَّذِينَ آمَنُوا وَعَمِلُوا الصَّالِحَاتِ لَهُمْ جَنَّاتٌ تَجْرِي مِنْ تَحْتِهَا الْأَنْهَارُ ذَلِكَ الْفَوْزُ الْكَبِيرُ"
            ),
            q(
                id = "t30_s12_q3",
                order = 3,
                surahTitle = "سورة البلد",
                fromLabel = "من الآية (٦)",
                fromText = "يَقُولُ أَهْلَكْتُ مَالًا لُبَدًا",
                toLabel = "إلى الآية (٢٠)",
                toText = "عَلَيْهِمْ نَارٌ مُؤْصَدَةٌ"
            )
        ),
        13 to listOf(
            q(
                id = "t30_s13_q1",
                order = 1,
                surahTitle = "من سورة الشرح إلى سورة التين",
                fromLabel = "من سورة الشرح (آية ١)",
                fromText = "أَلَمْ نَشْرَحْ لَكَ صَدْرَكَ",
                toLabel = "إلى سورة التين (آية ٨)",
                toText = "أَلَيْسَ اللَّهُ بِأَحْكَمِ الْحَاكِمِينَ"
            ),
            q(
                id = "t30_s13_q2",
                order = 2,
                surahTitle = "سورة الأعلى",
                fromLabel = "من الآية (١)",
                fromText = "سَبِّحِ اسْمَ رَبِّكَ الْأَعْلَى",
                toLabel = "إلى الآية (١٧)",
                toText = "وَالْآخِرَةُ خَيْرٌ وَأَبْقَى"
            ),
            q(
                id = "t30_s13_q3",
                order = 3,
                surahTitle = "سورة النازعات",
                fromLabel = "من الآية (٣٣)",
                fromText = "مَتَاعًا لَكُمْ وَلِأَنْعَامِكُمْ",
                toLabel = "إلى الآية (٤٦)",
                toText = "كَأَنَّهُمْ يَوْمَ يَرَوْنَهَا لَمْ يَلْبَثُوا إِلَّا عَشِيَّةً أَوْ ضُحَاهَا"
            )
        )
    )

    // ==================== محرك التدوير والتبديل الذكي (Smart Rotation & Shuffle Engine) ====================
    // يفصل بين أرقام الأزرار الظاهرة على الشاشة (buttonNumber: 1..N) وبين مجموعات الأسئلة الفعلية (questionSetId: 1..N)
    private data class TrackRotationState(
        val totalModels: Int,
        val buttonToSetMap: MutableMap<Int, Int> = (1..totalModels).associateWith { it }.toMutableMap(),
        val usedSetIdsInSession: MutableSet<Int> = mutableSetOf(),
        val lastSetShownOnButton: MutableMap<Int, Int> = mutableMapOf(),
        var lastGlobalSetId: Int = -1
    )

    private val trackStates: MutableMap<Int, TrackRotationState> = mutableMapOf(
        TRACK_JUZ_29_AND_30 to TrackRotationState(totalModels = 13),
        TRACK_JUZ_27_AND_28 to TrackRotationState(totalModels = 15),
        TRACK_JUZ_25_AND_26 to TrackRotationState(totalModels = 29),
        TRACK_JUZ_30_ONLY to TrackRotationState(totalModels = 13),
        TRACK_JUZ_29_ONLY to TrackRotationState(totalModels = 15),
        TRACK_JUZ_28_ONLY to TrackRotationState(totalModels = 32)
    )

    @Synchronized
    private fun getTrackState(juzNumber: Int): TrackRotationState {
        val count = getTotalModelsForTrack(juzNumber)
        return trackStates.getOrPut(juzNumber) { TrackRotationState(totalModels = count) }
    }

    /**
     * إعادة ضبط حالة التدوير (تُستدعى عند تصفير عداد النماذج من قِبل المعلم أو في بداية الاختبارات البرمجية)
     */
    @Synchronized
    fun resetRotationState(juzNumber: Int? = null) {
        if (juzNumber == null) {
            allJuzInfo.forEach { info ->
                trackStates[info.juzNumber] = TrackRotationState(totalModels = info.totalModelsCount)
            }
        } else {
            trackStates[juzNumber] = TrackRotationState(totalModels = getTotalModelsForTrack(juzNumber))
        }
    }

    /**
     * استرجاع معرّف مجموعة الأسئلة الفعلي المرتبط حالياً بزر النموذج الظاهر على الشاشة
     */
    @Synchronized
    fun getCurrentMappedSetId(juzNumber: Int, buttonNumber: Int): Int {
        val state = getTrackState(juzNumber)
        val validBtn = buttonNumber.coerceIn(1, state.totalModels)
        return state.buttonToSetMap[validBtn] ?: validBtn
    }

    /**
     * تنفيذ التدوير والتبديل الذكي (Smart Rotation & Shuffle) في الخلفية
     */
    @Synchronized
    fun rotateAndShuffleAfterExam(juzNumber: Int, lastSelectedButton: Int? = null) {
        val state = getTrackState(juzNumber)
        val total = state.totalModels

        if (state.usedSetIdsInSession.size >= total) {
            state.usedSetIdsInSession.clear()
        }

        val allButtons = (1..total).toList()

        if (lastSelectedButton != null && lastSelectedButton in 1..total) {
            val currentSetOnBtn = state.buttonToSetMap[lastSelectedButton] ?: lastSelectedButton
            val shouldDisplaceCurrentBtn = currentSetOnBtn in state.usedSetIdsInSession ||
                currentSetOnBtn == state.lastSetShownOnButton[lastSelectedButton] ||
                currentSetOnBtn == state.lastGlobalSetId

            if (shouldDisplaceCurrentBtn) {
                val candidateButtonsWithUnusedSets = allButtons.filter { btn ->
                    val setId = state.buttonToSetMap[btn] ?: btn
                    btn != lastSelectedButton &&
                        setId !in state.usedSetIdsInSession &&
                        setId != currentSetOnBtn &&
                        setId != state.lastSetShownOnButton[lastSelectedButton] &&
                        setId != state.lastGlobalSetId
                }

                val swapTargetButton = if (candidateButtonsWithUnusedSets.isNotEmpty()) {
                    val preferredOffsetBtn = ((lastSelectedButton + 2) % total) + 1
                    candidateButtonsWithUnusedSets.firstOrNull { it == preferredOffsetBtn }
                        ?: candidateButtonsWithUnusedSets.random()
                } else {
                    val fallbackBtn = ((lastSelectedButton + 2) % total) + 1
                    if (fallbackBtn != lastSelectedButton) fallbackBtn else ((lastSelectedButton % total) + 1)
                }

                val newSetForSelectedBtn = state.buttonToSetMap[swapTargetButton] ?: swapTargetButton
                state.buttonToSetMap[lastSelectedButton] = newSetForSelectedBtn
                state.buttonToSetMap[swapTargetButton] = currentSetOnBtn
            }
        }

        val untouchedButtons = allButtons.filter { it != lastSelectedButton }
        if (untouchedButtons.size >= 4) {
            val shiftedValues = untouchedButtons.map { state.buttonToSetMap[it] ?: it }.toMutableList()
            java.util.Collections.rotate(shiftedValues, 1)
            var validRotation = true
            for (i in untouchedButtons.indices) {
                val btn = untouchedButtons[i]
                val proposedSet = shiftedValues[i]
                if (state.lastSetShownOnButton[btn] == proposedSet) {
                    validRotation = false
                    break
                }
            }
            if (validRotation) {
                for (i in untouchedButtons.indices) {
                    state.buttonToSetMap[untouchedButtons[i]] = shiftedValues[i]
                }
            }
        }
    }

    fun getJuzInfo(juzNumber: Int): JuzInfo {
        return allJuzInfo.firstOrNull { it.juzNumber == juzNumber } ?: allJuzInfo.first()
    }

    private fun getRawQuestionSet(juzNumber: Int, questionSetId: Int): List<QuranQuestion> {
        val trackMap = when (juzNumber) {
            TRACK_JUZ_30_ONLY -> questionSetsJuz30
            TRACK_JUZ_27_AND_28 -> Juz27And28QuestionSets.sets
            TRACK_JUZ_25_AND_26 -> Juz25And26QuestionSets.sets
            TRACK_JUZ_29_ONLY -> Juz29QuestionSets.sets
            TRACK_JUZ_28_ONLY -> Juz28QuestionSets.sets
            else -> questionSetsJuz29And30
        }
        val total = getTotalModelsForTrack(juzNumber)
        val validSetId = questionSetId.coerceIn(1, total)
        return trackMap[validSetId] ?: trackMap[1].orEmpty()
    }

    @Synchronized
    fun getQuestionsForModel(juzNumber: Int, buttonModelNumber: Int): List<QuranQuestion> {
        val mappedSetId = getCurrentMappedSetId(juzNumber, buttonModelNumber)
        return getRawQuestionSet(juzNumber, mappedSetId)
    }

    @Synchronized
    fun getModelSurahsPreview(juzNumber: Int, buttonModelNumber: Int): String {
        val questions = getQuestionsForModel(juzNumber, buttonModelNumber)
        return questions.joinToString(" • ") { it.surahTitle }
    }

    @Synchronized
    fun generateModelQuestions(
        juzNumber: Int,
        modelNumber: Int,
        selectionCountBefore: Int
    ): GeneratedExamModel {
        val state = getTrackState(juzNumber)
        val total = state.totalModels
        val validButtonNumber = modelNumber.coerceIn(1, total)

        if (state.usedSetIdsInSession.size >= total) {
            state.usedSetIdsInSession.clear()
        }

        var assignedSetId = state.buttonToSetMap[validButtonNumber] ?: validButtonNumber
        val lastSetOnThisButton = state.lastSetShownOnButton[validButtonNumber]

        val needsImmediateDisplacement = (lastSetOnThisButton != null && assignedSetId == lastSetOnThisButton) ||
            (assignedSetId == state.lastGlobalSetId) ||
            (assignedSetId in state.usedSetIdsInSession)

        if (needsImmediateDisplacement) {
            val allButtons = (1..total).toList()

            val unusedCandidateButton = allButtons.firstOrNull { otherBtn ->
                val otherSetId = state.buttonToSetMap[otherBtn] ?: otherBtn
                otherBtn != validButtonNumber &&
                    otherSetId !in state.usedSetIdsInSession &&
                    otherSetId != lastSetOnThisButton &&
                    otherSetId != state.lastGlobalSetId &&
                    otherSetId != assignedSetId
            } ?: allButtons.firstOrNull { otherBtn ->
                val otherSetId = state.buttonToSetMap[otherBtn] ?: otherBtn
                otherBtn != validButtonNumber &&
                    otherSetId != lastSetOnThisButton &&
                    otherSetId != state.lastGlobalSetId &&
                    otherSetId != assignedSetId
            }

            if (unusedCandidateButton != null) {
                val freshSetId = state.buttonToSetMap[unusedCandidateButton] ?: unusedCandidateButton
                state.buttonToSetMap[unusedCandidateButton] = assignedSetId
                state.buttonToSetMap[validButtonNumber] = freshSetId
                assignedSetId = freshSetId
            }
        }

        state.usedSetIdsInSession.add(assignedSetId)
        state.lastSetShownOnButton[validButtonNumber] = assignedSetId
        state.lastGlobalSetId = assignedSetId

        val selectedQuestions = getRawQuestionSet(juzNumber, assignedSetId)

        rotateAndShuffleAfterExam(juzNumber = juzNumber, lastSelectedButton = validButtonNumber)

        return GeneratedExamModel(
            juzNumber = juzNumber,
            modelNumber = validButtonNumber,
            questionSetId = assignedSetId,
            modelArabicTitle = getModelArabicTitle(validButtonNumber),
            selectionCountBefore = selectionCountBefore,
            isPreviouslyUsed = selectionCountBefore > 0,
            questions = selectedQuestions
        )
    }

    @Synchronized
    fun pickSmartUnusedButtonNumber(juzNumber: Int): Int {
        val state = getTrackState(juzNumber)
        val total = state.totalModels
        if (state.usedSetIdsInSession.size >= total) {
            state.usedSetIdsInSession.clear()
        }
        val unusedButtons = (1..total).filter { btn ->
            val setId = state.buttonToSetMap[btn] ?: btn
            setId !in state.usedSetIdsInSession
        }
        val pool = unusedButtons.ifEmpty { (1..total).toList() }
        return pool[Random.nextInt(pool.size)]
    }

    /**
     * يختار سؤالاً بديلاً معتمداً من نفس المقرر (مع تفضيل نفس ترتيب السؤال) دون تكرار الأسئلة المعروضة حالياً.
     */
    @Synchronized
    fun pickReplacementQuestion(
        juzNumber: Int,
        questionOrder: Int,
        excludeQuestionIds: Set<String>
    ): QuranQuestion? {
        val trackMap = when (juzNumber) {
            TRACK_JUZ_30_ONLY -> questionSetsJuz30
            TRACK_JUZ_27_AND_28 -> Juz27And28QuestionSets.sets
            TRACK_JUZ_25_AND_26 -> Juz25And26QuestionSets.sets
            TRACK_JUZ_29_ONLY -> Juz29QuestionSets.sets
            TRACK_JUZ_28_ONLY -> Juz28QuestionSets.sets
            else -> questionSetsJuz29And30
        }
        val allQuestions = trackMap.values.flatten()
        if (allQuestions.isEmpty()) return null

        val sameOrderCandidates = allQuestions.filter {
            it.questionOrder == questionOrder && it.id !in excludeQuestionIds
        }
        val anyOrderCandidates = allQuestions.filter { it.id !in excludeQuestionIds }
        val pool = when {
            sameOrderCandidates.isNotEmpty() -> sameOrderCandidates
            anyOrderCandidates.isNotEmpty() -> anyOrderCandidates
            else -> allQuestions
        }
        val chosen = pool[Random.nextInt(pool.size)]
        val normalizedTitle = when (questionOrder) {
            1 -> "السؤال الأول"
            2 -> "السؤال الثاني"
            3 -> "السؤال الثالث"
            else -> "السؤال $questionOrder"
        }
        return chosen.copy(
            questionOrder = questionOrder,
            questionTitle = normalizedTitle
        )
    }
}
