package com.example

import com.example.data.AppUpdateCheckResult
import com.example.data.GitHubUpdateChecker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class GitHubUpdateCheckerTest {

    @Test
    fun `isAllowedGitHubUrl enforces strict repo HTTPS prefix`() {
        assertTrue(GitHubUpdateChecker.isAllowedGitHubUrl("https://github.com/asaboor-gh/Urdu-Qaida/releases/latest"))
        assertTrue(GitHubUpdateChecker.isAllowedGitHubUrl("https://github.com/asaboor-gh/Urdu-Qaida/releases/download/latest/Urdu-Qaida.apk"))
        assertTrue(GitHubUpdateChecker.isAllowedGitHubUrl("https://github.com/asaboor-gh/Urdu-Qaida/releases/tag/latest"))

        assertFalse(GitHubUpdateChecker.isAllowedGitHubUrl("http://github.com/asaboor-gh/Urdu-Qaida/releases/latest"))
        assertFalse(GitHubUpdateChecker.isAllowedGitHubUrl("https://evil.example/asaboor-gh/Urdu-Qaida/Urdu-Qaida.apk"))
        assertFalse(GitHubUpdateChecker.isAllowedGitHubUrl("https://github.com/other-user/Urdu-Qaida/releases/latest"))
        assertFalse(GitHubUpdateChecker.isAllowedGitHubUrl("https://github.com/asaboor-gh/Urdu-Qaida/../other/file.apk"))
        assertFalse(GitHubUpdateChecker.isAllowedGitHubUrl("javascript:alert(1)"))
        assertFalse(GitHubUpdateChecker.isAllowedGitHubUrl("https://github.com/asaboor-gh/Urdu-Qaida/releases/latest?a=1\n"))
        assertFalse(GitHubUpdateChecker.isAllowedGitHubUrl(""))
    }

    @Test
    fun `parseVersionJson detects newer build and formats APK size`() {
        val json = """
            {
              "appName": "اُردو قاعدہ",
              "versionCode": 35,
              "versionName": "35.0",
              "apkFileName": "Urdu-Qaida.apk",
              "apkSizeBytes": 26214400,
              "apkUrl": "https://github.com/asaboor-gh/Urdu-Qaida/releases/download/latest/Urdu-Qaida.apk",
              "releaseUrl": "https://github.com/asaboor-gh/Urdu-Qaida/releases/tag/latest",
              "notes": "Automated build v35.0 (code 35) for اُردو قاعدہ."
            }
        """.trimIndent()

        val result = GitHubUpdateChecker.parseVersionJson(
            jsonText = json,
            installedVersionCode = 32,
            installedVersionName = "32.0"
        )
        assertTrue(result is AppUpdateCheckResult.UpdateAvailable)
        val update = result as AppUpdateCheckResult.UpdateAvailable
        assertEquals(35, update.latestVersionCode)
        assertEquals("35.0", update.latestVersionName)
        assertEquals("25.0 MB", GitHubUpdateChecker.formatApkSize(update.apkSizeBytes))
        assertEquals(GitHubUpdateChecker.DEFAULT_APK_URL, update.apkUrl)
    }

    @Test
    fun `parseVersionJson reports up to date when versionCode matches or is older`() {
        val json = """
            {
              "versionCode": 32,
              "versionName": "32.0",
              "apkUrl": "https://github.com/asaboor-gh/Urdu-Qaida/releases/download/latest/Urdu-Qaida.apk",
              "releaseUrl": "https://github.com/asaboor-gh/Urdu-Qaida/releases/tag/latest"
            }
        """.trimIndent()

        val result = GitHubUpdateChecker.parseVersionJson(
            jsonText = json,
            installedVersionCode = 32,
            installedVersionName = "32.0"
        )
        assertTrue(result is AppUpdateCheckResult.UpToDate)
    }

    @Test
    fun `parseVersionJson rejects untrusted download URL`() {
        val malicious = """
            {
              "versionCode": 99,
              "versionName": "99.0",
              "apkUrl": "https://attacker.example.com/fake.apk",
              "releaseUrl": "https://github.com/asaboor-gh/Urdu-Qaida/releases/tag/latest"
            }
        """.trimIndent()

        val result = GitHubUpdateChecker.parseVersionJson(
            jsonText = malicious,
            installedVersionCode = 32,
            installedVersionName = "32.0"
        )
        assertTrue(result is AppUpdateCheckResult.Error)
    }

    @Test
    fun `parseGitHubReleaseApiJson fallback extracts APK asset and version code`() {
        val apiJson = """
            {
              "tag_name": "latest",
              "name": "اُردو قاعدہ — Latest (v36.0)",
              "html_url": "https://github.com/asaboor-gh/Urdu-Qaida/releases/tag/latest",
              "body": "Latest automated build **v36.0** (versionCode `36`)",
              "assets": [
                {
                  "name": "Urdu-Qaida.apk",
                  "size": 15728640,
                  "browser_download_url": "https://github.com/asaboor-gh/Urdu-Qaida/releases/download/latest/Urdu-Qaida.apk"
                }
              ]
            }
        """.trimIndent()

        val result = GitHubUpdateChecker.parseGitHubReleaseApiJson(
            jsonText = apiJson,
            installedVersionCode = 32,
            installedVersionName = "32.0"
        )
        assertTrue(result is AppUpdateCheckResult.UpdateAvailable)
        val update = result as AppUpdateCheckResult.UpdateAvailable
        assertEquals(36, update.latestVersionCode)
        assertEquals("36.0", update.latestVersionName)
        assertEquals("15.0 MB", GitHubUpdateChecker.formatApkSize(update.apkSizeBytes))
    }
}
