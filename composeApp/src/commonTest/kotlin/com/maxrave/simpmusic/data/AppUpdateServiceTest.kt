package com.maxrave.simpmusic.data

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AppUpdateServiceTest {
    private fun release(build: Int, variant: String = "full", draft: Boolean = false): String {
        val version = "2.2.0-b$build-202612281807"
        val name = "Melophile-$version-$variant-release-arm64-v8a.apk"
        return """
            {"tag_name":"v$version","draft":$draft,"prerelease":true,"assets":[{
              "name":"$name","state":"uploaded","size":1234,"digest":"sha256:${"a".repeat(64)}",
              "browser_download_url":"$MELOPHILE_RELEASES/download/v$version/$name"
            }]}
        """.trimIndent()
    }

    @Test
    fun selectsNewestCompatibleBuildRegardlessOfFeedOrder() {
        val feed = "[${release(9)},${release(52)},${release(53, "foss")},${release(54, draft = true)}]"
        assertEquals(59052, selectRelease(feed, "full")?.versionCode)
        assertEquals(59053, selectRelease(feed, "foss")?.versionCode)
    }

    @Test
    fun skipsIncompleteOrUnexpectedAssets() {
        val feed = "[${release(52)}]"
        assertNull(selectRelease(feed.replace("uploaded", "starter"), "full"))
        assertNull(selectRelease(feed.replace("sha256:", ""), "full"))
        assertNull(selectRelease(feed.replace("github.com", "example.com"), "full"))
        assertNull(selectRelease(feed.replace("arm64-v8a", "x86"), "full"))
        assertNull(selectRelease(feed.replace("release-arm64", "debug-arm64"), "full"))
    }
}
