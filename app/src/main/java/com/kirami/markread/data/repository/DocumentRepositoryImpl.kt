package com.kirami.markread.data.repository

import android.net.Uri
import com.kirami.markread.data.database.DocumentEntity
import com.kirami.markread.data.database.DocumentStore
import com.kirami.markread.data.file.FileManager
import com.kirami.markread.domain.model.Document
import com.kirami.markread.domain.repository.DocumentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.File
import java.util.UUID

class DocumentRepositoryImpl(
    private val documentStore: DocumentStore,
    private val fileManager: FileManager
) : DocumentRepository {

    override fun getAllDocuments(): Flow<List<Document>> {
        return documentStore.getAllDocuments().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getDocumentById(id: String): Document? {
        return documentStore.getDocumentById(id)?.toDomain()
    }

    override fun searchDocuments(query: String): Flow<List<Document>> {
        return documentStore.searchDocuments(query).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun importDocumentFromUri(uri: Uri): Document? {
        val fileName = fileManager.getFileNameFromUri(uri) ?: return null
        val content = fileManager.readTextFromUri(uri) ?: return null
        val fileSize = fileManager.getFileSizeFromUri(uri)
        val internalFile = fileManager.copyFileToInternal(uri, fileName) ?: return null

        val document = DocumentEntity(
            id = UUID.randomUUID().toString(),
            title = fileName.removeSuffix(".md"),
            filePath = internalFile.absolutePath,
            content = content,
            lastModified = System.currentTimeMillis(),
            fileSize = fileSize
        )
        documentStore.insertDocument(document)
        return document.toDomain()
    }

    override suspend fun importDocumentFromFile(file: File): Document? {
        if (!file.exists() || !file.canRead()) return null
        val content = fileManager.readTextFromFile(file) ?: return null
        val fileName = file.name

        val document = DocumentEntity(
            id = UUID.randomUUID().toString(),
            title = fileName.removeSuffix(".md"),
            filePath = file.absolutePath,
            content = content,
            lastModified = file.lastModified(),
            fileSize = file.length()
        )
        documentStore.insertDocument(document)
        return document.toDomain()
    }

    override suspend fun updateDocument(document: Document) {
        documentStore.updateDocument(document.toEntity())
    }

    override suspend fun deleteDocumentById(id: String) {
        val doc = documentStore.getDocumentById(id)
        doc?.let {
            val file = File(it.filePath)
            fileManager.deleteFile(file)
            documentStore.deleteDocumentById(id)
        }
    }

    override suspend fun updateReadingProgress(id: String, progress: Float) {
        documentStore.updateReadingProgress(id, progress.coerceIn(0f, 1f))
    }

    override fun getDocumentCount(): Flow<Int> {
        return documentStore.getDocumentCount()
    }

    override fun scanForMarkdownFiles(): List<File> {
        val internalDir = fileManager.getInternalDocumentsDir()
        return fileManager.listMarkdownFiles(internalDir)
    }

    private fun DocumentEntity.toDomain(): Document = Document(
        id = id, title = title, filePath = filePath, content = content,
        lastModified = lastModified, readingProgress = readingProgress,
        fileSize = fileSize, createdAt = createdAt
    )

    private fun Document.toEntity(): DocumentEntity = DocumentEntity(
        id = id, title = title, filePath = filePath, content = content,
        lastModified = lastModified, readingProgress = readingProgress,
        fileSize = fileSize, createdAt = createdAt
    )
}