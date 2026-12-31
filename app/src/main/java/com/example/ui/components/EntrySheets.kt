package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAddAlt1
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.FinancialTransaction
import com.example.data.model.ProfileType
import com.example.data.model.ServicePlan
import com.example.data.model.TransactionType
import com.example.data.model.VpnAccount
import com.example.ui.theme.ArgCelesteBright
import com.example.ui.theme.ArgNightBg
import com.example.ui.theme.ArgNightBorder
import com.example.ui.theme.ArgNightSurface
import com.example.ui.theme.ArgSolBorder
import com.example.ui.theme.ArgSolContainerDark
import com.example.ui.theme.ArgSolGold
import com.example.ui.theme.CoralContainerDark
import com.example.ui.theme.CoralExpense
import com.example.ui.theme.DarkTextPrimary
import com.example.ui.theme.DarkTextSecondary
import com.example.ui.theme.EmeraldContainerDark
import com.example.ui.theme.EmeraldIncome
import com.example.util.Formatters
import java.util.Calendar
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TransactionEditorSheet(
  existing: FinancialTransaction?,
  defaultProfile: ProfileType,
  onSave: (ProfileType, TransactionType, String, String, Double, Long, String) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val profile = ProfileType.PREMIUM
  var txType by remember {
    mutableStateOf(existing?.let { TransactionType.fromId(it.type) } ?: TransactionType.INCOME)
  }
  var title by remember { mutableStateOf(existing?.title ?: "") }
  var category by remember { mutableStateOf(existing?.category ?: "Servicios") }
  var amountText by remember {
    mutableStateOf(if (existing != null && existing.amount > 0) existing.amount.toBigDecimal().stripTrailingZeros().toPlainString() else "")
  }
  var dateMillis by remember { mutableLongStateOf(existing?.dateMillis ?: System.currentTimeMillis()) }
  var notes by remember { mutableStateOf(existing?.notes ?: "") }
  var showDatePicker by remember { mutableStateOf(false) }
  var validationError by remember { mutableStateOf<String?>(null) }

  val categoryOptions =
    if (txType == TransactionType.INCOME) {
      listOf("Servicios", "Clientes", "Instalación", "Soporte", "Otros")
    } else {
      listOf("Servidores", "Internet", "Insumos", "Impuestos", "Otros")
    }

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
            imageVector = Icons.Filled.AccountBalanceWallet,
            contentDescription = null,
            tint = ArgCelesteBright,
            modifier = Modifier.size(24.dp),
          )
          Text(
            text = if (existing == null) "Nuevo movimiento" else "Editar movimiento",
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

      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        MalvinasGoldPillChip(
          label = "Ingreso (+)",
          selected = txType == TransactionType.INCOME,
          onClick = {
            txType = TransactionType.INCOME
            if (category !in listOf("Servicios", "Clientes", "Instalación", "Soporte", "Otros")) {
              category = "Servicios"
            }
          },
          selectedContainerColor = EmeraldContainerDark,
          selectedBorderColor = EmeraldIncome,
          selectedContentColor = Color(0xFFD2F9E6),
          modifier = Modifier.weight(1f).testTag("tx_type_income"),
        )
        MalvinasGoldPillChip(
          label = "Gasto (-)",
          selected = txType == TransactionType.EXPENSE,
          onClick = {
            txType = TransactionType.EXPENSE
            if (category !in listOf("Servidores", "Internet", "Insumos", "Impuestos", "Otros")) {
              category = "Servidores"
            }
          },
          selectedContainerColor = CoralContainerDark,
          selectedBorderColor = CoralExpense,
          selectedContentColor = Color(0xFFFFD6DC),
          modifier = Modifier.weight(1f).testTag("tx_type_expense"),
        )
      }

      OutlinedTextField(
        value = title,
        onValueChange = {
          title = it.take(100)
          validationError = null
        },
        label = { Text("Concepto o descripción") },
        placeholder = { Text("Ej. Pago cliente Juan / Servidor VPS") },
        singleLine = true,
        shape = MalvinasStyles.FieldShape,
        colors = MalvinasStyles.textFieldColors(),
        modifier = Modifier.fillMaxWidth().testTag("tx_title_input"),
      )

      OutlinedTextField(
        value = amountText,
        onValueChange = {
          amountText = it.replace(",", ".")
          validationError = null
        },
        label = { Text("Monto ($)") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        shape = MalvinasStyles.FieldShape,
        colors = MalvinasStyles.textFieldColors(),
        modifier = Modifier.fillMaxWidth().testTag("tx_amount_input"),
      )

      Text(
        text = "Categoría",
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        color = DarkTextSecondary,
      )
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        categoryOptions.forEach { option ->
          MalvinasGoldPillChip(
            label = option,
            selected = category == option,
            onClick = { category = option },
          )
        }
      }

      OutlinedTextField(
        value = Formatters.formatDate(dateMillis),
        onValueChange = {},
        readOnly = true,
        label = { Text("Fecha") },
        trailingIcon = {
          IconButton(onClick = { showDatePicker = true }) {
            Icon(
              Icons.Filled.CalendarMonth,
              contentDescription = "Elegir fecha",
              tint = ArgCelesteBright,
            )
          }
        },
        shape = MalvinasStyles.FieldShape,
        colors = MalvinasStyles.textFieldColors(),
        modifier = Modifier.fillMaxWidth(),
      )

      OutlinedTextField(
        value = notes,
        onValueChange = { notes = it.take(300) },
        label = { Text("Notas (opcional)") },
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

      Row(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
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
            val amount = amountText.toDoubleOrNull()
            when {
              title.isBlank() -> validationError = "Ingresá un concepto."
              amount == null || amount <= 0.0 -> validationError = "Ingresá un monto mayor a 0."
              else -> onSave(profile, txType, title.trim(), category, amount, dateMillis, notes.trim())
            }
          },
          modifier = Modifier.weight(1f).testTag("tx_save_button"),
        )
      }
    }
  }

  if (showDatePicker) {
    LocalDatePickerModal(
      initialMillis = dateMillis,
      onDateSelected = {
        dateMillis = it
        showDatePicker = false
      },
      onDismiss = { showDatePicker = false },
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VpnEditorSheet(
  existing: VpnAccount?,
  defaultProfile: ProfileType,
  savedPlans: List<ServicePlan> = emptyList(),
  existingClients: List<VpnAccount> = emptyList(),
  onManagePlans: () -> Unit = {},
  onSave: (ProfileType, String, String, String, String, Double, Long, Boolean, Boolean, Long, String, String, String, String, String) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val profile = ProfileType.PREMIUM
  var clientSegment by remember {
    mutableStateOf(VpnAccount.normalizeSegment(existing?.clientSegment))
  }
  var clientName by remember { mutableStateOf(existing?.clientName ?: "") }
  var clientPhone by remember { mutableStateOf(existing?.clientPhone ?: "") }
  var vpnUsername by remember { mutableStateOf(existing?.vpnUsername ?: "") }
  var planName by remember { mutableStateOf(existing?.planName ?: "Plan Mensual 30 días") }
  var amountText by remember {
    mutableStateOf(
      if (existing != null && existing.amountToCharge > 0) {
        existing.amountToCharge.toBigDecimal().stripTrailingZeros().toPlainString()
      } else if (existing == null) {
        VpnAccount.DEFAULT_INDIVIDUAL_FEE.toBigDecimal().stripTrailingZeros().toPlainString()
      } else {
        ""
      }
    )
  }
  var expirationMillis by remember {
    mutableLongStateOf(
      existing?.expirationMillis
        ?: Formatters.addDaysLocalNoon(System.currentTimeMillis(), 30)
    )
  }
  var isPaid by remember { mutableStateOf(existing?.isPaid ?: false) }
  var notifyOneDayBefore by remember { mutableStateOf(existing?.notifyOneDayBefore ?: true) }
  var hasPaymentPromise by remember { mutableStateOf((existing?.paymentPromiseMillis ?: 0L) > 0L) }
  var promiseMillis by remember {
    mutableLongStateOf(
      existing?.paymentPromiseMillis?.takeIf { it > 0L }
        ?: Formatters.addDaysLocalNoon(System.currentTimeMillis(), 1)
    )
  }
  var promiseNote by remember { mutableStateOf(existing?.paymentPromiseNote ?: "") }
  var statusTag by remember { mutableStateOf(existing?.statusTag ?: "") }
  var referredBy by remember { mutableStateOf(existing?.referredBy ?: "") }
  var notes by remember { mutableStateOf(existing?.notes ?: "") }
  var showDatePicker by remember { mutableStateOf(false) }
  var showPromiseDatePicker by remember { mutableStateOf(false) }
  var validationError by remember { mutableStateOf<String?>(null) }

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
            imageVector = Icons.Filled.PersonAddAlt1,
            contentDescription = null,
            tint = ArgCelesteBright,
            modifier = Modifier.size(26.dp),
          )
          Text(
            text = if (existing == null) "Nuevo cliente" else "Editar cliente",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = DarkTextPrimary,
          )
        }
        IconButton(onClick = onDismiss) {
          Icon(
            imageVector = Icons.Filled.Close,
            contentDescription = "Cerrar",
            tint = DarkTextPrimary,
          )
        }
      }

      OutlinedTextField(
        value = clientName,
        onValueChange = {
          clientName = it.take(80)
          validationError = null
        },
        label = { Text("Nombre del cliente") },
        placeholder = { Text("Ej. Sofía Ruiz") },
        leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
        singleLine = true,
        shape = MalvinasStyles.FieldShape,
        colors = MalvinasStyles.textFieldColors(),
        modifier = Modifier.fillMaxWidth().testTag("vpn_client_name_input"),
      )

      OutlinedTextField(
        value = clientPhone,
        onValueChange = { clientPhone = it.take(30) },
        label = { Text("WhatsApp / Teléfono (opcional)") },
        placeholder = { Text("Ej. +5491155551234") },
        leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        singleLine = true,
        shape = MalvinasStyles.FieldShape,
        colors = MalvinasStyles.textFieldColors(),
        modifier = Modifier.fillMaxWidth().testTag("vpn_phone_input"),
      )

      OutlinedTextField(
        value = vpnUsername,
        onValueChange = {
          vpnUsername = it.take(60)
          validationError = null
        },
        label = { Text("Usuario o cuenta del cliente") },
        placeholder = { Text("Ej. sofia_01") },
        leadingIcon = { Icon(Icons.Filled.Layers, contentDescription = null) },
        singleLine = true,
        shape = MalvinasStyles.FieldShape,
        colors = MalvinasStyles.textFieldColors(),
        modifier = Modifier.fillMaxWidth().testTag("vpn_username_input"),
      )

      Text(
        text = "Tipo de cliente",
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = DarkTextPrimary,
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        val defaultIndStr =
          VpnAccount.DEFAULT_INDIVIDUAL_FEE.toBigDecimal().stripTrailingZeros().toPlainString()
        val defaultGrpStr =
          VpnAccount.DEFAULT_GROUP_FEE.toBigDecimal().stripTrailingZeros().toPlainString()
        val isIndividual = clientSegment == VpnAccount.SEGMENT_INDIVIDUAL
        val isGroup = clientSegment == VpnAccount.SEGMENT_GROUP

        Surface(
          onClick = {
            clientSegment = VpnAccount.SEGMENT_INDIVIDUAL
            if (amountText.isBlank() || amountText == defaultGrpStr) {
              amountText = defaultIndStr
            }
          },
          shape = RoundedCornerShape(12.dp),
          color = if (isIndividual) ArgSolContainerDark else ArgNightBg,
          border = BorderStroke(1.dp, if (isIndividual) ArgSolBorder else ArgNightBorder),
          modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("vpn_segment_individual"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
          ) {
            Icon(
              imageVector = Icons.Filled.Person,
              contentDescription = null,
              tint = if (isIndividual) ArgSolGold else ArgCelesteBright,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.size(6.dp))
            Text(
              text = "Individual · $8.000",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = if (isIndividual) FontWeight.Bold else FontWeight.Medium,
              color = if (isIndividual) Color(0xFFFFF4CC) else DarkTextPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Surface(
          onClick = {
            clientSegment = VpnAccount.SEGMENT_GROUP
            if (amountText.isBlank() || amountText == defaultIndStr) {
              amountText = defaultGrpStr
            }
          },
          shape = RoundedCornerShape(12.dp),
          color = if (isGroup) ArgSolContainerDark else ArgNightBg,
          border = BorderStroke(1.dp, if (isGroup) ArgSolBorder else ArgNightBorder),
          modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("vpn_segment_group"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
          ) {
            Icon(
              imageVector = Icons.Filled.Groups,
              contentDescription = null,
              tint = if (isGroup) ArgSolGold else ArgCelesteBright,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.size(6.dp))
            Text(
              text = "Grupo · $4.000",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = if (isGroup) FontWeight.Bold else FontWeight.Medium,
              color = if (isGroup) Color(0xFFFFF4CC) else DarkTextPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }

      val clientPlans =
        remember(savedPlans) { savedPlans.filter { it.targetType == ServicePlan.TARGET_CLIENT } }
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "Planes guardados",
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = DarkTextPrimary,
        )
        TextButton(
          onClick = onManagePlans,
          modifier = Modifier.testTag("vpn_editor_manage_plans_button"),
        ) {
          Text(
            text = if (clientPlans.isEmpty()) "+ Crear planes" else "Gestionar",
            color = ArgCelesteBright,
            fontWeight = FontWeight.SemiBold,
          )
        }
      }
      if (clientPlans.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          clientPlans.forEach { plan ->
            val matches = planName.equals(plan.name, ignoreCase = true)
            Surface(
              onClick = {
                planName = plan.name
                amountText =
                  plan.price.toBigDecimal().stripTrailingZeros().toPlainString()
                expirationMillis =
                  Formatters.addDaysLocalNoon(
                    System.currentTimeMillis(),
                    plan.durationDays.toInt().coerceIn(1, 365),
                  )
                validationError = null
              },
              shape = RoundedCornerShape(12.dp),
              color = Color(0xFF041427),
              border = BorderStroke(1.dp, if (matches) ArgCelesteBright else ArgNightBorder),
              modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("vpn_plan_chip_${plan.id}"),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  modifier = Modifier.weight(1f),
                ) {
                  Icon(
                    imageVector = Icons.Filled.LocalOffer,
                    contentDescription = null,
                    tint = ArgCelesteBright,
                    modifier = Modifier.size(18.dp),
                  )
                  Text(
                    text = "${plan.name} · ${Formatters.formatCurrency(plan.price)} (${plan.durationDays}d)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = DarkTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                if (matches) {
                  Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = ArgCelesteBright,
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            }
          }
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = amountText,
          onValueChange = {
            amountText = it.replace(",", ".")
            validationError = null
          },
          label = { Text("Monto a cobrar ($)") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          singleLine = true,
          shape = MalvinasStyles.FieldShape,
          colors = MalvinasStyles.textFieldColors(),
          modifier = Modifier.weight(1f).testTag("vpn_amount_input"),
        )
        OutlinedTextField(
          value = planName,
          onValueChange = { planName = it.take(60) },
          label = { Text("Servicio / Plan") },
          singleLine = true,
          shape = MalvinasStyles.FieldShape,
          colors = MalvinasStyles.textFieldColors(),
          modifier = Modifier.weight(1f),
        )
      }

      OutlinedTextField(
        value = Formatters.formatDate(expirationMillis),
        onValueChange = {},
        readOnly = true,
        label = { Text("Fecha de vencimiento") },
        trailingIcon = {
          IconButton(onClick = { showDatePicker = true }) {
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

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        MalvinasGoldPillChip(
          label = "Mañana",
          selected = Formatters.daysUntilLocalDay(expirationMillis) == 1,
          onClick = { expirationMillis = Formatters.addDaysLocalNoon(System.currentTimeMillis(), 1) },
          modifier = Modifier.weight(1f),
        )
        MalvinasGoldPillChip(
          label = "+7 días",
          selected = Formatters.daysUntilLocalDay(expirationMillis) == 7,
          onClick = { expirationMillis = Formatters.addDaysLocalNoon(System.currentTimeMillis(), 7) },
          modifier = Modifier.weight(1f),
        )
        MalvinasGoldPillChip(
          label = "+30 días",
          selected = Formatters.daysUntilLocalDay(expirationMillis) == 30,
          onClick = { expirationMillis = Formatters.addDaysLocalNoon(System.currentTimeMillis(), 30) },
          modifier = Modifier.weight(1f),
        )
      }

      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF041427),
        border = BorderStroke(1.dp, ArgNightBorder),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
              Text(
                "Notificar 1 día antes",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = DarkTextPrimary,
              )
              Text(
                "Recibirás un recordatorio automático el día previo al vencimiento",
                style = MaterialTheme.typography.bodySmall,
                color = DarkTextSecondary,
              )
            }
            Switch(
              checked = notifyOneDayBefore,
              onCheckedChange = { notifyOneDayBefore = it },
              colors = MalvinasStyles.switchColors(),
              modifier = Modifier.testTag("vpn_notify_switch"),
            )
          }

          MalvinasSubtleDivider()

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              "Ciclo actual pagado",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = DarkTextPrimary,
            )
            Switch(
              checked = isPaid,
              onCheckedChange = { checked ->
                isPaid = checked
                if (checked) hasPaymentPromise = false
              },
              colors = MalvinasStyles.switchColors(),
              modifier = Modifier.testTag("vpn_paid_switch"),
            )
          }

          if (!isPaid) {
            MalvinasSubtleDivider()

            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                Text(
                  "Promesa de pago",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = DarkTextPrimary,
                )
                Text(
                  "Te avisamos exactamente el día acordado para cobrar",
                  style = MaterialTheme.typography.bodySmall,
                  color = DarkTextSecondary,
                )
              }
              Switch(
                checked = hasPaymentPromise,
                onCheckedChange = { hasPaymentPromise = it },
                colors = MalvinasStyles.switchColors(),
                modifier = Modifier.testTag("vpn_promise_switch"),
              )
            }

            if (hasPaymentPromise) {
              OutlinedTextField(
                value = Formatters.formatDate(promiseMillis),
                onValueChange = {},
                readOnly = true,
                label = { Text("Fecha prometida") },
                trailingIcon = {
                  IconButton(onClick = { showPromiseDatePicker = true }) {
                    Icon(
                      Icons.Filled.CalendarMonth,
                      contentDescription = "Elegir fecha de promesa",
                      tint = ArgCelesteBright,
                    )
                  }
                },
                shape = MalvinasStyles.FieldShape,
                colors = MalvinasStyles.textFieldColors(),
                modifier = Modifier.fillMaxWidth(),
              )
              OutlinedTextField(
                value = promiseNote,
                onValueChange = { promiseNote = it.take(160) },
                label = { Text("Nota de promesa (opcional)") },
                placeholder = { Text("Ej. Paga el 20 al mediodía") },
                singleLine = true,
                shape = MalvinasStyles.FieldShape,
                colors = MalvinasStyles.textFieldColors(),
                modifier = Modifier.fillMaxWidth(),
              )
            }
          }
        }
      }

      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = "Etiqueta rápida (opcional)",
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = DarkTextPrimary,
        )
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          VpnAccount.PRESET_TAGS.forEach { preset ->
            val selected = statusTag.equals(preset, ignoreCase = true)
            MalvinasGoldPillChip(
              label = preset,
              selected = selected,
              leadingIcon = Icons.Filled.Label,
              onClick = { statusTag = if (selected) "" else preset },
              modifier = Modifier.testTag("vpn_tag_chip_${preset.lowercase().replace(' ', '_')}"),
            )
          }
        }
        OutlinedTextField(
          value = statusTag,
          onValueChange = { statusTag = it.take(40) },
          label = { Text("Etiqueta personalizada") },
          placeholder = { Text("Ej. VIP, Paga fin de mes, Prioridad") },
          singleLine = true,
          shape = MalvinasStyles.FieldShape,
          colors = MalvinasStyles.textFieldColors(),
          trailingIcon = {
            if (statusTag.isNotEmpty()) {
              IconButton(onClick = { statusTag = "" }) {
                Icon(
                  imageVector = Icons.Filled.Close,
                  contentDescription = "Quitar etiqueta",
                )
              }
            }
          },
          modifier = Modifier.fillMaxWidth().testTag("vpn_status_tag_input"),
        )
      }

      val referrerSuggestions =
        remember(existingClients, referredBy, existing?.id) {
          val normInput = Formatters.normalizeForSearch(referredBy)
          existingClients
            .asSequence()
            .filter { candidate ->
              candidate.id != existing?.id && candidate.clientName.isNotBlank()
            }
            .filter { candidate ->
              normInput.isBlank() ||
                Formatters.normalizeForSearch(candidate.clientName).contains(normInput) ||
                Formatters.normalizeForSearch(candidate.vpnUsername).contains(normInput)
            }
            .filterNot { candidate -> candidate.clientName.equals(referredBy.trim(), ignoreCase = true) }
            .take(6)
            .toList()
        }

      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedTextField(
          value = referredBy,
          onValueChange = { referredBy = it.take(80) },
          label = { Text("Referido por (opcional)") },
          placeholder = { Text("¿Quién lo recomendó? Ej. Juan Pérez") },
          leadingIcon = {
            Icon(
              imageVector = Icons.Filled.PersonAddAlt1,
              contentDescription = null,
            )
          },
          trailingIcon = {
            if (referredBy.isNotEmpty()) {
              IconButton(onClick = { referredBy = "" }) {
                Icon(
                  imageVector = Icons.Filled.Close,
                  contentDescription = "Quitar referente",
                )
              }
            }
          },
          singleLine = true,
          shape = MalvinasStyles.FieldShape,
          colors = MalvinasStyles.textFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("vpn_referred_by_input"),
        )
        if (referrerSuggestions.isNotEmpty()) {
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            referrerSuggestions.forEach { candidate ->
              MalvinasGoldPillChip(
                label = candidate.clientName,
                selected = false,
                onClick = { referredBy = candidate.clientName },
                modifier = Modifier.testTag("vpn_referrer_chip_${candidate.id}"),
              )
            }
          }
        }
      }

      OutlinedTextField(
        value = notes,
        onValueChange = { notes = it.take(300) },
        label = { Text("Notas (opcional)") },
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
            val amount = amountText.toDoubleOrNull()
            when {
              clientName.isBlank() -> validationError = "Ingresá el nombre del cliente."
              vpnUsername.isBlank() -> validationError = "Ingresá un usuario o cuenta."
              amount == null || amount < 0.0 -> validationError = "Ingresá un monto válido."
              else ->
                onSave(
                  profile,
                  clientName.trim(),
                  clientPhone.trim(),
                  vpnUsername.trim(),
                  planName.trim(),
                  amount,
                  expirationMillis,
                  isPaid,
                  notifyOneDayBefore,
                  if (!isPaid && hasPaymentPromise) promiseMillis else 0L,
                  if (!isPaid && hasPaymentPromise) promiseNote.trim() else "",
                  statusTag.trim().take(40),
                  referredBy.trim().take(80),
                  notes.trim(),
                  clientSegment,
                )
            }
          },
          modifier = Modifier.weight(1f).testTag("vpn_save_button"),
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

  if (showPromiseDatePicker) {
    LocalDatePickerModal(
      initialMillis = promiseMillis,
      onDateSelected = {
        promiseMillis = it
        showPromiseDatePicker = false
      },
      onDismiss = { showPromiseDatePicker = false },
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LocalDatePickerModal(
  initialMillis: Long,
  onDateSelected: (Long) -> Unit,
  onDismiss: () -> Unit,
) {
  val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
  DatePickerDialog(
    onDismissRequest = onDismiss,
    confirmButton = {
      TextButton(
        onClick = {
          val utcMillis = datePickerState.selectedDateMillis
          if (utcMillis != null) {
            val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
              timeInMillis = utcMillis
            }
            val localNoon =
              Formatters.localNoonMillis(
                year = utcCal.get(Calendar.YEAR),
                monthZeroBased = utcCal.get(Calendar.MONTH),
                dayOfMonth = utcCal.get(Calendar.DAY_OF_MONTH),
              )
            onDateSelected(localNoon)
          } else {
            onDismiss()
          }
        }
      ) {
        Text("Aceptar", color = ArgCelesteBright, fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancelar", color = DarkTextSecondary) }
    },
  ) {
    DatePicker(state = datePickerState)
  }
}
