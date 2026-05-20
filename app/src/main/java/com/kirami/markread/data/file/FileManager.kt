package com.kirami.markread.data.file

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import timber.log.Timber
import java.io.File
import java.io.FileOutputStream

class FileManager(
    private val context: Context
) {
    fun readTextFromUri(uri: Uri): String? {
        return try {
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                inputStream.bufferedReader().readText()
            }
        } catch (e: Exception) {
            Timber.e(e)
            null
        }
    }

    fun readTextFromFile(file: File): String? {
        return try {
            if (file.exists() && file.canRead()) {
                file.readText()
            } else {
                null
            }
        } catch (e: Exception) {
            Timber.e(e)
            null
        }
    }

    fun getFileNameFromUri(uri: Uri): String? {
        return try {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                cursor.moveToFirst()
                cursor.getString(nameIndex)
            }
        } catch (e: Exception) {
            Timber.e(e)
            null
        }
    }

    fun getFileSizeFromUri(uri: Uri): Long {
        return try {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val sizeIndex = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_SIZE)
                cursor.moveToFirst()
                cursor.getLong(sizeIndex)
            } ?: 0L
        } catch (e: Exception) {
            Timber.e(e)
            0L
        }
    }

    fun copyFileToInternal(uri: Uri, fileName: String): File? {
        return try {
            val internalDir = File(context.filesDir, "documents")
            if (!internalDir.exists()) {
                internalDir.mkdirs()
            }
            val outputFile = File(internalDir, fileName)
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                FileOutputStream(outputFile).use { outputStream ->
                    inputStream.copyTo(outputStream)
                }
            }
            outputFile
        } catch (e: Exception) {
            Timber.e(e)
            null
        }
    }

    fun deleteFile(file: File): Boolean {
        return try {
            if (file.exists()) {
                file.delete()
            } else {
                false
            }
        } catch (e: Exception) {
            Timber.e(e)
            false
        }
    }

    fun getInternalDocumentsDir(): File {
        val dir = File(context.filesDir, "documents")
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    fun listMarkdownFiles(directory: File): List<File> {
        return directory.listFiles { file ->
            file.isFile && file.extension.equals("md", ignoreCase = true)
        }?.toList() ?: emptyList()
    }
}