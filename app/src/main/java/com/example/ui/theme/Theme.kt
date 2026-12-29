package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp

val FutsalShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun FutsalTaticoTheme(
    primaryColor: Color = DefaultPrimaryBlue,
    backgroundColor: Color = DefaultBackgroundSlate,
    content: @Composable () -> Unit
) {
    val onPrimaryColor = if (primaryColor.luminance() > 0.5f) Color(0xFF0F172A) else Color.White
    val onBgColor = if (backgroundColor.luminance() > 0.45f) TextPrimary else Color(0xFFF8FAFC)

    val colorScheme = lightColorScheme(
        primary = primaryColor,
        onPrimary = onPrimaryColor,
        primaryContainer = primaryColor.copy(alpha = 0.14f),
        onPrimaryContainer = primaryColor,
        secondary = ActionGreen,
        onSecondary = Color.White,
        error = ActionRed,
        onError = Color.White,
        background = backgroundColor,
        onBackground = onBgColor,
        surface = SurfaceWhite,
        onSurface = TextPrimary,
        surfaceVariant = SurfaceSubtle,
        onSurfaceVariant = TextSecondary,
        outline = BorderSlate,
        outlineVariant = BorderLight,
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = FutsalTypography,
        shapes = FutsalShapes,
        content = content
    )
}
