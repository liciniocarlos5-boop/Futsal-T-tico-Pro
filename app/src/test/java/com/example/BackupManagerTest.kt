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
            crestPath = crestFile.absolutePath,
            primaryColorHex = 0xFF15803D.toInt(),
            backgroundColorHex = 0xFFECFDF5.toInt(),
            benchZebraColorHex = 0xFFECFDF5.toInt(),
            syncZebraWithBackground = true,
            attendance = FutsalUiState().attendance.mapIndexed { idx, a ->
                if (idx == 0) a.copy(mark = AttendanceMark.JUSTIFIED, convocado = true) else a
            },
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
        assertEquals(0xFF15803D.toInt(), restored.primaryColorHex)
        assertEquals(0xFFECFDF5.toInt(), restored.backgroundColorHex)
        assertEquals(0xFFECFDF5.toInt(), restored.benchZebraColorHex)
        assertTrue(restored.syncZebraWithBackground)
        assertEquals(2, restored.homeGoals)
        assertEquals(1, restored.goalLog.size)
        assertEquals(2, restored.homeGoalEvents.size)
        assertTrue(restored.players[5].yc)
        assertEquals(AttendanceMark.JUSTIFIED, restored.attendance[0].mark)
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
