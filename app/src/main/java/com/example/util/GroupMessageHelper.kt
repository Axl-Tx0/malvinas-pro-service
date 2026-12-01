package com.example.util

import androidx.compose.runtime.Immutable
import com.example.data.model.UserSettings
import com.example.data.model.VpnAccount
import java.util.Locale

enum class GroupListScope(val label: String) {
  ALL("Todos"),
  PENDING_AND_EXPIRED("Pendientes y vencidos"),
  PAID_ONLY("Solo al día"),
}

@Immutable
data class GroupStatusCounts(
  val paidCount: Int,
  val pendingCount: Int,
  val expiredCount: Int,
) {
  val totalCount: Int
    get() = paidCount + pendingCount + expiredCount
}

object GroupMessageHelper {
  const val DEFAULT_GROUP_FEE = 4000.0

  val ANNOUNCEMENT_RULE_PRESETS: List<String> =
    listOf(
      "Enviar comprobante por privado para mantener el acceso.",
      "Renovar antes del vencimiento para evitar cortes.",
      "Plazo de renovación hasta el día 5 del mes.",
      "Plazo de renovación hasta el día 10 del mes.",
    )

  fun computeStatusCounts(
    accounts: List<VpnAccount>,
    nowMillis: Long = System.currentTimeMillis(),
  ): GroupStatusCounts {
    val startOfToday = Formatters.startOfLocalDayMillis(nowMillis)
    var paid = 0
    var pending = 0
    var expired = 0
    accounts.forEach { vpn ->
      if (vpn.archived) return@forEach
      val daysLeft = Formatters.daysUntilLocalDayFromStart(vpn.expirationMillis, startOfToday)
      when {
        vpn.isPaid && daysLeft > 1 -> paid++
        !vpn.isPaid && daysLeft < 0 -> expired++
        else -> pending++
      }
    }
    return GroupStatusCounts(
      paidCount = paid,
      pendingCount = pending,
      expiredCount = expired,
    )
  }

  /**
   * Detects the most frequent positive fee across active [accounts] (e.g. $4.000),
   * falling back to [fallback] when no amounts are recorded yet.
   */
  fun detectDefaultGroupFee(
    accounts: List<VpnAccount>,
    fallback: Double = DEFAULT_GROUP_FEE,
  ): Double {
    val positiveAmounts =
      accounts.asSequence().filter { !it.archived }.map { it.amountToCharge }.filter { it > 0.0 }.toList()
    if (positiveAmounts.isEmpty()) return fallback
    return positiveAmounts
      .groupingBy { Math.round(it * 100.0) }
      .eachCount()
      .maxByOrNull { it.value }
      ?.key
      ?.let { it / 100.0 }
      ?: fallback
  }

  /**
   * Generates a group-ready status roster (✅ Al día / ⏳ Por vencer / ❌ Vencidos)
   * strictly omitting phone numbers so member privacy is protected inside WhatsApp groups.
   */
  fun buildGroupStatusListMessage(
    accounts: List<VpnAccount>,
    settings: UserSettings,
    scope: GroupListScope = GroupListScope.ALL,
    includeUsername: Boolean = true,
    includeExpirationDate: Boolean = true,
    includePaymentFooter: Boolean = true,
    nowMillis: Long = System.currentTimeMillis(),
  ): String {
    val businessName = settings.businessName.ifBlank { UserSettings.DEFAULT_BUSINESS_NAME }
    val startOfToday = Formatters.startOfLocalDayMillis(nowMillis)
    val todayLabel = Formatters.formatDate(nowMillis)

    val paidList = mutableListOf<Pair<VpnAccount, Int>>()
    val pendingList = mutableListOf<Pair<VpnAccount, Int>>()
    val expiredList = mutableListOf<Pair<VpnAccount, Int>>()

    accounts.forEach { vpn ->
      if (vpn.archived) return@forEach
      val daysLeft = Formatters.daysUntilLocalDayFromStart(vpn.expirationMillis, startOfToday)
      when {
        vpn.isPaid && daysLeft > 1 -> paidList.add(vpn to daysLeft)
        !vpn.isPaid && daysLeft < 0 -> expiredList.add(vpn to daysLeft)
        else -> pendingList.add(vpn to daysLeft)
      }
    }

    val nameComparator = compareBy<Pair<VpnAccount, Int>> { Formatters.normalizeForSearch(it.first.clientName) }
    paidList.sortWith(nameComparator)
    pendingList.sortWith(compareBy<Pair<VpnAccount, Int>> { it.second }.then(nameComparator))
    expiredList.sortWith(compareBy<Pair<VpnAccount, Int>> { it.second }.then(nameComparator))

    fun formatMemberLine(vpn: VpnAccount, daysLeft: Int, prefix: String): String {
      return buildString {
        append(prefix)
        append(' ')
        append(vpn.clientName.trim())
        if (includeUsername && vpn.vpnUsername.isNotBlank()) {
          append(" (@")
          append(vpn.vpnUsername.trim())
          append(')')
        }
        if (includeExpirationDate && vpn.expirationMillis > 0L) {
          val shortDate = Formatters.formatDayAndMonthFromMillis(vpn.expirationMillis)
          append(" — ")
          when {
            daysLeft < 0 -> append("venció $shortDate")
            daysLeft == 0 -> append("vence HOY")
            daysLeft == 1 -> append("vence MAÑANA")
            else -> append("hasta $shortDate")
          }
        }
      }
    }

    return buildString {
      appendLine("📢 *ESTADO DEL GRUPO — $businessName*")
      appendLine("📅 Actualizado: $todayLabel")
      appendLine("✅ ${paidList.size} al día · ⏳ ${pendingList.size} por vencer · ❌ ${expiredList.size} vencidos")

      val showPaid = scope == GroupListScope.ALL || scope == GroupListScope.PAID_ONLY
      val showPendingAndExpired = scope == GroupListScope.ALL || scope == GroupListScope.PENDING_AND_EXPIRED

      if (showPaid) {
        appendLine()
        appendLine("✅ *AL DÍA (${paidList.size}):*")
        if (paidList.isEmpty()) {
          appendLine("• Ninguno por el momento")
        } else {
          paidList.forEach { (vpn, daysLeft) ->
            appendLine(formatMemberLine(vpn, daysLeft, "•"))
          }
        }
      }

      if (showPendingAndExpired && pendingList.isNotEmpty()) {
        appendLine()
        appendLine("⏳ *POR VENCER / PENDIENTES (${pendingList.size}):*")
        pendingList.forEach { (vpn, daysLeft) ->
          appendLine(formatMemberLine(vpn, daysLeft, "•"))
        }
      }

      if (showPendingAndExpired && expiredList.isNotEmpty()) {
        appendLine()
        appendLine("❌ *VENCIDOS (${expiredList.size}):*")
        expiredList.forEach { (vpn, daysLeft) ->
          appendLine(formatMemberLine(vpn, daysLeft, "•"))
        }
      }

      if (showPendingAndExpired && pendingList.isEmpty() && expiredList.isEmpty()) {
        appendLine()
        appendLine("🎉 ¡Todos los miembros están al día!")
      }

      if (includePaymentFooter) {
        appendLine()
        if (settings.paymentAlias.isNotBlank()) {
          appendLine("💳 Para renovar, transferí al Alias: *${settings.paymentAlias.trim()}* y mandá el comprobante por privado.")
        } else {
          appendLine("📩 Para renovar, enviá tu comprobante por privado.")
        }
      }
    }.trimEnd()
  }

  /**
   * Generates a monthly announcement ready to post to a paid WhatsApp group,
   * including fee, duration, rules/deadline, optional active count, and Alias/CBU/Link block.
   */
  fun buildGroupAnnouncementMessage(
    settings: UserSettings,
    title: String,
    monthlyFee: Double,
    durationDays: Int = settings.defaultVpnDays.toInt().coerceIn(1, 365),
    deadlineOrRuleNote: String = ANNOUNCEMENT_RULE_PRESETS.first(),
    includePaymentDetails: Boolean = true,
    includeMemberCounts: Boolean = false,
    counts: GroupStatusCounts = GroupStatusCounts(0, 0, 0),
  ): String {
    val businessName = settings.businessName.ifBlank { UserSettings.DEFAULT_BUSINESS_NAME }
    val cleanTitle = title.trim().ifBlank { "Renovación mensual" }
    val feeText = Formatters.formatCurrency(monthlyFee.coerceAtLeast(0.0))
    val cleanNote = deadlineOrRuleNote.trim()

    return buildString {
      appendLine("📢 *${cleanTitle.uppercase(Locale.ROOT)}*")
      appendLine("🌐 *$businessName*")
      appendLine()
      appendLine("👋 ¡Hola grupo! Les recordamos los datos para la renovación mensual de la conexión:")
      appendLine()
      appendLine("💰 *Valor mensual:* $feeText")
      appendLine("⏳ *Duración:* $durationDays días de acceso")
      if (cleanNote.isNotBlank()) {
        appendLine("📌 *Importante:* $cleanNote")
      }
      if (includeMemberCounts && counts.totalCount > 0) {
        appendLine("👥 *Estado actual:* ${counts.paidCount}/${counts.totalCount} al día")
      }

      if (includePaymentDetails) {
        val paymentBlock = WhatsAppHelper.buildPaymentDetailsBlock(settings)
        if (paymentBlock.isNotBlank()) {
          appendLine()
          appendLine(paymentBlock)
        }
      }

      appendLine()
      appendLine("📩 *Una vez realizada la transferencia, enviá el comprobante por privado* para renovar tus $durationDays días.")
      append("¡Gracias por ser parte! 💙")
    }
  }
}
