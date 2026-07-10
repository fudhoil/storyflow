package com.storyflow.app.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.storyflow.app.data.prefs.ReaderTheme

data class ReaderColors(
    val background: Color,
    val text: Color,
    val muted: Color,
    val accent: Color
)

@Composable
fun readerColors(theme: ReaderTheme): ReaderColors {
    return when (theme) {
        ReaderTheme.LIGHT -> ReaderColors(
            background = Color(0xFFFFFBF7),
            text = Color(0xFF1F1A24),
            muted = Color(0xFF6B6475),
            accent = Color(0xFF6C4CE7)
        )
        ReaderTheme.DARK -> ReaderColors(
            background = Color(0xFF14141A),
            text = Color(0xFFECEAF2),
            muted = Color(0xFF9A94A8),
            accent = Color(0xFF9B8AFB)
        )
        ReaderTheme.SEPIA -> ReaderColors(
            background = Color(0xFFF3E9D7),
            text = Color(0xFF3B2F2F),
            muted = Color(0xFF7A6555),
            accent = Color(0xFF8B5E3C)
        )
        ReaderTheme.OLED -> ReaderColors(
            background = Color.Black,
            text = Color(0xFFE8E8E8),
            muted = Color(0xFF8A8A8A),
            accent = Color(0xFFBBAAFF)
        )
    }
}
