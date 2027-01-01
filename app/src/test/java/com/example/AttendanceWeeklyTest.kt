package com.example

import com.example.data.AttendanceMark
import com.example.data.AttendancePlayer
import com.example.data.AttendanceTab
import com.example.util.AttendanceDateUtils
import com.example.util.ReportGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.Locale

class AttendanceWeeklyTest {

    @Test
    fun weekCalculation_handlesCrossYearMondayToSunday() {
        val cal = Calendar.getInstance(Locale.US).apply {
            clear()
            set(2027, Calendar.JANUARY, 1, 12, 0) // Friday Jan 1, 2027
        }
        val weekIso = AttendanceDateUtils.currentWeekStartIso(cal.timeInMillis)
        assertEquals("2026-12-28", weekIso)
        assertEquals("Semana: 28/12 a 03/01/2027", AttendanceDateUtils.formatWeekRangeLabel(weekIso))

        val days = AttendanceDateUtils.weekDays(weekIso)
        assertEquals(7, days.size)
        assertEquals("Seg", days[0].shortName)
        assertEquals("28", days[0].dayNumber)
        assertEquals(12, days[0].month)
        assertEquals("Dom", days[6].shortName)
        assertEquals("03", days[6].dayNumber)
        assertEquals(1, days[6].month)
        assertEquals(2027, days[6].year)
    }

    @Test
    fun shiftWeekAndMonth_handleYearBoundaries() {
        assertEquals("2027-01-04", AttendanceDateUtils.shiftWeek("2026-12-28", 1))
        assertEquals("2026-12-21", AttendanceDateUtils.shiftWeek("2026-12-28", -1))
        assertEquals(2027 to 1, AttendanceDateUtils.shiftMonth(2026, 12, 1))
        assertEquals(2026 to 12, AttendanceDateUtils.shiftMonth(2027, 1, -1))
        assertEquals("Janeiro 2027", AttendanceDateUtils.formatMonthYearLabel(2027, 1))
    }

    @Test
    fun markCycle_followsRequiredOrder() {
        assertEquals(AttendanceMark.PRESENT, AttendanceMark.NONE.next())
        assertEquals(AttendanceMark.JUSTIFIED, AttendanceMark.PRESENT.next())
        assertEquals(AttendanceMark.ABSENT, AttendanceMark.JUSTIFIED.next())
        assertEquals(AttendanceMark.NONE, AttendanceMark.ABSENT.next())
    }

    @Test
    fun monthlyAndAnnualSummaries_splitCrossMonthWeekAccurately() {
        val athletes = listOf(
            AttendancePlayer(0, "10", "RAFAEL", false),
            AttendancePlayer(1, "7", "PEDRO", false)
        )
        // Cross-month week 2026-12-28 (Mon) .. 2027-01-03 (Sun)
        val records = mapOf(
            AttendanceDateUtils.recordKey("2026-12-28", 0, 0) to AttendanceMark.PRESENT,   // Dec 28
            AttendanceDateUtils.recordKey("2026-12-28", 0, 2) to AttendanceMark.JUSTIFIED, // Dec 30
            AttendanceDateUtils.recordKey("2026-12-28", 0, 4) to AttendanceMark.PRESENT,   // Jan 01
            AttendanceDateUtils.recordKey("2026-12-28", 0, 6) to AttendanceMark.ABSENT,    // Jan 03
            AttendanceDateUtils.recordKey("2027-01-04", 0, 1) to AttendanceMark.PRESENT,   // Jan 05
            AttendanceDateUtils.recordKey("2027-01-04", 1, 1) to AttendanceMark.PRESENT    // Jan 05
        )

        val dec = AttendanceDateUtils.computeMonthSummary(athletes, records, 2026, 12)
        assertEquals(1, dec[0].presentCount)
        assertEquals(1, dec[0].justifiedCount)
        assertEquals(0, dec[0].absentCount)
        assertEquals(50, dec[0].attendancePercent)
        assertEquals(0, dec[1].totalSessions)
        assertEquals(2, AttendanceDateUtils.countActiveDaysInMonth(records, 2026, 12))

        val jan = AttendanceDateUtils.computeMonthSummary(athletes, records, 2027, 1)
        assertEquals(2, jan[0].presentCount)
        assertEquals(0, jan[0].justifiedCount)
        assertEquals(1, jan[0].absentCount)
        assertEquals(66, jan[0].attendancePercent)
        assertEquals(1, jan[1].presentCount)
        assertEquals(100, jan[1].attendancePercent)
        assertEquals(3, AttendanceDateUtils.countActiveDaysInMonth(records, 2027, 1))

        val annual = AttendanceDateUtils.computeAnnualSummary(athletes, records)
        assertEquals(3, annual[0].presentCount)
        assertEquals(1, annual[0].justifiedCount)
        assertEquals(1, annual[0].absentCount)
        assertEquals(60, annual[0].attendancePercent)
        assertEquals(2, AttendanceDateUtils.countRecordedWeeks(records))
    }

    @Test
    fun weeklyWhatsAppText_containsDateRangeAndAllSevenDays() {
        val athletes = listOf(AttendancePlayer(0, "1", "DIOGO", true, convocado = true))
        val records = mapOf(
            AttendanceDateUtils.recordKey("2026-12-28", 0, 0) to AttendanceMark.PRESENT,
            AttendanceDateUtils.recordKey("2026-12-28", 0, 4) to AttendanceMark.ABSENT
        )
        val text = ReportGenerator.buildAttendanceWhatsAppText(
            tab = AttendanceTab.SEMANAL,
            attendance = athletes,
            weekStartIso = "2026-12-28",
            selectedMonthYear = 2027 to 1,
            records = records
        )
        assertTrue(text.contains("Semana: 28/12 a 03/01/2027"))
        assertTrue(text.contains("Seg 28"))
        assertTrue(text.contains("Dom 03"))
        assertTrue(text.contains("DIOGO"))
        assertTrue(text.contains("[Conv.]"))
    }
}
