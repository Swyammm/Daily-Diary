package com.example.securediary.data.local.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.securediary.domain.model.AppTheme
import com.example.securediary.domain.model.AutoLockTimeout
import com.example.securediary.domain.model.FontFamilyOption
import com.example.securediary.domain.model.NoteTheme
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_settings")

@Singleton
class UserPreferencesManager @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private object Keys {
        val APP_THEME = stringPreferencesKey("app_theme")
        val FONT_FAMILY = stringPreferencesKey("font_family")
        val AUTO_LOCK_TIMEOUT = stringPreferencesKey("auto_lock_timeout")
        val DEFAULT_NOTEBOOK_ID = stringPreferencesKey("default_notebook_id")
        val DEFAULT_NOTE_THEME = stringPreferencesKey("default_note_theme")
        val SORT_ORDER = stringPreferencesKey("sort_order")
        val SHOW_PREVIEWS = booleanPreferencesKey("show_previews")
        val AUTO_SAVE_ENABLED = booleanPreferencesKey("auto_save_enabled")
        val NOTE_LAYOUT = stringPreferencesKey("note_layout")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val APP_LOCK_ENABLED = booleanPreferencesKey("app_lock_enabled")
        val APP_LOCK_PIN_HASH = stringPreferencesKey("app_lock_pin_hash")
        val APP_LOCK_SECURITY_QUESTION = stringPreferencesKey("app_lock_security_question")
        val APP_LOCK_SECURITY_ANSWER = stringPreferencesKey("app_lock_security_answer")
        val APP_LOCK_SECURITY_ANSWER_HASH = stringPreferencesKey("app_lock_security_answer_hash")
        val LOCKOUT_EXPIRATION_TIMESTAMP =  longPreferencesKey("lockout_expiration_timestamp")
    }

    val appTheme: Flow<AppTheme> = context.dataStore.data.map { prefs ->
        val name = prefs[Keys.APP_THEME] ?: AppTheme.ICE_BLUE.name
        try { AppTheme.valueOf(name) } catch (e: Exception) { AppTheme.ICE_BLUE }
    }

    suspend fun setAppTheme(theme: AppTheme) {
        context.dataStore.edit { prefs ->
            prefs[Keys.APP_THEME] = theme.name
        }
    }

    val fontFamily: Flow<FontFamilyOption> = context.dataStore.data.map { prefs ->
        val name = prefs[Keys.FONT_FAMILY] ?: FontFamilyOption.SYSTEM_DEFAULT.name
        try {
            when (name) {
                "CURSIVE" -> FontFamilyOption.HANDWRITTEN
                "SERIF" -> FontFamilyOption.CLASSIC
                "SANS_SERIF" -> FontFamilyOption.CALM
                "MONOSPACE" -> FontFamilyOption.SYSTEM_DEFAULT
                else -> FontFamilyOption.valueOf(name)
            }
        } catch (e: Exception) {
            FontFamilyOption.SYSTEM_DEFAULT
        }
    }

    suspend fun setFontFamily(font: FontFamilyOption) {
        context.dataStore.edit { prefs ->
            prefs[Keys.FONT_FAMILY] = font.name
        }
    }

    val autoLockTimeout: Flow<AutoLockTimeout> = context.dataStore.data.map { prefs ->
        val name = prefs[Keys.AUTO_LOCK_TIMEOUT] ?: AutoLockTimeout.FIVE_MIN.name
        AutoLockTimeout.fromName(name)
    }

    suspend fun setAutoLockTimeout(timeout: AutoLockTimeout) {
        context.dataStore.edit { prefs ->
            prefs[Keys.AUTO_LOCK_TIMEOUT] = timeout.name
        }
    }

    val defaultNoteTheme: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.DEFAULT_NOTE_THEME] ?: NoteTheme.CLASSIC_PAPER.id
    }

    suspend fun setDefaultNoteTheme(themeId: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DEFAULT_NOTE_THEME] = themeId
        }
    }

    val sortOrder: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.SORT_ORDER] ?: "RECENTLY_UPDATED"
    }

    suspend fun setSortOrder(order: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SORT_ORDER] = order
        }
    }

    val showPreviews: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.SHOW_PREVIEWS] ?: true
    }

    suspend fun setShowPreviews(show: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SHOW_PREVIEWS] = show
        }
    }

    val autoSaveEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.AUTO_SAVE_ENABLED] ?: true
    }

    suspend fun setAutoSaveEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.AUTO_SAVE_ENABLED] = enabled
        }
    }

    val noteLayout: Flow<com.example.securediary.domain.model.NoteLayoutOption> = context.dataStore.data.map { prefs ->
        val name = prefs[Keys.NOTE_LAYOUT] ?: com.example.securediary.domain.model.NoteLayoutOption.LIST.name
        try { com.example.securediary.domain.model.NoteLayoutOption.valueOf(name) } catch (_: Exception) { com.example.securediary.domain.model.NoteLayoutOption.LIST }
    }

    suspend fun setNoteLayout(layout: com.example.securediary.domain.model.NoteLayoutOption) {
        context.dataStore.edit { prefs ->
            prefs[Keys.NOTE_LAYOUT] = layout.name
        }
    }

    val appLockEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.APP_LOCK_ENABLED] ?: false
    }

    val appLockPinHash: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[Keys.APP_LOCK_PIN_HASH]
    }

    suspend fun setAppLockEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.APP_LOCK_ENABLED] = enabled
        }
    }

    suspend fun setAppLockPin(pin: String) {
        val hash = hashPin(pin)
        context.dataStore.edit { prefs ->
            prefs[Keys.APP_LOCK_PIN_HASH] = hash
            prefs[Keys.APP_LOCK_ENABLED] = true
        }
    }

    fun verifyAppLockPin(pin: String, storedHash: String?): Boolean {
        if (storedHash.isNullOrEmpty()) return false
        return hashPin(pin) == storedHash
    }

    val appLockSecurityQuestion: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[Keys.APP_LOCK_SECURITY_QUESTION]
    }

    val appLockSecurityAnswer: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[Keys.APP_LOCK_SECURITY_ANSWER]
    }

    val appLockSecurityAnswerHash: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[Keys.APP_LOCK_SECURITY_ANSWER_HASH]
    }

    suspend fun setAppLockSecurityQuestionAndAnswer(question: String, answer: String) {
        val rawAnswer = answer.trim()
        val answerHash = hashPin(rawAnswer.lowercase())
        context.dataStore.edit { prefs ->
            prefs[Keys.APP_LOCK_SECURITY_QUESTION] = question.trim()
            prefs[Keys.APP_LOCK_SECURITY_ANSWER] = rawAnswer
            prefs[Keys.APP_LOCK_SECURITY_ANSWER_HASH] = answerHash
        }
    }

    val lockoutExpirationTimestamp: Flow<Long> = context.dataStore.data.map { prefs ->
        prefs[Keys.LOCKOUT_EXPIRATION_TIMESTAMP] ?: 0L
    }

    suspend fun setLockoutExpirationTimestamp(timestampMillis: Long) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LOCKOUT_EXPIRATION_TIMESTAMP] = timestampMillis
        }
    }

    fun verifySecurityAnswer(enteredAnswer: String, storedHash: String?): Boolean {
        if (storedHash.isNullOrEmpty()) return false
        val cleanAnswer = enteredAnswer.trim().lowercase()
        return hashPin(cleanAnswer) == storedHash
    }

    private fun hashPin(pin: String): String {
        val bytes = java.security.MessageDigest.getInstance("SHA-256").digest(pin.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    val onboardingCompleted: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.ONBOARDING_COMPLETED] ?: false
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = completed
        }
    }
}
