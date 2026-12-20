package com.dilip.scanpay.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object ScanPayColors {
    val TealPrimary = Color(0xFF006B5E)
    val TealDark = Color(0xFF063B3A)
    val TealContainer = Color(0xFFD5F2EA)
    val OnTealContainer = Color(0xFF00211B)

    val Background = Color(0xFFF4F7F6)
    val Surface = Color(0xFFFFFFFF)
    val SurfaceMuted = Color(0xFFEEF2F1)
    val Border = Color(0xFFE1E8E6)

    val TextPrimary = Color(0xFF10201E)
    val TextSecondary = Color(0xFF546864)

    val Success = Color(0xFF147A4B)
    val SuccessBg = Color(0xFFE1F6EC)
    val Error = Color(0xFFC23535)
    val ErrorBg = Color(0xFFFDEAEA)
    val Warning = Color(0xFF9E6400)
    val WarningBg = Color(0xFFFFF4DC)
}

private val LightColorScheme = lightColorScheme(
    primary = ScanPayColors.TealPrimary,
    onPrimary = Color.White,
    primaryContainer = ScanPayColors.TealContainer,
    onPrimaryContainer = ScanPayColors.OnTealContainer,
    secondary = ScanPayColors.TealDark,
    onSecondary = Color.White,
    secondaryContainer = ScanPayColors.SurfaceMuted,
    onSecondaryContainer = ScanPayColors.TextPrimary,
    background = ScanPayColors.Background,
    onBackground = ScanPayColors.TextPrimary,
    surface = ScanPayColors.Surface,
    onSurface = ScanPayColors.TextPrimary,
    surfaceVariant = ScanPayColors.SurfaceMuted,
    onSurfaceVariant = ScanPayColors.TextSecondary,
    outline = ScanPayColors.Border,
    outlineVariant = ScanPayColors.Border,
    error = ScanPayColors.Error,
    onError = Color.White,
    errorContainer = ScanPayColors.ErrorBg,
    onErrorContainer = ScanPayColors.Error,
)

private val ScanPayTypography = Typography(
    headlineSmall = TextStyle(
        fontSize = 24.sp,
        lineHeight = 30.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.4).sp,
        color = ScanPayColors.TextPrimary,
    ),
    titleLarge = TextStyle(
        fontSize = 20.sp,
        lineHeight = 26.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.2).sp,
        color = ScanPayColors.TextPrimary,
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold,
        color = ScanPayColors.TextPrimary,
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Normal,
        color = ScanPayColors.TextSecondary,
    ),
    bodySmall = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Normal,
        color = ScanPayColors.TextSecondary,
    ),
    labelLarge = TextStyle(
        fontSize = 15.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.1.sp,
    ),
    labelSmall = TextStyle(
        fontSize = 11.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.3.sp,
    ),
)

@Composable
fun ScanPayTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = ScanPayTypography,
        content = content,
    )
}
