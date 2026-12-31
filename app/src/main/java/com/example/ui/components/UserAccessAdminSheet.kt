package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.AccessLogEntry
import com.example.data.model.AdminPinInboxItem
import com.example.data.model.AuthorizedUser
import com.example.data.model.UserSettings
import com.example.data.repository.AccessControlRepository
import com.example.util.AccessControlConfig
import com.example.util.PasswordHasher
import com.example.util.WhatsAppHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Check
import com.example.ui.theme.ArgCelesteBright
import com.example.ui.theme.ArgCelesteContainerDark
import com.example.ui.theme.ArgNightBg
import com.example.ui.theme.ArgNightBorder
import com.example.ui.theme.ArgNightSurface
import com.example.ui.theme.ArgNightSurfaceVariant
import com.example.ui.theme.ArgSolBorder
import com.example.ui.theme.ArgSolCardTint
import com.example.ui.theme.ArgSolGold
import com.example.ui.theme.CoralContainerDark
import com.example.ui.theme.CoralExpense
import com.example.ui.theme.DarkTextOnCyan
import com.example.ui.theme.DarkTextPrimary
import com.example.ui.theme.DarkTextSecondary
import com.example.ui.theme.EmeraldBadgeFill
import com.example.ui.theme.EmeraldContainerDark
import com.example.ui.theme.EmeraldIncome
import com.example.ui.theme.NavChromeBg
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

private data class ShareableCredentials(
  val displayName: String,
  val email: String,
  val password: String?,
  val isReset: Boolean,
)

private sealed interface AdminUsersUiState {
  data object Loading : AdminUsersUiState

  data class Ready(val users: List<AuthorizedUser>) : AdminUsersUiState

  data class Error(val message: String) : AdminUsersUiState
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserAccessAdminDialog(
  settings: UserSettings,
  onOpenSettings: () -> Unit,
  onDismiss: () -> Unit,
) {
  val defaultCountryCode = settings.defaultCountryCode
  val businessName = settings.businessName
  val context = LocalContext.current
  val coroutineScope = rememberCoroutineScope()
  val accessRepo = remember(context) { AccessControlRepository(context) }
  val snackbarHostState = remember { SnackbarHostState() }

  val usersState by
    produceState<AdminUsersUiState>(initialValue = AdminUsersUiState.Loading, key1 = accessRepo) {
      accessRepo
        .observeAllAuthorizedUsers()
        .catch { err ->
          value =
            AdminUsersUiState.Error(
              err.localizedMessage ?: "No se pudo cargar la lista de usuarios."
            )
        }
        .collect { list -> value = AdminUsersUiState.Ready(list) }
    }

  val pendingPins by
    produceState<List<AdminPinInboxItem>>(initialValue = emptyList(), key1 = accessRepo) {
      accessRepo.observePendingAdminPins().collect { pins -> value = pins }
    }

  val accessLogs by
    produceState<List<AccessLogEntry>>(initialValue = emptyList(), key1 = accessRepo) {
      accessRepo.observeAccessLogs(limitCount = 120L).collect { logs -> value = logs }
    }

  val savedAdminPhone by
    produceState(initialValue = "", key1 = accessRepo) {
      accessRepo.observeAdminWhatsAppPhone().collect { phone -> value = phone }
    }
  var adminPhoneDraft by remember(savedAdminPhone) { mutableStateOf(savedAdminPhone) }
  var isSavingAdminPhone by remember { mutableStateOf(false) }

  var showCreateDialog by remember { mutableStateOf(false) }
  var editingUser by remember { mutableStateOf<AuthorizedUser?>(null) }
  var resetPasswordTarget by remember { mutableStateOf<AuthorizedUser?>(null) }
  var deleteTarget by remember { mutableStateOf<AuthorizedUser?>(null) }
  var shareCredentials by remember { mutableStateOf<ShareableCredentials?>(null) }
  var showAccessHistoryDialog by remember { mutableStateOf(false) }
  var historyFilterAccountId by remember { mutableStateOf<String?>(null) }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = ArgNightBg,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      topBar = {
        Column(modifier = Modifier.background(NavChromeBg).statusBarsPadding()) {
          Row(
            modifier = Modifier.fillMaxWidth().height(50.dp).padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            IconButton(
              onClick = onDismiss,
              modifier = Modifier.size(36.dp).testTag("close_user_access_admin_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Cerrar gestión de usuarios",
                tint = DarkTextPrimary,
                modifier = Modifier.size(20.dp),
              )
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Usuarios y accesos",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = DarkTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = "Panel administrador · Habilitá o bloqueá al instante",
                style = MaterialTheme.typography.labelSmall,
                color = DarkTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Button(
              onClick = { showCreateDialog = true },
              shape = MalvinasStyles.PillShape,
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = ArgCelesteBright,
                  contentColor = DarkTextOnCyan,
                ),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
              modifier =
                Modifier.padding(end = 4.dp)
                  .height(32.dp)
                  .testTag("admin_add_user_fab"),
            ) {
              Icon(
                imageVector = Icons.Filled.PersonAdd,
                contentDescription = null,
                modifier = Modifier.size(15.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "Crear usuario",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
              )
            }
          }
          CyanGlowDivider(height = 1.5.dp)
        }
      },
    ) { innerPadding ->
      when (val state = usersState) {
        AdminUsersUiState.Loading -> {
          Box(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentAlignment = Alignment.Center,
          ) {
            CircularProgressIndicator()
          }
        }

        is AdminUsersUiState.Error -> {
          Box(
            modifier = Modifier.fillMaxSize().padding(innerPadding).padding(24.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = state.message,
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.error,
            )
          }
        }

        is AdminUsersUiState.Ready -> {
          val users = state.users
          val activeCount = users.count { it.enabled }
          val disabledCount = users.size - activeCount

          LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            if (pendingPins.isNotEmpty()) {
              item(key = "pending_pins_header") {
                AdminPendingPinsCard(
                  pendingPins = pendingPins,
                  businessName = businessName,
                  defaultCountryCode = defaultCountryCode,
                  onCopyPin = { item ->
                    val clipboard =
                      context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("PIN Malvinas Pro", item.pinCode))
                    coroutineScope.launch {
                      snackbarHostState.showSnackbar(
                        "PIN ${AccessControlConfig.formatPinForDisplay(item.pinCode)} copiado"
                      )
                    }
                  },
                  onSharePinWhatsApp = { item ->
                    val formatted = AccessControlConfig.formatPinForDisplay(item.pinCode)
                    val appBrand = businessName.ifBlank { "Malvinas Pro Service" }
                    val msg =
                      "🔐 Tu PIN de verificación para $appBrand (usuario @${item.accountId}): *$formatted*"
                    val opened =
                      WhatsAppHelper.openWhatsApp(
                        context = context,
                        rawPhone = "",
                        message = msg,
                        defaultCountryCode = defaultCountryCode,
                      )
                    if (!opened) {
                      coroutineScope.launch {
                        snackbarHostState.showSnackbar(
                          "No se pudo abrir WhatsApp en este dispositivo"
                        )
                      }
                    }
                  },
                  onRegeneratePin = { item ->
                    coroutineScope.launch {
                      val res = accessRepo.regenerateAdminPin(item)
                      res.fold(
                        onSuccess = { newPin ->
                          snackbarHostState.showSnackbar(
                            "Nuevo PIN generado: ${AccessControlConfig.formatPinForDisplay(newPin)}"
                          )
                        },
                        onFailure = { err ->
                          snackbarHostState.showSnackbar(
                            err.localizedMessage ?: "No se pudo generar un nuevo PIN."
                          )
                        },
                      )
                    }
                  },
                  onRejectPin = { item ->
                    val cid = item.challengeId.ifBlank { item.id }
                    coroutineScope.launch {
                      val res = accessRepo.rejectAdminPin(cid)
                      snackbarHostState.showSnackbar(
                        if (res.isSuccess) "Ingreso rechazado para @${item.accountId}"
                        else res.exceptionOrNull()?.localizedMessage
                          ?: "No se pudo rechazar el ingreso."
                      )
                    }
                  },
                )
              }
            }

            item {
              MalvinasCard(
                borderColor = ArgNightBorder,
                contentPadding = PaddingValues(11.dp),
              ) {
                Column(
                  modifier = Modifier.fillMaxWidth(),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    MalvinasSectionIconBadge(
                      icon = Icons.Filled.Shield,
                      tint = ArgCelesteBright,
                      containerColor = Color(0xFF063A59),
                      size = 30.dp,
                      iconSize = 17.dp,
                    )
                    Text(
                      text = "Control de acceso + PIN aleatorio",
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.Bold,
                      color = DarkTextPrimary,
                    )
                  }
                  Text(
                    text =
                      "Creá cuentas sin correo obligatorio. Al ingresar, aparecerá un PIN de 6 dígitos para confirmar la identidad.",
                    style = MaterialTheme.typography.labelMedium,
                    color = DarkTextSecondary,
                  )
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                  ) {
                    AdminMetricPill(
                      label = "Total",
                      value = "${users.size}",
                      containerColor = Color(0xFF041427),
                      borderColor = ArgNightBorder,
                      contentColor = DarkTextPrimary,
                      modifier = Modifier.weight(1f),
                    )
                    AdminMetricPill(
                      label = "Habilitados",
                      value = "$activeCount",
                      containerColor = EmeraldContainerDark,
                      borderColor = EmeraldIncome.copy(alpha = 0.55f),
                      contentColor = Color(0xFFD2F9E6),
                      modifier = Modifier.weight(1f),
                    )
                    AdminMetricPill(
                      label = "PIN activos",
                      value = "${pendingPins.size}",
                      containerColor =
                        if (pendingPins.isNotEmpty()) ArgSolCardTint
                        else CoralContainerDark,
                      borderColor =
                        if (pendingPins.isNotEmpty()) ArgSolBorder
                        else CoralExpense.copy(alpha = 0.55f),
                      contentColor =
                        if (pendingPins.isNotEmpty()) Color(0xFFFFF4CC)
                        else Color(0xFFFFD6DC),
                      modifier = Modifier.weight(1f),
                    )
                  }
                  MalvinasOutlinedCyanButton(
                    text = "Historial de accesos (${accessLogs.size})",
                    leadingIcon = Icons.Filled.History,
                    minHeight = 34.dp,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    onClick = {
                      historyFilterAccountId = null
                      showAccessHistoryDialog = true
                    },
                    modifier = Modifier.fillMaxWidth().testTag("admin_open_access_history_button"),
                  )
                }
              }
            }

            // Pinned Admin Account Identity Card
            item {
              MalvinasCard(
                useGoldTint = true,
                contentPadding = PaddingValues(horizontal = 11.dp, vertical = 9.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Column(
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(1.dp),
                  ) {
                    Text(
                      text = AccessControlConfig.ADMIN_EMAIL,
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.Bold,
                      color = DarkTextPrimary,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text = "Cuenta propietaria · Acceso permanente",
                      style = MaterialTheme.typography.labelSmall,
                      color = DarkTextSecondary,
                    )
                  }
                  MalvinasRoleBadge(text = AccessControlConfig.ADMIN_ROLE_LABEL)
                }
              }
            }

            // Admin WhatsApp number for disabled users' "Hablar por WhatsApp" button
            item {
              MalvinasCard(contentPadding = PaddingValues(11.dp)) {
                Column(
                  modifier = Modifier.fillMaxWidth(),
                  verticalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    MalvinasSectionIconBadge(
                      icon = Icons.AutoMirrored.Filled.Send,
                      tint = EmeraldIncome,
                      containerColor = EmeraldContainerDark,
                      size = 28.dp,
                      iconSize = 15.dp,
                    )
                    Text(
                      text = "WhatsApp para usuarios deshabilitados",
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.Bold,
                      color = DarkTextPrimary,
                    )
                  }
                  Text(
                    text = "Al tocar \"Hablar por WhatsApp\", se abrirá tu chat con este mensaje:",
                    style = MaterialTheme.typography.labelMedium,
                    color = DarkTextSecondary,
                  )
                  Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF042230),
                    border = BorderStroke(1.dp, EmeraldIncome.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Text(
                      text = AccessControlConfig.DISABLED_WHATSAPP_MESSAGE,
                      style = MaterialTheme.typography.bodySmall,
                      color = Color(0xFFD2F9E6),
                      modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                    )
                  }
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    MalvinasCompactTextField(
                      value = adminPhoneDraft,
                      onValueChange = { if (it.length <= 30) adminPhoneDraft = it },
                      placeholder = "Número con código de país (Ej: +54911...)",
                      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                      minHeight = 38.dp,
                      modifier = Modifier.weight(1f).testTag("admin_whatsapp_phone_input"),
                    )
                    Button(
                      onClick = {
                        isSavingAdminPhone = true
                        coroutineScope.launch {
                          val res = accessRepo.saveAdminWhatsAppPhone(adminPhoneDraft)
                          isSavingAdminPhone = false
                          snackbarHostState.showSnackbar(
                            if (res.isSuccess) "WhatsApp de Admin guardado"
                            else res.exceptionOrNull()?.localizedMessage
                              ?: "No se pudo guardar el número."
                          )
                        }
                      },
                      enabled = !isSavingAdminPhone,
                      colors =
                        ButtonDefaults.buttonColors(
                          containerColor = ArgCelesteBright,
                          contentColor = DarkTextOnCyan,
                        ),
                      contentPadding = PaddingValues(0.dp),
                      modifier =
                        Modifier.size(38.dp).testTag("save_admin_whatsapp_button"),
                      shape = RoundedCornerShape(10.dp),
                    ) {
                      Icon(
                        imageVector = Icons.Filled.Save,
                        contentDescription = "Guardar WhatsApp de Admin",
                        modifier = Modifier.size(18.dp),
                      )
                    }
                  }
                }
              }
            }

            if (users.isEmpty()) {
              item {
                Card(
                  modifier = Modifier.fillMaxWidth(),
                  shape = MaterialTheme.shapes.large,
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                  Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Filled.PersonAdd,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(40.dp),
                    )
                    Text(
                      text = "Todavía no creaste usuarios",
                      style = MaterialTheme.typography.titleMedium,
                      fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                      text =
                        "Tocá 'Crear usuario' para generar un acceso con usuario y contraseña. Cuando ingrese, verás su PIN de 6 dígitos en tiempo real.",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }
            } else {
              items(users, key = { it.email }) { user ->
                AuthorizedUserCard(
                  user = user,
                  onToggleEnabled = { newEnabled ->
                    coroutineScope.launch {
                      val res = accessRepo.setUserEnabled(user.email, newEnabled)
                      snackbarHostState.showSnackbar(
                        if (res.isSuccess) {
                          if (newEnabled) {
                            "Acceso habilitado para ${user.displayName}"
                          } else {
                            "Acceso deshabilitado al instante para ${user.displayName}"
                          }
                        } else {
                          res.exceptionOrNull()?.localizedMessage
                            ?: "No se pudo actualizar el estado."
                        }
                      )
                    }
                  },
                  onResetPassword = { resetPasswordTarget = user },
                  onUnbindDevice = {
                    coroutineScope.launch {
                      val res = accessRepo.unbindAuthorizedUser(user.email, user.passwordVersion)
                      snackbarHostState.showSnackbar(
                        if (res.isSuccess) {
                          "Dispositivo desvinculado · ${user.displayName} deberá verificar con nuevo PIN"
                        } else {
                          res.exceptionOrNull()?.localizedMessage
                            ?: "No se pudo desvincular el dispositivo."
                        }
                      )
                    }
                  },
                  onViewHistory = {
                    historyFilterAccountId = user.email
                    showAccessHistoryDialog = true
                  },
                  onShareUserAndPayment = {
                    shareCredentials =
                      ShareableCredentials(
                        displayName = user.displayName,
                        email = user.email,
                        password = null,
                        isReset = false,
                      )
                  },
                  onEdit = { editingUser = user },
                  onDelete = { deleteTarget = user },
                )
              }
            }
          }
        }
      }
    }
  }

  if (showCreateDialog) {
    CreateAuthorizedUserDialog(
      onCreate = { name, email, password, notes, onError ->
        coroutineScope.launch {
          val res =
            accessRepo.createAuthorizedUser(
              displayName = name,
              rawEmail = email,
              rawPassword = password,
              notes = notes,
            )
          res.fold(
            onSuccess = { created ->
              showCreateDialog = false
              shareCredentials =
                ShareableCredentials(
                  displayName = created.displayName,
                  email = created.email,
                  password = password,
                  isReset = false,
                )
            },
            onFailure = { err ->
              onError(err.localizedMessage ?: "No se pudo crear el usuario.")
            },
          )
        }
      },
      onDismiss = { showCreateDialog = false },
    )
  }

  editingUser?.let { target ->
    EditAuthorizedUserDialog(
      user = target,
      onSave = { newName, newNotes, onError ->
        coroutineScope.launch {
          val res = accessRepo.updateAuthorizedUserProfile(target.email, newName, newNotes)
          res.fold(
            onSuccess = {
              editingUser = null
              snackbarHostState.showSnackbar("Usuario actualizado")
            },
            onFailure = { err ->
              onError(err.localizedMessage ?: "No se pudo actualizar el usuario.")
            },
          )
        }
      },
      onDismiss = { editingUser = null },
    )
  }

  resetPasswordTarget?.let { target ->
    ResetPasswordDialog(
      user = target,
      onConfirmReset = { newPassword, onError ->
        coroutineScope.launch {
          val res =
            accessRepo.resetUserPassword(
              rawEmail = target.email,
              newRawPassword = newPassword,
              currentVersion = target.passwordVersion,
            )
          res.fold(
            onSuccess = {
              resetPasswordTarget = null
              shareCredentials =
                ShareableCredentials(
                  displayName = target.displayName,
                  email = target.email,
                  password = newPassword,
                  isReset = true,
                )
            },
            onFailure = { err ->
              onError(err.localizedMessage ?: "No se pudo cambiar la contraseña.")
            },
          )
        }
      },
      onDismiss = { resetPasswordTarget = null },
    )
  }

  deleteTarget?.let { target ->
    AlertDialog(
      onDismissRequest = { deleteTarget = null },
      title = { Text("Eliminar acceso") },
      text = {
        Text(
          "¿Seguro que querés eliminar a ${target.displayName} (${target.email})? Perderá el acceso inmediatamente."
        )
      },
      confirmButton = {
        TextButton(
          onClick = {
            val emailToDelete = target.email
            deleteTarget = null
            coroutineScope.launch {
              val res = accessRepo.deleteAuthorizedUser(emailToDelete)
              snackbarHostState.showSnackbar(
                if (res.isSuccess) "Usuario eliminado"
                else res.exceptionOrNull()?.localizedMessage ?: "No se pudo eliminar."
              )
            }
          }
        ) {
          Text("Eliminar", color = MaterialTheme.colorScheme.error)
        }
      },
      dismissButton = {
        TextButton(onClick = { deleteTarget = null }) { Text("Cancelar") }
      },
    )
  }

  shareCredentials?.let { creds ->
    ShareCredentialsDialog(
      credentials = creds,
      settings = settings,
      onCopy = { label, shareText ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, shareText))
        coroutineScope.launch { snackbarHostState.showSnackbar("$label copiados") }
      },
      onShareWhatsApp = { shareText ->
        val opened =
          WhatsAppHelper.openWhatsApp(
            context = context,
            rawPhone = "",
            message = shareText,
            defaultCountryCode = defaultCountryCode,
          )
        if (!opened) {
          coroutineScope.launch {
            snackbarHostState.showSnackbar("No se pudo abrir WhatsApp en este dispositivo")
          }
        }
      },
      onOpenSettings = {
        shareCredentials = null
        onOpenSettings()
      },
      onDismiss = { shareCredentials = null },
    )
  }

  if (showAccessHistoryDialog) {
    AccessHistoryDialog(
      logs = accessLogs,
      filterAccountId = historyFilterAccountId,
      onClearFilter = { historyFilterAccountId = null },
      onDeleteLog = { log ->
        coroutineScope.launch {
          val res = accessRepo.deleteAccessLog(log.id)
          if (res.isFailure) {
            snackbarHostState.showSnackbar("No se pudo eliminar el registro")
          }
        }
      },
      onDismiss = { showAccessHistoryDialog = false },
    )
  }
}

@Composable
private fun AdminMetricPill(
  label: String,
  value: String,
  containerColor: Color,
  contentColor: Color,
  modifier: Modifier = Modifier,
  borderColor: Color = ArgNightBorder,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(10.dp),
    color = containerColor,
    border = BorderStroke(1.dp, borderColor),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = value,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = contentColor,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = contentColor.copy(alpha = 0.88f),
      )
    }
  }
}

@Composable
private fun AdminPendingPinsCard(
  pendingPins: List<AdminPinInboxItem>,
  businessName: String,
  defaultCountryCode: String,
  onCopyPin: (AdminPinInboxItem) -> Unit,
  onSharePinWhatsApp: (AdminPinInboxItem) -> Unit,
  onRegeneratePin: (AdminPinInboxItem) -> Unit,
  onRejectPin: (AdminPinInboxItem) -> Unit,
) {
  Card(
    modifier = Modifier.fillMaxWidth().testTag("admin_pending_pins_section"),
    shape = MaterialTheme.shapes.large,
    colors =
      CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)
      ),
    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.Pin,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSecondaryContainer,
        )
        Text(
          text = "PINes de verificación pendientes (${pendingPins.size})",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSecondaryContainer,
        )
      }
      Text(
        text =
          "Solo vos podés ver estos PINes aleatorios. Pasáselo a la persona para confirmar que es ella o rechazá el intento si no la reconocés.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
      )

      pendingPins.forEach { item ->
        val formattedPin = AccessControlConfig.formatPinForDisplay(item.pinCode)
        Surface(
          modifier = Modifier.fillMaxWidth().testTag("admin_pin_card_${item.accountId}"),
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = item.displayName,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                )
                Text(
                  text = "@${item.accountId}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.primary,
                )
                if (item.deviceInfo.isNotBlank()) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Filled.Smartphone,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.size(13.dp),
                    )
                    Text(
                      text = item.deviceInfo,
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
              ) {
                Text(
                  text = formattedPin,
                  style = MaterialTheme.typography.headlineSmall,
                  fontFamily = FontFamily.Monospace,
                  fontWeight = FontWeight.ExtraBold,
                  letterSpacing = 3.sp,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Button(
                onClick = { onSharePinWhatsApp(item) },
                modifier = Modifier.weight(1f).testTag("admin_pin_whatsapp_${item.accountId}"),
                shape = RoundedCornerShape(10.dp),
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
                Text("WhatsApp")
              }
              OutlinedButton(
                onClick = { onCopyPin(item) },
                modifier = Modifier.weight(1f).testTag("admin_pin_copy_${item.accountId}"),
                shape = RoundedCornerShape(10.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.ContentCopy,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Copiar")
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              TextButton(
                onClick = { onRegeneratePin(item) },
                modifier = Modifier.testTag("admin_pin_regen_${item.accountId}"),
              ) {
                Icon(
                  imageVector = Icons.Filled.Refresh,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Nuevo PIN")
              }
              TextButton(
                onClick = { onRejectPin(item) },
                modifier = Modifier.testTag("admin_pin_reject_${item.accountId}"),
              ) {
                Icon(
                  imageVector = Icons.Filled.Close,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.error,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Rechazar", color = MaterialTheme.colorScheme.error)
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun AuthorizedUserCard(
  user: AuthorizedUser,
  onToggleEnabled: (Boolean) -> Unit,
  onResetPassword: () -> Unit,
  onUnbindDevice: () -> Unit,
  onViewHistory: () -> Unit,
  onShareUserAndPayment: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
) {
  val lastAccessLabel =
    remember(user.lastAccessAt) {
      if (user.lastAccessAt > 0L) {
        val formatter = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("es", "AR"))
        "Último ingreso: ${formatter.format(Date(user.lastAccessAt))}"
      } else {
        "Todavía no ingresó"
      }
    }

  MalvinasCard(
    borderColor = if (user.enabled) ArgNightBorder else CoralExpense.copy(alpha = 0.55f),
    contentPadding = PaddingValues(11.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = user.displayName,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = DarkTextPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f, fill = false),
            )
            Surface(
              shape = RoundedCornerShape(50),
              color = if (user.enabled) EmeraldBadgeFill else CoralContainerDark,
              border =
                BorderStroke(
                  1.dp,
                  if (user.enabled) EmeraldIncome.copy(alpha = 0.65f) else CoralExpense.copy(alpha = 0.6f),
                ),
            ) {
              Text(
                text = if (user.enabled) "Habilitado" else "Deshabilitado",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (user.enabled) Color.White else Color(0xFFFFD6DC),
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
              )
            }
          }
          Spacer(modifier = Modifier.height(1.dp))
          Text(
            text = "@${user.email}",
            style = MaterialTheme.typography.bodySmall,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.SemiBold,
            color = ArgCelesteBright,
          )
          Text(
            text =
              if (user.boundUid.isNotBlank()) "$lastAccessLabel · Verificado con PIN"
              else "$lastAccessLabel · Esperando verificación PIN",
            style = MaterialTheme.typography.labelSmall,
            color = DarkTextSecondary,
          )
          if (user.lastDeviceInfo.isNotBlank()) {
            Spacer(modifier = Modifier.height(1.dp))
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Smartphone,
                contentDescription = null,
                tint = ArgCelesteBright,
                modifier = Modifier.size(13.dp),
              )
              Text(
                text = "Dispositivo: ${user.lastDeviceInfo}",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                color = DarkTextSecondary,
              )
            }
          }
          if (user.notes.isNotBlank()) {
            Spacer(modifier = Modifier.height(1.dp))
            Text(
              text = user.notes,
              style = MaterialTheme.typography.labelMedium,
              color = DarkTextSecondary,
            )
          }
        }

        Switch(
          checked = user.enabled,
          onCheckedChange = onToggleEnabled,
          colors = MalvinasStyles.switchColors(),
          modifier = Modifier.testTag("user_access_toggle_${user.email}"),
        )
      }

      MalvinasSubtleDivider()

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(5.dp),
          modifier = Modifier.weight(1f, fill = false),
        ) {
          OutlinedButton(
            onClick = onResetPassword,
            shape = MalvinasStyles.PillShape,
            border = BorderStroke(1.dp, ArgCelesteBright.copy(alpha = 0.7f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = ArgCelesteBright),
            contentPadding = PaddingValues(horizontal = 9.dp, vertical = 3.dp),
            modifier = Modifier.height(31.dp).testTag("user_reset_password_${user.email}"),
          ) {
            Icon(
              imageVector = Icons.Filled.Key,
              contentDescription = null,
              modifier = Modifier.size(14.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              "Clave",
              style = MaterialTheme.typography.labelMedium,
              maxLines = 1,
            )
          }
          if (user.boundUid.isNotBlank()) {
            OutlinedButton(
              onClick = onUnbindDevice,
              shape = MalvinasStyles.PillShape,
              border = BorderStroke(1.dp, ArgCelesteBright.copy(alpha = 0.7f)),
              colors = ButtonDefaults.outlinedButtonColors(contentColor = ArgCelesteBright),
              contentPadding = PaddingValues(horizontal = 9.dp, vertical = 3.dp),
              modifier = Modifier.height(31.dp).testTag("user_unbind_${user.email}"),
            ) {
              Icon(
                imageVector = Icons.Filled.LinkOff,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
              )
              Spacer(modifier = Modifier.width(3.dp))
              Text(
                "Pedir PIN",
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
              )
            }
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = onShareUserAndPayment,
            modifier = Modifier.size(32.dp).testTag("user_share_payment_${user.email}"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.Send,
              contentDescription = "Enviar datos de usuario y método de pago a ${user.displayName}",
              tint = EmeraldIncome,
              modifier = Modifier.size(18.dp),
            )
          }
          IconButton(
            onClick = onViewHistory,
            modifier = Modifier.size(32.dp).testTag("user_history_${user.email}"),
          ) {
            Icon(
              imageVector = Icons.Filled.History,
              contentDescription = "Ver historial de accesos de ${user.displayName}",
              tint = ArgCelesteBright,
              modifier = Modifier.size(18.dp),
            )
          }
          IconButton(
            onClick = onEdit,
            modifier = Modifier.size(32.dp).testTag("user_edit_${user.email}"),
          ) {
            Icon(
              imageVector = Icons.Filled.Edit,
              contentDescription = "Editar usuario ${user.displayName}",
              tint = DarkTextPrimary,
              modifier = Modifier.size(18.dp),
            )
          }
          IconButton(
            onClick = onDelete,
            modifier = Modifier.size(32.dp).testTag("user_delete_${user.email}"),
          ) {
            Icon(
              imageVector = Icons.Filled.DeleteOutline,
              contentDescription = "Eliminar usuario ${user.displayName}",
              tint = CoralExpense,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AccessHistoryDialog(
  logs: List<AccessLogEntry>,
  filterAccountId: String?,
  onClearFilter: () -> Unit,
  onDeleteLog: (AccessLogEntry) -> Unit,
  onDismiss: () -> Unit,
) {
  val filteredLogs =
    remember(logs, filterAccountId) {
      if (filterAccountId.isNullOrBlank()) logs
      else logs.filter { it.accountId.equals(filterAccountId, ignoreCase = true) }
    }
  val dateFormatter =
    remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.forLanguageTag("es-AR")) }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Scaffold(
      modifier = Modifier.fillMaxSize().testTag("access_history_dialog"),
      containerColor = ArgNightBg,
      topBar = {
        Column {
          TopAppBar(
            title = {
              Column {
                Text(
                  text = "Historial de accesos",
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.Bold,
                  color = DarkTextPrimary,
                )
                Text(
                  text =
                    if (filterAccountId.isNullOrBlank()) {
                      "Todos los ingresos registrados (${filteredLogs.size})"
                    } else {
                      "Filtrado por @$filterAccountId (${filteredLogs.size})"
                    },
                  style = MaterialTheme.typography.labelSmall,
                  color = DarkTextSecondary,
                )
              }
            },
            navigationIcon = {
              IconButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("close_access_history_button"),
              ) {
                Icon(
                  Icons.Filled.Close,
                  contentDescription = "Cerrar historial de accesos",
                  tint = DarkTextPrimary,
                )
              }
            },
            actions = {
              if (!filterAccountId.isNullOrBlank()) {
                TextButton(onClick = onClearFilter) {
                  Text("Ver todos", color = ArgCelesteBright)
                }
              }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = NavChromeBg),
          )
          CyanGlowDivider(height = 2.dp)
        }
      },
    ) { innerPadding ->
      if (filteredLogs.isEmpty()) {
        Box(
          modifier = Modifier.fillMaxSize().padding(innerPadding).padding(24.dp),
          contentAlignment = Alignment.Center,
        ) {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.History,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(40.dp),
            )
            Text(
              text = "Sin accesos registrados todavía",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.SemiBold,
            )
            Text(
              text =
                "Cada vez que un usuario verifique su PIN o abra su sesión, quedará registrado acá con su fecha, hora y dispositivo.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxSize().padding(innerPadding),
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          items(filteredLogs, key = { it.id.ifBlank { "${it.accountId}_${it.timestampMillis}" } }) { entry ->
            val isPinLogin = entry.eventType == AccessLogEntry.EVENT_PIN_LOGIN
            Card(
              modifier = Modifier.fillMaxWidth().testTag("access_log_row_${entry.id}"),
              shape = MaterialTheme.shapes.medium,
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Column(
                  modifier = Modifier.weight(1f),
                  verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Text(
                      text = entry.displayName.ifBlank { "@${entry.accountId}" },
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.Bold,
                    )
                    Surface(
                      shape = RoundedCornerShape(8.dp),
                      color =
                        if (isPinLogin) MaterialTheme.colorScheme.tertiaryContainer
                        else MaterialTheme.colorScheme.primaryContainer,
                    ) {
                      Text(
                        text = if (isPinLogin) "Verificó PIN" else "Abrió sesión",
                        style = MaterialTheme.typography.labelSmall,
                        color =
                          if (isPinLogin) MaterialTheme.colorScheme.onTertiaryContainer
                          else MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                      )
                    }
                  }
                  Text(
                    text = "@${entry.accountId} · ${dateFormatter.format(Date(entry.timestampMillis))}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontFamily = FontFamily.Monospace,
                  )
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Filled.Smartphone,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.size(14.dp),
                    )
                    Text(
                      text = entry.deviceInfo.ifBlank { "Dispositivo Android" },
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
                IconButton(onClick = { onDeleteLog(entry) }) {
                  Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = "Eliminar registro de acceso",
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
}

@Composable
private fun CreateAuthorizedUserDialog(
  onCreate: (
    name: String,
    email: String,
    password: String,
    notes: String,
    onError: (String) -> Unit,
  ) -> Unit,
  onDismiss: () -> Unit,
) {
  var name by remember { mutableStateOf("") }
  var email by remember { mutableStateOf("") }
  var password by remember { mutableStateOf(PasswordHasher.generateSecurePassword(10)) }
  var passwordVisible by remember { mutableStateOf(true) }
  var notes by remember { mutableStateOf("") }
  var errorText by remember { mutableStateOf<String?>(null) }
  var isSaving by remember { mutableStateOf(false) }

  AlertDialog(
    onDismissRequest = { if (!isSaving) onDismiss() },
    title = { Text("Crear nuevo usuario") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = name,
          onValueChange = { if (it.length <= 80) name = it },
          label = { Text("Nombre de la persona") },
          placeholder = { Text("Ej: Lucas Revendedor") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("create_user_name_input"),
        )
        OutlinedTextField(
          value = email,
          onValueChange = { if (it.length <= 128) email = it },
          label = { Text("Usuario (sin espacios)") },
          placeholder = { Text("Ej: lucas01") },
          supportingText = { Text("Mínimo 3 caracteres (letras, números, punto o guion)") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("create_user_email_input"),
        )
        OutlinedTextField(
          value = password,
          onValueChange = { if (it.length <= AccessControlConfig.MAX_PASSWORD_LENGTH) password = it },
          label = { Text("Contraseña de acceso (mín. 6)") },
          singleLine = true,
          visualTransformation =
            if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
          trailingIcon = {
            Row {
              IconButton(
                onClick = { password = PasswordHasher.generateSecurePassword(10) },
              ) {
                Icon(
                  imageVector = Icons.Filled.AutoFixHigh,
                  contentDescription = "Generar contraseña aleatoria",
                )
              }
              IconButton(onClick = { passwordVisible = !passwordVisible }) {
                Icon(
                  imageVector =
                    if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                  contentDescription =
                    if (passwordVisible) "Ocultar contraseña" else "Mostrar contraseña",
                )
              }
            }
          },
          modifier = Modifier.fillMaxWidth().testTag("create_user_password_input"),
        )
        OutlinedTextField(
          value = notes,
          onValueChange = { if (it.length <= 200) notes = it },
          label = { Text("Notas (opcional)") },
          placeholder = { Text("Ej: Equipo sucursal norte") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("create_user_notes_input"),
        )

        if (errorText != null) {
          Text(
            text = errorText!!,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          errorText = null
          isSaving = true
          onCreate(name, email, password, notes) { err ->
            isSaving = false
            errorText = err
          }
        },
        enabled = !isSaving,
        modifier = Modifier.testTag("confirm_create_user_button"),
      ) {
        if (isSaving) {
          CircularProgressIndicator(
            modifier = Modifier.size(16.dp),
            strokeWidth = 2.dp,
            color = MaterialTheme.colorScheme.onPrimary,
          )
          Spacer(modifier = Modifier.width(8.dp))
        }
        Text("Crear acceso")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss, enabled = !isSaving) { Text("Cancelar") }
    },
  )
}

@Composable
private fun EditAuthorizedUserDialog(
  user: AuthorizedUser,
  onSave: (name: String, notes: String, onError: (String) -> Unit) -> Unit,
  onDismiss: () -> Unit,
) {
  var name by remember(user) { mutableStateOf(user.displayName) }
  var notes by remember(user) { mutableStateOf(user.notes) }
  var errorText by remember { mutableStateOf<String?>(null) }
  var isSaving by remember { mutableStateOf(false) }

  AlertDialog(
    onDismissRequest = { if (!isSaving) onDismiss() },
    title = { Text("Editar usuario") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = user.email,
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary,
        )
        OutlinedTextField(
          value = name,
          onValueChange = { if (it.length <= 80) name = it },
          label = { Text("Nombre") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = notes,
          onValueChange = { if (it.length <= 200) notes = it },
          label = { Text("Notas") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        if (errorText != null) {
          Text(
            text = errorText!!,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          errorText = null
          isSaving = true
          onSave(name, notes) { err ->
            isSaving = false
            errorText = err
          }
        },
        enabled = !isSaving,
      ) {
        Text("Guardar")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss, enabled = !isSaving) { Text("Cancelar") }
    },
  )
}

@Composable
private fun ResetPasswordDialog(
  user: AuthorizedUser,
  onConfirmReset: (newPassword: String, onError: (String) -> Unit) -> Unit,
  onDismiss: () -> Unit,
) {
  var newPassword by remember { mutableStateOf(PasswordHasher.generateSecurePassword(10)) }
  var passwordVisible by remember { mutableStateOf(true) }
  var errorText by remember { mutableStateOf<String?>(null) }
  var isSaving by remember { mutableStateOf(false) }

  AlertDialog(
    onDismissRequest = { if (!isSaving) onDismiss() },
    title = { Text("Cambiar contraseña") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text =
            "Al cambiar la contraseña de ${user.displayName} (${user.email}), se le pedirá ingresar la nueva clave para continuar usando la app.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
          value = newPassword,
          onValueChange = {
            if (it.length <= AccessControlConfig.MAX_PASSWORD_LENGTH) newPassword = it
          },
          label = { Text("Nueva contraseña (mín. 6)") },
          singleLine = true,
          visualTransformation =
            if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
          trailingIcon = {
            Row {
              IconButton(
                onClick = { newPassword = PasswordHasher.generateSecurePassword(10) },
              ) {
                Icon(
                  imageVector = Icons.Filled.AutoFixHigh,
                  contentDescription = "Generar contraseña aleatoria",
                )
              }
              IconButton(onClick = { passwordVisible = !passwordVisible }) {
                Icon(
                  imageVector =
                    if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                  contentDescription =
                    if (passwordVisible) "Ocultar contraseña" else "Mostrar contraseña",
                )
              }
            }
          },
          modifier = Modifier.fillMaxWidth().testTag("reset_password_input"),
        )
        if (errorText != null) {
          Text(
            text = errorText!!,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          errorText = null
          isSaving = true
          onConfirmReset(newPassword) { err ->
            isSaving = false
            errorText = err
          }
        },
        enabled = !isSaving,
        modifier = Modifier.testTag("confirm_reset_password_button"),
      ) {
        Text("Actualizar clave")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss, enabled = !isSaving) { Text("Cancelar") }
    },
  )
}

@Composable
private fun ShareCredentialsDialog(
  credentials: ShareableCredentials,
  settings: UserSettings,
  onCopy: (label: String, text: String) -> Unit,
  onShareWhatsApp: (String) -> Unit,
  onOpenSettings: () -> Unit,
  onDismiss: () -> Unit,
) {
  val appBrand = settings.businessName.ifBlank { "Malvinas Pro Service" }
  val hasPassword = !credentials.password.isNullOrBlank()
  var step1Sent by remember(credentials) { mutableStateOf(false) }
  var step2Sent by remember(credentials) { mutableStateOf(false) }

  val shareUserMessage =
    remember(credentials, appBrand) {
      WhatsAppHelper.buildAppAccessCredentialsMessage(
        displayName = credentials.displayName,
        accountId = credentials.email,
        password = credentials.password,
        businessName = appBrand,
      )
    }

  val paymentMessage =
    remember(credentials, settings) {
      WhatsAppHelper.buildStandalonePaymentInfoMessage(
        settings = settings,
        recipientName = credentials.displayName,
      )
    }

  val dialogTitle =
    when {
      credentials.isReset -> "Contraseña actualizada"
      hasPassword -> "Enviar datos y método de pago"
      else -> "Compartir acceso y pago"
    }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(dialogTitle) },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text =
            if (hasPassword) {
              "Primero enviá los datos de acceso del usuario y luego el método de pago en un segundo mensaje."
            } else {
              "Enviá el recordatorio de su usuario y luego tus datos de cobro por WhatsApp."
            },
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        // Step 1: User account data
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
          border =
            BorderStroke(
              1.dp,
              if (step1Sent) MaterialTheme.colorScheme.tertiary
              else MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
            ),
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = if (step1Sent) Icons.Filled.CheckCircle else Icons.Filled.Key,
                  contentDescription = null,
                  tint = if (step1Sent) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = "Paso 1 · Datos del usuario",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  color = if (step1Sent) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                )
              }
              if (step1Sent) {
                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = MaterialTheme.colorScheme.tertiaryContainer,
                ) {
                  Text(
                    text = "Enviado",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                  )
                }
              }
            }
            Text(
              text = "Nombre: ${credentials.displayName}",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "Usuario: ${credentials.email}",
              style = MaterialTheme.typography.bodyMedium,
              fontFamily = FontFamily.Monospace,
            )
            if (hasPassword) {
              Text(
                text = "Contraseña: ${credentials.password}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.primary,
              )
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Button(
                onClick = {
                  step1Sent = true
                  onShareWhatsApp(shareUserMessage)
                },
                modifier = Modifier.weight(1f).height(48.dp).testTag("share_credentials_whatsapp_button"),
                shape = RoundedCornerShape(10.dp),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.Send,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = if (step1Sent) "Reenviar datos" else "1. Enviar datos",
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              OutlinedButton(
                onClick = { onCopy("Datos de acceso", shareUserMessage) },
                modifier = Modifier.height(48.dp).testTag("copy_credentials_button"),
                shape = RoundedCornerShape(10.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.ContentCopy,
                  contentDescription = "Copiar datos de acceso",
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }
        }

        // Step 2: Payment method
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.35f),
          border =
            BorderStroke(
              1.dp,
              if (step1Sent && !step2Sent && settings.hasPaymentInfo) MaterialTheme.colorScheme.tertiary
              else MaterialTheme.colorScheme.outlineVariant,
            ),
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = if (step2Sent) Icons.Filled.CheckCircle else Icons.Filled.AccountBalance,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.tertiary,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = "Paso 2 · Método de pago",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.tertiary,
                )
              }
              if (step2Sent) {
                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = MaterialTheme.colorScheme.tertiaryContainer,
                ) {
                  Text(
                    text = "Enviado",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                  )
                }
              }
            }

            if (settings.hasPaymentInfo) {
              val paymentSummaryLines =
                listOfNotNull(
                  settings.paymentBankOrWallet.takeIf { it.isNotBlank() }?.let { "Medio: $it" },
                  settings.paymentAlias.takeIf { it.isNotBlank() }?.let { "Alias: $it" },
                  settings.paymentCbuCvu.takeIf { it.isNotBlank() }?.let { "CBU/CVU: $it" },
                  settings.paymentHolderName.takeIf { it.isNotBlank() }?.let { "Titular: $it" },
                )
              Text(
                text = paymentSummaryLines.joinToString("\n"),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Button(
                  onClick = {
                    step2Sent = true
                    onShareWhatsApp(paymentMessage)
                  },
                  modifier =
                    Modifier.weight(1f)
                      .height(48.dp)
                      .testTag("share_credentials_payment_whatsapp_button"),
                  shape = RoundedCornerShape(10.dp),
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
                  Text(
                    text = if (step2Sent) "Reenviar pago" else "2. Enviar pago",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                OutlinedButton(
                  onClick = { onCopy("Datos de cobro", paymentMessage) },
                  modifier = Modifier.height(48.dp).testTag("copy_credentials_payment_button"),
                  shape = RoundedCornerShape(10.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.ContentCopy,
                    contentDescription = "Copiar método de pago",
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            } else {
              Text(
                text = "Todavía no cargaste tu Alias o CBU/CVU en Ajustes.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              OutlinedButton(
                onClick = onOpenSettings,
                modifier =
                  Modifier.fillMaxWidth()
                    .height(48.dp)
                    .testTag("share_credentials_configure_payment_button"),
                shape = RoundedCornerShape(10.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.Settings,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Configurar datos de pago")
              }
            }
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) { Text("Listo") }
    },
  )
}
