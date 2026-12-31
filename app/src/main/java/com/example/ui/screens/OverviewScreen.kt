package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.FinancialTransaction
import com.example.data.model.TransactionType
import com.example.ui.components.MalvinasCard
import com.example.ui.components.MalvinasGoldPillChip
import com.example.ui.components.MalvinasQuickActionBanner
import com.example.ui.components.MalvinasStyles
import com.example.ui.components.MalvinasSubtleDivider
import com.example.ui.theme.ArgCelesteBright
import com.example.ui.theme.ArgNightBg
import com.example.ui.theme.ArgNightBorder
import com.example.ui.theme.ArgNightOutlineVariant
import com.example.ui.theme.ArgNightSurface
import com.example.ui.theme.ArgSolCardTint
import com.example.ui.theme.ArgSolGold
import com.example.ui.theme.CoralContainerDark
import com.example.ui.theme.CoralExpense
import com.example.ui.theme.DarkTextPrimary
import com.example.ui.theme.DarkTextSecondary
import com.example.ui.theme.EmeraldContainerDark
import com.example.ui.theme.EmeraldIncome
import com.example.ui.viewmodel.DashboardData
import com.example.util.Formatters

private enum class TxFilter(val label: String) {
  ALL("Todos"),
  INCOME("Ingresos"),
  EXPENSE("Gastos"),
}

@Composable
fun OverviewScreen(
  data: DashboardData,
  onEditTransaction: (FinancialTransaction) -> Unit,
  onDeleteTransaction: (FinancialTransaction) -> Unit,
  onOpenVpnTab: () -> Unit,
  onOpenResellersTab: () -> Unit,
  onOpenFinancialSummary: () -> Unit,
  onOpenPaymentDetails: () -> Unit = {},
  onOpenRecurringExpenses: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  var selectedFilter by remember { mutableStateOf(TxFilter.ALL) }
  var searchQuery by rememberSaveable { mutableStateOf("") }
  val focusManager = LocalFocusManager.current

  val filteredTransactions =
    remember(data.transactions, selectedFilter, searchQuery) {
      val byType =
        when (selectedFilter) {
          TxFilter.ALL -> data.transactions
          TxFilter.INCOME -> data.transactions.filter { it.type == TransactionType.INCOME.id }
          TxFilter.EXPENSE -> data.transactions.filter { it.type == TransactionType.EXPENSE.id }
        }
      val normQuery = Formatters.normalizeForSearch(searchQuery)
      if (normQuery.isBlank()) {
        byType
      } else {
        byType.filter { tx ->
          Formatters.normalizeForSearch(tx.title).contains(normQuery) ||
            Formatters.normalizeForSearch(tx.category).contains(normQuery) ||
            Formatters.normalizeForSearch(tx.notes).contains(normQuery)
        }
      }
    }

  LazyColumn(
    modifier = modifier.fillMaxSize().background(ArgNightBg),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 96.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      NetBalanceHeroCard(
        data = data,
        onOpenFinancialSummary = onOpenFinancialSummary,
      )
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        MetricQuickCard(
          title = "Clientes pendientes",
          value = Formatters.formatCurrency(data.summary.vpnPendingAmount),
          subtitle = "${data.summary.vpnUnpaidCount} sin pagar · ${data.summary.vpnPaidCount} al día",
          icon = Icons.Filled.People,
          accentColor = ArgSolGold,
          onClick = onOpenVpnTab,
          modifier = Modifier.weight(1f).testTag("summary_vpn_pending_card"),
        )
        MetricQuickCard(
          title = "Clientes por vencer",
          value = "${data.summary.vpnDueSoonCount}",
          subtitle =
            if (data.summary.vpnDueSoonCount > 0) {
              "Vencen ya: ${Formatters.formatCurrency(data.summary.vpnDueSoonAmount)}"
            } else {
              "Sin vencimientos urgentes"
            },
          icon = Icons.Filled.NotificationsActive,
          accentColor = if (data.summary.vpnDueSoonCount > 0) CoralExpense else ArgCelesteBright,
          onClick = onOpenVpnTab,
          modifier = Modifier.weight(1f).testTag("summary_vpn_alert_card"),
        )
      }
    }

    if (data.summary.vpnIndividualCount + data.summary.vpnGroupCount > 0) {
      item(key = "segment_projection_card") {
        val totalProjected =
          data.summary.vpnIndividualMonthlyProjection + data.summary.vpnGroupMonthlyProjection
        MalvinasCard(
          modifier =
            Modifier.clickable(onClick = onOpenVpnTab)
              .testTag("overview_segment_projection_card"),
          contentPadding = PaddingValues(14.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Proyección mensual de clientes",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = DarkTextPrimary,
            )
            Text(
              text = Formatters.formatCurrency(totalProjected),
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = ArgCelesteBright,
            )
          }
          Spacer(modifier = Modifier.height(10.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Surface(
              modifier = Modifier.weight(1f),
              shape = RoundedCornerShape(12.dp),
              color = Color(0xFF0A243F),
              border = BorderStroke(1.dp, ArgNightOutlineVariant),
            ) {
              Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = null,
                    tint = ArgCelesteBright,
                    modifier = Modifier.size(16.dp),
                  )
                  Text(
                    text = "Individual (${data.summary.vpnIndividualCount})",
                    style = MaterialTheme.typography.labelMedium,
                    color = DarkTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                Text(
                  text = Formatters.formatCurrency(data.summary.vpnIndividualMonthlyProjection),
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = DarkTextPrimary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
            Surface(
              modifier = Modifier.weight(1f),
              shape = RoundedCornerShape(12.dp),
              color = ArgSolCardTint,
              border = BorderStroke(1.dp, ArgSolGold.copy(alpha = 0.25f)),
            ) {
              Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.Groups,
                    contentDescription = null,
                    tint = ArgSolGold,
                    modifier = Modifier.size(16.dp),
                  )
                  Text(
                    text = "Grupo (${data.summary.vpnGroupCount})",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFFFE599),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                Text(
                  text = Formatters.formatCurrency(data.summary.vpnGroupMonthlyProjection),
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFFFFF4CC),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      }
    }

    item {
      val resellerAlertSuffix =
        if (data.summary.resellerDueSoonCount > 0) {
          " · ${data.summary.resellerDueSoonCount} por vencer"
        } else {
          ""
        }
      val resellerAccent =
        if (data.summary.resellerDueSoonCount > 0) CoralExpense else ArgCelesteBright
      MalvinasCard(
        modifier =
          Modifier.fillMaxWidth()
            .clickable(onClick = onOpenResellersTab)
            .testTag("summary_resellers_card"),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 13.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.Storefront,
            contentDescription = null,
            tint = resellerAccent,
            modifier = Modifier.size(26.dp),
          )
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Revendedores y créditos (30 días)",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.SemiBold,
              color = DarkTextPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text =
                "${data.summary.resellerCount} revendedor(es) · ${data.summary.totalResellerCredits} créditos$resellerAlertSuffix",
              style = MaterialTheme.typography.bodySmall,
              color = DarkTextSecondary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          Box(
            modifier = Modifier.width(1.dp).height(34.dp).background(ArgNightOutlineVariant)
          )
          Text(
            text = Formatters.formatCurrency(data.summary.totalResellerAmount),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = DarkTextPrimary,
            maxLines = 1,
          )
        }
      }
    }

    if (data.summary.pendingRecurringExpensesCount > 0) {
      item(key = "pending_recurring_banner") {
        MalvinasCard(
          modifier = Modifier.testTag("overview_pending_recurring_card"),
          containerColor = CoralContainerDark,
          borderColor = CoralExpense.copy(alpha = 0.65f),
          contentPadding = PaddingValues(14.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.Repeat,
              contentDescription = null,
              tint = CoralExpense,
              modifier = Modifier.size(22.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "${data.summary.pendingRecurringExpensesCount} gasto(s) fijo(s) sin cargar",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFFD6DC),
              )
              Text(
                text =
                  "Total: ${Formatters.formatCurrency(data.summary.pendingRecurringExpensesAmount)} en ${Formatters.formatMonthTitle(data.selectedMonthKey)}",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFFFC1CC),
              )
            }
            Button(
              onClick = onOpenRecurringExpenses,
              shape = RoundedCornerShape(12.dp),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = CoralExpense,
                  contentColor = Color.White,
                ),
              modifier = Modifier.testTag("overview_register_recurring_button"),
            ) {
              Text("Registrar", fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    }

    item {
      MalvinasQuickActionBanner(
        icon = Icons.Filled.AccountBalance,
        text =
          if (data.settings.paymentAlias.isNotBlank()) {
            "Datos de cobro · Alias: ${data.settings.paymentAlias}"
          } else if (data.settings.hasPaymentInfo) {
            "Datos de cobro listos para enviar"
          } else {
            "Configurar datos de cobro (Alias / CBU / MP)"
          },
        trailingIcon = Icons.Filled.ContentCopy,
        onClick = onOpenPaymentDetails,
        modifier = Modifier.testTag("overview_payment_details_button"),
      )
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "Movimientos del mes",
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.Bold,
          color = DarkTextPrimary,
        )
        Text(
          text = "${filteredTransactions.size} registros",
          style = MaterialTheme.typography.bodySmall,
          color = DarkTextSecondary,
        )
      }
    }

    item {
      OutlinedTextField(
        value = searchQuery,
        onValueChange = { if (it.length <= 80) searchQuery = it },
        modifier = Modifier.fillMaxWidth().testTag("overview_search_input"),
        placeholder = { Text("Buscar movimiento por concepto o categoría...") },
        leadingIcon = {
          Icon(
            imageVector = Icons.Filled.Search,
            contentDescription = "Buscar movimiento",
            tint = ArgCelesteBright,
          )
        },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(
              onClick = { searchQuery = "" },
              modifier = Modifier.testTag("overview_search_clear_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Limpiar búsqueda",
                tint = DarkTextSecondary,
              )
            }
          }
        },
        singleLine = true,
        shape = MalvinasStyles.FieldShape,
        colors = MalvinasStyles.textFieldColors(),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
      )
    }

    item {
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TxFilter.entries.forEach { filter ->
          MalvinasGoldPillChip(
            label = filter.label,
            selected = selectedFilter == filter,
            onClick = { selectedFilter = filter },
          )
        }
      }
    }

    if (filteredTransactions.isEmpty()) {
      item(key = "empty_ledger", contentType = "empty") {
        EmptyLedgerCard(
          title =
            if (searchQuery.isNotBlank()) "Sin resultados para \"$searchQuery\""
            else "Sin movimientos en ${Formatters.formatMonthTitle(data.selectedMonthKey)}",
          subtitle =
            if (searchQuery.isNotBlank()) "Probá con otro concepto o limpiá la búsqueda."
            else "Tocá el botón + Movimiento para anotar tus ingresos o gastos del mes.",
        )
      }
    } else {
      items(
        items = filteredTransactions,
        key = { it.id },
        contentType = { "tx_row" },
      ) { tx ->
        TransactionRowCard(
          tx = tx,
          onEdit = { onEditTransaction(tx) },
          onDelete = { onDeleteTransaction(tx) },
        )
      }
    }
  }
}

@Composable
private fun NetBalanceHeroCard(
  data: DashboardData,
  onOpenFinancialSummary: () -> Unit,
) {
  MalvinasCard(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(20.dp),
    borderColor = ArgNightBorder,
    contentPadding = PaddingValues(16.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "Balance neto del mes",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Medium,
          color = DarkTextSecondary,
        )
        Text(
          text = Formatters.formatCurrency(data.summary.netBalance),
          style = MaterialTheme.typography.displaySmall,
          fontWeight = FontWeight.Bold,
          color = if (data.summary.netBalance >= 0) DarkTextPrimary else CoralExpense,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Surface(
        shape = CircleShape,
        color = Color(0xFF0A243F),
        border = BorderStroke(1.dp, ArgSolGold.copy(alpha = 0.28f)),
        modifier = Modifier.size(52.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Filled.AccountBalanceWallet,
            contentDescription = null,
            tint = ArgSolGold,
            modifier = Modifier.size(26.dp),
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    val totalFlow = data.summary.totalIncome + data.summary.totalExpenses
    val incomeRatio =
      if (totalFlow > 0.0) (data.summary.totalIncome / totalFlow).toFloat().coerceIn(0f, 1f)
      else 0.5f

    Canvas(
      modifier =
        Modifier.fillMaxWidth()
          .height(10.dp)
          .clip(RoundedCornerShape(6.dp))
    ) {
      drawRoundRect(
        color = CoralExpense.copy(alpha = if (totalFlow > 0.0) 0.95f else 0.22f),
        size = size,
        cornerRadius = CornerRadius(12f, 12f),
      )
      if (totalFlow > 0.0 && incomeRatio > 0f) {
        drawRoundRect(
          color = EmeraldIncome,
          size = Size(width = size.width * incomeRatio, height = size.height),
          cornerRadius = CornerRadius(12f, 12f),
        )
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        modifier = Modifier.weight(1f),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Filled.ArrowUpward,
          contentDescription = null,
          tint = EmeraldIncome,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Column {
          Text(
            text = "Ingresos",
            style = MaterialTheme.typography.labelMedium,
            color = DarkTextSecondary,
          )
          Text(
            text = Formatters.formatCurrency(data.summary.totalIncome),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = EmeraldIncome,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      Box(modifier = Modifier.width(1.dp).height(34.dp).background(ArgNightOutlineVariant))

      Spacer(modifier = Modifier.width(12.dp))

      Row(
        modifier = Modifier.weight(1f),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Filled.ArrowDownward,
          contentDescription = null,
          tint = CoralExpense,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Column {
          Text(
            text = "Gastos",
            style = MaterialTheme.typography.labelMedium,
            color = DarkTextSecondary,
          )
          Text(
            text = Formatters.formatCurrency(data.summary.totalExpenses),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = CoralExpense,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(6.dp))

    TextButton(
      onClick = onOpenFinancialSummary,
      modifier = Modifier.align(Alignment.End).testTag("overview_open_chart_button"),
      contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
    ) {
      Icon(
        imageVector = Icons.Filled.BarChart,
        contentDescription = null,
        tint = ArgCelesteBright,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = "Ver gráfico mensual",
        color = ArgCelesteBright,
        fontWeight = FontWeight.SemiBold,
      )
    }
  }
}

@Composable
private fun MetricQuickCard(
  title: String,
  value: String,
  subtitle: String,
  icon: ImageVector,
  accentColor: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  MalvinasCard(
    modifier = modifier.clip(MalvinasStyles.CardShape).clickable(onClick = onClick),
    contentPadding = PaddingValues(14.dp),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = accentColor,
        modifier = Modifier.size(18.dp),
      )
      Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = DarkTextPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = value,
      style = MaterialTheme.typography.headlineSmall,
      fontWeight = FontWeight.Bold,
      color = DarkTextPrimary,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    Spacer(modifier = Modifier.height(2.dp))
    Text(
      text = subtitle,
      style = MaterialTheme.typography.bodySmall,
      color = DarkTextSecondary,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun TransactionRowCard(
  tx: FinancialTransaction,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
) {
  val isIncome = tx.type == TransactionType.INCOME.id
  val accentColor = if (isIncome) EmeraldIncome else CoralExpense
  val bgColor = if (isIncome) EmeraldContainerDark else CoralContainerDark
  var showMenu by remember { mutableStateOf(false) }

  MalvinasCard(
    shape = RoundedCornerShape(16.dp),
    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f)),
        modifier = Modifier.size(44.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = if (isIncome) Icons.Filled.ArrowUpward else Icons.Filled.ArrowDownward,
            contentDescription = if (isIncome) "Ingreso" else "Gasto",
            tint = accentColor,
            modifier = Modifier.size(22.dp),
          )
        }
      }

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = tx.title,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = DarkTextPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = "${tx.category.ifBlank { "General" }} · ${Formatters.formatDate(tx.dateMillis)}",
          style = MaterialTheme.typography.bodySmall,
          color = DarkTextSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Text(
        text = (if (isIncome) "+" else "-") + Formatters.formatCurrency(tx.amount),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = accentColor,
      )

      Box {
        IconButton(onClick = { showMenu = true }) {
          Icon(
            imageVector = Icons.Filled.MoreHoriz,
            contentDescription = "Opciones del movimiento",
            tint = DarkTextSecondary,
          )
        }
        DropdownMenu(
          expanded = showMenu,
          onDismissRequest = { showMenu = false },
          containerColor = ArgNightSurface,
        ) {
          DropdownMenuItem(
            text = { Text("Editar", color = DarkTextPrimary) },
            leadingIcon = { Icon(Icons.Filled.Edit, contentDescription = null, tint = ArgCelesteBright) },
            onClick = {
              showMenu = false
              onEdit()
            },
          )
          DropdownMenuItem(
            text = { Text("Eliminar", color = CoralExpense) },
            leadingIcon = { Icon(Icons.Filled.DeleteOutline, contentDescription = null, tint = CoralExpense) },
            onClick = {
              showMenu = false
              onDelete()
            },
          )
        }
      }
    }
  }
}

@Composable
fun EmptyLedgerCard(
  title: String,
  subtitle: String,
) {
  MalvinasCard(
    shape = RoundedCornerShape(20.dp),
    contentPadding = PaddingValues(28.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth(),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF0A243F),
        modifier = Modifier.size(52.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Filled.AccountBalanceWallet,
            contentDescription = null,
            tint = ArgCelesteBright,
            modifier = Modifier.size(28.dp),
          )
        }
      }
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = DarkTextPrimary,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = DarkTextSecondary,
      )
    }
  }
}
