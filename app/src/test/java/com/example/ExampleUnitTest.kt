package com.example

import com.example.data.bank.QuranQuestionBank
import com.example.data.local.StudentExamResultEntity
import com.example.data.model.ExamReportFormatter
import com.example.data.model.QuestionEvaluation
import com.example.data.repository.QuranRangeParser
import com.example.data.repository.QuranVersesRepository
import com.example.ui.components.formatCountdownArabic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun countdownTimerFormatsArabicDigitsCorrectly() {
        assertEquals("١٠:٠٠", formatCountdownArabic(600))
        assertEquals("٠٥:٠٩", formatCountdownArabic(309))
        assertEquals("٠٠:٠٠", formatCountdownArabic(0))
    }

    @Test
    fun allSixTracksHaveExactExpectedModelCountsWithThreeQuestionsEach() {
        QuranQuestionBank.resetRotationState()
        assertEquals(6, QuranQuestionBank.allJuzInfo.size)
        assertEquals(117, QuranQuestionBank.totalApprovedModelsCount)

        val expectedTracks = listOf(
            QuranQuestionBank.TRACK_JUZ_29_AND_30 to 13,
            QuranQuestionBank.TRACK_JUZ_27_AND_28 to 15,
            QuranQuestionBank.TRACK_JUZ_25_AND_26 to 29,
            QuranQuestionBank.TRACK_JUZ_30_ONLY to 13,
            QuranQuestionBank.TRACK_JUZ_29_ONLY to 15,
            QuranQuestionBank.TRACK_JUZ_28_ONLY to 32
        )

        val twoJuzTracks = QuranQuestionBank.allJuzInfo.filter { it.categoryId == com.example.data.model.JuzInfo.CATEGORY_TWO_JUZ }
        val singleJuzTracks = QuranQuestionBank.allJuzInfo.filter { it.categoryId == com.example.data.model.JuzInfo.CATEGORY_SINGLE_JUZ }
        assertEquals(3, twoJuzTracks.size)
        assertEquals(3, singleJuzTracks.size)
        assertTrue(twoJuzTracks.any { it.juzNumber == QuranQuestionBank.TRACK_JUZ_25_AND_26 })
        assertTrue(singleJuzTracks.any { it.juzNumber == QuranQuestionBank.TRACK_JUZ_28_ONLY })

        for ((track, expectedCount) in expectedTracks) {
            QuranQuestionBank.resetRotationState(track)
            assertEquals(expectedCount, QuranQuestionBank.getTotalModelsForTrack(track))
            for (modelNumber in 1..expectedCount) {
                val model = QuranQuestionBank.generateModelQuestions(
                    juzNumber = track,
                    modelNumber = modelNumber,
                    selectionCountBefore = 0
                )
                assertEquals(3, model.questions.size)
                assertEquals("السؤال الأول", model.questions[0].questionTitle)
                assertEquals("السؤال الثاني", model.questions[1].questionTitle)
                assertEquals("السؤال الثالث", model.questions[2].questionTitle)
                assertTrue(model.questions.all { it.surahTitle.isNotBlank() && it.fromText.isNotBlank() && it.toText.isNotBlank() })
            }
        }
    }

    @Test
    fun arabicModelOrdinalsCoverModelsOneThroughThirtyTwoWithoutNumericFallback() {
        assertEquals("النموذج الأول", QuranQuestionBank.getModelArabicTitle(1))
        assertEquals("النموذج السادس عشر", QuranQuestionBank.getModelArabicTitle(16))
        assertEquals("النموذج التاسع والعشرون", QuranQuestionBank.getModelArabicTitle(29))
        assertEquals("النموذج الثاني والثلاثون", QuranQuestionBank.getModelArabicTitle(32))
        for (modelNumber in 1..32) {
            val title = QuranQuestionBank.getModelArabicTitle(modelNumber)
            assertTrue("Expected proper Arabic ordinal for $modelNumber, got $title", title.startsWith("النموذج "))
            assertFalse("Expected non-numeric ordinal for $modelNumber, got $title", title.any { it.isDigit() })
        }
    }

    @Test
    fun clickingSameModelButtonRepeatedlyRotatesAndNeverRepeatsQuestionsConsecutively() {
        val expectedTracks = listOf(
            QuranQuestionBank.TRACK_JUZ_29_AND_30 to 13,
            QuranQuestionBank.TRACK_JUZ_27_AND_28 to 15,
            QuranQuestionBank.TRACK_JUZ_25_AND_26 to 29,
            QuranQuestionBank.TRACK_JUZ_30_ONLY to 13,
            QuranQuestionBank.TRACK_JUZ_29_ONLY to 15,
            QuranQuestionBank.TRACK_JUZ_28_ONLY to 32
        )

        for ((track, totalModels) in expectedTracks) {
            QuranQuestionBank.resetRotationState(track)

            val seenSetIdsInFirstCycle = mutableSetOf<Int>()
            var previousSetId = -1

            for (clickCount in 0 until totalModels) {
                val generated = QuranQuestionBank.generateModelQuestions(
                    juzNumber = track,
                    modelNumber = 1,
                    selectionCountBefore = clickCount
                )
                assertEquals(1, generated.modelNumber)
                assertEquals("النموذج الأول", generated.modelArabicTitle)
                assertNotEquals(
                    "Clicking button 1 again must not show the same question set",
                    previousSetId,
                    generated.questionSetId
                )

                val currentMappedOnButton1AfterExam = QuranQuestionBank.getCurrentMappedSetId(track, 1)
                assertNotEquals(
                    "After selecting button 1, its used question set must be shifted away from button 1",
                    generated.questionSetId,
                    currentMappedOnButton1AfterExam
                )

                seenSetIdsInFirstCycle.add(generated.questionSetId)
                previousSetId = generated.questionSetId
            }

            assertEquals(totalModels, seenSetIdsInFirstCycle.size)
        }
    }

    @Test
    fun questionEvaluationsEncodeAndDecodeRoundTripPreservesErrorsAndNotes() {
        val evaluations = listOf(
            QuestionEvaluation(
                questionOrder = 1,
                questionTitle = "السؤال الأول",
                surahTitle = "سورة الطور",
                verseExcerpt = "أَمْ خُلِقُوا مِنْ غَيْرِ...",
                memorizationErrors = 1,
                tajweedErrors = 0,
                note = "تردد في نهاية الآية"
            ),
            QuestionEvaluation(
                questionOrder = 2,
                questionTitle = "السؤال الثاني",
                surahTitle = "سورة الواقعة",
                verseExcerpt = "ثُلَّةٌ مِنَ الْأَوَّلِينَ",
                memorizationErrors = 0,
                tajweedErrors = 0,
                note = ""
            ),
            QuestionEvaluation(
                questionOrder = 3,
                questionTitle = "السؤال الثالث",
                surahTitle = "سورة الصف",
                verseExcerpt = "كَبُرَ مَقْتًا عِنْدَ اللَّهِ...",
                memorizationErrors = 0,
                tajweedErrors = 2,
                note = "غنة الإخفاء"
            )
        )

        val encoded = ExamReportFormatter.encodeEvaluations(evaluations)
        val decoded = ExamReportFormatter.decodeEvaluations(encoded)

        assertEquals(3, decoded.size)
        assertEquals(evaluations, decoded)
    }

    @Test
    fun calculateQuestionScoreDeductsTwoPerMemorizationAndOnePerTajweed() {
        val clean = QuestionEvaluation(1, "السؤال الأول", "سورة الملك", "تَبَارَكَ...", 0, 0, "")
        val mixed = QuestionEvaluation(2, "السؤال الثاني", "سورة القلم", "ن وَالْقَلَمِ...", 1, 1, "")
        val heavy = QuestionEvaluation(3, "السؤال الثالث", "سورة الحاقة", "الْحَاقَّةُ...", 6, 2, "")

        assertEquals(10, ExamReportFormatter.calculateQuestionScore(clean))
        assertEquals(7, ExamReportFormatter.calculateQuestionScore(mixed))
        assertEquals(0, ExamReportFormatter.calculateQuestionScore(heavy))
    }

    @Test
    fun whatsAppCardIncludesAllTestedQuestionsWithStatusAndPerQuestionScore() {
        val evaluations = listOf(
            QuestionEvaluation(
                questionOrder = 1,
                questionTitle = "السؤال الأول",
                surahTitle = "سورة النبأ",
                verseExcerpt = "عَمَّ يَتَسَاءَلُونَ",
                memorizationErrors = 1,
                tajweedErrors = 1,
                note = "تنبيه في المد"
            ),
            QuestionEvaluation(
                questionOrder = 2,
                questionTitle = "السؤال الثاني",
                surahTitle = "سورة النازعات",
                verseExcerpt = "وَالنَّازِعَاتِ غَرْقًا",
                memorizationErrors = 0,
                tajweedErrors = 0,
                note = ""
            )
        )

        val result = StudentExamResultEntity(
            id = 1,
            studentName = "أحمد محمد",
            juzNumber = QuranQuestionBank.TRACK_JUZ_30_ONLY,
            juzName = "الجزء الثلاثون (عمّ)",
            modelNumber = 1,
            modelTitle = "النموذج الأول",
            memorizationErrors = 1,
            tajweedErrors = 1,
            isPassed = true,
            firstQuestionSummary = "سورة النبأ",
            secondQuestionSummary = "سورة النازعات",
            questionErrorsJson = ExamReportFormatter.encodeEvaluations(evaluations),
            timestamp = 1730000000000L
        )

        val card = ExamReportFormatter.formatWhatsAppResultCard(result)

        assertTrue(card.startsWith("📘 مدرسة عمرو بن العاص - بطاقة نتيجة اختبار\n━━━━━━━━━━\n"))
        assertTrue(card.contains("👤 اسم الطالب: أحمد محمد"))
        assertTrue(card.contains("📖 المقرر: الجزء الثلاثون (عمّ)"))
        assertTrue(card.contains("📋 النموذج: النموذج الأول"))
        assertTrue(card.contains("📊 النتيجة: ناجح ومجتاز للاختبار ✅"))
        assertTrue(card.contains("• أخطاء الحفظ: 1 من 3"))
        assertTrue(card.contains("• أخطاء التجويد: 1 من 3"))
        assertTrue(card.contains("📝 تفصيل جميع أسئلة النموذج:"))
        assertTrue(card.contains("• السؤال 1 (سورة النبأ - عَمَّ يَتَسَاءَلُونَ): حفظ (1)، تجويد (1) | الدرجة: 7/10 — تنبيه: تنبيه في المد"))
        assertTrue(card.contains("• السؤال 2 (سورة النازعات - وَالنَّازِعَاتِ غَرْقًا): مكتمل بدون أخطاء ✅ | الدرجة: 10/10"))
        assertFalse(card.contains("%"))
        assertFalse(card.contains("٪"))
        assertFalse(card.contains("تطور المستوى"))
    }

    @Test
    fun whatsAppCardWithoutErrorsShowsAllCleanQuestionsWithFullScore() {
        val evaluations = listOf(
            QuestionEvaluation(1, "السؤال الأول", "سورة الملك", "تَبَارَكَ الَّذِي بِيَدِهِ...", 0, 0, "")
        )
        val result = StudentExamResultEntity(
            id = 2,
            studentName = "خالد علي",
            juzNumber = QuranQuestionBank.TRACK_JUZ_29_ONLY,
            juzName = "الجزء التاسع والعشرون (تبارك)",
            modelNumber = 2,
            modelTitle = "النموذج الثاني",
            memorizationErrors = 0,
            tajweedErrors = 0,
            isPassed = true,
            firstQuestionSummary = "سورة الملك",
            secondQuestionSummary = "سورة القلم",
            questionErrorsJson = ExamReportFormatter.encodeEvaluations(evaluations),
            timestamp = 1730000000000L
        )

        val card = ExamReportFormatter.formatWhatsAppResultCard(result)

        assertTrue(card.contains("📝 تفصيل جميع أسئلة النموذج:"))
        assertTrue(card.contains("• السؤال 1 (سورة الملك - تَبَارَكَ الَّذِي بِيَدِهِ...): مكتمل بدون أخطاء ✅ | الدرجة: 10/10"))
        assertFalse(card.contains("%"))
    }

    @Test
    fun fullHistoryExportsContainExactEightColumnsAndNoScoreOrPercentage() {
        val evals = listOf(
            QuestionEvaluation(1, "السؤال الأول", "سورة الطور", "أَمْ خُلِقُوا...", 2, 1, "ملاحظة")
        )
        val results = listOf(
            StudentExamResultEntity(
                id = 10,
                studentName = "عمر سالم",
                juzNumber = QuranQuestionBank.TRACK_JUZ_27_AND_28,
                juzName = "الجزء 27 و28",
                modelNumber = 3,
                modelTitle = "النموذج الثالث",
                memorizationErrors = 2,
                tajweedErrors = 1,
                isPassed = true,
                firstQuestionSummary = "سورة الطور",
                secondQuestionSummary = "سورة الواقعة",
                questionErrorsJson = ExamReportFormatter.encodeEvaluations(evals),
                timestamp = 1730000000000L
            )
        )

        val csv = ExamReportFormatter.formatFullHistoryCsv(results)
        assertTrue(csv.startsWith("\uFEFF"))
        val headerLine = csv.removePrefix("\uFEFF").lineSequence().first()
        assertEquals(
            "\"اسم الطالب\",\"المقرر\",\"النموذج\",\"التاريخ\",\"النتيجة\",\"أخطاء الحفظ\",\"أخطاء التجويد\",\"تفصيل أخطاء كل سؤال\"",
            headerLine
        )
        assertFalse(csv.contains("%"))
        assertFalse(csv.contains("٪"))
        assertFalse(csv.contains("الدرجة"))
        assertFalse(csv.contains("تطور المستوى"))

        val textReport = ExamReportFormatter.formatFullHistoryTextReport(results)
        assertTrue(textReport.contains("اسم الطالب: عمر سالم"))
        assertTrue(textReport.contains("تفصيل أخطاء كل سؤال:"))
        assertFalse(textReport.contains("%"))
        assertFalse(textReport.contains("٪"))
        assertFalse(textReport.contains("الدرجة"))
        assertFalse(textReport.contains("تطور المستوى"))
    }

    @Test
    fun all351QuestionsParseToValidSurahAndAyahRanges() {
        val expectedTracks = listOf(
            QuranQuestionBank.TRACK_JUZ_29_AND_30 to 13,
            QuranQuestionBank.TRACK_JUZ_27_AND_28 to 15,
            QuranQuestionBank.TRACK_JUZ_25_AND_26 to 29,
            QuranQuestionBank.TRACK_JUZ_30_ONLY to 13,
            QuranQuestionBank.TRACK_JUZ_29_ONLY to 15,
            QuranQuestionBank.TRACK_JUZ_28_ONLY to 32
        )

        var totalChecked = 0
        for ((track, count) in expectedTracks) {
            QuranQuestionBank.resetRotationState(track)
            for (modelNumber in 1..count) {
                val model = QuranQuestionBank.generateModelQuestions(
                    juzNumber = track,
                    modelNumber = modelNumber,
                    selectionCountBefore = 0
                )
                for (question in model.questions) {
                    val range = QuranRangeParser.parse(question)
                    assertNotNull(
                        "Failed to parse range for ${question.id}: ${question.surahTitle} | ${question.fromLabel} -> ${question.toLabel}",
                        range
                    )
                    val parsed = range!!
                    assertTrue("Invalid start surah for ${question.id}: $parsed", parsed.startSurahNumber in 41..114)
                    assertTrue("Invalid end surah for ${question.id}: $parsed", parsed.endSurahNumber in parsed.startSurahNumber..114)
                    assertTrue("Invalid start ayah for ${question.id}: $parsed", parsed.startAyah >= 1)
                    assertTrue("Invalid end ayah for ${question.id}: $parsed", parsed.endAyah >= 1)
                    if (!parsed.isMultiSurah) {
                        assertTrue(
                            "End ayah must be >= start ayah for ${question.id}: $parsed",
                            parsed.endAyah >= parsed.startAyah
                        )
                    }
                    totalChecked++
                }
            }
        }
        assertEquals(351, totalChecked)
    }

    @Test
    fun stripLeadingBasmalaRemovesPrefixCleanly() {
        assertEquals(
            "تَبَارَكَ الَّذِي بِيَدِهِ الْمُلْكُ",
            QuranVersesRepository.stripLeadingBasmala("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ تَبَارَكَ الَّذِي بِيَدِهِ الْمُلْكُ")
        )
        assertEquals(
            "حم",
            QuranVersesRepository.stripLeadingBasmala("بِسْمِ اللَّهِ الرَّحْمَـٰنِ الرَّحِيمِ حم")
        )
        assertEquals(
            "عَمَّ يَتَسَاءَلُونَ",
            QuranVersesRepository.stripLeadingBasmala("عَمَّ يَتَسَاءَلُونَ")
        )
    }

    @Test
    fun mushafLineCalculatorFormatsArabicLineLabelsAccurately() {
        assertEquals("سطر واحد", com.example.data.repository.MushafLineCalculator.formatLinesArabic(1))
        assertEquals("سطران", com.example.data.repository.MushafLineCalculator.formatLinesArabic(2))
        assertEquals("5 أسطر", com.example.data.repository.MushafLineCalculator.formatLinesArabic(5))
        assertEquals("10 أسطر", com.example.data.repository.MushafLineCalculator.formatLinesArabic(10))
        assertEquals("11 سطراً", com.example.data.repository.MushafLineCalculator.formatLinesArabic(11))
        assertEquals("15 سطراً", com.example.data.repository.MushafLineCalculator.formatLinesArabic(15))
    }

    @Test
    fun mushafLineCalculatorOfflineEstimateScalesMonotonicallyAcrossOneToFifteenLines() {
        QuranQuestionBank.resetRotationState(QuranQuestionBank.TRACK_JUZ_29_ONLY)
        val sampleQuestion = QuranQuestionBank.generateModelQuestions(
            juzNumber = QuranQuestionBank.TRACK_JUZ_29_ONLY,
            modelNumber = 1,
            selectionCountBefore = 0
        ).firstQuestion

        var previousEndPos = -1
        for (lines in 1..15) {
            val stop = com.example.data.repository.MushafLineCalculator.estimateOfflineStop(
                baseQuestion = sampleQuestion.toBaseQuestion(),
                targetLines = lines
            )
            assertEquals(lines, stop.lineCount)
            assertTrue("Stop label must not be blank for $lines lines", stop.stopLabel.isNotBlank())
            assertTrue("Stop text must not be blank for $lines lines", stop.stopText.isNotBlank())
            assertTrue("Page must be in 1..604 for $lines lines", stop.endPage in 1..604)
            assertTrue("End page >= start page", stop.endPage >= stop.startPage)

            val compositeEndPos = stop.range.endSurahNumber * 1000 + stop.range.endAyah
            assertTrue(
                "End position must grow monotonically: prev=$previousEndPos, current=$compositeEndPos at $lines lines",
                compositeEndPos >= previousEndPos
            )
            previousEndPos = compositeEndPos
        }
    }

    @Test
    fun mushafLineCalculatorExactStopHandlesCrossSurahAndEndOfMushafGracefully() {
        val fakeSurahs = mapOf(
            112 to listOf(
                com.example.data.repository.QuranAyahItem(1, "قُلْ هُوَ اللَّهُ أَحَدٌ", 604),
                com.example.data.repository.QuranAyahItem(2, "اللَّهُ الصَّمَدُ", 604),
                com.example.data.repository.QuranAyahItem(3, "لَمْ يَلِدْ وَلَمْ يُولَدْ", 604),
                com.example.data.repository.QuranAyahItem(4, "وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ", 604)
            ),
            113 to listOf(
                com.example.data.repository.QuranAyahItem(1, "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ", 604),
                com.example.data.repository.QuranAyahItem(2, "مِن شَرِّ مَا خَلَقَ", 604),
                com.example.data.repository.QuranAyahItem(3, "وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ", 604),
                com.example.data.repository.QuranAyahItem(4, "وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ", 604),
                com.example.data.repository.QuranAyahItem(5, "وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ", 604)
            ),
            114 to listOf(
                com.example.data.repository.QuranAyahItem(1, "قُلْ أَعُوذُ بِرَبِّ النَّاسِ", 604),
                com.example.data.repository.QuranAyahItem(2, "مَلِكِ النَّاسِ", 604),
                com.example.data.repository.QuranAyahItem(3, "إِلَٰهِ النَّاسِ", 604),
                com.example.data.repository.QuranAyahItem(4, "مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ", 604),
                com.example.data.repository.QuranAyahItem(5, "الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ", 604),
                com.example.data.repository.QuranAyahItem(6, "مِنَ الْجِنَّةِ وَالنَّاسِ", 604)
            )
        )

        val stop10 = com.example.data.repository.MushafLineCalculator.calculateExactStop(
            startSurahNumber = 112,
            startAyahNumber = 1,
            targetLines = 10,
            loadSurah = { fakeSurahs[it] }
        )
        assertNotNull(stop10)
        assertEquals(112, stop10!!.range.startSurahNumber)
        assertTrue("10 lines from Al-Ikhlas must cross into Al-Falaq or An-Nas", stop10.range.endSurahNumber >= 113)
        assertEquals(604, stop10.endPage)
        assertTrue(stop10.stopText.isNotBlank())

        // طلب 15 سطراً من الإخلاص يتوقف بأمان عند نهاية سورة الناس (114:6) دون أخطاء
        val stop15 = com.example.data.repository.MushafLineCalculator.calculateExactStop(
            startSurahNumber = 112,
            startAyahNumber = 1,
            targetLines = 15,
            loadSurah = { fakeSurahs[it] }
        )
        assertNotNull(stop15)
        assertEquals(114, stop15!!.range.endSurahNumber)
        assertEquals(6, stop15.range.endAyah)
        assertEquals("مِنَ الْجِنَّةِ وَالنَّاسِ", stop15.stopText)
    }

    @Test
    fun questionEvaluationsPersistLineCountAndStopSummaryAndAppearInReports() {
        val evaluations = listOf(
            QuestionEvaluation(
                questionOrder = 1,
                questionTitle = "السؤال الأول",
                surahTitle = "سورة الملك",
                verseExcerpt = "تَبَارَكَ الَّذِي بِيَدِهِ...",
                memorizationErrors = 0,
                tajweedErrors = 0,
                note = "",
                lineCount = 7,
                stopSummary = "إلى الآية (١٢) • ص 562"
            )
        )

        val encoded = ExamReportFormatter.encodeEvaluations(evaluations)
        val decoded = ExamReportFormatter.decodeEvaluations(encoded)
        assertEquals(1, decoded.size)
        assertEquals(7, decoded[0].lineCount)
        assertEquals("إلى الآية (١٢) • ص 562", decoded[0].stopSummary)

        val reportLine = ExamReportFormatter.formatSingleQuestionReportLine(decoded[0])
        assertTrue(reportLine.contains("7 أسطر"))
        assertTrue(reportLine.contains("إلى الآية (١٢) • ص 562"))
    }

    @Test
    fun pickReplacementQuestionReturnsFreshApprovedQuestionForSameTrack() {
        QuranQuestionBank.resetRotationState(QuranQuestionBank.TRACK_JUZ_30_ONLY)
        val model = QuranQuestionBank.generateModelQuestions(
            juzNumber = QuranQuestionBank.TRACK_JUZ_30_ONLY,
            modelNumber = 1,
            selectionCountBefore = 0
        )
        val currentIds = model.questions.map { it.id }.toSet()
        val replacement = QuranQuestionBank.pickReplacementQuestion(
            juzNumber = QuranQuestionBank.TRACK_JUZ_30_ONLY,
            questionOrder = 2,
            excludeQuestionIds = currentIds
        )
        assertNotNull(replacement)
        assertFalse("Replacement must not be one of current model questions", replacement!!.id in currentIds)
        assertEquals(2, replacement.questionOrder)
        assertEquals("السؤال الثاني", replacement.questionTitle)
    }
}
