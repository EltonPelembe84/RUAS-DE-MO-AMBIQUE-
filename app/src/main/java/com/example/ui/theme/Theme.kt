package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val RuasDarkColorScheme = darkColorScheme(
    primary = SunsetGold,
    onPrimary = ObsidianNight,
    primaryContainer = Color(0xFF452B03),
    onPrimaryContainer = WarmAmber,
    secondary = IndianOceanTeal,
    onSecondary = ObsidianNight,
    secondaryContainer = Color(0xFF0A3D37),
    onSecondaryContainer = Color(0xFF99F6E4),
    tertiary = CoralSunset,
    onTertiary = ObsidianNight,
    background = ObsidianNight,
    onBackground = CreamText,
    surface = AsphaltSurface,
    onSurface = CreamText,
    surfaceVariant = AsphaltElevated,
    onSurfaceVariant = MutedSageText,
    outline = OutlineSubtle,
    error = DangerCrimson,
    onError = Color.White
)

private val RuasShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun RuasTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = RuasDarkColorScheme,
        typography = Typography,
        shapes = RuasShapes,
        content = content
    )
}
