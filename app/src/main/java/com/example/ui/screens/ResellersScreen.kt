package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Reseller
import com.example.ui.components.MalvinasCard
import com.example.ui.components.MalvinasCompactTextField
import com.example.ui.components.MalvinasGoldButton
import com.example.ui.components.MalvinasGoldPillChip
import com.example.ui.components.MalvinasInlineAddButton
import com.example.ui.components.MalvinasSectionIconBadge
import com.example.ui.components.MalvinasStyles
import com.example.ui.components.MalvinasWhatsAppButton
import com.example.ui.theme.ArgCelesteBright
import com.example.ui.theme.ArgCelesteContainerDark
import com.example.ui.theme.ArgNightBg
import com.example.ui.theme.ArgNightOutlineVariant
import com.example.ui.theme.ArgSolBorder
import com.example.ui.theme.ArgSolContainerDark
import com.example.ui.theme.ArgSolGold
import com.example.ui.theme.CoralContainerDark
import com.example.ui.theme.CoralExpense
import com.example.ui.theme.DarkTextPrimary
import com.example.ui.theme.DarkTextSecondary
import com.example.ui.theme.EmeraldContainerDark
import com.example.ui.theme.EmeraldIncome
import com.example.ui.viewmodel.DashboardData
import com.example.util.Formatters
import kotlin.math.abs

private enum class ResellerFilter(val label: String) {
  ALL("Todos"),
  SOON("Por vencer"),
  EXPIRED("Vencidos"),
  WITH_CREDITS("Con créditos"),
  ZERO_CREDITS("Sin créditos"),
}

private enum class ResellerStatusTone {
  NO_EXPIRATION,
  EXPIRED_OR_TODAY,
  DUE_SOON,
  UPCOMING,
}

@Immutable
private data class ResellerCardUiModel(
  val reseller: Reseller,
  val daysLeft: Int,
  val statusTone: ResellerStatusTone,
  val statusText: String,
  val unitPriceFormatted: String,
  val totalFormatted: String,
)

@Composable
fun ResellersScreen(
  data: DashboardData,
  onAddReseller: () -> Unit = {},
  onAdjustCredits: (Reseller, Long) -> Unit,
  onRenew30Days: (Reseller) -> Unit,
  onSendWhatsApp: (Reseller) -> Unit,
  onShowReceipt: (Reseller) -> Unit = {},
  onSendPaymentInfo: (Reseller) -> Unit = {},
  onEditReseller: (Reseller) -> Unit,
  onDeleteReseller: (Reseller) -> Unit,
  addButtonModifier: Modifier = Modifier,
  modifier: Modifier = Modifier,
) {
  var selectedFilter by remember { mutableStateOf(ResellerFilter.ALL) }
  var searchQuery by rememberSaveable { mutableStateOf("") }
  val focusManager = LocalFocusManager.current
  val listState = rememberLazyListState()

  val indexedResellers =
    remember(data.resellers) {
      val startOfToday = Formatters.startOfLocalDayMillis()
      data.resellers.map { reseller ->
        val hasExpiration = reseller.expirationMillis > 0L
        val daysLeft =
          if (hasExpiration) Formatters.daysUntilLocalDayFromStart(reseller.expirationMillis, startOfToday)
          else Int.MAX_VALUE
        val dateText = if (hasExpiration) Formatters.formatDate(reseller.expirationMillis) else ""
        val statusTone: ResellerStatusTone
        val statusText: String
        when {
          !hasExpiration -> {
            statusTone = ResellerStatusTone.NO_EXPIRATION
            statusText = "Sin vencimiento asignado (tocá Editar o +30d)"
          }
          daysLeft < 0 -> {
            statusTone = ResellerStatusTone.EXPIRED_OR_TODAY
            statusText = "Vencido hace ${abs(daysLeft)} día(s) · $dateText"
          }
          daysLeft == 0 -> {
            statusTone = ResellerStatusTone.EXPIRED_OR_TODAY
            statusText = "Vence HOY ($dateText)"
          }
          daysLeft == 1 -> {
            statusTone = ResellerStatusTone.DUE_SOON
            statusText = "Vence MAÑANA ($dateText)"
          }
          daysLeft <= 3 -> {
            statusTone = ResellerStatusTone.DUE_SOON
            statusText = "Vence en $daysLeft días ($dateText)"
          }
          else -> {
            statusTone = ResellerStatusTone.UPCOMING
            statusText = "Vence en $daysLeft días · $dateText"
          }
        }
        ResellerCardUiModel(
          reseller = reseller,
          daysLeft = daysLeft,
          statusTone = statusTone,
          statusText = statusText,
          unitPriceFormatted = Formatters.formatCurrency(reseller.pricePerCredit),
          totalFormatted = Formatters.formatCurrency(reseller.computedTotal),
        )
      }
    }

  val urgentResellers =
    remember(indexedResellers) {
      indexedResellers.filter { item -> item.reseller.expirationMillis > 0L && item.daysLeft <= 3 }
    }

  val filteredResellers =
    remember(indexedResellers, selectedFilter, searchQuery) {
      val byFilter =
        when (selectedFilter) {
          ResellerFilter.ALL -> indexedResellers
          ResellerFilter.SOON ->
            indexedResellers.filter { it.reseller.expirationMillis > 0L && it.daysLeft in 0..3 }
          ResellerFilter.EXPIRED ->
            indexedResellers.filter { it.reseller.expirationMillis > 0L && it.daysLeft < 0 }
          ResellerFilter.WITH_CREDITS -> indexedResellers.filter { it.reseller.creditsCount > 0L }
          ResellerFilter.ZERO_CREDITS -> indexedResellers.filter { it.reseller.creditsCount <= 0L }
        }
      val normQuery = Formatters.normalizeForSearch(searchQuery)
      val digitsQuery = searchQuery.filter { it.isDigit() }
      if (normQuery.isBlank()) {
        byFilter
      } else {
        byFilter.filter { item ->
          val r = item.reseller
          Formatters.normalizeForSearch(r.name).contains(normQuery) ||
            Formatters.normalizeForSearch(r.notes).contains(normQuery) ||
            (digitsQuery.length >= 2 && r.phone.filter { it.isDigit() }.contains(digitsQuery))
        }
      }
    }

  LazyColumn(
    state = listState,
    modifier = modifier.fillMaxSize().background(ArgNightBg),
    contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 16.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    item(key = "header_title") {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "Revendedores",
          style = MaterialTheme.typography.headlineMedium,
          fontWeight = FontWeight.Bold,
          color = DarkTextPrimary,
        )
        MalvinasInlineAddButton(
          text = "Revendedor",
          onClick = onAddReseller,
          minHeight = 31.dp,
          modifier = addButtonModifier,
        )
      }
    }

    item(key = "resellers_search", contentType = "search") {
      MalvinasCompactTextField(
        value = searchQuery,
        onValueChange = { if (it.length <= 80) searchQuery = it },
        modifier = Modifier.fillMaxWidth().testTag("resellers_search_input"),
        placeholder = "Buscar por nombre, teléfono o notas",
        leadingIcon = Icons.Filled.Search,
        trailingContent =
          if (searchQuery.isNotEmpty()) {
            {
              IconButton(
                onClick = { searchQuery = "" },
                modifier = Modifier.size(26.dp).testTag("resellers_search_clear_button"),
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
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
      )
    }

    item(key = "hero", contentType = "hero") {
      ResellersSummaryHeroCard(data = data)
    }

    if (urgentResellers.isNotEmpty()) {
      item(key = "urgent_banner", contentType = "banner") {
        val nextUrgent = urgentResellers.first()
        val expDate = remember(nextUrgent.reseller.expirationMillis) {
          Formatters.formatDate(nextUrgent.reseller.expirationMillis)
        }
        MalvinasCard(
          modifier = Modifier.testTag("resellers_urgent_banner"),
          containerColor = EmeraldContainerDark,
          borderColor = EmeraldIncome.copy(alpha = 0.55f),
          contentPadding = PaddingValues(11.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "${urgentResellers.size} revendedor(es) con vencimiento próximo",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFD2F9E6),
              )
              Text(
                text = "Próximo: ${nextUrgent.reseller.name} · ${nextUrgent.totalFormatted} ($expDate)",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFA7EFC8),
              )
            }
            Button(
              onClick = { onSendWhatsApp(nextUrgent.reseller) },
              shape = RoundedCornerShape(50),
              contentPadding = PaddingValues(horizontal = 11.dp, vertical = 5.dp),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = EmeraldIncome,
                  contentColor = Color(0xFF022014),
                ),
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

    item {
      Row(
        modifier = Modifier.fillMaxWidth().padding(top = 1.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "Revendedores (${filteredResellers.size})",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          color = DarkTextPrimary,
        )
        Text(
          text = "${data.summary.totalResellerCredits} créditos",
          style = MaterialTheme.typography.labelLarge,
          color = ArgCelesteBright,
          fontWeight = FontWeight.Bold,
        )
      }
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
      ) {
        ResellerFilter.entries.forEach { filter ->
          MalvinasGoldPillChip(
            label = filter.label,
            selected = selectedFilter == filter,
            onClick = { selectedFilter = filter },
            modifier = Modifier.testTag("reseller_filter_${filter.name.lowercase()}"),
          )
        }
      }
    }

    if (filteredResellers.isEmpty()) {
      item {
        MalvinasCard(contentPadding = PaddingValues(18.dp)) {
          Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.Storefront,
              contentDescription = null,
              tint = ArgCelesteBright,
              modifier = Modifier.size(32.dp),
            )
            Text(
              text = "Sin revendedores en esta vista",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = DarkTextPrimary,
            )
            Text(
              text = "Tocá + Revendedor para cargar créditos, precio c/u y fecha de vencimiento cada 30 días.",
              style = MaterialTheme.typography.bodySmall,
              color = DarkTextSecondary,
            )
          }
        }
      }
    } else {
      items(
        items = filteredResellers,
        key = { it.reseller.id },
        contentType = { "reseller_card" },
      ) { item ->
        ResellerCard(
          item = item,
          onAdjustCredits = onAdjustCredits,
          onRenew30Days = onRenew30Days,
          onSendWhatsApp = onSendWhatsApp,
          onShowReceipt = onShowReceipt,
          onSendPaymentInfo = onSendPaymentInfo,
          onEdit = onEditReseller,
          onDelete = onDeleteReseller,
        )
      }
    }
  }
}

@Composable
private fun ResellersSummaryHeroCard(data: DashboardData) {
  MalvinasCard(
    modifier = Modifier.testTag("resellers_hero_card"),
    useGoldTint = true,
    shape = RoundedCornerShape(14.dp),
    contentPadding = PaddingValues(12.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column {
        Text(
          text = "Total general de créditos",
          style = MaterialTheme.typography.labelLarge,
          color = DarkTextPrimary.copy(alpha = 0.9f),
        )
        Text(
          text = Formatters.formatCurrency(data.summary.totalResellerAmount),
          style = MaterialTheme.typography.displaySmall,
          fontWeight = FontWeight.Bold,
          color = DarkTextPrimary,
        )
      }
      Surface(
        shape = CircleShape,
        color = Color(0xFF28210E),
        border = BorderStroke(1.dp, ArgSolGold.copy(alpha = 0.4f)),
        modifier = Modifier.size(42.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Filled.Storefront,
            contentDescription = null,
            tint = ArgSolGold,
            modifier = Modifier.size(22.dp),
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(9.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFF0A213A),
        border = BorderStroke(1.dp, ArgNightOutlineVariant),
        modifier = Modifier.weight(1f),
      ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
          Text(
            text = "Créditos activos",
            style = MaterialTheme.typography.labelSmall,
            color = DarkTextSecondary,
          )
          Text(
            text = "${data.summary.totalResellerCredits}",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = DarkTextPrimary,
          )
        }
      }
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFF0A213A),
        border = BorderStroke(1.dp, ArgNightOutlineVariant),
        modifier = Modifier.weight(1f),
      ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
          Text(
            text = "Por vencer en 30 días",
            style = MaterialTheme.typography.labelSmall,
            color = DarkTextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = "${data.summary.resellerDueSoonCount}",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = if (data.summary.resellerDueSoonCount > 0) CoralExpense else DarkTextPrimary,
          )
        }
      }
    }
  }
}

@Composable
private fun ResellerCard(
  item: ResellerCardUiModel,
  onAdjustCredits: (Reseller, Long) -> Unit,
  onRenew30Days: (Reseller) -> Unit,
  onSendWhatsApp: (Reseller) -> Unit,
  onShowReceipt: (Reseller) -> Unit,
  onSendPaymentInfo: (Reseller) -> Unit,
  onEdit: (Reseller) -> Unit,
  onDelete: (Reseller) -> Unit,
) {
  val reseller = item.reseller
  val statusBg =
    when (item.statusTone) {
      ResellerStatusTone.NO_EXPIRATION -> Color(0xFF0C223A)
      ResellerStatusTone.EXPIRED_OR_TODAY -> CoralContainerDark
      ResellerStatusTone.DUE_SOON -> Color(0xFF073A5C)
      ResellerStatusTone.UPCOMING -> ArgCelesteContainerDark
    }
  val statusFg =
    when (item.statusTone) {
      ResellerStatusTone.NO_EXPIRATION -> DarkTextSecondary
      ResellerStatusTone.EXPIRED_OR_TODAY -> Color(0xFFFFD6DC)
      ResellerStatusTone.DUE_SOON -> Color(0xFFD6F6FF)
      ResellerStatusTone.UPCOMING -> Color(0xFFD6F6FF)
    }

  MalvinasCard(
    modifier = Modifier.testTag("reseller_card_${reseller.id}"),
    shape = RoundedCornerShape(14.dp),
    contentPadding = PaddingValues(11.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        modifier = Modifier.weight(1f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp),
      ) {
        MalvinasSectionIconBadge(
          icon = Icons.Filled.ConfirmationNumber,
          tint = ArgCelesteBright,
          containerColor = Color(0xFF084266),
          size = 38.dp,
          iconSize = 19.dp,
          shape = RoundedCornerShape(10.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = reseller.name,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = DarkTextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          if (reseller.phone.isNotBlank()) {
            Text(
              text = reseller.phone,
              style = MaterialTheme.typography.labelSmall,
              color = DarkTextSecondary,
              maxLines = 1,
            )
          }
        }
      }

      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
          onClick = { onShowReceipt(reseller) },
          modifier = Modifier.size(32.dp).testTag("reseller_receipt_${reseller.id}"),
        ) {
          Icon(
            imageVector = Icons.Filled.ReceiptLong,
            contentDescription = "Enviar comprobante de pago",
            tint = EmeraldIncome,
            modifier = Modifier.size(18.dp),
          )
        }
        IconButton(
          onClick = { onSendPaymentInfo(reseller) },
          modifier = Modifier.size(32.dp).testTag("reseller_payment_info_${reseller.id}"),
        ) {
          Icon(
            imageVector = Icons.Filled.AccountBalance,
            contentDescription = "Enviar datos de cobro (Alias / CBU)",
            tint = ArgCelesteBright,
            modifier = Modifier.size(18.dp),
          )
        }
        IconButton(
          onClick = { onEdit(reseller) },
          modifier = Modifier.size(32.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.Edit,
            contentDescription = "Editar revendedor",
            tint = DarkTextPrimary,
            modifier = Modifier.size(18.dp),
          )
        }
        IconButton(
          onClick = { onDelete(reseller) },
          modifier = Modifier.size(32.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.DeleteOutline,
            contentDescription = "Eliminar revendedor",
            tint = CoralExpense,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(7.dp))

    Surface(
      shape = RoundedCornerShape(8.dp),
      color = statusBg,
      border = BorderStroke(1.dp, statusFg.copy(alpha = 0.22f)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.Event,
          contentDescription = null,
          tint = statusFg,
          modifier = Modifier.size(14.dp),
        )
        Text(
          text = item.statusText,
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Medium,
          color = statusFg,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    Spacer(modifier = Modifier.height(7.dp))

    Surface(
      shape = RoundedCornerShape(10.dp),
      color = Color(0xFF0B223C),
      border = BorderStroke(1.dp, ArgNightOutlineVariant),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(text = "Créditos", style = MaterialTheme.typography.labelSmall, color = DarkTextSecondary)
          Text(
            text = "${reseller.creditsCount}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = DarkTextPrimary,
          )
        }
        Box(modifier = Modifier.width(1.dp).height(26.dp).background(ArgNightOutlineVariant))
        Column(
          modifier = Modifier.weight(1f).padding(start = 10.dp),
        ) {
          Text(text = "Valor c/u", style = MaterialTheme.typography.labelSmall, color = DarkTextSecondary)
          Text(
            text = item.unitPriceFormatted,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = DarkTextPrimary,
            maxLines = 1,
          )
        }
        Box(modifier = Modifier.width(1.dp).height(26.dp).background(ArgNightOutlineVariant))
        Column(
          modifier = Modifier.weight(1.1f),
          horizontalAlignment = Alignment.End,
        ) {
          Text(text = "Total", style = MaterialTheme.typography.labelSmall, color = DarkTextSecondary)
          Text(
            text = item.totalFormatted,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = ArgCelesteBright,
            maxLines = 1,
          )
        }
      }
    }

    if (reseller.notes.isNotBlank()) {
      Spacer(modifier = Modifier.height(6.dp))
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.Description,
          contentDescription = null,
          tint = DarkTextSecondary,
          modifier = Modifier.size(14.dp),
        )
        Text(
          text = reseller.notes,
          style = MaterialTheme.typography.labelSmall,
          color = DarkTextSecondary,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
        onClick = {
          if (reseller.creditsCount > 0L) {
            onAdjustCredits(reseller, reseller.creditsCount - 1L)
          }
        },
        enabled = reseller.creditsCount > 0L,
        shape = CircleShape,
        color = ArgSolContainerDark,
        border = BorderStroke(1.dp, ArgSolBorder),
        modifier = Modifier.size(36.dp).testTag("reseller_minus_${reseller.id}"),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Filled.Remove,
            contentDescription = "Restar 1 crédito",
            tint = Color(0xFFFFF4CC),
            modifier = Modifier.size(18.dp),
          )
        }
      }

      Surface(
        onClick = {
          onAdjustCredits(reseller, (reseller.creditsCount + 1L).coerceAtMost(1_000_000L))
        },
        shape = CircleShape,
        color = ArgSolContainerDark,
        border = BorderStroke(1.dp, ArgSolBorder),
        modifier = Modifier.size(36.dp).testTag("reseller_plus_${reseller.id}"),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Filled.Add,
            contentDescription = "Sumar 1 crédito",
            tint = Color(0xFFFFF4CC),
            modifier = Modifier.size(18.dp),
          )
        }
      }

      MalvinasGoldButton(
        text = "+30 días",
        leadingIcon = Icons.Filled.Autorenew,
        onClick = { onRenew30Days(reseller) },
        shape = RoundedCornerShape(50),
        minHeight = 36.dp,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 5.dp),
        modifier = Modifier.weight(1f).testTag("reseller_renew_${reseller.id}"),
      )

      MalvinasWhatsAppButton(
        text = "WhatsApp",
        leadingIcon = Icons.AutoMirrored.Filled.Send,
        onClick = { onSendWhatsApp(reseller) },
        shape = RoundedCornerShape(50),
        minHeight = 36.dp,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 5.dp),
        modifier = Modifier.weight(1f),
      )
    }
  }
}
