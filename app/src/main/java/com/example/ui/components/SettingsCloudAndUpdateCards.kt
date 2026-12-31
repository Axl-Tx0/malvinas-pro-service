package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.ArgCelesteBright
import com.example.ui.theme.ArgCelesteContainerDark
import com.example.ui.theme.ArgNightBorder
import com.example.ui.theme.ArgNightSurface
import com.example.ui.theme.ArgNightSurfaceVariant
import com.example.ui.theme.ArgSolBorder
import com.example.ui.theme.ArgSolContainerDark
import com.example.ui.theme.CoralContainerDark
import com.example.ui.theme.CoralExpense
import com.example.ui.theme.DarkTextOnCyan
import com.example.ui.theme.DarkTextPrimary
import com.example.ui.theme.DarkTextSecondary
import com.example.ui.theme.EmeraldBadgeFill
import com.example.ui.theme.EmeraldContainerDark
import com.example.ui.theme.EmeraldIncome
import com.example.ui.viewmodel.CloudSyncUiState
import com.example.util.AccessControlConfig
import com.example.util.EffectiveAppUpdate
import com.example.util.Formatters
import com.example.util.GitHubReleaseUpdater
import com.example.util.GitHubUpdateUiState
import com.example.util.InstalledAppVersionInfo
import com.example.util.RemoteUpdatesConfig
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CloudSyncAndBackupCard(
  userEmail: String?,
  userName: String?,
  cloudSyncState: CloudSyncUiState,
  transactionsCount: Int,
  vpnAccountsCount: Int,
  resellersCount: Int,
  onSyncNow: () -> Unit,
  onExportBackup: () -> Unit,
  onImportBackup: () -> Unit,
  onSignOut: () -> Unit,
  isAdmin: Boolean = false,
  modifier: Modifier = Modifier,
) {
  MalvinasCard(
    modifier = modifier,
    contentPadding = PaddingValues(16.dp),
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        MalvinasSectionIconBadge(
          icon = Icons.Filled.CloudDone,
          tint = EmeraldIncome,
          containerColor = EmeraldContainerDark,
          size = 42.dp,
          iconSize = 22.dp,
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Nube de Google",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = DarkTextPrimary,
          )
          Text(
            text = "Todos tus ingresos, gastos, clientes, revendedores y plantillas se guardan en tiempo real.",
            style = MaterialTheme.typography.bodySmall,
            color = DarkTextSecondary,
          )
        }
      }

      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF042230),
        border = BorderStroke(1.dp, ArgNightBorder),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = userName?.takeIf { it.isNotBlank() } ?: "Cuenta de Google conectada",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = DarkTextPrimary,
              modifier = Modifier.weight(1f, fill = false),
            )
            if (isAdmin || AccessControlConfig.isAdminEmail(userEmail)) {
              MalvinasRoleBadge(text = AccessControlConfig.ADMIN_ROLE_LABEL)
            }
          }
          if (!userEmail.isNullOrBlank()) {
            Text(
              text = userEmail,
              style = MaterialTheme.typography.bodyMedium,
              color = DarkTextSecondary,
            )
          }
          Text(
            text = "$transactionsCount movimientos · $vpnAccountsCount clientes · $resellersCount revendedores",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = ArgCelesteBright,
          )
          cloudSyncState.lastReport?.let { report ->
            Text(
              text = "Última verificación en servidor: ${formatDateTime(report.syncedAtMillis)} (${report.totalRecords} docs)",
              style = MaterialTheme.typography.bodySmall,
              color = EmeraldIncome,
            )
          }
          cloudSyncState.lastError?.let { errorMsg ->
            Text(
              text = errorMsg,
              style = MaterialTheme.typography.bodySmall,
              color = CoralExpense,
            )
          }
        }
      }

      Button(
        onClick = onSyncNow,
        enabled = !cloudSyncState.isSyncing,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("sync_cloud_now_button"),
        shape = MalvinasStyles.PillShape,
        colors =
          ButtonDefaults.buttonColors(
            containerColor = ArgCelesteBright,
            contentColor = DarkTextOnCyan,
            disabledContainerColor = ArgCelesteBright.copy(alpha = 0.4f),
            disabledContentColor = DarkTextOnCyan.copy(alpha = 0.7f),
          ),
      ) {
        if (cloudSyncState.isSyncing) {
          CircularProgressIndicator(
            modifier = Modifier.size(18.dp),
            strokeWidth = 2.dp,
            color = DarkTextOnCyan,
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text("Sincronizando con Google...", fontWeight = FontWeight.Bold)
        } else {
          Icon(
            imageVector = Icons.Filled.Sync,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text("Sincronizar ahora", fontWeight = FontWeight.Bold)
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        MalvinasGoldButton(
          text = "Copia en Drive",
          leadingIcon = Icons.Filled.CloudUpload,
          onClick = onExportBackup,
          enabled = !cloudSyncState.isSyncing,
          shape = MalvinasStyles.PillShape,
          modifier = Modifier.weight(1f).testTag("export_cloud_backup_button"),
        )

        MalvinasOutlinedCyanButton(
          text = "Restaurar",
          leadingIcon = Icons.Filled.Restore,
          onClick = onImportBackup,
          enabled = !cloudSyncState.isSyncing,
          modifier = Modifier.weight(1f).testTag("import_cloud_backup_button"),
        )
      }

      MalvinasSubtleDivider()

      MalvinasDangerOutlinedButton(
        text = "Cambiar cuenta de Google / Cerrar sesión",
        leadingIcon = Icons.AutoMirrored.Filled.Logout,
        onClick = onSignOut,
        modifier = Modifier.fillMaxWidth().testTag("settings_sign_out_button"),
      )
    }
  }
}

@Composable
fun AppUpdateSectionCard(
  versionInfo: InstalledAppVersionInfo,
  updatesConfig: RemoteUpdatesConfig,
  githubUpdateState: GitHubUpdateUiState,
  effectiveUpdate: EffectiveAppUpdate?,
  isAdmin: Boolean,
  isSavingRepo: Boolean,
  isPublishingUpdate: Boolean,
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
  modifier: Modifier = Modifier,
) {
  val githubRepo = updatesConfig.githubRepo
  var repoInput by remember(githubRepo) { mutableStateOf(githubRepo) }
  val hasValidRepo = GitHubReleaseUpdater.normalizeRepoSlug(githubRepo) != null
  val githubAvailableRelease = (githubUpdateState as? GitHubUpdateUiState.UpdateAvailable)?.release

  var publishVersion by
    remember(updatesConfig.publishedVersion) {
      mutableStateOf(
        updatesConfig.publishedVersion.ifBlank {
          githubAvailableRelease?.tagName ?: "v${versionInfo.versionName}"
        }
      )
    }
  var publishCodeText by
    remember(updatesConfig.publishedVersionCode) {
      mutableStateOf(
        if (updatesConfig.publishedVersionCode > 0L) updatesConfig.publishedVersionCode.toString()
        else ""
      )
    }
  var publishTitle by
    remember(updatesConfig.publishedTitle) { mutableStateOf(updatesConfig.publishedTitle) }
  var publishNotes by
    remember(updatesConfig.publishedNotes) { mutableStateOf(updatesConfig.publishedNotes) }
  var publishUrl by
    remember(updatesConfig.publishedUrl) { mutableStateOf(updatesConfig.publishedUrl) }
  var publishMandatory by
    remember(updatesConfig.isMandatory) { mutableStateOf(updatesConfig.isMandatory) }

  MalvinasCard(
    modifier = modifier,
    contentPadding = PaddingValues(16.dp),
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        MalvinasSectionIconBadge(
          icon = Icons.Filled.SystemUpdate,
          tint = ArgCelesteBright,
          containerColor = Color(0xFF063A59),
          size = 40.dp,
          iconSize = 22.dp,
        )
        Column(modifier = Modifier.weight(1f)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = "Actualizaciones de la app",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = DarkTextPrimary,
              modifier = Modifier.weight(1f, fill = false),
            )
            if (effectiveUpdate == null && githubUpdateState is GitHubUpdateUiState.UpToDate) {
              Surface(
                shape = RoundedCornerShape(50),
                color = EmeraldBadgeFill,
                border = BorderStroke(1.dp, EmeraldIncome.copy(alpha = 0.65f)),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(13.dp),
                  )
                  Text(
                    text = "Al día",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                  )
                }
              }
            }
          }
          Text(
            text =
              "Versión instalada v${versionInfo.versionName} (Compilación ${versionInfo.versionCode})",
            style = MaterialTheme.typography.bodySmall,
            color = DarkTextSecondary,
          )
        }
      }

      if (versionInfo.lastUpdatedMillis > 0L) {
        Text(
          text = "Última instalación: ${Formatters.formatDate(versionInfo.lastUpdatedMillis)}",
          style = MaterialTheme.typography.labelMedium,
          color = DarkTextSecondary,
        )
      }

      if (hasValidRepo) {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(10.dp),
          color = ArgCelesteContainerDark.copy(alpha = 0.7f),
          border = BorderStroke(1.dp, ArgNightBorder),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.Code,
              contentDescription = null,
              tint = ArgCelesteBright,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = "github.com/$githubRepo",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.SemiBold,
              color = DarkTextPrimary,
            )
          }
        }
      }

      if (effectiveUpdate != null) {
        val sizeLabel = GitHubReleaseUpdater.formatSizeMb(effectiveUpdate.apkSizeBytes)
        val isMandatory = effectiveUpdate.isMandatory
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp),
          color = if (isMandatory) CoralContainerDark else ArgCelesteContainerDark,
          border =
            BorderStroke(
              1.dp,
              if (isMandatory) CoralExpense.copy(alpha = 0.7f) else ArgCelesteBright.copy(alpha = 0.7f),
            ),
        ) {
          val contentColor = if (isMandatory) Color(0xFFFFE1E5) else Color(0xFFD6F6FF)
          Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text =
                if (isMandatory) {
                  "Actualización obligatoria: ${effectiveUpdate.title}"
                } else {
                  "Nueva versión disponible: ${effectiveUpdate.title}"
                },
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = contentColor,
            )
            val metaParts =
              buildList {
                add(effectiveUpdate.tagOrVersion)
                add(effectiveUpdate.sourceLabel)
                if (sizeLabel.isNotBlank()) add("APK $sizeLabel")
              }
            Text(
              text = metaParts.joinToString(" · "),
              style = MaterialTheme.typography.labelMedium,
              color = contentColor,
            )
            if (effectiveUpdate.notes.isNotBlank()) {
              Text(
                text = effectiveUpdate.notes,
                style = MaterialTheme.typography.bodySmall,
                color = contentColor,
              )
            }
            Text(
              text = "Se instala encima de tu app actual sin desinstalar ni perder datos.",
              style = MaterialTheme.typography.labelSmall,
              color = contentColor.copy(alpha = 0.85f),
            )
            MalvinasCyanButton(
              text = if (effectiveUpdate.isDirectApk) "Descargar APK ahora" else "Abrir actualización",
              leadingIcon = Icons.Filled.Download,
              onClick = { onOpenUpdateDownload(effectiveUpdate.downloadUrl) },
              modifier = Modifier.fillMaxWidth().testTag("download_github_update_button"),
            )
          }
        }
      }

      when (githubUpdateState) {
        GitHubUpdateUiState.Idle -> {
          if (effectiveUpdate == null) {
            Text(
              text =
                if (hasValidRepo) {
                  "La app busca automáticamente nuevas versiones en GitHub y avisos publicados por el Administrador."
                } else if (isAdmin) {
                  "Subí este proyecto a GitHub, guardá tu repositorio abajo o publicá una actualización manualmente."
                } else {
                  "Todavía no se vinculó un repositorio de GitHub para actualizaciones."
                },
              style = MaterialTheme.typography.bodySmall,
              color = DarkTextSecondary,
            )
          }
        }
        GitHubUpdateUiState.RepoNotConfigured -> {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            color = ArgNightSurfaceVariant,
          ) {
            Text(
              text =
                if (isAdmin) {
                  "Ingresá y guardá tu repositorio de GitHub (ej: tu-usuario/malvinas-pro-service)."
                } else {
                  "El administrador aún no configuró el repositorio de GitHub."
                },
              style = MaterialTheme.typography.bodySmall,
              color = DarkTextSecondary,
              modifier = Modifier.padding(10.dp),
            )
          }
        }
        GitHubUpdateUiState.Checking -> {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            CircularProgressIndicator(
              modifier = Modifier.size(18.dp),
              strokeWidth = 2.dp,
              color = ArgCelesteBright,
            )
            Text(
              text = "Consultando último Release en GitHub...",
              style = MaterialTheme.typography.bodySmall,
              color = DarkTextSecondary,
            )
          }
        }
        is GitHubUpdateUiState.UpToDate -> {
          if (effectiveUpdate == null) {
            Surface(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(10.dp),
              color = EmeraldContainerDark,
              border = BorderStroke(1.dp, EmeraldIncome.copy(alpha = 0.45f)),
            ) {
              Text(
                text =
                  "Tenés la última versión al día (instalada v${githubUpdateState.installedVersion} · último release ${githubUpdateState.latestTag}).",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFD2F9E6),
                modifier = Modifier.padding(10.dp),
              )
            }
          }
        }
        is GitHubUpdateUiState.UpdateAvailable -> Unit
        is GitHubUpdateUiState.Error -> {
          Text(
            text = githubUpdateState.message,
            style = MaterialTheme.typography.bodySmall,
            color = CoralExpense,
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        MalvinasOutlinedCyanButton(
          text = "Buscar ahora",
          leadingIcon = Icons.Filled.Refresh,
          onClick = onCheckGitHubUpdates,
          enabled = githubUpdateState !is GitHubUpdateUiState.Checking,
          modifier = Modifier.weight(1f).testTag("check_github_update_button"),
        )
        MalvinasOutlinedCyanButton(
          text = "Ver releases",
          leadingIcon = Icons.AutoMirrored.Filled.OpenInNew,
          onClick = onOpenGitHubReleases,
          enabled = hasValidRepo,
          modifier = Modifier.weight(1f).testTag("open_github_releases_button"),
        )
      }

      if (isAdmin) {
        MalvinasSubtleDivider()

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          MalvinasSectionIconBadge(
            icon = Icons.Filled.Campaign,
            tint = ArgCelesteBright,
            containerColor = Color(0xFF063A59),
            size = 38.dp,
            iconSize = 20.dp,
          )
          Column(modifier = Modifier.weight(1f)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = "Publicar actualización",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = DarkTextPrimary,
              )
              MalvinasRoleBadge(text = "Admin")
            }
            Text(
              text =
                "Cuando publicás acá o subís un Release a GitHub, todos los celulares detectan el aviso y les pide actualizar.",
              style = MaterialTheme.typography.bodySmall,
              color = DarkTextSecondary,
            )
          }
        }

        if (updatesConfig.publishedActive) {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = EmeraldContainerDark,
            border = BorderStroke(1.dp, EmeraldIncome.copy(alpha = 0.45f)),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text =
                    buildString {
                      append("Aviso activo: ")
                      append(
                        updatesConfig.publishedVersion.ifBlank {
                          "Compilación ${updatesConfig.publishedVersionCode}"
                        }
                      )
                      if (updatesConfig.isMandatory) append(" (Obligatoria)")
                    },
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFFD2F9E6),
                )
                if (updatesConfig.publishedAtMillis > 0L) {
                  Text(
                    text = "Publicado: ${formatDateTime(updatesConfig.publishedAtMillis)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFA7EFC8),
                  )
                }
              }
              TextButton(
                onClick = onClearPublishedUpdate,
                enabled = !isPublishingUpdate,
                modifier = Modifier.testTag("clear_published_update_button"),
              ) {
                Icon(
                  imageVector = Icons.Filled.DeleteOutline,
                  contentDescription = null,
                  tint = CoralExpense,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Retirar", color = CoralExpense)
              }
            }
          }
        }

        if (githubAvailableRelease != null) {
          MalvinasOutlinedCyanButton(
            text = "Usar último Release (${githubAvailableRelease.tagName})",
            leadingIcon = Icons.Filled.Download,
            onClick = {
              publishVersion = githubAvailableRelease.tagName
              publishCodeText = ""
              publishTitle = githubAvailableRelease.releaseName
              publishNotes = githubAvailableRelease.notes
              publishUrl = githubAvailableRelease.bestOpenUrl
            },
            modifier = Modifier.fillMaxWidth().testTag("prefill_from_github_release_button"),
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedTextField(
            value = publishVersion,
            onValueChange = { if (it.length <= 32) publishVersion = it },
            label = { Text("Versión (ej: v1.0.9)") },
            singleLine = true,
            shape = MalvinasStyles.FieldShape,
            colors = MalvinasStyles.textFieldColors(),
            modifier = Modifier.weight(1.1f).testTag("publish_update_version_input"),
          )
          OutlinedTextField(
            value = publishCodeText,
            onValueChange = { raw ->
              val digits = raw.filter { it.isDigit() }.take(9)
              publishCodeText = digits
            },
            label = { Text("Comp. mín.") },
            placeholder = { Text("2") },
            singleLine = true,
            shape = MalvinasStyles.FieldShape,
            colors = MalvinasStyles.textFieldColors(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(0.9f).testTag("publish_update_code_input"),
          )
        }

        OutlinedTextField(
          value = publishTitle,
          onValueChange = { if (it.length <= 80) publishTitle = it },
          label = { Text("Título del aviso (opcional)") },
          placeholder = { Text("Malvinas Pro Service $publishVersion") },
          singleLine = true,
          shape = MalvinasStyles.FieldShape,
          colors = MalvinasStyles.textFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("publish_update_title_input"),
        )

        OutlinedTextField(
          value = publishNotes,
          onValueChange = { if (it.length <= 600) publishNotes = it },
          label = { Text("Novedades para los usuarios (opcional)") },
          placeholder = { Text("Guía interactiva para correos nuevos, mejoras...") },
          minLines = 2,
          maxLines = 4,
          shape = MalvinasStyles.FieldShape,
          colors = MalvinasStyles.textFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("publish_update_notes_input"),
        )

        OutlinedTextField(
          value = publishUrl,
          onValueChange = { if (it.length <= 300) publishUrl = it },
          label = { Text("Enlace https:// de descarga (opcional)") },
          placeholder = { Text("https://github.com/$githubRepo/releases/latest") },
          supportingText = {
            Text(
              "Si lo dejás vacío, abre automáticamente el último APK/Release de tu GitHub.",
              color = DarkTextSecondary,
            )
          },
          singleLine = true,
          shape = MalvinasStyles.FieldShape,
          colors = MalvinasStyles.textFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("publish_update_url_input"),
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
              text = "Actualización obligatoria",
              style = MaterialTheme.typography.bodyMedium,
              fontWeight = FontWeight.SemiBold,
              color = DarkTextPrimary,
            )
            Text(
              text = "Pide actualizar sin botón de 'Más tarde' hasta instalar la nueva versión.",
              style = MaterialTheme.typography.bodySmall,
              color = DarkTextSecondary,
            )
          }
          Switch(
            checked = publishMandatory,
            onCheckedChange = { publishMandatory = it },
            colors = MalvinasStyles.switchColors(),
            modifier = Modifier.testTag("publish_update_mandatory_switch"),
          )
        }

        Button(
          onClick = {
            onPublishUpdate(
              publishVersion,
              publishCodeText.toLongOrNull() ?: 0L,
              publishTitle,
              publishNotes,
              publishUrl,
              publishMandatory,
            )
          },
          enabled = !isPublishingUpdate,
          modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("publish_app_update_button"),
          shape = MalvinasStyles.PillShape,
          colors =
            ButtonDefaults.buttonColors(
              containerColor = ArgCelesteBright,
              contentColor = DarkTextOnCyan,
            ),
        ) {
          if (isPublishingUpdate) {
            CircularProgressIndicator(
              modifier = Modifier.size(16.dp),
              strokeWidth = 2.dp,
              color = DarkTextOnCyan,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Publicando aviso...", fontWeight = FontWeight.Bold)
          } else {
            Icon(
              imageVector = Icons.Filled.Campaign,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Publicar actualización para todos", fontWeight = FontWeight.Bold)
          }
        }

        MalvinasSubtleDivider()

        OutlinedTextField(
          value = repoInput,
          onValueChange = { if (it.length <= 160) repoInput = it },
          label = { Text("Repositorio GitHub (Admin)") },
          placeholder = { Text("usuario/malvinas-pro-service") },
          supportingText = {
            Text(
              "Pegá usuario/repositorio o el enlace de tu repo público. Se aplica a todos los usuarios.",
              color = DarkTextSecondary,
            )
          },
          singleLine = true,
          shape = MalvinasStyles.FieldShape,
          colors = MalvinasStyles.textFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("settings_github_repo_input"),
        )
        Surface(
          onClick = { onSaveGitHubRepo(repoInput) },
          enabled = !isSavingRepo,
          shape = MalvinasStyles.PillShape,
          color = ArgSolContainerDark,
          border = BorderStroke(1.dp, ArgSolBorder),
          modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("save_github_repo_button"),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
          ) {
            if (isSavingRepo) {
              CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                strokeWidth = 2.dp,
                color = Color(0xFFFFF4CC),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                "Guardando repositorio...",
                color = Color(0xFFFFF4CC),
                fontWeight = FontWeight.Bold,
              )
            } else {
              Icon(
                imageVector = Icons.Filled.Save,
                contentDescription = null,
                tint = Color(0xFFFFF2C2),
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                "Guardar repositorio de GitHub",
                color = Color(0xFFFFF4CC),
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun PendingUpdateBanner(
  update: EffectiveAppUpdate,
  onUpdateNow: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(14.dp),
    color = ArgCelesteContainerDark,
    border = BorderStroke(1.dp, ArgCelesteBright.copy(alpha = 0.65f)),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector = Icons.Filled.SystemUpdate,
        contentDescription = null,
        tint = ArgCelesteBright,
        modifier = Modifier.size(20.dp),
      )
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "Actualización disponible (${update.tagOrVersion})",
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = DarkTextPrimary,
        )
        Text(
          text = "Tocá Actualizar para bajar la nueva versión.",
          style = MaterialTheme.typography.labelSmall,
          color = DarkTextSecondary,
        )
      }
      Button(
        onClick = onUpdateNow,
        shape = MalvinasStyles.PillShape,
        colors =
          ButtonDefaults.buttonColors(
            containerColor = ArgCelesteBright,
            contentColor = DarkTextOnCyan,
          ),
        modifier = Modifier.testTag("banner_update_now_button"),
      ) {
        Text("Actualizar", fontWeight = FontWeight.Bold)
      }
    }
  }
}

@Composable
fun AppUpdatePromptDialog(
  update: EffectiveAppUpdate,
  installedVersion: InstalledAppVersionInfo,
  onUpdateNow: () -> Unit,
  onLater: () -> Unit,
  canRetireAdminNotice: Boolean = false,
  onRetireAdminNotice: () -> Unit = {},
) {
  val sizeLabel = GitHubReleaseUpdater.formatSizeMb(update.apkSizeBytes)
  AlertDialog(
    onDismissRequest = {
      if (!update.isMandatory) {
        onLater()
      }
    },
    containerColor = ArgNightSurface,
    titleContentColor = DarkTextPrimary,
    textContentColor = DarkTextPrimary,
    properties =
      DialogProperties(
        dismissOnBackPress = !update.isMandatory,
        dismissOnClickOutside = !update.isMandatory,
      ),
    icon = {
      Icon(
        imageVector = Icons.Filled.SystemUpdate,
        contentDescription = null,
        tint = if (update.isMandatory) CoralExpense else ArgCelesteBright,
      )
    },
    title = {
      Text(
        if (update.isMandatory) "Actualización obligatoria"
        else "Nueva actualización disponible",
        fontWeight = FontWeight.Bold,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "${update.title} (${update.tagOrVersion})",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = DarkTextPrimary,
        )
        Text(
          text =
            buildString {
              append("Instalada: v${installedVersion.versionName}")
              append(" (Comp. ${installedVersion.versionCode})")
              append("\nDisponible: ${update.tagOrVersion}")
              if (update.versionCode > 0L) append(" (Comp. ${update.versionCode})")
              append(" · ${update.sourceLabel}")
              if (sizeLabel.isNotBlank()) append(" · APK $sizeLabel")
            },
          style = MaterialTheme.typography.bodySmall,
          color = DarkTextSecondary,
        )
        if (update.notes.isNotBlank()) {
          Text(
            text = update.notes,
            style = MaterialTheme.typography.bodySmall,
            color = DarkTextPrimary,
          )
        }
        Text(
          text = "Se instala directamente encima sin desinstalar ni perder tus datos.",
          style = MaterialTheme.typography.labelSmall,
          color = ArgCelesteBright,
        )
        if (canRetireAdminNotice) {
          TextButton(
            onClick = onRetireAdminNotice,
            modifier = Modifier.testTag("dialog_retire_admin_update_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.DeleteOutline,
              contentDescription = null,
              tint = CoralExpense,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Retirar aviso (Admin)", color = CoralExpense)
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = onUpdateNow,
        shape = MalvinasStyles.PillShape,
        colors =
          ButtonDefaults.buttonColors(
            containerColor = ArgCelesteBright,
            contentColor = DarkTextOnCyan,
          ),
        modifier = Modifier.testTag("dialog_download_github_update_button"),
      ) {
        Text("Actualizar ahora", fontWeight = FontWeight.Bold)
      }
    },
    dismissButton =
      if (!update.isMandatory) {
        {
          TextButton(
            onClick = onLater,
            modifier = Modifier.testTag("dialog_dismiss_github_update_button"),
          ) {
            Text("Más tarde", color = ArgCelesteBright)
          }
        }
      } else {
        null
      },
  )
}

private fun formatDateTime(millis: Long): String {
  if (millis <= 0L) return "Ahora"
  val formatter = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.forLanguageTag("es-AR"))
  return formatter.format(Date(millis))
}
