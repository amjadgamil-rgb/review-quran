package com.example.data.model

data class JuzInfo(
    val juzNumber: Int, // 2930 = الجزئين 29 و 30 ، 2728 = الجزئين 27 و 28 ، 30 = الجزء 30 ، 29 = الجزء 29
    val badgeLabel: String,
    val arabicOrdinal: String,
    val famousName: String,
    val surahRange: String,
    val totalModelsCount: Int = 13,
    val categoryId: String = CATEGORY_TWO_JUZ,
    val categoryTitle: String = "فئة الجزئين"
) {
    companion object {
        const val CATEGORY_TWO_JUZ = "two_juz"
        const val CATEGORY_SINGLE_JUZ = "single_juz"
    }
}

data class QuranQuestion(
    val id: String,
    val questionOrder: Int, // 1, 2, 3
    val questionTitle: String, // السؤال الأول، السؤال الثاني، السؤال الثالث
    val surahTitle: String,
    val fromLabel: String,
    val fromText: String,
    val toLabel: String,
    val toText: String,
    val lineCount: Int = 6,
    val pageBadge: String = "",
    val baseSurahTitle: String = surahTitle,
    val baseFromLabel: String = fromLabel,
    val baseToLabel: String = toLabel,
    val baseToText: String = toText
) {
    /**
     * يرجع نسخة السؤال بالنطاق الأصلي المحفوظ في البنك لإعادة الحساب بدقة عند تغيير عدد الأسطر أكثر من مرة.
     */
    fun toBaseQuestion(): QuranQuestion = copy(
        surahTitle = baseSurahTitle,
        fromLabel = baseFromLabel,
        toLabel = baseToLabel,
        toText = baseToText
    )
}

data class QuestionEvaluation(
    val questionOrder: Int,
    val questionTitle: String,
    val surahTitle: String,
    val verseExcerpt: String,
    val memorizationErrors: Int = 0,
    val tajweedErrors: Int = 0,
    val note: String = "",
    val lineCount: Int = 5,
    val stopSummary: String = ""
) {
    val hasErrors: Boolean
        get() = memorizationErrors > 0 || tajweedErrors > 0

    val totalErrors: Int
        get() = memorizationErrors + tajweedErrors

    val displayReference: String
        get() = buildString {
            append(surahTitle.trim())
            val cleanExcerpt = verseExcerpt.trim()
            if (cleanExcerpt.isNotEmpty()) {
                append(" - ")
                append(cleanExcerpt)
            }
        }
}

data class GeneratedExamModel(
    val juzNumber: Int,
    val modelNumber: Int, // رقم زر النموذج الظاهر على الشاشة (1..13 أو 1..15)
    val questionSetId: Int = modelNumber, // معرّف مجموعة الأسئلة الفعلية في البرمجة
    val modelArabicTitle: String,
    val selectionCountBefore: Int,
    val isPreviouslyUsed: Boolean,
    val questions: List<QuranQuestion>
) {
    val firstQuestion: QuranQuestion get() = questions[0]
    val secondQuestion: QuranQuestion get() = questions.getOrElse(1) { questions[0] }
    val thirdQuestion: QuranQuestion get() = questions.getOrElse(2) { questions.last() }
}
