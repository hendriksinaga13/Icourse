package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = SkyBluePrimary,
    onPrimary = Color.White,
    primaryContainer = SkyBlueContainer,
    onPrimaryContainer = OnSkyBlueContainer,
    secondary = CoralOrangeSecondary,
    onSecondary = Color.White,
    secondaryContainer = CoralOrangeContainer,
    onSecondaryContainer = OnCoralOrangeContainer,
    tertiary = SunnyGoldTertiary,
    onTertiary = OnSunnyGoldContainer,
    tertiaryContainer = SunnyGoldContainer,
    onTertiaryContainer = OnSunnyGoldContainer,
    background = WarmCreamBackground,
    onBackground = DeepNavyInk,
    surface = CrispSurface,
    onSurface = DeepNavyInk,
    surfaceVariant = SoftSkySurfaceVariant,
    onSurfaceVariant = SlateSecondaryText,
    outline = SoftBorderOutline,
    error = DangerRed,
    onError = Color.White,
    errorContainer = DangerRedContainer,
    onErrorContainer = DangerRed
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkSkyPrimary,
    onPrimary = OnSkyBlueContainer,
    primaryContainer = SkyBlueDark,
    onPrimaryContainer = Color.White,
    secondary = CoralOrangeSecondary,
    onSecondary = Color.White,
    secondaryContainer = OnCoralOrangeContainer,
    onSecondaryContainer = CoralOrangeContainer,
    tertiary = SunnyGoldTertiary,
    onTertiary = OnSunnyGoldContainer,
    tertiaryContainer = OnSunnyGoldContainer,
    onTertiaryContainer = SunnyGoldContainer,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFB7C7DF),
    outline = Color(0xFF334B6E),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A)
)

val IcourseShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun IcourseTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = IcourseTypography,
        shapes = IcourseShapes,
        content = content
    )
}
