package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.repository.QuranPassageState
import com.example.data.repository.QuranRangeParser
import com.example.data.repository.QuranSurahSection
import com.example.data.repository.QuranVersesRepository
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalAppColors

/**
 * زر "عرض الآيات" أسفل كل سؤال مع الصندوق النصي القابل للفتح والإغلاق
 * لعرض النص القرآني الكامل للمقطع المطلوب بخط واضح وكبير مع التشكيل لمتابعة قراءة الطالب.
 */
@Composable
fun QuranPassageExpander(
    isExpanded: Boolean,
    passageState: QuranPassageState,
    safeFontScale: Float,
    onToggleExpand: () -> Unit,
    onRetryLoad: () -> Unit,
    modifier: Modifier = Modifier
) {
    val appColors = LocalAppColors.current

    val buttonContainerColor by animateColorAsState(
        targetValue = if (isExpanded) appColors.primaryAction else appColors.twoJuzBg,
        animationSpec = tween(220),
        label = "showVersesBtnBg"
    )
    val buttonContentColor by animateColorAsState(
        targetValue = if (isExpanded) Color.White else appColors.twoJuzText,
        animationSpec = tween(220),
        label = "showVersesBtnContent"
    )
    val buttonBorderColor by animateColorAsState(
        targetValue = if (isExpanded) appColors.primaryActionEnd else appColors.twoJuzBorder,
        animationSpec = tween(220),
        label = "showVersesBtnBorder"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // زر عرض / إخفاء الآيات (ارتفاع 48dp+ لسهولة اللمس)
        Surface(
            onClick = onToggleExpand,
            shape = RoundedCornerShape(13.dp),
            color = buttonContainerColor,
            border = BorderStroke(1.2.dp, buttonBorderColor),
            shadowElevation = if (isExpanded) 2.dp else 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("toggle_show_verses_button")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (isExpanded) {
                            Icons.Default.VisibilityOff
                        } else {
                            Icons.AutoMirrored.Filled.MenuBook
                        },
                        contentDescription = null,
                        tint = buttonContentColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(
                            if (isExpanded) R.string.hide_full_ayat else R.string.show_full_ayat
                        ),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        ),
                        color = buttonContentColor
                    )
                }

                Icon(
                    imageVector = if (isExpanded) {
                        Icons.Default.KeyboardArrowUp
                    } else {
                        Icons.Default.KeyboardArrowDown
                    },
                    contentDescription = if (isExpanded) "إغلاق الآيات" else "فتح الآيات",
                    tint = buttonContentColor,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        // الصندوق النصي القابل للفتح والإغلاق تحت السؤال
        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically(animationSpec = tween(260)) + fadeIn(animationSpec = tween(220)),
            exit = shrinkVertically(animationSpec = tween(220)) + fadeOut(animationSpec = tween(180))
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("full_quran_verses_container"),
                shape = RoundedCornerShape(16.dp),
                color = appColors.mushafBg,
                border = BorderStroke(1.3.dp, appColors.mushafBorder),
                shadowElevation = if (appColors.isDark) 1.dp else 2.5.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // شريط علوي ذهبي خفيف يضفي طابع المصحف الشريف
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        appColors.goldFrameBorder.copy(alpha = 0.75f),
                                        appColors.primaryAction,
                                        appColors.goldFrameBorder.copy(alpha = 0.75f)
                                    )
                                )
                            )
                    )

                    when (passageState) {
                        is QuranPassageState.Idle,
                        is QuranPassageState.Loading -> {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 26.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    strokeWidth = 2.5.dp,
                                    color = appColors.primaryAction
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = stringResource(R.string.loading_ayat),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        is QuranPassageState.Error -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CloudOff,
                                    contentDescription = null,
                                    tint = appColors.statusWarning,
                                    modifier = Modifier.size(30.dp)
                                )
                                Text(
                                    text = passageState.message.ifBlank {
                                        stringResource(R.string.ayat_load_error)
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                Button(
                                    onClick = onRetryLoad,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = appColors.primaryAction,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("retry_load_verses_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.retry_load_ayat),
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }
                        }

                        is QuranPassageState.Success -> {
                            MushafPassageContent(
                                state = passageState,
                                safeFontScale = safeFontScale
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MushafPassageContent(
    state: QuranPassageState.Success,
    safeFontScale: Float
) {
    val appColors = LocalAppColors.current
    val rangeSummary = remember(state.range) {
        val r = state.range
        if (r.isMultiSurah) {
            "من ${r.startSurahName} (${QuranRangeParser.toArabicIndicDigits(r.startAyah)}) إلى ${r.endSurahName} (${QuranRangeParser.toArabicIndicDigits(r.endAyah)})"
        } else {
            "${r.startSurahName} • الآيات ${QuranRangeParser.toArabicIndicDigits(r.startAyah)} – ${QuranRangeParser.toArabicIndicDigits(r.endAyah)}"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // شريط علوي يوضح نطاق الآيات وحالة الحفظ المحلي
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = rangeSummary,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = appColors.mushafAyahMarker,
                modifier = Modifier.weight(1f)
            )

            if (state.fromCache) {
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    color = appColors.twoJuzBg,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, appColors.twoJuzBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.OfflinePin,
                            contentDescription = null,
                            tint = appColors.twoJuzText,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = stringResource(R.string.ayat_cached_offline),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = appColors.twoJuzText
                        )
                    }
                }
            }
        }

        HorizontalDivider(
            thickness = 1.dp,
            color = appColors.mushafBorder.copy(alpha = 0.55f)
        )

        // عرض كل سورة في المقطع (سورة واحدة أو عدة سور قصيرة متتالية)
        state.sections.forEachIndexed { sectionIndex, section ->
            if (sectionIndex > 0) {
                Spacer(modifier = Modifier.height(4.dp))
            }
            MushafSurahSectionBlock(
                section = section,
                showSurahHeader = state.sections.size > 1,
                safeFontScale = safeFontScale
            )
        }
    }
}

@Composable
private fun MushafSurahSectionBlock(
    section: QuranSurahSection,
    showSurahHeader: Boolean,
    safeFontScale: Float
) {
    val appColors = LocalAppColors.current
    val markerColor = appColors.mushafAyahMarker

    val annotatedPassage = remember(section.ayahs, markerColor) {
        buildAnnotatedString {
            section.ayahs.forEachIndexed { idx, ayah ->
                append(ayah.text)
                append(" ")
                withStyle(
                    SpanStyle(
                        color = markerColor,
                        fontWeight = FontWeight.Bold
                    )
                ) {
                    append("﴿${QuranRangeParser.toArabicIndicDigits(ayah.numberInSurah)}﴾")
                }
                if (idx < section.ayahs.lastIndex) {
                    append(" ")
                }
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (showSurahHeader) {
            Surface(
                color = appColors.singleJuzBg,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, appColors.mushafBorder)
            ) {
                Text(
                    text = section.surahName,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = AmiriFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = (17f * safeFontScale).sp
                    ),
                    color = appColors.singleJuzText,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }
        }

        if (section.showBasmala) {
            Text(
                text = QuranVersesRepository.BASMALA_DISPLAY,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = AmiriFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = (20f * safeFontScale).sp,
                    lineHeight = (34f * safeFontScale).sp
                ),
                color = appColors.primaryAction,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Text(
            text = annotatedPassage,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontFamily = AmiriFontFamily,
                fontSize = (23f * safeFontScale).sp,
                fontWeight = FontWeight.Bold,
                lineHeight = (46f * safeFontScale).sp
            ),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Start,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("full_quran_verses_text")
        )
    }
}
