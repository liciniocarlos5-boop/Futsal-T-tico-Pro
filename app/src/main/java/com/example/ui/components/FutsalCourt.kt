package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PlayerState
import com.example.data.TacticalFormation
import com.example.data.formatClock
import com.example.ui.theme.ActionGreen
import com.example.ui.theme.BenchDividerGold
import com.example.ui.theme.BorderLight
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.CourtBorderWood
import com.example.ui.theme.CourtLineWhite
import com.example.ui.theme.CourtWoodDark
import com.example.ui.theme.CourtWoodLight
import com.example.ui.theme.JerseyBenchRed
import com.example.ui.theme.JerseyFieldGreen
import com.example.ui.theme.JerseyGkGold
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LedDotGreen
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.roundToInt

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
    tacticalFormation: TacticalFormation = TacticalFormation.LOSANGO_1_2_1,
    customFormation1Coords: List<Pair<Float, Float>> = TacticalFormation.CUSTOM_1.coords,
    customFormation2Coords: List<Pair<Float, Float>> = TacticalFormation.CUSTOM_2.coords,
    onSelectFormation: (TacticalFormation) -> Unit = {},
    onSaveCustomFormation: (TacticalFormation, List<Pair<Float, Float>>) -> Unit = { _, _ -> },
    courtColor: Color = CourtWoodLight,
    fieldJerseyColor: Color = JerseyFieldGreen,
    gkJerseyColor: Color = JerseyGkGold,
    benchJerseyColor: Color = JerseyBenchRed,
    playerNumberFontFamily: FontFamily = JetBrainsMonoFontFamily,
    modifier: Modifier = Modifier
) {
    var showFormationDialog by remember { mutableStateOf(false) }
    var editingFormation by remember { mutableStateOf<TacticalFormation?>(null) }
    val draftCoords = remember { mutableStateListOf<Pair<Float, Float>>() }
    val anyShiftAlert = players.take(5).any { it.isShiftAlertActive }
    val shiftPulse = if (anyShiftAlert) {
        val infiniteTransition = rememberInfiniteTransition(label = "court_shift_pulse")
        val value by infiniteTransition.animateFloat(
            initialValue = 0.25f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 520),
                repeatMode = RepeatMode.Reverse
            ),
            label = "court_shift_pulse_alpha"
        )
        value
    } else {
        0f
    }

    fun savedCoordsFor(formation: TacticalFormation): List<Pair<Float, Float>> = when (formation) {
        TacticalFormation.CUSTOM_1 -> customFormation1Coords
        TacticalFormation.CUSTOM_2 -> customFormation2Coords
        else -> formation.coords
    }

    fun startEditing(formation: TacticalFormation) {
        draftCoords.clear()
        draftCoords.addAll(savedCoordsFor(formation))
        editingFormation = formation
        showFormationDialog = false
    }

    val isEditing = editingFormation != null
    val activeCoords = if (isEditing && draftCoords.size == 5) {
        draftCoords.toList()
    } else {
        savedCoordsFor(tacticalFormation)
    }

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
    val isLightCourt = courtColor.luminance() > 0.42f
    val toneShiftTarget = if (isLightCourt) Color.Black else Color.White
    val subtleBtnBg = lerp(courtColor, toneShiftTarget, 0.10f).copy(alpha = 0.78f)
    val subtleBtnBorder = lerp(courtColor, toneShiftTarget, 0.22f).copy(alpha = 0.45f)
    val subtleBtnIconTint = lerp(courtColor, toneShiftTarget, 0.55f).copy(alpha = 0.72f)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        AnimatedVisibility(visible = isEditing) {
            val target = editingFormation
            if (target != null) {
                EditFormationToolbar(
                    formation = target,
                    onReset = {
                        draftCoords.clear()
                        draftCoords.addAll(target.coords)
                    },
                    onCancel = {
                        editingFormation = null
                        draftCoords.clear()
                    },
                    onSave = {
                        onSaveCustomFormation(target, draftCoords.toList())
                        editingFormation = null
                        draftCoords.clear()
                    }
                )
            }
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(312.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(
                    width = if (isEditing) 3.dp else 3.dp,
                    color = if (isEditing) BenchDividerGold else borderColor,
                    shape = RoundedCornerShape(12.dp)
                )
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

            // 5 Players positioned on court (animated smoothly between tactical formations)
            for (idx in 0 until 5) {
                val player = players.getOrNull(idx) ?: continue
                val (targetFx, targetFy) = activeCoords.getOrElse(idx) { 0.50f to 0.50f }
                val animFx by animateFloatAsState(
                    targetValue = targetFx,
                    animationSpec = spring(dampingRatio = 0.78f, stiffness = 260f),
                    label = "court_player_fx_$idx"
                )
                val animFy by animateFloatAsState(
                    targetValue = targetFy,
                    animationSpec = spring(dampingRatio = 0.78f, stiffness = 260f),
                    label = "court_player_fy_$idx"
                )
                val fx = if (isEditing) targetFx else animFx
                val fy = if (isEditing) targetFy else animFy

                val (jerseyColor, inkColor) = jerseyColorsForSlot(
                    slotIndex = idx,
                    isGr = player.isGr,
                    fieldColor = fieldJerseyColor,
                    gkColor = gkJerseyColor,
                    benchColor = benchJerseyColor
                )
                val isSelected = !isEditing && selectedSlotIdx == idx
                val isDragging = !isEditing && draggingSrcIdx == idx
                val isHover = !isEditing && dropHoverIdx == idx

                val scale by animateFloatAsState(
                    targetValue = when {
                        isEditing -> 1.04f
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
                            if (!isEditing) onSlotBoundsChanged(idx, coords.boundsInRoot())
                        }
                        .alpha(if (isDragging) 0.30f else 1f)
                        .scale(scale)
                        .pointerInput(idx, isEditing, courtWidthPx, courtHeightPx) {
                            detectDragGestures(
                                onDragStart = { localOffset ->
                                    if (!isEditing) onDragStart(idx, localOffset)
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    if (isEditing) {
                                        if (idx in draftCoords.indices && courtWidthPx > 0f && courtHeightPx > 0f) {
                                            val cur = draftCoords[idx]
                                            val nextX = (cur.first + dragAmount.x / courtWidthPx).coerceIn(0.12f, 0.88f)
                                            val nextY = (cur.second + dragAmount.y / courtHeightPx).coerceIn(0.14f, 0.86f)
                                            draftCoords[idx] = nextX to nextY
                                        }
                                    } else {
                                        onDragBy(dragAmount)
                                    }
                                },
                                onDragEnd = { if (!isEditing) onDragEnd() },
                                onDragCancel = { if (!isEditing) onDragCancel() }
                            )
                        }
                        .then(
                            if (!isEditing) Modifier.clickable { onSelectCourt(idx) } else Modifier
                        )
                        .testTag("court_player_$idx")
                        .semantics {
                            contentDescription = if (isEditing) {
                                "Arrastar posição de ${player.name} número ${player.num}"
                            } else {
                                "Jogador ${player.name} número ${player.num}, ${tacticalFormation.roleLabel(idx)}"
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(contentAlignment = Alignment.Center) {
                            val shiftAlert = !isEditing && player.isShiftAlertActive

                            // Luminous pulsing alert glow when player hits continuous shift limit
                            if (shiftAlert) {
                                Box(
                                    modifier = Modifier
                                        .size(66.dp)
                                        .clip(CircleShape)
                                        .background(
                                            lerp(Color(0xFFFF3B30), Color(0xFFFFB020), 1f - shiftPulse)
                                                .copy(alpha = 0.28f + 0.34f * shiftPulse)
                                        )
                                        .border(
                                            width = 2.8.dp,
                                            color = lerp(Color(0xFFFF9500), Color(0xFFFF2D20), shiftPulse)
                                                .copy(alpha = 0.55f + 0.45f * shiftPulse),
                                            shape = CircleShape
                                        )
                                )
                            }

                            // Selection / drop-hover / edit-mode ring halo
                            if (isSelected || isHover || isEditing) {
                                Box(
                                    modifier = Modifier
                                        .size(58.dp)
                                        .clip(CircleShape)
                                        .background(
                                            (if (isHover) LedDotGreen else BenchDividerGold)
                                                .copy(alpha = if (isEditing) 0.24f else 0.36f)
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
                                fontSize = 17.sp,
                                numberFontFamily = playerNumberFontFamily
                            )

                            // Flashing luminous beacon dot at top-left when shift limit reached
                            if (shiftAlert) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .offset(x = (-6).dp, y = (-2).dp)
                                        .size(13.dp)
                                        .shadow(4.dp, CircleShape)
                                        .clip(CircleShape)
                                        .background(lerp(Color(0xFFFFB020), Color(0xFFFF2D20), shiftPulse))
                                        .border(1.5.dp, Color.White, CircleShape)
                                        .testTag("court_shift_alert_$idx")
                                )
                            }

                            // Quick goal badge on sleeve (hidden while positioning custom formation)
                            if (!isEditing) {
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
                        }

                        // Time pill (or luminous alert / position badge)
                        val shiftAlertPill = !isEditing && player.isShiftAlertActive
                        Box(
                            modifier = Modifier
                                .offset(y = (-2).dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    when {
                                        isEditing -> BenchDividerGold
                                        shiftAlertPill -> lerp(Color(0xFFDC2626), Color(0xFFF59E0B), 1f - shiftPulse)
                                        else -> Color(0xD90F172A)
                                    }
                                )
                                .then(
                                    if (shiftAlertPill) Modifier.border(1.dp, Color.White.copy(alpha = 0.75f), RoundedCornerShape(8.dp))
                                    else Modifier
                                )
                                .padding(horizontal = 7.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = when {
                                    isEditing -> if (idx == 0) "GR" else "#${player.num}"
                                    shiftAlertPill -> "⏱ ${formatClock(player.stintSec)}"
                                    else -> formatClock(player.sec)
                                },
                                color = if (isEditing) TextPrimary else Color.White,
                                fontFamily = playerNumberFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }

            // Subtle tactical systems toggle button in the top-left corner of the court
            if (!isEditing) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 6.dp, top = 6.dp)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { showFormationDialog = true }
                        .testTag("court_formation_btn")
                        .semantics {
                            contentDescription = "Sistema tático atual: ${tacticalFormation.code} ${tacticalFormation.label}. Tocar para mudar"
                        },
                    contentAlignment = Alignment.TopStart
                ) {
                    Box(
                        modifier = Modifier
                            .padding(start = 6.dp, top = 6.dp)
                            .size(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(subtleBtnBg)
                            .border(0.8.dp, subtleBtnBorder, RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        TacticalNodesIcon(
                            tint = subtleBtnIconTint,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }

    if (showFormationDialog) {
        TacticalFormationDialog(
            currentFormation = tacticalFormation,
            customFormation1Coords = customFormation1Coords,
            customFormation2Coords = customFormation2Coords,
            courtColor = courtColor,
            fieldJerseyColor = fieldJerseyColor,
            gkJerseyColor = gkJerseyColor,
            onSelect = { formation ->
                showFormationDialog = false
                onSelectFormation(formation)
            },
            onEditCustom = { formation ->
                startEditing(formation)
            },
            onDismiss = { showFormationDialog = false }
        )
    }
}

@Composable
private fun EditFormationToolbar(
    formation: TacticalFormation,
    onReset: () -> Unit,
    onCancel: () -> Unit,
    onSave: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF0F172A))
            .border(1.5.dp, BenchDividerGold, RoundedCornerShape(10.dp))
            .padding(start = 10.dp, end = 4.dp, top = 2.dp, bottom = 2.dp)
            .testTag("formation_edit_toolbar"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Ajustar ${formation.label}",
                color = BenchDividerGold,
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.sp,
                maxLines = 1
            )
            Text(
                text = "Arrasta os 5 atletas na quadra",
                color = Color(0xFFCBD5E1),
                fontSize = 10.sp,
                maxLines = 1
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onReset() }
                    .testTag("formation_edit_reset_btn")
                    .semantics { contentDescription = "Repor posições originais" },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.RestartAlt,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(19.dp)
                )
            }
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onCancel() }
                    .testTag("formation_edit_cancel_btn")
                    .semantics { contentDescription = "Cancelar ajuste" },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = null,
                    tint = Color(0xFF94A3B8),
                    modifier = Modifier.size(19.dp)
                )
            }
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(8.dp))
                    .background(ActionGreen)
                    .clickable { onSave() }
                    .padding(horizontal = 10.dp, vertical = 8.dp)
                    .testTag("formation_edit_save_btn")
                    .semantics { contentDescription = "Guardar posições personalizadas" },
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "Guardar",
                        color = Color.White,
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun TacticalNodesIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val stroke = 1.35.dp.toPx()
        val r = 2.05.dp.toPx()
        val top = Offset(size.width * 0.50f, size.height * 0.19f)
        val left = Offset(size.width * 0.19f, size.height * 0.50f)
        val right = Offset(size.width * 0.81f, size.height * 0.50f)
        val bottom = Offset(size.width * 0.50f, size.height * 0.81f)

        drawLine(color = tint.copy(alpha = tint.alpha * 0.72f), start = top, end = left, strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(color = tint.copy(alpha = tint.alpha * 0.72f), start = top, end = right, strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(color = tint.copy(alpha = tint.alpha * 0.72f), start = left, end = bottom, strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(color = tint.copy(alpha = tint.alpha * 0.72f), start = right, end = bottom, strokeWidth = stroke, cap = StrokeCap.Round)

        drawCircle(color = tint, radius = r, center = top)
        drawCircle(color = tint, radius = r, center = left)
        drawCircle(color = tint, radius = r, center = right)
        drawCircle(color = tint, radius = r, center = bottom)
    }
}

@Composable
private fun TacticalFormationDialog(
    currentFormation: TacticalFormation,
    customFormation1Coords: List<Pair<Float, Float>>,
    customFormation2Coords: List<Pair<Float, Float>>,
    courtColor: Color,
    fieldJerseyColor: Color,
    gkJerseyColor: Color,
    onSelect: (TacticalFormation) -> Unit,
    onEditCustom: (TacticalFormation) -> Unit,
    onDismiss: () -> Unit
) {
    val presetFormations = TacticalFormation.presets
    val customFormations = TacticalFormation.customSlots

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Sistemas Táticos",
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Text(
                    text = "Escolhe um sistema ou ajusta os 2 espaços personalizados.",
                    fontSize = 11.5.sp,
                    color = TextMuted
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                presetFormations.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { formation ->
                            TacticalFormationCard(
                                formation = formation,
                                coords = formation.coords,
                                selected = formation == currentFormation,
                                courtColor = courtColor,
                                fieldJerseyColor = fieldJerseyColor,
                                gkJerseyColor = gkJerseyColor,
                                onClick = { onSelect(formation) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (rowItems.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 2.dp),
                    thickness = 1.dp,
                    color = BorderLight
                )

                Text(
                    text = "PERSONALIZADOS",
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.5.sp,
                    color = TextSecondary,
                    letterSpacing = 0.5.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    customFormations.forEach { formation ->
                        val coords = if (formation == TacticalFormation.CUSTOM_1) {
                            customFormation1Coords
                        } else {
                            customFormation2Coords
                        }
                        TacticalFormationCard(
                            formation = formation,
                            coords = coords,
                            selected = formation == currentFormation,
                            courtColor = courtColor,
                            fieldJerseyColor = fieldJerseyColor,
                            gkJerseyColor = gkJerseyColor,
                            onClick = { onSelect(formation) },
                            onEditClick = { onEditCustom(formation) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Fechar", fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun TacticalFormationCard(
    formation: TacticalFormation,
    coords: List<Pair<Float, Float>>,
    selected: Boolean,
    courtColor: Color,
    fieldJerseyColor: Color,
    gkJerseyColor: Color,
    onClick: () -> Unit,
    onEditClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val bgColor = if (selected) primary.copy(alpha = 0.12f) else SurfaceSubtle
    val borderColor = if (selected) primary else BorderSlate
    val borderWidth = if (selected) 2.dp else 1.dp

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .border(borderWidth, borderColor, RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(5.dp)
            .testTag("formation_option_${formation.name.lowercase()}")
            .semantics {
                contentDescription = "Sistema ${formation.code} ${formation.label}"
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        MiniFormationPreview(
            formation = formation,
            coords = coords,
            courtColor = courtColor,
            fieldJerseyColor = fieldJerseyColor,
            gkJerseyColor = gkJerseyColor,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        )
        Text(
            text = if (formation.isCustom) formation.label else formation.code,
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 12.sp,
            color = if (selected) primary else TextPrimary,
            maxLines = 1
        )
        if (!formation.isCustom) {
            Text(
                text = formation.label,
                fontSize = 9.5.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) primary else TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        } else if (onEditClick != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(6.dp))
                    .background(primary.copy(alpha = 0.12f))
                    .border(0.8.dp, primary.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                    .clickable { onEditClick() }
                    .padding(horizontal = 6.dp, vertical = 4.dp)
                    .testTag("formation_edit_${formation.name.lowercase()}")
                    .semantics {
                        contentDescription = "Ajustar posições de ${formation.label} na quadra"
                    },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = null,
                    tint = primary,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = "Ajustar",
                    color = primary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun MiniFormationPreview(
    formation: TacticalFormation,
    coords: List<Pair<Float, Float>>,
    courtColor: Color,
    fieldJerseyColor: Color,
    gkJerseyColor: Color,
    modifier: Modifier = Modifier
) {
    val miniBorder = lerp(courtColor, Color.Black, 0.30f)
    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .border(1.dp, miniBorder, RoundedCornerShape(6.dp))
    ) {
        drawRect(color = courtColor)
        val pad = 3.dp.toPx()
        val lineStroke = 1.dp.toPx()

        // Outer boundary + center arc + penalty arc
        drawRect(
            color = CourtLineWhite.copy(alpha = 0.75f),
            topLeft = Offset(pad, pad),
            size = Size(size.width - pad * 2, size.height - pad * 2),
            style = Stroke(width = lineStroke)
        )
        val centerR = size.width * 0.14f
        drawArc(
            color = CourtLineWhite.copy(alpha = 0.75f),
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(size.width / 2f - centerR, pad - centerR),
            size = Size(centerR * 2, centerR * 2),
            style = Stroke(width = lineStroke)
        )
        val penRx = size.width * 0.27f
        val penRy = size.height * 0.28f
        drawArc(
            color = CourtLineWhite.copy(alpha = 0.75f),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(size.width / 2f - penRx, size.height - pad - penRy),
            size = Size(penRx * 2, penRy * 2),
            style = Stroke(width = lineStroke)
        )

        // Tactical connector lines between outfield nodes
        formation.links.forEach { (a, b) ->
            val pa = coords.getOrNull(a) ?: return@forEach
            val pb = coords.getOrNull(b) ?: return@forEach
            drawLine(
                color = Color.White.copy(alpha = 0.78f),
                start = Offset(size.width * pa.first, size.height * pa.second),
                end = Offset(size.width * pb.first, size.height * pb.second),
                strokeWidth = 1.1.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        // 5 player dots
        coords.forEachIndexed { idx, (fx, fy) ->
            val c = Offset(size.width * fx, size.height * fy)
            val fill = if (idx == 0) gkJerseyColor else fieldJerseyColor
            drawCircle(color = Color.Black.copy(alpha = 0.25f), radius = 4.2.dp.toPx(), center = c)
            drawCircle(color = Color.White, radius = 3.8.dp.toPx(), center = c)
            drawCircle(color = fill, radius = 2.9.dp.toPx(), center = c)
        }
    }
}


