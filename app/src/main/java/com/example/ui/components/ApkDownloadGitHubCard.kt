package com.example.ui.components

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.InstallMobile
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.OpenInBrowser
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.BuildConfig
import com.example.ui.theme.appColors
import com.example.util.InAppApkDownloader
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

private const val GITHUB_PREFS = "jmhss_github_prefs"
private const val KEY_GITHUB_REPO = "github_repo_slug"
private const val KEY_SHARED_URL = "saved_shared_portal_url"

fun normalizeGitHubRepoSlug(rawInput: String): String {
  val trimmed = rawInput.trim()
    .removePrefix("https://")
    .removePrefix("http://")
    .removePrefix("www.")
    .removePrefix("github.com/")
    .trim('/')
  val parts = trimmed.split('/').filter { it.isNotBlank() }
  return if (parts.size >= 2) "${parts[0]}/${parts[1]}" else trimmed
}

private fun formatMegabytes(bytes: Long): String {
  val mb = bytes / (1024.0 * 1024.0)
  return String.format(Locale.US, "%.1f MB", mb)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ApkDownloadGitHubCard(
  modifier: Modifier = Modifier,
  initialSharedUrl: String? = null,
  onConsumeInitialSharedUrl: () -> Unit = {}
) {
  val context = LocalContext.current
  val clipboard = LocalClipboardManager.current
  val coroutineScope = rememberCoroutineScope()
  val colors = MaterialTheme.appColors
  val isDemo = BuildConfig.IS_DEMO_MODE
  val apkFileName = if (isDemo) InAppApkDownloader.DEMO_APK_FILE else InAppApkDownloader.REAL_APK_FILE
  val defaultDirectApkUrl = InAppApkDownloader.OFFICIAL_DEV_PORTAL + apkFileName

  val prefs = remember { context.getSharedPreferences(GITHUB_PREFS, Context.MODE_PRIVATE) }
  var savedRepoSlug by remember { mutableStateOf(prefs.getString(KEY_GITHUB_REPO, "") ?: "") }
  var savedSharedUrl by remember {
    val stored = prefs.getString(KEY_SHARED_URL, InAppApkDownloader.OFFICIAL_DEV_PORTAL)
    val initial = if (stored.isNullOrBlank() || stored == InAppApkDownloader.OFFICIAL_SHARED_PORTAL) {
      InAppApkDownloader.OFFICIAL_DEV_PORTAL
    } else {
      stored
    }
    mutableStateOf(initial)
  }

  var showGitHubDialog by remember { mutableStateOf(false) }
  var showSharedLinkDialog by remember { mutableStateOf(false) }
  var showInAppBrowserUrl by remember { mutableStateOf<String?>(null) }
  var showDownloadGuideDialog by remember { mutableStateOf(false) }

  // Shared in-app download state
  var downloadJob by remember { mutableStateOf<Job?>(null) }
  var isDownloading by remember { mutableStateOf(false) }
  var downloadProgressFraction by remember { mutableFloatStateOf(0f) }
  var downloadStatusText by remember { mutableStateOf<String?>(null) }
  var browserChallengeUrl by remember { mutableStateOf<String?>(null) }
  var downloadedApkFile by remember(apkFileName) {
    mutableStateOf<File?>(InAppApkDownloader.getDownloadedApkIfValid(context, apkFileName))
  }

  fun triggerInstall(file: File) {
    when (val installRes = InAppApkDownloader.installApkFile(context, file)) {
      InAppApkDownloader.InstallOutcome.LaunchedInstaller -> {
        Toast.makeText(context, "Opening Android APK installer for ${file.name}...", Toast.LENGTH_SHORT).show()
      }
      InAppApkDownloader.InstallOutcome.NeedsUnknownSourcesPermission -> {
        Toast.makeText(
          context,
          "Allow 'Install unknown apps' for JMHSS, then tap Install APK again.",
          Toast.LENGTH_LONG
        ).show()
      }
      is InAppApkDownloader.InstallOutcome.Error -> {
        Toast.makeText(context, installRes.message, Toast.LENGTH_LONG).show()
      }
    }
  }

  fun startInAppDownload(
    sourceUrl: String,
    targetIsDemo: Boolean,
    cookieHeader: String? = null
  ) {
    downloadJob?.cancel()
    val targets = InAppApkDownloader.resolveSharedApkTargets(sourceUrl, targetIsDemo)
    isDownloading = true
    downloadProgressFraction = 0f
    browserChallengeUrl = null
    downloadStatusText = "Connecting to ${Uri.parse(targets.primaryApkUrl).host ?: "server"}..."

    downloadJob = coroutineScope.launch {
      val outcome = InAppApkDownloader.downloadApkWithFallbacks(
        context = context,
        targets = targets,
        extraCookie = cookieHeader,
        onProgress = { progress ->
          val total = progress.totalBytes
          if (total > 0L) {
            downloadProgressFraction = (progress.downloadedBytes.toFloat() / total.toFloat()).coerceIn(0f, 1f)
            downloadStatusText = "${formatMegabytes(progress.downloadedBytes)} / ${formatMegabytes(total)} · ${progress.speedKbps} KB/s"
          } else {
            downloadStatusText = "Downloaded ${formatMegabytes(progress.downloadedBytes)} · ${progress.speedKbps} KB/s"
          }
        }
      )
      isDownloading = false
      when (outcome) {
        is InAppApkDownloader.DownloadOutcome.Success -> {
          downloadedApkFile = outcome.file
          downloadProgressFraction = 1f
          downloadStatusText = "Ready to install: ${outcome.file.name} (${formatMegabytes(outcome.sizeBytes)})"
          triggerInstall(outcome.file)
        }
        is InAppApkDownloader.DownloadOutcome.RequiresBrowserSession -> {
          browserChallengeUrl = outcome.portalUrl
          downloadStatusText = outcome.reason
        }
        is InAppApkDownloader.DownloadOutcome.Error -> {
          downloadStatusText = outcome.message
        }
      }
    }
  }

  LaunchedEffect(initialSharedUrl) {
    if (!initialSharedUrl.isNullOrBlank()) {
      savedSharedUrl = initialSharedUrl
      prefs.edit().putString(KEY_SHARED_URL, initialSharedUrl).apply()
      showSharedLinkDialog = true
      onConsumeInitialSharedUrl()
    }
  }

  PremiumCard(modifier = modifier.testTag("chrome_download_card")) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Column(modifier = Modifier.weight(1f)) {
        SectionHeader(
          title = "Direct APK & GitHub Download",
          subtitle = if (isDemo) {
            "Interactive Demo Build · Download via Shared Link or GitHub inside app"
          } else {
            "Real Working App · Download & install via Shared Link or GitHub"
          },
          icon = Icons.Outlined.Download
        )
      }
      StatusBadgePill(
        text = if (isDemo) "Demo" else "Real App",
        tone = if (isDemo) BadgeTone.WARNING else BadgeTone.SUCCESS
      )
    }

    if (isDownloading || downloadStatusText != null) {
      Spacer(modifier = Modifier.height(10.dp))
      PremiumSubCard(contentPadding = PaddingValues(10.dp)) {
        if (isDownloading) {
          if (downloadProgressFraction > 0f) {
            LinearProgressIndicator(
              progress = { downloadProgressFraction },
              modifier = Modifier.fillMaxWidth()
            )
          } else {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
          }
          Spacer(modifier = Modifier.height(6.dp))
        }
        Text(
          text = downloadStatusText ?: "",
          style = MaterialTheme.typography.bodySmall,
          color = if (browserChallengeUrl != null) colors.warning else colors.textPrimary
        )
        if (browserChallengeUrl != null) {
          Spacer(modifier = Modifier.height(8.dp))
          PremiumPrimaryButton(
            text = "Open Shared Link in App Browser",
            onClick = { showInAppBrowserUrl = browserChallengeUrl },
            icon = Icons.Outlined.OpenInBrowser,
            modifier = Modifier.fillMaxWidth()
          )
        } else if (!isDownloading && downloadedApkFile != null) {
          Spacer(modifier = Modifier.height(8.dp))
          PremiumPrimaryButton(
            text = "Install ${downloadedApkFile!!.name}",
            onClick = { triggerInstall(downloadedApkFile!!) },
            icon = Icons.Outlined.InstallMobile,
            modifier = Modifier.fillMaxWidth()
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      PremiumPrimaryButton(
        text = "Shared Link",
        onClick = { showSharedLinkDialog = true },
        icon = Icons.Outlined.Link,
        modifier = Modifier
          .weight(1f)
          .testTag("direct_apk_download_btn")
      )

      PremiumSecondaryButton(
        text = "GitHub APK",
        onClick = { showGitHubDialog = true },
        icon = Icons.Outlined.CloudDownload,
        modifier = Modifier
          .weight(1f)
          .testTag("github_apk_download_btn")
      )
    }

    Spacer(modifier = Modifier.height(8.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      PremiumSecondaryButton(
        text = "Share Link",
        onClick = {
          val folder = if (isDemo) "demo-app" else "real-app"
          val apkLabel = if (isDemo) "Demo App APK" else "Real Working APK"
          val ghLine = if (savedRepoSlug.contains('/')) {
            "\nGitHub Direct APK ($folder/): https://github.com/$savedRepoSlug/raw/main/$folder/$apkFileName\nGitHub Latest Release: https://github.com/$savedRepoSlug/releases/latest/download/$apkFileName"
          } else {
            ""
          }
          val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
              Intent.EXTRA_SUBJECT,
              "Jayanthi Matric Higher Secondary School Android App Download"
            )
            putExtra(
              Intent.EXTRA_TEXT,
              "Download the official Jayanthi Matric Higher Secondary School (JMHSS) Android App:\n\nDownload Portal: ${InAppApkDownloader.OFFICIAL_DEV_PORTAL}\n$apkLabel: $defaultDirectApkUrl$ghLine"
            )
          }
          context.startActivity(Intent.createChooser(shareIntent, "Share JMHSS APK Download Link"))
        },
        icon = Icons.Outlined.Share,
        modifier = Modifier
          .weight(1f)
          .testTag("share_apk_btn")
      )

      PremiumSecondaryButton(
        text = "Install Guide",
        onClick = { showDownloadGuideDialog = true },
        icon = Icons.Outlined.Language,
        modifier = Modifier
          .weight(1f)
          .testTag("how_to_install_btn")
      )
    }
  }

  // Complete In-App Shared Link Downloader Dialog
  if (showSharedLinkDialog) {
    var linkInput by remember(savedSharedUrl) { mutableStateOf(savedSharedUrl) }
    var targetIsDemo by remember { mutableStateOf(isDemo) }
    val resolvedTargets = remember(linkInput, targetIsDemo) {
      InAppApkDownloader.resolveSharedApkTargets(linkInput, targetIsDemo)
    }
    val readyFile = remember(resolvedTargets.fileName, downloadedApkFile, isDownloading) {
      InAppApkDownloader.getDownloadedApkIfValid(context, resolvedTargets.fileName)
    }

    Dialog(onDismissRequest = { showSharedLinkDialog = false }) {
      Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = colors.cardBackground),
        border = BorderStroke(1.dp, colors.border),
        modifier = Modifier
          .fillMaxWidth()
          .padding(4.dp)
      ) {
        Column(
          modifier = Modifier
            .padding(20.dp)
            .verticalScroll(rememberScrollState())
        ) {
          DialogHeader(
            title = "Download from Shared Link",
            subtitle = "Download & install Android APK directly through this app",
            icon = Icons.Outlined.Link,
            onClose = { showSharedLinkDialog = false },
            closeIcon = Icons.Outlined.Close
          )

          Spacer(modifier = Modifier.height(12.dp))

          Text(
            text = "App Edition",
            style = MaterialTheme.typography.labelMedium,
            color = colors.textSecondary
          )
          Spacer(modifier = Modifier.height(6.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            FilterChip(
              selected = !targetIsDemo,
              onClick = { targetIsDemo = false },
              label = { Text("Real Working App") },
              leadingIcon = if (!targetIsDemo) {
                { Icon(Icons.Outlined.CheckCircle, contentDescription = null) }
              } else null,
              modifier = Modifier.testTag("edition_real_chip")
            )
            FilterChip(
              selected = targetIsDemo,
              onClick = { targetIsDemo = true },
              label = { Text("Demo App") },
              leadingIcon = if (targetIsDemo) {
                { Icon(Icons.Outlined.CheckCircle, contentDescription = null) }
              } else null,
              modifier = Modifier.testTag("edition_demo_chip")
            )
          }

          Spacer(modifier = Modifier.height(10.dp))

          OutlinedTextField(
            value = linkInput,
            onValueChange = { linkInput = it },
            label = { Text("Shared Link (AI Studio, GitHub, Drive, or .apk URL)") },
            placeholder = { Text(InAppApkDownloader.OFFICIAL_DEV_PORTAL) },
            singleLine = true,
            colors = premiumOutlinedTextFieldColors(),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("shared_link_input")
          )

          Spacer(modifier = Modifier.height(8.dp))

          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            FilterChip(
              selected = linkInput.contains("ais-dev-"),
              onClick = { linkInput = InAppApkDownloader.OFFICIAL_DEV_PORTAL },
              label = { Text("Live Server (Recommended)") }
            )
            FilterChip(
              selected = linkInput.contains("ais-pre-"),
              onClick = { linkInput = InAppApkDownloader.OFFICIAL_SHARED_PORTAL },
              label = { Text("Shared Link") }
            )
            if (savedRepoSlug.contains('/')) {
              FilterChip(
                selected = linkInput.contains(savedRepoSlug),
                onClick = { linkInput = "https://github.com/$savedRepoSlug" },
                label = { Text("GitHub Repo") }
              )
            }
            FilterChip(
              selected = false,
              onClick = {
                val pasted = clipboard.getText()?.text?.trim().orEmpty()
                if (pasted.isNotBlank()) {
                  linkInput = pasted
                  Toast.makeText(context, "Pasted shared link", Toast.LENGTH_SHORT).show()
                } else {
                  Toast.makeText(context, "Clipboard is empty", Toast.LENGTH_SHORT).show()
                }
              },
              label = { Text("Paste") }
            )
          }

          Spacer(modifier = Modifier.height(10.dp))

          PremiumSubCard(contentPadding = PaddingValues(12.dp)) {
            Text(
              text = "Target File: ${resolvedTargets.fileName}",
              style = MaterialTheme.typography.titleSmall,
              color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = resolvedTargets.primaryApkUrl,
              style = MaterialTheme.typography.labelSmall,
              color = colors.textSecondary
            )
          }

          if (isDownloading || downloadStatusText != null) {
            Spacer(modifier = Modifier.height(10.dp))
            PremiumSubCard(contentPadding = PaddingValues(12.dp)) {
              if (isDownloading) {
                if (downloadProgressFraction > 0f) {
                  LinearProgressIndicator(
                    progress = { downloadProgressFraction },
                    modifier = Modifier.fillMaxWidth()
                  )
                } else {
                  LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
                Spacer(modifier = Modifier.height(6.dp))
              }
              Text(
                text = downloadStatusText ?: "",
                style = MaterialTheme.typography.bodySmall,
                color = if (browserChallengeUrl != null) colors.warning else colors.textPrimary
              )
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          if (isDownloading) {
            PremiumSecondaryButton(
              text = "Cancel Active Download",
              onClick = {
                downloadJob?.cancel()
                isDownloading = false
                downloadStatusText = "Download cancelled."
              },
              icon = Icons.Outlined.Close,
              modifier = Modifier.fillMaxWidth()
            )
          } else {
            PremiumPrimaryButton(
              text = "Download & Install in App",
              onClick = {
                val cleaned = InAppApkDownloader.normalizeUrlInput(linkInput)
                  .ifBlank { InAppApkDownloader.OFFICIAL_SHARED_PORTAL }
                linkInput = cleaned
                savedSharedUrl = cleaned
                prefs.edit().putString(KEY_SHARED_URL, cleaned).apply()
                startInAppDownload(cleaned, targetIsDemo)
              },
              icon = Icons.Outlined.Download,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("in_app_download_btn")
            )
          }

          if (!isDownloading && readyFile != null) {
            Spacer(modifier = Modifier.height(8.dp))
            PremiumPrimaryButton(
              text = "Install Downloaded APK (${formatMegabytes(readyFile.length())})",
              onClick = { triggerInstall(readyFile) },
              icon = Icons.Outlined.InstallMobile,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("install_apk_btn")
            )
          }

          Spacer(modifier = Modifier.height(8.dp))

          PremiumSecondaryButton(
            text = "Open Shared Link in App Browser",
            onClick = {
              val portalToOpen = browserChallengeUrl ?: resolvedTargets.portalPageUrl
              savedSharedUrl = InAppApkDownloader.normalizeUrlInput(linkInput)
                .ifBlank { InAppApkDownloader.OFFICIAL_SHARED_PORTAL }
              prefs.edit().putString(KEY_SHARED_URL, savedSharedUrl).apply()
              showSharedLinkDialog = false
              showInAppBrowserUrl = portalToOpen
            },
            icon = Icons.Outlined.OpenInBrowser,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("in_app_browser_btn")
          )

          Spacer(modifier = Modifier.height(8.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            PremiumSecondaryButton(
              text = "System Download",
              onClick = {
                val res = InAppApkDownloader.enqueueSystemDownloadManager(
                  context = context,
                  url = resolvedTargets.primaryApkUrl,
                  fileName = resolvedTargets.fileName
                )
                res.onSuccess {
                  Toast.makeText(
                    context,
                    "Queued ${resolvedTargets.fileName} in Android Downloads.",
                    Toast.LENGTH_LONG
                  ).show()
                }.onFailure { err ->
                  Toast.makeText(
                    context,
                    "System download failed: ${err.localizedMessage}. Opening App Browser instead.",
                    Toast.LENGTH_LONG
                  ).show()
                  showSharedLinkDialog = false
                  showInAppBrowserUrl = resolvedTargets.portalPageUrl
                }
              },
              icon = Icons.Outlined.CloudDownload,
              modifier = Modifier.weight(1f)
            )
            PremiumSecondaryButton(
              text = "Copy APK URL",
              onClick = {
                clipboard.setText(AnnotatedString(resolvedTargets.primaryApkUrl))
                Toast.makeText(context, "Copied APK URL for 1DM / ADM", Toast.LENGTH_SHORT).show()
              },
              icon = Icons.Outlined.ContentCopy,
              modifier = Modifier.weight(1f)
            )
          }

          Spacer(modifier = Modifier.height(8.dp))

          PremiumSecondaryButton(
            text = "Share / Save This Installed APK (Offline)",
            onClick = {
              val exported = InAppApkDownloader.exportInstalledApk(context, isDemo)
              if (exported != null) {
                downloadedApkFile = exported
                downloadStatusText = "Exported offline copy: ${exported.name} (${formatMegabytes(exported.length())})"
                InAppApkDownloader.shareApkFile(context, exported)
              } else {
                Toast.makeText(context, "Unable to read installed APK package.", Toast.LENGTH_SHORT).show()
              }
            },
            icon = Icons.Outlined.Share,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("export_offline_apk_btn")
          )

          Spacer(modifier = Modifier.height(10.dp))

          PremiumSecondaryButton(
            text = "Close",
            onClick = { showSharedLinkDialog = false },
            modifier = Modifier.fillMaxWidth()
          )
        }
      }
    }
  }

  // Cookie-Aware In-App WebView Portal & APK Download Capturer
  showInAppBrowserUrl?.let { targetWebUrl ->
    InAppPortalWebViewDialog(
      initialUrl = targetWebUrl,
      onDismiss = { showInAppBrowserUrl = null },
      onApkUrlTriggered = { apkUrl, fileName, cookieHeader ->
        showInAppBrowserUrl = null
        showSharedLinkDialog = true
        val demoTarget = fileName.contains("Demo", ignoreCase = true)
        startInAppDownload(apkUrl, demoTarget, cookieHeader)
      },
      onOpenExternal = { currentUrl ->
        try {
          context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(currentUrl)))
        } catch (_: Exception) {
          Toast.makeText(context, currentUrl, Toast.LENGTH_LONG).show()
        }
      }
    )
  }

  if (showGitHubDialog) {
    var repoInput by remember(savedRepoSlug) { mutableStateOf(savedRepoSlug) }
    val normalized = normalizeGitHubRepoSlug(repoInput)
    val hasValidRepo = normalized.contains('/') && normalized.split('/').size == 2
    val folder = if (isDemo) "demo-app" else "real-app"
    val rawGithubApkUrl = if (hasValidRepo) "https://github.com/$normalized/raw/main/$folder/$apkFileName" else ""
    val releaseGithubApkUrl = if (hasValidRepo) "https://github.com/$normalized/releases/latest/download/$apkFileName" else ""
    val folderTreeUrl = if (hasValidRepo) "https://github.com/$normalized/tree/main/$folder" else ""
    val actionsUrl = if (hasValidRepo) "https://github.com/$normalized/actions" else ""

    Dialog(onDismissRequest = { showGitHubDialog = false }) {
      Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = colors.cardBackground),
        border = BorderStroke(1.dp, colors.border),
        modifier = Modifier
          .fillMaxWidth()
          .padding(4.dp)
      ) {
        Column(
          modifier = Modifier
            .padding(20.dp)
            .verticalScroll(rememberScrollState())
        ) {
          DialogHeader(
            title = "GitHub Direct APK Download",
            subtitle = "Fast CDN APK download after Push to GitHub",
            icon = Icons.Outlined.CloudDownload,
            onClose = { showGitHubDialog = false },
            closeIcon = Icons.Outlined.Close
          )

          Spacer(modifier = Modifier.height(12.dp))

          OutlinedTextField(
            value = repoInput,
            onValueChange = { repoInput = it },
            label = { Text("GitHub Repository (username/repo or URL)") },
            placeholder = { Text("e.g. kiruthik/jmhss-school-app") },
            singleLine = true,
            colors = premiumOutlinedTextFieldColors(),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("github_repo_input")
          )

          Spacer(modifier = Modifier.height(10.dp))

          if (hasValidRepo) {
            PremiumSubCard(contentPadding = PaddingValues(12.dp)) {
              Text(
                text = "Repository: $normalized",
                style = MaterialTheme.typography.titleSmall,
                color = colors.textPrimary
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "Raw APK: $rawGithubApkUrl",
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = "Release APK: $releaseGithubApkUrl",
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary
              )
            }

            Spacer(modifier = Modifier.height(12.dp))

            PremiumPrimaryButton(
              text = "Download & Install in App (GitHub Raw)",
              onClick = {
                prefs.edit().putString(KEY_GITHUB_REPO, normalized).apply()
                savedRepoSlug = normalized
                showGitHubDialog = false
                showSharedLinkDialog = true
                startInAppDownload(rawGithubApkUrl, isDemo)
              },
              icon = Icons.Outlined.Download,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("github_raw_download_btn")
            )

            Spacer(modifier = Modifier.height(8.dp))

            PremiumSecondaryButton(
              text = "Download GitHub Latest Release",
              onClick = {
                prefs.edit().putString(KEY_GITHUB_REPO, normalized).apply()
                savedRepoSlug = normalized
                showGitHubDialog = false
                showSharedLinkDialog = true
                startInAppDownload(releaseGithubApkUrl, isDemo)
              },
              icon = Icons.Outlined.CloudDownload,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("github_release_download_btn")
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              PremiumSecondaryButton(
                text = "Copy URL",
                onClick = {
                  prefs.edit().putString(KEY_GITHUB_REPO, normalized).apply()
                  savedRepoSlug = normalized
                  clipboard.setText(AnnotatedString(rawGithubApkUrl))
                  Toast.makeText(context, "Copied GitHub APK URL", Toast.LENGTH_SHORT).show()
                },
                icon = Icons.Outlined.ContentCopy,
                modifier = Modifier.weight(1f)
              )
              PremiumSecondaryButton(
                text = "Actions CI",
                onClick = {
                  prefs.edit().putString(KEY_GITHUB_REPO, normalized).apply()
                  savedRepoSlug = normalized
                  try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(actionsUrl)))
                  } catch (_: Exception) {}
                },
                icon = Icons.Outlined.OpenInBrowser,
                modifier = Modifier.weight(1f)
              )
            }

            Spacer(modifier = Modifier.height(8.dp))

            PremiumSecondaryButton(
              text = "Open /$folder Folder on GitHub",
              onClick = {
                prefs.edit().putString(KEY_GITHUB_REPO, normalized).apply()
                savedRepoSlug = normalized
                try {
                  context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(folderTreeUrl)))
                } catch (_: Exception) {}
              },
              icon = Icons.Outlined.OpenInBrowser,
              modifier = Modifier.fillMaxWidth()
            )
          } else {
            PremiumSubCard(contentPadding = PaddingValues(12.dp)) {
              Text(
                text = "Push this project via AI Studio's Push to GitHub button, then enter your GitHub username/repo above to download $apkFileName directly from GitHub's global CDN inside this app.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary
              )
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          PremiumSecondaryButton(
            text = "Close",
            onClick = { showGitHubDialog = false },
            modifier = Modifier.fillMaxWidth()
          )
        }
      }
    }
  }

  if (showDownloadGuideDialog) {
    Dialog(onDismissRequest = { showDownloadGuideDialog = false }) {
      Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = colors.cardBackground),
        border = BorderStroke(1.dp, colors.border),
        modifier = Modifier
          .fillMaxWidth()
          .padding(4.dp)
      ) {
        Column(
          modifier = Modifier
            .padding(20.dp)
            .verticalScroll(rememberScrollState())
        ) {
          DialogHeader(
            title = "Shared Link & GitHub APK Guide",
            subtitle = "Jayanthi Matric Hr. Sec. School",
            icon = Icons.Outlined.Download,
            onClose = { showDownloadGuideDialog = false },
            closeIcon = Icons.Outlined.Close
          )

          Spacer(modifier = Modifier.height(12.dp))

          val steps = listOf(
            "1. Tap 'Shared Link' on this card, paste any AI Studio shared link, GitHub URL, or direct APK link, and tap 'Download & Install in App'.",
            "2. If a shared link asks you to sign in with Google, tap 'Open Shared Link in App Browser' — once you tap any Download APK button there, this app downloads and installs it automatically.",
            "3. Push to GitHub includes both /real-app/JMHSS-Real-App.apk and /demo-app/JMHSS-Demo-App.apk plus .github/workflows/build-real-apk.yml.",
            "4. When Android prompts for unknown apps from JMHSS, allow installation and tap Install."
          )

          steps.forEach { step ->
            Text(
              text = step,
              style = MaterialTheme.typography.bodySmall,
              color = colors.textSecondary,
              modifier = Modifier.padding(vertical = 4.dp)
            )
          }

          Spacer(modifier = Modifier.height(14.dp))

          PremiumPrimaryButton(
            text = "Understood",
            onClick = { showDownloadGuideDialog = false },
            modifier = Modifier
              .fillMaxWidth()
              .testTag("close_download_guide_btn")
          )
        }
      }
    }
  }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun InAppPortalWebViewDialog(
  initialUrl: String,
  onDismiss: () -> Unit,
  onApkUrlTriggered: (apkUrl: String, fileName: String, cookieHeader: String?) -> Unit,
  onOpenExternal: (String) -> Unit
) {
  val colors = MaterialTheme.appColors
  var currentUrl by remember(initialUrl) { mutableStateOf(initialUrl) }
  var loadProgress by remember { mutableFloatStateOf(0f) }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false)
  ) {
    Card(
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(containerColor = colors.cardBackground),
      border = BorderStroke(1.dp, colors.border),
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp)
    ) {
      Column(modifier = Modifier.padding(14.dp)) {
        DialogHeader(
          title = "In-App Shared Portal",
          subtitle = currentUrl.take(48),
          icon = Icons.Outlined.OpenInBrowser,
          onClose = onDismiss,
          closeIcon = Icons.Outlined.Close
        )

        if (loadProgress in 0.01f..0.99f) {
          Spacer(modifier = Modifier.height(6.dp))
          LinearProgressIndicator(
            progress = { loadProgress },
            modifier = Modifier.fillMaxWidth()
          )
        }

        Spacer(modifier = Modifier.height(8.dp))

        AndroidView(
          factory = { ctx ->
            WebView(ctx).apply {
              val cookieMgr = CookieManager.getInstance()
              cookieMgr.setAcceptCookie(true)
              cookieMgr.setAcceptThirdPartyCookies(this, true)
              settings.javaScriptEnabled = true
              settings.domStorageEnabled = true
              settings.loadsImagesAutomatically = true
              settings.useWideViewPort = true
              settings.loadWithOverviewMode = true
              webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                  loadProgress = newProgress / 100f
                }
              }
              webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                  view: WebView?,
                  request: WebResourceRequest?
                ): Boolean {
                  val reqUrl = request?.url?.toString() ?: return false
                  currentUrl = reqUrl
                  if (reqUrl.lowercase().contains(".apk")) {
                    val cookies = runCatching { CookieManager.getInstance().getCookie(reqUrl) }.getOrNull()
                    val name = Uri.parse(reqUrl).lastPathSegment?.takeIf { it.endsWith(".apk", true) }
                      ?: InAppApkDownloader.REAL_APK_FILE
                    onApkUrlTriggered(reqUrl, name, cookies)
                    return true
                  }
                  return false
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                  if (!url.isNullOrBlank()) currentUrl = url
                }
              }
              setDownloadListener { url, _, contentDisposition, _, _ ->
                val cookies = runCatching { CookieManager.getInstance().getCookie(url) }.getOrNull()
                val fileName = when {
                  url.contains("Demo", ignoreCase = true) -> InAppApkDownloader.DEMO_APK_FILE
                  contentDisposition?.contains("Demo", ignoreCase = true) == true -> InAppApkDownloader.DEMO_APK_FILE
                  else -> Uri.parse(url).lastPathSegment?.takeIf { it.endsWith(".apk", true) }
                    ?: InAppApkDownloader.REAL_APK_FILE
                }
                onApkUrlTriggered(url, fileName, cookies)
              }
              loadUrl(initialUrl)
            }
          },
          modifier = Modifier
            .fillMaxWidth()
            .height(440.dp)
            .testTag("in_app_portal_webview")
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          PremiumPrimaryButton(
            text = "Download Real APK Now",
            onClick = {
              val base = currentUrl.substringBefore('?').substringBefore('#')
              val targetUrl = if (base.endsWith(".apk", ignoreCase = true)) {
                base
              } else {
                val folderRoot = if (base.endsWith(".html", true)) base.substringBeforeLast('/') + "/"
                else if (base.endsWith("/")) base else "$base/"
                folderRoot + InAppApkDownloader.REAL_APK_FILE
              }
              val cookies = runCatching { CookieManager.getInstance().getCookie(targetUrl) }.getOrNull()
              onApkUrlTriggered(targetUrl, InAppApkDownloader.REAL_APK_FILE, cookies)
            },
            icon = Icons.Outlined.Download,
            modifier = Modifier.weight(1f)
          )
          PremiumSecondaryButton(
            text = "External Browser",
            onClick = { onOpenExternal(currentUrl) },
            icon = Icons.Outlined.OpenInBrowser,
            modifier = Modifier.weight(1f)
          )
        }
      }
    }
  }
}
