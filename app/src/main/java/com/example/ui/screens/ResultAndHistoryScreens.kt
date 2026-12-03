package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.StudentExamResultEntity
import com.example.data.model.ExamReportFormatter
import com.example.data.model.GeneratedExamModel
import com.example.data.model.QuestionEvaluation
import com.example.data.model.QuranQuestion
import com.example.ui.components.EmeraldPrimaryButton
import com.example.ui.components.GoldenConfettiOverlay
import com.example.ui.components.SchoolLogoFrame
import com.example.ui.components.copyTextToClipboard
import com.example.ui.components.formatArabicDate
import com.example.ui.components.heroGeometricBackdrop
import com.example.ui.components.playExamCompletionSoundEffect
import com.example.ui.components.shareTextReport
import com.example.ui.components.toArabicDigits
import com.example.ui.components.toClearDigits
import com.example.ui.theme.EmeraldHeroGradientEnd
import com.example.ui.theme.EmeraldHeroGradientMid
import com.example.ui.theme.EmeraldHeroGradientStart
import com.example.ui.theme.LocalAppColors
import com.example.ui.theme.WarmRoyalGoldSoft
import kotlinx.coroutines.delay

@Composable
fun ResultScreen(
    result: StudentExamResultEntity,
    examModel: GeneratedExamModel,
    isSoundEnabled: Boolean = true,
    onStartNewStudent: () -> Unit,
    onOpenHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onStartNewStudent)

    val appColors = LocalAppColors.current
    val context = LocalContext.current
    var cardVisible by remember { mutableStateOf(false) }
    var copiedFeedback by remember { mutableStateOf(false) }

    LaunchedEffect(result.id, result.timestamp) {
        cardVisible = true
        playExamCompletionSoundEffect(
            isPassed = result.isPassed,
            isSoundEnabled = isSoundEnabled
        )
    }

    LaunchedEffect(copiedFeedback) {
        if (copiedFeedback) {
            delay(1800L)
            copiedFeedback = false
        }
    }

    val displayEvaluations = remember(result.questionErrorsJson, examModel) {
        val decoded = ExamReportFormatter.decodeEvaluations(result.questionErrorsJson)
        if (decoded.isNotEmpty()) decoded else ExamReportFormatter.initialEvaluationsFor(examModel)
    }
    val questionsByOrder = remember(examModel) {
        examModel.questions.associateBy { it.questionOrder }
    }
    val whatsappReport = remember(result, examModel, displayEvaluations) {
        ExamReportFormatter.formatWhatsAppResultCard(
            result = result,
            modelDisplayTitle = examModel.modelArabicTitle,
            evaluations = displayEvaluations
        )
    }

    val cardScale by animateFloatAsState(
        targetValue = if (cardVisible) 1f else 0.92f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "resultCardSpringScale"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "badgePulse")
    val badgePulse by infiniteTransition.animateFloat(
        initialValue = 0.98f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "badgeScale"
    )

    val statusColor = if (result.isPassed) appColors.statusSuccess else appColors.statusDanger
    val statusBg = if (result.isPassed) appColors.statusSuccessBg else appColors.statusDangerBg
    val statusBorder = if (result.isPassed) appColors.statusSuccessBorder else appColors.statusDangerBorder

    val scrollState = rememberScrollState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        if (result.isPassed) {
            GoldenConfettiOverlay(modifier = Modifier.fillMaxSize())
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .scale(cardScale),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = appColors.cardBackground
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = if (appColors.isDark) 3.dp else 4.5.dp),
                border = BorderStroke(1.2.dp, statusBorder)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // ترويسة بطاقة النتيجة بتدرج لوني فخم (زمردي تركوازي للنجاح / قرمزي راقٍ لعدم الاجتياز)
                    val headerGradient = if (result.isPassed) {
                        listOf(EmeraldHeroGradientStart, EmeraldHeroGradientMid, EmeraldHeroGradientEnd)
                    } else {
                        listOf(Color(0xFF991B1B), Color(0xFFB91C1C), Color(0xFFDC2626))
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(colors = headerGradient))
                            .heroGeometricBackdrop()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SchoolLogoFrame(
                                size = 66.dp,
                                cornerRadius = 15.dp,
                                highlightedBorder = true,
                                modifier = Modifier.scale(badgePulse)
                            )

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Surface(
                                    color = Color.White.copy(alpha = 0.18f),
                                    shape = RoundedCornerShape(9.dp),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.42f))
                                ) {
                                    Text(
                                        text = if (result.isPassed) {
                                            "ناجح ومجتاز للاختبار ✅"
                                        } else {
                                            "لم يجتز الاختبار ❌"
                                        },
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }

                                Text(
                                    text = result.studentName,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = Color.White
                                )

                                Text(
                                    text = "${result.juzName} • ${examModel.modelArabicTitle}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = if (result.isPassed) WarmRoyalGoldSoft else Color.White.copy(alpha = 0.88f)
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // ملخص الأخطاء فقط (الحفظ + التجويد) بدون أي حقل درجة أو نسبة مئوية
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ResultMetricBox(
                                label = "أخطاء الحفظ",
                                value = "${result.memorizationErrors.toClearDigits()} / ${ExamReportFormatter.MAX_ALLOWED_ERRORS}",
                                isGood = result.memorizationErrors <= ExamReportFormatter.MAX_ALLOWED_ERRORS,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                            ResultMetricBox(
                                label = "أخطاء التجويد",
                                value = "${result.tajweedErrors.toClearDigits()} / ${ExamReportFormatter.MAX_ALLOWED_ERRORS}",
                                isGood = result.tajweedErrors <= ExamReportFormatter.MAX_ALLOWED_ERRORS,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }

                        // عرض جميع أسئلة النموذج بالتفصيل (المكتملة بدون أخطاء والتي بها أخطاء مع الدرجة المستحقة لكل سؤال)
                        AllQuestionsDetailedReportCard(
                            evaluations = displayEvaluations,
                            examQuestionsByOrder = questionsByOrder
                        )

                        EmeraldPrimaryButton(
                            onClick = onStartNewStudent,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("test_new_student_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.PersonAdd,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.test_new_student_btn),
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.White
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    shareTextReport(
                                        context = context,
                                        title = "نتيجة الطالب ${result.studentName}",
                                        reportBody = whatsappReport
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = appColors.twoJuzBg,
                                    contentColor = appColors.twoJuzText
                                ),
                                border = BorderStroke(1.dp, appColors.twoJuzBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .testTag("share_result_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = null,
                                    tint = appColors.twoJuzText,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "مشاركة",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = appColors.twoJuzText
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    if (copyTextToClipboard(context, "بطاقة النتيجة", whatsappReport)) {
                                        copiedFeedback = true
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (copiedFeedback) appColors.statusSuccessBg else appColors.singleJuzBg,
                                    contentColor = if (copiedFeedback) appColors.statusSuccess else appColors.singleJuzText
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    if (copiedFeedback) appColors.statusSuccessBorder else appColors.singleJuzBorder
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .testTag("copy_result_button")
                            ) {
                                Icon(
                                    imageVector = if (copiedFeedback) Icons.Default.Check else Icons.Default.ContentCopy,
                                    contentDescription = null,
                                    tint = if (copiedFeedback) appColors.statusSuccess else appColors.singleJuzText,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (copiedFeedback) "تم النسخ" else "نسخ",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = if (copiedFeedback) appColors.statusSuccess else appColors.singleJuzText
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = onOpenHistory,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = appColors.royalBlueBg,
                                contentColor = appColors.royalBlueDeepText
                            ),
                            border = BorderStroke(1.2.dp, appColors.royalBlueBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("result_view_history_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = null,
                                tint = appColors.royalBlueDeepText,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "سجل الطلاب المختبَرين",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = appColors.royalBlueDeepText
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AllQuestionsDetailedReportCard(
    evaluations: List<QuestionEvaluation>,
    examQuestionsByOrder: Map<Int, QuranQuestion>
) {
    val appColors = LocalAppColors.current
    val perfectCount = remember(evaluations) { evaluations.count { !it.hasErrors } }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("questions_detailed_report_card"),
        color = appColors.subtleSurface,
        shape = RoundedCornerShape(15.dp),
        border = BorderStroke(1.dp, appColors.cardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // ترويسة قسم تفصيل جميع الأسئلة
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "تفصيل جميع أسئلة النموذج (${evaluations.size.toClearDigits()})",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Surface(
                    color = if (perfectCount == evaluations.size && evaluations.isNotEmpty()) {
                        appColors.statusSuccessBg
                    } else {
                        appColors.royalBlueBg
                    },
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(
                        1.dp,
                        if (perfectCount == evaluations.size && evaluations.isNotEmpty()) {
                            appColors.statusSuccessBorder
                        } else {
                            appColors.royalBlueBorder
                        }
                    )
                ) {
                    Text(
                        text = "${perfectCount.toClearDigits()}/${evaluations.size.toClearDigits()} بدون أخطاء",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (perfectCount == evaluations.size && evaluations.isNotEmpty()) {
                            appColors.statusSuccess
                        } else {
                            appColors.royalBlueDeepText
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            // بطاقة تفصيلية مستقلة لكل سؤال اختبره الطالب (صحيح تماماً أو به أخطاء)
            evaluations.forEach { qEval ->
                val isClean = !qEval.hasErrors
                val questionScore = ExamReportFormatter.calculateQuestionScore(qEval)
                val matchedQuestion = examQuestionsByOrder[qEval.questionOrder]

                val scoreAccent = when {
                    questionScore == ExamReportFormatter.MAX_QUESTION_SCORE -> appColors.statusSuccess
                    questionScore >= 6 -> appColors.statusWarning
                    else -> appColors.statusDanger
                }
                val scoreBg = when {
                    questionScore == ExamReportFormatter.MAX_QUESTION_SCORE -> appColors.statusSuccessBg
                    questionScore >= 6 -> appColors.statusWarningBg
                    else -> appColors.statusDangerBg
                }
                val scoreBorder = when {
                    questionScore == ExamReportFormatter.MAX_QUESTION_SCORE -> appColors.statusSuccessBorder
                    questionScore >= 6 -> appColors.statusWarningBorder
                    else -> appColors.statusDangerBorder
                }

                val itemBorder = if (isClean) {
                    appColors.statusSuccessBorder.copy(alpha = 0.75f)
                } else {
                    scoreBorder.copy(alpha = 0.85f)
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("result_question_card_${qEval.questionOrder}"),
                    color = appColors.cardBackground,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, itemBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(11.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        // الصف الأول: رقم السؤال + السورة + الدرجة المستحقة لكل سؤال
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Surface(
                                    color = if (isClean) appColors.statusSuccess else scoreAccent,
                                    shape = RoundedCornerShape(7.dp)
                                ) {
                                    Text(
                                        text = "س${qEval.questionOrder.toClearDigits()}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = qEval.surahTitle.ifBlank { qEval.questionTitle },
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    val stopDisplay = matchedQuestion?.toLabel?.ifBlank { qEval.stopSummary }
                                        ?: qEval.stopSummary
                                    val rangeSummary = when {
                                        matchedQuestion != null -> "${matchedQuestion.fromLabel} ← $stopDisplay"
                                        stopDisplay.isNotBlank() -> stopDisplay
                                        else -> ""
                                    }
                                    if (rangeSummary.isNotBlank()) {
                                        Text(
                                            text = rangeSummary,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(6.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                // شارة عدد الأسطر لكل سؤال
                                Surface(
                                    color = appColors.singleJuzBg,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, appColors.singleJuzBorder)
                                ) {
                                    Text(
                                        text = com.example.data.repository.MushafLineCalculator
                                            .formatLinesArabic(qEval.lineCount),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        maxLines = 1,
                                        softWrap = false,
                                        color = appColors.singleJuzText,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                                    )
                                }

                                // شارة الدرجة المستحقة للسؤال
                                Surface(
                                    color = scoreBg,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, scoreBorder)
                                ) {
                                    Text(
                                        text = "الدرجة: ${questionScore.toClearDigits()}/${ExamReportFormatter.MAX_QUESTION_SCORE}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        maxLines = 1,
                                        softWrap = false,
                                        color = scoreAccent,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        // بداية المقطع القرآني للتعريف الدقيق بالسؤال
                        if (qEval.verseExcerpt.isNotBlank()) {
                            Text(
                                text = "«${qEval.verseExcerpt}»",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.Medium
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // حالة القراءة (مكتمل بدون أخطاء / أو عدد أخطاء الحفظ والتجويد)
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (isClean) {
                                Surface(
                                    color = appColors.statusSuccessBg,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, appColors.statusSuccessBorder)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = appColors.statusSuccess,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "مكتمل بدون أخطاء",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = appColors.statusSuccess
                                        )
                                    }
                                }
                            } else {
                                Surface(
                                    color = scoreBg,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, scoreBorder)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.WarningAmber,
                                            contentDescription = null,
                                            tint = scoreAccent,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "أخطاء: ${qEval.totalErrors.toClearDigits()}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = scoreAccent
                                        )
                                    }
                                }

                                Surface(
                                    color = if (qEval.memorizationErrors > 0) appColors.statusWarningBg else appColors.neutralBadgeBg,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        if (qEval.memorizationErrors > 0) appColors.statusWarningBorder else appColors.neutralBadgeBorder
                                    )
                                ) {
                                    Text(
                                        text = "حفظ: ${qEval.memorizationErrors.toClearDigits()}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (qEval.memorizationErrors > 0) appColors.statusWarning else appColors.neutralBadgeText,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }

                                Surface(
                                    color = if (qEval.tajweedErrors > 0) appColors.statusWarningBg else appColors.neutralBadgeBg,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        if (qEval.tajweedErrors > 0) appColors.statusWarningBorder else appColors.neutralBadgeBorder
                                    )
                                ) {
                                    Text(
                                        text = "تجويد: ${qEval.tajweedErrors.toClearDigits()}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (qEval.tajweedErrors > 0) appColors.statusWarning else appColors.neutralBadgeText,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        // التنبيهات والملاحظات المسجلة على السؤال (إن وُجدت)
                        if (qEval.note.isNotBlank()) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = appColors.subtleSurface,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, appColors.cardBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.EditNote,
                                        contentDescription = null,
                                        tint = appColors.accentIcon,
                                        modifier = Modifier
                                            .size(16.dp)
                                            .padding(top = 1.dp)
                                    )
                                    Text(
                                        text = "تنبيه: ${qEval.note.trim()}",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = FontWeight.Medium
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultMetricBox(
    label: String,
    value: String,
    isGood: Boolean,
    modifier: Modifier = Modifier
) {
    val appColors = LocalAppColors.current
    val accent = if (isGood) appColors.statusSuccess else appColors.statusDanger
    val bg = if (isGood) appColors.statusSuccessBg else appColors.statusDangerBg
    val border = if (isGood) appColors.statusSuccessBorder else appColors.statusDangerBorder

    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, border)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(accent)
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 12.dp, horizontal = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 23.sp
                    ),
                    color = accent,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.82f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun StudentHistoryScreen(
    results: List<StudentExamResultEntity>,
    onDeleteResult: (Long) -> Unit,
    onClearAllResults: () -> Unit,
    onResetModelUsages: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val appColors = LocalAppColors.current
    val context = LocalContext.current
    var filterTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var showClearConfirmDialog by remember { mutableStateOf(false) }
    var showResetModelsDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var statusToastMessage by remember { mutableStateOf<String?>(null) }
    // حالة فتح وإغلاق مستقلة لكل بطاقة طالب (الوضع الافتراضي: جميع البطاقات مطوية)
    var expandedCardIds by remember { mutableStateOf(setOf<Long>()) }

    LaunchedEffect(statusToastMessage) {
        if (statusToastMessage != null) {
            delay(1800L)
            statusToastMessage = null
        }
    }

    val filteredResults = remember(results, filterTab, searchQuery) {
        val q = searchQuery.trim()
        results.filter { item ->
            val matchesTab = when (filterTab) {
                1 -> item.isPassed
                2 -> !item.isPassed
                else -> true
            }
            val matchesQuery = q.isEmpty() ||
                item.studentName.contains(q, ignoreCase = true) ||
                item.juzName.contains(q, ignoreCase = true) ||
                ExamReportFormatter.resolveModelDisplayTitle(item).contains(q, ignoreCase = true) ||
                item.modelNumber.toString().contains(q) ||
                item.modelNumber.toArabicDigits().contains(q)
            matchesTab && matchesQuery
        }
    }

    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            containerColor = appColors.cardBackground,
            shape = RoundedCornerShape(16.dp),
            title = {
                Text(
                    text = "تصدير سجل الطلاب المختبَرين",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "يشمل التصدير: اسم الطالب، المقرر، النموذج، التاريخ، النتيجة، أخطاء الحفظ، أخطاء التجويد، وتفصيل أخطاء كل سؤال.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedButton(
                        onClick = {
                            val textReport = ExamReportFormatter.formatFullHistoryTextReport(filteredResults)
                            shareTextReport(context, "سجل نتائج طلاب مدرسة عمرو بن العاص", textReport)
                            showExportDialog = false
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, appColors.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = null,
                            tint = appColors.accentIcon,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "مشاركة التقرير النصي الكامل",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            val textReport = ExamReportFormatter.formatFullHistoryTextReport(filteredResults)
                            if (copyTextToClipboard(context, "سجل نتائج الطلاب", textReport)) {
                                statusToastMessage = "تم نسخ التقرير النصي للحافظة"
                            }
                            showExportDialog = false
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, appColors.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = null,
                            tint = appColors.goldAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "نسخ التقرير النصي",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            val csvReport = ExamReportFormatter.formatFullHistoryCsv(filteredResults)
                            shareTextReport(context, "سجل النتائج بصيغة CSV (Excel)", csvReport)
                            showExportDialog = false
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, appColors.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.TableChart,
                            contentDescription = null,
                            tint = appColors.twoJuzText,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "تصدير جدول CSV (متوافق مع Excel)",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showExportDialog = false }) {
                    Text("إغلاق", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }

    if (showClearConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showClearConfirmDialog = false },
            containerColor = appColors.cardBackground,
            shape = RoundedCornerShape(16.dp),
            title = {
                Text(
                    text = "تأكيد مسح سجل الطلاب",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Text(
                    text = "هل أنت متأكد من رغبتك في مسح جميع نتائج الطلاب المسجلة؟",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearAllResults()
                        showClearConfirmDialog = false
                    }
                ) {
                    Text(
                        text = "نعم، مسح السجل",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = appColors.statusDanger
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirmDialog = false }) {
                    Text("إلغاء", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }

    if (showResetModelsDialog) {
        AlertDialog(
            onDismissRequest = { showResetModelsDialog = false },
            containerColor = appColors.cardBackground,
            shape = RoundedCornerShape(16.dp),
            title = {
                Text(
                    text = "تصفير عداد النماذج",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Text(
                    text = "هل ترغب في إعادة ضبط دورة التدوير الذكي لجميع النماذج المعتمدة؟",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetModelUsages()
                        showResetModelsDialog = false
                    }
                ) {
                    Text(
                        text = "تصفير النماذج",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = appColors.accentIcon
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetModelsDialog = false }) {
                    Text("إلغاء", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        statusToastMessage?.let { toast ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                color = appColors.statusSuccessBg,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, appColors.statusSuccessBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = appColors.statusSuccess,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = toast,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = appColors.statusSuccess
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { showResetModelsDialog = true },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = appColors.tealBg,
                    contentColor = appColors.tealText
                ),
                border = BorderStroke(1.dp, appColors.tealBorder),
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .testTag("reset_models_button")
            ) {
                Icon(
                    imageVector = Icons.Default.RestartAlt,
                    contentDescription = null,
                    tint = appColors.tealText,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = stringResource(R.string.reset_models_btn),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = appColors.tealText
                )
            }

            if (results.isNotEmpty()) {
                OutlinedButton(
                    onClick = { showExportDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = appColors.royalBlueBg,
                        contentColor = appColors.royalBlueDeepText
                    ),
                    border = BorderStroke(1.dp, appColors.royalBlueBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("export_history_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = null,
                        tint = appColors.royalBlueDeepText,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "تصدير السجل",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = appColors.royalBlueDeepText
                    )
                }

                OutlinedButton(
                    onClick = { showClearConfirmDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = appColors.statusDangerBg,
                        contentColor = appColors.statusDanger
                    ),
                    border = BorderStroke(1.dp, appColors.statusDangerBorder),
                    modifier = Modifier
                        .height(44.dp)
                        .testTag("clear_history_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteSweep,
                        contentDescription = "مسح السجل",
                        tint = appColors.statusDanger,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (results.isNotEmpty()) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = "ابحث سريعاً باسم الطالب أو القسم أو النموذج...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = appColors.accentIcon
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "مسح",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = appColors.primaryAction,
                    unfocusedBorderColor = appColors.cardBorder,
                    focusedContainerColor = appColors.cardBackground,
                    unfocusedContainerColor = appColors.cardBackground,
                    cursorColor = appColors.primaryAction
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("history_search_input")
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val tabs = listOf(
                0 to "الكل (${results.size.toClearDigits()})",
                1 to "المجتازون (${results.count { it.isPassed }.toClearDigits()})",
                2 to "غير المجتازين (${results.count { !it.isPassed }.toClearDigits()})"
            )
            tabs.forEach { (idx, label) ->
                val selected = filterTab == idx
                FilterChip(
                    selected = selected,
                    onClick = { filterTab = idx },
                    shape = RoundedCornerShape(12.dp),
                    label = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = appColors.cardBackground,
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        selectedContainerColor = appColors.primaryAction,
                        selectedLabelColor = Color.White
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = appColors.cardBorder,
                        selectedBorderColor = appColors.primaryAction
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (filteredResults.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        tint = appColors.accentIcon,
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = "لا توجد سجلات طلاب مطابقة حالياً",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("student_history_list")
            ) {
                items(filteredResults, key = { it.id }) { item ->
                    val isExpanded = item.id in expandedCardIds
                    StudentHistoryRecordCard(
                        item = item,
                        isExpanded = isExpanded,
                        onToggleExpand = {
                            expandedCardIds = if (isExpanded) {
                                expandedCardIds - item.id
                            } else {
                                expandedCardIds + item.id
                            }
                        },
                        onCopyCard = {
                            val cardText = ExamReportFormatter.formatWhatsAppResultCard(item)
                            if (copyTextToClipboard(context, "نتيجة ${item.studentName}", cardText)) {
                                statusToastMessage = "تم نسخ بطاقة نتيجة ${item.studentName}"
                            }
                        },
                        onShareCard = {
                            val cardText = ExamReportFormatter.formatWhatsAppResultCard(item)
                            shareTextReport(
                                context = context,
                                title = "نتيجة الطالب ${item.studentName}",
                                reportBody = cardText
                            )
                        },
                        onDelete = {
                            expandedCardIds = expandedCardIds - item.id
                            onDeleteResult(item.id)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun StudentHistoryRecordCard(
    item: StudentExamResultEntity,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onCopyCard: () -> Unit,
    onShareCard: () -> Unit,
    onDelete: () -> Unit
) {
    val appColors = LocalAppColors.current
    val statusColor = if (item.isPassed) appColors.statusSuccess else appColors.statusDanger
    val statusBg = if (item.isPassed) appColors.statusSuccessBg else appColors.statusDangerBg
    val statusBorder = if (item.isPassed) appColors.statusSuccessBorder else appColors.statusDangerBorder

    val modelDisplayTitle = remember(item.modelTitle, item.modelNumber) {
        ExamReportFormatter.resolveModelDisplayTitle(item)
    }
    val evaluations = remember(item.questionErrorsJson) {
        ExamReportFormatter.decodeEvaluations(item.questionErrorsJson)
    }
    val chevronRotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = tween(durationMillis = 240),
        label = "historyCardChevronRotation"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("history_student_card_${item.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = appColors.cardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = if (appColors.isDark) 2.dp else 3.dp),
        border = BorderStroke(1.dp, if (appColors.isDark) appColors.cardBorder else statusBorder.copy(alpha = 0.7f))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.5.dp)
                    .background(statusColor)
            )

            // الجزء العلوي المضغوط (قابل للضغط بالكامل لطي وتوسيع البطاقة)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = item.studentName,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${item.juzName} • $modelDisplayTitle",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = appColors.accentIcon
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Surface(
                        color = statusBg,
                        shape = RoundedCornerShape(9.dp),
                        border = BorderStroke(1.dp, statusBorder)
                    ) {
                        Text(
                            text = if (item.isPassed) "ناجح ومجتاز ✅" else "لم يجتز ❌",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = statusColor,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = appColors.neutralBadgeBg,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, appColors.neutralBadgeBorder)
                    ) {
                        Text(
                            text = "الحفظ: ${item.memorizationErrors.toClearDigits()}/${ExamReportFormatter.MAX_ALLOWED_ERRORS}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = if (item.memorizationErrors <= ExamReportFormatter.MAX_ALLOWED_ERRORS) {
                                appColors.statusSuccess
                            } else {
                                appColors.statusDanger
                            },
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }

                    Surface(
                        color = appColors.neutralBadgeBg,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, appColors.neutralBadgeBorder)
                    ) {
                        Text(
                            text = "التجويد: ${item.tajweedErrors.toClearDigits()}/${ExamReportFormatter.MAX_ALLOWED_ERRORS}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = if (item.tajweedErrors <= ExamReportFormatter.MAX_ALLOWED_ERRORS) {
                                appColors.statusSuccess
                            } else {
                                appColors.statusDanger
                            },
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    Text(
                        text = formatArabicDate(item.timestamp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // شريط التبديل الأنيق لفتح وإغلاق التفاصيل والإجراءات
                Surface(
                    onClick = onToggleExpand,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("history_card_toggle_${item.id}"),
                    color = if (isExpanded) appColors.twoJuzBg else appColors.subtleSurface,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(
                        1.dp,
                        if (isExpanded) appColors.twoJuzBorder else appColors.cardBorder
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isExpanded) "إخفاء التفاصيل" else "عرض تفاصيل الأسئلة والإجراءات",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (isExpanded) appColors.twoJuzText else appColors.accentIcon
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = if (isExpanded) "إخفاء التفاصيل" else "عرض التفاصيل",
                            tint = if (isExpanded) appColors.twoJuzText else appColors.accentIcon,
                            modifier = Modifier
                                .size(18.dp)
                                .rotate(chevronRotation)
                        )
                    }
                }
            }

            // الجزء المنسدل بحركة ناعمة: تفصيل جميع أسئلة النموذج + أزرار المشاركة والنسخ والحذف
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(animationSpec = tween(durationMillis = 260)) + fadeIn(tween(durationMillis = 200)),
                exit = shrinkVertically(animationSpec = tween(durationMillis = 220)) + fadeOut(tween(durationMillis = 150))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = appColors.subtleSurface,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, appColors.cardBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (evaluations.isEmpty()) {
                                Text(
                                    text = if (item.memorizationErrors == 0 && item.tajweedErrors == 0) {
                                        "تفصيل الأسئلة: لا توجد أخطاء في أي سؤال"
                                    } else {
                                        "تفصيل الأسئلة: محفوظ في ملخص الأخطاء أعلاه"
                                    },
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                Text(
                                    text = "تفصيل جميع أسئلة النموذج:",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                evaluations.forEach { qEval ->
                                    Text(
                                        text = ExamReportFormatter.formatSingleQuestionReportLine(qEval),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (!qEval.hasErrors) appColors.statusSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(thickness = 1.dp, color = appColors.cardBorder.copy(alpha = 0.7f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = onShareCard,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = appColors.twoJuzBg,
                                contentColor = appColors.twoJuzText
                            ),
                            border = BorderStroke(1.dp, appColors.twoJuzBorder),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = null,
                                tint = appColors.twoJuzText,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "مشاركة النتيجة",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = appColors.twoJuzText
                            )
                        }

                        OutlinedButton(
                            onClick = onCopyCard,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = appColors.singleJuzBg,
                                contentColor = appColors.singleJuzText
                            ),
                            border = BorderStroke(1.dp, appColors.singleJuzBorder),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = null,
                                tint = appColors.singleJuzText,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "نسخ البطاقة",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = appColors.singleJuzText
                            )
                        }

                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "حذف السجل",
                                tint = appColors.statusDanger,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
