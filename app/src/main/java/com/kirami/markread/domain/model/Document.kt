package com.kirami.markread.domain.model

data class Document(
    val id: String,
    val title: String,
    val filePath: String,
    val content: String,
    val lastModified: Long,
    val readingProgress: Float = 0f,
    val fileSize: Long = 0L,
    val createdAt: Long = System.currentTimeMillis()
) {
    val isRead: Boolean
        get() = readingProgress > 0f

    val formattedSize: String
        get() {
            return when {
                fileSize < 1024 -> "$fileSize B"
                fileSize < 1024 * 1024 -> "${fileSize / 1024} KB"
                else -> "${fileSize / (1024 * 1024)} MB"
            }
        }

    val readingProgressPercent: Int
        get() = (readingProgress * 100).toInt()
}