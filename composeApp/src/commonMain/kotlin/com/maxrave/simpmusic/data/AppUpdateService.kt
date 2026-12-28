package com.maxrave.simpmusic.data

import com.maxrave.simpmusic.BuildKonfig
import com.maxrave.simpmusic.model.AppUpdateInfo
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.longOrNull

class AppUpdateService(
    private val client: HttpClient = HttpClient(CIO),
) {
    suspend fun getLatestRelease(): AppUpdateInfo {
        val response =
            client.get("https://api.github.com/repos/$REPOSITORY/releases?per_page=100") {
                header("User-Agent", "Melophile-Android")
                header("Accept", "application/vnd.github+json")
            }
        check(response.status.isSuccess()) { "GitHub returned HTTP ${response.status.value}" }
        return selectRelease(response.bodyAsText(), BuildKonfig.apkVariant)
            ?: error("No compatible Melophile APK found")
    }
}

private const val REPOSITORY = "beyondbday69/Melophile"
internal const val MELOPHILE_RELEASES = "https://github.com/$REPOSITORY/releases"
private val releaseTag = Regex("""v(\d+\.\d+\.\d+-b(\d+)-\d{12,14})""")
private val digestPattern = Regex("sha256:([a-fA-F0-9]{64})")

// build-apk.yml publishes prereleases. GitHub's release order can differ from Android version order.
internal fun selectRelease(payload: String, variant: String): AppUpdateInfo? =
    Json.parseToJsonElement(payload).jsonArray.mapNotNull { item ->
        val release = item as? JsonObject ?: return@mapNotNull null
        if (release["draft"]?.jsonPrimitive?.booleanOrNull != false) return@mapNotNull null
        val tag = release["tag_name"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
        val (version, build) = releaseTag.matchEntire(tag)?.destructured ?: return@mapNotNull null
        val buildNumber = build.toIntOrNull() ?: return@mapNotNull null
        val name = "Melophile-$version-$variant-release-arm64-v8a.apk"
        val url = "$MELOPHILE_RELEASES/download/$tag/$name"
        val assets = release["assets"] as? JsonArray ?: return@mapNotNull null
        val apk = assets.filterIsInstance<JsonObject>().firstOrNull {
            it["name"]?.jsonPrimitive?.contentOrNull == name &&
                it["browser_download_url"]?.jsonPrimitive?.contentOrNull == url &&
                it["state"]?.jsonPrimitive?.contentOrNull == "uploaded"
        } ?: return@mapNotNull null
        val size = apk["size"]?.jsonPrimitive?.longOrNull?.takeIf { it > 0 } ?: return@mapNotNull null
        val digest = apk["digest"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
        val hash = digestPattern.matchEntire(digest)?.groupValues?.get(1) ?: return@mapNotNull null
        AppUpdateInfo(
            tagName = tag,
            releaseTime = release["published_at"]?.jsonPrimitive?.contentOrNull,
            body = release["body"]?.jsonPrimitive?.contentOrNull.orEmpty(),
            downloadUrl = url,
            fileName = name,
            apkSize = size,
            sha256 = hash,
            versionCode = 59000 + buildNumber,
        )
    }.maxByOrNull { it.versionCode }
