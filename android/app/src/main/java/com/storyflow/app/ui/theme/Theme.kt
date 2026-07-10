package com.storyflow.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Brand = Color(0xFF6C4CE7)
private val BrandDark = Color(0xFF9B8AFB)
private val SurfaceDark = Color(0xFF121218)
private val SurfaceLight = Color(0xFFFAFAFC)

private val LightColors = lightColorScheme(
    primary = Brand,
    onPrimary = Color.White,
    secondary = Color(0xFF3D3558),
    background = SurfaceLight,
    surface = Color.White,
    onBackground = Color(0xFF1A1625),
    onSurface = Color(0xFF1A1625)
)

private val DarkColors = darkColorScheme(
    primary = BrandDark,
    onPrimary = Color(0xFF1A1625),
    secondary = Color(0xFFCFC6E8),
    background = SurfaceDark,
    surface = Color(0xFF1C1C24),
    onBackground = Color(0xFFF4F2FA),
    onSurface = Color(0xFFF4F2FA)
)

@Composable
fun StoryflowTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
