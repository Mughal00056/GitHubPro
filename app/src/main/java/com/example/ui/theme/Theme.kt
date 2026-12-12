package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val StudioDarkColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = Color.White,
    secondary = CyanAccent,
    onSecondary = Color.Black,
    background = EditorVoidBlack,
    onBackground = TextPrimary,
    surface = EditorPanelBg,
    onSurface = TextPrimary,
    surfaceVariant = EditorCardBg,
    onSurfaceVariant = TextSecondary,
    outline = EditorBorderSubtle,
    error = PlayheadRed
)

private val StudioLightColorScheme = lightColorScheme(
    primary = ElectricBlue,
    onPrimary = Color.White,
    secondary = CyanAccent,
    onSecondary = Color.Black,
    background = Color(0xFFF3F6FC),
    onBackground = Color(0xFF0F172A),
    surface = Color.White,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE2E8F0),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFFCBD5E1),
    error = PlayheadRed
)

@Composable
fun AfterMotionTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) StudioDarkColorScheme else StudioLightColorScheme,
        typography = AfterMotionTypography,
        content = content
    )
}
