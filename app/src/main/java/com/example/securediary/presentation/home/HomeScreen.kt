package com.example.securediary.presentation.home

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DriveFileMove
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.securediary.R
import com.example.securediary.domain.model.Note
import com.example.securediary.domain.model.NoteLayoutOption
import com.example.securediary.domain.usecase.SearchResult
import com.example.securediary.presentation.components.ConfirmationDialog
import com.example.securediary.presentation.components.EmptyStateView
import com.example.securediary.presentation.components.FullMonthCalendarDialog
import com.example.securediary.presentation.components.HomeCalendarHeader
import com.example.securediary.presentation.components.NoteCard
import com.example.securediary.presentation.components.NotebookSelectionDialog
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun CreateNotebookDialog(
    onConfirm: (name: String) -> Unit,
    onDismiss: () -> Unit
) {
    var nameInput by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = "Create New Notebook",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            )
        },
        text = {
            Column {
                Text(
                    text = "Enter a title for your new notebook:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(14.dp))
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    placeholder = { Text("e.g. Personal, Work, Travel") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (nameInput.isNotBlank()) {
                        onConfirm(nameInput.trim())
                    }
                },
                enabled = nameInput.isNotBlank(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun ReminderPickerDialog(
    initialMillis: Long?,
    onConfirm: (reminderTimeMillis: Long?) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val calendar = Calendar.getInstance().apply {
        timeInMillis = initialMillis ?: (System.currentTimeMillis() + 3600000)
    }

    var selectedYear by remember { mutableStateOf(calendar.get(Calendar.YEAR)) }
    var selectedMonth by remember { mutableStateOf(calendar.get(Calendar.MONTH)) }
    var selectedDay by remember { mutableStateOf(calendar.get(Calendar.DAY_OF_MONTH)) }
    var selectedHour by remember { mutableStateOf(calendar.get(Calendar.HOUR_OF_DAY)) }
    var selectedMinute by remember { mutableStateOf(calendar.get(Calendar.MINUTE)) }

    val formattedDateStr = remember(selectedYear, selectedMonth, selectedDay, selectedHour, selectedMinute) {
        val cal = Calendar.getInstance().apply {
            set(selectedYear, selectedMonth, selectedDay, selectedHour, selectedMinute)
        }
        SimpleDateFormat("EEE, d MMM yyyy 'at' hh:mm a", Locale.getDefault()).format(cal.time)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Set Reminder",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Choose date and time for your note reminder:",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = formattedDateStr,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.padding(14.dp),
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = {
                            val dpd = DatePickerDialog(
                                context,
                                { _, year, month, dayOfMonth ->
                                    selectedYear = year
                                    selectedMonth = month
                                    selectedDay = dayOfMonth
                                },
                                selectedYear,
                                selectedMonth,
                                selectedDay
                            )
                            dpd.show()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Pick Date")
                    }

                    OutlinedButton(
                        onClick = {
                            val tpd = TimePickerDialog(
                                context,
                                { _, hourOfDay, minute ->
                                    selectedHour = hourOfDay
                                    selectedMinute = minute
                                },
                                selectedHour,
                                selectedMinute,
                                false
                            )
                            tpd.show()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Pick Time")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cal = Calendar.getInstance().apply {
                        set(selectedYear, selectedMonth, selectedDay, selectedHour, selectedMinute, 0)
                    }
                    onConfirm(cal.timeInMillis)
                }
            ) {
                Text("Set Reminder")
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (initialMillis != null) {
                    OutlinedButton(
                        onClick = { onConfirm(null) },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Remove")
                    }
                }
                OutlinedButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        }
    )
}

/** 3D 360-degree Rotating Emblem for Home Screen TopBar */
@Composable
private fun TwoSidedHomeScreenLogo(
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
                        contentDescription = "Privacy Vault Lock",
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
fun HomeScreen(
    viewModel: HomeViewModel,
    onNavigateToEditor: (noteId: String?, notebookId: String?, isPrivate: Boolean) -> Unit,
    onNavigateToEditorWithDate: (noteId: String?, notebookId: String?, isPrivate: Boolean, targetDateMillis: Long) -> Unit,
    onNavigateToSearch: (query: String) -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToPrivateDiary: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var searchInput by remember { mutableStateOf("") }
    var showFavoritesOnly by remember { mutableStateOf(false) }
    var showMenuDropdown by remember { mutableStateOf(false) }

    var selectedDateMillis by remember { mutableStateOf<Long?>(null) }
    var showFullCalendarDialog by remember { mutableStateOf(false) }

    var showMoveNotebookDialog by remember { mutableStateOf(false) }
    var showBatchDeleteDialog by remember { mutableStateOf(false) }
    var showCreateNotebookDialog by remember { mutableStateOf(false) }
    var reminderTargetNote by remember { mutableStateOf<Note?>(null) }

    val focusManager = LocalFocusManager.current

    val isSelectionMode = uiState.selectedNoteIds.isNotEmpty()

    val dateFormatKey = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val selectedDateKey = selectedDateMillis?.let { dateFormatKey.format(Date(it)) }

    val archiveNotebookId = remember(uiState.notebooks) {
        uiState.notebooks.find { it.name.equals("Archive Notes", ignoreCase = true) }?.id
    }

    val visibleNotebooks = remember(uiState.notebooks) {
        uiState.notebooks.filter { !it.name.equals("Archive Notes", ignoreCase = true) }
    }

    val datesWithNotes = remember(uiState.notes, archiveNotebookId) {
        uiState.notes
            .filter { archiveNotebookId == null || it.notebookId != archiveNotebookId }
            .map { dateFormatKey.format(Date(it.updatedAt)) }.toSet()
    }

    val activeNotesCount = remember(uiState.notes, archiveNotebookId) {
        uiState.notes.count { archiveNotebookId == null || it.notebookId != archiveNotebookId }
    }

    val displayedNotes = uiState.notes.filter { note ->
        val isArchived = archiveNotebookId != null && note.notebookId == archiveNotebookId
        val matchesFavorite = !showFavoritesOnly || note.isFavorite
        val matchesDate = selectedDateKey == null || dateFormatKey.format(Date(note.updatedAt)) == selectedDateKey
        val matchesNotebook = if (uiState.selectedNotebookId == null) !isArchived else note.notebookId == uiState.selectedNotebookId
        matchesFavorite && matchesDate && matchesNotebook
    }

    val selectedDateFormatted = selectedDateMillis?.let {
        SimpleDateFormat("MMMM d, yyyy", Locale.getDefault()).format(Date(it))
    }

    if (showFullCalendarDialog) {
        FullMonthCalendarDialog(
            initialDateMillis = selectedDateMillis ?: System.currentTimeMillis(),
            datesWithNotes = datesWithNotes,
            onDateSelect = { millis ->
                selectedDateMillis = millis
            },
            onDismiss = { showFullCalendarDialog = false }
        )
    }

    if (showMoveNotebookDialog) {
        NotebookSelectionDialog(
            notebooks = visibleNotebooks,
            onNotebookSelected = { targetNotebookId ->
                viewModel.batchMoveSelectedNotes(targetNotebookId)
                showMoveNotebookDialog = false
            },
            onDismiss = { showMoveNotebookDialog = false }
        )
    }

    if (showBatchDeleteDialog) {
        ConfirmationDialog(
            title = "Delete ${uiState.selectedNoteIds.size} Notes",
            message = "Are you sure you want to move selected notes to Recycle Bin?",
            confirmText = "Delete All",
            onConfirm = {
                viewModel.batchDeleteSelectedNotes()
                showBatchDeleteDialog = false
            },
            onDismiss = { showBatchDeleteDialog = false }
        )
    }

    if (showCreateNotebookDialog) {
        CreateNotebookDialog(
            onConfirm = { name ->
                viewModel.createNotebook(name)
                showCreateNotebookDialog = false
            },
            onDismiss = { showCreateNotebookDialog = false }
        )
    }

    if (reminderTargetNote != null) {
        ReminderPickerDialog(
            initialMillis = reminderTargetNote!!.reminderTimeMillis,
            onConfirm = { reminderMillis ->
                viewModel.setNoteReminder(reminderTargetNote!!, reminderMillis)
                reminderTargetNote = null
            },
            onDismiss = { reminderTargetNote = null }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    if (isSelectionMode) {
                        Text(
                            text = "${uiState.selectedNoteIds.size} Selected",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    } else {
                        val titleShineProgress = remember { Animatable(0f) }

                        LaunchedEffect(Unit) {
                            delay(400) // Trigger single-shot shine right when logo finishes rotation
                            titleShineProgress.animateTo(
                                targetValue = 1f,
                                animationSpec = tween(durationMillis = 1400, easing = LinearEasing)
                            )
                        }

                        val titleText = if (uiState.isPrivateUnlocked) "Private Vault" else stringResource(R.string.app_name)
                        val primaryColor = MaterialTheme.colorScheme.primary

                        val titleShineBrush = if (titleShineProgress.value in 0.01f..0.99f) {
                            val sweepOffset = (titleShineProgress.value * 800f) - 200f
                            Brush.linearGradient(
                                colors = listOf(
                                    primaryColor,
                                    primaryColor,
                                    Color.White,                        // Crisp light shimmer beam core!
                                    primaryColor,
                                    primaryColor
                                ),
                                start = Offset(sweepOffset, sweepOffset * 0.35f),
                                end = Offset(sweepOffset + 220f, (sweepOffset + 220f) * 0.35f + 80f)
                            )
                        } else {
                            Brush.linearGradient(listOf(primaryColor, primaryColor))
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TwoSidedHomeScreenLogo()

                            Spacer(modifier = Modifier.width(10.dp))

                            Text(
                                text = titleText,
                                style = TextStyle(
                                    fontFamily = MaterialTheme.typography.titleLarge.fontFamily,
                                    brush = titleShineBrush,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 22.sp,
                                    letterSpacing = 0.5.sp
                                )
                            )
                            if (uiState.isPrivateUnlocked) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Private Mode",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                },
                navigationIcon = {
                    if (isSelectionMode) {
                        IconButton(onClick = { viewModel.clearSelection() }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear Selection"
                            )
                        }
                    }
                },
                actions = {
                    if (uiState.isPrivateUnlocked) {
                        IconButton(onClick = { viewModel.lockPrivateMode() }) {
                            Icon(
                                imageVector = Icons.Default.LockOpen,
                                contentDescription = "Lock Private Mode",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    // Clean, Uniform Down Arrow Options Menu Button (Positioned immediately to the Left of Settings Icon!)
                    Box {
                        IconButton(
                            onClick = { showMenuDropdown = true }
                        ) {
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = "Options Menu",
                                tint = if (isSelectionMode || showFavoritesOnly) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Theme-Adaptive Dropdown Menu (Uniform Theme Colors)
                        DropdownMenu(
                            expanded = showMenuDropdown,
                            onDismissRequest = { showMenuDropdown = false },
                            shape = RoundedCornerShape(20.dp),
                            containerColor = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                            shadowElevation = 4.dp
                        ) {
                            // Option 1: Layout Switcher (Grid View ↔ List View)
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = if (uiState.noteLayout == NoteLayoutOption.GRID) "Switch to List View" else "Switch to Grid View",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (uiState.noteLayout == NoteLayoutOption.GRID) Icons.AutoMirrored.Filled.ViewList else Icons.Default.GridView,
                                        contentDescription = "Toggle Layout",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                },
                                onClick = {
                                    viewModel.toggleNoteLayout()
                                    showMenuDropdown = false
                                }
                            )

                            // Option 2: Favorites Filter Toggle
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = if (showFavoritesOnly) "Show All Notes" else "Favorites Only",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (showFavoritesOnly) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                                        contentDescription = "Favorites",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                },
                                onClick = {
                                    showFavoritesOnly = !showFavoritesOnly
                                    showMenuDropdown = false
                                }
                            )

                            // Selection Options (Visible when 1 or more notes are selected)
                            if (isSelectionMode) {
                                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "Move to Archive",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Archive,
                                            contentDescription = "Move to Archive",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    },
                                    onClick = {
                                        viewModel.batchArchiveSelectedNotes()
                                        showMenuDropdown = false
                                    }
                                )

                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "Pin / Unpin Selected",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.PushPin,
                                            contentDescription = "Pin Selected",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    },
                                    onClick = {
                                        viewModel.batchPinSelectedNotes()
                                        showMenuDropdown = false
                                    }
                                )

                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "Favorite Selected",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Favorite,
                                            contentDescription = "Favorite Selected",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    },
                                    onClick = {
                                        viewModel.batchFavoriteSelectedNotes()
                                        showMenuDropdown = false
                                    }
                                )

                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "Move to Notebook...",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.DriveFileMove,
                                            contentDescription = "Move Selected",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    },
                                    onClick = {
                                        showMoveNotebookDialog = true
                                        showMenuDropdown = false
                                    }
                                )

                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "Delete Selected",
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.error
                                            )
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete Selected",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    },
                                    onClick = {
                                        showBatchDeleteDialog = true
                                        showMenuDropdown = false
                                    }
                                )
                            }
                        }
                    }

                    // Settings Icon (Rightmost)
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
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
                    val targetDate = selectedDateMillis ?: System.currentTimeMillis()
                    onNavigateToEditorWithDate(null, uiState.selectedNotebookId, uiState.isPrivateUnlocked, targetDate)
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = CircleShape
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "New Note"
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 88.dp)
        ) {
            // Interactive Week & Month Calendar Header
            item {
                HomeCalendarHeader(
                    selectedDateMillis = selectedDateMillis ?: System.currentTimeMillis(),
                    datesWithNotes = datesWithNotes,
                    onDateSelect = { millis ->
                        selectedDateMillis = if (selectedDateMillis != null && isSameDayMillis(selectedDateMillis!!, millis)) null else millis
                    },
                    onExpandMonthCalendar = {
                        showFullCalendarDialog = true
                    }
                )
            }

            // Date Filter & Write Entry Bar when a specific date is selected
            if (selectedDateMillis != null && selectedDateFormatted != null) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                        ),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "Filtered by $selectedDateFormatted",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${displayedNotes.size} entries found",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = { selectedDateMillis = null },
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text("Reset", maxLines = 1, softWrap = false)
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Button(
                                    onClick = {
                                        onNavigateToEditorWithDate(null, uiState.selectedNotebookId, uiState.isPrivateUnlocked, selectedDateMillis!!)
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Write", maxLines = 1, softWrap = false)
                                }
                            }
                        }
                    }
                }
            }



            // Search Bar
            item {
                OutlinedTextField(
                    value = searchInput,
                    onValueChange = { searchInput = it },
                    placeholder = { Text(stringResource(R.string.search_placeholder)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search"
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            focusManager.clearFocus()
                            val query = searchInput.trim()
                            if (query.isNotEmpty()) {
                                viewModel.performSearch(query) { result ->
                                    when (result) {
                                        is SearchResult.UnlockedPrivateMode -> {
                                            searchInput = ""
                                            onNavigateToPrivateDiary()
                                        }
                                        else -> {
                                            onNavigateToSearch(query)
                                        }
                                    }
                                }
                            }
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    )
                )
            }

            // Notebook filter chips + (+ Create) Option (Hides "Archive Notes" from Home Chips)
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        FilterChip(
                            selected = uiState.selectedNotebookId == null,
                            onClick = { viewModel.selectNotebook(null) },
                            label = { Text("All Notes ($activeNotesCount)") },
                            shape = RoundedCornerShape(18.dp),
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
                            shape = RoundedCornerShape(18.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                    item {
                        Surface(
                            onClick = { showCreateNotebookDialog = true },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            shadowElevation = 2.dp,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Create Notebook",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Recent Notes / Favorite Notes Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when {
                            selectedDateFormatted != null -> "Entries for $selectedDateFormatted"
                            showFavoritesOnly -> "Favorite Entries"
                            uiState.isPrivateUnlocked -> "Private Entries"
                            else -> "Recent Entries"
                        },
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "${displayedNotes.size} notes",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Notes List or Empty State
            if (displayedNotes.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        EmptyStateView(
                            message = when {
                                selectedDateFormatted != null -> "No entries on $selectedDateFormatted. Tap Write to create one."
                                showFavoritesOnly -> "No favorite notes yet."
                                uiState.isPrivateUnlocked -> "Your private vault is empty. Tap + to write your secret story."
                                else -> "Your diary is waiting for your first story."
                            }
                        )
                    }
                }
            } else if (uiState.noteLayout == NoteLayoutOption.GRID) {
                // Masonry Staggered Grid Layout
                item {
                    val leftColumnNotes = remember(displayedNotes) {
                        displayedNotes.filterIndexed { index, _ -> index % 2 == 0 }
                    }
                    val rightColumnNotes = remember(displayedNotes) {
                        displayedNotes.filterIndexed { index, _ -> index % 2 == 1 }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Left Column
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            for (note in leftColumnNotes) {
                                val notebookName = uiState.notebooks.find { it.id == note.notebookId }?.name
                                val isSelected = uiState.selectedNoteIds.contains(note.id)

                                NoteCard(
                                    note = note,
                                    notebookName = notebookName,
                                    isSelectionMode = isSelectionMode,
                                    isSelected = isSelected,
                                    isGridLayout = true,
                                    onClick = {
                                        if (isSelectionMode) {
                                            viewModel.toggleNoteSelection(note.id)
                                        } else {
                                            onNavigateToEditor(note.id, note.notebookId, note.isPrivate)
                                        }
                                    },
                                    onLongClick = { viewModel.toggleNoteSelection(note.id) },
                                    onReminderClick = { reminderTargetNote = note }
                                )
                            }
                        }

                        // Right Column
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            for (note in rightColumnNotes) {
                                val notebookName = uiState.notebooks.find { it.id == note.notebookId }?.name
                                val isSelected = uiState.selectedNoteIds.contains(note.id)

                                NoteCard(
                                    note = note,
                                    notebookName = notebookName,
                                    isSelectionMode = isSelectionMode,
                                    isSelected = isSelected,
                                    isGridLayout = true,
                                    onClick = {
                                        if (isSelectionMode) {
                                            viewModel.toggleNoteSelection(note.id)
                                        } else {
                                            onNavigateToEditor(note.id, note.notebookId, note.isPrivate)
                                        }
                                    },
                                    onLongClick = { viewModel.toggleNoteSelection(note.id) },
                                    onReminderClick = { reminderTargetNote = note }
                                )
                            }
                        }
                    }
                }
            } else {
                // Single-Column List View Layout
                items(displayedNotes, key = { it.id }) { note ->
                    val notebookName = uiState.notebooks.find { it.id == note.notebookId }?.name
                    val isSelected = uiState.selectedNoteIds.contains(note.id)

                    NoteCard(
                        note = note,
                        notebookName = notebookName,
                        isSelectionMode = isSelectionMode,
                        isSelected = isSelected,
                        onClick = {
                            if (isSelectionMode) {
                                viewModel.toggleNoteSelection(note.id)
                            } else {
                                onNavigateToEditor(note.id, note.notebookId, note.isPrivate)
                            }
                        },
                        onLongClick = { viewModel.toggleNoteSelection(note.id) },
                        onReminderClick = { reminderTargetNote = note },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

private fun isSameDayMillis(m1: Long, m2: Long): Boolean {
    val c1 = Calendar.getInstance().apply { timeInMillis = m1 }
    val c2 = Calendar.getInstance().apply { timeInMillis = m2 }
    return c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR) &&
            c1.get(Calendar.DAY_OF_YEAR) == c2.get(Calendar.DAY_OF_YEAR)
}
