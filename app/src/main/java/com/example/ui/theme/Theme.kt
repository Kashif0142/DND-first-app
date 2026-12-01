package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LoreforgeDarkColorScheme = darkColorScheme(
    primary = BurnishedGold,
    onPrimary = BurnishedGoldDark,
    primaryContainer = Color(0xFF473510),
    onPrimaryContainer = Color(0xFFFFE5AE),
    secondary = ArcaneViolet,
    onSecondary = Color(0xFF1F1147),
    secondaryContainer = ArcaneVioletContainer,
    onSecondaryContainer = Color(0xFFE7DDFF),
    tertiary = EmeraldHeal,
    onTertiary = Color(0xFF062E1C),
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = Color(0xFFA7F3D0),
    error = CrimsonDice,
    onError = Color(0xFF3E0B10),
    errorContainer = CrimsonContainer,
    onErrorContainer = Color(0xFFFFDADA),
    background = ObsidianBg,
    onBackground = ParchmentLight,
    surface = ObsidianSurface,
    onSurface = ParchmentLight,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = ParchmentMuted,
    surfaceContainerHigh = ObsidianCardHigh,
    outline = OutlineObsidian
)

private val LoreforgeLightColorScheme = lightColorScheme(
    primary = RoyalCrimson,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDAD9),
    onPrimaryContainer = Color(0xFF410006),
    secondary = DeepArcane,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE9DDFF),
    onSecondaryContainer = Color(0xFF1C0062),
    tertiary = DeepGold,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFE5B4),
    onTertiaryContainer = Color(0xFF2D1C00),
    error = Color(0xFFB3261E),
    onError = Color.White,
    background = ParchmentBg,
    onBackground = InkDark,
    surface = ParchmentSurface,
    onSurface = InkDark,
    surfaceVariant = ParchmentSurfaceVariant,
    onSurfaceVariant = InkMuted,
    outline = OutlineParchment
)

private val LoreforgeShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun LoreforgeTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) LoreforgeDarkColorScheme else LoreforgeLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = LoreforgeTypography,
        shapes = LoreforgeShapes,
        content = content
    )
}
