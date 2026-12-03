package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ModelUsageEntity
import com.example.data.model.JuzInfo
import com.example.ui.components.toClearDigits
import com.example.ui.theme.LocalAppColors

@Composable
fun JuzSelectionScreen(
    studentName: String,
    allJuzList: List<JuzInfo>,
    modelUsages: List<ModelUsageEntity>,
    onSelectJuz: (Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val appColors = LocalAppColors.current
    val scrollState = rememberScrollState()
    // تبويبان فقط: 0 = فئة الجزئين، 1 = فئة الجزء (تعرض فئة واحدة في كل مرة بدون تكديس)
    var selectedCategoryTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }

    val normalizedQuery = remember(searchQuery) {
        searchQuery.trim().toClearDigits()
    }

    val allTwoJuzTracks = remember(allJuzList) {
        allJuzList.filter { it.categoryId == JuzInfo.CATEGORY_TWO_JUZ }
    }
    val allSingleJuzTracks = remember(allJuzList) {
        allJuzList.filter { it.categoryId == JuzInfo.CATEGORY_SINGLE_JUZ }
    }

    val matchesQuery: (JuzInfo) -> Boolean = remember(normalizedQuery) {
        { juz ->
            if (normalizedQuery.isEmpty()) {
                true
            } else {
                juz.arabicOrdinal.contains(normalizedQuery, ignoreCase = true) ||
                    juz.famousName.contains(normalizedQuery, ignoreCase = true) ||
                    juz.surahRange.contains(normalizedQuery, ignoreCase = true) ||
                    juz.badgeLabel.toClearDigits().contains(normalizedQuery, ignoreCase = true) ||
                    juz.categoryTitle.contains(normalizedQuery, ignoreCase = true)
            }
        }
    }

    val activeCategoryTracks = remember(selectedCategoryTab, allTwoJuzTracks, allSingleJuzTracks, matchesQuery) {
        val base = if (selectedCategoryTab == 0) allTwoJuzTracks else allSingleJuzTracks
        base.filter(matchesQuery)
    }

    // عند البحث النصي، إذا لم يوجد تطابق في الفئة الحالية وكان موجوداً في الفئة الأخرى نعرض نتائج البحث مباشرة
    val fallbackSearchTracks = remember(normalizedQuery, activeCategoryTracks, allJuzList, matchesQuery) {
        if (normalizedQuery.isNotEmpty() && activeCategoryTracks.isEmpty()) {
            allJuzList.filter(matchesQuery)
        } else {
            emptyList()
        }
    }

    val displayedTracks = if (activeCategoryTracks.isNotEmpty()) activeCategoryTracks else fallbackSearchTracks
    val isShowingFallbackCategory = activeCategoryTracks.isEmpty() && fallbackSearchTracks.isNotEmpty()

    val activeCategoryTitle = if (selectedCategoryTab == 0) "فئة الجزئين" else "فئة الجزء"
    val activeCategoryModelsCount = remember(displayedTracks) {
        displayedTracks.sumOf { it.totalModelsCount }
    }
    val activeAccentColor = if (selectedCategoryTab == 0) appColors.twoJuzText else appColors.singleJuzText
    val activeBadgeBg = if (selectedCategoryTab == 0) appColors.twoJuzBg else appColors.singleJuzBg
    val activeBadgeBorder = if (selectedCategoryTab == 0) appColors.twoJuzBorder else appColors.singleJuzBorder

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // حقل بحث مضغوط وسريع في المقررات والأجزاء
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = "ابحث برقم الجزء أو السورة (28، قد سمع، فصلت)...",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = appColors.accentIcon,
                        modifier = Modifier.size(19.dp)
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "مسح البحث",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(13.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = appColors.primaryAction,
                    unfocusedBorderColor = appColors.cardBorder,
                    focusedContainerColor = appColors.cardBackground,
                    unfocusedContainerColor = appColors.cardBackground,
                    cursorColor = appColors.primaryAction
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("juz_search_input")
            )

            // تبويبان فقط لعرض فئة واحدة في كل مرة بدون تكديس
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = appColors.cardBackground,
                shape = RoundedCornerShape(14.dp),
                shadowElevation = if (appColors.isDark) 0.dp else 2.dp,
                border = BorderStroke(1.dp, appColors.cardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val tabs = listOf(
                        0 to "فئة الجزئين (${allTwoJuzTracks.size.toClearDigits()})",
                        1 to "فئة الجزء (${allSingleJuzTracks.size.toClearDigits()})"
                    )
                    tabs.forEach { (idx, label) ->
                        val isSelected = selectedCategoryTab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(11.dp))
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
                                .clickable { selectedCategoryTab = idx }
                                .padding(vertical = 10.dp, horizontal = 6.dp)
                                .testTag("category_tab_$idx"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1,
                                softWrap = false,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (displayedTracks.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = appColors.cardBackground),
                    border = BorderStroke(1.dp, appColors.cardBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SearchOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = "لم يتم العثور على مقرر مطابق للبحث",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        OutlinedButton(
                            onClick = { searchQuery = "" },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, appColors.cardBorder)
                        ) {
                            Text(
                                text = "إلغاء البحث",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = appColors.accentIcon
                            )
                        }
                    }
                }
            } else {
                // عنوان مضغوط في سطر واحد للفئة المختارة
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(width = 4.dp, height = 16.dp)
                                .clip(RoundedCornerShape(50))
                                .background(activeAccentColor)
                        )
                        Spacer(modifier = Modifier.width(7.dp))
                        Text(
                            text = if (isShowingFallbackCategory) "نتائج البحث المطابقة" else activeCategoryTitle,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Surface(
                        color = activeBadgeBg,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, activeBadgeBorder)
                    ) {
                        Text(
                            text = "${activeCategoryModelsCount.toClearDigits()} نموذجاً",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = activeAccentColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                // شبكة مضغوطة من عمودين (2-Column Grid) ببطاقات قابلة للضغط بالكامل
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("juz_grid_container"),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    displayedTracks.chunked(2).forEach { rowTracks ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowTracks.forEach { juzInfo ->
                                CompactExamTrackCard(
                                    juzInfo = juzInfo,
                                    isSingleFullWidthRow = rowTracks.size == 1,
                                    onClick = { onSelectJuz(juzInfo.juzNumber) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * بطاقة مقرر مضغوطة قابلة للضغط بالكامل لفتح النماذج مباشرة بدون شريط سفلي متكرر
 */
@Composable
private fun CompactExamTrackCard(
    juzInfo: JuzInfo,
    isSingleFullWidthRow: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val appColors = LocalAppColors.current
    val palette = appColors.trackPaletteFor(juzInfo.juzNumber)

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.975f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "compactCourseCardScale"
    )

    Card(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier = modifier
            .scale(scale)
            .testTag("juz_card_${juzInfo.juzNumber}"),
        shape = RoundedCornerShape(15.dp),
        colors = CardDefaults.cardColors(
            containerColor = palette.gradientStart
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (appColors.isDark) 2.dp else 3.dp,
            pressedElevation = 0.dp
        ),
        border = BorderStroke(1.2.dp, palette.border)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(palette.gradientStart, palette.gradientEnd)
                    )
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.5.dp)
                    .background(palette.solidBadgeBg)
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 11.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // الصف العلوي: شارة رقم الجزء + عدد النماذج في سطر واحد مضغوط
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = palette.solidBadgeBg,
                        shape = RoundedCornerShape(8.dp),
                        shadowElevation = if (appColors.isDark) 0.dp else 1.5.dp
                    ) {
                        Text(
                            text = juzInfo.badgeLabel.toClearDigits(),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp
                            ),
                            maxLines = 1,
                            softWrap = false,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    Surface(
                        color = if (appColors.isDark) appColors.cardBackground.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.88f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, palette.border)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Layers,
                                contentDescription = null,
                                tint = palette.accentText,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "${juzInfo.totalModelsCount.toClearDigits()} نموذجاً",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                ),
                                maxLines = 1,
                                softWrap = false,
                                color = palette.accentText
                            )
                        }
                    }
                }

                // عنوان المقرر
                Text(
                    text = juzInfo.arabicOrdinal,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = if (isSingleFullWidthRow) 15.sp else 14.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 20.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Start,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )

                // نطاق السور واسم الجزء المختصر
                Text(
                    text = "${juzInfo.famousName} • ${juzInfo.surahRange}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 17.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Start,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
