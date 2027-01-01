package com.example.data

import com.example.data.local.AttendancePlayerEntity
import com.example.data.local.AttendanceRecordEntity
import com.example.data.local.ContactEntity
import com.example.data.local.FutsalDao
import com.example.data.local.GoalLogEntity
import com.example.data.local.HomeGoalEventEntity
import com.example.data.local.MatchPlayerEntity
import com.example.data.local.MatchStateEntity
import com.example.data.local.TacticalSchemeEntity
import com.example.ui.theme.DefaultBackgroundSlate
import com.example.ui.theme.DefaultPrimaryBlue
import com.example.util.AttendanceDateUtils

class FutsalRepository(private val dao: FutsalDao) {

    suspend fun loadOrSeedState(): FutsalUiState {
        val state = dao.getMatchState()
        if (state == null) {
            val initial = FutsalUiState(isLoaded = true)
            saveSnapshot(initial)
            return initial
        }

        val players = dao.getMatchPlayers().map { it.toDomain() }
            .ifEmpty { FutsalDefaults.defaultMatchPlayers() }

        val goalLog = dao.getGoalLog().map { it.toDomain() }
        val homeGoalEvents = dao.getHomeGoalEvents().map { it.toDomain() }
        val attendance = dao.getAttendance().map { it.toDomain() }
            .ifEmpty { FutsalDefaults.defaultAttendance() }
        val attendanceRecords = dao.getAttendanceRecords()
            .mapNotNull { rec ->
                val mark = AttendanceMark.fromSymbol(rec.markSymbol)
                if (mark == AttendanceMark.NONE) null
                else AttendanceDateUtils.recordKey(rec.weekStartIso, rec.slot, rec.dayIndex) to mark
            }
            .toMap()
        val contacts = dao.getContacts().map { it.toDomain() }
            .ifEmpty { FutsalDefaults.defaultContacts() }
        val tacticalSchemes = dao.getTacticalSchemes().map { it.toDomain() }

        return FutsalUiState(
            homeName = state.homeName,
            awayName = state.awayName,
            isPlayingAway = state.isPlayingAway,
            jornada = state.jornada,
            matchDate = state.matchDate.ifBlank { todayDateFormatted() },
            scoreboardDesign = ScoreboardDesign.fromName(state.scoreboardDesign),
            showCourtAsList = state.showCourtAsList,
            tacticalFormation = TacticalFormation.fromName(state.tacticalFormation),
            customFormation1Coords = TacticalFormation.decodeCoords(state.customFormation1, TacticalFormation.CUSTOM_1.coords),
            customFormation2Coords = TacticalFormation.decodeCoords(state.customFormation2, TacticalFormation.CUSTOM_2.coords),
            scoreboardTextFont = TextFontStyle.fromName(state.scoreboardTextFont),
            scoreboardNumberFont = NumberFontStyle.fromName(state.scoreboardNumberFont),
            playerTextFont = TextFontStyle.fromName(state.playerTextFont),
            playerNumberFont = NumberFontStyle.fromName(state.playerNumberFont),
            crestPath = state.crestPath,
            primaryColorHex = state.primaryColorHex,
            backgroundColorHex = state.backgroundColorHex,
            courtColorHex = state.courtColorHex,
            fieldJerseyColorHex = state.fieldJerseyColorHex,
            gkJerseyColorHex = state.gkJerseyColorHex,
            benchJerseyColorHex = state.benchJerseyColorHex,
            ledColorHex = state.ledColorHex,
            benchZebraColorHex = state.benchZebraColorHex,
            syncZebraWithBackground = state.syncZebraWithBackground,
            period = state.period,
            isClockRunning = false,
            p1 = HalfState(
                clock = state.p1Clock,
                homeGoals = state.p1HomeGoals,
                awayGoals = state.p1AwayGoals,
                homeFouls = state.p1HomeFouls,
                awayFouls = state.p1AwayFouls
            ),
            p2 = HalfState(
                clock = state.p2Clock,
                homeGoals = state.p2HomeGoals,
                awayGoals = state.p2AwayGoals,
                homeFouls = state.p2HomeFouls,
                awayFouls = state.p2AwayFouls
            ),
            players = players,
            goalLog = goalLog,
            homeGoalEvents = homeGoalEvents,
            nextEventId = state.nextEventId,
            attendance = attendance,
            attendanceRecords = attendanceRecords,
            contacts = contacts,
            tacticalSchemes = tacticalSchemes,
            isLoaded = true
        )
    }

    suspend fun saveSnapshot(state: FutsalUiState) {
        val stateEntity = MatchStateEntity(
            id = 1,
            homeName = state.homeName,
            awayName = state.awayName,
            isPlayingAway = state.isPlayingAway,
            jornada = state.jornada,
            matchDate = state.matchDate,
            scoreboardDesign = state.scoreboardDesign.name,
            showCourtAsList = state.showCourtAsList,
            tacticalFormation = state.tacticalFormation.name,
            customFormation1 = TacticalFormation.encodeCoords(state.customFormation1Coords),
            customFormation2 = TacticalFormation.encodeCoords(state.customFormation2Coords),
            scoreboardTextFont = state.scoreboardTextFont.name,
            scoreboardNumberFont = state.scoreboardNumberFont.name,
            playerTextFont = state.playerTextFont.name,
            playerNumberFont = state.playerNumberFont.name,
            crestPath = state.crestPath,
            primaryColorHex = state.primaryColorHex,
            backgroundColorHex = state.backgroundColorHex,
            courtColorHex = state.courtColorHex,
            fieldJerseyColorHex = state.fieldJerseyColorHex,
            gkJerseyColorHex = state.gkJerseyColorHex,
            benchJerseyColorHex = state.benchJerseyColorHex,
            ledColorHex = state.ledColorHex,
            benchZebraColorHex = state.benchZebraColorHex,
            syncZebraWithBackground = state.syncZebraWithBackground,
            period = state.period,
            p1Clock = state.p1.clock,
            p1HomeGoals = state.p1.homeGoals,
            p1AwayGoals = state.p1.awayGoals,
            p1HomeFouls = state.p1.homeFouls,
            p1AwayFouls = state.p1.awayFouls,
            p2Clock = state.p2.clock,
            p2HomeGoals = state.p2.homeGoals,
            p2AwayGoals = state.p2.awayGoals,
            p2HomeFouls = state.p2.homeFouls,
            p2AwayFouls = state.p2.awayFouls,
            nextEventId = state.nextEventId
        )
        val playerEntities = state.players.mapIndexed { idx, p ->
            MatchPlayerEntity(
                slot = idx,
                playerId = p.id,
                num = p.num,
                name = p.name,
                isGr = p.isGr,
                sec = p.sec,
                p1Sec = p.p1Sec,
                p2Sec = p.p2Sec,
                goals = p.goals,
                p1Goals = p.p1Goals,
                p2Goals = p.p2Goals,
                yc = p.yc,
                rc = p.rc,
                ycPeriod = p.ycPeriod,
                rcPeriod = p.rcPeriod,
                seasonSec = p.seasonSec,
                seasonGoals = p.seasonGoals,
                shiftLimitSec = p.shiftLimitSec,
                stintSec = p.stintSec
            )
        }
        val goalEntities = state.goalLog.mapIndexed { idx, g ->
            GoalLogEntity(
                id = g.id,
                orderIndex = idx,
                period = g.period,
                min = g.min,
                playerId = g.playerId,
                num = g.num,
                name = g.name
            )
        }
        val eventEntities = state.homeGoalEvents.mapIndexed { idx, e ->
            HomeGoalEventEntity(
                id = e.id,
                orderIndex = idx,
                period = e.period,
                type = e.type.name,
                logEntryId = e.logEntryId
            )
        }
        val attendanceEntities = state.attendance.map { a ->
            AttendancePlayerEntity(
                slot = a.slot,
                num = a.num,
                name = a.name,
                isGr = a.isGr,
                markSymbol = a.mark.symbol,
                convocado = a.convocado,
                shiftLimitSec = a.shiftLimitSec
            )
        }
        val contactEntities = state.contacts.map { c ->
            ContactEntity(
                slot = c.slot,
                name = c.name,
                relation = c.relation,
                phone1 = c.phone1,
                phone2 = c.phone2,
                notes = c.notes
            )
        }
        dao.saveFullSnapshot(
            state = stateEntity,
            players = playerEntities,
            goalLog = goalEntities,
            events = eventEntities,
            attendance = attendanceEntities,
            contacts = contactEntities
        )
        val recordEntities = state.attendanceRecords.mapNotNull { (key, mark) ->
            if (mark == AttendanceMark.NONE) return@mapNotNull null
            val (weekIso, slot, dayIdx) = AttendanceDateUtils.parseRecordKey(key) ?: return@mapNotNull null
            AttendanceRecordEntity(weekIso, slot, dayIdx, mark.symbol)
        }
        dao.replaceAttendanceRecordsAtomic(recordEntities)
    }

    suspend fun saveMatchTick(state: FutsalUiState) {
        val stateEntity = MatchStateEntity(
            id = 1,
            homeName = state.homeName,
            awayName = state.awayName,
            isPlayingAway = state.isPlayingAway,
            jornada = state.jornada,
            matchDate = state.matchDate,
            scoreboardDesign = state.scoreboardDesign.name,
            showCourtAsList = state.showCourtAsList,
            tacticalFormation = state.tacticalFormation.name,
            customFormation1 = TacticalFormation.encodeCoords(state.customFormation1Coords),
            customFormation2 = TacticalFormation.encodeCoords(state.customFormation2Coords),
            scoreboardTextFont = state.scoreboardTextFont.name,
            scoreboardNumberFont = state.scoreboardNumberFont.name,
            playerTextFont = state.playerTextFont.name,
            playerNumberFont = state.playerNumberFont.name,
            crestPath = state.crestPath,
            primaryColorHex = state.primaryColorHex,
            backgroundColorHex = state.backgroundColorHex,
            courtColorHex = state.courtColorHex,
            fieldJerseyColorHex = state.fieldJerseyColorHex,
            gkJerseyColorHex = state.gkJerseyColorHex,
            benchJerseyColorHex = state.benchJerseyColorHex,
            ledColorHex = state.ledColorHex,
            benchZebraColorHex = state.benchZebraColorHex,
            syncZebraWithBackground = state.syncZebraWithBackground,
            period = state.period,
            p1Clock = state.p1.clock,
            p1HomeGoals = state.p1.homeGoals,
            p1AwayGoals = state.p1.awayGoals,
            p1HomeFouls = state.p1.homeFouls,
            p1AwayFouls = state.p1.awayFouls,
            p2Clock = state.p2.clock,
            p2HomeGoals = state.p2.homeGoals,
            p2AwayGoals = state.p2.awayGoals,
            p2HomeFouls = state.p2.homeFouls,
            p2AwayFouls = state.p2.awayFouls,
            nextEventId = state.nextEventId
        )
        val playerEntities = state.players.mapIndexed { idx, p ->
            MatchPlayerEntity(
                slot = idx,
                playerId = p.id,
                num = p.num,
                name = p.name,
                isGr = p.isGr,
                sec = p.sec,
                p1Sec = p.p1Sec,
                p2Sec = p.p2Sec,
                goals = p.goals,
                p1Goals = p.p1Goals,
                p2Goals = p.p2Goals,
                yc = p.yc,
                rc = p.rc,
                ycPeriod = p.ycPeriod,
                rcPeriod = p.rcPeriod,
                seasonSec = p.seasonSec,
                seasonGoals = p.seasonGoals,
                shiftLimitSec = p.shiftLimitSec,
                stintSec = p.stintSec
            )
        }
        dao.upsertMatchState(stateEntity)
        dao.upsertMatchPlayers(playerEntities)
    }

    suspend fun saveMatchAndGoals(state: FutsalUiState) {
        saveMatchTick(state)
        val goalEntities = state.goalLog.mapIndexed { idx, g ->
            GoalLogEntity(g.id, idx, g.period, g.min, g.playerId, g.num, g.name)
        }
        val eventEntities = state.homeGoalEvents.mapIndexed { idx, e ->
            HomeGoalEventEntity(e.id, idx, e.period, e.type.name, e.logEntryId)
        }
        dao.saveGoalLogsAtomic(goalEntities, eventEntities)
    }

    suspend fun saveAttendance(list: List<AttendancePlayer>) {
        dao.upsertAttendance(list.map {
            AttendancePlayerEntity(it.slot, it.num, it.name, it.isGr, it.mark.symbol, it.convocado, it.shiftLimitSec)
        })
    }

    suspend fun saveAttendanceRecord(weekStartIso: String, slot: Int, dayIndex: Int, mark: AttendanceMark) {
        if (mark == AttendanceMark.NONE) {
            dao.deleteAttendanceRecord(weekStartIso, slot, dayIndex)
        } else {
            dao.upsertAttendanceRecord(AttendanceRecordEntity(weekStartIso, slot, dayIndex, mark.symbol))
        }
    }

    suspend fun clearAttendanceRecords() {
        dao.clearAttendanceRecords()
    }

    suspend fun saveContacts(list: List<ContactEntry>) {
        dao.upsertContacts(list.map {
            ContactEntity(it.slot, it.name, it.relation, it.phone1, it.phone2, it.notes)
        })
    }

    suspend fun getTacticalSchemes(): List<TacticalScheme> =
        dao.getTacticalSchemes().map { it.toDomain() }

    suspend fun insertTacticalScheme(scheme: TacticalScheme): TacticalScheme {
        val entity = TacticalSchemeEntity(
            title = scheme.title,
            category = scheme.category.name,
            notes = scheme.notes,
            filePath = scheme.filePath,
            format = scheme.format,
            originalBytes = scheme.originalBytes,
            compressedBytes = scheme.compressedBytes,
            createdAt = scheme.createdAt
        )
        val generatedId = dao.insertTacticalScheme(entity)
        return scheme.copy(id = generatedId)
    }

    suspend fun updateTacticalSchemeMeta(
        id: Long,
        title: String,
        category: TacticalCategory,
        notes: String
    ) {
        dao.updateTacticalSchemeMeta(id = id, title = title, category = category.name, notes = notes)
    }

    suspend fun deleteTacticalSchemeById(id: Long) {
        dao.deleteTacticalSchemeById(id)
    }

    private fun TacticalSchemeEntity.toDomain() = TacticalScheme(
        id = id,
        title = title,
        category = TacticalCategory.fromName(category),
        notes = notes,
        filePath = filePath,
        format = format,
        originalBytes = originalBytes,
        compressedBytes = compressedBytes,
        createdAt = createdAt
    )

    private fun MatchPlayerEntity.toDomain() = PlayerState(
        id = playerId,
        num = num,
        name = name,
        isGr = isGr,
        sec = sec,
        p1Sec = p1Sec,
        p2Sec = p2Sec,
        goals = goals,
        p1Goals = p1Goals,
        p2Goals = p2Goals,
        yc = yc,
        rc = rc,
        ycPeriod = ycPeriod,
        rcPeriod = rcPeriod,
        seasonSec = seasonSec,
        seasonGoals = seasonGoals,
        shiftLimitSec = shiftLimitSec,
        stintSec = stintSec
    )

    private fun GoalLogEntity.toDomain() = GoalLogEntry(
        id = id,
        period = period,
        min = min,
        playerId = playerId,
        num = num,
        name = name
    )

    private fun HomeGoalEventEntity.toDomain() = HomeGoalEvent(
        id = id,
        period = period,
        type = if (type == HomeGoalEventType.PLAYER.name) {
            HomeGoalEventType.PLAYER
        } else {
            HomeGoalEventType.MANUAL
        },
        logEntryId = logEntryId
    )

    private fun AttendancePlayerEntity.toDomain() = AttendancePlayer(
        slot = slot,
        num = num,
        name = name,
        isGr = isGr,
        mark = AttendanceMark.fromSymbol(markSymbol),
        convocado = convocado,
        locked = true,
        shiftLimitSec = shiftLimitSec
    )

    private fun ContactEntity.toDomain() = ContactEntry(
        slot = slot,
        name = name,
        relation = relation,
        phone1 = phone1,
        phone2 = phone2,
        notes = notes,
        locked = true
    )
}
