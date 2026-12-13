package com.example.securediary.presentation.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.securediary.presentation.about.AboutScreen
import com.example.securediary.presentation.editor.NoteEditorScreen
import com.example.securediary.presentation.editor.NoteEditorViewModel
import com.example.securediary.presentation.home.HomeScreen
import com.example.securediary.presentation.home.HomeViewModel
import com.example.securediary.presentation.lock.AppLockScreen
import com.example.securediary.presentation.notebooks.NotebookDetailScreen
import com.example.securediary.presentation.notebooks.NotebooksScreen
import com.example.securediary.presentation.notebooks.NotebooksViewModel
import com.example.securediary.presentation.onboarding.OnboardingScreen
import com.example.securediary.presentation.privatediary.PrivateDiaryScreen
import com.example.securediary.presentation.privatediary.PrivateDiaryViewModel
import com.example.securediary.presentation.recyclebin.RecycleBinScreen
import com.example.securediary.presentation.recyclebin.RecycleBinViewModel
import com.example.securediary.presentation.search.SearchResultsScreen
import com.example.securediary.presentation.search.SearchViewModel
import com.example.securediary.presentation.settings.AppearanceSettingsScreen
import com.example.securediary.presentation.settings.ChangeSecretKeyScreen
import com.example.securediary.presentation.settings.CreateSecretKeyScreen
import com.example.securediary.presentation.settings.FontSettingsScreen
import com.example.securediary.presentation.settings.SecuritySettingsScreen
import com.example.securediary.presentation.settings.SettingsScreen
import com.example.securediary.presentation.settings.SettingsViewModel
import com.example.securediary.presentation.settings.ThemeSelectionScreen
import com.example.securediary.presentation.splash.SplashScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String = Screen.Splash.route,
    settingsViewModel: SettingsViewModel = hiltViewModel()
) {
    val homeViewModel: HomeViewModel = hiltViewModel()

    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = { fadeIn(animationSpec = tween(180)) },
        exitTransition = { fadeOut(animationSpec = tween(180)) },
        popEnterTransition = { fadeIn(animationSpec = tween(180)) },
        popExitTransition = { fadeOut(animationSpec = tween(180)) }
    ) {
        composable(Screen.Splash.route) {
            val settingsUiState by settingsViewModel.uiState.collectAsState()
            SplashScreen(
                fontFamilyOption = settingsUiState.fontFamily,
                onNavigateNext = {
                    val targetScreen = if (settingsUiState.appLockEnabled && !settingsUiState.appLockPinHash.isNullOrBlank()) {
                        Screen.AppLock.route
                    } else {
                        Screen.Home.route
                    }
                    navController.navigate(targetScreen) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.AppLock.route) {
            val settingsUiState by settingsViewModel.uiState.collectAsState()
            AppLockScreen(
                storedPinHash = settingsUiState.appLockPinHash,
                securityQuestion = settingsUiState.appLockSecurityQuestion,
                securityAnswerHash = settingsUiState.appLockSecurityAnswerHash,
                lockoutExpirationTimestamp = settingsUiState.lockoutExpirationTimestamp,
                fontFamilyOption = settingsUiState.fontFamily,
                onVerifyPin = { pin, hash ->
                    settingsViewModel.verifyAppLockPin(pin, hash)
                },
                onVerifySecurityAnswer = { answer, hash ->
                    settingsViewModel.verifySecurityAnswer(answer, hash)
                },
                onLockoutStarted = { timestamp ->
                    settingsViewModel.setLockoutExpirationTimestamp(timestamp)
                },
                onUnlocked = {
                    val popped = navController.popBackStack()
                    if (!popped) {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.AppLock.route) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onFinishOnboarding = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                viewModel = homeViewModel,
                onNavigateToEditor = { noteId, notebookId, isPrivate ->
                    navController.navigate(Screen.NoteEditor.createRoute(noteId, notebookId, isPrivate))
                },
                onNavigateToEditorWithDate = { noteId, notebookId, isPrivate, targetDateMillis ->
                    navController.navigate(Screen.NoteEditor.createRoute(noteId, notebookId, isPrivate, targetDateMillis))
                },
                onNavigateToSearch = { query ->
                    navController.navigate(Screen.Search.createRoute(query))
                },
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route)
                },
                onNavigateToPrivateDiary = {
                    navController.navigate(Screen.PrivateDiary.route)
                }
            )
        }

        composable(Screen.Notebooks.route) {
            val notebooksViewModel: NotebooksViewModel = hiltViewModel()
            NotebooksScreen(
                viewModel = notebooksViewModel,
                onNavigateToNotebookDetail = { notebookId ->
                    navController.navigate(Screen.NotebookDetail.createRoute(notebookId))
                },
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(Screen.Home.route)
                    }
                }
            )
        }

        composable(
            route = Screen.NotebookDetail.route,
            arguments = listOf(navArgument("notebookId") { type = NavType.StringType })
        ) { backStackEntry ->
            val notebookId = backStackEntry.arguments?.getString("notebookId") ?: ""
            NotebookDetailScreen(
                notebookId = notebookId,
                viewModel = homeViewModel,
                onNavigateToEditor = { noteId, nbId, isPrivate ->
                    navController.navigate(Screen.NoteEditor.createRoute(noteId, nbId, isPrivate))
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.RecycleBin.route) {
            val recycleBinViewModel: RecycleBinViewModel = hiltViewModel()
            RecycleBinScreen(
                viewModel = recycleBinViewModel,
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(Screen.Home.route)
                    }
                }
            )
        }

        composable(
            route = Screen.NoteEditor.route,
            arguments = listOf(
                navArgument("noteId") { type = NavType.StringType; nullable = true; defaultValue = "" },
                navArgument("notebookId") { type = NavType.StringType; nullable = true; defaultValue = "" },
                navArgument("isPrivate") { type = NavType.StringType; nullable = true; defaultValue = "false" },
                navArgument("targetDateMillis") { type = NavType.StringType; nullable = true; defaultValue = "0" }
            )
        ) {
            val editorViewModel: NoteEditorViewModel = hiltViewModel()
            NoteEditorScreen(
                viewModel = editorViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.Search.route,
            arguments = listOf(navArgument("query") { type = NavType.StringType; defaultValue = "" })
        ) {
            val searchViewModel: SearchViewModel = hiltViewModel()
            SearchResultsScreen(
                viewModel = searchViewModel,
                onNavigateToEditor = { noteId, notebookId, isPrivate ->
                    navController.navigate(Screen.NoteEditor.createRoute(noteId, notebookId, isPrivate))
                },
                onNavigateToPrivateDiary = {
                    navController.navigate(Screen.PrivateDiary.route) {
                        popUpTo(Screen.Home.route)
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.PrivateDiary.route) {
            val privateDiaryViewModel: PrivateDiaryViewModel = hiltViewModel()
            PrivateDiaryScreen(
                viewModel = privateDiaryViewModel,
                onNavigateToEditor = { noteId, notebookId, isPrivate ->
                    navController.navigate(Screen.NoteEditor.createRoute(noteId, notebookId, isPrivate))
                },
                onBack = {
                    val popped = navController.popBackStack(Screen.Home.route, false)
                    if (!popped) {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(0)
                        }
                    }
                }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                viewModel = settingsViewModel,
                onNavigateToAppearance = { navController.navigate(Screen.ThemeSelection.route) },
                onNavigateToFont = { navController.navigate(Screen.FontSettings.route) },
                onNavigateToSecurity = { navController.navigate(Screen.SecuritySettings.route) },
                onNavigateToSetSecurityQuestion = { navController.navigate(Screen. SetSecurityQuestion.route) },
                onNavigateToAbout = { navController.navigate(Screen.About.route) },
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(Screen.Home.route)
                    }
                }
            )
        }

        composable(Screen.AppearanceSettings.route) {
            AppearanceSettingsScreen(
                viewModel = settingsViewModel,
                onBack = { navController.popBackStack() },
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(Screen.Home.route)
                    }
                }
            )
        }

        composable(Screen.ThemeSelection.route) {
            ThemeSelectionScreen(
                viewModel = settingsViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.FontSettings.route) {
            FontSettingsScreen(
                viewModel = settingsViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.SetSecurityQuestion.route) {
            com.example.securediary.presentation.settings.SetSecurityQuestionScreen(
                viewModel = settingsViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.SecuritySettings.route) {
            SecuritySettingsScreen(
                viewModel = settingsViewModel,
                onCreateKeyClick = { navController.navigate(Screen.CreateSecretKey.route) },
                onChangeKeyClick = { navController.navigate(Screen.ChangeSecretKey.route) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.CreateSecretKey.route) {
            CreateSecretKeyScreen(
                viewModel = settingsViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.ChangeSecretKey.route) {
            ChangeSecretKeyScreen(
                viewModel = settingsViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.About.route) {
            AboutScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
