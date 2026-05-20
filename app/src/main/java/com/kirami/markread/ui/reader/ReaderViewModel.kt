package com.kirami.markread.ui.reader

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kirami.markread.domain.model.Document
import com.kirami.markread.domain.usecase.GetDocumentUseCase
import com.kirami.markread.domain.usecase.UpdateReadingProgressUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReaderUiState(
    val document: Document? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val fontSize: Float = 16f,
    val lineSpacing: Float = 1.6f,
    val showFontSlider: Boolean = false,
    val isSepiaMode: Boolean = false,
    val tableOfContents: List<TableOfContentsItem> = emptyList(),
    val scrollTargetHeading: String? = null,
    val initialScrollProgress: Float = 0f
)

data class TableOfContentsItem(
    val title: String,
    val level: Int,
    val position: Int
)

class ReaderViewModel(
    private val documentId: String,
    private val getDocumentUseCase: GetDocumentUseCase,
    private val updateReadingProgressUseCase: UpdateReadingProgressUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReaderUiState())
    val uiState: StateFlow<ReaderUiState> = _uiState.asStateFlow()

    init { loadDocument() }

    override fun onCleared() {
        super.onCleared()
        _uiState.value.document?.let { doc ->
            if (doc.readingProgress > 0f) {
                viewModelScope.launch { updateReadingProgressUseCase(documentId, doc.readingProgress) }
            }
        }
    }

    private fun loadDocument() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val doc = getDocumentUseCase(documentId)
                if (doc != null) {
                    val toc = parseTableOfContents(doc.content)
                    _uiState.update {
                        it.copy(
                            document = doc, isLoading = false, tableOfContents = toc,
                            initialScrollProgress = doc.readingProgress
                        )
                    }
                } else {
                    _uiState.update { it.copy(error = "Document not found", isLoading = false) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message ?: "Load failed", isLoading = false) }
            }
        }
    }

    fun onTocItemClick(item: TableOfContentsItem) {
        _uiState.update { it.copy(scrollTargetHeading = item.title) }
    }

    fun onScrollTargetConsumed() {
        _uiState.update { it.copy(scrollTargetHeading = null, initialScrollProgress = 0f) }
    }

    fun onFontSizeChange(size: Float) {
        _uiState.update { it.copy(fontSize = size.coerceIn(12f, 24f)) }
    }

    fun onLineSpacingChange(spacing: Float) {
        _uiState.update { it.copy(lineSpacing = spacing.coerceIn(1f, 2.5f)) }
    }

    fun toggleFontSlider() {
        _uiState.update { it.copy(showFontSlider = !it.showFontSlider) }
    }

    fun toggleSepiaMode() {
        _uiState.update { it.copy(isSepiaMode = !it.isSepiaMode) }
    }

    fun onReadingProgressChange(progress: Float) {
        viewModelScope.launch {
            updateReadingProgressUseCase(documentId, progress)
            _uiState.update { state ->
                state.document?.let { state.copy(document = it.copy(readingProgress = progress)) } ?: state
            }
        }
    }

    fun onClearError() { _uiState.update { it.copy(error = null) } }

    private fun parseTableOfContents(content: String): List<TableOfContentsItem> {
        val items = mutableListOf<TableOfContentsItem>()
        content.lines().forEachIndexed { index, line ->
            Regex("^(#{1,6})\\s+(.+)").find(line)?.let { match ->
                items.add(TableOfContentsItem(
                    title = match.groupValues[2].trim(),
                    level = match.groupValues[1].length,
                    position = index
                ))
            }
        }
        return items
    }
}