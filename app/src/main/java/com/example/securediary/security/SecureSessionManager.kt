package com.example.securediary.security

import com.example.securediary.domain.model.AutoLockTimeout
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SecureSessionManager @Inject constructor() {

    private val _isPrivateUnlocked = MutableStateFlow(false)
    val isPrivateUnlocked: StateFlow<Boolean> = _isPrivateUnlocked.asStateFlow()

    private var lastActivityTimestamp: Long = System.currentTimeMillis()

    fun unlockPrivateMode() {
        _isPrivateUnlocked.value = true
        updateActivityTime()
    }

    fun lockPrivateMode() {
        _isPrivateUnlocked.value = false
    }

    fun updateActivityTime() {
        lastActivityTimestamp = System.currentTimeMillis()
    }

    fun checkAndApplyAutoLock(timeoutSetting: AutoLockTimeout) {
        if (!_isPrivateUnlocked.value) return
        if (timeoutSetting == AutoLockTimeout.NEVER) return
        if (timeoutSetting == AutoLockTimeout.IMMEDIATELY) {
            lockPrivateMode()
            return
        }

        val elapsed = System.currentTimeMillis() - lastActivityTimestamp
        if (elapsed >= timeoutSetting.timeoutMillis) {
            lockPrivateMode()
        }
    }

    fun onAppBackgrounded(timeoutSetting: AutoLockTimeout) {
        if (timeoutSetting == AutoLockTimeout.IMMEDIATELY) {
            lockPrivateMode()
        }
    }
}
