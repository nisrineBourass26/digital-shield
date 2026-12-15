package com.digitalshield.app.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** All the colors of the app in one place: change them here and the whole app follows. */
object Brand {
    val Navy = Color(0xFF14183A)
    val Indigo = Color(0xFF3B3FD8)
    val Violet = Color(0xFF7C4DFF)
    val Teal = Color(0xFF00A88F)
    val Orange = Color(0xFFFF8A3D)
    val Pink = Color(0xFFE91E63)
    val Sky = Color(0xFF0288D1)
    val Green = Color(0xFF2E7D32)
    val Red = Color(0xFFC62828)
    val Background = Color(0xFFF5F6FF)

    val gradient: Brush = Brush.linearGradient(listOf(Indigo, Violet))
}

private val AppColors = lightColorScheme(
    primary = Brand.Indigo,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE6E7FF),
    onPrimaryContainer = Brand.Navy,
    secondary = Brand.Teal,
    background = Brand.Background,
    onBackground = Brand.Navy,
    surface = Color.White,
    onSurface = Brand.Navy,
    surfaceVariant = Color(0xFFECEEFF),
    onSurfaceVariant = Color(0xFF5B6085),
    error = Brand.Red
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun DigitalShieldTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = AppColors, shapes = AppShapes, content = content)
}
