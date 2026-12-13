package com.example.securediary.presentation.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChangeSecretKeyScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit
) {
    var oldKeyInput by remember { mutableStateOf("") }
    var newKeyInput by remember { mutableStateOf("") }
    var confirmNewKeyInput by remember { mutableStateOf("") }

    var isOldKeyVisible by remember { mutableStateOf(false) }
    var isNewKeyVisible by remember { mutableStateOf(false) }
    var isConfirmNewKeyVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Change Secret Key", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = oldKeyInput,
                onValueChange = {
                    oldKeyInput = it
                    errorMessage = null
                },
                label = { Text("Current Secret Key") },
                singleLine = true,
                visualTransformation = if (isOldKeyVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { isOldKeyVisible = !isOldKeyVisible }) {
                        Icon(
                            imageVector = if (isOldKeyVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = if (isOldKeyVisible) "Hide Password" else "Show Password"
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = newKeyInput,
                onValueChange = {
                    newKeyInput = it
                    errorMessage = null
                },
                label = { Text("New Secret Key") },
                singleLine = true,
                visualTransformation = if (isNewKeyVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { isNewKeyVisible = !isNewKeyVisible }) {
                        Icon(
                            imageVector = if (isNewKeyVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = if (isNewKeyVisible) "Hide Password" else "Show Password"
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = confirmNewKeyInput,
                onValueChange = {
                    confirmNewKeyInput = it
                    errorMessage = null
                },
                label = { Text("Confirm New Secret Key") },
                singleLine = true,
                visualTransformation = if (isConfirmNewKeyVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { isConfirmNewKeyVisible = !isConfirmNewKeyVisible }) {
                        Icon(
                            imageVector = if (isConfirmNewKeyVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = if (isConfirmNewKeyVisible) "Hide Password" else "Show Password"
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    when {
                        newKeyInput.length < 4 -> {
                            errorMessage = "New secret key must be at least 4 characters long."
                        }
                        newKeyInput != confirmNewKeyInput -> {
                            errorMessage = "New keys do not match."
                        }
                        else -> {
                            viewModel.changeSecretKey(oldKeyInput, newKeyInput) { success ->
                                if (success) {
                                    onBack()
                                } else {
                                    errorMessage = "Incorrect current secret key."
                                }
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Update Secret Key")
            }
        }
    }
}
