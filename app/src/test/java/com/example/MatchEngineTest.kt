package com.example

import com.example.data.AttendancePlayer
import com.example.data.FutsalUiState
import com.example.logic.MatchEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MatchEngineTest {

    @Test
    fun scoreboardMinus_removesPlayerGoalLogAndDecrementsPlayerStats() {
        var state = FutsalUiState()
        val scorerId = state.players[2].id // RAFAEL (#10)

        // Score a player goal in period 1
        state = MatchEngine.addPlayerGoal(state, 2).first
        assertEquals(1, state.homeGoals)
        assertEquals(1, state.p1.homeGoals)
        assertEquals(1, state.goalLog.size)
        assertEquals(1, state.players.first { it.id == scorerId }.p1Goals)
        assertEquals(1, state.players.first { it.id == scorerId }.goals)
        assertEquals(1, state.players.first { it.id == scorerId }.seasonGoals)

        // Now press '−' on scoreboard
        state = MatchEngine.changeScore(state, isHome = true, delta = -1)
        assertEquals(0, state.homeGoals)
        assertEquals(0, state.p1.homeGoals)
        assertTrue(state.goalLog.isEmpty())
        assertTrue(state.homeGoalEvents.isEmpty())
        val rafael = state.players.first { it.id == scorerId }
        assertEquals(0, rafael.p1Goals)
        assertEquals(0, rafael.goals)
        assertEquals(0, rafael.seasonGoals)
    }

    @Test
    fun scoreboardMinus_distinguishesManualAndPlayerGoals() {
        var state = FutsalUiState()
        val scorerId = state.players[1].id // TIAGO (#12)

        // Player goal first, then manual scoreboard '+' goal
        state = MatchEngine.addPlayerGoal(state, 1).first
        state = MatchEngine.changeScore(state, isHome = true, delta = 1)
        assertEquals(2, state.homeGoals)
        assertEquals(1, state.goalLog.size)

        // Decrement removes manual goal FIRST, leaving player goal intact
        state = MatchEngine.changeScore(state, isHome = true, delta = -1)
        assertEquals(1, state.homeGoals)
        assertEquals(1, state.goalLog.size)
        assertEquals(1, state.players.first { it.id == scorerId }.goals)

        // Second decrement removes the player goal too
        state = MatchEngine.changeScore(state, isHome = true, delta = -1)
        assertEquals(0, state.homeGoals)
        assertTrue(state.goalLog.isEmpty())
        assertEquals(0, state.players.first { it.id == scorerId }.goals)
        assertEquals(0, state.players.first { it.id == scorerId }.seasonGoals)
    }

    @Test
    fun undoLastGoal_worksAfterSubstitutionSwapByPlayerId() {
        var state = FutsalUiState()
        val scorer = state.players[3] // MIGUEL (#8)

        // MIGUEL scores on court
        state = MatchEngine.addPlayerGoal(state, 3).first
        assertEquals(1, state.players[3].goals)

        // Substitute MIGUEL out for bench player at slot 9
        state = MatchEngine.swapSlots(state, 3, 9)
        assertEquals(scorer.id, state.players[9].id)

        // Undo last goal must still revert MIGUEL on bench (slot 9), NOT the new slot 3 player!
        state = MatchEngine.undoLastGoal(state).first
        assertEquals(0, state.homeGoals)
        assertTrue(state.goalLog.isEmpty())
        assertEquals(0, state.players[9].goals)
        assertEquals(0, state.players[9].seasonGoals)
        assertEquals(0, state.players[3].goals)
    }

    @Test
    fun scoreboardMinus_inPeriod2WithZero_rollsBackPeriod1Goal() {
        var state = FutsalUiState()
        val scorerId = state.players[4].id // PEDRO (#7)

        state = MatchEngine.addPlayerGoal(state, 4).first
        // Switch to 2nd half (p2.homeGoals == 0)
        state = state.copy(period = 2)

        state = MatchEngine.changeScore(state, isHome = true, delta = -1)
        assertEquals(0, state.p1.homeGoals)
        assertEquals(0, state.p2.homeGoals)
        assertEquals(0, state.homeGoals)
        assertTrue(state.goalLog.isEmpty())
        assertEquals(0, state.players.first { it.id == scorerId }.p1Goals)
    }

    @Test
    fun applyConvocados_placesFirstGkAtSlot0AndSecondGkOnBench() {
        val state = FutsalUiState()
        val att = listOf(
            AttendancePlayer(0, "10", "ALFA", isGr = false, convocado = true),
            AttendancePlayer(1, "1", "GK1", isGr = true, convocado = true),
            AttendancePlayer(2, "7", "BETA", isGr = false, convocado = true),
            AttendancePlayer(3, "8", "GAMA", isGr = false, convocado = true),
            AttendancePlayer(4, "9", "DELTA", isGr = false, convocado = true),
            AttendancePlayer(5, "15", "GK2", isGr = true, convocado = true),
            AttendancePlayer(6, "11", "EPSILON", isGr = false, convocado = true),
        )
        val result = MatchEngine.applyConvocados(state, att)
        assertEquals("GK1", result.players[0].name)
        assertTrue(result.players[0].isGr)
        assertEquals("ALFA", result.players[1].name)
        assertEquals("BETA", result.players[2].name)
        assertEquals("GAMA", result.players[3].name)
        assertEquals("DELTA", result.players[4].name)
        assertEquals("GK2", result.players[5].name)
        assertTrue(result.players[5].isGr)
        assertEquals("EPSILON", result.players[6].name)
    }

    @Test
    fun shiftLimit_tracksStintAlertsAndResetsOnlyOnCourtBenchSwap() {
        var state = FutsalUiState()
        val att = listOf(
            AttendancePlayer(0, "1", "GK1", isGr = true, convocado = true, shiftLimitSec = 0),
            AttendancePlayer(1, "10", "ALFA", isGr = false, convocado = true, shiftLimitSec = 3),
            AttendancePlayer(2, "7", "BETA", isGr = false, convocado = true, shiftLimitSec = 180),
            AttendancePlayer(3, "8", "GAMA", isGr = false, convocado = true, shiftLimitSec = 0),
            AttendancePlayer(4, "9", "DELTA", isGr = false, convocado = true, shiftLimitSec = 0),
            AttendancePlayer(5, "11", "SUB1", isGr = false, convocado = true, shiftLimitSec = 120),
        )
        state = MatchEngine.applyConvocados(state, att)
        assertEquals(3, state.players[1].shiftLimitSec)
        assertEquals(120, state.players[5].shiftLimitSec)

        // Tick 2 seconds: stint is 2, not yet alerting
        state = MatchEngine.tickOneSecond(state)
        state = MatchEngine.tickOneSecond(state)
        assertEquals(2, state.players[1].stintSec)
        assertEquals(0, state.players[5].stintSec)
        org.junit.Assert.assertFalse(state.players[1].isShiftAlertActive)

        // Tick 3rd second: ALFA reaches 3s limit -> alert active!
        state = MatchEngine.tickOneSecond(state)
        assertEquals(3, state.players[1].stintSec)
        assertTrue(state.players[1].isShiftAlertActive)

        // Court-to-court tactical swap preserves stintSec & alert
        state = MatchEngine.swapSlots(state, 1, 2)
        assertEquals("ALFA", state.players[2].name)
        assertEquals(3, state.players[2].stintSec)
        assertTrue(state.players[2].isShiftAlertActive)

        // Subbing ALFA off to bench (slot 5) resets stintSec to 0 and clears alert
        state = MatchEngine.swapSlots(state, 2, 5)
        assertEquals("ALFA", state.players[5].name)
        assertEquals(0, state.players[5].stintSec)
        org.junit.Assert.assertFalse(state.players[5].isShiftAlertActive)
        assertEquals("SUB1", state.players[2].name)
        assertEquals(0, state.players[2].stintSec)
    }
}
