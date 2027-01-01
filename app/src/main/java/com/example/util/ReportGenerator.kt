package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.print.PrintAttributes
import android.print.PrintManager
import android.text.TextUtils
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import com.example.data.AttendancePlayer
import com.example.data.ContactEntry
import com.example.data.FutsalUiState
import com.example.data.OfficialSheetContent
import com.example.data.PlayerState
import com.example.data.SheetPreviewData
import com.example.data.formatCards
import com.example.data.formatClock

object ReportGenerator {

    private fun escapeHtml(text: String): String = TextUtils.htmlEncode(text)

    private fun wrapHtmlDocument(title: String, body: String): String = """
        <!DOCTYPE html>
        <html lang="pt-PT">
        <head>
          <meta charset="UTF-8">
          <title>${escapeHtml(title)}</title>
          <style>
            @page { size: A4; margin: 12mm; }
            body { font-family: -apple-system, Roboto, sans-serif; color: #0f172a; margin: 0; padding: 12px; font-size: 12px; }
            h2 { margin: 0 0 8px 0; font-size: 16px; border-bottom: 2px solid #0f172a; padding-bottom: 6px; }
            p { margin: 4px 0 8px 0; }
            table { width: 100%; border-collapse: collapse; margin-top: 8px; font-size: 11px; }
            th, td { border: 1px solid #cbd5e1; padding: 5px 6px; text-align: left; }
            th { background: #f1f5f9; font-weight: 700; }
            tr.total { background: #f1f5f9; font-weight: 700; }
          </style>
        </head>
        <body>
          $body
        </body>
        </html>
    """.trimIndent()

    fun buildGameReport(state: FutsalUiState): OfficialSheetContent {
        val isAway = state.isPlayingAway
        val leftName = if (isAway) state.awayName else state.homeName
        val rightName = if (isAway) state.homeName else state.awayName
        val leftTotal = if (isAway) state.awayGoals else state.homeGoals
        val rightTotal = if (isAway) state.homeGoals else state.awayGoals
        val leftEsc = escapeHtml(leftName)
        val rightEsc = escapeHtml(rightName)
        val p1 = state.p1
        val p2 = state.p2
        val p1LeftG = if (isAway) p1.awayGoals else p1.homeGoals
        val p1RightG = if (isAway) p1.homeGoals else p1.awayGoals
        val p2LeftG = if (isAway) p2.awayGoals else p2.homeGoals
        val p2RightG = if (isAway) p2.homeGoals else p2.awayGoals
        val p1LeftF = if (isAway) p1.awayFouls else p1.homeFouls
        val p1RightF = if (isAway) p1.homeFouls else p1.awayFouls
        val p2LeftF = if (isAway) p2.awayFouls else p2.homeFouls
        val p2RightF = if (isAway) p2.homeFouls else p2.awayFouls
        val venueLabel = if (isAway) "Jogo Fora" else "Jogo em Casa"

        val summary = """
            <table>
              <tr><th>Período</th><th>Parcial ($leftEsc - $rightEsc)</th><th>Tempo</th><th>Faltas ($leftEsc vs $rightEsc)</th></tr>
              <tr><td><strong>1ª Parte</strong></td><td>$p1LeftG - $p1RightG</td><td>${formatClock(p1.clock)}</td><td>$p1LeftF/5 vs $p1RightF/5</td></tr>
              <tr><td><strong>2ª Parte</strong></td><td>$p2LeftG - $p2RightG</td><td>${formatClock(p2.clock)}</td><td>$p2LeftF/5 vs $p2RightF/5</td></tr>
              <tr class="total"><td>Total Final</td><td>$leftTotal - $rightTotal</td><td>${formatClock(p1.clock + p2.clock)}</td><td>${p1LeftF + p2LeftF} vs ${p1RightF + p2RightF}</td></tr>
            </table>
        """.trimIndent()

        val rows = state.players.mapIndexedNotNull { i, p ->
            if (p.name.isBlank() && p.num.isBlank()) return@mapIndexedNotNull null
            val role = if (i == 0 || p.isGr) "GR" else "Campo"
            "<tr><td>${escapeHtml(p.num)}</td><td>$role</td><td>${escapeHtml(p.name)}</td><td>${formatClock(p.p1Sec)}</td><td>${formatClock(p.p2Sec)}</td><td><strong>${formatClock(p.sec)}</strong></td><td>${p.goals} (${p.p1Goals}+${p.p2Goals})</td><td>${escapeHtml(formatCards(p))}</td></tr>"
        }.joinToString("")

        val scorers = if (state.goalLog.isNotEmpty()) {
            val items = state.goalLog.joinToString(" | ") { g ->
                "${g.period}ªP ${escapeHtml(g.min)} — #${escapeHtml(g.num)} ${escapeHtml(g.name)}"
            }
            "<p style=\"margin-top:8px;font-size:11px;\"><strong>Marcadores (${escapeHtml(state.homeName)}):</strong> $items</p>"
        } else ""

        val jornadaClean = state.jornada.trim()
        val dateClean = state.matchDate.trim().ifBlank { com.example.data.todayDateFormatted() }
        val jornadaSuffix = if (jornadaClean.isNotEmpty()) " — Jornada $jornadaClean" else ""
        val metaParts = buildList {
            add("<strong>Data:</strong> ${escapeHtml(dateClean)}")
            if (jornadaClean.isNotEmpty()) add("<strong>Jornada:</strong> ${escapeHtml(jornadaClean)}")
        }.joinToString(" &nbsp;|&nbsp; ")
        val metaLine = "<p>$metaParts</p>"

        val title = "Relatório Final$jornadaSuffix — $leftName vs $rightName"
        val body = """
            <h2>RELATÓRIO FINAL DE JOGO${escapeHtml(jornadaSuffix.uppercase())} — $leftEsc vs $rightEsc</h2>
            $metaLine
            <p><strong>Resultado Final:</strong> $leftEsc $leftTotal - $rightTotal $rightEsc ($venueLabel)</p>
            $summary
            <table>
              <tr><th>#</th><th>Função</th><th>Atleta</th><th>1ªP</th><th>2ªP</th><th>Total</th><th>Golos (1ª+2ª)</th><th>Cartões</th></tr>
              $rows
            </table>
            $scorers
        """.trimIndent()

        return OfficialSheetContent(
            title = title,
            htmlBody = wrapHtmlDocument(title, body),
            jobName = "Futsal_Jogo_${state.homeName.replace(" ", "_")}",
            previewData = SheetPreviewData.GameReport(
                homeName = state.homeName,
                awayName = state.awayName,
                homeTotal = state.homeGoals,
                awayTotal = state.awayGoals,
                isPlayingAway = isAway,
                jornada = jornadaClean,
                matchDate = dateClean,
                p1 = p1,
                p2 = p2,
                players = state.players,
                goalLog = state.goalLog
            )
        )
    }

    fun buildAttendanceReport(
        tab: com.example.data.AttendanceTab,
        attendance: List<AttendancePlayer>,
        weekStartIso: String,
        selectedMonthYear: Pair<Int, Int>,
        records: Map<String, com.example.data.AttendanceMark>
    ): OfficialSheetContent {
        val visible = attendance.filter { it.name.isNotBlank() }
        val periodLabel = when (tab) {
            com.example.data.AttendanceTab.SEMANAL -> AttendanceDateUtils.formatWeekRangeLabel(weekStartIso)
            com.example.data.AttendanceTab.MENSAL ->
                "Mês: ${AttendanceDateUtils.formatMonthYearLabel(selectedMonthYear.first, selectedMonthYear.second)}"
            com.example.data.AttendanceTab.ANUAL -> {
                val weeks = AttendanceDateUtils.countRecordedWeeks(records)
                "Resumo Anual ($weeks semana${if (weeks == 1) "" else "s"} registada${if (weeks == 1) "" else "s"})"
            }
        }

        val title = "Folha Oficial de Presenças — ${tab.label.uppercase()}"
        return if (tab == com.example.data.AttendanceTab.SEMANAL) {
            val days = AttendanceDateUtils.weekDays(weekStartIso)
            val dayHeaders = days.joinToString("") { d ->
                "<th>${escapeHtml(d.shortName)}<br/>${escapeHtml(d.dayNumber)}</th>"
            }
            val rows = visible.joinToString("") { a ->
                val dayCells = days.joinToString("") { d ->
                    val mark = records[AttendanceDateUtils.recordKey(weekStartIso, a.slot, d.dayIndex)]
                        ?: com.example.data.AttendanceMark.NONE
                    "<td>${escapeHtml(mark.symbol)}</td>"
                }
                "<tr><td>${escapeHtml(a.num)}</td><td>${escapeHtml(a.name)}</td>$dayCells<td>${if (a.convocado) "Sim" else "Não"}</td></tr>"
            }
            val body = """
                <h2>FOLHA OFICIAL DE PRESENÇAS — SEMANAL</h2>
                <p><strong>${escapeHtml(periodLabel)}</strong></p>
                <table>
                  <tr><th>#</th><th>Atleta</th>$dayHeaders<th>Conv.</th></tr>
                  $rows
                </table>
                <p style="font-size:10px;color:#555;margin-top:6px;">Legenda: ✔ Presente | J Justificada | ✖ Falta | — Sem atividade</p>
            """.trimIndent()

            OfficialSheetContent(
                title = title,
                htmlBody = wrapHtmlDocument(title, body),
                jobName = "Futsal_Presencas_Semanal_$weekStartIso",
                previewData = SheetPreviewData.AttendanceReport(
                    tipo = tab.label,
                    periodLabel = periodLabel,
                    rows = visible,
                    weekStartIso = weekStartIso,
                    weekRecords = records
                )
            )
        } else {
            val summaryRows = if (tab == com.example.data.AttendanceTab.MENSAL) {
                AttendanceDateUtils.computeMonthSummary(
                    attendance = attendance,
                    records = records,
                    year = selectedMonthYear.first,
                    month = selectedMonthYear.second
                )
            } else {
                AttendanceDateUtils.computeAnnualSummary(attendance = attendance, records = records)
            }
            val rows = summaryRows.joinToString("") { r ->
                val pct = if (r.totalSessions > 0) "${r.attendancePercent}%" else "—"
                "<tr><td>${escapeHtml(r.num)}</td><td>${escapeHtml(r.name)}</td><td>${r.presentCount}</td><td>${r.justifiedCount}</td><td>${r.absentCount}</td><td><strong>$pct</strong></td></tr>"
            }
            val body = """
                <h2>FOLHA OFICIAL DE PRESENÇAS — ${escapeHtml(tab.label.uppercase())}</h2>
                <p><strong>${escapeHtml(periodLabel)}</strong></p>
                <table>
                  <tr><th>#</th><th>Atleta</th><th>✔ Pres.</th><th>J Just.</th><th>✖ Falta</th><th>% Assid.</th></tr>
                  $rows
                </table>
            """.trimIndent()

            OfficialSheetContent(
                title = title,
                htmlBody = wrapHtmlDocument(title, body),
                jobName = "Futsal_Presencas_${tab.label}",
                previewData = SheetPreviewData.AttendanceReport(
                    tipo = tab.label,
                    periodLabel = periodLabel,
                    rows = visible,
                    summaryRows = summaryRows
                )
            )
        }
    }

    fun buildContactsReport(contacts: List<ContactEntry>): OfficialSheetContent {
        val visible = contacts.filter { it.name.isNotBlank() }
        val rows = visible.joinToString("") { c ->
            "<tr><td>${escapeHtml(c.name)}</td><td>${escapeHtml(c.relation)}</td><td>${escapeHtml(c.phone1)}</td><td>${escapeHtml(c.phone2)}</td><td>${escapeHtml(c.notes)}</td></tr>"
        }
        val title = "Folha Oficial de Contactos & Emergência"
        val body = """
            <h2>FOLHA OFICIAL DE CONTACTOS & EMERGÊNCIA</h2>
            <p><strong>Emergência Nacional:</strong> 112 | <strong>SNS 24:</strong> 808 24 24 24</p>
            <table>
              <tr><th>Atleta</th><th>Relação</th><th>Tel. Principal</th><th>Emergência</th><th>Obs. Médicas</th></tr>
              $rows
            </table>
        """.trimIndent()

        return OfficialSheetContent(
            title = title,
            htmlBody = wrapHtmlDocument(title, body),
            jobName = "Futsal_Contactos",
            previewData = SheetPreviewData.ContactsReport(rows = visible)
        )
    }

    fun buildSeasonReport(players: List<PlayerState>): OfficialSheetContent {
        val visible = players.filter { it.name.isNotBlank() || it.num.isNotBlank() }
        val rows = visible.joinToString("") { p ->
            "<tr><td>${escapeHtml(p.num)}</td><td>${escapeHtml(p.name)}</td><td>${formatClock(p.seasonSec)}</td><td>${p.seasonGoals}</td></tr>"
        }
        val title = "Relatório Oficial da Época"
        val body = """
            <h2>RELATÓRIO OFICIAL DA ÉPOCA</h2>
            <table>
              <tr><th>#</th><th>Atleta</th><th>Tempo Acumulado</th><th>Golos</th></tr>
              $rows
            </table>
        """.trimIndent()

        return OfficialSheetContent(
            title = title,
            htmlBody = wrapHtmlDocument(title, body),
            jobName = "Futsal_Epoca",
            previewData = SheetPreviewData.SeasonReport(players = visible)
        )
    }

    fun buildGameWhatsAppText(state: FutsalUiState): String {
        val isAway = state.isPlayingAway
        val leftName = if (isAway) state.awayName else state.homeName
        val rightName = if (isAway) state.homeName else state.awayName
        val leftTotal = if (isAway) state.awayGoals else state.homeGoals
        val rightTotal = if (isAway) state.homeGoals else state.awayGoals
        val p1 = state.p1
        val p2 = state.p2
        val p1LeftG = if (isAway) p1.awayGoals else p1.homeGoals
        val p1RightG = if (isAway) p1.homeGoals else p1.awayGoals
        val p2LeftG = if (isAway) p2.awayGoals else p2.homeGoals
        val p2RightG = if (isAway) p2.homeGoals else p2.awayGoals
        val p1LeftF = if (isAway) p1.awayFouls else p1.homeFouls
        val p1RightF = if (isAway) p1.homeFouls else p1.awayFouls
        val p2LeftF = if (isAway) p2.awayFouls else p2.homeFouls
        val p2RightF = if (isAway) p2.homeFouls else p2.awayFouls
        val venueTag = if (isAway) " (Fora)" else " (Casa)"

        val sb = StringBuilder()
        val dateClean = state.matchDate.trim().ifBlank { com.example.data.todayDateFormatted() }
        sb.append("⚽ *RELATÓRIO FINAL DE JOGO*$venueTag\n")
        sb.append("📅 *Data:* $dateClean")
        if (state.jornada.isNotBlank()) {
            sb.append("  |  *Jornada:* ${state.jornada.trim()}")
        }
        sb.append("\n")
        sb.append("*$leftName $leftTotal - $rightTotal $rightName*\n\n")
        sb.append("• *1ª Parte:* $p1LeftG - $p1RightG | Tempo: ${formatClock(p1.clock)} | Faltas: $p1LeftF/5 vs $p1RightF/5\n")
        sb.append("• *2ª Parte:* $p2LeftG - $p2RightG | Tempo: ${formatClock(p2.clock)} | Faltas: $p2LeftF/5 vs $p2RightF/5\n")
        sb.append("• *Total:* $leftTotal - $rightTotal | Tempo: ${formatClock(p1.clock + p2.clock)} | Faltas: ${p1LeftF + p2LeftF} vs ${p1RightF + p2RightF}\n\n")
        state.players.filter { it.name.isNotBlank() || it.num.isNotBlank() }.forEach { p ->
            val cards = formatCards(p)
            val cardSuffix = if (cards.isNotEmpty()) " $cards" else ""
            sb.append("#${p.num} ${p.name}: 1ªP ${formatClock(p.p1Sec)} | 2ªP ${formatClock(p.p2Sec)} | Tot ${formatClock(p.sec)} | Golos: ${p.goals} (${p.p1Goals}+${p.p2Goals})$cardSuffix\n")
        }
        if (state.goalLog.isNotEmpty()) {
            sb.append("\n🥅 *Marcadores (${state.homeName}):*\n")
            state.goalLog.forEach { g ->
                sb.append("${g.period}ªP ${g.min} — #${g.num} ${g.name}\n")
            }
        }
        return sb.toString().trim()
    }

    fun buildAttendanceWhatsAppText(
        tab: com.example.data.AttendanceTab,
        attendance: List<AttendancePlayer>,
        weekStartIso: String,
        selectedMonthYear: Pair<Int, Int>,
        records: Map<String, com.example.data.AttendanceMark>
    ): String {
        return when (tab) {
            com.example.data.AttendanceTab.SEMANAL -> {
                val rangeLabel = AttendanceDateUtils.formatWeekRangeLabel(weekStartIso)
                val days = AttendanceDateUtils.weekDays(weekStartIso)
                val header = days.joinToString(" | ") { "${it.shortName} ${it.dayNumber}" }
                val rows = attendance.filter { it.name.isNotBlank() }.joinToString("\n") { a ->
                    val marks = days.joinToString(" ") { d ->
                        val m = records[AttendanceDateUtils.recordKey(weekStartIso, a.slot, d.dayIndex)]
                            ?: com.example.data.AttendanceMark.NONE
                        m.symbol
                    }
                    val conv = if (a.convocado) " [Conv.]" else ""
                    "#${a.num} ${a.name}: $marks$conv"
                }
                "📋 *MAPA DE PRESENÇAS (SEMANAL)*\n📅 *$rangeLabel*\nDias: $header\n\n$rows\n\n_(✔ Presente | J Justificada | ✖ Falta | — Sem ativ.)_"
            }
            com.example.data.AttendanceTab.MENSAL -> {
                val label = AttendanceDateUtils.formatMonthYearLabel(selectedMonthYear.first, selectedMonthYear.second)
                val summary = AttendanceDateUtils.computeMonthSummary(
                    attendance, records, selectedMonthYear.first, selectedMonthYear.second
                )
                val rows = summary.joinToString("\n") { r ->
                    val pct = if (r.totalSessions > 0) "${r.attendancePercent}%" else "—"
                    "#${r.num} ${r.name}: ✔${r.presentCount} | J${r.justifiedCount} | ✖${r.absentCount} | $pct"
                }
                "📋 *PRESENÇAS — MENSAL ($label)*\n\n$rows"
            }
            com.example.data.AttendanceTab.ANUAL -> {
                val weeks = AttendanceDateUtils.countRecordedWeeks(records)
                val summary = AttendanceDateUtils.computeAnnualSummary(attendance, records)
                val rows = summary.joinToString("\n") { r ->
                    val pct = if (r.totalSessions > 0) "${r.attendancePercent}%" else "—"
                    "#${r.num} ${r.name}: ✔${r.presentCount} | J${r.justifiedCount} | ✖${r.absentCount} | $pct"
                }
                "📋 *PRESENÇAS — ANUAL ($weeks semana${if (weeks == 1) "" else "s"})*\n\n$rows"
            }
        }
    }

    fun buildContactsWhatsAppText(contacts: List<ContactEntry>): String {
        val list = contacts.filter { it.name.isNotBlank() }
            .joinToString("\n") { "${it.name} (${it.relation}): ${it.phone1} | Emerg: ${it.phone2}" }
        return "📞 *CONTACTOS & EMERGÊNCIA*\n112 | SNS 24: 808 24 24 24\n\n$list"
    }

    fun buildSeasonWhatsAppText(players: List<PlayerState>): String {
        val list = players.filter { it.name.isNotBlank() || it.num.isNotBlank() }
            .joinToString("\n") { "#${it.num} ${it.name}: ${formatClock(it.seasonSec)} | Golos: ${it.seasonGoals}" }
        return "🏆 *ESTATÍSTICAS DA ÉPOCA*\n$list"
    }

    fun shareToWhatsApp(context: Context, text: String) {
        try {
            val waIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
                setPackage("com.whatsapp")
            }
            if (waIntent.resolveActivity(context.packageManager) != null) {
                context.startActivity(waIntent)
                return
            }
        } catch (_: Exception) {
            // Fall through to generic share sheet
        }
        try {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Partilhar relatório"))
        } catch (_: Exception) {
            Toast.makeText(context, "Não foi possível abrir a partilha.", Toast.LENGTH_SHORT).show()
        }
    }

    fun dialPhone(context: Context, number: String) {
        val clean = number.trim().filter { it.isDigit() || it == '+' }
        if (clean.isEmpty()) return
        try {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean"))
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "Sem aplicação de chamadas disponível.", Toast.LENGTH_SHORT).show()
        }
    }

    // Hold strong reference while printing so WebView isn't GC'd prematurely
    private var activePrintWebView: WebView? = null

    fun printOfficialSheet(context: Context, sheet: OfficialSheetContent) {
        try {
            val webView = WebView(context)
            activePrintWebView = webView
            webView.webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                    if (printManager != null && view != null) {
                        val adapter = view.createPrintDocumentAdapter(sheet.jobName)
                        val attrs = PrintAttributes.Builder()
                            .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                            .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
                            .build()
                        printManager.print(sheet.jobName, adapter, attrs)
                    }
                    activePrintWebView = null
                }
            }
            webView.loadDataWithBaseURL(null, sheet.htmlBody, "text/html", "UTF-8", null)
        } catch (_: Exception) {
            activePrintWebView = null
            Toast.makeText(
                context,
                "Não foi possível abrir a impressão neste dispositivo.",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}
