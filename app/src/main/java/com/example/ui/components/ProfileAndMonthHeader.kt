package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.ArgCelesteBright
import com.example.ui.theme.ArgNightBg
import com.example.ui.theme.ArgNightBorder
import com.example.ui.theme.ArgNightSurface
import com.example.ui.theme.ArgSolGold
import com.example.ui.theme.CoralExpense
import com.example.ui.theme.DarkTextPrimary
import com.example.ui.theme.DarkTextSecondary
import com.example.ui.theme.EmeraldIncome
import com.example.util.AccessControlConfig
import com.example.util.Formatters

@Composable
fun MonthSelectorBar(
  monthKey: String,
  onPreviousMonth: () -> Unit,
  onNextMonth: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth().height(38.dp),
    shape = RoundedCornerShape(10.dp),
    color = ArgNightSurface,
    border = BorderStroke(1.dp, ArgNightBorder),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      IconButton(
        onClick = onPreviousMonth,
        modifier = Modifier.size(36.dp).testTag("month_prev_button"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
          contentDescription = "Mes anterior",
          tint = DarkTextPrimary,
          modifier = Modifier.size(20.dp),
        )
      }
      Text(
        text = Formatters.formatMonthTitle(monthKey),
        style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
        fontWeight = FontWeight.Bold,
        color = DarkTextPrimary,
      )
      IconButton(
        onClick = onNextMonth,
        modifier = Modifier.size(36.dp).testTag("month_next_button"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
          contentDescription = "Mes siguiente",
          tint = DarkTextPrimary,
          modifier = Modifier.size(20.dp),
        )
      }
    }
  }
}

@Composable
fun AccountAndNotificationDialog(
  userEmail: String?,
  userName: String?,
  hasNotificationPermission: Boolean,
  reminderHour: Int = 9,
  isAdmin: Boolean = false,
  onOpenUserAccessManager: () -> Unit = {},
  onRequestNotificationPermission: () -> Unit,
  onSendTestNotification: () -> Unit,
  onOpenSettings: () -> Unit,
  onSignOut: () -> Unit,
  onDismiss: () -> Unit,
) {
  val isEffectiveAdmin = isAdmin || AccessControlConfig.isAdminEmail(userEmail)
  val displayName = userName?.takeIf { it.isNotBlank() } ?: "Cuenta Malvinas Pro"

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Box(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
      contentAlignment = Alignment.BottomCenter,
    ) {
      Surface(
        modifier = Modifier.fillMaxWidth().widthIn(max = 420.dp),
        shape = RoundedCornerShape(22.dp),
        color = ArgNightSurface,
        border = BorderStroke(1.dp, ArgCelesteBright.copy(alpha = 0.55f)),
      ) {
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .background(
                Brush.verticalGradient(
                  listOf(Color(0xFF061E36), ArgNightBg)
                )
              )
              .padding(horizontal = 16.dp, vertical = 12.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          // Handle bar
          Box(
            modifier =
              Modifier.width(38.dp)
                .height(3.5.dp)
                .background(ArgCelesteBright.copy(alpha = 0.55f), RoundedCornerShape(50))
          )

          // Header row: Mi perfil + ×
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = "Mi perfil",
              style = MaterialTheme.typography.headlineSmall,
              fontWeight = FontWeight.Bold,
              color = DarkTextPrimary,
            )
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

          // Circular glowing cyan avatar
          Surface(
            modifier = Modifier.size(68.dp),
            shape = CircleShape,
            color = Color(0xFF062542),
            border = BorderStroke(1.6.dp, ArgCelesteBright.copy(alpha = 0.85f)),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Filled.Person,
                contentDescription = null,
                tint = ArgCelesteBright,
                modifier = Modifier.size(36.dp),
              )
            }
          }

          // Name + Admin pill + Email
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = displayName,
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 17.sp),
                fontWeight = FontWeight.Bold,
                color = DarkTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              if (isEffectiveAdmin) {
                MalvinasRoleBadge(
                  text = AccessControlConfig.ADMIN_ROLE_LABEL,
                  containerColor = ArgSolGold,
                  contentColor = Color(0xFF1F1500),
                )
              }
            }
            if (!userEmail.isNullOrBlank()) {
              Text(
                text = userEmail,
                style = MaterialTheme.typography.bodySmall,
                color = DarkTextSecondary,
                textAlign = TextAlign.Center,
              )
            }
          }

          // Notifications status card
          MalvinasCard(
            shape = RoundedCornerShape(12.dp),
            borderColor = ArgNightBorder,
            containerColor = Color(0xFF04172C),
            contentPadding = PaddingValues(11.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.NotificationsActive,
                contentDescription = null,
                tint = if (hasNotificationPermission) EmeraldIncome else CoralExpense,
                modifier = Modifier.size(22.dp),
              )
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text =
                    if (hasNotificationPermission) "Alertas de clientes activas"
                    else "Permiso de notificaciones desactivado",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = DarkTextPrimary,
                )
                Text(
                  text =
                    if (hasNotificationPermission) {
                      "1 día antes del vencimiento a las ${reminderHour.toString().padStart(2, '0')}:00 hs"
                    } else {
                      "Activalo para recibir avisos automáticos"
                    },
                  style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                  color = DarkTextSecondary,
                )
              }
            }

            Spacer(modifier = Modifier.height(9.dp))

            if (!hasNotificationPermission) {
              Button(
                onClick = onRequestNotificationPermission,
                shape = MalvinasStyles.PillShape,
                colors =
                  ButtonDefaults.buttonColors(
                    containerColor = ArgCelesteBright,
                    contentColor = Color(0xFF021626),
                  ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.fillMaxWidth().height(38.dp),
              ) {
                Text(
                  "Permitir notificaciones",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                )
              }
            } else {
              MalvinasOutlinedCyanButton(
                text = "Probar notificación de vencimiento",
                onClick = onSendTestNotification,
                minHeight = 36.dp,
                modifier = Modifier.fillMaxWidth().testTag("test_notification_button"),
              )
            }
          }

          if (isAdmin) {
            MalvinasCyanButton(
              text = "Gestionar usuarios y accesos",
              leadingIcon = Icons.Filled.AdminPanelSettings,
              onClick = onOpenUserAccessManager,
              minHeight = 42.dp,
              modifier = Modifier.fillMaxWidth().testTag("dialog_open_user_access_admin_button"),
            )
          }

          MalvinasOutlinedCyanButton(
            text = "Configurar mensajes y ajustes",
            leadingIcon = Icons.Filled.Settings,
            onClick = onOpenSettings,
            minHeight = 42.dp,
            modifier = Modifier.fillMaxWidth().testTag("dialog_open_settings_button"),
          )

          MalvinasSubtleDivider()

          MalvinasDangerOutlinedButton(
            text = "Cerrar sesión",
            leadingIcon = Icons.AutoMirrored.Filled.Logout,
            onClick = onSignOut,
            minHeight = 40.dp,
            modifier = Modifier.fillMaxWidth().testTag("sign_out_button"),
          )
        }
      }
    }
  }
}
