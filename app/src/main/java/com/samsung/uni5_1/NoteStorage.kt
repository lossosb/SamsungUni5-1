package com.samsung.uni5_1

import android.content.Context
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class Note(
    val fileName: String,
    val title: String,
    val content: String,
    val updatedAt: Long,
)

class NoteStorage(context: Context) {
    private val notesDir = File(context.filesDir, "notes").apply { mkdirs() }

    fun loadNotes(): List<Note> =
        notesDir.listFiles()
            .orEmpty()
            .filter { it.isFile && it.extension == "txt" }
            .sortedByDescending { it.lastModified() }
            .map { it.toNote() }

    fun saveNote(existingFileName: String?, title: String, content: String): Note {
        val fileName = existingFileName ?: buildFileName(title)
        val file = File(notesDir, fileName)
        file.writeText(title.trim() + "\n" + content.trimEnd())
        return file.toNote()
    }

    fun deleteNote(fileName: String) {
        File(notesDir, fileName).delete()
    }

    private fun buildFileName(title: String): String {
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val safeTitle = title
            .trim()
            .lowercase(Locale.getDefault())
            .replace(Regex("[^a-z0-9а-я_-]+"), "_")
            .trim('_')
            .ifBlank { "note" }
            .take(24)
        return "${stamp}_$safeTitle.txt"
    }

    private fun File.toNote(): Note {
        val text = readText()
        val lines = text.split("\n", limit = 2)
        val title = lines.firstOrNull().orEmpty()
        val content = lines.getOrNull(1).orEmpty()
        return Note(
            fileName = name,
            title = title,
            content = content,
            updatedAt = lastModified(),
        )
    }
}
