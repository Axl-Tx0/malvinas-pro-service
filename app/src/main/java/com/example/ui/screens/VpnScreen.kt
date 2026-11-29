package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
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
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.filled.ViewHeadline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.VpnAccount
import com.example.ui.viewmodel.DashboardData
import com.example.util.Formatters
import kotlin.math.abs

private enum class VpnFilter(val label: String) {
  ALL("Todos"),
  PROMISES("Promesas"),
  SOON("Por vencer"),
  EXPIRED("Vencidos"),
  PAID("Pagados"),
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

private val VpnCardShape = RoundedCornerShape(16.dp)
private val VpnSearchShape = RoundedCornerShape(14.dp)
private val VpnActionShape = RoundedCornerShape(10.dp)
private val VpnBadgeShape = RoundedCornerShape(8.dp)
private val VpnTagShape = RoundedCornerShape(999.dp)
private val VpnCompactButtonPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
private val VpnToolbarButtonPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)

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
  modifier: Modifier = Modifier,
) {
  var selectedFilter by rememberSaveable { mutableStateOf(VpnFilter.ALL) }
  var selectedSort by rememberSaveable { mutableStateOf(VpnSortOrder.EXPIRATION) }
  var isCompactMode by rememberSaveable { mutableStateOf(false) }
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

        val hasActivePromise = !vpn.isPaid && vpn.paymentPromiseMillis > 0L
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
          isUrgentBorder = !vpn.isPaid && daysLeft <= 1,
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

  val availableTags =
    remember(indexedVpns) {
      indexedVpns
        .mapNotNull { it.statusTag.takeIf { tag -> tag.isNotBlank() } }
        .distinctBy { it.lowercase() }
        .sortedBy { it.lowercase() }
    }
  val activeTag = selectedTag?.takeIf { sel -> availableTags.any { it.equals(sel, ignoreCase = true) } }

  val urgentVpns =
    remember(indexedVpns) {
      indexedVpns.filter { item -> !item.vpn.isPaid && item.daysLeft <= 1 }
    }
  val urgentPromises =
    remember(indexedVpns) {
      indexedVpns
        .filter { item -> item.promiseIsUrgent }
        .sortedBy { it.vpn.paymentPromiseMillis }
    }

  val isSearching = searchQuery.isNotBlank()
  val filteredVpns =
    remember(indexedVpns, selectedFilter, activeTag, searchQuery, selectedSort) {
      val filtered =
        indexedVpns.filter { item ->
          val matchesTab =
            when (selectedFilter) {
              VpnFilter.ALL -> true
              VpnFilter.PROMISES -> item.hasActivePromise
              VpnFilter.SOON -> !item.vpn.isPaid && item.daysLeft in 0..3
              VpnFilter.EXPIRED -> !item.vpn.isPaid && item.daysLeft < 0
              VpnFilter.PAID -> item.vpn.isPaid
            }
          val matchesTag =
            activeTag == null || item.statusTag.equals(activeTag, ignoreCase = true)
          matchesTab &&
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

  Column(modifier = modifier.fillMaxSize()) {
    // Pinned search bar + compact sort/view/CSV toolbar outside LazyColumn so scrolling stays silky smooth.
    Column(
      modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 6.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      OutlinedTextField(
        value = searchQuery,
        onValueChange = { if (it.length <= 80) searchQuery = it },
        modifier = Modifier.fillMaxWidth().testTag("vpn_search_input"),
        placeholder = { Text("Buscar por nombre, @usuario, plan, etiqueta o tel.") },
        leadingIcon = {
          Icon(
            imageVector = Icons.Filled.Search,
            contentDescription = "Buscar cliente",
            tint = MaterialTheme.colorScheme.primary,
          )
        },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(
              onClick = { searchQuery = "" },
              modifier = Modifier.testTag("vpn_search_clear_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Limpiar búsqueda",
              )
            }
          }
        },
        singleLine = true,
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
            modifier = Modifier.fillMaxWidth().testTag("vpn_sort_button"),
            shape = VpnActionShape,
            contentPadding = VpnToolbarButtonPadding,
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.Sort,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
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
            modifier = Modifier.testTag("vpn_view_mode_toggle"),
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
              modifier = Modifier.size(16.dp),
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
            modifier = Modifier.testTag("vpn_view_mode_toggle"),
            shape = VpnActionShape,
            contentPadding = VpnToolbarButtonPadding,
          ) {
            Icon(
              imageVector = Icons.Filled.ViewAgenda,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("Completa", style = MaterialTheme.typography.labelMedium, maxLines = 1)
          }
        }

        Box {
          OutlinedButton(
            onClick = { showCsvMenu = true },
            modifier = Modifier.testTag("vpn_csv_menu_button"),
            shape = VpnActionShape,
            contentPadding = VpnToolbarButtonPadding,
          ) {
            Icon(
              imageVector = Icons.Filled.ImportExport,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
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

      if (isSearching || activeTag != null) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text =
              if (filteredVpns.size == 1) "1 cliente encontrado"
              else "${filteredVpns.size} clientes encontrados de ${indexedVpns.size}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Medium,
          )
          val activeBadges =
            listOfNotNull(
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
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
      verticalArrangement = Arrangement.spacedBy(if (isCompactMode) 8.dp else 10.dp),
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
            colors =
              CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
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
                  text = "${urgentPromises.size} promesa(s) de pago para cobrar hoy",
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                Text(
                  text = "${nextPromise.vpn.clientName} (${nextPromise.formattedAmount}) · $timingLabel",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
              }
              Button(
                onClick = { onSendWhatsApp(nextPromise.vpn) },
                colors =
                  ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary,
                  ),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.Send,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Cobrar")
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
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            FilledTonalButton(
              onClick = onOpenGroupBroadcast,
              modifier = Modifier.testTag("vpn_open_group_broadcast_button"),
              shape = RoundedCornerShape(12.dp),
              contentPadding = VpnCompactButtonPadding,
              colors =
                ButtonDefaults.filledTonalButtonColors(
                  containerColor = MaterialTheme.colorScheme.secondaryContainer,
                  contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                ),
            ) {
              Icon(
                imageVector = Icons.Filled.Groups,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "Grupo",
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
              )
            }

            FilledTonalButton(
              onClick = onOpenReferrals,
              modifier = Modifier.testTag("vpn_open_referrals_button"),
              shape = RoundedCornerShape(12.dp),
              contentPadding = VpnCompactButtonPadding,
              colors =
                ButtonDefaults.filledTonalButtonColors(
                  containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                  contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                ),
            ) {
              Icon(
                imageVector = Icons.Filled.EmojiEvents,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text =
                  if (data.summary.vpnReferredCount > 0) "Referidos (${data.summary.vpnReferredCount})"
                  else "Referidos",
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
              )
            }

            if (data.summary.vpnUnpaidCount > 0) {
              FilledTonalButton(
                onClick = onOpenQuickCollection,
                modifier = Modifier.testTag("vpn_open_quick_collection_button"),
                shape = RoundedCornerShape(12.dp),
                contentPadding = VpnCompactButtonPadding,
                colors =
                  ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                  ),
              ) {
                Icon(
                  imageVector = Icons.Filled.RocketLaunch,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "Cobranza (${data.summary.vpnUnpaidCount})",
                  fontWeight = FontWeight.SemiBold,
                  maxLines = 1,
                )
              }
            }
          }
        }
      }

      item(key = "filter_chips", contentType = "filters") {
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          VpnFilter.entries.forEach { filter ->
            val label =
              if (filter == VpnFilter.PROMISES && data.summary.vpnPromiseCount > 0) {
                "${filter.label} (${data.summary.vpnPromiseCount})"
              } else {
                filter.label
              }
            FilterChip(
              selected = selectedFilter == filter,
              onClick = { selectedFilter = filter },
              label = { Text(label) },
              modifier = Modifier.testTag("vpn_filter_${filter.name.lowercase()}"),
            )
          }
        }
      }

      if (availableTags.isNotEmpty()) {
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
            profileLabel = data.activeProfile.label,
            isPromisesFilter = selectedFilter == VpnFilter.PROMISES,
            searchQuery = searchQuery,
            activeTag = activeTag,
            onClearSearch = {
              searchQuery = ""
              selectedFilter = VpnFilter.ALL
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
          VpnAccountCard(
            item = item,
            defaultVpnDays = defaultVpnDays,
            isCompactMode = isCompactMode,
            isExpanded = isExpanded,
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
            onDelete = onDeleteVpn,
          )
        }
      }
    }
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
private fun VpnAccountCard(
  item: VpnCardUiModel,
  defaultVpnDays: Int,
  isCompactMode: Boolean,
  isExpanded: Boolean,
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
  onDelete: (VpnAccount) -> Unit,
) {
  val vpn = item.vpn
  val colorScheme = MaterialTheme.colorScheme
  val statusBg =
    when (item.statusTone) {
      VpnStatusTone.PAID_OK -> colorScheme.tertiaryContainer
      VpnStatusTone.EXPIRED_OR_TODAY -> colorScheme.errorContainer
      VpnStatusTone.TOMORROW -> colorScheme.secondaryContainer
      VpnStatusTone.UPCOMING -> colorScheme.primaryContainer
    }
  val statusFg =
    when (item.statusTone) {
      VpnStatusTone.PAID_OK -> colorScheme.onTertiaryContainer
      VpnStatusTone.EXPIRED_OR_TODAY -> colorScheme.onErrorContainer
      VpnStatusTone.TOMORROW -> colorScheme.onSecondaryContainer
      VpnStatusTone.UPCOMING -> colorScheme.onPrimaryContainer
    }
  val borderColor =
    if (item.isUrgentBorder) {
      colorScheme.secondary.copy(alpha = 0.7f)
    } else {
      colorScheme.outlineVariant
    }

  if (isCompactMode && !isExpanded) {
    // Ultra-lightweight expandable compact row for scanning large client rosters rapidly
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .clip(VpnCardShape)
          .background(colorScheme.surface)
          .border(1.dp, borderColor, VpnCardShape)
          .clickable(onClick = onToggleExpand)
          .padding(horizontal = 12.dp, vertical = 10.dp)
          .testTag("vpn_compact_card_${vpn.id}"),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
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
        Icon(
          imageVector = Icons.Filled.ExpandMore,
          contentDescription = "Expandir acciones del cliente",
          tint = colorScheme.onSurfaceVariant,
          modifier = Modifier.size(20.dp),
        )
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

  // Lightweight direct container (background + border) avoids heavy nested M3 Surface/elevation
  // wrappers per item during fast LazyColumn flings.
  Column(
    modifier =
      Modifier.fillMaxWidth()
        .clip(VpnCardShape)
        .background(colorScheme.surface)
        .border(1.dp, borderColor, VpnCardShape)
        .padding(14.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .let { base ->
            if (isCompactMode) base.clickable(onClick = onToggleExpand) else base
          },
      verticalAlignment = Alignment.Top,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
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
            text = "A cobrar",
            style = MaterialTheme.typography.labelSmall,
            color = colorScheme.onSurfaceVariant,
          )
        }
        if (isCompactMode) {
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
            .padding(horizontal = 10.dp, vertical = 5.dp),
      ) {
        Text(
          text = item.statusLabel,
          style = MaterialTheme.typography.labelLarge,
          color = statusFg,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Row(verticalAlignment = Alignment.CenterVertically) {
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
          modifier = Modifier.size(36.dp).testTag("vpn_clear_promise_${vpn.id}"),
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

    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      OutlinedButton(
        onClick = { onTogglePaid(vpn, !vpn.isPaid) },
        modifier = Modifier.weight(1f).testTag("vpn_paid_toggle_${vpn.id}"),
        shape = VpnActionShape,
        contentPadding = VpnCompactButtonPadding,
        colors =
          if (vpn.isPaid) {
            ButtonDefaults.outlinedButtonColors(contentColor = colorScheme.tertiary)
          } else {
            ButtonDefaults.outlinedButtonColors(contentColor = colorScheme.error)
          },
      ) {
        Icon(
          imageVector = Icons.Filled.CheckCircle,
          contentDescription = null,
          modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(if (vpn.isPaid) "Pagado" else "Pendiente", maxLines = 1)
      }

      Button(
        onClick = { onRenew30Days(vpn) },
        modifier = Modifier.weight(1.15f).testTag("vpn_renew_button_${vpn.id}"),
        shape = VpnActionShape,
        contentPadding = VpnCompactButtonPadding,
      ) {
        Icon(
          imageVector = Icons.Filled.Autorenew,
          contentDescription = null,
          modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text("Cobrar +${defaultVpnDays}d", maxLines = 1)
      }

      IconButton(
        onClick = { onShowReceipt(vpn) },
        modifier = Modifier.testTag("vpn_receipt_button_${vpn.id}"),
      ) {
        Icon(
          imageVector = Icons.Filled.ReceiptLong,
          contentDescription = "Enviar comprobante de pago",
          tint = if (vpn.isPaid) colorScheme.tertiary else colorScheme.primary,
        )
      }
      IconButton(onClick = { onEdit(vpn) }) {
        Icon(
          imageVector = Icons.Filled.Edit,
          contentDescription = "Editar cliente",
          tint = colorScheme.onSurfaceVariant,
        )
      }
      IconButton(onClick = { onDelete(vpn) }) {
        Icon(
          imageVector = Icons.Filled.DeleteOutline,
          contentDescription = "Eliminar cliente",
          tint = colorScheme.error,
        )
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      FilledTonalButton(
        onClick = { onOpenPromiseEditor(vpn) },
        modifier = Modifier.weight(0.95f).testTag("vpn_promise_button_${vpn.id}"),
        shape = VpnActionShape,
        contentPadding = VpnCompactButtonPadding,
        colors =
          ButtonDefaults.filledTonalButtonColors(
            containerColor = colorScheme.secondaryContainer,
            contentColor = colorScheme.onSecondaryContainer,
          ),
      ) {
        Icon(
          imageVector = Icons.Filled.EventAvailable,
          contentDescription = null,
          modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(if (item.hasActivePromise) "Cambiar fecha" else "Promesa", maxLines = 1)
      }

      FilledTonalButton(
        onClick = { onSendWhatsApp(vpn) },
        modifier = Modifier.weight(1.05f).testTag("vpn_whatsapp_button_${vpn.id}"),
        shape = VpnActionShape,
        contentPadding = VpnCompactButtonPadding,
        colors =
          ButtonDefaults.filledTonalButtonColors(
            containerColor = colorScheme.tertiaryContainer,
            contentColor = colorScheme.onTertiaryContainer,
          ),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.Send,
          contentDescription = null,
          modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = "WhatsApp",
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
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
        onClick = { onSendPaymentInfo(vpn) },
        modifier = Modifier.testTag("vpn_payment_info_button_${vpn.id}"),
      ) {
        Icon(
          imageVector = Icons.Filled.AccountBalance,
          contentDescription = "Enviar datos de usuario y cobro (Alias / CBU)",
          tint = colorScheme.primary,
        )
      }
    }
  }
}

@Composable
private fun EmptyVpnCard(
  profileLabel: String,
  isPromisesFilter: Boolean = false,
  searchQuery: String = "",
  activeTag: String? = null,
  onClearSearch: () -> Unit = {},
) {
  val isFilteredEmpty = searchQuery.isNotBlank() || activeTag != null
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
          isPromisesFilter -> "Sin promesas de pago en $profileLabel"
          else -> "Sin clientes en $profileLabel"
        },
      style = MaterialTheme.typography.titleMedium,
    )
    Text(
      text =
        when {
          isFilteredEmpty ->
            "Probá buscando por otro nombre, @usuario, plan, etiqueta o últimos dígitos del teléfono."
          isPromisesFilter ->
            "Tocá 'Promesa' en cualquier cliente para agendar la fecha en que te prometió pagar y recibir el aviso ese día."
          else ->
            "Tocá + Cliente para registrar vencimientos, el monto a cobrar, promesas de pago y tu aviso 1 día antes."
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
