package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.FinancialTransaction
import com.example.data.model.TransactionType
import com.example.data.model.VpnAccount
import com.example.util.Formatters

/**
 * Finds all income transactions associated with [vpn], preferring explicit [linkedClientId]
 * and falling back to legacy income titles containing "@username" when no link ID is stored.
 */
fun filterClientPaymentHistory(
  vpn: VpnAccount,
  allTransactions: List<FinancialTransaction>,
): List<FinancialTransaction> {
  val usernameHandle = vpn.vpnUsername.trim().takeIf { it.isNotBlank() }?.let { "@$it" }
  return allTransactions
    .asSequence()
    .filter { tx -> tx.type == TransactionType.INCOME.id }
    .filter { tx ->
      when {
        vpn.id.isNotBlank() && tx.linkedClientId == vpn.id -> true
        tx.linkedClientId.isBlank() &&
          usernameHandle != null &&
          tx.title.contains(usernameHandle, ignoreCase = true) -> true
        else -> false
      }
    }
    .sortedByDescending { it.dateMillis }
    .toList()
}

private val HistoryItemShape = RoundedCornerShape(12.dp)
private val HistoryMetricShape = RoundedCornerShape(12.dp)

@Composable
fun ClientPaymentHistoryDialog(
  vpn: VpnAccount,
  allTransactions: List<FinancialTransaction>,
  onOpenReceipt: (FinancialTransaction) -> Unit,
  onDismiss: () -> Unit,
) {
  val history =
    remember(vpn.id, vpn.vpnUsername, allTransactions) {
      filterClientPaymentHistory(vpn, allTransactions)
    }
  val totalPaid = remember(history) { history.sumOf { it.amount } }
  val lastPaymentDate =
    remember(history) {
      history.firstOrNull()?.dateMillis?.takeIf { it > 0L }?.let { Formatters.formatDate(it) } ?: "—"
    }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Card(
      modifier =
        Modifier.fillMaxWidth()
          .padding(horizontal = 18.dp, vertical = 24.dp)
          .widthIn(max = 500.dp)
          .testTag("client_payment_history_dialog"),
      shape = MaterialTheme.shapes.large,
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        AlbicelesteRibbonStripe(height = 5.dp, showSunBadge = true)
        Column(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Surface(
              shape = CircleShape,
              color = MaterialTheme.colorScheme.primaryContainer,
              modifier = Modifier.size(42.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Filled.History,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onPrimaryContainer,
                  modifier = Modifier.size(22.dp),
                )
              }
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Historial de pagos",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text =
                  buildString {
                    append(vpn.clientName)
                    if (vpn.vpnUsername.isNotBlank()) {
                      append(" · @")
                      append(vpn.vpnUsername)
                    }
                  },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            IconButton(
              onClick = onDismiss,
              modifier = Modifier.testTag("client_history_close_icon"),
            ) {
              Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Cerrar historial",
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            HistorySummaryMetric(
              label = "Pagos",
              value = "${history.size}",
              modifier = Modifier.weight(0.75f),
            )
            HistorySummaryMetric(
              label = "Total abonado",
              value = Formatters.formatCurrency(totalPaid),
              highlight = true,
              modifier = Modifier.weight(1.25f),
            )
            HistorySummaryMetric(
              label = "Último pago",
              value = lastPaymentDate,
              modifier = Modifier.weight(1f),
            )
          }

          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

          if (history.isEmpty()) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp, horizontal = 8.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.ReceiptLong,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(34.dp),
              )
              Text(
                text = "Sin pagos registrados todavía",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
              )
              Text(
                text =
                  "Cada vez que renueves a este cliente con \"Cobrar\" (con registro automático de ingresos activo), el pago quedará guardado en este historial.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
              )
            }
          } else {
            LazyColumn(
              modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              items(
                items = history,
                key = { it.id.ifBlank { "${it.dateMillis}_${it.amount}_${it.title}" } },
              ) { tx ->
                ClientPaymentHistoryRow(
                  tx = tx,
                  onOpenReceipt = { onOpenReceipt(tx) },
                )
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
          ) {
            TextButton(
              onClick = onDismiss,
              modifier = Modifier.testTag("client_history_close_button"),
            ) {
              Text("Cerrar")
            }
          }
        }
      }
    }
  }
}

@Composable
private fun HistorySummaryMetric(
  label: String,
  value: String,
  highlight: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val bg =
    if (highlight) MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f)
    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
  val fg =
    if (highlight) MaterialTheme.colorScheme.onTertiaryContainer
    else MaterialTheme.colorScheme.onSurface
  Column(
    modifier =
      modifier
        .clip(HistoryMetricShape)
        .background(bg)
        .padding(horizontal = 10.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(2.dp),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.titleSmall,
      fontWeight = FontWeight.Bold,
      color = fg,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun ClientPaymentHistoryRow(
  tx: FinancialTransaction,
  onOpenReceipt: () -> Unit,
) {
  val dateText =
    remember(tx.dateMillis) {
      if (tx.dateMillis > 0L) Formatters.formatDate(tx.dateMillis) else tx.monthKey
    }
  val amountText = remember(tx.amount) { Formatters.formatCurrency(tx.amount) }

  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clip(HistoryItemShape)
        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, HistoryItemShape)
        .padding(horizontal = 12.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(
        text = amountText,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.tertiary,
      )
      Text(
        text = dateText,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      val subtitle = tx.notes.ifBlank { tx.category.ifBlank { tx.title } }
      if (subtitle.isNotBlank()) {
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    FilledTonalButton(
      onClick = onOpenReceipt,
      contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
      shape = RoundedCornerShape(10.dp),
      modifier = Modifier.testTag("history_receipt_button_${tx.id}"),
    ) {
      Icon(
        imageVector = Icons.Filled.ReceiptLong,
        contentDescription = null,
        modifier = Modifier.size(16.dp),
      )
      Spacer(modifier = Modifier.width(4.dp))
      Text("Recibo", maxLines = 1)
    }
  }
}
