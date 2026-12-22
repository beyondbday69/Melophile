package com.maxrave.simpmusic.ui.screen.player

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.maxrave.domain.manager.DataStoreManager
import com.maxrave.simpmusic.ui.component.ExplicitBadge
import com.maxrave.simpmusic.ui.theme.typo
import com.maxrave.simpmusic.viewModel.SharedViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Style-specific target geometry and typography so the flying overlays match the exact resting
 * artwork shape, inset, and title/artist scale of each Now Playing style with no end-of-flight snap.
 */
@Immutable
data class NowPlayingMorphSpec(
    val targetArtworkCornerDp: Dp = 28.dp,
    val targetArtworkIsCircle: Boolean = false,
    val targetArtworkInsetDp: Dp = 0.dp,
    val sourceArtworkIsCircle: Boolean = true,
    val sourceArtworkCornerDp: Dp = 0.dp,
    val targetTitleSizeSp: Float = 18f,
    val targetTitleWeight: FontWeight = FontWeight.SemiBold,
    val targetArtistSizeSp: Float = 13f,
    val targetTextSpacingDp: Dp = 3.dp,
)

fun morphSpecForStyle(
    nowPlayingStyle: String,
    isDesktopSource: Boolean,
): NowPlayingMorphSpec {
    val sourceIsCircle = !isDesktopSource
    val sourceCornerDp = if (isDesktopSource) 6.dp else 0.dp
    return when (nowPlayingStyle) {
        DataStoreManager.NOW_PLAYING_STYLE_M3_EXPRESSIVE ->
            NowPlayingMorphSpec(
                targetArtworkCornerDp = 28.dp,
                sourceArtworkIsCircle = sourceIsCircle,
                sourceArtworkCornerDp = sourceCornerDp,
                targetTitleSizeSp = 22f,
                targetTitleWeight = FontWeight.Black,
                targetArtistSizeSp = 15f,
                targetTextSpacingDp = 4.dp,
            )

        DataStoreManager.NOW_PLAYING_STYLE_APPLE_MUSIC ->
            NowPlayingMorphSpec(
                targetArtworkCornerDp = 0.dp,
                sourceArtworkIsCircle = sourceIsCircle,
                sourceArtworkCornerDp = sourceCornerDp,
                targetTitleSizeSp = 18f,
                targetTitleWeight = FontWeight.SemiBold,
                targetArtistSizeSp = 13f,
                targetTextSpacingDp = 4.dp,
            )

        SharedViewModel.NOW_PLAYING_STYLE_VINYL ->
            NowPlayingMorphSpec(
                targetArtworkCornerDp = 0.dp,
                targetArtworkIsCircle = true,
                sourceArtworkIsCircle = sourceIsCircle,
                sourceArtworkCornerDp = sourceCornerDp,
                targetTitleSizeSp = 25f,
                targetTitleWeight = FontWeight.Bold,
                targetArtistSizeSp = 13f,
                targetTextSpacingDp = 3.dp,
            )

        SharedViewModel.NOW_PLAYING_STYLE_GLOW ->
            NowPlayingMorphSpec(
                targetArtworkCornerDp = 28.dp,
                sourceArtworkIsCircle = sourceIsCircle,
                sourceArtworkCornerDp = sourceCornerDp,
                targetTitleSizeSp = 21f,
                targetTitleWeight = FontWeight.Bold,
                targetArtistSizeSp = 14f,
                targetTextSpacingDp = 3.dp,
            )

        else -> // Spotify / default
            NowPlayingMorphSpec(
                targetArtworkCornerDp = 8.dp,
                targetArtworkInsetDp = 3.dp,
                sourceArtworkIsCircle = sourceIsCircle,
                sourceArtworkCornerDp = sourceCornerDp,
                targetTitleSizeSp = 18f,
                targetTitleWeight = FontWeight.SemiBold,
                targetArtistSizeSp = 13f,
                targetTextSpacingDp = 3.dp,
            )
    }
}

/**
 * Single source of truth driving tap-to-open, swipe-up-to-expand, tap/back-to-close, and
 * swipe-down-to-dismiss through one shared [Animatable] with velocity-preserving springs.
 */
@Stable
class PlayerTransitionState(
    private val scope: CoroutineScope,
    initialExpanded: Boolean,
    private val onExpandedChanged: (Boolean) -> Unit,
) {
    private val animatable = Animatable(if (initialExpanded) 1f else 0f)
    private var activeJob: Job? = null
    private var dragJob: Job? = null
    private var dragProgress: Float = if (initialExpanded) 1f else 0f

    val progress: State<Float> = animatable.asState()

    var targetExpanded by mutableStateOf(initialExpanded)
        private set

    var isDragging by mutableStateOf(false)
        private set

    /** True whenever the Now Playing sheet subtree should remain composed. */
    val isSheetVisible: Boolean by derivedStateOf {
        targetExpanded || isDragging || animatable.value > 0.0005f
    }

    /** True while the flying artwork/text overlays should be mounted. */
    val isOverlayVisible: Boolean by derivedStateOf {
        val p = animatable.value
        p > 0.0005f && p < 0.9995f
    }

    /** True when the Now Playing sheet is settled at rest (safe to snapshot target bounds). */
    val isSettledExpanded: Boolean by derivedStateOf {
        targetExpanded && !isDragging && animatable.value >= 0.99f
    }

    private fun cancelActive() {
        dragJob?.cancel()
        dragJob = null
        activeJob?.cancel()
        activeJob = null
    }

    private fun snapProgressImmediate(value: Float) {
        dragJob?.cancel()
        dragJob =
            scope.launch(start = CoroutineStart.UNDISPATCHED) {
                animatable.snapTo(value)
            }
    }

    fun open(
        waitForFirstFrame: Boolean = false,
        initialVelocity: Float = 0f,
    ) {
        if (targetExpanded && !isDragging && animatable.value >= 0.999f) return
        targetExpanded = true
        isDragging = false
        onExpandedChanged(true)
        cancelActive()
        activeJob =
            scope.launch {
                if (waitForFirstFrame && animatable.value < 0.001f) {
                    // Allow a cold Now Playing subtree one frame to lay out and report its resting
                    // artwork/text bounds before the visible expansion starts.
                    withFrameNanos { }
                }
                animatable.animateTo(
                    targetValue = 1f,
                    initialVelocity = initialVelocity,
                    animationSpec = OPEN_SPRING,
                )
                animatable.snapTo(1f)
            }
    }

    fun close(initialVelocity: Float = 0f) {
        if (!targetExpanded && !isDragging && animatable.value <= 0.001f) return
        targetExpanded = false
        isDragging = false
        onExpandedChanged(false)
        cancelActive()
        activeJob =
            scope.launch {
                animatable.animateTo(
                    targetValue = 0f,
                    initialVelocity = initialVelocity,
                    animationSpec = CLOSE_SPRING,
                )
                animatable.snapTo(0f)
            }
    }

    fun snapCollapsed() {
        cancelActive()
        dragProgress = 0f
        targetExpanded = false
        isDragging = false
        onExpandedChanged(false)
        activeJob = scope.launch { animatable.snapTo(0f) }
    }

    fun startDragExpand() {
        cancelActive()
        dragProgress = animatable.value
        isDragging = true
        // Pre-mount Now Playing as soon as upward drag begins so bounds measure while lifting.
        targetExpanded = true
    }

    fun dragExpandBy(deltaY: Float, dragRangePx: Float) {
        if (dragRangePx <= 0f) return
        if (!isDragging) startDragExpand()
        dragProgress = (dragProgress - (deltaY / dragRangePx)).coerceIn(0f, 1f)
        snapProgressImmediate(dragProgress)
    }

    fun endDragExpand(velocityY: Float, dragRangePx: Float) {
        if (!isDragging) return
        val normalizedVelocity = if (dragRangePx > 0f) -velocityY / dragRangePx else 0f
        val shouldOpen = dragProgress > 0.22f || velocityY < -650f
        if (shouldOpen) {
            open(waitForFirstFrame = false, initialVelocity = normalizedVelocity.coerceAtLeast(0f))
        } else {
            close(initialVelocity = normalizedVelocity.coerceAtMost(0f))
        }
    }

    fun dragDismissBy(deltaY: Float, dragRangePx: Float) {
        if (dragRangePx <= 0f) return
        if (!isDragging) {
            cancelActive()
            dragProgress = animatable.value
            isDragging = true
        }
        dragProgress = (dragProgress - (deltaY / dragRangePx)).coerceIn(0f, 1f)
        snapProgressImmediate(dragProgress)
    }

    fun endDragDismiss(velocityY: Float, dragRangePx: Float) {
        if (!isDragging) return
        val normalizedVelocity = if (dragRangePx > 0f) -velocityY / dragRangePx else 0f
        val shouldClose = dragProgress < 0.78f || velocityY > 750f
        if (shouldClose) {
            close(initialVelocity = normalizedVelocity.coerceAtMost(0f))
        } else {
            open(waitForFirstFrame = false, initialVelocity = normalizedVelocity.coerceAtLeast(0f))
        }
    }

    fun cancelDrag() {
        if (!isDragging) return
        if (dragProgress >= 0.5f) {
            open(waitForFirstFrame = false)
        } else {
            close()
        }
    }

    /** Keeps external boolean state (e.g. deep link, navigation, BackHandler) in sync. */
    fun syncExternalExpanded(expanded: Boolean, hasCachedTargetBounds: Boolean) {
        if (isDragging) return
        if (expanded && !targetExpanded) {
            open(waitForFirstFrame = !hasCachedTargetBounds)
        } else if (!expanded && targetExpanded) {
            close()
        }
    }

    private companion object {
        // Plush, responsive launch with almost zero overshoot.
        val OPEN_SPRING =
            spring<Float>(
                dampingRatio = 0.90f,
                stiffness = 380f,
                visibilityThreshold = 0.0005f,
            )

        // Critically damped, brisk settle back into the MiniPlayer pill with no bounce.
        val CLOSE_SPRING =
            spring<Float>(
                dampingRatio = 1.0f,
                stiffness = 460f,
                visibilityThreshold = 0.0005f,
            )
    }
}

@Composable
fun rememberPlayerTransitionState(
    initialExpanded: Boolean,
    onExpandedChanged: (Boolean) -> Unit,
): PlayerTransitionState {
    val scope = rememberCoroutineScope()
    return remember(scope) {
        PlayerTransitionState(
            scope = scope,
            initialExpanded = initialExpanded,
            onExpandedChanged = onExpandedChanged,
        )
    }
}

/**
 * Zero-allocation [Shape] that clips a full-screen Now Playing sheet directly from the MiniPlayer
 * pill bounds into the full screen rect as [progress] moves 0f -> 1f.
 */
class ExpandingSheetShape(
    private val progress: State<Float>,
    private val sourceBoundsProvider: () -> Rect?,
    private val startCornerPx: Float,
    private val endCornerPx: Float,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val p = progress.value.coerceIn(0f, 1f)
        val source = sourceBoundsProvider()
        if (source == null || p >= 0.9995f) {
            val r = endCornerPx.coerceAtLeast(0f)
            return Outline.Rounded(RoundRect(0f, 0f, size.width, size.height, CornerRadius(r, r)))
        }
        val left = lerp(source.left, 0f, p).coerceIn(0f, size.width)
        val top = lerp(source.top, 0f, p).coerceIn(0f, size.height)
        val right = lerp(source.right, size.width, p).coerceIn(left, size.width)
        val bottom = lerp(source.bottom, size.height, p).coerceIn(top, size.height)
        val radius = lerp(startCornerPx, endCornerPx, p).coerceAtLeast(0f)
        return Outline.Rounded(
            RoundRect(
                left = left,
                top = top,
                right = right,
                bottom = bottom,
                cornerRadius = CornerRadius(radius, radius),
            ),
        )
    }
}

/**
 * Zero-allocation [Shape] for the flying artwork layer that inverse-scales its horizontal and
 * vertical corner radii so corners stay visually circular even during non-uniform aspect morphs.
 */
private class MorphArtworkShape(
    private val progress: State<Float>,
    private val fromWidth: Float,
    private val fromHeight: Float,
    private val toWidth: Float,
    private val toHeight: Float,
    private val startRadiusPx: Float,
    private val endRadiusPx: Float,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val p = progress.value.coerceIn(0f, 1f)
        val scaleX = (lerp(fromWidth, toWidth, p) / toWidth).coerceAtLeast(0.01f)
        val scaleY = (lerp(fromHeight, toHeight, p) / toHeight).coerceAtLeast(0.01f)
        val visualRadius = lerp(startRadiusPx, endRadiusPx, p).coerceAtLeast(0f)
        val rx = (visualRadius / scaleX).coerceIn(0f, size.width / 2f)
        val ry = (visualRadius / scaleY).coerceIn(0f, size.height / 2f)
        return Outline.Rounded(RoundRect(0f, 0f, size.width, size.height, CornerRadius(rx, ry)))
    }
}

/**
 * GPU-accelerated flying artwork overlay. Measured and positioned ONCE at the resting Now Playing
 * bounds, then scaled/translated/clipped/faded strictly inside [graphicsLayer] — zero recomposition
 * and zero image re-layout per animation frame.
 */
@Composable
fun MorphingArtworkOverlay(
    artworkBitmap: ImageBitmap?,
    artworkUrl: String?,
    progress: State<Float>,
    fromBounds: Rect?,
    toBounds: Rect?,
    spec: NowPlayingMorphSpec = NowPlayingMorphSpec(),
) {
    val isVisible by remember(progress) {
        derivedStateOf {
            val p = progress.value
            p > 0.0005f && p < 0.9995f
        }
    }
    if (!isVisible || fromBounds == null || toBounds == null || fromBounds.width <= 0f || toBounds.width <= 0f) {
        return
    }

    val density = LocalDensity.current
    val insetPx = with(density) { spec.targetArtworkInsetDp.toPx() }
    val targetRect =
        remember(toBounds, insetPx) {
            if (insetPx > 0f && toBounds.width > insetPx * 2f && toBounds.height > insetPx * 2f) {
                Rect(
                    left = toBounds.left + insetPx,
                    top = toBounds.top + insetPx,
                    right = toBounds.right - insetPx,
                    bottom = toBounds.bottom - insetPx,
                )
            } else {
                toBounds
            }
        }

    val startRadiusPx =
        if (spec.sourceArtworkIsCircle) {
            minOf(fromBounds.width, fromBounds.height) / 2f
        } else {
            with(density) { spec.sourceArtworkCornerDp.toPx() }
        }
    val endRadiusPx =
        if (spec.targetArtworkIsCircle) {
            minOf(targetRect.width, targetRect.height) / 2f
        } else {
            with(density) { spec.targetArtworkCornerDp.toPx() }
        }

    val morphShape =
        remember(progress, fromBounds, targetRect, startRadiusPx, endRadiusPx) {
            MorphArtworkShape(
                progress = progress,
                fromWidth = fromBounds.width,
                fromHeight = fromBounds.height,
                toWidth = targetRect.width,
                toHeight = targetRect.height,
                startRadiusPx = startRadiusPx,
                endRadiusPx = endRadiusPx,
            )
        }

    val targetWidthDp = with(density) { targetRect.width.toDp() }
    val targetHeightDp = with(density) { targetRect.height.toDp() }

    Box(
        modifier =
            Modifier
                .offset { IntOffset(targetRect.left.roundToInt(), targetRect.top.roundToInt()) }
                .size(width = targetWidthDp, height = targetHeightDp)
                .graphicsLayer {
                    val p = progress.value.coerceIn(0f, 1f)
                    transformOrigin = TransformOrigin(0f, 0f)
                    translationX = lerp(fromBounds.left, targetRect.left, p) - targetRect.left
                    translationY = lerp(fromBounds.top, targetRect.top, p) - targetRect.top
                    scaleX = (lerp(fromBounds.width, targetRect.width, p) / targetRect.width).coerceAtLeast(0.01f)
                    scaleY = (lerp(fromBounds.height, targetRect.height, p) / targetRect.height).coerceAtLeast(0.01f)
                    alpha = morphingArtworkOverlayAlpha(p)
                    shape = morphShape
                    clip = true
                },
    ) {
        if (artworkBitmap != null) {
            Image(
                bitmap = artworkBitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            val context = LocalPlatformContext.current
            val imageRequest =
                remember(artworkUrl) {
                    ImageRequest
                        .Builder(context)
                        .data(artworkUrl)
                        .diskCachePolicy(CachePolicy.ENABLED)
                        .crossfade(false)
                        .build()
                }
            AsyncImage(
                model = imageRequest,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

/**
 * GPU-accelerated flying title/artist overlay. Text is shaped and laid out ONCE at the resting
 * Now Playing typography, then translated/scaled smoothly in [graphicsLayer] from the MiniPlayer
 * position and visual size — eliminating per-frame font-size recomposition and glyph jitter.
 */
@Composable
fun MorphingTextOverlay(
    title: String?,
    artist: String?,
    isExplicit: Boolean,
    progress: State<Float>,
    fromBounds: Rect?,
    toBounds: Rect?,
    spec: NowPlayingMorphSpec = NowPlayingMorphSpec(),
) {
    val isVisible by remember(progress) {
        derivedStateOf {
            val p = progress.value
            p > 0.0005f && p < 0.9995f
        }
    }
    if (!isVisible || fromBounds == null || toBounds == null || fromBounds.width <= 0f || toBounds.width <= 0f || title.isNullOrBlank()) {
        return
    }

    val density = LocalDensity.current
    val targetWidthDp = with(density) { toBounds.width.toDp() }
    val startScale = (13f / spec.targetTitleSizeSp).coerceIn(0.45f, 1f)
    val startTopAlignedToCenter = fromBounds.center.y - (toBounds.height * startScale) / 2f

    Column(
        modifier =
            Modifier
                .offset { IntOffset(toBounds.left.roundToInt(), toBounds.top.roundToInt()) }
                .width(targetWidthDp)
                .graphicsLayer {
                    val p = progress.value.coerceIn(0f, 1f)
                    val s = lerp(startScale, 1f, p)
                    transformOrigin = TransformOrigin(0f, 0f)
                    translationX = lerp(fromBounds.left, toBounds.left, p) - toBounds.left
                    translationY = lerp(startTopAlignedToCenter, toBounds.top, p) - toBounds.top
                    scaleX = s
                    scaleY = s
                    alpha = morphingTextOverlayAlpha(p)
                },
    ) {
        Text(
            text = title,
            style =
                typo().titleMedium.copy(
                    fontSize = spec.targetTitleSizeSp.sp,
                    fontWeight = spec.targetTitleWeight,
                ),
            color = Color.White,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(spec.targetTextSpacingDp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (isExplicit) {
                ExplicitBadge(
                    modifier =
                        Modifier
                            .size(20.dp)
                            .padding(end = 4.dp),
                )
            }
            Text(
                text = artist ?: "",
                style = typo().bodyMedium.copy(fontSize = spec.targetArtistSizeSp.sp),
                color = Color.White.copy(alpha = 0.8f),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Opaque sheet background ramps in early (0.00..0.22) so content behind never ghosts through. */
fun nowPlayingBackdropAlpha(progress: Float): Float =
    (progress / 0.22f).coerceIn(0f, 1f)

/** Inner controls, header, and seek bar glide in once the sheet surface is mostly solid. */
fun nowPlayingContentAlpha(progress: Float): Float =
    ((progress - 0.14f) / 0.42f).coerceIn(0f, 1f)

/**
 * Flying artwork overlay handoff curve: paired with MiniPlayer artwork (1.0 until 0.05) and
 * resting Now Playing artwork (hits 1.0 at 0.92), combined opacity stays 1.0 throughout.
 */
fun morphingArtworkOverlayAlpha(progress: Float): Float =
    when {
        progress < 0.05f -> (progress / 0.05f).coerceIn(0f, 1f)
        progress > 0.92f -> ((1f - progress) / 0.08f).coerceIn(0f, 1f)
        else -> 1f
    }

/** Resting MiniPlayer artwork stays solid underneath while the overlay fades in (0.00..0.05). */
fun miniPlayerArtworkAlpha(progress: Float): Float =
    (1f - ((progress - 0.05f) / 0.06f)).coerceIn(0f, 1f)

/**
 * MiniPlayer pill chrome (container, controls, text) holds opaque while the flying overlay fades in
 * (0.00..0.05), then clears smoothly as the sheet expands over it (0.05..0.16).
 */
fun miniPlayerChromeAlpha(progress: Float): Float =
    (1f - ((progress - 0.05f) / 0.11f)).coerceIn(0f, 1f)

/** Flying text overlay handoff curve matching resting Now Playing text (0.85..0.92). */
fun morphingTextOverlayAlpha(progress: Float): Float =
    when {
        progress < 0.04f -> 0f
        progress < 0.14f -> ((progress - 0.04f) / 0.10f).coerceIn(0f, 1f)
        progress > 0.90f -> ((1f - progress) / 0.10f).coerceIn(0f, 1f)
        else -> 1f
    }

/** Bottom dock gently fades and tucks out of the way as the player sheet rises. */
fun bottomDockMorphAlpha(progress: Float): Float =
    (1f - (progress / 0.28f)).coerceIn(0f, 1f)

fun lerp(start: Float, stop: Float, fraction: Float): Float =
    start + (stop - start) * fraction
