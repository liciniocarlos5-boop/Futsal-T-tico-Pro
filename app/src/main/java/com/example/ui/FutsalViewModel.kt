package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AttendanceMark
import com.example.data.AttendanceTab
import com.example.data.FutsalRepository
import com.example.data.FutsalRoute
import com.example.data.FutsalUiState
import com.example.data.local.FutsalDatabase
import com.example.data.toArgbCompat
import com.example.logic.MatchEngine
import com.example.ui.theme.BenchZebraStripe
import com.example.ui.theme.CourtWoodLight
import com.example.ui.theme.DefaultBackgroundSlate
import com.example.ui.theme.DefaultPrimaryBlue
import com.example.ui.theme.JerseyBenchRed
import com.example.ui.theme.JerseyFieldGreen
import com.example.ui.theme.JerseyGkGold
import com.example.ui.theme.LedGreen
import com.example.util.BackupManager
import com.example.util.ReportGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class FutsalViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: FutsalRepository =
        FutsalRepository(FutsalDatabase.getInstance(application).futsalDao())

    private val _uiState = MutableStateFlow(FutsalUiState())
    val uiState: StateFlow<FutsalUiState> = _uiState.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private var clockJob: Job? = null
    private var tickPersistCounter = 0

    init {
        viewModelScope.launch {
            val loaded = withContext(Dispatchers.IO) { repository.loadOrSeedState() }
            _uiState.value = loaded
        }
    }

    // Navigation
    fun navigateTo(route: FutsalRoute) {
        _uiState.update { it.copy(currentRoute = route) }
    }

    fun navigateBackToGame() {
        _uiState.update { it.copy(currentRoute = FutsalRoute.JOGO) }
    }

    fun openTacticSection(category: com.example.data.TacticalCategory) {
        _uiState.update {
            it.copy(
                currentRoute = FutsalRoute.ESQUEMAS,
                selectedTacticSection = category
            )
        }
    }

    // Match Clock
    fun startClock() {
        if (clockJob?.isActive == true) return
        _uiState.update { it.copy(isClockRunning = true) }
        clockJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                _uiState.update { MatchEngine.tickOneSecond(it) }
                tickPersistCounter++
                if (tickPersistCounter >= 5) {
                    tickPersistCounter = 0
                    val snapshot = _uiState.value
                    launch(Dispatchers.IO) { repository.saveMatchTick(snapshot) }
                }
            }
        }
    }

    fun pauseClock() {
        clockJob?.cancel()
        clockJob = null
        _uiState.update { it.copy(isClockRunning = false) }
        persistMatchTick()
    }

    fun resetClockOnly() {
        pauseClock()
        _uiState.update { s ->
            if (s.period == 1) s.copy(p1 = s.p1.copy(clock = 0))
            else s.copy(p2 = s.p2.copy(clock = 0))
        }
        persistMatchTick()
    }

    fun togglePeriod() {
        _uiState.update { s -> s.copy(period = if (s.period == 1) 2 else 1) }
        persistMatchTick()
    }

    fun setPeriod(targetPeriod: Int) {
        val safe = if (targetPeriod == 2) 2 else 1
        _uiState.update { s -> if (s.period == safe) s else s.copy(period = safe) }
        persistMatchTick()
    }

    // Team names & crest
    fun updateHomeName(name: String) {
        _uiState.update { it.copy(homeName = name.uppercase()) }
        persistMatchTick()
    }

    fun updateAwayName(name: String) {
        _uiState.update { it.copy(awayName = name.uppercase()) }
        persistMatchTick()
    }

    fun setPlayingAway(isAway: Boolean) {
        _uiState.update { it.copy(isPlayingAway = isAway) }
        persistMatchTick()
        _snackbarEvents.tryEmit(
            if (isAway) "Modo FORA ativo: a tua equipa está à direita do placar."
            else "Modo CASA ativo: a tua equipa está à esquerda do placar."
        )
    }

    fun updateMatchInfo(jornada: String, matchDate: String) {
        val cleanedJornada = jornada.trim().take(20)
        val cleanedDate = matchDate.trim().ifBlank { com.example.data.todayDateFormatted() }.take(20)
        _uiState.update { it.copy(jornada = cleanedJornada, matchDate = cleanedDate) }
        persistMatchTick()
        val msg = if (cleanedJornada.isNotEmpty()) {
            "Info guardada: Jornada $cleanedJornada • $cleanedDate"
        } else {
            "Data guardada: $cleanedDate"
        }
        _snackbarEvents.tryEmit(msg)
    }

    fun setScoreboardDesign(design: com.example.data.ScoreboardDesign) {
        _uiState.update { it.copy(scoreboardDesign = design) }
        persistMatchTick()
        _snackbarEvents.tryEmit("Design do placar: ${design.label}")
    }

    fun toggleCourtViewMode() {
        val nextIsList = !_uiState.value.showCourtAsList
        _uiState.update { it.copy(showCourtAsList = nextIsList) }
        persistMatchTick()
        _snackbarEvents.tryEmit(
            if (nextIsList) "Modo Lista: os 5 atletas em campo estão agora em lista."
            else "Modo Meia Quadra ativo."
        )
    }

    fun setTacticalFormation(formation: com.example.data.TacticalFormation) {
        if (_uiState.value.tacticalFormation == formation) return
        _uiState.update { it.copy(tacticalFormation = formation) }
        persistMatchTick()
        _snackbarEvents.tryEmit("Sistema tático: ${formation.code} (${formation.label})")
    }

    fun saveCustomFormation(
        formation: com.example.data.TacticalFormation,
        coords: List<Pair<Float, Float>>
    ) {
        if (coords.size != 5) return
        val clamped = coords.map { (x, y) ->
            x.coerceIn(0.12f, 0.88f) to y.coerceIn(0.14f, 0.86f)
        }
        _uiState.update { s ->
            when (formation) {
                com.example.data.TacticalFormation.CUSTOM_1 -> s.copy(
                    tacticalFormation = formation,
                    customFormation1Coords = clamped
                )
                com.example.data.TacticalFormation.CUSTOM_2 -> s.copy(
                    tacticalFormation = formation,
                    customFormation2Coords = clamped
                )
                else -> s
            }
        }
        persistMatchTick()
        _snackbarEvents.tryEmit("Esquema guardado em ${formation.label}!")
    }

    fun setScoreboardTextFont(font: com.example.data.TextFontStyle) {
        _uiState.update { it.copy(scoreboardTextFont = font) }
        persistMatchTick()
    }

    fun setScoreboardNumberFont(font: com.example.data.NumberFontStyle) {
        _uiState.update { it.copy(scoreboardNumberFont = font) }
        persistMatchTick()
    }

    fun setPlayerTextFont(font: com.example.data.TextFontStyle) {
        _uiState.update { it.copy(playerTextFont = font) }
        persistMatchTick()
    }

    fun setPlayerNumberFont(font: com.example.data.NumberFontStyle) {
        _uiState.update { it.copy(playerNumberFont = font) }
        persistMatchTick()
    }

    fun saveClubCrest(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val context = getApplication<Application>()
                val dest = File(context.filesDir, "club_crest.img")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(dest).use { output -> input.copyTo(output) }
                }
                val stampedPath = "${dest.absolutePath}?t=${System.currentTimeMillis()}"
                _uiState.update { it.copy(crestPath = stampedPath) }
                repository.saveMatchTick(_uiState.value)
                _snackbarEvents.tryEmit("Emblema atualizado!")
            } catch (_: Exception) {
                _snackbarEvents.tryEmit("Não foi possível carregar o emblema.")
            }
        }
    }

    // Scoring & Synchronized Goal Undo
    fun changeScore(isHome: Boolean, delta: Int) {
        _uiState.update { MatchEngine.changeScore(it, isHome, delta) }
        persistMatchAndGoals()
    }

    fun addPlayerGoal(slotIndex: Int) {
        val (nextState, msg) = MatchEngine.addPlayerGoal(_uiState.value, slotIndex)
        _uiState.value = nextState
        if (msg != null) _snackbarEvents.tryEmit(msg)
        persistMatchAndGoals()
    }

    fun undoLastGoal() {
        val (nextState, msg) = MatchEngine.undoLastGoal(_uiState.value)
        _uiState.value = nextState
        if (msg != null) {
            _snackbarEvents.tryEmit(msg)
        } else {
            _snackbarEvents.tryEmit("Nenhum golo registado para anular.")
        }
        persistMatchAndGoals()
    }

    fun cycleFoul(isHome: Boolean) {
        _uiState.update { MatchEngine.cycleFoul(it, isHome) }
        persistMatchTick()
    }

    // Player Selection, Swaps & Cards
    fun selectCourtPlayer(slotIndex: Int) {
        _uiState.update { s ->
            val current = s.selectedCourtIdx
            when {
                current == null -> s.copy(selectedCourtIdx = slotIndex)
                current == slotIndex -> s.copy(selectedCourtIdx = null)
                else -> MatchEngine.swapSlots(s, current, slotIndex)
            }
        }
        persistMatchTick()
    }

    fun tapBenchPlayer(benchIndex: Int) {
        val selected = _uiState.value.selectedCourtIdx
        if (selected == null) {
            _snackbarEvents.tryEmit("Arrasta a camisola para trocar (ou toca primeiro na quadra e depois no suplente).")
            return
        }
        swapSlots(selected, benchIndex)
    }

    fun swapSlots(fromIdx: Int, toIdx: Int) {
        if (fromIdx == toIdx) return
        _uiState.update { MatchEngine.swapSlots(it, fromIdx, toIdx) }
        persistMatchTick()
    }

    fun toggleCard(slotIndex: Int, isYellow: Boolean) {
        _uiState.update { MatchEngine.toggleCard(it, slotIndex, isYellow) }
        persistMatchTick()
    }

    fun newGame() {
        pauseClock()
        _uiState.update { MatchEngine.newGame(it) }
        persistMatchAndGoals()
        _snackbarEvents.tryEmit("Novo jogo iniciado!")
    }

    // Attendance
    fun switchAttendanceTab(tab: AttendanceTab) {
        _uiState.update { it.copy(attendanceTab = tab) }
    }

    fun toggleAttendanceLockAll() {
        _uiState.update { s ->
            val unlock = !s.allAttendanceUnlocked
            s.copy(attendance = s.attendance.map { it.copy(locked = !unlock) })
        }
    }

    fun toggleAttendanceLock(slot: Int) {
        _uiState.update { s ->
            s.copy(attendance = s.attendance.map {
                if (it.slot == slot) it.copy(locked = !it.locked) else it
            })
        }
    }

    fun updateAttendanceNum(slot: Int, num: String) {
        _uiState.update { s ->
            s.copy(attendance = s.attendance.map {
                if (it.slot == slot) it.copy(num = num) else it
            })
        }
        persistAttendance()
    }

    fun updateAttendanceName(slot: Int, name: String) {
        _uiState.update { s ->
            s.copy(attendance = s.attendance.map {
                if (it.slot == slot) it.copy(name = name) else it
            })
        }
        persistAttendance()
    }

    fun toggleAttendanceGr(slot: Int) {
        _uiState.update { s ->
            s.copy(attendance = s.attendance.map {
                if (it.slot == slot) it.copy(isGr = !it.isGr) else it
            })
        }
        persistAttendance()
    }

    fun shiftAttendanceWeek(deltaWeeks: Int) {
        _uiState.update { s ->
            s.copy(
                selectedWeekStartIso = com.example.util.AttendanceDateUtils.shiftWeek(
                    s.selectedWeekStartIso,
                    deltaWeeks
                )
            )
        }
    }

    fun goToCurrentAttendanceWeek() {
        _uiState.update {
            it.copy(selectedWeekStartIso = com.example.util.AttendanceDateUtils.currentWeekStartIso())
        }
    }

    fun shiftAttendanceMonth(deltaMonths: Int) {
        _uiState.update { s ->
            val (y, m) = s.selectedMonthYear
            s.copy(selectedMonthYear = com.example.util.AttendanceDateUtils.shiftMonth(y, m, deltaMonths))
        }
    }

    fun cycleAttendanceDayMark(slot: Int, dayIndex: Int) {
        val current = _uiState.value
        val weekIso = current.selectedWeekStartIso
        val key = com.example.util.AttendanceDateUtils.recordKey(weekIso, slot, dayIndex)
        val nextMark = (current.attendanceRecords[key] ?: AttendanceMark.NONE).next()
        _uiState.update { s ->
            val nextMap = s.attendanceRecords.toMutableMap()
            if (nextMark == AttendanceMark.NONE) {
                nextMap.remove(key)
            } else {
                nextMap[key] = nextMark
            }
            s.copy(attendanceRecords = nextMap)
        }
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveAttendanceRecord(weekIso, slot, dayIndex, nextMark)
        }
    }

    fun cycleAttendanceMark(slot: Int) {
        _uiState.update { s ->
            s.copy(attendance = s.attendance.map {
                if (it.slot == slot) it.copy(mark = it.mark.next()) else it
            })
        }
        persistAttendance()
    }

    fun toggleAttendanceConvocado(slot: Int) {
        _uiState.update { s ->
            s.copy(attendance = s.attendance.map {
                if (it.slot == slot) it.copy(convocado = !it.convocado) else it
            })
        }
        persistAttendance()
    }

    fun updateAttendanceShiftLimit(slot: Int, limitSec: Int) {
        val safeLimit = limitSec.coerceIn(0, 3600)
        var targetName = ""
        var targetNum = ""
        _uiState.update { s ->
            val updatedAtt = s.attendance.map { a ->
                if (a.slot == slot) {
                    targetName = a.name
                    targetNum = a.num
                    a.copy(shiftLimitSec = safeLimit)
                } else a
            }
            val updatedPlayers = s.players.map { p ->
                val matches = targetName.isNotBlank() &&
                    p.name.equals(targetName, ignoreCase = true) &&
                    (targetNum.isBlank() || p.num == targetNum)
                if (matches) p.copy(shiftLimitSec = safeLimit) else p
            }
            s.copy(attendance = updatedAtt, players = updatedPlayers)
        }
        persistAttendance()
        persistMatchTick()
        val label = if (safeLimit == 0) "desativado" else com.example.data.formatClock(safeLimit)
        _snackbarEvents.tryEmit("Tempo seguido de ${targetName.ifBlank { "atleta" }}: $label")
    }

    fun applyShiftLimitToAllConvocados(limitSec: Int) {
        val safeLimit = limitSec.coerceIn(0, 3600)
        _uiState.update { s ->
            val updatedAtt = s.attendance.map { a ->
                if (a.convocado) a.copy(shiftLimitSec = safeLimit) else a
            }
            val convocadoKeys = updatedAtt
                .filter { it.convocado && it.name.isNotBlank() }
                .map { it.num.trim() to it.name.trim().uppercase() }
                .toSet()
            val updatedPlayers = s.players.map { p ->
                val key = p.num.trim() to p.name.trim().uppercase()
                if (key in convocadoKeys) p.copy(shiftLimitSec = safeLimit) else p
            }
            s.copy(attendance = updatedAtt, players = updatedPlayers)
        }
        persistAttendance()
        persistMatchTick()
        val label = if (safeLimit == 0) "desativado" else com.example.data.formatClock(safeLimit)
        _snackbarEvents.tryEmit("Tempo seguido aplicado a todos os convocados: $label")
    }

    fun applyConvocadosToGame() {
        val current = _uiState.value
        if (current.convocadosCount == 0) {
            _snackbarEvents.tryEmit("Seleciona pelo menos um atleta convocado.")
            return
        }
        pauseClock()
        _uiState.update { s ->
            MatchEngine.applyConvocados(s, s.attendance).copy(currentRoute = FutsalRoute.JOGO)
        }
        persistMatchAndGoals()
        _snackbarEvents.tryEmit("Convocados passados para o jogo!")
    }

    fun clearAllAttendanceAndGame() {
        pauseClock()
        _uiState.update { s ->
            val clearedAtt = s.attendance.map {
                it.copy(num = "", name = "", isGr = false, convocado = false, mark = AttendanceMark.PRESENT)
            }
            val clearedPlayers = s.players.map {
                it.copy(
                    num = "", name = "", isGr = false,
                    sec = 0, p1Sec = 0, p2Sec = 0,
                    goals = 0, p1Goals = 0, p2Goals = 0,
                    yc = false, rc = false, ycPeriod = 0, rcPeriod = 0
                )
            }
            s.copy(
                attendance = clearedAtt,
                attendanceRecords = emptyMap(),
                players = clearedPlayers,
                goalLog = emptyList(),
                homeGoalEvents = emptyList(),
                p1 = s.p1.copy(clock = 0, homeGoals = 0, awayGoals = 0, homeFouls = 0, awayFouls = 0),
                p2 = s.p2.copy(clock = 0, homeGoals = 0, awayGoals = 0, homeFouls = 0, awayFouls = 0),
                period = 1,
                selectedCourtIdx = null
            )
        }
        viewModelScope.launch(Dispatchers.IO) { repository.saveSnapshot(_uiState.value) }
        _snackbarEvents.tryEmit("Presenças e Ficha de Jogo limpas.")
    }

    // Contacts
    fun toggleContactLock(slot: Int) {
        _uiState.update { s ->
            s.copy(contacts = s.contacts.map {
                if (it.slot == slot) it.copy(locked = !it.locked) else it
            })
        }
    }

    fun updateContactField(
        slot: Int,
        name: String? = null,
        relation: String? = null,
        phone1: String? = null,
        phone2: String? = null,
        notes: String? = null
    ) {
        _uiState.update { s ->
            s.copy(contacts = s.contacts.map { c ->
                if (c.slot == slot) c.copy(
                    name = name ?: c.name,
                    relation = relation ?: c.relation,
                    phone1 = phone1 ?: c.phone1,
                    phone2 = phone2 ?: c.phone2,
                    notes = notes ?: c.notes
                ) else c
            })
        }
        persistContacts()
    }

    fun clearAllContacts() {
        _uiState.update { s ->
            s.copy(contacts = s.contacts.map {
                it.copy(name = "", relation = "", phone1 = "", phone2 = "", notes = "")
            })
        }
        persistContacts()
        _snackbarEvents.tryEmit("Contactos de emergência limpos.")
    }

    // Season
    fun resetSeason() {
        _uiState.update { s ->
            s.copy(players = s.players.map { it.copy(seasonSec = 0, seasonGoals = 0) })
        }
        persistMatchTick()
        _snackbarEvents.tryEmit("Estatísticas da época zeradas.")
    }

    // Theme Colors
    fun setPrimaryColor(argb: Int) {
        _uiState.update { it.copy(primaryColorHex = argb) }
        persistMatchTick()
    }

    fun setBackgroundColor(argb: Int) {
        _uiState.update { s ->
            if (s.syncZebraWithBackground) {
                s.copy(backgroundColorHex = argb, benchZebraColorHex = argb)
            } else {
                s.copy(backgroundColorHex = argb)
            }
        }
        persistMatchTick()
    }

    fun setCourtColor(argb: Int) {
        _uiState.update { it.copy(courtColorHex = argb) }
        persistMatchTick()
    }

    fun setFieldJerseyColor(argb: Int) {
        _uiState.update { it.copy(fieldJerseyColorHex = argb) }
        persistMatchTick()
    }

    fun setGkJerseyColor(argb: Int) {
        _uiState.update { it.copy(gkJerseyColorHex = argb) }
        persistMatchTick()
    }

    fun setBenchJerseyColor(argb: Int) {
        _uiState.update { it.copy(benchJerseyColorHex = argb) }
        persistMatchTick()
    }

    fun setLedColor(argb: Int) {
        _uiState.update { it.copy(ledColorHex = argb) }
        persistMatchTick()
    }

    fun setBenchZebraColor(argb: Int) {
        _uiState.update { it.copy(benchZebraColorHex = argb, syncZebraWithBackground = false) }
        persistMatchTick()
    }

    fun setSyncZebraWithBackground(sync: Boolean) {
        _uiState.update { s ->
            if (sync) {
                s.copy(syncZebraWithBackground = true, benchZebraColorHex = s.backgroundColorHex)
            } else {
                s.copy(syncZebraWithBackground = false)
            }
        }
        persistMatchTick()
    }

    fun resetColors() {
        _uiState.update {
            it.copy(
                primaryColorHex = DefaultPrimaryBlue.toArgbCompat(),
                backgroundColorHex = DefaultBackgroundSlate.toArgbCompat(),
                courtColorHex = CourtWoodLight.toArgbCompat(),
                fieldJerseyColorHex = JerseyFieldGreen.toArgbCompat(),
                gkJerseyColorHex = JerseyGkGold.toArgbCompat(),
                benchJerseyColorHex = JerseyBenchRed.toArgbCompat(),
                ledColorHex = LedGreen.toArgbCompat(),
                benchZebraColorHex = BenchZebraStripe.toArgbCompat(),
                syncZebraWithBackground = false,
                scoreboardTextFont = com.example.data.TextFontStyle.SPACE_GROTESK,
                scoreboardNumberFont = com.example.data.NumberFontStyle.JETBRAINS_MONO,
                playerTextFont = com.example.data.TextFontStyle.SPACE_GROTESK,
                playerNumberFont = com.example.data.NumberFontStyle.SPACE_GROTESK
            )
        }
        persistMatchTick()
    }

    // Official Sheet Modal
    fun openGameReport() {
        val sheet = ReportGenerator.buildGameReport(_uiState.value)
        _uiState.update { it.copy(officialSheet = sheet) }
    }

    fun openAttendanceReport(tipo: String) {
        val s = _uiState.value
        val sheet = ReportGenerator.buildAttendanceReport(
            tab = s.attendanceTab,
            attendance = s.attendance,
            weekStartIso = s.selectedWeekStartIso,
            selectedMonthYear = s.selectedMonthYear,
            records = s.attendanceRecords
        )
        _uiState.update { it.copy(officialSheet = sheet) }
    }

    fun openContactsReport() {
        val sheet = ReportGenerator.buildContactsReport(_uiState.value.contacts)
        _uiState.update { it.copy(officialSheet = sheet) }
    }

    fun openSeasonReport() {
        val sheet = ReportGenerator.buildSeasonReport(_uiState.value.players)
        _uiState.update { it.copy(officialSheet = sheet) }
    }

    fun closeOfficialSheet() {
        _uiState.update { it.copy(officialSheet = null) }
    }

    // Full Local Backup & Restore (SAF JSON)
    fun exportBackup(uri: Uri) {
        val snapshot = _uiState.value
        viewModelScope.launch(Dispatchers.IO) {
            val result = BackupManager.exportToUri(getApplication(), uri, snapshot)
            if (result.isSuccess) {
                _snackbarEvents.tryEmit("Backup total guardado com sucesso!")
            } else {
                _snackbarEvents.tryEmit("Erro ao guardar backup: ${result.exceptionOrNull()?.localizedMessage ?: "desconhecido"}")
            }
        }
    }

    fun importBackup(uri: Uri) {
        pauseClock()
        val current = _uiState.value
        viewModelScope.launch(Dispatchers.IO) {
            val result = BackupManager.importFromUri(getApplication(), uri, current)
            result.onSuccess { restored ->
                repository.saveSnapshot(restored)
                _uiState.value = restored
                _snackbarEvents.tryEmit("Backup restaurado com sucesso!")
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Ficheiro de backup inválido.")
            }
        }
    }

    // Tactical Schemes (auto-converted to smallest WebP/JPEG format)
    fun importTacticalSchemes(
        uris: List<Uri>,
        category: com.example.data.TacticalCategory = com.example.data.TacticalCategory.CANTOS
    ) {
        if (uris.isEmpty()) return
        viewModelScope.launch(Dispatchers.IO) {
            val context = getApplication<Application>()
            var importedCount = 0
            var totalSavedBytes = 0L
            val currentCount = _uiState.value.tacticalSchemes.size
            uris.forEachIndexed { idx, uri ->
                val result = com.example.util.TacticsStorageManager.importAndOptimize(
                    context = context,
                    uri = uri,
                    fallbackIndex = currentCount + idx + 1,
                    category = category
                )
                result.onSuccess { scheme ->
                    repository.insertTacticalScheme(scheme)
                    importedCount++
                    totalSavedBytes += (scheme.originalBytes - scheme.compressedBytes).coerceAtLeast(0L)
                }
            }
            if (importedCount > 0) {
                val refreshed = repository.getTacticalSchemes()
                _uiState.update { it.copy(tacticalSchemes = refreshed) }
                val savedLabel = com.example.util.TacticsStorageManager.formatSize(totalSavedBytes)
                val msg = if (importedCount == 1) {
                    "Esquema guardado em ${category.label} (−$savedLabel)!"
                } else {
                    "$importedCount esquemas em ${category.label} (−$savedLabel poupados)!"
                }
                _snackbarEvents.tryEmit(msg)
            } else {
                _snackbarEvents.tryEmit("Não foi possível importar os esquemas selecionados.")
            }
        }
    }

    fun updateTacticalScheme(
        id: Long,
        title: String,
        category: com.example.data.TacticalCategory,
        notes: String
    ) {
        val cleanTitle = title.trim().ifBlank { "Esquema Tático" }.take(40)
        val cleanNotes = notes.trim().take(300)
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateTacticalSchemeMeta(id, cleanTitle, category, cleanNotes)
            val refreshed = repository.getTacticalSchemes()
            _uiState.update { it.copy(tacticalSchemes = refreshed) }
            _snackbarEvents.tryEmit("Esquema atualizado.")
        }
    }

    fun deleteTacticalScheme(scheme: com.example.data.TacticalScheme) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteTacticalSchemeById(scheme.id)
            com.example.util.TacticsStorageManager.deleteFile(scheme.filePath)
            val refreshed = repository.getTacticalSchemes()
            _uiState.update { it.copy(tacticalSchemes = refreshed) }
            _snackbarEvents.tryEmit("Esquema removido.")
        }
    }

    private fun persistMatchTick() {
        val snapshot = _uiState.value
        viewModelScope.launch(Dispatchers.IO) { repository.saveMatchTick(snapshot) }
    }

    private fun persistMatchAndGoals() {
        val snapshot = _uiState.value
        viewModelScope.launch(Dispatchers.IO) { repository.saveMatchAndGoals(snapshot) }
    }

    private fun persistAttendance() {
        val list = _uiState.value.attendance
        viewModelScope.launch(Dispatchers.IO) { repository.saveAttendance(list) }
    }

    private fun persistContacts() {
        val list = _uiState.value.contacts
        viewModelScope.launch(Dispatchers.IO) { repository.saveContacts(list) }
    }

    override fun onCleared() {
        clockJob?.cancel()
        super.onCleared()
    }
}
