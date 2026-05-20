package com.kirami.markread.domain.usecase

import com.kirami.markread.domain.repository.DocumentRepository

class UpdateReadingProgressUseCase(
    private val repository: DocumentRepository
) {
    suspend operator fun invoke(id: String, progress: Float) {
        repository.updateReadingProgress(id, progress)
    }
}