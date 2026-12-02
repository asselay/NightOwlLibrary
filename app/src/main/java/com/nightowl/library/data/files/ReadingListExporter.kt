package com.nightowl.library.data.files

import android.content.ContentResolver
import android.net.Uri
import com.nightowl.library.data.model.SavedBook
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ReadingListExporter(private val contentResolver: ContentResolver) {

    suspend fun exportToCsv(uri: Uri, books: List<SavedBook>): Int = withContext(Dispatchers.IO) {
        val stream = contentResolver.openOutputStream(uri)
            ?: throw IOException("Cannot open the selected file.")
        stream.bufferedWriter().use { writer ->
            writer.appendLine("Title,Author,First published,Status,Rating,Note")
            books.forEach { book ->
                val row = listOf(
                    book.title,
                    book.author,
                    book.firstPublishYear?.toString() ?: "",
                    book.status.label,
                    book.rating.toString(),
                    book.note
                ).joinToString(",") { escape(it) }
                writer.appendLine(row)
            }
        }
        books.size
    }

    private fun escape(value: String): String = "\"" + value.replace("\"", "\"\"") + "\""
}