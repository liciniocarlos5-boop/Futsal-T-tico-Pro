package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.AttendanceMark
import com.example.data.FutsalUiState
import com.example.logic.MatchEngine
import com.example.util.BackupManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

@RunWith(RobolectricTestRunner::class)
class BackupManagerTest {

    @Test
    fun backupRoundTrip_preservesFullStateIncludingGoalsAndCrest() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val crestFile = File(context.filesDir, "club_crest.img")
        crestFile.writeBytes(byteArrayOf(1, 2, 3, 4, 5))

        var original = FutsalUiState(
            homeName = "SPORTING",
            awayName = "BENFICA",
            isPlayingAway = true,
            jornada = "7",
            matchDate = "28/12/2026",
            scoreboardDesign = com.example.data.ScoreboardDesign.TV_BROADCAST,
            showCourtAsList = true,
            tacticalFormation = com.example.data.TacticalFormation.POWER_PLAY_5X4,
            customFormation1Coords = listOf(0.50f to 0.78f, 0.20f to 0.25f, 0.80f to 0.25f, 0.35f to 0.50f, 0.65f to 0.50f),
            customFormation2Coords = listOf(0.50f to 0.84f, 0.50f to 0.18f, 0.18f to 0.38f, 0.82f to 0.38f, 0.50f to 0.62f),
            scoreboardTextFont = com.example.data.TextFontStyle.OSWALD,
            scoreboardNumberFont = com.example.data.NumberFontStyle.ORBITRON,
            playerTextFont = com.example.data.TextFontStyle.MONTSERRAT,
            playerNumberFont = com.example.data.NumberFontStyle.TEKO,
            crestPath = crestFile.absolutePath,
            primaryColorHex = 0xFF15803D.toInt(),
            backgroundColorHex = 0xFFECFDF5.toInt(),
            benchZebraColorHex = 0xFFECFDF5.toInt(),
            syncZebraWithBackground = true,
            attendance = FutsalUiState().attendance.mapIndexed { idx, a ->
                if (idx == 0) a.copy(mark = AttendanceMark.JUSTIFIED, convocado = true, shiftLimitSec = 240) else a
            },
            attendanceRecords = mapOf(
                com.example.util.AttendanceDateUtils.recordKey("2026-12-28", 0, 0) to AttendanceMark.PRESENT,
                com.example.util.AttendanceDateUtils.recordKey("2026-12-28", 0, 3) to AttendanceMark.JUSTIFIED,
                com.example.util.AttendanceDateUtils.recordKey("2027-01-04", 2, 5) to AttendanceMark.ABSENT
            ),
            contacts = FutsalUiState().contacts.mapIndexed { idx, c ->
                if (idx == 0) c.copy(notes = "Asma") else c
            }
        )
        original = MatchEngine.addPlayerGoal(original, 2).first
        original = MatchEngine.changeScore(original, isHome = true, delta = 1)
        original = MatchEngine.toggleCard(original, 5, isYellow = true)

        val json = BackupManager.serialize(context, original).toString()
        val restored = BackupManager.deserialize(context, json, FutsalUiState())

        assertEquals("SPORTING", restored.homeName)
        assertEquals("BENFICA", restored.awayName)
        assertTrue(restored.isPlayingAway)
        assertEquals("7", restored.jornada)
        assertEquals("28/12/2026", restored.matchDate)
        assertEquals(com.example.data.ScoreboardDesign.TV_BROADCAST, restored.scoreboardDesign)
        assertTrue(restored.showCourtAsList)
        assertEquals(com.example.data.TacticalFormation.POWER_PLAY_5X4, restored.tacticalFormation)
        assertEquals(0.20f, restored.customFormation1Coords[1].first, 0.002f)
        assertEquals(0.25f, restored.customFormation1Coords[1].second, 0.002f)
        assertEquals(0.82f, restored.customFormation2Coords[3].first, 0.002f)
        assertEquals(0.62f, restored.customFormation2Coords[4].second, 0.002f)
        assertEquals(com.example.data.TextFontStyle.OSWALD, restored.scoreboardTextFont)
        assertEquals(com.example.data.NumberFontStyle.ORBITRON, restored.scoreboardNumberFont)
        assertEquals(com.example.data.TextFontStyle.MONTSERRAT, restored.playerTextFont)
        assertEquals(com.example.data.NumberFontStyle.TEKO, restored.playerNumberFont)
        assertEquals(0xFF15803D.toInt(), restored.primaryColorHex)
        assertEquals(0xFFECFDF5.toInt(), restored.backgroundColorHex)
        assertEquals(0xFFECFDF5.toInt(), restored.benchZebraColorHex)
        assertTrue(restored.syncZebraWithBackground)
        assertEquals(2, restored.homeGoals)
        assertEquals(1, restored.goalLog.size)
        assertEquals(2, restored.homeGoalEvents.size)
        assertTrue(restored.players[5].yc)
        assertEquals(AttendanceMark.JUSTIFIED, restored.attendance[0].mark)
        assertEquals(240, restored.attendance[0].shiftLimitSec)
        assertEquals(AttendanceMark.PRESENT, restored.attendanceMark("2026-12-28", 0, 0))
        assertEquals(AttendanceMark.JUSTIFIED, restored.attendanceMark("2026-12-28", 0, 3))
        assertEquals(AttendanceMark.ABSENT, restored.attendanceMark("2027-01-04", 2, 5))
        assertEquals(AttendanceMark.NONE, restored.attendanceMark("2026-12-28", 0, 1))
        assertEquals("Asma", restored.contacts[0].notes)
        assertNotNull(restored.crestPath)

        // Ensure WhatsApp report puts opponent on the left when playing away and includes jornada
        val waText = com.example.util.ReportGenerator.buildGameWhatsAppText(restored)
        assertTrue(waText.contains("*BENFICA 0 - 2 SPORTING*"))
        assertTrue(waText.contains("(Fora)"))
        assertTrue(waText.contains("Data:* 28/12/2026"))
        assertTrue(waText.contains("*Jornada:* 7"))

        // Ensure Official Sheet preview and HTML include jornada and date
        val sheet = com.example.util.ReportGenerator.buildGameReport(restored)
        assertTrue(sheet.htmlBody.contains("<strong>Data:</strong> 28/12/2026"))
        assertTrue(sheet.htmlBody.contains("<strong>Jornada:</strong> 7"))
        assertTrue(sheet.title.contains("Jornada 7"))

        // Ensure scoreboard '-' still unwinds properly after restore!
        val afterManualUndo = MatchEngine.changeScore(restored, isHome = true, delta = -1)
        assertEquals(1, afterManualUndo.homeGoals)
        assertEquals(1, afterManualUndo.goalLog.size)

        val afterPlayerUndo = MatchEngine.changeScore(afterManualUndo, isHome = true, delta = -1)
        assertEquals(0, afterPlayerUndo.homeGoals)
        assertTrue(afterPlayerUndo.goalLog.isEmpty())
    }

    @Test(expected = IllegalArgumentException::class)
    fun deserialize_rejectsInvalidFormat() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        BackupManager.deserialize(context, """{"format":"wrong"}""", FutsalUiState())
    }
}
