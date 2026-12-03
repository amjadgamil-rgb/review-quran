package com.example.data.repository

import com.example.data.model.QuranQuestion
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * نتيجة حساب نقطة التوقف المقترحة لسؤال قرآني بناءً على عدد الأسطر المختار (1..15 سطراً)
 * وفق معيار مصحف المدينة النبوية (15 سطراً في الصفحة).
 */
data class ComputedLineStop(
    val range: QuranPassageRange,
    val lineCount: Int,
    val startPage: Int,
    val endPage: Int,
    val stopLabel: String,
    val stopText: String,
    val displaySurahTitle: String,
    val pageBadge: String,
    val isExactFromVerses: Boolean
)

/**
 * محرك حساب عدد الأسطر ونقاط التوقف المقترحة وفق مصحف المدينة النبوية (15 سطراً في الصفحة).
 * يدعم المقاطع داخل السورة الواحدة والمقاطع الممتدة عبر عدة صفحات أو عدة سور متتالية بدقة عالية
 * سواء من النصوص القرآنية الكاملة (ذاكرة/تخزين محلي/API) أو بالتقدير الفوري دون إنترنت.
 */
object MushafLineCalculator {

    const val MIN_LINES = 1
    const val MAX_LINES = 15
    const val DEFAULT_LINES = 5
    const val BASELINE_QUESTION_LINES = 6
    const val LINES_PER_MADINAH_PAGE = 15.0

    val QUICK_PICK_LINES: List<Int> = listOf(3, 5, 7, 10, 15)

    // متوسط عدد الحروف العربية الأساسية (بدون تشكيل) في السطر الواحد بمصحف المدينة (15 سطراً)
    private const val AVG_BASE_CHARS_PER_MUSHAF_LINE = 42.0
    private const val AYAH_END_MARKER_CHAR_WEIGHT = 3.8
    private const val MIN_AYAH_LINE_FRACTION = 0.22
    private const val SURAH_HEADER_LINES = 2.0
    private const val BASMALA_LINE = 1.0

    private val diacriticsRegex = Regex("""[\u064B-\u065F\u0670\u0640\u06D6-\u06ED]""")

    /**
     * عدد آيات كل سورة في القرآن الكريم (برواية حفص عن عاصم - 114 سورة).
     */
    val surahAyahCounts: Map<Int, Int> = mapOf(
        1 to 7, 2 to 286, 3 to 200, 4 to 176, 5 to 120, 6 to 165, 7 to 206, 8 to 75,
        9 to 129, 10 to 109, 11 to 123, 12 to 111, 13 to 43, 14 to 52, 15 to 99, 16 to 128,
        17 to 111, 18 to 110, 19 to 98, 20 to 135, 21 to 112, 22 to 78, 23 to 118, 24 to 64,
        25 to 77, 26 to 227, 27 to 93, 28 to 88, 29 to 69, 30 to 60, 31 to 34, 32 to 30,
        33 to 73, 34 to 54, 35 to 45, 36 to 83, 37 to 182, 38 to 88, 39 to 75, 40 to 85,
        41 to 54, 42 to 53, 43 to 89, 44 to 59, 45 to 37, 46 to 35, 47 to 38, 48 to 29,
        49 to 18, 50 to 45, 51 to 60, 52 to 49, 53 to 62, 54 to 55, 55 to 78, 56 to 96,
        57 to 29, 58 to 22, 59 to 24, 60 to 13, 61 to 14, 62 to 11, 63 to 11, 64 to 18,
        65 to 12, 66 to 12, 67 to 30, 68 to 52, 69 to 52, 70 to 44, 71 to 28, 72 to 28,
        73 to 20, 74 to 56, 75 to 40, 76 to 31, 77 to 50, 78 to 40, 79 to 46, 80 to 42,
        81 to 29, 82 to 19, 83 to 36, 84 to 25, 85 to 22, 86 to 17, 87 to 19, 88 to 26,
        89 to 30, 90 to 20, 91 to 15, 92 to 21, 93 to 11, 94 to 8, 95 to 8, 96 to 19,
        97 to 5, 98 to 8, 99 to 8, 100 to 11, 101 to 11, 102 to 8, 103 to 3, 104 to 9,
        105 to 5, 106 to 4, 107 to 7, 108 to 3, 109 to 6, 110 to 3, 111 to 5, 112 to 4,
        113 to 5, 114 to 6
    )

    /**
     * رقم صفحة بداية كل سورة في مصحف المدينة النبوية (طبعة مجمع الملك فهد - 604 صفحات).
     */
    val surahStartPages: Map<Int, Int> = mapOf(
        1 to 1, 2 to 2, 3 to 50, 4 to 77, 5 to 106, 6 to 128, 7 to 151, 8 to 177,
        9 to 187, 10 to 208, 11 to 221, 12 to 235, 13 to 249, 14 to 255, 15 to 262, 16 to 267,
        17 to 282, 18 to 293, 19 to 305, 20 to 312, 21 to 322, 22 to 332, 23 to 342, 24 to 350,
        25 to 359, 26 to 367, 27 to 377, 28 to 385, 29 to 396, 30 to 404, 31 to 411, 32 to 415,
        33 to 418, 34 to 428, 35 to 434, 36 to 440, 37 to 446, 38 to 453, 39 to 458, 40 to 467,
        41 to 477, 42 to 483, 43 to 489, 44 to 496, 45 to 499, 46 to 502, 47 to 507, 48 to 511,
        49 to 515, 50 to 518, 51 to 520, 52 to 523, 53 to 526, 54 to 528, 55 to 531, 56 to 534,
        57 to 537, 58 to 542, 59 to 545, 60 to 549, 61 to 551, 62 to 553, 63 to 554, 64 to 556,
        65 to 558, 66 to 560, 67 to 562, 68 to 564, 69 to 566, 70 to 568, 71 to 570, 72 to 572,
        73 to 574, 74 to 575, 75 to 577, 76 to 578, 77 to 580, 78 to 582, 79 to 583, 80 to 585,
        81 to 586, 82 to 587, 83 to 587, 84 to 589, 85 to 590, 86 to 591, 87 to 591, 88 to 592,
        89 to 593, 90 to 594, 91 to 595, 92 to 595, 93 to 596, 94 to 596, 95 to 597, 96 to 597,
        97 to 598, 98 to 598, 99 to 599, 100 to 599, 101 to 600, 102 to 600, 103 to 601, 104 to 601,
        105 to 601, 106 to 602, 107 to 602, 108 to 602, 109 to 603, 110 to 603, 111 to 603,
        112 to 604, 113 to 604, 114 to 604
    )

    fun clampLines(lines: Int): Int = lines.coerceIn(MIN_LINES, MAX_LINES)

    fun formatLinesArabic(lines: Int): String {
        val safe = clampLines(lines)
        return when (safe) {
            1 -> "سطر واحد"
            2 -> "سطران"
            in 3..10 -> "$safe أسطر"
            else -> "$safe سطراً"
        }
    }

    fun formatQuestionsArabic(count: Int): String {
        return when (count) {
            1 -> "سؤال واحد"
            2 -> "سؤالان"
            in 3..10 -> "$count أسئلة"
            else -> "$count سؤالاً"
        }
    }

    fun estimateMushafPage(surahNumber: Int, ayahNumber: Int): Int {
        val safeSurah = surahNumber.coerceIn(1, 114)
        val totalAyahs = (surahAyahCounts[safeSurah] ?: 1).coerceAtLeast(1)
        val safeAyah = ayahNumber.coerceIn(1, totalAyahs)
        val startPage = surahStartPages[safeSurah] ?: 1
        val endPage = if (safeSurah < 114) {
            (surahStartPages[safeSurah + 1] ?: 604).coerceAtLeast(startPage)
        } else {
            604
        }
        if (endPage <= startPage || totalAyahs <= 1) return startPage
        val fraction = (safeAyah - 1).toDouble() / (totalAyahs - 1).toDouble()
        val pageSpan = (endPage - startPage).toDouble()
        return (startPage + (fraction * pageSpan).roundToInt()).coerceIn(startPage, endPage)
    }

    fun formatPageBadge(startPage: Int, endPage: Int): String {
        if (startPage <= 0 && endPage <= 0) return ""
        val s = if (startPage > 0) startPage else endPage
        val e = if (endPage > 0) endPage else startPage
        return if (s == e) "ص $s" else "ص $s–$e"
    }

    fun buildStopLabel(
        startSurahNumber: Int,
        endSurahNumber: Int,
        endAyahNumber: Int,
        endPage: Int
    ): String {
        val ayahDigits = QuranRangeParser.toArabicIndicDigits(endAyahNumber)
        val pageSuffix = if (endPage > 0) " • ص $endPage" else ""
        return if (startSurahNumber == endSurahNumber) {
            "إلى الآية ($ayahDigits)$pageSuffix"
        } else {
            val endSurahName = QuranRangeParser.surahDisplayNames[endSurahNumber] ?: "السورة ($endSurahNumber)"
            "إلى $endSurahName الآية ($ayahDigits)$pageSuffix"
        }
    }

    fun buildDisplaySurahTitle(startSurahNumber: Int, endSurahNumber: Int): String {
        val startName = QuranRangeParser.surahDisplayNames[startSurahNumber] ?: "سورة ($startSurahNumber)"
        if (startSurahNumber == endSurahNumber) return startName
        val endName = QuranRangeParser.surahDisplayNames[endSurahNumber] ?: "سورة ($endSurahNumber)"
        return "من $startName إلى $endName"
    }

    /**
     * يحسب وزن الآية بالأسطر داخل مصحف المدينة (15 سطراً) انطلاقاً من نصها القرآني.
     */
    fun estimateAyahLineWeight(ayah: QuranAyahItem, surahNumber: Int): Double {
        val rawText = if (ayah.numberInSurah == 1 && surahNumber != 1 && surahNumber != 9) {
            QuranVersesRepository.stripLeadingBasmala(ayah.text)
        } else {
            ayah.text
        }
        val stripped = rawText
            .replace(diacriticsRegex, "")
            .replace(Regex("""\s+"""), " ")
            .trim()
        val effectiveChars = stripped.length.toDouble() + AYAH_END_MARKER_CHAR_WEIGHT
        return max(MIN_AYAH_LINE_FRACTION, effectiveChars / AVG_BASE_CHARS_PER_MUSHAF_LINE)
    }

    /**
     * حساب دقيق لنقطة التوقف بناءً على نصوص الآيات الفعلية وأرقام صفحات مصحف المدينة النبوية.
     * يعبر الصفحات والسور المتتالية بسلاسة، ولا يُرجع نقطة توقف فارغة أبداً.
     */
    fun calculateExactStop(
        startSurahNumber: Int,
        startAyahNumber: Int,
        targetLines: Int,
        loadSurah: (Int) -> List<QuranAyahItem>?
    ): ComputedLineStop? {
        val safeLines = clampLines(targetLines)
        val safeStartSurah = startSurahNumber.coerceIn(1, 114)
        val firstSurahAyahs = loadSurah(safeStartSurah)?.takeIf { it.isNotEmpty() } ?: return null

        val clampedStartAyah = startAyahNumber.coerceIn(
            firstSurahAyahs.first().numberInSurah,
            firstSurahAyahs.last().numberInSurah
        )

        var currentSurah = safeStartSurah
        var currentAyahs = firstSurahAyahs
        var accumulatedLines = 0.0

        var startPage = 0
        var lastSurah = safeStartSurah
        var lastAyahItem: QuranAyahItem = firstSurahAyahs.firstOrNull { it.numberInSurah == clampedStartAyah }
            ?: firstSurahAyahs.first()

        // نجمع أوزان الأسطر لكل صفحة متاحة لتحسين الدقة عند توفر رقم الصفحة الفعلي من API
        val pageWeightsCache = mutableMapOf<Pair<Int, Int>, Double>()

        fun computeWeightForAyah(surahNum: Int, surahList: List<QuranAyahItem>, item: QuranAyahItem): Double {
            val baseWeight = estimateAyahLineWeight(item, surahNum)
            if (item.page <= 0) return baseWeight
            // التحقق إن كانت جميع آيات الصفحة ضمن نفس السورة لمعايرة الصفحة إلى 15 سطراً بالضبط
            val pageAyahs = surahList.filter { it.page == item.page }
            val hasBeforeOnPrevPage = surahList.any { it.page > 0 && it.page < item.page }
            val hasAfterOnNextPage = surahList.any { it.page > 0 && it.page > item.page }
            if (hasBeforeOnPrevPage && hasAfterOnNextPage && pageAyahs.size >= 2) {
                val totalRawWeight = pageWeightsCache.getOrPut(surahNum to item.page) {
                    pageAyahs.sumOf { estimateAyahLineWeight(it, surahNum) }.coerceAtLeast(1.0)
                }
                // معايرة دقيقة: هذه الصفحة كاملة داخل هذه السورة وتساوي 15 سطراً في مصحف المدينة
                return (baseWeight / totalRawWeight) * LINES_PER_MADINAH_PAGE
            }
            return baseWeight
        }

        // الهامش التراكمي المطلوب للوصول إلى عدد الأسطر المستهدف مع ضمان احتواء آية البداية دائماً
        val targetThreshold = safeLines.toDouble() - 0.18
        var reachedTarget = false

        while (currentSurah <= 114 && !reachedTarget) {
            val firstIdx = if (currentSurah == safeStartSurah) {
                currentAyahs.indexOfFirst { it.numberInSurah >= clampedStartAyah }.coerceAtLeast(0)
            } else {
                // عند الانتقال لسورة تالية: عنوان السورة (سطران) + البسملة (سطر واحد لغير التوبة)
                accumulatedLines += SURAH_HEADER_LINES
                if (currentSurah != 9) {
                    accumulatedLines += BASMALA_LINE
                }
                0
            }

            for (idx in firstIdx until currentAyahs.size) {
                val item = currentAyahs[idx]
                val weight = computeWeightForAyah(currentSurah, currentAyahs, item)

                if (startPage == 0) {
                    startPage = if (item.page > 0) item.page else estimateMushafPage(currentSurah, item.numberInSurah)
                }

                // إن تجاوزنا الحد بكثير بعد آية البداية، نتوقف عند الآية السابقة إن كانت أقرب للهدف
                val isFirstAyahOverall = currentSurah == safeStartSurah && idx == firstIdx
                if (!isFirstAyahOverall && accumulatedLines >= targetThreshold) {
                    reachedTarget = true
                    break
                }

                lastSurah = currentSurah
                lastAyahItem = item
                accumulatedLines += weight

                if (accumulatedLines >= targetThreshold) {
                    reachedTarget = true
                    break
                }
            }

            if (!reachedTarget) {
                if (currentSurah >= 114) break
                val nextSurah = currentSurah + 1
                val nextAyahs = loadSurah(nextSurah)?.takeIf { it.isNotEmpty() } ?: break
                currentSurah = nextSurah
                currentAyahs = nextAyahs
            }
        }

        val resolvedStartPage = if (startPage > 0) {
            startPage
        } else {
            estimateMushafPage(safeStartSurah, clampedStartAyah)
        }
        val resolvedEndPage = if (lastAyahItem.page > 0) {
            lastAyahItem.page
        } else {
            estimateMushafPage(lastSurah, lastAyahItem.numberInSurah)
        }.coerceAtLeast(resolvedStartPage)

        val startSurahName = QuranRangeParser.surahDisplayNames[safeStartSurah] ?: "سورة ($safeStartSurah)"
        val endSurahName = QuranRangeParser.surahDisplayNames[lastSurah] ?: "سورة ($lastSurah)"
        val cleanedEndText = if (lastAyahItem.numberInSurah == 1 && lastSurah != 1 && lastSurah != 9) {
            QuranVersesRepository.stripLeadingBasmala(lastAyahItem.text)
        } else {
            lastAyahItem.text
        }.trim()

        val range = QuranPassageRange(
            startSurahNumber = safeStartSurah,
            startSurahName = startSurahName,
            startAyah = clampedStartAyah,
            endSurahNumber = lastSurah,
            endSurahName = endSurahName,
            endAyah = lastAyahItem.numberInSurah
        )

        return ComputedLineStop(
            range = range,
            lineCount = safeLines,
            startPage = resolvedStartPage,
            endPage = resolvedEndPage,
            stopLabel = buildStopLabel(safeStartSurah, lastSurah, lastAyahItem.numberInSurah, resolvedEndPage),
            stopText = cleanedEndText,
            displaySurahTitle = buildDisplaySurahTitle(safeStartSurah, lastSurah),
            pageBadge = formatPageBadge(resolvedStartPage, resolvedEndPage),
            isExactFromVerses = true
        )
    }

    /**
     * تقدير فوري متزامن لنقطة التوقف (بدون انتظار الشبكة) استناداً إلى النطاق الأصلي للسؤال (6 أسطر)
     * وجدول عدد آيات وصفحات مصحف المدينة (15 سطراً/صفحة).
     */
    fun estimateOfflineStop(
        baseQuestion: QuranQuestion,
        targetLines: Int
    ): ComputedLineStop {
        val safeLines = clampLines(targetLines)
        val baseRange = QuranRangeParser.parse(baseQuestion)

        if (baseRange == null) {
            return ComputedLineStop(
                range = QuranPassageRange(67, baseQuestion.baseSurahTitle, 1, 67, baseQuestion.baseSurahTitle, 1),
                lineCount = safeLines,
                startPage = 0,
                endPage = 0,
                stopLabel = baseQuestion.baseToLabel,
                stopText = baseQuestion.baseToText,
                displaySurahTitle = baseQuestion.baseSurahTitle,
                pageBadge = "",
                isExactFromVerses = false
            )
        }

        val startPage = estimateMushafPage(baseRange.startSurahNumber, baseRange.startAyah)

        // إذا اختار المعلم نفس عدد الأسطر الأصلي المعتمد في البنك (6 أسطر)، نحتفظ بنهاية البنك الأصلية مع إضافة رقم الصفحة
        if (safeLines == BASELINE_QUESTION_LINES) {
            val endPage = estimateMushafPage(baseRange.endSurahNumber, baseRange.endAyah)
                .coerceAtLeast(startPage)
            return ComputedLineStop(
                range = baseRange,
                lineCount = safeLines,
                startPage = startPage,
                endPage = endPage,
                stopLabel = buildStopLabel(
                    baseRange.startSurahNumber,
                    baseRange.endSurahNumber,
                    baseRange.endAyah,
                    endPage
                ),
                stopText = baseQuestion.baseToText,
                displaySurahTitle = buildDisplaySurahTitle(baseRange.startSurahNumber, baseRange.endSurahNumber),
                pageBadge = formatPageBadge(startPage, endPage),
                isExactFromVerses = false
            )
        }

        // حساب عدد الآيات الكلي في النطاق الأصلي (الذي يمثل 6 أسطر)
        val baseAyahSpan = countAyahsInclusive(baseRange).coerceAtLeast(1)
        val ayahsPerLine = (baseAyahSpan.toDouble() / BASELINE_QUESTION_LINES.toDouble()).coerceAtLeast(0.45)

        // نضمن زيادة رتيبة متناسقة (1..15) مع بقاء سطر واحد >= 1 آية
        val targetAyahSpan = max(1, ceil(ayahsPerLine * safeLines).toInt())

        val (endSurah, endAyah) = advanceByAyahCount(
            startSurah = baseRange.startSurahNumber,
            startAyah = baseRange.startAyah,
            totalAyahsInclusive = targetAyahSpan
        )

        val endPage = estimateMushafPage(endSurah, endAyah).coerceAtLeast(startPage)
        val startSurahName = QuranRangeParser.surahDisplayNames[baseRange.startSurahNumber] ?: baseRange.startSurahName
        val endSurahName = QuranRangeParser.surahDisplayNames[endSurah] ?: baseRange.endSurahName

        val updatedRange = QuranPassageRange(
            startSurahNumber = baseRange.startSurahNumber,
            startSurahName = startSurahName,
            startAyah = baseRange.startAyah,
            endSurahNumber = endSurah,
            endSurahName = endSurahName,
            endAyah = endAyah
        )

        val matchesOriginalEnd = endSurah == baseRange.endSurahNumber && endAyah == baseRange.endAyah
        val fallbackStopText = if (matchesOriginalEnd) {
            baseQuestion.baseToText
        } else {
            val ayahArabic = QuranRangeParser.toArabicIndicDigits(endAyah)
            "نهاية المقطع المقترح عند $endSurahName الآية ($ayahArabic) — مقدار ${formatLinesArabic(safeLines)}"
        }

        return ComputedLineStop(
            range = updatedRange,
            lineCount = safeLines,
            startPage = startPage,
            endPage = endPage,
            stopLabel = buildStopLabel(baseRange.startSurahNumber, endSurah, endAyah, endPage),
            stopText = fallbackStopText,
            displaySurahTitle = buildDisplaySurahTitle(baseRange.startSurahNumber, endSurah),
            pageBadge = formatPageBadge(startPage, endPage),
            isExactFromVerses = false
        )
    }

    /**
     * يحسب إجمالي عدد الآيات الشامل من البداية إلى النهاية (يدعم تعدد السور).
     */
    fun countAyahsInclusive(range: QuranPassageRange): Int {
        if (range.startSurahNumber == range.endSurahNumber) {
            return (range.endAyah - range.startAyah + 1).coerceAtLeast(1)
        }
        var total = 0
        for (s in range.startSurahNumber..range.endSurahNumber) {
            val maxAyah = surahAyahCounts[s] ?: 1
            total += when (s) {
                range.startSurahNumber -> (maxAyah - range.startAyah + 1).coerceAtLeast(1)
                range.endSurahNumber -> range.endAyah.coerceIn(1, maxAyah)
                else -> maxAyah
            }
        }
        return total.coerceAtLeast(1)
    }

    /**
     * يتقدم من (startSurah, startAyah) بمقدار totalAyahsInclusive آية شاملة (1 = نفس آية البداية)
     * عبر حدود السور تلقائياً حتى نهاية سورة الناس (114:6).
     */
    fun advanceByAyahCount(
        startSurah: Int,
        startAyah: Int,
        totalAyahsInclusive: Int
    ): Pair<Int, Int> {
        var surah = startSurah.coerceIn(1, 114)
        var maxInSurah = surahAyahCounts[surah] ?: 1
        var ayah = startAyah.coerceIn(1, maxInSurah)
        var remaining = (totalAyahsInclusive - 1).coerceAtLeast(0)

        while (remaining > 0) {
            val leftInCurrentSurah = maxInSurah - ayah
            if (remaining <= leftInCurrentSurah) {
                ayah += remaining
                remaining = 0
            } else {
                remaining -= (leftInCurrentSurah + 1)
                if (surah >= 114) {
                    ayah = maxInSurah
                    break
                }
                surah += 1
                maxInSurah = surahAyahCounts[surah] ?: 1
                ayah = 1
            }
        }
        return surah to ayah
    }
}
