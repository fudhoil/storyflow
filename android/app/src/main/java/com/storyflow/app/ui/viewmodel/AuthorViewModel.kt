package com.storyflow.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.storyflow.app.data.model.AuthorDetailResponse
import com.storyflow.app.data.repository.StoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthorUiState(
    val isLoading: Boolean = true,
    val author: AuthorDetailResponse? = null,
    val error: String? = null
)

class AuthorViewModel(
    private val repository: StoryRepository,
    private val username: String
) : ViewModel() {
    private val _state = MutableStateFlow(AuthorUiState())
    val state: StateFlow<AuthorUiState> = _state.asStateFlow()

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            runCatching { repository.getAuthor(username) }
                .onSuccess { author ->
                    _state.update { it.copy(isLoading = false, author = author) }
                }
                .onFailure { error ->
                    _state.update {
                        val message = when {
                            error is java.net.ConnectException -> "Could not connect to server. Check your API URL in Settings."
                            error is java.net.UnknownHostException -> "Server not found. Check your API URL."
                            else -> error.message ?: "Failed to load author"
                        }
                        it.copy(isLoading = false, error = message)
                    }
                }
        }
    }

    companion object {
        fun factory(repository: StoryRepository, username: String) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AuthorViewModel(repository, username) as T
            }
        }
    }
}
