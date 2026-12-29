package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PlayerState
import com.example.data.formatClock
import com.example.ui.theme.BenchDividerGold
import com.example.ui.theme.CourtBorderWood
import com.example.ui.theme.CourtLineWhite
import com.example.ui.theme.CourtWoodDark
import com.example.ui.theme.CourtWoodLight
import com.example.ui.theme.JerseyBenchRed
import com.example.ui.theme.JerseyFieldGreen
import com.example.ui.theme.JerseyGkGold
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LedDotGreen
import com.example.ui.theme.TextPrimary
import kotlin.math.roundToInt

private val CourtSlotCoords = listOf(
    0.50f to 0.80f, // 0: Guarda-Redes (amarelo)
    0.50f to 0.21f, // 1: Pivô
    0.22f to 0.45f, // 2: Ala Esq
    0.78f to 0.45f, // 3: Ala Dir
    0.50f to 0.56f  // 4: Fixo
)

@Composable
fun FutsalCourt(
    players: List<PlayerState>,
    selectedSlotIdx: Int?,
    draggingSrcIdx: Int?,
    dropHoverIdx: Int?,
    onSelectCourt: (Int) -> Unit,
    onAddGoal: (Int) -> Unit,
    onSlotBoundsChanged: (Int, Rect) -> Unit,
    onDragStart: (Int, Offset) -> Unit,
    onDragBy: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
    courtColor: Color = CourtWoodLight,
    fieldJerseyColor: Color = JerseyFieldGreen,
    gkJerseyColor: Color = JerseyGkGold,
    benchJerseyColor: Color = JerseyBenchRed,
    modifier: Modifier = Modifier
) {
    val stripeAltColor = if (courtColor == CourtWoodLight) {
        CourtWoodDark
    } else {
        lerp(courtColor, Color.Black, 0.08f)
    }
    val borderColor = if (courtColor == CourtWoodLight) {
        CourtBorderWood
    } else {
        lerp(courtColor, Color.Black, 0.36f)
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(312.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(3.dp, borderColor, RoundedCornerShape(12.dp))
    ) {
        val courtWidthPx = constraints.maxWidth.toFloat()
        val courtHeightPx = constraints.maxHeight.toFloat()

        // Wood-parquet planks + tactical court lines
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stripeCount = 18
            val stripeWidth = size.width / stripeCount
            for (i in 0 until stripeCount) {
                drawRect(
                    color = if (i % 2 == 0) courtColor else stripeAltColor,
                    topLeft = Offset(i * stripeWidth, 0f),
                    size = Size(stripeWidth + 1f, size.height)
                )
            }

            // Subtle inner vignette for court depth
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.16f)),
                    center = Offset(size.width / 2f, size.height / 2f),
                    radius = size.maxDimension * 0.72f
                )
            )

            val pad = 7.dp.toPx()
            val stroke = 2.6.dp.toPx()

            // Outer boundary
            drawRect(
                color = CourtLineWhite,
                topLeft = Offset(pad, pad),
                size = Size(size.width - pad * 2, size.height - pad * 2),
                style = Stroke(width = stroke)
            )

            // Center half-circle at top
            val centerRadius = size.width * 0.135f
            drawArc(
                color = CourtLineWhite,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(size.width / 2f - centerRadius, pad - centerRadius),
                size = Size(centerRadius * 2, centerRadius * 2),
                style = Stroke(width = stroke)
            )
            // Center spot
            drawCircle(
                color = CourtLineWhite,
                radius = 4.dp.toPx(),
                center = Offset(size.width / 2f, pad)
            )

            // Penalty arc at bottom
            val penRx = size.width * 0.27f
            val penRy = size.height * 0.29f
            drawArc(
                color = CourtLineWhite,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(size.width / 2f - penRx, size.height - pad - penRy),
                size = Size(penRx * 2, penRy * 2),
                style = Stroke(width = stroke)
            )
            // 6m & 10m penalty spots
            drawCircle(
                color = CourtLineWhite,
                radius = 3.5.dp.toPx(),
                center = Offset(size.width / 2f, size.height - pad - penRy * 0.56f)
            )
            drawCircle(
                color = CourtLineWhite,
                radius = 3.dp.toPx(),
                center = Offset(size.width / 2f, size.height - pad - penRy * 1.15f)
            )

            // Goal frame
            val goalW = size.width * 0.20f
            val goalH = 10.dp.toPx()
            drawRect(
                color = Color.White,
                topLeft = Offset(size.width / 2f - goalW / 2f, size.height - pad - goalH),
                size = Size(goalW, goalH),
                style = Stroke(width = stroke)
            )
        }

        // 5 Players positioned on court
        for (idx in 0 until 5) {
            val player = players.getOrNull(idx) ?: continue
            val (fx, fy) = CourtSlotCoords[idx]
            val (jerseyColor, inkColor) = jerseyColorsForSlot(
                slotIndex = idx,
                isGr = player.isGr,
                fieldColor = fieldJerseyColor,
                gkColor = gkJerseyColor,
                benchColor = benchJerseyColor
            )
            val isSelected = selectedSlotIdx == idx
            val isDragging = draggingSrcIdx == idx
            val isHover = dropHoverIdx == idx

            val scale by animateFloatAsState(
                targetValue = when {
                    isHover -> 1.22f
                    isSelected -> 1.14f
                    else -> 1f
                },
                animationSpec = spring(dampingRatio = 0.7f, stiffness = 450f),
                label = "court_player_scale_$idx"
            )

            val centerX = (courtWidthPx * fx).roundToInt()
            val centerY = (courtHeightPx * fy).roundToInt()
            val itemW = 84.dp
            val itemH = 82.dp

            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = centerX - (itemW.toPx() / 2f).roundToInt(),
                            y = centerY - (itemH.toPx() / 2f).roundToInt()
                        )
                    }
                    .size(width = itemW, height = itemH)
                    .onGloballyPositioned { coords ->
                        onSlotBoundsChanged(idx, coords.boundsInRoot())
                    }
                    .alpha(if (isDragging) 0.30f else 1f)
                    .scale(scale)
                    .pointerInput(idx) {
                        var startRootOffset = Offset.Zero
                        detectDragGestures(
                            onDragStart = { localOffset ->
                                // Report local start relative to player slot center; parent adds boundsInRoot
                                startRootOffset = localOffset
                                onDragStart(idx, localOffset)
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                onDragBy(dragAmount)
                            },
                            onDragEnd = { onDragEnd() },
                            onDragCancel = { onDragCancel() }
                        )
                    }
                    .clickable { onSelectCourt(idx) }
                    .testTag("court_player_$idx")
                    .semantics {
                        contentDescription = "Jogador ${player.name} número ${player.num}"
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(contentAlignment = Alignment.Center) {
                        // Selection / drop-hover ring halo
                        if (isSelected || isHover) {
                            Box(
                                modifier = Modifier
                                    .size(58.dp)
                                    .clip(CircleShape)
                                    .background(
                                        (if (isHover) LedDotGreen else BenchDividerGold)
                                            .copy(alpha = 0.36f)
                                    )
                                    .border(
                                        width = 2.dp,
                                        color = if (isHover) LedDotGreen else BenchDividerGold,
                                        shape = CircleShape
                                    )
                            )
                        }

                        JerseyBadge(
                            number = player.num,
                            jerseyColor = jerseyColor,
                            textColor = inkColor,
                            width = 50.dp,
                            height = 48.dp,
                            fontSize = 17.sp
                        )

                        // Quick goal badge on sleeve (48dp touch area via offset container? Keep visual crisp)
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 12.dp, y = (-8).dp)
                                .minimumInteractiveComponentSize()
                                .clickable { onAddGoal(idx) }
                                .testTag("court_goal_btn_$idx")
                                .semantics {
                                    contentDescription = "Marcar golo para ${player.name}"
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .shadow(2.dp, CircleShape)
                                    .clip(CircleShape)
                                    .background(Color.White)
                                    .border(1.5.dp, TextPrimary, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = "⚽", fontSize = 12.sp)
                            }
                        }
                    }

                    // Time pill
                    Box(
                        modifier = Modifier
                            .offset(y = (-2).dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xD90F172A))
                            .padding(horizontal = 7.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = formatClock(player.sec),
                            color = Color.White,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }
    }
}
