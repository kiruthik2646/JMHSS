package com.example.util

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import android.webkit.CookieManager
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

object InAppApkDownloader {

  const val OFFICIAL_SHARED_PORTAL = "https://ais-pre-rfqoyo2whu73gsqmvuxmy4-785768679469.asia-northeast1.run.app/"
  const val OFFICIAL_DEV_PORTAL = "https://ais-dev-rfqoyo2whu73gsqmvuxmy4-785768679469.asia-northeast1.run.app/"
  const val REAL_APK_FILE = "JMHSS-Real-App.apk"
  const val DEMO_APK_FILE = "JMHSS-Demo-App.apk"

  data class ResolvedApkTargets(
    val primaryApkUrl: String,
    val fallbackApkUrls: List<String>,
    val portalPageUrl: String,
    val fileName: String
  )

  data class DownloadProgress(
    val downloadedBytes: Long,
    val totalBytes: Long,
    val speedKbps: Long
  )

  sealed interface DownloadOutcome {
    data class Success(val file: File, val sizeBytes: Long) : DownloadOutcome
    data class RequiresBrowserSession(
      val portalUrl: String,
      val statusCode: Int,
      val reason: String
    ) : DownloadOutcome
    data class Error(val message: String) : DownloadOutcome
  }

  sealed interface InstallOutcome {
    data object LaunchedInstaller : InstallOutcome
    data object NeedsUnknownSourcesPermission : InstallOutcome
    data class Error(val message: String) : InstallOutcome
  }

  fun normalizeUrlInput(rawInput: String): String {
    val trimmed = rawInput.trim()
    if (trimmed.isBlank()) return ""
    if (trimmed.startsWith("http://", ignoreCase = true) ||
      trimmed.startsWith("https://", ignoreCase = true)
    ) {
      return trimmed
    }
    val bareSegments = trimmed.trim('/').split('/').filter { it.isNotBlank() }
    if (!trimmed.contains('.') && bareSegments.size >= 2) {
      return "https://github.com/${bareSegments[0]}/${bareSegments[1]}"
    }
    return "https://$trimmed"
  }

  fun resolveSharedApkTargets(rawInput: String, isDemo: Boolean): ResolvedApkTargets {
    val fileName = if (isDemo) DEMO_APK_FILE else REAL_APK_FILE
    val folder = if (isDemo) "demo-app" else "real-app"
    val normalized = normalizeUrlInput(rawInput).ifBlank { OFFICIAL_DEV_PORTAL }

    val uri = runCatching { Uri.parse(normalized) }.getOrNull()
    val host = uri?.host?.lowercase().orEmpty()
    val path = uri?.path.orEmpty()

    // 1. Direct .apk URL
    if (path.lowercase().endsWith(".apk")) {
      val rootBase = if (uri != null && uri.scheme != null && uri.host != null) {
        "${uri.scheme}://${uri.host}/"
      } else {
        OFFICIAL_SHARED_PORTAL
      }
      return ResolvedApkTargets(
        primaryApkUrl = normalized,
        fallbackApkUrls = listOf("$OFFICIAL_SHARED_PORTAL$fileName"),
        portalPageUrl = rootBase,
        fileName = path.substringAfterLast('/').ifBlank { fileName }
      )
    }

    // 2. Google Drive share link (drive.google.com/file/d/<ID>/view)
    if (host.contains("drive.google.com")) {
      val segments = path.trim('/').split('/')
      val dIndex = segments.indexOf("d")
      val fileId = if (dIndex >= 0 && dIndex + 1 < segments.size) {
        segments[dIndex + 1]
      } else {
        uri?.getQueryParameter("id").orEmpty()
      }
      if (fileId.isNotBlank()) {
        val directDriveUrl = "https://drive.google.com/uc?export=download&id=$fileId"
        return ResolvedApkTargets(
          primaryApkUrl = directDriveUrl,
          fallbackApkUrls = listOf(normalized),
          portalPageUrl = normalized,
          fileName = fileName
        )
      }
    }

    // 3. GitHub repo or folder URL
    if (host.contains("github.com") || (!normalized.contains('.') && normalized.contains('/'))) {
      val cleanPath = path.trim('/')
      val segments = cleanPath.split('/').filter { it.isNotBlank() }
      if (segments.size >= 2) {
        val slug = "${segments[0]}/${segments[1]}"
        val rawUrl = "https://github.com/$slug/raw/main/$folder/$fileName"
        val releaseUrl = "https://github.com/$slug/releases/latest/download/$fileName"
        val portal = "https://github.com/$slug/tree/main/$folder"
        return ResolvedApkTargets(
          primaryApkUrl = rawUrl,
          fallbackApkUrls = listOf(releaseUrl),
          portalPageUrl = portal,
          fileName = fileName
        )
      }
    }

    // 4. Portal / AI Studio shared link (e.g. https://ais-dev-...run.app/ or https://ais-pre-...run.app/)
    val baseNoQuery = normalized.substringBefore('?').substringBefore('#')
    val cleanBase = when {
      baseNoQuery.endsWith(".html", ignoreCase = true) -> baseNoQuery.substringBeforeLast('/') + "/"
      baseNoQuery.endsWith("/") -> baseNoQuery
      else -> "$baseNoQuery/"
    }

    val isAiStudioPortal = cleanBase.contains("ais-dev-", ignoreCase = true) ||
      cleanBase.contains("ais-pre-", ignoreCase = true)

    val primary = if (cleanBase.contains("ais-pre-", ignoreCase = true)) {
      "$OFFICIAL_DEV_PORTAL$fileName"
    } else {
      "$cleanBase$fileName"
    }

    val fallbacks = buildList {
      if (isAiStudioPortal) {
        add("http://10.0.2.2:3000/$fileName")
        add("http://127.0.0.1:3000/$fileName")
        add("$OFFICIAL_DEV_PORTAL$fileName")
      }
      if (cleanBase != OFFICIAL_DEV_PORTAL) {
        add("$cleanBase$fileName")
      }
    }.distinct().filter { it != primary }

    return ResolvedApkTargets(
      primaryApkUrl = primary,
      fallbackApkUrls = fallbacks,
      portalPageUrl = if (cleanBase.contains("ais-pre-", ignoreCase = true)) OFFICIAL_DEV_PORTAL else cleanBase,
      fileName = fileName
    )
  }

  fun getDownloadedApkIfValid(context: Context, fileName: String): File? {
    val dir = File(context.filesDir, "apk_downloads")
    val file = File(dir, fileName)
    return if (file.exists() && file.length() > 100_000L && hasZipMagicBytes(file)) file else null
  }

  private fun hasZipMagicBytes(file: File): Boolean {
    return try {
      file.inputStream().use { input ->
        val header = ByteArray(4)
        val read = input.read(header)
        read >= 4 &&
          header[0] == 0x50.toByte() &&
          header[1] == 0x4B.toByte() &&
          header[2] == 0x03.toByte() &&
          header[3] == 0x04.toByte()
      }
    } catch (_: Exception) {
      false
    }
  }

  suspend fun downloadApkWithFallbacks(
    context: Context,
    targets: ResolvedApkTargets,
    extraCookie: String? = null,
    onProgress: (DownloadProgress) -> Unit
  ): DownloadOutcome = withContext(Dispatchers.IO) {
    val urlsToTry = listOf(targets.primaryApkUrl) + targets.fallbackApkUrls
    var lastBrowserChallenge: DownloadOutcome.RequiresBrowserSession? = null
    var lastError: String? = null

    for (candidateUrl in urlsToTry) {
      if (!isActive) return@withContext DownloadOutcome.Error("Download cancelled.")
      when (val outcome = downloadSingleUrl(context, candidateUrl, targets.fileName, targets.portalPageUrl, extraCookie, onProgress)) {
        is DownloadOutcome.Success -> return@withContext outcome
        is DownloadOutcome.RequiresBrowserSession -> {
          if (lastBrowserChallenge == null) lastBrowserChallenge = outcome
        }
        is DownloadOutcome.Error -> {
          lastError = outcome.message
        }
      }
    }

    lastBrowserChallenge ?: DownloadOutcome.Error(lastError ?: "Could not download APK from the shared link.")
  }

  private suspend fun downloadSingleUrl(
    context: Context,
    urlString: String,
    fileName: String,
    portalFallbackUrl: String,
    extraCookie: String?,
    onProgress: (DownloadProgress) -> Unit
  ): DownloadOutcome = withContext(Dispatchers.IO) {
    var currentUrl = urlString
    var redirects = 0
    val maxRedirects = 6
    var connection: HttpURLConnection? = null

    try {
      while (redirects < maxRedirects) {
        val url = URL(currentUrl)
        val conn = (url.openConnection() as HttpURLConnection).apply {
          instanceFollowRedirects = false
          connectTimeout = 20_000
          readTimeout = 30_000
          requestMethod = "GET"
          setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14) JMHSS-AppDownloader/1.0")
          setRequestProperty("Accept", "application/vnd.android.package-archive,application/octet-stream,*/*")
          val webCookie = runCatching { CookieManager.getInstance().getCookie(currentUrl) }.getOrNull()
          val combinedCookie = listOfNotNull(
            webCookie?.takeIf { it.isNotBlank() },
            extraCookie?.takeIf { it.isNotBlank() }
          ).joinToString("; ")
          if (combinedCookie.isNotBlank()) {
            setRequestProperty("Cookie", combinedCookie)
          }
        }
        conn.connect()
        val code = conn.responseCode
        if (code in listOf(
            HttpURLConnection.HTTP_MOVED_PERM,
            HttpURLConnection.HTTP_MOVED_TEMP,
            HttpURLConnection.HTTP_SEE_OTHER,
            307,
            308
          )
        ) {
          val location = conn.getHeaderField("Location")
          conn.disconnect()
          if (location.isNullOrBlank()) {
            return@withContext DownloadOutcome.Error("Redirect missing Location header ($code).")
          }
          currentUrl = URL(url, location).toString()
          redirects++
          continue
        }
        connection = conn
        break
      }

      val activeConn = connection
        ?: return@withContext DownloadOutcome.Error("Too many redirects while resolving shared link.")

      val code = activeConn.responseCode
      val contentType = activeConn.contentType?.lowercase().orEmpty()

      if (code in 401..403 || (code in 200..299 && contentType.contains("text/html"))) {
        activeConn.disconnect()
        return@withContext DownloadOutcome.RequiresBrowserSession(
          portalUrl = if (currentUrl.contains("accounts.google.com")) portalFallbackUrl else portalFallbackUrl,
          statusCode = code,
          reason = if (code in 401..403) {
            "Shared link requires your Google / browser session to authorize the APK download."
          } else {
            "The shared link returned a web page instead of a raw APK file. Open it in the In-App Browser below to download directly."
          }
        )
      }

      if (code !in 200..299) {
        activeConn.disconnect()
        return@withContext DownloadOutcome.Error("Server returned HTTP $code for $fileName.")
      }

      val totalBytes = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
        activeConn.contentLengthLong
      } else {
        activeConn.contentLength.toLong()
      }

      val downloadsDir = File(context.filesDir, "apk_downloads").apply { mkdirs() }
      val partFile = File(downloadsDir, "$fileName.part")
      val finalFile = File(downloadsDir, fileName)
      if (partFile.exists()) partFile.delete()

      val buffer = ByteArray(16 * 1024)
      var downloaded = 0L
      val startTimeMs = System.currentTimeMillis()
      var lastEmitMs = 0L
      var checkedHeader = false

      activeConn.inputStream.use { input ->
        FileOutputStream(partFile).use { output ->
          while (isActive) {
            val read = input.read(buffer)
            if (read == -1) break
            if (!checkedHeader && read >= 4) {
              checkedHeader = true
              val isZipApk = buffer[0] == 0x50.toByte() &&
                buffer[1] == 0x4B.toByte() &&
                buffer[2] == 0x03.toByte() &&
                buffer[3] == 0x04.toByte()
              if (!isZipApk) {
                val preview = String(buffer, 0, minOf(read, 120)).trimStart()
                if (preview.startsWith("<") || preview.startsWith("{")) {
                  partFile.delete()
                  activeConn.disconnect()
                  return@withContext DownloadOutcome.RequiresBrowserSession(
                    portalUrl = portalFallbackUrl,
                    statusCode = code,
                    reason = "Shared link served an HTML/auth prompt instead of an APK package. Sign in inside the App Browser to download."
                  )
                }
              }
            }
            output.write(buffer, 0, read)
            downloaded += read
            val now = System.currentTimeMillis()
            if (now - lastEmitMs >= 120L) {
              lastEmitMs = now
              val elapsedSec = ((now - startTimeMs) / 1000.0).coerceAtLeast(0.2)
              val kbps = ((downloaded / 1024.0) / elapsedSec).toLong()
              onProgress(DownloadProgress(downloaded, totalBytes, kbps))
            }
          }
          output.flush()
        }
      }
      activeConn.disconnect()

      if (!isActive) {
        partFile.delete()
        return@withContext DownloadOutcome.Error("Download cancelled.")
      }

      if (downloaded < 50_000L || !hasZipMagicBytes(partFile)) {
        partFile.delete()
        return@withContext DownloadOutcome.RequiresBrowserSession(
          portalUrl = portalFallbackUrl,
          statusCode = code,
          reason = "Downloaded response was not a valid Android APK archive. Try opening the link in the In-App Browser."
        )
      }

      if (finalFile.exists()) finalFile.delete()
      if (!partFile.renameTo(finalFile)) {
        partFile.copyTo(finalFile, overwrite = true)
        partFile.delete()
      }

      val elapsedSec = ((System.currentTimeMillis() - startTimeMs) / 1000.0).coerceAtLeast(0.2)
      val finalKbps = ((downloaded / 1024.0) / elapsedSec).toLong()
      onProgress(DownloadProgress(downloaded, downloaded, finalKbps))

      DownloadOutcome.Success(finalFile, finalFile.length())
    } catch (e: Exception) {
      connection?.disconnect()
      DownloadOutcome.Error(e.localizedMessage ?: "Network error while downloading APK.")
    }
  }

  fun enqueueSystemDownloadManager(
    context: Context,
    url: String,
    fileName: String,
    cookieHeader: String? = null
  ): Result<Long> {
    return runCatching {
      val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
      val request = DownloadManager.Request(Uri.parse(url)).apply {
        setTitle(fileName)
        setDescription("Downloading Jayanthi School Android App")
        setMimeType("application/vnd.android.package-archive")
        setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
        setAllowedOverMetered(true)
        setAllowedOverRoaming(true)
        setDestinationInExternalFilesDir(context, Environment.DIRECTORY_DOWNLOADS, fileName)
        val webCookie = runCatching { CookieManager.getInstance().getCookie(url) }.getOrNull()
        val cookie = cookieHeader?.takeIf { it.isNotBlank() } ?: webCookie?.takeIf { it.isNotBlank() }
        if (!cookie.isNullOrBlank()) {
          addRequestHeader("Cookie", cookie)
        }
      }
      dm.enqueue(request)
    }
  }

  fun installApkFile(context: Context, apkFile: File): InstallOutcome {
    return try {
      if (!apkFile.exists() || apkFile.length() < 50_000L) {
        return InstallOutcome.Error("APK file is missing or incomplete.")
      }
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
        !context.packageManager.canRequestPackageInstalls()
      ) {
        val settingsIntent = Intent(
          Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
          Uri.parse("package:${context.packageName}")
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(settingsIntent)
        return InstallOutcome.NeedsUnknownSourcesPermission
      }

      val contentUri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        apkFile
      )
      val installIntent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(contentUri, "application/vnd.android.package-archive")
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      }
      context.startActivity(installIntent)
      InstallOutcome.LaunchedInstaller
    } catch (e: Exception) {
      InstallOutcome.Error(e.localizedMessage ?: "Unable to launch Android APK installer.")
    }
  }

  fun exportInstalledApk(context: Context, isDemo: Boolean): File? {
    return try {
      val sourceApk = context.applicationInfo?.sourceDir?.let { File(it) } ?: return null
      if (!sourceApk.exists() || sourceApk.length() < 50_000L) return null
      val fileName = if (isDemo) DEMO_APK_FILE else REAL_APK_FILE
      val downloadsDir = File(context.filesDir, "apk_downloads").apply { mkdirs() }
      val dest = File(downloadsDir, fileName)
      sourceApk.copyTo(dest, overwrite = true)
      dest
    } catch (_: Exception) {
      null
    }
  }

  fun shareApkFile(context: Context, apkFile: File): Boolean {
    return try {
      if (!apkFile.exists()) return false
      val contentUri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        apkFile
      )
      val intent = Intent(Intent.ACTION_SEND).apply {
        type = "application/vnd.android.package-archive"
        putExtra(Intent.EXTRA_STREAM, contentUri)
        putExtra(Intent.EXTRA_SUBJECT, apkFile.name)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      }
      context.startActivity(
        Intent.createChooser(intent, "Share ${apkFile.name}")
          .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      )
      true
    } catch (_: Exception) {
      false
    }
  }
}
