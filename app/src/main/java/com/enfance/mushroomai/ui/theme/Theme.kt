package com.enfance.mushroomai.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val EnfanceLightColorScheme = lightColorScheme(
    primary = EnfanceColors.Primary500,
    onPrimary = EnfanceColors.Background,
    primaryContainer = EnfanceColors.Primary100,
    onPrimaryContainer = EnfanceColors.Primary800,
    secondary = EnfanceColors.Sage,
    onSecondary = EnfanceColors.Background,
    secondaryContainer = EnfanceColors.Secondary100,
    onSecondaryContainer = EnfanceColors.Sage,
    tertiary = EnfanceColors.Primary200,
    onTertiary = EnfanceColors.Primary800,
    background = EnfanceColors.Background,
    onBackground = EnfanceColors.TextMain,
    surface = EnfanceColors.Background,
    onSurface = EnfanceColors.TextMain,
    surfaceVariant = EnfanceColors.Secondary50,
    onSurfaceVariant = EnfanceColors.TextMuted,
    outline = EnfanceColors.BeigeBorder,
    outlineVariant = EnfanceColors.Border,
    error = EnfanceColors.Primary700,
)

@Composable
fun MushroomAITheme(
    content: @Composable () -> Unit,
) {
    val colorScheme = EnfanceLightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = EnfanceColors.Background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = true
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = EnfanceTypography,
        shapes = EnfanceShapes,
        content = content,
    )
}
