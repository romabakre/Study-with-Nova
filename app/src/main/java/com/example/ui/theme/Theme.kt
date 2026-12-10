package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = PeriwinklePrimary,
    onPrimary = Color.White,
    primaryContainer = PeriwinkleSoft,
    onPrimaryContainer = PeriwinkleDark,
    secondary = MintSecondary,
    onSecondary = Color.White,
    secondaryContainer = MintSoft,
    onSecondaryContainer = MintDark,
    tertiary = CoralTertiary,
    onTertiary = Color.White,
    tertiaryContainer = CoralSoft,
    onTertiaryContainer = Color(0xFF7B1F38),
    background = PastelCloudBg,
    onBackground = InkPrimary,
    surface = PastelCardSurface,
    onSurface = InkPrimary,
    surfaceVariant = PastelLavenderTint,
    onSurfaceVariant = InkSecondary,
    outline = OutlineSoft,
    outlineVariant = Color(0xFFEDEAF9)
)

private val DarkColorScheme = darkColorScheme(
    primary = PeriwinkleLight,
    onPrimary = Color(0xFF171E66),
    primaryContainer = Color(0xFF333D99),
    onPrimaryContainer = PeriwinkleSoft,
    secondary = MintLight,
    onSecondary = Color(0xFF063D2E),
    secondaryContainer = Color(0xFF135C47),
    onSecondaryContainer = MintSoft,
    tertiary = CoralLight,
    onTertiary = Color(0xFF5E1226),
    tertiaryContainer = Color(0xFF8C2540),
    onTertiaryContainer = CoralSoft,
    background = TwilightBg,
    onBackground = Color(0xFFF3F1FF),
    surface = TwilightSurface,
    onSurface = Color(0xFFF3F1FF),
    surfaceVariant = TwilightSurfaceVar,
    onSurfaceVariant = Color(0xFFC8C4E3),
    outline = TwilightOutline,
    outlineVariant = Color(0xFF363259)
)

val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun EducationalPlaceTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
