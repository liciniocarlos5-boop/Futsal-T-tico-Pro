package com.example.logic

import com.example.data.AttendancePlayer
import com.example.data.FutsalDefaults
import com.example.data.FutsalUiState
import com.example.data.GoalLogEntry
import com.example.data.HalfState
import com.example.data.HomeGoalEvent
import com.example.data.HomeGoalEventType
import com.example.data.PlayerState
import com.example.data.formatClock

/**
 * Pure state-transition engine for match scoring, synchronized goal undo,
 * player swaps, and convocados ordering.
 *
 * Implements the exact synchronization fixes:
 * 1. [HomeGoalEvent] records whether each home goal was added manually via scoreboard '+'
 *    or attributed to a player ('⚽' / '+⚽'), linked by logEntryId.
 *    Decrementing the home scoreboard ('−') removes the latest goal of that period from
 *    goalLog and decrements the exact player's p1Goals/p2Goals, goals, and seasonGoals.
 * 2. [GoalLogEntry] stores a stable [PlayerState.id] reference so '↺ Anular Golo' and
 *    scoreboard '−' always revert the right player even after substitutions or swaps.
 */
object MatchEngine {

    fun tickOneSecond(state: FutsalUiState): FutsalUiState {
        val updatedHalf = state.currentHalf.copy(clock = state.currentHalf.clock + 1)
        val updatedPlayers = state.players.mapIndexed { idx, p ->
            if (idx < 5) {
                val p1s = if (state.period == 1) p.p1Sec + 1 else p.p1Sec
                val p2s = if (state.period == 2) p.p2Sec + 1 else p.p2Sec
                p.copy(
                    p1Sec = p1s,
                    p2Sec = p2s,
                    sec = p1s + p2s,
                    seasonSec = p.seasonSec + 1,
                    stintSec = p.stintSec + 1
                )
            } else {
                p
            }
        }
        return if (state.period == 1) {
            state.copy(p1 = updatedHalf, players = updatedPlayers)
        } else {
            state.copy(p2 = updatedHalf, players = updatedPlayers)
        }
    }

    fun addPlayerGoal(state: FutsalUiState, slotIndex: Int): Pair<FutsalUiState, String?> {
        if (slotIndex !in state.players.indices) return state to null
        val player = state.players[slotIndex]
        val period = state.period
        val min = formatClock(state.currentHalf.clock)

        val logId = state.nextEventId
        val eventId = state.nextEventId + 1

        val updatedHalf = state.currentHalf.copy(homeGoals = state.currentHalf.homeGoals + 1)
        val updatedPlayers = state.players.toMutableList()
        val p1g = if (period == 1) player.p1Goals + 1 else player.p1Goals
        val p2g = if (period == 2) player.p2Goals + 1 else player.p2Goals
        updatedPlayers[slotIndex] = player.copy(
            p1Goals = p1g,
            p2Goals = p2g,
            goals = p1g + p2g,
            seasonGoals = player.seasonGoals + 1
        )

        val logEntry = GoalLogEntry(
            id = logId,
            period = period,
            min = min,
            playerId = player.id,
            num = player.num,
            name = player.name
        )
        val goalEvent = HomeGoalEvent(
            id = eventId,
            period = period,
            type = HomeGoalEventType.PLAYER,
            logEntryId = logId
        )

        val newState = state.copy(
            p1 = if (period == 1) updatedHalf else state.p1,
            p2 = if (period == 2) updatedHalf else state.p2,
            players = updatedPlayers,
            goalLog = state.goalLog + logEntry,
            homeGoalEvents = state.homeGoalEvents + goalEvent,
            nextEventId = eventId + 1
        )
        val msg = "Golo de #${player.num} ${player.name} (${period}ªP - $min)!"
        return newState to msg
    }

    fun changeScore(state: FutsalUiState, isHome: Boolean, delta: Int): FutsalUiState {
        return if (isHome) {
            if (delta > 0) {
                val eventId = state.nextEventId
                val updatedHalf = state.currentHalf.copy(homeGoals = state.currentHalf.homeGoals + 1)
                state.copy(
                    p1 = if (state.period == 1) updatedHalf else state.p1,
                    p2 = if (state.period == 2) updatedHalf else state.p2,
                    homeGoalEvents = state.homeGoalEvents + HomeGoalEvent(
                        id = eventId,
                        period = state.period,
                        type = HomeGoalEventType.MANUAL
                    ),
                    nextEventId = eventId + 1
                )
            } else {
                decrementHomeGoalSynced(state)
            }
        } else {
            if (delta > 0) {
                val updatedHalf = state.currentHalf.copy(awayGoals = state.currentHalf.awayGoals + 1)
                state.copy(
                    p1 = if (state.period == 1) updatedHalf else state.p1,
                    p2 = if (state.period == 2) updatedHalf else state.p2
                )
            } else {
                when {
                    state.currentHalf.awayGoals > 0 -> {
                        val updatedHalf = state.currentHalf.copy(awayGoals = state.currentHalf.awayGoals - 1)
                        state.copy(
                            p1 = if (state.period == 1) updatedHalf else state.p1,
                            p2 = if (state.period == 2) updatedHalf else state.p2
                        )
                    }
                    state.period == 2 && state.p1.awayGoals > 0 -> {
                        state.copy(p1 = state.p1.copy(awayGoals = state.p1.awayGoals - 1))
                    }
                    else -> state
                }
            }
        }
    }

    private fun decrementHomeGoalSynced(state: FutsalUiState): FutsalUiState {
        val targetPeriod: Int
        val updatedP1: HalfState
        val updatedP2: HalfState

        when {
            state.currentHalf.homeGoals > 0 -> {
                targetPeriod = state.period
                if (state.period == 1) {
                    updatedP1 = state.p1.copy(homeGoals = state.p1.homeGoals - 1)
                    updatedP2 = state.p2
                } else {
                    updatedP1 = state.p1
                    updatedP2 = state.p2.copy(homeGoals = state.p2.homeGoals - 1)
                }
            }
            state.period == 2 && state.p1.homeGoals > 0 -> {
                targetPeriod = 1
                updatedP1 = state.p1.copy(homeGoals = state.p1.homeGoals - 1)
                updatedP2 = state.p2
            }
            else -> return state
        }

        val evIdx = state.homeGoalEvents.indexOfLast { it.period == targetPeriod }
        var updatedEvents = state.homeGoalEvents
        var updatedLog = state.goalLog
        var updatedPlayers = state.players

        if (evIdx != -1) {
            val ev = state.homeGoalEvents[evIdx]
            updatedEvents = state.homeGoalEvents.toMutableList().apply { removeAt(evIdx) }
            if (ev.type == HomeGoalEventType.PLAYER && ev.logEntryId != null) {
                val logEntry = state.goalLog.firstOrNull { it.id == ev.logEntryId }
                if (logEntry != null) {
                    val result = removeGoalLogEntry(updatedLog, updatedPlayers, logEntry)
                    updatedLog = result.first
                    updatedPlayers = result.second
                }
            }
        } else {
            // Fallback matching the JS logic: if event stack is empty for that period, remove last goalLog entry for it
            val fallbackEntry = state.goalLog.lastOrNull { it.period == targetPeriod }
            if (fallbackEntry != null) {
                val result = removeGoalLogEntry(updatedLog, updatedPlayers, fallbackEntry)
                updatedLog = result.first
                updatedPlayers = result.second
            }
        }

        return state.copy(
            p1 = updatedP1,
            p2 = updatedP2,
            players = updatedPlayers,
            goalLog = updatedLog,
            homeGoalEvents = updatedEvents
        )
    }

    fun undoLastGoal(state: FutsalUiState): Pair<FutsalUiState, String?> {
        val last = state.goalLog.lastOrNull() ?: return state to null
        val updatedP1 = if (last.period == 1) {
            state.p1.copy(homeGoals = (state.p1.homeGoals - 1).coerceAtLeast(0))
        } else {
            state.p1
        }
        val updatedP2 = if (last.period == 2) {
            state.p2.copy(homeGoals = (state.p2.homeGoals - 1).coerceAtLeast(0))
        } else {
            state.p2
        }

        val (updatedLog, updatedPlayers) = removeGoalLogEntry(state.goalLog, state.players, last)
        val evIdx = state.homeGoalEvents.indexOfLast { it.logEntryId == last.id }
        val updatedEvents = if (evIdx != -1) {
            state.homeGoalEvents.toMutableList().apply { removeAt(evIdx) }
        } else {
            state.homeGoalEvents
        }

        val newState = state.copy(
            p1 = updatedP1,
            p2 = updatedP2,
            players = updatedPlayers,
            goalLog = updatedLog,
            homeGoalEvents = updatedEvents
        )
        return newState to "Golo anulado: #${last.num} ${last.name} (${last.period}ªP)"
    }

    private fun removeGoalLogEntry(
        log: List<GoalLogEntry>,
        players: List<PlayerState>,
        entry: GoalLogEntry
    ): Pair<List<GoalLogEntry>, List<PlayerState>> {
        val updatedLog = log.filterNot { it.id == entry.id }
        // Direct stable playerId reference first; fallback to num+name matching
        var targetIdx = players.indexOfFirst { it.id == entry.playerId }
        if (targetIdx == -1) {
            targetIdx = players.indexOfFirst { it.num == entry.num && it.name == entry.name }
        }
        val updatedPlayers = if (targetIdx != -1) {
            players.toMutableList().apply {
                val p = this[targetIdx]
                val p1g = if (entry.period == 1 && p.p1Goals > 0) p.p1Goals - 1 else p.p1Goals
                val p2g = if (entry.period == 2 && p.p2Goals > 0) p.p2Goals - 1 else p.p2Goals
                this[targetIdx] = p.copy(
                    p1Goals = p1g,
                    p2Goals = p2g,
                    goals = p1g + p2g,
                    seasonGoals = (p.seasonGoals - 1).coerceAtLeast(0)
                )
            }
        } else {
            players
        }
        return updatedLog to updatedPlayers
    }

    fun swapSlots(state: FutsalUiState, fromIdx: Int, toIdx: Int): FutsalUiState {
        if (fromIdx == toIdx || fromIdx !in state.players.indices || toIdx !in state.players.indices) {
            return state
        }
        val fromOnCourt = fromIdx < 5
        val toOnCourt = toIdx < 5
        val list = state.players.toMutableList()
        val tmp = list[fromIdx]
        val other = list[toIdx]
        if (fromOnCourt != toOnCourt) {
            list[fromIdx] = other.copy(stintSec = 0)
            list[toIdx] = tmp.copy(stintSec = 0)
        } else {
            list[fromIdx] = other
            list[toIdx] = tmp
        }
        return state.copy(players = list, selectedCourtIdx = null)
    }

    fun cycleFoul(state: FutsalUiState, isHome: Boolean): FutsalUiState {
        val updatedHalf = if (isHome) {
            state.currentHalf.copy(homeFouls = (state.currentHalf.homeFouls + 1) % 6)
        } else {
            state.currentHalf.copy(awayFouls = (state.currentHalf.awayFouls + 1) % 6)
        }
        return if (state.period == 1) {
            state.copy(p1 = updatedHalf)
        } else {
            state.copy(p2 = updatedHalf)
        }
    }

    fun toggleCard(state: FutsalUiState, slotIndex: Int, isYellow: Boolean): FutsalUiState {
        if (slotIndex !in state.players.indices) return state
        val updated = state.players.toMutableList()
        val p = updated[slotIndex]
        updated[slotIndex] = if (isYellow) {
            val next = !p.yc
            p.copy(yc = next, ycPeriod = if (next) state.period else 0)
        } else {
            val next = !p.rc
            p.copy(rc = next, rcPeriod = if (next) state.period else 0)
        }
        return state.copy(players = updated)
    }

    fun newGame(state: FutsalUiState): FutsalUiState {
        val resetPlayers = state.players.map {
            it.copy(
                sec = 0, p1Sec = 0, p2Sec = 0,
                goals = 0, p1Goals = 0, p2Goals = 0,
                yc = false, rc = false, ycPeriod = 0, rcPeriod = 0,
                stintSec = 0
            )
        }
        return state.copy(
            isClockRunning = false,
            matchDate = com.example.data.todayDateFormatted(),
            period = 1,
            p1 = HalfState(),
            p2 = HalfState(),
            goalLog = emptyList(),
            homeGoalEvents = emptyList(),
            selectedCourtIdx = null,
            players = resetPlayers
        )
    }

    /**
     * Applies up to 14 convocados from Attendance to the Match sheet:
     * 1st GK -> slot 0 (yellow jersey), up to 4 field players -> slots 1..4 (green),
     * remaining GKs -> bench starting at slot 5 (coral red), remaining field -> bench (red).
     */
    fun applyConvocados(state: FutsalUiState, attendance: List<AttendancePlayer>): FutsalUiState {
        val selected = attendance.filter { it.convocado }
        if (selected.isEmpty()) return state

        val grs = selected.filter { it.isGr }
        val field = selected.filter { !it.isGr }
        val ordered = arrayOfNulls<AttendancePlayer>(FutsalDefaults.MATCH_SLOTS)

        if (grs.isNotEmpty()) {
            ordered[0] = grs[0]
            var k = 0
            while (k < 4 && k < field.size) {
                ordered[1 + k] = field[k]
                k++
            }
            var bIdx = 5
            var gIdx = 1
            while (gIdx < grs.size && bIdx < FutsalDefaults.MATCH_SLOTS) {
                ordered[bIdx++] = grs[gIdx++]
            }
            var fIdx = 4
            while (fIdx < field.size && bIdx < FutsalDefaults.MATCH_SLOTS) {
                ordered[bIdx++] = field[fIdx++]
            }
        } else {
            var k = 0
            while (k < selected.size && k < FutsalDefaults.MATCH_SLOTS) {
                ordered[k] = selected[k]
                k++
            }
        }

        val updatedPlayers = (0 until FutsalDefaults.MATCH_SLOTS).map { i ->
            val existing = state.players.getOrNull(i)
            val entry = ordered[i]
            if (entry != null) {
                PlayerState(
                    id = i + 1,
                    num = entry.num.ifBlank { "-" },
                    name = entry.name.ifBlank { "---" },
                    isGr = entry.isGr,
                    seasonSec = existing?.seasonSec ?: 0,
                    seasonGoals = existing?.seasonGoals ?: 0,
                    shiftLimitSec = entry.shiftLimitSec,
                    stintSec = 0
                )
            } else {
                PlayerState(
                    id = i + 1,
                    num = "",
                    name = "",
                    isGr = false,
                    seasonSec = existing?.seasonSec ?: 0,
                    seasonGoals = existing?.seasonGoals ?: 0
                )
            }
        }
        return state.copy(
            players = updatedPlayers,
            selectedCourtIdx = null,
            goalLog = emptyList(),
            homeGoalEvents = emptyList(),
            p1 = HalfState(),
            p2 = HalfState(),
            period = 1,
            isClockRunning = false
        )
    }
}
