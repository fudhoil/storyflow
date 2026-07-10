package com.storyflow.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.storyflow.app.data.model.ChapterContentResponse
import com.storyflow.app.data.model.ChapterSummary
import com.storyflow.app.data.prefs.ReaderPreferencesRepository
import com.storyflow.app.data.prefs.ReaderTheme
import com.storyflow.app.data.repository.StoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReaderUiState(
    val isLoading: Boolean = true,
    val chapter: ChapterContentResponse? = null,
    val chapterTitle: String = "",
    val chapterIndex: Int = 0,
    val totalChapters: Int = 1,
    val hasPrevious: Boolean = false,
    val hasNext: Boolean = false,
    val error: String? = null,
    val showControls: Boolean = true,
    val showSettings: Boolean = false
)

class ReaderViewModel(
    private val repository: StoryRepository,
    private val prefs: ReaderPreferencesRepository,
    private val storyUrl: String,
    initialChapterUrl: String,
    initialChapterIndex: Int,
    initialChapterTitle: String,
    private val totalChapters: Int
) : ViewModel() {
    private val _state = MutableStateFlow(
        ReaderUiState(
            chapterTitle = initialChapterTitle,
            chapterIndex = initialChapterIndex,
            totalChapters = totalChapters
        )
    )
    val state: StateFlow<ReaderUiState> = _state.asStateFlow()

    private var chapters: List<ChapterSummary> = emptyList()
    private var currentUrl: String = initialChapterUrl
    private var currentIndex: Int = initialChapterIndex
    private var currentTitle: String = initialChapterTitle

    init {
        loadChapter()
        loadChapterList()
    }

    private fun loadChapterList() {
        viewModelScope.launch {
            runCatching { repository.getStory(storyUrl) }
                .onSuccess { story ->
                    chapters = story.chapters
                    updateNavigationState()
                }
        }
    }

    private fun updateNavigationState() {
        _state.update {
            it.copy(
                hasPrevious = currentIndex > 0 && chapters.isNotEmpty(),
                hasNext = chapters.isNotEmpty() && currentIndex < chapters.size - 1
            )
        }
    }

    private fun loadChapter() {
        viewModelScope.launch {
            _state.update {
                it.copy(
                    isLoading = true,
                    error = null,
                    chapterTitle = currentTitle,
                    chapterIndex = currentIndex
                )
            }
            runCatching { repository.getChapter(currentUrl) }
                .onSuccess { chapter ->
                    repository.updateReadingProgress(
                        storyUrl = storyUrl,
                        chapterIndex = currentIndex,
                        chapterTitle = currentTitle,
                        chapterUrl = currentUrl,
                        totalChapters = if (chapters.isNotEmpty()) chapters.size else totalChapters
                    )
                    _state.update { it.copy(isLoading = false, chapter = chapter) }
                    updateNavigationState()
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(isLoading = false, error = error.message ?: "Failed to load chapter")
                    }
                }
        }
    }

    fun retry() {
        loadChapter()
    }

    fun goToNextChapter() {
        val next = chapters.getOrNull(currentIndex + 1) ?: return
        currentUrl = next.url
        currentIndex = next.index
        currentTitle = next.title
        loadChapter()
    }

    fun goToPreviousChapter() {
        val previous = chapters.getOrNull(currentIndex - 1) ?: return
        currentUrl = previous.url
        currentIndex = previous.index
        currentTitle = previous.title
        loadChapter()
    }

    fun toggleControls() {
        _state.update { it.copy(showControls = !it.showControls) }
    }

    fun toggleSettingsPanel() {
        _state.update { it.copy(showSettings = !it.showSettings) }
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

    fun updateTheme(theme: ReaderTheme) {
        viewModelScope.launch { prefs.updateTheme(theme) }
    }

    companion object {
        fun factory(
            repository: StoryRepository,
            prefs: ReaderPreferencesRepository,
            storyUrl: String,
            chapterUrl: String,
            chapterIndex: Int,
            chapterTitle: String,
            totalChapters: Int
        ) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ReaderViewModel(
                    repository, prefs, storyUrl, chapterUrl, chapterIndex, chapterTitle, totalChapters
                ) as T
            }
        }
    }
}
