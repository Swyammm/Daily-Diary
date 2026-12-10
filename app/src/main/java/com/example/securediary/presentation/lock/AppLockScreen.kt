package com.example.securediary.presentation.lock

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.securediary.domain.model.FontFamilyOption
import com.example.securediary.presentation.theme.getFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Responsive 3D App Lock Screen - Refined Minimal Sizes with Generous Spacings!
 */
@Composable
fun AppLockScreen(
    storedPinHash: String?,
    securityQuestion: String? = null,
    securityAnswerHash: String? = null,
    lockoutExpirationTimestamp: Long = 0L,
    fontFamilyOption: FontFamilyOption = FontFamilyOption.SYSTEM_DEFAULT,
    onVerifyPin: (pin: String, storedHash: String?) -> Boolean,
    onVerifySecurityAnswer: (answer: String, storedHash: String?) -> Boolean = { _, _ -> false },
    onLockoutStarted: (futureTimestampMillis: Long) -> Unit = {},
    onUnlocked: () -> Unit
) {
    val activeFontFamily = getFontFamily(fontFamilyOption)

    var enteredPin by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    var failedAttemptCount by remember { mutableStateOf(0) }
    var lockoutTimeSeconds by remember { mutableStateOf(0) }
    val isLockedOut = lockoutTimeSeconds > 0
    var showRecoveryDialog by remember { mutableStateOf(false) }

    val shakeOffset = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    // Calculate initial remaining lockout seconds on screen launch/reopen
    LaunchedEffect(lockoutExpirationTimestamp) {
        val remaining = ((lockoutExpirationTimestamp - System.currentTimeMillis()) / 1000).coerceAtLeast(0)
        if (remaining > 0) {
            lockoutTimeSeconds = remaining.toInt()
        }
    }

    // 30-Second Lockout Countdown Timer Effect
    LaunchedEffect(lockoutTimeSeconds) {
        if (lockoutTimeSeconds > 0) {
            delay(1000)
            lockoutTimeSeconds -= 1
            if (lockoutTimeSeconds == 0) {
                failedAttemptCount = 0
                isError = false
                errorMessage = ""
                onLockoutStarted(0L)
            }
        }
    }

    // Theme Adaptive Colors
    val primaryColor = MaterialTheme.colorScheme.primary
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val backgroundColor = MaterialTheme.colorScheme.background
    val surfaceColor = MaterialTheme.colorScheme.surfaceVariant
    val textColor = MaterialTheme.colorScheme.onBackground
    val subtextColor = MaterialTheme.colorScheme.onSurfaceVariant
    val errorColor = MaterialTheme.colorScheme.error

    // Breathing Glow Aura Animation behind Lock Logo
    val infiniteTransition = rememberInfiniteTransition(label = "LockGlow")
    val auraScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "AuraScale"
    )
    val auraAlpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "AuraAlpha"
    )

    // 3D Rotating Logo
    val rotationY = remember { Animatable(0f) }
    val density = LocalDensity.current.density
    val emblemShape = RoundedCornerShape(18.dp)

    LaunchedEffect(Unit) {
        delay(300)
        rotationY.animateTo(
            targetValue = 360f,
            animationSpec = tween(durationMillis = 1600, easing = FastOutSlowInEasing)
        )
    }

    fun handleKeyPress(key: String) {
        if (isLockedOut) return
        if (enteredPin.length < 4) {
            enteredPin += key
            isError = false
            errorMessage = ""

            if (enteredPin.length == 4) {
                val isValid = onVerifyPin(enteredPin, storedPinHash)
                if (isValid) {
                    failedAttemptCount = 0
                    onLockoutStarted(0L)
                    onUnlocked()
                } else {
                    failedAttemptCount++
                    isError = true

                    if (failedAttemptCount >= 5) {
                        val futureTime = System.currentTimeMillis() + 30000L
                        lockoutTimeSeconds = 30
                        onLockoutStarted(futureTime)
                        errorMessage = "Too many attempts! Locked for 30s."
                    } else {
                        val remaining = 5 - failedAttemptCount
                        errorMessage = "Incorrect PIN ($remaining attempts remaining)"
                    }

                    scope.launch {
                        shakeOffset.animateTo(20f, animationSpec = tween(60))
                        shakeOffset.animateTo(-20f, animationSpec = tween(60))
                        shakeOffset.animateTo(10f, animationSpec = tween(60))
                        shakeOffset.animateTo(-10f, animationSpec = tween(60))
                        shakeOffset.animateTo(0f, animationSpec = tween(60))
                    }
                    enteredPin = ""
                }
            }
        }
    }

    fun handleBackspace() {
        if (isLockedOut) return
        if (enteredPin.isNotEmpty()) {
            enteredPin = enteredPin.dropLast(1)
            isError = false
            errorMessage = ""
        }
    }

    if (showRecoveryDialog) {
        ForgotPinRecoveryDialog(
            securityQuestion = securityQuestion,
            storedAnswerHash = securityAnswerHash,
            onVerifyAnswer = onVerifySecurityAnswer,
            onSuccessReset = {
                showRecoveryDialog = false
                failedAttemptCount = 0
                lockoutTimeSeconds = 0
                onLockoutStarted(0L)
                onUnlocked()
            },
            onDismiss = { showRecoveryDialog = false }
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        primaryColor.copy(alpha = 0.12f),
                        backgroundColor,
                        backgroundColor
                    )
                )
            )
            .systemBarsPadding()
    ) {
        val maxW = maxWidth
        val buttonSize = ((maxW - 120.dp) / 3).coerceIn(58.dp, 72.dp)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            // Top-Left Header: <logo> <app_name> (Minimal & Clean)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.align(Alignment.TopStart)
            ) {
                Surface(
                    shape = CircleShape,
                    color = primaryContainer,
                    border = BorderStroke(1.5.dp, primaryColor.copy(alpha = 0.6f)),
                    shadowElevation = 3.dp,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Book,
                            contentDescription = "Daily Diary Logo",
                            tint = primaryColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = "Daily Diary",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = activeFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = primaryColor,
                        letterSpacing = 0.6.sp
                    )
                )
            }

            // Center Section: 3D Lock Logo, PIN Indicators & Keypad
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .padding(top = 44.dp, bottom = 16.dp)
                    .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
            ) {
                // 3D Rotating Lock Emblem (Compact 68dp)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(76.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .scale(auraScale)
                            .alpha(auraAlpha)
                            .clip(CircleShape)
                            .background(primaryColor.copy(alpha = 0.35f))
                    )

                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .graphicsLayer {
                                this.rotationY = rotationY.value
                                cameraDistance = 14f * density
                            }
                    ) {
                        val currentAngle = (rotationY.value % 360f + 360f) % 360f
                        val isBackSide = currentAngle in 90f..270f

                        if (!isBackSide) {
                            Surface(
                                shape = emblemShape,
                                color = primaryContainer,
                                border = BorderStroke(1.5.dp, primaryColor),
                                shadowElevation = 6.dp,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Book,
                                        contentDescription = "Diary Logo",
                                        tint = primaryColor,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                        } else {
                            Surface(
                                shape = emblemShape,
                                color = primaryColor,
                                border = BorderStroke(1.5.dp, primaryContainer),
                                shadowElevation = 6.dp,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        this.rotationY = 180f
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = "Lock Logo",
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Welcome Back",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = activeFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = textColor
                    )
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = when {
                        isLockedOut -> "Too many attempts! Locked for ${lockoutTimeSeconds}s"
                        isError -> errorMessage
                        else -> "Enter your 4-digit App Lock PIN"
                    },
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = activeFontFamily,
                        fontWeight = if (isLockedOut || isError) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 13.sp,
                        color = if (isLockedOut || isError) errorColor else subtextColor
                    ),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(26.dp))

                // 4 PIN Dot Indicators
                Row(
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (i in 0 until 4) {
                        val isFilled = i < enteredPin.length
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(if (isFilled) primaryColor else Color.Transparent)
                                .border(1.5.dp, if (isFilled) primaryColor else subtextColor.copy(alpha = 0.6f), CircleShape)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(26.dp))

                // Responsive Numeric Keypad Grid with Generous Button Spacing
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val keys = listOf(
                        listOf("1", "2", "3"),
                        listOf("4", "5", "6"),
                        listOf("7", "8", "9"),
                        listOf("C", "0", "DEL")
                    )

                    for (row in keys) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(0.92f)
                        ) {
                            for (key in row) {
                                val buttonAlpha = if (isLockedOut) 0.4f else 1.0f
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(buttonSize)
                                        .alpha(buttonAlpha)
                                        .clip(CircleShape)
                                        .background(if (key == "DEL" || key == "C") surfaceColor.copy(alpha = 0.5f) else surfaceColor)
                                        .border(1.5.dp, primaryColor.copy(alpha = 0.25f), CircleShape)
                                        .clickable(enabled = !isLockedOut) {
                                            when (key) {
                                                "DEL" -> handleBackspace()
                                                "C" -> {
                                                    enteredPin = ""
                                                    isError = false
                                                }
                                                else -> handleKeyPress(key)
                                            }
                                        }
                                ) {
                                    if (key == "DEL") {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Backspace,
                                            contentDescription = "Delete",
                                            tint = subtextColor,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    } else if (key == "C") {
                                        Text(
                                            text = "C",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontFamily = activeFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 17.sp,
                                                color = errorColor
                                            )
                                        )
                                    } else {
                                        Text(
                                            text = key,
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontFamily = activeFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 20.sp,
                                                color = textColor
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Forgot PIN? Recovery Option
                TextButton(
                    onClick = { showRecoveryDialog = true }
                ) {
                    Text(
                        text = "Forgot PIN?",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = activeFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = primaryColor
                        )
                    )
                }
            }
        }
    }
}
