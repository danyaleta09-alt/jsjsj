package com.kenlis.articulo.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class AppColors(
    val bg: Color,
    val surface: Color,
    val surface2: Color,
    val island: Color,
    val text: Color,
    val muted: Color,
    val accent: Color
)

val DarkColors = AppColors(DarkBg, DarkSurface, DarkSurface2, DarkIsland, DarkText, DarkMuted, DarkAccent)
val LightColors = AppColors(LightBg, LightSurface, LightSurface2, LightIsland, LightText, LightMuted, LightAccent)

val LocalAppColors = staticCompositionLocalOf { DarkColors }

@Composable
fun ArticuloTheme(dark: Boolean, content: @Composable () -> Unit) {
    val colors = if (dark) DarkColors else LightColors
    val scheme = if (dark) {
        darkColorScheme(primary = colors.accent, background = colors.bg, surface = colors.surface)
    } else {
        lightColorScheme(primary = colors.accent, background = colors.bg, surface = colors.surface)
    }
    CompositionLocalProvider(LocalAppColors provides colors) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
