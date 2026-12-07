package com.example.securediary.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.securediary.domain.model.NoteTheme

@Composable
fun NoteThemePicker(
    selectedThemeId: String,
    onThemeSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    defaultThemeId: String? = NoteTheme.CLASSIC_PAPER.id,
    textColor: Color = MaterialTheme.colorScheme.onSurface
) {
    val activeTheme = NoteTheme.fromId(selectedThemeId)
    val activeAccent = Color(activeTheme.accentHex)
    val activeBg = Color(activeTheme.mainBgColor)

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = activeBg,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.5.dp, activeAccent.copy(alpha = 0.5f)),
        shadowElevation = 6.dp
    ) {
        Column(modifier = Modifier.padding(vertical = 14.dp)) {
            Text(
                text = "Note Theme Options",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = textColor
                ),
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(NoteTheme.entries) { theme ->
                    val isSelected = theme.id == selectedThemeId
                    val isDefault = theme.id == defaultThemeId
                    
                    val circleBg = Color(theme.mainBgColor)
                    val themeTextColor = Color(theme.mainTextColor)
                    val accent = Color(theme.accentHex)

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable { onThemeSelect(theme.id) }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(circleBg)
                                .border(
                                    width = if (isSelected) 3.dp else 1.5.dp,
                                    color = if (isSelected) accent else themeTextColor.copy(alpha = 0.35f),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = if (theme.isDark) Color.White else accent,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = theme.displayName,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold
                            ),
                            color = if (isSelected) accent else textColor
                        )
                        if (isDefault) {
                            Text(
                                text = "(Default)",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = accent
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}
