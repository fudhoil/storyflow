package com.storyflow.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.storyflow.app.data.prefs.ReaderPreferencesRepository
import com.storyflow.app.data.prefs.ReaderTheme
import com.storyflow.app.data.api.ApiClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SettingsViewModel(private val prefs: ReaderPreferencesRepository) : ViewModel() {
    private val _connectionResult = MutableStateFlow<String?>(null)
    val connectionResult = _connectionResult.asStateFlow()

    fun testConnection(url: String) {
        viewModelScope.launch {
            _connectionResult.value = "Testing..."
            val previousUrl = ApiClient.getBaseUrl()
            try {
                ApiClient.setBaseUrl(url)
                ApiClient.api.search("test")
                _connectionResult.value = "Success! Connected to server."
            } catch (e: Exception) {
                _connectionResult.value = "Failed: ${e.message ?: "Unknown error"}"
            } finally {
                // Restore previous URL so we don't change it unless the user clicks Save
                ApiClient.setBaseUrl(previousUrl)
            }
        }
    }

    fun clearConnectionResult() {
        _connectionResult.value = null
    }

    fun updateApiUrl(url: String) {
        viewModelScope.launch { prefs.updateApiUrl(url) }
    }

    fun updateTheme(theme: ReaderTheme) {
        viewModelScope.launch { prefs.updateTheme(theme) }
    }

    fun updateFontSize(size: Float) {
        viewModelScope.launch { prefs.updateFontSize(size) }
    }

    fun updateLineHeight(value: Float) {
        viewModelScope.launch { prefs.updateLineHeight(value) }
    }

    fun updatePadding(value: Float) {
        viewModelScope.launch { prefs.updateHorizontalPadding(value) }
    }

    companion object {
        fun factory(prefs: ReaderPreferencesRepository) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return SettingsViewModel(prefs) as T
            }
        }
    }
}
