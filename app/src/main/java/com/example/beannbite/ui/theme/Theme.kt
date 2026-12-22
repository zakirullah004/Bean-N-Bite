package com.example.beannbite.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = Espresso,
    onPrimary = Color.White,
    primaryContainer = Oat,
    onPrimaryContainer = Espresso,
    secondary = DeepCaramel,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF6DFC8),
    onSecondaryContainer = Color(0xFF4A2608),
    tertiary = Cherry,
    onTertiary = Color.White,
    background = Milk,
    onBackground = Color(0xFF1F1410),
    surface = Color.White,
    onSurface = Color(0xFF1F1410),
    surfaceVariant = Oat,
    onSurfaceVariant = Color(0xFF6A5A50),
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color.White,
    surfaceContainerHighest = Oat,
    outline = Color(0xFF93837A),
    outlineVariant = Color(0xFFE4D9CD),
    error = Cherry,
    onError = Color.White,
    inverseSurface = Espresso,
    inverseOnSurface = Milk,
    inversePrimary = Caramel
)

private val DarkColors = darkColorScheme(
    primary = Caramel,
    onPrimary = Color(0xFF2B1505),
    primaryContainer = DarkRaised,
    onPrimaryContainer = Color(0xFFF6DFC8),
    secondary = Caramel,
    onSecondary = Color(0xFF2B1505),
    secondaryContainer = Color(0xFF55361C),
    onSecondaryContainer = Color(0xFFF6DFC8),
    tertiary = Color(0xFFFF9D93),
    onTertiary = Color(0xFF4C0906),
    background = DarkRoast,
    onBackground = Color(0xFFF5EEE7),
    surface = DarkSurface,
    onSurface = Color(0xFFF5EEE7),
    surfaceVariant = DarkRaised,
    onSurfaceVariant = Color(0xFFC6B6AA),
    surfaceContainer = DarkSurface,
    surfaceContainerHigh = DarkRaised,
    surfaceContainerHighest = DarkRaised,
    outline = Color(0xFF93837A),
    outlineVariant = Color(0xFF43352B),
    error = Color(0xFFFF9D93),
    onError = Color(0xFF4C0906),
    inverseSurface = Color(0xFFF5EEE7),
    inverseOnSurface = DarkRoast,
    inversePrimary = DeepCaramel
)

private val CafeShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun BeannBiteTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        shapes = CafeShapes,
        content = content
    )
}
