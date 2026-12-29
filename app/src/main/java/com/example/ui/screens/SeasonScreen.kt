package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FutsalUiState
import com.example.data.formatClock
import com.example.ui.theme.ActionBlue
import com.example.ui.theme.ActionGreen
import com.example.ui.theme.ActionRed
import com.example.ui.theme.ActionSlate
import com.example.ui.theme.BorderLight
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.util.ReportGenerator

@Composable
fun SeasonScreen(
    state: FutsalUiState,
    onResetSeason: () -> Unit,
    onOpenOfficialSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showResetDialog by remember { mutableStateOf(false) }

    val visiblePlayers = state.players.filter { it.name.isNotBlank() || it.num.isNotBlank() }
    val totalGoals = visiblePlayers.sumOf { it.seasonGoals }
    val totalSec = visiblePlayers.sumOf { it.seasonSec }
    val topScorer = visiblePlayers.maxByOrNull { it.seasonGoals }?.takeIf { it.seasonGoals > 0 }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "header") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Estatísticas Acumuladas da Época",
                        color = TextPrimary,
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    // KPI strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        KpiTile("GOLOS", totalGoals.toString(), Modifier.weight(1f))
                        KpiTile("TEMPO TOTAL", formatClock(totalSec), Modifier.weight(1f))
                        KpiTile(
                            "MELHOR MARCADOR",
                            topScorer?.let { "#${it.num} (${it.seasonGoals})" } ?: "—",
                            Modifier.weight(1.2f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        DualShareButton(
                            label = "WhatsApp",
                            icon = Icons.Outlined.Share,
                            color = ActionGreen,
                            onClick = {
                                val txt = ReportGenerator.buildSeasonWhatsAppText(state.players)
                                ReportGenerator.shareToWhatsApp(context, txt)
                            },
                            testTag = "season_wa_btn",
                            modifier = Modifier.weight(1f)
                        )
                        DualShareButton(
                            label = "Folha",
                            icon = Icons.Outlined.Description,
                            color = ActionBlue,
                            onClick = onOpenOfficialSheet,
                            testTag = "season_sheet_btn",
                            modifier = Modifier.weight(1f)
                        )
                        DualShareButton(
                            label = "Zerar",
                            icon = Icons.Outlined.RestartAlt,
                            color = ActionSlate,
                            onClick = { showResetDialog = true },
                            testTag = "season_reset_btn",
                            modifier = Modifier.weight(0.9f)
                        )
                    }
                }
            }
        }

        item(key = "table") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SurfaceMuted)
                            .padding(horizontal = 8.dp, vertical = 7.dp)
                    ) {
                        Text("#", modifier = Modifier.width(34.dp), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("Atleta", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("Tempo", modifier = Modifier.width(68.dp), fontWeight = FontWeight.Bold, fontSize = 12.sp, textAlign = TextAlign.End)
                        Text("Golos", modifier = Modifier.width(52.dp), fontWeight = FontWeight.Bold, fontSize = 12.sp, textAlign = TextAlign.End)
                    }
                    HorizontalDivider(color = BorderLight)
                    visiblePlayers.forEachIndexed { idx, p ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (idx % 2 == 1) SurfaceSubtle else SurfaceWhite)
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(p.num, modifier = Modifier.width(34.dp), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(p.name, modifier = Modifier.weight(1f), fontSize = 13.sp, color = TextPrimary)
                            Text(
                                formatClock(p.seasonSec),
                                modifier = Modifier.width(68.dp),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.sp,
                                textAlign = TextAlign.End
                            )
                            Text(
                                p.seasonGoals.toString(),
                                modifier = Modifier.width(52.dp),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = if (p.seasonGoals > 0) MaterialTheme.colorScheme.primary else TextMuted,
                                fontSize = 13.sp,
                                textAlign = TextAlign.End
                            )
                        }
                        HorizontalDivider(color = BorderLight)
                    }
                }
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Zerar época?") },
            text = { Text("Os tempos e golos acumulados da época serão repostos a zero.") },
            confirmButton = {
                TextButton(onClick = {
                    showResetDialog = false
                    onResetSeason()
                }) {
                    Text("Zerar", color = ActionRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun KpiTile(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(SurfaceSubtle, RoundedCornerShape(8.dp))
            .padding(vertical = 8.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            color = MaterialTheme.colorScheme.primary,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 16.sp,
            maxLines = 1
        )
        Text(
            text = label,
            color = TextMuted,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}
