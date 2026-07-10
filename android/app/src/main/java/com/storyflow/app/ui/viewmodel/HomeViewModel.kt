package com.storyflow.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.storyflow.app.data.model.AuthorSummary
import com.storyflow.app.data.model.StorySummary
import com.storyflow.app.data.repository.StoryRepository
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val query: String = "",
    val isLoading: Boolean = false,
    val stories: List<StorySummary> = emptyList(),
    val authors: List<AuthorSummary> = emptyList(),
    val error: String? = null,
    val hasSearched: Boolean = false
)

@OptIn(FlowPreview::class)
class HomeViewModel(private val repository: StoryRepository) : ViewModel() {
    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    private val queryInput = MutableStateFlow("")
    private var searchJob: Job? = null

    // Tracks the last query actually searched, so the debounced pipeline doesn't
    // re-run a query that an explicit trigger (IME/button/chip) already handled.
    private var lastSearchedQuery: String? = null

    init {
        viewModelScope.launch {
            queryInput
                .debounce(SEARCH_DEBOUNCE_MS)
                .distinctUntilChanged()
                .collect { raw ->
                    val query = raw.trim()
                    when {
                        query == lastSearchedQuery -> Unit
                        query.length < MIN_QUERY_LENGTH -> clearResults()
                        else -> performSearch(query)
                    }
                }
        }
    }

    fun onQueryChange(value: String) {
        _state.update { it.copy(query = value, error = null) }
        queryInput.value = value
    }

    /** Explicit search from genre chips: bypasses the debounce. */
    fun searchFor(query: String) {
        _state.update { it.copy(query = query) }
        queryInput.value = query
        search()
    }

    /** Explicit search from the IME action or the trailing "Search" affordance. */
    fun search() {
        val query = _state.value.query.trim()
        if (query.isEmpty()) return
        performSearch(query)
    }

    private fun clearResults() {
        searchJob?.cancel()
        lastSearchedQuery = null
        _state.update {
            it.copy(isLoading = false, stories = emptyList(), authors = emptyList(), error = null, hasSearched = false)
        }
    }

    private fun performSearch(query: String) {
        lastSearchedQuery = query
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null, hasSearched = true) }
            runCatching {
                val storiesDeferred = async { repository.search(query) }
                val authorsDeferred = async { repository.searchUsers(query) }
                storiesDeferred.await() to authorsDeferred.await()
            }
                .onSuccess { (stories, authors) ->
                    _state.update { it.copy(isLoading = false, stories = stories, authors = authors) }
                }
                .onFailure { error ->
                    if (error is kotlinx.coroutines.CancellationException) throw error
                    _state.update {
                        val message = when {
                            error is java.net.ConnectException -> "Could not connect to server. Check your API URL in Settings and ensure the backend is running."
                            error is java.net.UnknownHostException -> "Server not found. Check your API URL and internet connection."
                            error is java.net.SocketTimeoutException -> "Connection timed out. The server might be busy or unreachable."
                            else -> error.message ?: "Search failed. Is the API server running?"
                        }
                        it.copy(
                            isLoading = false,
                            error = message
                        )
                    }
                }
        }
    }

    companion object {
        private const val SEARCH_DEBOUNCE_MS = 450L
        private const val MIN_QUERY_LENGTH = 3

        fun factory(repository: StoryRepository) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return HomeViewModel(repository) as T
            }
        }
    }
}
