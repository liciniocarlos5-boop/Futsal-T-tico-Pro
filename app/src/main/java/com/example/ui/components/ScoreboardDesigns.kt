package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HalfState
import com.example.data.ScoreboardDesign
import com.example.data.formatClock
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LedDotGreen
import com.example.ui.theme.LedDotRed
import com.example.ui.theme.LedGreen
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ScoreboardPanel(
    design: ScoreboardDesign,
    homeName: String,
    awayName: String,
    homeGoals: Int,
    awayGoals: Int,
    currentHalf: HalfState,
    period: Int,
    isClockRunning: Boolean,
    onHomeNameChange: (String) -> Unit,
    onAwayNameChange: (String) -> Unit,
    onHomeGoalChange: (Int) -> Unit,
    onAwayGoalChange: (Int) -> Unit,
    onCycleHomeFoul: () -> Unit,
    onCycleAwayFoul: () -> Unit,
    onTogglePeriod: () -> Unit,
    onSetPeriod: (Int) -> Unit = { onTogglePeriod() },
    onStartClock: () -> Unit,
    onPauseClock: () -> Unit,
    onResetClock: () -> Unit,
    p1: HalfState = currentHalf,
    p2: HalfState = HalfState(),
    matchDate: String = "",
    jornada: String = "",
    isPlayingAway: Boolean = false,
    onSetPlayingAway: (Boolean) -> Unit = {},
    ledColor: Color = LedGreen,
    primaryColor: Color = Color(0xFF1352D5),
    textFontFamily: FontFamily = SpaceGroteskFontFamily,
    numberFontFamily: FontFamily = JetBrainsMonoFontFamily,
    modifier: Modifier = Modifier
) {
    when (design) {
        ScoreboardDesign.LED_CLASSIC -> ScoreboardLed(
            homeName = homeName,
            awayName = awayName,
            homeGoals = homeGoals,
            awayGoals = awayGoals,
            currentHalf = currentHalf,
            period = period,
            isClockRunning = isClockRunning,
            onHomeNameChange = onHomeNameChange,
            onAwayNameChange = onAwayNameChange,
            onHomeGoalChange = onHomeGoalChange,
            onAwayGoalChange = onAwayGoalChange,
            onCycleHomeFoul = onCycleHomeFoul,
            onCycleAwayFoul = onCycleAwayFoul,
            onTogglePeriod = onTogglePeriod,
            onStartClock = onStartClock,
            onPauseClock = onPauseClock,
            onResetClock = onResetClock,
            isPlayingAway = isPlayingAway,
            onSetPlayingAway = onSetPlayingAway,
            ledColor = ledColor,
            textFontFamily = textFontFamily,
            numberFontFamily = numberFontFamily,
            modifier = modifier
        )

        ScoreboardDesign.ESTADIO_VS -> ScoreboardEstadioVs(
            homeName = homeName,
            awayName = awayName,
            homeGoals = homeGoals,
            awayGoals = awayGoals,
            currentHalf = currentHalf,
            p1 = p1,
            p2 = p2,
            period = period,
            isClockRunning = isClockRunning,
            matchDate = matchDate,
            jornada = jornada,
            onHomeNameChange = onHomeNameChange,
            onAwayNameChange = onAwayNameChange,
            onHomeGoalChange = onHomeGoalChange,
            onAwayGoalChange = onAwayGoalChange,
            onCycleHomeFoul = onCycleHomeFoul,
            onCycleAwayFoul = onCycleAwayFoul,
            onTogglePeriod = onTogglePeriod,
            onSetPeriod = onSetPeriod,
            onStartClock = onStartClock,
            onPauseClock = onPauseClock,
            onResetClock = onResetClock,
            isPlayingAway = isPlayingAway,
            onSetPlayingAway = onSetPlayingAway,
            ledColor = ledColor,
            textFontFamily = textFontFamily,
            numberFontFamily = numberFontFamily,
            modifier = modifier
        )

        ScoreboardDesign.ARENA_PRO_SPLIT -> ScoreboardArenaProSplit(
            homeName = homeName,
            awayName = awayName,
            homeGoals = homeGoals,
            awayGoals = awayGoals,
            currentHalf = currentHalf,
            p1 = p1,
            p2 = p2,
            period = period,
            isClockRunning = isClockRunning,
            matchDate = matchDate,
            jornada = jornada,
            onHomeNameChange = onHomeNameChange,
            onAwayNameChange = onAwayNameChange,
            onHomeGoalChange = onHomeGoalChange,
            onAwayGoalChange = onAwayGoalChange,
            onCycleHomeFoul = onCycleHomeFoul,
            onCycleAwayFoul = onCycleAwayFoul,
            onTogglePeriod = onTogglePeriod,
            onSetPeriod = onSetPeriod,
            onStartClock = onStartClock,
            onPauseClock = onPauseClock,
            onResetClock = onResetClock,
            isPlayingAway = isPlayingAway,
            onSetPlayingAway = onSetPlayingAway,
            ledColor = ledColor,
            primaryColor = primaryColor,
            textFontFamily = textFontFamily,
            numberFontFamily = numberFontFamily,
            modifier = modifier
        )

        ScoreboardDesign.TV_BROADCAST -> StyledScoreboard(
            palette = tvBroadcastPalette(ledColor = ledColor, primaryColor = primaryColor),
            homeName = homeName,
            awayName = awayName,
            homeGoals = homeGoals,
            awayGoals = awayGoals,
            currentHalf = currentHalf,
            period = period,
            isClockRunning = isClockRunning,
            onHomeNameChange = onHomeNameChange,
            onAwayNameChange = onAwayNameChange,
            onHomeGoalChange = onHomeGoalChange,
            onAwayGoalChange = onAwayGoalChange,
            onCycleHomeFoul = onCycleHomeFoul,
            onCycleAwayFoul = onCycleAwayFoul,
            onTogglePeriod = onTogglePeriod,
            onStartClock = onStartClock,
            onPauseClock = onPauseClock,
            onResetClock = onResetClock,
            isPlayingAway = isPlayingAway,
            onSetPlayingAway = onSetPlayingAway,
            textFontFamily = textFontFamily,
            numberFontFamily = numberFontFamily,
            modifier = modifier
        )

        ScoreboardDesign.MINIMAL_LIGHT -> StyledScoreboard(
            palette = minimalLightPalette(ledColor = ledColor, primaryColor = primaryColor),
            homeName = homeName,
            awayName = awayName,
            homeGoals = homeGoals,
            awayGoals = awayGoals,
            currentHalf = currentHalf,
            period = period,
            isClockRunning = isClockRunning,
            onHomeNameChange = onHomeNameChange,
            onAwayNameChange = onAwayNameChange,
            onHomeGoalChange = onHomeGoalChange,
            onAwayGoalChange = onAwayGoalChange,
            onCycleHomeFoul = onCycleHomeFoul,
            onCycleAwayFoul = onCycleAwayFoul,
            onTogglePeriod = onTogglePeriod,
            onStartClock = onStartClock,
            onPauseClock = onPauseClock,
            onResetClock = onResetClock,
            isPlayingAway = isPlayingAway,
            onSetPlayingAway = onSetPlayingAway,
            textFontFamily = textFontFamily,
            numberFontFamily = numberFontFamily,
            modifier = modifier
        )

        ScoreboardDesign.NEON_ARENA -> StyledScoreboard(
            palette = neonArenaPalette(ledColor = ledColor),
            homeName = homeName,
            awayName = awayName,
            homeGoals = homeGoals,
            awayGoals = awayGoals,
            currentHalf = currentHalf,
            period = period,
            isClockRunning = isClockRunning,
            onHomeNameChange = onHomeNameChange,
            onAwayNameChange = onAwayNameChange,
            onHomeGoalChange = onHomeGoalChange,
            onAwayGoalChange = onAwayGoalChange,
            onCycleHomeFoul = onCycleHomeFoul,
            onCycleAwayFoul = onCycleAwayFoul,
            onTogglePeriod = onTogglePeriod,
            onStartClock = onStartClock,
            onPauseClock = onPauseClock,
            onResetClock = onResetClock,
            isPlayingAway = isPlayingAway,
            onSetPlayingAway = onSetPlayingAway,
            textFontFamily = textFontFamily,
            numberFontFamily = numberFontFamily,
            modifier = modifier
        )
    }
}

private data class ScoreboardPalette(
    val design: ScoreboardDesign,
    val bgBrush: Brush,
    val borderColor: Color,
    val borderWidthDp: Float,
    val cornerRadiusDp: Float,
    val topRibbonColor: Color?,
    val ourAccent: Color,
    val oppAccent: Color,
    val teamCardBg: Color,
    val ourCardBg: Color,
    val teamCardBorder: Color,
    val teamNameText: Color,
    val roleSubText: Color,
    val scoreText: Color,
    val clockBoxBg: Color,
    val clockBoxBorder: Color,
    val clockText: Color,
    val periodBg: Color,
    val periodBorder: Color,
    val periodText: Color,
    val stepBg: Color,
    val stepBorder: Color,
    val stepText: Color,
    val foulOff: Color,
    val foulActive: Color,
    val foulLabelText: Color,
    val useBarFouls: Boolean,
    val useCardScoreBox: Boolean
)

private fun tvBroadcastPalette(ledColor: Color, primaryColor: Color): ScoreboardPalette =
    ScoreboardPalette(
        design = ScoreboardDesign.TV_BROADCAST,
        bgBrush = Brush.verticalGradient(listOf(Color(0xFF1E293B), Color(0xFF0F172A))),
        borderColor = primaryColor.copy(alpha = 0.85f),
        borderWidthDp = 2f,
        cornerRadiusDp = 10f,
        topRibbonColor = primaryColor,
        ourAccent = ledColor,
        oppAccent = Color(0xFF94A3B8),
        teamCardBg = Color(0xFF273449),
        ourCardBg = Color(0xFF132A3E),
        teamCardBorder = Color(0xFF475569),
        teamNameText = Color.White,
        roleSubText = Color(0xFFCBD5E1),
        scoreText = Color.White,
        clockBoxBg = Color(0xFF020617),
        clockBoxBorder = primaryColor.copy(alpha = 0.7f),
        clockText = ledColor,
        periodBg = primaryColor,
        periodBorder = Color.White.copy(alpha = 0.25f),
        periodText = if (primaryColor.luminance() > 0.55f) TextPrimary else Color.White,
        stepBg = Color(0xFF334155),
        stepBorder = Color(0xFF64748B),
        stepText = Color.White,
        foulOff = Color(0xFF334155),
        foulActive = Color(0xFFF59E0B),
        foulLabelText = Color(0xFFCBD5E1),
        useBarFouls = true,
        useCardScoreBox = true
    )

private fun minimalLightPalette(ledColor: Color, primaryColor: Color): ScoreboardPalette =
    ScoreboardPalette(
        design = ScoreboardDesign.MINIMAL_LIGHT,
        bgBrush = Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF8FAFC))),
        borderColor = BorderSlate,
        borderWidthDp = 1.5f,
        cornerRadiusDp = 16f,
        topRibbonColor = null,
        ourAccent = primaryColor,
        oppAccent = TextMuted,
        teamCardBg = Color(0xFFF1F5F9),
        ourCardBg = primaryColor.copy(alpha = 0.10f),
        teamCardBorder = Color(0xFFCBD5E1),
        teamNameText = TextPrimary,
        roleSubText = TextSecondary,
        scoreText = TextPrimary,
        clockBoxBg = Color(0xFFF1F5F9),
        clockBoxBorder = primaryColor.copy(alpha = 0.35f),
        clockText = primaryColor,
        periodBg = primaryColor.copy(alpha = 0.12f),
        periodBorder = primaryColor.copy(alpha = 0.45f),
        periodText = primaryColor,
        stepBg = Color(0xFFE2E8F0),
        stepBorder = Color(0xFFCBD5E1),
        stepText = TextPrimary,
        foulOff = Color(0xFFE2E8F0),
        foulActive = Color(0xFF16A34A),
        foulLabelText = TextSecondary,
        useBarFouls = false,
        useCardScoreBox = false
    )

private fun neonArenaPalette(ledColor: Color): ScoreboardPalette =
    ScoreboardPalette(
        design = ScoreboardDesign.NEON_ARENA,
        bgBrush = Brush.verticalGradient(listOf(Color(0xFF050814), Color(0xFF0B1120))),
        borderColor = ledColor,
        borderWidthDp = 2f,
        cornerRadiusDp = 16f,
        topRibbonColor = null,
        ourAccent = ledColor,
        oppAccent = Color(0xFF38BDF8),
        teamCardBg = Color(0xFF0F172A),
        ourCardBg = ledColor.copy(alpha = 0.12f),
        teamCardBorder = Color(0xFF38BDF8).copy(alpha = 0.55f),
        teamNameText = Color.White,
        roleSubText = Color(0xFF94A3B8),
        scoreText = ledColor,
        clockBoxBg = Color(0xFF02040A),
        clockBoxBorder = ledColor.copy(alpha = 0.85f),
        clockText = ledColor,
        periodBg = Color(0xFF0F172A),
        periodBorder = ledColor.copy(alpha = 0.7f),
        periodText = ledColor,
        stepBg = Color(0xFF0F172A),
        stepBorder = ledColor.copy(alpha = 0.55f),
        stepText = ledColor,
        foulOff = Color(0xFF1E293B),
        foulActive = ledColor,
        foulLabelText = Color(0xFFCBD5E1),
        useBarFouls = true,
        useCardScoreBox = false
    )

@Composable
private fun StyledScoreboard(
    palette: ScoreboardPalette,
    homeName: String,
    awayName: String,
    homeGoals: Int,
    awayGoals: Int,
    currentHalf: HalfState,
    period: Int,
    isClockRunning: Boolean,
    onHomeNameChange: (String) -> Unit,
    onAwayNameChange: (String) -> Unit,
    onHomeGoalChange: (Int) -> Unit,
    onAwayGoalChange: (Int) -> Unit,
    onCycleHomeFoul: () -> Unit,
    onCycleAwayFoul: () -> Unit,
    onTogglePeriod: () -> Unit,
    onStartClock: () -> Unit,
    onPauseClock: () -> Unit,
    onResetClock: () -> Unit,
    isPlayingAway: Boolean,
    onSetPlayingAway: (Boolean) -> Unit,
    textFontFamily: FontFamily = SpaceGroteskFontFamily,
    numberFontFamily: FontFamily = JetBrainsMonoFontFamily,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(palette.cornerRadiusDp.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(elevation = 6.dp, shape = shape)
            .clip(shape)
            .background(palette.bgBrush)
            .border(palette.borderWidthDp.dp, palette.borderColor, shape)
    ) {
        if (palette.topRibbonColor != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(palette.topRibbonColor)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // LEFT TEAM
            if (!isPlayingAway) {
                StyledTeamColumn(
                    palette = palette,
                    name = homeName,
                    roleLabel = "VISITADO",
                    isOurTeam = true,
                    isPlayingAway = false,
                    goals = homeGoals,
                    fouls = currentHalf.homeFouls,
                    nameTag = "home_name_input",
                    roleTag = "venue_home_btn",
                    goalsTag = "home_goals_text",
                    minusTag = "home_goal_minus_btn",
                    plusTag = "home_goal_plus_btn",
                    foulsTag = "home_fouls_btn",
                    onNameChange = onHomeNameChange,
                    onSetPlayingAway = onSetPlayingAway,
                    onGoalChange = onHomeGoalChange,
                    onCycleFoul = onCycleHomeFoul,
                    textFontFamily = textFontFamily,
                    numberFontFamily = numberFontFamily,
                    modifier = Modifier.weight(1f)
                )
            } else {
                StyledTeamColumn(
                    palette = palette,
                    name = awayName,
                    roleLabel = "VISITADO",
                    isOurTeam = false,
                    isPlayingAway = true,
                    goals = awayGoals,
                    fouls = currentHalf.awayFouls,
                    nameTag = "away_name_input",
                    roleTag = "venue_left_btn",
                    goalsTag = "away_goals_text",
                    minusTag = "away_goal_minus_btn",
                    plusTag = "away_goal_plus_btn",
                    foulsTag = "away_fouls_btn",
                    onNameChange = onAwayNameChange,
                    onSetPlayingAway = onSetPlayingAway,
                    onGoalChange = onAwayGoalChange,
                    onCycleFoul = onCycleAwayFoul,
                    textFontFamily = textFontFamily,
                    numberFontFamily = numberFontFamily,
                    modifier = Modifier.weight(1f)
                )
            }

            // CENTER CLOCK & CONTROLS
            Column(
                modifier = Modifier
                    .weight(1.22f)
                    .padding(horizontal = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(if (palette.design == ScoreboardDesign.TV_BROADCAST) 5.dp else 10.dp))
                        .clickable { onTogglePeriod() }
                        .background(palette.periodBg)
                        .border(
                            1.dp,
                            palette.periodBorder,
                            RoundedCornerShape(if (palette.design == ScoreboardDesign.TV_BROADCAST) 5.dp else 10.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                        .testTag("period_toggle_btn")
                        .semantics { contentDescription = "Alternar entre 1ª e 2ª Parte" },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${period}ª PARTE",
                        color = palette.periodText,
                        fontFamily = textFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.5.sp,
                        letterSpacing = 0.6.sp
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(palette.clockBoxBg)
                        .border(1.dp, palette.clockBoxBorder, RoundedCornerShape(8.dp))
                        .padding(vertical = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = formatClock(currentHalf.clock),
                        color = palette.clockText,
                        fontFamily = numberFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 36.sp,
                        lineHeight = 38.sp,
                        letterSpacing = (-0.8).sp,
                        maxLines = 1,
                        modifier = Modifier.testTag("main_clock_text")
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SharedClockActionButton(
                        label = if (isClockRunning) "PAUSA" else "INICIAR",
                        icon = if (isClockRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        isRunning = isClockRunning,
                        onClick = { if (isClockRunning) onPauseClock() else onStartClock() },
                        testTag = if (isClockRunning) "clock_pause_btn" else "clock_start_btn",
                        contentDesc = if (isClockRunning) "Pausar cronómetro" else "Iniciar cronómetro"
                    )
                    SharedClockIconButton(
                        icon = Icons.Filled.Refresh,
                        bgColor = palette.stepBg,
                        borderColor = palette.stepBorder,
                        tint = palette.stepText,
                        onClick = onResetClock,
                        testTag = "clock_reset_btn",
                        contentDesc = "Zerar relógio da parte atual"
                    )
                }
            }

            // RIGHT TEAM
            if (!isPlayingAway) {
                StyledTeamColumn(
                    palette = palette,
                    name = awayName,
                    roleLabel = "VISITANTE",
                    isOurTeam = false,
                    isPlayingAway = false,
                    goals = awayGoals,
                    fouls = currentHalf.awayFouls,
                    nameTag = "away_name_input",
                    roleTag = "venue_away_btn",
                    goalsTag = "away_goals_text",
                    minusTag = "away_goal_minus_btn",
                    plusTag = "away_goal_plus_btn",
                    foulsTag = "away_fouls_btn",
                    onNameChange = onAwayNameChange,
                    onSetPlayingAway = onSetPlayingAway,
                    onGoalChange = onAwayGoalChange,
                    onCycleFoul = onCycleAwayFoul,
                    textFontFamily = textFontFamily,
                    numberFontFamily = numberFontFamily,
                    modifier = Modifier.weight(1f)
                )
            } else {
                StyledTeamColumn(
                    palette = palette,
                    name = homeName,
                    roleLabel = "VISITANTE",
                    isOurTeam = true,
                    isPlayingAway = true,
                    goals = homeGoals,
                    fouls = currentHalf.homeFouls,
                    nameTag = "home_name_input",
                    roleTag = "venue_away_btn",
                    goalsTag = "home_goals_text",
                    minusTag = "home_goal_minus_btn",
                    plusTag = "home_goal_plus_btn",
                    foulsTag = "home_fouls_btn",
                    onNameChange = onHomeNameChange,
                    onSetPlayingAway = onSetPlayingAway,
                    onGoalChange = onHomeGoalChange,
                    onCycleFoul = onCycleHomeFoul,
                    textFontFamily = textFontFamily,
                    numberFontFamily = numberFontFamily,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun StyledTeamColumn(
    palette: ScoreboardPalette,
    name: String,
    roleLabel: String,
    isOurTeam: Boolean,
    isPlayingAway: Boolean,
    goals: Int,
    fouls: Int,
    nameTag: String,
    roleTag: String,
    goalsTag: String,
    minusTag: String,
    plusTag: String,
    foulsTag: String,
    onNameChange: (String) -> Unit,
    onSetPlayingAway: (Boolean) -> Unit,
    onGoalChange: (Int) -> Unit,
    onCycleFoul: () -> Unit,
    textFontFamily: FontFamily = SpaceGroteskFontFamily,
    numberFontFamily: FontFamily = JetBrainsMonoFontFamily,
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val accentColor = if (isOurTeam) palette.ourAccent else palette.oppAccent
    val boxBg = if (isOurTeam) palette.ourCardBg else palette.teamCardBg
    val boxBorder = if (isOurTeam) accentColor.copy(alpha = 0.75f) else palette.teamCardBorder

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Team box with compact left color bar for Broadcast TV look + dropdown role
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(7.dp))
                .background(boxBg)
                .border(1.dp, boxBorder, RoundedCornerShape(7.dp)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (palette.design == ScoreboardDesign.TV_BROADCAST) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(30.dp)
                        .background(accentColor)
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .clickable { menuExpanded = true }
                            .padding(horizontal = 3.dp)
                            .testTag(roleTag)
                            .semantics {
                                contentDescription = "Selecionar se a equipa joga como visitado ou visitante"
                            },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = roleLabel,
                            color = if (isOurTeam) accentColor else palette.roleSubText,
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 8.sp,
                            lineHeight = 10.sp,
                            letterSpacing = 0.4.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(
                            imageVector = Icons.Filled.ArrowDropDown,
                            contentDescription = null,
                            tint = if (isOurTeam) accentColor else palette.roleSubText,
                            modifier = Modifier.size(12.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "Visitado (Casa)",
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontWeight = if (!isPlayingAway) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 13.sp
                                )
                            },
                            trailingIcon = {
                                if (!isPlayingAway) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = "Selecionado",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            },
                            onClick = {
                                menuExpanded = false
                                if (isPlayingAway) onSetPlayingAway(false)
                            }
                        )
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "Visitante (Fora)",
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontWeight = if (isPlayingAway) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 13.sp
                                )
                            },
                            trailingIcon = {
                                if (isPlayingAway) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = "Selecionado",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            },
                            onClick = {
                                menuExpanded = false
                                if (!isPlayingAway) onSetPlayingAway(true)
                            }
                        )
                    }
                }

                BasicTextField(
                    value = name,
                    onValueChange = { if (it.length <= 16) onNameChange(it) },
                    singleLine = true,
                    textStyle = TextStyle(
                        color = palette.teamNameText,
                        fontFamily = textFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        letterSpacing = 0.2.sp,
                        textAlign = TextAlign.Center
                    ),
                    cursorBrush = SolidColor(accentColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(nameTag)
                )
            }
        }

        if (palette.useCardScoreBox) {
            Spacer(modifier = Modifier.height(3.dp))
            Box(
                modifier = Modifier
                    .width(56.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (isOurTeam) accentColor.copy(alpha = 0.22f) else Color(0xFF0F172A))
                    .border(1.dp, if (isOurTeam) accentColor.copy(alpha = 0.65f) else Color(0xFF475569), RoundedCornerShape(6.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = goals.toString(),
                    color = palette.scoreText,
                    fontFamily = numberFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 32.sp,
                    lineHeight = 36.sp,
                    modifier = Modifier.testTag(goalsTag)
                )
            }
        } else {
            Text(
                text = goals.toString(),
                color = if (isOurTeam) palette.scoreText else palette.teamNameText,
                fontFamily = numberFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 36.sp,
                lineHeight = 38.sp,
                modifier = Modifier.testTag(goalsTag)
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SharedScoreStepButton(
                symbol = "−",
                bgColor = palette.stepBg,
                borderColor = palette.stepBorder,
                textColor = palette.stepText,
                onClick = { onGoalChange(-1) },
                testTag = minusTag,
                contentDesc = "Reduzir golo $name"
            )
            SharedScoreStepButton(
                symbol = "+",
                bgColor = palette.stepBg,
                borderColor = palette.stepBorder,
                textColor = palette.stepText,
                onClick = { onGoalChange(1) },
                testTag = plusTag,
                contentDesc = "Somar golo $name"
            )
        }

        Column(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(8.dp))
                .clickable { onCycleFoul() }
                .padding(horizontal = 4.dp, vertical = 2.dp)
                .testTag(foulsTag)
                .semantics { contentDescription = "Faltas $name: $fouls de 5" },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(if (palette.useBarFouls) 3.dp else 4.dp)) {
                repeat(5) { idx ->
                    val segColor = when {
                        idx < fouls && idx == 4 -> LedDotRed
                        idx < fouls -> palette.foulActive
                        else -> palette.foulOff
                    }
                    if (palette.useBarFouls) {
                        Box(
                            modifier = Modifier
                                .size(width = 14.dp, height = 6.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(segColor)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(segColor)
                                .border(1.dp, palette.teamCardBorder, CircleShape)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (fouls >= 5) "10M! $fouls/5" else "FALTAS $fouls/5",
                color = if (fouls >= 5) LedDotRed else palette.foulLabelText,
                fontFamily = numberFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp
            )
        }
    }
}

@Composable
private fun SharedScoreStepButton(
    symbol: String,
    bgColor: Color,
    borderColor: Color,
    textColor: Color,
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
                .size(width = 34.dp, height = 28.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(bgColor)
                .border(1.dp, borderColor, RoundedCornerShape(6.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = symbol,
                color = textColor,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp
            )
        }
    }
}

@Composable
private fun SharedClockActionButton(
    label: String,
    icon: ImageVector,
    isRunning: Boolean,
    onClick: () -> Unit,
    testTag: String,
    contentDesc: String
) {
    val bgColor = if (isRunning) Color(0xFFDC2626) else Color(0xFF16A34A)
    val borderColor = if (isRunning) Color(0xFFF87171) else Color(0xFF4ADE80)

    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable { onClick() }
            .testTag(testTag)
            .semantics { contentDescription = contentDesc },
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(bgColor)
                .border(1.dp, borderColor, RoundedCornerShape(6.dp))
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                color = Color.White,
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun SharedClockIconButton(
    icon: ImageVector,
    bgColor: Color,
    borderColor: Color,
    tint: Color,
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
                .size(width = 32.dp, height = 28.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(bgColor)
                .border(1.dp, borderColor, RoundedCornerShape(6.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
