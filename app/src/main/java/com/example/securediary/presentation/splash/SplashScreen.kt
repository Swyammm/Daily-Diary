package com.example.securediary.presentation.splash

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.securediary.domain.model.FontFamilyOption
import com.example.securediary.presentation.theme.getFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar
import kotlin.math.roundToInt

private val dailyQuotes = listOf(
    "Every day is a new page in your story. Make it memorable." to "Daily Diary",
    "Write it on your heart that every day is the best day in the year." to "Ralph Waldo Emerson",
    "Your life is your story, and the adventure ahead of you is the journey to fulfill your purpose." to "Kerry Washington",
    "Keeping a diary is an act of quiet reflection and self-growth." to "Daily Diary",
    "The secret of getting ahead is getting started." to "Mark Twain",
    "What you do today can improve all your tomorrows." to "Ralph Marston",
    "Collect moments, not things. Cherish every written line." to "Daily Diary",
    "Small daily improvements over time lead to stunning results." to "Robin Sharma",
    "Silence is where inspiration grows, and the diary is where it lives." to "Daily Diary",
    "Today is a clean canvas. Paint it with your thoughts." to "Daily Diary",
    "In the journal I do not just express myself, I discover myself." to "Susan Sontag",
    "Memories are timeless treasures of the heart." to "Daily Diary",
    "Your words today are the treasures of your tomorrow." to "Daily Diary"
)

@Composable
fun SplashScreen(
    fontFamilyOption: FontFamilyOption = FontFamilyOption.SYSTEM_DEFAULT,
    onNavigateNext: () -> Unit
) {
    val activeFontFamily = getFontFamily(fontFamilyOption)

    var showQuote by remember { mutableStateOf(false) }

    val coinOffsetX = remember { Animatable(130f) }
    val rotationY = remember { Animatable(0f) }
    val logoScale = remember { Animatable(0.2f) }

    val revealedLettersCount = remember { Animatable(0f) }
    val titleShineProgress = remember { Animatable(0f) }
    val quoteShineProgress = remember { Animatable(0f) }

    val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
    val (todayQuote, quoteAuthor) = dailyQuotes[dayOfYear % dailyQuotes.size]
    val density = LocalDensity.current.density
    val emblemShape = RoundedCornerShape(18.dp)

    val fullTitleText = "Daily Diary"

    // Master Motion Sequence
    LaunchedEffect(Unit) {
        // Step 1: Scale logo and glide coin horizontally while spinning 360° on Y-axis
        launch {
            logoScale.animateTo(
                targetValue = 1.0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            rotationY.animateTo(
                targetValue = 360f,
                animationSpec = tween(durationMillis = 1400, easing = FastOutSlowInEasing)
            )
        }
        launch {
            coinOffsetX.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing)
            )
        }

        // Step 2: Reveal letters one-by-one next to logo as coin moves!
        delay(200)
        launch {
            revealedLettersCount.animateTo(
                targetValue = fullTitleText.length.toFloat(),
                animationSpec = tween(durationMillis = 1100, easing = FastOutSlowInEasing)
            )
        }

        // Step 3: Animate 45-degree diagonal light sweep shine across Title "Daily Diary"!
        delay(400)
        titleShineProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1300, easing = LinearEasing)
        )

        // Step 4: Reveal & animate diagonal light sweep shine across Quote!
        delay(150)
        showQuote = true
        quoteShineProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1800, easing = LinearEasing)
        )

        delay(350)
        onNavigateNext()
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val backgroundColor = MaterialTheme.colorScheme.background
    val textColor = MaterialTheme.colorScheme.onBackground
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer

    // Ambient breathing aura
    val infiniteTransition = rememberInfiniteTransition(label = "CoinLogoGlow")
    val pulseAuraScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "AuraScale"
    )
    val pulseAuraAlpha by infiniteTransition.animateFloat(
        initialValue = 0.15f,
        targetValue = 0.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "AuraAlpha"
    )

    // 1. Compute Left-to-Right 45-Degree Diagonal Cross-Side Shine Gradient Offset ONLY for Title "Daily Diary"
    val titleSweepOffset = (titleShineProgress.value * 1200f) - 250f
    val titleShineBrush = Brush.linearGradient(
        colors = listOf(
            textColor,
            textColor,
            primaryColor,
            Color.White,                        // Crisp diagonal shimmer beam core!
            primaryColor,
            textColor,
            textColor
        ),
        start = Offset(titleSweepOffset, titleSweepOffset * 0.35f),
        end = Offset(titleSweepOffset + 240f, (titleSweepOffset + 240f) * 0.35f + 100f)
    )

    // 2. Compute Left-to-Right 45-Degree Diagonal Cross-Side Shine Gradient Offset ONLY for Quote Text
    val quoteSweepOffset = (quoteShineProgress.value * 1400f) - 300f
    val quoteBeamWidth = 280f
    val quoteShineBrush = Brush.linearGradient(
        colors = listOf(
            textColor.copy(alpha = 0.85f),
            textColor.copy(alpha = 0.85f),
            primaryColor.copy(alpha = 0.9f),
            Color.White,                        // Crisp diagonal shimmer beam core!
            primaryColor.copy(alpha = 0.9f),
            textColor.copy(alpha = 0.85f),
            textColor.copy(alpha = 0.85f)
        ),
        start = Offset(quoteSweepOffset, quoteSweepOffset * 0.35f),
        end = Offset(quoteSweepOffset + quoteBeamWidth, (quoteSweepOffset + quoteBeamWidth) * 0.35f + 120f)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        primaryColor.copy(alpha = 0.10f),
                        backgroundColor,
                        backgroundColor
                    )
                )
            )
            .systemBarsPadding()
            .clickable { onNavigateNext() }
            .padding(horizontal = 24.dp, vertical = 28.dp)
    ) {
        // Center Section: Minimal Logo NEXT TO Title "Daily Diary"
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
        ) {
            // 1. 3D Two-Sided Coin Logo moving horizontally (Compact & Sleek)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(68.dp)
                    .offset { IntOffset(coinOffsetX.value.roundToInt(), 0) }
            ) {
                // Outer Breathing Glow Aura
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .scale(pulseAuraScale)
                        .alpha(pulseAuraAlpha)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    primaryColor.copy(alpha = 0.45f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                // 3D Two-Sided Squircle Emblem
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .scale(logoScale.value)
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
                            border = BorderStroke(1.5.dp, Brush.sweepGradient(listOf(primaryColor, primaryContainer, primaryColor))),
                            shadowElevation = 8.dp,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Book,
                                    contentDescription = "Daily Diary Logo",
                                    tint = primaryColor,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    } else {
                        Surface(
                            shape = emblemShape,
                            color = primaryColor,
                            border = BorderStroke(1.5.dp, Brush.sweepGradient(listOf(primaryContainer, primaryColor, primaryContainer))),
                            shadowElevation = 8.dp,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    this.rotationY = 180f
                                }
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Vault Lock",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // 2. Title "Daily Diary" NEXT TO LOGO with Minimal 24sp Font
            val currentRevealedCount = revealedLettersCount.value.roundToInt().coerceIn(0, fullTitleText.length)
            val visibleTitlePart = fullTitleText.take(currentRevealedCount)

            Text(
                text = visibleTitlePart,
                style = TextStyle(
                    fontFamily = activeFontFamily,
                    brush = titleShineBrush,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 24.sp,
                    letterSpacing = 0.6.sp,
                    textAlign = TextAlign.Start
                ),
                textAlign = TextAlign.Start
            )
        }

        // Bottom Section: Centered Quote with Generous Bottom Spacing
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 32.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedVisibility(
                visible = showQuote,
                enter = fadeIn(animationSpec = tween(600)) + slideInVertically(
                    initialOffsetY = { 40 },
                    animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy)
                )
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Text(
                        text = "QUOTE OF THE DAY",
                        style = TextStyle(
                            fontFamily = activeFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = primaryColor,
                            letterSpacing = 1.4.sp
                        ),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "“$todayQuote”",
                        style = TextStyle(
                            fontFamily = activeFontFamily,
                            brush = quoteShineBrush,
                            fontWeight = FontWeight.Medium,
                            fontStyle = FontStyle.Italic,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            textAlign = TextAlign.Center
                        ),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "— $quoteAuthor",
                        style = TextStyle(
                            fontFamily = activeFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            color = primaryColor.copy(alpha = 0.85f),
                            textAlign = TextAlign.Center
                        ),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
