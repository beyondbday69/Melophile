package com.maxrave.simpmusic.ui.component.island

import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MelophileIslandSpecTest {
    @Test
    fun geometryClampsProgressAndScalesWithinBounds() {
        assertEquals(MelophileIslandSpec.COMPACT_WIDTH_DP, MelophileIslandSpec.interpolatedWidthDp(-0.5f, 400f))
        assertEquals(360f, MelophileIslandSpec.interpolatedWidthDp(1.5f, 400f))
        assertEquals(300f - 24f, MelophileIslandSpec.interpolatedWidthDp(1f, 300f))
        assertEquals(MelophileIslandSpec.COMPACT_CORNER_RADIUS_DP, MelophileIslandSpec.interpolatedCornerRadiusDp(-1f))
        assertEquals(MelophileIslandSpec.EXPANDED_CORNER_RADIUS_DP, MelophileIslandSpec.interpolatedCornerRadiusDp(2f))
        assertEquals(MelophileIslandSpec.COMPACT_ART_SIZE_DP, MelophileIslandSpec.interpolatedArtSizeDp(0f))
        assertEquals(MelophileIslandSpec.EXPANDED_ART_SIZE_DP, MelophileIslandSpec.interpolatedArtSizeDp(1f))
    }

    @Test
    fun waveformStopsAnimatingWhenPausedAndRespectsReducedMotion() {
        for (i in 0 until MelophileIslandSpec.WAVEFORM_BAR_COUNT) {
            assertEquals(
                MelophileIslandSpec.WAVEFORM_BAR_MIN_HEIGHT_DP,
                MelophileIslandSpec.waveformBarHeightDp(i, elapsedMs = 250L, isPlaying = false, reducedMotion = false),
            )
            val reduced = MelophileIslandSpec.waveformBarHeightDp(i, elapsedMs = 250L, isPlaying = true, reducedMotion = true)
            assertEquals(
                reduced,
                MelophileIslandSpec.waveformBarHeightDp(i, elapsedMs = 600L, isPlaying = true, reducedMotion = true),
            )
        }
        val bar0 = MelophileIslandSpec.waveformBarHeightDp(0, elapsedMs = 180L, isPlaying = true, reducedMotion = false)
        val bar1 = MelophileIslandSpec.waveformBarHeightDp(1, elapsedMs = 180L, isPlaying = true, reducedMotion = false)
        assertTrue(bar0 != bar1, "Staggered bars should differ at the same timestamp while playing")
    }

    @Test
    fun swipeResolvesDistanceAndVelocityThresholds() {
        assertEquals(0, MelophileIslandSpec.resolveSwipeDirection(20f, 100f))
        assertEquals(-1, MelophileIslandSpec.resolveSwipeDirection(-48f, 0f))
        assertEquals(1, MelophileIslandSpec.resolveSwipeDirection(48f, 0f))
        assertEquals(-1, MelophileIslandSpec.resolveSwipeDirection(-10f, -800f))
        assertEquals(1, MelophileIslandSpec.resolveSwipeDirection(10f, 800f))
    }

    @Test
    fun placementAvoidsCenterAndSideCutoutsAcrossPhoneAndTablet() {
        val centerCutout = IslandCutoutRectDp(left = 180f, top = 0f, right = 212f, bottom = 34f)
        val phonePlacement =
            computeIslandPlacement(
                availableWidthDp = 392f,
                availableHeightDp = 852f,
                topInsetDp = 28f,
                cutoutRects = listOf(centerCutout),
                userOffsetXDp = 0f,
                userOffsetYDp = 0f,
                scale = 1f,
                progress = 0f,
            )
        assertTrue(phonePlacement.yDp >= centerCutout.bottom + 6f)
        assertTrue(phonePlacement.cameraGapDp >= MelophileIslandSpec.DEFAULT_CAMERA_GAP_DP)

        val tabletPlacement =
            computeIslandPlacement(
                availableWidthDp = 1024f,
                availableHeightDp = 768f,
                topInsetDp = 24f,
                cutoutRects = emptyList(),
                userOffsetXDp = 500f,
                userOffsetYDp = 0f,
                scale = 1f,
                progress = 1f,
            )
        assertEquals(360f, tabletPlacement.widthDp)
        assertTrue(tabletPlacement.xDp + tabletPlacement.widthDp <= 1024f - MelophileIslandSpec.SCREEN_EDGE_MARGIN_DP + 0.01f)
    }

    @Test
    fun suppressionAndRenderTargetHandleLockScreenVideoPipMorphAndFallback() {
        val base =
            IslandVisibilityInput(
                enabled = true,
                hasActiveTrack = true,
                isPlaybackEnded = false,
                isScreenOff = false,
                isKeyguardLocked = false,
                isInPictureInPicture = false,
                isVideoPlaying = false,
                isExpandedPlayerVisible = false,
                isMorphActive = false,
                isAppInForeground = false,
                hasOverlayPermission = true,
            )
        assertFalse(shouldSuppressIsland(base))
        assertEquals(IslandRenderTarget.SYSTEM_OVERLAY, resolveIslandRenderTarget(base))

        // Permission denied/revoked -> in-app fallback when in foreground, NONE in background
        assertEquals(
            IslandRenderTarget.IN_APP_FALLBACK,
            resolveIslandRenderTarget(base.copy(hasOverlayPermission = false, isAppInForeground = true)),
        )
        assertEquals(
            IslandRenderTarget.NONE,
            resolveIslandRenderTarget(base.copy(hasOverlayPermission = false, isAppInForeground = false)),
        )

        // Suppressed states
        assertEquals(IslandRenderTarget.NONE, resolveIslandRenderTarget(base.copy(enabled = false)))
        assertEquals(IslandRenderTarget.NONE, resolveIslandRenderTarget(base.copy(hasActiveTrack = false)))
        assertEquals(IslandRenderTarget.NONE, resolveIslandRenderTarget(base.copy(isPlaybackEnded = true)))
        assertEquals(IslandRenderTarget.NONE, resolveIslandRenderTarget(base.copy(isScreenOff = true)))
        assertEquals(IslandRenderTarget.NONE, resolveIslandRenderTarget(base.copy(isKeyguardLocked = true)))
        assertEquals(IslandRenderTarget.NONE, resolveIslandRenderTarget(base.copy(isInPictureInPicture = true)))
        assertEquals(IslandRenderTarget.NONE, resolveIslandRenderTarget(base.copy(isVideoPlaying = true)))
        assertEquals(
            IslandRenderTarget.NONE,
            resolveIslandRenderTarget(base.copy(isAppInForeground = true, isExpandedPlayerVisible = true)),
        )
        assertEquals(
            IslandRenderTarget.NONE,
            resolveIslandRenderTarget(base.copy(isAppInForeground = true, isMorphActive = true)),
        )
    }

    @Test
    fun overlayPrefersFreshArtworkAndRejectsEmptySamples() {
        assertEquals(Color.Red, islandSeed(Color.Red, Color.Blue))
        assertEquals(Color.Blue, islandSeed(Color.Black, Color.Blue))
        assertEquals(MelophileIslandSpec.FALLBACK_PURPLE, islandSeed(Color.Unspecified, null))
    }

    @Test
    fun windowTracksContentDuringReversedMorph() {
        for (width in listOf(280f, 360f, 800f)) {
            for (scale in listOf(0.8f, 1f, 1.25f)) {
                for (step in 100 downTo 0) {
                    val p = step / 100f
                    val placement = computeIslandPlacement(width, 820f, 28f, emptyList(), 90f, 0f, scale, p)
                    assertEquals(MelophileIslandSpec.widthDp(p, width, scale), placement.widthDp)
                    assertTrue(placement.xDp + placement.widthDp <= width - 11.99f)
                }
            }
        }
    }
}
