package com.example.securediary.presentation.notebooks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.securediary.presentation.components.EmptyStateView
import com.example.securediary.presentation.components.NoteCard
import com.example.securediary.presentation.home.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotebookDetailScreen(
    notebookId: String,
    viewModel: HomeViewModel,
    onNavigateToEditor: (noteId: String?, notebookId: String?, isPrivate: Boolean) -> Unit,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val notebook = uiState.notebooks.find { it.id == notebookId }
    val notesInNotebook = uiState.notes.filter { it.notebookId == notebookId }
    val isArchiveNotebook = notebook?.name.equals("Archive Notes", ignoreCase = true)

    var selectedNoteIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    val isSelectionMode = selectedNoteIds.isNotEmpty()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    if (isSelectionMode) {
                        Text(
                            text = "${selectedNoteIds.size} Selected",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    } else {
                        Text(
                            text = notebook?.name ?: "Notebook",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                },
                navigationIcon = {
                    if (isSelectionMode) {
                        IconButton(onClick = { selectedNoteIds = emptySet() }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear Selection"
                            )
                        }
                    } else {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    }
                },
                actions = {
                    // UPPER RIGHT CORNER ACTION: "Move to All Notes" (Appears when note(s) are selected in Archive)
                    if (isArchiveNotebook && isSelectionMode) {
                        Button(
                            onClick = {
                                val selectedNotes = notesInNotebook.filter { selectedNoteIds.contains(it.id) }
                                selectedNotes.forEach { note ->
                                    viewModel.unarchiveNote(note)
                                }
                                selectedNoteIds = emptySet()
                            },
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Unarchive,
                                contentDescription = "Move to All Notes",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Move to All Notes",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        if (notesInNotebook.isEmpty()) {
            EmptyStateView(
                message = if (isArchiveNotebook) "No archived notes found." else "This notebook is empty.",
                modifier = Modifier.padding(innerPadding)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(notesInNotebook, key = { it.id }) { note ->
                    val isSelected = selectedNoteIds.contains(note.id)
                    NoteCard(
                        note = note,
                        isSelected = isSelected,
                        isSelectionMode = isSelectionMode,
                        onClick = {
                            if (isSelectionMode) {
                                selectedNoteIds = if (isSelected) selectedNoteIds - note.id else selectedNoteIds + note.id
                            } else {
                                onNavigateToEditor(note.id, note.notebookId, note.isPrivate)
                            }
                        },
                        onLongClick = {
                            selectedNoteIds = if (isSelected) selectedNoteIds - note.id else selectedNoteIds + note.id
                        },
                        onFavoriteToggle = { viewModel.toggleFavorite(note) }
                    )
                }
            }
        }
    }
}
