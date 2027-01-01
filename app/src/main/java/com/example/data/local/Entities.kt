package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "match_players")
data class MatchPlayerEntity(
    @PrimaryKey val slot: Int,
    val playerId: Int,
    val num: String,
    val name: String,
    val isGr: Boolean,
    val sec: Int,
    val p1Sec: Int,
    val p2Sec: Int,
    val goals: Int,
    val p1Goals: Int,
    val p2Goals: Int,
    val yc: Boolean,
    val rc: Boolean,
    val ycPeriod: Int,
    val rcPeriod: Int,
    val seasonSec: Int,
    val seasonGoals: Int,
    val shiftLimitSec: Int,
    val stintSec: Int
)

@Entity(tableName = "match_state")
data class MatchStateEntity(
    @PrimaryKey val id: Int = 1,
    val homeName: String,
    val awayName: String,
    val isPlayingAway: Boolean,
    val jornada: String,
    val matchDate: String,
    val scoreboardDesign: String,
    val showCourtAsList: Boolean,
    val tacticalFormation: String,
    val customFormation1: String,
    val customFormation2: String,
    val scoreboardTextFont: String,
    val scoreboardNumberFont: String,
    val playerTextFont: String,
    val playerNumberFont: String,
    val crestPath: String?,
    val primaryColorHex: Int,
    val backgroundColorHex: Int,
    val courtColorHex: Int,
    val fieldJerseyColorHex: Int,
    val gkJerseyColorHex: Int,
    val benchJerseyColorHex: Int,
    val ledColorHex: Int,
    val benchZebraColorHex: Int,
    val syncZebraWithBackground: Boolean,
    val period: Int,
    val p1Clock: Int,
    val p1HomeGoals: Int,
    val p1AwayGoals: Int,
    val p1HomeFouls: Int,
    val p1AwayFouls: Int,
    val p2Clock: Int,
    val p2HomeGoals: Int,
    val p2AwayGoals: Int,
    val p2HomeFouls: Int,
    val p2AwayFouls: Int,
    val nextEventId: Long
)

@Entity(tableName = "goal_log")
data class GoalLogEntity(
    @PrimaryKey val id: Long,
    val orderIndex: Int,
    val period: Int,
    val min: String,
    val playerId: Int,
    val num: String,
    val name: String
)

@Entity(tableName = "home_goal_events")
data class HomeGoalEventEntity(
    @PrimaryKey val id: Long,
    val orderIndex: Int,
    val period: Int,
    val type: String,
    val logEntryId: Long?
)

@Entity(tableName = "attendance_players")
data class AttendancePlayerEntity(
    @PrimaryKey val slot: Int,
    val num: String,
    val name: String,
    val isGr: Boolean,
    val markSymbol: String,
    val convocado: Boolean,
    val shiftLimitSec: Int
)

@Entity(
    tableName = "attendance_records",
    primaryKeys = ["weekStartIso", "slot", "dayIndex"]
)
data class AttendanceRecordEntity(
    val weekStartIso: String,
    val slot: Int,
    val dayIndex: Int,
    val markSymbol: String
)

@Entity(tableName = "contacts")
data class ContactEntity(
    @PrimaryKey val slot: Int,
    val name: String,
    val relation: String,
    val phone1: String,
    val phone2: String,
    val notes: String
)

@Entity(tableName = "tactical_schemes")
data class TacticalSchemeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val category: String,
    val notes: String,
    val filePath: String,
    val format: String,
    val originalBytes: Long,
    val compressedBytes: Long,
    val createdAt: Long
)
