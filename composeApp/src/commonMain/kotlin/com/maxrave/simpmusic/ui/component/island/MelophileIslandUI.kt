package com.maxrave.simpmusic.ui.component.island

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.maxrave.simpmusic.ui.component.rememberHolderPainter
import com.maxrave.simpmusic.ui.icon.Favorite
import com.maxrave.simpmusic.ui.icon.FavoriteBorder
import com.maxrave.simpmusic.ui.icon.Pause
import com.maxrave.simpmusic.ui.icon.PlayArrow
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.icon.SkipNext
import com.maxrave.simpmusic.ui.icon.SkipPrevious
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.melophile_island
import simpmusic.composeapp.generated.resources.melophile_island_action_collapse
import simpmusic.composeapp.generated.resources.melophile_island_action_expand
import simpmusic.composeapp.generated.resources.melophile_island_action_like
import simpmusic.composeapp.generated.resources.melophile_island_action_next
import simpmusic.composeapp.generated.resources.melophile_island_action_open_player
import simpmusic.composeapp.generated.resources.melophile_island_action_pause
import simpmusic.composeapp.generated.resources.melophile_island_action_play
import simpmusic.composeapp.generated.resources.melophile_island_action_previous

data class MelophileIslandUiState(
    val trackId: String,
    val title: String,
    val artist: String,
    val artworkUrl: String?,
    val isPlaying: Boolean,
    val isLiked: Boolean,
    val progressFraction: Float,
    val syncedLyric: String?,
    val showSyncedLyric: Boolean,
    val artworkSeedColor: Color?,
    val isNextAvailable: Boolean = true,
    val isPreviousAvailable: Boolean = true,
)

data class MelophileIslandActions(
    val onPlayPause: () -> Unit,
    val onNext: () -> Unit,
    val onPrevious: () -> Unit,
    val onToggleLike: () -> Unit,
    val onOpenPlayer: () -> Unit,
)

@Composable
fun MelophileIslandOverlay(
    state: MelophileIslandUiState,
    actions: MelophileIslandActions,
    availableWidthDp: Float,
    cameraGapDp: Float = MelophileIslandSpec.DEFAULT_CAMERA_GAP_DP,
    scale: Float = 1f,
    isDark: Boolean = isSystemInDarkTheme(),
    reducedMotion: Boolean = false,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val progressAnim = remember { Animatable(if (expanded) 1f else 0f) }

    var isPressed by remember { mutableStateOf(false) }
    var isFocused by remember { mutableStateOf(false) }
    var isInteracting by remember { mutableStateOf(false) }
    var interactionEpoch by remember { mutableIntStateOf(0) }

    fun bumpInteraction() {
        interactionEpoch++
    }

    LaunchedEffect(expanded, reducedMotion) {
        val target = if (expanded) 1f else 0f
        if (reducedMotion) {
            progressAnim.snapTo(target)
        } else {
            val spec =
                if (expanded) {
                    spring<Float>(
                        dampingRatio = MelophileIslandSpec.EXPAND_DAMPING,
                        stiffness = MelophileIslandSpec.EXPAND_STIFFNESS,
                    )
                } else {
                    spring<Float>(
                        dampingRatio = MelophileIslandSpec.COLLAPSE_DAMPING,
                        stiffness = MelophileIslandSpec.COLLAPSE_STIFFNESS,
                    )
                }
            progressAnim.animateTo(target, animationSpec = spec)
        }
    }

    // Auto-collapse after 5s idle unless focused or interacting.
    LaunchedEffect(expanded, isFocused, isInteracting, interactionEpoch) {
        if (expanded && !isFocused && !isInteracting) {
            delay(MelophileIslandSpec.AUTO_COLLAPSE_IDLE_MS)
            onExpandedChange(false)
        }
    }

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && !reducedMotion) MelophileIslandSpec.PRESS_SCALE else 1f,
        animationSpec =
            if (reducedMotion) {
                snap()
            } else if (isPressed) {
                tween(durationMillis = MelophileIslandSpec.PRESS_DURATION_MS)
            } else {
                spring(
                    dampingRatio = MelophileIslandSpec.RELEASE_DAMPING,
                    stiffness = MelophileIslandSpec.RELEASE_STIFFNESS,
                )
            },
        label = "islandPressScale",
    )

    val rawPalette = remember(state.artworkSeedColor, isDark) {
        resolveIslandPalette(state.artworkSeedColor, isDark)
    }
    val themeAnimSpec =
        remember(reducedMotion) {
            if (reducedMotion) snap<Color>() else tween<Color>(MelophileIslandSpec.THEME_CHANGE_MS)
        }
    val surfaceColor by animateColorAsState(rawPalette.surface, themeAnimSpec, label = "islandSurface")
    val onSurfaceColor by animateColorAsState(rawPalette.onSurface, themeAnimSpec, label = "islandOnSurface")
    val onSurfaceVariantColor by animateColorAsState(rawPalette.onSurfaceVariant, themeAnimSpec, label = "islandVariant")
    val primaryColor by animateColorAsState(rawPalette.primary, themeAnimSpec, label = "islandPrimary")
    val outlineColor by animateColorAsState(rawPalette.outline, themeAnimSpec, label = "islandOutline")

    val p = progressAnim.value.coerceIn(0f, 1f)
    val clampedScale = scale.coerceIn(MelophileIslandSpec.MIN_SCALE, MelophileIslandSpec.MAX_SCALE)
    val maxWidthDp = (availableWidthDp - MelophileIslandSpec.SCREEN_EDGE_MARGIN_DP * 2f).coerceAtLeast(MelophileIslandSpec.COMPACT_WIDTH_DP)
    val targetWidthDp = (MelophileIslandSpec.interpolatedWidthDp(p, availableWidthDp) * clampedScale).coerceAtMost(maxWidthDp)
    val cornerRadiusDp = MelophileIslandSpec.interpolatedCornerRadiusDp(p).dp
    val innerPaddingDp = MelophileIslandSpec.interpolatedPaddingDp(p).dp
    val artSizeDp = MelophileIslandSpec.interpolatedArtSizeDp(p).dp
    val artRadiusDp = MelophileIslandSpec.interpolatedArtRadiusDp(p).dp
    val compactAlpha = MelophileIslandSpec.compactContentAlpha(p)
    val expandedAlpha = MelophileIslandSpec.expandedContentAlpha(p)
    val expandedLiftPx = with(density) { MelophileIslandSpec.expandedContentLiftDp(p).dp.toPx() }

    // Accessibility labels
    val islandTitle = stringResource(Res.string.melophile_island)
    val expandLabel = stringResource(Res.string.melophile_island_action_expand)
    val collapseLabel = stringResource(Res.string.melophile_island_action_collapse)
    val openPlayerLabel = stringResource(Res.string.melophile_island_action_open_player)
    val prevLabel = stringResource(Res.string.melophile_island_action_previous)
    val nextLabel = stringResource(Res.string.melophile_island_action_next)
    val playPauseLabel = stringResource(if (state.isPlaying) Res.string.melophile_island_action_pause else Res.string.melophile_island_action_play)
    val likeLabel = stringResource(Res.string.melophile_island_action_like)

    Surface(
        modifier =
            modifier
                .width(targetWidthDp.dp)
                .then(
                    if (p <= 0.01f) {
                        Modifier.height((MelophileIslandSpec.COMPACT_HEIGHT_DP * clampedScale).dp)
                    } else {
                        Modifier.wrapContentHeight()
                    },
                )
                .graphicsLayer {
                    scaleX = pressScale
                    scaleY = pressScale
                }
                .onFocusChanged { focusState ->
                    isFocused = focusState.hasFocus
                    if (focusState.hasFocus) bumpInteraction()
                }
                .focusable()
                .pointerInput(expanded, actions) {
                    detectTapGestures(
                        onPress = {
                            isPressed = true
                            isInteracting = true
                            bumpInteraction()
                            tryAwaitRelease()
                            isPressed = false
                            isInteracting = false
                            bumpInteraction()
                        },
                        onTap = {
                            bumpInteraction()
                            onExpandedChange(!expanded)
                        },
                        onLongPress = {
                            bumpInteraction()
                            actions.onOpenPlayer()
                        },
                    )
                }
                .pointerInput(actions) {
                    val velocityTracker = VelocityTracker()
                    var totalDragPx = 0f
                    detectHorizontalDragGestures(
                        onDragStart = {
                            totalDragPx = 0f
                            velocityTracker.resetTracking()
                            isInteracting = true
                            bumpInteraction()
                        },
                        onDragEnd = {
                            isInteracting = false
                            bumpInteraction()
                            val dragDp = with(density) { totalDragPx.toDp().value }
                            val velocityDp = with(density) { velocityTracker.calculateVelocity().x.toDp().value }
                            when (MelophileIslandSpec.resolveSwipeDirection(dragDp, velocityDp)) {
                                -1 -> if (state.isNextAvailable) actions.onNext()
                                1 -> if (state.isPreviousAvailable) actions.onPrevious()
                            }
                        },
                        onDragCancel = {
                            isInteracting = false
                            bumpInteraction()
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            totalDragPx += dragAmount
                            velocityTracker.addPosition(change.uptimeMillis, change.position)
                        },
                    )
                }
                .semantics {
                    role = Role.Button
                    contentDescription = "$islandTitle: ${state.title}, ${state.artist}"
                    customActions =
                        listOf(
                            CustomAccessibilityAction(if (expanded) collapseLabel else expandLabel) {
                                bumpInteraction()
                                onExpandedChange(!expanded)
                                true
                            },
                            CustomAccessibilityAction(openPlayerLabel) {
                                actions.onOpenPlayer()
                                true
                            },
                            CustomAccessibilityAction(playPauseLabel) {
                                bumpInteraction()
                                actions.onPlayPause()
                                true
                            },
                            CustomAccessibilityAction(nextLabel) {
                                bumpInteraction()
                                actions.onNext()
                                true
                            },
                            CustomAccessibilityAction(prevLabel) {
                                bumpInteraction()
                                actions.onPrevious()
                                true
                            },
                            CustomAccessibilityAction(likeLabel) {
                                bumpInteraction()
                                actions.onToggleLike()
                                true
                            },
                        )
                },
        shape = RoundedCornerShape(cornerRadiusDp),
        color = surfaceColor,
        contentColor = onSurfaceColor,
        border = BorderStroke(1.dp, outlineColor),
        shadowElevation = (6f + 6f * p).dp,
    ) {
        Crossfade(
            targetState = state.trackId,
            animationSpec = if (reducedMotion) snap() else tween(MelophileIslandSpec.TRACK_CROSSFADE_MS),
            label = "islandTrackCrossfade",
        ) { _ ->
            if (p < 0.5f) {
                // Compact Pill Layout
                Row(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(horizontal = innerPaddingDp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    IslandArtwork(
                        artworkUrl = state.artworkUrl,
                        contentDescription = state.title,
                        size = artSizeDp,
                        cornerRadius = artRadiusDp,
                    )
                    Spacer(Modifier.width(cameraGapDp.dp))
                    Box(
                        modifier = Modifier.alpha(compactAlpha),
                        contentAlignment = Alignment.CenterEnd,
                    ) {
                        IslandWaveform(
                            isPlaying = state.isPlaying,
                            reducedMotion = reducedMotion,
                            barColor = primaryColor,
                        )
                    }
                }
            } else {
                // Expanded M3 Expressive Card Layout
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(innerPaddingDp)
                            .graphicsLayer {
                                alpha = expandedAlpha
                                translationY = expandedLiftPx
                            },
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        IslandArtwork(
                            artworkUrl = state.artworkUrl,
                            contentDescription = state.title,
                            size = artSizeDp,
                            cornerRadius = artRadiusDp,
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = state.title.ifBlank { islandTitle },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = onSurfaceColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = state.artist,
                                style = MaterialTheme.typography.bodyMedium,
                                color = onSurfaceVariantColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (state.showSyncedLyric && !state.syncedLyric.isNullOrBlank()) {
                                Text(
                                    text = state.syncedLyric,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = primaryColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }

                    LinearProgressIndicator(
                        progress = { state.progressFraction.coerceIn(0f, 1f) },
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp)),
                        color = primaryColor,
                        trackColor = onSurfaceVariantColor.copy(alpha = 0.22f),
                        strokeCap = StrokeCap.Round,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = {
                                bumpInteraction()
                                actions.onPrevious()
                            },
                            enabled = state.isPreviousAvailable,
                            modifier = Modifier.size(MelophileIslandSpec.MIN_TOUCH_TARGET_DP.dp),
                        ) {
                            Icon(
                                imageVector = SimpIcons.SkipPrevious,
                                contentDescription = prevLabel,
                                tint = onSurfaceColor,
                            )
                        }
                        IconButton(
                            onClick = {
                                bumpInteraction()
                                actions.onPlayPause()
                            },
                            modifier = Modifier.size(MelophileIslandSpec.MIN_TOUCH_TARGET_DP.dp),
                        ) {
                            Icon(
                                imageVector = if (state.isPlaying) SimpIcons.Pause else SimpIcons.PlayArrow,
                                contentDescription = playPauseLabel,
                                tint = primaryColor,
                            )
                        }
                        IconButton(
                            onClick = {
                                bumpInteraction()
                                actions.onNext()
                            },
                            enabled = state.isNextAvailable,
                            modifier = Modifier.size(MelophileIslandSpec.MIN_TOUCH_TARGET_DP.dp),
                        ) {
                            Icon(
                                imageVector = SimpIcons.SkipNext,
                                contentDescription = nextLabel,
                                tint = onSurfaceColor,
                            )
                        }
                        IconButton(
                            onClick = {
                                bumpInteraction()
                                actions.onToggleLike()
                            },
                            modifier = Modifier.size(MelophileIslandSpec.MIN_TOUCH_TARGET_DP.dp),
                        ) {
                            Icon(
                                imageVector = if (state.isLiked) SimpIcons.Favorite else SimpIcons.FavoriteBorder,
                                contentDescription = likeLabel,
                                tint = if (state.isLiked) primaryColor else onSurfaceVariantColor,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IslandArtwork(
    artworkUrl: String?,
    contentDescription: String,
    size: Dp,
    cornerRadius: Dp,
) {
    val holder = rememberHolderPainter(isVideo = false)
    val shape = RoundedCornerShape(cornerRadius)
    if (artworkUrl.isNullOrBlank()) {
        Box(
            modifier =
                Modifier
                    .size(size)
                    .clip(shape)
                    .background(MelophileIslandSpec.FALLBACK_PURPLE.copy(alpha = 0.25f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "M",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MelophileIslandSpec.FALLBACK_PURPLE,
            )
        }
    } else {
        AsyncImage(
            model =
                ImageRequest
                    .Builder(LocalPlatformContext.current)
                    .data(artworkUrl)
                    .crossfade(true)
                    .build(),
            contentDescription = contentDescription,
            placeholder = holder,
            error = holder,
            contentScale = ContentScale.Crop,
            modifier =
                Modifier
                    .size(size)
                    .clip(shape),
        )
    }
}

@Composable
private fun IslandWaveform(
    isPlaying: Boolean,
    reducedMotion: Boolean,
    barColor: Color,
) {
    var elapsedMs by remember { mutableLongStateOf(0L) }
    LaunchedEffect(isPlaying, reducedMotion) {
        if (!isPlaying || reducedMotion) return@LaunchedEffect
        val startMs = withFrameMillis { it }
        while (true) {
            withFrameMillis { frameMs ->
                elapsedMs = (frameMs - startMs).coerceAtLeast(0L)
            }
        }
    }

    Row(
        horizontalArrangement = Arrangement.spacedBy(MelophileIslandSpec.WAVEFORM_BAR_GAP_DP.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (i in 0 until MelophileIslandSpec.WAVEFORM_BAR_COUNT) {
            val h =
                MelophileIslandSpec.waveformBarHeightDp(
                    barIndex = i,
                    elapsedMs = elapsedMs,
                    isPlaying = isPlaying,
                    reducedMotion = reducedMotion,
                )
            Box(
                modifier =
                    Modifier
                        .width(MelophileIslandSpec.WAVEFORM_BAR_WIDTH_DP.dp)
                        .height(h.dp)
                        .clip(RoundedCornerShape(1.5.dp))
                        .background(barColor),
            )
        }
    }
}
