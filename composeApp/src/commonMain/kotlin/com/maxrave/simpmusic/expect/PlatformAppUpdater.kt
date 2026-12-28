package com.maxrave.simpmusic.expect

import com.maxrave.simpmusic.model.AppUpdateInfo

expect object PlatformAppUpdater {
    suspend fun downloadUpdate(
        update: AppUpdateInfo,
        onProgress: (bytesDownloaded: Long, totalBytes: Long) -> Unit,
    ): Result<String>

    fun installUpdate(filePath: String): Result<Unit>
}
