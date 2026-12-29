package com.example.data

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import java.util.Locale

sealed interface AppUpdateCheckResult {
    data class UpToDate(
        val installedVersionName: String,
        val installedVersionCode: Int,
        val latestVersionName: String,
        val latestVersionCode: Int?,
        val releaseUrl: String
    ) : AppUpdateCheckResult

    data class UpdateAvailable(
        val installedVersionName: String,
        val installedVersionCode: Int,
        val latestVersionName: String,
        val latestVersionCode: Int?,
        val apkSizeBytes: Long,
        val apkUrl: String,
        val releaseUrl: String,
        val notes: String = ""
    ) : AppUpdateCheckResult

    data class Error(val message: String) : AppUpdateCheckResult
}

/**
 * Rate-limit-free GitHub Releases update checker for اُردو قاعدہ (Urdu Qaida).
 *
 * 1. Fetches the static `version.json` asset published on the rolling `latest` release first
 *    (avoids the 60 req/hr unauthenticated GitHub REST API rate limit).
 * 2. Falls back to the GitHub Releases API (`/releases/tags/latest`) only if `version.json`
 *    returns HTTP 404.
 * 3. Strictly allowlists every user-facing download / release link to
 *    `https://github.com/asaboor-gh/Urdu-Qaida/` and uses zero extra Android permissions
 *    (opens the browser/downloader via `ACTION_VIEW`).
 */
object GitHubUpdateChecker {
    const val REPO_OWNER = "asaboor-gh"
    const val REPO_NAME = "Urdu-Qaida"
    const val ALLOWED_URL_PREFIX = "https://github.com/$REPO_OWNER/$REPO_NAME/"
    const val LATEST_RELEASE_URL = "${ALLOWED_URL_PREFIX}releases/latest"
    const val DEFAULT_APK_URL = "${ALLOWED_URL_PREFIX}releases/download/latest/Urdu-Qaida.apk"
    const val VERSION_JSON_URL = "${ALLOWED_URL_PREFIX}releases/download/latest/version.json"
    const val RELEASES_API_URL = "https://api.github.com/repos/$REPO_OWNER/$REPO_NAME/releases/tags/latest"

    private const val MAX_REDIRECTS = 5
    private const val CONNECT_TIMEOUT_MS = 10_000
    private const val READ_TIMEOUT_MS = 10_000
    private const val MAX_RESPONSE_BYTES = 256 * 1024 // 256 KB safety cap

    private val ALLOWED_FETCH_HOSTS = setOf(
        "github.com",
        "api.github.com",
        "objects.githubusercontent.com",
        "release-assets.githubusercontent.com",
        "github-releases.githubusercontent.com"
    )

    private sealed interface FetchResponse {
        data class Ok(val body: String) : FetchResponse
        data object NotFound : FetchResponse
        data class Failure(val message: String) : FetchResponse
    }

    /**
     * Strictly validates any URL before opening it in an external browser or downloader.
     * Only HTTPS URLs under `https://github.com/asaboor-gh/Urdu-Qaida/` with no userinfo,
     * port override, control characters, or path traversal are permitted.
     */
    fun isAllowedGitHubUrl(rawUrl: String?): Boolean {
        if (rawUrl == null || rawUrl.any { it.code < 0x20 || it.code == 0x7F }) return false
        val url = rawUrl.trim()
        if (!url.startsWith(ALLOWED_URL_PREFIX)) return false
        if (url.any { it.isWhitespace() || it == '\\' }) return false
        if (url.contains("..")) return false
        return runCatching {
            val uri = URI(url)
            uri.scheme.equals("https", ignoreCase = true) &&
                uri.host.equals("github.com", ignoreCase = true) &&
                uri.userInfo == null &&
                uri.port == -1 &&
                (uri.rawPath?.startsWith("/$REPO_OWNER/$REPO_NAME/") == true)
        }.getOrDefault(false)
    }

    internal fun isAllowedFetchUrl(rawUrl: String?): Boolean {
        val url = rawUrl?.trim() ?: return false
        if (url.any { it.isWhitespace() || it.code < 0x20 }) return false
        return runCatching {
            val uri = URI(url)
            val host = uri.host?.lowercase(Locale.US) ?: return@runCatching false
            uri.scheme.equals("https", ignoreCase = true) &&
                uri.userInfo == null &&
                uri.port == -1 &&
                host in ALLOWED_FETCH_HOSTS
        }.getOrDefault(false)
    }

    suspend fun checkForUpdate(
        installedVersionCode: Int = BuildConfig.VERSION_CODE,
        installedVersionName: String = BuildConfig.VERSION_NAME
    ): AppUpdateCheckResult = withContext(Dispatchers.IO) {
        when (val staticFetch = fetchText(VERSION_JSON_URL, "application/json")) {
            is FetchResponse.Ok -> {
                parseVersionJson(
                    jsonText = staticFetch.body,
                    installedVersionCode = installedVersionCode,
                    installedVersionName = installedVersionName
                )
            }
            is FetchResponse.NotFound -> {
                when (val apiFetch = fetchText(RELEASES_API_URL, "application/vnd.github+json")) {
                    is FetchResponse.Ok -> parseGitHubReleaseApiJson(
                        jsonText = apiFetch.body,
                        installedVersionCode = installedVersionCode,
                        installedVersionName = installedVersionName
                    )
                    is FetchResponse.NotFound -> AppUpdateCheckResult.Error(
                        "No published GitHub release was found yet."
                    )
                    is FetchResponse.Failure -> AppUpdateCheckResult.Error(apiFetch.message)
                }
            }
            is FetchResponse.Failure -> AppUpdateCheckResult.Error(staticFetch.message)
        }
    }

    internal fun parseVersionJson(
        jsonText: String,
        installedVersionCode: Int,
        installedVersionName: String
    ): AppUpdateCheckResult {
        return runCatching {
            val obj = JSONObject(jsonText)
            val remoteCode = obj.optInt("versionCode", -1).takeIf { it > 0 }
            val remoteName = obj.optString("versionName", "").trim().ifBlank {
                remoteCode?.let { "$it.0" } ?: installedVersionName
            }
            val apkSize = obj.optLong("apkSizeBytes", 0L).coerceAtLeast(0L)
            val rawApkUrl = obj.optString("apkUrl", "").trim()
            val rawReleaseUrl = obj.optString("releaseUrl", "").trim()
            val notes = obj.optString("notes", "").trim()

            val apkUrl = if (rawApkUrl.isBlank()) {
                DEFAULT_APK_URL
            } else if (isAllowedGitHubUrl(rawApkUrl)) {
                rawApkUrl
            } else {
                return AppUpdateCheckResult.Error("Blocked untrusted download link in update metadata.")
            }

            val releaseUrl = if (rawReleaseUrl.isBlank()) {
                LATEST_RELEASE_URL
            } else if (isAllowedGitHubUrl(rawReleaseUrl)) {
                rawReleaseUrl
            } else {
                return AppUpdateCheckResult.Error("Blocked untrusted release link in update metadata.")
            }

            val hasUpdate = isRemoteNewer(
                remoteCode = remoteCode,
                remoteName = remoteName,
                installedCode = installedVersionCode,
                installedName = installedVersionName
            )

            if (hasUpdate) {
                AppUpdateCheckResult.UpdateAvailable(
                    installedVersionName = installedVersionName,
                    installedVersionCode = installedVersionCode,
                    latestVersionName = remoteName,
                    latestVersionCode = remoteCode,
                    apkSizeBytes = apkSize,
                    apkUrl = apkUrl,
                    releaseUrl = releaseUrl,
                    notes = notes
                )
            } else {
                AppUpdateCheckResult.UpToDate(
                    installedVersionName = installedVersionName,
                    installedVersionCode = installedVersionCode,
                    latestVersionName = remoteName,
                    latestVersionCode = remoteCode,
                    releaseUrl = releaseUrl
                )
            }
        }.getOrElse {
            AppUpdateCheckResult.Error("Could not read update details from GitHub.")
        }
    }

    internal fun parseGitHubReleaseApiJson(
        jsonText: String,
        installedVersionCode: Int,
        installedVersionName: String
    ): AppUpdateCheckResult {
        return runCatching {
            val obj = JSONObject(jsonText)
            val releaseName = obj.optString("name", "").trim()
            val tagName = obj.optString("tag_name", "").trim()
            val body = obj.optString("body", "").trim()
            val rawHtmlUrl = obj.optString("html_url", "").trim()

            val releaseUrl = if (rawHtmlUrl.isBlank()) {
                LATEST_RELEASE_URL
            } else if (isAllowedGitHubUrl(rawHtmlUrl)) {
                rawHtmlUrl
            } else {
                return AppUpdateCheckResult.Error("Blocked untrusted release URL from GitHub API.")
            }

            var apkUrl = DEFAULT_APK_URL
            var apkSize = 0L
            val assets = obj.optJSONArray("assets")
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.optJSONObject(i) ?: continue
                    val name = asset.optString("name", "")
                    if (name.endsWith(".apk", ignoreCase = true)) {
                        val candidateUrl = asset.optString("browser_download_url", "").trim()
                        if (candidateUrl.isNotBlank()) {
                            if (!isAllowedGitHubUrl(candidateUrl)) {
                                return AppUpdateCheckResult.Error("Blocked untrusted APK download URL.")
                            }
                            apkUrl = candidateUrl
                        }
                        apkSize = asset.optLong("size", 0L).coerceAtLeast(0L)
                        if (name.equals("Urdu-Qaida.apk", ignoreCase = true)) break
                    }
                }
            }

            val combinedText = "$releaseName\n$body\n$tagName"
            val parsedCode = Regex("""versionCode\D{0,6}(\d+)""", RegexOption.IGNORE_CASE)
                .find(combinedText)?.groupValues?.getOrNull(1)?.toIntOrNull()
            val parsedName = Regex("""v(\d+(?:\.\d+)*)""", RegexOption.IGNORE_CASE)
                .find(combinedText)?.groupValues?.getOrNull(1)
                ?: parsedCode?.let { "$it.0" }
                ?: tagName.ifBlank { installedVersionName }

            val hasUpdate = isRemoteNewer(
                remoteCode = parsedCode,
                remoteName = parsedName,
                installedCode = installedVersionCode,
                installedName = installedVersionName
            )

            if (hasUpdate) {
                AppUpdateCheckResult.UpdateAvailable(
                    installedVersionName = installedVersionName,
                    installedVersionCode = installedVersionCode,
                    latestVersionName = parsedName,
                    latestVersionCode = parsedCode,
                    apkSizeBytes = apkSize,
                    apkUrl = apkUrl,
                    releaseUrl = releaseUrl,
                    notes = releaseName
                )
            } else {
                AppUpdateCheckResult.UpToDate(
                    installedVersionName = installedVersionName,
                    installedVersionCode = installedVersionCode,
                    latestVersionName = parsedName,
                    latestVersionCode = parsedCode,
                    releaseUrl = releaseUrl
                )
            }
        }.getOrElse {
            AppUpdateCheckResult.Error("Could not parse GitHub release information.")
        }
    }

    internal fun isRemoteNewer(
        remoteCode: Int?,
        remoteName: String,
        installedCode: Int,
        installedName: String
    ): Boolean {
        if (remoteCode != null && remoteCode > 0) {
            return remoteCode > installedCode
        }
        return compareVersionNames(remoteName, installedName) > 0
    }

    internal fun compareVersionNames(remote: String, installed: String): Int {
        val remoteParts = remote.removePrefix("v").removePrefix("V")
            .split('.').mapNotNull { it.trim().toIntOrNull() }
        val installedParts = installed.removePrefix("v").removePrefix("V")
            .split('.').mapNotNull { it.trim().toIntOrNull() }
        if (remoteParts.isEmpty() || installedParts.isEmpty()) return 0
        val count = maxOf(remoteParts.size, installedParts.size)
        for (i in 0 until count) {
            val r = remoteParts.getOrElse(i) { 0 }
            val l = installedParts.getOrElse(i) { 0 }
            if (r != l) return r.compareTo(l)
        }
        return 0
    }

    fun formatApkSize(bytes: Long): String {
        if (bytes <= 0L) return ""
        val kb = bytes / 1024.0
        if (kb < 1024.0) {
            return String.format(Locale.US, "%.0f KB", kb)
        }
        val mb = kb / 1024.0
        return String.format(Locale.US, "%.1f MB", mb)
    }

    private fun fetchText(startUrl: String, acceptHeader: String): FetchResponse {
        var currentUrl = startUrl
        for (hop in 0..MAX_REDIRECTS) {
            if (!isAllowedFetchUrl(currentUrl)) {
                return FetchResponse.Failure("Blocked redirect to untrusted host.")
            }
            var connection: HttpURLConnection? = null
            try {
                connection = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    instanceFollowRedirects = false
                    connectTimeout = CONNECT_TIMEOUT_MS
                    readTimeout = READ_TIMEOUT_MS
                    setRequestProperty("Accept", acceptHeader)
                    setRequestProperty("User-Agent", "Urdu-Qaida-Android/${BuildConfig.VERSION_NAME}")
                }
                val code = connection.responseCode
                if (code in 301..308 && code != 304) {
                    val location = connection.getHeaderField("Location")?.trim()
                        ?: return FetchResponse.Failure("GitHub returned an incomplete redirect.")
                    currentUrl = URI(currentUrl).resolve(location).toString()
                    continue
                }
                if (code == HttpURLConnection.HTTP_NOT_FOUND) {
                    return FetchResponse.NotFound
                }
                if (code == 403 || code == 429) {
                    return FetchResponse.Failure("GitHub is busy right now. Please try again shortly.")
                }
                if (code !in 200..299) {
                    return FetchResponse.Failure("Could not check updates (HTTP $code).")
                }
                val body = connection.inputStream.use { input ->
                    val buffer = ByteArrayOutputStream()
                    val chunk = ByteArray(4096)
                    var total = 0
                    while (true) {
                        val read = input.read(chunk)
                        if (read <= 0) break
                        total += read
                        if (total > MAX_RESPONSE_BYTES) {
                            return FetchResponse.Failure("Update metadata exceeded size limit.")
                        }
                        buffer.write(chunk, 0, read)
                    }
                    buffer.toString(Charsets.UTF_8.name())
                }
                return FetchResponse.Ok(body)
            } catch (_: Exception) {
                return FetchResponse.Failure("Could not reach GitHub. Check your internet connection.")
            } finally {
                connection?.disconnect()
            }
        }
        return FetchResponse.Failure("Too many redirects while checking for updates.")
    }
}
