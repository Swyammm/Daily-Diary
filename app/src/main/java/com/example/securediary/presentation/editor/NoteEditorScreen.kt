package com.example.securediary.presentation.editor

import android.app.Activity
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.securediary.domain.model.FontFamilyOption
import com.example.securediary.domain.model.NoteTheme
import com.example.securediary.presentation.components.ConfirmationDialog
import com.example.securediary.presentation.components.NoteThemePicker
import com.example.securediary.presentation.components.RichTextFormatToolbar
import com.example.securediary.presentation.theme.getFontFamily
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

// Pre-instantiated FontFamily map for exact equality matching in SpanStyles
private val fontFamilyOptionMap: Map<FontFamilyOption, FontFamily> by lazy {
    FontFamilyOption.entries.associateWith { getFontFamily(it) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditorScreen(
    viewModel: NoteEditorViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val activity = context as? Activity
    val coroutineScope = rememberCoroutineScope()

    var showThemePicker by remember { mutableStateOf(false) }
    var showNotebookDropdown by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var fullScreenImageUri by remember { mutableStateOf<String?>(null) }
    var currentSelectedFontSize by remember { mutableStateOf(18f) }
    var lastNotifiedContent by remember { mutableStateOf("") }

    val activeFontFamily = getFontFamily(uiState.fontFamilyOption)

    // Note theme or App default theme
    val noteTheme = NoteTheme.fromId(uiState.noteThemeId)
    val pageBg = if (noteTheme.isDark) {
        Color(noteTheme.bgDarkHex)
    } else if (uiState.noteThemeId == NoteTheme.CLASSIC_PAPER.id) {
        MaterialTheme.colorScheme.background
    } else {
        Color(noteTheme.bgLightHex)
    }

    val textColor = if (noteTheme.isDark) {
        Color(noteTheme.textDarkHex)
    } else if (uiState.noteThemeId == NoteTheme.CLASSIC_PAPER.id) {
        MaterialTheme.colorScheme.onBackground
    } else {
        Color(noteTheme.textLightHex)
    }

    val accentColor = Color(noteTheme.accentHex)

    // Dedicated list of attached photo URIs
    var photoUris by remember {
        mutableStateOf(extractPhotoUris(uiState.content))
    }

    // Editable text body as AnnotatedString (Zero tag attributes in text!)
    var contentTextFieldValue by remember {
        val initialAnnotated = decodeToAnnotatedString(extractTextBody(uiState.content))
        mutableStateOf(
            TextFieldValue(
                annotatedString = initialAnnotated,
                selection = TextRange(initialAnnotated.length)
            )
        )
    }

    // Synchronize initial content load
    LaunchedEffect(uiState.noteId, uiState.content) {
        if (uiState.content != lastNotifiedContent) {
            val extractedPhotos = extractPhotoUris(uiState.content)
            val extractedAnnotated = decodeToAnnotatedString(extractTextBody(uiState.content))

            if (photoUris != extractedPhotos) {
                photoUris = extractedPhotos
            }
            val currentEncoded = encodeAnnotatedString(contentTextFieldValue.annotatedString)
            val targetEncoded = encodeAnnotatedString(extractedAnnotated)
            if (currentEncoded != targetEncoded) {
                contentTextFieldValue = TextFieldValue(
                    annotatedString = extractedAnnotated,
                    selection = TextRange(extractedAnnotated.length)
                )
                lastNotifiedContent = uiState.content
            }
        }
    }

    // Helper to update ViewModel content when text or photos change
    fun notifyContentChange(annotated: AnnotatedString, newPhotos: List<String>) {
        val encodedText = encodeAnnotatedString(annotated)
        val combined = combineTextAndPhotos(encodedText, newPhotos)
        lastNotifiedContent = combined
        viewModel.onContentChange(combined)
    }

    var activeTypingStyle by remember { mutableStateOf(SpanStyle()) }

    // Auto-continue lists on Enter and break list / move to previous line on Backspace
    fun handleTextValueChange(newValue: TextFieldValue) {
        val oldAnnotated = contentTextFieldValue.annotatedString
        val oldText = oldAnnotated.text
        val newText = newValue.annotatedString.text
        val oldCursor = contentTextFieldValue.selection.start
        val cursor = newValue.selection.start

        val emptyPrefixRegex = "^(•\\s*|➔\\s*|[0-9]+\\.\\s*|[IVXLCDM]+\\.\\s*)$".toRegex()

        // Detect Backspace pressed on an empty list line -> clear list prefix and move back to previous line!
        if (newText.length < oldText.length && oldCursor >= 0 && oldCursor <= oldText.length) {
            val oldLineStart = oldText.lastIndexOf('\n', (oldCursor - 1).coerceAtLeast(0)).let { if (it == -1) 0 else it + 1 }
            val oldLine = oldText.substring(oldLineStart, oldCursor)

            if (emptyPrefixRegex.matches(oldLine.trim())) {
                val textBeforeList = oldText.substring(0, oldLineStart)
                val textAfterList = oldText.substring(oldCursor)
                val cleanTextBefore = if (textBeforeList.endsWith('\n')) textBeforeList.dropLast(1) else textBeforeList
                val cleanNewText = cleanTextBefore + textAfterList
                val newCursorPos = cleanTextBefore.length

                val remapped = remapSpanStyles(oldAnnotated, cleanNewText, contentTextFieldValue.selection, TextRange(newCursorPos))
                contentTextFieldValue = TextFieldValue(annotatedString = remapped, selection = TextRange(newCursorPos))
                notifyContentChange(remapped, photoUris)
                return
            }
        }

        // Detect if Enter (\n) was typed
        if (newText.length == oldText.length + 1 && cursor > 0 && newText[cursor - 1] == '\n') {
            val prevLineStart = oldText.lastIndexOf('\n', (cursor - 2).coerceAtLeast(0)).let { if (it == -1) 0 else it + 1 }
            val prevLine = oldText.substring(prevLineStart, cursor - 1)

            // Check if prevLine was an empty list item (e.g., "• ", "➔ ", "1. ", "I. ")
            if (emptyPrefixRegex.matches(prevLine.trim())) {
                // Break list! Remove empty list prefix and move cursor
                val textBeforePrevLine = oldText.substring(0, prevLineStart)
                val textAfter = newText.substring(cursor)
                val cleanNewText = textBeforePrevLine + textAfter
                val remapped = remapSpanStyles(oldAnnotated, cleanNewText, contentTextFieldValue.selection, TextRange(prevLineStart))
                contentTextFieldValue = TextFieldValue(annotatedString = remapped, selection = TextRange(prevLineStart))
                notifyContentChange(remapped, photoUris)
                return
            }

            // Continue list automatically onto next line!
            val nextPrefix = when {
                prevLine.startsWith("• ") -> "• "
                prevLine.startsWith("➔ ") -> "➔ "
                prevLine.matches("^[0-9]+\\.\\s*.*".toRegex()) -> {
                    val numMatch = "^([0-9]+)\\.".toRegex().find(prevLine)
                    val nextNum = (numMatch?.groupValues?.get(1)?.toIntOrNull() ?: 1) + 1
                    "$nextNum. "
                }
                prevLine.matches("^[IVXLCDM]+\\.\\s*.*".toRegex()) -> {
                    val romanMatch = "^([IVXLCDM]+)\\.".toRegex().find(prevLine)
                    val nextRoman = toRoman(fromRoman(romanMatch?.groupValues?.get(1) ?: "I") + 1)
                    "$nextRoman. "
                }
                else -> null
            }

            if (nextPrefix != null) {
                val textWithPrefix = newText.substring(0, cursor) + nextPrefix + newText.substring(cursor)
                val newCursorPos = cursor + nextPrefix.length
                val remapped = remapSpanStyles(oldAnnotated, textWithPrefix, contentTextFieldValue.selection, TextRange(newCursorPos))
                contentTextFieldValue = TextFieldValue(annotatedString = remapped, selection = TextRange(newCursorPos))
                notifyContentChange(remapped, photoUris)
                return
            }
        }

        // Standard typing or editing text -> apply activeTypingStyle if present for newly typed characters!
        val remappedAnnotated = remapSpanStyles(oldAnnotated, newText, contentTextFieldValue.selection, newValue.selection)
        val finalAnnotated = if (newText.length > oldText.length && activeTypingStyle != SpanStyle()) {
            val builder = AnnotatedString.Builder()
            builder.append(remappedAnnotated.text)
            for (range in remappedAnnotated.spanStyles) {
                builder.addStyle(range.item, range.start, range.end)
            }
            val insertedStart = oldCursor.coerceIn(0, remappedAnnotated.length)
            val insertedEnd = cursor.coerceIn(0, remappedAnnotated.length)
            if (insertedStart < insertedEnd) {
                builder.addStyle(activeTypingStyle, insertedStart, insertedEnd)
            }
            builder.toAnnotatedString()
        } else {
            remappedAnnotated
        }

        contentTextFieldValue = TextFieldValue(annotatedString = finalAnnotated, selection = newValue.selection)
        notifyContentChange(finalAnnotated, photoUris)
    }

    // Helper for List Formatting (Bullet, Arrow, Numbering, Roman)
    fun applyListFormat(listType: String) {
        val rawText = contentTextFieldValue.annotatedString.text
        val selection = contentTextFieldValue.selection
        val cursor = if (selection.start >= 0) selection.start else rawText.length

        val lineStart = rawText.lastIndexOf('\n', (cursor - 1).coerceAtLeast(0)).let { if (it == -1) 0 else it + 1 }
        val lineEnd = rawText.indexOf('\n', cursor).let { if (it == -1) rawText.length else it }
        val currentLine = rawText.substring(lineStart, lineEnd)

        val prefix = when (listType) {
            "BULLET" -> "• "
            "ARROW" -> "➔ "
            "NUMBER" -> "1. "
            "ROMAN" -> "I. "
            else -> ""
        }

        val cleanLine = currentLine
            .removePrefix("• ")
            .removePrefix("➔ ")
            .replace("^[0-9]+\\.\\s*".toRegex(), "")
            .replace("^[IVXLCDM]+\\.\\s*".toRegex(), "")

        val updatedLine = if (currentLine.startsWith(prefix)) {
            cleanLine
        } else {
            prefix + cleanLine
        }

        val newText = rawText.substring(0, lineStart) + updatedLine + rawText.substring(lineEnd)
        val newCursor = lineStart + updatedLine.length

        val remapped = remapSpanStyles(contentTextFieldValue.annotatedString, newText, selection, TextRange(newCursor))
        contentTextFieldValue = TextFieldValue(annotatedString = remapped, selection = TextRange(newCursor))
        notifyContentChange(remapped, photoUris)
    }

    fun findWordRange(text: String, cursor: Int): Pair<Int, Int> {
        if (text.isEmpty()) return Pair(0, 0)
        val pos = cursor.coerceIn(0, text.length)

        var start = pos
        while (start > 0 && !text[start - 1].isWhitespace()) {
            start--
        }

        var end = pos
        while (end < text.length && !text[end].isWhitespace()) {
            end++
        }

        return Pair(start, end)
    }

    // Apply rich formatting to selected range, word at cursor, or active typing style (NO selection error!)
    fun applyFormatToSelection(action: String, param: String? = null) {
        val currentAnnotated = contentTextFieldValue.annotatedString
        val selection = contentTextFieldValue.selection

        if (action.startsWith("LIST_")) {
            applyListFormat(action.removePrefix("LIST_"))
            return
        }

        val (start, end) = if (!selection.collapsed) {
            Pair(selection.start.coerceIn(0, currentAnnotated.length), selection.end.coerceIn(0, currentAnnotated.length))
        } else {
            findWordRange(currentAnnotated.text, selection.start)
        }

        if (start < end) {
            // Check if selection / word ALREADY HAS target style for toggle ON / OFF functionality
            var isAlreadyBold = false
            var isAlreadyItalic = false
            var isAlreadyUnderline = false
            var isAlreadyStrike = false

            for (range in currentAnnotated.spanStyles) {
                val s = range.item
                if (range.start <= start && range.end >= end) {
                    if (s.fontWeight == FontWeight.Bold) isAlreadyBold = true
                    if (s.fontStyle == FontStyle.Italic) isAlreadyItalic = true
                    if (s.textDecoration?.contains(TextDecoration.Underline) == true) isAlreadyUnderline = true
                    if (s.textDecoration?.contains(TextDecoration.LineThrough) == true) isAlreadyStrike = true
                }
            }

            val builder = AnnotatedString.Builder()
            builder.append(currentAnnotated.text)

            // Clear existing conflicting span styles over selection so font family, color, and size replace cleanly
            for (range in currentAnnotated.spanStyles) {
                val s = range.item
                val rStart = range.start
                val rEnd = range.end
                val overlaps = rStart < end && rEnd > start

                if (!overlaps) {
                    builder.addStyle(s, rStart, rEnd)
                } else {
                    if (rStart < start) builder.addStyle(s, rStart, start)
                    if (rEnd > end) builder.addStyle(s, end, rEnd)

                    val cleanedStyle = when (action) {
                        "BOLD" -> s.copy(fontWeight = null)
                        "ITALIC" -> s.copy(fontStyle = null)
                        "UNDERLINE", "STRIKE" -> s.copy(textDecoration = null)
                        "FONT" -> s.copy(fontFamily = null)
                        "COLOR" -> s.copy(color = Color.Unspecified)
                        "SIZE", "SIZE_INCREASE", "SIZE_DECREASE" -> s.copy(fontSize = androidx.compose.ui.unit.TextUnit.Unspecified)
                        else -> s
                    }
                    builder.addStyle(cleanedStyle, start, end)
                }
            }

            // Apply new style (or toggle OFF if already applied!)
            when (action) {
                "BOLD" -> {
                    if (!isAlreadyBold) {
                        builder.addStyle(SpanStyle(fontWeight = FontWeight.Bold), start, end)
                    }
                }
                "ITALIC" -> {
                    if (!isAlreadyItalic) {
                        builder.addStyle(SpanStyle(fontStyle = FontStyle.Italic), start, end)
                    }
                }
                "UNDERLINE" -> {
                    if (!isAlreadyUnderline) {
                        builder.addStyle(SpanStyle(textDecoration = TextDecoration.Underline), start, end)
                    }
                }
                "STRIKE" -> {
                    if (!isAlreadyStrike) {
                        builder.addStyle(SpanStyle(textDecoration = TextDecoration.LineThrough), start, end)
                    }
                }
                "SIZE" -> {
                    val sizeVal = param?.toFloatOrNull() ?: 18f
                    currentSelectedFontSize = sizeVal
                    builder.addStyle(SpanStyle(fontSize = sizeVal.sp), start, end)
                }
                "FONT" -> {
                    val fontName = param ?: FontFamilyOption.SYSTEM_DEFAULT.name
                    val fontOpt = try { FontFamilyOption.valueOf(fontName) } catch (_: Exception) { null }
                    if (fontOpt != null) {
                        val family: FontFamily = fontFamilyOptionMap[fontOpt] ?: getFontFamily(FontFamilyOption.SYSTEM_DEFAULT)
                        builder.addStyle(SpanStyle(fontFamily = family), start, end)
                    }
                }
                "COLOR" -> {
                    val hex = param ?: "#000000"
                    val parsedColor = if (hex == "#000000") Color.Unspecified else Color(android.graphics.Color.parseColor(hex))
                    if (parsedColor != Color.Unspecified) {
                        builder.addStyle(SpanStyle(color = parsedColor), start, end)
                    }
                }
            }

            val updatedAnnotated = builder.toAnnotatedString()
            contentTextFieldValue = TextFieldValue(
                annotatedString = updatedAnnotated,
                selection = selection
            )
            notifyContentChange(updatedAnnotated, photoUris)
        } else {
            // Toggle active typing style for new characters typed at cursor position
            val currentStyle = activeTypingStyle
            val newStyle = when (action) {
                "BOLD" -> currentStyle.copy(fontWeight = if (currentStyle.fontWeight == FontWeight.Bold) null else FontWeight.Bold)
                "ITALIC" -> currentStyle.copy(fontStyle = if (currentStyle.fontStyle == FontStyle.Italic) null else FontStyle.Italic)
                "UNDERLINE" -> currentStyle.copy(textDecoration = if (currentStyle.textDecoration == TextDecoration.Underline) null else TextDecoration.Underline)
                "STRIKE" -> currentStyle.copy(textDecoration = if (currentStyle.textDecoration == TextDecoration.LineThrough) null else TextDecoration.LineThrough)
                "SIZE" -> {
                    val sizeVal = param?.toFloatOrNull() ?: 18f
                    currentSelectedFontSize = sizeVal
                    currentStyle.copy(fontSize = sizeVal.sp)
                }
                "FONT" -> {
                    val fontName = param ?: FontFamilyOption.SYSTEM_DEFAULT.name
                    val fontOpt = try { FontFamilyOption.valueOf(fontName) } catch (_: Exception) { null }
                    val family: FontFamily? = if (fontOpt != null) fontFamilyOptionMap[fontOpt] ?: getFontFamily(FontFamilyOption.SYSTEM_DEFAULT) else null
                    currentStyle.copy(fontFamily = family)
                }
                "COLOR" -> {
                    val hex = param ?: "#000000"
                    val parsedColor = if (hex == "#000000") Color.Unspecified else Color(android.graphics.Color.parseColor(hex))
                    currentStyle.copy(color = parsedColor)
                }
                else -> currentStyle
            }
            activeTypingStyle = newStyle
        }
    }

    // Image Picker Launcher (Copies FULL photo into private app storage so gallery deletion never affects the app!)
    val imageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { selectedUri ->
        selectedUri?.let { uri ->
            coroutineScope.launch {
                val localFileUri = copyImageToAppStorage(context, uri)
                if (localFileUri != null && !photoUris.contains(localFileUri)) {
                    val updatedPhotos = photoUris + localFileUri
                    photoUris = updatedPhotos
                    notifyContentChange(contentTextFieldValue.annotatedString, updatedPhotos)
                    Toast.makeText(context, "Photo saved safely in diary!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Failed to copy photo", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // Calculate word & character counts on pure text
    val pureText = contentTextFieldValue.annotatedString.text
    val charCount = pureText.length
    val wordCount = if (pureText.isBlank()) 0 else pureText.trim().split("\\s+".toRegex()).size

    // Secure Window Flag if note is private & Save Note on Screen Exit / Discard!
    DisposableEffect(uiState.isPrivate) {
        if (uiState.isPrivate) {
            activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
        onDispose {
            if (uiState.isPrivate) {
                activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
            }
            viewModel.saveNoteNow()
        }
    }

    if (showDeleteDialog) {
        ConfirmationDialog(
            title = "Delete Note",
            message = "Move this note to Recycle Bin?",
            confirmText = "Delete",
            onConfirm = {
                showDeleteDialog = false
                viewModel.deleteNote(onBack)
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    // Full Screen Image Viewer Modal
    fullScreenImageUri?.let { uriStr ->
        FullScreenImageViewerDialog(
            imageUriString = uriStr,
            onDismiss = { fullScreenImageUri = null },
            onSaveToGallery = {
                saveImageToGallery(context, uriStr)
            },
            onDeletePhoto = {
                deleteLocalImageFile(uriStr)
                val updatedPhotos = photoUris.filter { it != uriStr }
                photoUris = updatedPhotos
                notifyContentChange(contentTextFieldValue.annotatedString, updatedPhotos)
                fullScreenImageUri = null
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Box {
                        val currentNotebookName = uiState.notebooks.find { it.id == uiState.notebookId }?.name ?: "Notebook"
                        Surface(
                            onClick = { showNotebookDropdown = true },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = currentNotebookName,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    ),
                                    fontFamily = activeFontFamily
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = showNotebookDropdown,
                            onDismissRequest = { showNotebookDropdown = false },
                            shape = RoundedCornerShape(20.dp),
                            containerColor = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            uiState.notebooks.forEach { nb ->
                                val isSelected = nb.id == uiState.notebookId
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f) else Color.Transparent,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = nb.name,
                                                fontFamily = activeFontFamily,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                            )
                                        },
                                        onClick = {
                                            showNotebookDropdown = false
                                            viewModel.onNotebookSelect(nb.id)
                                        }
                                    )
                                }
                            }
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        viewModel.saveNoteNow()
                        onBack()
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    val currentNotebookName = uiState.notebooks.find { it.id == uiState.notebookId }?.name
                    val isArchivedNote = currentNotebookName?.equals("Archive Notes", ignoreCase = true) == true

                    IconButton(onClick = { showThemePicker = !showThemePicker }) {
                        Icon(
                            imageVector = Icons.Default.Palette,
                            contentDescription = "Theme",
                            tint = accentColor
                        )
                    }

                    if (isArchivedNote) {
                        IconButton(
                            onClick = {
                                val defaultNb = uiState.notebooks.find { it.isDefault && it.securityScope == (if (uiState.isPrivate) "PRIVATE" else "NORMAL") }
                                    ?: uiState.notebooks.find { it.isDefault }
                                if (defaultNb != null) {
                                    viewModel.onNotebookSelect(defaultNb.id)
                                    viewModel.saveNoteNow()
                                    Toast.makeText(context, "Moved to All Notes!", Toast.LENGTH_SHORT).show()
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Unarchive,
                                contentDescription = "Move Outside",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    } else {
                        IconButton(onClick = { viewModel.toggleFavorite() }) {
                            Icon(
                                imageVector = if (uiState.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = if (uiState.isFavorite) Color(0xFFE11D48) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = pageBg)
            )
        },
        bottomBar = {
            // Glassy Frosted Formatting Bar floating right on top of soft keypad with Drop-Up / Drop-Down Arrow Toggle!
            RichTextFormatToolbar(
                onFormatAction = { action, param ->
                    applyFormatToSelection(action, param)
                },
                currentFontSizeSp = currentSelectedFontSize,
                onInsertImage = { imageLauncher.launch("image/*") },
                modifier = Modifier
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
        },
        containerColor = pageBg
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(pageBg)
        ) {
            if (showThemePicker) {
                NoteThemePicker(
                    selectedThemeId = uiState.noteThemeId,
                    onThemeSelect = { themeId ->
                        viewModel.onThemeSelect(themeId)
                    },
                    textColor = textColor,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Upper Right Date Display
                val sdf = SimpleDateFormat("MMM dd, yyyy  •  hh:mm a", Locale.getDefault())
                val currentDateTime = sdf.format(Date(if (uiState.updatedAt > 0) uiState.updatedAt else System.currentTimeMillis()))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = currentDateTime,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = activeFontFamily,
                            fontWeight = FontWeight.Medium,
                            color = textColor.copy(alpha = 0.5f)
                        )
                    )
                }

                // Title Field
                TextField(
                    value = uiState.title,
                    onValueChange = { viewModel.onTitleChange(it) },
                    placeholder = {
                        Text(
                            text = "Note Title",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontFamily = activeFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 30.sp,
                                color = textColor.copy(alpha = 0.4f)
                            )
                        )
                    },
                    textStyle = MaterialTheme.typography.headlineLarge.copy(
                        fontFamily = activeFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 30.sp,
                        color = textColor
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    )
                )

                // Word / Character Count & Saved Status
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 1.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$wordCount words  •  $charCount characters",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = activeFontFamily,
                            color = textColor.copy(alpha = 0.5f)
                        )
                    )
                    if (uiState.isSaving) {
                        Text(
                            text = "Saving…",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = activeFontFamily,
                                color = accentColor,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Render Attached Photos Section (Unlimited Photos)
                if (photoUris.isNotEmpty()) {
                    Text(
                        text = "Attached Photos (${photoUris.size}) • Tap to view • Hold for options",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = activeFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = accentColor
                        ),
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    photoUris.forEach { uriStr ->
                        NoteImageItem(
                            imageUriString = uriStr,
                            onOpenFullScreen = {
                                fullScreenImageUri = uriStr
                            },
                            onSaveToGallery = {
                                saveImageToGallery(context, uriStr)
                            },
                            onRemove = {
                                deleteLocalImageFile(uriStr)
                                val updatedPhotos = photoUris.filter { it != uriStr }
                                photoUris = updatedPhotos
                                notifyContentChange(contentTextFieldValue.annotatedString, updatedPhotos)
                            }
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Content Text Field (focusedTextColor = textColor ensures default text color automatically inherits active theme's font color!)
                CompositionLocalProvider(LocalContentColor provides textColor) {
                    TextField(
                        value = contentTextFieldValue,
                        onValueChange = { newValue ->
                            handleTextValueChange(newValue)
                        },
                        placeholder = {
                            Text(
                                text = "Start typing your notes…",
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = activeFontFamily,
                                    color = textColor.copy(alpha = 0.45f),
                                    fontSize = 18.sp,
                                    lineHeight = 28.sp
                                )
                            )
                        },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = activeFontFamily,
                            color = textColor,
                            fontSize = 18.sp,
                            lineHeight = 28.sp
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 400.dp),
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = textColor,
                            unfocusedTextColor = textColor,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        )
                    )
                }
            }
        }
    }
}

/** Copy photo picked from Gallery into private app storage directory */
private suspend fun copyImageToAppStorage(context: Context, sourceUri: Uri): String? {
    return withContext(Dispatchers.IO) {
        try {
            val imagesDir = File(context.filesDir, "note_images")
            if (!imagesDir.exists()) {
                imagesDir.mkdirs()
            }
            val fileName = "img_${UUID.randomUUID()}.jpg"
            val destFile = File(imagesDir, fileName)

            context.contentResolver.openInputStream(sourceUri)?.use { inputStream ->
                FileOutputStream(destFile).use { outputStream ->
                    inputStream.copyTo(outputStream)
                }
            }

            if (destFile.exists() && destFile.length() > 0) {
                Uri.fromFile(destFile).toString()
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}

/** Delete local image file from app storage when manually deleted in app */
private fun deleteLocalImageFile(imageUriString: String) {
    try {
        if (imageUriString.startsWith("file://")) {
            val uri = Uri.parse(imageUriString)
            uri.path?.let { path ->
                val file = File(path)
                if (file.exists()) {
                    file.delete()
                }
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

/** Remap SpanStyles across text edits so typing preserves all font colors, styles, and sizes! */
private fun remapSpanStyles(
    oldAnnotated: AnnotatedString,
    newText: String,
    oldSelection: TextRange,
    newSelection: TextRange
): AnnotatedString {
    if (oldAnnotated.spanStyles.isEmpty()) {
        return AnnotatedString(newText)
    }

    val diff = newText.length - oldAnnotated.text.length
    val cursor = oldSelection.start

    val builder = AnnotatedString.Builder(newText)

    for (range in oldAnnotated.spanStyles) {
        val style = range.item
        var s = range.start
        var e = range.end

        if (diff > 0) {
            // Text inserted
            if (cursor <= s) {
                s += diff
                e += diff
            } else if (cursor > s && cursor <= e) {
                e += diff
            }
        } else if (diff < 0) {
            // Text deleted
            val deletedStart = newSelection.start
            val deletedEnd = deletedStart - diff

            if (deletedEnd <= s) {
                s += diff
                e += diff
            } else if (deletedStart >= e) {
                // Deletion after span -> keep s and e
            } else {
                // Deletion overlaps span
                if (deletedStart <= s && deletedEnd >= e) {
                    continue
                }
                if (deletedStart <= s) s = deletedStart
                if (deletedEnd < e) e += diff else e = deletedStart
            }
        }

        s = s.coerceIn(0, newText.length)
        e = e.coerceIn(0, newText.length)

        if (s < e) {
            builder.addStyle(style, s, e)
        }
    }

    return builder.toAnnotatedString()
}

private fun toRoman(n: Int): String {
    val numMap = listOf(
        10 to "X", 9 to "IX", 5 to "V", 4 to "IV", 1 to "I"
    )
    var num = n.coerceIn(1, 39)
    val sb = StringBuilder()
    for ((value, symbol) in numMap) {
        while (num >= value) {
            sb.append(symbol)
            num -= value
        }
    }
    return sb.toString()
}

private fun fromRoman(s: String): Int {
    val romanMap = mapOf('I' to 1, 'V' to 5, 'X' to 10)
    var total = 0
    var prev = 0
    for (c in s.uppercase().reversed()) {
        val curr = romanMap[c] ?: 0
        if (curr < prev) total -= curr else total += curr
        prev = curr
    }
    return total.coerceAtLeast(1)
}

private fun getFontOptionName(family: FontFamily?): String? {
    if (family == null) return null
    return fontFamilyOptionMap.entries.firstOrNull { it.value == family }?.key?.name
}

/** Encode AnnotatedString text and SpanStyles into persistable content string */
private fun encodeAnnotatedString(annotatedString: AnnotatedString): String {
    val text = annotatedString.text
    if (annotatedString.spanStyles.isEmpty()) return text

    val spans = annotatedString.spanStyles.mapNotNull { range ->
        val s = range.item
        val fontOption = getFontOptionName(s.fontFamily)
        val sizeSp = if (s.fontSize.isSp) s.fontSize.value else null
        val isBold = s.fontWeight == FontWeight.Bold
        val isItalic = s.fontStyle == FontStyle.Italic
        val isUnderline = s.textDecoration?.contains(TextDecoration.Underline) == true
        val isStrike = s.textDecoration?.contains(TextDecoration.LineThrough) == true
        val colorHex = if (s.color != Color.Unspecified) String.format("#%06X", 0xFFFFFF and s.color.toArgb()) else null

        if (!isBold && !isItalic && !isUnderline && !isStrike && sizeSp == null && fontOption == null && colorHex == null) {
            null
        } else {
            "{\"s\":${range.start},\"e\":${range.end}" +
                    (if (isBold) ",\"b\":true" else "") +
                    (if (isItalic) ",\"i\":true" else "") +
                    (if (isUnderline) ",\"u\":true" else "") +
                    (if (isStrike) ",\"st\":true" else "") +
                    (if (sizeSp != null) ",\"sz\":$sizeSp" else "") +
                    (if (colorHex != null) ",\"c\":\"$colorHex\"" else "") +
                    (if (fontOption != null) ",\"f\":\"$fontOption\"" else "") + "}"
        }
    }

    if (spans.isEmpty()) return text
    val metadata = "<!--STYLES:[${spans.joinToString(",")}]-->"
    return "$text\n$metadata"
}

/** Decode content string back into AnnotatedString with native SpanStyles */
private fun decodeToAnnotatedString(rawContent: String): AnnotatedString {
    val metaRegex = "<!--STYLES:\\[(.*?)\\]-->".toRegex()
    val match = metaRegex.find(rawContent)

    if (match == null) {
        return AnnotatedString(rawContent.replace(metaRegex, "").trimEnd())
    }

    val cleanText = rawContent.replace(metaRegex, "").trimEnd()
    val builder = AnnotatedString.Builder(cleanText)
    val jsonArrayStr = match.groupValues[1]

    if (jsonArrayStr.isNotBlank()) {
        val objectRegex = "\\{.*?\\}".toRegex()
        val jsonObjects = objectRegex.findAll(jsonArrayStr).map { it.value }.toList()

        for (obj in jsonObjects) {
            try {
                val start = extractJsonInt(obj, "s") ?: continue
                val end = extractJsonInt(obj, "e") ?: continue
                if (start >= end || start > cleanText.length || end > cleanText.length) continue

                val isBold = extractJsonBool(obj, "b")
                val isItalic = extractJsonBool(obj, "i")
                val isUnderline = extractJsonBool(obj, "u")
                val isStrike = extractJsonBool(obj, "st")
                val sizeSp = extractJsonFloat(obj, "sz")
                val colorHex = extractJsonString(obj, "c")
                val fontName = extractJsonString(obj, "f")

                val fontOpt = fontName?.let {
                    try { FontFamilyOption.valueOf(it) } catch (_: Exception) { null }
                }
                val family = fontOpt?.let { fontFamilyOptionMap[it] ?: getFontFamily(it) }
                val parsedColor = colorHex?.let {
                    try { Color(android.graphics.Color.parseColor(it)) } catch (_: Exception) { null }
                }

                val style = SpanStyle(
                    fontWeight = if (isBold) FontWeight.Bold else null,
                    fontStyle = if (isItalic) FontStyle.Italic else null,
                    textDecoration = when {
                        isUnderline && isStrike -> TextDecoration.combine(listOf(TextDecoration.Underline, TextDecoration.LineThrough))
                        isUnderline -> TextDecoration.Underline
                        isStrike -> TextDecoration.LineThrough
                        else -> null
                    },
                    fontSize = sizeSp?.sp ?: androidx.compose.ui.unit.TextUnit.Unspecified,
                    fontFamily = family,
                    color = parsedColor ?: Color.Unspecified
                )

                builder.addStyle(style, start, end)
            } catch (_: Exception) {}
        }
    }

    return builder.toAnnotatedString()
}

private fun extractJsonInt(obj: String, key: String): Int? {
    val regex = "\"$key\":([0-9]+)".toRegex()
    return regex.find(obj)?.groupValues?.get(1)?.toIntOrNull()
}

private fun extractJsonFloat(obj: String, key: String): Float? {
    val regex = "\"$key\":([0-9.]+)".toRegex()
    return regex.find(obj)?.groupValues?.get(1)?.toFloatOrNull()
}

private fun extractJsonBool(obj: String, key: String): Boolean {
    val regex = "\"$key\":true".toRegex()
    return regex.containsMatchIn(obj)
}

private fun extractJsonString(obj: String, key: String): String? {
    val regex = "\"$key\":\"([^\"]+)\"".toRegex()
    return regex.find(obj)?.groupValues?.get(1)
}

/** Extract list of attached photo URIs from content string */
private fun extractPhotoUris(content: String): List<String> {
    if (content.isBlank()) return emptyList()
    val imageRegex = "!\\s*\\[.*?\\]\\((.*?)\\)".toRegex()
    return imageRegex.findAll(content).map { it.groupValues[1] }.distinct().toList()
}

/** Extract clean text body preserving style metadata for editor decoding */
private fun extractTextBody(content: String): String {
    if (content.isBlank()) return ""
    return content
        .replace("!\\s*\\[.*?\\]\\(.*?\\)".toRegex(), "")
        .trimEnd()
}

/** Combine written text body and photo URIs into single content string */
private fun combineTextAndPhotos(textBody: String, photoUris: List<String>): String {
    val cleanText = textBody.trimEnd()
    if (photoUris.isEmpty()) return cleanText
    val photoBlock = photoUris.joinToString(separator = "\n") { "![Image]($it)" }
    return if (cleanText.isBlank()) photoBlock else "$cleanText\n\n$photoBlock"
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun NoteImageItem(
    imageUriString: String,
    onOpenFullScreen: () -> Unit,
    onSaveToGallery: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var bitmap by remember(imageUriString) { mutableStateOf<ImageBitmap?>(null) }
    var hasError by remember(imageUriString) { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }

    LaunchedEffect(imageUriString) {
        withContext(Dispatchers.IO) {
            try {
                val uri = Uri.parse(imageUriString)
                val inputStream = context.contentResolver.openInputStream(uri)
                val decoded = BitmapFactory.decodeStream(inputStream)
                inputStream?.close()
                if (decoded != null) {
                    bitmap = decoded.asImageBitmap()
                } else {
                    hasError = true
                }
            } catch (e: Exception) {
                hasError = true
            }
        }
    }

    if (showDeleteConfirmDialog) {
        ConfirmationDialog(
            title = "Delete Photo",
            message = "Are you sure you want to remove this photo from your note?",
            confirmText = "Delete Photo",
            onConfirm = {
                showDeleteConfirmDialog = false
                onRemove()
            },
            onDismiss = { showDeleteConfirmDialog = false }
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .combinedClickable(
                onClick = onOpenFullScreen,
                onLongClick = {
                    showMenu = true
                }
            )
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap!!,
                contentDescription = "Note Attached Image",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 280.dp)
                    .clip(RoundedCornerShape(18.dp))
            )
        } else if (!hasError) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(modifier = Modifier.size(28.dp))
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Attached Photo (Tap to view • Hold for options)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        DropdownMenu(
            expanded = showMenu,
            onDismissRequest = { showMenu = false }
        ) {
            DropdownMenuItem(
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Save to Gallery",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                },
                onClick = {
                    showMenu = false
                    onSaveToGallery()
                }
            )

            DropdownMenuItem(
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Delete Photo",
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                onClick = {
                    showMenu = false
                    showDeleteConfirmDialog = true
                }
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FullScreenImageViewerDialog(
    imageUriString: String,
    onDismiss: () -> Unit,
    onSaveToGallery: () -> Unit,
    onDeletePhoto: () -> Unit
) {
    val context = LocalContext.current
    var bitmap by remember(imageUriString) { mutableStateOf<ImageBitmap?>(null) }
    var showMenu by remember { mutableStateOf(false) }

    LaunchedEffect(imageUriString) {
        withContext(Dispatchers.IO) {
            try {
                val uri = Uri.parse(imageUriString)
                val inputStream = context.contentResolver.openInputStream(uri)
                val decoded = BitmapFactory.decodeStream(inputStream)
                inputStream?.close()
                bitmap = decoded?.asImageBitmap()
            } catch (_: Exception) {}
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .combinedClickable(
                    onClick = { /* Keep dialog open on tap */ },
                    onLongClick = { showMenu = true }
                )
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap!!,
                    contentDescription = "Full Screen Photo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            // Top Control Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 40.dp, start = 16.dp, end = 16.dp)
                    .align(Alignment.TopStart),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Close",
                        tint = Color.White
                    )
                }

                IconButton(
                    onClick = onSaveToGallery,
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = "Save to Gallery",
                        tint = Color.White
                    )
                }
            }

            // Bottom Hint Label
            Text(
                text = "Press & hold for options",
                style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.7f)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 32.dp)
            )

            DropdownMenu(
                expanded = showMenu,
                onDismissRequest = { showMenu = false }
            ) {
                DropdownMenuItem(
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Save to Gallery", fontWeight = FontWeight.SemiBold)
                        }
                    },
                    onClick = {
                        showMenu = false
                        onSaveToGallery()
                    }
                )

                DropdownMenuItem(
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Delete Photo", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                        }
                    },
                    onClick = {
                        showMenu = false
                        onDismiss()
                        onDeletePhoto()
                    }
                )
            }
        }
    }
}

private fun saveImageToGallery(context: Context, imageUriString: String) {
    try {
        val srcUri = Uri.parse(imageUriString)
        val inputStream = context.contentResolver.openInputStream(srcUri)
        if (inputStream == null) {
            Toast.makeText(context, "Could not open image source", Toast.LENGTH_SHORT).show()
            return
        }
        val bitmap = BitmapFactory.decodeStream(inputStream)
        inputStream.close()

        if (bitmap == null) {
            Toast.makeText(context, "Failed to load image", Toast.LENGTH_SHORT).show()
            return
        }

        val filename = "Diary_Photo_${System.currentTimeMillis()}.jpg"
        val contentValues = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, filename)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/DailyDiary")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }

        val resolver = context.contentResolver
        val imageUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)

        if (imageUri != null) {
            val outputStream = resolver.openOutputStream(imageUri)
            if (outputStream != null) {
                bitmap.compress(Bitmap.CompressFormat.JPEG, 95, outputStream)
                outputStream.close()
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                contentValues.clear()
                contentValues.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(imageUri, contentValues, null, null)
            }

            Toast.makeText(context, "Photo saved to Gallery!", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Failed to save photo", Toast.LENGTH_SHORT).show()
        }
    } catch (e: Exception) {
        e.printStackTrace()
        Toast.makeText(context, "Error saving photo: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
    }
}
