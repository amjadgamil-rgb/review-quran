package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TimerOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.ui.theme.DarkAccentEmerald
import com.example.ui.theme.EmeraldMedium
import com.example.ui.theme.LocalAppColors
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.WarmRoyalGold
import com.example.ui.theme.WarmRoyalGoldSoft
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

fun Int.toArabicDigits(): String {
    val arabicChars = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
    return this.toString().map { ch ->
        if (ch in '0'..'9') arabicChars[ch - '0'] else ch
    }.joinToString("")
}

/**
 * أرقام إنجليزية واضحة جداً (0-9) لبطاقات الإحصائيات والشارات والمؤقت حتى يظهر الصفر بوضوح تام
 */
fun Int.toClearDigits(): String = this.toString()

fun String.toClearDigits(): String {
    return this.map { ch ->
        if (ch in '٠'..'٩') ('0' + (ch - '٠')) else ch
    }.joinToString("")
}

fun formatCountdownArabic(totalSeconds: Int): String {
    val clamped = totalSeconds.coerceAtLeast(0)
    val minutes = clamped / 60
    val seconds = clamped % 60
    val minStr = minutes.toString().padStart(2, '0').map { '٠' + (it - '0') }.joinToString("")
    val secStr = seconds.toString().padStart(2, '0').map { '٠' + (it - '0') }.joinToString("")
    return "$minStr:$secStr"
}

fun formatClearCountdown(totalSeconds: Int): String {
    val clamped = totalSeconds.coerceAtLeast(0)
    val minutes = clamped / 60
    val seconds = clamped % 60
    val minStr = minutes.toString().padStart(2, '0')
    val secStr = seconds.toString().padStart(2, '0')
    return "$minStr:$secStr"
}

fun formatArabicDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("yyyy/MM/dd - hh:mm a", Locale.US)
    return sdf.format(Date(timestamp))
        .replace("AM", "ص")
        .replace("PM", "م")
}

fun copyTextToClipboard(context: Context, label: String, text: String): Boolean {
    return try {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
        if (clipboard != null) {
            clipboard.setPrimaryClip(android.content.ClipData.newPlainText(label, text))
            true
        } else {
            false
        }
    } catch (_: Exception) {
        false
    }
}

fun shareTextReport(context: Context, title: String, reportBody: String) {
    try {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, reportBody)
        }
        val chooser = Intent.createChooser(sendIntent, title)
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    } catch (_: Exception) {
        // Ignore if no share target is available
    }
}

fun triggerGentleErrorVibration(context: Context) {
    try {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        if (vibrator?.hasVibrator() == true) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(45L, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(45L)
            }
        }
    } catch (_: Exception) {
        // Ignore if vibrator service is restricted
    }
}

fun triggerTimerFinishedVibration(context: Context) {
    try {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        if (vibrator?.hasVibrator() == true) {
            val pattern = longArrayOf(0L, 140L, 90L, 180L, 90L, 220L)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(pattern, -1)
            }
        }
    } catch (_: Exception) {
        // Ignore if vibrator service is restricted
    }
}

private data class ToneNote(
    val frequencyHz: Double,
    val durationMs: Int,
    val amplitude: Double = 0.55
)

private fun playSynthesizedNotesAsync(notes: List<ToneNote>) {
    Thread {
        try {
            val sampleRate = 22050
            val totalSamples = notes.sumOf { (sampleRate * it.durationMs) / 1000 }
            if (totalSamples <= 0) return@Thread

            val buffer = ShortArray(totalSamples)
            var offset = 0

            for (note in notes) {
                val count = (sampleRate * note.durationMs) / 1000
                val attackSamples = (count * 0.12).toInt().coerceAtLeast(1)
                val releaseSamples = (count * 0.35).toInt().coerceAtLeast(1)

                for (i in 0 until count) {
                    val env = when {
                        i < attackSamples -> i.toDouble() / attackSamples.toDouble()
                        i > count - releaseSamples -> (count - i).toDouble() / releaseSamples.toDouble()
                        else -> 1.0
                    }.coerceIn(0.0, 1.0)

                    val t = i.toDouble() / sampleRate.toDouble()
                    val fundamental = sin(2.0 * PI * note.frequencyHz * t)
                    val harmonic = 0.25 * sin(2.0 * PI * (note.frequencyHz * 2.0) * t)
                    val sampleValue = ((fundamental + harmonic) * 0.8 * note.amplitude * env * Short.MAX_VALUE)
                        .toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())

                    if (offset + i < buffer.size) {
                        buffer[offset + i] = sampleValue.toShort()
                    }
                }
                offset += count
            }

            val byteSize = buffer.size * 2
            val audioTrack = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(byteSize.coerceAtLeast(2048))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            audioTrack.write(buffer, 0, buffer.size)
            audioTrack.play()
            val totalDurationMs = notes.sumOf { it.durationMs }.toLong() + 120L
            Thread.sleep(totalDurationMs)
            audioTrack.stop()
            audioTrack.release()
        } catch (_: Exception) {
            // Ignore audio hardware exceptions on headless environments
        }
    }.apply { isDaemon = true }.start()
}

fun playErrorSoundEffect(isSoundEnabled: Boolean) {
    if (!isSoundEnabled) return
    playSynthesizedNotesAsync(
        listOf(
            ToneNote(frequencyHz = 330.0, durationMs = 90, amplitude = 0.50),
            ToneNote(frequencyHz = 247.0, durationMs = 140, amplitude = 0.55)
        )
    )
}

fun playExamCompletionSoundEffect(isPassed: Boolean, isSoundEnabled: Boolean) {
    if (!isSoundEnabled) return
    if (isPassed) {
        playSynthesizedNotesAsync(
            listOf(
                ToneNote(frequencyHz = 523.25, durationMs = 110, amplitude = 0.55),
                ToneNote(frequencyHz = 659.25, durationMs = 110, amplitude = 0.58),
                ToneNote(frequencyHz = 783.99, durationMs = 120, amplitude = 0.60),
                ToneNote(frequencyHz = 1046.50, durationMs = 260, amplitude = 0.65)
            )
        )
    } else {
        playSynthesizedNotesAsync(
            listOf(
                ToneNote(frequencyHz = 392.00, durationMs = 130, amplitude = 0.52),
                ToneNote(frequencyHz = 329.63, durationMs = 130, amplitude = 0.52),
                ToneNote(frequencyHz = 261.63, durationMs = 240, amplitude = 0.56)
            )
        )
    }
}

/**
 * تنبيه صوتي لطيف عند تبقي دقيقة واحدة على انتهاء المؤقت
 */
fun playTimerWarningChime(isSoundEnabled: Boolean) {
    if (!isSoundEnabled) return
    playSynthesizedNotesAsync(
        listOf(
            ToneNote(frequencyHz = 659.25, durationMs = 120, amplitude = 0.50),
            ToneNote(frequencyHz = 783.99, durationMs = 160, amplitude = 0.54)
        )
    )
}

/**
 * تنبيه صوتي واضح ومميز (جرس ثلاثي الرنين) عند انتهاء الوقت المحدد للمؤقت في شاشة الاختبار
 */
fun playTimerFinishedSoundEffect(isSoundEnabled: Boolean) {
    if (!isSoundEnabled) return
    playSynthesizedNotesAsync(
        listOf(
            ToneNote(frequencyHz = 880.00, durationMs = 170, amplitude = 0.78),
            ToneNote(frequencyHz = 0.0, durationMs = 70, amplitude = 0.0),
            ToneNote(frequencyHz = 880.00, durationMs = 170, amplitude = 0.80),
            ToneNote(frequencyHz = 0.0, durationMs = 70, amplitude = 0.0),
            ToneNote(frequencyHz = 1046.50, durationMs = 260, amplitude = 0.85),
            ToneNote(frequencyHz = 783.99, durationMs = 300, amplitude = 0.78)
        )
    )
}

/**
 * زخرفة هندسية ناعمة وشفافة جداً لخلفية البطاقات الترحيبية الملونة
 */
fun Modifier.heroGeometricBackdrop(): Modifier = this.drawBehind {
    val strokeLight = Color.White.copy(alpha = 0.08f)
    val strokeGold = WarmRoyalGoldSoft.copy(alpha = 0.10f)

    // دوائر زخرفية ناعمة في زاوية البطاقة
    val accentCenter = Offset(x = size.width * 0.12f, y = size.height * 0.22f)
    drawCircle(
        color = Color.White.copy(alpha = 0.05f),
        radius = size.height * 0.62f,
        center = accentCenter
    )
    drawCircle(
        color = strokeGold,
        radius = size.height * 0.44f,
        center = accentCenter,
        style = Stroke(width = 1.2.dp.toPx())
    )
    drawCircle(
        color = strokeLight,
        radius = size.height * 0.78f,
        center = accentCenter,
        style = Stroke(width = 1.dp.toPx())
    )

    // شبكة معينات هندسية دقيقة وخفيفة على الطرف المقابل
    val step = 36.dp.toPx()
    val startX = size.width * 0.52f
    var x = startX
    while (x < size.width + step) {
        var y = 0f
        while (y < size.height + step) {
            val half = step * 0.36f
            val path = Path().apply {
                moveTo(x, y - half)
                lineTo(x + half, y)
                lineTo(x, y + half)
                lineTo(x - half, y)
                close()
            }
            drawPath(
                path = path,
                color = strokeLight,
                style = Stroke(width = 0.9.dp.toPx())
            )
            y += step
        }
        x += step
    }
}

/**
 * إطار شعار مدرسة عمرو بن العاص بزوايا دائرية متناسقة وحد ذهبي ناعم وخلفية بيضاء أنيقة ليبرز بقوة
 */
@Composable
fun SchoolLogoFrame(
    size: Dp = 44.dp,
    cornerRadius: Dp = 12.dp,
    highlightedBorder: Boolean = false,
    modifier: Modifier = Modifier
) {
    val appColors = LocalAppColors.current
    Surface(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(cornerRadius),
        color = Color.White,
        shadowElevation = if (highlightedBorder) 4.dp else if (appColors.isDark) 2.dp else 2.dp,
        border = BorderStroke(
            width = if (highlightedBorder) 2.dp else 1.4.dp,
            color = if (highlightedBorder) {
                WarmRoyalGoldSoft.copy(alpha = 0.90f)
            } else {
                appColors.goldFrameBorder.copy(alpha = if (appColors.isDark) 0.58f else 0.78f)
            }
        )
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_school_logo),
            contentDescription = "شعار مدرسة عمرو بن العاص",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .padding((size.value * 0.07f).dp)
        )
    }
}

/**
 * زر رئيسي بتدرج زمردي تركوازي حيوي (#059669 -> #0D9488) مع ظل ملون ناعم وحركة ضغط مريحة
 */
@Composable
fun EmeraldPrimaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
    content: @Composable RowScope.() -> Unit
) {
    val appColors = LocalAppColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val startColor by animateColorAsState(
        targetValue = if (isPressed) appColors.primaryActionPressed else appColors.primaryAction,
        animationSpec = tween(durationMillis = 120),
        label = "emeraldBtnStartColor"
    )
    val endColor by animateColorAsState(
        targetValue = if (isPressed) appColors.primaryActionPressedEnd else appColors.primaryActionEnd,
        animationSpec = tween(durationMillis = 120),
        label = "emeraldBtnEndColor"
    )
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.985f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "emeraldBtnScale"
    )

    val shape = RoundedCornerShape(13.dp)
    val gradientBrush = Brush.horizontalGradient(
        colors = if (enabled) {
            listOf(startColor, endColor)
        } else {
            listOf(appColors.subtleSurface, appColors.subtleSurface)
        }
    )

    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = Color.White,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp
        ),
        contentPadding = PaddingValues(0.dp),
        modifier = modifier
            .scale(pressScale)
            .shadow(
                elevation = if (enabled && !isPressed) (if (appColors.isDark) 4.dp else 7.dp) else 0.dp,
                shape = shape,
                ambientColor = appColors.primaryAction.copy(alpha = 0.45f),
                spotColor = appColors.primaryAction.copy(alpha = 0.45f)
            )
            .clip(shape)
            .background(gradientBrush)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

/**
 * شريط علوي أنيق ومضغوط في سطر واحد بخلفية بيضاء شفافة نهاراً وحد سفلي واضح وظل خفيف
 */
@Composable
fun IslamicTopBar(
    title: String,
    subtitle: String? = null,
    headerBadgeText: String? = null,
    showBackButton: Boolean = false,
    showHistoryButton: Boolean = false,
    historyCount: Int = 0,
    isDarkMode: Boolean = true,
    onBackClick: () -> Unit = {},
    onOpenHistory: () -> Unit = {},
    onToggleDarkMode: () -> Unit = {},
    onOpenSettings: () -> Unit = {}
) {
    val appColors = LocalAppColors.current

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = appColors.topBarBackground,
        shadowElevation = if (appColors.isDark) 0.dp else 3.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (showBackButton) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(appColors.subtleSurface)
                            .border(1.dp, appColors.cardBorder, RoundedCornerShape(10.dp))
                            .testTag("top_bar_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "رجوع",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                } else {
                    SchoolLogoFrame(
                        size = 34.dp,
                        cornerRadius = 9.dp
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 19.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (!subtitle.isNullOrBlank() || !headerBadgeText.isNullOrBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (!subtitle.isNullOrBlank()) {
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Medium,
                                        lineHeight = 14.sp
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                            }
                            if (!headerBadgeText.isNullOrBlank()) {
                                Surface(
                                    color = appColors.royalBlueBg,
                                    shape = RoundedCornerShape(7.dp),
                                    border = BorderStroke(1.dp, appColors.royalBlueBorder),
                                    modifier = Modifier.testTag("top_bar_header_badge")
                                ) {
                                    Text(
                                        text = headerBadgeText,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            lineHeight = 13.sp
                                        ),
                                        maxLines = 1,
                                        softWrap = false,
                                        color = appColors.royalBlueDeepText,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    if (showHistoryButton) {
                        Surface(
                            onClick = onOpenHistory,
                            shape = RoundedCornerShape(10.dp),
                            color = if (isDarkMode) appColors.subtleSurface else appColors.royalBlueBg,
                            border = BorderStroke(
                                1.dp,
                                if (isDarkMode) appColors.cardBorder else appColors.royalBlueBorder
                            ),
                            modifier = Modifier
                                .height(36.dp)
                                .testTag("open_history_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.History,
                                    contentDescription = "سجل الطلاب المختبَرين",
                                    tint = if (isDarkMode) appColors.accentIcon else appColors.royalBlueDeepText,
                                    modifier = Modifier.size(17.dp)
                                )
                                Surface(
                                    color = if (isDarkMode) appColors.primaryAction else appColors.royalBlueText,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = historyCount.toClearDigits(),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            lineHeight = 12.sp
                                        ),
                                        maxLines = 1,
                                        softWrap = false,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.5.dp)
                                    )
                                }
                            }
                        }
                    }

                    IconButton(
                        onClick = onToggleDarkMode,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isDarkMode) appColors.subtleSurface else appColors.royalBlueBg)
                            .border(
                                1.dp,
                                if (isDarkMode) appColors.cardBorder else appColors.royalBlueBorder,
                                RoundedCornerShape(10.dp)
                            )
                            .testTag("toggle_dark_mode_button")
                    ) {
                        Icon(
                            imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = if (isDarkMode) "التبديل للوضع النهاري" else "التبديل للوضع الداكن",
                            tint = if (isDarkMode) appColors.goldAccent else appColors.royalBlueText,
                            modifier = Modifier.size(17.dp)
                        )
                    }

                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isDarkMode) appColors.subtleSurface else appColors.twoJuzBg)
                            .border(
                                1.dp,
                                if (isDarkMode) appColors.cardBorder else appColors.twoJuzBorder,
                                RoundedCornerShape(10.dp)
                            )
                            .testTag("open_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "إعدادات الاختبار والمؤقت والخط",
                            tint = appColors.accentIcon,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }

            HorizontalDivider(
                thickness = 1.dp,
                color = appColors.cardBorder
            )
        }
    }
}

/**
 * نافذة الإعدادات بهوية الأخضر الزمردي الملكي والذهبي (الخط + المؤقت + الصوت + المظهر)
 */
@Composable
fun ExamSettingsDialog(
    showCountdownTimer: Boolean,
    examDurationMinutes: Int,
    isSoundEnabled: Boolean = true,
    quranFontScale: Float = 1.0f,
    isDarkMode: Boolean,
    onToggleShowTimer: (Boolean) -> Unit,
    onSelectDurationMinutes: (Int) -> Unit,
    onToggleSoundEnabled: (Boolean) -> Unit = {},
    onIncreaseFontScale: () -> Unit = {},
    onDecreaseFontScale: () -> Unit = {},
    onResetFontScale: () -> Unit = {},
    onToggleDarkMode: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val appColors = LocalAppColors.current
    val durationOptions = listOf(5, 10, 15, 20, 30)
    val fontScalePercent = (quranFontScale * 100).roundToInt()

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("exam_settings_dialog"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = appColors.cardBackground
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            border = BorderStroke(1.dp, appColors.cardBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(appColors.twoJuzBg)
                            .border(1.dp, appColors.twoJuzBorder, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = null,
                            tint = appColors.twoJuzText,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "إعدادات منظومة الاختبار",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "الخط القرآني، المؤقت، الصوت، والمظهر",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // 1) تكبير وتصغير خط الآيات القرآنية (A+ / A-)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = appColors.subtleSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, appColors.cardBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                Icon(
                                    imageVector = Icons.Default.FormatSize,
                                    contentDescription = null,
                                    tint = appColors.accentIcon,
                                    modifier = Modifier.size(19.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "حجم خط الآيات (A+ / A-)",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Surface(
                                color = appColors.twoJuzBg,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, appColors.twoJuzBorder)
                            ) {
                                Text(
                                    text = "$fontScalePercent%",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = appColors.twoJuzText,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FilledTonalIconButton(
                                onClick = onDecreaseFontScale,
                                enabled = quranFontScale > 0.86f,
                                shape = RoundedCornerShape(12.dp),
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = appColors.cardBackground,
                                    contentColor = MaterialTheme.colorScheme.onSurface
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .border(1.dp, appColors.cardBorder, RoundedCornerShape(12.dp))
                                    .testTag("settings_font_decrease_button")
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Remove,
                                        contentDescription = "تصغير الخط",
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "A- تصغير",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    )
                                }
                            }

                            FilledTonalIconButton(
                                onClick = onResetFontScale,
                                shape = RoundedCornerShape(12.dp),
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = appColors.cardBackground,
                                    contentColor = appColors.accentIcon
                                ),
                                modifier = Modifier
                                    .size(42.dp)
                                    .border(1.dp, appColors.cardBorder, RoundedCornerShape(12.dp))
                                    .testTag("settings_font_reset_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "الحجم الافتراضي",
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            FilledTonalIconButton(
                                onClick = onIncreaseFontScale,
                                enabled = quranFontScale < 1.49f,
                                shape = RoundedCornerShape(12.dp),
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = appColors.twoJuzBg,
                                    contentColor = appColors.twoJuzText
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .border(1.dp, appColors.twoJuzBorder, RoundedCornerShape(12.dp))
                                    .testTag("settings_font_increase_button")
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "تكبير الخط",
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "A+ تكبير",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                // 2) المؤقت التنازلي ومدته
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = appColors.subtleSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, appColors.cardBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (showCountdownTimer) Icons.Default.Timer else Icons.Default.TimerOff,
                                    contentDescription = null,
                                    tint = if (showCountdownTimer) appColors.accentIcon else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "المؤقت التنازلي للاختبار",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (showCountdownTimer) "ظاهر ومفعّل أثناء التسميع" else "مخفي حالياً",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Switch(
                                checked = showCountdownTimer,
                                onCheckedChange = onToggleShowTimer,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = appColors.primaryAction
                                ),
                                modifier = Modifier.testTag("settings_toggle_timer_switch")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            durationOptions.forEach { mins ->
                                val selected = examDurationMinutes == mins
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectDurationMinutes(mins) },
                                    enabled = showCountdownTimer,
                                    shape = RoundedCornerShape(10.dp),
                                    label = {
                                        Text(
                                            text = "${mins}د",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold
                                            ),
                                            maxLines = 1
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = appColors.cardBackground,
                                        labelColor = MaterialTheme.colorScheme.onSurface,
                                        selectedContainerColor = appColors.primaryAction,
                                        selectedLabelColor = Color.White
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = showCountdownTimer,
                                        selected = selected,
                                        borderColor = appColors.cardBorder,
                                        selectedBorderColor = appColors.primaryAction
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("timer_duration_${mins}_chip")
                                )
                            }
                        }
                    }
                }

                // 3) المؤثرات الصوتية
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = appColors.subtleSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, appColors.cardBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isSoundEnabled) {
                                    Icons.AutoMirrored.Filled.VolumeUp
                                } else {
                                    Icons.AutoMirrored.Filled.VolumeOff
                                },
                                contentDescription = null,
                                tint = if (isSoundEnabled) appColors.accentIcon else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "المؤثرات الصوتية",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isSoundEnabled) "نغمة للنجاح والخطأ وانتهاء المؤقت" else "الوضع الصامت (مكتوم)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Switch(
                            checked = isSoundEnabled,
                            onCheckedChange = { enabled ->
                                onToggleSoundEnabled(enabled)
                                if (enabled) {
                                    playExamCompletionSoundEffect(isPassed = true, isSoundEnabled = true)
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = appColors.primaryAction
                            ),
                            modifier = Modifier.testTag("settings_toggle_sound_switch")
                        )
                    }
                }

                // 4) الوضع الداكن / النهاري
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = appColors.subtleSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, appColors.cardBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isDarkMode) Icons.Default.DarkMode else Icons.Default.LightMode,
                                contentDescription = null,
                                tint = if (isDarkMode) appColors.goldAccent else appColors.accentIcon,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = if (isDarkMode) "الوضع الداكن الزمردي" else "الوضع النهاري الواضح",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "تبديل سلس بتباين عالٍ ومريح للعين",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Switch(
                            checked = isDarkMode,
                            onCheckedChange = onToggleDarkMode,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = appColors.primaryAction
                            ),
                            modifier = Modifier.testTag("settings_toggle_dark_mode_switch")
                        )
                    }
                }

                EmeraldPrimaryButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("close_settings_button")
                ) {
                    Text(
                        text = "حفظ وإغلاق",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}

/**
 * شارة رقمية متناسقة بوضوح عالٍ وأرقام 0-9
 */
@Composable
fun EightPointedIslamicStarBadge(
    number: Int = 1,
    customText: String? = null,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    primaryColor: Color = EmeraldMedium,
    accentColor: Color = RoyalGold
) {
    val label = (customText ?: number.toClearDigits()).toClearDigits()
    val cornerRadius = (size.value * 0.26f).dp
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(primaryColor.copy(alpha = 0.14f))
            .border(
                width = 1.dp,
                color = accentColor.copy(alpha = 0.45f),
                shape = RoundedCornerShape(cornerRadius)
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = if (label.length > 2) 12.sp else 15.sp
            ),
            color = accentColor,
            maxLines = 1
        )
    }
}

private data class ConfettiParticle(
    val xFraction: Float,
    val initialYFraction: Float,
    val speed: Float,
    val sizeDp: Float,
    val color: Color,
    val phaseOffset: Float,
    val isStar: Boolean
)

@Composable
fun GoldenConfettiOverlay(
    modifier: Modifier = Modifier
) {
    val particles = remember {
        val palette = listOf(
            WarmRoyalGold,
            WarmRoyalGoldSoft,
            DarkAccentEmerald,
            Color(0xFF059669),
            Color(0xFFFDE68A)
        )
        val rng = Random(42)
        List(38) {
            ConfettiParticle(
                xFraction = rng.nextFloat(),
                initialYFraction = rng.nextFloat(),
                speed = 0.35f + rng.nextFloat() * 0.65f,
                sizeDp = 4.5f + rng.nextFloat() * 5.5f,
                color = palette[rng.nextInt(palette.size)],
                phaseOffset = rng.nextFloat() * 2f * PI.toFloat(),
                isStar = rng.nextBoolean()
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "confetti")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "confettiProgress"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        particles.forEach { p ->
            val yNorm = (p.initialYFraction + progress * p.speed) % 1f
            val sway = sin((progress * 2f * PI + p.phaseOffset).toDouble()).toFloat() * 20.dp.toPx()
            val x = (p.xFraction * w + sway).coerceIn(0f, w)
            val y = yNorm * h
            val r = p.sizeDp.dp.toPx()

            if (p.isStar) {
                rotate(degrees = progress * 360f, pivot = Offset(x, y)) {
                    val path = Path().apply {
                        moveTo(x, y - r)
                        lineTo(x + r * 0.7f, y)
                        lineTo(x, y + r)
                        lineTo(x - r * 0.7f, y)
                        close()
                    }
                    drawPath(path = path, color = p.color.copy(alpha = 0.8f))
                }
            } else {
                drawCircle(
                    color = p.color.copy(alpha = 0.75f),
                    radius = r * 0.55f,
                    center = Offset(x, y)
                )
            }
        }
    }
}
