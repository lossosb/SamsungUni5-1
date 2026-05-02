package com.samsung.uni5_1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.samsung.uni5_1.ui.theme.SamsungUni51Theme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SamsungUni51Theme {
                NotesApp(NoteStorage(this))
            }
        }
    }
}

private data class EditorState(
    val fileName: String? = null,
    val title: String = "",
    val content: String = "",
)

@Composable
private fun NotesApp(storage: NoteStorage) {
    var notes by remember { mutableStateOf(storage.loadNotes()) }
    var editorState by remember { mutableStateOf<EditorState?>(null) }

    if (editorState == null) {
        NotesListScreen(
            notes = notes,
            onCreate = { editorState = EditorState() },
            onEdit = { note ->
                editorState = EditorState(
                    fileName = note.fileName,
                    title = note.title,
                    content = note.content,
                )
            },
            onDelete = { note ->
                storage.deleteNote(note.fileName)
                notes = storage.loadNotes()
            },
        )
    } else {
        NoteEditorScreen(
            state = editorState!!,
            onBack = { editorState = null },
            onSave = { fileName, title, content ->
                storage.saveNote(fileName, title, content)
                notes = storage.loadNotes()
                editorState = null
            },
        )
    }
}

@Composable
private fun NotesListScreen(
    notes: List<Note>,
    onCreate: () -> Unit,
    onEdit: (Note) -> Unit,
    onDelete: (Note) -> Unit,
) {
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onCreate) {
                Text(text = "+", style = MaterialTheme.typography.headlineMedium)
            }
        },
    ) { innerPadding ->
        if (notes.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                Text("У вас пока нет записей\nНажмите + чтобы создать первую")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(notes, key = { it.fileName }) { note ->
                    NoteCard(note = note, onEdit = { onEdit(note) }, onDelete = { onDelete(note) })
                }
            }
        }
    }
}

@Composable
private fun NoteCard(
    note: Note,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    var menuExpanded by remember { mutableStateOf(false) }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = note.title.ifBlank { "Без названия" },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = note.content.ifBlank { "Пустая запись" },
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = formatDate(note.updatedAt),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Box {
                Text(
                    text = "⋮",
                    modifier = Modifier
                        .padding(start = 12.dp)
                        .clickable { menuExpanded = true },
                    style = MaterialTheme.typography.headlineSmall,
                )
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                ) {
                    DropdownMenuItem(
                        text = { Text("Удалить") },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NoteEditorScreen(
    state: EditorState,
    onBack: () -> Unit,
    onSave: (String?, String, String) -> Unit,
) {
    var title by remember(state.fileName) { mutableStateOf(state.title) }
    var content by remember(state.fileName) { mutableStateOf(state.content) }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(onClick = onBack) { Text("Назад") }
                Text(
                    text = if (state.fileName == null) "Новая запись" else "Редактировать",
                    style = MaterialTheme.typography.titleLarge,
                )
                Button(
                    onClick = { onSave(state.fileName, title, content) },
                    enabled = title.isNotBlank() || content.isNotBlank(),
                ) {
                    Text("Сохранить")
                }
            }
            Spacer(Modifier.height(20.dp))
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Заголовок (опционально)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text("Ваша запись...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            )
        }
    }
}

private fun formatDate(timestamp: Long): String =
    SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault()).format(Date(timestamp))
