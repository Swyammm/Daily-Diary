package com.example.securediary.domain.model

data class Notebook(
    val id: String,
    val name: String,
    val iconName: String = "book",
    val colorHex: String = "#8C6D46",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isDefault: Boolean = false,
    val securityScope: String = "NORMAL"
) {
    val isPrivate: Boolean get() = securityScope == "PRIVATE"
}
