package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Campaign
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.example.ui.viewmodel.CloudSyncUiState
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
  Card(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.CloudDone,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.tertiary,
          modifier = Modifier.size(22.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Nube de tu cuenta de Google",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
          )
          Text(
            text = "Todos tus ingresos, gastos, clientes, revendedores y plantillas se guardan en tiempo real.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = userName?.takeIf { it.isNotBlank() } ?: "Cuenta de Google conectada",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
          )
          if (!userEmail.isNullOrBlank()) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = userEmail,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f, fill = false),
              )
              if (isAdmin || com.example.util.AccessControlConfig.isAdminEmail(userEmail)) {
                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = MaterialTheme.colorScheme.secondary,
                ) {
                  Text(
                    text = com.example.util.AccessControlConfig.ADMIN_ROLE_LABEL,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                  )
                }
              }
            }
          }
          Text(
            text = "$transactionsCount movimientos · $vpnAccountsCount clientes · $resellersCount revendedores",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
          )
          cloudSyncState.lastReport?.let { report ->
            Text(
              text = "Última verificación en servidor: ${formatDateTime(report.syncedAtMillis)} (${report.totalRecords} docs)",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.tertiary,
            )
          }
          cloudSyncState.lastError?.let { errorMsg ->
            Text(
              text = errorMsg,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.error,
            )
          }
        }
      }

      Button(
        onClick = onSyncNow,
        enabled = !cloudSyncState.isSyncing,
        modifier = Modifier.fillMaxWidth().testTag("sync_cloud_now_button"),
        shape = RoundedCornerShape(12.dp),
      ) {
        if (cloudSyncState.isSyncing) {
          CircularProgressIndicator(
            modifier = Modifier.size(18.dp),
            strokeWidth = 2.dp,
            color = MaterialTheme.colorScheme.onPrimary,
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text("Sincronizando con Google...")
        } else {
          Icon(
            imageVector = Icons.Filled.Sync,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text("Sincronizar con la nube ahora")
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FilledTonalButton(
          onClick = onExportBackup,
          enabled = !cloudSyncState.isSyncing,
          modifier = Modifier.weight(1f).testTag("export_cloud_backup_button"),
          shape = RoundedCornerShape(12.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.CloudUpload,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Copia Drive", maxLines = 1)
        }

        OutlinedButton(
          onClick = onImportBackup,
          enabled = !cloudSyncState.isSyncing,
          modifier = Modifier.weight(1f).testTag("import_cloud_backup_button"),
          shape = RoundedCornerShape(12.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.Restore,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Restaurar", maxLines = 1)
        }
      }

      HorizontalDivider()

      OutlinedButton(
        onClick = onSignOut,
        modifier = Modifier.fillMaxWidth().testTag("settings_sign_out_button"),
        colors =
          ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.error
          ),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.Logout,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text("Cambiar cuenta de Google / Cerrar sesión")
      }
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

  Card(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.SystemUpdate,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(22.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Actualizaciones de la app",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
          )
          Text(
            text =
              "Versión instalada v${versionInfo.versionName} (Compilación ${versionInfo.versionCode})",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      if (versionInfo.lastUpdatedMillis > 0L) {
        Text(
          text = "Última instalación: ${Formatters.formatDate(versionInfo.lastUpdatedMillis)}",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      if (hasValidRepo) {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(10.dp),
          color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.Code,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = "github.com/$githubRepo",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
          }
        }
      }

      if (effectiveUpdate != null) {
        val sizeLabel = GitHubReleaseUpdater.formatSizeMb(effectiveUpdate.apkSizeBytes)
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
          color =
            if (effectiveUpdate.isMandatory) {
              MaterialTheme.colorScheme.errorContainer
            } else {
              MaterialTheme.colorScheme.primaryContainer
            },
        ) {
          val contentColor =
            if (effectiveUpdate.isMandatory) {
              MaterialTheme.colorScheme.onErrorContainer
            } else {
              MaterialTheme.colorScheme.onPrimaryContainer
            }
          Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text =
                if (effectiveUpdate.isMandatory) {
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
            Button(
              onClick = { onOpenUpdateDownload(effectiveUpdate.downloadUrl) },
              modifier = Modifier.fillMaxWidth().testTag("download_github_update_button"),
              shape = RoundedCornerShape(12.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Download,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                if (effectiveUpdate.isDirectApk) {
                  "Descargar APK ahora"
                } else {
                  "Abrir actualización"
                }
              )
            }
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
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        GitHubUpdateUiState.RepoNotConfigured -> {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
          ) {
            Text(
              text =
                if (isAdmin) {
                  "Ingresá y guardá tu repositorio de GitHub (ej: tu-usuario/malvinas-pro-service)."
                } else {
                  "El administrador aún no configuró el repositorio de GitHub."
                },
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(10.dp),
            )
          }
        }
        GitHubUpdateUiState.Checking -> {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
            Text(
              text = "Consultando último Release en GitHub...",
              style = MaterialTheme.typography.bodySmall,
            )
          }
        }
        is GitHubUpdateUiState.UpToDate -> {
          if (effectiveUpdate == null) {
            Surface(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(10.dp),
              color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f),
            ) {
              Text(
                text =
                  "Tenés la última versión al día (instalada v${githubUpdateState.installedVersion} · último release ${githubUpdateState.latestTag}).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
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
            color = MaterialTheme.colorScheme.error,
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedButton(
          onClick = onCheckGitHubUpdates,
          enabled = githubUpdateState !is GitHubUpdateUiState.Checking,
          modifier = Modifier.weight(1f).testTag("check_github_update_button"),
          shape = RoundedCornerShape(12.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.Refresh,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Buscar ahora", maxLines = 1)
        }

        OutlinedButton(
          onClick = onOpenGitHubReleases,
          enabled = hasValidRepo,
          modifier = Modifier.weight(0.9f).testTag("open_github_releases_button"),
          shape = RoundedCornerShape(12.dp),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Ver releases", maxLines = 1)
        }
      }

      if (isAdmin) {
        HorizontalDivider()

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.Campaign,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
          )
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Publicar actualización para todos (Admin)",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text =
                "Cuando publicás acá o subís un Release a GitHub, todos los celulares detectan el aviso y les pide actualizar.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        if (updatesConfig.publishedActive) {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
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
                  color = MaterialTheme.colorScheme.onTertiaryContainer,
                )
                if (updatesConfig.publishedAtMillis > 0L) {
                  Text(
                    text = "Publicado: ${formatDateTime(updatesConfig.publishedAtMillis)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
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
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Retirar")
              }
            }
          }
        }

        if (githubAvailableRelease != null) {
          OutlinedButton(
            onClick = {
              publishVersion = githubAvailableRelease.tagName
              publishCodeText = ""
              publishTitle = githubAvailableRelease.releaseName
              publishNotes = githubAvailableRelease.notes
              publishUrl = githubAvailableRelease.bestOpenUrl
            },
            modifier = Modifier.fillMaxWidth().testTag("prefill_from_github_release_button"),
            shape = RoundedCornerShape(12.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.Download,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Usar datos del último Release (${githubAvailableRelease.tagName})")
          }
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
          modifier = Modifier.fillMaxWidth().testTag("publish_update_title_input"),
        )

        OutlinedTextField(
          value = publishNotes,
          onValueChange = { if (it.length <= 600) publishNotes = it },
          label = { Text("Novedades para los usuarios (opcional)") },
          placeholder = { Text("Guía interactiva para correos nuevos, mejoras...") },
          minLines = 2,
          maxLines = 4,
          modifier = Modifier.fillMaxWidth().testTag("publish_update_notes_input"),
        )

        OutlinedTextField(
          value = publishUrl,
          onValueChange = { if (it.length <= 300) publishUrl = it },
          label = { Text("Enlace https:// de descarga (opcional)") },
          placeholder = { Text("https://github.com/$githubRepo/releases/latest") },
          supportingText = {
            Text("Si lo dejás vacío, abre automáticamente el último APK/Release de tu GitHub.")
          },
          singleLine = true,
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
              fontWeight = FontWeight.Medium,
            )
            Text(
              text = "Pide actualizar sin botón de 'Más tarde' hasta instalar la nueva versión.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Switch(
            checked = publishMandatory,
            onCheckedChange = { publishMandatory = it },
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
          modifier = Modifier.fillMaxWidth().testTag("publish_app_update_button"),
          shape = RoundedCornerShape(12.dp),
        ) {
          if (isPublishingUpdate) {
            CircularProgressIndicator(
              modifier = Modifier.size(16.dp),
              strokeWidth = 2.dp,
              color = MaterialTheme.colorScheme.onPrimary,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Publicando aviso...")
          } else {
            Icon(
              imageVector = Icons.Filled.Campaign,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Publicar actualización para todos")
          }
        }

        HorizontalDivider()

        OutlinedTextField(
          value = repoInput,
          onValueChange = { if (it.length <= 160) repoInput = it },
          label = { Text("Repositorio GitHub (Admin)") },
          placeholder = { Text("usuario/malvinas-pro-service") },
          supportingText = {
            Text(
              "Pegá usuario/repositorio o el enlace de tu repo público. Se aplica a todos los usuarios."
            )
          },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("settings_github_repo_input"),
        )
        FilledTonalButton(
          onClick = { onSaveGitHubRepo(repoInput) },
          enabled = !isSavingRepo,
          modifier = Modifier.fillMaxWidth().testTag("save_github_repo_button"),
          shape = RoundedCornerShape(12.dp),
        ) {
          if (isSavingRepo) {
            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Guardando repositorio...")
          } else {
            Icon(
              imageVector = Icons.Filled.Save,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Guardar repositorio de GitHub")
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
    color = MaterialTheme.colorScheme.primaryContainer,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector = Icons.Filled.SystemUpdate,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(20.dp),
      )
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "Actualización disponible (${update.tagOrVersion})",
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        Text(
          text = "Tocá Actualizar para bajar la nueva versión.",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
        )
      }
      Button(
        onClick = onUpdateNow,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.testTag("banner_update_now_button"),
      ) {
        Text("Actualizar")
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
    properties =
      DialogProperties(
        dismissOnBackPress = !update.isMandatory,
        dismissOnClickOutside = !update.isMandatory,
      ),
    icon = {
      Icon(
        imageVector = Icons.Filled.SystemUpdate,
        contentDescription = null,
        tint =
          if (update.isMandatory) MaterialTheme.colorScheme.error
          else MaterialTheme.colorScheme.primary,
      )
    },
    title = {
      Text(
        if (update.isMandatory) "Actualización obligatoria"
        else "Nueva actualización disponible"
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "${update.title} (${update.tagOrVersion})",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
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
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (update.notes.isNotBlank()) {
          Text(
            text = update.notes,
            style = MaterialTheme.typography.bodySmall,
          )
        }
        Text(
          text = "Se instala directamente encima sin desinstalar ni perder tus datos.",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.primary,
        )
        if (canRetireAdminNotice) {
          TextButton(
            onClick = onRetireAdminNotice,
            modifier = Modifier.testTag("dialog_retire_admin_update_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.DeleteOutline,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Retirar aviso (Admin)")
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = onUpdateNow,
        modifier = Modifier.testTag("dialog_download_github_update_button"),
      ) {
        Text("Actualizar ahora")
      }
    },
    dismissButton =
      if (!update.isMandatory) {
        {
          TextButton(
            onClick = onLater,
            modifier = Modifier.testTag("dialog_dismiss_github_update_button"),
          ) {
            Text("Más tarde")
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
