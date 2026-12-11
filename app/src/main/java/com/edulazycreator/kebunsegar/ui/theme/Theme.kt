package com.edulazycreator.kebunsegar.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightScheme = lightColorScheme(
    primary = AlamLight.primary,
    onPrimary = AlamLight.onPrimary,
    primaryContainer = AlamLight.elevated,
    onPrimaryContainer = AlamLight.text,
    secondary = AlamLight.secondary,
    onSecondary = Color.White,
    secondaryContainer = AlamLight.elevated,
    onSecondaryContainer = AlamLight.text,
    tertiary = AlamLight.accent,
    onTertiary = AlamLight.text,
    background = AlamLight.background,
    onBackground = AlamLight.text,
    surface = AlamLight.surface,
    onSurface = AlamLight.text,
    surfaceVariant = AlamLight.elevated,
    onSurfaceVariant = AlamLight.muted,
    surfaceContainer = AlamLight.elevated,
    surfaceContainerHigh = AlamLight.elevated,
    outline = AlamLight.border,
    outlineVariant = AlamLight.border,
    error = AlamLight.error,
    onError = Color.White,
)

private val DarkScheme = darkColorScheme(
    primary = AlamDark.primary,
    onPrimary = AlamDark.onPrimary,
    primaryContainer = AlamDark.elevated,
    onPrimaryContainer = AlamDark.text,
    secondary = AlamDark.secondary,
    onSecondary = Color(0xFF2A1F0B),
    secondaryContainer = AlamDark.elevated,
    onSecondaryContainer = AlamDark.text,
    tertiary = AlamDark.accent,
    onTertiary = Color(0xFF1B2408),
    background = AlamDark.background,
    onBackground = AlamDark.text,
    surface = AlamDark.surface,
    onSurface = AlamDark.text,
    surfaceVariant = AlamDark.elevated,
    onSurfaceVariant = AlamDark.muted,
    surfaceContainer = AlamDark.elevated,
    surfaceContainerHigh = AlamDark.elevated,
    outline = AlamDark.border,
    outlineVariant = AlamDark.border,
    error = AlamDark.error,
    onError = Color(0xFF2A0B06),
)

@Composable
fun AppTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val scheme = if (darkTheme) DarkScheme else LightScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }
    MaterialTheme(colorScheme = scheme, typography = AlamTypography, shapes = AlamShapes, content = content)
}
