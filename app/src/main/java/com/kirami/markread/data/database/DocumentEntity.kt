package com.kirami.markread.data.database

data class DocumentEntity(
    val id: String,
    val title: String,
    val filePath: String,
    val content: String,
    val lastModified: Long,
    val readingProgress: Float = 0f,
    val fileSize: Long = 0L,
    val createdAt: Long = System.currentTimeMillis()
)