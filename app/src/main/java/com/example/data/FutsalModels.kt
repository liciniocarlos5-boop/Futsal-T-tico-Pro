package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.BenchZebraStripe
import com.example.ui.theme.CourtWoodLight
import com.example.ui.theme.DefaultBackgroundSlate
import com.example.ui.theme.DefaultPrimaryBlue
import com.example.ui.theme.JerseyBenchRed
import com.example.ui.theme.JerseyFieldGreen
import com.example.ui.theme.JerseyGkGold
import com.example.ui.theme.LedGreen

enum class FutsalRoute(val title: String) {
    JOGO("Ecrã de Jogo"),
    PRESENCAS("Presenças & Convocados"),
    CONTACTOS("Contactos & Emergência"),
    EPOCA("Estatísticas da Época"),
    PLACAR("Design do Placar"),
    ESQUEMAS("Esquemas Táticos"),
    CORES("Personalizar Cores"),
    TUTORIAL("Tutorial Completo"),
    PRIVACIDADE("Política de Privacidade")
}

enum class ScoreboardDesign(val label: String, val description: String) {
    LED_CLASSIC("LED Clássico", "Placar digital escuro tradicional com dígitos luminosos."),
    ESTADIO_VS("Estádio VS", "Estilo de controlo de jogo em azul-marinho com VS, data/jornada e parciais."),
    ARENA_PRO_SPLIT("Arena Pro Split", "Painéis separados compactos com separador VS e relógio dividido."),
    TV_BROADCAST("Transmissão TV", "Barra estilo televisão com destaques de cor por equipa."),
    MINIMAL_LIGHT("Clean / Claro", "Fundo claro de alto contraste, ideal para pavilhões luminosos."),
    NEON_ARENA("Pavilhão Neon", "Visual moderno preto obsidiana com moldura e dígitos neon.");

    companion object {
        fun fromName(name: String): ScoreboardDesign =
            entries.firstOrNull { it.name == name } ?: LED_CLASSIC
    }
}

fun todayDateFormatted(): String {
    val sdf = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault())
    return sdf.format(java.util.Date())
}

enum class AttendanceTab(val label: String) {
    SEMANAL("Semanal"),
    MENSAL("Mensal"),
    ANUAL("Anual")
}

enum class AttendanceMark(val symbol: String, val label: String) {
    PRESENT("✔", "Presente"),
    JUSTIFIED("J", "Justificada"),
    ABSENT("✖", "Falta");

    fun next(): AttendanceMark {
        val values = entries
        return values[(ordinal + 1) % values.size]
    }

    companion object {
        fun fromSymbol(symbol: String): AttendanceMark =
            entries.firstOrNull { it.symbol == symbol } ?: PRESENT
    }
}

enum class HomeGoalEventType {
    MANUAL,
    PLAYER
}

data class PlayerState(
    val id: Int,
    val num: String,
    val name: String,
    val isGr: Boolean,
    val sec: Int = 0,
    val p1Sec: Int = 0,
    val p2Sec: Int = 0,
    val goals: Int = 0,
    val p1Goals: Int = 0,
    val p2Goals: Int = 0,
    val yc: Boolean = false,
    val rc: Boolean = false,
    val ycPeriod: Int = 0,
    val rcPeriod: Int = 0,
    val seasonSec: Int = 0,
    val seasonGoals: Int = 0
)

data class HalfState(
    val clock: Int = 0,
    val homeGoals: Int = 0,
    val awayGoals: Int = 0,
    val homeFouls: Int = 0,
    val awayFouls: Int = 0
)

data class GoalLogEntry(
    val id: Long,
    val period: Int,
    val min: String,
    val playerId: Int,
    val num: String,
    val name: String
)

data class HomeGoalEvent(
    val id: Long,
    val period: Int,
    val type: HomeGoalEventType,
    val logEntryId: Long? = null
)

data class AttendancePlayer(
    val slot: Int,
    val num: String,
    val name: String,
    val isGr: Boolean,
    val mark: AttendanceMark = AttendanceMark.PRESENT,
    val convocado: Boolean = false,
    val locked: Boolean = true
)

data class ContactEntry(
    val slot: Int,
    val name: String,
    val relation: String,
    val phone1: String,
    val phone2: String,
    val notes: String,
    val locked: Boolean = true
)

enum class TacticalCategory(val label: String) {
    CANTOS("Cantos"),
    LANCAMENTOS("Lançamentos"),
    LIVRES("Livres"),
    S_PRESSAO("S. Pressão");

    companion object {
        fun fromName(name: String): TacticalCategory =
            entries.firstOrNull { it.name == name } ?: when (name) {
                "BOLAS_PARADAS" -> LIVRES
                "ATAQUE", "DEFESA" -> S_PRESSAO
                else -> CANTOS
            }
    }
}

data class TacticalScheme(
    val id: Long = 0L,
    val title: String,
    val category: TacticalCategory = TacticalCategory.CANTOS,
    val notes: String = "",
    val filePath: String,
    val format: String,
    val originalBytes: Long,
    val compressedBytes: Long,
    val createdAt: Long = System.currentTimeMillis()
) {
    val savedPercent: Int
        get() = if (originalBytes > 0L) {
            (((originalBytes - compressedBytes).toFloat() / originalBytes.toFloat()) * 100f)
                .toInt()
                .coerceIn(0, 99)
        } else 0
}

data class OfficialSheetContent(
    val title: String,
    val htmlBody: String,
    val jobName: String,
    val previewData: SheetPreviewData
)

sealed interface SheetPreviewData {
    data class GameReport(
        val homeName: String,
        val awayName: String,
        val homeTotal: Int,
        val awayTotal: Int,
        val isPlayingAway: Boolean = false,
        val jornada: String = "",
        val matchDate: String = todayDateFormatted(),
        val p1: HalfState,
        val p2: HalfState,
        val players: List<PlayerState>,
        val goalLog: List<GoalLogEntry>
    ) : SheetPreviewData

    data class AttendanceReport(
        val tipo: String,
        val rows: List<AttendancePlayer>
    ) : SheetPreviewData

    data class ContactsReport(
        val rows: List<ContactEntry>
    ) : SheetPreviewData

    data class SeasonReport(
        val players: List<PlayerState>
    ) : SheetPreviewData
}

data class FutsalUiState(
    val currentRoute: FutsalRoute = FutsalRoute.JOGO,
    val homeName: String = "GUIDÕES",
    val awayName: String = "VISITANTE",
    val isPlayingAway: Boolean = false,
    val jornada: String = "",
    val matchDate: String = todayDateFormatted(),
    val scoreboardDesign: ScoreboardDesign = ScoreboardDesign.LED_CLASSIC,
    val crestPath: String? = null,
    val primaryColorHex: Int = DefaultPrimaryBlue.toArgbCompat(),
    val backgroundColorHex: Int = DefaultBackgroundSlate.toArgbCompat(),
    val courtColorHex: Int = CourtWoodLight.toArgbCompat(),
    val fieldJerseyColorHex: Int = JerseyFieldGreen.toArgbCompat(),
    val gkJerseyColorHex: Int = JerseyGkGold.toArgbCompat(),
    val benchJerseyColorHex: Int = JerseyBenchRed.toArgbCompat(),
    val ledColorHex: Int = LedGreen.toArgbCompat(),
    val benchZebraColorHex: Int = BenchZebraStripe.toArgbCompat(),
    val syncZebraWithBackground: Boolean = false,
    val period: Int = 1,
    val isClockRunning: Boolean = false,
    val p1: HalfState = HalfState(),
    val p2: HalfState = HalfState(),
    val players: List<PlayerState> = FutsalDefaults.defaultMatchPlayers(),
    val goalLog: List<GoalLogEntry> = emptyList(),
    val homeGoalEvents: List<HomeGoalEvent> = emptyList(),
    val nextEventId: Long = 1L,
    val selectedCourtIdx: Int? = null,
    val attendanceTab: AttendanceTab = AttendanceTab.SEMANAL,
    val attendance: List<AttendancePlayer> = FutsalDefaults.defaultAttendance(),
    val contacts: List<ContactEntry> = FutsalDefaults.defaultContacts(),
    val selectedTacticSection: TacticalCategory = TacticalCategory.CANTOS,
    val tacticalSchemes: List<TacticalScheme> = emptyList(),
    val officialSheet: OfficialSheetContent? = null,
    val isLoaded: Boolean = false
) {
    val homeGoals: Int get() = p1.homeGoals + p2.homeGoals
    val awayGoals: Int get() = p1.awayGoals + p2.awayGoals
    val currentHalf: HalfState get() = if (period == 1) p1 else p2
    val convocadosCount: Int get() = attendance.count { it.convocado }
    val allAttendanceUnlocked: Boolean get() = attendance.any { !it.locked }
    val primaryColor: Color get() = Color(primaryColorHex)
    val backgroundColor: Color get() = Color(backgroundColorHex)
    val courtColor: Color get() = Color(courtColorHex)
    val fieldJerseyColor: Color get() = Color(fieldJerseyColorHex)
    val gkJerseyColor: Color get() = Color(gkJerseyColorHex)
    val benchJerseyColor: Color get() = Color(benchJerseyColorHex)
    val ledColor: Color get() = Color(ledColorHex)
    val benchZebraColor: Color get() = Color(benchZebraColorHex)
}

fun Color.toArgbCompat(): Int {
    val a = (alpha * 255f + 0.5f).toInt().coerceIn(0, 255)
    val r = (red * 255f + 0.5f).toInt().coerceIn(0, 255)
    val g = (green * 255f + 0.5f).toInt().coerceIn(0, 255)
    val b = (blue * 255f + 0.5f).toInt().coerceIn(0, 255)
    return (a shl 24) or (r shl 16) or (g shl 8) or b
}

fun formatClock(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    val m = safe / 60
    val r = safe % 60
    return "%02d:%02d".format(m, r)
}

fun formatCards(p: PlayerState): String {
    val parts = mutableListOf<String>()
    if (p.yc) parts.add("🟨" + if (p.ycPeriod > 0) "(${p.ycPeriod}ªP)" else "")
    if (p.rc) parts.add("🟥" + if (p.rcPeriod > 0) "(${p.rcPeriod}ªP)" else "")
    return parts.joinToString(" ")
}

object FutsalDefaults {
    const val MATCH_SLOTS = 14
    const val ATTENDANCE_SLOTS = 20
    const val CONTACT_SLOTS = 20

    fun defaultMatchPlayers(): List<PlayerState> = listOf(
        PlayerState(id = 1, num = "1", name = "DIOGO", isGr = true),
        PlayerState(id = 2, num = "12", name = "TIAGO", isGr = false),
        PlayerState(id = 3, num = "10", name = "RAFAEL", isGr = false),
        PlayerState(id = 4, num = "8", name = "MIGUEL", isGr = false),
        PlayerState(id = 5, num = "7", name = "PEDRO", isGr = false),
        PlayerState(id = 6, num = "4", name = "NUNO", isGr = false),
        PlayerState(id = 7, num = "14", name = "GONÇALO", isGr = false),
        PlayerState(id = 8, num = "9", name = "JOÃO", isGr = false),
        PlayerState(id = 9, num = "21", name = "MARCO", isGr = false),
        PlayerState(id = 10, num = "6", name = "CARLOS", isGr = false),
        PlayerState(id = 11, num = "11", name = "ANDRÉ", isGr = false),
        PlayerState(id = 12, num = "15", name = "VITOR", isGr = true),
        PlayerState(id = 13, num = "2", name = "RUI", isGr = false),
        PlayerState(id = 14, num = "3", name = "BRUNO", isGr = false),
    )

    fun defaultAttendance(): List<AttendancePlayer> = listOf(
        AttendancePlayer(0, "1", "DIOGO", true, AttendanceMark.PRESENT, true),
        AttendancePlayer(1, "12", "TIAGO", false, AttendanceMark.PRESENT, true),
        AttendancePlayer(2, "10", "RAFAEL", false, AttendanceMark.PRESENT, true),
        AttendancePlayer(3, "8", "MIGUEL", false, AttendanceMark.PRESENT, true),
        AttendancePlayer(4, "7", "PEDRO", false, AttendanceMark.PRESENT, true),
        AttendancePlayer(5, "4", "NUNO", false, AttendanceMark.PRESENT, true),
        AttendancePlayer(6, "14", "GONÇALO", false, AttendanceMark.PRESENT, true),
        AttendancePlayer(7, "9", "JOÃO", false, AttendanceMark.PRESENT, true),
        AttendancePlayer(8, "21", "MARCO", false, AttendanceMark.PRESENT, true),
        AttendancePlayer(9, "6", "CARLOS", false, AttendanceMark.PRESENT, true),
        AttendancePlayer(10, "11", "ANDRÉ", false, AttendanceMark.PRESENT, true),
        AttendancePlayer(11, "15", "VITOR", true, AttendanceMark.PRESENT, true),
        AttendancePlayer(12, "2", "RUI", false, AttendanceMark.PRESENT, true),
        AttendancePlayer(13, "3", "BRUNO", false, AttendanceMark.PRESENT, true),
        AttendancePlayer(14, "5", "HUGO", false, AttendanceMark.PRESENT, false),
        AttendancePlayer(15, "13", "LUÍS", false, AttendanceMark.PRESENT, false),
        AttendancePlayer(16, "16", "FILIPE", false, AttendanceMark.PRESENT, false),
        AttendancePlayer(17, "17", "DAVID", false, AttendanceMark.PRESENT, false),
        AttendancePlayer(18, "18", "SÉRGIO", false, AttendanceMark.PRESENT, false),
        AttendancePlayer(19, "19", "RICARDO", false, AttendanceMark.PRESENT, false),
    )

    fun defaultContacts(): List<ContactEntry> {
        val populated = listOf(
            ContactEntry(0, "DIOGO (#1 - GR)", "Próprio", "910000001", "960000001", "Sem alergias"),
            ContactEntry(1, "TIAGO (#12)", "Pai - Sr. António", "910000002", "930000002", ""),
            ContactEntry(2, "RAFAEL (#10)", "Mãe - D. Ana", "910000003", "920000003", ""),
            ContactEntry(3, "MIGUEL (#8)", "Próprio", "910000004", "960000004", ""),
            ContactEntry(4, "PEDRO (#7)", "Pai - Sr. Carlos", "910000005", "910000005", ""),
            ContactEntry(5, "NUNO (#4)", "Próprio", "910000006", "930000006", ""),
            ContactEntry(6, "GONÇALO (#14)", "Mãe - D. Sofia", "910000007", "920000007", ""),
            ContactEntry(7, "JOÃO (#9)", "Próprio", "910000008", "960000008", ""),
            ContactEntry(8, "MARCO (#21)", "Próprio", "910000009", "910000009", ""),
            ContactEntry(9, "CARLOS (#6)", "Pai - Sr. Manuel", "910000010", "930000010", ""),
            ContactEntry(10, "ANDRÉ (#11)", "Próprio", "910000011", "920000011", ""),
            ContactEntry(11, "VITOR (#15 - GR)", "Próprio", "910000012", "960000012", ""),
        )
        val empty = (12 until CONTACT_SLOTS).map { slot ->
            ContactEntry(slot, "", "", "", "", "")
        }
        return populated + empty
    }
}
