package com.example.securediary.presentation.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.FontDownload
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.securediary.R
import com.example.securediary.domain.model.NoteLayoutOption
import com.example.securediary.presentation.components.BottomNavBar
import com.example.securediary.presentation.lock.EnterCurrentPinDialog
import com.example.securediary.presentation.lock.ForgotPinRecoveryDialog
import com.example.securediary.presentation.navigation.Screen

@Composable
fun CreatePinDialog(
    onConfirm: (pin: String) -> Unit,
    onDismiss: () -> Unit
) {
    var pinInput by remember { mutableStateOf("") }
    var isPinVisible by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = "Set App Lock PIN",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            )
        },
        text = {
            Column {
                Text(
                    text = "Enter a 4-digit PIN code to protect application access on launch:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = { if (it.length <= 4 && it.all { char -> char.isDigit() }) pinInput = it },
                    label = { Text("4-Digit PIN Code") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    visualTransformation = if (isPinVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { isPinVisible = !isPinVisible }) {
                            Icon(
                                imageVector = if (isPinVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = if (isPinVisible) "Hide PIN" else "Show PIN"
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (pinInput.length == 4) {
                        onConfirm(pinInput)
                    }
                },
                enabled = pinInput.length == 4,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text("Save PIN")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onNavigateToAppearance: () -> Unit,
    onNavigateToFont: () -> Unit,
    onNavigateToSecurity: () -> Unit,
    onNavigateToSetSecurityQuestion: () -> Unit,
    onNavigateToAbout: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    var showCreatePinDialog by remember { mutableStateOf(false) }
    var showEnterCurrentPinDialog by remember { mutableStateOf(false) }
    var showForgotPinDialog by remember { mutableStateOf(false) }

    if (showCreatePinDialog) {
        CreatePinDialog(
            onConfirm = { pin ->
                viewModel.setAppLockPin(pin)
                showCreatePinDialog = false
                if (uiState.appLockSecurityQuestion.isNullOrBlank()) {
                    onNavigateToSetSecurityQuestion()
                }
            },
            onDismiss = { showCreatePinDialog = false }
        )
    }

    if (showEnterCurrentPinDialog) {
        EnterCurrentPinDialog(
            storedPinHash = uiState.appLockPinHash,
            onVerifyPin = { pin, hash -> viewModel.verifyAppLockPin(pin, hash) },
            onCorrectPinEntered = {
                showEnterCurrentPinDialog = false
                showCreatePinDialog = true
            },
            onForgotPinClicked = {
                showEnterCurrentPinDialog = false
                showForgotPinDialog = true
            },
            onDismiss = { showEnterCurrentPinDialog = false }
        )
    }

    if (showForgotPinDialog) {
        ForgotPinRecoveryDialog(
            securityQuestion = uiState.appLockSecurityQuestion,
            storedAnswerHash = uiState.appLockSecurityAnswerHash,
            onVerifyAnswer = { answer, hash -> viewModel.verifySecurityAnswer(answer, hash) },
            onSuccessReset = {
                showForgotPinDialog = false
                showCreatePinDialog = true
            },
            onDismiss = { showForgotPinDialog = false }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.nav_settings),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            BottomNavBar(
                currentRoute = Screen.Settings.route,
                onNavigate = onNavigate
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            // Section: Appearance
            Text(
                text = "Appearance",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.padding(vertical = 4.dp)
            )

            SettingsItemCard(
                icon = Icons.Default.Palette,
                title = "App Theme",
                subtitle = uiState.appTheme.displayName,
                onClick = onNavigateToAppearance
            )

            Spacer(modifier = Modifier.height(4.dp))

            SettingsItemCard(
                icon = Icons.Default.FontDownload,
                title = "Font Style",
                subtitle = uiState.fontFamily.displayName,
                onClick = onNavigateToFont
            )

            Spacer(modifier = Modifier.height(4.dp))

            SettingsItemCard(
                icon = if (uiState.noteLayout == NoteLayoutOption.GRID) Icons.Default.GridView else Icons.AutoMirrored.Filled.ViewList,
                title = "Note Layout View",
                subtitle = uiState.noteLayout.displayName,
                onClick = {
                    val next = if (uiState.noteLayout == NoteLayoutOption.LIST) NoteLayoutOption.GRID else NoteLayoutOption.LIST
                    viewModel.setNoteLayout(next)
                }
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Section: Security & Privacy
            Text(
                text = "Security & Privacy",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.padding(vertical = 4.dp)
            )

            // App Lock PIN Toggle Switch (OFF by default)
            SettingsSwitchCard(
                icon = Icons.Default.Lock,
                title = "App Lock (PIN)",
                subtitle = if (uiState.appLockEnabled) "App launch PIN protection is ON" else "App launch PIN protection is OFF (Default)",
                checked = uiState.appLockEnabled,
                onCheckedChange = { enabled ->
                    if (enabled) {
                        if (uiState.appLockPinHash.isNullOrBlank()) {
                            showCreatePinDialog = true
                        } else {
                            viewModel.setAppLockEnabled(true)
                        }
                    } else {
                        viewModel.setAppLockEnabled(false)
                    }
                }
            )

            if (uiState.appLockEnabled) {
                Spacer(modifier = Modifier.height(4.dp))
                SettingsItemCard(
                    icon = Icons.Default.Password,
                    title = "Change App Lock PIN",
                    subtitle = "Set a new 4-digit App Lock PIN",
                    onClick = { showEnterCurrentPinDialog = true }
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // ALWAYS VISIBLE: Set Security Question
            SettingsItemCard(
                icon = Icons.Default.HelpOutline,
                title = "Set Security Question",
                subtitle = uiState.appLockSecurityQuestion ?: "Configure question in case you forget password",
                onClick = onNavigateToSetSecurityQuestion
            )

            Spacer(modifier = Modifier.height(4.dp))

            SettingsItemCard(
                icon = Icons.Default.Security,
                title = "Private Diary & Secret Key",
                subtitle = if (uiState.hasSecretKey) "Secret Key Configured" else "No Secret Key Set",
                onClick = onNavigateToSecurity
            )

            if (uiState.isPrivateUnlocked) {
                Spacer(modifier = Modifier.height(4.dp))
                SettingsItemCard(
                    icon = Icons.Default.Lock,
                    title = "Lock Private Mode",
                    subtitle = "Immediately lock private diary vault",
                    onClick = { viewModel.lockPrivateMode() }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Section: About
            Text(
                text = "About",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.padding(vertical = 4.dp)
            )

            SettingsItemCard(
                icon = Icons.Default.Info,
                title = "About Daily Diary",
                subtitle = "v1.0.0 • Privacy Information",
                onClick = onNavigateToAbout
            )
        }
    }
}

@Composable
private fun SettingsItemCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 2.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SettingsSwitchCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 2.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                    checkedTrackColor = MaterialTheme.colorScheme.primary,
                    checkedBorderColor = MaterialTheme.colorScheme.primary,
                    checkedIconColor = MaterialTheme.colorScheme.primary,
                    uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                    uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                    uncheckedBorderColor = MaterialTheme.colorScheme.outline
                )
            )
        }
    }
}
