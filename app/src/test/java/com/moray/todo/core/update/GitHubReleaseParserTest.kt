package com.moray.todo.core.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GitHubReleaseParserTest {

    private val sampleSha = "a".repeat(64)

    @Test
    fun parsesLatestApplicableReleaseAndStripsHtmlVersionCodeComment() {
        val json = """
            [
              {
                "tag_name": "v0.6.0",
                "name": "Moray v0.6.0",
                "draft": false,
                "prerelease": false,
                "published_at": "2026-12-26T15:00:00Z",
                "html_url": "https://github.com/NuncaMorto/moray-android/releases/tag/v0.6.0",
                "body": "<!-- versionCode: 6 -->\n- Novo design autoral\n- Atualizações in-app",
                "assets": [
                  {
                    "name": "moray-v0.6.0.apk",
                    "size": 22312010,
                    "digest": "sha256:$sampleSha",
                    "browser_download_url": "https://github.com/NuncaMorto/moray-android/releases/download/v0.6.0/moray-v0.6.0.apk"
                  },
                  {
                    "name": "moray-v0.6.0.apk.sha256",
                    "size": 90,
                    "browser_download_url": "https://github.com/NuncaMorto/moray-android/releases/download/v0.6.0/moray-v0.6.0.apk.sha256"
                  }
                ]
              }
            ]
        """.trimIndent()

        val result = GitHubReleaseParser.parseLatestApplicableRelease(
            releasesJson = json,
            currentVersionName = "0.5.0",
            currentVersionCode = 5,
            includePrereleases = true
        )

        assertNotNull(result)
        assertEquals("v0.6.0", result!!.tagName)
        assertEquals("0.6.0", result.versionName)
        assertEquals(6, result.versionCode)
        assertEquals(sampleSha, result.expectedSha256)
        assertFalse(result.releaseNotes.contains("versionCode"))
        assertTrue(result.releaseNotes.contains("Novo design autoral"))
    }

    @Test
    fun rejectsUntrustedDownloadUrlsAndDrafts() {
        val json = """
            [
              {
                "tag_name": "v0.9.0",
                "draft": true,
                "prerelease": false,
                "body": "",
                "assets": [
                  {
                    "name": "moray-v0.9.0.apk",
                    "size": 1000,
                    "browser_download_url": "https://github.com/NuncaMorto/moray-android/releases/download/v0.9.0/moray-v0.9.0.apk"
                  }
                ]
              },
              {
                "tag_name": "v0.8.0",
                "draft": false,
                "prerelease": false,
                "body": "",
                "assets": [
                  {
                    "name": "moray-v0.8.0.apk",
                    "size": 1000,
                    "browser_download_url": "https://evil.example.com/moray.apk"
                  }
                ]
              }
            ]
        """.trimIndent()

        val result = GitHubReleaseParser.parseLatestApplicableRelease(
            releasesJson = json,
            currentVersionName = "0.5.0",
            currentVersionCode = 5
        )
        assertNull(result)
        assertFalse(GitHubReleaseParser.isTrustedGitHubUrl("http://github.com/NuncaMorto/moray-android"))
        assertTrue(GitHubReleaseParser.isTrustedGitHubUrl("https://objects.githubusercontent.com/file.apk"))
    }

    @Test
    fun comparesSemVerAndVersionCodeCorrectly() {
        assertTrue(GitHubReleaseParser.isNewerRelease("0.6.0", 6, "0.5.0", 5))
        assertTrue(GitHubReleaseParser.isNewerRelease("0.6.0", 7, "0.6.0", 6))
        assertTrue(GitHubReleaseParser.isNewerRelease("0.6.0", null, "0.6.0-beta.1", 6))
        assertTrue(GitHubReleaseParser.isNewerRelease("0.6.0-beta.10", null, "0.6.0-beta.2", 6))
        assertFalse(GitHubReleaseParser.isNewerRelease("0.6.0-beta.2", null, "0.6.0-beta.10", 6))
        assertFalse(GitHubReleaseParser.isNewerRelease("0.6.0-beta.1", null, "0.6.0", 6))
        assertFalse(GitHubReleaseParser.isNewerRelease("0.5.0", 5, "0.6.0", 6))
    }

    @Test
    fun rejectsUrlsWithUserInfoOrNonStandardPortsAndHandlesMalformedJsonSafely() {
        assertFalse(GitHubReleaseParser.isTrustedGitHubUrl("https://evil@github.com/NuncaMorto/moray-android"))
        assertFalse(GitHubReleaseParser.isTrustedGitHubUrl("https://github.com:8443/NuncaMorto/moray-android"))
        assertTrue(GitHubReleaseParser.isTrustedGitHubUrl("https://github.com:443/NuncaMorto/moray-android"))

        val trailingComma = """[{"tag_name":"v0.7.0","draft":false,"prerelease":false,"body":"ok\u12","assets":[],}]"""
        assertNull(
            GitHubReleaseParser.parseLatestApplicableRelease(
                releasesJson = trailingComma,
                currentVersionName = "0.5.0",
                currentVersionCode = 5
            )
        )
    }

    @Test
    fun extractsAndVerifiesSha256FromChecksumFile() {
        val hash = "0123456789abcdef".repeat(4)
        val txt = "$hash  moray-v0.6.0.apk\n"
        val extracted = GitHubReleaseParser.extractSha256FromChecksumText(txt, "moray-v0.6.0.apk")
        assertEquals(hash, extracted)
        assertTrue(GitHubReleaseParser.verifySha256Hex(hash.uppercase(), hash))
        assertFalse(GitHubReleaseParser.verifySha256Hex("f".repeat(64), hash))
    }
}
