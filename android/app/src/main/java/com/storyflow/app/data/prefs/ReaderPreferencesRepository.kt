package com.storyflow.app.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore("reader_prefs")

enum class ReaderTheme {
    LIGHT, DARK, SEPIA, OLED
}

data class ReaderSettings(
    val fontSizeSp: Float = 18f,
    val lineHeight: Float = 1.6f,
    val horizontalPaddingDp: Float = 24f,
    val theme: ReaderTheme = ReaderTheme.LIGHT,
    val apiBaseUrl: String = ""
)

class ReaderPreferencesRepository(private val context: Context) {
    private object Keys {
        val FONT_SIZE = floatPreferencesKey("font_size")
        val LINE_HEIGHT = floatPreferencesKey("line_height")
        val H_PADDING = floatPreferencesKey("h_padding")
        val THEME = stringPreferencesKey("theme")
        val API_URL = stringPreferencesKey("api_url")
        val ONBOARDED = intPreferencesKey("onboarded")
    }

    val settings: Flow<ReaderSettings> = context.dataStore.data.map { prefs ->
        ReaderSettings(
            fontSizeSp = prefs[Keys.FONT_SIZE] ?: 18f,
            lineHeight = prefs[Keys.LINE_HEIGHT] ?: 1.6f,
            horizontalPaddingDp = prefs[Keys.H_PADDING] ?: 24f,
            theme = prefs[Keys.THEME]?.let { runCatching { ReaderTheme.valueOf(it) }.getOrNull() }
                ?: ReaderTheme.LIGHT,
            apiBaseUrl = prefs[Keys.API_URL] ?: ""
        )
    }

    suspend fun updateFontSize(size: Float) {
        context.dataStore.edit { it[Keys.FONT_SIZE] = size }
    }

    suspend fun updateLineHeight(value: Float) {
        context.dataStore.edit { it[Keys.LINE_HEIGHT] = value }
    }

    suspend fun updateHorizontalPadding(value: Float) {
        context.dataStore.edit { it[Keys.H_PADDING] = value }
    }

    suspend fun updateTheme(theme: ReaderTheme) {
        context.dataStore.edit { it[Keys.THEME] = theme.name }
    }

    suspend fun updateApiUrl(url: String) {
        context.dataStore.edit { it[Keys.API_URL] = url }
    }
}
