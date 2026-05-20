package com.kirami.markread.domain.usecase

import android.net.Uri
import com.kirami.markread.domain.model.Document
import com.kirami.markread.domain.repository.DocumentRepository

class ImportDocumentFromUriUseCase(
    private val repository: DocumentRepository
) {
    suspend operator fun invoke(uri: Uri): Document? = repository.importDocumentFromUri(uri)
}