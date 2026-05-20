package com.kirami.markread.domain.usecase

import com.kirami.markread.domain.repository.DocumentRepository

class DeleteDocumentByIdUseCase(
    private val repository: DocumentRepository
) {
    suspend operator fun invoke(id: String) {
        repository.deleteDocumentById(id)
    }
}