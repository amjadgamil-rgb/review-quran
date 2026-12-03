package com.example.ui.viewmodel

import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.bank.QuranQuestionBank
import com.example.data.local.ModelUsageEntity
import com.example.data.local.StudentExamResultEntity
import com.example.data.model.ExamReportFormatter
import com.example.data.model.GeneratedExamModel
import com.example.data.model.JuzInfo
import com.example.data.model.QuestionEvaluation
import com.example.data.model.QuranQuestion
import com.example.data.repository.ComputedLineStop
import com.example.data.repository.ExamRepository
import com.example.data.repository.MushafLineCalculator
import com.example.data.repository.QuranPassageState
import com.example.data.repository.QuranVersesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface AppScreen {
    data object PreTest : AppScreen
    data object JuzSelection : AppScreen
    data class ModelsSelection(val juzNumber: Int) : AppScreen
    data class ActiveExam(val examModel: GeneratedExamModel) : AppScreen
    data class ExamResult(
        val result: StudentExamResultEntity,
        val examModel: GeneratedExamModel
    ) : AppScreen
    data object StudentHistory : AppScreen
}

data class ExamUiState(
    val currentScreen: AppScreen = AppScreen.PreTest,
    val studentName: String = "",
    val studentNameError: Boolean = false,
    val isDarkMode: Boolean = true,
    val showCountdownTimer: Boolean = true,
    val examDurationMinutes: Int = 20,
    val defaultLinesPerQuestion: Int = MushafLineCalculator.DEFAULT_LINES,
    val questionsCountPerExam: Int = 3,
    val isSoundEnabled: Boolean = true,
    val quranFontScale: Float = 1.0f,
    val showSettingsDialog: Boolean = false,
    val showExitExamConfirmDialog: Boolean = false,
    val selectedJuzNumber: Int = QuranQuestionBank.TRACK_JUZ_29_AND_30,
    val currentQuestionIndex: Int = 0, // 0 -> السؤال الأول, 1 -> السؤال الثاني, 2 -> السؤال الثالث
    val questionEvaluations: List<QuestionEvaluation> = emptyList(),
    val expandedVersesQuestionIds: Set<String> = emptySet(),
    val questionPassages: Map<String, QuranPassageState> = emptyMap(),
    val swappedOutQuestionIds: Set<String> = emptySet()
) {
    val totalMemorizationErrors: Int
        get() = questionEvaluations.sumOf { it.memorizationErrors }

    val totalTajweedErrors: Int
        get() = questionEvaluations.sumOf { it.tajweedErrors }
}

class ExamViewModel(
    private val repository: ExamRepository,
    private val prefs: SharedPreferences? = null,
    private val versesRepository: QuranVersesRepository = QuranVersesRepository()
) : ViewModel() {

    companion object {
        private const val PREF_DARK_MODE = "pref_dark_mode_v2"
        private const val PREF_SHOW_TIMER = "pref_show_countdown_timer"
        private const val PREF_TIMER_MINUTES = "pref_exam_timer_minutes_v2"
        private const val PREF_SOUND_ENABLED = "pref_sound_enabled"
        private const val PREF_QURAN_FONT_SCALE = "pref_quran_font_scale"
        private const val PREF_DEFAULT_LINES_PER_QUESTION = "pref_default_lines_per_question"
        private const val PREF_QUESTIONS_COUNT_PER_EXAM = "pref_questions_count_per_exam"
        const val DEFAULT_EXAM_DURATION_MINUTES = 20
        const val MIN_QUESTIONS_COUNT = 1
        const val MAX_QUESTIONS_COUNT = 3
        const val DEFAULT_QUESTIONS_COUNT = 3
        const val MIN_FONT_SCALE = 0.85f
        const val MAX_FONT_SCALE = 1.50f
        const val FONT_SCALE_STEP = 0.10f
    }

    private val _uiState = MutableStateFlow(
        ExamUiState(
            isDarkMode = prefs?.getBoolean(PREF_DARK_MODE, true) ?: true,
            showCountdownTimer = prefs?.getBoolean(PREF_SHOW_TIMER, true) ?: true,
            examDurationMinutes = prefs?.getInt(PREF_TIMER_MINUTES, DEFAULT_EXAM_DURATION_MINUTES)
                ?: DEFAULT_EXAM_DURATION_MINUTES,
            defaultLinesPerQuestion = MushafLineCalculator.clampLines(
                prefs?.getInt(PREF_DEFAULT_LINES_PER_QUESTION, MushafLineCalculator.DEFAULT_LINES)
                    ?: MushafLineCalculator.DEFAULT_LINES
            ),
            questionsCountPerExam = (prefs?.getInt(PREF_QUESTIONS_COUNT_PER_EXAM, DEFAULT_QUESTIONS_COUNT)
                ?: DEFAULT_QUESTIONS_COUNT).coerceIn(MIN_QUESTIONS_COUNT, MAX_QUESTIONS_COUNT),
            isSoundEnabled = prefs?.getBoolean(PREF_SOUND_ENABLED, true) ?: true,
            quranFontScale = (prefs?.getFloat(PREF_QURAN_FONT_SCALE, 1.0f) ?: 1.0f)
                .coerceIn(MIN_FONT_SCALE, MAX_FONT_SCALE)
        )
    )
    val uiState: StateFlow<ExamUiState> = _uiState.asStateFlow()

    val allModelUsages: StateFlow<List<ModelUsageEntity>> = repository.allModelUsages
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allStudentResults: StateFlow<List<StudentExamResultEntity>> = repository.allStudentResults
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allJuzList: List<JuzInfo> = QuranQuestionBank.allJuzInfo

    fun toggleDarkMode() {
        val next = !_uiState.value.isDarkMode
        prefs?.edit()?.putBoolean(PREF_DARK_MODE, next)?.apply()
        _uiState.update { it.copy(isDarkMode = next) }
    }

    fun setDarkMode(dark: Boolean) {
        prefs?.edit()?.putBoolean(PREF_DARK_MODE, dark)?.apply()
        _uiState.update { it.copy(isDarkMode = dark) }
    }

    fun openSettings() {
        _uiState.update { it.copy(showSettingsDialog = true) }
    }

    fun closeSettings() {
        _uiState.update { it.copy(showSettingsDialog = false) }
    }

    fun setShowCountdownTimer(show: Boolean) {
        prefs?.edit()?.putBoolean(PREF_SHOW_TIMER, show)?.apply()
        _uiState.update { it.copy(showCountdownTimer = show) }
    }

    fun toggleShowCountdownTimer() {
        setShowCountdownTimer(!_uiState.value.showCountdownTimer)
    }

    fun setExamDurationMinutes(minutes: Int) {
        val safeMinutes = minutes.coerceIn(1, 60)
        prefs?.edit()?.putInt(PREF_TIMER_MINUTES, safeMinutes)?.apply()
        _uiState.update { it.copy(examDurationMinutes = safeMinutes) }
    }

    fun setDefaultLinesPerQuestion(lines: Int) {
        val safeLines = MushafLineCalculator.clampLines(lines)
        prefs?.edit()?.putInt(PREF_DEFAULT_LINES_PER_QUESTION, safeLines)?.apply()
        _uiState.update { it.copy(defaultLinesPerQuestion = safeLines) }
    }

    fun setQuestionsCountPerExam(count: Int) {
        val safeCount = count.coerceIn(MIN_QUESTIONS_COUNT, MAX_QUESTIONS_COUNT)
        prefs?.edit()?.putInt(PREF_QUESTIONS_COUNT_PER_EXAM, safeCount)?.apply()
        _uiState.update { it.copy(questionsCountPerExam = safeCount) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        prefs?.edit()?.putBoolean(PREF_SOUND_ENABLED, enabled)?.apply()
        _uiState.update { it.copy(isSoundEnabled = enabled) }
    }

    fun toggleSoundEnabled() {
        setSoundEnabled(!_uiState.value.isSoundEnabled)
    }

    fun increaseQuranFontScale() {
        val next = (_uiState.value.quranFontScale + FONT_SCALE_STEP)
            .coerceIn(MIN_FONT_SCALE, MAX_FONT_SCALE)
        prefs?.edit()?.putFloat(PREF_QURAN_FONT_SCALE, next)?.apply()
        _uiState.update { it.copy(quranFontScale = next) }
    }

    fun decreaseQuranFontScale() {
        val next = (_uiState.value.quranFontScale - FONT_SCALE_STEP)
            .coerceIn(MIN_FONT_SCALE, MAX_FONT_SCALE)
        prefs?.edit()?.putFloat(PREF_QURAN_FONT_SCALE, next)?.apply()
        _uiState.update { it.copy(quranFontScale = next) }
    }

    fun resetQuranFontScale() {
        prefs?.edit()?.putFloat(PREF_QURAN_FONT_SCALE, 1.0f)?.apply()
        _uiState.update { it.copy(quranFontScale = 1.0f) }
    }

    fun onStudentNameChange(newName: String) {
        _uiState.update {
            it.copy(
                studentName = newName,
                studentNameError = false
            )
        }
    }

    fun startNewExamFlow() {
        val trimmed = _uiState.value.studentName.trim()
        if (trimmed.isEmpty()) {
            _uiState.update { it.copy(studentNameError = true) }
            return
        }
        _uiState.update {
            it.copy(
                studentName = trimmed,
                studentNameError = false,
                currentScreen = AppScreen.JuzSelection
            )
        }
    }

    fun openStudentHistory() {
        _uiState.update { it.copy(currentScreen = AppScreen.StudentHistory) }
    }

    fun selectJuz(juzNumber: Int) {
        _uiState.update {
            it.copy(
                selectedJuzNumber = juzNumber,
                currentScreen = AppScreen.ModelsSelection(juzNumber)
            )
        }
    }

    private fun applyStopToQuestion(
        question: QuranQuestion,
        stop: ComputedLineStop
    ): QuranQuestion {
        return question.copy(
            surahTitle = stop.displaySurahTitle,
            toLabel = stop.stopLabel,
            toText = stop.stopText,
            lineCount = stop.lineCount,
            pageBadge = stop.pageBadge
        )
    }

    private fun prepareQuestionForLineCountImmediate(
        question: QuranQuestion,
        targetLines: Int
    ): Pair<QuranQuestion, QuranPassageState?> {
        val safeLines = MushafLineCalculator.clampLines(targetLines)
        val cachedResult = versesRepository.computeFromCacheOnly(question, safeLines)
        if (cachedResult != null) {
            return applyStopToQuestion(question, cachedResult.stop) to cachedResult.passageState
        }
        val offlineStop = MushafLineCalculator.estimateOfflineStop(question.toBaseQuestion(), safeLines)
        return applyStopToQuestion(question, offlineStop) to null
    }

    private fun refineQuestionLinesAsync(
        questionId: String,
        baseQuestion: QuranQuestion,
        targetLines: Int
    ) {
        viewModelScope.launch {
            val computed = versesRepository.computeAndFetchPassageForLines(baseQuestion, targetLines)
                ?: return@launch

            _uiState.update { state ->
                val activeScreen = state.currentScreen as? AppScreen.ActiveExam ?: return@update state
                val idx = activeScreen.examModel.questions.indexOfFirst {
                    it.id == questionId && it.lineCount == targetLines
                }
                if (idx < 0) return@update state

                val updatedQuestions = activeScreen.examModel.questions.toMutableList()
                val refinedQuestion = applyStopToQuestion(updatedQuestions[idx], computed.stop)
                updatedQuestions[idx] = refinedQuestion

                val updatedEvals = state.questionEvaluations.toMutableList()
                if (idx in updatedEvals.indices) {
                    updatedEvals[idx] = updatedEvals[idx].copy(
                        surahTitle = refinedQuestion.surahTitle,
                        lineCount = refinedQuestion.lineCount,
                        stopSummary = refinedQuestion.toLabel
                    )
                }

                state.copy(
                    currentScreen = activeScreen.copy(
                        examModel = activeScreen.examModel.copy(questions = updatedQuestions)
                    ),
                    questionEvaluations = updatedEvals,
                    questionPassages = state.questionPassages + (questionId to computed.passageState)
                )
            }
        }
    }

    fun selectModelAndStartExam(juzNumber: Int, modelNumber: Int) {
        viewModelScope.launch {
            val generatedModel = repository.selectAndPrepareModel(juzNumber, modelNumber)
            val stateSnapshot = _uiState.value
            val desiredCount = stateSnapshot.questionsCountPerExam.coerceIn(
                MIN_QUESTIONS_COUNT,
                generatedModel.questions.size.coerceAtLeast(1)
            )
            val defaultLines = MushafLineCalculator.clampLines(stateSnapshot.defaultLinesPerQuestion)

            val preparedPassages = mutableMapOf<String, QuranPassageState>()
            val preparedQuestions = generatedModel.questions.take(desiredCount).map { rawQ ->
                val (adjusted, cachedPassage) = prepareQuestionForLineCountImmediate(rawQ, defaultLines)
                if (cachedPassage != null) {
                    preparedPassages[adjusted.id] = cachedPassage
                }
                adjusted
            }

            val preparedModel = generatedModel.copy(questions = preparedQuestions)
            val initialEvaluations = ExamReportFormatter.initialEvaluationsFor(preparedModel)

            _uiState.update {
                it.copy(
                    selectedJuzNumber = juzNumber,
                    currentQuestionIndex = 0,
                    showExitExamConfirmDialog = false,
                    questionEvaluations = initialEvaluations,
                    expandedVersesQuestionIds = emptySet(),
                    questionPassages = it.questionPassages + preparedPassages,
                    swappedOutQuestionIds = emptySet(),
                    currentScreen = AppScreen.ActiveExam(preparedModel)
                )
            }

            // تحسين نقاط التوقف وأرقام الصفحات في الخلفية للسور غير المخزنة محلياً بعد
            preparedQuestions.forEach { q ->
                if (q.id !in preparedPassages) {
                    refineQuestionLinesAsync(
                        questionId = q.id,
                        baseQuestion = q.toBaseQuestion(),
                        targetLines = defaultLines
                    )
                }
            }
        }
    }

    /**
     * تعديل عدد الأسطر للسؤال الحالي أثناء الاختبار (1..15 سطراً) بشكل مستقل لكل سؤال،
     * مع الحفاظ التام على آية البداية وإعادة حساب نقطة التوقف المقترحة والنص القرآني المعروض فوراً.
     */
    fun adjustQuestionLineCount(questionIndex: Int, newLines: Int) {
        val safeLines = MushafLineCalculator.clampLines(newLines)
        val currentState = _uiState.value
        val activeScreen = currentState.currentScreen as? AppScreen.ActiveExam ?: return
        if (questionIndex !in activeScreen.examModel.questions.indices) return

        val existingQuestion = activeScreen.examModel.questions[questionIndex]
        if (existingQuestion.lineCount == safeLines) return

        val (updatedQuestion, cachedPassage) = prepareQuestionForLineCountImmediate(
            question = existingQuestion,
            targetLines = safeLines
        )

        val updatedQuestions = activeScreen.examModel.questions.toMutableList()
        updatedQuestions[questionIndex] = updatedQuestion

        val updatedEvals = currentState.questionEvaluations.toMutableList()
        if (questionIndex in updatedEvals.indices) {
            updatedEvals[questionIndex] = updatedEvals[questionIndex].copy(
                surahTitle = updatedQuestion.surahTitle,
                lineCount = safeLines,
                stopSummary = updatedQuestion.toLabel
            )
        }

        val isExpanded = updatedQuestion.id in currentState.expandedVersesQuestionIds
        val updatedPassages = when {
            cachedPassage != null -> currentState.questionPassages + (updatedQuestion.id to cachedPassage)
            isExpanded -> currentState.questionPassages + (updatedQuestion.id to QuranPassageState.Loading)
            else -> currentState.questionPassages - updatedQuestion.id
        }

        _uiState.update { state ->
            state.copy(
                currentScreen = activeScreen.copy(
                    examModel = activeScreen.examModel.copy(questions = updatedQuestions)
                ),
                questionEvaluations = updatedEvals,
                questionPassages = updatedPassages
            )
        }

        if (cachedPassage == null) {
            refineQuestionLinesAsync(
                questionId = updatedQuestion.id,
                baseQuestion = updatedQuestion.toBaseQuestion(),
                targetLines = safeLines
            )
        }
    }

    /**
     * تبديل سؤال واحد بسؤال آخر معتمد من نفس المقرر مع الحفاظ التام على عدد الأسطر المختار لهذا السؤال.
     */
    fun swapQuestion(questionIndex: Int) {
        val currentState = _uiState.value
        val activeScreen = currentState.currentScreen as? AppScreen.ActiveExam ?: return
        if (questionIndex !in activeScreen.examModel.questions.indices) return

        val currentQuestion = activeScreen.examModel.questions[questionIndex]
        val preservedLines = MushafLineCalculator.clampLines(currentQuestion.lineCount)
        val excludeIds = activeScreen.examModel.questions.map { it.id }.toSet() + currentState.swappedOutQuestionIds

        val replacementRaw = QuranQuestionBank.pickReplacementQuestion(
            juzNumber = activeScreen.examModel.juzNumber,
            questionOrder = questionIndex + 1,
            excludeQuestionIds = excludeIds
        ) ?: return

        val (preparedReplacement, cachedPassage) = prepareQuestionForLineCountImmediate(
            question = replacementRaw,
            targetLines = preservedLines
        )

        val updatedQuestions = activeScreen.examModel.questions.toMutableList()
        updatedQuestions[questionIndex] = preparedReplacement

        val updatedEvals = currentState.questionEvaluations.toMutableList()
        if (questionIndex in updatedEvals.indices) {
            updatedEvals[questionIndex] = QuestionEvaluation(
                questionOrder = questionIndex + 1,
                questionTitle = preparedReplacement.questionTitle,
                surahTitle = preparedReplacement.surahTitle,
                verseExcerpt = ExamReportFormatter.buildVerseExcerpt(preparedReplacement.fromText),
                memorizationErrors = 0,
                tajweedErrors = 0,
                note = "",
                lineCount = preservedLines,
                stopSummary = preparedReplacement.toLabel
            )
        }

        val wasExpanded = currentQuestion.id in currentState.expandedVersesQuestionIds
        val updatedExpanded = (currentState.expandedVersesQuestionIds - currentQuestion.id).let { base ->
            if (wasExpanded) base + preparedReplacement.id else base
        }

        val updatedPassages = currentState.questionPassages.toMutableMap().apply {
            if (cachedPassage != null) {
                put(preparedReplacement.id, cachedPassage)
            } else if (wasExpanded) {
                put(preparedReplacement.id, QuranPassageState.Loading)
            }
        }

        _uiState.update { state ->
            state.copy(
                currentScreen = activeScreen.copy(
                    examModel = activeScreen.examModel.copy(questions = updatedQuestions)
                ),
                questionEvaluations = updatedEvals,
                expandedVersesQuestionIds = updatedExpanded,
                questionPassages = updatedPassages,
                swappedOutQuestionIds = state.swappedOutQuestionIds + currentQuestion.id
            )
        }

        if (cachedPassage == null) {
            refineQuestionLinesAsync(
                questionId = preparedReplacement.id,
                baseQuestion = preparedReplacement.toBaseQuestion(),
                targetLines = preservedLines
            )
        }
    }

    fun toggleQuestionVerses(question: QuranQuestion) {
        val currentState = _uiState.value
        val isCurrentlyExpanded = question.id in currentState.expandedVersesQuestionIds

        if (isCurrentlyExpanded) {
            _uiState.update { state ->
                state.copy(expandedVersesQuestionIds = state.expandedVersesQuestionIds - question.id)
            }
            return
        }

        val existingPassage = currentState.questionPassages[question.id]
        val needsFetch = existingPassage == null ||
            existingPassage is QuranPassageState.Idle ||
            existingPassage is QuranPassageState.Error

        _uiState.update { state ->
            state.copy(
                expandedVersesQuestionIds = state.expandedVersesQuestionIds + question.id,
                questionPassages = if (needsFetch) {
                    state.questionPassages + (question.id to QuranPassageState.Loading)
                } else {
                    state.questionPassages
                }
            )
        }

        if (needsFetch) {
            loadPassageForQuestion(question)
        }
    }

    fun retryLoadQuestionVerses(question: QuranQuestion) {
        _uiState.update { state ->
            state.copy(
                expandedVersesQuestionIds = state.expandedVersesQuestionIds + question.id,
                questionPassages = state.questionPassages + (question.id to QuranPassageState.Loading)
            )
        }
        loadPassageForQuestion(question)
    }

    private fun loadPassageForQuestion(question: QuranQuestion) {
        viewModelScope.launch {
            val computed = versesRepository.computeAndFetchPassageForLines(question, question.lineCount)
            if (computed != null) {
                _uiState.update { state ->
                    val activeScreen = state.currentScreen as? AppScreen.ActiveExam
                    if (activeScreen != null) {
                        val idx = activeScreen.examModel.questions.indexOfFirst {
                            it.id == question.id && it.lineCount == question.lineCount
                        }
                        if (idx >= 0) {
                            val updatedQuestions = activeScreen.examModel.questions.toMutableList()
                            val refined = applyStopToQuestion(updatedQuestions[idx], computed.stop)
                            updatedQuestions[idx] = refined
                            val updatedEvals = state.questionEvaluations.toMutableList()
                            if (idx in updatedEvals.indices) {
                                updatedEvals[idx] = updatedEvals[idx].copy(
                                    surahTitle = refined.surahTitle,
                                    lineCount = refined.lineCount,
                                    stopSummary = refined.toLabel
                                )
                            }
                            return@update state.copy(
                                currentScreen = activeScreen.copy(
                                    examModel = activeScreen.examModel.copy(questions = updatedQuestions)
                                ),
                                questionEvaluations = updatedEvals,
                                questionPassages = state.questionPassages + (question.id to computed.passageState)
                            )
                        }
                    }
                    state.copy(questionPassages = state.questionPassages + (question.id to computed.passageState))
                }
            } else {
                val resultState = versesRepository.fetchPassageForQuestion(question)
                _uiState.update { state ->
                    state.copy(questionPassages = state.questionPassages + (question.id to resultState))
                }
            }
        }
    }

    fun setQuestionIndex(index: Int) {
        val maxIdx = (_uiState.value.questionEvaluations.size - 1).coerceAtLeast(0)
        _uiState.update {
            it.copy(currentQuestionIndex = index.coerceIn(0, maxIdx))
        }
    }

    fun incrementMemorizationError(questionIndex: Int) {
        updateEvaluationAt(questionIndex) { eval ->
            eval.copy(memorizationErrors = eval.memorizationErrors + 1)
        }
    }

    fun decrementMemorizationError(questionIndex: Int) {
        updateEvaluationAt(questionIndex) { eval ->
            eval.copy(memorizationErrors = (eval.memorizationErrors - 1).coerceAtLeast(0))
        }
    }

    fun incrementTajweedError(questionIndex: Int) {
        updateEvaluationAt(questionIndex) { eval ->
            eval.copy(tajweedErrors = eval.tajweedErrors + 1)
        }
    }

    fun decrementTajweedError(questionIndex: Int) {
        updateEvaluationAt(questionIndex) { eval ->
            eval.copy(tajweedErrors = (eval.tajweedErrors - 1).coerceAtLeast(0))
        }
    }

    fun updateQuestionNote(questionIndex: Int, note: String) {
        updateEvaluationAt(questionIndex) { eval ->
            eval.copy(note = note)
        }
    }

    private fun updateEvaluationAt(
        questionIndex: Int,
        transform: (QuestionEvaluation) -> QuestionEvaluation
    ) {
        _uiState.update { state ->
            if (questionIndex !in state.questionEvaluations.indices) return@update state
            val updatedList = state.questionEvaluations.toMutableList()
            updatedList[questionIndex] = transform(updatedList[questionIndex])
            state.copy(questionEvaluations = updatedList)
        }
    }

    fun submitExamResult(examModel: GeneratedExamModel) {
        val state = _uiState.value
        val evaluations = state.questionEvaluations.ifEmpty {
            ExamReportFormatter.initialEvaluationsFor(examModel)
        }
        val memErrors = evaluations.sumOf { it.memorizationErrors }
        val tajErrors = evaluations.sumOf { it.tajweedErrors }
        val isPassed = memErrors <= ExamReportFormatter.MAX_ALLOWED_ERRORS &&
            tajErrors <= ExamReportFormatter.MAX_ALLOWED_ERRORS

        val juzInfo = QuranQuestionBank.getJuzInfo(examModel.juzNumber)
        val q1 = examModel.firstQuestion
        val q2 = examModel.secondQuestion
        val q3 = examModel.thirdQuestion

        val pendingResult = StudentExamResultEntity(
            studentName = state.studentName.ifBlank { "طالب الحلقة" },
            juzNumber = examModel.juzNumber,
            juzName = "${juzInfo.arabicOrdinal} (${juzInfo.famousName})",
            modelNumber = examModel.modelNumber,
            modelTitle = examModel.modelArabicTitle,
            memorizationErrors = memErrors,
            tajweedErrors = tajErrors,
            isPassed = isPassed,
            firstQuestionSummary = "س1: ${q1.surahTitle}",
            secondQuestionSummary = "س2: ${q2.surahTitle}",
            thirdQuestionSummary = "س3: ${q3.surahTitle}",
            questionErrorsJson = ExamReportFormatter.encodeEvaluations(evaluations),
            wasRegeneratedModel = examModel.isPreviouslyUsed,
            timestamp = System.currentTimeMillis()
        )

        viewModelScope.launch {
            val savedResult = repository.saveStudentExamResult(pendingResult)
            _uiState.update {
                it.copy(
                    showExitExamConfirmDialog = false,
                    currentScreen = AppScreen.ExamResult(
                        result = savedResult,
                        examModel = examModel
                    )
                )
            }
        }
    }

    fun startNewStudentFromResult() {
        _uiState.update {
            it.copy(
                studentName = "",
                studentNameError = false,
                questionEvaluations = emptyList(),
                currentQuestionIndex = 0,
                expandedVersesQuestionIds = emptySet(),
                showExitExamConfirmDialog = false,
                currentScreen = AppScreen.PreTest
            )
        }
    }

    fun requestNavigateBack() {
        if (_uiState.value.currentScreen is AppScreen.ActiveExam) {
            _uiState.update { it.copy(showExitExamConfirmDialog = true) }
        } else {
            navigateBack()
        }
    }

    fun dismissExitExamConfirmDialog() {
        _uiState.update { it.copy(showExitExamConfirmDialog = false) }
    }

    fun confirmExitActiveExam() {
        _uiState.update { it.copy(showExitExamConfirmDialog = false) }
        navigateBack()
    }

    fun navigateBack() {
        val current = _uiState.value.currentScreen
        val nextScreen = when (current) {
            is AppScreen.PreTest -> AppScreen.PreTest
            is AppScreen.JuzSelection -> AppScreen.PreTest
            is AppScreen.ModelsSelection -> AppScreen.JuzSelection
            is AppScreen.ActiveExam -> {
                // عند العودة لشاشة اختيار النماذج يتم التأكد من تدوير النماذج في الخلفية
                QuranQuestionBank.rotateAndShuffleAfterExam(
                    juzNumber = current.examModel.juzNumber,
                    lastSelectedButton = current.examModel.modelNumber
                )
                AppScreen.ModelsSelection(current.examModel.juzNumber)
            }
            is AppScreen.ExamResult -> AppScreen.PreTest
            is AppScreen.StudentHistory -> AppScreen.PreTest
        }
        _uiState.update {
            it.copy(
                currentQuestionIndex = 0,
                questionEvaluations = if (current is AppScreen.ActiveExam) emptyList() else it.questionEvaluations,
                expandedVersesQuestionIds = if (current is AppScreen.ActiveExam) emptySet() else it.expandedVersesQuestionIds,
                showExitExamConfirmDialog = false,
                currentScreen = nextScreen
            )
        }
    }

    fun deleteStudentResult(id: Long) {
        viewModelScope.launch {
            repository.deleteStudentResult(id)
        }
    }

    fun clearAllStudentResults() {
        viewModelScope.launch {
            repository.clearAllStudentResults()
        }
    }

    fun resetAllModelUsages() {
        viewModelScope.launch {
            repository.clearAllModelUsages()
        }
    }

    class Factory(
        private val repository: ExamRepository,
        private val prefs: SharedPreferences? = null,
        private val versesRepository: QuranVersesRepository = QuranVersesRepository()
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ExamViewModel(repository, prefs, versesRepository) as T
        }
    }
}
