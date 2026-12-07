package com.example.securediary.domain.model

enum class TextAlignment {
    LEFT, CENTER, RIGHT
}

enum class TextSizeStyle(val scale: Float) {
    SMALL(0.85f),
    NORMAL(1.0f),
    LARGE(1.25f),
    EXTRA_LARGE(1.5f)
}

data class FormattingStyle(
    val isBold: Boolean = false,
    val isItalic: Boolean = false,
    val isUnderline: Boolean = false,
    val isStrikethrough: Boolean = false,
    val alignment: TextAlignment = TextAlignment.LEFT,
    val isBulletList: Boolean = false,
    val isNumberedList: Boolean = false,
    val textSize: TextSizeStyle = TextSizeStyle.NORMAL,
    val textColorHex: String? = null,
    val highlightColorHex: String? = null
)
