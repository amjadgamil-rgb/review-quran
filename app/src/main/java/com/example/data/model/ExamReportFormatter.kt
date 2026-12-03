package com.example.data.model

import com.example.data.bank.QuranQuestionBank
import com.example.data.local.StudentExamResultEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ExamReportFormatter {

    const val MAX_ALLOWED_ERRORS = 3
    const val MAX_QUESTION_SCORE = 10
    private const val RECORD_SEPARATOR = "\u001E"
    private const val FIELD_SEPARATOR = "\u001F"
    private const val DIVIDER_LINE = "━━━━━━━━━━"

    /**
     * حساب الدرجة المستحقة لكل سؤال من 10:
     * يبدأ السؤال بـ 10 درجات، يُخصم درجتان لكل خطأ حفظ ودرجة واحدة لكل خطأ تجويد.
     */
    fun calculateQuestionScore(evaluation: QuestionEvaluation): Int {
        val deduction = (evaluation.memorizationErrors * 2) + evaluation.tajweedErrors
        return (MAX_QUESTION_SCORE - deduction).coerceIn(0, MAX_QUESTION_SCORE)
    }

    fun buildVerseExcerpt(fromText: String, maxWords: Int = 4): String {
        val cleaned = fromText
            .replace("\n", " ")
            .replace(Regex("\\s+"), " ")
            .trim()
        if (cleaned.isEmpty()) return ""
        val words = cleaned.split(" ")
        return if (words.size <= maxWords) {
            cleaned
        } else {
            words.take(maxWords).joinToString(" ") + "..."
        }
    }

    fun initialEvaluationsFor(model: GeneratedExamModel): List<QuestionEvaluation> {
        return model.questions.mapIndexed { idx, q ->
            QuestionEvaluation(
                questionOrder = if (q.questionOrder > 0) q.questionOrder else idx + 1,
                questionTitle = q.questionTitle,
                surahTitle = q.surahTitle,
                verseExcerpt = buildVerseExcerpt(q.fromText),
                memorizationErrors = 0,
                tajweedErrors = 0,
                note = "",
                lineCount = q.lineCount,
                stopSummary = q.toLabel
            )
        }
    }

    fun encodeEvaluations(evaluations: List<QuestionEvaluation>): String {
        if (evaluations.isEmpty()) return ""
        return evaluations.joinToString(RECORD_SEPARATOR) { e ->
            listOf(
                e.questionOrder.toString(),
                sanitizeField(e.questionTitle),
                sanitizeField(e.surahTitle),
                sanitizeField(e.verseExcerpt),
                e.memorizationErrors.toString(),
                e.tajweedErrors.toString(),
                sanitizeField(e.note.trim()),
                e.lineCount.toString(),
                sanitizeField(e.stopSummary.trim())
            ).joinToString(FIELD_SEPARATOR)
        }
    }

    fun decodeEvaluations(encoded: String): List<QuestionEvaluation> {
        if (encoded.isBlank()) return emptyList()
        return encoded.split(RECORD_SEPARATOR).mapNotNull { record ->
            val parts = record.split(FIELD_SEPARATOR)
            if (parts.size < 6) return@mapNotNull null
            val order = parts[0].toIntOrNull() ?: return@mapNotNull null
            val title = parts[1]
            val surah = parts[2]
            val excerpt = parts[3]
            val mem = parts[4].toIntOrNull() ?: 0
            val taj = parts[5].toIntOrNull() ?: 0
            val note = parts.getOrElse(6) { "" }
            val lineCount = parts.getOrElse(7) { "" }.toIntOrNull()
                ?.coerceIn(
                    com.example.data.repository.MushafLineCalculator.MIN_LINES,
                    com.example.data.repository.MushafLineCalculator.MAX_LINES
                )
                ?: com.example.data.repository.MushafLineCalculator.DEFAULT_LINES
            val stopSummary = parts.getOrElse(8) { "" }
            QuestionEvaluation(
                questionOrder = order,
                questionTitle = title,
                surahTitle = surah,
                verseExcerpt = excerpt,
                memorizationErrors = mem.coerceAtLeast(0),
                tajweedErrors = taj.coerceAtLeast(0),
                note = note,
                lineCount = lineCount,
                stopSummary = stopSummary
            )
        }
    }

    private fun sanitizeField(value: String): String {
        return value
            .replace(RECORD_SEPARATOR, " ")
            .replace(FIELD_SEPARATOR, " ")
            .replace("\r", " ")
            .replace("\n", " ")
            .trim()
    }

    fun resolveModelDisplayTitle(result: StudentExamResultEntity): String {
        return result.modelTitle.ifBlank {
            QuranQuestionBank.getModelArabicTitle(result.modelNumber)
        }
    }

    fun formatDateForReport(timestamp: Long): String {
        val sdf = SimpleDateFormat("yyyy/MM/dd - hh:mm a", Locale.US)
        return sdf.format(Date(timestamp))
            .replace("AM", "ص")
            .replace("PM", "م")
    }

    fun formatSingleQuestionReportLine(evaluation: QuestionEvaluation): String {
        val ref = evaluation.displayReference.ifBlank { evaluation.surahTitle }
        val score = calculateQuestionScore(evaluation)
        val cleanNote = evaluation.note.trim()
        val cleanStop = evaluation.stopSummary.trim()
        val linesText = com.example.data.repository.MushafLineCalculator.formatLinesArabic(evaluation.lineCount)
        return buildString {
            append("• السؤال ${evaluation.questionOrder} ($ref): ")
            if (!evaluation.hasErrors) {
                append("مكتمل بدون أخطاء ✅ | الدرجة: $score/$MAX_QUESTION_SCORE")
            } else {
                append("حفظ (${evaluation.memorizationErrors})، تجويد (${evaluation.tajweedErrors}) | الدرجة: $score/$MAX_QUESTION_SCORE")
            }
            if (cleanStop.isNotEmpty()) {
                append(" | $linesText ($cleanStop)")
            }
            if (cleanNote.isNotEmpty()) {
                append(" — تنبيه: $cleanNote")
            }
        }
    }

    fun formatSingleQuestionErrorLine(evaluation: QuestionEvaluation): String {
        return formatSingleQuestionReportLine(evaluation)
    }

    /**
     * بطاقة نتيجة الاختبار للمشاركة والنسخ (واتساب) متضمنة تفصيل جميع الأسئلة وحالة القراءة والمقدار بالأسطر والدرجة المستحقة لكل سؤال
     */
    fun formatWhatsAppResultCard(
        result: StudentExamResultEntity,
        modelDisplayTitle: String = resolveModelDisplayTitle(result),
        evaluations: List<QuestionEvaluation> = decodeEvaluations(result.questionErrorsJson)
    ): String {
        val statusText = if (result.isPassed) {
            "ناجح ومجتاز للاختبار ✅"
        } else {
            "لم يجتز الاختبار ❌"
        }

        return buildString {
            appendLine("📘 مدرسة عمرو بن العاص - بطاقة نتيجة اختبار")
            appendLine(DIVIDER_LINE)
            appendLine("👤 اسم الطالب: ${result.studentName}")
            appendLine("📖 المقرر: ${result.juzName}")
            appendLine("📋 النموذج: $modelDisplayTitle")
            appendLine("📊 النتيجة: $statusText")
            appendLine()
            appendLine("📌 ملخص الأخطاء:")
            appendLine("• أخطاء الحفظ: ${result.memorizationErrors} من $MAX_ALLOWED_ERRORS")
            append("• أخطاء التجويد: ${result.tajweedErrors} من $MAX_ALLOWED_ERRORS")

            if (evaluations.isNotEmpty()) {
                appendLine()
                appendLine()
                appendLine("📝 تفصيل جميع أسئلة النموذج:")
                evaluations.forEachIndexed { idx, qEval ->
                    append(formatSingleQuestionReportLine(qEval))
                    if (idx < evaluations.lastIndex) {
                        appendLine()
                    }
                }
            }
        }
    }

    fun formatQuestionsBreakdownInline(result: StudentExamResultEntity): String {
        val evaluations = decodeEvaluations(result.questionErrorsJson)
        if (evaluations.isEmpty()) {
            return if (result.memorizationErrors == 0 && result.tajweedErrors == 0) {
                "لا توجد أخطاء في أي سؤال"
            } else {
                "إجمالي الأخطاء: حفظ (${result.memorizationErrors})، تجويد (${result.tajweedErrors})"
            }
        }
        return evaluations.joinToString(" | ") { e ->
            val ref = e.displayReference.ifBlank { e.surahTitle }
            val linesText = com.example.data.repository.MushafLineCalculator.formatLinesArabic(e.lineCount)
            val stopPart = if (e.stopSummary.isNotBlank()) " [$linesText - ${e.stopSummary.trim()}]" else ""
            val notePart = if (e.note.isNotBlank()) " — ${e.note.trim()}" else ""
            if (!e.hasErrors) {
                "السؤال ${e.questionOrder} ($ref)$stopPart: مكتمل بدون أخطاء$notePart"
            } else {
                "السؤال ${e.questionOrder} ($ref)$stopPart: حفظ (${e.memorizationErrors})، تجويد (${e.tajweedErrors})$notePart"
            }
        }
    }

    /**
     * تصدير السجل الكامل نصياً بالأعمدة المعتمدة فقط (بدون درجة أو نسبة مئوية أو تطور مستوى)
     */
    fun formatFullHistoryTextReport(results: List<StudentExamResultEntity>): String {
        val passedCount = results.count { it.isPassed }
        val notPassedCount = results.size - passedCount
        return buildString {
            appendLine("📘 مدرسة عمرو بن العاص - سجل نتائج الاختبارات")
            appendLine(DIVIDER_LINE)
            appendLine("إجمالي المختبرين: ${results.size} | المجتازون: $passedCount | غير المجتازين: $notPassedCount")
            appendLine(DIVIDER_LINE)

            results.forEachIndexed { idx, item ->
                val statusLabel = if (item.isPassed) "ناجح ومجتاز ✅" else "لم يجتز ❌"
                val modelTitle = resolveModelDisplayTitle(item)
                val breakdown = formatQuestionsBreakdownInline(item)
                appendLine("${idx + 1}. اسم الطالب: ${item.studentName}")
                appendLine("   • المقرر: ${item.juzName}")
                appendLine("   • النموذج: $modelTitle")
                appendLine("   • التاريخ: ${formatDateForReport(item.timestamp)}")
                appendLine("   • النتيجة: $statusLabel")
                appendLine("   • أخطاء الحفظ: ${item.memorizationErrors} من $MAX_ALLOWED_ERRORS")
                appendLine("   • أخطاء التجويد: ${item.tajweedErrors} من $MAX_ALLOWED_ERRORS")
                appendLine("   • تفصيل أخطاء كل سؤال: $breakdown")
                if (idx < results.lastIndex) {
                    appendLine(DIVIDER_LINE)
                }
            }
        }
    }

    /**
     * تصدير السجل الكامل بصيغة CSV (متوافقة مع Excel وUTF-8) بالأعمدة الثمانية المعتمدة فقط
     */
    fun formatFullHistoryCsv(results: List<StudentExamResultEntity>): String {
        fun csvCell(raw: String): String {
            val escaped = raw.replace("\"", "\"\"")
            return "\"$escaped\""
        }

        val header = listOf(
            "اسم الطالب",
            "المقرر",
            "النموذج",
            "التاريخ",
            "النتيجة",
            "أخطاء الحفظ",
            "أخطاء التجويد",
            "تفصيل أخطاء كل سؤال"
        ).joinToString(",") { csvCell(it) }

        return buildString {
            append("\uFEFF") // UTF-8 BOM for Arabic Excel compatibility
            appendLine(header)
            results.forEach { item ->
                val statusLabel = if (item.isPassed) "ناجح ومجتاز" else "لم يجتز"
                val row = listOf(
                    item.studentName,
                    item.juzName,
                    resolveModelDisplayTitle(item),
                    formatDateForReport(item.timestamp),
                    statusLabel,
                    "${item.memorizationErrors} من $MAX_ALLOWED_ERRORS",
                    "${item.tajweedErrors} من $MAX_ALLOWED_ERRORS",
                    formatQuestionsBreakdownInline(item)
                ).joinToString(",") { csvCell(it) }
                appendLine(row)
            }
        }
    }
}
