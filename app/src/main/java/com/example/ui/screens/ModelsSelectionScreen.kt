package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.bank.QuranQuestionBank
import com.example.data.local.ModelUsageEntity
import com.example.data.model.JuzInfo
import com.example.ui.components.heroGeometricBackdrop
import com.example.ui.components.toClearDigits
import com.example.ui.theme.EmeraldHeroGradientEnd
import com.example.ui.theme.EmeraldHeroGradientMid
import com.example.ui.theme.EmeraldHeroGradientStart
import com.example.ui.theme.LocalAppColors
import com.example.ui.theme.TrackVisualPalette
import com.example.ui.theme.WarmRoyalGold
import com.example.ui.theme.WarmRoyalGoldSoft

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ModelsSelectionScreen(
    studentName: String,
    juzInfo: JuzInfo,
    modelUsages: List<ModelUsageEntity>,
    onSelectModel: (Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val appColors = LocalAppColors.current
    val trackPalette = appColors.trackPaletteFor(juzInfo.juzNumber)
    val totalModels = juzInfo.totalModelsCount
    val showRangeFilter = totalModels > 16
    var selectedRangeTab by remember(juzInfo.juzNumber) { mutableIntStateOf(0) }

    val modelsList = remember(totalModels, selectedRangeTab, showRangeFilter) {
        if (!showRangeFilter || selectedRangeTab == 0) {
            (1..totalModels).toList()
        } else if (selectedRangeTab == 1) {
            (1..16.coerceAtMost(totalModels)).toList()
        } else {
            (17..totalModels).toList()
        }
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 158.dp),
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("models_grid"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // بطاقة رأس القسم بتدرج الأخضر الزمردي الملكي وحد ذهبي خفيف
        item(span = { GridItemSpan(maxLineSpan) }) {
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
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top
                        ) {
                            Surface(
                                color = Color.White.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, WarmRoyalGoldSoft.copy(alpha = 0.65f))
                            ) {
                                Text(
                                    text = juzInfo.badgeLabel.toClearDigits(),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    ),
                                    color = WarmRoyalGoldSoft,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Surface(
                                        color = WarmRoyalGold.copy(alpha = 0.22f),
                                        shape = RoundedCornerShape(7.dp),
                                        border = BorderStroke(1.dp, WarmRoyalGoldSoft.copy(alpha = 0.45f))
                                    ) {
                                        Text(
                                            text = juzInfo.categoryTitle,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = WarmRoyalGoldSoft,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    Surface(
                                        color = Color.White.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(7.dp)
                                    ) {
                                        Text(
                                            text = "${totalModels.toClearDigits()} نموذجاً",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    Surface(
                                        color = Color.White.copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(7.dp)
                                    ) {
                                        Text(
                                            text = "${(totalModels * 3).toClearDigits()} سؤالاً",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = Color.White.copy(alpha = 0.92f),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = juzInfo.arabicOrdinal,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 17.sp,
                                        lineHeight = 24.sp
                                    ),
                                    color = Color.White
                                )

                                Text(
                                    text = "الطالب: $studentName • ${juzInfo.famousName}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = Color.White.copy(alpha = 0.88f)
                                )
                            }
                        }

                        Button(
                            onClick = {
                                val chosenBtn = QuranQuestionBank.pickSmartUnusedButtonNumber(juzInfo.juzNumber)
                                onSelectModel(chosenBtn)
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = EmeraldHeroGradientStart
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("random_model_draw_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Casino,
                                contentDescription = null,
                                tint = EmeraldHeroGradientStart,
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "سحب عشوائي ذكي (اختيار نموذج تلقائياً)",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = EmeraldHeroGradientStart
                            )
                        }
                    }
                }
            }
        }

        // عنوان فرعي واضح لقائمة كروت النماذج مع شريط انتقال سريع للأقسام الكبيرة
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Layers,
                            contentDescription = null,
                            tint = appColors.accentIcon,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "قائمة النماذج المعتمدة",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Text(
                        text = "اختر رقم النموذج للبدء — التدوير الذكي يضمن عدم تكرار الأسئلة",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (showRangeFilter) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = appColors.cardBackground,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, appColors.cardBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val rangeTabs = listOf(
                                0 to "الكل (${totalModels.toClearDigits()})",
                                1 to "1 – 16",
                                2 to "17 – ${totalModels.toClearDigits()}"
                            )
                            rangeTabs.forEach { (idx, label) ->
                                val isSelected = selectedRangeTab == idx
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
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
                                        .clickable { selectedRangeTab = idx }
                                        .padding(vertical = 9.dp, horizontal = 6.dp)
                                        .testTag("models_range_tab_$idx"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium.copy(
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
                }
            }
        }

        // كروت النماذج المتطابقة بصرياً بظلال ناعمة وهوية المقرر اللونية (بدون أي شارة تميّز النماذج المختارة سابقاً)
        items(modelsList, key = { it }) { modelNum ->
            val modelArabicTitle = remember(modelNum) {
                QuranQuestionBank.getModelArabicTitle(modelNum)
            }

            ModernModelCard(
                modelNumber = modelNum,
                modelArabicTitle = modelArabicTitle,
                palette = trackPalette,
                onClick = { onSelectModel(modelNum) }
            )
        }
    }
}

@Composable
private fun ModernModelCard(
    modelNumber: Int,
    modelArabicTitle: String,
    palette: TrackVisualPalette,
    onClick: () -> Unit
) {
    val appColors = LocalAppColors.current

    val formattedNumber = remember(modelNumber) {
        modelNumber.toString().padStart(2, '0')
    }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "modelCardScale"
    )

    // جميع الكروت متطابقة بصرياً حتى لا يظهر للطالب إن كان النموذج قد اختير سابقاً
    Card(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .testTag("model_card_$modelNumber"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = appColors.cardBackground
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (appColors.isDark) 2.dp else 3.dp,
            pressedElevation = 0.dp
        ),
        border = BorderStroke(1.dp, if (appColors.isDark) appColors.cardBorder else palette.border.copy(alpha = 0.75f))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.5.dp)
                    .background(palette.solidBadgeBg)
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = palette.solidBadgeBg,
                        shadowElevation = if (appColors.isDark) 0.dp else 2.dp,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = formattedNumber,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                ),
                                color = Color.White
                            )
                        }
                    }

                    Surface(
                        color = palette.gradientStart,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, palette.border)
                    ) {
                        Text(
                            text = "3 أسئلة",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1,
                            softWrap = false,
                            color = palette.accentText,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = modelArabicTitle,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 21.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "فتح النموذج",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = palette.accentText
                        )

                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(palette.gradientStart)
                                .border(1.dp, palette.border, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = palette.accentText,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
