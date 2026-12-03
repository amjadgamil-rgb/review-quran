package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.FormatAlignRight
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ExamReportFormatter
import com.example.data.model.GeneratedExamModel
import com.example.data.model.JuzInfo
import com.example.data.model.QuestionEvaluation
import com.example.data.model.QuranQuestion
import com.example.data.repository.MushafLineCalculator
import com.example.data.repository.QuranPassageState
import android.speech.tts.TextToSpeech
import com.example.ui.components.EmeraldPrimaryButton
import com.example.ui.components.QuranPassageExpander
import com.example.ui.components.formatClearCountdown
import com.example.ui.components.heroGeometricBackdrop
import com.example.ui.components.playErrorSoundEffect
import com.example.ui.components.playTimerFinishedSoundEffect
import com.example.ui.components.playTimerWarningChime
import com.example.ui.components.toClearDigits
import com.example.ui.components.triggerGentleErrorVibration
import com.example.ui.components.triggerTimerFinishedVibration
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldHeroGradientEnd
import com.example.ui.theme.EmeraldHeroGradientMid
import com.example.ui.theme.EmeraldHeroGradientStart
import com.example.ui.theme.LocalAppColors
import com.example.ui.theme.StatusDangerRedDark
import com.example.ui.theme.StatusWarningAmberDark
import com.example.ui.theme.WarmRoyalGold
import com.example.ui.theme.WarmRoyalGoldSoft
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun ExamScreen(
    studentName: String,
    juzInfo: JuzInfo,
    examModel: GeneratedExamModel,
    currentQuestionIndex: Int,
    questionEvaluations: List<QuestionEvaluation>,
    showExitConfirmDialog: Boolean,
    showCountdownTimer: Boolean = true,
    examDurationMinutes: Int = 20,
    isSoundEnabled: Boolean = true,
    quranFontScale: Float = 1.0f,
    expandedVersesQuestionIds: Set<String> = emptySet(),
    questionPassages: Map<String, QuranPassageState> = emptyMap(),
    onSetQuestionIndex: (Int) -> Unit,
    onAdjustQuestionLineCount: (Int, Int) -> Unit = { _, _ -> },
    onSwapQuestion: (Int) -> Unit = {},
    onToggleShowVerses: (QuranQuestion) -> Unit = {},
    onRetryLoadVerses: (QuranQuestion) -> Unit = {},
    onIncrementMemorizationError: (Int) -> Unit,
    onDecrementMemorizationError: (Int) -> Unit,
    onIncrementTajweedError: (Int) -> Unit,
    onDecrementTajweedError: (Int) -> Unit,
    onUpdateQuestionNote: (Int, String) -> Unit,
    onIncreaseFontScale: () -> Unit = {},
    onDecreaseFontScale: () -> Unit = {},
    onHideTimer: () -> Unit = {},
    onSubmitResult: () -> Unit,
    onRequestExit: () -> Unit,
    onConfirmExit: () -> Unit,
    onDismissExitDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    // طلب تأكيد قبل الخروج من الاختبار قيد التنفيذ
    BackHandler(onBack = onRequestExit)

    // إبقاء شاشة الجهاز مضاءة تلقائياً طوال وجود المعلم داخل شاشة الاختبار
    val currentView = LocalView.current
    DisposableEffect(currentView) {
        val previousKeepScreenOn = currentView.keepScreenOn
        currentView.keepScreenOn = true
        onDispose {
            currentView.keepScreenOn = previousKeepScreenOn
        }
    }

    val appColors = LocalAppColors.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scrollState = rememberScrollState()

    val totalQuestions = examModel.questions.size.coerceAtLeast(1)
    val safeIndex = currentQuestionIndex.coerceIn(0, totalQuestions - 1)

    val safeEvaluations = remember(questionEvaluations, examModel) {
        if (questionEvaluations.size == examModel.questions.size) {
            questionEvaluations
        } else {
            ExamReportFormatter.initialEvaluationsFor(examModel)
        }
    }
    val activeEvaluation = safeEvaluations[safeIndex]
    val totalMemorizationErrors = safeEvaluations.sumOf { it.memorizationErrors }
    val totalTajweedErrors = safeEvaluations.sumOf { it.tajweedErrors }

    val animatedProgress by animateFloatAsState(
        targetValue = (safeIndex + 1).toFloat() / totalQuestions.toFloat(),
        animationSpec = tween(durationMillis = 320),
        label = "examProgress"
    )

    val isWithinLimit = totalMemorizationErrors <= ExamReportFormatter.MAX_ALLOWED_ERRORS &&
        totalTajweedErrors <= ExamReportFormatter.MAX_ALLOWED_ERRORS
    val totalInitialSeconds = (examDurationMinutes.coerceAtLeast(1)) * 60
    val examTimerKey = "${examModel.juzNumber}_${examModel.modelNumber}_${examModel.questionSetId}"
    val safeFontScale = quranFontScale.coerceIn(0.85f, 1.50f)
    val fontScalePercent = (safeFontScale * 100).roundToInt()

    // تهيئة محرك النطق الصوتي للتنبيه عند انتهاء الوقت مع التنظيف الآمن عند مغادرة الشاشة
    var ttsReady by remember { mutableStateOf(false) }
    var textToSpeech by remember { mutableStateOf<TextToSpeech?>(null) }
    DisposableEffect(context) {
        var engine: TextToSpeech? = null
        try {
            engine = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val arResult = engine?.setLanguage(Locale("ar"))
                    ttsReady = arResult != TextToSpeech.LANG_MISSING_DATA &&
                        arResult != TextToSpeech.LANG_NOT_SUPPORTED
                }
            }
            textToSpeech = engine
        } catch (_: Exception) {
            ttsReady = false
        }
        onDispose {
            try {
                engine?.stop()
                engine?.shutdown()
            } catch (_: Exception) {
                // Ignore cleanup exceptions on headless environments
            }
            textToSpeech = null
            ttsReady = false
        }
    }

    // حالة المؤقت الزمني المرفوعة لأعلى شاشة الاختبار حتى لا يُعاد ضبطها أثناء التمرير أو تغيير التخطيط
    var remainingSeconds by remember(examTimerKey, totalInitialSeconds) {
        mutableIntStateOf(totalInitialSeconds)
    }
    var isTimerRunning by remember(examTimerKey, totalInitialSeconds) {
        mutableStateOf(true)
    }
    var showTimeUpAlertDialog by remember(examTimerKey, totalInitialSeconds) {
        mutableStateOf(false)
    }

    LaunchedEffect(examTimerKey, totalInitialSeconds, showCountdownTimer, isTimerRunning) {
        while (showCountdownTimer && isTimerRunning && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds -= 1
            if (remainingSeconds == 60 && totalInitialSeconds > 60) {
                triggerGentleErrorVibration(context)
                playTimerWarningChime(isSoundEnabled)
            } else if (remainingSeconds == 0) {
                triggerTimerFinishedVibration(context)
                playTimerFinishedSoundEffect(isSoundEnabled)
                if (isSoundEnabled && ttsReady) {
                    try {
                        textToSpeech?.speak(
                            "انتهى الوقت المخصص للمراجعة",
                            TextToSpeech.QUEUE_FLUSH,
                            null,
                            "exam_timer_finished"
                        )
                    } catch (_: Exception) {
                        // Fallback chime already played above
                    }
                }
                isTimerRunning = false
                showTimeUpAlertDialog = true
            }
        }
    }

    // تنبيه بصري واضح مصاحب للتنبيه الصوتي عند انتهاء وقت المؤقت
    if (showTimeUpAlertDialog) {
        AlertDialog(
            onDismissRequest = { showTimeUpAlertDialog = false },
            containerColor = appColors.cardBackground,
            shape = RoundedCornerShape(16.dp),
            icon = {
                Icon(
                    imageVector = Icons.Default.Timer,
                    contentDescription = null,
                    tint = appColors.statusDanger,
                    modifier = Modifier.size(30.dp)
                )
            },
            title = {
                Text(
                    text = "انتهى الوقت المخصص للمراجعة",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Text(
                    text = "اكتملت مدة المؤقت المحددة (${examDurationMinutes.toClearDigits()} دقيقة). يمكنك الاستمرار في إكمال التسميع أو إعادة ضبط المؤقت.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = { showTimeUpAlertDialog = false },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = appColors.primaryAction,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("timer_finished_continue_button")
                ) {
                    Text(
                        text = "متابعة التسميع",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showTimeUpAlertDialog = false
                        remainingSeconds = totalInitialSeconds
                        isTimerRunning = true
                    },
                    modifier = Modifier.testTag("timer_finished_restart_button")
                ) {
                    Text(
                        text = "إعادة ضبط المؤقت",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = appColors.accentIcon
                    )
                }
            }
        )
    }

    // رسالة تأكيد قبل الخروج من الاختبار قيد التنفيذ
    if (showExitConfirmDialog) {
        AlertDialog(
            onDismissRequest = onDismissExitDialog,
            containerColor = appColors.cardBackground,
            shape = RoundedCornerShape(16.dp),
            icon = {
                Icon(
                    imageVector = Icons.Default.WarningAmber,
                    contentDescription = null,
                    tint = appColors.statusWarning,
                    modifier = Modifier.size(28.dp)
                )
            },
            title = {
                Text(
                    text = "تأكيد الخروج من الاختبار",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Text(
                    text = "هل أنت متأكد من رغبتك في الخروج الآن؟ ستفقد بيانات تقييم الطالب وأخطاء الأسئلة والملاحظات المسجلة في هذا الاختبار.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = onConfirmExit,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = appColors.statusDanger,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("confirm_exit_exam_button")
                ) {
                    Text(
                        text = "نعم، خروج",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onDismissExitDialog,
                    modifier = Modifier.testTag("cancel_exit_exam_button")
                ) {
                    Text(
                        text = "متابعة الاختبار",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = appColors.accentIcon
                    )
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // الشريط العلوي المثبت: المؤقت الزمني مع إيقاف/استئناف وإعادة ضبط + ملخص الأخطاء اللحظي
        StickyExamHeaderBars(
            showCountdownTimer = showCountdownTimer,
            remainingSeconds = remainingSeconds,
            totalInitialSeconds = totalInitialSeconds,
            isTimerRunning = isTimerRunning,
            onTogglePauseResume = {
                if (remainingSeconds > 0) {
                    isTimerRunning = !isTimerRunning
                }
            },
            onResetTimer = {
                remainingSeconds = totalInitialSeconds
                isTimerRunning = true
            },
            onHideTimer = onHideTimer,
            totalMemErrors = totalMemorizationErrors,
            totalTajErrors = totalTajweedErrors,
            isWithinLimit = isWithinLimit
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            val isWideScreen = maxWidth >= 640.dp

            if (isWideScreen) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.weight(1.3f),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        QuestionStepperSurface(
                            questions = examModel.questions,
                            evaluations = safeEvaluations,
                            activeIndex = safeIndex,
                            onSelectIndex = onSetQuestionIndex
                        )

                        AnimatedQuestionHeroCard(
                            examModel = examModel,
                            safeIndex = safeIndex,
                            safeFontScale = safeFontScale,
                            fontScalePercent = fontScalePercent,
                            expandedVersesQuestionIds = expandedVersesQuestionIds,
                            questionPassages = questionPassages,
                            onDecreaseFontScale = onDecreaseFontScale,
                            onIncreaseFontScale = onIncreaseFontScale,
                            onAdjustLineCount = { newLines ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onAdjustQuestionLineCount(safeIndex, newLines)
                            },
                            onSwapQuestion = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onSwapQuestion(safeIndex)
                            },
                            onToggleShowVerses = onToggleShowVerses,
                            onRetryLoadVerses = onRetryLoadVerses
                        )

                        ExamNavigationActionRow(
                            safeIndex = safeIndex,
                            totalQuestions = totalQuestions,
                            onSetQuestionIndex = onSetQuestionIndex,
                            onSubmitResult = onSubmitResult
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1.0f),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        ExamControlHeaderCard(
                            studentName = studentName,
                            juzInfo = juzInfo,
                            examModel = examModel,
                            safeIndex = safeIndex,
                            totalQuestions = totalQuestions,
                            animatedProgress = animatedProgress
                        )

                        PerQuestionErrorEvaluationCard(
                            evaluation = activeEvaluation,
                            totalMemErrors = totalMemorizationErrors,
                            totalTajErrors = totalTajweedErrors,
                            onIncrementMem = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                triggerGentleErrorVibration(context)
                                playErrorSoundEffect(isSoundEnabled)
                                onIncrementMemorizationError(safeIndex)
                            },
                            onDecrementMem = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onDecrementMemorizationError(safeIndex)
                            },
                            onIncrementTaj = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                triggerGentleErrorVibration(context)
                                playErrorSoundEffect(isSoundEnabled)
                                onIncrementTajweedError(safeIndex)
                            },
                            onDecrementTaj = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onDecrementTajweedError(safeIndex)
                            },
                            onNoteChange = { note -> onUpdateQuestionNote(safeIndex, note) }
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 620.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        ExamControlHeaderCard(
                            studentName = studentName,
                            juzInfo = juzInfo,
                            examModel = examModel,
                            safeIndex = safeIndex,
                            totalQuestions = totalQuestions,
                            animatedProgress = animatedProgress
                        )

                        QuestionStepperSurface(
                            questions = examModel.questions,
                            evaluations = safeEvaluations,
                            activeIndex = safeIndex,
                            onSelectIndex = onSetQuestionIndex
                        )

                        AnimatedQuestionHeroCard(
                            examModel = examModel,
                            safeIndex = safeIndex,
                            safeFontScale = safeFontScale,
                            fontScalePercent = fontScalePercent,
                            expandedVersesQuestionIds = expandedVersesQuestionIds,
                            questionPassages = questionPassages,
                            onDecreaseFontScale = onDecreaseFontScale,
                            onIncreaseFontScale = onIncreaseFontScale,
                            onAdjustLineCount = { newLines ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onAdjustQuestionLineCount(safeIndex, newLines)
                            },
                            onSwapQuestion = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onSwapQuestion(safeIndex)
                            },
                            onToggleShowVerses = onToggleShowVerses,
                            onRetryLoadVerses = onRetryLoadVerses
                        )

                        PerQuestionErrorEvaluationCard(
                            evaluation = activeEvaluation,
                            totalMemErrors = totalMemorizationErrors,
                            totalTajErrors = totalTajweedErrors,
                            onIncrementMem = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                triggerGentleErrorVibration(context)
                                playErrorSoundEffect(isSoundEnabled)
                                onIncrementMemorizationError(safeIndex)
                            },
                            onDecrementMem = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onDecrementMemorizationError(safeIndex)
                            },
                            onIncrementTaj = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                triggerGentleErrorVibration(context)
                                playErrorSoundEffect(isSoundEnabled)
                                onIncrementTajweedError(safeIndex)
                            },
                            onDecrementTaj = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onDecrementTajweedError(safeIndex)
                            },
                            onNoteChange = { note -> onUpdateQuestionNote(safeIndex, note) }
                        )

                        ExamNavigationActionRow(
                            safeIndex = safeIndex,
                            totalQuestions = totalQuestions,
                            onSetQuestionIndex = onSetQuestionIndex,
                            onSubmitResult = onSubmitResult
                        )

                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }
            }
        }
    }
}

/**
 * الشريط العلوي المثبت أعلى شاشة الاختبار: يضم المؤقت الزمني (مع إيقاف/استئناف وإعادة ضبط وتنبيه انتهاء الوقت)
 * يليه شريط ملخص إجمالي أخطاء الحفظ والتجويد لحظياً
 */
@Composable
private fun StickyExamHeaderBars(
    showCountdownTimer: Boolean,
    remainingSeconds: Int,
    totalInitialSeconds: Int,
    isTimerRunning: Boolean,
    onTogglePauseResume: () -> Unit,
    onResetTimer: () -> Unit,
    onHideTimer: () -> Unit,
    totalMemErrors: Int,
    totalTajErrors: Int,
    isWithinLimit: Boolean
) {
    val appColors = LocalAppColors.current
    val maxAllowed = ExamReportFormatter.MAX_ALLOWED_ERRORS

    val memColor = errorSeverityColor(totalMemErrors, maxAllowed)
    val memBg = errorSeverityBg(totalMemErrors, maxAllowed)
    val memBorder = errorSeverityBorder(totalMemErrors, maxAllowed)

    val tajColor = errorSeverityColor(totalTajErrors, maxAllowed)
    val tajBg = errorSeverityBg(totalTajErrors, maxAllowed)
    val tajBorder = errorSeverityBorder(totalTajErrors, maxAllowed)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sticky_total_errors_bar"),
        color = appColors.topBarBackground,
        shadowElevation = if (appColors.isDark) 2.dp else 3.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            AnimatedVisibility(visible = showCountdownTimer) {
                PinnedExamTimerStrip(
                    remainingSeconds = remainingSeconds,
                    totalInitialSeconds = totalInitialSeconds,
                    isRunning = isTimerRunning,
                    onTogglePauseResume = onTogglePauseResume,
                    onResetTimer = onResetTimer,
                    onHideTimer = onHideTimer
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = memBg,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, memBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "الحفظ: ",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${totalMemErrors.toClearDigits()}/$maxAllowed",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = memColor
                        )
                    }
                }

                Surface(
                    color = tajBg,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, tajBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "التجويد: ",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${totalTajErrors.toClearDigits()}/$maxAllowed",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = tajColor
                        )
                    }
                }

                Surface(
                    color = if (isWithinLimit) appColors.statusSuccessBg else appColors.statusDangerBg,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(
                        1.dp,
                        if (isWithinLimit) appColors.statusSuccessBorder else appColors.statusDangerBorder
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isWithinLimit) Icons.Default.CheckCircle else Icons.Default.WarningAmber,
                            contentDescription = null,
                            tint = if (isWithinLimit) appColors.statusSuccess else appColors.statusDanger,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isWithinLimit) "ضمن الحد" else "تجاوز الحد",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isWithinLimit) appColors.statusSuccess else appColors.statusDanger
                        )
                    }
                }
            }
            HorizontalDivider(thickness = 1.dp, color = appColors.cardBorder)
        }
    }
}

@Composable
private fun errorSeverityColor(count: Int, maxAllowed: Int): Color {
    val appColors = LocalAppColors.current
    return when {
        count <= 1 -> appColors.statusSuccess
        count <= maxAllowed -> appColors.statusWarning
        else -> appColors.statusDanger
    }
}

@Composable
private fun errorSeverityBg(count: Int, maxAllowed: Int): Color {
    val appColors = LocalAppColors.current
    return when {
        count <= 1 -> appColors.statusSuccessBg
        count <= maxAllowed -> appColors.statusWarningBg
        else -> appColors.statusDangerBg
    }
}

@Composable
private fun errorSeverityBorder(count: Int, maxAllowed: Int): Color {
    val appColors = LocalAppColors.current
    return when {
        count <= 1 -> appColors.statusSuccessBorder
        count <= maxAllowed -> appColors.statusWarningBorder
        else -> appColors.statusDangerBorder
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExamControlHeaderCard(
    studentName: String,
    juzInfo: JuzInfo,
    examModel: GeneratedExamModel,
    safeIndex: Int,
    totalQuestions: Int,
    animatedProgress: Float
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = EmeraldHeroGradientStart
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            EmeraldHeroGradientStart,
                            EmeraldHeroGradientMid,
                            EmeraldHeroGradientEnd
                        )
                    )
                )
                .heroGeometricBackdrop()
                .border(
                    width = 1.dp,
                    color = WarmRoyalGold.copy(alpha = 0.50f),
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = studentName,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White
                        )
                        Text(
                            text = "${juzInfo.famousName} • ${examModel.modelArabicTitle}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Medium
                            ),
                            color = WarmRoyalGoldSoft
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Surface(
                        color = Color.White.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, WarmRoyalGoldSoft.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = "${(safeIndex + 1).toClearDigits()} / ${totalQuestions.toClearDigits()}",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = WarmRoyalGold.copy(alpha = 0.20f),
                        shape = RoundedCornerShape(9.dp),
                        border = BorderStroke(1.dp, WarmRoyalGoldSoft.copy(alpha = 0.45f)),
                        modifier = Modifier.testTag("keep_screen_on_badge")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.LightMode,
                                contentDescription = "الشاشة مضاءة تلقائياً",
                                tint = WarmRoyalGoldSoft,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "الشاشة مضاءة تلقائياً",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = WarmRoyalGoldSoft
                            )
                        }
                    }
                }

                LinearProgressIndicator(
                    progress = { animatedProgress },
                    color = WarmRoyalGoldSoft,
                    trackColor = Color.White.copy(alpha = 0.18f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50))
                )
            }
        }
    }
}

@Composable
private fun QuestionStepperSurface(
    questions: List<QuranQuestion>,
    evaluations: List<QuestionEvaluation>,
    activeIndex: Int,
    onSelectIndex: (Int) -> Unit
) {
    val appColors = LocalAppColors.current

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = appColors.cardBackground,
        shadowElevation = if (appColors.isDark) 0.dp else 3.dp,
        border = BorderStroke(1.dp, appColors.cardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max)
                .padding(5.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            questions.forEachIndexed { idx, q ->
                val isSelected = activeIndex == idx
                val eval = evaluations.getOrNull(idx)
                val qErrorsCount = eval?.totalErrors ?: 0

                Surface(
                    onClick = { onSelectIndex(idx) },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .testTag("tab_question_${idx + 1}"),
                    shape = RoundedCornerShape(12.dp),
                    color = Color.Transparent,
                    shadowElevation = if (isSelected) 1.5.dp else 0.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .then(
                                if (isSelected) {
                                    Modifier.background(
                                        Brush.horizontalGradient(
                                            colors = listOf(appColors.primaryAction, appColors.primaryActionEnd)
                                        )
                                    )
                                } else {
                                    Modifier.background(Color.Transparent)
                                }
                            )
                            .padding(horizontal = 6.dp, vertical = 9.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "السؤال ${(idx + 1).toClearDigits()}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = q.surahTitle,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Medium
                            ),
                            color = if (isSelected) Color.White.copy(alpha = 0.92f) else MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = MushafLineCalculator.formatLinesArabic(q.lineCount),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (isSelected) WarmRoyalGoldSoft else appColors.accentIcon,
                            textAlign = TextAlign.Center
                        )
                        if (qErrorsCount > 0) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Surface(
                                color = if (isSelected) Color.White.copy(alpha = 0.22f) else appColors.statusWarningBg,
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) Color.White.copy(alpha = 0.45f) else appColors.statusWarningBorder
                                )
                            ) {
                                Text(
                                    text = "$qErrorsCount خطأ",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = if (isSelected) Color.White else appColors.statusWarning,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AnimatedQuestionHeroCard(
    examModel: GeneratedExamModel,
    safeIndex: Int,
    safeFontScale: Float,
    fontScalePercent: Int,
    expandedVersesQuestionIds: Set<String>,
    questionPassages: Map<String, QuranPassageState>,
    onDecreaseFontScale: () -> Unit,
    onIncreaseFontScale: () -> Unit,
    onAdjustLineCount: (Int) -> Unit,
    onSwapQuestion: () -> Unit,
    onToggleShowVerses: (QuranQuestion) -> Unit,
    onRetryLoadVerses: (QuranQuestion) -> Unit
) {
    val appColors = LocalAppColors.current

    AnimatedContent(
        targetState = safeIndex,
        transitionSpec = {
            if (targetState > initialState) {
                (fadeIn(tween(240)) + slideInHorizontally(tween(240)) { -it / 6 })
                    .togetherWith(fadeOut(tween(180)) + slideOutHorizontally(tween(180)) { it / 6 })
            } else {
                (fadeIn(tween(240)) + slideInHorizontally(tween(240)) { it / 6 })
                    .togetherWith(fadeOut(tween(180)) + slideOutHorizontally(tween(180)) { -it / 6 })
            }
        },
        label = "questionCardTransition"
    ) { questionIdx ->
        val activeQuestion = examModel.questions[questionIdx]
        val canDecLines = activeQuestion.lineCount > MushafLineCalculator.MIN_LINES
        val canIncLines = activeQuestion.lineCount < MushafLineCalculator.MAX_LINES

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = appColors.cardBackground
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = if (appColors.isDark) 2.dp else 3.5.dp),
            border = BorderStroke(1.dp, appColors.cardBorder)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.5.dp)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(appColors.primaryAction, appColors.primaryActionEnd)
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(appColors.twoJuzBg)
                                    .border(1.dp, appColors.twoJuzBorder, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                    contentDescription = null,
                                    tint = appColors.twoJuzText,
                                    modifier = Modifier.size(21.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = activeQuestion.surahTitle,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                val subtitleParts = buildList {
                                    add(activeQuestion.questionTitle)
                                    if (activeQuestion.pageBadge.isNotBlank()) {
                                        add(activeQuestion.pageBadge)
                                    }
                                    add("حجم الخط $fontScalePercent")
                                }
                                Text(
                                    text = subtitleParts.joinToString(" • "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = appColors.subtleSurface,
                            border = BorderStroke(1.dp, appColors.cardBorder)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(3.dp),
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(9.dp))
                                        .clickable(
                                            enabled = safeFontScale > 0.86f,
                                            onClick = onDecreaseFontScale
                                        )
                                        .padding(horizontal = 10.dp, vertical = 7.dp)
                                        .testTag("quran_font_decrease_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "A-",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = if (safeFontScale > 0.86f) {
                                            MaterialTheme.colorScheme.onSurface
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                        }
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(appColors.twoJuzBg)
                                        .border(1.dp, appColors.twoJuzBorder, RoundedCornerShape(9.dp))
                                        .clickable(
                                            enabled = safeFontScale < 1.49f,
                                            onClick = onIncreaseFontScale
                                        )
                                        .padding(horizontal = 10.dp, vertical = 7.dp)
                                        .testTag("quran_font_increase_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "A+",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = if (safeFontScale < 1.49f) {
                                            appColors.twoJuzText
                                        } else {
                                            appColors.twoJuzText.copy(alpha = 0.4f)
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // شريط التحكم الفوري بالسؤال: محدد عدد الأسطر التفاعلي [- 5 أسطر +] + تبديل السؤال مع حفظ الأسطر
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("question_live_controls_bar"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = appColors.singleJuzBg,
                            border = BorderStroke(1.dp, appColors.singleJuzBorder),
                            modifier = Modifier.testTag("question_line_count_stepper")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 3.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Surface(
                                    onClick = { onAdjustLineCount(activeQuestion.lineCount - 1) },
                                    enabled = canDecLines,
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (canDecLines) appColors.cardBackground else Color.Transparent,
                                    border = BorderStroke(
                                        1.dp,
                                        if (canDecLines) appColors.singleJuzBorder else Color.Transparent
                                    ),
                                    modifier = Modifier
                                        .size(32.dp)
                                        .testTag("active_question_lines_dec_button")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Remove,
                                            contentDescription = "إنقاص عدد الأسطر",
                                            tint = if (canDecLines) {
                                                appColors.singleJuzText
                                            } else {
                                                appColors.singleJuzText.copy(alpha = 0.32f)
                                            },
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(horizontal = 6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.FormatAlignRight,
                                        contentDescription = null,
                                        tint = appColors.singleJuzText,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    AnimatedContent(
                                        targetState = activeQuestion.lineCount,
                                        transitionSpec = {
                                            if (targetState > initialState) {
                                                (fadeIn(tween(150)) + slideInVertically(tween(150)) { -it / 2 })
                                                    .togetherWith(fadeOut(tween(120)) + slideOutVertically(tween(120)) { it / 2 })
                                            } else {
                                                (fadeIn(tween(150)) + slideInVertically(tween(150)) { it / 2 })
                                                    .togetherWith(fadeOut(tween(120)) + slideOutVertically(tween(120)) { -it / 2 })
                                            }
                                        },
                                        label = "activeLineCountTransition"
                                    ) { lines ->
                                        Text(
                                            text = MushafLineCalculator.formatLinesArabic(lines),
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            ),
                                            color = appColors.singleJuzText,
                                            maxLines = 1,
                                            softWrap = false,
                                            modifier = Modifier.testTag("active_question_lines_badge")
                                        )
                                    }
                                }

                                Surface(
                                    onClick = { onAdjustLineCount(activeQuestion.lineCount + 1) },
                                    enabled = canIncLines,
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (canIncLines) appColors.cardBackground else Color.Transparent,
                                    border = BorderStroke(
                                        1.dp,
                                        if (canIncLines) appColors.singleJuzBorder else Color.Transparent
                                    ),
                                    modifier = Modifier
                                        .size(32.dp)
                                        .testTag("active_question_lines_inc_button")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = "زيادة عدد الأسطر",
                                            tint = if (canIncLines) {
                                                appColors.singleJuzText
                                            } else {
                                                appColors.singleJuzText.copy(alpha = 0.32f)
                                            },
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Surface(
                            onClick = onSwapQuestion,
                            shape = RoundedCornerShape(11.dp),
                            color = appColors.royalBlueBg,
                            border = BorderStroke(1.dp, appColors.royalBlueBorder),
                            modifier = Modifier
                                .height(38.dp)
                                .testTag("swap_question_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SwapHoriz,
                                    contentDescription = "تبديل السؤال",
                                    tint = appColors.royalBlueDeepText,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "تبديل السؤال",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = appColors.royalBlueDeepText,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    ModernVerseBlock(
                        label = activeQuestion.fromLabel,
                        verseText = activeQuestion.fromText,
                        accentBarColor = appColors.primaryAction,
                        badgeBg = appColors.twoJuzBg,
                        badgeBorder = appColors.twoJuzBorder,
                        badgeText = appColors.twoJuzText,
                        fontSizeSp = 22f * safeFontScale,
                        lineHeightSp = 38f * safeFontScale,
                        testTagValue = "quran_from_verse_text"
                    )

                    AnimatedContent(
                        targetState = activeQuestion.toLabel to activeQuestion.toText,
                        transitionSpec = {
                            fadeIn(tween(180)).togetherWith(fadeOut(tween(140)))
                        },
                        label = "stopVerseTransition"
                    ) { (stopLabel, stopText) ->
                        ModernVerseBlock(
                            label = stopLabel,
                            verseText = stopText,
                            accentBarColor = appColors.goldFrameBorder,
                            badgeBg = appColors.singleJuzBg,
                            badgeBorder = appColors.singleJuzBorder,
                            badgeText = appColors.singleJuzText,
                            fontSizeSp = 20.5f * safeFontScale,
                            lineHeightSp = 35f * safeFontScale,
                            testTagValue = "quran_to_verse_text"
                        )
                    }

                    QuranPassageExpander(
                        isExpanded = activeQuestion.id in expandedVersesQuestionIds,
                        passageState = questionPassages[activeQuestion.id] ?: QuranPassageState.Idle,
                        safeFontScale = safeFontScale,
                        onToggleExpand = { onToggleShowVerses(activeQuestion) },
                        onRetryLoad = { onRetryLoadVerses(activeQuestion) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ModernVerseBlock(
    label: String,
    verseText: String,
    accentBarColor: Color,
    badgeBg: Color,
    badgeBorder: Color,
    badgeText: Color,
    fontSizeSp: Float,
    lineHeightSp: Float,
    testTagValue: String
) {
    val appColors = LocalAppColors.current

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = appColors.subtleSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, appColors.cardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(accentBarColor)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = badgeBg,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, badgeBorder)
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = badgeText,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }

                Text(
                    text = verseText,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = AmiriFontFamily,
                        fontSize = fontSizeSp.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = lineHeightSp.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Start,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(testTagValue)
                )
            }
        }
    }
}

/**
 * بطاقة رصد الأخطاء المستقلة لكل سؤال مع أزرار كبيرة وسريعة الاستجابة (+ / -) وملاحظة سريعة اختيارية
 */
@Composable
private fun PerQuestionErrorEvaluationCard(
    evaluation: QuestionEvaluation,
    totalMemErrors: Int,
    totalTajErrors: Int,
    onIncrementMem: () -> Unit,
    onDecrementMem: () -> Unit,
    onIncrementTaj: () -> Unit,
    onDecrementTaj: () -> Unit,
    onNoteChange: (String) -> Unit
) {
    val appColors = LocalAppColors.current
    val maxAllowed = ExamReportFormatter.MAX_ALLOWED_ERRORS
    val isWithinLimit = totalMemErrors <= maxAllowed && totalTajErrors <= maxAllowed

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = appColors.cardBackground
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (appColors.isDark) 2.dp else 3.5.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (isWithinLimit) appColors.cardBorder else appColors.statusDangerBorder
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.5.dp)
                    .background(
                        if (isWithinLimit) appColors.royalBlueText else appColors.statusDanger
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "أخطاء ${evaluation.questionTitle}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${evaluation.surahTitle} • الحد المسموح: $maxAllowed أخطاء لكل نوع",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    color = if (evaluation.hasErrors) appColors.statusWarningBg else appColors.twoJuzBg,
                    shape = RoundedCornerShape(9.dp),
                    border = BorderStroke(
                        1.dp,
                        if (evaluation.hasErrors) appColors.statusWarningBorder else appColors.twoJuzBorder
                    )
                ) {
                    Text(
                        text = if (evaluation.hasErrors) {
                            "${evaluation.totalErrors} خطأ بالسؤال"
                        } else {
                            "بلا أخطاء"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (evaluation.hasErrors) appColors.statusWarning else appColors.twoJuzText,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                    )
                }
            }

            // أزرار زيادة وإنقاص كبيرة وسريعة الاستجابة (48dp+) لكل نوع خطأ في السؤال الحالي
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LargeResponsiveErrorRow(
                    title = stringResource(R.string.memorization_errors),
                    questionCount = evaluation.memorizationErrors,
                    totalExamCount = totalMemErrors,
                    maxAllowed = maxAllowed,
                    plusTestTag = "mem_error_plus_btn",
                    minusTestTag = "mem_error_minus_btn",
                    onIncrement = onIncrementMem,
                    onDecrement = onDecrementMem
                )

                LargeResponsiveErrorRow(
                    title = stringResource(R.string.tajweed_errors),
                    questionCount = evaluation.tajweedErrors,
                    totalExamCount = totalTajErrors,
                    maxAllowed = maxAllowed,
                    plusTestTag = "taj_error_plus_btn",
                    minusTestTag = "taj_error_minus_btn",
                    onIncrement = onIncrementTaj,
                    onDecrement = onDecrementTaj
                )
            }

            // حقل ملاحظة سريعة اختيارية للسؤال الحالي
            OutlinedTextField(
                value = evaluation.note,
                onValueChange = onNoteChange,
                placeholder = {
                    Text(
                        text = "ملاحظة سريعة اختيارية (مثال: كلمة الخطأ أو موضع التنبيه)...",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.EditNote,
                        contentDescription = null,
                        tint = appColors.accentIcon,
                        modifier = Modifier.size(21.dp)
                    )
                },
                trailingIcon = {
                    if (evaluation.note.isNotEmpty()) {
                        IconButton(onClick = { onNoteChange("") }) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "مسح الملاحظة",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                },
                maxLines = 2,
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurface
                ),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = appColors.primaryAction,
                    unfocusedBorderColor = appColors.cardBorder,
                    focusedContainerColor = appColors.cardBackground,
                    unfocusedContainerColor = appColors.subtleSurface,
                    cursorColor = appColors.primaryAction
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("question_note_input")
            )
            }
        }
    }
}

@Composable
private fun LargeResponsiveErrorRow(
    title: String,
    questionCount: Int,
    totalExamCount: Int,
    maxAllowed: Int,
    plusTestTag: String,
    minusTestTag: String,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit
) {
    val appColors = LocalAppColors.current
    var pulseTrigger by remember { mutableIntStateOf(0) }
    LaunchedEffect(questionCount) {
        if (questionCount > 0) {
            pulseTrigger = 1
            delay(160)
            pulseTrigger = 0
        }
    }

    val pulseScale by animateFloatAsState(
        targetValue = if (pulseTrigger == 1) 1.15f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "pulseScale"
    )

    val targetColor = errorSeverityColor(totalExamCount, maxAllowed)
    val indicatorColor by animateColorAsState(
        targetValue = targetColor,
        animationSpec = tween(220),
        label = "indicatorColor"
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = appColors.subtleSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = if (totalExamCount >= 2) 1.2.dp else 1.dp,
            color = if (totalExamCount >= 2) indicatorColor.copy(alpha = 0.65f) else appColors.cardBorder
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "إجمالي الاختبار: $totalExamCount من $maxAllowed",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (totalExamCount >= 2) indicatorColor else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilledIconButton(
                        onClick = onDecrement,
                        enabled = questionCount > 0,
                        shape = RoundedCornerShape(12.dp),
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = appColors.cardBackground,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            disabledContainerColor = appColors.cardBackground.copy(alpha = 0.55f),
                            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier
                            .size(48.dp)
                            .border(1.dp, appColors.cardBorder, RoundedCornerShape(12.dp))
                            .testTag(minusTestTag)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Remove,
                            contentDescription = "إنقاص خطأ",
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .scale(pulseScale)
                            .clip(CircleShape)
                            .background(indicatorColor.copy(alpha = 0.14f))
                            .border(1.5.dp, indicatorColor, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = questionCount.toClearDigits(),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 21.sp
                            ),
                            color = indicatorColor,
                            maxLines = 1
                        )
                    }

                    FilledIconButton(
                        onClick = onIncrement,
                        shape = RoundedCornerShape(12.dp),
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = indicatorColor,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag(plusTestTag)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "تسجيل خطأ",
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (dotIndex in 1..maxAllowed) {
                    val isFilled = totalExamCount >= dotIndex
                    val dotColor = when {
                        !isFilled -> appColors.cardBorder
                        totalExamCount > maxAllowed -> appColors.statusDanger
                        dotIndex == maxAllowed -> appColors.statusWarning
                        else -> indicatorColor
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(5.dp)
                            .clip(RoundedCornerShape(50))
                            .background(dotColor)
                    )
                }
            }
        }
    }
}

@Composable
private fun ExamNavigationActionRow(
    safeIndex: Int,
    totalQuestions: Int,
    onSetQuestionIndex: (Int) -> Unit,
    onSubmitResult: () -> Unit
) {
    val appColors = LocalAppColors.current

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (safeIndex > 0) {
            OutlinedButton(
                onClick = { onSetQuestionIndex(safeIndex - 1) },
                shape = RoundedCornerShape(13.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = appColors.royalBlueBg,
                    contentColor = appColors.royalBlueDeepText
                ),
                border = BorderStroke(1.2.dp, appColors.royalBlueBorder),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("prev_question_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null,
                    tint = appColors.royalBlueDeepText,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "السابق",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = appColors.royalBlueDeepText
                )
            }
        }

        if (safeIndex < totalQuestions - 1) {
            EmeraldPrimaryButton(
                onClick = { onSetQuestionIndex(safeIndex + 1) },
                modifier = Modifier
                    .weight(1.5f)
                    .height(52.dp)
                    .testTag("next_question_button")
            ) {
                Text(
                    text = if (safeIndex == 0) "السؤال الثاني" else "السؤال الثالث",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        } else {
            EmeraldPrimaryButton(
                onClick = onSubmitResult,
                modifier = Modifier
                    .weight(1.6f)
                    .height(52.dp)
                    .testTag("submit_exam_result_button")
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.submit_result_btn),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color.White
                )
            }
        }
    }
}

/**
 * شريط المؤقت الزمني المثبت في الجزء العلوي من شاشة الاختبار مع زر واضح للإيقاف والاستئناف ومؤشر تقدم وتنبيه انتهاء الوقت
 */
@Composable
private fun PinnedExamTimerStrip(
    remainingSeconds: Int,
    totalInitialSeconds: Int,
    isRunning: Boolean,
    onTogglePauseResume: () -> Unit,
    onResetTimer: () -> Unit,
    onHideTimer: () -> Unit
) {
    val appColors = LocalAppColors.current
    val safeTotal = totalInitialSeconds.coerceAtLeast(1)
    val fraction = (remainingSeconds.toFloat() / safeTotal.toFloat()).coerceIn(0f, 1f)
    val animatedFraction by animateFloatAsState(
        targetValue = fraction,
        animationSpec = tween(durationMillis = 350),
        label = "timerFraction"
    )

    val isTimeUp = remainingSeconds <= 0
    val isLowTime = !isTimeUp && (remainingSeconds <= 60 || fraction <= 0.20f)

    val timerAccentColor by animateColorAsState(
        targetValue = when {
            isTimeUp -> appColors.statusDanger
            isLowTime -> appColors.statusWarning
            !isRunning -> appColors.royalBlueText
            else -> appColors.twoJuzText
        },
        animationSpec = tween(durationMillis = 250),
        label = "timerAccent"
    )
    val timerBgColor by animateColorAsState(
        targetValue = when {
            isTimeUp -> appColors.statusDangerBg
            isLowTime -> appColors.statusWarningBg
            !isRunning -> appColors.royalBlueBg
            else -> appColors.twoJuzBg
        },
        animationSpec = tween(durationMillis = 250),
        label = "timerBg"
    )
    val timerBorderColor by animateColorAsState(
        targetValue = when {
            isTimeUp -> appColors.statusDangerBorder
            isLowTime -> appColors.statusWarningBorder
            !isRunning -> appColors.royalBlueBorder
            else -> appColors.twoJuzBorder
        },
        animationSpec = tween(durationMillis = 250),
        label = "timerBorder"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(timerBgColor)
            .testTag("exam_countdown_timer_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(timerAccentColor.copy(alpha = 0.14f))
                        .border(1.dp, timerBorderColor, RoundedCornerShape(9.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isTimeUp) Icons.Default.WarningAmber else Icons.Default.Timer,
                        contentDescription = null,
                        tint = timerAccentColor,
                        modifier = Modifier.size(17.dp)
                    )
                }

                Text(
                    text = formatClearCountdown(remainingSeconds),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    ),
                    color = timerAccentColor,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.testTag("countdown_timer_text")
                )

                Text(
                    text = when {
                        isTimeUp -> "انتهى وقت المراجعة!"
                        !isRunning -> "متوقف مؤقتاً"
                        isLowTime -> "اقترب انتهاء الوقت"
                        else -> "مؤقت المراجعة"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = timerAccentColor.copy(alpha = 0.92f),
                    maxLines = 1
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                // زر واضح لإيقاف واستئناف المؤقت الزمني
                Surface(
                    onClick = onTogglePauseResume,
                    enabled = !isTimeUp,
                    shape = RoundedCornerShape(9.dp),
                    color = if (isRunning) {
                        appColors.cardBackground
                    } else {
                        appColors.primaryAction
                    },
                    border = BorderStroke(
                        1.dp,
                        if (isRunning) timerBorderColor else appColors.primaryAction
                    ),
                    modifier = Modifier
                        .height(32.dp)
                        .testTag("timer_pause_resume_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isRunning) "إيقاف المؤقت" else "استئناف المؤقت",
                            tint = if (isRunning) timerAccentColor else Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (isRunning) "إيقاف" else "استئناف",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1,
                            softWrap = false,
                            color = if (isRunning) timerAccentColor else Color.White
                        )
                    }
                }

                IconButton(
                    onClick = onResetTimer,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(appColors.cardBackground)
                        .border(1.dp, timerBorderColor, RoundedCornerShape(9.dp))
                        .testTag("timer_reset_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "إعادة ضبط المؤقت",
                        tint = timerAccentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }

                IconButton(
                    onClick = onHideTimer,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(appColors.cardBackground)
                        .border(1.dp, appColors.cardBorder, RoundedCornerShape(9.dp))
                        .testTag("timer_hide_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.VisibilityOff,
                        contentDescription = "إخفاء المؤقت",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }

        LinearProgressIndicator(
            progress = { animatedFraction },
            color = timerAccentColor,
            trackColor = timerAccentColor.copy(alpha = 0.16f),
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
        )
    }
}
