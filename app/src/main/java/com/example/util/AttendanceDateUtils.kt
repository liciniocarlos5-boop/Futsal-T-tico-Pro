package com.example.util

import com.example.data.AttendanceMark
import com.example.data.AttendancePlayer
import com.example.data.AttendanceSummaryRow
import java.util.Calendar
import java.util.Locale

data class WeekDayInfo(
    val dayIndex: Int, // 0 = Seg .. 6 = Dom
    val shortName: String,
    val dayNumber: String,
    val isoDate: String,
    val year: Int,
    val month: Int // 1..12
)

object AttendanceDateUtils {

    private val DAY_SHORT_NAMES = arrayOf("Seg", "Ter", "Qua", "Qui", "Sex", "Sáb", "Dom")
    private val MONTH_NAMES_PT = arrayOf(
        "Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho",
        "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro"
    )

    fun recordKey(weekStartIso: String, slot: Int, dayIndex: Int): String =
        "$weekStartIso|$slot|$dayIndex"

    fun parseRecordKey(key: String): Triple<String, Int, Int>? {
        val parts = key.split('|')
        if (parts.size != 3) return null
        val weekIso = parts[0]
        val slot = parts[1].toIntOrNull() ?: return null
        val dayIndex = parts[2].toIntOrNull() ?: return null
        if (dayIndex !in 0..6 || !isValidIsoDate(weekIso)) return null
        return Triple(weekIso, slot, dayIndex)
    }

    fun isValidIsoDate(iso: String): Boolean {
        val parts = iso.split('-')
        if (parts.size != 3) return false
        val y = parts[0].toIntOrNull() ?: return false
        val m = parts[1].toIntOrNull() ?: return false
        val d = parts[2].toIntOrNull() ?: return false
        return y in 2000..2100 && m in 1..12 && d in 1..31
    }

    fun currentWeekStartIso(nowMillis: Long = System.currentTimeMillis()): String {
        val cal = newCalendar().apply {
            timeInMillis = nowMillis
            clearTime()
        }
        return formatIso(mondayOf(cal))
    }

    fun currentYearMonth(nowMillis: Long = System.currentTimeMillis()): Pair<Int, Int> {
        val cal = newCalendar().apply { timeInMillis = nowMillis }
        return cal.get(Calendar.YEAR) to (cal.get(Calendar.MONTH) + 1)
    }

    fun shiftWeek(weekStartIso: String, deltaWeeks: Int): String {
        val cal = parseIsoToCalendar(weekStartIso) ?: mondayOf(newCalendar())
        cal.add(Calendar.DAY_OF_YEAR, deltaWeeks * 7)
        return formatIso(mondayOf(cal))
    }

    fun shiftMonth(year: Int, month: Int, deltaMonths: Int): Pair<Int, Int> {
        val cal = newCalendar().apply {
            clear()
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, (month - 1).coerceIn(0, 11))
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, deltaMonths)
        }
        return cal.get(Calendar.YEAR) to (cal.get(Calendar.MONTH) + 1)
    }

    fun weekDays(weekStartIso: String): List<WeekDayInfo> {
        val monday = parseIsoToCalendar(weekStartIso)?.let { mondayOf(it) } ?: mondayOf(newCalendar())
        return (0..6).map { idx ->
            val cal = (monday.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, idx)
            }
            WeekDayInfo(
                dayIndex = idx,
                shortName = DAY_SHORT_NAMES[idx],
                dayNumber = String.format(Locale.US, "%02d", cal.get(Calendar.DAY_OF_MONTH)),
                isoDate = formatIso(cal),
                year = cal.get(Calendar.YEAR),
                month = cal.get(Calendar.MONTH) + 1
            )
        }
    }

    fun formatWeekRangeLabel(weekStartIso: String): String {
        val days = weekDays(weekStartIso)
        val start = days.first()
        val end = days.last()
        val startMonth = String.format(Locale.US, "%02d", start.month)
        val endMonth = String.format(Locale.US, "%02d", end.month)
        return "Semana: ${start.dayNumber}/$startMonth a ${end.dayNumber}/$endMonth/${end.year}"
    }

    fun formatMonthYearLabel(year: Int, month: Int): String {
        val name = MONTH_NAMES_PT.getOrElse(month - 1) { "Mês" }
        return "$name $year"
    }

    fun computeMonthSummary(
        attendance: List<AttendancePlayer>,
        records: Map<String, AttendanceMark>,
        year: Int,
        month: Int
    ): List<AttendanceSummaryRow> {
        val counts = mutableMapOf<Int, IntArray>() // slot -> [present, justified, absent]
        val dayCache = mutableMapOf<String, List<WeekDayInfo>>()

        records.forEach { (key, mark) ->
            if (mark == AttendanceMark.NONE) return@forEach
            val (weekIso, slot, dayIdx) = parseRecordKey(key) ?: return@forEach
            val days = dayCache.getOrPut(weekIso) { weekDays(weekIso) }
            val info = days.getOrNull(dayIdx) ?: return@forEach
            if (info.year != year || info.month != month) return@forEach
            val bucket = counts.getOrPut(slot) { IntArray(3) }
            when (mark) {
                AttendanceMark.PRESENT -> bucket[0]++
                AttendanceMark.JUSTIFIED -> bucket[1]++
                AttendanceMark.ABSENT -> bucket[2]++
                AttendanceMark.NONE -> {}
            }
        }

        return attendance
            .filter { it.name.isNotBlank() }
            .map { a ->
                val bucket = counts[a.slot]
                AttendanceSummaryRow(
                    slot = a.slot,
                    num = a.num,
                    name = a.name,
                    presentCount = bucket?.get(0) ?: 0,
                    justifiedCount = bucket?.get(1) ?: 0,
                    absentCount = bucket?.get(2) ?: 0
                )
            }
    }

    fun computeAnnualSummary(
        attendance: List<AttendancePlayer>,
        records: Map<String, AttendanceMark>
    ): List<AttendanceSummaryRow> {
        val counts = mutableMapOf<Int, IntArray>() // slot -> [present, justified, absent]
        records.forEach { (key, mark) ->
            if (mark == AttendanceMark.NONE) return@forEach
            val (_, slot, _) = parseRecordKey(key) ?: return@forEach
            val bucket = counts.getOrPut(slot) { IntArray(3) }
            when (mark) {
                AttendanceMark.PRESENT -> bucket[0]++
                AttendanceMark.JUSTIFIED -> bucket[1]++
                AttendanceMark.ABSENT -> bucket[2]++
                AttendanceMark.NONE -> {}
            }
        }

        return attendance
            .filter { it.name.isNotBlank() }
            .map { a ->
                val bucket = counts[a.slot]
                AttendanceSummaryRow(
                    slot = a.slot,
                    num = a.num,
                    name = a.name,
                    presentCount = bucket?.get(0) ?: 0,
                    justifiedCount = bucket?.get(1) ?: 0,
                    absentCount = bucket?.get(2) ?: 0
                )
            }
    }

    fun countActiveDaysInMonth(
        records: Map<String, AttendanceMark>,
        year: Int,
        month: Int
    ): Int {
        val dates = mutableSetOf<String>()
        val dayCache = mutableMapOf<String, List<WeekDayInfo>>()
        records.forEach { (key, mark) ->
            if (mark == AttendanceMark.NONE) return@forEach
            val (weekIso, _, dayIdx) = parseRecordKey(key) ?: return@forEach
            val days = dayCache.getOrPut(weekIso) { weekDays(weekIso) }
            val info = days.getOrNull(dayIdx) ?: return@forEach
            if (info.year == year && info.month == month) {
                dates.add(info.isoDate)
            }
        }
        return dates.size
    }

    fun countRecordedWeeks(records: Map<String, AttendanceMark>): Int =
        records.entries
            .filter { it.value != AttendanceMark.NONE }
            .mapNotNull { parseRecordKey(it.key)?.first }
            .toSet()
            .size

    private fun newCalendar(): Calendar = Calendar.getInstance(Locale.US).apply {
        firstDayOfWeek = Calendar.MONDAY
        minimalDaysInFirstWeek = 4
    }

    private fun Calendar.clearTime() {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    private fun mondayOf(cal: Calendar): Calendar {
        val copy = (cal.clone() as Calendar).apply { clearTime() }
        val dow = copy.get(Calendar.DAY_OF_WEEK)
        val deltaFromMonday = when (dow) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> -1
            Calendar.WEDNESDAY -> -2
            Calendar.THURSDAY -> -3
            Calendar.FRIDAY -> -4
            Calendar.SATURDAY -> -5
            Calendar.SUNDAY -> -6
            else -> 0
        }
        copy.add(Calendar.DAY_OF_YEAR, deltaFromMonday)
        return copy
    }

    private fun parseIsoToCalendar(iso: String): Calendar? {
        val parts = iso.split('-')
        if (parts.size != 3) return null
        val y = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        val d = parts[2].toIntOrNull() ?: return null
        if (y !in 2000..2100 || m !in 1..12 || d !in 1..31) return null
        return newCalendar().apply {
            clear()
            set(Calendar.YEAR, y)
            set(Calendar.MONTH, m - 1)
            set(Calendar.DAY_OF_MONTH, d)
            clearTime()
        }
    }

    private fun formatIso(cal: Calendar): String = String.format(
        Locale.US,
        "%04d-%02d-%02d",
        cal.get(Calendar.YEAR),
        cal.get(Calendar.MONTH) + 1,
        cal.get(Calendar.DAY_OF_MONTH)
    )
}
