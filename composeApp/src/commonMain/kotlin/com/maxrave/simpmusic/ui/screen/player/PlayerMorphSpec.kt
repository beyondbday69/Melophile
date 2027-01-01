@file:OptIn(ExperimentalSharedTransitionApi::class)

package com.maxrave.simpmusic.ui.screen.player

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.SeekableTransitionState
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** Spring physics matching the reference motion: damping 0.85, stiffness 230; no linear tweens. */
const val PLAYER_MORPH_DAMPING = 0.85f
const val PLAYER_MORPH_STIFFNESS = 158f
const val PLAYER_MORPH_CLOSE_DAMPING = 1f

fun playerMorphSpring() = spring<Float>(
    dampingRatio = PLAYER_MORPH_DAMPING,
    stiffness = PLAYER_MORPH_STIFFNESS,
    visibilityThreshold = 0.001f,
)

/** Shared element keys for SharedTransitionLayout. */
object PlayerSharedKeys {
    const val CARD = "player_shared_card"
    const val ART = "player_shared_art"
    const val TITLE = "player_shared_title"
    const val ARTIST = "player_shared_artist"
    const val BADGE = "player_shared_badge"
    const val HEART = "player_shared_heart"
    const val PLAY = "player_shared_play"
}

/**
 * Exact motion curve helpers copied from the reference HTML.
 * One progress value p in [0f, 1f] drives every element.
 */
object PlayerMorphCurves {
    /** Progress ring follows the art and fades out in the first 25%. */
    fun ringAlpha(progress: Float): Float = (1f - (progress * 4f).coerceIn(0f, 1f)).coerceIn(0f, 1f)

    /** Seek bar fades in over the last 40% (0.60 .. 1.00). */
    fun seekBarAlpha(progress: Float): Float = ((progress - 0.6f) / 0.4f).coerceIn(0f, 1f)

    /** Full-only controls fade in and slide up 24dp over the last 45% (0.55 .. 1.00). */
    fun fullControlsProgress(progress: Float): Float = ((progress - 0.55f) / 0.45f).coerceIn(0f, 1f)

    /** Slide-up offset in Dp for full-only controls (24dp -> 0dp). */
    fun fullControlsOffsetDp(progress: Float): Float = (1f - fullControlsProgress(progress)) * 24f

    /** Content behind scales from 1.0 down to 0.94. */
    fun behindScale(progress: Float): Float = 1f - 0.06f * progress.coerceIn(0f, 1f)

    /** Content behind fades from 1.0 down to 0.0. */
    fun behindAlpha(progress: Float): Float = 1f - progress.coerceIn(0f, 1f)

    /** Artwork corner radius morphs with q*q easing from circle (size/2) to target radius. */
    fun artCornerRadiusPx(
        currentSizePx: Float,
        targetRadiusPx: Float,
        progress: Float,
    ): Float {
        val q = progress.coerceIn(0f, 1f)
        return lerp(currentSizePx / 2f, targetRadiusPx, q * q).coerceAtLeast(0f)
    }

    /** Resting full-player shared slots are only visible at rest (p >= 0.999f) to prevent duplicates. */
    fun isFullRest(progress: Float): Boolean = progress >= 0.999f

    /** Resting mini-player shared slots are only visible at rest (p <= 0.001f) to prevent duplicates. */
    fun isMiniRest(progress: Float): Boolean = progress <= 0.001f

    /** Active morph overlay is visible strictly between 0f and 1f. */
    fun isMorphing(progress: Float): Boolean = progress > 0.001f && progress < 0.999f

    /** Velocity-aware settle decision matching reference: p + v * 0.15 > 0.5. */
    fun shouldExpandOnRelease(progress: Float, velocityPerSec: Float): Boolean =
        (progress + velocityPerSec.coerceIn(-6f, 6f) * 0.499f) > 0.5f

    /** Art leads upward (ease-out) so it never covers the travelling title. */
    fun artTop(start: Float, stop: Float, progress: Float): Float {
        val q = progress.coerceIn(0f, 1f)
        return start + (stop - start) * (1f - (1f - q) * (1f - q))
    }

    /** Linear interpolation for Floats (unclamped to allow spring overshoot where appropriate). */
    fun lerpUnclamped(start: Float, stop: Float, fraction: Float): Float =
        start + (stop - start) * fraction
}

/**
 * Measured bounds for each shared player element, updated during layout without triggering
 * per-frame recomposition.
 */
@Stable
class PlayerElementBounds {
    var card: Rect? by mutableStateOf(null)
    var canvasThumbnail by mutableStateOf(false)
    var controlsVisible by mutableStateOf(true)
    var art: Rect? by mutableStateOf(null)
    var title: Rect? by mutableStateOf(null)
    var artistRow: Rect? by mutableStateOf(null)
    var heart: Rect? by mutableStateOf(null)
    var play: Rect? by mutableStateOf(null)

    var cardColor: Color by mutableStateOf(Color.Unspecified)
    var playColor: Color by mutableStateOf(Color.Unspecified)
    var playContentColor: Color by mutableStateOf(Color.Unspecified)
    var playCornerStart: Dp by mutableStateOf(16.dp)
    var playCornerEnd: Dp by mutableStateOf(29.dp)
    var heartTint: Color by mutableStateOf(Color.Unspecified)
    var heartContainerColor: Color by mutableStateOf(Color.Transparent)
    var titleSp: Float by mutableStateOf(22f)
    var artistSp: Float by mutableStateOf(15f)
    var titleColor: Color by mutableStateOf(Color.White)
    var artistColor: Color by mutableStateOf(Color.White)
}

/**
 * Single source of truth for the MiniPlayer <-> NowPlaying morph transition.
 * Wraps [SeekableTransitionState] (false = mini, true = full) and exposes a single
 * [progressState] in 0f..1f so every animation stays in lockstep and can be interrupted
 * or reversed from any value.
 */
@Stable
class PlayerMorphController(
    val transitionState: SeekableTransitionState<Boolean>,
    private val scope: CoroutineScope,
) {
    private val _progress = mutableFloatStateOf(if (transitionState.currentState) 1f else 0f)
    val progressState: State<Float> get() = _progress
    val progress: Float get() = _progress.floatValue

    val isExpandedTarget: MutableState<Boolean> = mutableStateOf(transitionState.currentState)
    val isGestureActive: MutableState<Boolean> = mutableStateOf(false)

    private var activeJob: Job? = null

    /** Settle to [expand] using the required spring (damping 0.85, stiffness 230). */
    fun animateTo(expand: Boolean, velocity: Float = 0f) {
        isExpandedTarget.value = expand
        isGestureActive.value = false
        activeJob?.cancel()
        activeJob = scope.launch {
            val target = if (expand) 1f else 0f
            var p = _progress.floatValue
            var v = velocity.coerceIn(-6f, 6f)
            val stiffness = PLAYER_MORPH_STIFFNESS
            val ratio = if (expand) PLAYER_MORPH_DAMPING else PLAYER_MORPH_CLOSE_DAMPING
            val damping = 2f * ratio * kotlin.math.sqrt(stiffness)
            var lastNanos = 0L

            // Ensure SeekableTransitionState points toward the new target without restarting
            if (transitionState.currentState != expand) {
                val initialFraction = if (expand) p else (1f - p)
                transitionState.seekTo(
                    fraction = initialFraction.coerceIn(0f, 1f),
                    targetState = expand,
                )
            }

            while (true) {
                val frameNanos = androidx.compose.runtime.withFrameNanos { it }
                if (lastNanos == 0L) {
                    lastNanos = frameNanos
                    continue
                }
                val dt = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.032f)
                lastNanos = frameNanos

                val displacement = target - p
                val acceleration = stiffness * displacement - damping * v
                v += acceleration * dt
                p += v * dt

                val clamped = p.coerceIn(0f, 1f)
                _progress.floatValue = clamped

                if (transitionState.currentState != expand) {
                    val seekFraction = if (expand) clamped else (1f - clamped)
                    transitionState.seekTo(
                        fraction = seekFraction.coerceIn(0f, 1f),
                        targetState = expand,
                    )
                }

                if (kotlin.math.abs(target - p) < 0.0005f && kotlin.math.abs(v) < 0.002f) {
                    break
                }
            }

            _progress.floatValue = target
            transitionState.snapTo(expand)
        }
    }

    /** Immediately track finger drag or predictive back progress in [0f, 1f]. */
    fun seekToProgress(newProgress: Float) {
        activeJob?.cancel()
        val clamped = newProgress.coerceIn(0f, 1f)
        _progress.floatValue = clamped
        isGestureActive.value = true
        val targetState = !transitionState.currentState
        val fraction = if (targetState) clamped else (1f - clamped)
        activeJob = scope.launch {
            transitionState.seekTo(
                fraction = fraction.coerceIn(0f, 1f),
                targetState = targetState,
            )
        }
    }

    /** Jump immediately without animation (e.g. tablet landscape shell switch). */
    fun snapTo(expand: Boolean) {
        activeJob?.cancel()
        isExpandedTarget.value = expand
        isGestureActive.value = false
        val target = if (expand) 1f else 0f
        _progress.floatValue = target
        scope.launch {
            transitionState.snapTo(expand)
        }
    }

    fun expand() = animateTo(true)
    fun collapse() = animateTo(false)
}

@Composable
fun rememberPlayerMorphController(initialExpanded: Boolean = false): PlayerMorphController {
    val scope = rememberCoroutineScope()
    val transitionState = remember { SeekableTransitionState(initialExpanded) }
    return remember(transitionState, scope) {
        PlayerMorphController(
            transitionState = transitionState,
            scope = scope,
        )
    }
}

val LocalPlayerMorphController = compositionLocalOf<PlayerMorphController?> { null }
val LocalPlayerSharedTransitionScope = compositionLocalOf<SharedTransitionScope?> { null }
val LocalPlayerAnimatedVisibilityScope = compositionLocalOf<AnimatedVisibilityScope?> { null }
val LocalPlayerMiniBounds = compositionLocalOf<PlayerElementBounds?> { null }
val LocalPlayerFullBounds = compositionLocalOf<PlayerElementBounds?> { null }
