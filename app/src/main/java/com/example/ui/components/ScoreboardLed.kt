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
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LedBgBottom
import com.example.ui.theme.LedBgTop
import com.example.ui.theme.LedBorder
import com.example.ui.theme.LedButtonBg
import com.example.ui.theme.LedButtonBorder
import com.example.ui.theme.LedButtonBorderLight
import com.example.ui.theme.LedDotGreen
import com.example.ui.theme.LedDotOff
import com.example.ui.theme.LedDotRed
import com.example.ui.theme.LedGreen
import com.example.ui.theme.LedLabelText
import com.example.ui.theme.LedSubText
import com.example.ui.theme.SpaceGroteskFontFamily

@Composable
fun ScoreboardLed(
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
    isPlayingAway: Boolean = false,
    onSetPlayingAway: (Boolean) -> Unit = {},
    ledColor: Color = LedGreen,
    textFontFamily: FontFamily = SpaceGroteskFontFamily,
    numberFontFamily: FontFamily = JetBrainsMonoFontFamily,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(elevation = 8.dp, shape = RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.verticalGradient(listOf(LedBgTop, LedBgBottom)))
            .border(2.dp, LedBorder, RoundedCornerShape(14.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // LEFT COLUMN (Our team if VISITADO, Opponent if VISITANTE)
            if (!isPlayingAway) {
                TeamScoreColumn(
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
                    ledColor = ledColor,
                    textFontFamily = textFontFamily,
                    numberFontFamily = numberFontFamily,
                    modifier = Modifier.weight(1f)
                )
            } else {
                TeamScoreColumn(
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
                    ledColor = ledColor,
                    textFontFamily = textFontFamily,
                    numberFontFamily = numberFontFamily,
                    modifier = Modifier.weight(1f)
                )
            }

            // CENTER CLOCK & PERIOD
            Column(
                modifier = Modifier.weight(1.22f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onTogglePeriod() }
                        .background(LedButtonBg.copy(alpha = 0.65f))
                        .border(1.dp, LedButtonBorder, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                        .testTag("period_toggle_btn")
                        .semantics { contentDescription = "Alternar entre 1ª e 2ª Parte" },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${period}ª PARTE",
                        color = if (isClockRunning) ledColor else LedLabelText,
                        fontFamily = textFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 0.6.sp
                    )
                }

                Text(
                    text = formatClock(currentHalf.clock),
                    color = ledColor,
                    fontFamily = numberFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 38.sp,
                    lineHeight = 40.sp,
                    letterSpacing = (-0.8).sp,
                    maxLines = 1,
                    modifier = Modifier
                        .padding(vertical = 2.dp)
                        .testTag("main_clock_text")
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ClockActionButton(
                        label = if (isClockRunning) "PAUSA" else "INICIAR",
                        icon = if (isClockRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        highlighted = isClockRunning,
                        ledColor = ledColor,
                        onClick = { if (isClockRunning) onPauseClock() else onStartClock() },
                        testTag = if (isClockRunning) "clock_pause_btn" else "clock_start_btn",
                        contentDesc = if (isClockRunning) "Pausar cronómetro" else "Iniciar cronómetro"
                    )
                    ClockIconButton(
                        icon = Icons.Filled.Refresh,
                        onClick = onResetClock,
                        testTag = "clock_reset_btn",
                        contentDesc = "Zerar relógio da parte atual"
                    )
                }
            }

            // RIGHT COLUMN (Opponent if VISITADO, Our team if VISITANTE)
            if (!isPlayingAway) {
                TeamScoreColumn(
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
                    ledColor = ledColor,
                    textFontFamily = textFontFamily,
                    numberFontFamily = numberFontFamily,
                    modifier = Modifier.weight(1f)
                )
            } else {
                TeamScoreColumn(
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
                    ledColor = ledColor,
                    textFontFamily = textFontFamily,
                    numberFontFamily = numberFontFamily,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun TeamScoreColumn(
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
    ledColor: Color,
    textFontFamily: FontFamily = SpaceGroteskFontFamily,
    numberFontFamily: FontFamily = JetBrainsMonoFontFamily,
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Compact box holding Visitado / Visitante selector & team name without growing height
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(7.dp))
                .background(if (isOurTeam) ledColor.copy(alpha = 0.10f) else LedButtonBg.copy(alpha = 0.50f))
                .border(
                    width = 1.dp,
                    color = if (isOurTeam) ledColor.copy(alpha = 0.70f) else LedButtonBorder,
                    shape = RoundedCornerShape(7.dp)
                )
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
                        color = if (isOurTeam) ledColor else LedSubText,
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
                        tint = if (isOurTeam) ledColor else LedSubText,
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
                    color = Color.White,
                    fontFamily = textFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    letterSpacing = 0.2.sp,
                    textAlign = TextAlign.Center
                ),
                cursorBrush = SolidColor(ledColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(nameTag)
            )
        }

        Text(
            text = goals.toString(),
            color = ledColor,
            fontFamily = numberFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 36.sp,
            lineHeight = 38.sp,
            modifier = Modifier.testTag(goalsTag)
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ScoreStepButton(
                symbol = "−",
                onClick = { onGoalChange(-1) },
                testTag = minusTag,
                contentDesc = "Reduzir golo $name"
            )
            ScoreStepButton(
                symbol = "+",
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
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                repeat(5) { idx ->
                    val dotColor = when {
                        idx < fouls && idx == 4 -> LedDotRed
                        idx < fouls -> LedDotGreen
                        else -> LedDotOff
                    }
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                            .border(1.dp, LedButtonBorder, CircleShape)
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (fouls >= 5) "10M! $fouls/5" else "FALTAS $fouls/5",
                color = if (fouls >= 5) LedDotRed else LedSubText,
                fontFamily = numberFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp
            )
        }
    }
}

@Composable
private fun ScoreStepButton(
    symbol: String,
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
                .background(LedButtonBg)
                .border(1.dp, LedButtonBorder, RoundedCornerShape(6.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = symbol,
                color = Color.White,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp
            )
        }
    }
}

@Composable
private fun ClockActionButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    highlighted: Boolean,
    ledColor: Color,
    onClick: () -> Unit,
    testTag: String,
    contentDesc: String
) {
    // highlighted == true means clock is running -> button says PAUSA (Red)
    // highlighted == false means clock is paused/stopped -> button says INICIAR (Green)
    val bgColor = if (highlighted) Color(0xFFDC2626) else Color(0xFF16A34A)
    val borderColor = if (highlighted) Color(0xFFF87171) else Color(0xFF4ADE80)
    val contentColor = Color.White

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
                tint = contentColor,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                color = contentColor,
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun ClockIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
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
                .background(LedButtonBg)
                .border(1.dp, LedButtonBorderLight, RoundedCornerShape(6.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color(0xFFE2E8F0),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
