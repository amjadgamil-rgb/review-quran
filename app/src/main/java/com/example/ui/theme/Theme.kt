package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.example.data.bank.QuranQuestionBank

@Immutable
data class TrackVisualPalette(
    val gradientStart: Color,
    val gradientEnd: Color,
    val border: Color,
    val solidBadgeBg: Color,
    val accentText: Color
)

@Immutable
data class AppExtendedColors(
    val isDark: Boolean,
    val primaryAction: Color,
    val primaryActionEnd: Color,
    val primaryActionPressed: Color,
    val primaryActionPressedEnd: Color,
    val accentIcon: Color,
    val goldAccent: Color,
    val goldFrameBorder: Color,
    val cardBackground: Color,
    val cardBorder: Color,
    val subtleSurface: Color,
    val topBarBackground: Color,
    val twoJuzBg: Color,
    val twoJuzBorder: Color,
    val twoJuzText: Color,
    val singleJuzBg: Color,
    val singleJuzBorder: Color,
    val singleJuzText: Color,
    val royalBlueBg: Color,
    val royalBlueBorder: Color,
    val royalBlueText: Color,
    val royalBlueDeepText: Color,
    val tealBg: Color,
    val tealBorder: Color,
    val tealText: Color,
    val neutralBadgeBg: Color,
    val neutralBadgeBorder: Color,
    val neutralBadgeText: Color,
    val statusSuccess: Color,
    val statusSuccessBg: Color,
    val statusSuccessBorder: Color,
    val statusWarning: Color,
    val statusWarningBg: Color,
    val statusWarningBorder: Color,
    val statusDanger: Color,
    val statusDangerBg: Color,
    val statusDangerBorder: Color,
    val mushafBg: Color,
    val mushafBorder: Color,
    val mushafAyahMarker: Color
) {
    fun trackPaletteFor(juzNumber: Int): TrackVisualPalette {
        return when (juzNumber) {
            QuranQuestionBank.TRACK_JUZ_29_AND_30 -> if (isDark) {
                TrackVisualPalette(
                    gradientStart = DarkTwoJuzBg,
                    gradientEnd = DarkTwoJuzBgEnd,
                    border = DarkTwoJuzBorder,
                    solidBadgeBg = DarkTwoJuzSolid,
                    accentText = DarkTwoJuzText
                )
            } else {
                TrackVisualPalette(
                    gradientStart = LightTwoJuzBg,
                    gradientEnd = LightTwoJuzBgEnd,
                    border = LightTwoJuzStrongBorder,
                    solidBadgeBg = LightTwoJuzSolid,
                    accentText = LightTwoJuzText
                )
            }

            QuranQuestionBank.TRACK_JUZ_27_AND_28,
            QuranQuestionBank.TRACK_JUZ_28_ONLY -> if (isDark) {
                TrackVisualPalette(
                    gradientStart = DarkTealBg,
                    gradientEnd = DarkTealBgEnd,
                    border = DarkTealBorder,
                    solidBadgeBg = DarkTealSolid,
                    accentText = DarkTealText
                )
            } else {
                TrackVisualPalette(
                    gradientStart = LightTealBg,
                    gradientEnd = LightTealBgEnd,
                    border = LightTealStrongBorder,
                    solidBadgeBg = LightTealSolid,
                    accentText = LightTealText
                )
            }

            QuranQuestionBank.TRACK_JUZ_30_ONLY -> if (isDark) {
                TrackVisualPalette(
                    gradientStart = DarkSingleJuzBg,
                    gradientEnd = DarkSingleJuzBgEnd,
                    border = DarkSingleJuzBorder,
                    solidBadgeBg = DarkSingleJuzSolid,
                    accentText = DarkSingleJuzText
                )
            } else {
                TrackVisualPalette(
                    gradientStart = LightSingleJuzBg,
                    gradientEnd = LightSingleJuzBgEnd,
                    border = LightSingleJuzStrongBorder,
                    solidBadgeBg = LightSingleJuzSolid,
                    accentText = LightSingleJuzText
                )
            }

            QuranQuestionBank.TRACK_JUZ_29_ONLY,
            QuranQuestionBank.TRACK_JUZ_25_AND_26 -> if (isDark) {
                TrackVisualPalette(
                    gradientStart = DarkRoyalBlueBg,
                    gradientEnd = DarkRoyalBlueBgEnd,
                    border = DarkRoyalBlueBorder,
                    solidBadgeBg = DarkRoyalBlueSolid,
                    accentText = DarkRoyalBlueText
                )
            } else {
                TrackVisualPalette(
                    gradientStart = LightRoyalBlueBg,
                    gradientEnd = LightRoyalBlueBgEnd,
                    border = LightRoyalBlueStrongBorder,
                    solidBadgeBg = LightRoyalBlueSolid,
                    accentText = LightRoyalBlueDeepText
                )
            }

            else -> if (isDark) {
                TrackVisualPalette(
                    gradientStart = DarkTwoJuzBg,
                    gradientEnd = DarkTwoJuzBgEnd,
                    border = DarkTwoJuzBorder,
                    solidBadgeBg = DarkTwoJuzSolid,
                    accentText = DarkTwoJuzText
                )
            } else {
                TrackVisualPalette(
                    gradientStart = LightTwoJuzBg,
                    gradientEnd = LightTwoJuzBgEnd,
                    border = LightTwoJuzStrongBorder,
                    solidBadgeBg = LightTwoJuzSolid,
                    accentText = LightTwoJuzText
                )
            }
        }
    }
}

private val LightExtendedColors = AppExtendedColors(
    isDark = false,
    primaryAction = LightPrimaryEmerald,
    primaryActionEnd = LightTealAccent,
    primaryActionPressed = LightPrimaryPressed,
    primaryActionPressedEnd = LightTealPressed,
    accentIcon = LightPrimaryPressed,
    goldAccent = WarmRoyalGoldDeep,
    goldFrameBorder = WarmRoyalGold,
    cardBackground = LightCardSurface,
    cardBorder = LightCardBorder,
    subtleSurface = LightSubtleSurface,
    topBarBackground = Color(0xF5FFFFFF),
    twoJuzBg = LightTwoJuzBg,
    twoJuzBorder = LightTwoJuzBorder,
    twoJuzText = LightTwoJuzText,
    singleJuzBg = LightSingleJuzBg,
    singleJuzBorder = LightSingleJuzBorder,
    singleJuzText = LightSingleJuzText,
    royalBlueBg = LightRoyalBlueBg,
    royalBlueBorder = LightRoyalBlueBorder,
    royalBlueText = LightRoyalBlueText,
    royalBlueDeepText = LightRoyalBlueDeepText,
    tealBg = LightTealBg,
    tealBorder = LightTealBorder,
    tealText = LightTealText,
    neutralBadgeBg = LightNeutralBadgeBg,
    neutralBadgeBorder = LightNeutralBadgeBorder,
    neutralBadgeText = LightNeutralBadgeText,
    statusSuccess = Color(0xFF047857),
    statusSuccessBg = Color(0xFFECFDF5),
    statusSuccessBorder = Color(0xFFA7F3D0),
    statusWarning = Color(0xFFB45309),
    statusWarningBg = Color(0xFFFFFBEB),
    statusWarningBorder = Color(0xFFFDE68A),
    statusDanger = Color(0xFFB91C1C),
    statusDangerBg = Color(0xFFFEF2F2),
    statusDangerBorder = Color(0xFFFECACA),
    mushafBg = Color(0xFFFCFBF5),
    mushafBorder = Color(0xFFD6B97A),
    mushafAyahMarker = Color(0xFF9A6B16)
)

private val DarkExtendedColors = AppExtendedColors(
    isDark = true,
    primaryAction = DarkPrimaryEmerald,
    primaryActionEnd = LightTealAccent,
    primaryActionPressed = DarkPrimaryPressed,
    primaryActionPressedEnd = LightTealPressed,
    accentIcon = DarkAccentEmerald,
    goldAccent = DarkSingleJuzText,
    goldFrameBorder = WarmRoyalGold,
    cardBackground = DarkCardSurface,
    cardBorder = DarkCardBorder,
    subtleSurface = DarkSubtleSurface,
    topBarBackground = DarkCardSurface,
    twoJuzBg = DarkTwoJuzBg,
    twoJuzBorder = DarkTwoJuzBorder,
    twoJuzText = DarkTwoJuzText,
    singleJuzBg = DarkSingleJuzBg,
    singleJuzBorder = DarkSingleJuzBorder,
    singleJuzText = DarkSingleJuzText,
    royalBlueBg = DarkRoyalBlueBg,
    royalBlueBorder = DarkRoyalBlueBorder,
    royalBlueText = DarkRoyalBlueText,
    royalBlueDeepText = DarkRoyalBlueText,
    tealBg = DarkTealBg,
    tealBorder = DarkTealBorder,
    tealText = DarkTealText,
    neutralBadgeBg = DarkNeutralBadgeBg,
    neutralBadgeBorder = DarkNeutralBadgeBorder,
    neutralBadgeText = DarkNeutralBadgeText,
    statusSuccess = Color(0xFF34D399),
    statusSuccessBg = Color(0xFF0D2B21),
    statusSuccessBorder = Color(0xFF166534),
    statusWarning = Color(0xFFFCD34D),
    statusWarningBg = Color(0xFF2B2110),
    statusWarningBorder = Color(0xFF854D0E),
    statusDanger = Color(0xFFF87171),
    statusDangerBg = Color(0xFF2F1517),
    statusDangerBorder = Color(0xFF7F1D1D),
    mushafBg = Color(0xFF0D1D18),
    mushafBorder = Color(0xFF3E4B39),
    mushafAyahMarker = Color(0xFFE5B95C)
)

val LocalAppColors = staticCompositionLocalOf { DarkExtendedColors }

private val DarkColorScheme = darkColorScheme(
    primary = DarkAccentEmerald,
    onPrimary = Color.White,
    primaryContainer = DarkTwoJuzBg,
    onPrimaryContainer = DarkTwoJuzText,
    secondary = DarkSingleJuzText,
    onSecondary = Color(0xFF1F1606),
    secondaryContainer = DarkSingleJuzBg,
    onSecondaryContainer = DarkSingleJuzText,
    tertiary = WarmRoyalGoldSoft,
    onTertiary = Color(0xFF1F1606),
    background = DarkCanvasBackground,
    onBackground = DarkHeadingText,
    surface = DarkCardSurface,
    onSurface = DarkHeadingText,
    surfaceVariant = DarkSubtleSurface,
    onSurfaceVariant = DarkSecondaryText,
    outline = DarkCardBorder,
    outlineVariant = Color(0xFF182A23),
    error = StatusDangerRedDark,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = LightPrimaryPressed,
    onPrimary = Color.White,
    primaryContainer = LightTwoJuzBg,
    onPrimaryContainer = LightTwoJuzText,
    secondary = LightSingleJuzText,
    onSecondary = Color.White,
    secondaryContainer = LightSingleJuzBg,
    onSecondaryContainer = LightSingleJuzText,
    tertiary = LightRoyalBlueText,
    onTertiary = Color.White,
    background = LightCanvasBackground,
    onBackground = LightHeadingText,
    surface = LightCardSurface,
    onSurface = LightHeadingText,
    surfaceVariant = LightSubtleSurface,
    onSurfaceVariant = LightSecondaryText,
    outline = LightCardBorder,
    outlineVariant = Color(0xFFDCE6EC),
    error = StatusDangerRed,
    onError = Color.White
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalAppColors provides extendedColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
