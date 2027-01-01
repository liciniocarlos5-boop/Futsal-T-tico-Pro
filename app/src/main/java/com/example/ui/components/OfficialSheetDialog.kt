package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Print
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.OfficialSheetContent
import com.example.data.SheetPreviewData
import com.example.data.formatCards
import com.example.data.formatClock
import com.example.ui.theme.ActionBlue
import com.example.ui.theme.ActionSlate
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.ReportGenerator

@Composable
fun OfficialSheetDialog(
    sheet: OfficialSheetContent,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xE00F172A))
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(12.dp)
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(ActionBlue)
                        .clickable { ReportGenerator.printOfficialSheet(context, sheet) }
                        .padding(horizontal = 14.dp)
                        .testTag("sheet_print_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Filled.Print, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Imprimir / Guardar PDF",
                            color = Color.White,
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(ActionSlate)
                        .clickable { onDismiss() }
                        .padding(horizontal = 14.dp)
                        .testTag("sheet_close_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Text("Fechar", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // A4 Sheet Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(SurfaceWhite)
                    .verticalScroll(rememberScrollState())
                    .padding(14.dp)
            ) {
                when (val data = sheet.previewData) {
                    is SheetPreviewData.GameReport -> GameReportPreview(data)
                    is SheetPreviewData.AttendanceReport -> AttendanceReportPreview(data)
                    is SheetPreviewData.ContactsReport -> ContactsReportPreview(data)
                    is SheetPreviewData.SeasonReport -> SeasonReportPreview(data)
                }
            }
        }
    }
}

@Composable
private fun GameReportPreview(data: SheetPreviewData.GameReport) {
    val isAway = data.isPlayingAway
    val leftName = if (isAway) data.awayName else data.homeName
    val rightName = if (isAway) data.homeName else data.awayName
    val leftTotal = if (isAway) data.awayTotal else data.homeTotal
    val rightTotal = if (isAway) data.homeTotal else data.awayTotal
    val p1LeftG = if (isAway) data.p1.awayGoals else data.p1.homeGoals
    val p1RightG = if (isAway) data.p1.homeGoals else data.p1.awayGoals
    val p2LeftG = if (isAway) data.p2.awayGoals else data.p2.homeGoals
    val p2RightG = if (isAway) data.p2.homeGoals else data.p2.awayGoals
    val p1LeftF = if (isAway) data.p1.awayFouls else data.p1.homeFouls
    val p1RightF = if (isAway) data.p1.homeFouls else data.p1.awayFouls
    val p2LeftF = if (isAway) data.p2.awayFouls else data.p2.homeFouls
    val p2RightF = if (isAway) data.p2.homeFouls else data.p2.awayFouls
    val venueLabel = if (isAway) "Jogo Fora" else "Jogo em Casa"
    val jornadaSuffix = if (data.jornada.isNotBlank()) " — JORNADA ${data.jornada.uppercase()}" else ""

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "RELATÓRIO FINAL DE JOGO$jornadaSuffix — $leftName vs $rightName",
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = TextPrimary
        )
        HorizontalDivider(thickness = 2.dp, color = TextPrimary)
        val metaText = buildList {
            if (data.matchDate.isNotBlank()) add("Data: ${data.matchDate}")
            if (data.jornada.isNotBlank()) add("Jornada: ${data.jornada}")
        }.joinToString("  •  ")
        if (metaText.isNotEmpty()) {
            Text(
                text = metaText,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = TextPrimary
            )
        }
        Text(
            text = "Resultado Final: $leftName $leftTotal - $rightTotal $rightName ($venueLabel)",
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = TextPrimary
        )

        // Summary table
        Column(modifier = Modifier.border(1.dp, BorderSlate)) {
            SheetRow(listOf("Período", "Parcial", "Tempo", "Faltas"), header = true)
            SheetRow(
                listOf(
                    "1ª Parte",
                    "$p1LeftG - $p1RightG",
                    formatClock(data.p1.clock),
                    "$p1LeftF/5 vs $p1RightF/5"
                )
            )
            SheetRow(
                listOf(
                    "2ª Parte",
                    "$p2LeftG - $p2RightG",
                    formatClock(data.p2.clock),
                    "$p2LeftF/5 vs $p2RightF/5"
                )
            )
            SheetRow(
                listOf(
                    "Total Final",
                    "$leftTotal - $rightTotal",
                    formatClock(data.p1.clock + data.p2.clock),
                    "${p1LeftF + p2LeftF} vs ${p1RightF + p2RightF}"
                ),
                boldRow = true
            )
        }

        // Players table (horizontally scrollable for compact screens)
        Column(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .border(1.dp, BorderSlate)
        ) {
            SheetFixedRow(
                listOf("#" to 32.dp, "Função" to 52.dp, "Atleta" to 96.dp, "1ªP" to 46.dp, "2ªP" to 46.dp, "Total" to 48.dp, "Golos" to 62.dp, "Cartões" to 68.dp),
                header = true
            )
            data.players.forEachIndexed { idx, p ->
                if (p.name.isNotBlank() || p.num.isNotBlank()) {
                    val role = if (idx == 0 || p.isGr) "GR" else "Campo"
                    SheetFixedRow(
                        listOf(
                            p.num to 32.dp,
                            role to 52.dp,
                            p.name to 96.dp,
                            formatClock(p.p1Sec) to 46.dp,
                            formatClock(p.p2Sec) to 46.dp,
                            formatClock(p.sec) to 48.dp,
                            "${p.goals} (${p.p1Goals}+${p.p2Goals})" to 62.dp,
                            formatCards(p) to 68.dp
                        )
                    )
                }
            }
        }

        if (data.goalLog.isNotEmpty()) {
            Text(
                text = "Marcadores: " + data.goalLog.joinToString(" | ") {
                    "${it.period}ªP ${it.min} — #${it.num} ${it.name}"
                },
                fontSize = 11.sp,
                color = TextPrimary,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun AttendanceReportPreview(data: SheetPreviewData.AttendanceReport) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "FOLHA OFICIAL DE PRESENÇAS — ${data.tipo.uppercase()}",
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = TextPrimary
        )
        Text(
            text = data.periodLabel,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextSecondary
        )
        HorizontalDivider(thickness = 2.dp, color = TextPrimary)
        if (data.weekStartIso.isNotBlank()) {
            val days = com.example.util.AttendanceDateUtils.weekDays(data.weekStartIso)
            val cols = buildList {
                add("#" to 32.dp)
                add("Atleta" to 110.dp)
                days.forEach { d -> add("${d.shortName} ${d.dayNumber}" to 48.dp) }
                add("Conv." to 48.dp)
            }
            Column(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .border(1.dp, BorderSlate)
            ) {
                SheetFixedRow(cols, header = true)
                data.rows.forEach { a ->
                    val cells = buildList {
                        add(a.num to 32.dp)
                        add(a.name to 110.dp)
                        days.forEach { d ->
                            val m = data.weekRecords[
                                com.example.util.AttendanceDateUtils.recordKey(data.weekStartIso, a.slot, d.dayIndex)
                            ] ?: com.example.data.AttendanceMark.NONE
                            add(m.symbol to 48.dp)
                        }
                        add((if (a.convocado) "Sim" else "Não") to 48.dp)
                    }
                    SheetFixedRow(cells)
                }
            }
            Text(
                text = "Legenda: ✔ Presente | J Justificada | ✖ Falta | — Sem atividade",
                fontSize = 10.sp,
                color = TextSecondary
            )
        } else {
            Column(modifier = Modifier.border(1.dp, BorderSlate)) {
                SheetRow(listOf("#", "Atleta", "✔", "J", "✖", "%"), header = true)
                data.summaryRows.forEach { r ->
                    val pct = if (r.totalSessions > 0) "${r.attendancePercent}%" else "—"
                    SheetRow(
                        listOf(
                            r.num,
                            r.name,
                            "${r.presentCount}",
                            "${r.justifiedCount}",
                            "${r.absentCount}",
                            pct
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun ContactsReportPreview(data: SheetPreviewData.ContactsReport) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "FOLHA OFICIAL DE CONTACTOS & EMERGÊNCIA",
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = TextPrimary
        )
        HorizontalDivider(thickness = 2.dp, color = TextPrimary)
        Text("Emergência Nacional: 112 | SNS 24: 808 24 24 24", fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Column(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .border(1.dp, BorderSlate)
        ) {
            SheetFixedRow(
                listOf("Atleta" to 110.dp, "Relação" to 92.dp, "Principal" to 84.dp, "Emergência" to 84.dp, "Obs." to 110.dp),
                header = true
            )
            data.rows.forEach { c ->
                SheetFixedRow(
                    listOf(
                        c.name to 110.dp,
                        c.relation to 92.dp,
                        c.phone1 to 84.dp,
                        c.phone2 to 84.dp,
                        c.notes to 110.dp
                    )
                )
            }
        }
    }
}

@Composable
private fun SeasonReportPreview(data: SheetPreviewData.SeasonReport) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "RELATÓRIO OFICIAL DA ÉPOCA",
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = TextPrimary
        )
        HorizontalDivider(thickness = 2.dp, color = TextPrimary)
        Column(modifier = Modifier.border(1.dp, BorderSlate)) {
            SheetRow(listOf("#", "Atleta", "Tempo", "Golos"), header = true)
            data.players.forEach { p ->
                SheetRow(listOf(p.num, p.name, formatClock(p.seasonSec), p.seasonGoals.toString()))
            }
        }
    }
}

@Composable
private fun SheetRow(cells: List<String>, header: Boolean = false, boldRow: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (header || boldRow) SurfaceMuted else SurfaceWhite)
            .padding(horizontal = 6.dp, vertical = 5.dp)
    ) {
        cells.forEachIndexed { idx, txt ->
            Text(
                text = txt,
                fontSize = 11.sp,
                fontWeight = if (header || boldRow || idx == 0) FontWeight.Bold else FontWeight.Normal,
                color = TextPrimary,
                modifier = Modifier.weight(1f)
            )
        }
    }
    HorizontalDivider(color = BorderSlate)
}

@Composable
private fun SheetFixedRow(cells: List<Pair<String, androidx.compose.ui.unit.Dp>>, header: Boolean = false) {
    Row(
        modifier = Modifier
            .background(if (header) SurfaceMuted else SurfaceWhite)
            .padding(horizontal = 4.dp, vertical = 5.dp)
    ) {
        cells.forEach { (txt, width) ->
            Text(
                text = txt,
                fontSize = 10.sp,
                fontWeight = if (header) FontWeight.Bold else FontWeight.Normal,
                color = TextPrimary,
                modifier = Modifier
                    .width(width)
                    .padding(horizontal = 2.dp),
                maxLines = 2
            )
        }
    }
    HorizontalDivider(color = BorderSlate)
}
