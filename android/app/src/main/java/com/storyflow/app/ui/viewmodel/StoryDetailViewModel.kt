package com.storyflow.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.storyflow.app.data.model.StoryDetailResponse
import com.storyflow.app.data.model.StorySummary
import com.storyflow.app.data.repository.StoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StoryDetailUiState(
    val isLoading: Boolean = true,
    val story: StoryDetailResponse? = null,
    val metadata: StorySummary? = null,
    val inLibrary: Boolean = false,
    val isDownloading: Boolean = false,
    val error: String? = null,
    val message: String? = null
)

class StoryDetailViewModel(
    private val repository: StoryRepository,
    private val storyUrl: String
) : ViewModel() {
    private val _state = MutableStateFlow(StoryDetailUiState())
    val state: StateFlow<StoryDetailUiState> = _state.asStateFlow()

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            val cached = repository.getCachedStory(storyUrl)
            _state.update { it.copy(isLoading = true, error = null, metadata = cached) }
            runCatching { repository.getStory(storyUrl) }
                .onSuccess { story ->
                    val inLibrary = repository.isInLibrary(storyUrl)
                    val metadata = cached ?: StorySummary(
                        id = story.id,
                        title = story.title ?: "Story",
                        author = story.author ?: "",
                        url = story.url,
                        coverUrl = story.coverUrl,
                        reads = story.reads?.toString(),
                        votes = story.votes?.toString(),
                        partCount = story.chapterCount.toString(),
                        description = story.description
                    )
                    _state.update {
                        it.copy(
                            isLoading = false,
                            story = story,
                            metadata = metadata,
                            inLibrary = inLibrary
                        )
                    }
                }
                .onFailure { error ->
                    _state.update {
                        val message = when {
                            error is java.net.ConnectException -> "Could not connect to server. Check your API URL in Settings."
                            error is java.net.UnknownHostException -> "Server not found. Check your API URL."
                            else -> error.message ?: "Failed to load story"
                        }
                        it.copy(isLoading = false, error = message)
                    }
                }
        }
    }

    fun toggleLibrary() {
        val story = _state.value.story ?: return
        val metadata = _state.value.metadata
        viewModelScope.launch {
            if (_state.value.inLibrary) {
                repository.removeFromLibrary(storyUrl)
                _state.update { it.copy(inLibrary = false, message = "Removed from library") }
            } else {
                repository.addToLibrary(
                    metadata ?: StorySummary(
                        id = story.id,
                        title = story.title ?: story.chapters.firstOrNull()?.title ?: "Story",
                        author = story.author ?: "",
                        url = story.url,
                        coverUrl = story.coverUrl,
                        reads = story.reads?.toString(),
                        votes = story.votes?.toString(),
                        partCount = story.chapterCount.toString(),
                        description = story.description
                    )
                )
                _state.update { it.copy(inLibrary = true, message = "Added to library") }
            }
        }
    }

    fun downloadAll() {
        val story = _state.value.story ?: return
        viewModelScope.launch {
            _state.update { it.copy(isDownloading = true, message = null) }
            runCatching {
                story.chapters.forEach { chapter ->
                    repository.downloadChapter(story.url, chapter.index, chapter.title, chapter.url)
                }
            }.onSuccess {
                _state.update { it.copy(isDownloading = false, message = "All chapters saved offline") }
            }.onFailure { error ->
                _state.update {
                    val message = when {
                        error is java.net.ConnectException -> "Could not connect to server."
                        error is java.net.SocketTimeoutException -> "Download timed out."
                        else -> error.message ?: "Download failed"
                    }
                    it.copy(
                        isDownloading = false,
                        error = message
                    )
                }
            }
        }
    }

    companion object {
        fun factory(repository: StoryRepository, storyUrl: String) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return StoryDetailViewModel(repository, storyUrl) as T
            }
        }
    }
}
