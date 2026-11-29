package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PersonAddAlt1
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.VpnAccount
import com.example.util.Formatters
import com.example.util.ReferralHelper
import com.example.util.ReferrerRankingItem

private val ReferralCardShape = RoundedCornerShape(14.dp)
private val ReferralMetricShape = RoundedCornerShape(12.dp)
private val ReferralChipButtonShape = RoundedCornerShape(10.dp)
private val ReferralMiniButtonPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)

@Composable
fun ReferralsRankingDialog(
  accounts: List<VpnAccount>,
  onGrantBonusDays: (referrer: VpnAccount, bonusDays: Int, totalReferred: Int) -> Unit,
  onSendRewardWhatsApp: (referrer: VpnAccount, totalReferred: Int) -> Unit,
  onDismiss: () -> Unit,
) {
  val overview = remember(accounts) { ReferralHelper.buildReferralOverview(accounts) }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Card(
      modifier =
        Modifier.fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 20.dp)
          .widthIn(max = 520.dp)
          .testTag("referrals_ranking_dialog"),
      shape = MaterialTheme.shapes.large,
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        AlbicelesteRibbonStripe(height = 5.dp, showSunBadge = true)
        Column(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Surface(
              shape = CircleShape,
              color = MaterialTheme.colorScheme.secondaryContainer,
              modifier = Modifier.size(42.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Filled.EmojiEvents,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSecondaryContainer,
                  modifier = Modifier.size(22.dp),
                )
              }
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Referidos · Traé un amigo",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "Ranking de quién trae más gente y premios gratis",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            IconButton(
              onClick = onDismiss,
              modifier = Modifier.testTag("referrals_close_icon"),
            ) {
              Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Cerrar ranking de referidos",
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            ReferralMetricBox(
              label = "Referidos",
              value = "${overview.totalReferredClients}",
              highlight = true,
              modifier = Modifier.weight(1f),
            )
            ReferralMetricBox(
              label = "Activos",
              value = "${overview.activeReferredClients}",
              modifier = Modifier.weight(1f),
            )
            ReferralMetricBox(
              label = "Embajadores",
              value = "${overview.totalAmbassadors}",
              modifier = Modifier.weight(1f),
            )
          }

          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

          if (overview.ranking.isEmpty()) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(vertical = 22.dp, horizontal = 10.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.PersonAddAlt1,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp),
              )
              Text(
                text = "Todavía no registraste referidos",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
              )
              Text(
                text =
                  "Cuando cargues o edites un cliente, completá el campo \"Referido por\" con el nombre de quien lo recomendó. Acá verás el ranking automático para premiarlo con días gratis.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
              )
            }
          } else {
            LazyColumn(
              modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              itemsIndexed(
                items = overview.ranking,
                key = { _, item -> item.matchedAccount?.id?.ifBlank { item.referrerName } ?: item.referrerName },
                contentType = { _, _ -> "referral_row" },
              ) { index, item ->
                ReferrerRankCard(
                  rank = index + 1,
                  item = item,
                  onGrantBonusDays = onGrantBonusDays,
                  onSendRewardWhatsApp = onSendRewardWhatsApp,
                )
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
          ) {
            TextButton(
              onClick = onDismiss,
              modifier = Modifier.testTag("referrals_close_button"),
            ) {
              Text("Cerrar")
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ReferralMetricBox(
  label: String,
  value: String,
  highlight: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val bg =
    if (highlight) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
  val fg =
    if (highlight) MaterialTheme.colorScheme.onPrimaryContainer
    else MaterialTheme.colorScheme.onSurface
  Column(
    modifier = modifier.clip(ReferralMetricShape).background(bg).padding(horizontal = 10.dp, vertical = 8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = value,
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = fg,
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun ReferrerRankCard(
  rank: Int,
  item: ReferrerRankingItem,
  onGrantBonusDays: (referrer: VpnAccount, bonusDays: Int, totalReferred: Int) -> Unit,
  onSendRewardWhatsApp: (referrer: VpnAccount, totalReferred: Int) -> Unit,
) {
  val colorScheme = MaterialTheme.colorScheme
  val medal =
    when (rank) {
      1 -> "🥇"
      2 -> "🥈"
      3 -> "🥉"
      else -> "#$rank"
    }
  val friendsPreview =
    remember(item.referredNames) {
      val shown = item.referredNames.take(4).joinToString(", ")
      if (item.referredNames.size > 4) "$shown (+${item.referredNames.size - 4} más)" else shown
    }
  val matched = item.matchedAccount

  Column(
    modifier =
      Modifier.fillMaxWidth()
        .clip(ReferralCardShape)
        .background(colorScheme.surfaceVariant.copy(alpha = 0.35f))
        .border(
          width = 1.dp,
          color = if (rank == 1) colorScheme.secondary.copy(alpha = 0.65f) else colorScheme.outlineVariant,
          shape = ReferralCardShape,
        )
        .padding(12.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Text(
        text = medal,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
      )
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = item.referrerName,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        if (matched != null && matched.expirationMillis > 0L) {
          Text(
            text = "Vence ${Formatters.formatDate(matched.expirationMillis)}",
            style = MaterialTheme.typography.labelSmall,
            color = colorScheme.onSurfaceVariant,
          )
        }
      }
      Box(
        modifier =
          Modifier.clip(RoundedCornerShape(8.dp))
            .background(colorScheme.tertiaryContainer)
            .padding(horizontal = 8.dp, vertical = 4.dp),
      ) {
        Text(
          text = "${item.totalReferred} ref. (${item.activeReferred} act.)",
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.SemiBold,
          color = colorScheme.onTertiaryContainer,
        )
      }
    }

    Text(
      text = "Trajo a: $friendsPreview",
      style = MaterialTheme.typography.bodySmall,
      color = colorScheme.onSurfaceVariant,
      maxLines = 2,
      overflow = TextOverflow.Ellipsis,
    )

    if (matched != null) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        ReferralHelper.BONUS_DAY_OPTIONS.forEach { days ->
          FilledTonalButton(
            onClick = { onGrantBonusDays(matched, days, item.totalReferred) },
            shape = ReferralChipButtonShape,
            contentPadding = ReferralMiniButtonPadding,
            modifier =
              Modifier.weight(1f).testTag("referral_bonus_${matched.id}_${days}d"),
          ) {
            Icon(
              imageVector = Icons.Filled.CardGiftcard,
              contentDescription = null,
              modifier = Modifier.size(14.dp),
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text("+${days}d", style = MaterialTheme.typography.labelMedium, maxLines = 1)
          }
        }
        OutlinedButton(
          onClick = { onSendRewardWhatsApp(matched, item.totalReferred) },
          shape = ReferralChipButtonShape,
          contentPadding = ReferralMiniButtonPadding,
          modifier = Modifier.testTag("referral_whatsapp_${matched.id}"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.Send,
            contentDescription = "Enviar agradecimiento por WhatsApp",
            modifier = Modifier.size(15.dp),
          )
        }
      }
    } else {
      Text(
        text = "Referente externo (no figura como cliente activo en tu padrón).",
        style = MaterialTheme.typography.labelSmall,
        color = colorScheme.onSurfaceVariant,
      )
    }
  }
}
