package com.example.securediary.presentation.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.securediary.domain.model.Note
import com.example.securediary.domain.model.NoteTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NoteCard(
    note: Note,
    modifier: Modifier = Modifier,
    notebookName: String? = null,
    isSelectionMode: Boolean = false,
    isSelected: Boolean = false,
    isGridLayout: Boolean = false,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    onFavoriteToggle: (() -> Unit)? = null,
    onPinToggle: (() -> Unit)? = null,
    onReminderClick: (() -> Unit)? = null,
    showPreview: Boolean = true
) {
    val date = Date(note.updatedAt)
    val fullDateStr = SimpleDateFormat("EE, d MMM yyyy", Locale.getDefault()).format(date)
    val reminderDateStr = note.reminderTimeMillis?.let { millis ->
        SimpleDateFormat("MMM d, hh:mm a", Locale.getDefault()).format(Date(millis))
    }

    // Resolve Note Theme colors for the Card
    val noteTheme = NoteTheme.fromId(note.noteTheme)
    val cardBgColor = if (isSelected) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.88f)
    } else if (noteTheme.isDark) {
        Color(noteTheme.bgDarkHex)
    } else if (note.noteTheme == NoteTheme.CLASSIC_PAPER.id) {
        MaterialTheme.colorScheme.surfaceVariant
    } else {
        Color(noteTheme.bgLightHex)
    }

    val cardTextColor = if (noteTheme.isDark) {
        Color(noteTheme.textDarkHex)
    } else if (note.noteTheme == NoteTheme.CLASSIC_PAPER.id) {
        MaterialTheme.colorScheme.onSurface
    } else {
        Color(noteTheme.textLightHex)
    }

    val cardSubtextColor = if (noteTheme.isDark) {
        Color(noteTheme.textDarkHex).copy(alpha = 0.75f)
    } else if (note.noteTheme == NoteTheme.CLASSIC_PAPER.id) {
        MaterialTheme.colorScheme.onSurfaceVariant
    } else {
        Color(noteTheme.textLightHex).copy(alpha = 0.75f)
    }

    val cardAccentColor = Color(noteTheme.accentHex)
    val favoriteColor = MaterialTheme.colorScheme.primary

    Card(
        modifier = modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = { onLongClick?.invoke() }
            ),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = cardBgColor
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else cardAccentColor.copy(alpha = 0.25f),
                    shape = RoundedCornerShape(18.dp)
                )
                .padding(if (isGridLayout) 14.dp else 16.dp)
        ) {
            // Top Row: Selection Check / Date Pill + Subtle Pin & Favorite Indicators
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    if (isSelectionMode) {
                        Icon(
                            imageVector = if (isSelected) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                            contentDescription = "Selection",
                            tint = if (isSelected) MaterialTheme.colorScheme.primary else cardSubtextColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    // Top Left: Date Badge Pill
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = cardAccentColor.copy(alpha = 0.15f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CalendarToday,
                                contentDescription = null,
                                tint = cardTextColor,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = fullDateStr,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Medium,
                                    fontSize = if (isGridLayout) 11.sp else 13.sp,
                                    color = cardTextColor
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Clean Static Status Badges (Pin & Favorite / Move Outside icons)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val isArchived = notebookName?.equals("Archive Notes", ignoreCase = true) == true

                    if (note.isPinned) {
                        Icon(
                            imageVector = Icons.Filled.PushPin,
                            contentDescription = "Pinned",
                            tint = cardAccentColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    if (isArchived) {
                        Icon(
                            imageVector = Icons.Default.Unarchive,
                            contentDescription = "Archived (Move Outside)",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(17.dp)
                        )
                    } else if (note.isFavorite) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = "Favorite",
                            tint = favoriteColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Title - Bigger prominent font!
            Text(
                text = note.title.ifBlank { "Untitled Note" },
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = if (isGridLayout) 18.sp else 21.sp,
                    color = cardTextColor
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            // Content Preview - Bigger body font!
            if (showPreview && note.content.isNotBlank()) {
                val displayContent = note.content
                    .replace("!\\s*\\[.*?\\]\\(.*?\\)".toRegex(), "")
                    .replace("<!--STYLES:\\[(.*?)\\]-->".toRegex(), "")
                    .trim()
                if (displayContent.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = displayContent,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = cardSubtextColor,
                            fontSize = if (isGridLayout) 14.sp else 16.sp,
                            lineHeight = if (isGridLayout) 19.sp else 22.sp
                        ),
                        maxLines = if (isGridLayout) 6 else 2,
                        overflow = TextOverflow.Ellipsis
                    )
                } else if (note.content.contains("!\\s*\\[.*?\\]\\(.*?\\)".toRegex())) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Photo Attached",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = cardSubtextColor,
                            fontSize = if (isGridLayout) 14.sp else 16.sp,
                            lineHeight = if (isGridLayout) 19.sp else 22.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Bottom Row: Reminder Badge + Time Spent Clock Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (reminderDateStr != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                        onClick = { onReminderClick?.invoke() }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.NotificationsActive,
                                contentDescription = "Reminder",
                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = reminderDateStr,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = if (isGridLayout) 10.sp else 12.sp,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            )
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = cardAccentColor.copy(alpha = 0.18f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = "Time spent",
                            tint = cardTextColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = note.formattedTimeSpent,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = if (isGridLayout) 10.sp else 12.sp,
                                color = cardTextColor
                            )
                        )
                    }
                }
            }
        }
    }
}
