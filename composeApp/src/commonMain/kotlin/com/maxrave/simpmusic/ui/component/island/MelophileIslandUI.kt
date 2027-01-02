package com.maxrave.simpmusic.ui.component.island

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.kmpalette.rememberPaletteState
import com.materialkolor.rememberDynamicColorScheme
import com.maxrave.simpmusic.expect.ui.toImageBitmap
import com.maxrave.simpmusic.extension.getColorFromPalette
import com.maxrave.simpmusic.ui.component.rememberHolderPainter
import com.maxrave.simpmusic.ui.icon.Favorite
import com.maxrave.simpmusic.ui.icon.FavoriteBorder
import com.maxrave.simpmusic.ui.icon.Pause
import com.maxrave.simpmusic.ui.icon.PlayArrow
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.icon.SkipNext
import com.maxrave.simpmusic.ui.icon.SkipPrevious
import com.maxrave.simpmusic.ui.theme.artworkPaletteStyle
import kotlin.math.roundToInt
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

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MelophileIslandOverlay(
    state: MelophileIslandUiState,
    actions: MelophileIslandActions,
    availableWidthDp: Float,
    scale: Float = 1f,
    isDark: Boolean = isSystemInDarkTheme(),
    reducedMotion: Boolean = false,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    onMorphProgress: (Float) -> Unit = {},
) {
    val currentActions by rememberUpdatedState(actions)
    val latest by rememberUpdatedState(state)
    val changeExpanded by rememberUpdatedState(onExpandedChange)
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
            changeExpanded(false)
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

    // The system overlay outlives the activity. Derive its palette from the image
    // actually displayed here, and discard late palette results on track changes.
    val artKey = state.trackId to state.artworkUrl
    var bitmap by remember(artKey) { mutableStateOf<ImageBitmap?>(null) }
    val sampled = key(artKey) {
        val palette = rememberPaletteState()
        LaunchedEffect(bitmap) { bitmap?.let { palette.generate(it) } }
        remember(palette.palette) { palette.palette?.getColorFromPalette() }
    }
    val seed = islandSeed(sampled, state.artworkSeedColor)
    val scheme = rememberDynamicColorScheme(
        seedColor = seed,
        isDark = isDark,
        isAmoled = false,
        style = artworkPaletteStyle(seed),
    )
    val themeSpec = remember(reducedMotion, isDark) {
        if (reducedMotion) snap<Color>() else tween<Color>(MelophileIslandSpec.THEME_CHANGE_MS)
    }
    val surfaceColor by animateColorAsState(
        lerp(scheme.surfaceContainer, scheme.primaryContainer, 0.58f), themeSpec, label = "islandSurface",
    )
    val onSurfaceColor by animateColorAsState(scheme.onSurface, themeSpec, label = "islandText")
    val onSurfaceVariantColor by animateColorAsState(scheme.onSurfaceVariant, themeSpec, label = "islandArtist")
    val primaryColor by animateColorAsState(scheme.primary, themeSpec, label = "islandPrimary")
    val onPrimary by animateColorAsState(scheme.onPrimary, themeSpec, label = "islandOnPrimary")
    val tonal by animateColorAsState(scheme.secondaryContainer, themeSpec, label = "islandTonal")
    val onTonal by animateColorAsState(scheme.onSecondaryContainer, themeSpec, label = "islandOnTonal")
    val accent by animateColorAsState(scheme.tertiary, themeSpec, label = "islandAccent")
    val onAccent by animateColorAsState(scheme.onTertiary, themeSpec, label = "islandOnAccent")

    val p = progressAnim.value.coerceIn(0f, 1f)
    SideEffect { onMorphProgress(p) }
    val clampedScale = scale.coerceIn(MelophileIslandSpec.MIN_SCALE, MelophileIslandSpec.MAX_SCALE)
    val fullWidth = MelophileIslandSpec.widthDp(1f, availableWidthDp, scale)
    val targetWidthDp = MelophileIslandSpec.widthDp(p, availableWidthDp, scale)
    val compactHeight = maxOf(48f, MelophileIslandSpec.COMPACT_HEIGHT_DP * clampedScale)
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
                .graphicsLayer {
                    scaleX = pressScale
                    scaleY = pressScale
                }
                .onFocusChanged { focusState ->
                    isFocused = focusState.hasFocus
                    if (focusState.hasFocus) bumpInteraction()
                }
                .focusable()
                .pointerInput(expanded) {
                    detectTapGestures(
                        onPress = {
                            isPressed = true
                            isInteracting = true
                            bumpInteraction()
                            try {
                                tryAwaitRelease()
                            } finally {
                                isPressed = false
                                isInteracting = false
                                bumpInteraction()
                            }
                        },
                        onTap = {
                            bumpInteraction()
                            changeExpanded(!expanded)
                        },
                        onLongPress = {
                            bumpInteraction()
                            currentActions.onOpenPlayer()
                        },
                    )
                }
                .pointerInput(Unit) {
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
                                -1 -> if (latest.isNextAvailable) currentActions.onNext()
                                1 -> if (latest.isPreviousAvailable) currentActions.onPrevious()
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
        border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.18f)),
        shadowElevation = (6f + 6f * p).dp,
    ) {
        // Measure metadata at its final width throughout the spring. Only the viewport
        // changes size, so long titles never wrap or push the artwork mid-transition.
        Box(Modifier.fillMaxWidth().clipToBounds()) {
            if (p > 0f) {
                Column(
                    modifier = Modifier.layout { measurable, constraints ->
                        val width = fullWidth.dp.roundToPx()
                        val child = measurable.measure(Constraints.fixedWidth(width))
                        val start = compactHeight.dp.roundToPx()
                        val height = (start + (child.height - start) * p).roundToInt()
                        layout(constraints.maxWidth, height.coerceIn(constraints.minHeight, constraints.maxHeight)) {
                            child.placeRelative(0, 0)
                        }
                    }.graphicsLayer {
                        alpha = expandedAlpha
                        translationY = expandedLiftPx
                    }.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Column(
                        Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(start = 76.dp),
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            state.title, style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            state.artist, style = MaterialTheme.typography.bodyMedium,
                            color = onSurfaceVariantColor, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        )
                        if (state.showSyncedLyric && !state.syncedLyric.isNullOrBlank()) {
                            Text(
                                state.syncedLyric, style = MaterialTheme.typography.labelMedium,
                                color = primaryColor, maxLines = 1, overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    LinearProgressIndicator(
                        progress = { state.progressFraction.coerceIn(0f, 1f) },
                        color = primaryColor,
                        trackColor = primaryColor.copy(alpha = 0.18f),
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(50)),
                    )
                    val playRadius by animateDpAsState(
                        if (state.isPlaying) 16.dp else 28.dp,
                        if (reducedMotion) snap() else spring(dampingRatio = 0.85f, stiffness = 440f),
                        label = "islandPlayShape",
                    )
                    val ready = expanded && p > 0.9f
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = { bumpInteraction(); actions.onPrevious() },
                            enabled = ready && state.isPreviousAvailable,
                            modifier = Modifier.weight(1f).height(52.dp),
                            shape = RoundedCornerShape(26.dp, 10.dp, 10.dp, 26.dp),
                            colors = IconButtonDefaults.iconButtonColors(containerColor = tonal, contentColor = onTonal),
                        ) { Icon(SimpIcons.SkipPrevious, prevLabel) }
                        IconButton(
                            onClick = { bumpInteraction(); actions.onPlayPause() },
                            enabled = ready,
                            modifier = Modifier.weight(if (fullWidth >= 260f) 1.4f else 1f).height(56.dp),
                            shape = RoundedCornerShape(playRadius),
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = primaryColor, contentColor = onPrimary,
                                disabledContainerColor = primaryColor, disabledContentColor = onPrimary,
                            ),
                        ) {
                            Icon(
                                if (state.isPlaying) SimpIcons.Pause else SimpIcons.PlayArrow,
                                playPauseLabel, Modifier.size(32.dp),
                            )
                        }
                        IconButton(
                            onClick = { bumpInteraction(); actions.onNext() },
                            enabled = ready && state.isNextAvailable,
                            modifier = Modifier.weight(1f).height(52.dp),
                            shape = RoundedCornerShape(10.dp, 26.dp, 26.dp, 10.dp),
                            colors = IconButtonDefaults.iconButtonColors(containerColor = tonal, contentColor = onTonal),
                        ) { Icon(SimpIcons.SkipNext, nextLabel) }
                        IconButton(
                            onClick = { bumpInteraction(); actions.onToggleLike() },
                            enabled = ready,
                            modifier = Modifier.padding(start = 5.dp).size(48.dp),
                            shape = RoundedCornerShape(if (state.isLiked) 16.dp else 24.dp),
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = if (state.isLiked) accent else tonal,
                                contentColor = if (state.isLiked) onAccent else onTonal,
                            ),
                        ) { Icon(if (state.isLiked) SimpIcons.Favorite else SimpIcons.FavoriteBorder, likeLabel) }
                    }
                }
            } else {
                Spacer(Modifier.height(compactHeight.dp))
            }
            val y = innerPaddingDp + ((compactHeight - 48f) * (1f - p) / 2f).dp
            Box(Modifier.padding(start = innerPaddingDp, top = y).size(artSizeDp).clip(RoundedCornerShape(artRadiusDp))) {
                key(artKey) {
                    val context = LocalPlatformContext.current
                    val request = remember(context, reducedMotion, artKey) {
                        ImageRequest.Builder(context).data(state.artworkUrl).size(224, 224)
                            .crossfade(if (reducedMotion) 0 else MelophileIslandSpec.TRACK_CROSSFADE_MS).build()
                    }
                    val holder = rememberHolderPainter()
                    AsyncImage(
                        model = request, contentDescription = null, contentScale = ContentScale.Crop,
                        placeholder = holder, error = holder, fallback = holder,
                        onSuccess = { result -> bitmap = result.result.image.toImageBitmap() },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
            if (compactAlpha > 0f) {
                Box(
                    Modifier.align(Alignment.TopEnd).padding(end = 14.dp).height(compactHeight.dp).alpha(compactAlpha),
                    contentAlignment = Alignment.Center,
                ) {
                    IslandWaveform(state.isPlaying, reducedMotion, primaryColor)
                }
            }
        }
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
