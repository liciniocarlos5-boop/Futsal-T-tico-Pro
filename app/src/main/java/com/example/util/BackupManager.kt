package com.example.util

import android.content.Context
import android.net.Uri
import android.util.Base64
import com.example.data.AttendanceMark
import com.example.data.AttendancePlayer
import com.example.data.ContactEntry
import com.example.data.FutsalUiState
import com.example.data.GoalLogEntry
import com.example.data.HalfState
import com.example.data.HomeGoalEvent
import com.example.data.HomeGoalEventType
import com.example.data.PlayerState
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object BackupManager {

    private const val BACKUP_FORMAT = "futsal_tatico_pro_backup"
    private const val BACKUP_VERSION = 1

    fun defaultBackupFileName(): String {
        val stamp = SimpleDateFormat("yyyy-MM-dd_HHmm", Locale.US).format(Date())
        return "futsal_tatico_backup_$stamp.json"
    }

    fun exportToUri(context: Context, uri: Uri, state: FutsalUiState): Result<Unit> = runCatching {
        val json = serialize(context, state).toString(2)
        val output = context.contentResolver.openOutputStream(uri)
            ?: error("Não foi possível abrir o ficheiro de destino.")
        output.use { stream ->
            stream.write(json.toByteArray(Charsets.UTF_8))
            stream.flush()
        }
    }

    fun importFromUri(context: Context, uri: Uri, current: FutsalUiState): Result<FutsalUiState> =
        runCatching {
            val input = context.contentResolver.openInputStream(uri)
                ?: error("Não foi possível ler o ficheiro selecionado.")
            val raw = input.use { it.readBytes().toString(Charsets.UTF_8) }
            deserialize(context, raw, current)
        }

    fun serialize(context: Context, state: FutsalUiState): JSONObject {
        val root = JSONObject()
        root.put("format", BACKUP_FORMAT)
        root.put("version", BACKUP_VERSION)
        root.put("exportedAt", System.currentTimeMillis())

        val settings = JSONObject().apply {
            put("homeName", state.homeName)
            put("awayName", state.awayName)
            put("isPlayingAway", state.isPlayingAway)
            put("jornada", state.jornada)
            put("matchDate", state.matchDate)
            put("scoreboardDesign", state.scoreboardDesign.name)
            put("showCourtAsList", state.showCourtAsList)
            put("tacticalFormation", state.tacticalFormation.name)
            put("customFormation1", com.example.data.TacticalFormation.encodeCoords(state.customFormation1Coords))
            put("customFormation2", com.example.data.TacticalFormation.encodeCoords(state.customFormation2Coords))
            put("scoreboardTextFont", state.scoreboardTextFont.name)
            put("scoreboardNumberFont", state.scoreboardNumberFont.name)
            put("playerTextFont", state.playerTextFont.name)
            put("playerNumberFont", state.playerNumberFont.name)
            put("primaryColorHex", state.primaryColorHex)
            put("backgroundColorHex", state.backgroundColorHex)
            put("courtColorHex", state.courtColorHex)
            put("fieldJerseyColorHex", state.fieldJerseyColorHex)
            put("gkJerseyColorHex", state.gkJerseyColorHex)
            put("benchJerseyColorHex", state.benchJerseyColorHex)
            put("ledColorHex", state.ledColorHex)
            put("benchZebraColorHex", state.benchZebraColorHex)
            put("syncZebraWithBackground", state.syncZebraWithBackground)
            put("period", state.period)
            put("nextEventId", state.nextEventId)
            val crestBase64 = encodeCrestBase64(state.crestPath)
            if (crestBase64 != null) put("crestBase64", crestBase64)
        }
        root.put("settings", settings)

        root.put("p1", encodeHalf(state.p1))
        root.put("p2", encodeHalf(state.p2))

        val playersArr = JSONArray()
        state.players.forEach { p ->
            playersArr.put(JSONObject().apply {
                put("id", p.id)
                put("num", p.num)
                put("name", p.name)
                put("isGr", p.isGr)
                put("sec", p.sec)
                put("p1Sec", p.p1Sec)
                put("p2Sec", p.p2Sec)
                put("goals", p.goals)
                put("p1Goals", p.p1Goals)
                put("p2Goals", p.p2Goals)
                put("yc", p.yc)
                put("rc", p.rc)
                put("ycPeriod", p.ycPeriod)
                put("rcPeriod", p.rcPeriod)
                put("seasonSec", p.seasonSec)
                put("seasonGoals", p.seasonGoals)
                put("shiftLimitSec", p.shiftLimitSec)
                put("stintSec", p.stintSec)
            })
        }
        root.put("players", playersArr)

        val logArr = JSONArray()
        state.goalLog.forEach { g ->
            logArr.put(JSONObject().apply {
                put("id", g.id)
                put("period", g.period)
                put("min", g.min)
                put("playerId", g.playerId)
                put("num", g.num)
                put("name", g.name)
            })
        }
        root.put("goalLog", logArr)

        val eventsArr = JSONArray()
        state.homeGoalEvents.forEach { e ->
            eventsArr.put(JSONObject().apply {
                put("id", e.id)
                put("period", e.period)
                put("type", e.type.name)
                if (e.logEntryId != null) put("logEntryId", e.logEntryId)
            })
        }
        root.put("homeGoalEvents", eventsArr)

        val attArr = JSONArray()
        state.attendance.forEach { a ->
            attArr.put(JSONObject().apply {
                put("slot", a.slot)
                put("num", a.num)
                put("name", a.name)
                put("isGr", a.isGr)
                put("mark", a.mark.symbol)
                put("convocado", a.convocado)
                put("shiftLimitSec", a.shiftLimitSec)
            })
        }
        root.put("attendance", attArr)

        val recordsArr = JSONArray()
        state.attendanceRecords.forEach { (key, mark) ->
            if (mark == AttendanceMark.NONE) return@forEach
            val parsed = AttendanceDateUtils.parseRecordKey(key) ?: return@forEach
            recordsArr.put(JSONObject().apply {
                put("weekStartIso", parsed.first)
                put("slot", parsed.second)
                put("dayIndex", parsed.third)
                put("mark", mark.symbol)
            })
        }
        root.put("attendanceRecords", recordsArr)

        val contactsArr = JSONArray()
        state.contacts.forEach { c ->
            contactsArr.put(JSONObject().apply {
                put("slot", c.slot)
                put("name", c.name)
                put("relation", c.relation)
                put("phone1", c.phone1)
                put("phone2", c.phone2)
                put("notes", c.notes)
            })
        }
        root.put("contacts", contactsArr)

        return root
    }

    fun deserialize(context: Context, rawJson: String, current: FutsalUiState): FutsalUiState {
        val root = JSONObject(rawJson)
        val format = root.optString("format", "")
        require(format == BACKUP_FORMAT) {
            "Ficheiro inválido: não é um backup do Futsal Tático Pro."
        }

        val settings = root.getJSONObject("settings")
        val crestPath = if (settings.has("crestBase64") && !settings.isNull("crestBase64")) {
            decodeAndSaveCrest(context, settings.getString("crestBase64"))
        } else {
            null
        }

        val p1 = decodeHalf(root.getJSONObject("p1"))
        val p2 = decodeHalf(root.getJSONObject("p2"))

        val playersArr = root.getJSONArray("players")
        val players = (0 until playersArr.length()).map { i ->
            val o = playersArr.getJSONObject(i)
            PlayerState(
                id = o.optInt("id", i + 1),
                num = o.optString("num", ""),
                name = o.optString("name", ""),
                isGr = o.optBoolean("isGr", false),
                sec = o.optInt("sec", 0),
                p1Sec = o.optInt("p1Sec", 0),
                p2Sec = o.optInt("p2Sec", 0),
                goals = o.optInt("goals", 0),
                p1Goals = o.optInt("p1Goals", 0),
                p2Goals = o.optInt("p2Goals", 0),
                yc = o.optBoolean("yc", false),
                rc = o.optBoolean("rc", false),
                ycPeriod = o.optInt("ycPeriod", 0),
                rcPeriod = o.optInt("rcPeriod", 0),
                seasonSec = o.optInt("seasonSec", 0),
                seasonGoals = o.optInt("seasonGoals", 0),
                shiftLimitSec = o.optInt("shiftLimitSec", 0),
                stintSec = o.optInt("stintSec", 0)
            )
        }.ifEmpty { current.players }

        val logArr = root.optJSONArray("goalLog") ?: JSONArray()
        val goalLog = (0 until logArr.length()).map { i ->
            val o = logArr.getJSONObject(i)
            GoalLogEntry(
                id = o.getLong("id"),
                period = o.getInt("period"),
                min = o.optString("min", "00:00"),
                playerId = o.getInt("playerId"),
                num = o.optString("num", ""),
                name = o.optString("name", "")
            )
        }

        val eventsArr = root.optJSONArray("homeGoalEvents") ?: JSONArray()
        val homeGoalEvents = (0 until eventsArr.length()).map { i ->
            val o = eventsArr.getJSONObject(i)
            val typeStr = o.optString("type", HomeGoalEventType.MANUAL.name)
            HomeGoalEvent(
                id = o.getLong("id"),
                period = o.getInt("period"),
                type = if (typeStr == HomeGoalEventType.PLAYER.name) {
                    HomeGoalEventType.PLAYER
                } else {
                    HomeGoalEventType.MANUAL
                },
                logEntryId = if (o.has("logEntryId") && !o.isNull("logEntryId")) {
                    o.getLong("logEntryId")
                } else null
            )
        }

        val attArr = root.optJSONArray("attendance") ?: JSONArray()
        val attendance = (0 until attArr.length()).map { i ->
            val o = attArr.getJSONObject(i)
            AttendancePlayer(
                slot = o.optInt("slot", i),
                num = o.optString("num", ""),
                name = o.optString("name", ""),
                isGr = o.optBoolean("isGr", false),
                mark = AttendanceMark.fromSymbol(o.optString("mark", AttendanceMark.PRESENT.symbol)),
                convocado = o.optBoolean("convocado", false),
                locked = true,
                shiftLimitSec = o.optInt("shiftLimitSec", 0)
            )
        }.ifEmpty { current.attendance }

        val recordsArr = root.optJSONArray("attendanceRecords") ?: JSONArray()
        val attendanceRecords = mutableMapOf<String, AttendanceMark>()
        for (i in 0 until recordsArr.length()) {
            val o = recordsArr.getJSONObject(i)
            val weekIso = o.optString("weekStartIso", "")
            val slot = o.optInt("slot", -1)
            val dayIdx = o.optInt("dayIndex", -1)
            val mark = AttendanceMark.fromSymbol(o.optString("mark", ""))
            if (AttendanceDateUtils.isValidIsoDate(weekIso) && slot >= 0 && dayIdx in 0..6 && mark != AttendanceMark.NONE) {
                attendanceRecords[AttendanceDateUtils.recordKey(weekIso, slot, dayIdx)] = mark
            }
        }

        val contactsArr = root.optJSONArray("contacts") ?: JSONArray()
        val contacts = (0 until contactsArr.length()).map { i ->
            val o = contactsArr.getJSONObject(i)
            ContactEntry(
                slot = o.optInt("slot", i),
                name = o.optString("name", ""),
                relation = o.optString("relation", ""),
                phone1 = o.optString("phone1", ""),
                phone2 = o.optString("phone2", ""),
                notes = o.optString("notes", ""),
                locked = true
            )
        }.ifEmpty { current.contacts }

        val maxExistingId = maxOf(
            goalLog.maxOfOrNull { it.id } ?: 0L,
            homeGoalEvents.maxOfOrNull { it.id } ?: 0L
        )
        val nextId = maxOf(settings.optLong("nextEventId", 1L), maxExistingId + 1L)

        return current.copy(
            homeName = settings.optString("homeName", current.homeName),
            awayName = settings.optString("awayName", current.awayName),
            isPlayingAway = settings.optBoolean("isPlayingAway", current.isPlayingAway),
            jornada = settings.optString("jornada", current.jornada),
            matchDate = settings.optString("matchDate", current.matchDate).ifBlank { com.example.data.todayDateFormatted() },
            scoreboardDesign = com.example.data.ScoreboardDesign.fromName(
                settings.optString("scoreboardDesign", current.scoreboardDesign.name)
            ),
            showCourtAsList = settings.optBoolean("showCourtAsList", current.showCourtAsList),
            tacticalFormation = com.example.data.TacticalFormation.fromName(
                settings.optString("tacticalFormation", current.tacticalFormation.name)
            ),
            customFormation1Coords = com.example.data.TacticalFormation.decodeCoords(
                settings.optString("customFormation1", ""),
                current.customFormation1Coords
            ),
            customFormation2Coords = com.example.data.TacticalFormation.decodeCoords(
                settings.optString("customFormation2", ""),
                current.customFormation2Coords
            ),
            scoreboardTextFont = com.example.data.TextFontStyle.fromName(
                settings.optString("scoreboardTextFont", current.scoreboardTextFont.name)
            ),
            scoreboardNumberFont = com.example.data.NumberFontStyle.fromName(
                settings.optString("scoreboardNumberFont", current.scoreboardNumberFont.name)
            ),
            playerTextFont = com.example.data.TextFontStyle.fromName(
                settings.optString("playerTextFont", current.playerTextFont.name)
            ),
            playerNumberFont = com.example.data.NumberFontStyle.fromName(
                settings.optString("playerNumberFont", current.playerNumberFont.name)
            ),
            crestPath = crestPath,
            primaryColorHex = settings.optInt("primaryColorHex", current.primaryColorHex),
            backgroundColorHex = settings.optInt("backgroundColorHex", current.backgroundColorHex),
            courtColorHex = settings.optInt("courtColorHex", current.courtColorHex),
            fieldJerseyColorHex = settings.optInt("fieldJerseyColorHex", current.fieldJerseyColorHex),
            gkJerseyColorHex = settings.optInt("gkJerseyColorHex", current.gkJerseyColorHex),
            benchJerseyColorHex = settings.optInt("benchJerseyColorHex", current.benchJerseyColorHex),
            ledColorHex = settings.optInt("ledColorHex", current.ledColorHex),
            benchZebraColorHex = settings.optInt("benchZebraColorHex", current.benchZebraColorHex),
            syncZebraWithBackground = settings.optBoolean("syncZebraWithBackground", current.syncZebraWithBackground),
            period = settings.optInt("period", 1).coerceIn(1, 2),
            isClockRunning = false,
            p1 = p1,
            p2 = p2,
            players = players,
            goalLog = goalLog,
            homeGoalEvents = homeGoalEvents,
            nextEventId = nextId,
            selectedCourtIdx = null,
            attendance = attendance,
            attendanceRecords = attendanceRecords,
            contacts = contacts,
            officialSheet = null,
            isLoaded = true
        )
    }

    private fun encodeHalf(half: HalfState): JSONObject = JSONObject().apply {
        put("clock", half.clock)
        put("homeGoals", half.homeGoals)
        put("awayGoals", half.awayGoals)
        put("homeFouls", half.homeFouls)
        put("awayFouls", half.awayFouls)
    }

    private fun decodeHalf(o: JSONObject): HalfState = HalfState(
        clock = o.optInt("clock", 0),
        homeGoals = o.optInt("homeGoals", 0),
        awayGoals = o.optInt("awayGoals", 0),
        homeFouls = o.optInt("homeFouls", 0),
        awayFouls = o.optInt("awayFouls", 0)
    )

    private fun encodeCrestBase64(crestPath: String?): String? {
        if (crestPath.isNullOrBlank()) return null
        val file = File(crestPath.substringBefore("?t="))
        if (!file.exists()) return null
        return runCatching {
            Base64.encodeToString(file.readBytes(), Base64.NO_WRAP)
        }.getOrNull()
    }

    private fun decodeAndSaveCrest(context: Context, base64: String): String? {
        return runCatching {
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            val dest = File(context.filesDir, "club_crest.img")
            FileOutputStream(dest).use { it.write(bytes) }
            "${dest.absolutePath}?t=${System.currentTimeMillis()}"
        }.getOrNull()
    }
}
