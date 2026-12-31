package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.ImportExport
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PriceChange
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.filled.ViewHeadline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.VpnAccount
import com.example.ui.components.MalvinasCompactTextField
import com.example.ui.components.MalvinasGoldPillChip
import com.example.ui.components.MalvinasInlineAddButton
import com.example.ui.components.MalvinasStyles
import com.example.ui.components.MalvinasWhatsAppButton
import com.example.ui.theme.ArgCelesteBright
import com.example.ui.theme.ArgCelesteContainerDark
import com.example.ui.theme.ArgNightBg
import com.example.ui.theme.ArgNightBorder
import com.example.ui.theme.ArgNightOutlineVariant
import com.example.ui.theme.ArgNightSurface
import com.example.ui.theme.ArgNightSurfaceVariant
import com.example.ui.theme.ArgSolBorder
import com.example.ui.theme.ArgSolContainerDark
import com.example.ui.theme.ArgSolGold
import com.example.ui.theme.CoralContainerDark
import com.example.ui.theme.CoralExpense
import com.example.ui.theme.DarkTextOnCyan
import com.example.ui.theme.DarkTextPrimary
import com.example.ui.theme.DarkTextSecondary
import com.example.ui.theme.EmeraldBadgeFill
import com.example.ui.theme.EmeraldButtonFill
import com.example.ui.theme.EmeraldContainerDark
import com.example.ui.theme.EmeraldIncome
import com.example.ui.viewmodel.DashboardData
import com.example.util.Formatters
import kotlin.math.abs

private enum class VpnFilter(val label: String) {
  ALL("Todos"),
  PROMISES("Promesas"),
  SOON("Por vencer"),
  EXPIRED("Vencidos"),
  PAID("Pagados"),
  ARCHIVED("Archivados"),
}

private enum class VpnSegmentFilter(val label: String) {
  ALL("Todos"),
  GROUP("Grupo"),
  INDIVIDUAL("Individual"),
}

internal enum class VpnSortOrder(val label: String, val shortLabel: String) {
  EXPIRATION("Vencimiento próximo", "Vencimiento"),
  URGENT_FIRST("Urgentes primero", "Urgentes"),
  NAME_AZ("Nombre (A–Z)", "A–Z"),
  AMOUNT_DESC("Mayor monto", "Monto"),
}

private enum class VpnStatusTone {
  PAID_OK,
  EXPIRED_OR_TODAY,
  TOMORROW,
  UPCOMING,
}

@Immutable
private data class VpnCardUiModel(
  val vpn: VpnAccount,
  val daysLeft: Int,
  val detailLine: String,
  val formattedAmount: String,
  val formattedExpiration: String,
  val statusLabel: String,
  val compactStatusLabel: String,
  val statusTone: VpnStatusTone,
  val isUrgentBorder: Boolean,
  val hasActivePromise: Boolean,
  val promiseDays: Int,
  val promiseHeadline: String,
  val promiseIsUrgent: Boolean,
  val statusTag: String,
  val normalizedName: String,
  val normalizedSearchBlob: String,
  val phoneDigits: String,
)

private val VpnCardShape = RoundedCornerShape(14.dp)
private val VpnSearchShape = RoundedCornerShape(10.dp)
private val VpnActionShape = RoundedCornerShape(9.dp)
private val VpnBadgeShape = RoundedCornerShape(50)
private val VpnTagShape = RoundedCornerShape(999.dp)
private val VpnCompactButtonPadding = PaddingValues(horizontal = 9.dp, vertical = 4.dp)
private val VpnToolbarButtonPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)

internal fun buildVpnSearchBlob(vpn: VpnAccount): String =
  Formatters.normalizeForSearch(
    buildString(160) {
      append(vpn.clientName)
      append(' ')
      append(vpn.vpnUsername)
      append(' ')
      append(vpn.planName)
      append(' ')
      append(vpn.clientPhone)
      append(' ')
      append(vpn.statusTag)
      append(' ')
      append(vpn.referredBy)
      append(' ')
      append(vpn.notes)
      append(' ')
      append(vpn.paymentPromiseNote)
    }
  )

internal fun matchesVpnSearchQuery(
  normalizedSearchBlob: String,
  phoneDigits: String,
  rawQuery: String,
): Boolean {
  val trimmed = rawQuery.trim()
  if (trimmed.isEmpty()) return true
  val tokens =
    Formatters.normalizeForSearch(trimmed)
      .split(' ')
      .map { it.removePrefix("@").trim() }
      .filter { it.isNotEmpty() }
  if (tokens.isEmpty()) return true
  return tokens.all { token ->
    if (normalizedSearchBlob.contains(token)) {
      true
    } else {
      val tokenDigits = token.filter { it.isDigit() }
      tokenDigits.length >= 2 && phoneDigits.contains(tokenDigits)
    }
  }
}

@Composable
fun VpnScreen(
  data: DashboardData,
  hasNotificationPermission: Boolean,
  onAddVpn: () -> Unit = {},
  onRequestNotificationPermission: () -> Unit,
  onTogglePaid: (VpnAccount, Boolean) -> Unit,
  onRenew30Days: (VpnAccount) -> Unit,
  onSendWhatsApp: (VpnAccount) -> Unit,
  onOpenPromiseEditor: (VpnAccount) -> Unit,
  onClearPromise: (VpnAccount) -> Unit,
  onEditVpn: (VpnAccount) -> Unit,
  onDeleteVpn: (VpnAccount) -> Unit,
  onOpenQuickCollection: () -> Unit = {},
  onShowReceipt: (VpnAccount) -> Unit = {},
  onSendPaymentInfo: (VpnAccount) -> Unit = {},
  onOpenHistory: (VpnAccount) -> Unit = {},
  onOpenGroupBroadcast: () -> Unit = {},
  onOpenReferrals: () -> Unit = {},
  onExportClientsCsv: () -> Unit = {},
  onImportClientsCsv: () -> Unit = {},
  onArchiveVpn: (VpnAccount, Boolean) -> Unit = { _, _ -> },
  onBatchRenewVpns: (List<VpnAccount>) -> Unit = {},
  onOpenBulkPriceUpdate: (Set<String>) -> Unit = {},
  onBatchUpdateSegment: (List<VpnAccount>, String, Boolean) -> Unit = { _, _, _ -> },
  addButtonModifier: Modifier = Modifier,
  modifier: Modifier = Modifier,
) {
  var selectedFilter by rememberSaveable { mutableStateOf(VpnFilter.ALL) }
  var selectedSegment by rememberSaveable { mutableStateOf(VpnSegmentFilter.ALL) }
  var selectedSort by rememberSaveable { mutableStateOf(VpnSortOrder.EXPIRATION) }
  var isCompactMode by rememberSaveable { mutableStateOf(false) }
  var isBatchMode by rememberSaveable { mutableStateOf(false) }
  var selectedBatchIds by remember { mutableStateOf(emptySet<String>()) }
  var pendingBatchSegmentTarget by remember { mutableStateOf<String?>(null) }
  var applyDefaultSegmentFee by remember { mutableStateOf(false) }
  var selectedTag by rememberSaveable { mutableStateOf<String?>(null) }
  var searchQuery by rememberSaveable { mutableStateOf("") }
  var expandedCardIds by remember { mutableStateOf(emptySet<String>()) }
  var showSortMenu by remember { mutableStateOf(false) }
  var showCsvMenu by remember { mutableStateOf(false) }

  val focusManager = LocalFocusManager.current
  val listState = rememberLazyListState()
  val defaultVpnDays = data.settings.defaultVpnDays.toInt().coerceIn(1, 365)

  // Precompute all date math, currency formatting, status labels, and search indices ONCE per list update
  // instead of re-running Calendar/DecimalFormat allocations inside LazyColumn scroll frames.
  val indexedVpns =
    remember(data.vpnAccounts) {
      val startOfToday = Formatters.startOfLocalDayMillis()
      data.vpnAccounts.map { vpn ->
        val daysLeft = Formatters.daysUntilLocalDayFromStart(vpn.expirationMillis, startOfToday)
        val statusLabel: String
        val compactStatusLabel: String
        val statusTone: VpnStatusTone
        when {
          vpn.archived -> {
            statusLabel = "Archivado (baja)"
            compactStatusLabel = "Archivado"
            statusTone = VpnStatusTone.UPCOMING
          }
          vpn.isPaid && daysLeft > 1 -> {
            statusLabel = "Al día · Vence en $daysLeft días"
            compactStatusLabel = "Al día · ${daysLeft}d"
            statusTone = VpnStatusTone.PAID_OK
          }
          daysLeft < 0 -> {
            statusLabel = "Vencido hace ${abs(daysLeft)} día(s)"
            compactStatusLabel = "Vencido ${abs(daysLeft)}d"
            statusTone = VpnStatusTone.EXPIRED_OR_TODAY
          }
          daysLeft == 0 -> {
            statusLabel = "¡Vence HOY!"
            compactStatusLabel = "Vence HOY"
            statusTone = VpnStatusTone.EXPIRED_OR_TODAY
          }
          daysLeft == 1 -> {
            statusLabel = "Vence MAÑANA (Aviso 1 día)"
            compactStatusLabel = "Mañana"
            statusTone = VpnStatusTone.TOMORROW
          }
          else -> {
            statusLabel = "Vence en $daysLeft días"
            compactStatusLabel = "En ${daysLeft}d"
            statusTone = VpnStatusTone.UPCOMING
          }
        }

        val detailLine =
          buildString(64) {
            if (vpn.vpnUsername.isNotBlank()) {
              append('@')
              append(vpn.vpnUsername)
              append(" · ")
            }
            append(vpn.planName.ifBlank { "Servicio" })
            if (vpn.clientPhone.isNotBlank()) {
              append(" · ")
              append(vpn.clientPhone)
            }
            if (vpn.referredBy.isNotBlank()) {
              append(" · Ref: ")
              append(vpn.referredBy.trim())
            }
          }

        val hasActivePromise = !vpn.archived && !vpn.isPaid && vpn.paymentPromiseMillis > 0L
        val promiseDays =
          if (hasActivePromise) {
            Formatters.daysUntilLocalDayFromStart(vpn.paymentPromiseMillis, startOfToday)
          } else {
            Int.MAX_VALUE
          }
        val promiseHeadline =
          if (hasActivePromise) {
            val promiseDateText = Formatters.formatDate(vpn.paymentPromiseMillis)
            when {
              promiseDays < 0 -> "Promesa vencida hace ${abs(promiseDays)} día(s) ($promiseDateText)"
              promiseDays == 0 -> "¡Promesa de pago HOY! ($promiseDateText)"
              promiseDays == 1 -> "Promesa de pago MAÑANA ($promiseDateText)"
              else -> "Promesa de pago: $promiseDateText (en $promiseDays días)"
            }
          } else {
            ""
          }

        VpnCardUiModel(
          vpn = vpn,
          daysLeft = daysLeft,
          detailLine = detailLine,
          formattedAmount = Formatters.formatCurrency(vpn.amountToCharge),
          formattedExpiration = Formatters.formatDate(vpn.expirationMillis),
          statusLabel = statusLabel,
          compactStatusLabel = compactStatusLabel,
          statusTone = statusTone,
          isUrgentBorder = !vpn.archived && !vpn.isPaid && daysLeft <= 1,
          hasActivePromise = hasActivePromise,
          promiseDays = promiseDays,
          promiseHeadline = promiseHeadline,
          promiseIsUrgent = hasActivePromise && promiseDays <= 0,
          statusTag = vpn.statusTag.trim(),
          normalizedName = Formatters.normalizeForSearch(vpn.clientName),
          normalizedSearchBlob = buildVpnSearchBlob(vpn),
          phoneDigits = vpn.clientPhone.filter { it.isDigit() },
        )
      }
    }

  val activeIndexedVpns = remember(indexedVpns) { indexedVpns.filter { !it.vpn.archived } }
  val availableTags =
    remember(activeIndexedVpns) {
      activeIndexedVpns
        .mapNotNull { it.statusTag.takeIf { tag -> tag.isNotBlank() } }
        .distinctBy { it.lowercase() }
        .sortedBy { it.lowercase() }
    }
  val activeTag = selectedTag?.takeIf { sel -> availableTags.any { it.equals(sel, ignoreCase = true) } }

  val urgentVpns =
    remember(activeIndexedVpns) {
      activeIndexedVpns.filter { item -> !item.vpn.isPaid && item.daysLeft <= 1 }
    }
  val urgentPromises =
    remember(activeIndexedVpns) {
      activeIndexedVpns
        .filter { item -> item.promiseIsUrgent }
        .sortedBy { it.vpn.paymentPromiseMillis }
    }

  val isSearching = searchQuery.isNotBlank()
  val filteredVpns =
    remember(indexedVpns, selectedFilter, selectedSegment, activeTag, searchQuery, selectedSort) {
      val filtered =
        indexedVpns.filter { item ->
          val matchesTab =
            when (selectedFilter) {
              VpnFilter.ARCHIVED -> item.vpn.archived
              VpnFilter.ALL -> !item.vpn.archived
              VpnFilter.PROMISES -> !item.vpn.archived && item.hasActivePromise
              VpnFilter.SOON -> !item.vpn.archived && !item.vpn.isPaid && item.daysLeft in 0..3
              VpnFilter.EXPIRED -> !item.vpn.archived && !item.vpn.isPaid && item.daysLeft < 0
              VpnFilter.PAID -> !item.vpn.archived && item.vpn.isPaid
            }
          val matchesSegment =
            when (selectedSegment) {
              VpnSegmentFilter.ALL -> true
              VpnSegmentFilter.GROUP -> item.vpn.isGroupClient
              VpnSegmentFilter.INDIVIDUAL -> !item.vpn.isGroupClient
            }
          val matchesTag =
            activeTag == null || item.statusTag.equals(activeTag, ignoreCase = true)
          matchesTab &&
            matchesSegment &&
            matchesTag &&
            matchesVpnSearchQuery(
              normalizedSearchBlob = item.normalizedSearchBlob,
              phoneDigits = item.phoneDigits,
              rawQuery = searchQuery,
            )
        }
      when (selectedSort) {
        VpnSortOrder.EXPIRATION ->
          filtered.sortedWith(compareBy<VpnCardUiModel> { it.vpn.expirationMillis }.thenBy { it.normalizedName })
        VpnSortOrder.URGENT_FIRST ->
          filtered.sortedWith(
            compareBy<VpnCardUiModel> {
              when {
                it.promiseIsUrgent -> 0
                !it.vpn.isPaid && it.daysLeft < 0 -> 1
                !it.vpn.isPaid && it.daysLeft == 0 -> 2
                !it.vpn.isPaid && it.daysLeft == 1 -> 3
                !it.vpn.isPaid -> 4
                else -> 5
              }
            }.thenBy { it.vpn.expirationMillis }.thenBy { it.normalizedName }
          )
        VpnSortOrder.NAME_AZ ->
          filtered.sortedWith(compareBy<VpnCardUiModel> { it.normalizedName }.thenBy { it.vpn.expirationMillis })
        VpnSortOrder.AMOUNT_DESC ->
          filtered.sortedWith(compareByDescending<VpnCardUiModel> { it.vpn.amountToCharge }.thenBy { it.normalizedName })
      }
    }

  val selectedBatchAccounts =
    remember(activeIndexedVpns, selectedBatchIds) {
      if (selectedBatchIds.isEmpty()) emptyList()
      else activeIndexedVpns.map { it.vpn }.filter { it.id in selectedBatchIds }
    }

  Column(modifier = modifier.fillMaxSize().background(ArgNightBg)) {
    // Pinned header + search bar + compact sort/view/CSV toolbar
    Column(
      modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 4.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = "Clientes",
          style = MaterialTheme.typography.headlineMedium,
          fontWeight = FontWeight.Bold,
          color = DarkTextPrimary,
        )
        Surface(
          shape = RoundedCornerShape(50),
          color = Color(0xFF062038),
          border = BorderStroke(1.dp, ArgNightBorder),
        ) {
          Text(
            text = "${activeIndexedVpns.size}",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = DarkTextPrimary,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 2.dp),
          )
        }
        Spacer(modifier = Modifier.weight(1f))
        MalvinasInlineAddButton(
          text = "Cliente",
          onClick = onAddVpn,
          minHeight = 31.dp,
          modifier = addButtonModifier,
        )
      }

      MalvinasCompactTextField(
        value = searchQuery,
        onValueChange = { if (it.length <= 80) searchQuery = it },
        modifier = Modifier.fillMaxWidth().testTag("vpn_search_input"),
        placeholder = "Buscar por nombre, @usuario, plan, etiqueta o tel.",
        leadingIcon = Icons.Filled.Search,
        trailingContent =
          if (searchQuery.isNotEmpty()) {
            {
              IconButton(
                onClick = { searchQuery = "" },
                modifier = Modifier.size(26.dp).testTag("vpn_search_clear_button"),
              ) {
                Icon(
                  imageVector = Icons.Filled.Close,
                  contentDescription = "Limpiar búsqueda",
                  tint = DarkTextSecondary,
                  modifier = Modifier.size(16.dp),
                )
              }
            }
          } else {
            null
          },
        minHeight = 38.dp,
        shape = VpnSearchShape,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
      )

      // Sort, Compact/Full view toggle, and CSV Import/Export toolbar
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Box(modifier = Modifier.weight(1f)) {
          OutlinedButton(
            onClick = { showSortMenu = true },
            modifier = Modifier.fillMaxWidth().height(34.dp).testTag("vpn_sort_button"),
            shape = VpnActionShape,
            contentPadding = VpnToolbarButtonPadding,
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.Sort,
              contentDescription = null,
              modifier = Modifier.size(15.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = selectedSort.shortLabel,
              style = MaterialTheme.typography.labelMedium,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          DropdownMenu(
            expanded = showSortMenu,
            onDismissRequest = { showSortMenu = false },
          ) {
            VpnSortOrder.entries.forEach { order ->
              DropdownMenuItem(
                text = { Text(order.label) },
                leadingIcon = {
                  if (selectedSort == order) {
                    Icon(
                      imageVector = Icons.Filled.Check,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary,
                    )
                  }
                },
                onClick = {
                  selectedSort = order
                  showSortMenu = false
                },
                modifier = Modifier.testTag("vpn_sort_option_${order.name.lowercase()}"),
              )
            }
          }
        }

        if (isCompactMode) {
          FilledTonalButton(
            onClick = {
              isCompactMode = false
              expandedCardIds = emptySet()
            },
            modifier = Modifier.height(34.dp).testTag("vpn_view_mode_toggle"),
            shape = VpnActionShape,
            contentPadding = VpnToolbarButtonPadding,
            colors =
              ButtonDefaults.filledTonalButtonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
              ),
          ) {
            Icon(
              imageVector = Icons.Filled.ViewHeadline,
              contentDescription = null,
              modifier = Modifier.size(15.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("Compacta", style = MaterialTheme.typography.labelMedium, maxLines = 1)
          }
        } else {
          OutlinedButton(
            onClick = {
              isCompactMode = true
              expandedCardIds = emptySet()
            },
            modifier = Modifier.height(34.dp).testTag("vpn_view_mode_toggle"),
            shape = VpnActionShape,
            contentPadding = VpnToolbarButtonPadding,
          ) {
            Icon(
              imageVector = Icons.Filled.ViewAgenda,
              contentDescription = null,
              modifier = Modifier.size(15.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("Completa", style = MaterialTheme.typography.labelMedium, maxLines = 1)
          }
        }

        Box {
          OutlinedButton(
            onClick = { showCsvMenu = true },
            modifier = Modifier.height(34.dp).testTag("vpn_csv_menu_button"),
            shape = VpnActionShape,
            contentPadding = VpnToolbarButtonPadding,
          ) {
            Icon(
              imageVector = Icons.Filled.ImportExport,
              contentDescription = null,
              modifier = Modifier.size(15.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("CSV", style = MaterialTheme.typography.labelMedium, maxLines = 1)
          }
          DropdownMenu(
            expanded = showCsvMenu,
            onDismissRequest = { showCsvMenu = false },
          ) {
            DropdownMenuItem(
              text = { Text("Exportar clientes (Excel / CSV)") },
              leadingIcon = {
                Icon(
                  imageVector = Icons.Filled.Download,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                )
              },
              onClick = {
                showCsvMenu = false
                onExportClientsCsv()
              },
              modifier = Modifier.testTag("vpn_csv_export_item"),
            )
            DropdownMenuItem(
              text = { Text("Importar clientes (CSV)") },
              leadingIcon = {
                Icon(
                  imageVector = Icons.Filled.Upload,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.tertiary,
                )
              },
              onClick = {
                showCsvMenu = false
                onImportClientsCsv()
              },
              modifier = Modifier.testTag("vpn_csv_import_item"),
            )
          }
        }
      }

      if (isBatchMode) {
        val visibleActiveIds = filteredVpns.filter { !it.vpn.archived }.map { it.vpn.id }.toSet()
        Surface(
          modifier = Modifier.fillMaxWidth().testTag("vpn_batch_bar"),
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = "${selectedBatchAccounts.size} seleccionado(s)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
              Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(
                  onClick = {
                    selectedBatchIds =
                      if (selectedBatchIds.containsAll(visibleActiveIds) && visibleActiveIds.isNotEmpty()) {
                        emptySet()
                      } else {
                        selectedBatchIds + visibleActiveIds
                      }
                  },
                  contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                  modifier = Modifier.testTag("vpn_batch_select_visible_button"),
                ) {
                  Text(
                    if (selectedBatchIds.containsAll(visibleActiveIds) && visibleActiveIds.isNotEmpty()) {
                      "Limpiar"
                    } else {
                      "Todos (${visibleActiveIds.size})"
                    },
                    style = MaterialTheme.typography.labelMedium,
                  )
                }
                TextButton(
                  onClick = {
                    isBatchMode = false
                    selectedBatchIds = emptySet()
                  },
                  contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                  modifier = Modifier.testTag("vpn_batch_exit_button"),
                ) {
                  Text("Salir", style = MaterialTheme.typography.labelMedium)
                }
              }
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Button(
                onClick = {
                  val targets = selectedBatchAccounts
                  if (targets.isNotEmpty()) {
                    onBatchRenewVpns(targets)
                    isBatchMode = false
                    selectedBatchIds = emptySet()
                  }
                },
                enabled = selectedBatchAccounts.isNotEmpty(),
                modifier = Modifier.weight(1f).testTag("vpn_batch_renew_button"),
                shape = VpnActionShape,
                contentPadding = VpnCompactButtonPadding,
              ) {
                Icon(
                  imageVector = Icons.Filled.Autorenew,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Cobrar +${defaultVpnDays}d (${selectedBatchAccounts.size})", maxLines = 1)
              }
              FilledTonalButton(
                onClick = { onOpenBulkPriceUpdate(selectedBatchIds) },
                enabled = selectedBatchAccounts.isNotEmpty(),
                modifier = Modifier.weight(1f).testTag("vpn_batch_price_button"),
                shape = VpnActionShape,
                contentPadding = VpnCompactButtonPadding,
              ) {
                Icon(
                  imageVector = Icons.Filled.PriceChange,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Precios (${selectedBatchAccounts.size})", maxLines = 1)
              }
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              OutlinedButton(
                onClick = {
                  applyDefaultSegmentFee = false
                  pendingBatchSegmentTarget = VpnAccount.SEGMENT_GROUP
                },
                enabled = selectedBatchAccounts.isNotEmpty(),
                modifier = Modifier.weight(1f).testTag("vpn_batch_to_group_button"),
                shape = VpnActionShape,
                contentPadding = VpnCompactButtonPadding,
              ) {
                Icon(
                  imageVector = Icons.Filled.Groups,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Pasar a Grupo", maxLines = 1)
              }
              OutlinedButton(
                onClick = {
                  applyDefaultSegmentFee = false
                  pendingBatchSegmentTarget = VpnAccount.SEGMENT_INDIVIDUAL
                },
                enabled = selectedBatchAccounts.isNotEmpty(),
                modifier = Modifier.weight(1f).testTag("vpn_batch_to_individual_button"),
                shape = VpnActionShape,
                contentPadding = VpnCompactButtonPadding,
              ) {
                Icon(
                  imageVector = Icons.Filled.Person,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Pasar a Indiv.", maxLines = 1)
              }
            }
          }
        }
      }

      if (isSearching || activeTag != null || selectedSegment != VpnSegmentFilter.ALL) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          val baseCount =
            if (selectedFilter == VpnFilter.ARCHIVED) {
              indexedVpns.count { it.vpn.archived }
            } else {
              activeIndexedVpns.size
            }
          Text(
            text =
              if (filteredVpns.size == 1) "1 cliente encontrado"
              else "${filteredVpns.size} clientes encontrados de $baseCount",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Medium,
          )
          val activeBadges =
            listOfNotNull(
              selectedSegment.takeIf { it != VpnSegmentFilter.ALL }?.label,
              selectedFilter.takeIf { it != VpnFilter.ALL }?.label,
              activeTag?.let { "#$it" },
            ).joinToString(" · ")
          if (activeBadges.isNotBlank()) {
            Text(
              text = activeBadges,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }

    LazyColumn(
      state = listState,
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 16.dp),
      verticalArrangement = Arrangement.spacedBy(if (isCompactMode) 6.dp else 8.dp),
    ) {
      if (!isSearching && !hasNotificationPermission) {
        item(key = "notif_banner", contentType = "banner") {
          Card(
            modifier = Modifier.fillMaxWidth(),
            colors =
              CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
              ),
            shape = VpnCardShape,
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Filled.NotificationsActive,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "Activá los avisos de vencimiento y promesas",
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
              }
              Text(
                text =
                  "Permití notificaciones para que la app te avise 1 día antes de cada vencimiento y el día de cada promesa de pago.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
              )
              Button(
                onClick = onRequestNotificationPermission,
                modifier = Modifier.testTag("grant_notification_permission_button"),
              ) {
                Text("Activar notificaciones")
              }
            }
          }
        }
      }

      if (!isSearching && urgentPromises.isNotEmpty()) {
        item(key = "urgent_promises", contentType = "banner") {
          val nextPromise = urgentPromises.first()
          val promiseDate = remember(nextPromise.vpn.paymentPromiseMillis) {
            Formatters.formatDate(nextPromise.vpn.paymentPromiseMillis)
          }
          val timingLabel = if (nextPromise.promiseDays == 0) "hoy ($promiseDate)" else "el $promiseDate"
          Card(
            modifier = Modifier.fillMaxWidth().testTag("urgent_promises_banner"),
            colors = CardDefaults.cardColors(containerColor = ArgSolContainerDark),
            border = BorderStroke(1.dp, ArgSolBorder),
            shape = VpnCardShape,
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 11.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(9.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.NotificationsActive,
                contentDescription = null,
                tint = ArgSolGold,
                modifier = Modifier.size(22.dp),
              )
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "${urgentPromises.size} promesa(s) de pago para hoy",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFFFFF8DC),
                )
                Text(
                  text = "${nextPromise.vpn.clientName} · ${nextPromise.formattedAmount} · $timingLabel",
                  style = MaterialTheme.typography.labelSmall,
                  color = Color(0xFFFFE599),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              Button(
                onClick = { onSendWhatsApp(nextPromise.vpn) },
                shape = RoundedCornerShape(50),
                colors =
                  ButtonDefaults.buttonColors(
                    containerColor = ArgSolGold,
                    contentColor = Color(0xFF1F1600),
                  ),
                contentPadding = PaddingValues(horizontal = 11.dp, vertical = 5.dp),
                modifier = Modifier.height(32.dp),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.Send,
                  contentDescription = null,
                  modifier = Modifier.size(14.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Cobrar", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
              }
            }
          }
        }
      }

      if (!isSearching && urgentVpns.isNotEmpty()) {
        item(key = "urgent_vpns", contentType = "banner") {
          val nextUrgent = urgentVpns.first()
          Card(
            modifier = Modifier.fillMaxWidth(),
            colors =
              CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.tertiaryContainer
              ),
            shape = VpnCardShape,
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "${urgentVpns.size} aviso(s) de clientes listos para enviar",
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onTertiaryContainer,
                )
                Text(
                  text = "Próximo: ${nextUrgent.vpn.clientName} (${nextUrgent.formattedAmount})",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onTertiaryContainer,
                )
              }
              Button(
                onClick = { onSendWhatsApp(nextUrgent.vpn) },
                colors =
                  ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.tertiary,
                    contentColor = MaterialTheme.colorScheme.onTertiary,
                  ),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.Send,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("WhatsApp")
              }
            }
          }
        }
      }

      if (!isSearching) {
        item(key = "quick_actions_row", contentType = "action") {
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            FilledTonalButton(
              onClick = onOpenGroupBroadcast,
              modifier = Modifier.height(32.dp).testTag("vpn_open_group_broadcast_button"),
              shape = RoundedCornerShape(9.dp),
              border = BorderStroke(1.dp, ArgSolBorder.copy(alpha = 0.7f)),
              contentPadding = VpnCompactButtonPadding,
              colors =
                ButtonDefaults.filledTonalButtonColors(
                  containerColor = ArgSolContainerDark,
                  contentColor = Color(0xFFFFF4CC),
                ),
            ) {
              Icon(
                imageVector = Icons.Filled.Groups,
                contentDescription = null,
                tint = Color(0xFFFFE599),
                modifier = Modifier.size(15.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "Grupo",
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.5.sp),
                fontWeight = FontWeight.Bold,
                maxLines = 1,
              )
            }

            FilledTonalButton(
              onClick = onOpenReferrals,
              modifier = Modifier.height(32.dp).testTag("vpn_open_referrals_button"),
              shape = RoundedCornerShape(9.dp),
              border = BorderStroke(1.dp, EmeraldIncome.copy(alpha = 0.65f)),
              contentPadding = VpnCompactButtonPadding,
              colors =
                ButtonDefaults.filledTonalButtonColors(
                  containerColor = EmeraldButtonFill,
                  contentColor = Color.White,
                ),
            ) {
              Icon(
                imageVector = Icons.Filled.EmojiEvents,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(15.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text =
                  if (data.summary.vpnReferredCount > 0) "Referidos (${data.summary.vpnReferredCount})"
                  else "Referidos",
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.5.sp),
                fontWeight = FontWeight.Bold,
                maxLines = 1,
              )
            }

            if (data.summary.vpnUnpaidCount > 0) {
              FilledTonalButton(
                onClick = onOpenQuickCollection,
                modifier = Modifier.height(32.dp).testTag("vpn_open_quick_collection_button"),
                shape = RoundedCornerShape(9.dp),
                border = BorderStroke(1.dp, ArgCelesteBright.copy(alpha = 0.45f)),
                contentPadding = VpnCompactButtonPadding,
                colors =
                  ButtonDefaults.filledTonalButtonColors(
                    containerColor = ArgCelesteContainerDark,
                    contentColor = DarkTextPrimary,
                  ),
              ) {
                Icon(
                  imageVector = Icons.Filled.RocketLaunch,
                  contentDescription = null,
                  tint = ArgCelesteBright,
                  modifier = Modifier.size(15.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = "Cobranza (${data.summary.vpnUnpaidCount})",
                  style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.5.sp),
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                )
              }
            }

            if (activeIndexedVpns.isNotEmpty()) {
              FilledTonalButton(
                onClick = {
                  if (isBatchMode) {
                    isBatchMode = false
                    selectedBatchIds = emptySet()
                  } else {
                    if (selectedFilter == VpnFilter.ARCHIVED) {
                      selectedFilter = VpnFilter.ALL
                    }
                    isBatchMode = true
                  }
                },
                modifier = Modifier.height(32.dp).testTag("vpn_toggle_batch_mode_button"),
                shape = RoundedCornerShape(9.dp),
                border = BorderStroke(1.dp, if (isBatchMode) ArgCelesteBright else ArgNightBorder),
                contentPadding = VpnCompactButtonPadding,
                colors =
                  ButtonDefaults.filledTonalButtonColors(
                    containerColor = if (isBatchMode) ArgCelesteBright else ArgNightSurface,
                    contentColor = if (isBatchMode) DarkTextOnCyan else DarkTextPrimary,
                  ),
              ) {
                Icon(
                  imageVector = Icons.Filled.Checklist,
                  contentDescription = null,
                  modifier = Modifier.size(15.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = if (isBatchMode) "Cerrar lote" else "Lote",
                  style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.5.sp),
                  fontWeight = FontWeight.SemiBold,
                  maxLines = 1,
                )
              }

              OutlinedButton(
                onClick = { onOpenBulkPriceUpdate(emptySet()) },
                modifier = Modifier.height(32.dp).testTag("vpn_open_bulk_price_button"),
                shape = RoundedCornerShape(9.dp),
                border = BorderStroke(1.dp, ArgNightBorder),
                contentPadding = VpnCompactButtonPadding,
              ) {
                Icon(
                  imageVector = Icons.Filled.PriceChange,
                  contentDescription = null,
                  tint = ArgCelesteBright,
                  modifier = Modifier.size(15.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = "Precios",
                  style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.5.sp),
                  fontWeight = FontWeight.SemiBold,
                  color = DarkTextPrimary,
                  maxLines = 1,
                )
              }
            }
          }
        }
      }

      item(key = "segment_chips", contentType = "filters") {
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          val totalActive = activeIndexedVpns.size
          val groupCount = data.summary.vpnGroupCount
          val individualCount = data.summary.vpnIndividualCount
          MalvinasGoldPillChip(
            label = "Todos ($totalActive)",
            selected = selectedSegment == VpnSegmentFilter.ALL,
            onClick = { selectedSegment = VpnSegmentFilter.ALL },
            modifier = Modifier.testTag("vpn_segment_all"),
          )
          MalvinasGoldPillChip(
            label = "Grupo ($groupCount)",
            leadingIcon = Icons.Filled.Groups,
            selected = selectedSegment == VpnSegmentFilter.GROUP,
            onClick = { selectedSegment = VpnSegmentFilter.GROUP },
            modifier = Modifier.testTag("vpn_segment_group"),
          )
          MalvinasGoldPillChip(
            label = "Individual ($individualCount)",
            leadingIcon = Icons.Filled.Person,
            selected = selectedSegment == VpnSegmentFilter.INDIVIDUAL,
            onClick = { selectedSegment = VpnSegmentFilter.INDIVIDUAL },
            modifier = Modifier.testTag("vpn_segment_individual"),
          )
        }
      }

      item(key = "filter_chips", contentType = "filters") {
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          VpnFilter.entries.forEach { filter ->
            if (
              filter == VpnFilter.ARCHIVED &&
              data.summary.vpnArchivedCount == 0 &&
              selectedFilter != VpnFilter.ARCHIVED
            ) {
              return@forEach
            }
            val label =
              when {
                filter == VpnFilter.PROMISES && data.summary.vpnPromiseCount > 0 ->
                  "${filter.label} (${data.summary.vpnPromiseCount})"
                filter == VpnFilter.ARCHIVED ->
                  "${filter.label} (${data.summary.vpnArchivedCount})"
                else -> filter.label
              }
            MalvinasGoldPillChip(
              label = label,
              selected = selectedFilter == filter,
              onClick = {
                selectedFilter = filter
                if (filter == VpnFilter.ARCHIVED) {
                  isBatchMode = false
                  selectedBatchIds = emptySet()
                }
              },
              modifier = Modifier.testTag("vpn_filter_${filter.name.lowercase()}"),
            )
          }
        }
      }

      if (availableTags.isNotEmpty() && selectedFilter != VpnFilter.ARCHIVED) {
        item(key = "tag_chips", contentType = "tag_filters") {
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            availableTags.forEach { tag ->
              val isSelected = activeTag.equals(tag, ignoreCase = true)
              FilterChip(
                selected = isSelected,
                onClick = { selectedTag = if (isSelected) null else tag },
                leadingIcon = {
                  Icon(
                    imageVector = Icons.Filled.Label,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                  )
                },
                label = { Text(tag) },
                modifier = Modifier.testTag("vpn_tag_filter_${tag.lowercase().replace(' ', '_')}"),
              )
            }
          }
        }
      }

      if (filteredVpns.isEmpty()) {
        item(key = "empty_state", contentType = "empty") {
          EmptyVpnCard(
            isPromisesFilter = selectedFilter == VpnFilter.PROMISES,
            isArchivedFilter = selectedFilter == VpnFilter.ARCHIVED,
            segmentLabel = selectedSegment.takeIf { it != VpnSegmentFilter.ALL }?.label,
            searchQuery = searchQuery,
            activeTag = activeTag,
            onClearSearch = {
              searchQuery = ""
              selectedFilter = VpnFilter.ALL
              selectedSegment = VpnSegmentFilter.ALL
              selectedTag = null
            },
          )
        }
      } else {
        items(
          items = filteredVpns,
          key = { it.vpn.id },
          contentType = { if (isCompactMode && it.vpn.id !in expandedCardIds) "vpn_compact" else "vpn_card" },
        ) { item ->
          val isExpanded = !isCompactMode || item.vpn.id in expandedCardIds
          val isSelectedForBatch = item.vpn.id in selectedBatchIds
          VpnAccountCard(
            item = item,
            defaultVpnDays = defaultVpnDays,
            isCompactMode = isCompactMode,
            isExpanded = isExpanded,
            isBatchMode = isBatchMode && !item.vpn.archived,
            isSelectedForBatch = isSelectedForBatch,
            onToggleBatchSelect = {
              selectedBatchIds =
                if (item.vpn.id in selectedBatchIds) {
                  selectedBatchIds - item.vpn.id
                } else {
                  selectedBatchIds + item.vpn.id
                }
            },
            onToggleExpand = {
              expandedCardIds =
                if (item.vpn.id in expandedCardIds) {
                  expandedCardIds - item.vpn.id
                } else {
                  expandedCardIds + item.vpn.id
                }
            },
            onTogglePaid = onTogglePaid,
            onRenew30Days = onRenew30Days,
            onSendWhatsApp = onSendWhatsApp,
            onOpenPromiseEditor = onOpenPromiseEditor,
            onClearPromise = onClearPromise,
            onShowReceipt = onShowReceipt,
            onSendPaymentInfo = onSendPaymentInfo,
            onOpenHistory = onOpenHistory,
            onEdit = onEditVpn,
            onArchiveToggle = onArchiveVpn,
            onDelete = onDeleteVpn,
          )
        }
      }
    }
  }

  pendingBatchSegmentTarget?.let { targetSegment ->
    val isGroup = targetSegment == VpnAccount.SEGMENT_GROUP
    val segmentLabel = if (isGroup) "Grupo" else "Individual"
    val defaultFeeFormatted =
      Formatters.formatCurrency(
        if (isGroup) VpnAccount.DEFAULT_GROUP_FEE else VpnAccount.DEFAULT_INDIVIDUAL_FEE
      )
    val targets = selectedBatchAccounts
    AlertDialog(
      onDismissRequest = { pendingBatchSegmentTarget = null },
      title = { Text("Pasar a $segmentLabel (${targets.size})") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = "Se cambiará el tipo de ${targets.size} cliente(s) seleccionado(s) a $segmentLabel.",
            style = MaterialTheme.typography.bodyMedium,
          )
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clip(VpnActionShape)
                .clickable { applyDefaultSegmentFee = !applyDefaultSegmentFee }
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Checkbox(
              checked = applyDefaultSegmentFee,
              onCheckedChange = { applyDefaultSegmentFee = it },
              modifier = Modifier.testTag("vpn_batch_segment_apply_fee_checkbox"),
            )
            Text(
              text = "También actualizar su cuota a $defaultFeeFormatted",
              style = MaterialTheme.typography.bodySmall,
            )
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (targets.isNotEmpty()) {
              onBatchUpdateSegment(targets, targetSegment, applyDefaultSegmentFee)
              isBatchMode = false
              selectedBatchIds = emptySet()
            }
            pendingBatchSegmentTarget = null
          },
          modifier = Modifier.testTag("vpn_batch_segment_confirm_button"),
        ) {
          Text("Confirmar")
        }
      },
      dismissButton = {
        TextButton(onClick = { pendingBatchSegmentTarget = null }) {
          Text("Cancelar")
        }
      },
    )
  }
}

@Composable
private fun VpnStatusTagPill(tag: String) {
  val colorScheme = MaterialTheme.colorScheme
  val lower = tag.lowercase()
  val (bg, fg) =
    when {
      lower.contains("debe") || lower.contains("mora") || lower.contains("atras") ->
        colorScheme.errorContainer to colorScheme.onErrorContainer
      lower.contains("vip") || lower.contains("prioridad") ->
        colorScheme.secondaryContainer to colorScheme.onSecondaryContainer
      else ->
        colorScheme.primaryContainer to colorScheme.onPrimaryContainer
    }
  Row(
    modifier =
      Modifier.background(bg, VpnTagShape)
        .padding(horizontal = 8.dp, vertical = 2.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(3.dp),
  ) {
    Icon(
      imageVector = Icons.Filled.Label,
      contentDescription = null,
      tint = fg,
      modifier = Modifier.size(11.dp),
    )
    Text(
      text = tag,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.SemiBold,
      color = fg,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun VpnSegmentBadge(isGroupClient: Boolean) {
  val colorScheme = MaterialTheme.colorScheme
  val bg =
    if (isGroupClient) colorScheme.secondaryContainer
    else colorScheme.surfaceVariant
  val fg =
    if (isGroupClient) colorScheme.onSecondaryContainer
    else colorScheme.onSurfaceVariant
  Row(
    modifier =
      Modifier.background(bg, VpnTagShape)
        .padding(horizontal = 7.dp, vertical = 2.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(3.dp),
  ) {
    Icon(
      imageVector = if (isGroupClient) Icons.Filled.Groups else Icons.Filled.Person,
      contentDescription = null,
      tint = fg,
      modifier = Modifier.size(11.dp),
    )
    Text(
      text = if (isGroupClient) "Grupo" else "Indiv.",
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.SemiBold,
      color = fg,
      maxLines = 1,
    )
  }
}

@Composable
private fun VpnAccountCard(
  item: VpnCardUiModel,
  defaultVpnDays: Int,
  isCompactMode: Boolean,
  isExpanded: Boolean,
  isBatchMode: Boolean,
  isSelectedForBatch: Boolean,
  onToggleBatchSelect: () -> Unit,
  onToggleExpand: () -> Unit,
  onTogglePaid: (VpnAccount, Boolean) -> Unit,
  onRenew30Days: (VpnAccount) -> Unit,
  onSendWhatsApp: (VpnAccount) -> Unit,
  onOpenPromiseEditor: (VpnAccount) -> Unit,
  onClearPromise: (VpnAccount) -> Unit,
  onShowReceipt: (VpnAccount) -> Unit,
  onSendPaymentInfo: (VpnAccount) -> Unit,
  onOpenHistory: (VpnAccount) -> Unit,
  onEdit: (VpnAccount) -> Unit,
  onArchiveToggle: (VpnAccount, Boolean) -> Unit,
  onDelete: (VpnAccount) -> Unit,
) {
  val vpn = item.vpn
  val colorScheme = MaterialTheme.colorScheme
  var showOverflowMenu by remember { mutableStateOf(false) }

  val statusBg =
    when {
      vpn.archived -> colorScheme.surfaceVariant
      item.statusTone == VpnStatusTone.PAID_OK -> colorScheme.tertiaryContainer
      item.statusTone == VpnStatusTone.EXPIRED_OR_TODAY -> colorScheme.errorContainer
      item.statusTone == VpnStatusTone.TOMORROW -> colorScheme.secondaryContainer
      else -> colorScheme.primaryContainer
    }
  val statusFg =
    when {
      vpn.archived -> colorScheme.onSurfaceVariant
      item.statusTone == VpnStatusTone.PAID_OK -> colorScheme.onTertiaryContainer
      item.statusTone == VpnStatusTone.EXPIRED_OR_TODAY -> colorScheme.onErrorContainer
      item.statusTone == VpnStatusTone.TOMORROW -> colorScheme.onSecondaryContainer
      else -> colorScheme.onPrimaryContainer
    }
  val borderColor =
    when {
      isBatchMode && isSelectedForBatch -> colorScheme.primary
      item.isUrgentBorder -> colorScheme.secondary.copy(alpha = 0.7f)
      else -> colorScheme.outlineVariant
    }

  if (isCompactMode && !isExpanded) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .clip(VpnCardShape)
          .background(
            if (isBatchMode && isSelectedForBatch) {
              colorScheme.primaryContainer.copy(alpha = 0.25f)
            } else {
              colorScheme.surface
            }
          )
          .border(if (isBatchMode && isSelectedForBatch) 1.5.dp else 1.dp, borderColor, VpnCardShape)
          .clickable(onClick = if (isBatchMode) onToggleBatchSelect else onToggleExpand)
          .padding(horizontal = 12.dp, vertical = 10.dp)
          .testTag("vpn_compact_card_${vpn.id}"),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        if (isBatchMode) {
          Checkbox(
            checked = isSelectedForBatch,
            onCheckedChange = { onToggleBatchSelect() },
            modifier = Modifier.size(28.dp).testTag("vpn_batch_checkbox_${vpn.id}"),
          )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = vpn.clientName,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.SemiBold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f, fill = false),
            )
            VpnSegmentBadge(vpn.isGroupClient)
            if (item.statusTag.isNotBlank()) {
              VpnStatusTagPill(item.statusTag)
            }
          }
          Text(
            text = item.detailLine,
            style = MaterialTheme.typography.bodySmall,
            color = colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Text(
          text = item.formattedAmount,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = colorScheme.primary,
        )
        if (!isBatchMode) {
          Icon(
            imageVector = Icons.Filled.ExpandMore,
            contentDescription = "Expandir acciones del cliente",
            tint = colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Box(
            modifier =
              Modifier.background(statusBg, VpnBadgeShape)
                .padding(horizontal = 8.dp, vertical = 3.dp),
          ) {
            Text(
              text = item.compactStatusLabel,
              style = MaterialTheme.typography.labelMedium,
              color = statusFg,
              maxLines = 1,
            )
          }
          if (item.hasActivePromise) {
            Icon(
              imageVector = Icons.Filled.EventAvailable,
              contentDescription = "Tiene promesa de pago",
              tint = colorScheme.secondary,
              modifier = Modifier.size(16.dp),
            )
          }
        }
        Text(
          text = item.formattedExpiration,
          style = MaterialTheme.typography.labelSmall,
          color = colorScheme.onSurfaceVariant,
        )
      }
    }
    return
  }

  Column(
    modifier =
      Modifier.fillMaxWidth()
        .clip(VpnCardShape)
        .background(
          if (isBatchMode && isSelectedForBatch) {
            colorScheme.primaryContainer.copy(alpha = 0.25f)
          } else {
            colorScheme.surface
          }
        )
        .border(if (isBatchMode && isSelectedForBatch) 1.5.dp else 1.dp, borderColor, VpnCardShape)
        .let { base -> if (isBatchMode) base.clickable(onClick = onToggleBatchSelect) else base }
        .padding(10.dp),
    verticalArrangement = Arrangement.spacedBy(7.dp),
  ) {
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .let { base ->
            if (!isBatchMode && isCompactMode) base.clickable(onClick = onToggleExpand) else base
          },
      verticalAlignment = Alignment.Top,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      if (isBatchMode) {
        Checkbox(
          checked = isSelectedForBatch,
          onCheckedChange = { onToggleBatchSelect() },
          modifier = Modifier.padding(end = 6.dp).size(28.dp).testTag("vpn_batch_checkbox_${vpn.id}"),
        )
      }
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = vpn.clientName,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
          )
          VpnSegmentBadge(vpn.isGroupClient)
          if (item.statusTag.isNotBlank()) {
            VpnStatusTagPill(item.statusTag)
          }
        }
        Text(
          text = item.detailLine,
          style = MaterialTheme.typography.bodySmall,
          color = colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Column(horizontalAlignment = Alignment.End) {
          Text(
            text = item.formattedAmount,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colorScheme.primary,
          )
          Text(
            text = if (vpn.archived) "Inactivo" else if (vpn.isPaid) "Pagado" else "A cobrar",
            style = MaterialTheme.typography.labelSmall,
            color =
              when {
                vpn.archived -> colorScheme.onSurfaceVariant
                vpn.isPaid -> colorScheme.tertiary
                else -> colorScheme.onSurfaceVariant
              },
          )
        }
        if (isCompactMode && !isBatchMode) {
          Icon(
            imageVector = Icons.Filled.ExpandLess,
            contentDescription = "Contraer tarjeta",
            tint = colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
          )
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Box(
        modifier =
          Modifier.background(statusBg, VpnBadgeShape)
            .padding(horizontal = 9.dp, vertical = 3.dp),
      ) {
        Text(
          text = item.statusLabel,
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.SemiBold,
          color = statusFg,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Row(verticalAlignment = Alignment.CenterVertically) {
        if (!vpn.archived) {
          Icon(
            imageVector =
              if (vpn.notifyOneDayBefore) Icons.Filled.NotificationsActive
              else Icons.Filled.NotificationsOff,
            contentDescription =
              if (vpn.notifyOneDayBefore) "Alerta 1 día antes activa" else "Alerta desactivada",
            tint =
              if (vpn.notifyOneDayBefore) colorScheme.secondary
              else colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
        }
        Text(
          text = item.formattedExpiration,
          style = MaterialTheme.typography.labelMedium,
          color = colorScheme.onSurfaceVariant,
        )
      }
    }

    if (item.hasActivePromise) {
      val promiseBg =
        if (item.promiseIsUrgent) colorScheme.secondaryContainer
        else colorScheme.primaryContainer.copy(alpha = 0.55f)
      val promiseFg =
        if (item.promiseIsUrgent) colorScheme.onSecondaryContainer
        else colorScheme.onPrimaryContainer

      Row(
        modifier =
          Modifier.fillMaxWidth()
            .clip(VpnActionShape)
            .background(promiseBg)
            .clickable { onOpenPromiseEditor(vpn) }
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag("vpn_promise_banner_${vpn.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.EventAvailable,
          contentDescription = null,
          tint = promiseFg,
          modifier = Modifier.size(18.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = item.promiseHeadline,
            style = MaterialTheme.typography.labelLarge,
            color = promiseFg,
            fontWeight = FontWeight.SemiBold,
          )
          if (vpn.paymentPromiseNote.isNotBlank()) {
            Text(
              text = vpn.paymentPromiseNote,
              style = MaterialTheme.typography.bodySmall,
              color = promiseFg,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
        IconButton(
          onClick = { onClearPromise(vpn) },
          modifier = Modifier.size(48.dp).testTag("vpn_clear_promise_${vpn.id}"),
        ) {
          Icon(
            imageVector = Icons.Filled.Close,
            contentDescription = "Quitar promesa de pago",
            tint = promiseFg,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }

    if (!isBatchMode) {
      if (vpn.archived) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Button(
            onClick = { onArchiveToggle(vpn, false) },
            modifier = Modifier.weight(1f).testTag("vpn_reactivate_button_${vpn.id}"),
            shape = VpnActionShape,
            contentPadding = VpnCompactButtonPadding,
          ) {
            Icon(
              imageVector = Icons.Filled.Unarchive,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Reactivar cliente", maxLines = 1)
          }
          IconButton(
            onClick = { onOpenHistory(vpn) },
            modifier = Modifier.testTag("vpn_history_button_${vpn.id}"),
          ) {
            Icon(
              imageVector = Icons.Filled.History,
              contentDescription = "Ver historial de pagos",
              tint = colorScheme.secondary,
            )
          }
          IconButton(
            onClick = { onDelete(vpn) },
            modifier = Modifier.testTag("vpn_delete_button_${vpn.id}"),
          ) {
            Icon(
              imageVector = Icons.Filled.DeleteOutline,
              contentDescription = "Eliminar definitivamente",
              tint = colorScheme.error,
            )
          }
        }
      } else {
        // Decluttered single primary action row + overflow menu for secondary actions
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Button(
            onClick = { onRenew30Days(vpn) },
            modifier = Modifier.weight(1.08f).height(34.dp).testTag("vpn_renew_button_${vpn.id}"),
            shape = RoundedCornerShape(50),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = ArgCelesteBright,
                contentColor = DarkTextOnCyan,
              ),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.Autorenew,
              contentDescription = null,
              modifier = Modifier.size(15.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              "Cobrar +${defaultVpnDays}d",
              style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.5.sp),
              maxLines = 1,
              fontWeight = FontWeight.Bold,
            )
          }

          MalvinasWhatsAppButton(
            text = "WhatsApp",
            leadingIcon = Icons.AutoMirrored.Filled.Send,
            onClick = { onSendWhatsApp(vpn) },
            shape = RoundedCornerShape(50),
            minHeight = 34.dp,
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
            modifier = Modifier.weight(0.95f).height(34.dp).testTag("vpn_whatsapp_button_${vpn.id}"),
          )

          IconButton(
            onClick = { onSendPaymentInfo(vpn) },
            modifier = Modifier.size(34.dp).testTag("vpn_payment_info_button_${vpn.id}"),
          ) {
            Icon(
              imageVector = Icons.Filled.AccountBalance,
              contentDescription = "Enviar datos de usuario y cobro (Alias / CBU)",
              tint = ArgCelesteBright,
              modifier = Modifier.size(19.dp),
            )
          }

          Box {
            IconButton(
              onClick = { showOverflowMenu = true },
              modifier = Modifier.size(34.dp).testTag("vpn_more_menu_${vpn.id}"),
            ) {
              Icon(
                imageVector = Icons.Filled.MoreVert,
                contentDescription = "Más acciones del cliente",
                tint = colorScheme.onSurfaceVariant,
                modifier = Modifier.size(19.dp),
              )
            }
            DropdownMenu(
              expanded = showOverflowMenu,
              onDismissRequest = { showOverflowMenu = false },
            ) {
              DropdownMenuItem(
                text = { Text(if (vpn.isPaid) "Marcar como pendiente" else "Marcar como pagado") },
                leadingIcon = {
                  Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = if (vpn.isPaid) colorScheme.error else colorScheme.tertiary,
                  )
                },
                onClick = {
                  showOverflowMenu = false
                  onTogglePaid(vpn, !vpn.isPaid)
                },
                modifier = Modifier.testTag("vpn_paid_toggle_${vpn.id}"),
              )
              DropdownMenuItem(
                text = { Text(if (item.hasActivePromise) "Cambiar fecha promesa" else "Promesa de pago") },
                leadingIcon = {
                  Icon(
                    imageVector = Icons.Filled.EventAvailable,
                    contentDescription = null,
                    tint = colorScheme.secondary,
                  )
                },
                onClick = {
                  showOverflowMenu = false
                  onOpenPromiseEditor(vpn)
                },
                modifier = Modifier.testTag("vpn_promise_button_${vpn.id}"),
              )
              DropdownMenuItem(
                text = { Text("Historial de pagos") },
                leadingIcon = {
                  Icon(
                    imageVector = Icons.Filled.History,
                    contentDescription = null,
                    tint = colorScheme.secondary,
                  )
                },
                onClick = {
                  showOverflowMenu = false
                  onOpenHistory(vpn)
                },
                modifier = Modifier.testTag("vpn_history_button_${vpn.id}"),
              )
              DropdownMenuItem(
                text = { Text("Comprobante de pago") },
                leadingIcon = {
                  Icon(
                    imageVector = Icons.Filled.ReceiptLong,
                    contentDescription = null,
                    tint = colorScheme.primary,
                  )
                },
                onClick = {
                  showOverflowMenu = false
                  onShowReceipt(vpn)
                },
                modifier = Modifier.testTag("vpn_receipt_button_${vpn.id}"),
              )
              DropdownMenuItem(
                text = { Text("Editar cliente") },
                leadingIcon = {
                  Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = null,
                    tint = colorScheme.onSurfaceVariant,
                  )
                },
                onClick = {
                  showOverflowMenu = false
                  onEdit(vpn)
                },
                modifier = Modifier.testTag("vpn_edit_button_${vpn.id}"),
              )
              HorizontalDivider()
              DropdownMenuItem(
                text = { Text("Archivar (dar de baja)") },
                leadingIcon = {
                  Icon(
                    imageVector = Icons.Filled.Archive,
                    contentDescription = null,
                    tint = colorScheme.onSurfaceVariant,
                  )
                },
                onClick = {
                  showOverflowMenu = false
                  onArchiveToggle(vpn, true)
                },
                modifier = Modifier.testTag("vpn_archive_button_${vpn.id}"),
              )
              DropdownMenuItem(
                text = { Text("Eliminar definitivamente", color = colorScheme.error) },
                leadingIcon = {
                  Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = null,
                    tint = colorScheme.error,
                  )
                },
                onClick = {
                  showOverflowMenu = false
                  onDelete(vpn)
                },
                modifier = Modifier.testTag("vpn_delete_button_${vpn.id}"),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun EmptyVpnCard(
  isPromisesFilter: Boolean = false,
  isArchivedFilter: Boolean = false,
  segmentLabel: String? = null,
  searchQuery: String = "",
  activeTag: String? = null,
  onClearSearch: () -> Unit = {},
) {
  val isFilteredEmpty = searchQuery.isNotBlank() || activeTag != null || segmentLabel != null
  Column(
    modifier =
      Modifier.fillMaxWidth()
        .clip(VpnCardShape)
        .background(MaterialTheme.colorScheme.surface)
        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, VpnCardShape)
        .padding(28.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Icon(
      imageVector =
        when {
          isFilteredEmpty -> Icons.Filled.SearchOff
          isArchivedFilter -> Icons.Filled.Archive
          isPromisesFilter -> Icons.Filled.EventAvailable
          else -> Icons.Filled.People
        },
      contentDescription = null,
      tint = MaterialTheme.colorScheme.primary,
      modifier = Modifier.size(36.dp),
    )
    Text(
      text =
        when {
          searchQuery.isNotBlank() -> "Sin resultados para \"$searchQuery\""
          activeTag != null -> "Sin clientes con la etiqueta \"$activeTag\""
          isArchivedFilter -> "Sin clientes archivados"
          segmentLabel != null -> "Sin clientes en \"$segmentLabel\""
          isPromisesFilter -> "Sin promesas de pago activas"
          else -> "Todavía no hay clientes cargados"
        },
      style = MaterialTheme.typography.titleMedium,
    )
    Text(
      text =
        when {
          isFilteredEmpty ->
            "Probá limpiando los filtros o buscando por otro nombre, @usuario, plan, etiqueta o teléfono."
          isArchivedFilter ->
            "Cuando un cliente se da de baja, podés archivarlo desde el menú ⋮ para conservar su historial sin ensuciar tus alertas."
          isPromisesFilter ->
            "Abrí el menú ⋮ de cualquier cliente y tocá 'Promesa de pago' para agendar la fecha prometida."
          else ->
            "Tocá + Cliente para registrar clientes Individuales ($8.000) o del Grupo ($4.000) con aviso 1 día antes."
        },
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    if (isFilteredEmpty) {
      Spacer(modifier = Modifier.height(4.dp))
      TextButton(
        onClick = onClearSearch,
        modifier = Modifier.testTag("vpn_empty_clear_search_button"),
      ) {
        Text("Limpiar búsqueda y filtros")
      }
    }
  }
}
