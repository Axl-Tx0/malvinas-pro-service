package com.example

import com.example.util.GitHubReleaseInfo
import com.example.util.GitHubReleaseUpdater
import com.example.util.GitHubUpdateUiState
import com.example.util.RemoteUpdatesConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GitHubReleaseUpdaterTest {

  @Test
  fun normalizeRepoSlug_acceptsSlugAndGitHubUrls() {
    assertEquals(
      "axeldelvalle/malvinas-pro-service",
      GitHubReleaseUpdater.normalizeRepoSlug("axeldelvalle/malvinas-pro-service"),
    )
    assertEquals(
      "axeldelvalle/malvinas-pro-service",
      GitHubReleaseUpdater.normalizeRepoSlug("https://github.com/axeldelvalle/malvinas-pro-service"),
    )
    assertEquals(
      "axeldelvalle/malvinas-pro-service",
      GitHubReleaseUpdater.normalizeRepoSlug("https://github.com/axeldelvalle/malvinas-pro-service.git"),
    )
    assertEquals(
      "axeldelvalle/malvinas-pro-service",
      GitHubReleaseUpdater.normalizeRepoSlug("https://github.com/axeldelvalle/malvinas-pro-service/releases"),
    )
  }

  @Test
  fun normalizeRepoSlug_rejectsTraversalAndInvalidInputs() {
    assertNull(GitHubReleaseUpdater.normalizeRepoSlug(""))
    assertNull(GitHubReleaseUpdater.normalizeRepoSlug("only-owner"))
    assertNull(GitHubReleaseUpdater.normalizeRepoSlug("../evil/repo"))
    assertNull(GitHubReleaseUpdater.normalizeRepoSlug("owner/.."))
    assertNull(GitHubReleaseUpdater.normalizeRepoSlug("owner/repo with spaces"))
  }

  @Test
  fun isTrustedGitHubUrl_allowsOnlyOfficialHttpsGitHubHosts() {
    assertTrue(
      GitHubReleaseUpdater.isTrustedGitHubUrl(
        "https://github.com/axeldelvalle/malvinas-pro-service/releases/download/v1.1.0/app.apk"
      )
    )
    assertTrue(
      GitHubReleaseUpdater.isTrustedGitHubUrl(
        "https://objects.githubusercontent.com/github-production-release-asset-123/app.apk"
      )
    )
    assertFalse(GitHubReleaseUpdater.isTrustedGitHubUrl("http://github.com/a/b"))
    assertFalse(GitHubReleaseUpdater.isTrustedGitHubUrl("https://evil.com/github.com/a/b.apk"))
    assertFalse(GitHubReleaseUpdater.isTrustedGitHubUrl("javascript:alert(1)"))
    assertFalse(GitHubReleaseUpdater.isTrustedGitHubUrl(""))
  }

  @Test
  fun compareVersions_handlesSemanticVersionsProperly() {
    assertEquals(
      "Axl-Tx0/malvinas-pro-service",
      GitHubReleaseUpdater.normalizeRepoSlug(GitHubReleaseUpdater.DEFAULT_GITHUB_REPO),
    )
    assertTrue(GitHubReleaseUpdater.compareVersions("v1.0.1", "1.0") > 0)
    assertTrue(GitHubReleaseUpdater.compareVersions("v1.0.2", "1.0.1") > 0)
    assertTrue(GitHubReleaseUpdater.compareVersions("v1.1.0", "1.0") > 0)
    assertTrue(GitHubReleaseUpdater.compareVersions("v1.10.0", "1.2.9") > 0)
    assertTrue(GitHubReleaseUpdater.compareVersions("2.0", "1.9.9") > 0)
    assertEquals(0, GitHubReleaseUpdater.compareVersions("v1.0.0", "1.0"))
    assertTrue(GitHubReleaseUpdater.compareVersions("v1.0.0", "1.1.0") < 0)
  }

  @Test
  fun isValidHttpsUrl_enforcesHttpsAndRejectsUnsafeSchemes() {
    assertTrue(GitHubReleaseUpdater.isValidHttpsUrl("https://github.com/Axl-Tx0/malvinas-pro-service/releases/latest"))
    assertTrue(GitHubReleaseUpdater.isValidHttpsUrl("https://example.com/app.apk"))
    assertFalse(GitHubReleaseUpdater.isValidHttpsUrl("http://example.com/app.apk"))
    assertFalse(GitHubReleaseUpdater.isValidHttpsUrl("javascript:alert(1)"))
    assertFalse(GitHubReleaseUpdater.isValidHttpsUrl("https://invalid url with spaces.com"))
    assertFalse(GitHubReleaseUpdater.isValidHttpsUrl(""))
  }

  @Test
  fun resolveEffectiveUpdate_combinesAdminPublishedNoticesAndGitHubReleases() {
    // 1. Admin publishes mandatory update by versionCode even when versionName matches
    val byCode =
      GitHubReleaseUpdater.resolveEffectiveUpdate(
        installedVersionName = "1.0",
        installedVersionCode = 1L,
        updatesConfig =
          RemoteUpdatesConfig(
            githubRepo = "Axl-Tx0/malvinas-pro-service",
            publishedActive = true,
            publishedVersion = "v1.0",
            publishedVersionCode = 2L,
            publishedTitle = "Actualización importante",
            publishedNotes = "Guía interactiva lista",
            isMandatory = true,
          ),
        githubState = GitHubUpdateUiState.Idle,
      )
    assertNotNull(byCode)
    assertTrue(byCode!!.isMandatory)
    assertEquals("https://github.com/Axl-Tx0/malvinas-pro-service/releases/latest", byCode.downloadUrl)
    assertEquals("Guía interactiva lista", byCode.notes)

    // 2. Once user installs versionCode 2 (and versionName >= v1.0), prompt stops appearing
    val alreadyInstalled =
      GitHubReleaseUpdater.resolveEffectiveUpdate(
        installedVersionName = "1.0",
        installedVersionCode = 2L,
        updatesConfig =
          RemoteUpdatesConfig(
            githubRepo = "Axl-Tx0/malvinas-pro-service",
            publishedActive = true,
            publishedVersion = "v1.0",
            publishedVersionCode = 2L,
            isMandatory = true,
          ),
        githubState = GitHubUpdateUiState.Idle,
      )
    assertNull(alreadyInstalled)

    // 3. Admin notice merges direct APK URL & size from detected GitHub Release
    val githubRelease =
      GitHubReleaseInfo(
        tagName = "v1.0.9",
        releaseName = "Malvinas Pro Service v1.0.9",
        notes = "Notas GitHub",
        publishedAt = "2026-12-17",
        htmlUrl = "https://github.com/Axl-Tx0/malvinas-pro-service/releases/tag/v1.0.9",
        apkDownloadUrl = "https://github.com/Axl-Tx0/malvinas-pro-service/releases/download/v1.0.9/MalvinasProService-v1.0.9.apk",
        apkFileName = "MalvinasProService-v1.0.9.apk",
        apkSizeBytes = 15_000_000L,
      )
    val merged =
      GitHubReleaseUpdater.resolveEffectiveUpdate(
        installedVersionName = "1.0.8",
        installedVersionCode = 1000008L,
        updatesConfig =
          RemoteUpdatesConfig(
            githubRepo = "Axl-Tx0/malvinas-pro-service",
            publishedActive = true,
            publishedVersion = "v1.0.9",
            publishedNotes = "Con guía para cuentas nuevas",
            isMandatory = true,
          ),
        githubState = GitHubUpdateUiState.UpdateAvailable("1.0.8", githubRelease),
      )
    assertNotNull(merged)
    assertTrue(merged!!.isDirectApk)
    assertTrue(merged.isMandatory)
    assertEquals(githubRelease.apkDownloadUrl, merged.downloadUrl)
    assertEquals("Con guía para cuentas nuevas", merged.notes)
  }

  @Test
  fun resolveEffectiveUpdate_doesNotPromptWhenAlreadyUpdatedOrTagIsNonNumeric() {
    // 1. Prefixed, suffixed, and non-numeric tags must not cause false-positive loops
    assertEquals(0, GitHubReleaseUpdater.compareVersions("release-1.0.9", "1.0.9"))
    assertEquals(0, GitHubReleaseUpdater.compareVersions("Malvinas v1.0.9", "1.0.9"))
    assertEquals(0, GitHubReleaseUpdater.compareVersions("v1.0.9-debug", "1.0.9"))
    assertEquals(0, GitHubReleaseUpdater.compareVersions("Actualizacion", "1.0.1"))
    assertTrue(GitHubReleaseUpdater.compareVersions("release-1.0.10", "1.0.9") > 0)

    // 2. Installed versionName strictly newer than Admin notice must suppress stale high versionCode
    val staleAdminNotice =
      GitHubReleaseUpdater.resolveEffectiveUpdate(
        installedVersionName = "1.0.10",
        installedVersionCode = 10L,
        updatesConfig =
          RemoteUpdatesConfig(
            githubRepo = "Axl-Tx0/malvinas-pro-service",
            publishedActive = true,
            publishedVersion = "v1.0.9",
            publishedVersionCode = 999_999L,
            isMandatory = true,
          ),
        githubState = GitHubUpdateUiState.Idle,
      )
    assertNull(staleAdminNotice)

    // 3. Stale GitHub UpdateAvailable state whose tag matches installedVersionName must be ignored
    val sameTagRelease =
      GitHubReleaseInfo(
        tagName = "v1.0.10",
        releaseName = "Malvinas Pro Service v1.0.10",
        notes = "",
        publishedAt = "2026-12-26",
        htmlUrl = "https://github.com/Axl-Tx0/malvinas-pro-service/releases/tag/v1.0.10",
        apkDownloadUrl = "https://github.com/Axl-Tx0/malvinas-pro-service/releases/download/v1.0.10/MalvinasProService-v1.0.10.apk",
        apkFileName = "MalvinasProService-v1.0.10.apk",
        apkSizeBytes = 15_000_000L,
      )
    val staleGithub =
      GitHubReleaseUpdater.resolveEffectiveUpdate(
        installedVersionName = "1.0.10",
        installedVersionCode = 1000010L,
        updatesConfig = RemoteUpdatesConfig(githubRepo = "Axl-Tx0/malvinas-pro-service"),
        githubState = GitHubUpdateUiState.UpdateAvailable("1.0.9", sameTagRelease),
      )
    assertNull(staleGithub)
  }
}
