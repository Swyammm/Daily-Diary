package com.example.securediary.presentation.navigation

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object AppLock : Screen("app_lock")
    data object Onboarding : Screen("onboarding")
    data object Home : Screen("home")
    data object Notebooks : Screen("notebooks")
    data object NotebookDetail : Screen("notebook_detail/{notebookId}") {
        fun createRoute(notebookId: String) = "notebook_detail/$notebookId"
    }
    data object RecycleBin : Screen("recycle_bin")
    data object Settings : Screen("settings")
    data object AppearanceSettings : Screen("settings/appearance")
    data object ThemeSelection : Screen("settings/theme_selection")
    data object FontSettings : Screen("settings/font")
    data object SecuritySettings : Screen("settings/security")
    data object SetSecurityQuestion : Screen("settings/security_question")
    data object CreateSecretKey : Screen("settings/security/create_key")
    data object ChangeSecretKey : Screen("settings/security/change_key")
    data object NoteEditor : Screen("note_editor?noteId={noteId}&notebookId={notebookId}&isPrivate={isPrivate}&targetDateMillis={targetDateMillis}") {
        fun createRoute(
            noteId: String? = null,
            notebookId: String? = null,
            isPrivate: Boolean = false,
            targetDateMillis: Long? = null
        ): String {
            return "note_editor?noteId=${noteId ?: ""}&notebookId=${notebookId ?: ""}&isPrivate=$isPrivate&targetDateMillis=${targetDateMillis ?: 0L}"
        }
    }
    data object Search : Screen("search?query={query}") {
        fun createRoute(query: String) = "search?query=$query"
    }
    data object PrivateDiary : Screen("private_diary")
    data object About : Screen("about")
}
