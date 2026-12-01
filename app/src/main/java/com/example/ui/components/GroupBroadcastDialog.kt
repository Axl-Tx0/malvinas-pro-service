package com.example.ui.components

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Info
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.UserSettings
import com.example.data.model.VpnAccount
import com.example.util.Formatters
import com.example.util.GroupListScope
import com.example.util.GroupMessageHelper

private enum class GroupBroadcastTab(val label: String) {
  STATUS_LIST("Lista de estado"),
  ANNOUNCEMENT("Anuncio del mes"),
}

private val GroupPreviewShape = RoundedCornerShape(12.dp)
private val GroupStatShape = RoundedCornerShape(10.dp)

@Composable
fun GroupBroadcastDialog(
  accounts: List<VpnAccount>,
  settings: UserSettings,
  selectedMonthKey: String,
  onShareToWhatsApp: (String) -> Unit,
  onCopyMessage: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  val activeAccounts = remember(accounts) { accounts.filter { !it.archived } }
  val groupAccounts = remember(activeAccounts) { activeAccounts.filter { it.isGroupClient } }
  var onlyGroupSegment by rememberSaveable(groupAccounts.isNotEmpty()) {
    mutableStateOf(groupAccounts.isNotEmpty())
  }
  val scopedAccounts =
    remember(activeAccounts, groupAccounts, onlyGroupSegment) {
      if (onlyGroupSegment) groupAccounts else activeAccounts
    }

  var activeTab by rememberSaveable { mutableStateOf(GroupBroadcastTab.STATUS_LIST) }

  // Tab 1: Status list state
  var listScope by rememberSaveable { mutableStateOf(GroupListScope.ALL) }
  var includeUsername by rememberSaveable { mutableStateOf(true) }
  var includeExpirationDate by rememberSaveable { mutableStateOf(true) }
  var includePaymentFooter by rememberSaveable { mutableStateOf(true) }

  // Tab 2: Monthly announcement state
  val defaultMonthTitle = remember(selectedMonthKey) {
    "Renovación ${Formatters.formatMonthTitle(selectedMonthKey)}"
  }
  val detectedFee = remember(scopedAccounts) {
    GroupMessageHelper.detectDefaultGroupFee(scopedAccounts)
      .toBigDecimal()
      .stripTrailingZeros()
      .toPlainString()
  }
  var announcementTitle by rememberSaveable(defaultMonthTitle) { mutableStateOf(defaultMonthTitle) }
  var feeText by rememberSaveable(detectedFee) { mutableStateOf(detectedFee) }
  var ruleNote by rememberSaveable { mutableStateOf(GroupMessageHelper.ANNOUNCEMENT_RULE_PRESETS.first()) }
  var includePaymentDetails by rememberSaveable { mutableStateOf(true) }
  var includeMemberCounts by rememberSaveable { mutableStateOf(true) }

  val counts = remember(scopedAccounts) { GroupMessageHelper.computeStatusCounts(scopedAccounts) }
  val defaultDays = settings.defaultVpnDays.toInt().coerceIn(1, 365)

  val statusListMessage =
    remember(scopedAccounts, settings, listScope, includeUsername, includeExpirationDate, includePaymentFooter) {
      GroupMessageHelper.buildGroupStatusListMessage(
        accounts = scopedAccounts,
        settings = settings,
        scope = listScope,
        includeUsername = includeUsername,
        includeExpirationDate = includeExpirationDate,
        includePaymentFooter = includePaymentFooter,
      )
    }

  val parsedFee = feeText.replace(',', '.').toDoubleOrNull() ?: GroupMessageHelper.DEFAULT_GROUP_FEE
  val announcementMessage =
    remember(
      settings,
      announcementTitle,
      parsedFee,
      defaultDays,
      ruleNote,
      includePaymentDetails,
      includeMemberCounts,
      counts,
    ) {
      GroupMessageHelper.buildGroupAnnouncementMessage(
        settings = settings,
        title = announcementTitle,
        monthlyFee = parsedFee,
        durationDays = defaultDays,
        deadlineOrRuleNote = ruleNote,
        includePaymentDetails = includePaymentDetails,
        includeMemberCounts = includeMemberCounts,
        counts = counts,
      )
    }

  val activeMessage =
    if (activeTab == GroupBroadcastTab.STATUS_LIST) statusListMessage else announcementMessage

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Card(
      modifier =
        Modifier.fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 20.dp)
          .widthIn(max = 520.dp)
          .testTag("group_broadcast_dialog"),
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
                  imageVector = Icons.Filled.Groups,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onPrimaryContainer,
                  modifier = Modifier.size(22.dp),
                )
              }
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Mensajes para el Grupo",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "Lista de estado (sin teléfonos) y anuncio mensual",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            IconButton(
              onClick = onDismiss,
              modifier = Modifier.testTag("group_broadcast_close_icon"),
            ) {
              Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Cerrar herramientas de grupo",
              )
            }
          }

          // Audience segment filter (Grupo $4.000 vs Todos activos)
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            FilterChip(
              selected = onlyGroupSegment,
              onClick = { onlyGroupSegment = true },
              label = { Text("Solo Grupo (${groupAccounts.size})", maxLines = 1, overflow = TextOverflow.Ellipsis) },
              modifier = Modifier.weight(1f).testTag("group_audience_only_group"),
            )
            FilterChip(
              selected = !onlyGroupSegment,
              onClick = { onlyGroupSegment = false },
              label = { Text("Todos activos (${activeAccounts.size})", maxLines = 1, overflow = TextOverflow.Ellipsis) },
              modifier = Modifier.weight(1f).testTag("group_audience_all"),
            )
          }

          if (onlyGroupSegment && groupAccounts.isEmpty()) {
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(GroupStatShape)
                  .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f))
                  .padding(10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = "Todavía no marcaste clientes como \"Grupo\". Editá un cliente y elegí \"Grupo · $4.000\" o cambiá a \"Todos activos\".",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
              )
            }
          }

          // Mode switch row (Status List vs Monthly Announcement)
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            GroupBroadcastTab.entries.forEach { tab ->
              val selected = activeTab == tab
              FilterChip(
                selected = selected,
                onClick = { activeTab = tab },
                leadingIcon = {
                  Icon(
                    imageVector =
                      if (tab == GroupBroadcastTab.STATUS_LIST) Icons.Filled.FormatListBulleted
                      else Icons.Filled.Campaign,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                  )
                },
                label = { Text(tab.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.weight(1f).testTag("group_tab_${tab.name.lowercase()}"),
              )
            }
          }

          if (activeTab == GroupBroadcastTab.STATUS_LIST) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              GroupMiniCountPill(
                label = "✅ Al día",
                count = counts.paidCount,
                bg = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                fg = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.weight(1f),
              )
              GroupMiniCountPill(
                label = "⏳ Por vencer",
                count = counts.pendingCount,
                bg = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                fg = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.weight(1f),
              )
              GroupMiniCountPill(
                label = "❌ Vencidos",
                count = counts.expiredCount,
                bg = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
                fg = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.weight(1f),
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              GroupListScope.entries.forEach { scope ->
                FilterChip(
                  selected = listScope == scope,
                  onClick = { listScope = scope },
                  label = { Text(scope.label) },
                  modifier = Modifier.testTag("group_scope_${scope.name.lowercase()}"),
                )
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              FilterChip(
                selected = includeUsername,
                onClick = { includeUsername = !includeUsername },
                label = { Text("@Usuario") },
                modifier = Modifier.testTag("group_opt_username"),
              )
              FilterChip(
                selected = includeExpirationDate,
                onClick = { includeExpirationDate = !includeExpirationDate },
                label = { Text("Vencimiento") },
                modifier = Modifier.testTag("group_opt_expiration"),
              )
              FilterChip(
                selected = includePaymentFooter,
                onClick = { includePaymentFooter = !includePaymentFooter },
                label = { Text("Pie con Alias") },
                modifier = Modifier.testTag("group_opt_footer"),
              )
            }
          } else {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              OutlinedTextField(
                value = announcementTitle,
                onValueChange = { announcementTitle = it.take(60) },
                label = { Text("Título del anuncio") },
                singleLine = true,
                modifier = Modifier.weight(1.35f).testTag("group_announcement_title_input"),
              )
              OutlinedTextField(
                value = feeText,
                onValueChange = { feeText = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' }.take(12) },
                label = { Text("Cuota ($)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(0.85f).testTag("group_announcement_fee_input"),
              )
            }

            OutlinedTextField(
              value = ruleNote,
              onValueChange = { ruleNote = it.take(180) },
              label = { Text("Nota / Fecha límite") },
              maxLines = 2,
              modifier = Modifier.fillMaxWidth().testTag("group_announcement_rule_input"),
            )

            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              GroupMessageHelper.ANNOUNCEMENT_RULE_PRESETS.forEachIndexed { index, preset ->
                val shortChipLabel =
                  when (index) {
                    0 -> "Comprobante por privado"
                    1 -> "Antes del vencimiento"
                    2 -> "Hasta el día 5"
                    else -> "Hasta el día 10"
                  }
                FilterChip(
                  selected = ruleNote == preset,
                  onClick = { ruleNote = preset },
                  label = { Text(shortChipLabel) },
                )
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              FilterChip(
                selected = includePaymentDetails,
                onClick = { includePaymentDetails = !includePaymentDetails },
                label = { Text("Incluir Alias / CBU") },
                modifier = Modifier.testTag("group_announcement_opt_payment"),
              )
              FilterChip(
                selected = includeMemberCounts,
                onClick = { includeMemberCounts = !includeMemberCounts },
                label = { Text("Mostrar total al día") },
                modifier = Modifier.testTag("group_announcement_opt_counts"),
              )
            }

            if (includePaymentDetails && !settings.hasPaymentInfo) {
              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(GroupStatShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.Info,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSecondaryContainer,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = "Tip: cargá tu Alias o CBU en Ajustes → Datos de cobro para que salga automático en el anuncio.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
              }
            }
          }

          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

          Text(
            text = "Vista previa para WhatsApp",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold,
          )

          Box(
            modifier =
              Modifier.fillMaxWidth()
                .heightIn(min = 120.dp, max = 230.dp)
                .clip(GroupPreviewShape)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, GroupPreviewShape)
                .verticalScroll(rememberScrollState())
                .padding(12.dp),
          ) {
            Text(
              text = activeMessage,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedButton(
              onClick = { onCopyMessage(activeMessage) },
              modifier = Modifier.weight(0.95f).testTag("group_broadcast_copy_button"),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.ContentCopy,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text("Copiar", maxLines = 1)
            }

            Button(
              onClick = { onShareToWhatsApp(activeMessage) },
              modifier = Modifier.weight(1.25f).testTag("group_broadcast_send_button"),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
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
              Text("Enviar al grupo", maxLines = 1)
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

@Composable
private fun GroupMiniCountPill(
  label: String,
  count: Int,
  bg: androidx.compose.ui.graphics.Color,
  fg: androidx.compose.ui.graphics.Color,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.clip(GroupStatShape).background(bg).padding(horizontal = 8.dp, vertical = 6.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = "$count",
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = fg,
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = fg,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}
