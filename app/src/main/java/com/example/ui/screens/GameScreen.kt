package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DragIndicator
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Undo
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.data.FutsalUiState
import com.example.data.PlayerState
import com.example.data.TacticalFormation
import com.example.data.formatClock
import com.example.ui.components.FutsalCourt
import com.example.ui.components.JerseyBadge
import com.example.ui.components.ScoreboardPanel
import com.example.ui.components.jerseyColorsForSlot
import com.example.ui.theme.ActionBlue
import com.example.ui.theme.ActionGreen
import com.example.ui.theme.ActionRed
import com.example.ui.theme.ActionSlate
import com.example.ui.theme.BenchDividerGold
import com.example.ui.theme.BorderLight
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.CardRedAccent
import com.example.ui.theme.CardRedBg
import com.example.ui.theme.CardYellowAccent
import com.example.ui.theme.CardYellowBg
import com.example.ui.theme.DropHoverBlueBg
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.toFontFamily
import com.example.ui.theme.zebraRowTones
import com.example.util.ReportGenerator
import kotlinx.coroutines.delay
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun GameScreen(
    state: FutsalUiState,
    onHomeNameChange: (String) -> Unit,
    onAwayNameChange: (String) -> Unit,
    onSetPlayingAway: (Boolean) -> Unit,
    onScoreChange: (Boolean, Int) -> Unit,
    onCycleFoul: (Boolean) -> Unit,
    onTogglePeriod: () -> Unit,
    onSetPeriod: (Int) -> Unit = { onTogglePeriod() },
    onStartClock: () -> Unit,
    onPauseClock: () -> Unit,
    onResetClock: () -> Unit,
    onSelectCourt: (Int) -> Unit,
    onTapBench: (Int) -> Unit,
    onSwapSlots: (Int, Int) -> Unit,
    onAddGoal: (Int) -> Unit,
    onToggleCard: (Int, Boolean) -> Unit,
    onNewGame: () -> Unit,
    onOpenOfficialSheet: () -> Unit,
    onUndoLastGoal: () -> Unit,
    onSelectFormation: (TacticalFormation) -> Unit = {},
    onSaveCustomFormation: (TacticalFormation, List<Pair<Float, Float>>) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val listState = rememberLazyListState()
    val sbTextFont = state.scoreboardTextFont.toFontFamily()
    val sbNumFont = state.scoreboardNumberFont.toFontFamily()
    val plTextFont = state.playerTextFont.toFontFamily()
    val plNumFont = state.playerNumberFont.toFontFamily()

    var showNewGameDialog by remember { mutableStateOf(false) }

    // Cross-region drag-and-drop state
    val slotBounds = remember { mutableStateMapOf<Int, Rect>() }
    var rootOrigin by remember { mutableStateOf(Offset.Zero) }
    var rootHeightPx by remember { mutableStateOf(0f) }
    var draggingSrcIdx by remember { mutableStateOf<Int?>(null) }
    var dragFingerRoot by remember { mutableStateOf(Offset.Zero) }
    var dropHoverIdx by remember { mutableStateOf<Int?>(null) }

    fun computeDropTarget(fingerPos: Offset, src: Int): Int? {
        for ((idx, rect) in slotBounds) {
            if (idx == src) continue
            if (rect.contains(fingerPos)) return idx
        }
        val thresholdPx = with(density) { 64.dp.toPx() }
        var bestIdx: Int? = null
        var bestDist = thresholdPx
        for ((idx, rect) in slotBounds) {
            if (idx == src || idx >= 5) continue
            val d = hypot(fingerPos.x - rect.center.x, fingerPos.y - rect.center.y)
            if (d < bestDist) {
                bestDist = d
                bestIdx = idx
            }
        }
        return bestIdx
    }

    LaunchedEffect(draggingSrcIdx, dragFingerRoot) {
        val src = draggingSrcIdx ?: return@LaunchedEffect
        val edgePx = with(density) { 78.dp.toPx() }
        while (draggingSrcIdx == src) {
            val relY = dragFingerRoot.y - rootOrigin.y
            val delta = when {
                relY < edgePx -> -18f
                rootHeightPx > 0 && relY > rootHeightPx - edgePx -> 18f
                else -> 0f
            }
            if (delta != 0f) {
                listState.scrollBy(delta)
                dropHoverIdx = computeDropTarget(dragFingerRoot, src)
            }
            delay(16L)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                rootOrigin = coords.boundsInRoot().topLeft
                rootHeightPx = coords.size.height.toFloat()
            }
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 10.dp, end = 10.dp, top = 6.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            item(key = "scoreboard") {
                ScoreboardPanel(
                    design = state.scoreboardDesign,
                    homeName = state.homeName,
                    awayName = state.awayName,
                    homeGoals = state.homeGoals,
                    awayGoals = state.awayGoals,
                    currentHalf = state.currentHalf,
                    period = state.period,
                    isClockRunning = state.isClockRunning,
                    isPlayingAway = state.isPlayingAway,
                    onSetPlayingAway = onSetPlayingAway,
                    ledColor = state.ledColor,
                    primaryColor = state.primaryColor,
                    onHomeNameChange = onHomeNameChange,
                    onAwayNameChange = onAwayNameChange,
                    onHomeGoalChange = { onScoreChange(true, it) },
                    onAwayGoalChange = { onScoreChange(false, it) },
                    onCycleHomeFoul = { onCycleFoul(true) },
                    onCycleAwayFoul = { onCycleFoul(false) },
                    onTogglePeriod = onTogglePeriod,
                    onSetPeriod = onSetPeriod,
                    onStartClock = onStartClock,
                    onPauseClock = onPauseClock,
                    onResetClock = onResetClock,
                    p1 = state.p1,
                    p2 = state.p2,
                    matchDate = state.matchDate,
                    jornada = state.jornada,
                    textFontFamily = sbTextFont,
                    numberFontFamily = sbNumFont
                )
            }

            if (!state.showCourtAsList) {
                item(key = "court") {
                    FutsalCourt(
                        players = state.players,
                        selectedSlotIdx = state.selectedCourtIdx,
                        draggingSrcIdx = draggingSrcIdx,
                        dropHoverIdx = dropHoverIdx,
                        onSelectCourt = onSelectCourt,
                        onAddGoal = onAddGoal,
                        onSlotBoundsChanged = { idx, rect -> slotBounds[idx] = rect },
                        onDragStart = { idx, localOffset ->
                            val bounds = slotBounds[idx] ?: return@FutsalCourt
                            draggingSrcIdx = idx
                            dragFingerRoot = bounds.topLeft + localOffset
                            dropHoverIdx = computeDropTarget(dragFingerRoot, idx)
                        },
                        onDragBy = { dragAmount ->
                            val src = draggingSrcIdx ?: return@FutsalCourt
                            dragFingerRoot += dragAmount
                            dropHoverIdx = computeDropTarget(dragFingerRoot, src)
                        },
                        onDragEnd = {
                            val src = draggingSrcIdx
                            val dst = dropHoverIdx
                            if (src != null && dst != null && src != dst) {
                                onSwapSlots(src, dst)
                            }
                            draggingSrcIdx = null
                            dropHoverIdx = null
                        },
                        onDragCancel = {
                            draggingSrcIdx = null
                            dropHoverIdx = null
                        },
                        tacticalFormation = state.tacticalFormation,
                        customFormation1Coords = state.customFormation1Coords,
                        customFormation2Coords = state.customFormation2Coords,
                        onSelectFormation = onSelectFormation,
                        onSaveCustomFormation = onSaveCustomFormation,
                        courtColor = state.courtColor,
                        fieldJerseyColor = state.fieldJerseyColor,
                        gkJerseyColor = state.gkJerseyColor,
                        benchJerseyColor = state.benchJerseyColor,
                        playerNumberFontFamily = plNumFont
                    )
                }
            } else {
                item(key = "court_list") {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("court_list_card"),
                        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp, vertical = 3.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(ActionGreen.copy(alpha = 0.14f))
                                        .border(1.dp, ActionGreen.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "EM CAMPO (5)",
                                        color = ActionGreen,
                                        fontFamily = SpaceGroteskFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 10.5.sp,
                                        letterSpacing = 0.4.sp
                                    )
                                }
                                Text(
                                    text = if (state.selectedCourtIdx != null) {
                                        "Toca noutro atleta p/ trocar"
                                    } else {
                                        "Toca ou arrasta p/ substituir"
                                    },
                                    color = if (state.selectedCourtIdx != null) MaterialTheme.colorScheme.primary else TextMuted,
                                    fontSize = 10.sp,
                                    fontWeight = if (state.selectedCourtIdx != null) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            for (idx in 0 until minOf(5, state.players.size)) {
                                val p = state.players[idx]
                                val isZebra = idx % 2 == 1
                                BenchPlayerRow(
                                    slotIdx = idx,
                                    player = p,
                                    isZebra = isZebra,
                                    isOnCourt = true,
                                    isSelected = state.selectedCourtIdx == idx,
                                    isDragging = draggingSrcIdx == idx,
                                    isDropHover = dropHoverIdx == idx,
                                    roleOverride = state.tacticalFormation.roleLabel(idx),
                                    fieldJerseyColor = state.fieldJerseyColor,
                                    gkJerseyColor = state.gkJerseyColor,
                                    benchJerseyColor = state.benchJerseyColor,
                                    zebraColor = state.benchZebraColor,
                                    textFontFamily = plTextFont,
                                    numberFontFamily = plNumFont,
                                    onBoundsChanged = { rect -> slotBounds[idx] = rect },
                                    onTap = { onSelectCourt(idx) },
                                    onAddGoal = { onAddGoal(idx) },
                                    onToggleYellow = { onToggleCard(idx, true) },
                                    onToggleRed = { onToggleCard(idx, false) },
                                    onDragStart = { localOffset ->
                                        val bounds = slotBounds[idx] ?: return@BenchPlayerRow
                                        draggingSrcIdx = idx
                                        dragFingerRoot = bounds.topLeft + localOffset
                                        dropHoverIdx = computeDropTarget(dragFingerRoot, idx)
                                    },
                                    onDragBy = { dragAmount ->
                                        val src = draggingSrcIdx ?: return@BenchPlayerRow
                                        dragFingerRoot += dragAmount
                                        dropHoverIdx = computeDropTarget(dragFingerRoot, src)
                                    },
                                    onDragEnd = {
                                        val src = draggingSrcIdx
                                        val dst = dropHoverIdx
                                        if (src != null && dst != null && src != dst) {
                                            onSwapSlots(src, dst)
                                        }
                                        draggingSrcIdx = null
                                        dropHoverIdx = null
                                    },
                                    onDragCancel = {
                                        draggingSrcIdx = null
                                        dropHoverIdx = null
                                    }
                                )
                            }
                        }
                    }
                }
            }

            item(key = "bench") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                        if (state.showCourtAsList) {
                            val benchCount = (state.players.size - 5).coerceAtLeast(0)
                            Box(
                                modifier = Modifier
                                    .padding(start = 4.dp, bottom = 4.dp, top = 2.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(ActionSlate.copy(alpha = 0.12f))
                                    .border(1.dp, BorderSlate, RoundedCornerShape(6.dp))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "SUPLENTES ($benchCount)",
                                    color = TextSecondary,
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.5.sp,
                                    letterSpacing = 0.4.sp
                                )
                            }
                        }
                        for (idx in 5 until state.players.size) {
                            if (idx == 12) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 4.dp),
                                    thickness = 2.5.dp,
                                    color = BenchDividerGold
                                )
                            }
                            val p = state.players[idx]
                            val isZebra = idx % 2 == 1
                            BenchPlayerRow(
                                slotIdx = idx,
                                player = p,
                                isZebra = isZebra,
                                isOnCourt = false,
                                isSelected = false,
                                isDragging = draggingSrcIdx == idx,
                                isDropHover = dropHoverIdx == idx,
                                fieldJerseyColor = state.fieldJerseyColor,
                                gkJerseyColor = state.gkJerseyColor,
                                benchJerseyColor = state.benchJerseyColor,
                                zebraColor = state.benchZebraColor,
                                textFontFamily = plTextFont,
                                numberFontFamily = plNumFont,
                                onBoundsChanged = { rect -> slotBounds[idx] = rect },
                                onTap = { onTapBench(idx) },
                                onAddGoal = { onAddGoal(idx) },
                                onToggleYellow = { onToggleCard(idx, true) },
                                onToggleRed = { onToggleCard(idx, false) },
                                onDragStart = { localOffset ->
                                    val bounds = slotBounds[idx] ?: return@BenchPlayerRow
                                    draggingSrcIdx = idx
                                    dragFingerRoot = bounds.topLeft + localOffset
                                    dropHoverIdx = computeDropTarget(dragFingerRoot, idx)
                                },
                                onDragBy = { dragAmount ->
                                    val src = draggingSrcIdx ?: return@BenchPlayerRow
                                    dragFingerRoot += dragAmount
                                    dropHoverIdx = computeDropTarget(dragFingerRoot, src)
                                },
                                onDragEnd = {
                                    val src = draggingSrcIdx
                                    val dst = dropHoverIdx
                                    if (src != null && dst != null && src != dst) {
                                        onSwapSlots(src, dst)
                                    }
                                    draggingSrcIdx = null
                                    dropHoverIdx = null
                                },
                                onDragCancel = {
                                    draggingSrcIdx = null
                                    dropHoverIdx = null
                                }
                            )
                        }
                    }
                }
            }

            item(key = "actions") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GameActionButton(
                        label = "Novo Jogo",
                        icon = Icons.Outlined.RestartAlt,
                        bgColor = ActionSlate,
                        onClick = { showNewGameDialog = true },
                        testTag = "action_new_game_btn",
                        modifier = Modifier.weight(1f)
                    )
                    GameActionButton(
                        label = "WhatsApp",
                        icon = Icons.Outlined.Share,
                        bgColor = ActionGreen,
                        onClick = {
                            val txt = ReportGenerator.buildGameWhatsAppText(state)
                            ReportGenerator.shareToWhatsApp(context, txt)
                        },
                        testTag = "action_whatsapp_btn",
                        modifier = Modifier.weight(1f)
                    )
                    GameActionButton(
                        label = "Folha\nOficial",
                        icon = Icons.Outlined.Description,
                        bgColor = ActionBlue,
                        onClick = onOpenOfficialSheet,
                        testTag = "action_official_sheet_btn",
                        modifier = Modifier.weight(1f)
                    )
                    GameActionButton(
                        label = "Anular\nGolo",
                        icon = Icons.Outlined.Undo,
                        bgColor = ActionRed,
                        onClick = onUndoLastGoal,
                        testTag = "action_undo_goal_btn",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (state.goalLog.isNotEmpty()) {
                item(key = "scorers") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "MARCADORES (${state.goalLog.size})",
                                color = TextSecondary,
                                fontFamily = SpaceGroteskFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                            Text(
                                text = state.goalLog.joinToString("  •  ") {
                                    "${it.period}ªP ${it.min} #${it.num} ${it.name}"
                                },
                                color = TextPrimary,
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = JetBrainsMonoFontFamily
                            )
                        }
                    }
                }
            }
        }

        val activeDragIdx = draggingSrcIdx
        if (activeDragIdx != null && activeDragIdx in state.players.indices) {
            val p = state.players[activeDragIdx]
            val (jerseyColor, inkColor) = jerseyColorsForSlot(
                slotIndex = activeDragIdx,
                isGr = p.isGr,
                fieldColor = state.fieldJerseyColor,
                gkColor = state.gkJerseyColor,
                benchColor = state.benchJerseyColor
            )
            val ghostX = (dragFingerRoot.x - rootOrigin.x) - with(density) { 42.dp.toPx() }
            val ghostY = (dragFingerRoot.y - rootOrigin.y) - with(density) { 64.dp.toPx() }

            Column(
                modifier = Modifier
                    .zIndex(20f)
                    .offset { IntOffset(ghostX.roundToInt(), ghostY.roundToInt()) }
                    .width(84.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                JerseyBadge(
                    number = p.num,
                    jerseyColor = jerseyColor,
                    textColor = inkColor,
                    width = 56.dp,
                    height = 54.dp,
                    fontSize = 19.sp,
                    numberFontFamily = plNumFont,
                    modifier = Modifier.shadow(10.dp, RoundedCornerShape(12.dp))
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xEA0F172A))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "#${p.num.ifBlank { "-" }} ${p.name.ifBlank { "---" }}",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }

    if (showNewGameDialog) {
        AlertDialog(
            onDismissRequest = { showNewGameDialog = false },
            title = { Text("Iniciar novo jogo?") },
            text = {
                Text("Zera relógio, golos, faltas, tempos e cartões das 2 partes (as estatísticas da época são mantidas).")
            },
            confirmButton = {
                TextButton(onClick = {
                    showNewGameDialog = false
                    onNewGame()
                }) {
                    Text("Iniciar", color = ActionRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewGameDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

private suspend fun androidx.compose.foundation.lazy.LazyListState.scrollBy(value: Float) {
    dispatchRawDelta(value)
}

private fun courtRoleLabel(slotIdx: Int): String = when (slotIdx) {
    0 -> "Guarda-Redes"
    1 -> "Pivô"
    2 -> "Ala Esq."
    3 -> "Ala Dir."
    4 -> "Fixo"
    else -> "Suplente"
}

@Composable
private fun BenchPlayerRow(
    slotIdx: Int,
    player: PlayerState,
    isZebra: Boolean,
    isOnCourt: Boolean,
    isSelected: Boolean,
    isDragging: Boolean,
    isDropHover: Boolean,
    roleOverride: String? = null,
    fieldJerseyColor: Color,
    gkJerseyColor: Color,
    benchJerseyColor: Color,
    zebraColor: Color,
    textFontFamily: FontFamily,
    numberFontFamily: FontFamily,
    onBoundsChanged: (Rect) -> Unit,
    onTap: () -> Unit,
    onAddGoal: () -> Unit,
    onToggleYellow: () -> Unit,
    onToggleRed: () -> Unit,
    onDragStart: (Offset) -> Unit,
    onDragBy: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit
) {
    val shiftAlert = isOnCourt && player.isShiftAlertActive
    val shiftPulse = if (shiftAlert) {
        val inf = rememberInfiniteTransition(label = "list_shift_pulse_$slotIdx")
        val pVal by inf.animateFloat(
            initialValue = 0.25f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 520),
                repeatMode = RepeatMode.Reverse
            ),
            label = "list_shift_alpha_$slotIdx"
        )
        pVal
    } else {
        0f
    }

    val (zebraLight, zebraDark) = zebraRowTones(zebraColor)
    val baseBgColor by animateColorAsState(
        targetValue = when {
            isDropHover -> DropHoverBlueBg
            isSelected -> DropHoverBlueBg.copy(alpha = 0.72f)
            player.rc -> CardRedBg
            player.yc -> CardYellowBg
            isOnCourt && isZebra -> Color(0xFFF0FDF4)
            isOnCourt -> Color(0xFFFFFFFF)
            isZebra -> zebraDark
            else -> zebraLight
        },
        label = "bench_bg_$slotIdx"
    )
    val bgColor = if (shiftAlert) {
        lerp(baseBgColor, Color(0xFFFF3B30), 0.10f + 0.16f * shiftPulse)
    } else {
        baseBgColor
    }
    val isDarkBg = bgColor.luminance() <= 0.45f
    val rowPrimaryText = if (isDarkBg) Color.White else TextPrimary
    val rowSecondaryText = if (isDarkBg) Color(0xFFE2E8F0) else TextSecondary
    val rowMutedText = if (isDarkBg) Color(0xFFCBD5E1) else TextMuted
    val rowDragTint = if (isDarkBg) Color(0xFFCBD5E1) else Color(0xFF94A3B8)
    val accentBorder = when {
        shiftAlert -> lerp(Color(0xFFFF9500), Color(0xFFFF2D20), shiftPulse)
        player.rc -> CardRedAccent
        player.yc -> CardYellowAccent
        isOnCourt -> ActionGreen
        else -> Color.Transparent
    }
    val (jerseyColor, inkColor) = jerseyColorsForSlot(
        slotIndex = slotIdx,
        isGr = player.isGr,
        fieldColor = fieldJerseyColor,
        gkColor = gkJerseyColor,
        benchColor = benchJerseyColor
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .onGloballyPositioned { onBoundsChanged(it.boundsInRoot()) }
            .alpha(if (isDragging) 0.32f else 1f)
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .then(
                when {
                    isDropHover -> Modifier.border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp))
                    isSelected -> Modifier.border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp))
                    shiftAlert -> Modifier.border(
                        2.dp,
                        lerp(Color(0xFFFF9500), Color(0xFFFF2D20), shiftPulse).copy(alpha = 0.55f + 0.45f * shiftPulse),
                        RoundedCornerShape(8.dp)
                    )
                    else -> Modifier.border(0.5.dp, BorderLight, RoundedCornerShape(8.dp))
                }
            )
            .pointerInput(slotIdx) {
                detectDragGesturesAfterLongPress(
                    onDragStart = { local -> onDragStart(local) },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        onDragBy(dragAmount)
                    },
                    onDragEnd = { onDragEnd() },
                    onDragCancel = { onDragCancel() }
                )
            }
            .clickable { onTap() }
            .padding(start = 2.dp, end = 6.dp, top = 3.dp, bottom = 3.dp)
            .testTag(if (isOnCourt) "court_list_row_$slotIdx" else "bench_row_$slotIdx"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            if (accentBorder != Color.Transparent) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(42.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(accentBorder)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }

            Icon(
                imageVector = Icons.Filled.DragIndicator,
                contentDescription = "Arrastar para substituir",
                tint = rowDragTint,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(2.dp))

            JerseyBadge(
                number = player.num,
                jerseyColor = jerseyColor,
                textColor = inkColor,
                width = 36.dp,
                height = 34.dp,
                fontSize = 13.sp,
                numberFontFamily = numberFontFamily
            )
            Spacer(modifier = Modifier.width(8.dp))

            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = player.name.ifBlank { "---" },
                        color = rowPrimaryText,
                        fontFamily = textFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (shiftAlert) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(lerp(Color(0xFFF59E0B), Color(0xFFDC2626), shiftPulse))
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                .testTag("court_list_shift_alert_$slotIdx")
                        ) {
                            Text(
                                text = "⏱${formatClock(player.stintSec)}",
                                color = Color.White,
                                fontFamily = numberFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 9.sp
                            )
                        }
                    }
                    if (player.goals > 0) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(ActionGreen.copy(alpha = 0.14f))
                                .border(0.8.dp, ActionGreen.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = "⚽${player.goals}",
                                color = ActionGreen,
                                fontFamily = numberFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.5.sp
                            )
                        }
                    }
                }
                Text(
                    text = if (isOnCourt) {
                        roleOverride ?: courtRoleLabel(slotIdx)
                    } else if (player.isGr) {
                        "Guarda-Redes Suplente"
                    } else {
                        "Suplente"
                    },
                    color = if (isOnCourt && !isDarkBg) ActionGreen else rowMutedText,
                    fontSize = 10.sp,
                    fontWeight = if (isOnCourt) FontWeight.SemiBold else FontWeight.Normal,
                    maxLines = 1
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            BenchBadgeButton(
                label = "+⚽",
                lit = false,
                onClick = onAddGoal,
                testTag = if (isOnCourt) "court_list_goal_btn_$slotIdx" else "bench_goal_btn_$slotIdx",
                contentDesc = "Marcar golo ${player.name}"
            )
            BenchBadgeButton(
                label = "🟨",
                lit = player.yc,
                onClick = onToggleYellow,
                testTag = if (isOnCourt) "court_list_yc_btn_$slotIdx" else "bench_yc_btn_$slotIdx",
                contentDesc = "Cartão amarelo ${player.name}"
            )
            BenchBadgeButton(
                label = "🟥",
                lit = player.rc,
                onClick = onToggleRed,
                testTag = if (isOnCourt) "court_list_rc_btn_$slotIdx" else "bench_rc_btn_$slotIdx",
                contentDesc = "Cartão vermelho ${player.name}"
            )
            Text(
                text = formatClock(player.sec),
                color = rowSecondaryText,
                fontFamily = numberFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                modifier = Modifier.padding(start = 2.dp)
            )
        }
    }
}

@Composable
private fun BenchBadgeButton(
    label: String,
    lit: Boolean,
    onClick: () -> Unit,
    testTag: String,
    contentDesc: String
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable { onClick() }
            .testTag(testTag)
            .semantics { contentDescription = contentDesc },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(if (lit) Color.White else SurfaceSubtle)
                .border(1.dp, if (lit) TextPrimary else BorderSlate, RoundedCornerShape(6.dp))
                .padding(horizontal = 5.dp, vertical = 4.dp)
                .alpha(if (lit || label == "+⚽") 1f else 0.35f),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary
            )
        }
    }
}

@Composable
private fun GameActionButton(
    label: String,
    icon: ImageVector,
    bgColor: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(38.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .clickable { onClick() }
            .padding(horizontal = 3.dp, vertical = 3.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = label.replace("\n", " "),
                color = Color.White,
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 9.5.sp,
                lineHeight = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
