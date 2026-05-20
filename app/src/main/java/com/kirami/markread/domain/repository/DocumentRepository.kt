package com.kirami.markread.domain.repository

import android.net.Uri
import com.kirami.markread.domain.model.Document
import kotlinx.coroutines.flow.Flow
import java.io.File

interface DocumentRepository {
    fun getAllDocuments(): Flow<List<Document>>
    suspend fun getDocumentById(id: String): Document?
    fun searchDocuments(query: String): Flow<List<Document>>
    suspend fun importDocumentFromUri(uri: Uri): Document?
    suspend fun importDocumentFromFile(file: File): Document?
    suspend fun updateDocument(document: Document)
    suspend fun deleteDocumentById(id: String)
    suspend fun updateReadingProgress(id: String, progress: Float)
    fun getDocumentCount(): Flow<Int>
    fun scanForMarkdownFiles(): List<File>
}