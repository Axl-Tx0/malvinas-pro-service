package com.example.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.ui.components.MalvinasCompactTextField
import com.example.ui.components.MalvinasStyles
import com.example.ui.components.MalvinasWhatsAppButton
import com.example.ui.theme.ArgCelesteBright
import com.example.ui.theme.ArgNightBg
import com.example.ui.theme.ArgNightBorder
import com.example.ui.theme.ArgNightSurface
import com.example.ui.theme.CoralContainerDark
import com.example.ui.theme.CoralExpense
import com.example.ui.theme.DarkTextOnCyan
import com.example.ui.theme.DarkTextPrimary
import com.example.ui.theme.DarkTextSecondary
import com.example.ui.theme.MalvinasProTheme
import com.example.util.AccessControlConfig
import com.example.util.PendingLoginCredentials
import com.example.util.WhatsAppHelper

private const val CHROME_LOGO_ASPECT_RATIO = 869f / 669f

@Composable
fun AuthScreen(
  onAuthSuccess: () -> Unit,
) {
  val context = LocalContext.current
  val coroutineScope = rememberCoroutineScope()
  val credentialManager = remember { CredentialManager.create(context) }

  var emailInput by remember { mutableStateOf("") }
  var passwordInput by remember { mutableStateOf("") }
  var isLoading by remember { mutableStateOf(false) }
  var errorMessage by remember { mutableStateOf<String?>(null) }
  var showRequestAccessDialog by remember { mutableStateOf(false) }

  LaunchedEffect(Unit) {
    attemptAutoSignIn(
      context = context,
      credentialManager = credentialManager,
      onAuthSuccess = onAuthSuccess,
      onUnauthenticated = {},
      scope = coroutineScope,
    )
  }

  val startGoogleDirectSignIn: () -> Unit = {
    if (!isLoading) {
      errorMessage = null
      PendingLoginCredentials.clear()
      isLoading = true
      onGoogleSignInClicked(
        context = context,
        credentialManager = credentialManager,
        onAuthSuccess = {
          isLoading = false
          onAuthSuccess()
        },
        onAuthError = { msg ->
          isLoading = false
          errorMessage = msg
        },
        scope = coroutineScope,
        onAuthCancelled = { isLoading = false },
      )
    }
  }

  val startCredentialsLogin: () -> Unit = {
    if (!isLoading) {
      val normalizedAccount = AccessControlConfig.normalizeAccountId(emailInput)
      when {
        !AccessControlConfig.isValidAccountId(normalizedAccount) -> {
          errorMessage = "Ingresá un usuario válido (mín. 3 caracteres, sin espacios)."
        }
        !AccessControlConfig.isAdminEmail(normalizedAccount) && passwordInput.isBlank() -> {
          errorMessage = "Ingresá la contraseña que te compartió el administrador."
        }
        else -> {
          errorMessage = null
          if (!AccessControlConfig.isAdminEmail(normalizedAccount)) {
            PendingLoginCredentials.set(normalizedAccount, passwordInput)
          } else {
            PendingLoginCredentials.clear()
          }
          isLoading = true
          onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
              isLoading = false
              onAuthSuccess()
            },
            onAuthError = { msg ->
              PendingLoginCredentials.clear()
              isLoading = false
              errorMessage = msg
            },
            scope = coroutineScope,
            onAuthCancelled = {
              PendingLoginCredentials.clear()
              isLoading = false
            },
          )
        }
      }
    }
  }

  MalvinasLoginShell(
    username = emailInput,
    onUsernameChange = {
      if (it.length <= 128) {
        emailInput = it
        errorMessage = null
      }
    },
    password = passwordInput,
    onPasswordChange = {
      if (it.length <= AccessControlConfig.MAX_PASSWORD_LENGTH) {
        passwordInput = it
        errorMessage = null
      }
    },
    isLoading = isLoading,
    loadingLabel = "Conectando...",
    errorMessage = errorMessage,
    onPrimarySubmit = startCredentialsLogin,
    onRequestAccessClick = { showRequestAccessDialog = true },
    usernameTestTag = "login_email_input",
    passwordTestTag = "login_password_input",
    primaryButtonTestTag = "login_with_credentials_button",
    requestAccessTestTag = "login_request_access_button",
    footerActionLabel = "Acceso de administrador con Google",
    footerActionTestTag = "google_sign_in_button",
    onFooterAction = startGoogleDirectSignIn,
    showGoogleBadge = true,
  )

  if (showRequestAccessDialog) {
    MalvinasProTheme(darkTheme = true) {
      RequestAccessDialog(
        initialName = emailInput,
        onSendWhatsAppRequest = { applicantName ->
          val cleanName = applicantName.trim()
          val msg =
            if (cleanName.isNotBlank()) {
              "Hola, soy $cleanName. Quisiera solicitar acceso a Malvinas Pro Service."
            } else {
              AccessControlConfig.DISABLED_WHATSAPP_MESSAGE
            }
          val opened = WhatsAppHelper.openWhatsApp(context = context, rawPhone = "", message = msg)
          if (!opened) {
            errorMessage = "No se pudo abrir WhatsApp en este dispositivo."
          }
          showRequestAccessDialog = false
        },
        onAdminGoogleSignIn = {
          showRequestAccessDialog = false
          startGoogleDirectSignIn()
        },
        onDismiss = { showRequestAccessDialog = false },
      )
    }
  }
}

@Composable
internal fun MalvinasLoginShell(
  username: String,
  onUsernameChange: (String) -> Unit,
  password: String,
  onPasswordChange: (String) -> Unit,
  isLoading: Boolean,
  loadingLabel: String,
  errorMessage: String?,
  secondaryInfoError: String? = null,
  onPrimarySubmit: () -> Unit,
  onRequestAccessClick: () -> Unit,
  usernameTestTag: String,
  passwordTestTag: String,
  primaryButtonTestTag: String,
  requestAccessTestTag: String,
  footerActionLabel: String? = null,
  footerActionTestTag: String? = null,
  onFooterAction: (() -> Unit)? = null,
  showGoogleBadge: Boolean = false,
) {
  var passwordVisible by remember { mutableStateOf(false) }

  MalvinasProTheme(darkTheme = true) {
    val fieldShape = RoundedCornerShape(12.dp)
    val buttonShape = RoundedCornerShape(12.dp)

    Box(
      modifier = Modifier.fillMaxSize().background(ArgNightBg),
    ) {
      // Independent full-bleed background graphic (flag + brushed midnight metal + light ribbons)
      Image(
        painter = painterResource(id = R.drawable.img_login_bg_1798750340394),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )

      // Subtle dark scrim only over center/bottom for maximum control readability without hiding flag/ribbons
      Box(
        modifier =
          Modifier.fillMaxSize()
            .background(
              Brush.verticalGradient(
                0f to Color(0x18020E1D),
                0.38f to Color(0x55021022),
                0.78f to Color(0x9E020E1D),
                1f to Color(0x66020E1D),
              )
            ),
      )

      // Scrollable, keyboard-aware, full-screen integrated controls
      Box(
        modifier =
          Modifier.fillMaxSize()
            .safeDrawingPadding()
            .imePadding()
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center,
      ) {
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .widthIn(max = 400.dp)
              .verticalScroll(rememberScrollState())
              .padding(top = 18.dp, bottom = 16.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Spacer(modifier = Modifier.height(6.dp))

          // Independent liquid chrome logo asset (transparent PNG, no rectangular container)
          Image(
            painter = painterResource(id = R.drawable.img_login_chrome_logo_clean),
            contentDescription = "Malvinas Pro Service",
            contentScale = ContentScale.Fit,
            modifier =
              Modifier.fillMaxWidth(0.84f)
                .heightIn(max = 265.dp)
                .aspectRatio(CHROME_LOGO_ASPECT_RATIO),
          )

          Spacer(modifier = Modifier.height(8.dp))

          Text(
            text = "Iniciar sesión",
            style =
              MaterialTheme.typography.displaySmall.copy(
                fontSize = 26.sp,
                lineHeight = 30.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.2).sp,
              ),
            color = DarkTextPrimary,
            textAlign = TextAlign.Center,
          )
          Spacer(modifier = Modifier.height(3.dp))
          Text(
            text = "Ingresá tu usuario y contraseña.",
            style =
              MaterialTheme.typography.bodyMedium.copy(
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Normal,
              ),
            color = DarkTextPrimary.copy(alpha = 0.88f),
            textAlign = TextAlign.Center,
          )

          Spacer(modifier = Modifier.height(14.dp))

          MalvinasCompactTextField(
            value = username,
            onValueChange = onUsernameChange,
            placeholder = "Usuario",
            leadingIcon = Icons.Filled.Person,
            leadingIconTint = ArgCelesteBright,
            keyboardOptions =
              KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next,
              ),
            singleLine = true,
            enabled = !isLoading,
            minHeight = 44.dp,
            shape = fieldShape,
            containerColor = Color(0xCC031426),
            focusedBorderColor = ArgCelesteBright,
            unfocusedBorderColor = Color(0xFF1D74B0),
            modifier = Modifier.fillMaxWidth().testTag(usernameTestTag),
          )

          Spacer(modifier = Modifier.height(10.dp))

          MalvinasCompactTextField(
            value = password,
            onValueChange = onPasswordChange,
            placeholder = "Contraseña",
            leadingIcon = Icons.Filled.Lock,
            leadingIconTint = ArgCelesteBright,
            trailingContent = {
              IconButton(
                onClick = { passwordVisible = !passwordVisible },
                modifier = Modifier.size(30.dp),
              ) {
                Icon(
                  imageVector =
                    if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                  contentDescription =
                    if (passwordVisible) "Ocultar contraseña" else "Mostrar contraseña",
                  tint = ArgCelesteBright,
                  modifier = Modifier.size(19.dp),
                )
              }
            },
            visualTransformation =
              if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions =
              KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
              ),
            keyboardActions = KeyboardActions(onDone = { onPrimarySubmit() }),
            singleLine = true,
            enabled = !isLoading,
            minHeight = 44.dp,
            shape = fieldShape,
            containerColor = Color(0xCC031426),
            focusedBorderColor = ArgCelesteBright,
            unfocusedBorderColor = Color(0xFF1D74B0),
            modifier = Modifier.fillMaxWidth().testTag(passwordTestTag),
          )

          if (errorMessage != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(10.dp),
              color = CoralContainerDark.copy(alpha = 0.92f),
              border = BorderStroke(1.dp, CoralExpense.copy(alpha = 0.65f)),
            ) {
              Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFFFD8DE),
                modifier = Modifier.padding(10.dp),
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          Button(
            onClick = onPrimarySubmit,
            enabled = !isLoading,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            modifier =
              Modifier.fillMaxWidth()
                .height(46.dp)
                .testTag(primaryButtonTestTag),
            shape = buttonShape,
            colors =
              ButtonDefaults.buttonColors(
                containerColor = ArgCelesteBright,
                contentColor = DarkTextOnCyan,
                disabledContainerColor = ArgCelesteBright.copy(alpha = 0.45f),
                disabledContentColor = DarkTextOnCyan.copy(alpha = 0.7f),
              ),
          ) {
            if (isLoading) {
              CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                color = DarkTextOnCyan,
                strokeWidth = 2.dp,
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = loadingLabel,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.5.sp),
                fontWeight = FontWeight.Bold,
              )
            } else {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.Login,
                contentDescription = null,
                modifier = Modifier.size(19.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "Ingresar",
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.5.sp),
                fontWeight = FontWeight.Bold,
              )
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          OutlinedButton(
            onClick = onRequestAccessClick,
            enabled = !isLoading,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            modifier =
              Modifier.fillMaxWidth()
                .height(44.dp)
                .testTag(requestAccessTestTag),
            shape = buttonShape,
            border = BorderStroke(1.3.dp, ArgCelesteBright),
            colors =
              ButtonDefaults.outlinedButtonColors(
                containerColor = Color(0x99031426),
                contentColor = ArgCelesteBright,
              ),
          ) {
            Icon(
              imageVector = Icons.Filled.PersonAdd,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Solicitar acceso",
              style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
              fontWeight = FontWeight.SemiBold,
            )
          }

          if (secondaryInfoError != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = secondaryInfoError,
              style = MaterialTheme.typography.bodySmall,
              color = CoralExpense,
              textAlign = TextAlign.Center,
              modifier = Modifier.fillMaxWidth(),
            )
          }

          Spacer(modifier = Modifier.height(14.dp))

          // Shield + vertical rule + PIN verification notice
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
          ) {
            Icon(
              imageVector = Icons.Filled.VerifiedUser,
              contentDescription = null,
              tint = ArgCelesteBright,
              modifier = Modifier.size(26.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Box(
              modifier =
                Modifier.width(1.dp)
                  .height(30.dp)
                  .background(DarkTextSecondary.copy(alpha = 0.55f)),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
              text = "El administrador recibirá un PIN de 6 dígitos para verificar tu identidad.",
              style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp, lineHeight = 15.sp),
              color = DarkTextPrimary.copy(alpha = 0.90f),
              modifier = Modifier.weight(1f, fill = false),
            )
          }

          if (footerActionLabel != null && onFooterAction != null) {
            Spacer(modifier = Modifier.height(14.dp))
            OutlinedButton(
              onClick = onFooterAction,
              enabled = !isLoading,
              shape = buttonShape,
              border = BorderStroke(1.2.dp, ArgCelesteBright.copy(alpha = 0.9f)),
              colors =
                ButtonDefaults.outlinedButtonColors(
                  containerColor = Color(0xAA031426),
                  contentColor = DarkTextPrimary,
                ),
              contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
              modifier =
                Modifier.fillMaxWidth()
                  .height(46.dp)
                  .let {
                    if (footerActionTestTag != null) it.testTag(footerActionTestTag) else it
                  },
            ) {
              if (showGoogleBadge) {
                GoogleGMark(modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(10.dp))
              }
              Text(
                text = footerActionLabel,
                style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp),
                fontWeight = FontWeight.SemiBold,
                color = DarkTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun GoogleGMark(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier) {
    val strokePx = size.minDimension * 0.22f
    val inset = strokePx / 2f
    val arcSize = Size(size.width - strokePx, size.height - strokePx)
    val topLeft = Offset(inset, inset)
    val style = Stroke(width = strokePx, cap = StrokeCap.Butt)

    // Red top arc
    drawArc(
      color = Color(0xFFEA4335),
      startAngle = -140f,
      sweepAngle = 105f,
      useCenter = false,
      topLeft = topLeft,
      size = arcSize,
      style = style,
    )
    // Yellow left arc
    drawArc(
      color = Color(0xFFFBBC05),
      startAngle = 140f,
      sweepAngle = 82f,
      useCenter = false,
      topLeft = topLeft,
      size = arcSize,
      style = style,
    )
    // Green bottom arc
    drawArc(
      color = Color(0xFF34A853),
      startAngle = 42f,
      sweepAngle = 100f,
      useCenter = false,
      topLeft = topLeft,
      size = arcSize,
      style = style,
    )
    // Blue right arc
    drawArc(
      color = Color(0xFF4285F4),
      startAngle = -10f,
      sweepAngle = 58f,
      useCenter = false,
      topLeft = topLeft,
      size = arcSize,
      style = style,
    )
    // Blue horizontal bar
    drawLine(
      color = Color(0xFF4285F4),
      start = Offset(size.width * 0.50f, size.height * 0.50f),
      end = Offset(size.width - inset * 0.35f, size.height * 0.50f),
      strokeWidth = strokePx,
    )
  }
}

@Composable
private fun RequestAccessDialog(
  initialName: String,
  onSendWhatsAppRequest: (String) -> Unit,
  onAdminGoogleSignIn: () -> Unit,
  onDismiss: () -> Unit,
) {
  var nameInput by remember { mutableStateOf(initialName) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = ArgNightSurface,
    tonalElevation = 0.dp,
    shape = RoundedCornerShape(22.dp),
    title = {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.PersonAdd,
          contentDescription = null,
          tint = ArgCelesteBright,
        )
        Text(
          text = "Solicitar acceso",
          fontWeight = FontWeight.Bold,
          color = DarkTextPrimary,
        )
      }
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
          text =
            "Pedile al administrador que te cree un usuario y contraseña para ingresar a Malvinas Pro Service.",
          style = MaterialTheme.typography.bodySmall,
          color = DarkTextSecondary,
        )
        OutlinedTextField(
          value = nameInput,
          onValueChange = { if (it.length <= 60) nameInput = it },
          label = { Text("Tu nombre o usuario deseado (opcional)") },
          placeholder = { Text("Ej: Carlos") },
          singleLine = true,
          shape = MalvinasStyles.FieldShape,
          colors = MalvinasStyles.textFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("request_access_name_input"),
        )
        MalvinasWhatsAppButton(
          text = "Pedir acceso por WhatsApp",
          leadingIcon = Icons.AutoMirrored.Filled.Send,
          onClick = { onSendWhatsAppRequest(nameInput) },
          modifier = Modifier.fillMaxWidth().testTag("request_access_whatsapp_button"),
        )
        OutlinedButton(
          onClick = onAdminGoogleSignIn,
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, ArgNightBorder),
          modifier = Modifier.fillMaxWidth(),
        ) {
          GoogleGMark(modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Soy administrador · Entrar con Google",
            style = MaterialTheme.typography.labelMedium,
            color = DarkTextPrimary,
          )
        }
      }
    },
    confirmButton = {},
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Cerrar", color = ArgCelesteBright)
      }
    },
  )
}
