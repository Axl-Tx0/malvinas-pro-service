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
          .padding(horizontal = 14.dp)
          .navigationBarsPadding()
          .imePadding()
          .padding(bottom = 14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.Storefront,
            contentDescription = null,
            tint = ArgCelesteBright,
            modifier = Modifier.size(22.dp),
          )
          Text(
            text = if (existing == null) "Nuevo revendedor" else "Editar revendedor",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = DarkTextPrimary,
          )
        }
        IconButton(
          onClick = onDismiss,
          modifier = Modifier.size(34.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.Close,
            contentDescription = "Cerrar",
            tint = ArgCelesteBright,
            modifier = Modifier.size(20.dp),
          )
        }
      }

      MalvinasCompactTextField(
        value = name,
        onValueChange = {
          name = it.take(80)
          validationError = null
        },
        placeholder = "Nombre del revendedor",
        leadingIcon = Icons.Filled.Person,
        showLeadingDivider = true,
        minHeight = 39.dp,
        modifier = Modifier.testTag("reseller_name_input"),
      )

      MalvinasCompactTextField(
        value = phone,
        onValueChange = { phone = it.take(30) },
        placeholder = "WhatsApp / Teléfono (opcional)",
        leadingIcon = Icons.Filled.Phone,
        showLeadingDivider = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        minHeight = 39.dp,
        modifier = Modifier.testTag("reseller_phone_input"),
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
          contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp, vertical = 2.dp),
          modifier = Modifier.height(28.dp).testTag("reseller_editor_manage_plans_button"),
        ) {
          Text(
            text = if (resellerPlans.isEmpty()) "+ Crear precios" else "Gestionar",
            style = MaterialTheme.typography.labelMedium,
            color = ArgCelesteBright,
            fontWeight = FontWeight.SemiBold,
          )
        }
      }
      if (resellerPlans.isNotEmpty()) {
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          resellerPlans.forEach { plan ->
            MalvinasGoldPillChip(
              label = "${plan.name} · ${Formatters.formatCurrency(plan.price)} c/u",
              selected = false,
              leadingIcon = Icons.Filled.LocalOffer,
              minHeight = 29.dp,
              horizontalPadding = 10.dp,
              verticalPadding = 3.dp,
              onClick = {
                priceText = plan.price.toBigDecimal().stripTrailingZeros().toPlainString()
                validationError = null
              },
              modifier = Modifier.testTag("reseller_plan_chip_${plan.id}"),
            )
          }
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = "Créditos",
            style = MaterialTheme.typography.labelSmall,
            color = DarkTextSecondary,
          )
          MalvinasCompactTextField(
            value = creditsText,
            onValueChange = { raw ->
              creditsText = raw.filter { it.isDigit() }.take(7)
              validationError = null
            },
            placeholder = "0",
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            minHeight = 38.dp,
            modifier = Modifier.testTag("reseller_credits_input"),
          )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = "Precio c/u ($)",
            style = MaterialTheme.typography.labelSmall,
            color = DarkTextSecondary,
          )
          MalvinasCompactTextField(
            value = priceText,
            onValueChange = { raw ->
              priceText = raw.replace(",", ".")
              validationError = null
            },
            placeholder = "1500",
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            minHeight = 38.dp,
            modifier = Modifier.testTag("reseller_price_input"),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        listOf(5L, 10L, 20L, 50L, 100L).forEach { addAmount ->
          MalvinasGoldPillChip(
            label = "+$addAmount créditos",
            selected = false,
            minHeight = 29.dp,
            horizontalPadding = 10.dp,
            verticalPadding = 3.dp,
            onClick = {
              val current = creditsText.toLongOrNull() ?: 0L
              creditsText = (current + addAmount).coerceAtMost(1_000_000L).toString()
            },
          )
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = "Vencimiento de créditos (cada 30 días)",
          style = MaterialTheme.typography.labelSmall,
          color = DarkTextSecondary,
        )
        MalvinasCompactTextField(
          value = Formatters.formatDate(expirationMillis),
          onValueChange = {},
          readOnly = true,
          minHeight = 38.dp,
          onClickWhenReadOnly = { showDatePicker = true },
          trailingContent = {
            IconButton(
              onClick = { showDatePicker = true },
              modifier = Modifier.size(28.dp).testTag("reseller_pick_date_button"),
            ) {
              Icon(
                Icons.Filled.CalendarMonth,
                contentDescription = "Elegir vencimiento",
                tint = ArgCelesteBright,
                modifier = Modifier.size(18.dp),
              )
            }
          },
        )
      }

      val daysUntil = Formatters.daysUntilLocalDay(expirationMillis)
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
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
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          ResellerCycleChip(
            label = "+60 días",
            selected = daysUntil == 60,
            onClick = { expirationMillis = Formatters.addDaysLocalNoon(System.currentTimeMillis(), 60) },
            modifier = Modifier.weight(1f),
          )
          Surface(
            onClick = { showDatePicker = true },
            shape = RoundedCornerShape(10.dp),
            color = ArgNightBg,
            border = BorderStroke(1.dp, ArgNightBorder),
            modifier = Modifier.weight(1f).height(34.dp),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center,
            ) {
              Icon(
                imageVector = Icons.Filled.CalendarMonth,
                contentDescription = null,
                tint = ArgCelesteBright,
                modifier = Modifier.size(15.dp),
              )
              Spacer(modifier = Modifier.size(5.dp))
              Text(
                text = "Calendario",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = DarkTextPrimary,
              )
            }
          }
        }
      }

      Surface(
        modifier = Modifier.fillMaxWidth().testTag("reseller_live_total_card"),
        shape = RoundedCornerShape(11.dp),
        color = Color(0xFF042230),
        border = BorderStroke(1.dp, ArgNightBorder),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f),
          ) {
            MalvinasSectionIconBadge(
              icon = Icons.Filled.Calculate,
              tint = ArgCelesteBright,
              containerColor = Color(0xFF063A59),
              size = 32.dp,
              iconSize = 17.dp,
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
                style = MaterialTheme.typography.labelSmall,
                color = DarkTextSecondary,
              )
            }
          }
          Text(
            text = Formatters.formatCurrency(liveTotal),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = ArgCelesteBright,
          )
        }
      }

      MalvinasCompactTextField(
        value = notes,
        onValueChange = { notes = it.take(300) },
        placeholder = "Notas (opcional)",
        leadingIcon = Icons.Filled.Description,
        showLeadingDivider = true,
        singleLine = false,
        maxLines = 2,
        minHeight = 46.dp,
      )

      if (validationError != null) {
        Text(
          text = validationError!!,
          color = CoralExpense,
          style = MaterialTheme.typography.bodySmall,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        MalvinasOutlinedCyanButton(
          text = "Cancelar",
          onClick = onDismiss,
          minHeight = 42.dp,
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
          minHeight = 42.dp,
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
    shape = RoundedCornerShape(10.dp),
    color = if (selected) ArgSolContainerDark else ArgNightBg,
    border = BorderStroke(1.dp, if (selected) ArgSolBorder else ArgNightBorder),
    modifier = modifier.height(34.dp),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
        color = if (selected) Color(0xFFFFF4CC) else DarkTextPrimary,
        maxLines = 1,
      )
    }
  }
}
