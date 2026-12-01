package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.example.data.model.RecurringExpense
import com.example.util.Formatters

@Composable
fun RecurringExpensesDialog(
  expenses: List<RecurringExpense>,
  selectedMonthKey: String,
  onSaveExpense: (
    existing: RecurringExpense?,
    title: String,
    category: String,
    amount: Double,
    dueDay: Long,
    active: Boolean,
    notes: String,
  ) -> Unit,
  onToggleActive: (RecurringExpense, Boolean) -> Unit,
  onDeleteExpense: (String) -> Unit,
  onApplyPendingForMonth: () -> Unit,
  onDismiss: () -> Unit,
) {
  var showForm by remember { mutableStateOf(expenses.isEmpty()) }
  var editingExpense by remember { mutableStateOf<RecurringExpense?>(null) }
  var title by remember { mutableStateOf("") }
  var amountText by remember { mutableStateOf("") }
  var dueDayText by remember { mutableStateOf("5") }
  var category by remember { mutableStateOf(RecurringExpense.DEFAULT_CATEGORIES.first()) }
  var notes by remember { mutableStateOf("") }
  var validationError by remember { mutableStateOf<String?>(null) }

  val pendingForMonth =
    remember(expenses, selectedMonthKey) {
      expenses.filter { it.active && !it.isAppliedForMonth(selectedMonthKey) }
    }
  val pendingTotal = remember(pendingForMonth) { pendingForMonth.sumOf { it.amount } }
  val activeMonthlyTotal =
    remember(expenses) { expenses.filter { it.active }.sumOf { it.amount } }
  val monthTitle = remember(selectedMonthKey) { Formatters.formatMonthTitle(selectedMonthKey) }

  fun startNewForm() {
    editingExpense = null
    title = ""
    amountText = ""
    dueDayText = "5"
    category = RecurringExpense.DEFAULT_CATEGORIES.first()
    notes = ""
    validationError = null
    showForm = true
  }

  fun startEditForm(item: RecurringExpense) {
    editingExpense = item
    title = item.title
    amountText = item.amount.toBigDecimal().stripTrailingZeros().toPlainString()
    dueDayText = item.dueDay.toString()
    category = item.category.ifBlank { RecurringExpense.DEFAULT_CATEGORIES.first() }
    notes = item.notes
    validationError = null
    showForm = true
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Card(
      modifier =
        Modifier.fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 20.dp)
          .widthIn(max = 520.dp)
          .testTag("recurring_expenses_dialog"),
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
              color = MaterialTheme.colorScheme.errorContainer,
              modifier = Modifier.size(42.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Filled.Repeat,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onErrorContainer,
                  modifier = Modifier.size(22.dp),
                )
              }
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Gastos fijos mensuales",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "VPS, paneles, dominios · Total activo: ${Formatters.formatCurrency(activeMonthlyTotal)}/mes",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            IconButton(
              onClick = onDismiss,
              modifier = Modifier.testTag("recurring_expenses_close_button"),
            ) {
              Icon(Icons.Filled.Close, contentDescription = "Cerrar gastos fijos")
            }
          }

          if (pendingForMonth.isNotEmpty()) {
            Surface(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
            ) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = "${pendingForMonth.size} gasto(s) fijo(s) sin registrar en $monthTitle",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onErrorContainer,
                )
                Text(
                  text = "Total pendiente: ${Formatters.formatCurrency(pendingTotal)}. Al confirmar se cargan automáticamente como gastos del mes.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onErrorContainer,
                )
                Button(
                  onClick = onApplyPendingForMonth,
                  modifier = Modifier.fillMaxWidth().testTag("recurring_apply_month_button"),
                  colors =
                    ButtonDefaults.buttonColors(
                      containerColor = MaterialTheme.colorScheme.error,
                      contentColor = MaterialTheme.colorScheme.onError,
                    ),
                ) {
                  Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Registrar gastos de $monthTitle")
                }
              }
            }
          } else if (expenses.any { it.active }) {
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(12.dp))
                  .background(MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f))
                  .padding(horizontal = 12.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = "Todos tus gastos fijos activos ya fueron registrados en $monthTitle.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
              )
            }
          }

          if (showForm) {
            Surface(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Text(
                  text = if (editingExpense == null) "Nuevo gasto fijo" else "Editar gasto fijo",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                )
                OutlinedTextField(
                  value = title,
                  onValueChange = {
                    title = it.take(100)
                    validationError = null
                  },
                  label = { Text("Concepto") },
                  placeholder = { Text("Ej. Servidor VPS DigitalOcean") },
                  singleLine = true,
                  modifier = Modifier.fillMaxWidth().testTag("recurring_title_input"),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  OutlinedTextField(
                    value = amountText,
                    onValueChange = {
                      amountText = it.replace(",", ".").take(14)
                      validationError = null
                    },
                    label = { Text("Monto ($)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1.3f).testTag("recurring_amount_input"),
                  )
                  OutlinedTextField(
                    value = dueDayText,
                    onValueChange = {
                      dueDayText = it.filter { ch -> ch.isDigit() }.take(2)
                      validationError = null
                    },
                    label = { Text("Día (1-31)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(0.8f).testTag("recurring_day_input"),
                  )
                }
                Row(
                  modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  RecurringExpense.DEFAULT_CATEGORIES.forEach { cat ->
                    FilterChip(
                      selected = category == cat,
                      onClick = { category = cat },
                      label = { Text(cat) },
                    )
                  }
                }
                OutlinedTextField(
                  value = notes,
                  onValueChange = { notes = it.take(300) },
                  label = { Text("Notas (opcional)") },
                  singleLine = true,
                  modifier = Modifier.fillMaxWidth(),
                )
                if (validationError != null) {
                  Text(
                    text = validationError!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                  )
                }
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  OutlinedButton(
                    onClick = {
                      showForm = false
                      editingExpense = null
                    },
                    modifier = Modifier.weight(1f),
                  ) {
                    Text("Cancelar")
                  }
                  Button(
                    onClick = {
                      val amount = amountText.toDoubleOrNull()
                      val day = dueDayText.toLongOrNull()
                      when {
                        title.isBlank() -> validationError = "Ingresá un nombre para el gasto."
                        amount == null || amount <= 0.0 ->
                          validationError = "Ingresá un monto mayor a 0."
                        day == null || day !in 1L..31L ->
                          validationError = "Ingresá un día entre 1 y 31."
                        else -> {
                          onSaveExpense(
                            editingExpense,
                            title.trim(),
                            category,
                            amount,
                            day,
                            editingExpense?.active ?: true,
                            notes.trim(),
                          )
                          showForm = false
                          editingExpense = null
                        }
                      }
                    },
                    modifier = Modifier.weight(1.2f).testTag("recurring_save_button"),
                  ) {
                    Text("Guardar")
                  }
                }
              }
            }
          } else {
            OutlinedButton(
              onClick = { startNewForm() },
              modifier = Modifier.fillMaxWidth().testTag("recurring_add_new_button"),
              contentPadding = PaddingValues(vertical = 10.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text("Agregar gasto fijo")
            }
          }

          if (expenses.isNotEmpty()) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              expenses.forEach { item ->
                val isApplied = item.isAppliedForMonth(selectedMonthKey)
                val statusLabel =
                  when {
                    !item.active -> "Pausado"
                    isApplied -> "Registrado"
                    else -> "Pendiente"
                  }
                val statusBg =
                  when {
                    !item.active -> MaterialTheme.colorScheme.surfaceVariant
                    isApplied -> MaterialTheme.colorScheme.tertiaryContainer
                    else -> MaterialTheme.colorScheme.errorContainer
                  }
                val statusFg =
                  when {
                    !item.active -> MaterialTheme.colorScheme.onSurfaceVariant
                    isApplied -> MaterialTheme.colorScheme.onTertiaryContainer
                    else -> MaterialTheme.colorScheme.onErrorContainer
                  }

                Surface(
                  modifier = Modifier.fillMaxWidth().testTag("recurring_item_${item.id}"),
                  shape = RoundedCornerShape(12.dp),
                  color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                  Column(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Column(modifier = Modifier.weight(1f)) {
                        Text(
                          text = item.title,
                          style = MaterialTheme.typography.titleSmall,
                          fontWeight = FontWeight.SemiBold,
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                          text = "${item.category} · Día ${item.dueDay}",
                          style = MaterialTheme.typography.bodySmall,
                          color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                      }
                      Text(
                        text = Formatters.formatCurrency(item.amount),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error,
                      )
                    }
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                      Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = statusBg,
                      ) {
                        Text(
                          text = statusLabel,
                          style = MaterialTheme.typography.labelSmall,
                          fontWeight = FontWeight.SemiBold,
                          color = statusFg,
                          modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                      }
                      Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(
                          checked = item.active,
                          onCheckedChange = { onToggleActive(item, it) },
                          modifier = Modifier.testTag("recurring_switch_${item.id}"),
                        )
                        IconButton(onClick = { startEditForm(item) }) {
                          Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = "Editar gasto fijo",
                            modifier = Modifier.size(18.dp),
                          )
                        }
                        IconButton(onClick = { onDeleteExpense(item.id) }) {
                          Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "Eliminar gasto fijo",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp),
                          )
                        }
                      }
                    }
                  }
                }
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
          ) {
            TextButton(onClick = onDismiss) {
              Text("Cerrar")
            }
          }
        }
      }
    }
  }
}
