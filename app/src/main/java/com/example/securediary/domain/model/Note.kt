package com.example.securediary.domain.model

data class Note(
    val id: String,
    val notebookId: String,
    val title: String,
    val content: String,
    val noteTheme: String = NoteTheme.CLASSIC_PAPER.id,
    val isFavorite: Boolean = false,
    val isPinned: Boolean = false,
    val reminderTimeMillis: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val timeSpentSeconds: Long = 0L,
    val deletedAt: Long? = null,
    val securityScope: String = "NORMAL"
) {
    val isPrivate: Boolean get() = securityScope == "PRIVATE"
    val isDeleted: Boolean get() = deletedAt != null
    val hasReminder: Boolean get() = reminderTimeMillis != null && reminderTimeMillis > System.currentTimeMillis()

    val formattedTimeSpent: String get() {
        val mins = timeSpentSeconds / 60
        return if (mins <= 0) "1 Min" else "$mins Min"
    }
}
