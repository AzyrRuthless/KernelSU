package me.weishu.kernelsu.ui.util

import android.net.Uri
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.withContext
import me.weishu.kernelsu.data.registry.ExpectedFile
import me.weishu.kernelsu.ksuApp
import me.weishu.kernelsu.ui.util.module.LatestVersionInfo
import okhttp3.Request
import org.json.JSONArray

/**
 * @author weishu
 * @date 2023/6/22.
 */
suspend fun download(
    url: String,
    fileName: String,
    onDownloaded: (Uri) -> Unit = {},
    onDownloading: () -> Unit = {},
    onProgress: (Int) -> Unit = {},
    expected: ExpectedFile? = null,
    onFailed: (DownloadManager.DownloadState) -> Unit = {},
) {
    onDownloading()

    val downloadId = DownloadManager.enqueue(
        context = ksuApp,
        url = url,
        fileName = fileName,
        onCompleted = onDownloaded,
        expected = expected,
    )

    val finalState = DownloadManager.downloads
        .onEach { map -> map[downloadId]?.let { onProgress(it.progress) } }
        .first { map ->
            val status = map[downloadId]?.status
            status == DownloadManager.Status.COMPLETED ||
                status == DownloadManager.Status.FAILED
        }[downloadId]
    if (finalState?.status == DownloadManager.Status.FAILED) {
        withContext(Dispatchers.Main) { onFailed(finalState) }
    }
}

internal suspend fun isDownloadAvailable(uri: Uri): Boolean = withContext(Dispatchers.IO) {
    runCatching {
        ksuApp.contentResolver.openFileDescriptor(uri, "r").use { it != null }
    }.getOrDefault(false)
}

suspend fun checkNewVersion(): LatestVersionInfo = runCatching {
    val url = "https://api.github.com/repos/AzyrRuthless/KernelSU/releases?per_page=10"
    val request = Request.Builder().url(url).build()
    val releases = ksuApp.updateHttpClient.newCall(request).readBody(timeoutMillis = 5_000) {
        JSONArray(it.string())
    }
    val versionPattern = Regex("_(\\d+)-[^/]*\\.apk$")
    for (r in 0 until releases.length()) {
        val release = releases.optJSONObject(r) ?: continue
        if (release.optBoolean("draft")) continue

        val changelog = if (release.isNull("body")) "" else release.optString("body")
        val assets = release.optJSONArray("assets") ?: continue
        for (i in 0 until assets.length()) {
            val asset = assets.optJSONObject(i) ?: continue
            val name = asset.optString("name")
            val match = versionPattern.find(name) ?: continue
            val versionCode = match.groupValues[1].toIntOrNull() ?: continue
            val downloadUrl = asset.optString("browser_download_url")
            if (downloadUrl.isEmpty()) continue
            return@runCatching LatestVersionInfo(
                versionCode = versionCode,
                downloadUrl = downloadUrl,
                changelog = changelog,
            )
        }
    }
    LatestVersionInfo()
}.getOrElse {
    if (it is CancellationException) throw it
    LatestVersionInfo()
}
