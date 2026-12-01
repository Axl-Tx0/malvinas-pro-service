package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Reseller
import com.example.ui.components.AlbicelesteRibbonStripe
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

private val ResellerCardShape = RoundedCornerShape(16.dp)
private val ResellerInnerShape = RoundedCornerShape(12.dp)
private val ResellerBannerShape = RoundedCornerShape(10.dp)

@Composable
fun ResellersScreen(
  data: DashboardData,
  onAdjustCredits: (Reseller, Long) -> Unit,
  onRenew30Days: (Reseller) -> Unit,
  onSendWhatsApp: (Reseller) -> Unit,
  onShowReceipt: (Reseller) -> Unit = {},
  onSendPaymentInfo: (Reseller) -> Unit = {},
  onEditReseller: (Reseller) -> Unit,
  onDeleteReseller: (Reseller) -> Unit,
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
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    item(key = "resellers_search", contentType = "search") {
      OutlinedTextField(
        value = searchQuery,
        onValueChange = { if (it.length <= 80) searchQuery = it },
        modifier = Modifier.fillMaxWidth().testTag("resellers_search_input"),
        placeholder = { Text("Buscar revendedor por nombre, tel. o notas...") },
        leadingIcon = {
          Icon(
            imageVector = Icons.Filled.Search,
            contentDescription = "Buscar revendedor",
            tint = MaterialTheme.colorScheme.primary,
          )
        },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(
              onClick = { searchQuery = "" },
              modifier = Modifier.testTag("resellers_search_clear_button"),
            ) {
              Icon(Icons.Filled.Close, contentDescription = "Limpiar búsqueda")
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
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
        Card(
          modifier = Modifier.fillMaxWidth().testTag("resellers_urgent_banner"),
          colors =
            CardDefaults.cardColors(
              containerColor = MaterialTheme.colorScheme.tertiaryContainer
            ),
          shape = MaterialTheme.shapes.medium,
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "${urgentResellers.size} revendedor(es) con vencimiento próximo o vencido",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
              )
              Text(
                text = "Próximo: ${nextUrgent.reseller.name} · ${nextUrgent.totalFormatted} ($expDate)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
              )
            }
            Button(
              onClick = { onSendWhatsApp(nextUrgent.reseller) },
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
              Text("Cobrar")
            }
          }
        }
      }
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "Revendedores (${filteredResellers.size})",
          style = MaterialTheme.typography.titleLarge,
        )
        Text(
          text = "${data.summary.totalResellerCredits} créditos",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.Bold,
        )
      }
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        ResellerFilter.entries.forEach { filter ->
          FilterChip(
            selected = selectedFilter == filter,
            onClick = { selectedFilter = filter },
            label = { Text(filter.label) },
            modifier = Modifier.testTag("reseller_filter_${filter.name.lowercase()}"),
          )
        }
      }
    }

    if (filteredResellers.isEmpty()) {
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = MaterialTheme.shapes.large,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.Storefront,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(36.dp),
            )
            Text(
              text = "Sin revendedores en esta vista",
              style = MaterialTheme.typography.titleMedium,
            )
            Text(
              text = "Tocá + Revendedor para cargar créditos, precio c/u y fecha de vencimiento cada 30 días.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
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
  val gradientStart = MaterialTheme.colorScheme.secondaryContainer

  Card(
    modifier = Modifier.fillMaxWidth().testTag("resellers_hero_card"),
    shape = MaterialTheme.shapes.large,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      AlbicelesteRibbonStripe(height = 5.dp, showSunBadge = true)
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .background(
              Brush.linearGradient(
                listOf(gradientStart.copy(alpha = 0.72f), MaterialTheme.colorScheme.surface)
              )
            )
            .padding(18.dp),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Text(
              text = "Total general de créditos",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = Formatters.formatCurrency(data.summary.totalResellerAmount),
              style = MaterialTheme.typography.displaySmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
          Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
            modifier = Modifier.size(46.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Filled.Storefront,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
              )
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
            modifier = Modifier.weight(1f),
          ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
              Text(
                text = "Créditos activos",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text = "${data.summary.totalResellerCredits}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
            }
          }
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
            modifier = Modifier.weight(1f),
          ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
              Text(
                text = "Ciclo 30d por vencer",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text = "${data.summary.resellerDueSoonCount}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color =
                  if (data.summary.resellerDueSoonCount > 0) MaterialTheme.colorScheme.error
                  else MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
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
  val colorScheme = MaterialTheme.colorScheme
  val statusBg =
    when (item.statusTone) {
      ResellerStatusTone.NO_EXPIRATION -> colorScheme.surfaceVariant
      ResellerStatusTone.EXPIRED_OR_TODAY -> colorScheme.errorContainer
      ResellerStatusTone.DUE_SOON -> colorScheme.secondaryContainer
      ResellerStatusTone.UPCOMING -> colorScheme.primaryContainer
    }
  val statusFg =
    when (item.statusTone) {
      ResellerStatusTone.NO_EXPIRATION -> colorScheme.onSurfaceVariant
      ResellerStatusTone.EXPIRED_OR_TODAY -> colorScheme.onErrorContainer
      ResellerStatusTone.DUE_SOON -> colorScheme.onSecondaryContainer
      ResellerStatusTone.UPCOMING -> colorScheme.onPrimaryContainer
    }

  Column(
    modifier =
      Modifier.fillMaxWidth()
        .clip(ResellerCardShape)
        .background(colorScheme.surface)
        .border(1.dp, colorScheme.outlineVariant, ResellerCardShape)
        .padding(14.dp)
        .testTag("reseller_card_${reseller.id}"),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            modifier =
              Modifier.size(42.dp)
                .background(colorScheme.primaryContainer, ResellerInnerShape),
            contentAlignment = Alignment.Center,
          ) {
              Icon(
                imageVector = Icons.Filled.ConfirmationNumber,
                contentDescription = null,
                tint = colorScheme.primary,
                modifier = Modifier.size(20.dp),
              )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = reseller.name,
              style = MaterialTheme.typography.titleMedium,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            if (reseller.phone.isNotBlank()) {
              Text(
                text = reseller.phone,
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant,
                maxLines = 1,
              )
            } else if (reseller.notes.isNotBlank()) {
              Text(
                text = reseller.notes,
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }

        Row {
          IconButton(
            onClick = { onShowReceipt(reseller) },
            modifier = Modifier.size(48.dp).testTag("reseller_receipt_${reseller.id}"),
          ) {
            Icon(
              imageVector = Icons.Filled.ReceiptLong,
              contentDescription = "Enviar comprobante de pago",
              tint = colorScheme.tertiary,
              modifier = Modifier.size(18.dp),
            )
          }
          IconButton(
            onClick = { onSendPaymentInfo(reseller) },
            modifier = Modifier.size(48.dp).testTag("reseller_payment_info_${reseller.id}"),
          ) {
            Icon(
              imageVector = Icons.Filled.AccountBalance,
              contentDescription = "Enviar datos de cobro (Alias / CBU)",
              tint = colorScheme.primary,
              modifier = Modifier.size(18.dp),
            )
          }
          IconButton(onClick = { onEdit(reseller) }, modifier = Modifier.size(48.dp)) {
            Icon(
              imageVector = Icons.Filled.Edit,
              contentDescription = "Editar revendedor",
              modifier = Modifier.size(18.dp),
            )
          }
          IconButton(onClick = { onDelete(reseller) }, modifier = Modifier.size(48.dp)) {
            Icon(
              imageVector = Icons.Filled.DeleteOutline,
              contentDescription = "Eliminar revendedor",
              tint = colorScheme.error,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }

      // Expiration / 30-day cycle status banner
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .background(statusBg.copy(alpha = 0.65f), ResellerBannerShape)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.Event,
          contentDescription = null,
          tint = statusFg,
          modifier = Modifier.size(16.dp),
        )
        Text(
          text = item.statusText,
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Medium,
          color = statusFg,
        )
      }

      // 3-part breakdown: Créditos | Precio c/u | Total
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .background(colorScheme.surfaceVariant.copy(alpha = 0.45f), ResellerInnerShape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Créditos",
            style = MaterialTheme.typography.labelSmall,
            color = colorScheme.onSurfaceVariant,
          )
          Text(
            text = "${reseller.creditsCount}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
        }
        Column(
          modifier = Modifier.weight(1f),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text(
            text = "Valor c/u",
            style = MaterialTheme.typography.labelSmall,
            color = colorScheme.onSurfaceVariant,
          )
          Text(
            text = item.unitPriceFormatted,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
          )
        }
        Column(
          modifier = Modifier.weight(1.1f),
          horizontalAlignment = Alignment.End,
        ) {
          Text(
            text = "Total",
            style = MaterialTheme.typography.labelSmall,
            color = colorScheme.onSurfaceVariant,
          )
          Text(
            text = item.totalFormatted,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colorScheme.primary,
          )
        }
      }

      if (reseller.notes.isNotBlank() && reseller.phone.isNotBlank()) {
        Text(
          text = reseller.notes,
          style = MaterialTheme.typography.bodySmall,
          color = colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        FilledTonalIconButton(
          onClick = {
            if (reseller.creditsCount > 0L) {
              onAdjustCredits(reseller, reseller.creditsCount - 1L)
            }
          },
          enabled = reseller.creditsCount > 0L,
          modifier = Modifier.size(48.dp).testTag("reseller_minus_${reseller.id}"),
        ) {
          Icon(
            imageVector = Icons.Filled.Remove,
            contentDescription = "Restar 1 crédito",
          )
        }
        FilledTonalIconButton(
          onClick = {
            onAdjustCredits(reseller, (reseller.creditsCount + 1L).coerceAtMost(1_000_000L))
          },
          modifier = Modifier.size(48.dp).testTag("reseller_plus_${reseller.id}"),
        ) {
          Icon(
            imageVector = Icons.Filled.Add,
            contentDescription = "Sumar 1 crédito",
          )
        }
        FilledTonalButton(
          onClick = { onRenew30Days(reseller) },
          modifier = Modifier.weight(1f).testTag("reseller_renew_${reseller.id}"),
          contentPadding = PaddingValues(horizontal = 8.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.Autorenew,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text("+30 días", maxLines = 1)
        }
        OutlinedButton(
          onClick = { onSendWhatsApp(reseller) },
          modifier = Modifier.weight(1f),
          contentPadding = PaddingValues(horizontal = 8.dp),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.Send,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text("WhatsApp", maxLines = 1)
        }
      }
  }
}
