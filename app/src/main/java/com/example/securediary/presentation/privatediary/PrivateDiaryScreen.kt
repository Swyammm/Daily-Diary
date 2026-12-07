package com.example.securediary.presentation.privatediary

import android.app.Activity
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.securediary.presentation.components.EmptyStateView
import com.example.securediary.presentation.components.NoteCard
import kotlinx.coroutines.delay

@Composable
private fun TwoSidedPrivateVaultLogo(
    modifier: Modifier = Modifier
) {
    val rotationY = remember { Animatable(0f) }
    val density = LocalDensity.current.density
    val primary = MaterialTheme.colorScheme.primary
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer

    LaunchedEffect(Unit) {
        delay(300)
        rotationY.animateTo(
            targetValue = 360f,
            animationSpec = tween(durationMillis = 1600, easing = FastOutSlowInEasing)
        )
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(42.dp)
            .graphicsLayer {
                this.rotationY = rotationY.value
                cameraDistance = 14f * density
            }
    ) {
        val currentAngle = (rotationY.value % 360f + 360f) % 360f
        val isBackSide = currentAngle in 90f..270f

        if (!isBackSide) {
            Surface(
                shape = CircleShape,
                color = primaryContainer,
                border = BorderStroke(1.5.dp, primary.copy(alpha = 0.5f)),
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxSize()
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Book,
                        contentDescription = "Daily Diary Logo",
                        tint = primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        } else {
            Surface(
                shape = CircleShape,
                color = primary,
                border = BorderStroke(1.5.dp, primaryContainer),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        this.rotationY = 180f
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Private Vault Lock Logo",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivateDiaryScreen(
    viewModel: PrivateDiaryViewModel,
    onNavigateToEditor: (noteId: String?, notebookId: String?, isPrivate: Boolean) -> Unit,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val activity = context as? Activity

    val archiveNotebookId = remember(uiState.notebooks) {
        uiState.notebooks.find { it.name.equals("Archive Notes", ignoreCase = true) }?.id
    }

    val visibleNotebooks = remember(uiState.notebooks) {
        uiState.notebooks.filter { !it.name.equals("Archive Notes", ignoreCase = true) }
    }

    val displayedNotes = remember(uiState.notes, uiState.selectedNotebookId, archiveNotebookId) {
        uiState.notes.filter { note ->
            val isArchived = archiveNotebookId != null && note.notebookId == archiveNotebookId
            if (uiState.selectedNotebookId == null) !isArchived else note.notebookId == uiState.selectedNotebookId
        }
    }

    val activeNotesCount = remember(uiState.notes, archiveNotebookId) {
        uiState.notes.count { archiveNotebookId == null || it.notebookId != archiveNotebookId }
    }

    val exitPrivateDiary = {
        viewModel.lockPrivateMode()
    }

    BackHandler {
        exitPrivateDiary()
    }

    if (!uiState.isUnlocked) {
        LaunchedEffect(Unit) {
            onBack()
        }
        return
    }

    // Window FLAG_SECURE to prevent screenshot / recent apps preview leaks of private diary
    DisposableEffect(Unit) {
        activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        onDispose {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TwoSidedPrivateVaultLogo()
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Private Vault",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 20.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = exitPrivateDiary) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = exitPrivateDiary) {
                        Icon(
                            imageVector = Icons.Default.LockOpen,
                            contentDescription = "Lock & Exit Private Mode",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    onNavigateToEditor(null, uiState.selectedNotebookId, true)
                },
                containerColor = MaterialTheme.colorScheme.primary,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "New Private Note")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 88.dp)
        ) {
            // Notebook filter chips
            if (visibleNotebooks.isNotEmpty()) {
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = uiState.selectedNotebookId == null,
                                onClick = { viewModel.selectNotebook(null) },
                                label = { Text("All Vault Entries ($activeNotesCount)") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                        items(visibleNotebooks) { nb ->
                            FilterChip(
                                selected = uiState.selectedNotebookId == nb.id,
                                onClick = { viewModel.selectNotebook(nb.id) },
                                label = { Text(nb.name) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }
                }
            }

            if (displayedNotes.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        EmptyStateView(
                            message = "Your private vault is empty. Tap + to write your secret entry."
                        )
                    }
                }
            } else {
                items(displayedNotes, key = { it.id }) { note ->
                    val notebookName = uiState.notebooks.find { it.id == note.notebookId }?.name
                    NoteCard(
                        note = note,
                        notebookName = notebookName,
                        onClick = {
                            onNavigateToEditor(note.id, note.notebookId, true)
                        },
                        onFavoriteToggle = { viewModel.toggleFavorite(note) },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}
