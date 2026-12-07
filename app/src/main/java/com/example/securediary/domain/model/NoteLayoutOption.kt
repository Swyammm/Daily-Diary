package com.example.securediary.domain.model

enum class NoteLayoutOption(val displayName: String, val description: String) {
    LIST("List View", "Single-column full width notes list"),
    GRID("Collection Grid View", "Two-column grid collection layout")
}
