package com.example.securediary.domain.model

enum class NoteTheme(
    val id: String,
    val displayName: String,
    val bgLightHex: Long,
    val bgDarkHex: Long,
    val accentHex: Long,
    val textLightHex: Long,
    val textDarkHex: Long,
    val isDark: Boolean = false
) {
    CLASSIC_PAPER(
        id = "classic_paper",
        displayName = "Classic Paper",
        bgLightHex = 0xFFFFFDF8,
        bgDarkHex = 0xFF1C1B1F,
        accentHex = 0xFF8C6D46,
        textLightHex = 0xFF2B2523,
        textDarkHex = 0xFFE6E1E5
    ),
    LAVENDER(
        id = "lavender",
        displayName = "Lavender",
        bgLightHex = 0xFFFCF8FF,
        bgDarkHex = 0xFF221533,
        accentHex = 0xFF9333EA,
        textLightHex = 0xFF581C87,
        textDarkHex = 0xFFF3E8FF
    ),
    ROSE(
        id = "rose",
        displayName = "Rose",
        bgLightHex = 0xFFFFF5F6,
        bgDarkHex = 0xFF33141B,
        accentHex = 0xFFE11D48,
        textLightHex = 0xFF881337,
        textDarkHex = 0xFFFFE4E6
    ),
    PEACH(
        id = "peach",
        displayName = "Soft Peach",
        bgLightHex = 0xFFFFF7ED,
        bgDarkHex = 0xFF311F17,
        accentHex = 0xFFEA580C,
        textLightHex = 0xFF431407,
        textDarkHex = 0xFFFFEDD5
    ),
    MINIMAL_WHITE(
        id = "minimal_white",
        displayName = "Minimal White",
        bgLightHex = 0xFFFFFFFF,
        bgDarkHex = 0xFF121212,
        accentHex = 0xFF6B7280,
        textLightHex = 0xFF111827,
        textDarkHex = 0xFFF9FAFB
    ),
    VINTAGE_NOTEBOOK(
        id = "vintage_notebook",
        displayName = "Notebook",
        bgLightHex = 0xFFFBF6EE,
        bgDarkHex = 0xFF2B2118,
        accentHex = 0xFFA5A58D,
        textLightHex = 0xFF3D3228,
        textDarkHex = 0xFFEAE2B7
    ),
    DARK_NIGHT(
        id = "dark_night",
        displayName = "Dark Night",
        bgLightHex = 0xFF0F172A,
        bgDarkHex = 0xFF0F172A,
        accentHex = 0xFF38BDF8,
        textLightHex = 0xFFF8FAFC,
        textDarkHex = 0xFFF8FAFC,
        isDark = true
    ),
    AMOLED_BLACK(
        id = "amoled_black",
        displayName = "AMOLED Black",
        bgLightHex = 0xFF000000,
        bgDarkHex = 0xFF000000,
        accentHex = 0xFF6366F1,
        textLightHex = 0xFFFFFFFF,
        textDarkHex = 0xFFFFFFFF,
        isDark = true
    );

    val mainBgColor: Long get() = if (isDark) bgDarkHex else bgLightHex
    val mainTextColor: Long get() = if (isDark) textDarkHex else textLightHex

    companion object {
        fun fromId(id: String): NoteTheme {
            return entries.find { it.id == id } ?: CLASSIC_PAPER
        }
    }
}
