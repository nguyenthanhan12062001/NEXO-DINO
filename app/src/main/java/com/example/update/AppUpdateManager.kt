package com.example.update

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageInstaller
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

data class GithubReleaseInfo(
    val tagName: String,
    val versionName: String,
    val releaseNotes: String,
    val apkUrl: String,
    val apkFileName: String,
    val apkSizeBytes: Long,
    val htmlUrl: String
)

sealed interface AppUpdateState {
    data object Idle : AppUpdateState
    data object Checking : AppUpdateState
    data class UpToDate(val currentVersion: String) : AppUpdateState
    data class Available(val release: GithubReleaseInfo) : AppUpdateState
    data class PermissionRequired(val release: GithubReleaseInfo) : AppUpdateState
    data class Downloading(val release: GithubReleaseInfo, val progress: Float) : AppUpdateState
    data class ReadyToInstall(
        val release: GithubReleaseInfo,
        val apkFilePath: String,
        val autoInstallTriggered: Boolean
    ) : AppUpdateState
    data class Error(val message: String, val retryRelease: GithubReleaseInfo? = null) : AppUpdateState
}

object UpdateVersionComparator {

    data class SemVer(
        val major: Int,
        val minor: Int,
        val patch: Int,
        val isPreRelease: Boolean,
        val preReleaseSuffix: String
    ) : Comparable<SemVer> {
        override fun compareTo(other: SemVer): Int {
            if (major != other.major) return major.compareTo(other.major)
            if (minor != other.minor) return minor.compareTo(other.minor)
            if (patch != other.patch) return patch.compareTo(other.patch)
            if (isPreRelease != other.isPreRelease) return if (isPreRelease) -1 else 1
            return preReleaseSuffix.compareTo(other.preReleaseSuffix)
        }
    }

    fun normalizeVersion(raw: String): String =
        raw.trim().removePrefix("v").removePrefix("V").substringBefore("+")

    fun parseSemVer(raw: String): SemVer {
        val clean = normalizeVersion(raw)
        val parts = clean.split("-", limit = 2)
        val core = parts[0].split(".")
        val major = core.getOrNull(0)?.toIntOrNull() ?: 0
        val minor = core.getOrNull(1)?.toIntOrNull() ?: 0
        val patch = core.getOrNull(2)?.toIntOrNull() ?: 0
        val pre = parts.getOrNull(1)?.trim().orEmpty()
        return SemVer(
            major = major,
            minor = minor,
            patch = patch,
            isPreRelease = pre.isNotEmpty(),
            preReleaseSuffix = pre
        )
    }

    fun isNewerVersion(remoteVersion: String, currentVersion: String): Boolean {
        return parseSemVer(remoteVersion) > parseSemVer(currentVersion)
    }

    fun parseReleaseJson(jsonText: String): GithubReleaseInfo? {
        val parsed = MiniJson.parse(jsonText) as? Map<*, *> ?: return null
        return parseReleaseMap(parsed)
    }

    fun parseReleaseMap(obj: Map<*, *>): GithubReleaseInfo? {
        if (obj["draft"] == true) return null
        val tag = (obj["tag_name"] as? String)?.trim().orEmpty()
        if (tag.isEmpty()) return null
        val assets = obj["assets"] as? List<*> ?: emptyList<Any?>()
        var bestApkUrl = ""
        var bestApkName = ""
        var bestApkSize = 0L

        for (item in assets) {
            val asset = item as? Map<*, *> ?: continue
            val name = (asset["name"] as? String).orEmpty()
            val url = (asset["browser_download_url"] as? String).orEmpty()
            if (name.endsWith(".apk", ignoreCase = true) && url.isNotBlank()) {
                val isReleaseApk = name.contains("release", ignoreCase = true) ||
                    !name.contains("debug", ignoreCase = true)
                if (bestApkUrl.isEmpty() || isReleaseApk) {
                    bestApkUrl = url
                    bestApkName = name
                    bestApkSize = (asset["size"] as? Number)?.toLong() ?: 0L
                    if (isReleaseApk) break
                }
            }
        }
        if (bestApkUrl.isEmpty()) return null

        return GithubReleaseInfo(
            tagName = tag,
            versionName = normalizeVersion(tag),
            releaseNotes = ((obj["body"] as? String) ?: "").trim(),
            apkUrl = bestApkUrl,
            apkFileName = bestApkName,
            apkSizeBytes = bestApkSize,
            htmlUrl = ((obj["html_url"] as? String)?.takeIf { it.isNotBlank() }) ?: RELEASES_WEB_URL
        )
    }

    fun parseReleasesArray(arrayJson: String): GithubReleaseInfo? {
        val arr = MiniJson.parse(arrayJson) as? List<*> ?: return null
        for (item in arr) {
            val obj = item as? Map<*, *> ?: continue
            if (obj["prerelease"] == true) continue
            val parsed = parseReleaseMap(obj)
            if (parsed != null) return parsed
        }
        for (item in arr) {
            val obj = item as? Map<*, *> ?: continue
            val parsed = parseReleaseMap(obj)
            if (parsed != null) return parsed
        }
        return null
    }

    private object MiniJson {
        fun parse(text: String): Any? = Reader(text).readValue()

        private class Reader(private val s: String) {
            private var idx = 0

            private fun skipWs() {
                while (idx < s.length && s[idx].isWhitespace()) idx++
            }

            fun readValue(): Any? {
                skipWs()
                if (idx >= s.length) return null
                return when (val ch = s[idx]) {
                    '{' -> readObject()
                    '[' -> readArray()
                    '"' -> readString()
                    't' -> { idx += 4; true }
                    'f' -> { idx += 5; false }
                    'n' -> { idx += 4; null }
                    else -> if (ch == '-' || ch.isDigit()) readNumber() else null
                }
            }

            private fun readObject(): Map<String, Any?> {
                val map = linkedMapOf<String, Any?>()
                idx++ // '{'
                skipWs()
                if (idx < s.length && s[idx] == '}') { idx++; return map }
                while (idx < s.length) {
                    skipWs()
                    val key = readString()
                    skipWs()
                    if (idx < s.length && s[idx] == ':') idx++
                    val value = readValue()
                    map[key] = value
                    skipWs()
                    if (idx < s.length && s[idx] == ',') { idx++; continue }
                    if (idx < s.length && s[idx] == '}') { idx++; break }
                    break
                }
                return map
            }

            private fun readArray(): List<Any?> {
                val list = mutableListOf<Any?>()
                idx++ // '['
                skipWs()
                if (idx < s.length && s[idx] == ']') { idx++; return list }
                while (idx < s.length) {
                    list.add(readValue())
                    skipWs()
                    if (idx < s.length && s[idx] == ',') { idx++; continue }
                    if (idx < s.length && s[idx] == ']') { idx++; break }
                    break
                }
                return list
            }

            private fun readString(): String {
                if (idx >= s.length || s[idx] != '"') return ""
                idx++ // '"'
                val sb = StringBuilder()
                while (idx < s.length) {
                    val ch = s[idx++]
                    if (ch == '"') break
                    if (ch == '\\' && idx < s.length) {
                        when (val esc = s[idx++]) {
                            '"', '\\', '/' -> sb.append(esc)
                            'b' -> sb.append('\b')
                            'f' -> sb.append('\u000C')
                            'n' -> sb.append('\n')
                            'r' -> sb.append('\r')
                            't' -> sb.append('\t')
                            'u' -> if (idx + 4 <= s.length) {
                                sb.append(s.substring(idx, idx + 4).toInt(16).toChar())
                                idx += 4
                            }
                            else -> sb.append(esc)
                        }
                    } else {
                        sb.append(ch)
                    }
                }
                return sb.toString()
            }

            private fun readNumber(): Number {
                val start = idx
                if (s[idx] == '-') idx++
                while (idx < s.length && (s[idx].isDigit() || s[idx] == '.' || s[idx] == 'e' || s[idx] == 'E' || s[idx] == '+' || s[idx] == '-')) {
                    idx++
                }
                val token = s.substring(start, idx)
                return if ('.' in token || 'e' in token || 'E' in token) {
                    token.toDoubleOrNull() ?: 0.0
                } else {
                    token.toLongOrNull() ?: 0L
                }
            }
        }
    }

    const val REPO_OWNER = "nguyenthanhan12062001"
    const val REPO_NAME = "NEXO-DINO"
    const val RELEASES_WEB_URL = "https://github.com/$REPO_OWNER/$REPO_NAME/releases"
    const val LATEST_API_URL = "https://api.github.com/repos/$REPO_OWNER/$REPO_NAME/releases/latest"
    const val RELEASES_LIST_API_URL = "https://api.github.com/repos/$REPO_OWNER/$REPO_NAME/releases?per_page=8"
}

class AppUpdateManager(private val context: Context) {

    private val appContext = context.applicationContext
    private val updatesDir: File get() = File(appContext.cacheDir, "updates")
    private val markerFile: File get() = File(updatesDir, ".pending_version")

    private val _state = MutableStateFlow<AppUpdateState>(AppUpdateState.Idle)
    val state: StateFlow<AppUpdateState> = _state.asStateFlow()

    private val _showDialog = MutableStateFlow(false)
    val showDialog: StateFlow<Boolean> = _showDialog.asStateFlow()

    private var receiverRegistered = false
    private val installStatusReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            if (intent?.action != ACTION_INSTALL_STATUS) return
            val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)
            when (status) {
                PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                    val confirmIntent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        intent.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getParcelableExtra(Intent.EXTRA_INTENT)
                    }
                    if (confirmIntent != null) {
                        confirmIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        runCatching { appContext.startActivity(confirmIntent) }.onFailure {
                            fallbackToManualButton()
                        }
                    } else {
                        fallbackToManualButton()
                    }
                }
                PackageInstaller.STATUS_SUCCESS -> {
                    cleanupDownloadedUpdates()
                    _state.value = AppUpdateState.UpToDate(BuildConfig.VERSION_NAME)
                    _showDialog.value = false
                }
                else -> {
                    fallbackToManualButton()
                }
            }
        }
    }

    init {
        ensureReceiverRegistered()
    }

    private fun ensureReceiverRegistered() {
        if (receiverRegistered) return
        receiverRegistered = true
        ContextCompat.registerReceiver(
            appContext,
            installStatusReceiver,
            IntentFilter(ACTION_INSTALL_STATUS),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
    }

    /**
     * Cleans up leftover downloaded APKs once update succeeded or after superseded versions.
     */
    fun cleanupDownloadedUpdates(forceAll: Boolean = false) {
        runCatching {
            if (!updatesDir.exists()) return
            val pendingVersion = if (markerFile.exists()) markerFile.readText().trim() else ""
            val currentNorm = UpdateVersionComparator.normalizeVersion(BuildConfig.VERSION_NAME)
            val updatedAlready = pendingVersion.isNotEmpty() &&
                !UpdateVersionComparator.isNewerVersion(pendingVersion, currentNorm)

            updatesDir.listFiles()?.forEach { file ->
                val isTmp = file.name.endsWith(".tmp")
                val isApk = file.name.endsWith(".apk")
                if (forceAll || updatedAlready || isTmp || (isApk && file.lastModified() < System.currentTimeMillis() - 86_400_000L)) {
                    file.delete()
                }
            }
            if (forceAll || updatedAlready) {
                markerFile.delete()
            }
        }
    }

    fun canInstallUnknownApps(): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.O ||
            appContext.packageManager.canRequestPackageInstalls()
    }

    fun buildUnknownSourcesSettingsIntent(): Intent {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${appContext.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        } else {
            Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:${appContext.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
    }

    fun openUpdateDialog() {
        _showDialog.value = true
    }

    fun dismissUpdateDialog() {
        _showDialog.value = false
    }

    suspend fun checkForUpdates(silent: Boolean = false) {
        if (_state.value is AppUpdateState.Downloading) return
        if (!silent) {
            _state.value = AppUpdateState.Checking
            _showDialog.value = true
        }
        val result = withContext(Dispatchers.IO) {
            fetchLatestRelease()
        }
        result.onSuccess { release ->
            if (release != null && UpdateVersionComparator.isNewerVersion(release.versionName, BuildConfig.VERSION_NAME)) {
                _state.value = AppUpdateState.Available(release)
                if (!silent) _showDialog.value = true
            } else if (!silent) {
                _state.value = AppUpdateState.UpToDate(BuildConfig.VERSION_NAME)
            }
        }.onFailure { err ->
            if (!silent) {
                _state.value = AppUpdateState.Error(err.message ?: "Network error")
            }
        }
    }

    suspend fun beginDownloadAndInstall(
        release: GithubReleaseInfo,
        onNeedPermission: () -> Unit
    ) {
        if (!canInstallUnknownApps()) {
            _state.value = AppUpdateState.PermissionRequired(release)
            onNeedPermission()
            return
        }
        _state.value = AppUpdateState.Downloading(release, 0f)
        val downloadResult = withContext(Dispatchers.IO) {
            downloadApk(release) { progress ->
                _state.value = AppUpdateState.Downloading(release, progress)
            }
        }
        downloadResult.onSuccess { apkFile ->
            val autoOk = launchPackageInstaller(apkFile)
            _state.value = AppUpdateState.ReadyToInstall(
                release = release,
                apkFilePath = apkFile.absolutePath,
                autoInstallTriggered = autoOk
            )
            if (!autoOk) {
                // Immediately offer View-Intent fallback if PackageInstaller session failed synchronously
                launchFallbackFileProviderInstaller(apkFile)
            }
        }.onFailure { err ->
            _state.value = AppUpdateState.Error(err.message ?: "Download failed", retryRelease = release)
        }
    }

    fun triggerManualInstall() {
        val current = _state.value
        val file = when (current) {
            is AppUpdateState.ReadyToInstall -> File(current.apkFilePath)
            else -> updatesDir.listFiles()?.firstOrNull { it.name.endsWith(".apk") }
        } ?: return

        if (file.exists()) {
            val ok = launchPackageInstaller(file)
            if (!ok) {
                launchFallbackFileProviderInstaller(file)
            }
        }
    }

    private fun fallbackToManualButton() {
        val cur = _state.value
        if (cur is AppUpdateState.ReadyToInstall) {
            _state.value = cur.copy(autoInstallTriggered = false)
        }
    }

    private fun fetchLatestRelease(): Result<GithubReleaseInfo?> {
        return runCatching {
            val latestResp = httpGet(UpdateVersionComparator.LATEST_API_URL)
            if (latestResp.code in 200..299) {
                val parsed = UpdateVersionComparator.parseReleaseJson(latestResp.body)
                if (parsed != null) return@runCatching parsed
            }
            val listResp = httpGet(UpdateVersionComparator.RELEASES_LIST_API_URL)
            if (listResp.code in 200..299) {
                return@runCatching UpdateVersionComparator.parseReleasesArray(listResp.body)
            }
            if (latestResp.code == 404 && listResp.code == 404) {
                return@runCatching null
            }
            error("HTTP ${latestResp.code}")
        }
    }

    private data class HttpResponse(val code: Int, val body: String)

    private fun httpGet(urlStr: String): HttpResponse {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10_000
            readTimeout = 12_000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "NexoDino-Android/${BuildConfig.VERSION_NAME}")
        }
        return try {
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            HttpResponse(code, text)
        } finally {
            conn.disconnect()
        }
    }

    private fun downloadApk(
        release: GithubReleaseInfo,
        onProgress: (Float) -> Unit
    ): Result<File> = runCatching {
        if (!updatesDir.exists()) updatesDir.mkdirs()
        cleanupDownloadedUpdates(forceAll = true)

        val safeFileName = release.apkFileName.replace(Regex("[^A-Za-z0-9._-]"), "_")
            .ifBlank { "nexo-dino-${release.versionName}.apk" }
        val tmpFile = File(updatesDir, "$safeFileName.tmp")
        val targetFile = File(updatesDir, safeFileName)

        var currentUrl = release.apkUrl
        var connection: HttpURLConnection? = null
        var redirects = 0
        while (redirects < 6) {
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                connectTimeout = 12_000
                readTimeout = 20_000
                setRequestProperty("User-Agent", "NexoDino-Android/${BuildConfig.VERSION_NAME}")
            }
            val code = conn.responseCode
            if (code in listOf(301, 302, 303, 307, 308)) {
                val loc = conn.getHeaderField("Location")
                conn.disconnect()
                if (loc.isNullOrBlank()) error("Invalid redirect")
                currentUrl = URL(URL(currentUrl), loc).toString()
                redirects++
            } else {
                connection = conn
                break
            }
        }
        val conn = connection ?: error("Too many redirects")
        try {
            if (conn.responseCode !in 200..299) {
                error("HTTP ${conn.responseCode}")
            }
            val totalBytes = conn.contentLengthLong.takeIf { it > 0L } ?: release.apkSizeBytes
            val buffer = ByteArray(16 * 1024)
            var downloaded = 0L
            conn.inputStream.use { input ->
                FileOutputStream(tmpFile).use { output ->
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                        downloaded += read
                        if (totalBytes > 0L) {
                            onProgress((downloaded.toFloat() / totalBytes.toFloat()).coerceIn(0f, 0.99f))
                        }
                    }
                    output.flush()
                }
            }
        } finally {
            conn.disconnect()
        }

        // Verify valid APK (ZIP magic header 'PK')
        FileInputStream(tmpFile).use { fis ->
            val magic = ByteArray(2)
            if (fis.read(magic) != 2 || magic[0] != 0x50.toByte() || magic[1] != 0x4B.toByte()) {
                tmpFile.delete()
                error("Invalid APK archive")
            }
        }
        if (targetFile.exists()) targetFile.delete()
        if (!tmpFile.renameTo(targetFile)) {
            tmpFile.copyTo(targetFile, overwrite = true)
            tmpFile.delete()
        }
        markerFile.writeText(release.versionName)
        onProgress(1f)
        targetFile
    }

    private fun launchPackageInstaller(apkFile: File): Boolean {
        return runCatching {
            val installer = appContext.packageManager.packageInstaller
            val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL)
            val sessionId = installer.createSession(params)
            installer.openSession(sessionId).use { session ->
                FileInputStream(apkFile).use { input ->
                    session.openWrite("nexo_update.apk", 0, apkFile.length()).use { output ->
                        input.copyTo(output, bufferSize = 32 * 1024)
                        session.fsync(output)
                    }
                }
                val callbackIntent = Intent(ACTION_INSTALL_STATUS).apply {
                    setPackage(appContext.packageName)
                }
                val flags = PendingIntent.FLAG_UPDATE_CURRENT or
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0
                val pendingIntent = PendingIntent.getBroadcast(
                    appContext,
                    sessionId,
                    callbackIntent,
                    flags
                )
                session.commit(pendingIntent.intentSender)
            }
            true
        }.getOrDefault(false)
    }

    private fun launchFallbackFileProviderInstaller(apkFile: File) {
        runCatching {
            val contentUri = FileProvider.getUriForFile(
                appContext,
                "${BuildConfig.APPLICATION_ID}.fileprovider",
                apkFile
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(contentUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            appContext.startActivity(intent)
        }
    }

    fun release() {
        if (receiverRegistered) {
            runCatching { appContext.unregisterReceiver(installStatusReceiver) }
            receiverRegistered = false
        }
    }

    companion object {
        private const val ACTION_INSTALL_STATUS = "com.nexo.dino.an.ACTION_APK_INSTALL_STATUS"
    }
}
