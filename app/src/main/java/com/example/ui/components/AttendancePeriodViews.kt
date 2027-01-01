package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AttendanceMark
import com.example.data.AttendanceSummaryRow
import com.example.ui.theme.ActionGreen
import com.example.ui.theme.ActionRed
import com.example.ui.theme.BorderLight
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.AttendanceDateUtils
import com.example.util.WeekDayInfo

private val JustifiedAmber = Color(0xFFD97706)

@Composable
fun WeekNavigatorBar(
    weekStartIso: String,
    isCurrentWeek: Boolean,
    onPrevWeek: () -> Unit,
    onGoToday: () -> Unit,
    onNextWeek: () -> Unit,
    modifier: Modifier = Modifier
) {
    val label = AttendanceDateUtils.formatWeekRangeLabel(weekStartIso)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(SurfaceSubtle)
            .border(1.dp, BorderSlate, RoundedCornerShape(8.dp))
            .padding(horizontal = 2.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clickable { onPrevWeek() }
                .testTag("att_prev_week_btn")
                .semantics { contentDescription = "Semana anterior" },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = null,
                tint = TextPrimary,
                modifier = Modifier.size(22.dp)
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = TextPrimary,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
            if (!isCurrentWeek) {
                Text(
                    text = "Toca em Hoje para voltar",
                    fontSize = 9.5.sp,
                    color = TextMuted,
                    maxLines = 1
                )
            }
        }

        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clickable { onGoToday() }
                .testTag("att_today_btn")
                .semantics { contentDescription = "Ir para a semana atual" },
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (isCurrentWeek) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f) else MaterialTheme.colorScheme.primary)
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Hoje",
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = if (isCurrentWeek) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onPrimary,
                    maxLines = 1
                )
            }
        }

        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clickable { onNextWeek() }
                .testTag("att_next_week_btn")
                .semantics { contentDescription = "Próxima semana" },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = TextPrimary,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
fun MonthNavigatorBar(
    year: Int,
    month: Int,
    activeDaysCount: Int,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(SurfaceSubtle)
            .border(1.dp, BorderSlate, RoundedCornerShape(8.dp))
            .padding(horizontal = 2.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clickable { onPrevMonth() }
                .testTag("att_prev_month_btn")
                .semantics { contentDescription = "Mês anterior" },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = null,
                tint = TextPrimary,
                modifier = Modifier.size(22.dp)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = AttendanceDateUtils.formatMonthYearLabel(year, month),
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = TextPrimary
            )
            Text(
                text = "$activeDaysCount dia${if (activeDaysCount == 1) "" else "s"} com registo",
                fontSize = 10.sp,
                color = TextMuted
            )
        }

        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clickable { onNextMonth() }
                .testTag("att_next_month_btn")
                .semantics { contentDescription = "Mês seguinte" },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = TextPrimary,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
fun WeekDaysMarkGrid(
    slot: Int,
    athleteName: String,
    weekStartIso: String,
    weekDays: List<WeekDayInfo>,
    records: Map<String, AttendanceMark>,
    onCycleDayMark: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceSubtle)
            .padding(horizontal = 3.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        weekDays.forEach { day ->
            val mark = records[AttendanceDateUtils.recordKey(weekStartIso, slot, day.dayIndex)]
                ?: AttendanceMark.NONE
            val accent = when (mark) {
                AttendanceMark.NONE -> TextMuted
                AttendanceMark.PRESENT -> ActionGreen
                AttendanceMark.JUSTIFIED -> JustifiedAmber
                AttendanceMark.ABSENT -> ActionRed
            }
            val bg = when (mark) {
                AttendanceMark.NONE -> SurfaceWhite
                AttendanceMark.PRESENT -> ActionGreen.copy(alpha = 0.14f)
                AttendanceMark.JUSTIFIED -> JustifiedAmber.copy(alpha = 0.14f)
                AttendanceMark.ABSENT -> ActionRed.copy(alpha = 0.14f)
            }
            val borderCol = when (mark) {
                AttendanceMark.NONE -> BorderLight
                else -> accent
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(6.dp))
                    .background(bg)
                    .border(1.dp, borderCol, RoundedCornerShape(6.dp))
                    .clickable { onCycleDayMark(day.dayIndex) }
                    .padding(vertical = 3.dp)
                    .testTag("att_day_${slot}_${day.dayIndex}")
                    .semantics {
                        contentDescription = "$athleteName ${day.shortName} ${day.dayNumber}: ${mark.label}"
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text(
                    text = day.shortName,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    lineHeight = 10.sp,
                    maxLines = 1
                )
                Text(
                    text = day.dayNumber,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextMuted,
                    lineHeight = 10.sp,
                    maxLines = 1
                )
                Text(
                    text = mark.symbol,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = accent,
                    lineHeight = 14.sp,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun RealAttendanceSummaryTable(
    title: String,
    subtitle: String,
    rows: List<AttendanceSummaryRow>
) {
    val totalP = rows.sumOf { it.presentCount }
    val totalJ = rows.sumOf { it.justifiedCount }
    val totalF = rows.sumOf { it.absentCount }
    val totalSessions = totalP + totalJ + totalF
    val totalPct = if (totalSessions > 0) "${((totalP * 100f) / totalSessions).toInt()}%" else "—"

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = title,
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = TextPrimary
            )
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = TextMuted,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceMuted)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("#", modifier = Modifier.width(30.dp), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                Text("Atleta", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                Text("✔", modifier = Modifier.width(30.dp), fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = TextAlign.Center, color = ActionGreen)
                Text("J", modifier = Modifier.width(30.dp), fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = TextAlign.Center, color = JustifiedAmber)
                Text("✖", modifier = Modifier.width(30.dp), fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = TextAlign.Center, color = ActionRed)
                Text("%", modifier = Modifier.width(44.dp), fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = TextAlign.End)
            }
            HorizontalDivider(color = BorderLight)
            rows.forEachIndexed { idx, r ->
                val pct = if (r.totalSessions > 0) "${r.attendancePercent}%" else "—"
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (idx % 2 == 1) SurfaceSubtle else SurfaceWhite)
                        .padding(horizontal = 8.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(r.num, modifier = Modifier.width(30.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(r.name, modifier = Modifier.weight(1f), fontSize = 12.sp, color = TextPrimary, maxLines = 1)
                    Text("${r.presentCount}", modifier = Modifier.width(30.dp), fontSize = 12.sp, textAlign = TextAlign.Center, color = ActionGreen, fontWeight = if (r.presentCount > 0) FontWeight.Bold else FontWeight.Normal)
                    Text("${r.justifiedCount}", modifier = Modifier.width(30.dp), fontSize = 12.sp, textAlign = TextAlign.Center, color = JustifiedAmber, fontWeight = if (r.justifiedCount > 0) FontWeight.Bold else FontWeight.Normal)
                    Text("${r.absentCount}", modifier = Modifier.width(30.dp), fontSize = 12.sp, textAlign = TextAlign.Center, color = ActionRed, fontWeight = if (r.absentCount > 0) FontWeight.Bold else FontWeight.Normal)
                    Text(pct, modifier = Modifier.width(44.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.End, color = if (r.totalSessions > 0) TextPrimary else TextMuted)
                }
                HorizontalDivider(color = BorderLight)
            }
            // Totals footer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceMuted)
                    .padding(horizontal = 8.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("", modifier = Modifier.width(30.dp))
                Text("TOTAL", modifier = Modifier.weight(1f), fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                Text("$totalP", modifier = Modifier.width(30.dp), fontSize = 11.5.sp, textAlign = TextAlign.Center, color = ActionGreen, fontWeight = FontWeight.ExtraBold)
                Text("$totalJ", modifier = Modifier.width(30.dp), fontSize = 11.5.sp, textAlign = TextAlign.Center, color = JustifiedAmber, fontWeight = FontWeight.ExtraBold)
                Text("$totalF", modifier = Modifier.width(30.dp), fontSize = 11.5.sp, textAlign = TextAlign.Center, color = ActionRed, fontWeight = FontWeight.ExtraBold)
                Text(totalPct, modifier = Modifier.width(44.dp), fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.End, color = TextPrimary)
            }
        }
    }
}
