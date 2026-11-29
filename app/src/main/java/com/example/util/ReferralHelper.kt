package com.example.util

import androidx.compose.runtime.Immutable
import com.example.data.model.UserSettings
import com.example.data.model.VpnAccount

@Immutable
data class ReferrerRankingItem(
  val referrerName: String,
  val matchedAccount: VpnAccount?,
  val totalReferred: Int,
  val activeReferred: Int,
  val referredNames: List<String>,
)

@Immutable
data class ReferralOverviewStats(
  val totalReferredClients: Int,
  val totalAmbassadors: Int,
  val activeReferredClients: Int,
  val ranking: List<ReferrerRankingItem>,
)

object ReferralHelper {
  val BONUS_DAY_OPTIONS: List<Int> = listOf(7, 15, 30)

  fun buildReferralOverview(
    accounts: List<VpnAccount>,
    nowMillis: Long = System.currentTimeMillis(),
  ): ReferralOverviewStats {
    if (accounts.isEmpty()) {
      return ReferralOverviewStats(0, 0, 0, emptyList())
    }
    val startOfToday = Formatters.startOfLocalDayMillis(nowMillis)

    // Index existing clients by normalized name and @username for O(1) referrer matching
    val accountByNormName = HashMap<String, VpnAccount>(accounts.size * 2)
    val accountByNormUser = HashMap<String, VpnAccount>(accounts.size * 2)
    for (acc in accounts) {
      val normName = Formatters.normalizeForSearch(acc.clientName)
      if (normName.isNotBlank() && normName !in accountByNormName) {
        accountByNormName[normName] = acc
      }
      val normUser = Formatters.normalizeForSearch(acc.vpnUsername.removePrefix("@"))
      if (normUser.isNotBlank() && normUser !in accountByNormUser) {
        accountByNormUser[normUser] = acc
      }
    }

    data class GroupBucket(
      var displayName: String,
      var matched: VpnAccount?,
      var total: Int = 0,
      var active: Int = 0,
      val names: MutableList<String> = mutableListOf(),
    )

    val buckets = LinkedHashMap<String, GroupBucket>()
    var totalReferredClients = 0
    var activeReferredClients = 0

    for (acc in accounts) {
      val rawRef = acc.referredBy.trim()
      if (rawRef.isBlank()) continue
      val cleanRefKey = Formatters.normalizeForSearch(rawRef.removePrefix("@"))
      if (cleanRefKey.isBlank()) continue

      val matched = accountByNormName[cleanRefKey] ?: accountByNormUser[cleanRefKey]
      val canonicalKey =
        if (matched != null) {
          "id:${matched.id.ifBlank { Formatters.normalizeForSearch(matched.clientName) }}"
        } else {
          "raw:$cleanRefKey"
        }

      val isActive =
        acc.isPaid || Formatters.daysUntilLocalDayFromStart(acc.expirationMillis, startOfToday) >= 0

      totalReferredClients++
      if (isActive) activeReferredClients++

      val bucket =
        buckets.getOrPut(canonicalKey) {
          GroupBucket(
            displayName = matched?.clientName?.ifBlank { rawRef } ?: rawRef,
            matched = matched,
          )
        }
      bucket.total++
      if (isActive) bucket.active++
      bucket.names.add(acc.clientName.trim())
    }

    val ranking =
      buckets.values
        .map { b ->
          ReferrerRankingItem(
            referrerName = b.displayName,
            matchedAccount = b.matched,
            totalReferred = b.total,
            activeReferred = b.active,
            referredNames = b.names.sortedBy { Formatters.normalizeForSearch(it) },
          )
        }
        .sortedWith(
          compareByDescending<ReferrerRankingItem> { it.totalReferred }
            .thenByDescending { it.activeReferred }
            .thenBy { Formatters.normalizeForSearch(it.referrerName) }
        )

    return ReferralOverviewStats(
      totalReferredClients = totalReferredClients,
      totalAmbassadors = ranking.size,
      activeReferredClients = activeReferredClients,
      ranking = ranking,
    )
  }

  fun buildReferralRewardMessage(
    referrerName: String,
    bonusDays: Int,
    newExpirationMillis: Long,
    totalReferred: Int,
    settings: UserSettings = UserSettings(),
  ): String {
    val businessName = settings.businessName.ifBlank { UserSettings.DEFAULT_BUSINESS_NAME }
    val expDate = if (newExpirationMillis > 0L) Formatters.formatDate(newExpirationMillis) else ""
    val friendsLabel = if (totalReferred == 1) "1 amigo" else "$totalReferred amigos"
    return if (bonusDays > 0) {
      """
      🎉 *¡FELICITACIONES, ${referrerName.trim()}!*

      💙 Desde *$businessName* queremos agradecerte por recomendar el grupo (ya sumaste *$friendsLabel* 🙌).

      🎁 *Premio acreditado:* +$bonusDays días GRATIS de conexión
      📅 *Tu nuevo vencimiento:* $expDate

      ¡Gracias por compartir y ser parte! 🚀🌐
      """.trimIndent()
    } else {
      buildString {
        appendLine("💙 *¡GRACIAS, ${referrerName.trim().uppercase()}!*")
        appendLine()
        appendLine("Desde *$businessName* queremos agradecerte por recomendar el grupo (ya sumaste *$friendsLabel* 🙌).")
        if (expDate.isNotBlank()) {
          appendLine("📅 *Tu vencimiento actual:* $expDate")
        }
        appendLine()
        append("¡Gracias por compartir y ser parte! 🚀🌐")
      }
    }
  }
}
