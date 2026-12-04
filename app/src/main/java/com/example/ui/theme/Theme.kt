package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val NicoleLightColorScheme = lightColorScheme(
    primary = DeepRose,
    onPrimary = Color.White,
    primaryContainer = PastelPink,
    onPrimaryContainer = EspressoRose,
    secondary = RoseGold,
    onSecondary = Color.White,
    secondaryContainer = ChampagneGold,
    onSecondaryContainer = EspressoRose,
    tertiary = SoftGold,
    onTertiary = EspressoRose,
    background = WarmIvory,
    onBackground = EspressoRose,
    surface = CreamPaper,
    onSurface = EspressoRose,
    surfaceVariant = MarbleBase,
    onSurfaceVariant = VelvetBerry,
    outline = RoseGold,
    outlineVariant = BlushPink,
    error = ErrorRose,
    onError = Color.White
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun NicoleAdventTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = NicoleLightColorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
