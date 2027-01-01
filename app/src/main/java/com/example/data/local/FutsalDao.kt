package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface FutsalDao {
    @Query("SELECT * FROM match_state WHERE id = 1")
    fun observeMatchState(): Flow<MatchStateEntity?>

    @Query("SELECT * FROM match_state WHERE id = 1")
    suspend fun getMatchState(): MatchStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMatchState(state: MatchStateEntity)

    @Query("SELECT * FROM match_players ORDER BY slot ASC")
    suspend fun getMatchPlayers(): List<MatchPlayerEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMatchPlayers(players: List<MatchPlayerEntity>)

    @Query("SELECT * FROM goal_log ORDER BY orderIndex ASC")
    suspend fun getGoalLog(): List<GoalLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoalLog(entries: List<GoalLogEntity>)

    @Query("DELETE FROM goal_log")
    suspend fun clearGoalLog()

    @Query("SELECT * FROM home_goal_events ORDER BY orderIndex ASC")
    suspend fun getHomeGoalEvents(): List<HomeGoalEventEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHomeGoalEvents(events: List<HomeGoalEventEntity>)

    @Query("DELETE FROM home_goal_events")
    suspend fun clearHomeGoalEvents()

    @Query("SELECT * FROM attendance_players ORDER BY slot ASC")
    suspend fun getAttendance(): List<AttendancePlayerEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAttendance(players: List<AttendancePlayerEntity>)

    @Query("SELECT * FROM attendance_records")
    suspend fun getAttendanceRecords(): List<AttendanceRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAttendanceRecord(record: AttendanceRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendanceRecords(records: List<AttendanceRecordEntity>)

    @Query("DELETE FROM attendance_records WHERE weekStartIso = :weekStartIso AND slot = :slot AND dayIndex = :dayIndex")
    suspend fun deleteAttendanceRecord(weekStartIso: String, slot: Int, dayIndex: Int)

    @Query("DELETE FROM attendance_records")
    suspend fun clearAttendanceRecords()

    @Transaction
    suspend fun replaceAttendanceRecordsAtomic(records: List<AttendanceRecordEntity>) {
        clearAttendanceRecords()
        if (records.isNotEmpty()) insertAttendanceRecords(records)
    }

    @Query("SELECT * FROM contacts ORDER BY slot ASC")
    suspend fun getContacts(): List<ContactEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertContacts(contacts: List<ContactEntity>)

    @Query("SELECT * FROM tactical_schemes ORDER BY createdAt DESC")
    suspend fun getTacticalSchemes(): List<TacticalSchemeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTacticalScheme(scheme: TacticalSchemeEntity): Long

    @Query("UPDATE tactical_schemes SET title = :title, category = :category, notes = :notes WHERE id = :id")
    suspend fun updateTacticalSchemeMeta(id: Long, title: String, category: String, notes: String)

    @Query("DELETE FROM tactical_schemes WHERE id = :id")
    suspend fun deleteTacticalSchemeById(id: Long)

    @Transaction
    suspend fun saveGoalLogsAtomic(
        goalLog: List<GoalLogEntity>,
        events: List<HomeGoalEventEntity>
    ) {
        clearGoalLog()
        clearHomeGoalEvents()
        if (goalLog.isNotEmpty()) insertGoalLog(goalLog)
        if (events.isNotEmpty()) insertHomeGoalEvents(events)
    }

    @Transaction
    suspend fun saveFullSnapshot(
        state: MatchStateEntity,
        players: List<MatchPlayerEntity>,
        goalLog: List<GoalLogEntity>,
        events: List<HomeGoalEventEntity>,
        attendance: List<AttendancePlayerEntity>,
        contacts: List<ContactEntity>
    ) {
        upsertMatchState(state)
        upsertMatchPlayers(players)
        clearGoalLog()
        clearHomeGoalEvents()
        if (goalLog.isNotEmpty()) insertGoalLog(goalLog)
        if (events.isNotEmpty()) insertHomeGoalEvents(events)
        upsertAttendance(attendance)
        upsertContacts(contacts)
    }
}
