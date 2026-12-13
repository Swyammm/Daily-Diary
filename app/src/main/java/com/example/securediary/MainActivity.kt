package com.example.securediary

import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.securediary.presentation.navigation.NavGraph
import com.example.securediary.presentation.navigation.Screen
import com.example.securediary.presentation.settings.SettingsViewModel
import com.example.securediary.presentation.theme.SecureDiaryTheme
import com.example.securediary.security.SecureSessionManager
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : BaseActivity() {

    @Inject
    lateinit var sessionManager: SecureSessionManager

    private val settingsViewModel: SettingsViewModel by viewModels()

    private var navController: NavHostController? = null
    private var isBackgrounded = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val settingsState by settingsViewModel.uiState.collectAsState()

            SecureDiaryTheme(
                appTheme = settingsState.appTheme,
                fontFamilyOption = settingsState.fontFamily
            ) {
                val backgroundColor = MaterialTheme.colorScheme.background

                DisposableEffect(backgroundColor) {
                    window.setBackgroundDrawable(ColorDrawable(backgroundColor.toArgb()))
                    onDispose {}
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = backgroundColor
                ) {
                    val controller = rememberNavController()
                    navController = controller

                    NavGraph(
                        navController = controller,
                        settingsViewModel = settingsViewModel
                    )
                }
            }
        }
    }

    override fun onStop() {
        super.onStop()
        isBackgrounded = true
        sessionManager.lockPrivateMode()
        val settingsState = settingsViewModel.uiState.value
        sessionManager.onAppBackgrounded(settingsState.autoLockTimeout)
    }

    override fun onStart() {
        super.onStart()
        if (isBackgrounded) {
            isBackgrounded = false
            checkAndRequireAppLock()
        }
    }

    private fun checkAndRequireAppLock() {
        val settingsState = settingsViewModel.uiState.value
        if (settingsState.appLockEnabled && !settingsState.appLockPinHash.isNullOrBlank()) {
            val controller = navController ?: return
            val currentRoute = controller.currentDestination?.route
            if (currentRoute != Screen.AppLock.route && currentRoute != Screen.Splash.route) {
                controller.navigate(Screen.AppLock.route)
            }
        }
    }
}
