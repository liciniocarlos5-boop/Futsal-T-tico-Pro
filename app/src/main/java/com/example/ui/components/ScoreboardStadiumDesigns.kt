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
import androidx.compose.material.icons.outlined.CalendarToday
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
import com.example.data.formatClock
import com.example.ui.theme.BorderLight
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LedDotGreen
import com.example.ui.theme.LedDotRed
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

private val StadiumNavyTop = Color(0xFF13223D)
private val StadiumNavyBottom = Color(0xFF0B1528)
private val StadiumBorder = Color(0xFF283C5E)
private val StadiumInset = Color(0xFF172742)
private val StadiumScreenBg = Color(0xFF030712)
private val StadiumCrimson = Color(0xFFE11D48)
private val StadiumCrimsonSoft = Color(0xFF331428)
private val StadiumBlueBorder = Color(0xFF3B82F6)
private val StadiumBlueSoft = Color(0xFF112340)

/**
 * Inspired by the user's reference screenshot:
 * Deep navy broadcast cards, Data/Jornada + Casa/Fora bar, framed teams with central crimson VS badge,
 * segmented 1.ª/2.ª Parte white active tab, pitch-black digital clock screen, and 1.ªP / 2.ªP / Total splits.
 */
@Composable
fun ScoreboardEstadioVs(
    homeName: String,
    awayName: String,
    homeGoals: Int,
    awayGoals: Int,
    currentHalf: HalfState,
    p1: HalfState,
    p2: HalfState,
    period: Int,
    isClockRunning: Boolean,
    matchDate: String,
    jornada: String,
    onHomeNameChange: (String) -> Unit,
    onAwayNameChange: (String) -> Unit,
    onHomeGoalChange: (Int) -> Unit,
    onAwayGoalChange: (Int) -> Unit,
    onCycleHomeFoul: () -> Unit,
    onCycleAwayFoul: () -> Unit,
    onTogglePeriod: () -> Unit,
    onSetPeriod: (Int) -> Unit,
    onStartClock: () -> Unit,
    onPauseClock: () -> Unit,
    onResetClock: () -> Unit,
    isPlayingAway: Boolean,
    onSetPlayingAway: (Boolean) -> Unit,
    ledColor: Color,
    textFontFamily: FontFamily = SpaceGroteskFontFamily,
    numberFontFamily: FontFamily = JetBrainsMonoFontFamily,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        // TOP CARD: Meta bar (Date, Jornada, Casa/Fora) + Framed Team vs Team
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(6.dp, RoundedCornerShape(14.dp))
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.verticalGradient(listOf(StadiumNavyTop, StadiumNavyBottom)))
                .border(1.5.dp, StadiumBorder, RoundedCornerShape(14.dp))
                .padding(horizontal = 8.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Compact meta row: Date + Jornada + Casa/Fora pill toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(7.dp))
                            .background(StadiumScreenBg.copy(alpha = 0.7f))
                            .border(1.dp, StadiumBorder, RoundedCornerShape(7.dp))
                            .padding(horizontal = 6.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CalendarToday,
                            contentDescription = null,
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = matchDate.ifBlank { "--/--/----" },
                            color = Color(0xFFE2E8F0),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            maxLines = 1
                        )
                    }

                    if (jornada.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(7.dp))
                                .background(StadiumInset)
                                .border(1.dp, StadiumBorder, RoundedCornerShape(7.dp))
                                .padding(horizontal = 6.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "J$jornada",
                                color = Color(0xFFFCA5A5),
                                fontFamily = SpaceGroteskFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Segmented CASA / FORA pill toggle (red active pill like screenshot)
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(StadiumScreenBg.copy(alpha = 0.8f))
                        .border(1.dp, StadiumBorder, RoundedCornerShape(8.dp))
                        .padding(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    VenueMiniPill(
                        label = "CASA",
                        active = !isPlayingAway,
                        activeColor = StadiumCrimson,
                        testTag = "venue_toggle_home_chip",
                        onClick = { if (isPlayingAway) onSetPlayingAway(false) }
                    )
                    VenueMiniPill(
                        label = "FORA",
                        active = isPlayingAway,
                        activeColor = StadiumCrimson,
                        testTag = "venue_toggle_away_chip",
                        onClick = { if (!isPlayingAway) onSetPlayingAway(true) }
                    )
                }
            }

            // Team Cards flanking circular crimson VS badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (!isPlayingAway) {
                    EstadioTeamCard(
                        name = homeName,
                        roleLabel = "VISITADO",
                        isOurTeam = true,
                        isPlayingAway = false,
                        goals = homeGoals,
                        fouls = currentHalf.homeFouls,
                        accentColor = StadiumCrimson,
                        cardBg = StadiumCrimsonSoft,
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
                    EstadioTeamCard(
                        name = awayName,
                        roleLabel = "VISITADO",
                        isOurTeam = false,
                        isPlayingAway = true,
                        goals = awayGoals,
                        fouls = currentHalf.awayFouls,
                        accentColor = StadiumBlueBorder,
                        cardBg = StadiumBlueSoft,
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

                // Glowing crimson VS badge
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .shadow(4.dp, CircleShape)
                        .clip(CircleShape)
                        .background(StadiumCrimson)
                        .border(1.5.dp, Color.White.copy(alpha = 0.85f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "VS",
                        color = Color.White,
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp
                    )
                }

                if (!isPlayingAway) {
                    EstadioTeamCard(
                        name = awayName,
                        roleLabel = "VISITANTE",
                        isOurTeam = false,
                        isPlayingAway = false,
                        goals = awayGoals,
                        fouls = currentHalf.awayFouls,
                        accentColor = StadiumBlueBorder,
                        cardBg = StadiumBlueSoft,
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
                    EstadioTeamCard(
                        name = homeName,
                        roleLabel = "VISITANTE",
                        isOurTeam = true,
                        isPlayingAway = true,
                        goals = homeGoals,
                        fouls = currentHalf.homeFouls,
                        accentColor = StadiumCrimson,
                        cardBg = StadiumCrimsonSoft,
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

        // BOTTOM CARD: 1.ª/2.ª Parte Tabs + Black Clock Screen + Split Pills + Start/Pause/Reset
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(6.dp, RoundedCornerShape(14.dp))
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.verticalGradient(listOf(StadiumNavyTop, StadiumNavyBottom)))
                .border(1.5.dp, StadiumBorder, RoundedCornerShape(14.dp))
                .padding(horizontal = 8.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            // Segmented period tabs (active = bright white pill with crimson dot)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("period_toggle_btn"),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                HalfSegmentTab(
                    label = "1.ª PARTE",
                    active = period == 1,
                    dotColor = StadiumCrimson,
                    onClick = { if (period == 1) onTogglePeriod() else onSetPeriod(1) },
                    modifier = Modifier.weight(1f)
                )
                HalfSegmentTab(
                    label = "2.ª PARTE",
                    active = period == 2,
                    dotColor = StadiumCrimson,
                    onClick = { if (period == 2) onTogglePeriod() else onSetPeriod(2) },
                    modifier = Modifier.weight(1f)
                )
            }

            // Full-width pitch-black digital clock screen
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(StadiumScreenBg)
                    .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(10.dp))
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = formatClock(currentHalf.clock),
                    color = if (ledColor == com.example.ui.theme.LedGreen) Color.White else ledColor,
                    fontFamily = numberFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 38.sp,
                    lineHeight = 40.sp,
                    letterSpacing = 0.5.sp,
                    modifier = Modifier.testTag("main_clock_text")
                )
            }

            // 3-column period split chips: 1.ª P | 2.ª P | Total
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                SplitTimeChip("1.ª P", formatClock(p1.clock), Modifier.weight(1f), dark = true)
                SplitTimeChip("2.ª P", formatClock(p2.clock), Modifier.weight(1f), dark = true)
                SplitTimeChip("Total", formatClock(p1.clock + p2.clock), Modifier.weight(1f), dark = true)
            }

            // Wide Green INICIAR / Red PAUSA + Reset button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(if (isClockRunning) Color(0xFFDC2626) else Color(0xFF16A34A))
                        .border(
                            1.dp,
                            if (isClockRunning) Color(0xFFF87171) else Color(0xFF4ADE80),
                            RoundedCornerShape(9.dp)
                        )
                        .clickable { if (isClockRunning) onPauseClock() else onStartClock() }
                        .testTag(if (isClockRunning) "clock_pause_btn" else "clock_start_btn")
                        .semantics {
                            contentDescription = if (isClockRunning) "Pausar cronómetro" else "Iniciar cronómetro"
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (isClockRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (isClockRunning) "PAUSA" else "INICIAR JOGO",
                            color = Color.White,
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            letterSpacing = 0.4.sp
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(width = 40.dp, height = 38.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(StadiumInset)
                        .border(1.dp, StadiumBorder, RoundedCornerShape(9.dp))
                        .clickable { onResetClock() }
                        .testTag("clock_reset_btn")
                        .semantics { contentDescription = "Zerar relógio da parte atual" },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

/**
 * Compact sibling inspired by the screenshot:
 * Clean light team card with VS divider + dark navy compact clock bar with 1.ªP/2.ªP/Total micro-chips.
 */
@Composable
fun ScoreboardArenaProSplit(
    homeName: String,
    awayName: String,
    homeGoals: Int,
    awayGoals: Int,
    currentHalf: HalfState,
    p1: HalfState,
    p2: HalfState,
    period: Int,
    isClockRunning: Boolean,
    matchDate: String,
    jornada: String,
    onHomeNameChange: (String) -> Unit,
    onAwayNameChange: (String) -> Unit,
    onHomeGoalChange: (Int) -> Unit,
    onAwayGoalChange: (Int) -> Unit,
    onCycleHomeFoul: () -> Unit,
    onCycleAwayFoul: () -> Unit,
    onTogglePeriod: () -> Unit,
    onSetPeriod: (Int) -> Unit,
    onStartClock: () -> Unit,
    onPauseClock: () -> Unit,
    onResetClock: () -> Unit,
    isPlayingAway: Boolean,
    onSetPlayingAway: (Boolean) -> Unit,
    ledColor: Color,
    primaryColor: Color,
    textFontFamily: FontFamily = SpaceGroteskFontFamily,
    numberFontFamily: FontFamily = JetBrainsMonoFontFamily,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // Light elevated team matchup panel with VS circle
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(4.dp, RoundedCornerShape(14.dp))
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White)
                .border(1.dp, BorderLight, RoundedCornerShape(14.dp))
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (!isPlayingAway) {
                    ArenaLightTeamBox(
                        name = homeName,
                        roleLabel = "VISITADO",
                        isOurTeam = true,
                        isPlayingAway = false,
                        goals = homeGoals,
                        fouls = currentHalf.homeFouls,
                        accentColor = StadiumCrimson,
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
                    ArenaLightTeamBox(
                        name = awayName,
                        roleLabel = "VISITADO",
                        isOurTeam = false,
                        isPlayingAway = true,
                        goals = awayGoals,
                        fouls = currentHalf.awayFouls,
                        accentColor = primaryColor,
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

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(StadiumCrimson),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "VS",
                            color = Color.White,
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 9.5.sp
                        )
                    }
                    if (jornada.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "J$jornada",
                            color = StadiumCrimson,
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            maxLines = 1
                        )
                    }
                }

                if (!isPlayingAway) {
                    ArenaLightTeamBox(
                        name = awayName,
                        roleLabel = "VISITANTE",
                        isOurTeam = false,
                        isPlayingAway = false,
                        goals = awayGoals,
                        fouls = currentHalf.awayFouls,
                        accentColor = primaryColor,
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
                    ArenaLightTeamBox(
                        name = homeName,
                        roleLabel = "VISITANTE",
                        isOurTeam = true,
                        isPlayingAway = true,
                        goals = homeGoals,
                        fouls = currentHalf.homeFouls,
                        accentColor = StadiumCrimson,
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

        // Compact dark clock dock with 1ªP/2ªP pill, large clock, split times, and Start/Pause/Reset
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(4.dp, RoundedCornerShape(12.dp))
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.horizontalGradient(listOf(StadiumNavyBottom, Color(0xFF0F1F3A))))
                .border(1.dp, StadiumBorder, RoundedCornerShape(12.dp))
                .padding(horizontal = 8.dp, vertical = 5.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Compact period tabs stacked vertically
                Column(
                    modifier = Modifier.testTag("period_toggle_btn"),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    CompactHalfChip("1ª P", period == 1) {
                        if (period == 1) onTogglePeriod() else onSetPeriod(1)
                    }
                    CompactHalfChip("2ª P", period == 2) {
                        if (period == 2) onTogglePeriod() else onSetPeriod(2)
                    }
                }

                // Center clock readout + split times
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = formatClock(currentHalf.clock),
                        color = ledColor,
                        fontFamily = numberFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 34.sp,
                        lineHeight = 36.sp,
                        letterSpacing = (-0.5).sp,
                        modifier = Modifier.testTag("main_clock_text")
                    )
                    Text(
                        text = "1ª:${formatClock(p1.clock)}  2ª:${formatClock(p2.clock)}  T:${formatClock(p1.clock + p2.clock)}",
                        color = Color(0xFF94A3B8),
                        fontFamily = numberFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 8.5.sp
                    )
                }

                // Action controls: Start/Pause + Reset
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isClockRunning) Color(0xFFDC2626) else Color(0xFF16A34A))
                            .border(
                                1.dp,
                                if (isClockRunning) Color(0xFFF87171) else Color(0xFF4ADE80),
                                RoundedCornerShape(8.dp)
                            )
                            .clickable { if (isClockRunning) onPauseClock() else onStartClock() }
                            .padding(horizontal = 9.dp, vertical = 8.dp)
                            .testTag(if (isClockRunning) "clock_pause_btn" else "clock_start_btn")
                            .semantics {
                                contentDescription = if (isClockRunning) "Pausar cronómetro" else "Iniciar cronómetro"
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = if (isClockRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (isClockRunning) "PAUSA" else "INICIAR",
                                color = Color.White,
                                fontFamily = SpaceGroteskFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(StadiumInset)
                            .border(1.dp, StadiumBorder, RoundedCornerShape(8.dp))
                            .clickable { onResetClock() }
                            .testTag("clock_reset_btn")
                            .semantics { contentDescription = "Zerar relógio da parte atual" },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
            if (matchDate.isNotBlank()) {
                Text(
                    text = "Data: $matchDate" + if (jornada.isNotBlank()) "  •  Jornada $jornada" else "",
                    color = Color(0xFF64748B),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 8.5.sp,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}

@Composable
private fun EstadioTeamCard(
    name: String,
    roleLabel: String,
    isOurTeam: Boolean,
    isPlayingAway: Boolean,
    goals: Int,
    fouls: Int,
    accentColor: Color,
    cardBg: Color,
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

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(cardBg)
            .border(1.2.dp, accentColor.copy(alpha = 0.78f), RoundedCornerShape(10.dp))
            .padding(horizontal = 6.dp, vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .clickable { menuExpanded = true }
                    .padding(horizontal = 3.dp)
                    .testTag(roleTag)
                    .semantics { contentDescription = "Selecionar se a equipa joga como visitado ou visitante" },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isOurTeam) "NOSSA • $roleLabel" else roleLabel,
                    color = if (isOurTeam) Color(0xFFFDA4AF) else Color(0xFF93C5FD),
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 8.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(
                    imageVector = Icons.Filled.ArrowDropDown,
                    contentDescription = null,
                    tint = if (isOurTeam) Color(0xFFFDA4AF) else Color(0xFF93C5FD),
                    modifier = Modifier.size(12.dp)
                )
            }
            VenueDropdownMenu(
                expanded = menuExpanded,
                isPlayingAway = isPlayingAway,
                onDismiss = { menuExpanded = false },
                onSelectAway = onSetPlayingAway
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(6.dp))
                .background(StadiumScreenBg.copy(alpha = 0.65f))
                .border(1.dp, StadiumBorder, RoundedCornerShape(6.dp))
                .padding(horizontal = 6.dp, vertical = 4.dp)
        ) {
            BasicTextField(
                value = name,
                onValueChange = { if (it.length <= 16) onNameChange(it) },
                singleLine = true,
                textStyle = TextStyle(
                    color = Color.White,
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

        // Inline − [goals] + row exactly like screenshot
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RoundStepMiniBtn("−", StadiumInset, StadiumBorder, Color.White, minusTag, "Reduzir golo $name") {
                onGoalChange(-1)
            }
            Text(
                text = goals.toString(),
                color = Color.White,
                fontFamily = numberFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 26.sp,
                lineHeight = 28.sp,
                modifier = Modifier.testTag(goalsTag)
            )
            RoundStepMiniBtn("+", StadiumInset, StadiumBorder, Color.White, plusTag, "Somar golo $name") {
                onGoalChange(1)
            }
        }

        // Compact 5-foul dots
        Row(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(6.dp))
                .clickable { onCycleFoul() }
                .padding(horizontal = 4.dp, vertical = 2.dp)
                .testTag(foulsTag)
                .semantics { contentDescription = "Faltas $name: $fouls de 5" },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            repeat(5) { idx ->
                val dot = when {
                    idx < fouls && idx == 4 -> LedDotRed
                    idx < fouls -> LedDotGreen
                    else -> Color(0xFF334155)
                }
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(dot)
                )
            }
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = if (fouls >= 5) "10M!" else "$fouls/5",
                color = if (fouls >= 5) LedDotRed else Color(0xFF94A3B8),
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 8.5.sp
            )
        }
    }
}

@Composable
private fun ArenaLightTeamBox(
    name: String,
    roleLabel: String,
    isOurTeam: Boolean,
    isPlayingAway: Boolean,
    goals: Int,
    fouls: Int,
    accentColor: Color,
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

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (isOurTeam) accentColor.copy(alpha = 0.06f) else Color(0xFFF8FAFC))
            .border(1.5.dp, accentColor.copy(alpha = if (isOurTeam) 0.75f else 0.45f), RoundedCornerShape(10.dp))
            .padding(horizontal = 6.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Box {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .clickable { menuExpanded = true }
                    .padding(horizontal = 3.dp)
                    .testTag(roleTag)
                    .semantics { contentDescription = "Selecionar se a equipa joga como visitado ou visitante" },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = roleLabel,
                    color = accentColor,
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 8.sp,
                    maxLines = 1
                )
                Icon(
                    imageVector = Icons.Filled.ArrowDropDown,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(12.dp)
                )
            }
            VenueDropdownMenu(
                expanded = menuExpanded,
                isPlayingAway = isPlayingAway,
                onDismiss = { menuExpanded = false },
                onSelectAway = onSetPlayingAway
            )
        }

        BasicTextField(
            value = name,
            onValueChange = { if (it.length <= 16) onNameChange(it) },
            singleLine = true,
            textStyle = TextStyle(
                color = TextPrimary,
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

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RoundStepMiniBtn("−", Color(0xFFE2E8F0), Color(0xFFCBD5E1), TextPrimary, minusTag, "Reduzir golo $name") {
                onGoalChange(-1)
            }
            Text(
                text = goals.toString(),
                color = TextPrimary,
                fontFamily = numberFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 26.sp,
                lineHeight = 28.sp,
                modifier = Modifier.testTag(goalsTag)
            )
            RoundStepMiniBtn("+", Color(0xFFE2E8F0), Color(0xFFCBD5E1), TextPrimary, plusTag, "Somar golo $name") {
                onGoalChange(1)
            }
        }

        Row(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(6.dp))
                .clickable { onCycleFoul() }
                .padding(horizontal = 4.dp, vertical = 2.dp)
                .testTag(foulsTag)
                .semantics { contentDescription = "Faltas $name: $fouls de 5" },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            repeat(5) { idx ->
                val seg = when {
                    idx < fouls && idx == 4 -> LedDotRed
                    idx < fouls -> accentColor
                    else -> Color(0xFFCBD5E1)
                }
                Box(
                    modifier = Modifier
                        .size(width = 12.dp, height = 5.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(seg)
                )
            }
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = if (fouls >= 5) "10M!" else "$fouls/5",
                color = if (fouls >= 5) LedDotRed else TextMuted,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 8.5.sp
            )
        }
    }
}

@Composable
private fun VenueDropdownMenu(
    expanded: Boolean,
    isPlayingAway: Boolean,
    onDismiss: () -> Unit,
    onSelectAway: (Boolean) -> Unit
) {
    DropdownMenu(expanded = expanded, onDismissRequest = onDismiss) {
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
                    Icon(Icons.Filled.Check, contentDescription = "Selecionado", modifier = Modifier.size(16.dp))
                }
            },
            onClick = {
                onDismiss()
                if (isPlayingAway) onSelectAway(false)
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
                    Icon(Icons.Filled.Check, contentDescription = "Selecionado", modifier = Modifier.size(16.dp))
                }
            },
            onClick = {
                onDismiss()
                if (!isPlayingAway) onSelectAway(true)
            }
        )
    }
}

@Composable
private fun VenueMiniPill(
    label: String,
    active: Boolean,
    activeColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (active) activeColor else Color.Transparent)
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 3.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (active) Color.White else Color(0xFF94A3B8),
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 9.sp,
            letterSpacing = 0.4.sp
        )
    }
}

@Composable
private fun HalfSegmentTab(
    label: String,
    active: Boolean,
    dotColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(30.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (active) Color.White else StadiumInset)
            .border(1.dp, if (active) Color.White else StadiumBorder, RoundedCornerShape(8.dp))
            .clickable { onClick() },
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(if (active) dotColor else Color(0xFF64748B))
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            color = if (active) Color(0xFF0F172A) else Color(0xFFCBD5E1),
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun CompactHalfChip(
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(5.dp))
            .background(if (active) Color.White else StadiumInset)
            .border(1.dp, if (active) Color.White else StadiumBorder, RoundedCornerShape(5.dp))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (active) Color(0xFF0F172A) else Color(0xFF94A3B8),
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 9.5.sp
        )
    }
}

@Composable
private fun SplitTimeChip(
    label: String,
    time: String,
    modifier: Modifier = Modifier,
    dark: Boolean = true
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (dark) StadiumInset.copy(alpha = 0.85f) else Color(0xFFF1F5F9))
            .border(1.dp, if (dark) StadiumBorder else BorderLight, RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$label: ",
            color = if (dark) Color(0xFF94A3B8) else TextMuted,
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 9.5.sp
        )
        Text(
            text = time,
            color = if (dark) Color.White else TextPrimary,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 9.5.sp
        )
    }
}

@Composable
private fun RoundStepMiniBtn(
    symbol: String,
    bgColor: Color,
    borderColor: Color,
    textColor: Color,
    testTag: String,
    contentDesc: String,
    onClick: () -> Unit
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
                .size(26.dp)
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
                fontSize = 15.sp
            )
        }
    }
}
