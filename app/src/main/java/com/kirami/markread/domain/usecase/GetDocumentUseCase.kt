package com.kirami.markread.domain.usecase

import com.kirami.markread.domain.model.Document
import com.kirami.markread.domain.repository.DocumentRepository

class GetDocumentUseCase(
    private val repository: DocumentRepository
) {
    suspend operator fun invoke(id: String): Document? {
        return repository.getDocumentById(id)
    }
}