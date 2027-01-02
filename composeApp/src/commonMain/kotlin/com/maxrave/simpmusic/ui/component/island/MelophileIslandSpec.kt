package com.maxrave.simpmusic.ui.component.island

import androidx.compose.ui.graphics.Color
import com.maxrave.simpmusic.ui.theme.appPrimary
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * Pure specification, geometry, cutout avoidance, suppression, and theme helpers for Melophile Island.
 * Kept free of Android framework dependencies so every rule is unit-tested in commonTest.
 */
object MelophileIslandSpec {
    // Compact pill dimensions (dp)
    const val COMPACT_WIDTH_DP = 152f
    const val COMPACT_HEIGHT_DP = 48f
    const val COMPACT_CORNER_RADIUS_DP = 24f
    const val COMPACT_INSET_DP = 8f
    const val COMPACT_ART_SIZE_DP = 32f
    const val COMPACT_ART_RADIUS_DP = 16f

    // Waveform bars (dp / ms)
    const val WAVEFORM_BAR_COUNT = 4
    const val WAVEFORM_BAR_WIDTH_DP = 3f
    const val WAVEFORM_BAR_GAP_DP = 3f
    const val WAVEFORM_BAR_MIN_HEIGHT_DP = 5f
    const val WAVEFORM_BAR_MAX_HEIGHT_DP = 18f
    const val WAVEFORM_CYCLE_MS = 720
    const val WAVEFORM_STAGGER_MS = 90

    // Expanded card dimensions (dp)
    const val EXPANDED_MAX_WIDTH_DP = 360f
    const val EXPANDED_HORIZONTAL_MARGIN_DP = 24f
    const val EXPANDED_CORNER_RADIUS_DP = 32f
    const val EXPANDED_PADDING_DP = 12f
    const val EXPANDED_ART_SIZE_DP = 64f
    const val EXPANDED_ART_RADIUS_DP = 20f
    const val MIN_TOUCH_TARGET_DP = 48f
    const val DEFAULT_CAMERA_GAP_DP = 12f
    const val SCREEN_EDGE_MARGIN_DP = 12f

    // Motion timings & springs
    const val EXPAND_DAMPING = 0.82f
    const val EXPAND_STIFFNESS = 380f
    const val COLLAPSE_DAMPING = 0.95f
    const val COLLAPSE_STIFFNESS = 520f
    const val OUTGOING_FADE_MS = 90
    const val INCOMING_FADE_MS = 160
    const val INCOMING_DELAY_MS = 70
    const val INCOMING_LIFT_DP = 8f
    const val PRESS_SCALE = 0.96f
    const val PRESS_DURATION_MS = 80
    const val RELEASE_DAMPING = 0.8f
    const val RELEASE_STIFFNESS = 650f
    const val TRACK_CROSSFADE_MS = 200
    const val THEME_CHANGE_MS = 320

    // Interactions & idle timeout
    const val AUTO_COLLAPSE_IDLE_MS = 5_000L
    const val SWIPE_DISTANCE_THRESHOLD_DP = 48f
    const val SWIPE_VELOCITY_THRESHOLD_DP_PER_SEC = 800f

    // User adjustment bounds
    const val MIN_OFFSET_X_DP = -120f
    const val MAX_OFFSET_X_DP = 120f
    const val MIN_OFFSET_Y_DP = -24f
    const val MAX_OFFSET_Y_DP = 160f
    const val MIN_SCALE = 0.8f
    const val MAX_SCALE = 1.25f

    /** Purple M fallback seed color. */
    val FALLBACK_PURPLE: Color = appPrimary

    fun expandedWidthDp(availableWidthDp: Float): Float =
        min(EXPANDED_MAX_WIDTH_DP, (availableWidthDp - EXPANDED_HORIZONTAL_MARGIN_DP).coerceAtLeast(COMPACT_WIDTH_DP))

    fun interpolatedWidthDp(
        progress: Float,
        availableWidthDp: Float,
    ): Float {
        val p = progress.coerceIn(0f, 1f)
        val expanded = expandedWidthDp(availableWidthDp)
        return COMPACT_WIDTH_DP + (expanded - COMPACT_WIDTH_DP) * p
    }

    // Both the window and its content must use identical endpoints at every scale.
    fun widthDp(progress: Float, availableWidthDp: Float, scale: Float): Float {
        val limit = (availableWidthDp - 2f * SCREEN_EDGE_MARGIN_DP).coerceAtLeast(1f)
        val factor = scale.coerceIn(MIN_SCALE, MAX_SCALE)
        val start = (COMPACT_WIDTH_DP * factor).coerceAtMost(limit)
        // Four 48dp targets, spacing and outer padding.
        val end = (expandedWidthDp(availableWidthDp) * factor).coerceIn(232f, EXPANDED_MAX_WIDTH_DP).coerceAtMost(limit)
        return start + (end - start) * progress.coerceIn(0f, 1f)
    }

    fun interpolatedCornerRadiusDp(progress: Float): Float {
        val p = progress.coerceIn(0f, 1f)
        return COMPACT_CORNER_RADIUS_DP + (EXPANDED_CORNER_RADIUS_DP - COMPACT_CORNER_RADIUS_DP) * p
    }

    fun interpolatedPaddingDp(progress: Float): Float {
        val p = progress.coerceIn(0f, 1f)
        return COMPACT_INSET_DP + (EXPANDED_PADDING_DP - COMPACT_INSET_DP) * p
    }

    fun interpolatedArtSizeDp(progress: Float): Float {
        val p = progress.coerceIn(0f, 1f)
        return COMPACT_ART_SIZE_DP + (EXPANDED_ART_SIZE_DP - COMPACT_ART_SIZE_DP) * p
    }

    fun interpolatedArtRadiusDp(progress: Float): Float {
        val p = progress.coerceIn(0f, 1f)
        return COMPACT_ART_RADIUS_DP + (EXPANDED_ART_RADIUS_DP - COMPACT_ART_RADIUS_DP) * p
    }

    fun compactContentAlpha(progress: Float): Float {
        val p = progress.coerceIn(0f, 1f)
        // Fades out over the first 90ms-equivalent portion (~0.35 of morph)
        return (1f - (p / 0.35f)).coerceIn(0f, 1f)
    }

    fun expandedContentAlpha(progress: Float): Float {
        val p = progress.coerceIn(0f, 1f)
        // Enters after ~70ms delay (~0.25 of morph) over the remaining span
        return ((p - 0.25f) / 0.75f).coerceIn(0f, 1f)
    }

    fun expandedContentLiftDp(progress: Float): Float =
        (1f - expandedContentAlpha(progress)) * INCOMING_LIFT_DP

    /**
     * Returns -1 for swipe left (next track), +1 for swipe right (previous track), or 0 for no skip.
     */
    fun resolveSwipeDirection(
        totalDragDp: Float,
        velocityDpPerSec: Float,
    ): Int {
        val distanceTriggered = abs(totalDragDp) >= SWIPE_DISTANCE_THRESHOLD_DP
        val velocityTriggered = abs(velocityDpPerSec) >= SWIPE_VELOCITY_THRESHOLD_DP_PER_SEC
        if (!distanceTriggered && !velocityTriggered) return 0
        val signal = if (abs(totalDragDp) >= 8f) totalDragDp else velocityDpPerSec
        return if (signal < 0f) -1 else 1
    }

    fun waveformBarHeightDp(
        barIndex: Int,
        elapsedMs: Long,
        isPlaying: Boolean,
        reducedMotion: Boolean,
    ): Float {
        if (!isPlaying) return WAVEFORM_BAR_MIN_HEIGHT_DP
        if (reducedMotion) {
            // Static expressive cadence when reduced motion is enabled while playing
            return when (barIndex % WAVEFORM_BAR_COUNT) {
                0 -> 10f
                1 -> 16f
                2 -> 12f
                else -> 8f
            }
        }
        val cycle = WAVEFORM_CYCLE_MS.toFloat()
        val phase = ((elapsedMs + barIndex * WAVEFORM_STAGGER_MS) % WAVEFORM_CYCLE_MS) / cycle
        // Smooth symmetric triangle-sine wave in [0, 1]
        val wave = 0.5f - 0.5f * kotlin.math.cos(phase * 2f * kotlin.math.PI).toFloat()
        return WAVEFORM_BAR_MIN_HEIGHT_DP + (WAVEFORM_BAR_MAX_HEIGHT_DP - WAVEFORM_BAR_MIN_HEIGHT_DP) * wave
    }
}

data class IslandCutoutRectDp(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
) {
    val width: Float get() = (right - left).coerceAtLeast(0f)
    val height: Float get() = (bottom - top).coerceAtLeast(0f)
    val centerX: Float get() = (left + right) / 2f
}

data class IslandPlacement(
    val xDp: Float,
    val yDp: Float,
    val widthDp: Float,
    val cameraGapDp: Float,
)

/**
 * Computes safe X/Y placement and camera gap in dp, respecting status bar insets,
 * display cutouts (punch-hole left/center/right or notch), rotation, tablets, and user offsets.
 */
fun computeIslandPlacement(
    availableWidthDp: Float,
    availableHeightDp: Float,
    topInsetDp: Float,
    cutoutRects: List<IslandCutoutRectDp>,
    userOffsetXDp: Float,
    userOffsetYDp: Float,
    scale: Float,
    progress: Float,
): IslandPlacement {
    val scaledWidth = MelophileIslandSpec.widthDp(progress, availableWidthDp, scale)
    val centeredX = (availableWidthDp - scaledWidth) / 2f
    val clampedOffsetX = userOffsetXDp.coerceIn(MelophileIslandSpec.MIN_OFFSET_X_DP, MelophileIslandSpec.MAX_OFFSET_X_DP)
    var x = (centeredX + clampedOffsetX).coerceIn(
        MelophileIslandSpec.SCREEN_EDGE_MARGIN_DP,
        (availableWidthDp - scaledWidth - MelophileIslandSpec.SCREEN_EDGE_MARGIN_DP).coerceAtLeast(MelophileIslandSpec.SCREEN_EDGE_MARGIN_DP),
    )

    // Base Y sits cleanly below status bar / cutout unless the cutout is small enough to sit beside.
    val topCutouts = cutoutRects.filter { it.top < 64f && it.width > 0f && it.height > 0f }
    val centerCutout = topCutouts.firstOrNull {
        abs(it.centerX - availableWidthDp / 2f) < availableWidthDp * 0.22f
    }
    val maxCutoutBottom = topCutouts.maxOfOrNull { it.bottom } ?: 0f
    val safeTopBase = max(topInsetDp, maxCutoutBottom) + 8f

    val clampedOffsetY = userOffsetYDp.coerceIn(MelophileIslandSpec.MIN_OFFSET_Y_DP, MelophileIslandSpec.MAX_OFFSET_Y_DP)
    val maxTop = (availableHeightDp - 200f).coerceAtLeast(safeTopBase)
    val y = (safeTopBase + clampedOffsetY).coerceIn(8f, maxTop)

    // If a top cutout overlaps the horizontal span of the island and we are near the top bar,
    // ensure we clear it vertically or provide an inner camera gap.
    val overlappingCutout = topCutouts.firstOrNull { cutout ->
        x < cutout.right + 8f && (x + scaledWidth) > cutout.left - 8f && y < cutout.bottom + 4f
    }
    val finalY =
        if (overlappingCutout != null && clampedOffsetY >= 0f) {
            max(y, overlappingCutout.bottom + 6f)
        } else {
            y
        }

    // If there is a side cutout on the left/right at the same Y band, nudge X away if possible.
    if (overlappingCutout != null && overlappingCutout != centerCutout && finalY < overlappingCutout.bottom + 4f) {
        if (overlappingCutout.centerX < availableWidthDp / 2f) {
            x = max(x, overlappingCutout.right + 8f)
        } else {
            x = min(x, overlappingCutout.left - scaledWidth - 8f)
        }
        x = x.coerceIn(
            MelophileIslandSpec.SCREEN_EDGE_MARGIN_DP,
            (availableWidthDp - scaledWidth - MelophileIslandSpec.SCREEN_EDGE_MARGIN_DP).coerceAtLeast(MelophileIslandSpec.SCREEN_EDGE_MARGIN_DP),
        )
    }

    val cameraGapDp =
        if (centerCutout != null) {
            max(MelophileIslandSpec.DEFAULT_CAMERA_GAP_DP, (centerCutout.width * 0.35f).coerceAtMost(28f))
        } else {
            MelophileIslandSpec.DEFAULT_CAMERA_GAP_DP
        }

    return IslandPlacement(
        xDp = x,
        yDp = finalY,
        widthDp = scaledWidth,
        cameraGapDp = cameraGapDp,
    )
}

data class IslandVisibilityInput(
    val enabled: Boolean,
    val hasActiveTrack: Boolean,
    val isPlaybackEnded: Boolean,
    val isScreenOff: Boolean,
    val isKeyguardLocked: Boolean,
    val isInPictureInPicture: Boolean,
    val isVideoPlaying: Boolean,
    val isExpandedPlayerVisible: Boolean,
    val isMorphActive: Boolean,
    val isAppInForeground: Boolean,
    val hasOverlayPermission: Boolean,
)

enum class IslandRenderTarget {
    NONE,
    SYSTEM_OVERLAY,
    IN_APP_FALLBACK,
}

fun shouldSuppressIsland(input: IslandVisibilityInput): Boolean {
    if (!input.enabled) return true
    if (!input.hasActiveTrack || input.isPlaybackEnded) return true
    if (input.isScreenOff || input.isKeyguardLocked) return true
    if (input.isInPictureInPicture) return true
    if (input.isVideoPlaying) return true
    if (input.isAppInForeground && (input.isExpandedPlayerVisible || input.isMorphActive)) return true
    return false
}

fun resolveIslandRenderTarget(input: IslandVisibilityInput): IslandRenderTarget {
    if (shouldSuppressIsland(input)) return IslandRenderTarget.NONE
    return when {
        input.hasOverlayPermission -> IslandRenderTarget.SYSTEM_OVERLAY
        input.isAppInForeground -> IslandRenderTarget.IN_APP_FALLBACK
        else -> IslandRenderTarget.NONE
    }
}

// The system overlay may receive the new cover before the host activity resumes.
internal fun islandSeed(sample: Color?, host: Color?): Color =
    sample?.takeUnless { it == Color.Black || it == Color.Unspecified }
        ?: host?.takeUnless { it == Color.Black || it == Color.Unspecified }
        ?: MelophileIslandSpec.FALLBACK_PURPLE
