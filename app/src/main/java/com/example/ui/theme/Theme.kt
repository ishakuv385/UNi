package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val UniLightColorScheme = lightColorScheme(
    primary = UniCobalt,
    onPrimary = Color.White,
    primaryContainer = UniCobaltSoft,
    onPrimaryContainer = UniCobaltDark,
    secondary = UniTangerine,
    onSecondary = Color.White,
    secondaryContainer = UniTangerineSoft,
    onSecondaryContainer = UniTangerineDark,
    tertiary = UniTeal,
    onTertiary = Color.White,
    tertiaryContainer = UniTealSoft,
    onTertiaryContainer = Color(0xFF115E59),
    background = UniChalkBg,
    onBackground = UniInk,
    surface = UniSurfaceWhite,
    onSurface = UniInk,
    surfaceVariant = UniSurfaceSubtle,
    onSurfaceVariant = UniInkSecondary,
    surfaceContainerLowest = UniSurfaceWhite,
    surfaceContainerLow = UniChalkBg,
    surfaceContainer = UniSurfaceSubtle,
    surfaceContainerHigh = Color(0xFFE8ECF2),
    outline = UniInkMuted,
    outlineVariant = UniBorderSubtle,
    error = UniError,
    onError = Color.White,
    errorContainer = UniErrorSoft,
    onErrorContainer = Color(0xFF991B1B),
)

private val UniDarkColorScheme = darkColorScheme(
    primary = UniCobaltLight,
    onPrimary = Color(0xFF0A1D4D),
    primaryContainer = Color(0xFF172554),
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = Color(0xFFFB923C),
    onSecondary = Color(0xFF431407),
    secondaryContainer = Color(0xFF451A03),
    onSecondaryContainer = Color(0xFFFFEDD5),
    tertiary = Color(0xFF2DD4BF),
    onTertiary = Color(0xFF042F2E),
    tertiaryContainer = Color(0xFF134E4A),
    onTertiaryContainer = Color(0xFFCCFBF1),
    background = UniDarkBg,
    onBackground = UniDarkText,
    surface = UniDarkSurface,
    onSurface = UniDarkText,
    surfaceVariant = UniDarkSurfaceSubtle,
    onSurfaceVariant = UniDarkTextSecondary,
    surfaceContainerLowest = UniDarkBg,
    surfaceContainerLow = UniDarkSurface,
    surfaceContainer = UniDarkSurfaceSubtle,
    surfaceContainerHigh = Color(0xFF263348),
    outline = Color(0xFF64748B),
    outlineVariant = UniDarkBorder,
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2),
)

@Composable
fun UniTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) UniDarkColorScheme else UniLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = UniShapes,
        content = content,
    )
}
