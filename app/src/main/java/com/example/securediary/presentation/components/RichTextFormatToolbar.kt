package com.example.securediary.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.securediary.domain.model.FontFamilyOption
import com.example.securediary.presentation.theme.getFontFamily
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

private fun hsvToColor(hue: Float, saturation: Float, value: Float): Color {
    val hsv = floatArrayOf(hue, saturation, value)
    return Color(android.graphics.Color.HSVToColor(hsv))
}

/** Broad, smooth continuous single-outline Shape with a top-center hill bump for the arrow handle */
private val BumpToolbarShape = GenericShape { size, _ ->
    val width = size.width
    val height = size.height
    val cornerRadius = (size.height * 0.22f).coerceAtMost(50f)
    val bumpHalfWidth = 85f
    val bumpHeight = 34f
    val centerX = width / 2f
    val topY = bumpHeight

    moveTo(cornerRadius, topY)
    lineTo(centerX - bumpHalfWidth, topY)
    cubicTo(
        centerX - bumpHalfWidth * 0.55f, topY,
        centerX - bumpHalfWidth * 0.45f, 0f,
        centerX, 0f
    )
    cubicTo(
        centerX + bumpHalfWidth * 0.45f, 0f,
        centerX + bumpHalfWidth * 0.55f, topY,
        centerX + bumpHalfWidth, topY
    )
    lineTo(width - cornerRadius, topY)
    arcTo(
        rect = Rect(width - 2 * cornerRadius, topY, width, topY + 2 * cornerRadius),
        startAngleDegrees = 270f,
        sweepAngleDegrees = 90f,
        forceMoveTo = false
    )
    lineTo(width, height - cornerRadius)
    arcTo(
        rect = Rect(width - 2 * cornerRadius, height - 2 * cornerRadius, width, height),
        startAngleDegrees = 0f,
        sweepAngleDegrees = 90f,
        forceMoveTo = false
    )
    lineTo(cornerRadius, height)
    arcTo(
        rect = Rect(0f, height - 2 * cornerRadius, 2 * cornerRadius, height),
        startAngleDegrees = 90f,
        sweepAngleDegrees = 90f,
        forceMoveTo = false
    )
    lineTo(0f, topY + cornerRadius)
    arcTo(
        rect = Rect(0f, topY, 2 * cornerRadius, topY + 2 * cornerRadius),
        startAngleDegrees = 180f,
        sweepAngleDegrees = 90f,
        forceMoveTo = false
    )
    close()
}

/** Interactive HSV Color Wheel Picker Dialog */
@Composable
fun ColorPickerDialog(
    initialColorHex: String,
    onColorPicked: (hex: String) -> Unit,
    onDismiss: () -> Unit
) {
    val initialHsv = remember(initialColorHex) {
        val hsv = floatArrayOf(0f, 1f, 1f)
        try {
            val colorInt = android.graphics.Color.parseColor(initialColorHex)
            android.graphics.Color.colorToHSV(colorInt, hsv)
        } catch (_: Exception) {}
        hsv
    }

    var hue by remember { mutableFloatStateOf(initialHsv[0]) }
    var saturation by remember { mutableFloatStateOf(initialHsv[1]) }
    var value by remember { mutableFloatStateOf(initialHsv[2]) }

    val currentColor = remember(hue, saturation, value) {
        hsvToColor(hue, saturation, value)
    }

    val currentHex = remember(currentColor) {
        String.format("#%06X", 0xFFFFFF and currentColor.toArgb())
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Font Colour",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(200.dp)
                ) {
                    Canvas(
                        modifier = Modifier
                            .size(200.dp)
                            .pointerInput(Unit) {
                                detectTapGestures { offset ->
                                    val radius = size.width / 2f
                                    val dx = offset.x - radius
                                    val dy = offset.y - radius
                                    val dist = sqrt(dx * dx + dy * dy)
                                    if (dist <= radius) {
                                        var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                                        if (angle < 0) angle += 360f
                                        hue = angle
                                        saturation = (dist / radius).coerceIn(0f, 1f)
                                    }
                                }
                            }
                            .pointerInput(Unit) {
                                detectDragGestures { change, _ ->
                                    val radius = size.width / 2f
                                    val dx = change.position.x - radius
                                    val dy = change.position.y - radius
                                    val dist = sqrt(dx * dx + dy * dy)
                                    var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                                    if (angle < 0) angle += 360f
                                    hue = angle
                                    saturation = (dist / radius).coerceIn(0f, 1f)
                                }
                            }
                    ) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val radius = size.width / 2f

                        drawCircle(
                            brush = Brush.sweepGradient(
                                colors = listOf(
                                    Color.Red, Color.Yellow, Color.Green,
                                    Color.Cyan, Color.Blue, Color.Magenta, Color.Red
                                ),
                                center = center
                            ),
                            radius = radius,
                            center = center
                        )

                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color.White, Color.Transparent),
                                center = center,
                                radius = radius
                            ),
                            radius = radius,
                            center = center
                        )

                        val handleRad = Math.toRadians(hue.toDouble())
                        val handleDist = saturation * radius
                        val handleX = center.x + (handleDist * cos(handleRad)).toFloat()
                        val handleY = center.y + (handleDist * sin(handleRad)).toFloat()

                        drawCircle(
                            color = Color.Black,
                            radius = 10.dp.toPx(),
                            center = Offset(handleX, handleY),
                            style = Stroke(width = 2.dp.toPx())
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 8.dp.toPx(),
                            center = Offset(handleX, handleY)
                        )
                    }
                }

                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Brightness",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Slider(
                        value = value,
                        onValueChange = { value = it },
                        valueRange = 0f..1f,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(currentColor)
                        .border(1.5.dp, MaterialTheme.colorScheme.outline, CircleShape)
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val quickSwatches = listOf(
                        "#000000", "#E11D48", "#2563EB", "#16A34A", "#D97706", "#9333EA", "#475569"
                    )
                    quickSwatches.forEach { hex ->
                        val swColor = if (hex == "#000000") MaterialTheme.colorScheme.onSurface else Color(android.graphics.Color.parseColor(hex))
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(swColor)
                                .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                                .clickable {
                                    val hsv = FloatArray(3)
                                    android.graphics.Color.colorToHSV(swColor.toArgb(), hsv)
                                    hue = hsv[0]
                                    saturation = hsv[1]
                                    value = hsv[2]
                                }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onColorPicked(currentHex)
                    onDismiss()
                },
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Apply Color")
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

@Composable
fun RichTextFormatToolbar(
    onFormatAction: (action: String, value: String?) -> Unit,
    currentFontSizeSp: Float,
    onInsertImage: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isExpanded by remember { mutableStateOf(true) }
    var showFormatSubbar by remember { mutableStateOf(false) }

    var showFontDropdown by remember { mutableStateOf(false) }
    var showSizeDropdown by remember { mutableStateOf(false) }
    var showListDropdown by remember { mutableStateOf(false) }
    var showColorDialog by remember { mutableStateOf(false) }

    var isBoldActive by remember { mutableStateOf(false) }
    var isItalicActive by remember { mutableStateOf(false) }
    var isUnderlineActive by remember { mutableStateOf(false) }

    var selectedSizeVal by remember { mutableStateOf("18") }
    var selectedFontOption by remember { mutableStateOf(FontFamilyOption.SYSTEM_DEFAULT.name) }
    var selectedColorHex by remember { mutableStateOf("#000000") }

    val defaultIconColor = MaterialTheme.colorScheme.onSurfaceVariant
    val activeColor = MaterialTheme.colorScheme.primary

    if (showColorDialog) {
        ColorPickerDialog(
            initialColorHex = selectedColorHex,
            onColorPicked = { hex ->
                selectedColorHex = hex
                onFormatAction("COLOR", hex)
            },
            onDismiss = { showColorDialog = false }
        )
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (!isExpanded) {
            Surface(
                onClick = { isExpanded = true },
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, activeColor.copy(alpha = 0.5f)),
                shadowElevation = 6.dp,
                modifier = Modifier.padding(bottom = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowUp,
                        contentDescription = "Expand Tools",
                        tint = activeColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Tools",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = activeColor
                        )
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = isExpanded,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                shape = BumpToolbarShape,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                tonalElevation = 6.dp,
                shadowElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(24.dp)
                            .clickable {
                                isExpanded = false
                                showFormatSubbar = false
                            }
                    ) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = "Collapse Toolbar",
                            tint = activeColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Sub-Toolbar Revealed when 1st Master Option is Clicked
                    AnimatedVisibility(
                        visible = showFormatSubbar,
                        enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(),
                        exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut()
                    ) {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Sub-Icon 1: B (Bold)
                                IconButton(
                                    onClick = {
                                        isBoldActive = !isBoldActive
                                        onFormatAction("BOLD", null)
                                    },
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Text(
                                        text = "B",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Black,
                                            fontSize = 18.sp,
                                            color = if (isBoldActive) activeColor else defaultIconColor
                                        )
                                    )
                                }

                                // Sub-Icon 2: I (Italic)
                                IconButton(
                                    onClick = {
                                        isItalicActive = !isItalicActive
                                        onFormatAction("ITALIC", null)
                                    },
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Text(
                                        text = "I",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontStyle = FontStyle.Italic,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp,
                                            color = if (isItalicActive) activeColor else defaultIconColor
                                        )
                                    )
                                }

                                // Sub-Icon 3: U (Underline)
                                IconButton(
                                    onClick = {
                                        isUnderlineActive = !isUnderlineActive
                                        onFormatAction("UNDERLINE", null)
                                    },
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Text(
                                        text = "U",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            textDecoration = TextDecoration.Underline,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp,
                                            color = if (isUnderlineActive) activeColor else defaultIconColor
                                        )
                                    )
                                }

                                // Sub-Icon 4: Aa (Font Family Option)
                                Box {
                                    val isFontCustom = selectedFontOption != FontFamilyOption.SYSTEM_DEFAULT.name
                                    IconButton(
                                        onClick = { showFontDropdown = true },
                                        modifier = Modifier.size(38.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "A",
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 17.sp,
                                                    color = if (isFontCustom || showFontDropdown) activeColor else defaultIconColor
                                                )
                                            )
                                            Text(
                                                text = "a",
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontWeight = FontWeight.Medium,
                                                    fontSize = 13.sp,
                                                    color = if (isFontCustom || showFontDropdown) activeColor else defaultIconColor
                                                )
                                            )
                                        }
                                    }

                                    DropdownMenu(
                                        expanded = showFontDropdown,
                                        onDismissRequest = { showFontDropdown = false },
                                        shape = RoundedCornerShape(20.dp),
                                        containerColor = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                    ) {
                                        FontFamilyOption.entries.forEach { fontOption ->
                                            val family = getFontFamily(fontOption)
                                            val isSelected = (selectedFontOption == fontOption.name)

                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f) else Color.Transparent,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                DropdownMenuItem(
                                                    text = {
                                                        Text(
                                                            text = fontOption.displayName,
                                                            fontFamily = family,
                                                            fontSize = 16.sp,
                                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                            color = if (isSelected) activeColor else MaterialTheme.colorScheme.onSurface
                                                        )
                                                    },
                                                    onClick = {
                                                        selectedFontOption = fontOption.name
                                                        showFontDropdown = false
                                                        onFormatAction("FONT", fontOption.name)
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }

                                // Sub-Icon 5: TT (Font Size Option)
                                Box {
                                    val isSizeCustom = selectedSizeVal != "18"
                                    IconButton(
                                        onClick = { showSizeDropdown = true },
                                        modifier = Modifier.size(38.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = "T",
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 18.sp,
                                                    color = if (isSizeCustom || showSizeDropdown) activeColor else defaultIconColor
                                                )
                                            )
                                            Text(
                                                text = "T",
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp,
                                                    color = if (isSizeCustom || showSizeDropdown) activeColor else defaultIconColor
                                                )
                                            )
                                        }
                                    }

                                    DropdownMenu(
                                        expanded = showSizeDropdown,
                                        onDismissRequest = { showSizeDropdown = false },
                                        shape = RoundedCornerShape(20.dp),
                                        containerColor = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                    ) {
                                        val sizeList = listOf(
                                            Pair("Small", "14"),
                                            Pair("Normal", "18"),
                                            Pair("Large", "22"),
                                            Pair("Extra Large", "26"),
                                            Pair("Heading", "30"),
                                            Pair("Huge", "36")
                                        )

                                        sizeList.forEach { (label, sizeVal) ->
                                            val isSelected = (selectedSizeVal == sizeVal)
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f) else Color.Transparent,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                DropdownMenuItem(
                                                    text = {
                                                        Text(
                                                            text = label,
                                                            fontSize = sizeVal.toInt().sp,
                                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                            color = if (isSelected) activeColor else MaterialTheme.colorScheme.onSurface
                                                        )
                                                    },
                                                    onClick = {
                                                        selectedSizeVal = sizeVal
                                                        showSizeDropdown = false
                                                        onFormatAction("SIZE", sizeVal)
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }

                                // Sub-Icon 6: Color Picker
                                IconButton(
                                    onClick = { showColorDialog = true },
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    val isColorCustom = selectedColorHex != "#000000"
                                    val currentColor = if (isColorCustom) Color(android.graphics.Color.parseColor(selectedColorHex)) else defaultIconColor

                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .border(
                                                width = 2.dp,
                                                brush = if (isColorCustom) {
                                                    Brush.sweepGradient(
                                                        colors = listOf(
                                                            Color(0xFFE11D48),
                                                            Color(0xFF2563EB),
                                                            Color(0xFF16A34A),
                                                            Color(0xFFD97706),
                                                            Color(0xFF9333EA),
                                                            Color(0xFFE11D48)
                                                        )
                                                    )
                                                } else {
                                                    Brush.horizontalGradient(listOf(defaultIconColor.copy(alpha = 0.5f), defaultIconColor.copy(alpha = 0.5f)))
                                                },
                                                shape = CircleShape
                                            )
                                            .padding(3.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(CircleShape)
                                                .background(currentColor)
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                            )
                        }
                    }

                    // Main Bottom Action Bar: [1st Option: Elegant Typography Formatting Badge] | [Lists] | [Insert Image]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // 1ST TOOL OPTION: Elegant Typography Formatting Badge (Text Format / Text Fields Icon)
                        Surface(
                            onClick = { showFormatSubbar = !showFormatSubbar },
                            shape = RoundedCornerShape(12.dp),
                            color = if (showFormatSubbar) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                            border = if (showFormatSubbar) BorderStroke(1.dp, activeColor.copy(alpha = 0.4f)) else null,
                            modifier = Modifier.padding(2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.TextFields,
                                    contentDescription = "Format Text",
                                    tint = if (showFormatSubbar) activeColor else defaultIconColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        // 2nd Tool Option: Lists Button (Uniform Default Color & Active Highlight)
                        Box {
                            IconButton(
                                onClick = { showListDropdown = true },
                                modifier = Modifier.size(38.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.FormatListBulleted,
                                    contentDescription = "Lists",
                                    tint = if (showListDropdown) activeColor else defaultIconColor
                                )
                            }

                            DropdownMenu(
                                expanded = showListDropdown,
                                onDismissRequest = { showListDropdown = false },
                                shape = RoundedCornerShape(20.dp),
                                containerColor = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                DropdownMenuItem(
                                    text = { Text("• Bullet List", fontSize = 15.sp, fontWeight = FontWeight.Medium) },
                                    onClick = {
                                        showListDropdown = false
                                        onFormatAction("LIST_BULLET", null)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("➔ Arrow List", fontSize = 15.sp, fontWeight = FontWeight.Medium) },
                                    onClick = {
                                        showListDropdown = false
                                        onFormatAction("LIST_ARROW", null)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("1. Numbered List", fontSize = 15.sp, fontWeight = FontWeight.Medium) },
                                    onClick = {
                                        showListDropdown = false
                                        onFormatAction("LIST_NUMBER", null)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("I. Roman Numbered List", fontSize = 15.sp, fontWeight = FontWeight.Medium) },
                                    onClick = {
                                        showListDropdown = false
                                        onFormatAction("LIST_ROMAN", null)
                                    }
                                )
                            }
                        }

                        // 3rd Tool Option: Insert Image Button (Uniform Default Color)
                        IconButton(
                            onClick = onInsertImage,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddPhotoAlternate,
                                contentDescription = "Insert Image",
                                tint = defaultIconColor
                            )
                        }
                    }
                }
            }
        }
    }
}
