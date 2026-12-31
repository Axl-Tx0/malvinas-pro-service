package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FinancialTransaction
import com.example.data.model.TransactionType
import com.example.ui.components.MalvinasCard
import com.example.ui.components.MalvinasCyanButton
import com.example.ui.components.MalvinasGoldButton
import com.example.ui.components.MalvinasGoldPillChip
import com.example.ui.components.MalvinasInlineAddButton
import com.example.ui.components.MalvinasOutlinedCyanButton
import com.example.ui.components.MalvinasSubtleDivider
import com.example.ui.components.MonthlyIncomeExpenseChartCard
import com.example.ui.theme.ArgCelesteBright
import com.example.ui.theme.ArgNightBg
import com.example.ui.theme.ArgNightBorder
import com.example.ui.theme.ArgNightOutlineVariant
import com.example.ui.theme.CoralContainerDark
import com.example.ui.theme.CoralExpense
import com.example.ui.theme.DarkTextPrimary
import com.example.ui.theme.DarkTextSecondary
import com.example.ui.theme.EmeraldContainerDark
import com.example.ui.theme.EmeraldIncome
import com.example.ui.viewmodel.DashboardData
import com.example.ui.viewmodel.MonthlyChartPoint
import com.example.util.FinancialExportRequest
import com.example.util.Formatters

@Immutable
private data class CategoryBreakdown(
  val name: String,
  val amount: Double,
  val share: Float,
  val isIncome: Boolean,
)

@Composable
fun FinancialSummaryScreen(
  data: DashboardData,
  onAddTransaction: () -> Unit,
  onOpenRecurringExpenses: () -> Unit = {},
  onExportPdf: (FinancialExportRequest) -> Unit = {},
  onExportCsv: (FinancialExportRequest) -> Unit = {},
  onSharePdf: (FinancialExportRequest) -> Unit = {},
  addButtonModifier: Modifier = Modifier,
  modifier: Modifier = Modifier,
) {
  var monthsCount by remember { mutableIntStateOf(6) }
  var inspectedMonthKey by remember(data.selectedMonthKey) { mutableStateOf(data.selectedMonthKey) }

  val fullHistory = data.combinedMonthlyHistory

  val displayedPoints =
    remember(fullHistory, monthsCount) {
      fullHistory.takeLast(monthsCount.coerceIn(1, fullHistory.size.coerceAtLeast(1)))
    }

  LaunchedEffect(displayedPoints) {
    if (displayedPoints.none { it.monthKey == inspectedMonthKey }) {
      inspectedMonthKey = displayedPoints.lastOrNull()?.monthKey ?: data.selectedMonthKey
    }
  }

  val totalIncome = remember(displayedPoints) { displayedPoints.sumOf { it.totalIncome } }
  val totalExpenses = remember(displayedPoints) { displayedPoints.sumOf { it.totalExpenses } }
  val netBalance = totalIncome - totalExpenses
  val hasAnyActivity = totalIncome > 0.0 || totalExpenses > 0.0

  val displayedMonthKeys = remember(displayedPoints) { displayedPoints.map { it.monthKey }.toSet() }
  val scopedTransactions =
    remember(data.allTransactions, displayedMonthKeys) {
      data.allTransactions.filter { tx -> tx.monthKey in displayedMonthKeys }
    }

  val topCategories =
    remember(scopedTransactions) {
      buildCategoryBreakdown(scopedTransactions).take(6)
    }
  val reversedDisplayedPoints =
    remember(displayedPoints) { displayedPoints.reversed() }

  LazyColumn(
    modifier = modifier.fillMaxSize().background(ArgNightBg).testTag("financial_summary_screen"),
    contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 16.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    item(key = "header", contentType = "header") {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
          Text(
            text = "Resumen financiero",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = DarkTextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = "Ingresos, gastos fijos y balance mensual",
            style = MaterialTheme.typography.bodySmall,
            color = DarkTextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        MalvinasInlineAddButton(
          text = "Movimiento",
          onClick = onAddTransaction,
          minHeight = 31.dp,
          modifier = addButtonModifier,
        )
      }
    }

    item(key = "range_chips", contentType = "filters") {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        MalvinasGoldPillChip(
          label = "Últimos 6 meses",
          selected = monthsCount == 6,
          onClick = { monthsCount = 6 },
          modifier = Modifier.testTag("financial_range_6m_chip"),
        )
        MalvinasGoldPillChip(
          label = "Últimos 12 meses",
          selected = monthsCount == 12,
          onClick = { monthsCount = 12 },
          modifier = Modifier.testTag("financial_range_12m_chip"),
        )
      }
    }

    item(key = "period_totals", contentType = "totals") {
      PeriodTotalsCard(
        monthsCount = monthsCount,
        totalIncome = totalIncome,
        totalExpenses = totalExpenses,
        netBalance = netBalance,
      )
    }

    item(key = "recurring_expenses_card", contentType = "recurring") {
      val activeFixed = remember(data.recurringExpenses) { data.recurringExpenses.filter { it.active } }
      val activeFixedTotal = remember(activeFixed) { activeFixed.sumOf { it.amount } }
      MalvinasCard(
        modifier = Modifier.testTag("financial_recurring_expenses_card"),
        contentPadding = PaddingValues(11.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(9.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.Repeat,
            contentDescription = null,
            tint = CoralExpense,
            modifier = Modifier.size(22.dp),
          )
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Gastos fijos mensuales",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = DarkTextPrimary,
            )
            Text(
              text =
                if (activeFixed.isEmpty()) {
                  "Cargá servidores VPS, paneles o dominios para registrarlos en 1 toque cada mes."
                } else if (data.summary.pendingRecurringExpensesCount > 0) {
                  "${activeFixed.size} activo(s) · ${Formatters.formatCurrency(activeFixedTotal)}/mes · ${data.summary.pendingRecurringExpensesCount} pendiente(s)"
                } else {
                  "${activeFixed.size} activo(s) · ${Formatters.formatCurrency(activeFixedTotal)}/mes · Todo registrado este mes"
                },
              style = MaterialTheme.typography.labelSmall,
              color = DarkTextSecondary,
            )
          }
        }
        Spacer(modifier = Modifier.height(8.dp))
        MalvinasGoldButton(
          text =
            if (data.summary.pendingRecurringExpensesCount > 0) {
              "Registrar gastos fijos (${data.summary.pendingRecurringExpensesCount})"
            } else {
              "Gestionar gastos fijos"
            },
          leadingIcon = Icons.Filled.Repeat,
          onClick = onOpenRecurringExpenses,
          minHeight = 34.dp,
          modifier = Modifier.fillMaxWidth().testTag("financial_manage_recurring_button"),
        )
      }
    }

    item(key = "export_balance", contentType = "export") {
      val exportRequest =
        remember(data.settings.businessName, monthsCount, scopedTransactions, displayedPoints) {
          FinancialExportRequest(
            businessName = data.settings.businessName,
            periodTitle = "Últimos $monthsCount meses",
            fileSlug = "ultimos_${monthsCount}_meses",
            transactions = scopedTransactions,
            monthlyBreakdown = displayedPoints,
          )
        }
      ExportBalanceCard(
        txCount = scopedTransactions.size,
        onExportPdf = { onExportPdf(exportRequest) },
        onExportCsv = { onExportCsv(exportRequest) },
        onSharePdf = { onSharePdf(exportRequest) },
      )
    }

    if (!hasAnyActivity) {
      item(key = "empty_chart", contentType = "empty") {
        EmptyFinancialChartCard(
          scopeLabel = "todos tus movimientos",
          monthsCount = monthsCount,
          onAddTransaction = onAddTransaction,
        )
      }
    } else {
      item(key = "monthly_chart", contentType = "chart") {
        MonthlyIncomeExpenseChartCard(
          points = displayedPoints,
          selectedMonthKey = inspectedMonthKey,
          onSelectMonth = { inspectedMonthKey = it },
        )
      }

      if (topCategories.isNotEmpty()) {
        item(key = "category_breakdown", contentType = "categories") {
          CategoryBreakdownCard(categories = topCategories)
        }
      }

      item(key = "monthly_detail_table", contentType = "month_table") {
        MonthlyDetailTableCard(
          points = reversedDisplayedPoints,
          selectedMonthKey = inspectedMonthKey,
          onSelectMonth = { inspectedMonthKey = it },
        )
      }
    }
  }
}

@Composable
private fun PeriodTotalsCard(
  monthsCount: Int,
  totalIncome: Double,
  totalExpenses: Double,
  netBalance: Double,
) {
  val netColor = if (netBalance >= 0) ArgCelesteBright else CoralExpense
  val savingsRate =
    if (totalIncome > 0.0) {
      (((totalIncome - totalExpenses) / totalIncome) * 100.0).toInt()
    } else {
      0
    }

  val cardSummaryDescription =
    "Totales de los últimos $monthsCount meses. " +
      "Ingresos totales: ${Formatters.formatCurrency(totalIncome)}. " +
      "Gastos totales: ${Formatters.formatCurrency(totalExpenses)}. " +
      "Balance neto: ${Formatters.formatCurrency(netBalance)}."

  MalvinasCard(
    modifier =
      Modifier.testTag("financial_summary_totals_card")
        .semantics(mergeDescendants = true) { contentDescription = cardSummaryDescription },
    contentPadding = PaddingValues(11.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "Acumulado ($monthsCount meses)",
        style = MaterialTheme.typography.labelLarge,
        color = DarkTextPrimary,
      )
      if (totalIncome > 0.0) {
        Surface(
          shape = RoundedCornerShape(50),
          color = netColor.copy(alpha = 0.16f),
          border = BorderStroke(1.dp, netColor.copy(alpha = 0.35f)),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.Savings,
              contentDescription = null,
              tint = netColor,
              modifier = Modifier.size(12.dp),
            )
            Text(
              text = "Margen $savingsRate%",
              style = MaterialTheme.typography.labelSmall,
              color = netColor,
              fontWeight = FontWeight.Bold,
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(3.dp))

    Text(
      text = Formatters.formatCurrency(netBalance),
      style = MaterialTheme.typography.displaySmall,
      fontWeight = FontWeight.Bold,
      color = netColor,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )

    Spacer(modifier = Modifier.height(9.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      TotalMetricTile(
        label = "Ingresos totales",
        amount = Formatters.formatCurrency(totalIncome),
        accentColor = EmeraldIncome,
        containerColor = EmeraldContainerDark,
        icon = Icons.Filled.ArrowUpward,
        modifier = Modifier.weight(1f),
      )
      TotalMetricTile(
        label = "Gastos totales",
        amount = Formatters.formatCurrency(totalExpenses),
        accentColor = CoralExpense,
        containerColor = CoralContainerDark,
        icon = Icons.Filled.ArrowDownward,
        modifier = Modifier.weight(1f),
      )
    }
  }
}

@Composable
private fun TotalMetricTile(
  label: String,
  amount: String,
  accentColor: Color,
  containerColor: Color,
  icon: ImageVector,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(10.dp),
    color = containerColor.copy(alpha = 0.85f),
    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f)),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = accentColor,
          modifier = Modifier.size(13.dp),
        )
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall,
          color = DarkTextSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Text(
        text = amount,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = accentColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun CategoryBreakdownCard(categories: List<CategoryBreakdown>) {
  MalvinasCard(contentPadding = PaddingValues(11.dp)) {
    Text(
      text = "Principales categorías",
      style = MaterialTheme.typography.titleLarge,
      fontWeight = FontWeight.Bold,
      color = DarkTextPrimary,
    )
    Spacer(modifier = Modifier.height(7.dp))
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
      categories.forEach { cat ->
        val barColor = if (cat.isIncome) EmeraldIncome else CoralExpense
        val typeLabel = if (cat.isIncome) "Ingreso" else "Gasto"
        val pct = (cat.share * 100f).toInt()
        Column(
          modifier =
            Modifier.fillMaxWidth().semantics(mergeDescendants = true) {
              contentDescription =
                "${cat.name} ($typeLabel): ${Formatters.formatCurrency(cat.amount)}, $pct%"
            },
          verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "${cat.name} · $typeLabel",
              style = MaterialTheme.typography.bodySmall,
              fontWeight = FontWeight.SemiBold,
              color = DarkTextPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "${Formatters.formatCurrency(cat.amount)} ($pct%)",
              style = MaterialTheme.typography.labelMedium,
              color = barColor,
              fontWeight = FontWeight.Bold,
            )
          }
          LinearProgressIndicator(
            progress = { cat.share.coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
            color = barColor,
            trackColor = barColor.copy(alpha = 0.16f),
          )
        }
      }
    }
  }
}

@Composable
private fun MonthlyDetailTableCard(
  points: List<MonthlyChartPoint>,
  selectedMonthKey: String,
  onSelectMonth: (String) -> Unit,
) {
  val yearLabel =
    points.firstOrNull()?.monthKey?.take(4).orEmpty()

  MalvinasCard(contentPadding = PaddingValues(11.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "Detalle mensual",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = DarkTextPrimary,
      )
      if (yearLabel.isNotBlank()) {
        Text(
          text = yearLabel,
          style = MaterialTheme.typography.labelMedium,
          color = DarkTextSecondary,
        )
      }
    }

    Spacer(modifier = Modifier.height(6.dp))

    // Table header
    Row(
      modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp, horizontal = 5.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "Mes",
        style = MaterialTheme.typography.labelSmall,
        color = DarkTextSecondary,
        modifier = Modifier.weight(1.1f),
      )
      Text(
        text = "Ingresos",
        style = MaterialTheme.typography.labelSmall,
        color = DarkTextSecondary,
        textAlign = TextAlign.End,
        modifier = Modifier.weight(1f),
      )
      Text(
        text = "Gastos",
        style = MaterialTheme.typography.labelSmall,
        color = DarkTextSecondary,
        textAlign = TextAlign.End,
        modifier = Modifier.weight(0.95f),
      )
      Text(
        text = "Balance",
        style = MaterialTheme.typography.labelSmall,
        color = DarkTextSecondary,
        textAlign = TextAlign.End,
        modifier = Modifier.weight(1f),
      )
    }

    MalvinasSubtleDivider()

    points.forEachIndexed { idx, point ->
      val isSelected = point.monthKey == selectedMonthKey
      val monthOnly = point.fullLabel.substringBefore(' ')
      val rowDescription =
        "${point.fullLabel}. Ingresos: ${Formatters.formatCurrency(point.totalIncome)}. " +
          "Gastos: ${Formatters.formatCurrency(point.totalExpenses)}. " +
          "Balance neto: ${Formatters.formatCurrency(point.netBalance)}."

      Row(
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) Color(0xFF0D2D4C) else Color.Transparent)
            .clickable(role = Role.Button, onClick = { onSelectMonth(point.monthKey) })
            .semantics(mergeDescendants = true) { contentDescription = rowDescription }
            .padding(vertical = 5.dp, horizontal = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = monthOnly,
          style = MaterialTheme.typography.bodySmall,
          fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
          color = DarkTextPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1.1f),
        )
        Text(
          text = Formatters.formatCurrency(point.totalIncome),
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.SemiBold,
          color = EmeraldIncome,
          textAlign = TextAlign.End,
          maxLines = 1,
          modifier = Modifier.weight(1f),
        )
        Text(
          text = Formatters.formatCurrency(point.totalExpenses),
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.SemiBold,
          color = CoralExpense,
          textAlign = TextAlign.End,
          maxLines = 1,
          modifier = Modifier.weight(0.95f),
        )
        Text(
          text = Formatters.formatCurrency(point.netBalance),
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          color = if (point.netBalance >= 0) ArgCelesteBright else CoralExpense,
          textAlign = TextAlign.End,
          maxLines = 1,
          modifier = Modifier.weight(1f),
        )
      }
      if (idx < points.lastIndex) {
        Box(
          modifier = Modifier.fillMaxWidth().height(1.dp).background(ArgNightOutlineVariant.copy(alpha = 0.55f))
        )
      }
    }
  }
}

@Composable
private fun EmptyFinancialChartCard(
  scopeLabel: String,
  monthsCount: Int,
  onAddTransaction: () -> Unit,
) {
  MalvinasCard(contentPadding = PaddingValues(18.dp)) {
    Column(
      modifier = Modifier.fillMaxWidth(),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Icon(
        imageVector = Icons.Filled.BarChart,
        contentDescription = null,
        tint = ArgCelesteBright,
        modifier = Modifier.size(34.dp),
      )
      Text(
        text = "Sin movimientos para graficar",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = DarkTextPrimary,
      )
      Text(
        text =
          "No hay ingresos ni gastos registrados en los últimos $monthsCount meses ($scopeLabel).",
        style = MaterialTheme.typography.bodySmall,
        color = DarkTextSecondary,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(2.dp))
      MalvinasCyanButton(
        text = "Agregar movimiento",
        leadingIcon = Icons.Filled.Add,
        onClick = onAddTransaction,
        minHeight = 36.dp,
        modifier = Modifier.testTag("financial_empty_add_button"),
      )
    }
  }
}

@Composable
private fun ExportBalanceCard(
  txCount: Int,
  onExportPdf: () -> Unit,
  onExportCsv: () -> Unit,
  onSharePdf: () -> Unit,
) {
  MalvinasCard(
    modifier = Modifier.testTag("financial_export_card"),
    contentPadding = PaddingValues(11.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "Exportar balance",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = DarkTextPrimary,
      )
      Text(
        text = "$txCount movimientos",
        style = MaterialTheme.typography.labelSmall,
        color = DarkTextSecondary,
      )
    }
    Spacer(modifier = Modifier.height(8.dp))
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      MalvinasGoldButton(
        text = "Guardar PDF",
        leadingIcon = Icons.Filled.PictureAsPdf,
        onClick = onExportPdf,
        shape = RoundedCornerShape(9.dp),
        minHeight = 34.dp,
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 5.dp),
        modifier = Modifier.weight(1f).testTag("financial_export_pdf_button"),
      )
      MalvinasOutlinedCyanButton(
        text = "Excel (CSV)",
        leadingIcon = Icons.Filled.TableChart,
        onClick = onExportCsv,
        shape = RoundedCornerShape(9.dp),
        borderColor = ArgNightBorder,
        contentColor = DarkTextPrimary,
        minHeight = 34.dp,
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 5.dp),
        modifier = Modifier.weight(1f).testTag("financial_export_csv_button"),
      )
      MalvinasOutlinedCyanButton(
        text = "Compartir",
        leadingIcon = Icons.Filled.Share,
        onClick = onSharePdf,
        shape = RoundedCornerShape(9.dp),
        borderColor = ArgNightBorder,
        contentColor = ArgCelesteBright,
        minHeight = 34.dp,
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 5.dp),
        modifier = Modifier.weight(1f).testTag("financial_share_pdf_button"),
      )
    }
  }
}

private fun buildCategoryBreakdown(transactions: List<FinancialTransaction>): List<CategoryBreakdown> {
  if (transactions.isEmpty()) return emptyList()
  val totalVolume = transactions.sumOf { it.amount }.coerceAtLeast(1.0)
  return transactions
    .groupBy { (it.category.ifBlank { "General" }) to (it.type == TransactionType.INCOME.id) }
    .map { (key, list) ->
      val sum = list.sumOf { it.amount }
      CategoryBreakdown(
        name = key.first,
        amount = sum,
        share = (sum / totalVolume).toFloat().coerceIn(0f, 1f),
        isIncome = key.second,
      )
    }
    .sortedByDescending { it.amount }
}
