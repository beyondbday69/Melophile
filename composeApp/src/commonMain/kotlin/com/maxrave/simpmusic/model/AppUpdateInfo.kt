package com.maxrave.simpmusic.model

data class AppUpdateInfo(
    val tagName: String,
    val releaseTime: String?,
    val body: String,
    val downloadUrl: String,
    val fileName: String,
    val apkSize: Long,
    val sha256: String,
    val versionCode: Int,
)
