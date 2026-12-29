package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.JerseyBenchGkCoral
import com.example.ui.theme.JerseyBenchRed
import com.example.ui.theme.JerseyFieldGreen
import com.example.ui.theme.JerseyGkGold
import com.example.ui.theme.JerseyInkDark
import com.example.ui.theme.JerseyInkLight
import com.example.ui.theme.SpaceGroteskFontFamily

import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance

/**
 * Returns (jerseyFill, numberInk) using customizable kit colors with automatic contrast ink:
 * - Slot 0 (Starting GK): gkColor
 * - Slots 1..4 (Starting Field): fieldColor
 * - Bench GK (slot >= 5 && isGr): harmonious lighter tint of benchColor
 * - Bench Field (slot >= 5 && !isGr): benchColor
 */
fun jerseyColorsForSlot(
    slotIndex: Int,
    isGr: Boolean,
    fieldColor: Color = JerseyFieldGreen,
    gkColor: Color = JerseyGkGold,
    benchColor: Color = JerseyBenchRed
): Pair<Color, Color> {
    val fill = when {
        slotIndex == 0 -> gkColor
        slotIndex < 5 -> fieldColor
        isGr -> if (benchColor == JerseyBenchRed) JerseyBenchGkCoral else lerp(benchColor, Color.White, 0.36f)
        else -> benchColor
    }
    val ink = if (fill.luminance() > 0.45f) JerseyInkDark else JerseyInkLight
    return fill to ink
}

@Composable
fun JerseyBadge(
    number: String,
    jerseyColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
    width: Dp = 48.dp,
    height: Dp = 46.dp,
    fontSize: TextUnit = 16.sp,
    numberFontFamily: FontFamily = SpaceGroteskFontFamily
) {
    Box(
        modifier = modifier.size(width = width, height = height),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val sx = size.width / 64f
            val sy = size.height / 60f

            // Subtle drop shadow
            val shadowPath = Path().apply {
                moveTo(18f * sx, 8f * sy)
                lineTo(26f * sx, 4f * sy)
                lineTo(38f * sx, 4f * sy)
                lineTo(46f * sx, 8f * sy)
                lineTo(60f * sx, 18f * sy)
                lineTo(54f * sx, 29f * sy)
                lineTo(46f * sx, 24f * sy)
                lineTo(46f * sx, 58f * sy)
                lineTo(18f * sx, 58f * sy)
                lineTo(18f * sx, 24f * sy)
                lineTo(10f * sx, 29f * sy)
                lineTo(4f * sx, 18f * sy)
                close()
            }
            drawPath(path = shadowPath, color = Color.Black.copy(alpha = 0.30f))

            // Main jersey silhouette
            val bodyPath = Path().apply {
                moveTo(18f * sx, 6f * sy)
                lineTo(26f * sx, 2f * sy)
                lineTo(38f * sx, 2f * sy)
                lineTo(46f * sx, 6f * sy)
                lineTo(60f * sx, 16f * sy)
                lineTo(54f * sx, 27f * sy)
                lineTo(46f * sx, 22f * sy)
                lineTo(46f * sx, 56f * sy)
                lineTo(18f * sx, 56f * sy)
                lineTo(18f * sx, 22f * sy)
                lineTo(10f * sx, 27f * sy)
                lineTo(4f * sx, 16f * sy)
                close()
            }
            drawPath(path = bodyPath, color = jerseyColor)
            drawPath(
                path = bodyPath,
                color = JerseyInkDark,
                style = Stroke(
                    width = 2.4f * minOf(sx, sy),
                    join = StrokeJoin.Round,
                    cap = StrokeCap.Round
                )
            )

            // Collar arc
            val collarPath = Path().apply {
                moveTo(26f * sx, 2f * sy)
                quadraticTo(32f * sx, 11f * sy, 38f * sx, 2f * sy)
            }
            drawPath(
                path = collarPath,
                color = JerseyInkDark,
                style = Stroke(width = 2.1f * minOf(sx, sy), cap = StrokeCap.Round)
            )

            // Subtle jersey sheen highlight on top shoulder
            drawLine(
                color = Color.White.copy(alpha = 0.22f),
                start = Offset(20f * sx, 9f * sy),
                end = Offset(44f * sx, 9f * sy),
                strokeWidth = 2f * sy,
                cap = StrokeCap.Round
            )
        }

        val displayNum = number.ifBlank { "-" }
        Text(
            text = displayNum,
            color = textColor,
            fontFamily = numberFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = if (displayNum.length >= 3) fontSize * 0.78f else fontSize,
            maxLines = 1
        )
    }
}
