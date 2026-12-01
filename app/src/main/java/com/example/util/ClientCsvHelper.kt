package com.example.util

import androidx.compose.runtime.Immutable
import com.example.data.model.ProfileType
import com.example.data.model.VpnAccount
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.regex.Pattern

@Immutable
data class ClientCsvImportPreview(
  val accounts: List<VpnAccount>,
  val skippedRows: Int,
  val detectedDelimiter: Char,
)

@Immutable
data class ClientCsvImportSummary(
  val importedCount: Int,
  val skippedDuplicatesCount: Int,
)

object ClientCsvHelper {
  const val MAX_IMPORT_ROWS = 500
  private const val MAX_RAW_CHARS = 1_500_000
  private val USERNAME_SANITIZE_REGEX = Regex("[^a-zA-Z0-9._-]")
  private val FORMULA_PREFIXES = setOf('=', '+', '-', '@', '\t', '\r')
  private val DATE_DMY_PATTERN = Pattern.compile("^(\\d{1,2})[/-](\\d{1,2})[/-](\\d{2,4})$")
  private val DATE_YMD_PATTERN = Pattern.compile("^(\\d{4})[/-](\\d{1,2})[/-](\\d{1,2})$")

  fun suggestedClientsCsvFileName(profileShortLabel: String): String {
    val stamp = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    val safeProfile =
      profileShortLabel
        .lowercase(Locale.ROOT)
        .replace(Regex("[^a-z0-9]+"), "_")
        .trim('_')
        .ifBlank { "clientes" }
    return "malvinas_clientes_${safeProfile}_$stamp.csv"
  }

  fun buildClientsCsv(accounts: List<VpnAccount>): String {
    val sb = StringBuilder(accounts.size * 96 + 128)
    // UTF-8 BOM so Microsoft Excel on Windows/Android opens accents correctly
    sb.append('\uFEFF')
    sb.appendLine("Nombre;Usuario;Teléfono;Tipo;Plan;Monto;Vencimiento;Pagado;Etiqueta;Referido por;Notas")
    accounts.forEach { vpn ->
      val amountText = String.format(Locale.US, "%.2f", vpn.amountToCharge.coerceAtLeast(0.0))
      val expText =
        if (vpn.expirationMillis > 0L) Formatters.formatDate(vpn.expirationMillis) else ""
      val paidText = if (vpn.isPaid) "SI" else "NO"
      val segmentText = if (vpn.isGroupClient) "Grupo" else "Individual"
      sb.append(escapeCsvCell(vpn.clientName)).append(';')
      sb.append(escapeCsvCell(vpn.vpnUsername)).append(';')
      sb.append(escapeCsvCell(vpn.clientPhone)).append(';')
      sb.append(segmentText).append(';')
      sb.append(escapeCsvCell(vpn.planName)).append(';')
      sb.append(amountText).append(';')
      sb.append(expText).append(';')
      sb.append(paidText).append(';')
      sb.append(escapeCsvCell(vpn.statusTag)).append(';')
      sb.append(escapeCsvCell(vpn.referredBy)).append(';')
      sb.appendLine(escapeCsvCell(vpn.notes))
    }
    return sb.toString()
  }

  /**
   * Neutralizes spreadsheet formula injection (CWE-1236) and wraps RFC 4180 quotes when needed.
   */
  internal fun escapeCsvCell(raw: String): String {
    val cleaned = raw.replace('\r', ' ').replace('\n', ' ').trim()
    val formulaSafe =
      if (cleaned.isNotEmpty() && cleaned.first() in FORMULA_PREFIXES) {
        "'$cleaned"
      } else {
        cleaned
      }
    return if (
      formulaSafe.contains(';') ||
        formulaSafe.contains(',') ||
        formulaSafe.contains('"')
    ) {
      "\"${formulaSafe.replace("\"", "\"\"")}\""
    } else {
      formulaSafe
    }
  }

  /**
   * Parses CSV exported by this app or by Excel / Google Sheets (supports ';' and ',' delimiters).
   */
  fun parseClientsCsv(
    rawCsv: String,
    profileId: String = ProfileType.PREMIUM.id,
    defaultDays: Int = 30,
    nowMillis: Long = System.currentTimeMillis(),
  ): ClientCsvImportPreview {
    if (rawCsv.isBlank()) {
      return ClientCsvImportPreview(emptyList(), 0, ';')
    }
    val bounded = rawCsv.take(MAX_RAW_CHARS).removePrefix("\uFEFF")
    val lines = splitCsvRecords(bounded)
    if (lines.isEmpty()) {
      return ClientCsvImportPreview(emptyList(), 0, ';')
    }

    val firstNonEmptyIdx = lines.indexOfFirst { it.isNotBlank() }
    if (firstNonEmptyIdx < 0) {
      return ClientCsvImportPreview(emptyList(), 0, ';')
    }

    val firstLine = lines[firstNonEmptyIdx]
    val delimiter = detectDelimiter(firstLine)
    val firstCells = parseCsvRow(firstLine, delimiter).map { cleanImportedCell(it) }
    val headerMap = mapHeaders(firstCells)
    val hasHeaderRow = headerMap != null
    val startIdx = if (hasHeaderRow) firstNonEmptyIdx + 1 else firstNonEmptyIdx
    val columns = headerMap ?: defaultPositionalColumns()

    val safeProfile = ProfileType.fromId(profileId).id
    val fallbackExpiration = Formatters.addDaysLocalNoon(nowMillis, defaultDays.coerceIn(1, 365))
    val accounts = mutableListOf<VpnAccount>()
    var skippedRows = 0

    for (i in startIdx until lines.size) {
      val line = lines[i]
      if (line.isBlank()) continue
      if (accounts.size >= MAX_IMPORT_ROWS) {
        skippedRows++
        continue
      }

      val cells = parseCsvRow(line, delimiter).map { cleanImportedCell(it) }
      if (cells.all { it.isBlank() }) continue

      val rawName = cellAt(cells, columns.nameIdx)
      val rawUser = cellAt(cells, columns.usernameIdx).removePrefix("@")
      val clientName = rawName.ifBlank { rawUser }.take(80)
      if (clientName.isBlank()) {
        skippedRows++
        continue
      }

      val vpnUsername =
        rawUser
          .ifBlank { deriveUsername(clientName, accounts.size + 1) }
          .take(60)
      val clientPhone = cellAt(cells, columns.phoneIdx).take(30)
      val clientSegment = parseClientSegment(cellAt(cells, columns.segmentIdx))
      val planName = cellAt(cells, columns.planIdx).take(60)
      val amount = parseAmount(cellAt(cells, columns.amountIdx)).coerceIn(0.0, 1_000_000_000.0)
      val expirationMillis =
        parseExpirationMillis(cellAt(cells, columns.expirationIdx)) ?: fallbackExpiration
      val isPaid = parsePaidFlag(cellAt(cells, columns.paidIdx))
      val statusTag = cellAt(cells, columns.tagIdx).take(40)
      val referredBy = cellAt(cells, columns.referredByIdx).take(80)
      val notes = cellAt(cells, columns.notesIdx).take(300)

      accounts.add(
        VpnAccount(
          profileType = safeProfile,
          clientName = clientName,
          clientPhone = clientPhone,
          vpnUsername = vpnUsername,
          planName = planName,
          amountToCharge = amount,
          expirationMillis = expirationMillis,
          isPaid = isPaid,
          notifyOneDayBefore = true,
          statusTag = statusTag,
          referredBy = referredBy,
          clientSegment = clientSegment,
          notes = notes,
        )
      )
    }

    return ClientCsvImportPreview(
      accounts = accounts,
      skippedRows = skippedRows,
      detectedDelimiter = delimiter,
    )
  }

  private data class CsvColumnMap(
    val nameIdx: Int,
    val usernameIdx: Int,
    val phoneIdx: Int,
    val segmentIdx: Int,
    val planIdx: Int,
    val amountIdx: Int,
    val expirationIdx: Int,
    val paidIdx: Int,
    val tagIdx: Int,
    val referredByIdx: Int,
    val notesIdx: Int,
  )

  private fun defaultPositionalColumns(): CsvColumnMap =
    CsvColumnMap(
      nameIdx = 0,
      usernameIdx = 1,
      phoneIdx = 2,
      segmentIdx = -1,
      planIdx = 3,
      amountIdx = 4,
      expirationIdx = 5,
      paidIdx = 6,
      tagIdx = 7,
      referredByIdx = 8,
      notesIdx = 9,
    )

  private fun mapHeaders(headers: List<String>): CsvColumnMap? {
    val normalized = headers.map { Formatters.normalizeForSearch(it) }
    val nameIdx =
      normalized.indexOfFirst { h ->
        h == "nombre" || h == "cliente" || h == "client" || h == "name" || h == "clientname"
      }
    val usernameIdx =
      normalized.indexOfFirst { h ->
        h == "usuario" || h == "user" || h == "username" || h == "vpnusername" || h == "cuenta"
      }
    if (nameIdx < 0 && usernameIdx < 0) return null

    val phoneIdx =
      normalized.indexOfFirst { h ->
        h.contains("tel") || h.contains("cel") || h.contains("whatsapp") || h == "phone" || h == "clientphone"
      }
    val segmentIdx =
      normalized.indexOfFirst { h ->
        h == "tipo" || h.contains("segment") || h == "grupo" || h == "modalidad" || h == "clientsegment"
      }
    val planIdx =
      normalized.indexOfFirst { h ->
        h == "plan" || h == "servicio" || h == "service" || h == "planname"
      }
    val amountIdx =
      normalized.indexOfFirst { h ->
        h.contains("monto") || h.contains("precio") || h.contains("importe") || h == "amount" || h == "valor"
      }
    val expirationIdx =
      normalized.indexOfFirst { h ->
        h.contains("venc") || h.contains("fecha") || h.contains("expir") || h == "date"
      }
    val paidIdx =
      normalized.indexOfFirst { h ->
        h.contains("pagad") || h == "paid" || h == "estado" || h == "ispaid"
      }
    val tagIdx =
      normalized.indexOfFirst { h ->
        h.contains("etiquet") || h == "tag" || h == "statustag" || h == "categoria"
      }
    val referredByIdx =
      normalized.indexOfFirst { h ->
        h.contains("referid") || h.contains("recomend") || h.contains("invitad") || h == "referredby"
      }
    val notesIdx =
      normalized.indexOfFirst { h ->
        h.contains("nota") || h == "notes" || h.contains("observ") || h.contains("coment")
      }

    return CsvColumnMap(
      nameIdx = nameIdx,
      usernameIdx = usernameIdx,
      phoneIdx = phoneIdx,
      segmentIdx = segmentIdx,
      planIdx = planIdx,
      amountIdx = amountIdx,
      expirationIdx = expirationIdx,
      paidIdx = paidIdx,
      tagIdx = tagIdx,
      referredByIdx = referredByIdx,
      notesIdx = notesIdx,
    )
  }

  private fun detectDelimiter(headerLine: String): Char {
    var semicolons = 0
    var commas = 0
    var tabs = 0
    var inQuotes = false
    for (ch in headerLine) {
      when {
        ch == '"' -> inQuotes = !inQuotes
        !inQuotes && ch == ';' -> semicolons++
        !inQuotes && ch == ',' -> commas++
        !inQuotes && ch == '\t' -> tabs++
      }
    }
    return when {
      semicolons >= commas && semicolons >= tabs && semicolons > 0 -> ';'
      tabs > commas && tabs > semicolons -> '\t'
      commas > 0 -> ','
      else -> ';'
    }
  }

  private fun splitCsvRecords(content: String): List<String> {
    val records = mutableListOf<String>()
    val current = StringBuilder()
    var inQuotes = false
    var i = 0
    while (i < content.length) {
      val ch = content[i]
      when {
        ch == '"' -> {
          inQuotes = !inQuotes
          current.append(ch)
        }
        (ch == '\n' || ch == '\r') && !inQuotes -> {
          if (ch == '\r' && i + 1 < content.length && content[i + 1] == '\n') {
            i++
          }
          records.add(current.toString())
          current.setLength(0)
        }
        else -> current.append(ch)
      }
      i++
    }
    if (current.isNotEmpty()) {
      records.add(current.toString())
    }
    return records
  }

  internal fun parseCsvRow(line: String, delimiter: Char): List<String> {
    val cells = mutableListOf<String>()
    val current = StringBuilder()
    var inQuotes = false
    var i = 0
    while (i < line.length) {
      val ch = line[i]
      when {
        ch == '"' -> {
          if (inQuotes && i + 1 < line.length && line[i + 1] == '"') {
            current.append('"')
            i++
          } else {
            inQuotes = !inQuotes
          }
        }
        ch == delimiter && !inQuotes -> {
          cells.add(current.toString())
          current.setLength(0)
        }
        else -> current.append(ch)
      }
      i++
    }
    cells.add(current.toString())
    return cells
  }

  private fun cleanImportedCell(raw: String): String {
    val trimmed = raw.trim()
    // Strip the leading apostrophe added by escapeCsvCell for CWE-1236 safety on round-trip
    return if (trimmed.length >= 2 && trimmed[0] == '\'' && trimmed[1] in FORMULA_PREFIXES) {
      trimmed.substring(1).trim()
    } else {
      trimmed
    }
  }

  private fun cellAt(cells: List<String>, index: Int): String =
    if (index in cells.indices) cells[index] else ""

  private fun deriveUsername(clientName: String, fallbackNumber: Int): String {
    val normalized =
      Formatters.normalizeForSearch(clientName)
        .replace(' ', '_')
        .replace(USERNAME_SANITIZE_REGEX, "")
        .trim('_')
    return if (normalized.isNotBlank()) normalized.take(60) else "cliente_$fallbackNumber"
  }

  internal fun parseAmount(raw: String): Double {
    if (raw.isBlank()) return 0.0
    val filtered = raw.replace(Regex("[^0-9.,-]"), "")
    if (filtered.isBlank()) return 0.0
    val lastComma = filtered.lastIndexOf(',')
    val lastDot = filtered.lastIndexOf('.')
    val normalized =
      when {
        lastComma >= 0 && lastDot >= 0 -> {
          if (lastComma > lastDot) {
            // 12.500,50 -> 12500.50
            filtered.replace(".", "").replace(',', '.')
          } else {
            // 12,500.50 -> 12500.50
            filtered.replace(",", "")
          }
        }
        lastComma >= 0 -> {
          val decimals = filtered.length - lastComma - 1
          if (decimals == 3 && filtered.count { it == ',' } == 1 && filtered.length > 4) {
            filtered.replace(",", "")
          } else {
            filtered.replace(',', '.')
          }
        }
        lastDot >= 0 -> {
          val decimals = filtered.length - lastDot - 1
          if (decimals == 3 && filtered.count { it == '.' } >= 1) {
            filtered.replace(".", "")
          } else {
            filtered
          }
        }
        else -> filtered
      }
    return normalized.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
  }

  internal fun parseExpirationMillis(raw: String): Long? {
    val trimmed = raw.trim()
    if (trimmed.isBlank()) return null

    val dmyMatcher = DATE_DMY_PATTERN.matcher(trimmed)
    if (dmyMatcher.matches()) {
      val day = dmyMatcher.group(1)?.toIntOrNull() ?: return null
      val month = dmyMatcher.group(2)?.toIntOrNull() ?: return null
      val rawYear = dmyMatcher.group(3)?.toIntOrNull() ?: return null
      val year = if (rawYear < 100) 2000 + rawYear else rawYear
      return buildLocalNoon(year, month, day)
    }

    val ymdMatcher = DATE_YMD_PATTERN.matcher(trimmed)
    if (ymdMatcher.matches()) {
      val year = ymdMatcher.group(1)?.toIntOrNull() ?: return null
      val month = ymdMatcher.group(2)?.toIntOrNull() ?: return null
      val day = ymdMatcher.group(3)?.toIntOrNull() ?: return null
      return buildLocalNoon(year, month, day)
    }

    return null
  }

  private fun buildLocalNoon(year: Int, month: Int, day: Int): Long? {
    if (year !in 2000..2100 || month !in 1..12 || day !in 1..31) return null
    val cal = Calendar.getInstance()
    cal.isLenient = false
    return runCatching {
      cal.set(year, month - 1, day, 12, 0, 0)
      cal.set(Calendar.MILLISECOND, 0)
      cal.timeInMillis
    }.getOrNull()
  }

  private fun parsePaidFlag(raw: String): Boolean {
    val norm = Formatters.normalizeForSearch(raw)
    return norm == "si" || norm == "yes" || norm == "true" || norm == "1" || norm == "pagado" || norm == "al dia"
  }

  private fun parseClientSegment(raw: String): String {
    val norm = Formatters.normalizeForSearch(raw)
    return if (norm.contains("grup") || norm == "group") {
      VpnAccount.SEGMENT_GROUP
    } else {
      VpnAccount.SEGMENT_INDIVIDUAL
    }
  }
}
