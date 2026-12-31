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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ServicePlan
import com.example.data.model.UserSettings
import com.example.data.model.VpnAccount
import com.example.ui.auth.AppLockSettingsCard
import com.example.ui.components.AppUpdateSectionCard
import com.example.ui.components.CloudSyncAndBackupCard
import com.example.ui.components.MalvinasCard
import com.example.ui.components.MalvinasCompactTextField
import com.example.ui.components.MalvinasCyanButton
import com.example.ui.components.MalvinasGoldPillChip
import com.example.ui.components.MalvinasOutlinedCyanButton
import com.example.ui.components.MalvinasRoleBadge
import com.example.ui.components.MalvinasSectionIconBadge
import com.example.ui.components.MalvinasStyles
import com.example.ui.components.MalvinasSubtleDivider
import com.example.ui.theme.ArgCelesteBright
import com.example.ui.theme.ArgNightBg
import com.example.ui.theme.ArgNightBorder
import com.example.ui.theme.ArgNightSurfaceVariant
import com.example.ui.theme.CoralContainerDark
import com.example.ui.theme.CoralExpense
import com.example.ui.theme.DarkTextPrimary
import com.example.ui.theme.DarkTextSecondary
import com.example.ui.theme.EmeraldBadgeFill
import com.example.ui.theme.EmeraldIncome
import com.example.ui.viewmodel.CloudSyncUiState
import com.example.ui.viewmodel.DashboardData
import com.example.util.EffectiveAppUpdate
import com.example.util.Formatters
import com.example.util.GitHubUpdateUiState
import com.example.util.InstalledAppVersionInfo
import com.example.util.RemoteUpdatesConfig
import com.example.util.WhatsAppHelper

private val VPN_VARIABLES =
  listOf(
    "{nombre}",
    "{servicio}",
    "{usuario}",
    "{periodo}",
    "{monto}",
    "{vencimiento}",
    "{datos_pago}",
    "{empresa}",
  )

private val WALLET_PRESETS =
  listOf(
    "Mercado Pago",
    "Banco Nación",
    "Ualá",
    "Brubank",
    "Cuenta DNI",
    "Personal Pay",
  )

private val REMINDER_HOUR_PRESETS = listOf(8, 9, 12, 18, 20)
private val VPN_DAYS_PRESETS = listOf(7, 15, 30, 60, 90)

@Composable
fun SettingsScreen(
  data: DashboardData,
  userEmail: String?,
  userName: String?,
  hasNotificationPermission: Boolean,
  cloudSyncState: CloudSyncUiState,
  versionInfo: InstalledAppVersionInfo,
  updatesConfig: RemoteUpdatesConfig,
  githubUpdateState: GitHubUpdateUiState,
  effectiveUpdate: EffectiveAppUpdate?,
  isSavingGitHubRepo: Boolean,
  isPublishingUpdate: Boolean,
  onSyncCloudNow: () -> Unit,
  onExportCloudBackup: () -> Unit,
  onImportCloudBackup: () -> Unit,
  onSaveGitHubRepo: (String) -> Unit,
  onPublishUpdate: (
    version: String,
    versionCode: Long,
    title: String,
    notes: String,
    url: String,
    isMandatory: Boolean,
  ) -> Unit,
  onClearPublishedUpdate: () -> Unit,
  onCheckGitHubUpdates: () -> Unit,
  onOpenUpdateDownload: (String) -> Unit,
  onOpenGitHubReleases: () -> Unit,
  onSaveSettings: (UserSettings) -> Unit,
  onTestWhatsAppMessage: (String, String) -> Unit,
  onRequestNotificationPermission: () -> Unit,
  onSendTestNotification: (UserSettings) -> Unit,
  onSignOut: () -> Unit,
  isAdmin: Boolean = false,
  onOpenUserAccessManager: () -> Unit = {},
  onOpenServicePlansManager: () -> Unit = {},
  onOpenOnboardingGuide: () -> Unit = {},
  onNotifyMessage: (String) -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val saved = data.settings
  var businessName by remember(saved) { mutableStateOf(saved.businessName) }
  var defaultCountryCode by remember(saved) { mutableStateOf(saved.defaultCountryCode) }
  var vpnTemplate by remember(saved) { mutableStateOf(saved.whatsappVpnTemplate) }
  var groupTemplate by remember(saved) {
    mutableStateOf(saved.whatsappClientTemplate.ifBlank { UserSettings.DEFAULT_CLIENT_TEMPLATE })
  }
  var reminderHour by remember(saved) { mutableIntStateOf(saved.reminderHour.toInt().coerceIn(0, 23)) }
  var defaultVpnDaysText by remember(saved) { mutableStateOf(saved.defaultVpnDays.coerceIn(1L, 365L).toString()) }
  var autoRecordIncome by remember(saved) { mutableStateOf(saved.autoRecordIncomeOnPay) }
  var paymentBankOrWallet by remember(saved) { mutableStateOf(saved.paymentBankOrWallet) }
  var paymentHolderName by remember(saved) { mutableStateOf(saved.paymentHolderName) }
  var paymentAlias by remember(saved) { mutableStateOf(saved.paymentAlias) }
  var paymentCbuCvu by remember(saved) { mutableStateOf(saved.paymentCbuCvu) }
  var paymentLink by remember(saved) { mutableStateOf(saved.paymentLink) }
  var showCbu by remember { mutableStateOf(false) }

  val parsedVpnDays = defaultVpnDaysText.toIntOrNull()?.coerceIn(1, 365) ?: 30
  val draftSettings =
    remember(
      saved.id,
      saved.userId,
      businessName,
      groupTemplate,
      vpnTemplate,
      defaultCountryCode,
      reminderHour,
      parsedVpnDays,
      autoRecordIncome,
      paymentAlias,
      paymentCbuCvu,
      paymentHolderName,
      paymentBankOrWallet,
      paymentLink,
    ) {
      UserSettings(
        id = saved.id,
        userId = saved.userId,
        businessName = businessName,
        whatsappClientTemplate = groupTemplate,
        whatsappVpnTemplate = vpnTemplate,
        defaultCountryCode = defaultCountryCode.filter { it.isDigit() },
        reminderHour = reminderHour.toLong(),
        defaultVpnDays = parsedVpnDays.toLong(),
        autoRecordIncomeOnPay = autoRecordIncome,
        paymentAlias = paymentAlias,
        paymentCbuCvu = paymentCbuCvu,
        paymentHolderName = paymentHolderName,
        paymentBankOrWallet = paymentBankOrWallet,
        paymentLink = paymentLink,
      )
    }

  val hasUnsavedChanges =
    remember(draftSettings, saved) {
      draftSettings.businessName.trim() != saved.businessName.trim() ||
        draftSettings.whatsappVpnTemplate.trim() != saved.whatsappVpnTemplate.trim() ||
        draftSettings.whatsappClientTemplate.trim() != saved.whatsappClientTemplate.trim() ||
        draftSettings.defaultCountryCode != saved.defaultCountryCode ||
        draftSettings.reminderHour != saved.reminderHour ||
        draftSettings.defaultVpnDays != saved.defaultVpnDays ||
        draftSettings.autoRecordIncomeOnPay != saved.autoRecordIncomeOnPay ||
        draftSettings.paymentAlias.trim() != saved.paymentAlias.trim() ||
        draftSettings.paymentCbuCvu.trim() != saved.paymentCbuCvu.trim() ||
        draftSettings.paymentHolderName.trim() != saved.paymentHolderName.trim() ||
        draftSettings.paymentBankOrWallet.trim() != saved.paymentBankOrWallet.trim() ||
        draftSettings.paymentLink.trim() != saved.paymentLink.trim()
    }

  val sampleVpn =
    remember {
      VpnAccount(
        clientName = "Carlos",
        vpnUsername = "carlos_01",
        planName = "Internet Ilimitado",
        amountToCharge = VpnAccount.DEFAULT_INDIVIDUAL_FEE,
        clientSegment = VpnAccount.SEGMENT_INDIVIDUAL,
        expirationMillis = Formatters.addDaysLocalNoon(System.currentTimeMillis(), 1),
      )
    }

  val sampleGroupVpn =
    remember {
      VpnAccount(
        clientName = "Lucía",
        vpnUsername = "lucia_grupo",
        planName = "Grupo Mensual",
        amountToCharge = VpnAccount.DEFAULT_GROUP_FEE,
        clientSegment = VpnAccount.SEGMENT_GROUP,
        expirationMillis = Formatters.addDaysLocalNoon(System.currentTimeMillis(), 1),
      )
    }

  val vpnPreview =
    remember(draftSettings) {
      WhatsAppHelper.buildVpnReminderMessage(sampleVpn, draftSettings)
    }

  val groupPreview =
    remember(draftSettings) {
      WhatsAppHelper.buildVpnReminderMessage(sampleGroupVpn, draftSettings)
    }

  LazyColumn(
    modifier = modifier.fillMaxSize().background(ArgNightBg),
    contentPadding =
      PaddingValues(
        start = MalvinasStyles.ScreenHorizontalPadding,
        end = MalvinasStyles.ScreenHorizontalPadding,
        top = 6.dp,
        bottom = 20.dp,
      ),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    item(key = "settings_header") {
      Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 1.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.Settings,
          contentDescription = null,
          tint = ArgCelesteBright,
          modifier = Modifier.size(22.dp),
        )
        Column {
          Text(
            text = "Ajustes",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = DarkTextPrimary,
          )
          Text(
            text = "Cuenta, seguridad, cobros y mensajes",
            style = MaterialTheme.typography.labelMedium,
            color = DarkTextSecondary,
          )
        }
      }
    }

    if (isAdmin) {
      item(key = "settings_admin_access", contentType = "settings_card") {
        MalvinasCard(
          borderColor = ArgNightBorder,
          contentPadding = PaddingValues(11.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp),
          ) {
            MalvinasSectionIconBadge(
              icon = Icons.Filled.AdminPanelSettings,
              tint = ArgCelesteBright,
              containerColor = Color(0xFF063A59),
              size = 32.dp,
              iconSize = 18.dp,
            )
            Column(modifier = Modifier.weight(1f)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Text(
                  text = "Usuarios y accesos",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = DarkTextPrimary,
                )
                MalvinasRoleBadge(text = "Admin")
              }
              Text(
                text = "Creá usuarios o deshabilitalos al instante cuando quieras.",
                style = MaterialTheme.typography.labelMedium,
                color = DarkTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
          Spacer(modifier = Modifier.height(8.dp))
          MalvinasCyanButton(
            text = "Gestionar usuarios y accesos",
            leadingIcon = Icons.Filled.People,
            onClick = onOpenUserAccessManager,
            minHeight = 35.dp,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 5.dp),
            modifier = Modifier.fillMaxWidth().testTag("settings_open_user_access_admin_button"),
          )
        }
      }
    }

    item(key = "settings_cloud_sync", contentType = "settings_card") {
      CloudSyncAndBackupCard(
        userEmail = userEmail,
        userName = userName,
        cloudSyncState = cloudSyncState,
        transactionsCount = data.allTransactions.size,
        vpnAccountsCount = data.allVpnAccounts.size,
        resellersCount = data.allResellers.size,
        onSyncNow = onSyncCloudNow,
        onExportBackup = onExportCloudBackup,
        onImportBackup = onImportCloudBackup,
        onSignOut = onSignOut,
        isAdmin = isAdmin,
      )
    }

    item(key = "settings_service_plans", contentType = "settings_card") {
      val (clientPlansCount, resellerPlansCount) =
        remember(data.servicePlans) {
          var clients = 0
          var resellers = 0
          for (plan in data.servicePlans) {
            if (plan.targetType == ServicePlan.TARGET_CLIENT) clients++
            else if (plan.targetType == ServicePlan.TARGET_RESELLER) resellers++
          }
          clients to resellers
        }
      MalvinasCard(contentPadding = PaddingValues(horizontal = 11.dp, vertical = 9.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(9.dp),
        ) {
          MalvinasSectionIconBadge(
            icon = Icons.Filled.LocalOffer,
            tint = ArgCelesteBright,
            containerColor = ArgNightSurfaceVariant,
            size = 30.dp,
            iconSize = 16.dp,
          )
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Planes y precios",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = DarkTextPrimary,
            )
            Text(
              text = "$clientPlansCount plan(es) clientes · $resellerPlansCount revendedores.",
              style = MaterialTheme.typography.labelMedium,
              color = DarkTextSecondary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          OutlinedButton(
            onClick = onOpenServicePlansManager,
            shape = MalvinasStyles.PillShape,
            border = BorderStroke(1.dp, ArgCelesteBright.copy(alpha = 0.7f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = ArgCelesteBright),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 3.dp),
            modifier = Modifier.height(30.dp).testTag("settings_open_service_plans_button"),
          ) {
            Text(
              "Gestionar",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.SemiBold,
            )
            Icon(
              imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
              contentDescription = null,
              modifier = Modifier.size(15.dp),
            )
          }
        }
      }
    }

    item(key = "settings_app_lock", contentType = "settings_card") {
      AppLockSettingsCard(onNotify = onNotifyMessage)
    }

    item(key = "settings_onboarding_guide", contentType = "settings_card") {
      MalvinasCard(contentPadding = PaddingValues(horizontal = 11.dp, vertical = 9.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(9.dp),
        ) {
          MalvinasSectionIconBadge(
            icon = Icons.AutoMirrored.Filled.HelpOutline,
            tint = ArgCelesteBright,
            containerColor = ArgNightSurfaceVariant,
            size = 30.dp,
            iconSize = 16.dp,
          )
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Guía interactiva",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = DarkTextPrimary,
            )
            Text(
              text = "Repasá cada pestaña y botón principal.",
              style = MaterialTheme.typography.labelMedium,
              color = DarkTextSecondary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          OutlinedButton(
            onClick = onOpenOnboardingGuide,
            shape = MalvinasStyles.PillShape,
            border = BorderStroke(1.dp, ArgCelesteBright.copy(alpha = 0.7f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = ArgCelesteBright),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 3.dp),
            modifier = Modifier.height(30.dp).testTag("settings_open_onboarding_guide_button"),
          ) {
            Text(
              "Ver paso a paso",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.SemiBold,
            )
            Icon(
              imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
              contentDescription = null,
              modifier = Modifier.size(15.dp),
            )
          }
        }
      }
    }

    item(key = "settings_business", contentType = "settings_card") {
      SettingsSectionCard(
        icon = Icons.Filled.Business,
        title = "Negocio y WhatsApp",
        subtitle = "Firma {empresa} y prefijo de país para teléfonos locales.",
      ) {
        CompactFieldWithLabel(
          label = "Nombre de empresa / firma",
          modifier = Modifier.fillMaxWidth(),
        ) {
          MalvinasCompactTextField(
            value = businessName,
            onValueChange = { if (it.length <= 80) businessName = it },
            placeholder = UserSettings.DEFAULT_BUSINESS_NAME,
            minHeight = 36.dp,
            modifier = Modifier.testTag("settings_business_name_input"),
          )
        }
        CompactFieldWithLabel(
          label = "Código de país (opcional)",
          helper = "Se antepone a números sin '+' al abrir WhatsApp.",
          modifier = Modifier.fillMaxWidth(),
        ) {
          MalvinasCompactTextField(
            value = defaultCountryCode,
            onValueChange = { input ->
              defaultCountryCode = input.filter { it.isDigit() }.take(6)
            },
            placeholder = "Ej: 549 (Argentina), 52 (México), 57 (Colombia)",
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            minHeight = 36.dp,
            modifier = Modifier.testTag("settings_country_code_input"),
          )
        }
      }
    }

    item(key = "settings_payment_info", contentType = "settings_card") {
      val paymentPreview =
        remember(draftSettings) {
          WhatsAppHelper.buildStandalonePaymentInfoMessage(settings = draftSettings)
        }
      SettingsSectionCard(
        icon = Icons.Filled.AccountBalance,
        title = "Datos de cobro",
        subtitle = "Alias / CBU / CVU / MP para {datos_pago} y envío rápido.",
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          WALLET_PRESETS.forEach { preset ->
            MalvinasGoldPillChip(
              label = preset,
              selected = paymentBankOrWallet.equals(preset, ignoreCase = true),
              onClick = { paymentBankOrWallet = preset },
              horizontalPadding = 10.dp,
              verticalPadding = 4.dp,
              minHeight = 28.dp,
            )
          }
        }
        InlineLabeledFieldRow(label = "Billetera o banco") {
          MalvinasCompactTextField(
            value = paymentBankOrWallet,
            onValueChange = { if (it.length <= 60) paymentBankOrWallet = it },
            placeholder = "Mercado Pago, Ualá...",
            minHeight = 34.dp,
            modifier = Modifier.testTag("settings_payment_bank_input"),
          )
        }
        InlineLabeledFieldRow(label = "Titular") {
          MalvinasCompactTextField(
            value = paymentHolderName,
            onValueChange = { if (it.length <= 80) paymentHolderName = it },
            placeholder = "Nombre y Apellido",
            minHeight = 34.dp,
            modifier = Modifier.testTag("settings_payment_holder_input"),
          )
        }
        InlineLabeledFieldRow(label = "Alias") {
          MalvinasCompactTextField(
            value = paymentAlias,
            onValueChange = { if (it.length <= 80) paymentAlias = it },
            placeholder = "malvinas.pro.mp",
            minHeight = 34.dp,
            modifier = Modifier.testTag("settings_payment_alias_input"),
          )
        }
        InlineLabeledFieldRow(label = "CBU / CVU") {
          MalvinasCompactTextField(
            value = paymentCbuCvu,
            onValueChange = { if (it.length <= 40) paymentCbuCvu = it },
            placeholder = "00000031000...",
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            visualTransformation = if (showCbu) VisualTransformation.None else PasswordVisualTransformation(),
            minHeight = 34.dp,
            trailingContent = {
              IconButton(
                onClick = { showCbu = !showCbu },
                modifier = Modifier.size(26.dp),
              ) {
                Icon(
                  imageVector = if (showCbu) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                  contentDescription = if (showCbu) "Ocultar CBU/CVU" else "Mostrar CBU/CVU",
                  tint = ArgCelesteBright,
                  modifier = Modifier.size(16.dp),
                )
              }
            },
            modifier = Modifier.testTag("settings_payment_cbu_input"),
          )
        }
        InlineLabeledFieldRow(label = "Link de pago") {
          MalvinasCompactTextField(
            value = paymentLink,
            onValueChange = { if (it.length <= 250) paymentLink = it },
            placeholder = "https://link.mercadopago...",
            minHeight = 34.dp,
            modifier = Modifier.testTag("settings_payment_link_input"),
          )
        }

        if (paymentPreview.isNotBlank()) {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFF042230),
            border = BorderStroke(1.dp, ArgNightBorder),
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
              verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
              Text(
                text = "Vista previa",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = ArgCelesteBright,
              )
              Text(
                text = paymentPreview,
                style = MaterialTheme.typography.bodySmall,
                color = DarkTextPrimary,
              )
            }
          }
          MalvinasCyanButton(
            text = "Probar en WhatsApp",
            leadingIcon = Icons.AutoMirrored.Filled.Send,
            onClick = { onTestWhatsAppMessage(paymentPreview, draftSettings.defaultCountryCode) },
            minHeight = 35.dp,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 5.dp),
            modifier = Modifier.fillMaxWidth().testTag("settings_test_payment_whatsapp_button"),
          )
        }
      }
    }

    item(key = "settings_whatsapp_template", contentType = "settings_card") {
      WhatsAppTemplateSectionCard(
        icon = Icons.Filled.People,
        title = "Plantilla WhatsApp — Individuales ($8.000)",
        subtitle = "Para clientes Individuales al cobrar y en avisos 1 día antes.",
        template = vpnTemplate,
        onTemplateChange = { if (it.length <= 1500) vpnTemplate = it },
        variables = VPN_VARIABLES,
        previewText = vpnPreview,
        inputTestTag = "settings_vpn_template_input",
        resetTestTag = "reset_vpn_template_button",
        testWhatsAppTestTag = "test_vpn_whatsapp_button",
        onResetTemplate = { vpnTemplate = UserSettings.DEFAULT_VPN_TEMPLATE },
        onTestWhatsApp = {
          onTestWhatsAppMessage(vpnPreview, draftSettings.defaultCountryCode)
        },
      )
    }

    item(key = "settings_whatsapp_group_template", contentType = "settings_card") {
      WhatsAppTemplateSectionCard(
        icon = Icons.Filled.Groups,
        title = "Plantilla WhatsApp — Grupo ($4.000)",
        subtitle = "Se usa automáticamente cuando el cliente es de tipo Grupo.",
        template = groupTemplate,
        onTemplateChange = { if (it.length <= 1500) groupTemplate = it },
        variables = VPN_VARIABLES,
        previewText = groupPreview,
        inputTestTag = "settings_group_template_input",
        resetTestTag = "reset_group_template_button",
        testWhatsAppTestTag = "test_group_whatsapp_button",
        onResetTemplate = { groupTemplate = UserSettings.DEFAULT_CLIENT_TEMPLATE },
        onTestWhatsApp = {
          onTestWhatsAppMessage(groupPreview, draftSettings.defaultCountryCode)
        },
      )
    }

    item(key = "settings_alerts", contentType = "settings_card") {
      SettingsSectionCard(
        icon = Icons.Filled.Schedule,
        title = "Alertas y automatización",
        subtitle = "Hora de recordatorios y opciones de renovación.",
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = "Avisar 1 día antes",
            style = MaterialTheme.typography.titleSmall,
            color = DarkTextPrimary,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f),
          )
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Surface(
              onClick = { reminderHour = if (reminderHour <= 0) 23 else reminderHour - 1 },
              shape = RoundedCornerShape(9.dp),
              color = ArgNightSurfaceVariant,
              border = BorderStroke(1.dp, ArgNightBorder),
              modifier = Modifier.size(34.dp).testTag("reminder_hour_minus_button"),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Filled.Remove,
                  contentDescription = "Disminuir hora de aviso",
                  tint = DarkTextPrimary,
                  modifier = Modifier.size(16.dp),
                )
              }
            }
            Surface(
              shape = RoundedCornerShape(9.dp),
              color = Color(0xFF063A59),
              border = BorderStroke(1.dp, ArgCelesteBright.copy(alpha = 0.65f)),
            ) {
              Text(
                text = "${reminderHour.toString().padStart(2, '0')}:00",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = ArgCelesteBright,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
              )
            }
            Surface(
              onClick = { reminderHour = if (reminderHour >= 23) 0 else reminderHour + 1 },
              shape = RoundedCornerShape(9.dp),
              color = ArgNightSurfaceVariant,
              border = BorderStroke(1.dp, ArgNightBorder),
              modifier = Modifier.size(34.dp).testTag("reminder_hour_plus_button"),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Filled.Add,
                  contentDescription = "Aumentar hora de aviso",
                  tint = DarkTextPrimary,
                  modifier = Modifier.size(16.dp),
                )
              }
            }
          }
        }
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          REMINDER_HOUR_PRESETS.forEach { preset ->
            MalvinasGoldPillChip(
              label = "${preset.toString().padStart(2, '0')}:00",
              selected = reminderHour == preset,
              onClick = { reminderHour = preset },
              horizontalPadding = 10.dp,
              verticalPadding = 3.dp,
              minHeight = 28.dp,
            )
          }
        }

        MalvinasSubtleDivider()

        Text(
          text = "Renovación al cobrar ('Cobrar +Xd' en Clientes)",
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.SemiBold,
          color = DarkTextPrimary,
        )
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          VPN_DAYS_PRESETS.forEach { days ->
            MalvinasGoldPillChip(
              label = "${days}d",
              selected = parsedVpnDays == days,
              onClick = { defaultVpnDaysText = days.toString() },
              horizontalPadding = 10.dp,
              verticalPadding = 3.dp,
              minHeight = 28.dp,
            )
          }
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = "Días personalizados (1–365)",
            style = MaterialTheme.typography.bodySmall,
            color = DarkTextSecondary,
            modifier = Modifier.weight(1f),
          )
          MalvinasCompactTextField(
            value = defaultVpnDaysText,
            onValueChange = { input ->
              defaultVpnDaysText = input.filter { it.isDigit() }.take(3)
            },
            placeholder = "30",
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            minHeight = 34.dp,
            modifier = Modifier.width(74.dp).testTag("settings_vpn_days_input"),
          )
        }

        MalvinasSubtleDivider()

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(
              text = "Anotar ingreso automáticamente",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.SemiBold,
              color = DarkTextPrimary,
            )
            Text(
              text = "Registra el ingreso en Finanzas al renovar o cobrar un cliente.",
              style = MaterialTheme.typography.labelMedium,
              color = DarkTextSecondary,
            )
          }
          Switch(
            checked = autoRecordIncome,
            onCheckedChange = { autoRecordIncome = it },
            colors = MalvinasStyles.switchColors(),
            modifier = Modifier.testTag("settings_auto_income_switch"),
          )
        }

        MalvinasSubtleDivider()

        if (!hasNotificationPermission) {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            color = CoralContainerDark,
            border = BorderStroke(1.dp, CoralExpense.copy(alpha = 0.55f)),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.NotificationsActive,
                contentDescription = null,
                tint = CoralExpense,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = "Notificaciones bloqueadas en este dispositivo",
                style = MaterialTheme.typography.bodySmall,
                color = DarkTextPrimary,
                modifier = Modifier.weight(1f),
              )
            }
          }
          MalvinasCyanButton(
            text = "Permitir notificaciones",
            leadingIcon = Icons.Filled.NotificationsActive,
            onClick = onRequestNotificationPermission,
            minHeight = 36.dp,
            modifier = Modifier.fillMaxWidth(),
          )
        } else {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              shape = RoundedCornerShape(50),
              color = EmeraldBadgeFill,
              border = BorderStroke(1.dp, EmeraldIncome.copy(alpha = 0.65f)),
              modifier = Modifier.weight(1f).height(34.dp),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.CheckCircle,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(15.dp),
                )
                Text(
                  text = "Notificaciones activas",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = Color.White,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
            MalvinasOutlinedCyanButton(
              text = "Probar",
              leadingIcon = Icons.AutoMirrored.Filled.Send,
              onClick = { onSendTestNotification(draftSettings) },
              minHeight = 34.dp,
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
              modifier = Modifier.testTag("settings_test_notification_button"),
            )
          }
        }
      }
    }

    item(key = "settings_save_actions", contentType = "settings_actions") {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        MalvinasCyanButton(
          text = if (hasUnsavedChanges) "Guardar configuración" else "Guardado (Guardar)",
          leadingIcon = Icons.Filled.Save,
          onClick = { onSaveSettings(draftSettings) },
          minHeight = 38.dp,
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
          modifier = Modifier.weight(1f).testTag("save_settings_button"),
        )
        TextButton(
          onClick = {
            businessName = UserSettings.DEFAULT_BUSINESS_NAME
            defaultCountryCode = ""
            vpnTemplate = UserSettings.DEFAULT_VPN_TEMPLATE
            groupTemplate = UserSettings.DEFAULT_CLIENT_TEMPLATE
            reminderHour = 9
            defaultVpnDaysText = "30"
            autoRecordIncome = true
          },
          contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
          modifier = Modifier.height(38.dp).testTag("reset_all_settings_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.RestartAlt,
            contentDescription = null,
            tint = ArgCelesteBright,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            "Restablecer",
            style = MaterialTheme.typography.labelMedium,
            color = ArgCelesteBright,
            maxLines = 1,
          )
        }
      }
    }

    item(key = "settings_app_updates", contentType = "settings_card") {
      AppUpdateSectionCard(
        versionInfo = versionInfo,
        updatesConfig = updatesConfig,
        githubUpdateState = githubUpdateState,
        effectiveUpdate = effectiveUpdate,
        isAdmin = isAdmin,
        isSavingRepo = isSavingGitHubRepo,
        isPublishingUpdate = isPublishingUpdate,
        onSaveGitHubRepo = onSaveGitHubRepo,
        onPublishUpdate = onPublishUpdate,
        onClearPublishedUpdate = onClearPublishedUpdate,
        onCheckGitHubUpdates = onCheckGitHubUpdates,
        onOpenUpdateDownload = onOpenUpdateDownload,
        onOpenGitHubReleases = onOpenGitHubReleases,
      )
    }
  }
}

@Composable
private fun CompactFieldWithLabel(
  label: String,
  modifier: Modifier = Modifier,
  helper: String? = null,
  content: @Composable () -> Unit,
) {
  Column(
    modifier = modifier,
    verticalArrangement = Arrangement.spacedBy(3.dp),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      fontWeight = FontWeight.SemiBold,
      color = ArgCelesteBright,
    )
    content()
    if (!helper.isNullOrBlank()) {
      Text(
        text = helper,
        style = MaterialTheme.typography.labelSmall,
        color = DarkTextSecondary,
      )
    }
  }
}

@Composable
private fun InlineLabeledFieldRow(
  label: String,
  field: @Composable () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = DarkTextSecondary,
      fontWeight = FontWeight.Medium,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.width(104.dp),
    )
    Box(modifier = Modifier.weight(1f)) {
      field()
    }
  }
}

@Composable
private fun SettingsSectionCard(
  icon: ImageVector,
  title: String,
  subtitle: String,
  content: @Composable () -> Unit,
) {
  MalvinasCard(contentPadding = PaddingValues(11.dp)) {
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        MalvinasSectionIconBadge(
          icon = icon,
          tint = ArgCelesteBright,
          containerColor = Color(0xFF063A59),
          size = 30.dp,
          iconSize = 16.dp,
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = DarkTextPrimary,
          )
          Text(
            text = subtitle,
            style = MaterialTheme.typography.labelMedium,
            color = DarkTextSecondary,
          )
        }
      }
      content()
    }
  }
}

@Composable
private fun WhatsAppTemplateSectionCard(
  icon: ImageVector,
  title: String,
  subtitle: String,
  template: String,
  onTemplateChange: (String) -> Unit,
  variables: List<String>,
  previewText: String,
  inputTestTag: String,
  resetTestTag: String,
  testWhatsAppTestTag: String,
  onResetTemplate: () -> Unit,
  onTestWhatsApp: () -> Unit,
) {
  SettingsSectionCard(
    icon = icon,
    title = title,
    subtitle = subtitle,
  ) {
    Text(
      text = "Tocá una variable para insertarla al final:",
      style = MaterialTheme.typography.labelSmall,
      color = DarkTextSecondary,
    )
    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      variables.forEach { token ->
        Surface(
          onClick = {
            val separator =
              if (template.isEmpty() || template.endsWith(" ") || template.endsWith("\n")) {
                ""
              } else {
                " "
              }
            onTemplateChange("$template$separator$token")
          },
          shape = MalvinasStyles.PillShape,
          color = Color(0xFF041427),
          border = BorderStroke(1.dp, ArgNightBorder),
          modifier = Modifier.heightIn(min = 28.dp),
        ) {
          Text(
            text = token,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.5.sp),
            fontWeight = FontWeight.SemiBold,
            color = ArgCelesteBright,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
          )
        }
      }
    }

    CompactFieldWithLabel(
      label = "Texto del mensaje (${template.length}/1500)",
      modifier = Modifier.fillMaxWidth(),
    ) {
      MalvinasCompactTextField(
        value = template,
        onValueChange = onTemplateChange,
        singleLine = false,
        minLines = 4,
        maxLines = 10,
        minHeight = 82.dp,
        modifier = Modifier.testTag(inputTestTag),
      )
    }

    Surface(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(10.dp),
      color = Color(0xFF042230),
      border = BorderStroke(1.dp, ArgNightBorder),
    ) {
      Column(
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
      ) {
        Text(
          text = "Vista previa",
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          color = ArgCelesteBright,
        )
        Text(
          text = previewText,
          style = MaterialTheme.typography.bodySmall,
          color = DarkTextPrimary,
        )
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(7.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      MalvinasOutlinedCyanButton(
        text = "Restablecer",
        leadingIcon = Icons.Filled.RestartAlt,
        onClick = onResetTemplate,
        minHeight = 34.dp,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
        modifier = Modifier.weight(1f).testTag(resetTestTag),
      )
      MalvinasCyanButton(
        text = "Probar WA",
        leadingIcon = Icons.AutoMirrored.Filled.Send,
        onClick = onTestWhatsApp,
        minHeight = 34.dp,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
        modifier = Modifier.weight(1f).testTag(testWhatsAppTestTag),
      )
    }
  }
}
