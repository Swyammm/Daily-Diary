package com.example.securediary.presentation.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.securediary.domain.model.AppTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeSelectionScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Colour Themes & Appearance", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                text = "Application Themes",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.padding(bottom = 14.dp)
            )

            AppTheme.entries.forEach { theme ->
                val isSelected = uiState.appTheme == theme

                val (themeBg, themeCardBg, themePrimary, themeDesc) = when (theme) {
                    AppTheme.ICE_BLUE -> Quadruple(
                        Color(0xFFF1F5F9), Color(0xFFF8FAFC), Color(0xFF1E3A8A),
                        "Cool ice blue theme with deep blue accents (Default)"
                    )
                    AppTheme.MINIMAL_LIGHT -> Quadruple(
                        Color(0xFFFFFFFF), Color(0xFFFFFFFF), Color(0xFF111827),
                        "Pure pristine minimal white interface with sleek dark charcoal accents"
                    )
                    AppTheme.NOTEBOOK_CREAM -> Quadruple(
                        Color(0xFFF4ECD8), Color(0xFFFFFDF7), Color(0xFF422818),
                        "Warm parchment cream notebook theme with rich dark coffee accents"
                    )
                    AppTheme.MOONLIGHT -> Quadruple(
                        Color(0xFFBED8ED), Color(0xFFFFFCF1), Color(0xFF3F5C80),
                        "Light sky blue moonlight background with warm cream parchment paper"
                    )
                    AppTheme.SAGE_BOTANICAL -> Quadruple(
                        Color(0xFFF6F5F9), Color(0xFFFFFDF5), Color(0xFF5F7257),
                        "Natural linen paper with soft sage green and deep forest accents"
                    )
                    AppTheme.OBSIDIAN_MIDNIGHT -> Quadruple(
                        Color(0xFF030508), Color(0xFF090C12), Color(0xFFBFA265),
                        "Ultra-dark almost-black theme with champagne gold accents"
                    )
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .clickable { viewModel.setAppTheme(theme) },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = themeCardBg),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = if (isSelected) 2.5.dp else 1.dp,
                                color = if (isSelected) themePrimary else Color.Transparent,
                                shape = RoundedCornerShape(20.dp)
                            )
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = { viewModel.setAppTheme(theme) }
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = theme.displayName,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (theme == AppTheme.OBSIDIAN_MIDNIGHT) Color(0xFFF0EBDD) else Color(0xFF26364B)
                                )
                            )
                            Text(
                                text = themeDesc,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (theme == AppTheme.OBSIDIAN_MIDNIGHT) Color(0xFF9299A6) else Color(0xFF5C789B)
                            )
                        }

                        // Theme Swatches
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(themeBg)
                                    .border(1.dp, Color.Gray.copy(alpha = 0.5f), CircleShape)
                            )
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(themePrimary)
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
