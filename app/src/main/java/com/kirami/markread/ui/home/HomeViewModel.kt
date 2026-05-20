package com.kirami.markread.ui.home

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kirami.markread.domain.model.Document
import com.kirami.markread.domain.usecase.DeleteDocumentByIdUseCase
import com.kirami.markread.domain.usecase.GetDocumentsUseCase
import com.kirami.markread.domain.usecase.ImportDocumentFromUriUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val documents: List<Document> = emptyList(),
    val filteredDocuments: List<Document> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val sortBy: SortBy = SortBy.DATE,
    val sortAscending: Boolean = false
) {
    enum class SortBy { NAME, DATE, SIZE }
}

class HomeViewModel(
    private val getDocumentsUseCase: GetDocumentsUseCase,
    private val importDocumentFromUriUseCase: ImportDocumentFromUriUseCase,
    private val deleteDocumentByIdUseCase: DeleteDocumentByIdUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init { loadDocuments() }

    private fun loadDocuments() {
        getDocumentsUseCase()
            .catch { _uiState.update { it.copy(error = "Load failed") } }
            .onEach { docs ->
                _uiState.update {
                    it.copy(
                        documents = docs,
                        filteredDocuments = sortDocs(if (it.searchQuery.isEmpty()) docs
                            else docs.filter { d -> d.title.contains(it.searchQuery, true) || d.content.contains(it.searchQuery, true) }, it.sortBy, it.sortAscending),
                        isLoading = false
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    fun onSortChange(sortBy: HomeUiState.SortBy) {
        _uiState.update { state ->
            val asc = if (state.sortBy == sortBy) !state.sortAscending else false
            state.copy(sortBy = sortBy, sortAscending = asc, filteredDocuments = sortDocs(state.filteredDocuments, sortBy, asc))
        }
    }

    private fun sortDocs(docs: List<Document>, by: HomeUiState.SortBy, asc: Boolean): List<Document> {
        val sorted = when (by) {
            HomeUiState.SortBy.NAME -> docs.sortedBy { it.title }
            HomeUiState.SortBy.DATE -> docs.sortedBy { it.lastModified }
            HomeUiState.SortBy.SIZE -> docs.sortedBy { it.fileSize }
        }
        return if (asc) sorted else sorted.reversed()
    }

    private fun filterCurrent(docs: List<Document>, query: String, by: HomeUiState.SortBy, asc: Boolean): List<Document> {
        val filtered = if (query.isEmpty()) docs else docs.filter { it.title.contains(query, true) || it.content.contains(query, true) }
        return sortDocs(filtered, by, asc)
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { state ->
            state.copy(
                searchQuery = query,
                filteredDocuments = filterCurrent(state.documents, query, state.sortBy, state.sortAscending)
            )
        }
    }

    fun onImportDocument(uri: Uri) {
        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            try {
                importDocumentFromUriUseCase(uri)
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun onDeleteDocument(documentId: String) {
        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            try {
                deleteDocumentByIdUseCase(documentId)
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun onClearError() { _uiState.update { it.copy(error = null) } }
}