package com.example.ui

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.data.model.AdminPinInboxItem
import com.example.data.model.FinancialTransaction
import com.example.data.model.Reseller
import com.example.data.model.ServicePlan
import com.example.data.model.UserSettings
import com.example.data.model.VpnAccount
import com.example.data.repository.MalvinasRepository
import com.example.notifications.VpnNotificationManager
import com.example.ui.auth.signOut
import com.example.ui.components.AccountAndNotificationDialog
import com.example.ui.components.AppOnboardingGuideOverlay
import com.example.ui.components.AppUpdatePromptDialog
import com.example.ui.components.BulkPriceUpdateDialog
import com.example.ui.components.ClientPaymentHistoryDialog
import com.example.ui.components.CyanGlowDivider
import com.example.ui.components.GroupBroadcastDialog
import com.example.ui.components.GuideTargetKeys
import com.example.ui.components.MalvinasSubtleDivider
import com.example.ui.components.MonthSelectorBar
import com.example.ui.components.OnboardingGuideSteps
import com.example.ui.components.OnboardingGuideStore
import com.example.ui.components.PaymentDetailsDialog
import com.example.ui.components.PaymentDetailsTarget
import com.example.ui.components.PaymentPromiseSheet
import com.example.ui.components.PaymentReceiptDialog
import com.example.ui.components.PendingUpdateBanner
import com.example.ui.components.QuickCollectionDialog
import com.example.ui.components.RecurringExpensesDialog
import com.example.ui.components.ReferralsRankingDialog
import com.example.ui.components.ResellerEditorSheet
import com.example.ui.components.ServicePlansManagerDialog
import com.example.ui.components.TransactionEditorSheet
import com.example.ui.components.UserAccessAdminDialog
import com.example.ui.components.VpnEditorSheet
import com.example.ui.screens.FinancialSummaryScreen
import com.example.ui.screens.OverviewScreen
import com.example.ui.screens.ResellersScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.VpnScreen
import com.example.ui.theme.ArgCelesteBright
import com.example.ui.theme.ArgNightBg
import com.example.ui.theme.ArgNightBorder
import com.example.ui.theme.ArgNightSurface
import com.example.ui.theme.ArgSolBorder
import com.example.ui.theme.ArgSolContainerDark
import com.example.ui.theme.ArgSolGold
import com.example.ui.theme.CoralBadgeRed
import com.example.ui.theme.CoralExpense
import com.example.ui.theme.DarkTextOnCyan
import com.example.ui.theme.DarkTextPrimary
import com.example.ui.theme.DarkTextSecondary
import com.example.ui.theme.NavChromeBg
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.UiState
import com.example.data.repository.AccessControlRepository
import com.example.util.AccessControlConfig
import com.example.util.AppUpdateHelper
import com.example.util.ClientCsvHelper
import com.example.util.ClientCsvImportPreview
import com.example.util.CloudBackupHelper
import com.example.util.FinancialExportRequest
import com.example.util.FinancialReportExporter
import com.example.util.Formatters
import com.example.util.GitHubReleaseUpdater
import com.example.util.GitHubUpdateUiState
import com.example.util.PaymentReceiptData
import com.example.util.ReferralHelper
import com.example.util.RemoteUpdatesConfig
import com.example.util.WhatsAppHelper
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

const val ROUTE_OVERVIEW = "resumen"
const val ROUTE_FINANCIAL_SUMMARY = "finanzas"
const val ROUTE_VPN = "vpn"
const val ROUTE_RESELLERS = "revendedores"
const val ROUTE_SETTINGS = "ajustes"

private data class NavTab(
  val route: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val fabLabel: String,
)

private val mainTabs =
  listOf(
    NavTab(
      route = ROUTE_OVERVIEW,
      label = "Resumen",
      selectedIcon = Icons.Filled.AccountBalanceWallet,
      unselectedIcon = Icons.Outlined.AccountBalanceWallet,
      fabLabel = "Movimiento",
    ),
    NavTab(
      route = ROUTE_FINANCIAL_SUMMARY,
      label = "Finanzas",
      selectedIcon = Icons.Filled.BarChart,
      unselectedIcon = Icons.Outlined.BarChart,
      fabLabel = "Movimiento",
    ),
    NavTab(
      route = ROUTE_VPN,
      label = "Clientes",
      selectedIcon = Icons.Filled.People,
      unselectedIcon = Icons.Outlined.People,
      fabLabel = "Cliente",
    ),
    NavTab(
      route = ROUTE_RESELLERS,
      label = "Revend.",
      selectedIcon = Icons.Filled.Storefront,
      unselectedIcon = Icons.Outlined.Storefront,
      fabLabel = "Revendedor",
    ),
    NavTab(
      route = ROUTE_SETTINGS,
      label = "Ajustes",
      selectedIcon = Icons.Filled.Settings,
      unselectedIcon = Icons.Outlined.Settings,
      fabLabel = "",
    ),
  )

private sealed interface DeleteTarget {
  data class Transaction(val item: FinancialTransaction) : DeleteTarget

  data class Vpn(val item: VpnAccount) : DeleteTarget

  data class ResellerItem(val item: Reseller) : DeleteTarget
}

private data class ReferralRewardThanks(
  val referrer: VpnAccount,
  val bonusDays: Int,
  val newExpirationMillis: Long,
  val totalReferred: Int,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScaffold(
  currentUserId: String,
  isAdmin: Boolean = false,
) {
  val context = LocalContext.current
  val coroutineScope = rememberCoroutineScope()
  val credentialManager = remember { CredentialManager.create(context) }

  val viewModel: MainViewModel =
    viewModel(
      key = currentUserId,
      factory =
        viewModelFactory {
          initializer {
            val app = checkNotNull(this[APPLICATION_KEY])
            val databaseId = app.getString(R.string.firestore_database_id)
            val db = FirebaseFirestore.getInstance(databaseId)
            MainViewModel(MalvinasRepository(db), currentUserId)
          }
        },
    )

  val dashboardUi by viewModel.dashboardState.collectAsStateWithLifecycle()
  val activeProfile by viewModel.activeProfile.collectAsStateWithLifecycle()
  val selectedMonthKey by viewModel.selectedMonthKey.collectAsStateWithLifecycle()
  val cloudSyncState by viewModel.cloudSyncState.collectAsStateWithLifecycle()

  val snackbarHostState = remember { SnackbarHostState() }
  LaunchedEffect(viewModel) {
    viewModel.snackbarEvents.collect { msg -> snackbarHostState.showSnackbar(msg) }
  }

  // Installed app version, GitHub Releases & Admin live updates
  var installedVersionInfo by
    remember(context) { mutableStateOf(AppUpdateHelper.getInstalledVersionInfo(context)) }
  val updatePrefs =
    remember(context) {
      context.getSharedPreferences("app_update_prefs", android.content.Context.MODE_PRIVATE)
    }
  val accessControlRepo =
    remember(context) {
      val databaseId = context.getString(R.string.firestore_database_id)
      AccessControlRepository(FirebaseFirestore.getInstance(databaseId))
    }
  val updatesConfig by
    accessControlRepo
      .observeUpdatesConfig()
      .collectAsStateWithLifecycle(initialValue = RemoteUpdatesConfig())
  val githubRepo = updatesConfig.githubRepo
  val pendingAdminPins by
    remember(isAdmin, accessControlRepo) {
      if (isAdmin) accessControlRepo.observePendingAdminPins() else flowOf(emptyList())
    }.collectAsStateWithLifecycle(initialValue = emptyList())
  val notifiedPinKeys = remember { mutableSetOf<String>() }
  LaunchedEffect(isAdmin, pendingAdminPins) {
    if (isAdmin) {
      pendingAdminPins.forEach { pinItem ->
        val cid = pinItem.challengeId.ifBlank { pinItem.id }
        val key = "$cid:${pinItem.pinCode}"
        if (notifiedPinKeys.add(key)) {
          VpnNotificationManager.showAdminPinNotification(
            context = context,
            challengeId = cid,
            displayName = pinItem.displayName,
            accountId = pinItem.accountId,
            formattedPin = AccessControlConfig.formatPinForDisplay(pinItem.pinCode),
            deviceInfo = pinItem.deviceInfo,
          )
        }
      }
    }
  }
  var githubUpdateState by remember { mutableStateOf<GitHubUpdateUiState>(GitHubUpdateUiState.Idle) }
  var isSavingGitHubRepo by remember { mutableStateOf(false) }
  var isPublishingUpdate by remember { mutableStateOf(false) }
  var lastGitHubCheckMillis by remember { mutableLongStateOf(0L) }
  var dismissedUpdateKey by
    remember(updatePrefs) {
      mutableStateOf(updatePrefs.getString("dismissed_update_key", null))
    }

  fun persistDismissedUpdateKey(key: String?) {
    dismissedUpdateKey = key
    updatePrefs.edit().apply {
      if (key == null) remove("dismissed_update_key") else putString("dismissed_update_key", key)
      apply()
    }
  }

  val effectiveUpdate =
    remember(installedVersionInfo, updatesConfig, githubUpdateState) {
      GitHubReleaseUpdater.resolveEffectiveUpdate(
        installedVersionName = installedVersionInfo.versionName,
        installedVersionCode = installedVersionInfo.versionCode,
        updatesConfig = updatesConfig,
        githubState = githubUpdateState,
      )
    }
  val currentUpdatePromptKey =
    remember(effectiveUpdate, updatesConfig.publishedAtMillis) {
      effectiveUpdate?.let {
        "${it.tagOrVersion}:${it.versionCode}:${updatesConfig.publishedAtMillis}:${it.isMandatory}"
      }
    }

  suspend fun checkGitHubSilently(repo: String) {
    if (GitHubReleaseUpdater.normalizeRepoSlug(repo) != null) {
      lastGitHubCheckMillis = System.currentTimeMillis()
      val result =
        GitHubReleaseUpdater.checkLatestRelease(
          repoSlug = repo,
          installedVersionName = installedVersionInfo.versionName,
        )
      if (result is GitHubUpdateUiState.UpdateAvailable || result is GitHubUpdateUiState.UpToDate) {
        githubUpdateState = result
      }
    }
  }

  LaunchedEffect(githubRepo) {
    checkGitHubSilently(githubRepo)
  }

  val lifecycleOwner = LocalLifecycleOwner.current
  DisposableEffect(lifecycleOwner, githubRepo) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        installedVersionInfo = AppUpdateHelper.getInstalledVersionInfo(context)
        val elapsed = System.currentTimeMillis() - lastGitHubCheckMillis
        if (elapsed >= 5 * 60 * 1000L) {
          coroutineScope.launch { checkGitHubSilently(githubRepo) }
        }
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  val exportBackupLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
      if (uri != null) {
        val json = viewModel.buildBackupJson(Firebase.auth.currentUser?.email)
        if (json == null) {
          viewModel.notifyMessage("Esperá a que carguen tus datos antes de exportar")
        } else {
          coroutineScope.launch {
            val writeOk =
              withContext(Dispatchers.IO) {
                runCatching {
                  context.contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(json.toByteArray(Charsets.UTF_8))
                  } ?: error("No se pudo abrir destino")
                }.isSuccess
              }
            viewModel.notifyMessage(
              if (writeOk) {
                "Copia de seguridad guardada correctamente"
              } else {
                "No se pudo escribir el archivo de respaldo"
              }
            )
          }
        }
      }
    }

  val importBackupLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      if (uri != null) {
        coroutineScope.launch {
          val rawText =
            withContext(Dispatchers.IO) {
              runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                  it.readText()
                }
              }.getOrNull()
            }
          if (rawText.isNullOrBlank()) {
            viewModel.notifyMessage("No se pudo leer el archivo seleccionado")
          } else {
            viewModel.restoreBackupFromJson(rawText)
          }
        }
      }
    }

  var pendingPdfExportRequest by remember { mutableStateOf<FinancialExportRequest?>(null) }
  var pendingCsvExportRequest by remember { mutableStateOf<FinancialExportRequest?>(null) }

  val exportPdfLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
      val req = pendingPdfExportRequest
      pendingPdfExportRequest = null
      if (uri != null && req != null) {
        coroutineScope.launch {
          val ok =
            withContext(Dispatchers.IO) {
              runCatching {
                val bytes = FinancialReportExporter.buildPdfBytes(req)
                context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                  ?: error("No se pudo abrir archivo")
              }.isSuccess
            }
          viewModel.notifyMessage(
            if (ok) "Balance PDF guardado correctamente"
            else "No se pudo guardar el archivo PDF"
          )
        }
      }
    }

  val exportCsvLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
      val req = pendingCsvExportRequest
      pendingCsvExportRequest = null
      if (uri != null && req != null) {
        coroutineScope.launch {
          val ok =
            withContext(Dispatchers.IO) {
              runCatching {
                val csv = FinancialReportExporter.buildCsvReport(req)
                context.contentResolver.openOutputStream(uri)?.use {
                  it.write(csv.toByteArray(Charsets.UTF_8))
                } ?: error("No se pudo abrir archivo")
              }.isSuccess
            }
          viewModel.notifyMessage(
            if (ok) "Planilla Excel (CSV) guardada correctamente"
            else "No se pudo guardar la planilla CSV"
          )
        }
      }
    }

  val launchPdfExport: (FinancialExportRequest) -> Unit = { req ->
    pendingPdfExportRequest = req
    exportPdfLauncher.launch(FinancialReportExporter.suggestedPdfFileName(req.fileSlug))
  }

  val launchCsvExport: (FinancialExportRequest) -> Unit = { req ->
    pendingCsvExportRequest = req
    exportCsvLauncher.launch(FinancialReportExporter.suggestedCsvFileName(req.fileSlug))
  }

  val sharePdfReport: (FinancialExportRequest) -> Unit = { req ->
    coroutineScope.launch {
      val bytes = withContext(Dispatchers.IO) { runCatching { FinancialReportExporter.buildPdfBytes(req) }.getOrNull() }
      if (bytes == null) {
        viewModel.notifyMessage("No se pudo generar el reporte PDF")
      } else {
        val shared =
          FinancialReportExporter.shareReportBytes(
            context = context,
            fileName = FinancialReportExporter.suggestedPdfFileName(req.fileSlug),
            mimeType = "application/pdf",
            bytes = bytes,
            chooserTitle = "Compartir balance (${req.periodTitle})",
          )
        if (!shared) {
          viewModel.notifyMessage("No se encontró una app para compartir el PDF")
        }
      }
    }
  }

  var hasNotificationPermission by remember {
    mutableStateOf(VpnNotificationManager.hasNotificationPermission(context))
  }
  val permissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      hasNotificationPermission = granted
    }
  val requestNotificationPermission: () -> Unit = {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    } else {
      hasNotificationPermission = true
    }
  }

  // Sync 1-day-before VPN local alarms off the Main Thread only when alarm-relevant fields change
  val currentSettings = (dashboardUi as? UiState.Success)?.data?.settings ?: UserSettings()
  val allVpns = (dashboardUi as? UiState.Success)?.data?.allVpnAccounts.orEmpty()
  val paymentInfoSignature =
    remember(
      currentSettings.paymentBankOrWallet,
      currentSettings.paymentHolderName,
      currentSettings.paymentAlias,
      currentSettings.paymentCbuCvu,
      currentSettings.paymentLink,
    ) {
      buildString {
        append(currentSettings.paymentBankOrWallet.hashCode()).append(':')
        append(currentSettings.paymentHolderName.hashCode()).append(':')
        append(currentSettings.paymentAlias.hashCode()).append(':')
        append(currentSettings.paymentCbuCvu.hashCode()).append(':')
        append(currentSettings.paymentLink.hashCode())
      }
    }
  val alarmSyncSignature =
    remember(
      allVpns,
      currentSettings.reminderHour,
      currentSettings.businessName,
      currentSettings.whatsappVpnTemplate,
      currentSettings.whatsappClientTemplate,
      currentSettings.defaultCountryCode,
      paymentInfoSignature,
    ) {
      if (allVpns.isEmpty()) {
        ""
      } else {
        buildString(allVpns.size * 44) {
          append(currentSettings.reminderHour).append('|')
          append(currentSettings.businessName.hashCode()).append('|')
          append(currentSettings.whatsappVpnTemplate.hashCode()).append('|')
          append(currentSettings.whatsappClientTemplate.hashCode()).append('|')
          append(currentSettings.defaultCountryCode).append('|')
          append(paymentInfoSignature).append(';')
          for (v in allVpns) {
            append(v.id).append(':')
            append(v.archived).append(':')
            append(v.clientSegment).append(':')
            append(v.isPaid).append(':')
            append(v.expirationMillis).append(':')
            append(v.notifyOneDayBefore).append(':')
            append(v.paymentPromiseMillis).append(':')
            append(v.clientName.hashCode()).append(':')
            append(v.amountToCharge.toBits()).append(';')
          }
        }
      }
    }
  LaunchedEffect(alarmSyncSignature) {
    if (allVpns.isNotEmpty() && alarmSyncSignature.isNotBlank()) {
      withContext(Dispatchers.Default) {
        VpnNotificationManager.syncReminders(context, allVpns, currentSettings)
      }
    }
  }

  val allResellers = (dashboardUi as? UiState.Success)?.data?.allResellers.orEmpty()
  val resellerAlarmSignature =
    remember(
      allResellers,
      currentSettings.reminderHour,
      currentSettings.businessName,
      currentSettings.defaultCountryCode,
      paymentInfoSignature,
    ) {
      if (allResellers.isEmpty()) {
        ""
      } else {
        buildString(allResellers.size * 36) {
          append(currentSettings.reminderHour).append('|')
          append(currentSettings.businessName.hashCode()).append('|')
          append(currentSettings.defaultCountryCode).append('|')
          append(paymentInfoSignature).append(';')
          for (r in allResellers) {
            append(r.id).append(':')
            append(r.expirationMillis).append(':')
            append(r.creditsCount).append(':')
            append(r.pricePerCredit.toBits()).append(':')
            append(r.name.hashCode()).append(';')
          }
        }
      }
    }
  LaunchedEffect(resellerAlarmSignature) {
    if (allResellers.isNotEmpty() && resellerAlarmSignature.isNotBlank()) {
      withContext(Dispatchers.Default) {
        VpnNotificationManager.syncResellerReminders(context, allResellers, currentSettings)
      }
    }
  }

  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route ?: ROUTE_OVERVIEW
  val currentTab = mainTabs.firstOrNull { it.route == currentRoute } ?: mainTabs.first()

  var pendingClientsCsvExport by remember { mutableStateOf<List<VpnAccount>?>(null) }
  var pendingClientsCsvImport by remember { mutableStateOf<ClientCsvImportPreview?>(null) }

  val exportClientsCsvLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
      val accountsToExport = pendingClientsCsvExport
      pendingClientsCsvExport = null
      if (uri != null && accountsToExport != null) {
        coroutineScope.launch {
          val ok =
            withContext(Dispatchers.IO) {
              runCatching {
                val csv = ClientCsvHelper.buildClientsCsv(accountsToExport)
                context.contentResolver.openOutputStream(uri)?.use {
                  it.write(csv.toByteArray(Charsets.UTF_8))
                } ?: error("No se pudo abrir archivo")
              }.isSuccess
            }
          viewModel.notifyMessage(
            if (ok) "Padrón de ${accountsToExport.size} cliente(s) exportado a CSV"
            else "No se pudo guardar el archivo CSV de clientes"
          )
        }
      }
    }

  val importClientsCsvLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      if (uri != null) {
        coroutineScope.launch {
          val rawText =
            withContext(Dispatchers.IO) {
              runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                  it.readText()
                }
              }.getOrNull()
            }
          if (rawText.isNullOrBlank()) {
            viewModel.notifyMessage("No se pudo leer el archivo CSV seleccionado")
          } else {
            val activeSettings =
              (dashboardUi as? UiState.Success)?.data?.settings ?: UserSettings()
            val preview =
              ClientCsvHelper.parseClientsCsv(
                rawCsv = rawText,
                profileId = activeProfile.id,
                defaultDays = activeSettings.defaultVpnDays.toInt().coerceIn(1, 365),
              )
            if (preview.accounts.isEmpty()) {
              viewModel.notifyMessage(
                "No se encontraron clientes válidos en el CSV. Revisá las columnas Nombre y Usuario."
              )
            } else {
              pendingClientsCsvImport = preview
            }
          }
        }
      }
    }

  var showAccountDialog by remember { mutableStateOf(false) }
  var showUserAccessAdminDialog by remember { mutableStateOf(false) }
  var editingTransaction by remember { mutableStateOf<FinancialTransaction?>(null) }
  var showTransactionSheet by remember { mutableStateOf(false) }
  var editingVpn by remember { mutableStateOf<VpnAccount?>(null) }
  var showVpnSheet by remember { mutableStateOf(false) }
  var promiseTargetVpn by remember { mutableStateOf<VpnAccount?>(null) }
  var historyTargetVpn by remember { mutableStateOf<VpnAccount?>(null) }
  var editingReseller by remember { mutableStateOf<Reseller?>(null) }
  var showResellerSheet by remember { mutableStateOf(false) }
  var deleteTarget by remember { mutableStateOf<DeleteTarget?>(null) }
  var pendingReceipt by remember { mutableStateOf<PaymentReceiptData?>(null) }
  var pendingPaymentDetailsTarget by remember { mutableStateOf<PaymentDetailsTarget?>(null) }
  var showPlansManager by remember { mutableStateOf(false) }
  var plansManagerInitialTarget by remember { mutableStateOf(ServicePlan.TARGET_CLIENT) }
  var showQuickCollection by remember { mutableStateOf(false) }
  var showGroupBroadcastDialog by remember { mutableStateOf(false) }
  var showReferralsDialog by remember { mutableStateOf(false) }
  var pendingReferralThanks by remember { mutableStateOf<ReferralRewardThanks?>(null) }
  var showBulkPriceDialog by remember { mutableStateOf(false) }
  var bulkPricePreselectedIds by remember { mutableStateOf(emptySet<String>()) }
  var showRecurringExpensesDialog by remember { mutableStateOf(false) }

  val currentAuthEmail = Firebase.auth.currentUser?.email
  val guideSteps = OnboardingGuideSteps.all
  val guideTargetBounds = remember { mutableStateMapOf<String, Rect>() }
  var showOnboardingGuide by
    remember(currentUserId, currentAuthEmail) {
      mutableStateOf(!OnboardingGuideStore.hasCompletedGuide(context, currentUserId, currentAuthEmail))
    }
  var onboardingStepIndex by
    remember(currentUserId, currentAuthEmail) { mutableIntStateOf(0) }

  val summary = (dashboardUi as? UiState.Success)?.data?.summary
  val vpnDueBadgeCount = (summary?.vpnDueSoonCount ?: 0) + (summary?.vpnPromiseDueTodayCount ?: 0)
  val resellerDueBadgeCount = summary?.resellerDueSoonCount ?: 0

  val navigateToTab: (String) -> Unit = { route ->
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  val isDashboardReady = dashboardUi is UiState.Success
  LaunchedEffect(showOnboardingGuide, onboardingStepIndex, isDashboardReady) {
    if (showOnboardingGuide && isDashboardReady) {
      val targetRoute =
        guideSteps.getOrNull(onboardingStepIndex)?.route ?: ROUTE_OVERVIEW
      if (currentRoute != targetRoute) {
        navigateToTab(targetRoute)
      }
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useRail = maxWidth >= 600.dp

    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = ArgNightBg,
      contentWindowInsets = WindowInsets(0, 0, 0, 0),
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      topBar = {
        Column(modifier = Modifier.background(NavChromeBg).statusBarsPadding()) {
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .height(50.dp)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Image(
              painter = painterResource(id = R.drawable.malvinas_logo),
              contentDescription = "Logo Malvinas Pro Service",
              contentScale = ContentScale.Crop,
              modifier = Modifier.size(34.dp).clip(CircleShape),
            )
            Spacer(modifier = Modifier.width(9.dp))
            Column(
              modifier = Modifier.weight(1f),
              horizontalAlignment = Alignment.Start,
            ) {
              Text(
                text = "Malvinas Pro Service",
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 15.5.sp, lineHeight = 18.sp),
                fontWeight = FontWeight.Bold,
                color = DarkTextPrimary,
                maxLines = 1,
              )
              Text(
                text = if (isAdmin) "Panel Admin" else "Gestión de clientes",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, lineHeight = 12.sp),
                fontWeight = FontWeight.SemiBold,
                color = if (isAdmin) ArgSolGold else ArgCelesteBright,
                maxLines = 1,
              )
            }
            IconButton(
              onClick = { showAccountDialog = true },
              modifier =
                Modifier.size(38.dp)
                  .testTag("account_menu_button")
                  .onGloballyPositioned { coords ->
                    guideTargetBounds[GuideTargetKeys.ACCOUNT_MENU] = coords.boundsInRoot()
                  },
            ) {
              if (isAdmin && pendingAdminPins.isNotEmpty()) {
                BadgedBox(
                  badge = {
                    Badge(containerColor = CoralBadgeRed, contentColor = Color.White) {
                      Text("${pendingAdminPins.size}", fontSize = 9.sp)
                    }
                  }
                ) {
                  Icon(
                    imageVector = Icons.Filled.AccountCircle,
                    contentDescription = "Cuenta, notificaciones y PINes pendientes",
                    tint = DarkTextPrimary,
                    modifier = Modifier.size(26.dp),
                  )
                }
              } else {
                Icon(
                  imageVector = Icons.Filled.AccountCircle,
                  contentDescription = "Cuenta y notificaciones",
                  tint = DarkTextPrimary,
                  modifier = Modifier.size(26.dp),
                )
              }
            }
          }
          CyanGlowDivider(height = 1.5.dp)
        }
      },
      bottomBar = {
        if (!useRail) {
          Column(modifier = Modifier.background(NavChromeBg).navigationBarsPadding()) {
            MalvinasSubtleDivider()
            Row(
              modifier = Modifier.fillMaxWidth().height(60.dp).padding(horizontal = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              mainTabs.forEach { tab ->
                val selected = currentRoute == tab.route
                val badgeCount =
                  when (tab.route) {
                    ROUTE_VPN -> vpnDueBadgeCount
                    ROUTE_RESELLERS -> resellerDueBadgeCount
                    else -> 0
                  }
                Column(
                  modifier =
                    Modifier.weight(1f)
                      .fillMaxHeight()
                      .clickable { navigateToTab(tab.route) }
                      .testTag("nav_tab_${tab.route}")
                      .onGloballyPositioned { coords ->
                        guideTargetBounds["guide_tab_${tab.route}"] = coords.boundsInRoot()
                      },
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.Center,
                ) {
                  Box(
                    modifier =
                      Modifier.width(52.dp)
                        .height(28.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) ArgSolContainerDark else Color.Transparent),
                    contentAlignment = Alignment.Center,
                  ) {
                    Icon(
                      imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                      contentDescription = tab.label,
                      tint =
                        if (selected) Color(0xFFFFEE99)
                        else DarkTextSecondary.copy(alpha = 0.9f),
                      modifier = Modifier.size(20.dp),
                    )
                    if (badgeCount > 0) {
                      Box(
                        modifier =
                          Modifier.align(Alignment.TopEnd)
                            .offset(x = (-6).dp, y = (-1).dp)
                            .size(15.dp)
                            .background(CoralBadgeRed, CircleShape),
                        contentAlignment = Alignment.Center,
                      ) {
                        Text(
                          text = if (badgeCount > 99) "99+" else "$badgeCount",
                          color = Color.White,
                          fontSize = 8.5.sp,
                          lineHeight = 9.sp,
                          fontWeight = FontWeight.Bold,
                          maxLines = 1,
                        )
                      }
                    }
                  }
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(
                    text = tab.label,
                    fontSize = 10.sp,
                    lineHeight = 12.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) DarkTextPrimary else DarkTextSecondary,
                    maxLines = 1,
                  )
                }
              }
            }
          }
        }
      },
      floatingActionButton = {
        if (useRail && currentRoute != ROUTE_SETTINGS) {
          ExtendedFloatingActionButton(
            onClick = {
              when (currentRoute) {
                ROUTE_OVERVIEW,
                ROUTE_FINANCIAL_SUMMARY -> {
                  editingTransaction = null
                  showTransactionSheet = true
                }
                ROUTE_VPN -> {
                  editingVpn = null
                  showVpnSheet = true
                }
                ROUTE_RESELLERS -> {
                  editingReseller = null
                  showResellerSheet = true
                }
              }
            },
            shape = RoundedCornerShape(50),
            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
            text = { Text(currentTab.fabLabel, fontWeight = FontWeight.Bold) },
            containerColor = ArgCelesteBright,
            contentColor = DarkTextOnCyan,
            modifier =
              Modifier.testTag("main_fab_${currentRoute}")
                .onGloballyPositioned { coords ->
                  guideTargetBounds[GuideTargetKeys.FAB_CREATE] = coords.boundsInRoot()
                },
          )
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (useRail) {
          NavigationRail(
            modifier = Modifier.fillMaxHeight(),
            containerColor = NavChromeBg,
          ) {
            val railColors =
              NavigationRailItemDefaults.colors(
                selectedIconColor = Color(0xFFFFEE99),
                selectedTextColor = DarkTextPrimary,
                indicatorColor = ArgSolContainerDark,
                unselectedIconColor = DarkTextSecondary.copy(alpha = 0.9f),
                unselectedTextColor = DarkTextSecondary,
              )
            mainTabs.forEach { tab ->
              val selected = currentRoute == tab.route
              NavigationRailItem(
                selected = selected,
                onClick = { navigateToTab(tab.route) },
                colors = railColors,
                icon = {
                  val badgeCount =
                    when (tab.route) {
                      ROUTE_VPN -> vpnDueBadgeCount
                      ROUTE_RESELLERS -> resellerDueBadgeCount
                      else -> 0
                    }
                  if (badgeCount > 0) {
                    BadgedBox(
                      badge = {
                        Badge(containerColor = CoralBadgeRed, contentColor = Color.White) {
                          Text("$badgeCount")
                        }
                      }
                    ) {
                      Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = tab.label,
                      )
                    }
                  } else {
                    Icon(
                      imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                      contentDescription = tab.label,
                    )
                  }
                },
                label = {
                  Text(
                    text = tab.label,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                  )
                },
                modifier =
                  Modifier.onGloballyPositioned { coords ->
                    guideTargetBounds["guide_tab_${tab.route}"] = coords.boundsInRoot()
                  },
              )
            }
          }
        }

        Column(
          modifier = Modifier.weight(1f).fillMaxHeight(),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          if (isAdmin && pendingAdminPins.isNotEmpty()) {
            val latestPin = pendingAdminPins.first()
            AdminPinLiveBanner(
              item = latestPin,
              extraCount = (pendingAdminPins.size - 1).coerceAtLeast(0),
              onCopyPin = {
                val clipboard =
                  context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("PIN Malvinas Pro", latestPin.pinCode))
                coroutineScope.launch {
                  snackbarHostState.showSnackbar(
                    "PIN ${AccessControlConfig.formatPinForDisplay(latestPin.pinCode)} copiado"
                  )
                }
              },
              onShareWhatsApp = {
                val formatted = AccessControlConfig.formatPinForDisplay(latestPin.pinCode)
                val brand = currentSettings.businessName.ifBlank { "Malvinas Pro Service" }
                val msg =
                  "🔐 Tu PIN de verificación para $brand (usuario @${latestPin.accountId}): *$formatted*"
                if (
                  !WhatsAppHelper.openWhatsApp(
                    context = context,
                    rawPhone = "",
                    message = msg,
                    defaultCountryCode = currentSettings.defaultCountryCode,
                  )
                ) {
                  coroutineScope.launch {
                    snackbarHostState.showSnackbar("No se pudo abrir WhatsApp en este dispositivo")
                  }
                }
              },
              onOpenPanel = { showUserAccessAdminDialog = true },
              onReject = {
                val cid = latestPin.challengeId.ifBlank { latestPin.id }
                coroutineScope.launch {
                  val res = accessControlRepo.rejectAdminPin(cid)
                  snackbarHostState.showSnackbar(
                    if (res.isSuccess) "Ingreso rechazado para @${latestPin.accountId}"
                    else res.exceptionOrNull()?.localizedMessage ?: "No se pudo rechazar el ingreso"
                  )
                }
              },
              modifier =
                Modifier.fillMaxWidth()
                  .widthIn(max = 720.dp)
                  .padding(horizontal = 12.dp, vertical = 4.dp),
            )
          }

          if (
            !showOnboardingGuide &&
            effectiveUpdate != null &&
            !effectiveUpdate.isMandatory &&
            dismissedUpdateKey == currentUpdatePromptKey
          ) {
            PendingUpdateBanner(
              update = effectiveUpdate,
              onUpdateNow = {
                if (!GitHubReleaseUpdater.openUpdateUrl(context, effectiveUpdate.downloadUrl)) {
                  viewModel.notifyMessage("No se pudo abrir el enlace de actualización")
                }
              },
              modifier =
                Modifier.fillMaxWidth()
                  .widthIn(max = 720.dp)
                  .padding(horizontal = 12.dp, vertical = 4.dp),
            )
          }

          if (currentRoute == ROUTE_OVERVIEW) {
            Column(
              modifier =
                Modifier.fillMaxWidth()
                  .widthIn(max = 720.dp)
                  .padding(horizontal = 12.dp, vertical = 4.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              MonthSelectorBar(
                monthKey = selectedMonthKey,
                onPreviousMonth = viewModel::previousMonth,
                onNextMonth = viewModel::nextMonth,
              )
            }
          }

          when (val state = dashboardUi) {
            UiState.Loading -> {
              Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
              ) {
                CircularProgressIndicator()
              }
            }
            is UiState.Error -> {
              Box(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = state.message,
                  style = MaterialTheme.typography.bodyLarge,
                  color = MaterialTheme.colorScheme.error,
                )
              }
            }
            is UiState.Success -> {
              Box(modifier = Modifier.weight(1f).widthIn(max = 720.dp)) {
                NavHost(
                  navController = navController,
                  startDestination = ROUTE_OVERVIEW,
                ) {
                  composable(ROUTE_OVERVIEW) {
                    OverviewScreen(
                      data = state.data,
                      onAddTransaction = {
                        editingTransaction = null
                        showTransactionSheet = true
                      },
                      onEditTransaction = { tx ->
                        editingTransaction = tx
                        showTransactionSheet = true
                      },
                      onDeleteTransaction = { tx -> deleteTarget = DeleteTarget.Transaction(tx) },
                      onOpenVpnTab = { navigateToTab(ROUTE_VPN) },
                      onOpenResellersTab = { navigateToTab(ROUTE_RESELLERS) },
                      onOpenFinancialSummary = { navigateToTab(ROUTE_FINANCIAL_SUMMARY) },
                      onOpenPaymentDetails = {
                        pendingPaymentDetailsTarget = PaymentDetailsTarget()
                      },
                      onOpenRecurringExpenses = { showRecurringExpensesDialog = true },
                      addButtonModifier =
                        Modifier.testTag("main_fab_$ROUTE_OVERVIEW")
                          .onGloballyPositioned { coords ->
                            guideTargetBounds[GuideTargetKeys.FAB_CREATE] = coords.boundsInRoot()
                          },
                    )
                  }
                  composable(ROUTE_FINANCIAL_SUMMARY) {
                    FinancialSummaryScreen(
                      data = state.data,
                      onAddTransaction = {
                        editingTransaction = null
                        showTransactionSheet = true
                      },
                      onExportPdf = launchPdfExport,
                      onExportCsv = launchCsvExport,
                      onSharePdf = sharePdfReport,
                      onOpenRecurringExpenses = { showRecurringExpensesDialog = true },
                      addButtonModifier =
                        Modifier.testTag("main_fab_$ROUTE_FINANCIAL_SUMMARY")
                          .onGloballyPositioned { coords ->
                            guideTargetBounds[GuideTargetKeys.FAB_CREATE] = coords.boundsInRoot()
                          },
                    )
                  }
                  composable(ROUTE_VPN) {
                    VpnScreen(
                      data = state.data,
                      hasNotificationPermission = hasNotificationPermission,
                      onAddVpn = {
                        editingVpn = null
                        showVpnSheet = true
                      },
                      onRequestNotificationPermission = requestNotificationPermission,
                      addButtonModifier =
                        Modifier.testTag("main_fab_$ROUTE_VPN")
                          .onGloballyPositioned { coords ->
                            guideTargetBounds[GuideTargetKeys.FAB_CREATE] = coords.boundsInRoot()
                          },
                      onTogglePaid = { vpn, paid ->
                        viewModel.toggleVpnPaid(
                          vpn = vpn,
                          isPaid = paid,
                          onReceiptReady = { receipt -> pendingReceipt = receipt },
                        )
                      },
                      onRenew30Days = { vpn ->
                        viewModel.renewVpn(
                          vpn = vpn,
                          recordIncome = state.data.settings.autoRecordIncomeOnPay,
                          onReceiptReady = { receipt -> pendingReceipt = receipt },
                        )
                      },
                      onSendWhatsApp = { vpn ->
                        val msg =
                          WhatsAppHelper.buildVpnReminderMessage(
                            vpn = vpn,
                            settings = state.data.settings,
                          )
                        if (
                          !WhatsAppHelper.openWhatsApp(
                            context = context,
                            rawPhone = vpn.clientPhone,
                            message = msg,
                            defaultCountryCode = state.data.settings.defaultCountryCode,
                          )
                        ) {
                          coroutineScope.launch {
                            snackbarHostState.showSnackbar("No se pudo abrir WhatsApp en este dispositivo")
                          }
                        }
                      },
                      onEditVpn = { vpn ->
                        editingVpn = vpn
                        showVpnSheet = true
                      },
                      onOpenPromiseEditor = { vpn -> promiseTargetVpn = vpn },
                      onClearPromise = { vpn ->
                        VpnNotificationManager.cancelPaymentPromiseReminder(context, vpn.id)
                        viewModel.savePaymentPromise(vpn, 0L, "")
                      },
                      onDeleteVpn = { vpn -> deleteTarget = DeleteTarget.Vpn(vpn) },
                      onOpenQuickCollection = { showQuickCollection = true },
                      onShowReceipt = { vpn -> pendingReceipt = viewModel.buildVpnReceipt(vpn) },
                      onSendPaymentInfo = { vpn ->
                        val detail =
                          listOfNotNull(
                            vpn.planName.takeIf { it.isNotBlank() },
                            vpn.vpnUsername.takeIf { it.isNotBlank() }?.let { "@$it" },
                          ).joinToString(" · ")
                        pendingPaymentDetailsTarget =
                          PaymentDetailsTarget(
                            recipientName = vpn.clientName,
                            recipientPhone = vpn.clientPhone,
                            serviceDetail = detail,
                            amount = vpn.amountToCharge,
                            userDetailsMessage =
                              WhatsAppHelper.buildVpnAccountDetailsMessage(
                                vpn = vpn,
                                settings = state.data.settings,
                              ),
                            userDetailsLabel =
                              if (vpn.vpnUsername.isNotBlank()) "Datos (@${vpn.vpnUsername})"
                              else "Datos del usuario",
                          )
                      },
                      onOpenHistory = { vpn -> historyTargetVpn = vpn },
                      onOpenGroupBroadcast = { showGroupBroadcastDialog = true },
                      onOpenReferrals = { showReferralsDialog = true },
                      onExportClientsCsv = {
                        val list = state.data.vpnAccounts
                        if (list.isEmpty()) {
                          viewModel.notifyMessage("No hay clientes cargados para exportar")
                        } else {
                          pendingClientsCsvExport = list
                          exportClientsCsvLauncher.launch(
                            ClientCsvHelper.suggestedClientsCsvFileName(state.data.activeProfile.shortLabel)
                          )
                        }
                      },
                      onImportClientsCsv = {
                        importClientsCsvLauncher.launch(
                          arrayOf(
                            "text/csv",
                            "text/comma-separated-values",
                            "text/plain",
                            "application/vnd.ms-excel",
                            "*/*",
                          )
                        )
                      },
                      onArchiveVpn = { vpn, archived ->
                        if (archived) {
                          VpnNotificationManager.cancelReminder(context, vpn.id)
                          VpnNotificationManager.cancelPaymentPromiseReminder(context, vpn.id)
                        }
                        viewModel.setVpnArchived(vpn, archived)
                      },
                      onBatchRenewVpns = { targets -> viewModel.batchRenewVpns(targets) },
                      onOpenBulkPriceUpdate = { ids ->
                        bulkPricePreselectedIds = ids
                        showBulkPriceDialog = true
                      },
                      onBatchUpdateSegment = { targets, segment, applyFee ->
                        viewModel.batchUpdateVpnSegment(targets, segment, applyFee)
                      },
                    )
                  }
                  composable(ROUTE_RESELLERS) {
                    ResellersScreen(
                      data = state.data,
                      onAddReseller = {
                        editingReseller = null
                        showResellerSheet = true
                      },
                      onAdjustCredits = viewModel::adjustResellerCredits,
                      addButtonModifier =
                        Modifier.testTag("main_fab_$ROUTE_RESELLERS")
                          .onGloballyPositioned { coords ->
                            guideTargetBounds[GuideTargetKeys.FAB_CREATE] = coords.boundsInRoot()
                          },
                      onRenew30Days = { reseller ->
                        viewModel.renewReseller30Days(
                          reseller = reseller,
                          recordIncome = state.data.settings.autoRecordIncomeOnPay,
                          onReceiptReady = { receipt -> pendingReceipt = receipt },
                        )
                      },
                      onSendWhatsApp = { reseller ->
                        val msg =
                          WhatsAppHelper.buildResellerSummaryMessage(
                            reseller = reseller,
                            settings = state.data.settings,
                          )
                        if (
                          !WhatsAppHelper.openWhatsApp(
                            context = context,
                            rawPhone = reseller.phone,
                            message = msg,
                            defaultCountryCode = state.data.settings.defaultCountryCode,
                          )
                        ) {
                          coroutineScope.launch {
                            snackbarHostState.showSnackbar("No se pudo abrir WhatsApp en este dispositivo")
                          }
                        }
                      },
                      onShowReceipt = { reseller ->
                        pendingReceipt = viewModel.buildResellerReceipt(reseller)
                      },
                      onSendPaymentInfo = { reseller ->
                        pendingPaymentDetailsTarget =
                          PaymentDetailsTarget(
                            recipientName = reseller.name,
                            recipientPhone = reseller.phone,
                            serviceDetail = "${reseller.creditsCount} crédito(s) revendedor",
                            amount = reseller.computedTotal,
                            userDetailsMessage =
                              WhatsAppHelper.buildResellerSummaryMessage(
                                reseller = reseller,
                                settings = state.data.settings,
                              ),
                            userDetailsLabel = "Resumen de créditos",
                          )
                      },
                      onEditReseller = { reseller ->
                        editingReseller = reseller
                        showResellerSheet = true
                      },
                      onDeleteReseller = { reseller -> deleteTarget = DeleteTarget.ResellerItem(reseller) },
                    )
                  }
                  composable(ROUTE_SETTINGS) {
                    val user = Firebase.auth.currentUser
                    SettingsScreen(
                      data = state.data,
                      userEmail = user?.email,
                      userName = user?.displayName,
                      hasNotificationPermission = hasNotificationPermission,
                      cloudSyncState = cloudSyncState,
                      versionInfo = installedVersionInfo,
                      updatesConfig = updatesConfig,
                      githubUpdateState = githubUpdateState,
                      effectiveUpdate = effectiveUpdate,
                      isSavingGitHubRepo = isSavingGitHubRepo,
                      isPublishingUpdate = isPublishingUpdate,
                      onSyncCloudNow = viewModel::syncWithGoogleCloudNow,
                      onExportCloudBackup = {
                        exportBackupLauncher.launch(CloudBackupHelper.suggestedBackupFileName())
                      },
                      onImportCloudBackup = {
                        importBackupLauncher.launch(
                          arrayOf("application/json", "text/plain", "*/*")
                        )
                      },
                      onSaveGitHubRepo = { rawRepo ->
                        coroutineScope.launch {
                          isSavingGitHubRepo = true
                          val result = accessControlRepo.saveGitHubUpdateRepo(rawRepo)
                          isSavingGitHubRepo = false
                          result.onSuccess {
                            val normalized = GitHubReleaseUpdater.normalizeRepoSlug(rawRepo).orEmpty()
                            if (normalized.isBlank()) {
                              githubUpdateState = GitHubUpdateUiState.Idle
                              viewModel.notifyMessage("Repositorio de GitHub desvinculado")
                            } else {
                              viewModel.notifyMessage("Repositorio GitHub guardado: $normalized")
                              githubUpdateState = GitHubUpdateUiState.Checking
                              lastGitHubCheckMillis = System.currentTimeMillis()
                              githubUpdateState =
                                GitHubReleaseUpdater.checkLatestRelease(
                                  repoSlug = normalized,
                                  installedVersionName = installedVersionInfo.versionName,
                                )
                            }
                          }.onFailure { err ->
                            viewModel.notifyMessage(
                              err.localizedMessage ?: "No se pudo guardar el repositorio de GitHub"
                            )
                          }
                        }
                      },
                      onPublishUpdate = { version, versionCode, title, notes, url, isMandatory ->
                        coroutineScope.launch {
                          isPublishingUpdate = true
                          val result =
                            accessControlRepo.publishAppUpdate(
                              githubRepo = githubRepo,
                              version = version,
                              versionCode = versionCode,
                              title = title,
                              notes = notes,
                              downloadUrl = url,
                              isMandatory = isMandatory,
                            )
                          isPublishingUpdate = false
                          result.onSuccess {
                            persistDismissedUpdateKey(null)
                            viewModel.notifyMessage(
                              "Actualización publicada: todos los usuarios verán el aviso para actualizar"
                            )
                          }.onFailure { err ->
                            viewModel.notifyMessage(
                              err.localizedMessage ?: "No se pudo publicar la actualización"
                            )
                          }
                        }
                      },
                      onClearPublishedUpdate = {
                        coroutineScope.launch {
                          isPublishingUpdate = true
                          val result = accessControlRepo.clearPublishedAppUpdate(githubRepo)
                          isPublishingUpdate = false
                          result.onSuccess {
                            viewModel.notifyMessage("Aviso de actualización retirado")
                          }.onFailure { err ->
                            viewModel.notifyMessage(
                              err.localizedMessage ?: "No se pudo retirar el aviso"
                            )
                          }
                        }
                      },
                      onCheckGitHubUpdates = {
                        coroutineScope.launch {
                          if (GitHubReleaseUpdater.normalizeRepoSlug(githubRepo) == null) {
                            githubUpdateState = GitHubUpdateUiState.RepoNotConfigured
                          } else {
                            githubUpdateState = GitHubUpdateUiState.Checking
                            lastGitHubCheckMillis = System.currentTimeMillis()
                            githubUpdateState =
                              GitHubReleaseUpdater.checkLatestRelease(
                                repoSlug = githubRepo,
                                installedVersionName = installedVersionInfo.versionName,
                              )
                          }
                        }
                      },
                      onOpenUpdateDownload = { updateUrl ->
                        if (!GitHubReleaseUpdater.openUpdateUrl(context, updateUrl)) {
                          viewModel.notifyMessage("No se pudo abrir el enlace de actualización")
                        }
                      },
                      onOpenGitHubReleases = {
                        if (!GitHubReleaseUpdater.openReleasesPage(context, githubRepo)) {
                          viewModel.notifyMessage("No se pudo abrir GitHub Releases en el navegador")
                        }
                      },
                      onSaveSettings = viewModel::saveSettings,
                      onTestWhatsAppMessage = { previewMessage, countryCode ->
                        if (
                          !WhatsAppHelper.openWhatsApp(
                            context = context,
                            rawPhone = "",
                            message = previewMessage,
                            defaultCountryCode = countryCode,
                          )
                        ) {
                          coroutineScope.launch {
                            snackbarHostState.showSnackbar("No se pudo abrir WhatsApp en este dispositivo")
                          }
                        }
                      },
                      onRequestNotificationPermission = requestNotificationPermission,
                      onSendTestNotification = { draftSettings ->
                        VpnNotificationManager.sendTestNotification(context, draftSettings)
                      },
                      onSignOut = {
                        VpnNotificationManager.clearAllReminders(context)
                        signOut(
                          credentialManager = credentialManager,
                          scope = coroutineScope,
                          context = context,
                        )
                      },
                      isAdmin = isAdmin,
                      onOpenUserAccessManager = { showUserAccessAdminDialog = true },
                      onOpenServicePlansManager = {
                        plansManagerInitialTarget = ServicePlan.TARGET_CLIENT
                        showPlansManager = true
                      },
                      onOpenOnboardingGuide = {
                        onboardingStepIndex = 0
                        showOnboardingGuide = true
                      },
                      onNotifyMessage = viewModel::notifyMessage,
                    )
                  }
                }
              }
            }
          }
        }
      }
    }

    if (showOnboardingGuide && isDashboardReady) {
      AppOnboardingGuideOverlay(
        steps = guideSteps,
        currentStepIndex = onboardingStepIndex,
        targetBounds = guideTargetBounds,
        userEmail = currentAuthEmail,
        onPrevious = {
          if (onboardingStepIndex > 0) {
            onboardingStepIndex--
          }
        },
        onAcceptNext = {
          if (onboardingStepIndex < guideSteps.lastIndex) {
            onboardingStepIndex++
          } else {
            OnboardingGuideStore.markGuideCompleted(context, currentUserId, currentAuthEmail)
            showOnboardingGuide = false
            navigateToTab(ROUTE_OVERVIEW)
          }
        },
        onSkip = {
          OnboardingGuideStore.markGuideCompleted(context, currentUserId, currentAuthEmail)
          showOnboardingGuide = false
          navigateToTab(ROUTE_OVERVIEW)
        },
      )
    }
  }

  if (showTransactionSheet) {
    TransactionEditorSheet(
      existing = editingTransaction,
      defaultProfile = activeProfile,
      onSave = { profile, type, title, category, amount, dateMillis, notes ->
        viewModel.saveTransaction(
          existing = editingTransaction,
          profile = profile,
          type = type,
          title = title,
          category = category,
          amount = amount,
          dateMillis = dateMillis,
          notes = notes,
        )
        showTransactionSheet = false
      },
      onDismiss = { showTransactionSheet = false },
    )
  }

  val currentServicePlans = (dashboardUi as? UiState.Success)?.data?.servicePlans.orEmpty()

  if (showVpnSheet) {
    VpnEditorSheet(
      existing = editingVpn,
      defaultProfile = activeProfile,
      savedPlans = currentServicePlans,
      existingClients = allVpns,
      onManagePlans = {
        plansManagerInitialTarget = ServicePlan.TARGET_CLIENT
        showPlansManager = true
      },
      onSave = { profile, name, phone, username, plan, amount, expMillis, isPaid, notify, promiseMillis, promiseNote, statusTag, referredBy, notes, clientSegment ->
        if ((notify || promiseMillis > 0L) && !hasNotificationPermission) {
          requestNotificationPermission()
        }
        viewModel.saveVpnAccount(
          existing = editingVpn,
          profile = profile,
          clientName = name,
          clientPhone = phone,
          vpnUsername = username,
          planName = plan,
          amountToCharge = amount,
          expirationMillis = expMillis,
          isPaid = isPaid,
          notifyOneDayBefore = notify,
          paymentPromiseMillis = promiseMillis,
          paymentPromiseNote = promiseNote,
          statusTag = statusTag,
          referredBy = referredBy,
          notes = notes,
          clientSegment = clientSegment,
        )
        showVpnSheet = false
      },
      onDismiss = { showVpnSheet = false },
    )
  }

  promiseTargetVpn?.let { targetVpn ->
    PaymentPromiseSheet(
      vpn = targetVpn,
      reminderHour = currentSettings.reminderHour.toInt().coerceIn(0, 23),
      onSavePromise = { promiseMillis, promiseNote ->
        if (!hasNotificationPermission) {
          requestNotificationPermission()
        }
        viewModel.savePaymentPromise(targetVpn, promiseMillis, promiseNote)
        promiseTargetVpn = null
      },
      onClearPromise = {
        VpnNotificationManager.cancelPaymentPromiseReminder(context, targetVpn.id)
        viewModel.savePaymentPromise(targetVpn, 0L, "")
        promiseTargetVpn = null
      },
      onDismiss = { promiseTargetVpn = null },
    )
  }

  historyTargetVpn?.let { targetVpn ->
    val allTransactions = (dashboardUi as? UiState.Success)?.data?.allTransactions.orEmpty()
    ClientPaymentHistoryDialog(
      vpn = targetVpn,
      allTransactions = allTransactions,
      onOpenReceipt = { tx ->
        historyTargetVpn = null
        pendingReceipt = viewModel.buildHistoricalVpnReceipt(targetVpn, tx)
      },
      onDismiss = { historyTargetVpn = null },
    )
  }

  if (showGroupBroadcastDialog) {
    val activeData = (dashboardUi as? UiState.Success)?.data
    GroupBroadcastDialog(
      accounts = activeData?.vpnAccounts.orEmpty(),
      settings = currentSettings,
      selectedMonthKey = activeData?.selectedMonthKey ?: Formatters.currentMonthKey(),
      onShareToWhatsApp = { message ->
        if (!WhatsAppHelper.shareToWhatsAppGroup(context, message)) {
          viewModel.notifyMessage("No se pudo abrir WhatsApp para compartir al grupo")
        }
      },
      onCopyMessage = { message ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("Mensaje para el grupo", message))
        viewModel.notifyMessage("Mensaje copiado listo para pegar en tu grupo")
      },
      onDismiss = { showGroupBroadcastDialog = false },
    )
  }

  if (showReferralsDialog) {
    val activeData = (dashboardUi as? UiState.Success)?.data
    ReferralsRankingDialog(
      accounts = activeData?.vpnAccounts.orEmpty(),
      onGrantBonusDays = { referrer, bonusDays, totalReferred ->
        viewModel.grantReferralBonusDays(
          vpn = referrer,
          bonusDays = bonusDays,
          onGranted = { newExpirationMillis ->
            pendingReferralThanks =
              ReferralRewardThanks(
                referrer = referrer,
                bonusDays = bonusDays,
                newExpirationMillis = newExpirationMillis,
                totalReferred = totalReferred,
              )
          },
        )
      },
      onSendRewardWhatsApp = { referrer, totalReferred ->
        val msg =
          ReferralHelper.buildReferralRewardMessage(
            referrerName = referrer.clientName,
            bonusDays = 0,
            newExpirationMillis = referrer.expirationMillis,
            totalReferred = totalReferred,
            settings = currentSettings,
          )
        if (
          !WhatsAppHelper.openWhatsApp(
            context = context,
            rawPhone = referrer.clientPhone,
            message = msg,
            defaultCountryCode = currentSettings.defaultCountryCode,
          )
        ) {
          coroutineScope.launch {
            snackbarHostState.showSnackbar("No se pudo abrir WhatsApp en este dispositivo")
          }
        }
      },
      onDismiss = { showReferralsDialog = false },
    )
  }

  pendingReferralThanks?.let { reward ->
    AlertDialog(
      onDismissRequest = { pendingReferralThanks = null },
      containerColor = ArgNightSurface,
      shape = RoundedCornerShape(22.dp),
      title = { Text("Premio acreditado (+${reward.bonusDays}d)", color = DarkTextPrimary, fontWeight = FontWeight.Bold) },
      text = {
        Text(
          "Se sumaron +${reward.bonusDays} días gratis a ${reward.referrer.clientName}. Nuevo vencimiento: ${Formatters.formatDate(reward.newExpirationMillis)}.\n\n¿Querés avisarle por WhatsApp?"
        )
      },
      confirmButton = {
        Button(
          onClick = {
            val msg =
              ReferralHelper.buildReferralRewardMessage(
                referrerName = reward.referrer.clientName,
                bonusDays = reward.bonusDays,
                newExpirationMillis = reward.newExpirationMillis,
                totalReferred = reward.totalReferred,
                settings = currentSettings,
              )
            pendingReferralThanks = null
            if (
              !WhatsAppHelper.openWhatsApp(
                context = context,
                rawPhone = reward.referrer.clientPhone,
                message = msg,
                defaultCountryCode = currentSettings.defaultCountryCode,
              )
            ) {
              coroutineScope.launch {
                snackbarHostState.showSnackbar("No se pudo abrir WhatsApp en este dispositivo")
              }
            }
          },
          modifier = Modifier.testTag("referral_send_reward_whatsapp_confirm"),
        ) {
          Text("Enviar por WhatsApp")
        }
      },
      dismissButton = {
        TextButton(onClick = { pendingReferralThanks = null }) {
          Text("Ahora no")
        }
      },
    )
  }

  pendingClientsCsvImport?.let { preview ->
    AlertDialog(
      onDismissRequest = { pendingClientsCsvImport = null },
      containerColor = ArgNightSurface,
      shape = RoundedCornerShape(22.dp),
      title = { Text("Importar clientes desde CSV", color = DarkTextPrimary, fontWeight = FontWeight.Bold) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text =
              "Se detectaron ${preview.accounts.size} cliente(s) listo(s) para importar a tu listado de clientes." +
                if (preview.skippedRows > 0) {
                  " (${preview.skippedRows} fila(s) incompleta(s) omitida(s))."
                } else {
                  ""
                },
            style = MaterialTheme.typography.bodyMedium,
          )
          val sampleNames = preview.accounts.take(5).joinToString("\n") { acc ->
            val userPart = if (acc.vpnUsername.isNotBlank()) " (@${acc.vpnUsername})" else ""
            val tagPart = if (acc.statusTag.isNotBlank()) " · #${acc.statusTag}" else ""
            "• ${acc.clientName}$userPart · ${Formatters.formatCurrency(acc.amountToCharge)}$tagPart"
          }
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(10.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = sampleNames,
                style = MaterialTheme.typography.bodySmall,
              )
              if (preview.accounts.size > 5) {
                Text(
                  text = "...y ${preview.accounts.size - 5} cliente(s) más.",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
          Text(
            text = "Los usuarios duplicados ya cargados se omitirán automáticamente.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            val toImport = preview.accounts
            pendingClientsCsvImport = null
            viewModel.importVpnAccountsCsv(toImport)
          },
          modifier = Modifier.testTag("confirm_csv_import_button"),
        ) {
          Text("Importar (${preview.accounts.size})")
        }
      },
      dismissButton = {
        TextButton(onClick = { pendingClientsCsvImport = null }) {
          Text("Cancelar")
        }
      },
    )
  }

  if (showResellerSheet) {
    ResellerEditorSheet(
      existing = editingReseller,
      defaultProfile = activeProfile,
      savedPlans = currentServicePlans,
      onManagePlans = {
        plansManagerInitialTarget = ServicePlan.TARGET_RESELLER
        showPlansManager = true
      },
      onSave = { profile, name, phone, creditsCount, pricePerCredit, expirationMillis, notes ->
        viewModel.saveReseller(
          existing = editingReseller,
          profile = profile,
          name = name,
          phone = phone,
          creditsCount = creditsCount,
          pricePerCredit = pricePerCredit,
          expirationMillis = expirationMillis,
          notes = notes,
        )
        showResellerSheet = false
      },
      onDismiss = { showResellerSheet = false },
    )
  }

  if (showPlansManager) {
    ServicePlansManagerDialog(
      plans = currentServicePlans,
      initialTargetType = plansManagerInitialTarget,
      onSavePlan = viewModel::saveServicePlan,
      onDeletePlan = viewModel::deleteServicePlan,
      onDismiss = { showPlansManager = false },
    )
  }

  if (showQuickCollection) {
    val activeVpns = (dashboardUi as? UiState.Success)?.data?.vpnAccounts.orEmpty()
    QuickCollectionDialog(
      vpnAccounts = activeVpns,
      settings = currentSettings,
      onSendWhatsApp = { vpn ->
        val msg =
          WhatsAppHelper.buildVpnReminderMessage(
            vpn = vpn,
            settings = currentSettings,
          )
        if (
          !WhatsAppHelper.openWhatsApp(
            context = context,
            rawPhone = vpn.clientPhone,
            message = msg,
            defaultCountryCode = currentSettings.defaultCountryCode,
          )
        ) {
          coroutineScope.launch {
            snackbarHostState.showSnackbar("No se pudo abrir WhatsApp en este dispositivo")
          }
        }
      },
      onSendPaymentInfo = { vpn ->
        val detail =
          listOfNotNull(
            vpn.planName.takeIf { it.isNotBlank() },
            vpn.vpnUsername.takeIf { it.isNotBlank() }?.let { "@$it" },
          ).joinToString(" · ")
        pendingPaymentDetailsTarget =
          PaymentDetailsTarget(
            recipientName = vpn.clientName,
            recipientPhone = vpn.clientPhone,
            serviceDetail = detail,
            amount = vpn.amountToCharge,
            userDetailsMessage =
              WhatsAppHelper.buildVpnAccountDetailsMessage(
                vpn = vpn,
                settings = currentSettings,
              ),
            userDetailsLabel =
              if (vpn.vpnUsername.isNotBlank()) "Datos (@${vpn.vpnUsername})"
              else "Datos del usuario",
          )
      },
      onCollectAndRenew = { vpn ->
        viewModel.renewVpn(
          vpn = vpn,
          recordIncome = currentSettings.autoRecordIncomeOnPay,
          onReceiptReady = { receipt -> pendingReceipt = receipt },
        )
      },
      onDismiss = { showQuickCollection = false },
    )
  }

  pendingPaymentDetailsTarget?.let { target ->
    PaymentDetailsDialog(
      target = target,
      settings = currentSettings,
      onSendWhatsApp = { phone, messageText ->
        val opened =
          WhatsAppHelper.openWhatsApp(
            context = context,
            rawPhone = phone,
            message = messageText,
            defaultCountryCode = currentSettings.defaultCountryCode,
          )
        if (!opened) {
          coroutineScope.launch {
            snackbarHostState.showSnackbar("No se pudo abrir WhatsApp en este dispositivo")
          }
        }
      },
      onCopyText = { label, text ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
        viewModel.notifyMessage("$label copiado al portapapeles")
      },
      onOpenSettings = { navigateToTab(ROUTE_SETTINGS) },
      onDismiss = { pendingPaymentDetailsTarget = null },
    )
  }

  pendingReceipt?.let { receipt ->
    PaymentReceiptDialog(
      receipt = receipt,
      settings = currentSettings,
      onSendWhatsApp = { messageText ->
        val opened =
          WhatsAppHelper.openWhatsApp(
            context = context,
            rawPhone = receipt.recipientPhone,
            message = messageText,
            defaultCountryCode = currentSettings.defaultCountryCode,
          )
        if (!opened) {
          coroutineScope.launch {
            snackbarHostState.showSnackbar("No se pudo abrir WhatsApp en este dispositivo")
          }
        }
      },
      onCopyReceipt = { messageText ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Comprobante de pago", messageText))
        viewModel.notifyMessage("Comprobante copiado al portapapeles")
      },
      onDismiss = { pendingReceipt = null },
    )
  }

  if (showAccountDialog) {
    val user = Firebase.auth.currentUser
    AccountAndNotificationDialog(
      userEmail = user?.email,
      userName = user?.displayName,
      hasNotificationPermission = hasNotificationPermission,
      reminderHour = currentSettings.reminderHour.toInt().coerceIn(0, 23),
      isAdmin = isAdmin,
      onOpenUserAccessManager = {
        showAccountDialog = false
        showUserAccessAdminDialog = true
      },
      onRequestNotificationPermission = requestNotificationPermission,
      onSendTestNotification = {
        VpnNotificationManager.sendTestNotification(context, currentSettings)
        showAccountDialog = false
      },
      onOpenSettings = {
        showAccountDialog = false
        navigateToTab(ROUTE_SETTINGS)
      },
      onSignOut = {
        showAccountDialog = false
        VpnNotificationManager.clearAllReminders(context)
        signOut(
          credentialManager = credentialManager,
          scope = coroutineScope,
          context = context,
        )
      },
      onDismiss = { showAccountDialog = false },
    )
  }

  if (isAdmin && showUserAccessAdminDialog) {
    UserAccessAdminDialog(
      settings = currentSettings,
      onOpenSettings = {
        showUserAccessAdminDialog = false
        navigateToTab(ROUTE_SETTINGS)
      },
      onDismiss = { showUserAccessAdminDialog = false },
    )
  }

  if (showBulkPriceDialog) {
    BulkPriceUpdateDialog(
      allAccounts = allVpns,
      preselectedIds = bulkPricePreselectedIds,
      onApply = { targets, fixedAmount, percentDelta ->
        viewModel.batchUpdateVpnPrices(targets, fixedAmount, percentDelta)
        showBulkPriceDialog = false
      },
      onDismiss = { showBulkPriceDialog = false },
    )
  }

  if (showRecurringExpensesDialog) {
    val activeData = (dashboardUi as? UiState.Success)?.data
    RecurringExpensesDialog(
      expenses = activeData?.recurringExpenses.orEmpty(),
      selectedMonthKey = selectedMonthKey,
      onSaveExpense = viewModel::saveRecurringExpense,
      onToggleActive = viewModel::toggleRecurringExpenseActive,
      onDeleteExpense = viewModel::deleteRecurringExpense,
      onApplyPendingForMonth = { viewModel.applyPendingRecurringExpenses(selectedMonthKey) },
      onDismiss = { showRecurringExpensesDialog = false },
    )
  }

  deleteTarget?.let { target ->
    val targetLabel =
      when (target) {
        is DeleteTarget.Transaction -> "el movimiento \"${target.item.title}\""
        is DeleteTarget.Vpn -> "al cliente \"${target.item.clientName}\""
        is DeleteTarget.ResellerItem -> "al revendedor \"${target.item.name}\""
      }
    AlertDialog(
      onDismissRequest = { deleteTarget = null },
      containerColor = ArgNightSurface,
      shape = RoundedCornerShape(22.dp),
      title = { Text("Confirmar eliminación", color = DarkTextPrimary, fontWeight = FontWeight.Bold) },
      text = { Text("¿Seguro que querés eliminar $targetLabel?", color = DarkTextSecondary) },
      confirmButton = {
        TextButton(
          onClick = {
            when (target) {
              is DeleteTarget.Transaction -> viewModel.deleteTransaction(target.item.id)
              is DeleteTarget.Vpn -> {
                VpnNotificationManager.cancelReminder(context, target.item.id)
                VpnNotificationManager.cancelPaymentPromiseReminder(context, target.item.id)
                viewModel.deleteVpnAccount(target.item.id)
              }
              is DeleteTarget.ResellerItem -> {
                VpnNotificationManager.cancelResellerReminder(context, target.item.id)
                viewModel.deleteReseller(target.item.id)
              }
            }
            deleteTarget = null
          }
        ) {
          Text("Eliminar", color = CoralExpense, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { deleteTarget = null }) {
          Text("Cancelar", color = ArgCelesteBright)
        }
      },
    )
  }

  if (
    !showOnboardingGuide &&
    effectiveUpdate != null &&
    (effectiveUpdate.isMandatory || dismissedUpdateKey != currentUpdatePromptKey)
  ) {
    AppUpdatePromptDialog(
      update = effectiveUpdate,
      installedVersion = installedVersionInfo,
      onUpdateNow = {
        if (!effectiveUpdate.isMandatory) {
          persistDismissedUpdateKey(currentUpdatePromptKey)
        }
        if (!GitHubReleaseUpdater.openUpdateUrl(context, effectiveUpdate.downloadUrl)) {
          viewModel.notifyMessage("No se pudo abrir la descarga de actualización")
        }
      },
      onLater = {
        if (!effectiveUpdate.isMandatory) {
          persistDismissedUpdateKey(currentUpdatePromptKey)
        }
      },
      canRetireAdminNotice = isAdmin && updatesConfig.publishedActive,
      onRetireAdminNotice = {
        coroutineScope.launch {
          isPublishingUpdate = true
          val result = accessControlRepo.clearPublishedAppUpdate(githubRepo)
          isPublishingUpdate = false
          result.onSuccess {
            persistDismissedUpdateKey(null)
            viewModel.notifyMessage("Aviso de actualización retirado")
          }.onFailure { err ->
            viewModel.notifyMessage(
              err.localizedMessage ?: "No se pudo retirar el aviso"
            )
          }
        }
      },
    )
  }
}

@Composable
private fun AdminPinLiveBanner(
  item: AdminPinInboxItem,
  extraCount: Int,
  onCopyPin: () -> Unit,
  onShareWhatsApp: () -> Unit,
  onOpenPanel: () -> Unit,
  onReject: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val formattedPin = AccessControlConfig.formatPinForDisplay(item.pinCode)
  Card(
    modifier = modifier.testTag("admin_live_pin_banner"),
    shape = MaterialTheme.shapes.large,
    colors =
      CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f)
      ),
    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary),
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
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.Pin,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.size(20.dp),
          )
          Column {
            Text(
              text =
                if (extraCount > 0) "PIN de acceso (+$extraCount más)"
                else "PIN aleatorio de acceso",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Text(
              text = "${item.displayName} (@${item.accountId})",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
            )
            if (item.deviceInfo.isNotBlank()) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.Smartphone,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f),
                  modifier = Modifier.size(13.dp),
                )
                Text(
                  text = item.deviceInfo,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                )
              }
            }
          }
        }
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = MaterialTheme.colorScheme.primary,
        ) {
          Text(
            text = formattedPin,
            style = MaterialTheme.typography.titleLarge,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 2.sp,
            color = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Button(
          onClick = onShareWhatsApp,
          modifier = Modifier.weight(1f).testTag("live_banner_pin_whatsapp"),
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
          Text("Pasar PIN")
        }
        OutlinedButton(
          onClick = onCopyPin,
          modifier = Modifier.weight(1f).testTag("live_banner_pin_copy"),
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
        TextButton(
          onClick = onOpenPanel,
          modifier = Modifier.testTag("live_banner_open_panel"),
        ) {
          Text("Ver")
        }
        IconButton(
          onClick = onReject,
          modifier = Modifier.testTag("live_banner_reject_pin"),
        ) {
          Icon(
            imageVector = Icons.Filled.Close,
            contentDescription = "Rechazar solicitud de PIN",
            tint = MaterialTheme.colorScheme.error,
          )
        }
      }
    }
  }
}
