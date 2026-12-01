package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.PriceChange
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.VpnAccount
import com.example.ui.viewmodel.MainViewModel
import com.example.util.Formatters

private enum class BulkPriceScope {
  SELECTED,
  GROUP,
  INDIVIDUAL,
  ALL_ACTIVE,
}

private enum class BulkPriceMode(val label: String) {
  FIXED("Monto fijo ($)"),
  PERCENT("Aumento (%)"),
}

@Composable
fun BulkPriceUpdateDialog(
  allAccounts: List<VpnAccount>,
  preselectedIds: Set<String> = emptySet(),
  onApply: (targets: List<VpnAccount>, fixedAmount: Double?, percentDelta: Double?) -> Unit,
  onDismiss: () -> Unit,
) {
  val activeAccounts = remember(allAccounts) { allAccounts.filter { !it.archived } }
  val groupAccounts = remember(activeAccounts) { activeAccounts.filter { it.isGroupClient } }
  val individualAccounts = remember(activeAccounts) { activeAccounts.filter { !it.isGroupClient } }
  val selectedAccounts =
    remember(activeAccounts, preselectedIds) {
      if (preselectedIds.isEmpty()) emptyList()
      else activeAccounts.filter { it.id in preselectedIds }
    }

  val initialScope =
    remember(selectedAccounts.size, groupAccounts.size) {
      when {
        selectedAccounts.isNotEmpty() -> BulkPriceScope.SELECTED
        groupAccounts.isNotEmpty() -> BulkPriceScope.GROUP
        else -> BulkPriceScope.ALL_ACTIVE
      }
    }

  var scope by rememberSaveable { mutableStateOf(initialScope) }
  var mode by rememberSaveable { mutableStateOf(BulkPriceMode.FIXED) }
  var fixedText by rememberSaveable { mutableStateOf("") }
  var percentText by rememberSaveable { mutableStateOf("15") }

  val targets =
    remember(scope, activeAccounts, groupAccounts, individualAccounts, selectedAccounts) {
      when (scope) {
        BulkPriceScope.SELECTED -> selectedAccounts
        BulkPriceScope.GROUP -> groupAccounts
        BulkPriceScope.INDIVIDUAL -> individualAccounts
        BulkPriceScope.ALL_ACTIVE -> activeAccounts
      }
    }

  val parsedFixed =
    if (mode == BulkPriceMode.FIXED) {
      fixedText.replace(",", ".").toDoubleOrNull()?.takeIf { it >= 0.0 }
    } else null
  val parsedPercent =
    if (mode == BulkPriceMode.PERCENT) {
      percentText.replace(",", ".").toDoubleOrNull()?.takeIf { it > -100.0 && it <= 1000.0 }
    } else null

  val previewUpdates =
    remember(targets, parsedFixed, parsedPercent) {
      MainViewModel.computeBulkPriceUpdates(targets, parsedFixed, parsedPercent).toMap()
    }

  val canApply = targets.isNotEmpty() && previewUpdates.isNotEmpty()

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Card(
      modifier =
        Modifier.fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 20.dp)
          .widthIn(max = 500.dp)
          .testTag("bulk_price_dialog"),
      shape = MaterialTheme.shapes.large,
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        AlbicelesteRibbonStripe(height = 5.dp, showSunBadge = true)
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .verticalScroll(rememberScrollState())
              .padding(18.dp),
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
                  imageVector = Icons.Filled.PriceChange,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onPrimaryContainer,
                  modifier = Modifier.size(22.dp),
                )
              }
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Actualizar precios",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "Modificá cuotas en masa por segmento o porcentaje",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            IconButton(
              onClick = onDismiss,
              modifier = Modifier.testTag("bulk_price_close_button"),
            ) {
              Icon(Icons.Filled.Close, contentDescription = "Cerrar ajuste de precios")
            }
          }

          Text(
            text = "1. ¿A qué clientes aplicar?",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold,
          )
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            if (selectedAccounts.isNotEmpty()) {
              FilterChip(
                selected = scope == BulkPriceScope.SELECTED,
                onClick = { scope = BulkPriceScope.SELECTED },
                label = { Text("Seleccionados (${selectedAccounts.size})") },
                modifier = Modifier.testTag("bulk_price_scope_selected"),
              )
            }
            FilterChip(
              selected = scope == BulkPriceScope.GROUP,
              onClick = { scope = BulkPriceScope.GROUP },
              label = { Text("Solo Grupo (${groupAccounts.size})") },
              modifier = Modifier.testTag("bulk_price_scope_group"),
            )
            FilterChip(
              selected = scope == BulkPriceScope.INDIVIDUAL,
              onClick = { scope = BulkPriceScope.INDIVIDUAL },
              label = { Text("Individuales (${individualAccounts.size})") },
              modifier = Modifier.testTag("bulk_price_scope_individual"),
            )
            FilterChip(
              selected = scope == BulkPriceScope.ALL_ACTIVE,
              onClick = { scope = BulkPriceScope.ALL_ACTIVE },
              label = { Text("Todos activos (${activeAccounts.size})") },
              modifier = Modifier.testTag("bulk_price_scope_all"),
            )
          }

          Text(
            text = "2. Tipo de ajuste",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            BulkPriceMode.entries.forEach { item ->
              FilterChip(
                selected = mode == item,
                onClick = { mode = item },
                leadingIcon = {
                  Icon(
                    imageVector =
                      if (item == BulkPriceMode.FIXED) Icons.Filled.AttachMoney
                      else Icons.Filled.Percent,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                  )
                },
                label = { Text(item.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.weight(1f).testTag("bulk_price_mode_${item.name.lowercase()}"),
              )
            }
          }

          if (mode == BulkPriceMode.FIXED) {
            OutlinedTextField(
              value = fixedText,
              onValueChange = { fixedText = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' }.take(12) },
              label = { Text("Nuevo monto fijo ($)") },
              placeholder = { Text("Ej. 4500 o 9000") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
              singleLine = true,
              modifier = Modifier.fillMaxWidth().testTag("bulk_price_fixed_input"),
            )
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              listOf("4000" to "$4.000", "5000" to "$5.000", "8000" to "$8.000", "10000" to "$10.000")
                .forEach { (raw, label) ->
                  AssistChip(
                    onClick = { fixedText = raw },
                    label = { Text(label) },
                  )
                }
            }
          } else {
            OutlinedTextField(
              value = percentText,
              onValueChange = {
                percentText = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' || ch == '-' }.take(8)
              },
              label = { Text("Porcentaje de ajuste (%)") },
              placeholder = { Text("Ej. 15 para +15% o -10 para descuento") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
              singleLine = true,
              modifier = Modifier.fillMaxWidth().testTag("bulk_price_percent_input"),
            )
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              listOf("10" to "+10%", "15" to "+15%", "20" to "+20%", "25" to "+25%")
                .forEach { (raw, label) ->
                  AssistChip(
                    onClick = { percentText = raw },
                    label = { Text(label) },
                  )
                }
            }
          }

          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

          Column(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text =
                if (targets.isEmpty()) {
                  "No hay clientes en el grupo seleccionado."
                } else if (previewUpdates.isEmpty()) {
                  "Ingresá un monto o porcentaje válido para ver la vista previa."
                } else {
                  "Se actualizarán ${targets.size} cliente(s) activo(s):"
                },
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurface,
            )
            if (previewUpdates.isNotEmpty()) {
              targets.take(3).forEach { vpn ->
                val nextVal = previewUpdates[vpn.id] ?: vpn.amountToCharge
                Text(
                  text = "• ${vpn.clientName}: ${Formatters.formatCurrency(vpn.amountToCharge)} → ${Formatters.formatCurrency(nextVal)}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              if (targets.size > 3) {
                Text(
                  text = "... y ${targets.size - 3} cliente(s) más.",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            OutlinedButton(
              onClick = onDismiss,
              modifier = Modifier.weight(1f),
            ) {
              Text("Cancelar")
            }
            Button(
              onClick = { onApply(targets, parsedFixed, parsedPercent) },
              enabled = canApply,
              modifier = Modifier.weight(1.25f).testTag("bulk_price_apply_button"),
            ) {
              Text(
                text = if (targets.isNotEmpty()) "Aplicar (${targets.size})" else "Aplicar",
                maxLines = 1,
              )
            }
          }
        }
      }
    }
  }
}
