package org.banaraslitfest.app.ui.theme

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

private val LightColorScheme = lightColorScheme(
    primary = BrandCrimson,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFEDE8),
    onPrimaryContainer = BrandEspresso,
    secondary = BrandEspresso,
    onSecondary = Color.White,
    secondaryContainer = BrandGoldSoft,
    onSecondaryContainer = BrandEspresso,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = Color(0xFFF5F3F0),
    onSurfaceVariant = LightTextMuted,
    outline = Color(0xFFE7E5E4)
)

private val DarkColorScheme = darkColorScheme(
    primary = BrandCrimsonDark,
    onPrimary = Color(0xFF2B0802),
    primaryContainer = Color(0xFF4A180D),
    onPrimaryContainer = Color(0xFFFFDAD2),
    secondary = BrandGoldSoft,
    onSecondary = BrandEspresso,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = Color(0xFF26262C),
    onSurfaceVariant = DarkTextMuted,
    outline = Color(0xFF3A3A42)
)

@Composable
fun BanarasLitFestTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}
