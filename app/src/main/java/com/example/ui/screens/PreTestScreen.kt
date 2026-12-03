package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.FormatAlignRight
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.bank.QuranQuestionBank
import com.example.data.local.ModelUsageEntity
import com.example.data.local.StudentExamResultEntity
import com.example.data.repository.MushafLineCalculator
import com.example.ui.components.EmeraldPrimaryButton
import com.example.ui.components.heroGeometricBackdrop
import com.example.ui.components.toClearDigits
import com.example.ui.theme.EmeraldHeroGradientEnd
import com.example.ui.theme.EmeraldHeroGradientMid
import com.example.ui.theme.EmeraldHeroGradientStart
import com.example.ui.theme.LocalAppColors
import com.example.ui.theme.WarmRoyalGold
import com.example.ui.theme.WarmRoyalGoldSoft
import com.example.ui.viewmodel.ExamViewModel

data class SavedStudentProfile(
    val studentName: String,
    val lastExamTimestamp: Long,
    val lastIsPassed: Boolean,
    val lastMemorizationErrors: Int,
    val lastTajweedErrors: Int,
    val lastJuzName: String,
    val examsCount: Int
)

fun buildSavedStudentProfiles(results: List<StudentExamResultEntity>): List<SavedStudentProfile> {
    if (results.isEmpty()) return emptyList()
    return results
        .groupBy { it.studentName.trim() }
        .filterKeys { it.isNotEmpty() }
        .map { (name, exams) ->
            val sorted = exams.sortedByDescending { it.timestamp }
            val latest = sorted.first()
            SavedStudentProfile(
                studentName = name,
                lastExamTimestamp = latest.timestamp,
                lastIsPassed = latest.isPassed,
                lastMemorizationErrors = latest.memorizationErrors,
                lastTajweedErrors = latest.tajweedErrors,
                lastJuzName = latest.juzName,
                examsCount = sorted.size
            )
        }
        .sortedByDescending { it.lastExamTimestamp }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PreTestScreen(
    studentName: String,
    studentNameError: Boolean,
    studentResults: List<StudentExamResultEntity>,
    modelUsages: List<ModelUsageEntity>,
    questionsCountPerExam: Int = ExamViewModel.DEFAULT_QUESTIONS_COUNT,
    defaultLinesPerQuestion: Int = MushafLineCalculator.DEFAULT_LINES,
    examDurationMinutes: Int = ExamViewModel.DEFAULT_EXAM_DURATION_MINUTES,
    onStudentNameChange: (String) -> Unit,
    onChangeQuestionsCount: (Int) -> Unit = {},
    onChangeDefaultLines: (Int) -> Unit = {},
    onStartNewExam: () -> Unit,
    onOpenStudentHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val appColors = LocalAppColors.current
    val haptic = LocalHapticFeedback.current
    val scrollState = rememberScrollState()
    val passedCount = studentResults.count { it.isPassed }
    val totalModels = QuranQuestionBank.totalApprovedModelsCount
    var showQuickPickLines by remember { mutableStateOf(false) }

    val savedProfiles = remember(studentResults) {
        buildSavedStudentProfiles(studentResults)
    }

    val trimmedInput = studentName.trim()

    val matchingProfiles = remember(savedProfiles, trimmedInput) {
        if (savedProfiles.isEmpty()) {
            emptyList()
        } else if (trimmedInput.isEmpty()) {
            savedProfiles.take(3)
        } else {
            savedProfiles.filter { profile ->
                profile.studentName.contains(trimmedInput, ignoreCase = true) &&
                    profile.studentName != trimmedInput
            }.take(3)
        }
    }

    val exactMatchedProfile = remember(savedProfiles, trimmedInput) {
        if (trimmedInput.isEmpty()) null
        else savedProfiles.firstOrNull { it.studentName.equals(trimmedInput, ignoreCase = true) }
    }

    val errorScale by animateFloatAsState(
        targetValue = if (studentNameError) 1.015f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioHighBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "errorScale"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1) شريط تعريفي زمردي مدمج وصغير بدون تكرار اسم المدرسة أو الشعار الكبير
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("compact_intro_strip"),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = EmeraldHeroGradientStart),
                elevation = CardDefaults.cardElevation(defaultElevation = if (appColors.isDark) 2.dp else 3.5.dp),
                border = BorderStroke(1.dp, WarmRoyalGold.copy(alpha = 0.55f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    EmeraldHeroGradientStart,
                                    EmeraldHeroGradientMid,
                                    EmeraldHeroGradientEnd
                                )
                            )
                        )
                        .heroGeometricBackdrop()
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(WarmRoyalGold.copy(alpha = 0.22f))
                                    .border(1.dp, WarmRoyalGoldSoft.copy(alpha = 0.55f), RoundedCornerShape(9.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = null,
                                    tint = WarmRoyalGoldSoft,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = "منصة التقييم والاختبار الرقمي المعتمدة",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Surface(
                            color = Color.White.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.32f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.OfflinePin,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "بدون إنترنت",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    maxLines = 1,
                                    softWrap = false,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }

            // 2) شريط الإحصائيات المدمج في سطر واحد رفيع (Compact Stats Row)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("compact_stats_row"),
                color = appColors.cardBackground,
                shape = RoundedCornerShape(13.dp),
                shadowElevation = if (appColors.isDark) 0.dp else 2.dp,
                border = BorderStroke(1.dp, appColors.cardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CompactStatCell(
                        icon = Icons.Default.FactCheck,
                        label = "الاختبارات",
                        value = studentResults.size.toClearDigits(),
                        accentColor = appColors.royalBlueText,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(20.dp)
                            .background(appColors.cardBorder)
                    )
                    CompactStatCell(
                        icon = Icons.Default.CheckCircle,
                        label = "المجتازون",
                        value = passedCount.toClearDigits(),
                        accentColor = appColors.twoJuzText,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(20.dp)
                            .background(appColors.cardBorder)
                    )
                    CompactStatCell(
                        icon = Icons.Default.Layers,
                        label = "النماذج",
                        value = totalModels.toClearDigits(),
                        accentColor = appColors.singleJuzText,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 3) بطاقة بيانات الطالب المختصرة: حقل الاسم + زر البدء مباشرة بدون نصوص زائدة
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .scale(errorScale),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = appColors.cardBackground),
                elevation = CardDefaults.cardElevation(defaultElevation = if (appColors.isDark) 2.dp else 3.5.dp),
                border = BorderStroke(
                    width = if (studentNameError) 1.5.dp else 1.dp,
                    color = if (studentNameError) MaterialTheme.colorScheme.error else appColors.cardBorder
                )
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
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(appColors.twoJuzBg)
                                    .border(1.dp, appColors.twoJuzBorder, RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = appColors.twoJuzText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = "بيانات الطالب المختبَر",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        OutlinedTextField(
                            value = studentName,
                            onValueChange = onStudentNameChange,
                            placeholder = {
                                Text(
                                    text = "أدخل اسم الطالب...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                    contentDescription = null,
                                    tint = appColors.accentIcon,
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            trailingIcon = {
                                if (studentName.isNotEmpty()) {
                                    IconButton(onClick = { onStudentNameChange("") }) {
                                        Icon(
                                            imageVector = Icons.Default.Clear,
                                            contentDescription = "مسح الاسم",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            },
                            isError = studentNameError,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { onStartNewExam() }),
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
                                .heightIn(min = 54.dp)
                                .testTag("student_name_input")
                        )

                        AnimatedVisibility(visible = exactMatchedProfile != null) {
                            exactMatchedProfile?.let { profile ->
                                CompactMatchedStudentBadge(profile = profile)
                            }
                        }

                        AnimatedVisibility(visible = matchingProfiles.isNotEmpty()) {
                            FlowRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("student_autocomplete_list"),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                matchingProfiles.forEach { profile ->
                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(9.dp))
                                            .clickable { onStudentNameChange(profile.studentName) },
                                        color = appColors.subtleSurface,
                                        shape = RoundedCornerShape(9.dp),
                                        border = BorderStroke(1.dp, appColors.cardBorder)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (profile.lastIsPassed) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                                contentDescription = null,
                                                tint = if (profile.lastIsPassed) appColors.statusSuccess else appColors.statusDanger,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                text = profile.studentName,
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontWeight = FontWeight.SemiBold
                                                ),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        AnimatedVisibility(visible = studentNameError) {
                            Surface(
                                color = appColors.statusDangerBg,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, appColors.statusDangerBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ErrorOutline,
                                        contentDescription = null,
                                        tint = appColors.statusDanger,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = stringResource(R.string.student_name_error),
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = appColors.statusDanger
                                    )
                                }
                            }
                        }

                        // صف Bento من عمودين متساويين: عدد الأسئلة + عدد الأسطر (1..15) بدون قص للأزرار
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("setup_bento_controls_row"),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SetupBentoStepperCard(
                                title = "عدد الأسئلة",
                                icon = Icons.Default.FormatListNumbered,
                                valueDisplay = MushafLineCalculator.formatQuestionsArabic(questionsCountPerExam),
                                canDecrement = questionsCountPerExam > ExamViewModel.MIN_QUESTIONS_COUNT,
                                canIncrement = questionsCountPerExam < ExamViewModel.MAX_QUESTIONS_COUNT,
                                onDecrement = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onChangeQuestionsCount(questionsCountPerExam - 1)
                                },
                                onIncrement = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onChangeQuestionsCount(questionsCountPerExam + 1)
                                },
                                accentBg = appColors.twoJuzBg,
                                accentBorder = appColors.twoJuzBorder,
                                accentText = appColors.twoJuzText,
                                cardTestTag = "setup_questions_count_card",
                                decrementTestTag = "setup_questions_dec_btn",
                                incrementTestTag = "setup_questions_inc_btn",
                                valueTestTag = "setup_questions_value",
                                modifier = Modifier.weight(1f)
                            )

                            SetupBentoStepperCard(
                                title = "عدد الأسطر",
                                icon = Icons.Default.FormatAlignRight,
                                valueDisplay = MushafLineCalculator.formatLinesArabic(defaultLinesPerQuestion),
                                canDecrement = defaultLinesPerQuestion > MushafLineCalculator.MIN_LINES,
                                canIncrement = defaultLinesPerQuestion < MushafLineCalculator.MAX_LINES,
                                onDecrement = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onChangeDefaultLines(defaultLinesPerQuestion - 1)
                                },
                                onIncrement = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onChangeDefaultLines(defaultLinesPerQuestion + 1)
                                },
                                onBadgeClick = { showQuickPickLines = !showQuickPickLines },
                                isBadgeExpanded = showQuickPickLines,
                                accentBg = appColors.singleJuzBg,
                                accentBorder = appColors.singleJuzBorder,
                                accentText = appColors.singleJuzText,
                                cardTestTag = "setup_lines_count_card",
                                decrementTestTag = "setup_lines_dec_btn",
                                incrementTestTag = "setup_lines_inc_btn",
                                valueTestTag = "setup_lines_value_badge",
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // شريط اختيار سريع لقيم الأسطر الشائعة (3، 5، 7، 10، 15) عند الضغط على شارة العدد
                        AnimatedVisibility(
                            visible = showQuickPickLines,
                            enter = expandVertically(tween(200)) + fadeIn(tween(180)),
                            exit = shrinkVertically(tween(180)) + fadeOut(tween(140))
                        ) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("setup_lines_quick_pick_row"),
                                color = appColors.subtleSurface,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, appColors.singleJuzBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 7.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "اختيار سريع:",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                    MushafLineCalculator.QUICK_PICK_LINES.forEach { preset ->
                                        val selected = preset == defaultLinesPerQuestion
                                        Surface(
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onChangeDefaultLines(preset)
                                                showQuickPickLines = false
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("quick_pick_lines_$preset"),
                                            shape = RoundedCornerShape(9.dp),
                                            color = if (selected) appColors.primaryAction else appColors.cardBackground,
                                            border = BorderStroke(
                                                1.dp,
                                                if (selected) appColors.primaryActionEnd else appColors.cardBorder
                                            )
                                        ) {
                                            Box(
                                                modifier = Modifier.padding(vertical = 6.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = preset.toClearDigits(),
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    softWrap = false
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        val ctaSummaryText = remember(
                            questionsCountPerExam,
                            defaultLinesPerQuestion,
                            examDurationMinutes
                        ) {
                            val qPart = MushafLineCalculator.formatQuestionsArabic(questionsCountPerExam)
                            val lPart = MushafLineCalculator.formatLinesArabic(defaultLinesPerQuestion)
                            val tPart = "${examDurationMinutes.toClearDigits()} د"
                            "$qPart • $lPart • $tPart"
                        }

                        EmeraldPrimaryButton(
                            onClick = onStartNewExam,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp)
                                .testTag("start_new_exam_button")
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(19.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "ابدأ الاختبار واختيار القسم",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontSize = 14.5.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                        color = Color.White
                                    )
                                }
                                Text(
                                    text = ctaSummaryText,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = WarmRoyalGoldSoft,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("start_exam_cta_summary")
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
private fun SetupBentoStepperCard(
    title: String,
    icon: ImageVector,
    valueDisplay: String,
    canDecrement: Boolean,
    canIncrement: Boolean,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    accentBg: Color,
    accentBorder: Color,
    accentText: Color,
    cardTestTag: String,
    decrementTestTag: String,
    incrementTestTag: String,
    valueTestTag: String,
    modifier: Modifier = Modifier,
    onBadgeClick: (() -> Unit)? = null,
    isBadgeExpanded: Boolean = false
) {
    val appColors = LocalAppColors.current

    Surface(
        modifier = modifier.testTag(cardTestTag),
        color = appColors.subtleSurface,
        shape = RoundedCornerShape(13.dp),
        border = BorderStroke(1.dp, appColors.cardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 9.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentText,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Surface(
                    onClick = onDecrement,
                    enabled = canDecrement,
                    shape = RoundedCornerShape(9.dp),
                    color = if (canDecrement) appColors.cardBackground else appColors.subtleSurface,
                    border = BorderStroke(
                        1.dp,
                        if (canDecrement) appColors.cardBorder else appColors.cardBorder.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier
                        .size(34.dp)
                        .testTag(decrementTestTag)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Remove,
                            contentDescription = "إنقاص $title",
                            tint = if (canDecrement) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                            },
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .then(
                            if (onBadgeClick != null) Modifier.clickable(onClick = onBadgeClick) else Modifier
                        )
                        .testTag(valueTestTag),
                    color = accentBg,
                    shape = RoundedCornerShape(9.dp),
                    border = BorderStroke(1.dp, accentBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AnimatedContent(
                            targetState = valueDisplay,
                            transitionSpec = {
                                (fadeIn(tween(150)) + slideInVertically(tween(150)) { -it / 3 })
                                    .togetherWith(fadeOut(tween(120)) + slideOutVertically(tween(120)) { it / 3 })
                            },
                            label = "bentoValueTransition"
                        ) { displayed ->
                            Text(
                                text = displayed,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = accentText,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (onBadgeClick != null) {
                            Icon(
                                imageVector = if (isBadgeExpanded) {
                                    Icons.Default.KeyboardArrowUp
                                } else {
                                    Icons.Default.KeyboardArrowDown
                                },
                                contentDescription = "اختيار سريع لعدد الأسطر",
                                tint = accentText,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }

                Surface(
                    onClick = onIncrement,
                    enabled = canIncrement,
                    shape = RoundedCornerShape(9.dp),
                    color = if (canIncrement) accentBg else appColors.subtleSurface,
                    border = BorderStroke(
                        1.dp,
                        if (canIncrement) accentBorder else appColors.cardBorder.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier
                        .size(34.dp)
                        .testTag(incrementTestTag)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "زيادة $title",
                            tint = if (canIncrement) {
                                accentText
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                            },
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactStatCell(
    icon: ImageVector,
    label: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = "$label:",
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            softWrap = false
        )
        Spacer(modifier = Modifier.width(3.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 13.5.sp,
                fontWeight = FontWeight.ExtraBold
            ),
            color = accentColor,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun CompactMatchedStudentBadge(
    profile: SavedStudentProfile
) {
    val appColors = LocalAppColors.current
    val statusColor = if (profile.lastIsPassed) appColors.statusSuccess else appColors.statusDanger
    val statusBg = if (profile.lastIsPassed) appColors.statusSuccessBg else appColors.statusDangerBg
    val statusBorder = if (profile.lastIsPassed) appColors.statusSuccessBorder else appColors.statusDangerBorder

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("matched_student_summary_banner"),
        color = statusBg,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, statusBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = if (profile.lastIsPassed) Icons.Default.CheckCircle else Icons.Default.Cancel,
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "طالب مسجل (${profile.examsCount.toClearDigits()} اختبار) • ${profile.lastJuzName}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = if (profile.lastIsPassed) "ناجح" else "لم يجتز",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = statusColor,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}
