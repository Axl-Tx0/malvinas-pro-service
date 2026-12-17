package com.example.ui.components

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.ROUTE_FINANCIAL_SUMMARY
import com.example.ui.ROUTE_OVERVIEW
import com.example.ui.ROUTE_RESELLERS
import com.example.ui.ROUTE_SETTINGS
import com.example.ui.ROUTE_VPN

object GuideTargetKeys {
  const val TAB_OVERVIEW = "guide_tab_resumen"
  const val FAB_CREATE = "guide_fab_create"
  const val TAB_CLIENTS = "guide_tab_vpn"
  const val TAB_RESELLERS = "guide_tab_revendedores"
  const val TAB_FINANCES = "guide_tab_finanzas"
  const val TAB_SETTINGS = "guide_tab_ajustes"
  const val ACCOUNT_MENU = "guide_account_button"
}

@Immutable
data class OnboardingGuideStep(
  val id: String,
  val targetKey: String,
  val route: String,
  val buttonName: String,
  val summary: String,
  val highlights: List<String>,
  val icon: ImageVector,
)

object OnboardingGuideSteps {
  val all: List<OnboardingGuideStep> =
    listOf(
      OnboardingGuideStep(
        id = "overview",
        targetKey = GuideTargetKeys.TAB_OVERVIEW,
        route = ROUTE_OVERVIEW,
        buttonName = "Botón Resumen",
        summary =
          "Es la pantalla principal. Sirve para ver de un vistazo el balance neto del mes, clientes pendientes y por vencer, proyección mensual (Individual vs Grupo), revendedores y últimos movimientos.",
        highlights =
          listOf(
            "Tocá 'Clientes pendientes' o 'Por vencer' para ir directo a cobrar.",
            "Usá los botones rápidos para abrir Gastos fijos o pasar tu Alias.",
          ),
        icon = Icons.Filled.AccountBalanceWallet,
      ),
      OnboardingGuideStep(
        id = "create_fab",
        targetKey = GuideTargetKeys.FAB_CREATE,
        route = ROUTE_OVERVIEW,
        buttonName = "Botón + (Crear nuevo)",
        summary =
          "Cambia según la pestaña donde estés: en Resumen o Finanzas sirve para anotar un ingreso o gasto manual; en Clientes agrega un cliente nuevo; y en Revend. carga un revendedor.",
        highlights =
          listOf(
            "En Clientes podés elegir si es Individual ($8.000) o del Grupo ($4.000).",
            "Guardá planes rápidos para no escribir precios cada vez.",
          ),
        icon = Icons.Filled.AddCircle,
      ),
      OnboardingGuideStep(
        id = "clients",
        targetKey = GuideTargetKeys.TAB_CLIENTS,
        route = ROUTE_VPN,
        buttonName = "Botón Clientes",
        summary =
          "Sirve para gestionar tus clientes Individuales y del Grupo: controlar vencimientos, cobrar renovaciones (+Xd), avisar por WhatsApp con tu método de pago ya incluido y ver historial.",
        highlights =
          listOf(
            "'Cobrar +30d' renueva la fecha y registra el ingreso automáticamente.",
            "Tenés 'Mensajes para el Grupo' y modo 'Lote' para cambios masivos.",
          ),
        icon = Icons.Filled.People,
      ),
      OnboardingGuideStep(
        id = "resellers",
        targetKey = GuideTargetKeys.TAB_RESELLERS,
        route = ROUTE_RESELLERS,
        buttonName = "Botón Revend.",
        summary =
          "Sirve para controlar a tus revendedores: sumar o descontar créditos disponibles, seguir su vencimiento cada 30 días, cobrar renovaciones, emitir comprobantes y enviar resumen por WhatsApp.",
        highlights =
          listOf(
            "Usá '+' y '-' para ajustar créditos al instante.",
            "Cada cobro actualiza el ciclo de 30 días y genera comprobante.",
          ),
        icon = Icons.Filled.Storefront,
      ),
      OnboardingGuideStep(
        id = "finances",
        targetKey = GuideTargetKeys.TAB_FINANCES,
        route = ROUTE_FINANCIAL_SUMMARY,
        buttonName = "Botón Finanzas",
        summary =
          "Sirve para analizar tus números: gráficos comparativos de ingresos vs gastos de varios meses, categorías principales, Gastos fijos recurrentes y exportación de reportes.",
        highlights =
          listOf(
            "Exportá el balance completo a PDF o planilla Excel (CSV).",
            "Cargá tus gastos fijos mensuales para aplicarlos con un toque.",
          ),
        icon = Icons.Filled.BarChart,
      ),
      OnboardingGuideStep(
        id = "settings",
        targetKey = GuideTargetKeys.TAB_SETTINGS,
        route = ROUTE_SETTINGS,
        buttonName = "Botón Ajustes",
        summary =
          "Sirve para configurar tu Alias / CBU / Link de Mercado Pago, personalizar mensajes de WhatsApp (Individual y Grupo), fijar la hora de avisos, respaldar en la nube y ver actualizaciones.",
        highlights =
          listOf(
            "Tu método de pago se adjunta solo al enviar vencimientos.",
            "Desde acá podés volver a abrir esta guía cuando quieras.",
          ),
        icon = Icons.Filled.Settings,
      ),
      OnboardingGuideStep(
        id = "account",
        targetKey = GuideTargetKeys.ACCOUNT_MENU,
        route = ROUTE_OVERVIEW,
        buttonName = "Botón Cuenta y avisos",
        summary =
          "Muestra tu correo conectado, si el permiso de notificaciones está activo en este celular y, para el Administrador, los códigos PIN de verificación para autorizar nuevos ingresos.",
        highlights =
          listOf(
            "Mantené activas las notificaciones para recibir avisos 1 día antes.",
            "Ya podés empezar a usar Malvinas Pro Service.",
          ),
        icon = Icons.Filled.AccountCircle,
      ),
    )
}

object OnboardingGuideStore {
  private const val PREFS_NAME = "malvinas_onboarding_guide"
  private const val KEY_PREFIX = "guide_completed_"

  fun buildAccountKey(uid: String, email: String?): String {
    val cleanUid = uid.trim()
    val cleanEmail = email?.trim()?.lowercase().orEmpty()
    return when {
      cleanUid.isNotBlank() && cleanEmail.isNotBlank() -> "${cleanUid}_${cleanEmail}"
      cleanEmail.isNotBlank() -> cleanEmail
      else -> cleanUid
    }
  }

  fun hasCompletedGuide(context: Context, uid: String, email: String?): Boolean {
    val accountKey = buildAccountKey(uid, email)
    if (accountKey.isBlank()) return false
    val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    return prefs.getBoolean("$KEY_PREFIX$accountKey", false)
  }

  fun markGuideCompleted(context: Context, uid: String, email: String?) {
    val accountKey = buildAccountKey(uid, email)
    if (accountKey.isBlank()) return
    val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    prefs.edit().putBoolean("$KEY_PREFIX$accountKey", true).apply()
  }
}

@Composable
fun AppOnboardingGuideOverlay(
  steps: List<OnboardingGuideStep>,
  currentStepIndex: Int,
  targetBounds: Map<String, Rect>,
  userEmail: String?,
  onPrevious: () -> Unit,
  onAcceptNext: () -> Unit,
  onSkip: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val safeIndex = currentStepIndex.coerceIn(0, (steps.size - 1).coerceAtLeast(0))
  val step = steps.getOrNull(safeIndex) ?: return
  val isFirst = safeIndex == 0
  val isLast = safeIndex == steps.lastIndex
  val targetRect = targetBounds[step.targetKey]
  val density = LocalDensity.current
  val progress by
    animateFloatAsState(
      targetValue = (safeIndex + 1).toFloat() / steps.size.toFloat(),
      animationSpec = tween(durationMillis = 240),
      label = "onboarding_progress",
    )
  val spotlightRingColor = MaterialTheme.colorScheme.primary

  BackHandler(enabled = true) {
    if (safeIndex > 0) {
      onPrevious()
    } else {
      onSkip()
    }
  }

  BoxWithConstraints(
    modifier =
      modifier
        .fillMaxSize()
        .pointerInput(safeIndex) {
          detectTapGestures(onTap = { /* Consume background taps so guide remains intentional */ })
        }
        .testTag("onboarding_guide_overlay"),
  ) {
    val containerHeightPx = with(density) { maxHeight.toPx() }
    val cutoutPadPx = with(density) { 8.dp.toPx() }
    val cutoutRadiusPx = with(density) { 16.dp.toPx() }
    val ringStrokePx = with(density) { 3.dp.toPx() }

    Canvas(
      modifier =
        Modifier.fillMaxSize().graphicsLayer {
          compositingStrategy = CompositingStrategy.Offscreen
        }
    ) {
      drawRect(color = Color.Black.copy(alpha = 0.72f))
      if (targetRect != null && !targetRect.isEmpty) {
        val left = (targetRect.left - cutoutPadPx).coerceAtLeast(0f)
        val top = (targetRect.top - cutoutPadPx).coerceAtLeast(0f)
        val right = (targetRect.right + cutoutPadPx).coerceAtMost(size.width)
        val bottom = (targetRect.bottom + cutoutPadPx).coerceAtMost(size.height)
        val holeTopLeft = Offset(left, top)
        val holeSize = Size((right - left).coerceAtLeast(1f), (bottom - top).coerceAtLeast(1f))

        drawRoundRect(
          color = Color.Transparent,
          topLeft = holeTopLeft,
          size = holeSize,
          cornerRadius = CornerRadius(cutoutRadiusPx, cutoutRadiusPx),
          blendMode = BlendMode.Clear,
        )
        drawRoundRect(
          color = spotlightRingColor,
          topLeft = holeTopLeft,
          size = holeSize,
          cornerRadius = CornerRadius(cutoutRadiusPx, cutoutRadiusPx),
          style = Stroke(width = ringStrokePx),
        )
      }
    }

    val placeAtTop =
      when {
        targetRect == null || targetRect.isEmpty -> false
        targetRect.center.y > containerHeightPx * 0.48f -> true
        else -> false
      }

    val cardAlignment =
      when {
        targetRect == null || targetRect.isEmpty -> Alignment.Center
        placeAtTop -> Alignment.TopCenter
        else -> Alignment.BottomCenter
      }

    Box(
      modifier =
        Modifier.fillMaxSize()
          .windowInsetsPadding(WindowInsets.safeDrawing)
          .padding(
            start = 16.dp,
            end = 16.dp,
            top = if (placeAtTop) 76.dp else 16.dp,
            bottom = if (!placeAtTop && targetRect != null && !targetRect.isEmpty) 92.dp else 16.dp,
          ),
      contentAlignment = cardAlignment,
    ) {
      Card(
        modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp).testTag("onboarding_guide_card"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          AlbicelesteRibbonStripe(height = 5.dp, showSunBadge = true)
          Column(
            modifier =
              Modifier.fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
              ) {
                Text(
                  text = "Guía de bienvenida · Paso ${safeIndex + 1} de ${steps.size}",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                )
              }
              TextButton(
                onClick = onSkip,
                modifier = Modifier.testTag("onboarding_skip_button"),
              ) {
                Text("Omitir")
              }
            }

            if (isFirst && !userEmail.isNullOrBlank()) {
              Text(
                text = "Bienvenido/a ($userEmail). Te explicamos para qué sirve cada botón de la app:",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Medium,
              )
            }

            LinearProgressIndicator(
              progress = { progress },
              modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp)),
              color = MaterialTheme.colorScheme.primary,
              trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )

            AnimatedContent(
              targetState = step,
              label = "onboarding_step_content",
            ) { current ->
              Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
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
                        imageVector = current.icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(22.dp),
                      )
                    }
                  }
                  Text(
                    text = current.buttonName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }

                Text(
                  text = current.summary,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )

                Surface(
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(12.dp),
                  color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                ) {
                  Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    current.highlights.forEach { tip ->
                      Text(
                        text = "• $tip",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                      )
                    }
                  }
                }
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              if (!isFirst) {
                OutlinedButton(
                  onClick = onPrevious,
                  modifier = Modifier.weight(0.85f).testTag("onboarding_prev_button"),
                  shape = RoundedCornerShape(12.dp),
                  contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                ) {
                  Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Anterior", maxLines = 1)
                }
              }

              Button(
                onClick = onAcceptNext,
                modifier = Modifier.weight(1.15f).testTag("onboarding_accept_button"),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.Check,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = if (isLast) "Aceptar y empezar" else "Aceptar",
                  fontWeight = FontWeight.SemiBold,
                  maxLines = 1,
                )
              }
            }
          }
        }
      }
    }
  }
}
