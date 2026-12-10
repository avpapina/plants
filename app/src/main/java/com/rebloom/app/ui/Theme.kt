package com.rebloom.app.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

val Forest = Color(0xFF124B35)
val Lime = Color(0xFFD8F687)
val Lavender = Color(0xFFEDE5FF)
val Peach = Color(0xFFFFE6CC)

private val colors =
    lightColorScheme(
        primary = Forest,
        onPrimary = Color.White,
        primaryContainer = Lime,
        onPrimaryContainer = Color(0xFF213712),
        secondary = Color(0xFF9B5222),
        onSecondary = Color.White,
        secondaryContainer = Peach,
        onSecondaryContainer = Color(0xFF70350E),
        tertiary = Color(0xFF6241A2),
        onTertiary = Color.White,
        tertiaryContainer = Lavender,
        onTertiaryContainer = Color(0xFF3B2468),
        background = Color(0xFFF3F6EE),
        onBackground = Color(0xFF14291D),
        surface = Color.White,
        onSurface = Color(0xFF14291D),
        surfaceVariant = Color(0xFFE8EFE3),
        onSurfaceVariant = Color(0xFF4F6053),
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = Color.White,
        surfaceContainer = Color(0xFFEFF4EA),
        surfaceContainerHigh = Color(0xFFE7EEE2),
        surfaceContainerHighest = Color.White,
        outline = Color(0xFF7F907E),
        outlineVariant = Color(0xFFD3DFCF),
        error = Color(0xFFB32D35),
        errorContainer = Color(0xFFFFDEE1),
        onErrorContainer = Color(0xFF861D29),
    )

private val base = Typography()
private val type =
    base.copy(
        headlineLarge = base.headlineLarge.copy(fontWeight = FontWeight.Bold),
        headlineMedium = base.headlineMedium.copy(fontWeight = FontWeight.Bold),
        headlineSmall = base.headlineSmall.copy(fontWeight = FontWeight.Bold),
        titleLarge = base.titleLarge.copy(fontWeight = FontWeight.Bold),
        titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    )

private val shapes =
    Shapes(
        extraSmall = RoundedCornerShape(8.dp),
        small = RoundedCornerShape(12.dp),
        medium = RoundedCornerShape(20.dp),
        large = RoundedCornerShape(26.dp),
        extraLarge = RoundedCornerShape(30.dp),
    )

@Composable
fun PlantDiaryTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colors, typography = type, shapes = shapes, content = content)
}
