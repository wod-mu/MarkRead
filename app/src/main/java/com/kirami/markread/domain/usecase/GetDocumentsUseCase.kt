package com.kirami.markread.domain.usecase

import com.kirami.markread.domain.model.Document
import com.kirami.markread.domain.repository.DocumentRepository
import kotlinx.coroutines.flow.Flow

class GetDocumentsUseCase(
    private val repository: DocumentRepository
) {
    operator fun invoke(): Flow<List<Document>> = repository.getAllDocuments()
}