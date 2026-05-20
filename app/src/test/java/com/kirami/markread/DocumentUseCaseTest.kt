package com.kirami.markread

import com.kirami.markread.domain.model.Document
import com.kirami.markread.domain.repository.DocumentRepository
import com.kirami.markread.domain.usecase.GetDocumentUseCase
import com.kirami.markread.domain.usecase.GetDocumentsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class DocumentUseCaseTest {

    private val fakeRepo = FakeDocumentRepository()
    private val getDocumentsUseCase = GetDocumentsUseCase(fakeRepo)
    private val getDocumentUseCase = GetDocumentUseCase(fakeRepo)

    @Test
    fun `getAllDocuments returns all documents`() = runBlocking {
        fakeRepo.addDocument(Document("1", "Doc1", "", "content", 100L))
        fakeRepo.addDocument(Document("2", "Doc2", "", "content", 200L))

        val docs = getDocumentsUseCase().first()
        assertEquals(2, docs.size)
        assertEquals("Doc1", docs[0].title)
    }

    @Test
    fun `getDocumentById returns correct document`() = runBlocking {
        fakeRepo.addDocument(Document("1", "Doc1", "", "content", 100L))

        val doc = getDocumentUseCase("1")
        assertNotNull(doc)
        assertEquals("Doc1", doc?.title)
    }

    @Test
    fun `getDocumentById returns null for missing document`() = runBlocking {
        val doc = getDocumentUseCase("nonexistent")
        assertNull(doc)
    }

    @Test
    fun `reading progress updates correctly`() = runBlocking {
        fakeRepo.addDocument(Document("1", "Doc1", "", "content", 100L))
        fakeRepo.updateReadingProgress("1", 0.5f)

        val doc = getDocumentUseCase("1")
        assertEquals(0.5f, doc?.readingProgress, 0.01f)
    }

    private class FakeDocumentRepository : DocumentRepository {
        private val docs = MutableStateFlow<List<Document>>(emptyList())

        fun addDocument(doc: Document) {
            docs.value = docs.value + doc
        }

        override fun getAllDocuments() = docs

        override suspend fun getDocumentById(id: String) = docs.value.find { it.id == id }

        override fun searchDocuments(query: String) = MutableStateFlow(docs.value.filter {
            it.title.contains(query, true) || it.content.contains(query, true)
        })

        override suspend fun importDocumentFromUri(uri: android.net.Uri) = null

        override suspend fun importDocumentFromFile(file: java.io.File) = null

        override suspend fun updateDocument(document: Document) {
            docs.value = docs.value.map { if (it.id == document.id) document else it }
        }

        override suspend fun deleteDocumentById(id: String) {
            docs.value = docs.value.filter { it.id != id }
        }

        override suspend fun updateReadingProgress(id: String, progress: Float) {
            docs.value = docs.value.map { if (it.id == id) it.copy(readingProgress = progress) else it }
        }

        override fun getDocumentCount() = MutableStateFlow(docs.value.size)

        override fun scanForMarkdownFiles() = emptyList<java.io.File>()
    }
}