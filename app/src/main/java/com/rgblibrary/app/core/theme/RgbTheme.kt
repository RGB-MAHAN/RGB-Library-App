package com.rgblibrary.app.core.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rgblibrary.app.R
import com.rgblibrary.app.domain.model.LanguageCode

val VazirmatnFamily = FontFamily(
    Font(R.font.vazirmatn, FontWeight.Normal),
    Font(R.font.vazirmatn, FontWeight.Medium),
    Font(R.font.vazirmatn, FontWeight.SemiBold),
    Font(R.font.vazirmatn, FontWeight.Bold),
)

val FrauncesFamily = FontFamily(
    Font(R.font.fraunces, FontWeight.Medium),
    Font(R.font.fraunces, FontWeight.SemiBold),
    Font(R.font.fraunces, FontWeight.Bold),
)

val IbmPlexMonoFamily = FontFamily(
    Font(R.font.ibm_plex_mono, FontWeight.Normal),
    Font(R.font.ibm_plex_mono, FontWeight.Medium),
)

@Immutable
data class RgbExtendedColors(
    val isDark: Boolean,
    val bg: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val border: Color,
    val borderSubtle: Color,
    val text: Color,
    val textMuted: Color,
    val textSubtle: Color,
    val headerBg: Color,
    val rgbR: Color = Color(0xFFFF5C77),
    val rgbG: Color = Color(0xFF2EE59D),
    val rgbB: Color = Color(0xFF4DA3FF),
    val accentBlue: Color = Color(0xFF4DA3FF),
    val accentBlueInk: Color,
    val accentBlueText: Color,
    val accentBlueSoft: Color,
    val accentMint: Color = Color(0xFF2EE59D),
    val accentMintInk: Color,
    val accentMintText: Color,
    val accentMintSoft: Color,
    val accentCoral: Color = Color(0xFFFF5C77),
    val accentCoralInk: Color,
    val accentCoralText: Color,
    val accentCoralSoft: Color,
    val warningAmber: Color = Color(0xFFF2A93B),
)

val DarkRgbColors = RgbExtendedColors(
    isDark = true,
    bg = Color(0xFF0A0B12),
    surface = Color(0xFF121420),
    surfaceElevated = Color(0xFF191C2C),
    border = Color(0xFF25293E),
    borderSubtle = Color(0x17F0F3FA),
    text = Color(0xFFF2F4F8),
    textMuted = Color(0xFFA9B1C3),
    textSubtle = Color(0xFF8890A4),
    headerBg = Color(0xE00A0B12),
    accentBlueInk = Color(0xFF061121),
    accentBlueText = Color(0xFF74B8FF),
    accentBlueSoft = Color(0x294DA3FF),
    accentMintInk = Color(0xFF051A10),
    accentMintText = Color(0xFF59EDB3),
    accentMintSoft = Color(0x262EE59D),
    accentCoralInk = Color(0xFF1E050A),
    accentCoralText = Color(0xFFFF8599),
    accentCoralSoft = Color(0x29FF5C77),
)

val LightRgbColors = RgbExtendedColors(
    isDark = false,
    bg = Color(0xFFF6F7FA),
    surface = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFEDF0F6),
    border = Color(0xFFD9DFE9),
    borderSubtle = Color(0x140F121E),
    text = Color(0xFF121521),
    textMuted = Color(0xFF50566B),
    textSubtle = Color(0xFF666D82),
    headerBg = Color(0xE0F6F7FA),
    accentBlueInk = Color(0xFF071324),
    accentBlueText = Color(0xFF1357AD),
    accentBlueSoft = Color(0x244DA3FF),
    accentMintInk = Color(0xFF061D13),
    accentMintText = Color(0xFF0A774C),
    accentMintSoft = Color(0x262EE59D),
    accentCoralInk = Color(0xFF1D060B),
    accentCoralText = Color(0xFFBE183A),
    accentCoralSoft = Color(0x21FF5C77),
)

val LocalRgbColors = staticCompositionLocalOf { DarkRgbColors }

private val DarkM3Scheme = darkColorScheme(
    primary = Color(0xFF4DA3FF),
    onPrimary = Color(0xFF061121),
    primaryContainer = Color(0x294DA3FF),
    onPrimaryContainer = Color(0xFF74B8FF),
    secondary = Color(0xFF2EE59D),
    onSecondary = Color(0xFF051A10),
    secondaryContainer = Color(0x262EE59D),
    onSecondaryContainer = Color(0xFF59EDB3),
    tertiary = Color(0xFFFF5C77),
    onTertiary = Color(0xFF1E050A),
    tertiaryContainer = Color(0x29FF5C77),
    onTertiaryContainer = Color(0xFFFF8599),
    background = Color(0xFF0A0B12),
    onBackground = Color(0xFFF2F4F8),
    surface = Color(0xFF121420),
    onSurface = Color(0xFFF2F4F8),
    surfaceVariant = Color(0xFF191C2C),
    onSurfaceVariant = Color(0xFFA9B1C3),
    outline = Color(0xFF25293E),
    outlineVariant = Color(0x17F0F3FA),
    error = Color(0xFFFF5C77),
    onError = Color(0xFF1E050A),
)

private val LightM3Scheme = lightColorScheme(
    primary = Color(0xFF4DA3FF),
    onPrimary = Color(0xFF071324),
    primaryContainer = Color(0x244DA3FF),
    onPrimaryContainer = Color(0xFF1357AD),
    secondary = Color(0xFF2EE59D),
    onSecondary = Color(0xFF061D13),
    secondaryContainer = Color(0x262EE59D),
    onSecondaryContainer = Color(0xFF0A774C),
    tertiary = Color(0xFFFF5C77),
    onTertiary = Color(0xFF1D060B),
    tertiaryContainer = Color(0x21FF5C77),
    onTertiaryContainer = Color(0xFFBE183A),
    background = Color(0xFFF6F7FA),
    onBackground = Color(0xFF121521),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF121521),
    surfaceVariant = Color(0xFFEDF0F6),
    onSurfaceVariant = Color(0xFF50566B),
    outline = Color(0xFFD9DFE9),
    outlineVariant = Color(0x140F121E),
    error = Color(0xFFBE183A),
    onError = Color(0xFFFFFFFF),
)

val RgbShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

fun buildRgbTypography(lang: LanguageCode, fontScale: Float): Typography {
    val bodyFamily = VazirmatnFamily
    val displayFamily = if (lang == LanguageCode.EN) FrauncesFamily else VazirmatnFamily
    val s = fontScale.coerceIn(0.9f, 1.45f)
    return Typography(
        displayLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (32 * s).sp,
            lineHeight = (42 * s).sp,
        ),
        headlineLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (26 * s).sp,
            lineHeight = (36 * s).sp,
        ),
        headlineMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (22 * s).sp,
            lineHeight = (30 * s).sp,
        ),
        headlineSmall = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (18 * s).sp,
            lineHeight = (26 * s).sp,
        ),
        titleLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (17 * s).sp,
            lineHeight = (24 * s).sp,
        ),
        titleMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (15 * s).sp,
            lineHeight = (22 * s).sp,
        ),
        titleSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (13 * s).sp,
            lineHeight = (19 * s).sp,
        ),
        bodyLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (15 * s).sp,
            lineHeight = (24 * s).sp,
        ),
        bodyMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (13.5f * s).sp,
            lineHeight = (21 * s).sp,
        ),
        bodySmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (12 * s).sp,
            lineHeight = (18 * s).sp,
        ),
        labelLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (13 * s).sp,
            lineHeight = (18 * s).sp,
        ),
        labelMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (11.5f * s).sp,
            lineHeight = (16 * s).sp,
        ),
        labelSmall = TextStyle(
            fontFamily = IbmPlexMonoFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (10.5f * s).sp,
            lineHeight = (14 * s).sp,
        ),
    )
}

@Composable
fun RgbLibraryTheme(
    darkTheme: Boolean,
    lang: LanguageCode,
    fontScale: Float = 1f,
    content: @Composable () -> Unit,
) {
    val extendedColors = if (darkTheme) DarkRgbColors else LightRgbColors
    val m3Scheme = if (darkTheme) DarkM3Scheme else LightM3Scheme
    val typography = buildRgbTypography(lang, fontScale)

    CompositionLocalProvider(LocalRgbColors provides extendedColors) {
        MaterialTheme(
            colorScheme = m3Scheme,
            typography = typography,
            shapes = RgbShapes,
            content = content,
        )
    }
}

object RgbTheme {
    val colors: RgbExtendedColors
        @Composable get() = LocalRgbColors.current
}
