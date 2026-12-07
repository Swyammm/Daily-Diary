package com.example.securediary.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.securediary.data.local.preferences.UserPreferencesManager
import com.example.securediary.domain.model.AppTheme
import com.example.securediary.domain.model.AutoLockTimeout
import com.example.securediary.domain.model.FontFamilyOption
import com.example.securediary.domain.model.NoteTheme
import com.example.securediary.domain.repository.SecurityRepository
import com.example.securediary.security.SecureSessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val appTheme: AppTheme = AppTheme.MINIMAL_LIGHT,
    val fontFamily: FontFamilyOption = FontFamilyOption.SYSTEM_DEFAULT,
    val defaultNoteTheme: String = NoteTheme.CLASSIC_PAPER.id,
    val autoLockTimeout: AutoLockTimeout = AutoLockTimeout.FIVE_MIN,
    val showPreviews: Boolean = true,
    val autoSaveEnabled: Boolean = true,
    val noteLayout: com.example.securediary.domain.model.NoteLayoutOption = com.example.securediary.domain.model.NoteLayoutOption.LIST,
    val appLockEnabled: Boolean = false,
    val appLockPinHash: String? = null,
    val appLockSecurityQuestion: String? = null,
    val appLockSecurityAnswer: String? = null,
    val appLockSecurityAnswerHash: String? = null,
    val lockoutExpirationTimestamp: Long = 0L,
    val hasSecretKey: Boolean = false,
    val isPrivateUnlocked: Boolean = false
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesManager: UserPreferencesManager,
    private val securityRepository: SecurityRepository,
    private val sessionManager: SecureSessionManager
) : ViewModel() {

    private val _hasSecretKey = MutableStateFlow(false)

    private val tuple5Flow = combine(
        preferencesManager.appTheme,
        preferencesManager.fontFamily,
        preferencesManager.defaultNoteTheme,
        preferencesManager.autoLockTimeout,
        preferencesManager.showPreviews
    ) { theme, font, noteTheme, timeout, previews ->
        Tuple5(theme, font, noteTheme, timeout, previews)
    }

    private val secFlow = combine(
        preferencesManager.appLockEnabled,
        preferencesManager.appLockPinHash,
        preferencesManager.appLockSecurityQuestion,
        preferencesManager.appLockSecurityAnswer,
        preferencesManager.lockoutExpirationTimestamp
    ) { lockEnabled, pinHash, secQuestion, secAnswer, lockoutTimestamp ->
        SecTuple(lockEnabled, pinHash, secQuestion, secAnswer, lockoutTimestamp)
    }

    val uiState: StateFlow<SettingsUiState> = combine(
        tuple5Flow,
        secFlow,
        preferencesManager.appLockSecurityAnswerHash,
        preferencesManager.noteLayout,
        _hasSecretKey
    ) { t5, sec, answerHash, layout, hasKey ->
        SettingsUiState(
            appTheme = t5.theme,
            fontFamily = t5.font,
            defaultNoteTheme = t5.noteTheme,
            autoLockTimeout = t5.timeout,
            showPreviews = t5.previews,
            noteLayout = layout,
            appLockEnabled = sec.lockEnabled,
            appLockPinHash = sec.pinHash,
            appLockSecurityQuestion = sec.secQuestion,
            appLockSecurityAnswer = sec.secAnswer,
            appLockSecurityAnswerHash = answerHash,
            lockoutExpirationTimestamp = sec.lockoutTimestamp,
            hasSecretKey = hasKey,
            isPrivateUnlocked = sessionManager.isPrivateUnlocked.value
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SettingsUiState()
    )

    private data class Tuple5(
        val theme: AppTheme,
        val font: FontFamilyOption,
        val noteTheme: String,
        val timeout: AutoLockTimeout,
        val previews: Boolean
    )

    private data class SecTuple(
        val lockEnabled: Boolean,
        val pinHash: String?,
        val secQuestion: String?,
        val secAnswer: String?,
        val lockoutTimestamp: Long
    )

    init {
        checkSecretKeyStatus()
    }

    fun checkSecretKeyStatus() {
        viewModelScope.launch {
            _hasSecretKey.value = securityRepository.hasSecretKey()
        }
    }

    fun setAppTheme(theme: AppTheme) {
        viewModelScope.launch {
            preferencesManager.setAppTheme(theme)
        }
    }

    fun setFontFamily(font: FontFamilyOption) {
        viewModelScope.launch {
            preferencesManager.setFontFamily(font)
        }
    }

    fun setDefaultNoteTheme(themeId: String) {
        viewModelScope.launch {
            preferencesManager.setDefaultNoteTheme(themeId)
        }
    }

    fun setAutoLockTimeout(timeout: AutoLockTimeout) {
        viewModelScope.launch {
            preferencesManager.setAutoLockTimeout(timeout)
        }
    }

    fun setShowPreviews(show: Boolean) {
        viewModelScope.launch {
            preferencesManager.setShowPreviews(show)
        }
    }

    fun setAutoSaveEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesManager.setAutoSaveEnabled(enabled)
        }
    }

    fun setNoteLayout(layout: com.example.securediary.domain.model.NoteLayoutOption) {
        viewModelScope.launch {
            preferencesManager.setNoteLayout(layout)
        }
    }

    fun setAppLockEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesManager.setAppLockEnabled(enabled)
        }
    }

    fun setAppLockPin(pin: String) {
        viewModelScope.launch {
            preferencesManager.setAppLockPin(pin)
        }
    }

    fun verifyAppLockPin(pin: String, storedHash: String?): Boolean {
        return preferencesManager.verifyAppLockPin(pin, storedHash)
    }

    fun setAppLockSecurityQuestionAndAnswer(question: String, answer: String) {
        viewModelScope.launch {
            preferencesManager.setAppLockSecurityQuestionAndAnswer(question, answer)
        }
    }

    fun setLockoutExpirationTimestamp(timestampMillis: Long) {
        viewModelScope.launch {
            preferencesManager.setLockoutExpirationTimestamp(timestampMillis)
        }
    }

    fun verifySecurityAnswer(enteredAnswer: String, storedHash: String?): Boolean {
        return preferencesManager.verifySecurityAnswer(enteredAnswer, storedHash)
    }

    fun createSecretKey(passphrase: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val success = securityRepository.createSecretKey(passphrase)
            if (success) {
                checkSecretKeyStatus()
            }
            onResult(success)
        }
    }

    fun changeSecretKey(oldKey: String, newKey: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val success = securityRepository.changeSecretKey(oldKey, newKey)
            if (success) {
                checkSecretKeyStatus()
            }
            onResult(success)
        }
    }

    fun lockPrivateMode() {
        sessionManager.lockPrivateMode()
    }
}
