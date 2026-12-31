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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AttendanceMark
import com.example.data.AttendancePlayer
import com.example.data.AttendanceTab
import com.example.data.FutsalUiState
import com.example.ui.theme.ActionBlue
import com.example.ui.theme.ActionGreen
import com.example.ui.theme.ActionRed
import com.example.ui.theme.BorderLight
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.GrActiveBorder
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JerseyGkGold
import com.example.ui.theme.JerseyInkDark
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.ReportGenerator

@Composable
fun AttendanceScreen(
    state: FutsalUiState,
    onSwitchTab: (AttendanceTab) -> Unit,
    onToggleLockAll: () -> Unit,
    onToggleLock: (Int) -> Unit,
    onUpdateNum: (Int, String) -> Unit,
    onUpdateName: (Int, String) -> Unit,
    onToggleGr: (Int) -> Unit,
    onCycleMark: (Int) -> Unit,
    onToggleConvocado: (Int) -> Unit,
    onApplyConvocados: () -> Unit,
    onClearAll: () -> Unit,
    onOpenOfficialSheet: (String) -> Unit,
    onUpdateShiftLimit: (Int, Int) -> Unit = { _, _ -> },
    onApplyShiftLimitAll: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showClearDialog by remember { mutableStateOf(false) }
    var editingShiftAthlete by remember { mutableStateOf<AttendancePlayer?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "header") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    // Sub-tabs
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AttendanceTab.entries.forEach { tab ->
                            val selected = state.attendanceTab == tab
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) MaterialTheme.colorScheme.primary else SurfaceMuted)
                                    .clickable { onSwitchTab(tab) }
                                    .padding(vertical = 10.dp)
                                    .testTag("att_tab_${tab.name.lowercase()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = tab.label,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else TextSecondary,
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (state.attendanceTab == AttendanceTab.SEMANAL) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Convocados (${state.convocadosCount}/14)",
                                color = TextPrimary,
                                fontFamily = SpaceGroteskFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                SmallOutlineAction(
                                    label = if (state.allAttendanceUnlocked) "Bloquear" else "Editar Todos",
                                    icon = if (state.allAttendanceUnlocked) Icons.Filled.LockOpen else Icons.Filled.Lock,
                                    onClick = onToggleLockAll,
                                    testTag = "att_lock_all_btn"
                                )
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(ActionRed)
                                        .clickable { showClearDialog = true }
                                        .padding(horizontal = 8.dp, vertical = 6.dp)
                                        .testTag("att_clear_all_btn"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            Icons.Outlined.DeleteOutline,
                                            contentDescription = "Apagar Tudo",
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "Apagar Tudo",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = onApplyConvocados,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("apply_convocados_btn")
                        ) {
                            Icon(Icons.Outlined.SportsSoccer, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Passar Convocados p/ Jogo",
                                fontFamily = SpaceGroteskFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    // Dual WA / Folha Oficial buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        DualShareButton(
                            label = "WhatsApp",
                            icon = Icons.Outlined.Share,
                            color = ActionGreen,
                            onClick = {
                                val txt = ReportGenerator.buildAttendanceWhatsAppText(
                                    state.attendanceTab.label,
                                    state.attendance
                                )
                                ReportGenerator.shareToWhatsApp(context, txt)
                            },
                            testTag = "att_wa_btn",
                            modifier = Modifier.weight(1f)
                        )
                        DualShareButton(
                            label = "Folha Oficial",
                            icon = Icons.Outlined.Description,
                            color = ActionBlue,
                            onClick = { onOpenOfficialSheet(state.attendanceTab.label) },
                            testTag = "att_sheet_btn",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        if (state.attendanceTab == AttendanceTab.SEMANAL) {
            items(state.attendance, key = { it.slot }) { athlete ->
                AttendanceRowCard(
                    athlete = athlete,
                    onUpdateNum = { onUpdateNum(athlete.slot, it) },
                    onUpdateName = { onUpdateName(athlete.slot, it) },
                    onToggleGr = { onToggleGr(athlete.slot) },
                    onToggleLock = { onToggleLock(athlete.slot) },
                    onCycleMark = { onCycleMark(athlete.slot) },
                    onToggleConvocado = { onToggleConvocado(athlete.slot) },
                    onEditShiftLimit = { editingShiftAthlete = athlete }
                )
            }
        } else {
            item(key = "summary_table") {
                AttendanceSummaryTable(attendance = state.attendance, tipo = state.attendanceTab.label)
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Apagar todos os dados?") },
            text = {
                Text("Apaga todos os dados das Presenças e limpa também os nomes e números da Ficha de Jogo.")
            },
            confirmButton = {
                TextButton(onClick = {
                    showClearDialog = false
                    onClearAll()
                }) {
                    Text("Apagar", color = ActionRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    editingShiftAthlete?.let { target ->
        ShiftLimitDialog(
            athlete = target,
            onSaveSingle = { seconds ->
                editingShiftAthlete = null
                onUpdateShiftLimit(target.slot, seconds)
            },
            onApplyAll = { seconds ->
                editingShiftAthlete = null
                onApplyShiftLimitAll(seconds)
            },
            onDismiss = { editingShiftAthlete = null }
        )
    }
}

@Composable
private fun AttendanceRowCard(
    athlete: AttendancePlayer,
    onUpdateNum: (String) -> Unit,
    onUpdateName: (String) -> Unit,
    onToggleGr: () -> Unit,
    onToggleLock: () -> Unit,
    onCycleMark: () -> Unit,
    onToggleConvocado: () -> Unit,
    onEditShiftLimit: () -> Unit
) {
    val editable = !athlete.locked
    val fieldBg = if (editable) SurfaceWhite else SurfaceSubtle

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            // Shirt number
            BasicTextField(
                value = athlete.num,
                onValueChange = { if (it.length <= 3) onUpdateNum(it) },
                enabled = editable,
                singleLine = true,
                textStyle = TextStyle(
                    color = if (editable) TextPrimary else TextSecondary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                ),
                modifier = Modifier
                    .width(32.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(fieldBg)
                    .border(1.dp, BorderSlate, RoundedCornerShape(6.dp))
                    .padding(vertical = 8.dp)
            )

            // GR toggle
            Box(
                modifier = if (editable) {
                    Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { onToggleGr() }
                        .semantics { contentDescription = "Alternar Guarda-Redes ${athlete.name}" }
                } else {
                    Modifier.padding(horizontal = 3.dp)
                },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (athlete.isGr) JerseyGkGold else SurfaceSubtle)
                        .border(
                            1.dp,
                            if (athlete.isGr) GrActiveBorder else BorderSlate,
                            RoundedCornerShape(6.dp)
                        )
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "GR",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (athlete.isGr) JerseyInkDark else TextMuted
                    )
                }
            }

            // Name
            BasicTextField(
                value = athlete.name,
                onValueChange = onUpdateName,
                enabled = editable,
                singleLine = true,
                textStyle = TextStyle(
                    color = if (editable) TextPrimary else TextSecondary,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                ),
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(6.dp))
                    .background(fieldBg)
                    .border(1.dp, BorderSlate, RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp, vertical = 8.dp)
            )

            // Lock button
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable { onToggleLock() }
                    .semantics { contentDescription = if (editable) "Bloquear linha" else "Desbloquear linha" },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (editable) Icons.Filled.LockOpen else Icons.Filled.Lock,
                    contentDescription = null,
                    tint = if (editable) MaterialTheme.colorScheme.primary else TextMuted,
                    modifier = Modifier.size(18.dp)
                )
            }

            // Mark cycle button (✔ / J / ✖)
            val markColor = when (athlete.mark) {
                AttendanceMark.PRESENT -> ActionGreen
                AttendanceMark.JUSTIFIED -> Color(0xFFD97706)
                AttendanceMark.ABSENT -> ActionRed
            }
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable { onCycleMark() }
                    .semantics { contentDescription = "Estado ${athlete.mark.label}" },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 30.dp, height = 30.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(markColor.copy(alpha = 0.14f))
                        .border(1.dp, markColor, RoundedCornerShape(6.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = athlete.mark.symbol,
                        color = markColor,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    )
                }
            }

            // Inline consecutive shift timer icon (only for convocados)
            if (athlete.convocado) {
                val hasLimit = athlete.shiftLimitSec > 0
                val compactLabel = if (athlete.shiftLimitSec % 60 == 0) {
                    "${athlete.shiftLimitSec / 60}m"
                } else {
                    com.example.data.formatClock(athlete.shiftLimitSec)
                }
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { onEditShiftLimit() }
                        .testTag("att_shift_btn_${athlete.slot}")
                        .semantics {
                            contentDescription = if (hasLimit) {
                                "Tempo de jogo seguido ${com.example.data.formatClock(athlete.shiftLimitSec)} para ${athlete.name}"
                            } else {
                                "Definir tempo de jogo seguido para ${athlete.name}"
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (hasLimit) {
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFFFFBEB))
                                .border(1.dp, Color(0xFFF59E0B), RoundedCornerShape(6.dp))
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Timer,
                                contentDescription = null,
                                tint = Color(0xFFD97706),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = compactLabel,
                                color = Color(0xFF92400E),
                                fontFamily = SpaceGroteskFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 9.sp,
                                lineHeight = 10.sp,
                                maxLines = 1
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(SurfaceSubtle)
                                .border(1.dp, BorderSlate, RoundedCornerShape(6.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Timer,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }
            }

            // Convocado checkbox
            Checkbox(
                checked = athlete.convocado,
                onCheckedChange = { onToggleConvocado() },
                colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary)
            )
        }
    }
}

@Composable
private fun ShiftLimitDialog(
    athlete: AttendancePlayer,
    onSaveSingle: (Int) -> Unit,
    onApplyAll: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedSec by remember(athlete.slot, athlete.shiftLimitSec) {
        mutableStateOf(athlete.shiftLimitSec)
    }
    val presets = listOf(0, 120, 180, 240, 300, 360, 480, 600)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Timer,
                    contentDescription = null,
                    tint = Color(0xFFD97706)
                )
                Column {
                    Text(
                        text = "Tempo de Jogo Seguido",
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "#${athlete.num.ifBlank { "-" }} ${athlete.name.ifBlank { "Atleta" }}",
                        fontSize = 12.sp,
                        color = TextSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Ao atingir este tempo seguido em campo, o atleta começa a piscar com sinal luminoso no jogo.",
                    fontSize = 12.sp,
                    color = TextMuted
                )

                // Steppers + readout
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(SurfaceSubtle)
                        .border(1.dp, BorderSlate, RoundedCornerShape(10.dp))
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(
                        onClick = { selectedSec = (selectedSec - 30).coerceAtLeast(0) },
                        modifier = Modifier.testTag("shift_minus_30_btn")
                    ) {
                        Text("−30s", fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = if (selectedSec == 0) "OFF" else com.example.data.formatClock(selectedSec),
                        fontFamily = com.example.ui.theme.JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 22.sp,
                        color = if (selectedSec == 0) TextMuted else Color(0xFFD97706)
                    )
                    TextButton(
                        onClick = { selectedSec = (selectedSec + 30).coerceAtMost(3600) },
                        modifier = Modifier.testTag("shift_plus_30_btn")
                    ) {
                        Text("+30s", fontWeight = FontWeight.Bold)
                    }
                }

                // Quick presets (2 rows of 4)
                presets.chunked(4).forEach { rowPresets ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        rowPresets.forEach { sec ->
                            val active = selectedSec == sec
                            val label = if (sec == 0) "Off" else "${sec / 60}m"
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (active) Color(0xFFD97706) else SurfaceSubtle)
                                    .border(
                                        1.dp,
                                        if (active) Color(0xFFB45309) else BorderSlate,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { selectedSec = sec }
                                    .padding(vertical = 8.dp)
                                    .testTag("shift_preset_${sec}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (active) Color.White else TextPrimary,
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }

                TextButton(
                    onClick = { onApplyAll(selectedSec) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("shift_apply_all_btn")
                ) {
                    Text(
                        text = "Aplicar a todos os convocados",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSaveSingle(selectedSec) },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier.testTag("shift_save_btn")
            ) {
                Text("Guardar", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
private fun AttendanceSummaryTable(attendance: List<AttendancePlayer>, tipo: String) {
    val visible = attendance.filter { it.name.isNotBlank() }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = "Resumo $tipo (${visible.size} atletas)",
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = TextPrimary,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            // Table header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceMuted)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Text("#", modifier = Modifier.width(30.dp), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                Text("Atleta", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                Text("✔", modifier = Modifier.width(28.dp), fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = TextAlign.Center)
                Text("J", modifier = Modifier.width(28.dp), fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = TextAlign.Center)
                Text("✖", modifier = Modifier.width(28.dp), fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = TextAlign.Center)
                Text("%", modifier = Modifier.width(42.dp), fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = TextAlign.End)
            }
            HorizontalDivider(color = BorderLight)
            visible.forEachIndexed { idx, a ->
                val p = if (a.mark == AttendanceMark.PRESENT) 1 else 0
                val j = if (a.mark == AttendanceMark.JUSTIFIED) 1 else 0
                val f = if (a.mark == AttendanceMark.ABSENT) 1 else 0
                val pct = if (p == 1) "100%" else "0%"
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (idx % 2 == 1) SurfaceSubtle else SurfaceWhite)
                        .padding(horizontal = 8.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(a.num, modifier = Modifier.width(30.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(a.name, modifier = Modifier.weight(1f), fontSize = 12.sp, color = TextPrimary)
                    Text("$p", modifier = Modifier.width(28.dp), fontSize = 12.sp, textAlign = TextAlign.Center, color = ActionGreen)
                    Text("$j", modifier = Modifier.width(28.dp), fontSize = 12.sp, textAlign = TextAlign.Center, color = Color(0xFFD97706))
                    Text("$f", modifier = Modifier.width(28.dp), fontSize = 12.sp, textAlign = TextAlign.Center, color = ActionRed)
                    Text(pct, modifier = Modifier.width(42.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
                }
                HorizontalDivider(color = BorderLight)
            }
        }
    }
}

@Composable
internal fun SmallOutlineAction(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    testTag: String
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(8.dp))
            .background(SurfaceSubtle)
            .border(1.dp, BorderSlate, RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(icon, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(14.dp))
            Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        }
    }
}

@Composable
internal fun DualShareButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(color)
            .clickable { onClick() }
            .padding(horizontal = 8.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
            Text(
                text = label,
                color = Color.White,
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                maxLines = 1
            )
        }
    }
}
