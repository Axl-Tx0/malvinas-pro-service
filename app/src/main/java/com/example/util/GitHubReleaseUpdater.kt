package com.example.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import java.util.Locale

data class GitHubReleaseInfo(
  val tagName: String,
  val releaseName: String,
  val notes: String,
  val publishedAt: String,
  val htmlUrl: String,
  val apkDownloadUrl: String?,
  val apkFileName: String?,
  val apkSizeBytes: Long,
) {
  val bestOpenUrl: String
    get() = apkDownloadUrl ?: htmlUrl
}

sealed interface GitHubUpdateUiState {
  data object Idle : GitHubUpdateUiState

  data object RepoNotConfigured : GitHubUpdateUiState

  data object Checking : GitHubUpdateUiState

  data class UpToDate(
    val installedVersion: String,
    val latestTag: String,
  ) : GitHubUpdateUiState

  data class UpdateAvailable(
    val installedVersion: String,
    val release: GitHubReleaseInfo,
  ) : GitHubUpdateUiState

  data class Error(val message: String) : GitHubUpdateUiState
}

data class RemoteUpdatesConfig(
  val githubRepo: String = GitHubReleaseUpdater.DEFAULT_GITHUB_REPO,
  val publishedActive: Boolean = false,
  val publishedVersion: String = "",
  val publishedVersionCode: Long = 0L,
  val publishedTitle: String = "",
  val publishedNotes: String = "",
  val publishedUrl: String = "",
  val isMandatory: Boolean = false,
  val publishedAtMillis: Long = 0L,
)

data class EffectiveAppUpdate(
  val tagOrVersion: String,
  val versionCode: Long,
  val title: String,
  val notes: String,
  val downloadUrl: String,
  val isDirectApk: Boolean,
  val apkSizeBytes: Long,
  val isMandatory: Boolean,
  val sourceLabel: String,
)

object GitHubReleaseUpdater {
  const val DEFAULT_GITHUB_REPO = "Axl-Tx0/malvinas-pro-service"
  private val REPO_SLUG_REGEX = Regex("^[A-Za-z0-9_.-]{1,100}/[A-Za-z0-9_.-]{1,100}$")
  private val TRUSTED_GITHUB_HOSTS =
    setOf(
      "github.com",
      "www.github.com",
      "objects.githubusercontent.com",
      "release-assets.githubusercontent.com",
    )
  private const val MAX_RESPONSE_BYTES = 512 * 1024

  /**
   * Normalizes user input such as:
   * - "usuario/mi-repo"
   * - "https://github.com/usuario/mi-repo"
   * - "https://github.com/usuario/mi-repo.git"
   * - "https://github.com/usuario/mi-repo/releases"
   * Returns null if invalid or unsafe.
   */
  fun normalizeRepoSlug(rawInput: String): String? {
    var cleaned = rawInput.trim()
    if (cleaned.isEmpty()) return null

    // Strip protocol & github.com host if user pasted a full URL
    cleaned = cleaned.removePrefix("https://").removePrefix("http://")
    cleaned = cleaned.removePrefix("www.")
    if (cleaned.startsWith("github.com/", ignoreCase = true)) {
      cleaned = cleaned.substring("github.com/".length)
    }

    // Strip query string / fragment and trailing slash
    cleaned = cleaned.substringBefore("?").substringBefore("#").trim('/')

    // Keep only owner/repo segments if user pasted /releases or /tree/...
    val parts = cleaned.split('/').filter { it.isNotBlank() }
    if (parts.size < 2) return null
    val owner = parts[0]
    val repo = parts[1].removeSuffix(".git")
    if (owner == "." || repo == "." || owner.isBlank() || repo.isBlank()) return null
    val slug = "$owner/$repo"

    if (slug.contains("..") || slug.length > 120) return null
    return if (REPO_SLUG_REGEX.matches(slug)) slug else null
  }

  /**
   * Validates that an external download/release link uses HTTPS and points exclusively
   * to official GitHub release hosts.
   */
  fun isTrustedGitHubUrl(rawUrl: String?): Boolean {
    if (rawUrl.isNullOrBlank()) return false
    return try {
      val parsed = URI(rawUrl.trim())
      val scheme = parsed.scheme?.lowercase(Locale.US)
      val host = parsed.host?.lowercase(Locale.US)
      scheme == "https" && host != null && host in TRUSTED_GITHUB_HOSTS
    } catch (_: Exception) {
      false
    }
  }

  /**
   * Validates that an Admin-published external download URL uses HTTPS and has a valid host.
   */
  fun isValidHttpsUrl(rawUrl: String?): Boolean {
    if (rawUrl.isNullOrBlank()) return false
    val trimmed = rawUrl.trim()
    if (trimmed.any { it.isWhitespace() }) return false
    return try {
      val parsed = URI(trimmed)
      val scheme = parsed.scheme?.lowercase(Locale.US)
      val host = parsed.host?.lowercase(Locale.US)
      scheme == "https" && !host.isNullOrBlank()
    } catch (_: Exception) {
      false
    }
  }

  fun resolveEffectiveUpdate(
    installedVersionName: String,
    installedVersionCode: Long,
    updatesConfig: RemoteUpdatesConfig,
    githubState: GitHubUpdateUiState,
  ): EffectiveAppUpdate? {
    val githubAvailable =
      (githubState as? GitHubUpdateUiState.UpdateAvailable)?.release?.takeIf {
        compareVersions(it.tagName, installedVersionName) > 0
      }
    val normalizedRepo = normalizeRepoSlug(updatesConfig.githubRepo)

    val adminHasUpdate =
      if (!updatesConfig.publishedActive) {
        false
      } else if (updatesConfig.publishedVersion.isNotBlank()) {
        val versionCmp = compareVersions(updatesConfig.publishedVersion, installedVersionName)
        when {
          versionCmp > 0 -> true
          versionCmp < 0 -> false
          else ->
            updatesConfig.publishedVersionCode > 0L &&
              updatesConfig.publishedVersionCode > installedVersionCode
        }
      } else {
        updatesConfig.publishedVersionCode > 0L &&
          updatesConfig.publishedVersionCode > installedVersionCode
      }

    if (githubAvailable == null && !adminHasUpdate) return null

    if (adminHasUpdate) {
      val preferGithubUrl =
        githubAvailable != null &&
          (updatesConfig.publishedVersion.isBlank() ||
            compareVersions(githubAvailable.tagName, updatesConfig.publishedVersion) >= 0)
      val fallbackRepoUrl = normalizedRepo?.let { "https://github.com/$it/releases/latest" }.orEmpty()
      val chosenUrl =
        when {
          isValidHttpsUrl(updatesConfig.publishedUrl) -> updatesConfig.publishedUrl.trim()
          preferGithubUrl && githubAvailable != null -> githubAvailable.bestOpenUrl
          githubAvailable != null -> githubAvailable.bestOpenUrl
          else -> fallbackRepoUrl
        }
      if (!isValidHttpsUrl(chosenUrl)) return null

      val tag =
        when {
          githubAvailable != null &&
            updatesConfig.publishedVersion.isNotBlank() &&
            compareVersions(githubAvailable.tagName, updatesConfig.publishedVersion) > 0 ->
            githubAvailable.tagName
          updatesConfig.publishedVersion.isNotBlank() -> updatesConfig.publishedVersion.trim()
          githubAvailable != null -> githubAvailable.tagName
          updatesConfig.publishedVersionCode > 0L -> "Compilación ${updatesConfig.publishedVersionCode}"
          else -> "Nueva versión"
        }

      val title =
        updatesConfig.publishedTitle.trim().ifBlank {
          githubAvailable?.releaseName?.takeIf { it.isNotBlank() } ?: "Malvinas Pro Service $tag"
        }
      val notes =
        updatesConfig.publishedNotes.trim().ifBlank { githubAvailable?.notes.orEmpty() }

      return EffectiveAppUpdate(
        tagOrVersion = tag,
        versionCode = updatesConfig.publishedVersionCode,
        title = title,
        notes = notes,
        downloadUrl = chosenUrl,
        isDirectApk =
          chosenUrl.endsWith(".apk", ignoreCase = true) ||
            (preferGithubUrl && githubAvailable?.apkDownloadUrl == chosenUrl),
        apkSizeBytes = if (preferGithubUrl) githubAvailable?.apkSizeBytes ?: 0L else 0L,
        isMandatory = updatesConfig.isMandatory,
        sourceLabel = if (githubAvailable != null) "GitHub Releases + Admin" else "Publicado por Admin",
      )
    }

    val release = githubAvailable ?: return null
    return EffectiveAppUpdate(
      tagOrVersion = release.tagName,
      versionCode = 0L,
      title = release.releaseName,
      notes = release.notes,
      downloadUrl = release.bestOpenUrl,
      isDirectApk = release.apkDownloadUrl != null,
      apkSizeBytes = release.apkSizeBytes,
      isMandatory = false,
      sourceLabel = "GitHub Releases",
    )
  }

  /**
   * Compares two version strings like "v1.2.0" and "1.0".
   * Returns > 0 if [latest] is newer than [installed], 0 if equal, < 0 if older.
   */
  fun compareVersions(latest: String, installed: String): Int {
    val latestParts = parseVersionNumbers(latest)
    val installedParts = parseVersionNumbers(installed)
    if (latestParts.isEmpty() || installedParts.isEmpty()) {
      return 0
    }
    val maxLen = maxOf(latestParts.size, installedParts.size)
    for (i in 0 until maxLen) {
      val a = latestParts.getOrElse(i) { 0 }
      val b = installedParts.getOrElse(i) { 0 }
      if (a != b) return a.compareTo(b)
    }
    return 0
  }

  private val VERSION_CORE_REGEX = Regex("""\d+(?:\.\d+)*""")

  private fun parseVersionNumbers(raw: String): List<Int> {
    val clean = raw.trim()
    if (clean.isBlank()) return emptyList()
    val core = VERSION_CORE_REGEX.find(clean)?.value ?: return emptyList()
    return core.split('.').mapNotNull { it.toIntOrNull() }
  }

  private val SAFE_TAG_REGEX = Regex("^[A-Za-z0-9._+\\-]{1,64}$")
  private val HREF_REGEX = Regex("""href\s*=\s*"([^"]+)"""", RegexOption.IGNORE_CASE)

  /**
   * Extracts and validates the release tag from a GitHub `/releases/latest` redirect `Location`
   * header (either absolute `https://github.com/owner/repo/releases/tag/v1.0.8` or relative
   * `/owner/repo/releases/tag/v1.0.8`). Returns null if missing, mismatched, or unsafe.
   */
  fun extractTagFromReleaseLocation(location: String?, repoSlug: String): String? {
    val normalizedRepo = normalizeRepoSlug(repoSlug) ?: return null
    val raw = location?.trim().orEmpty()
    if (raw.isBlank()) return null

    val path =
      if (raw.startsWith("http://", ignoreCase = true) || raw.startsWith("https://", ignoreCase = true)) {
        if (!isTrustedGitHubUrl(raw)) return null
        try {
          URI(raw).rawPath.orEmpty()
        } catch (_: Exception) {
          return null
        }
      } else if (raw.startsWith("/")) {
        raw.substringBefore("?").substringBefore("#")
      } else {
        return null
      }

    val prefix = "/$normalizedRepo/releases/tag/"
    val idx = path.indexOf(prefix, ignoreCase = true)
    if (idx != 0) return null

    val encodedTag = path.substring(prefix.length).trim('/')
    if (encodedTag.isBlank() || encodedTag.contains('/')) return null

    val decodedTag =
      try {
        java.net.URLDecoder.decode(encodedTag, "UTF-8").trim()
      } catch (_: Exception) {
        return null
      }

    if (decodedTag.contains("..") || !SAFE_TAG_REGEX.matches(decodedTag)) return null
    return decodedTag
  }

  /**
   * Parses GitHub's `releases/expanded_assets/<tag>` HTML fragment and returns the first trusted
   * `.apk` download URL and file name belonging to [repoSlug], or null if none is found.
   */
  fun extractApkAssetFromExpandedAssetsHtml(html: String, repoSlug: String): Pair<String, String>? {
    val normalizedRepo = normalizeRepoSlug(repoSlug) ?: return null
    if (html.isBlank()) return null
    val expectedPrefix = "/$normalizedRepo/releases/download/"

    for (match in HREF_REGEX.findAll(html)) {
      val rawHref = match.groupValues.getOrNull(1)?.trim().orEmpty()
      if (rawHref.isBlank()) continue
      val cleanedHref = rawHref.substringBefore("?").substringBefore("#")
      if (!cleanedHref.endsWith(".apk", ignoreCase = true)) continue

      val candidateUrl =
        when {
          cleanedHref.startsWith(expectedPrefix, ignoreCase = true) -> "https://github.com$cleanedHref"
          cleanedHref.startsWith("https://github.com$expectedPrefix", ignoreCase = true) -> cleanedHref
          else -> continue
        }

      if (!isTrustedGitHubUrl(candidateUrl)) continue
      val rawName = cleanedHref.substringAfterLast('/')
      val decodedName =
        try {
          java.net.URLDecoder.decode(rawName, "UTF-8").ifBlank { rawName }
        } catch (_: Exception) {
          rawName
        }
      if (decodedName.isNotBlank()) {
        return candidateUrl to decodedName
      }
    }
    return null
  }

  suspend fun checkLatestRelease(
    repoSlug: String,
    installedVersionName: String,
  ): GitHubUpdateUiState {
    val normalized = normalizeRepoSlug(repoSlug)
      ?: return GitHubUpdateUiState.RepoNotConfigured

    return withContext(Dispatchers.IO) {
      var connection: HttpURLConnection? = null
      try {
        val apiUrl = URL("https://api.github.com/repos/$normalized/releases/latest")
        connection =
          (apiUrl.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10_000
            readTimeout = 10_000
            instanceFollowRedirects = true
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "MalvinasProService-Android")
          }

        val statusCode = connection.responseCode
        if (statusCode == HttpURLConnection.HTTP_NOT_FOUND) {
          return@withContext GitHubUpdateUiState.Error(
            "No se encontró ningún Release publicado en github.com/$normalized. Publicá una versión desde Actions o Releases en GitHub."
          )
        }
        if (statusCode == 403 || statusCode == 429 || statusCode !in 200..299) {
          // GitHub API enforces a 60 req/hr limit per IP (commonly hit on VPNs / CGNAT).
          // Fall back automatically to github.com/{owner}/{repo}/releases/latest (no API quota).
          connection.disconnect()
          connection = null
          return@withContext checkLatestReleaseViaWebFallback(
            normalized = normalized,
            installedVersionName = installedVersionName,
            apiStatusCode = statusCode,
          )
        }

        val body = readBoundedResponse(connection)
        val json = JSONObject(body)
        val tagName = json.optString("tag_name", "").trim()
        if (tagName.isBlank()) {
          return@withContext GitHubUpdateUiState.Error(
            "El último Release de GitHub no contiene una etiqueta de versión válida."
          )
        }

        val htmlUrl = json.optString("html_url", "").trim()
        val safeHtmlUrl =
          if (isTrustedGitHubUrl(htmlUrl)) {
            htmlUrl
          } else {
            "https://github.com/$normalized/releases/latest"
          }

        var apkUrl: String? = null
        var apkName: String? = null
        var apkSize = 0L
        val assets = json.optJSONArray("assets")
        if (assets != null) {
          for (i in 0 until assets.length()) {
            val asset = assets.optJSONObject(i) ?: continue
            val name = asset.optString("name", "")
            val downloadUrl = asset.optString("browser_download_url", "").trim()
            if (name.endsWith(".apk", ignoreCase = true) && isTrustedGitHubUrl(downloadUrl)) {
              apkUrl = downloadUrl
              apkName = name
              apkSize = asset.optLong("size", 0L)
              break
            }
          }
        }

        val releaseInfo =
          GitHubReleaseInfo(
            tagName = tagName,
            releaseName = json.optString("name", "").trim().ifBlank { tagName },
            notes = json.optString("body", "").trim().take(600),
            publishedAt = json.optString("published_at", "").take(10),
            htmlUrl = safeHtmlUrl,
            apkDownloadUrl = apkUrl,
            apkFileName = apkName,
            apkSizeBytes = apkSize,
          )

        buildUpdateState(releaseInfo = releaseInfo, installedVersionName = installedVersionName)
      } catch (e: Exception) {
        GitHubUpdateUiState.Error(
          e.localizedMessage ?: "No se pudo consultar GitHub. Revisá tu conexión a internet."
        )
      } finally {
        connection?.disconnect()
      }
    }
  }

  private fun checkLatestReleaseViaWebFallback(
    normalized: String,
    installedVersionName: String,
    apiStatusCode: Int,
  ): GitHubUpdateUiState {
    var redirectConn: HttpURLConnection? = null
    try {
      val latestWebUrl = URL("https://github.com/$normalized/releases/latest")
      redirectConn =
        (latestWebUrl.openConnection() as HttpURLConnection).apply {
          requestMethod = "GET"
          connectTimeout = 10_000
          readTimeout = 10_000
          instanceFollowRedirects = false
          setRequestProperty("User-Agent", "MalvinasProService-Android")
          setRequestProperty("Accept", "text/html,application/xhtml+xml")
        }

      val status = redirectConn.responseCode
      if (status == HttpURLConnection.HTTP_NOT_FOUND) {
        return GitHubUpdateUiState.Error(
          if (apiStatusCode == 403) {
            "El repositorio github.com/$normalized es privado o no tiene un Release publicado."
          } else {
            "No se encontró ningún Release publicado en github.com/$normalized."
          }
        )
      }

      val location = redirectConn.getHeaderField("Location")
      val tagName = extractTagFromReleaseLocation(location, normalized)
      if (tagName.isNullOrBlank()) {
        if (location != null && location.contains("/releases", ignoreCase = true) && !location.contains("/tag/", ignoreCase = true)) {
          return GitHubUpdateUiState.Error(
            "Todavía no hay ningún Release publicado en github.com/$normalized."
          )
        }
        return GitHubUpdateUiState.Error(
          "No se pudo verificar la última versión en GitHub (código $status). Tocá \"Ver releases\" para revisarlo manualmente."
        )
      }

      val encodedTag = java.net.URLEncoder.encode(tagName, "UTF-8").replace("+", "%20")
      val safeHtmlUrl = "https://github.com/$normalized/releases/tag/$encodedTag"
      val apkAsset = fetchApkAssetFromExpandedAssets(normalized, encodedTag)

      val releaseInfo =
        GitHubReleaseInfo(
          tagName = tagName,
          releaseName = tagName,
          notes = "",
          publishedAt = "",
          htmlUrl = if (isTrustedGitHubUrl(safeHtmlUrl)) safeHtmlUrl else "https://github.com/$normalized/releases/latest",
          apkDownloadUrl = apkAsset?.first,
          apkFileName = apkAsset?.second,
          apkSizeBytes = 0L,
        )

      return buildUpdateState(releaseInfo = releaseInfo, installedVersionName = installedVersionName)
    } catch (e: Exception) {
      return GitHubUpdateUiState.Error(
        e.localizedMessage ?: "No se pudo consultar GitHub. Revisá tu conexión a internet."
      )
    } finally {
      redirectConn?.disconnect()
    }
  }

  private fun fetchApkAssetFromExpandedAssets(
    normalized: String,
    encodedTag: String,
  ): Pair<String, String>? {
    var assetsConn: HttpURLConnection? = null
    return try {
      val assetsUrl = URL("https://github.com/$normalized/releases/expanded_assets/$encodedTag")
      assetsConn =
        (assetsUrl.openConnection() as HttpURLConnection).apply {
          requestMethod = "GET"
          connectTimeout = 8_000
          readTimeout = 8_000
          instanceFollowRedirects = true
          setRequestProperty("User-Agent", "MalvinasProService-Android")
          setRequestProperty("Accept", "text/html")
        }
      if (assetsConn.responseCode !in 200..299) return null
      val html = readBoundedResponse(assetsConn)
      extractApkAssetFromExpandedAssetsHtml(html, normalized)
    } catch (_: Exception) {
      null
    } finally {
      assetsConn?.disconnect()
    }
  }

  private fun buildUpdateState(
    releaseInfo: GitHubReleaseInfo,
    installedVersionName: String,
  ): GitHubUpdateUiState =
    if (compareVersions(releaseInfo.tagName, installedVersionName) > 0) {
      GitHubUpdateUiState.UpdateAvailable(
        installedVersion = installedVersionName,
        release = releaseInfo,
      )
    } else {
      GitHubUpdateUiState.UpToDate(
        installedVersion = installedVersionName,
        latestTag = releaseInfo.tagName,
      )
    }

  private fun readBoundedResponse(connection: HttpURLConnection): String {
    val sb = StringBuilder()
    BufferedReader(InputStreamReader(connection.inputStream, Charsets.UTF_8)).use { reader ->
      val buffer = CharArray(4096)
      var total = 0
      while (true) {
        val read = reader.read(buffer)
        if (read <= 0) break
        total += read
        if (total > MAX_RESPONSE_BYTES) break
        sb.append(buffer, 0, read)
      }
    }
    return sb.toString()
  }

  fun openTrustedUrl(context: Context, url: String): Boolean {
    if (!isTrustedGitHubUrl(url)) return false
    return launchHttpsIntent(context, url)
  }

  fun openUpdateUrl(context: Context, url: String): Boolean {
    if (!isValidHttpsUrl(url)) return false
    return launchHttpsIntent(context, url)
  }

  private fun launchHttpsIntent(context: Context, url: String): Boolean {
    val intent =
      Intent(Intent.ACTION_VIEW, Uri.parse(url.trim())).apply {
        addCategory(Intent.CATEGORY_BROWSABLE)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    return try {
      context.startActivity(intent)
      true
    } catch (_: ActivityNotFoundException) {
      false
    }
  }

  fun openReleasesPage(context: Context, repoSlug: String): Boolean {
    val normalized = normalizeRepoSlug(repoSlug) ?: return false
    return openTrustedUrl(context, "https://github.com/$normalized/releases")
  }

  fun formatSizeMb(bytes: Long): String {
    if (bytes <= 0L) return ""
    val mb = bytes.toDouble() / (1024.0 * 1024.0)
    return String.format(Locale.forLanguageTag("es-AR"), "%.1f MB", mb)
  }
}
