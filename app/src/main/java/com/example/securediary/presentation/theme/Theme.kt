package com.example.securediary.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import com.example.securediary.domain.model.AppTheme
import com.example.securediary.domain.model.FontFamilyOption

private val MoonlightColorScheme = lightColorScheme(
    primary = PrimaryMoonlight,
    onPrimary = OnPrimaryMoonlight,
    primaryContainer = Color(0xFFD9E2EC),
    onPrimaryContainer = TextPrimaryMoonlight,
    secondary = TextSecondaryMoonlight,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE2E8F0),
    onSecondaryContainer = TextPrimaryMoonlight,
    tertiary = TextSecondaryMoonlight,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE2E8F0),
    onTertiaryContainer = TextPrimaryMoonlight,
    background = BackgroundMoonlight,
    surface = SurfaceMoonlight,
    onBackground = TextPrimaryMoonlight,
    onSurface = TextPrimaryMoonlight,
    surfaceVariant = Color(0xFFE2E8F0),
    onSurfaceVariant = TextSecondaryMoonlight,
    outline = MoonlightAccent,
    outlineVariant = Color(0xFFCBD5E1)
)

private val SageBotanicalColorScheme = lightColorScheme(
    primary = PrimaryBotanical,
    onPrimary = OnPrimaryBotanical,
    primaryContainer = SurfaceElevatedBotanical,
    onPrimaryContainer = TextPrimaryBotanical,
    secondary = AccentSageBotanical,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE9EDDF),
    onSecondaryContainer = TextPrimaryBotanical,
    tertiary = PrimaryBotanical,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD8DFCC),
    onTertiaryContainer = TextPrimaryBotanical,
    background = BackgroundBotanical,
    surface = SurfaceBotanical,
    onBackground = TextPrimaryBotanical,
    onSurface = TextPrimaryBotanical,
    surfaceVariant = Color(0xFFE9EDDF),
    onSurfaceVariant = TextSecondaryBotanical,
    outline = BorderBotanical,
    outlineVariant = Color(0xFFD0D7C5)
)

private val IceBlueColorScheme = lightColorScheme(
    primary = PrimaryIceBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = PrimaryIceBlue,
    secondary = TextSecondaryIceBlue,
    onSecondary = Color.White,
    secondaryContainer = SurfaceVariantIceBlue,
    onSecondaryContainer = TextPrimaryIceBlue,
    tertiary = PrimaryIceBlue,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE2E8F0),
    onTertiaryContainer = TextPrimaryIceBlue,
    background = BackgroundIceBlue,
    surface = SurfaceIceBlue,
    onBackground = TextPrimaryIceBlue,
    onSurface = TextPrimaryIceBlue,
    surfaceVariant = SurfaceVariantIceBlue,
    onSurfaceVariant = TextSecondaryIceBlue,
    outline = Color(0xFFCBD5E1),
    outlineVariant = SurfaceVariantIceBlue
)

private val ObsidianColorScheme = darkColorScheme(
    primary = PrimaryObsidian,
    onPrimary = OnPrimaryObsidian,
    primaryContainer = SurfaceElevatedObsidian,
    onPrimaryContainer = PrimaryObsidian,
    secondary = PrimaryObsidian,
    onSecondary = OnPrimaryObsidian,
    secondaryContainer = Color(0xFF161B24),
    onSecondaryContainer = TextPrimaryObsidian,
    tertiary = PrimaryObsidian,
    onTertiary = OnPrimaryObsidian,
    tertiaryContainer = Color(0xFF1E2430),
    onTertiaryContainer = TextPrimaryObsidian,
    background = BackgroundObsidian,
    surface = SurfaceObsidian,
    onBackground = TextPrimaryObsidian,
    onSurface = TextPrimaryObsidian,
    surfaceVariant = Color(0xFF161B24),
    onSurfaceVariant = TextSecondaryObsidian,
    outline = BorderObsidian,
    outlineVariant = Color(0xFF232A36),
    error = ErrorObsidian
)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryLight,
    onPrimary = OnPrimaryLight,
    primaryContainer = SurfaceVariantLight,
    onPrimaryContainer = TextPrimaryLight,
    secondary = TextSecondaryLight,
    onSecondary = Color.White,
    secondaryContainer = SurfaceVariantLight,
    onSecondaryContainer = TextPrimaryLight,
    tertiary = PrimaryLight,
    onTertiary = Color.White,
    tertiaryContainer = SurfaceVariantLight,
    onTertiaryContainer = TextPrimaryLight,
    background = BackgroundLight,
    surface = SurfaceLight,
    onBackground = TextPrimaryLight,
    onSurface = TextPrimaryLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = TextSecondaryLight,
    outline = BorderLight,
    outlineVariant = BorderLight
)

private val CreamColorScheme = lightColorScheme(
    primary = PrimaryCream,
    onPrimary = Color.White,
    primaryContainer = SurfaceVariantCream,
    onPrimaryContainer = TextPrimaryCream,
    secondary = TextSecondaryCream,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF0E6D2),
    onSecondaryContainer = TextPrimaryCream,
    tertiary = PrimaryCream,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE6D6B8),
    onTertiaryContainer = TextPrimaryCream,
    background = BackgroundCream,
    surface = SurfaceCream,
    onBackground = TextPrimaryCream,
    onSurface = TextPrimaryCream,
    surfaceVariant = SurfaceVariantCream,
    onSurfaceVariant = TextSecondaryCream,
    outline = Color(0xFFD4C2A1),
    outlineVariant = Color(0xFFE6D6B8)
)

@Composable
fun SecureDiaryTheme(
    appTheme: AppTheme = AppTheme.ICE_BLUE,
    fontFamilyOption: FontFamilyOption = FontFamilyOption.SYSTEM_DEFAULT,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val metrics = context.resources.displayMetrics
    val targetDensity = minOf(metrics.widthPixels, metrics.heightPixels) / 480f

    val colorScheme = when (appTheme) {
        AppTheme.MOONLIGHT -> MoonlightColorScheme
        AppTheme.SAGE_BOTANICAL -> SageBotanicalColorScheme
        AppTheme.ICE_BLUE -> IceBlueColorScheme
        AppTheme.OBSIDIAN_MIDNIGHT -> ObsidianColorScheme
        AppTheme.MINIMAL_LIGHT -> LightColorScheme
        AppTheme.NOTEBOOK_CREAM -> CreamColorScheme
    }

    val typography = getTypography(fontFamilyOption)

    CompositionLocalProvider(
        LocalDensity provides Density(density = targetDensity, fontScale = 1.0f)
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}
