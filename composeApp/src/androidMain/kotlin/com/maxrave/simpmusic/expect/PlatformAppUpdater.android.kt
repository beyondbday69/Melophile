package com.maxrave.simpmusic.expect

import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import com.maxrave.simpmusic.model.AppUpdateInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.koin.mp.KoinPlatform.getKoin
import java.io.File
import java.net.URL
import java.security.MessageDigest
import javax.net.ssl.HttpsURLConnection

actual object PlatformAppUpdater {
    @Suppress("DEPRECATION")
    actual suspend fun downloadUpdate(
        update: AppUpdateInfo,
        onProgress: (bytesDownloaded: Long, totalBytes: Long) -> Unit,
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val context = getKoin().get<AppCompatActivity>().applicationContext
            check("arm64-v8a" in Build.SUPPORTED_ABIS) { "This APK requires an ARM64 device" }
            val directory = File(context.cacheDir, "updates")
            check(directory.isDirectory || directory.mkdirs()) { "Cannot create update folder" }
            val apk = File.createTempFile("melophile-", ".apk", directory)
            try {
                downloadVerified(update, apk, onProgress)
                val manager = context.packageManager
                val archive = manager.getPackageArchiveInfo(apk.absolutePath, PackageManager.GET_SIGNATURES) ?: error("Invalid APK")
                check(archive.packageName == context.packageName) { "APK is for a different app" }
                val installed = manager.getPackageInfo(context.packageName, PackageManager.GET_SIGNATURES)
                val signatures = installed.signatures
                check(!signatures.isNullOrEmpty() && signatures.toSet() == archive.signatures?.toSet()) {
                    "This update uses a different signing key. Check the release notes before upgrading."
                }
                check(archive.versionCode == update.versionCode &&
                    archive.versionCode > installed.versionCode
                ) { "Unexpected APK version" }
                currentCoroutineContext().ensureActive()
                directory.listFiles()?.filter { it != apk && it.extension == "apk" }?.forEach { it.delete() }
                apk.absolutePath
            } catch (error: Exception) {
                apk.delete()
                throw error
            }
        }
    }

    private suspend fun downloadVerified(
        update: AppUpdateInfo,
        apk: File,
        onProgress: (Long, Long) -> Unit,
    ) {
        val connection = URL(update.downloadUrl).openConnection() as HttpsURLConnection
        try {
            connection.connectTimeout = 15_000
            connection.readTimeout = 30_000
            connection.setRequestProperty("User-Agent", "Melophile-Android")
            check(connection.responseCode == 200) { "Download failed (HTTP ${connection.responseCode})" }
            val digest = MessageDigest.getInstance("SHA-256")
            var received = 0L
            connection.inputStream.use { input ->
                apk.outputStream().use { output ->
                    val buffer = ByteArray(65536)
                    while (true) {
                        currentCoroutineContext().ensureActive()
                        val count = input.read(buffer)
                        if (count < 0) break
                        received += count
                        check(received <= update.apkSize) { "Unexpected APK size" }
                        digest.update(buffer, 0, count)
                        output.write(buffer, 0, count)
                        onProgress(received, update.apkSize)
                    }
                }
            }
            check(received == update.apkSize) { "Incomplete APK download" }
            val hash = digest.digest().joinToString("") { "%02x".format(it.toInt() and 0xff) }
            check(hash.equals(update.sha256, ignoreCase = true)) { "APK checksum mismatch" }
        } finally {
            connection.disconnect()
        }
    }

    actual fun installUpdate(filePath: String): Result<Unit> = runCatching {
        val activity = getKoin().get<AppCompatActivity>()
        val apk = File(filePath)
        check(apk.isFile) { "Download the update again" }
        if (!activity.packageManager.canRequestPackageInstalls()) {
            activity.startActivity(
                Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${activity.packageName}")),
            )
            error("Allow installs from Melophile, then return and tap Install Now")
        }
        val uri = FileProvider.getUriForFile(activity, "${activity.packageName}.FileProvider", apk)
        activity.startActivity(
            Intent(Intent.ACTION_VIEW)
                .setDataAndType(uri, "application/vnd.android.package-archive")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION),
        )
    }
}
