package com.example

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.bank.QuranQuestionBank
import com.example.data.local.AppDatabase
import com.example.data.repository.ExamRepository
import com.example.data.repository.QuranVersesRepository
import com.example.ui.components.ExamSettingsDialog
import com.example.ui.components.IslamicTopBar
import com.example.ui.components.toClearDigits
import com.example.ui.screens.ExamScreen
import com.example.ui.screens.JuzSelectionScreen
import com.example.ui.screens.ModelsSelectionScreen
import com.example.ui.screens.PreTestScreen
import com.example.ui.screens.ResultScreen
import com.example.ui.screens.StudentHistoryScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.ExamViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = AppDatabase.getInstance(applicationContext)
        val repository = ExamRepository(database.examDao())
        val versesRepository = QuranVersesRepository(applicationContext)
        val prefs = applicationContext.getSharedPreferences("amr_quran_prefs", Context.MODE_PRIVATE)

        setContent {
            val examViewModel: ExamViewModel = viewModel(
                factory = ExamViewModel.Factory(repository, prefs, versesRepository)
            )
            AmrBinAlAasQuranApp(viewModel = examViewModel)
        }
    }
}

@Composable
fun AmrBinAlAasQuranApp(viewModel: ExamViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val modelUsages by viewModel.allModelUsages.collectAsStateWithLifecycle()
    val studentResults by viewModel.allStudentResults.collectAsStateWithLifecycle()

    MyApplicationTheme(darkTheme = uiState.isDarkMode) {
        val topBarTitle = when (val screen = uiState.currentScreen) {
            is AppScreen.PreTest -> "مراجعة مدرسة عمرو بن العاص"
            is AppScreen.JuzSelection -> "اختيار مقرر الاختبار"
            is AppScreen.ModelsSelection -> {
                val info = QuranQuestionBank.getJuzInfo(screen.juzNumber)
                "نماذج ${info.famousName}"
            }
            is AppScreen.ActiveExam -> screen.examModel.modelArabicTitle
            is AppScreen.ExamResult -> "نتيجة الاختبار والتقييم"
            is AppScreen.StudentHistory -> "سجل الطلاب المختبَرين"
        }

        val topBarSubtitle: String? = when (val screen = uiState.currentScreen) {
            is AppScreen.PreTest -> null
            is AppScreen.JuzSelection -> "الطالب: ${uiState.studentName}"
            is AppScreen.ModelsSelection -> {
                val info = QuranQuestionBank.getJuzInfo(screen.juzNumber)
                info.arabicOrdinal
            }
            is AppScreen.ActiveExam -> {
                val info = QuranQuestionBank.getJuzInfo(screen.examModel.juzNumber)
                "${info.famousName} • ${uiState.studentName}"
            }
            is AppScreen.ExamResult -> null
            is AppScreen.StudentHistory -> null
        }

        val topBarBadgeText: String? = when (uiState.currentScreen) {
            is AppScreen.JuzSelection -> "${QuranQuestionBank.totalApprovedModelsCount.toClearDigits()} نموذجاً"
            else -> null
        }

        val showBack = uiState.currentScreen !is AppScreen.PreTest

        if (uiState.showSettingsDialog) {
            ExamSettingsDialog(
                showCountdownTimer = uiState.showCountdownTimer,
                examDurationMinutes = uiState.examDurationMinutes,
                isSoundEnabled = uiState.isSoundEnabled,
                quranFontScale = uiState.quranFontScale,
                isDarkMode = uiState.isDarkMode,
                onToggleShowTimer = { viewModel.setShowCountdownTimer(it) },
                onSelectDurationMinutes = { viewModel.setExamDurationMinutes(it) },
                onToggleSoundEnabled = { viewModel.setSoundEnabled(it) },
                onIncreaseFontScale = { viewModel.increaseQuranFontScale() },
                onDecreaseFontScale = { viewModel.decreaseQuranFontScale() },
                onResetFontScale = { viewModel.resetQuranFontScale() },
                onToggleDarkMode = { viewModel.setDarkMode(it) },
                onDismiss = { viewModel.closeSettings() }
            )
        }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.navigationBars,
            topBar = {
                IslamicTopBar(
                    title = topBarTitle,
                    subtitle = topBarSubtitle,
                    headerBadgeText = topBarBadgeText,
                    showBackButton = showBack,
                    showHistoryButton = uiState.currentScreen is AppScreen.PreTest,
                    historyCount = studentResults.size,
                    isDarkMode = uiState.isDarkMode,
                    onBackClick = { viewModel.requestNavigateBack() },
                    onOpenHistory = { viewModel.openStudentHistory() },
                    onToggleDarkMode = { viewModel.toggleDarkMode() },
                    onOpenSettings = { viewModel.openSettings() }
                )
            }
        ) { innerPadding ->
            AnimatedContent(
                targetState = uiState.currentScreen,
                transitionSpec = {
                    (fadeIn(tween(240)) + slideInHorizontally(tween(240)) { it / 6 })
                        .togetherWith(fadeOut(tween(180)) + slideOutHorizontally(tween(180)) { -it / 6 })
                },
                label = "screenTransition",
                modifier = Modifier.padding(innerPadding)
            ) { screen ->
                when (screen) {
                    is AppScreen.PreTest -> {
                        PreTestScreen(
                            studentName = uiState.studentName,
                            studentNameError = uiState.studentNameError,
                            studentResults = studentResults,
                            modelUsages = modelUsages,
                            questionsCountPerExam = uiState.questionsCountPerExam,
                            defaultLinesPerQuestion = uiState.defaultLinesPerQuestion,
                            examDurationMinutes = uiState.examDurationMinutes,
                            onStudentNameChange = viewModel::onStudentNameChange,
                            onChangeQuestionsCount = viewModel::setQuestionsCountPerExam,
                            onChangeDefaultLines = viewModel::setDefaultLinesPerQuestion,
                            onStartNewExam = viewModel::startNewExamFlow,
                            onOpenStudentHistory = viewModel::openStudentHistory
                        )
                    }

                    is AppScreen.JuzSelection -> {
                        JuzSelectionScreen(
                            studentName = uiState.studentName,
                            allJuzList = viewModel.allJuzList,
                            modelUsages = modelUsages,
                            onSelectJuz = viewModel::selectJuz,
                            onBack = viewModel::navigateBack
                        )
                    }

                    is AppScreen.ModelsSelection -> {
                        val juzInfo = QuranQuestionBank.getJuzInfo(screen.juzNumber)
                        ModelsSelectionScreen(
                            studentName = uiState.studentName,
                            juzInfo = juzInfo,
                            modelUsages = modelUsages,
                            onSelectModel = { modelNumber ->
                                viewModel.selectModelAndStartExam(screen.juzNumber, modelNumber)
                            },
                            onBack = viewModel::navigateBack
                        )
                    }

                    is AppScreen.ActiveExam -> {
                        val juzInfo = QuranQuestionBank.getJuzInfo(screen.examModel.juzNumber)
                        ExamScreen(
                            studentName = uiState.studentName,
                            juzInfo = juzInfo,
                            examModel = screen.examModel,
                            currentQuestionIndex = uiState.currentQuestionIndex,
                            questionEvaluations = uiState.questionEvaluations,
                            showExitConfirmDialog = uiState.showExitExamConfirmDialog,
                            showCountdownTimer = uiState.showCountdownTimer,
                            examDurationMinutes = uiState.examDurationMinutes,
                            isSoundEnabled = uiState.isSoundEnabled,
                            quranFontScale = uiState.quranFontScale,
                            expandedVersesQuestionIds = uiState.expandedVersesQuestionIds,
                            questionPassages = uiState.questionPassages,
                            onSetQuestionIndex = viewModel::setQuestionIndex,
                            onAdjustQuestionLineCount = viewModel::adjustQuestionLineCount,
                            onSwapQuestion = viewModel::swapQuestion,
                            onToggleShowVerses = viewModel::toggleQuestionVerses,
                            onRetryLoadVerses = viewModel::retryLoadQuestionVerses,
                            onIncrementMemorizationError = viewModel::incrementMemorizationError,
                            onDecrementMemorizationError = viewModel::decrementMemorizationError,
                            onIncrementTajweedError = viewModel::incrementTajweedError,
                            onDecrementTajweedError = viewModel::decrementTajweedError,
                            onUpdateQuestionNote = viewModel::updateQuestionNote,
                            onIncreaseFontScale = viewModel::increaseQuranFontScale,
                            onDecreaseFontScale = viewModel::decreaseQuranFontScale,
                            onHideTimer = { viewModel.setShowCountdownTimer(false) },
                            onSubmitResult = {
                                viewModel.submitExamResult(screen.examModel)
                            },
                            onRequestExit = viewModel::requestNavigateBack,
                            onConfirmExit = viewModel::confirmExitActiveExam,
                            onDismissExitDialog = viewModel::dismissExitExamConfirmDialog
                        )
                    }

                    is AppScreen.ExamResult -> {
                        ResultScreen(
                            result = screen.result,
                            examModel = screen.examModel,
                            isSoundEnabled = uiState.isSoundEnabled,
                            onStartNewStudent = viewModel::startNewStudentFromResult,
                            onOpenHistory = viewModel::openStudentHistory
                        )
                    }

                    is AppScreen.StudentHistory -> {
                        StudentHistoryScreen(
                            results = studentResults,
                            onDeleteResult = viewModel::deleteStudentResult,
                            onClearAllResults = viewModel::clearAllStudentResults,
                            onResetModelUsages = viewModel::resetAllModelUsages,
                            onBack = viewModel::navigateBack
                        )
                    }
                }
            }
        }
    }
}
