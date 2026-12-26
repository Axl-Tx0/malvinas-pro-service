package com.example.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.model.Reseller
import com.example.data.model.UserSettings
import com.example.data.model.VpnAccount

object WhatsAppHelper {

  fun sanitizePhoneDigits(rawPhone: String, defaultCountryCode: String = ""): String {
    val trimmed = rawPhone.trim()
    if (trimmed.isBlank()) return ""
    val digits = trimmed.filter { it.isDigit() }
    if (digits.isBlank()) return ""
    val countryDigits = defaultCountryCode.filter { it.isDigit() }
    return if (
      countryDigits.isNotEmpty() &&
        !trimmed.startsWith("+") &&
        !digits.startsWith(countryDigits) &&
        digits.length <= 10
    ) {
      "$countryDigits$digits"
    } else {
      digits
    }
  }

  fun renderTemplate(template: String, variables: Map<String, String>): String {
    var rendered = template
    variables.forEach { (key, value) ->
      rendered = rendered.replace("{$key}", value)
    }
    return rendered
  }

  fun buildVpnReminderMessage(
    vpn: VpnAccount,
    settings: UserSettings = UserSettings(),
    forceTomorrowLabel: Boolean = false,
  ): String {
    val daysLeft = Formatters.daysUntilLocalDay(vpn.expirationMillis)
    val dayAndMonth = Formatters.formatDayAndMonthFromMillis(vpn.expirationMillis)
    val periodText =
      if (vpn.expirationMillis > 0L) {
        Formatters.formatMonthTitle(Formatters.monthKeyFromMillis(vpn.expirationMillis))
      } else {
        "Actual"
      }
    val amountText = Formatters.formatCurrency(vpn.amountToCharge)
    val dueDateText =
      when {
        vpn.expirationMillis <= 0L -> "Sin fecha"
        forceTomorrowLabel -> "$dayAndMonth (vence mañana)"
        daysLeft < 0 -> "$dayAndMonth (vencido)"
        daysLeft == 0 -> "$dayAndMonth (vence hoy)"
        daysLeft == 1 -> "$dayAndMonth (vence mañana)"
        else -> dayAndMonth
      }
    val serviceLabel =
      when {
        vpn.planName.isNotBlank() && vpn.vpnUsername.isNotBlank() ->
          "${vpn.planName} (@${vpn.vpnUsername})"
        vpn.vpnUsername.isNotBlank() -> "@${vpn.vpnUsername}"
        vpn.planName.isNotBlank() -> vpn.planName
        else -> "Servicio contratado"
      }
    val businessName = settings.businessName.ifBlank { UserSettings.DEFAULT_BUSINESS_NAME }
    val template =
      if (vpn.isGroupClient) {
        settings.whatsappClientTemplate.ifBlank { UserSettings.DEFAULT_CLIENT_TEMPLATE }
      } else {
        settings.whatsappVpnTemplate.ifBlank { UserSettings.DEFAULT_VPN_TEMPLATE }
      }
    val paymentBlock = buildPaymentDetailsBlock(settings)
    val rendered =
      renderTemplate(
        template = template,
        variables =
          mapOf(
            "nombre" to vpn.clientName,
            "servicio" to serviceLabel,
            "usuario" to vpn.vpnUsername,
            "usuario_vpn" to vpn.vpnUsername,
            "periodo" to periodText,
            "monto" to amountText,
            "vencimiento" to dueDateText,
            "empresa" to businessName,
            "datos_pago" to paymentBlock,
          ),
      )
    val withPaymentMethod =
      if (paymentBlock.isNotBlank() && !rendered.contains(paymentBlock)) {
        "$rendered\n\n$paymentBlock"
      } else {
        rendered
      }
    return withPaymentMethod.replace(Regex("\n{3,}"), "\n\n").trim()
  }

  fun buildPaymentDetailsBlock(settings: UserSettings): String {
    val lines = buildList {
      if (settings.paymentBankOrWallet.isNotBlank()) {
        add("🏦 Medio: ${settings.paymentBankOrWallet.trim()}")
      }
      if (settings.paymentHolderName.isNotBlank()) {
        add("👤 Titular: ${settings.paymentHolderName.trim()}")
      }
      if (settings.paymentAlias.isNotBlank()) {
        add("🏷️ Alias: *${settings.paymentAlias.trim()}*")
      }
      if (settings.paymentCbuCvu.isNotBlank()) {
        add("🔢 CBU/CVU: ${settings.paymentCbuCvu.trim()}")
      }
      if (settings.paymentLink.isNotBlank()) {
        add("🔗 Link de pago: ${settings.paymentLink.trim()}")
      }
    }
    if (lines.isEmpty()) return ""
    return "💳 *Datos de pago:*\n" + lines.joinToString("\n")
  }

  fun buildCompactPaymentSummary(settings: UserSettings): String {
    val lines = buildList {
      if (settings.paymentBankOrWallet.isNotBlank()) {
        add("Medio: ${settings.paymentBankOrWallet.trim()}")
      }
      if (settings.paymentHolderName.isNotBlank()) {
        add("Titular: ${settings.paymentHolderName.trim()}")
      }
      if (settings.paymentAlias.isNotBlank()) {
        add("Alias: ${settings.paymentAlias.trim()}")
      }
      if (settings.paymentCbuCvu.isNotBlank()) {
        add("CBU/CVU: ${settings.paymentCbuCvu.trim()}")
      }
      if (settings.paymentLink.isNotBlank()) {
        add("Link: ${settings.paymentLink.trim()}")
      }
    }
    if (lines.isEmpty()) return ""
    return "Datos de pago:\n" + lines.joinToString("\n")
  }

  fun buildStandalonePaymentInfoMessage(
    settings: UserSettings,
    recipientName: String = "",
    amount: Double? = null,
    serviceDetail: String = "",
  ): String {
    val businessName = settings.businessName.ifBlank { UserSettings.DEFAULT_BUSINESS_NAME }
    val block = buildPaymentDetailsBlock(settings)
    if (block.isBlank()) return ""
    val greeting =
      if (recipientName.isNotBlank()) {
        "👋 ¡Hola, ${recipientName.trim()}!"
      } else {
        "👋 ¡Hola!"
      }
    val detailLines = buildList {
      if (serviceDetail.isNotBlank()) {
        add("📡 Servicio: ${serviceDetail.trim()}")
      }
      if (amount != null && amount > 0.0) {
        add("💰 Importe: *${Formatters.formatCurrency(amount)}*")
      }
    }
    val detailSection =
      if (detailLines.isNotEmpty()) {
        "\n\n" + detailLines.joinToString("\n")
      } else {
        ""
      }
    return """
      $greeting$detailSection

      $block

      📩 Cuando realices el pago, enviame el comprobante por acá.
      ¡Muchas gracias! 💙
      $businessName 🌐
    """.trimIndent()
  }

  fun buildAppAccessCredentialsMessage(
    displayName: String,
    accountId: String,
    password: String?,
    businessName: String,
  ): String {
    val appBrand = businessName.ifBlank { UserSettings.DEFAULT_BUSINESS_NAME }
    val cleanName = displayName.trim().ifBlank { accountId.trim() }
    val cleanId = accountId.trim()
    return if (!password.isNullOrBlank()) {
      """
      👋 ¡Hola, $cleanName!

      🔐 Te comparto tus datos de acceso para $appBrand:
      👤 Usuario: $cleanId
      🔑 Contraseña: $password

      Pasos para entrar:
      1) Abrí la app e ingresá tu usuario y contraseña de arriba.
      2) Cuando te pida el PIN aleatorio de 6 dígitos, avisame y te paso el código que me aparece para confirmar tu identidad.
      """.trimIndent()
    } else {
      """
      👋 ¡Hola, $cleanName!

      🔐 Recordatorio de tu usuario de acceso para $appBrand:
      👤 Usuario: $cleanId

      Abrí la app e ingresá con tu usuario y contraseña. Si necesitás una clave nueva o tu PIN de verificación, avisame por acá.
      """.trimIndent()
    }
  }

  fun buildVpnAccountDetailsMessage(
    vpn: VpnAccount,
    settings: UserSettings = UserSettings(),
  ): String {
    val businessName = settings.businessName.ifBlank { UserSettings.DEFAULT_BUSINESS_NAME }
    val lines = buildList {
      if (vpn.vpnUsername.isNotBlank()) {
        add("👤 Usuario: @${vpn.vpnUsername.trim()}")
      }
      if (vpn.planName.isNotBlank()) {
        add("📡 Plan / Servicio: ${vpn.planName.trim()}")
      }
      if (vpn.expirationMillis > 0L) {
        add("📅 Vencimiento: ${Formatters.formatDate(vpn.expirationMillis)}")
      }
      if (vpn.amountToCharge > 0.0) {
        add("💰 Importe: *${Formatters.formatCurrency(vpn.amountToCharge)}*")
      }
    }
    val detailsBlock = lines.joinToString("\n")
    val paymentBlock = buildPaymentDetailsBlock(settings)
    return buildString {
      append("👋 ¡Hola, ").append(vpn.clientName.trim()).append("!\n\n")
      append("📋 *Datos de tu servicio en ").append(businessName).append(":*")
      if (detailsBlock.isNotBlank()) {
        append('\n').append(detailsBlock)
      }
      append("\n\n")
      if (paymentBlock.isNotBlank()) {
        append(paymentBlock)
        append("\n\n📩 Cuando realices el pago, enviame el comprobante por acá. 💙")
      } else {
        append("Enseguida te paso los datos del método de pago para abonar. 💙")
      }
    }
  }

  fun buildResellerSummaryMessage(
    reseller: Reseller,
    settings: UserSettings = UserSettings(),
    forceTomorrowLabel: Boolean = false,
  ): String {
    val businessName = settings.businessName.ifBlank { UserSettings.DEFAULT_BUSINESS_NAME }
    val unitPrice = Formatters.formatCurrency(reseller.pricePerCredit)
    val total = Formatters.formatCurrency(reseller.computedTotal)
    val expirationLine =
      if (reseller.expirationMillis > 0L) {
        val daysLeft = Formatters.daysUntilLocalDay(reseller.expirationMillis)
        val dateText = Formatters.formatDayAndMonthFromMillis(reseller.expirationMillis)
        val statusSuffix =
          when {
            forceTomorrowLabel -> " (vence mañana)"
            daysLeft < 0 -> " (vencido)"
            daysLeft == 0 -> " (vence hoy)"
            daysLeft == 1 -> " (vence mañana)"
            else -> ""
          }
        "\n⏰ Vencimiento (cada 30 días): $dateText$statusSuffix"
      } else {
        ""
      }
    val paymentBlock = buildPaymentDetailsBlock(settings)
    return buildString {
      append("👋 ¡Hola, ").append(reseller.name).append("!\n\n")
      append("💙 Resumen de tus créditos en ").append(businessName).append(":\n\n")
      append("🎟️ Créditos disponibles: ").append(reseller.creditsCount).append('\n')
      append("💵 Valor por crédito: ").append(unitPrice).append('\n')
      append("💰 Total: ").append(total).append(expirationLine)
      if (paymentBlock.isNotBlank()) {
        append("\n\n").append(paymentBlock)
      }
      append("\n\n¡Gracias por trabajar con nosotros! 🚀")
    }
  }

  fun buildPaymentReceiptMessage(
    receipt: PaymentReceiptData,
    settings: UserSettings = UserSettings(),
  ): String {
    val businessName = settings.businessName.ifBlank { UserSettings.DEFAULT_BUSINESS_NAME }
    val amountText = Formatters.formatCurrency(receipt.amount)
    val paidDateText = Formatters.formatDate(receipt.paidAtMillis)
    val nextDueLine =
      if (receipt.nextExpirationMillis > 0L) {
        "\n📅 Próximo vencimiento: ${Formatters.formatDate(receipt.nextExpirationMillis)}"
      } else {
        ""
      }
    val detailLine =
      if (receipt.serviceDetail.isNotBlank()) {
        "\n📡 Detalle: ${receipt.serviceDetail}"
      } else {
        ""
      }
    return """
      ✅ *COMPROBANTE DE PAGO*
      🏢 $businessName
      🧾 N° ${receipt.receiptCode}

      👤 Cliente: ${receipt.recipientName}$detailLine
      💰 Monto abonado: *$amountText*
      🗓️ Fecha de pago: $paidDateText$nextDueLine
      📌 Estado: *PAGADO*

      ¡Muchas gracias por tu pago y confianza! 💙
      $businessName 🌐
    """.trimIndent()
  }

  fun generateReceiptCode(nowMillis: Long = System.currentTimeMillis()): String {
    val cal = java.util.Calendar.getInstance().apply { timeInMillis = nowMillis }
    val day = cal.get(java.util.Calendar.DAY_OF_MONTH)
    val month = cal.get(java.util.Calendar.MONTH) + 1
    val suffix = ((nowMillis / 100L) % 10_000L).toInt().toString().padStart(4, '0')
    return "MP-%02d%02d-%s".format(java.util.Locale.US, day, month, suffix)
  }

  fun buildWhatsAppIntent(
    rawPhone: String,
    message: String,
    defaultCountryCode: String = "",
  ): Intent {
    val digits = sanitizePhoneDigits(rawPhone, defaultCountryCode)
    val encodedMessage = Uri.encode(message)
    val url =
      if (digits.isNotEmpty()) {
        "https://wa.me/$digits?text=$encodedMessage"
      } else {
        "https://wa.me/?text=$encodedMessage"
      }
    return Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
  }

  fun openWhatsApp(
    context: Context,
    rawPhone: String,
    message: String,
    defaultCountryCode: String = "",
  ): Boolean {
    val intent = buildWhatsAppIntent(rawPhone, message, defaultCountryCode)
    return try {
      context.startActivity(intent)
      true
    } catch (_: ActivityNotFoundException) {
      false
    }
  }

  /**
   * Shares a text broadcast directly to WhatsApp (letting the user pick their group)
   * without URL query-string length limits, falling back to WhatsApp Business or the Android share sheet.
   */
  fun shareToWhatsAppGroup(
    context: Context,
    message: String,
  ): Boolean {
    val packages = listOf("com.whatsapp", "com.whatsapp.w4b")
    for (pkg in packages) {
      val directIntent =
        Intent(Intent.ACTION_SEND).apply {
          type = "text/plain"
          putExtra(Intent.EXTRA_TEXT, message)
          setPackage(pkg)
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
      try {
        context.startActivity(directIntent)
        return true
      } catch (_: ActivityNotFoundException) {
        // Try next installed WhatsApp variant
      }
    }
    return try {
      val shareIntent =
        Intent(Intent.ACTION_SEND).apply {
          type = "text/plain"
          putExtra(Intent.EXTRA_TEXT, message)
        }
      val chooser =
        Intent.createChooser(shareIntent, "Enviar al grupo").apply {
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
      context.startActivity(chooser)
      true
    } catch (_: ActivityNotFoundException) {
      false
    }
  }
}

data class PaymentReceiptData(
  val recipientName: String,
  val recipientPhone: String,
  val serviceDetail: String,
  val amount: Double,
  val paidAtMillis: Long = System.currentTimeMillis(),
  val nextExpirationMillis: Long = 0L,
  val receiptCode: String = WhatsAppHelper.generateReceiptCode(),
)
