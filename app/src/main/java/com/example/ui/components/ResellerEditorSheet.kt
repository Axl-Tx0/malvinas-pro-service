package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.ProfileType
import com.example.data.model.Reseller
import com.example.data.model.ServicePlan
import com.example.ui.theme.ArgCelesteBright
import com.example.ui.theme.ArgNightBg
import com.example.ui.theme.ArgNightBorder
import com.example.ui.theme.ArgNightSurface
import com.example.ui.theme.ArgSolBorder
import com.example.ui.theme.ArgSolContainerDark
import com.example.ui.theme.CoralExpense
import com.example.ui.theme.DarkTextPrimary
import com.example.ui.theme.DarkTextSecondary
import com.example.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResellerEditorSheet(
  existing: Reseller?,
  defaultProfile: ProfileType,
  savedPlans: List<ServicePlan> = emptyList(),
  onManagePlans: () -> Unit = {},
  onSave: (ProfileType, String, String, Long, Double, Long, String) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val profile = ProfileType.PREMIUM
  var name by remember { mutableStateOf(existing?.name ?: "") }
  var phone by remember { mutableStateOf(existing?.phone ?: "") }
  var creditsText by remember {
    mutableStateOf(
      if (existing != null) existing.creditsCount.toString() else "10"
    )
  }
  var priceText by remember {
    mutableStateOf(
      if (existing != null && existing.pricePerCredit > 0.0) {
        existing.pricePerCredit.toBigDecimal().stripTrailingZeros().toPlainString()
      } else {
        ""
      }
    )
  }
  var expirationMillis by remember {
    mutableLongStateOf(
      existing?.expirationMillis?.takeIf { it > 0L }
        ?: Formatters.addDaysLocalNoon(System.currentTimeMillis(), 30)
    )
  }
  var notes by remember { mutableStateOf(existing?.notes ?: "") }
  var showDatePicker by remember { mutableStateOf(false) }
  var validationError by remember { mutableStateOf<String?>(null) }

  val parsedCredits = creditsText.toLongOrNull()?.coerceAtLeast(0L) ?: 0L
  val parsedPrice = priceText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
  val liveTotal = parsedCredits * parsedPrice

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = ArgNightSurface,
    contentColor = DarkTextPrimary,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp)
          .navigationBarsPadding()
          .imePadding()
          .padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.Storefront,
            contentDescription = null,
            tint = ArgCelesteBright,
            modifier = Modifier.size(26.dp),
          )
          Text(
            text = if (existing == null) "Nuevo revendedor" else "Editar revendedor",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = DarkTextPrimary,
          )
        }
        IconButton(onClick = onDismiss) {
          Icon(
            imageVector = Icons.Filled.Close,
            contentDescription = "Cerrar",
            tint = ArgCelesteBright,
          )
        }
      }

      OutlinedTextField(
        value = name,
        onValueChange = {
          name = it.take(80)
          validationError = null
        },
        label = { Text("Nombre del revendedor") },
        placeholder = { Text("Ej. Lucas Pérez") },
        leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
        singleLine = true,
        shape = MalvinasStyles.FieldShape,
        colors = MalvinasStyles.textFieldColors(),
        modifier = Modifier.fillMaxWidth().testTag("reseller_name_input"),
      )

      OutlinedTextField(
        value = phone,
        onValueChange = { phone = it.take(30) },
        label = { Text("WhatsApp / Teléfono (opcional)") },
        placeholder = { Text("Ej. +5491155551234") },
        leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        singleLine = true,
        shape = MalvinasStyles.FieldShape,
        colors = MalvinasStyles.textFieldColors(),
        modifier = Modifier.fillMaxWidth().testTag("reseller_phone_input"),
      )

      val resellerPlans =
        remember(savedPlans) { savedPlans.filter { it.targetType == ServicePlan.TARGET_RESELLER } }
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "Precios por crédito guardados",
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = DarkTextPrimary,
        )
        TextButton(
          onClick = onManagePlans,
          modifier = Modifier.testTag("reseller_editor_manage_plans_button"),
        ) {
          Text(
            text = if (resellerPlans.isEmpty()) "+ Crear precios" else "Gestionar",
            color = ArgCelesteBright,
            fontWeight = FontWeight.SemiBold,
          )
        }
      }
      if (resellerPlans.isNotEmpty()) {
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          resellerPlans.forEach { plan ->
            MalvinasGoldPillChip(
              label = "${plan.name} · ${Formatters.formatCurrency(plan.price)} c/u",
              selected = false,
              leadingIcon = Icons.Filled.LocalOffer,
              onClick = {
                priceText = plan.price.toBigDecimal().stripTrailingZeros().toPlainString()
                validationError = null
              },
              modifier = Modifier.testTag("reseller_plan_chip_${plan.id}"),
            )
          }
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = creditsText,
          onValueChange = { raw ->
            creditsText = raw.filter { it.isDigit() }.take(7)
            validationError = null
          },
          label = { Text("Créditos") },
          placeholder = { Text("0") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          shape = MalvinasStyles.FieldShape,
          colors = MalvinasStyles.textFieldColors(),
          modifier = Modifier.weight(1f).testTag("reseller_credits_input"),
        )
        OutlinedTextField(
          value = priceText,
          onValueChange = { raw ->
            priceText = raw.replace(",", ".")
            validationError = null
          },
          label = { Text("Precio c/u ($)") },
          placeholder = { Text("1500") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          singleLine = true,
          shape = MalvinasStyles.FieldShape,
          colors = MalvinasStyles.textFieldColors(),
          modifier = Modifier.weight(1f).testTag("reseller_price_input"),
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        listOf(5L, 10L, 20L, 50L, 100L).forEach { addAmount ->
          MalvinasGoldPillChip(
            label = "+$addAmount créditos",
            selected = false,
            onClick = {
              val current = creditsText.toLongOrNull() ?: 0L
              creditsText = (current + addAmount).coerceAtMost(1_000_000L).toString()
            },
          )
        }
      }

      OutlinedTextField(
        value = Formatters.formatDate(expirationMillis),
        onValueChange = {},
        readOnly = true,
        label = { Text("Vencimiento de créditos (cada 30 días)") },
        trailingIcon = {
          IconButton(
            onClick = { showDatePicker = true },
            modifier = Modifier.testTag("reseller_pick_date_button"),
          ) {
            Icon(
              Icons.Filled.CalendarMonth,
              contentDescription = "Elegir vencimiento",
              tint = ArgCelesteBright,
            )
          }
        },
        shape = MalvinasStyles.FieldShape,
        colors = MalvinasStyles.textFieldColors(),
        modifier = Modifier.fillMaxWidth(),
      )

      val daysUntil = Formatters.daysUntilLocalDay(expirationMillis)
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          ResellerCycleChip(
            label = "+15 días",
            selected = daysUntil == 15,
            onClick = { expirationMillis = Formatters.addDaysLocalNoon(System.currentTimeMillis(), 15) },
            modifier = Modifier.weight(1f),
          )
          ResellerCycleChip(
            label = "+30 días (ciclo)",
            selected = daysUntil == 30,
            onClick = { expirationMillis = Formatters.addDaysLocalNoon(System.currentTimeMillis(), 30) },
            modifier = Modifier.weight(1f),
          )
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          ResellerCycleChip(
            label = "+60 días",
            selected = daysUntil == 60,
            onClick = { expirationMillis = Formatters.addDaysLocalNoon(System.currentTimeMillis(), 60) },
            modifier = Modifier.weight(1f),
          )
          Surface(
            onClick = { showDatePicker = true },
            shape = RoundedCornerShape(12.dp),
            color = ArgNightBg,
            border = BorderStroke(1.dp, ArgNightBorder),
            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center,
            ) {
              Icon(
                imageVector = Icons.Filled.CalendarMonth,
                contentDescription = null,
                tint = ArgCelesteBright,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.size(6.dp))
              Text(
                text = "Calendario",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = DarkTextPrimary,
              )
            }
          }
        }
      }

      Surface(
        modifier = Modifier.fillMaxWidth().testTag("reseller_live_total_card"),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF042230),
        border = BorderStroke(1.dp, ArgNightBorder),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f),
          ) {
            MalvinasSectionIconBadge(
              icon = Icons.Filled.Calculate,
              tint = ArgCelesteBright,
              containerColor = Color(0xFF063A59),
              size = 40.dp,
              iconSize = 20.dp,
            )
            Column {
              Text(
                text = "Total de sus créditos",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = DarkTextPrimary,
              )
              Text(
                text =
                  "$parsedCredits × ${Formatters.formatCurrency(parsedPrice)} c/u · Vence ${Formatters.formatDate(expirationMillis)}",
                style = MaterialTheme.typography.bodySmall,
                color = DarkTextSecondary,
              )
            }
          }
          Text(
            text = Formatters.formatCurrency(liveTotal),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = ArgCelesteBright,
          )
        }
      }

      OutlinedTextField(
        value = notes,
        onValueChange = { notes = it.take(300) },
        label = { Text("Notas (opcional)") },
        leadingIcon = { Icon(Icons.Filled.Description, contentDescription = null) },
        maxLines = 2,
        shape = MalvinasStyles.FieldShape,
        colors = MalvinasStyles.textFieldColors(),
        modifier = Modifier.fillMaxWidth(),
      )

      if (validationError != null) {
        Text(
          text = validationError!!,
          color = CoralExpense,
          style = MaterialTheme.typography.bodySmall,
        )
      }

      Spacer(modifier = Modifier.height(2.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        MalvinasOutlinedCyanButton(
          text = "Cancelar",
          onClick = onDismiss,
          modifier = Modifier.weight(1f),
        )
        MalvinasCyanButton(
          text = "Guardar",
          onClick = {
            val credits = creditsText.toLongOrNull()
            val price = priceText.toDoubleOrNull()
            when {
              name.isBlank() -> validationError = "Ingresá el nombre del revendedor."
              credits == null || credits < 0L ->
                validationError = "Ingresá una cantidad válida de créditos."
              price == null || price < 0.0 ->
                validationError = "Ingresá cuánto sale cada crédito."
              else ->
                onSave(
                  profile,
                  name.trim(),
                  phone.trim(),
                  credits.coerceAtMost(1_000_000L),
                  price.coerceAtMost(1_000_000_000.0),
                  expirationMillis,
                  notes.trim(),
                )
            }
          },
          modifier = Modifier.weight(1f).testTag("reseller_save_button"),
        )
      }
    }
  }

  if (showDatePicker) {
    LocalDatePickerModal(
      initialMillis = expirationMillis,
      onDateSelected = {
        expirationMillis = it
        showDatePicker = false
      },
      onDismiss = { showDatePicker = false },
    )
  }
}

@Composable
private fun ResellerCycleChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(12.dp),
    color = if (selected) ArgSolContainerDark else ArgNightBg,
    border = BorderStroke(1.dp, if (selected) ArgSolBorder else ArgNightBorder),
    modifier = modifier.heightIn(min = 48.dp),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
        color = if (selected) Color(0xFFFFF4CC) else DarkTextPrimary,
        maxLines = 1,
      )
    }
  }
}
