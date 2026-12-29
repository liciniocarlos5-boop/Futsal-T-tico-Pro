package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FutsalUiState
import com.example.data.HalfState
import com.example.data.ScoreboardDesign
import com.example.ui.components.ScoreboardPanel
import com.example.ui.theme.BorderLight
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.toFontFamily

@Composable
fun ScoreboardDesignScreen(
    state: FutsalUiState,
    onSelectDesign: (ScoreboardDesign) -> Unit,
    modifier: Modifier = Modifier
) {
    val previewHalf = HalfState(
        clock = if (state.currentHalf.clock > 0) state.currentHalf.clock else 754,
        homeGoals = if (state.homeGoals > 0 || state.awayGoals > 0) state.currentHalf.homeGoals else 2,
        awayGoals = if (state.homeGoals > 0 || state.awayGoals > 0) state.currentHalf.awayGoals else 1,
        homeFouls = if (state.currentHalf.homeFouls > 0 || state.currentHalf.awayFouls > 0) state.currentHalf.homeFouls else 3,
        awayFouls = if (state.currentHalf.homeFouls > 0 || state.currentHalf.awayFouls > 0) state.currentHalf.awayFouls else 5
    )
    val previewHomeGoals = if (state.homeGoals > 0 || state.awayGoals > 0) state.homeGoals else 2
    val previewAwayGoals = if (state.homeGoals > 0 || state.awayGoals > 0) state.awayGoals else 1

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "design_header") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Design do Placar",
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Escolhe o estilo visual do placar. Todos os modelos mantêm o cronómetro, faltas, Visitado/Visitante, golos sincronizados e as cores escolhidas.",
                        fontSize = 12.sp,
                        color = TextMuted,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        items(ScoreboardDesign.entries, key = { it.name }) { design ->
            val selected = state.scoreboardDesign == design
            val primaryColor = MaterialTheme.colorScheme.primary

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = if (selected) 2.5.dp else 1.dp,
                        color = if (selected) primaryColor else BorderLight,
                        shape = RoundedCornerShape(14.dp)
                    )
                    .clickable { onSelectDesign(design) }
                    .testTag("scoreboard_design_card_${design.name.lowercase()}"),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                shape = RoundedCornerShape(14.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = if (selected) 4.dp else 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(
                                text = design.label,
                                fontFamily = SpaceGroteskFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = TextPrimary
                            )
                            Text(
                                text = design.description,
                                fontSize = 11.5.sp,
                                color = TextMuted,
                                lineHeight = 15.sp
                            )
                        }

                        if (selected) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(primaryColor)
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "Design ativo",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "ATIVO",
                                    color = Color.White,
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.5.sp
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Color(0xFFF1F5F9))
                                    .border(1.dp, BorderLight, RoundedCornerShape(20.dp))
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = "APLICAR",
                                    color = TextPrimary,
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.5.sp
                                )
                            }
                        }
                    }

                    // Live preview with transparent click overlay so tapping selects this design
                    Box(modifier = Modifier.fillMaxWidth()) {
                        ScoreboardPanel(
                            design = design,
                            homeName = state.homeName,
                            awayName = state.awayName,
                            homeGoals = previewHomeGoals,
                            awayGoals = previewAwayGoals,
                            currentHalf = previewHalf,
                            period = state.period,
                            isClockRunning = state.isClockRunning,
                            isPlayingAway = state.isPlayingAway,
                            ledColor = state.ledColor,
                            primaryColor = state.primaryColor,
                            onHomeNameChange = {},
                            onAwayNameChange = {},
                            onHomeGoalChange = {},
                            onAwayGoalChange = {},
                            onCycleHomeFoul = {},
                            onCycleAwayFoul = {},
                            onTogglePeriod = {},
                            onSetPeriod = {},
                            onStartClock = {},
                            onPauseClock = {},
                            onResetClock = {},
                            p1 = previewHalf,
                            p2 = HalfState(clock = if (state.p2.clock > 0) state.p2.clock else 420),
                            matchDate = state.matchDate,
                            jornada = state.jornada.ifBlank { "12" },
                            textFontFamily = state.scoreboardTextFont.toFontFamily(),
                            numberFontFamily = state.scoreboardNumberFont.toFontFamily(),
                            onSetPlayingAway = {}
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable { onSelectDesign(design) }
                        )
                    }
                }
            }
        }
    }
}
