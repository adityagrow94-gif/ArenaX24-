package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ArenaDarkColorScheme = darkColorScheme(
    primary = ArenaRed,
    onPrimary = ArenaWhite,
    primaryContainer = ArenaRedContainer,
    onPrimaryContainer = ArenaRedGlow,
    secondary = ArenaGold,
    onSecondary = ArenaBlack,
    secondaryContainer = ColorTokens.GoldContainer,
    onSecondaryContainer = ArenaGold,
    tertiary = ArenaGreen,
    onTertiary = ArenaBlack,
    background = ArenaBlack,
    onBackground = ArenaWhite,
    surface = ArenaSurface,
    onSurface = ArenaWhite,
    surfaceVariant = ArenaCard,
    onSurfaceVariant = ArenaTextSecondary,
    surfaceContainerLowest = ArenaBlack,
    surfaceContainerLow = ArenaSurface,
    surfaceContainer = ArenaCard,
    surfaceContainerHigh = ArenaCardElevated,
    outline = ArenaBorder,
    outlineVariant = ColorTokens.BorderSubtle,
    error = ArenaRedGlow,
    onError = ArenaWhite
)

private object ColorTokens {
    val GoldContainer = androidx.compose.ui.graphics.Color(0xFF332600)
    val BorderSubtle = androidx.compose.ui.graphics.Color(0xFF262626)
}

val ArenaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun ArenaX24Theme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ArenaDarkColorScheme,
        typography = ArenaTypography,
        shapes = ArenaShapes,
        content = content
    )
}
