package com.moray.todo.core.update

import androidx.compose.runtime.Immutable
import java.net.URI
import java.util.Locale

@Immutable
data class AppUpdateReleaseInfo(
    val tagName: String,
    val versionName: String,
    val versionCode: Int?,
    val title: String,
    val releaseNotes: String,
    val isPrerelease: Boolean,
    val publishedAt: String,
    val htmlUrl: String,
    val apkName: String,
    val apkDownloadUrl: String,
    val apkSizeBytes: Long,
    val expectedSha256: String?,
    val checksumAssetUrl: String?
)

/**
 * Parser 100% JVM puro (sem org.json / android.*) para GitHub Releases do Moray Android.
 * Aplica whitelist estrita de domínios HTTPS confiáveis do GitHub e validação SHA-256.
 */
object GitHubReleaseParser {

    const val REPO_OWNER = "NuncaMorto"
    const val REPO_NAME = "moray-android"
    const val RELEASES_API_URL =
        "https://api.github.com/repos/$REPO_OWNER/$REPO_NAME/releases?per_page=20"

    private val TRUSTED_HOSTS = setOf(
        "api.github.com",
        "github.com",
        "objects.githubusercontent.com",
        "release-assets.githubusercontent.com",
        "github-releases.githubusercontent.com"
    )

    private val VERSION_CODE_COMMENT_REGEX = Regex(
        """<!--\s*versionCode\s*:\s*(\d+)\s*-->""",
        RegexOption.IGNORE_CASE
    )
    private val VERSION_CODE_INLINE_REGEX = Regex(
        """\bversionCode\s*[:=]\s*(\d+)\b""",
        RegexOption.IGNORE_CASE
    )
    private val HTML_COMMENT_REGEX = Regex("""<!--[\s\S]*?-->""")
    private val SHA256_HEX_REGEX = Regex("""^[0-9a-f]{64}$""")
    private val CHECKSUM_LINE_REGEX = Regex("""([0-9a-fA-F]{64})\s+\*?([^\s]+)""")
    private val CHECKSUM_ONLY_REGEX = Regex("""\b([0-9a-fA-F]{64})\b""")

    fun parseLatestApplicableRelease(
        releasesJson: String,
        currentVersionName: String,
        currentVersionCode: Int,
        includePrereleases: Boolean = true
    ): AppUpdateReleaseInfo? {
        val trimmed = releasesJson.trim()
        if (trimmed.isEmpty()) return null

        val root = MiniJson.parse(trimmed) as? List<*> ?: return null
        var bestCandidate: AppUpdateReleaseInfo? = null

        for (item in root) {
            val map = item as? Map<*, *> ?: continue
            val parsed = parseSingleRelease(map) ?: continue
            if (!includePrereleases && parsed.isPrerelease) continue

            val isNewer = isNewerRelease(
                candidateVersionName = parsed.versionName,
                candidateVersionCode = parsed.versionCode,
                currentVersionName = currentVersionName,
                currentVersionCode = currentVersionCode
            )
            if (!isNewer) continue

            if (bestCandidate == null || isCandidateHigherThan(parsed, bestCandidate)) {
                bestCandidate = parsed
            }
        }
        return bestCandidate
    }

    internal fun parseSingleRelease(releaseMap: Map<*, *>): AppUpdateReleaseInfo? {
        if (releaseMap.boolOrFalse("draft")) return null

        val tagName = releaseMap.str("tag_name").trim()
        if (tagName.isEmpty()) return null

        val assets = releaseMap["assets"] as? List<*> ?: return null
        val assetMaps = assets.mapNotNull { it as? Map<*, *> }
        val selectedApk = selectBestApkAsset(assetMaps) ?: return null

        val rawDownloadUrl = selectedApk.str("browser_download_url").trim()
        if (!isTrustedGitHubUrl(rawDownloadUrl)) return null

        val apkName = selectedApk.str("name").trim()
        if (apkName.isEmpty()) return null

        val rawHtmlUrl = releaseMap.str("html_url").trim()
        val safeHtmlUrl = if (isTrustedGitHubUrl(rawHtmlUrl)) {
            rawHtmlUrl
        } else {
            "https://github.com/$REPO_OWNER/$REPO_NAME/releases/tag/$tagName"
        }

        val rawBody = releaseMap.str("body")
        val parsedVersionCode = extractVersionCode(rawBody)
        val cleanNotes = stripHtmlComments(rawBody)
        val digestHex = parseDigestField(selectedApk.str("digest"))
        val checksumUrl = findMatchingChecksumUrl(assetMaps, apkName)

        return AppUpdateReleaseInfo(
            tagName = tagName,
            versionName = normalizeVersionName(tagName),
            versionCode = parsedVersionCode,
            title = releaseMap.str("name").trim().ifEmpty { "Moray $tagName" },
            releaseNotes = cleanNotes,
            isPrerelease = releaseMap.boolOrFalse("prerelease") || tagName.contains("-"),
            publishedAt = releaseMap.str("published_at").trim(),
            htmlUrl = safeHtmlUrl,
            apkName = apkName,
            apkDownloadUrl = rawDownloadUrl,
            apkSizeBytes = selectedApk.longOrZero("size").coerceAtLeast(0L),
            expectedSha256 = digestHex,
            checksumAssetUrl = checksumUrl
        )
    }

    private fun selectBestApkAsset(assets: List<Map<*, *>>): Map<*, *>? {
        val apkAssets = assets.filter { asset ->
            val name = asset.str("name").lowercase(Locale.ROOT)
            name.endsWith(".apk") && !name.contains("androidtest")
        }
        if (apkAssets.isEmpty()) return null
        return apkAssets.firstOrNull { it.str("name").lowercase(Locale.ROOT).contains("moray") }
            ?: apkAssets.first()
    }

    private fun findMatchingChecksumUrl(assets: List<Map<*, *>>, apkName: String): String? {
        val lowerApk = apkName.lowercase(Locale.ROOT)
        val checksumAssets = assets.filter { asset ->
            val name = asset.str("name").lowercase(Locale.ROOT)
            val url = asset.str("browser_download_url").trim()
            isTrustedGitHubUrl(url) &&
                (name.endsWith(".sha256") || name.endsWith(".sha256.txt") || name.contains("sha256"))
        }
        val exact = checksumAssets.firstOrNull { asset ->
            val name = asset.str("name").lowercase(Locale.ROOT)
            name.startsWith(lowerApk)
        }
        val chosen = exact ?: checksumAssets.firstOrNull() ?: return null
        return chosen.str("browser_download_url").trim().takeIf { isTrustedGitHubUrl(it) }
    }

    fun isTrustedGitHubUrl(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return false
        val uri = runCatching { URI(trimmed) }.getOrNull() ?: return false
        if (!"https".equals(uri.scheme, ignoreCase = true)) return false
        if (uri.userInfo != null) return false
        if (uri.port != -1 && uri.port != 443) return false
        val host = uri.host?.lowercase(Locale.ROOT) ?: return false
        return host in TRUSTED_HOSTS
    }

    fun normalizeVersionName(rawTag: String): String =
        rawTag.trim().removePrefix("v").removePrefix("V")

    fun extractVersionCode(body: String): Int? {
        val commentMatch = VERSION_CODE_COMMENT_REGEX.find(body)
        commentMatch?.groupValues?.getOrNull(1)?.toIntOrNull()?.let { return it }
        val inlineMatch = VERSION_CODE_INLINE_REGEX.find(body)
        return inlineMatch?.groupValues?.getOrNull(1)?.toIntOrNull()
    }

    fun stripHtmlComments(body: String): String =
        HTML_COMMENT_REGEX.replace(body, "").trim()

    fun parseDigestField(digest: String): String? {
        val clean = digest.trim().lowercase(Locale.ROOT)
        if (clean.isEmpty()) return null
        val hex = clean.removePrefix("sha256:")
        return hex.takeIf { SHA256_HEX_REGEX.matches(it) }
    }

    fun extractSha256FromChecksumText(checksumText: String, targetApkName: String): String? {
        val lowerTarget = targetApkName.lowercase(Locale.ROOT)
        for (line in checksumText.lineSequence()) {
            val match = CHECKSUM_LINE_REGEX.find(line.trim()) ?: continue
            val hash = match.groupValues[1].lowercase(Locale.ROOT)
            val fileName = match.groupValues[2].lowercase(Locale.ROOT).substringAfterLast('/')
            if (fileName == lowerTarget) return hash
        }
        val fallback = CHECKSUM_ONLY_REGEX.find(checksumText)?.groupValues?.getOrNull(1)?.lowercase(Locale.ROOT)
        return fallback?.takeIf { SHA256_HEX_REGEX.matches(it) }
    }

    fun verifySha256Hex(actualHex: String, expectedHex: String): Boolean {
        val a = actualHex.trim().lowercase(Locale.ROOT)
        val b = expectedHex.trim().lowercase(Locale.ROOT)
        if (!SHA256_HEX_REGEX.matches(a) || !SHA256_HEX_REGEX.matches(b)) return false
        var diff = 0
        for (i in a.indices) {
            diff = diff or (a[i].code xor b[i].code)
        }
        return diff == 0
    }

    fun isNewerRelease(
        candidateVersionName: String,
        candidateVersionCode: Int?,
        currentVersionName: String,
        currentVersionCode: Int
    ): Boolean {
        val semverCmp = compareSemVer(candidateVersionName, currentVersionName)
        if (semverCmp != 0) return semverCmp > 0
        if (candidateVersionCode != null) {
            return candidateVersionCode > currentVersionCode
        }
        return false
    }

    private fun isCandidateHigherThan(a: AppUpdateReleaseInfo, b: AppUpdateReleaseInfo): Boolean {
        val cmp = compareSemVer(a.versionName, b.versionName)
        if (cmp != 0) return cmp > 0
        return (a.versionCode ?: 0) > (b.versionCode ?: 0)
    }

    fun compareSemVer(left: String, right: String): Int {
        val l = parseSemVer(left)
        val r = parseSemVer(right)
        val maxLen = maxOf(l.core.size, r.core.size)
        for (i in 0 until maxLen) {
            val lv = l.core.getOrElse(i) { 0 }
            val rv = r.core.getOrElse(i) { 0 }
            if (lv != rv) return lv.compareTo(rv)
        }
        // Estável > pré-lançamento para mesmo núcleo X.Y.Z; pré-lançamento segue SemVer 2.0.0 (beta.10 > beta.2)
        return when {
            l.prerelease == null && r.prerelease == null -> 0
            l.prerelease == null -> 1
            r.prerelease == null -> -1
            else -> comparePrerelease(l.prerelease, r.prerelease)
        }
    }

    private fun comparePrerelease(left: String, right: String): Int {
        val lParts = left.split('.')
        val rParts = right.split('.')
        val minLen = minOf(lParts.size, rParts.size)
        for (i in 0 until minLen) {
            val lp = lParts[i]
            val rp = rParts[i]
            if (lp == rp) continue
            val li = lp.toIntOrNull()
            val ri = rp.toIntOrNull()
            return when {
                li != null && ri != null -> li.compareTo(ri)
                li != null -> -1
                ri != null -> 1
                else -> lp.compareTo(rp)
            }
        }
        return lParts.size.compareTo(rParts.size)
    }

    private data class SemVer(val core: List<Int>, val prerelease: String?)

    private fun parseSemVer(raw: String): SemVer {
        val normalized = normalizeVersionName(raw)
        val dashIdx = normalized.indexOf('-')
        val corePart = if (dashIdx >= 0) normalized.substring(0, dashIdx) else normalized
        val prePart = if (dashIdx >= 0) normalized.substring(dashIdx + 1).ifBlank { null } else null
        val nums = corePart.split('.').map { seg ->
            seg.takeWhile { it.isDigit() }.toIntOrNull() ?: 0
        }
        return SemVer(core = nums, prerelease = prePart)
    }

    private fun Map<*, *>.str(key: String): String = (this[key] as? String).orEmpty()
    private fun Map<*, *>.boolOrFalse(key: String): Boolean = this[key] as? Boolean ?: false
    private fun Map<*, *>.longOrZero(key: String): Long = (this[key] as? Number)?.toLong() ?: 0L
}

/**
 * Parser JSON minimalista 100% JVM puro para resposta REST do GitHub Releases.
 */
internal class MiniJson private constructor(private val src: String) {
    private var idx = 0

    companion object {
        fun parse(json: String): Any? {
            val parser = MiniJson(json)
            parser.skipWs()
            return parser.parseValue()
        }
    }

    private fun parseValue(): Any? {
        skipWs()
        if (idx >= src.length) return null
        return when (src[idx]) {
            '{' -> parseObject()
            '[' -> parseArray()
            '"' -> parseString()
            't' -> consumeLiteral("true", true)
            'f' -> consumeLiteral("false", false)
            'n' -> consumeLiteral("null", null)
            else -> parseNumber()
        }
    }

    private fun parseObject(): Map<String, Any?> {
        val map = LinkedHashMap<String, Any?>()
        idx++ // '{'
        skipWs()
        if (idx < src.length && src[idx] == '}') {
            idx++
            return map
        }
        while (idx < src.length) {
            skipWs()
            if (idx >= src.length || src[idx] == '}') {
                if (idx < src.length) idx++
                break
            }
            val key = parseString()
            skipWs()
            if (idx < src.length && src[idx] == ':') idx++
            val value = parseValue()
            map[key] = value
            skipWs()
            if (idx < src.length && src[idx] == ',') {
                idx++
            } else {
                if (idx < src.length && src[idx] == '}') idx++
                break
            }
        }
        return map
    }

    private fun parseArray(): List<Any?> {
        val list = ArrayList<Any?>()
        idx++ // '['
        skipWs()
        if (idx < src.length && src[idx] == ']') {
            idx++
            return list
        }
        while (idx < src.length) {
            list.add(parseValue())
            skipWs()
            if (idx < src.length && src[idx] == ',') {
                idx++
            } else {
                if (idx < src.length && src[idx] == ']') idx++
                break
            }
        }
        return list
    }

    private fun parseString(): String {
        if (idx >= src.length || src[idx] != '"') return ""
        idx++ // '"'
        val sb = StringBuilder()
        while (idx < src.length) {
            val ch = src[idx++]
            when (ch) {
                '"' -> return sb.toString()
                '\\' -> {
                    if (idx >= src.length) break
                    when (val esc = src[idx++]) {
                        '"', '\\', '/' -> sb.append(esc)
                        'b' -> sb.append('\b')
                        'f' -> sb.append('\u000C')
                        'n' -> sb.append('\n')
                        'r' -> sb.append('\r')
                        't' -> sb.append('\t')
                        'u' -> {
                            if (idx + 4 <= src.length) {
                                val code = src.substring(idx, idx + 4).toIntOrNull(16)
                                if (code != null) {
                                    sb.append(code.toChar())
                                    idx += 4
                                }
                            } else {
                                idx = src.length
                            }
                        }
                        else -> sb.append(esc)
                    }
                }
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun parseNumber(): Number {
        val start = idx
        while (idx < src.length && src[idx] in "-+0123456789.eE") idx++
        val token = src.substring(start, idx)
        return token.toLongOrNull() ?: token.toDoubleOrNull() ?: 0L
    }

    private fun consumeLiteral(lit: String, value: Any?): Any? {
        if (src.startsWith(lit, idx)) {
            idx += lit.length
            return value
        }
        return null
    }

    private fun skipWs() {
        while (idx < src.length && src[idx].isWhitespace()) idx++
    }
}
