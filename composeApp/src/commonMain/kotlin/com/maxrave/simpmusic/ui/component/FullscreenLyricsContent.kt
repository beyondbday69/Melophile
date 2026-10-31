package com.maxrave.simpmusic.ui.component

import androidx.compose.animation.Animatable
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.MarqueeAnimationMode
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.maxrave.domain.manager.DataStoreManager
import com.maxrave.simpmusic.Platform
import com.maxrave.simpmusic.expect.toggleMiniPlayer
import com.maxrave.simpmusic.expect.ui.PlatformBackdrop
import com.maxrave.simpmusic.expect.ui.isLyricsBlurSupported
import com.maxrave.simpmusic.expect.ui.layerBackdrop
import com.maxrave.simpmusic.expect.ui.rememberBackdrop
import com.maxrave.simpmusic.extension.KeepScreenOn
import com.maxrave.simpmusic.extension.formatDuration
import com.maxrave.simpmusic.extension.getScreenSizeInfo
import com.maxrave.simpmusic.extension.hsvToColor
import com.maxrave.simpmusic.getPlatform
import com.maxrave.simpmusic.ui.component.expressive.ExpressiveDragHandle
import com.maxrave.simpmusic.ui.component.lyrics.ShareLyricsSheet
import com.maxrave.simpmusic.ui.component.lyrics.toShareLyricsLines
import com.maxrave.simpmusic.ui.icon.Close
import com.maxrave.simpmusic.ui.icon.Info
import com.maxrave.simpmusic.ui.icon.KeyboardArrowDown
import com.maxrave.simpmusic.ui.icon.MoreVert
import com.maxrave.simpmusic.ui.icon.PictureInPictureAlt
import com.maxrave.simpmusic.ui.icon.QueueMusic
import com.maxrave.simpmusic.ui.icon.Share
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.icon.VolumeOff
import com.maxrave.simpmusic.ui.icon.VolumeUp
import com.maxrave.simpmusic.ui.navigation.destination.list.ArtistDestination
import com.maxrave.simpmusic.ui.screen.player.content.AppleMusicArtworkBackdrop
import com.maxrave.simpmusic.ui.screen.player.content.AppleMusicMainTitleRow
import com.maxrave.simpmusic.ui.screen.player.content.ExpressivePlaybackControls
import com.maxrave.simpmusic.ui.screen.player.content.ExpressiveTrackInfoRow
import com.maxrave.simpmusic.ui.screen.player.content.NowPlayingContentActions
import com.maxrave.simpmusic.ui.screen.player.content.NowPlayingContentState
import com.maxrave.simpmusic.ui.screen.player.content.NowPlayingExpressiveTheme
import com.maxrave.simpmusic.ui.screen.player.content.NowPlayingTrackInfoRow
import com.maxrave.simpmusic.ui.screen.player.content.SpotifyPlaybackControls
import com.maxrave.simpmusic.ui.screen.player.content.applemusic.AppleMusicPlaybackControls
import com.maxrave.simpmusic.ui.screen.player.content.applemusic.rememberAppleMusicTypography
import com.maxrave.simpmusic.ui.screen.player.content.expressive.ExpressiveTransportRow
import com.maxrave.simpmusic.ui.screen.player.content.expressive.WavySeekBar
import com.maxrave.simpmusic.ui.theme.seed
import com.maxrave.simpmusic.ui.theme.typo
import com.maxrave.simpmusic.viewModel.NowPlayingScreenData
import com.maxrave.simpmusic.viewModel.SharedViewModel
import com.maxrave.simpmusic.viewModel.UIEvent
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.crossfading
import simpmusic.composeapp.generated.resources.share_lyrics
import simpmusic.composeapp.generated.resources.unavailable
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// The gutter this sheet has always used for its lyrics column.
private val FULLSCREEN_LYRICS_GUTTER = 50.dp

// Landscape insets. Desktop's top leaves room for the chrome row drawn over the layout (a 48dp
// pill inside 12dp of padding); Android's sits below the status bar instead.
private val LANDSCAPE_DESKTOP_TOP_PADDING = 72.dp
private val LANDSCAPE_ANDROID_TOP_PADDING = 24.dp
private val LANDSCAPE_BOTTOM_PADDING = 32.dp

// Apple Music's desktop full-screen player caps its artwork well short of the column it sits in.
private val LANDSCAPE_ARTWORK_MAX_SIZE = 420.dp

private val CHROME_VOLUME_SLIDER_WIDTH = 120.dp

/**
 * The fullscreen lyrics page, hosted the way Now Playing is: [FullscreenLyricsSheet] puts it in a
 * ModalBottomSheet on Android, NowPlayingScreenContent puts it in a full-window Popup on Desktop.
 *
 * The orientation picks the layout. Portrait is the page as it has always been. Landscape sets the
 * artwork, with the current Now Playing style's own track row and playback controls under it, beside
 * the lyrics — the shape of Apple Music's desktop full-screen player.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun FullscreenLyricsContent(
    sharedViewModel: SharedViewModel,
    navController: NavController,
    color: Color,
    state: NowPlayingContentState,
    actions: NowPlayingContentActions,
    nowPlayingStyle: String,
    onDismiss: () -> Unit,
) {
    // The Apple Music renderer applies its own gutter inside LyricsView — it has to, because the
    // blur needs margin of its own to spill into and a caller-side gutter leaves it sliced flat at
    // the edge. This sheet's own 50dp then stacked on top of it, insetting the text by 70dp.
    val fullscreenLyricsStyle by sharedViewModel
        .getLyricsStyle()
        .collectAsStateWithLifecycle(DataStoreManager.LYRICS_STYLE_CLASSIC)
    val fullscreenAppleLyrics =
        fullscreenLyricsStyle == DataStoreManager.LYRICS_STYLE_APPLE_MUSIC && isLyricsBlurSupported()
    val screenDataState by sharedViewModel.nowPlayingScreenData.collectAsStateWithLifecycle()
    val timelineState by sharedViewModel.timeline.collectAsStateWithLifecycle()
    // Same correction LyricsView applies to the sheet itself, so the line the share picker opens on
    // is the line the listener is actually hearing.
    val fullscreenLyricsOffsetMs by sharedViewModel.getLyricsOffsetMs().collectAsStateWithLifecycle(0)
    val controllerState by sharedViewModel.controllerState.collectAsStateWithLifecycle()
    val waveStyle by sharedViewModel
        .getWaveStyle()
        .collectAsStateWithLifecycle(SharedViewModel.WAVE_STYLE_EXPRESSIVE)

    val coroutineScope = rememberCoroutineScope()
    val localDensity = LocalDensity.current
    val windowInsets = WindowInsets.systemBars

    var sliderValue by rememberSaveable {
        mutableFloatStateOf(0f)
    }

    // Auto-hide controls state - Only hide control buttons, not title/progress
    var showControlButtons by rememberSaveable {
        mutableStateOf(true)
    }

    var showNowPlayingSheet by rememberSaveable {
        mutableStateOf(false)
    }

    // Reset auto-hide timer when controls are shown
    LaunchedEffect(key1 = showControlButtons) {
        if (showControlButtons) {
            delay(4000) // Hide after 4 seconds
            showControlButtons = false
        }
    }

    LaunchedEffect(key1 = timelineState) {
        sliderValue =
            if (timelineState.total > 0L) {
                timelineState.current.toFloat() * 100 / timelineState.total.toFloat()
            } else {
                0f
            }
    }

    if (screenDataState.lyricsData != null) {
        KeepScreenOn()
    }

    var showQueueBottomSheet by rememberSaveable {
        mutableStateOf(false)
    }

    var showInfoBottomSheet by rememberSaveable {
        mutableStateOf(false)
    }

    var showShareLyricsSheet by rememberSaveable {
        mutableStateOf(false)
    }

    // This sheet renders lyrics through LyricsView, which computes the sung line internally and
    // keeps it to itself. The share sheet needs the same number to open on that line, so it is
    // recomputed here from the same two inputs, using the same helper.
    val shareTimedLineIndexes =
        remember(screenDataState.lyricsData?.lyrics?.lines) {
            screenDataState.lyricsData
                ?.lyrics
                ?.lines
                .orEmpty()
                .mapIndexedNotNull { index, line ->
                    line.startTimeMs.toLongOrNull()?.let { TimedLineIndex(index, it) }
                }.sortedBy { it.startTimeMs }
        }

    val screenInfo = getScreenSizeInfo()
    val isLandscape = screenInfo.wDP > screenInfo.hDP
    val isDesktop = getPlatform() == Platform.Desktop
    // Glass source for the Desktop chrome. Each layout marks its own background with it, and the
    // pills are always drawn as siblings of that background — nesting them inside the source is
    // the render-feedback loop that crashes the RuntimeShader.
    val backdrop = rememberBackdrop(Color.Black)

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                // The sheet host paints black under this page. The Popup host on Desktop paints
                // nothing, and the gradient's translucent stops would let the app show through.
                .background(Color.Black)
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() },
                ) {
                    // Show controls on tap
                    showControlButtons = true
                },
    ) {
        if (isLandscape) {
            FullscreenLyricsLandscape(
                sharedViewModel = sharedViewModel,
                color = color,
                state = state,
                actions = actions,
                nowPlayingStyle = nowPlayingStyle,
                backdrop = backdrop,
            )
            if (isDesktop) {
                FullscreenLyricsDesktopChrome(
                    sharedViewModel = sharedViewModel,
                    backdrop = backdrop,
                    onDismiss = onDismiss,
                    modifier = Modifier.align(Alignment.TopCenter),
                )
            }
        } else {
            // Crossfade: RGB rainbow color cycling when transitioning between tracks
            val sliderTrackColor = if (timelineState.isCrossfading) {
                val infiniteTransition = rememberInfiniteTransition(label = "crossfadeRainbow")
                val rainbowHue by infiniteTransition.animateFloat(
                    initialValue = 0f,
                    targetValue = 360f,
                    animationSpec =
                        infiniteRepeatable(
                            animation = tween(1000, easing = LinearEasing),
                            repeatMode = RepeatMode.Restart,
                        ),
                    label = "rainbowHue",
                )
                val rainbowColor = hsvToColor(rainbowHue, 1f, 1f)
                val animatedColor by animateColorAsState(
                    targetValue = rainbowColor,
                    animationSpec = tween(300),
                    label = "sliderCrossfadeColor",
                )
                animatedColor
            } else {
                Color.White
            }
            Box(modifier = Modifier.fillMaxSize()) {
                // Animated gradient background
                AnimatedLyricsGradientBackground(
                    color = color,
                    secondaryColor = state.endColor.value,
                    modifier = if (isDesktop) Modifier.layerBackdrop(backdrop) else Modifier,
                )

                // ── Foreground content column ─────────────────────────────────────
                Column(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(
                                bottom =
                                    with(localDensity) {
                                        windowInsets.getBottom(localDensity).toDp()
                                    },
                                top =
                                    with(localDensity) {
                                        windowInsets.getTop(localDensity).toDp()
                                    },
                            ),
                ) {
                    if (isDesktop) {
                        FullscreenLyricsDesktopChrome(
                            sharedViewModel = sharedViewModel,
                            backdrop = backdrop,
                            onDismiss = onDismiss,
                        )
                    } else {
                        // Subtle expressive drag handle for mobile sheet
                        ExpressiveDragHandle(
                            color = Color.White.copy(alpha = 0.35f),
                            touchTargetHeight = 16.dp,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }

                    // Material 3 Expressive Header
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        // Collapse / Dismiss Button for mobile
                        if (!isDesktop) {
                            IconButton(
                                onClick = onDismiss,
                                modifier =
                                    Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.12f)),
                            ) {
                                Icon(
                                    imageVector = SimpIcons.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                        }

                        // Song Artwork Thumbnail (Squircle with smooth container)
                        Box(
                            modifier =
                                Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White.copy(alpha = 0.08f)),
                        ) {
                            AsyncImage(
                                model =
                                    ImageRequest
                                        .Builder(LocalPlatformContext.current)
                                        .data(screenDataState.thumbnailURL)
                                        .crossfade(300)
                                        .diskCachePolicy(CachePolicy.ENABLED)
                                        .diskCacheKey(screenDataState.thumbnailURL)
                                        .build(),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        // Song Info Column
                        Column(
                            modifier = Modifier.weight(1f),
                        ) {
                            // Song Name
                            Text(
                                text = screenDataState.nowPlayingTitle,
                                style = typo().titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 1,
                                modifier =
                                    Modifier
                                        .basicMarquee(
                                            iterations = Int.MAX_VALUE,
                                            animationMode = MarqueeAnimationMode.Immediately,
                                        ).focusable(),
                            )

                            Spacer(modifier = Modifier.height(2.dp))

                            // Artist Name with Explicit Badge
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier =
                                    Modifier.clickable {
                                        coroutineScope.launch {
                                            val song = sharedViewModel.nowPlayingState.value?.songEntity
                                            (
                                                song?.artistId?.firstOrNull()?.takeIf { it.isNotEmpty() }
                                                    ?: screenDataState.songInfoData?.authorId
                                            )?.let { channelId ->
                                                // The host animates its own exit: the sheet hides
                                                // before it leaves composition, the Popup just closes.
                                                onDismiss()
                                                navController.navigate(
                                                    ArtistDestination(
                                                        channelId = channelId,
                                                    ),
                                                )
                                            }
                                        }
                                    },
                            ) {
                                if (screenDataState.isExplicit) {
                                    ExplicitBadge(
                                        modifier =
                                            Modifier
                                                .size(16.dp)
                                                .padding(end = 4.dp),
                                    )
                                }
                                Text(
                                    text = screenDataState.artistName,
                                    style = typo().bodySmall,
                                    color = Color.White.copy(alpha = 0.72f),
                                    maxLines = 1,
                                    modifier =
                                        Modifier
                                            .basicMarquee(
                                                iterations = Int.MAX_VALUE,
                                                animationMode = MarqueeAnimationMode.Immediately,
                                            ).focusable(),
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        // Frosted Glass Action Pill (Like, Share, More)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier =
                                Modifier
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.12f))
                                    .padding(horizontal = 4.dp, vertical = 2.dp),
                        ) {
                            // Like Button (Heart)
                            Box(
                                modifier = Modifier.size(34.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                HeartCheckBox(
                                    checked = controllerState.isLiked,
                                    size = 22,
                                ) {
                                    sharedViewModel.onUIEvent(UIEvent.ToggleLike)
                                }
                            }

                            // Share lyrics — only when there are lyrics to share
                            if (screenDataState.lyricsData != null) {
                                IconButton(
                                    onClick = { showShareLyricsSheet = true },
                                    modifier = Modifier.size(34.dp),
                                ) {
                                    Icon(
                                        imageVector = SimpIcons.Share,
                                        contentDescription = stringResource(Res.string.share_lyrics),
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }

                            // Three Dot Menu
                            IconButton(
                                onClick = { showNowPlayingSheet = true },
                                modifier = Modifier.size(34.dp),
                            ) {
                                Icon(
                                    imageVector = SimpIcons.MoreVert,
                                    contentDescription = "",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }

                    // Lyrics Content - Expands when controls are hidden
                    Box(
                        modifier =
                            Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                // Same TOTAL gutter either way, just split differently. The Apple
                                // renderer applies AppleMusicLyricPaddingX itself so its blur has
                                // margin to spill into, so the sheet contributes the remainder — the
                                // text still lines up with this screen's header and slider. Dropping
                                // the sheet's side to zero (which this did for one revision) left the
                                // lyrics sitting further out than everything else on the page.
                                .padding(
                                    horizontal =
                                        if (fullscreenAppleLyrics) {
                                            FULLSCREEN_LYRICS_GUTTER - AppleMusicLyricPaddingX
                                        } else {
                                            FULLSCREEN_LYRICS_GUTTER
                                        },
                                ),
                    ) {
                        FullscreenLyricsList(
                            lyricsData = screenDataState.lyricsData,
                            sharedViewModel = sharedViewModel,
                            color = color,
                        )
                    }

                    // Progress Bar, Time, and Transport Controls
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        // Modern Interactive Slider (WavySeekBar for M3 Expressive, Tactile Pill for Classic)
                        if (nowPlayingStyle == DataStoreManager.NOW_PLAYING_STYLE_M3_EXPRESSIVE) {
                            NowPlayingExpressiveTheme(state = state) {
                                val colorScheme = MaterialTheme.colorScheme
                                Box(
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .padding(top = 6.dp)
                                            .padding(horizontal = 24.dp),
                                ) {
                                    WavySeekBar(
                                        progressFraction = sliderValue / 100f,
                                        isPlaying = controllerState.isPlaying,
                                        activeColor =
                                            if (timelineState.isCrossfading) {
                                                sliderTrackColor
                                            } else {
                                                colorScheme.primary
                                            },
                                        trackColor = colorScheme.secondaryContainer.copy(alpha = 0.5f),
                                        thumbColor = colorScheme.primary,
                                        onSliderChange = {
                                            sliderValue = it
                                            actions.onSliderChange(it)
                                        },
                                        onSliderChangeFinished = actions.onSliderChangeFinished,
                                        waveStyle = waveStyle,
                                        modifier = Modifier.fillMaxWidth().height(36.dp),
                                    )
                                }
                            }
                        } else {
                            val sliderInteractionSource = remember { MutableInteractionSource() }
                            val isPressed by sliderInteractionSource.collectIsPressedAsState()
                            val isDragged by sliderInteractionSource.collectIsDraggedAsState()
                            val isInteracting = isPressed || isDragged

                            val trackHeight by animateDpAsState(
                                targetValue = if (isInteracting) 8.dp else 5.dp,
                                animationSpec = spring(dampingRatio = 0.6f, stiffness = 400f),
                                label = "lyricsSliderTrackHeight",
                            )
                            val thumbWidth by animateDpAsState(
                                targetValue = if (isInteracting) 14.dp else 8.dp,
                                animationSpec = spring(dampingRatio = 0.6f, stiffness = 400f),
                                label = "lyricsSliderThumbWidth",
                            )
                            val thumbHeight by animateDpAsState(
                                targetValue = if (isInteracting) 18.dp else 14.dp,
                                animationSpec = spring(dampingRatio = 0.6f, stiffness = 400f),
                                label = "lyricsSliderThumbHeight",
                            )

                            Box(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(top = 10.dp)
                                        .padding(horizontal = 28.dp),
                            ) {
                                Box(
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .height(24.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Crossfade(timelineState.loading) { loading ->
                                        if (loading) {
                                            CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                                                LinearProgressIndicator(
                                                    modifier =
                                                        Modifier
                                                            .fillMaxWidth()
                                                            .height(trackHeight)
                                                            .padding(horizontal = 2.dp)
                                                            .clip(CircleShape),
                                                    color = Color.White.copy(alpha = 0.35f),
                                                    trackColor = Color.White.copy(alpha = 0.12f),
                                                    strokeCap = StrokeCap.Round,
                                                )
                                            }
                                        } else {
                                            CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                                                LinearProgressIndicator(
                                                    progress = { timelineState.bufferedPercent.toFloat() / 100 },
                                                    modifier =
                                                        Modifier
                                                            .fillMaxWidth()
                                                            .height(trackHeight)
                                                            .padding(horizontal = 2.dp)
                                                            .clip(CircleShape),
                                                    color = Color.White.copy(alpha = 0.35f),
                                                    trackColor = Color.White.copy(alpha = 0.12f),
                                                    strokeCap = StrokeCap.Round,
                                                    drawStopIndicator = {},
                                                )
                                            }
                                        }
                                    }
                                }
                                CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                                    Slider(
                                        value = sliderValue / 100f,
                                        onValueChange = {
                                            sliderValue = it * 100f
                                            actions.onSliderChange(it * 100f)
                                        },
                                        onValueChangeFinished = {
                                            actions.onSliderChangeFinished()
                                        },
                                        interactionSource = sliderInteractionSource,
                                        modifier =
                                            Modifier
                                                .fillMaxWidth()
                                                .align(Alignment.Center),
                                        track = { sliderState ->
                                            SliderDefaults.Track(
                                                modifier = Modifier.height(trackHeight),
                                                enabled = true,
                                                sliderState = sliderState,
                                                colors =
                                                    SliderDefaults.colors().copy(
                                                        thumbColor = sliderTrackColor,
                                                        activeTrackColor = sliderTrackColor,
                                                        inactiveTrackColor = Color.Transparent,
                                                    ),
                                                thumbTrackGapSize = 0.dp,
                                                drawTick = { _, _ -> },
                                                drawStopIndicator = null,
                                            )
                                        },
                                        thumb = {
                                            SliderDefaults.Thumb(
                                                modifier =
                                                    Modifier
                                                        .height(thumbHeight)
                                                        .width(thumbWidth)
                                                        .clip(CircleShape),
                                                thumbSize = DpSize(thumbWidth, thumbHeight),
                                                interactionSource = sliderInteractionSource,
                                                colors =
                                                    SliderDefaults.colors().copy(
                                                        thumbColor = Color.White,
                                                        activeTrackColor = Color.White,
                                                        inactiveTrackColor = Color.Transparent,
                                                    ),
                                                enabled = true,
                                            )
                                        },
                                    )
                                }
                            }
                        }

                        // Time Layout
                        Row(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        horizontal = if (nowPlayingStyle == DataStoreManager.NOW_PLAYING_STYLE_M3_EXPRESSIVE) 24.dp else 28.dp,
                                        vertical = 2.dp,
                                    ),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = formatDuration(timelineState.current),
                                style = typo().labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White.copy(alpha = 0.75f),
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Left,
                            )
                            AnimatedVisibility(
                                enter = fadeIn(),
                                exit = fadeOut(),
                                visible = timelineState.isCrossfading,
                            ) {
                                Text(
                                    text = stringResource(Res.string.crossfading),
                                    style = typo().labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = Color.White,
                                    modifier = Modifier.weight(1f),
                                    textAlign = TextAlign.Center,
                                )
                            }
                            Text(
                                text = formatDuration(timelineState.total),
                                style = typo().labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White.copy(alpha = 0.75f),
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Right,
                            )
                        }

                        // Control Buttons - Animated visibility with smooth expansion and fade
                        AnimatedVisibility(
                            visible = showControlButtons,
                            enter =
                                fadeIn(tween(250)) +
                                    expandVertically(
                                        animationSpec = tween(300, easing = FastOutSlowInEasing),
                                    ),
                            exit =
                                fadeOut(tween(200)) +
                                    shrinkVertically(
                                        animationSpec = tween(300, easing = FastOutSlowInEasing),
                                    ),
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                            ) {
                                if (nowPlayingStyle == DataStoreManager.NOW_PLAYING_STYLE_M3_EXPRESSIVE) {
                                    NowPlayingExpressiveTheme(state = state) {
                                        ExpressiveTransportRow(
                                            controllerState = controllerState,
                                            loading = timelineState.loading,
                                            onUIEvent = { sharedViewModel.onUIEvent(it) },
                                            showShuffleAndRepeat = true,
                                            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                                        )
                                    }
                                } else {
                                    PlayerControlLayout(controllerState) {
                                        sharedViewModel.onUIEvent(it)
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // Bottom utility quick actions (Info & Queue)
                                Row(
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 28.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    IconButton(
                                        modifier =
                                            Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(Color.White.copy(alpha = 0.12f)),
                                        onClick = {
                                            showInfoBottomSheet = true
                                            showControlButtons = true
                                        },
                                    ) {
                                        Icon(
                                            imageVector = SimpIcons.Info,
                                            tint = Color.White,
                                            contentDescription = "Song Info",
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }

                                    IconButton(
                                        modifier =
                                            Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(Color.White.copy(alpha = 0.12f)),
                                        onClick = {
                                            showQueueBottomSheet = true
                                            showControlButtons = true
                                        },
                                    ) {
                                        Icon(
                                            imageVector = SimpIcons.QueueMusic,
                                            tint = Color.White,
                                            contentDescription = "Queue",
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))
                            }
                        }
                    }

                    // When control buttons are hidden, add spacer to maintain proper spacing
                    if (!showControlButtons) {
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }
    if (showQueueBottomSheet) {
        QueueBottomSheet(
            onDismiss = {
                showQueueBottomSheet = false
            },
        )
    }
    if (showInfoBottomSheet) {
        InfoPlayerBottomSheet(
            onDismiss = {
                showInfoBottomSheet = false
            },
        )
    }
    if (showNowPlayingSheet) {
        NowPlayingBottomSheet(
            onDismiss = {
                showNowPlayingSheet = false
            },
            navController = navController,
            onNavigateToOtherScreen = {
                onDismiss()
            },
            song = null,
            setSleepTimerEnable = true,
            changeMainLyricsProviderEnable = true,
        )
    }

    screenDataState.lyricsData?.let { lyricsData ->
        if (showShareLyricsSheet) {
            ShareLyricsSheet(
                lines = lyricsData.toShareLyricsLines(),
                songTitle = screenDataState.nowPlayingTitle,
                artistName = screenDataState.artistName,
                artwork = screenDataState.bitmap,
                seedColor = color,
                initialLineIndex = shareTimedLineIndexes.activeIndexAt(timelineState.current - fullscreenLyricsOffsetMs),
                onDismiss = { showShareLyricsSheet = false },
            )
        }
    }
}

/**
 * Landscape: the artwork with the current Now Playing style's track row and playback controls under
 * it on the left, the lyrics on the right. Only the row and the controls come from the style — its
 * action row (info, cast, queue…) stays on the Now Playing page.
 */
@Composable
private fun FullscreenLyricsLandscape(
    sharedViewModel: SharedViewModel,
    color: Color,
    state: NowPlayingContentState,
    actions: NowPlayingContentActions,
    nowPlayingStyle: String,
    backdrop: PlatformBackdrop,
) {
    val localDensity = LocalDensity.current
    Box(modifier = Modifier.fillMaxSize()) {
        // The glass backdrop source. The Desktop chrome drawn over this layout is a sibling of this
        // whole Box, never a child of it.
        Box(modifier = Modifier.fillMaxSize().layerBackdrop(backdrop)) {
            if (nowPlayingStyle == DataStoreManager.NOW_PLAYING_STYLE_APPLE_MUSIC) {
                // The same seed rule the Apple Music page applies: the shell's colour starts on black
                // and only turns into the palette colour once the palette resolves.
                val paletteColor = state.startColor.value
                AppleMusicArtworkBackdrop(
                    state = state,
                    actions = actions,
                    seedColor = if (paletteColor == Color.Black) seed else paletteColor,
                )
            } else {
                AnimatedLyricsGradientBackground(
                    color = color,
                    secondaryColor = state.endColor.value,
                )
            }
        }
        Row(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(
                        top =
                            if (getPlatform() == Platform.Desktop) {
                                LANDSCAPE_DESKTOP_TOP_PADDING
                            } else {
                                LANDSCAPE_ANDROID_TOP_PADDING +
                                    with(localDensity) { WindowInsets.statusBars.getTop(localDensity).toDp() }
                            },
                        bottom = LANDSCAPE_BOTTOM_PADDING,
                    ),
        ) {
            Box(
                modifier =
                    Modifier
                        .weight(0.45f)
                        .fillMaxHeight(),
                contentAlignment = Alignment.Center,
            ) {
                BoxWithConstraints {
                    val artworkSize = minOf(maxWidth * 0.75f, maxHeight * 0.5f, LANDSCAPE_ARTWORK_MAX_SIZE)
                    Column(
                        modifier =
                            Modifier
                                // Every style row carries its own 20dp side gutters, so a column
                                // 40dp wider than the artwork lines the rows up with its edges.
                                .width(artworkSize + 40.dp)
                                // A short landscape window — a phone on its side — cannot fit the
                                // artwork, the row and the transport at once. Scrolling keeps every
                                // control full size where the column would otherwise squash the last.
                                .verticalScroll(rememberScrollState()),
                    ) {
                        var artworkUrl by remember(state.screenData.thumbnailURL) { mutableStateOf(state.screenData.thumbnailURL) }
                        AsyncImage(
                            model =
                                ImageRequest
                                    .Builder(LocalPlatformContext.current)
                                    .data(artworkUrl)
                                    .diskCachePolicy(CachePolicy.ENABLED)
                                    .diskCacheKey(artworkUrl)
                                    .crossfade(300)
                                    .build(),
                            placeholder = rememberHolderPainter(),
                            error = rememberHolderPainter(),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            // Same fallback the player's artwork carries: maxresdefault is missing
                            // for plenty of videos.
                            onError = {
                                val fallback = artworkUrl?.replace("maxresdefault", "hqdefault")
                                if (fallback != null && fallback != artworkUrl) artworkUrl = fallback
                            },
                            modifier =
                                Modifier
                                    .padding(horizontal = 20.dp)
                                    .size(artworkSize)
                                    .clip(RoundedCornerShape(12.dp)),
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        when (nowPlayingStyle) {
                            DataStoreManager.NOW_PLAYING_STYLE_M3_EXPRESSIVE ->
                                NowPlayingExpressiveTheme(state = state) {
                                    Column {
                                        ExpressiveTrackInfoRow(
                                            state = state,
                                            actions = actions,
                                            showCanvasThumbnail = false,
                                        )
                                        // Shuffle and repeat live in the connected group on Now
                                        // Playing, which this page leaves out — so the transport
                                        // carries them here.
                                        ExpressivePlaybackControls(
                                            state = state,
                                            actions = actions,
                                            showShuffleAndRepeat = true,
                                        )
                                    }
                                }

                            DataStoreManager.NOW_PLAYING_STYLE_APPLE_MUSIC -> {
                                val typography = rememberAppleMusicTypography()
                                AppleMusicMainTitleRow(state = state, actions = actions, typography = typography)
                                Spacer(modifier = Modifier.height(16.dp))
                                // The gutter and top inset AppleMusicBottomCluster gives these
                                // controls on the Now Playing page; the controls leave both to
                                // their Column.
                                Column(
                                    modifier =
                                        Modifier
                                            .padding(horizontal = 20.dp)
                                            .padding(top = 8.dp),
                                ) {
                                    // Apple's own desktop player puts shuffle and repeat at the
                                    // two ends of this row; Now Playing keeps them in the queue.
                                    AppleMusicPlaybackControls(
                                        state = state,
                                        actions = actions,
                                        typography = typography,
                                        showShuffleAndRepeat = true,
                                    )
                                }
                            }

                            else -> {
                                NowPlayingTrackInfoRow(
                                    state = state,
                                    actions = actions,
                                    showCanvasThumbnail = false,
                                )
                                SpotifyPlaybackControls(state = state, actions = actions)
                            }
                        }
                    }
                }
            }
            Box(
                modifier =
                    Modifier
                        .weight(0.55f)
                        .fillMaxHeight()
                        .padding(end = 32.dp),
            ) {
                FullscreenLyricsList(
                    lyricsData = state.screenData.lyricsData,
                    sharedViewModel = sharedViewModel,
                    color = color,
                )
            }
        }
    }
}

/**
 * Desktop's way out of the page, plus the two controls it covers up. There is no sheet to drag
 * away and no back gesture there, and the page sits over the capsule that normally carries the
 * mini-player switch and the volume.
 */
@Composable
private fun FullscreenLyricsDesktopChrome(
    sharedViewModel: SharedViewModel,
    backdrop: PlatformBackdrop,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val controllerState by sharedViewModel.controllerState.collectAsStateWithLifecycle()

    // The Desktop capsule's volume state machine (MiniPlayer), unchanged.
    var isVolumeSliding by rememberSaveable {
        mutableStateOf(false)
    }
    var volumeValue by rememberSaveable {
        mutableFloatStateOf(0f)
    }
    LaunchedEffect(key1 = controllerState, key2 = isVolumeSliding) {
        if (!isVolumeSliding) {
            volumeValue = controllerState.volume
        }
    }
    // Remembers the level to come back to when unmuting, so the button restores
    // what the user was listening at instead of jumping to full volume.
    // Starting muted leaves nothing to restore, so full volume stays the fallback.
    var previousVolumeValue by rememberSaveable {
        mutableFloatStateOf(controllerState.volume.takeIf { it > 0f } ?: 1f)
    }
    LaunchedEffect(controllerState.volume) {
        if (controllerState.volume > 0f) {
            previousVolumeValue = controllerState.volume
        }
    }

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier =
                Modifier
                    .height(48.dp)
                    .liquidGlass(backdrop, RoundedCornerShape(24.dp)),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onDismiss) {
                Icon(imageVector = SimpIcons.Close, contentDescription = "", tint = Color.White)
            }
            IconButton(onClick = { toggleMiniPlayer() }) {
                Icon(
                    imageVector = SimpIcons.PictureInPictureAlt,
                    contentDescription = "Mini Player",
                    tint = Color.White,
                )
            }
        }
        Spacer(modifier = Modifier.weight(1f))
        Row(
            modifier =
                Modifier
                    .height(48.dp)
                    // Static glass: the press swell scales the whole pill, which would slide the
                    // slider out from under a pointer that is dragging it.
                    .liquidGlass(backdrop, RoundedCornerShape(24.dp), interactive = false)
                    .padding(end = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = {
                    // Toggle mute/unmute
                    if (controllerState.volume > 0f) {
                        sharedViewModel.onUIEvent(UIEvent.UpdateVolume(0f))
                    } else {
                        sharedViewModel.onUIEvent(
                            UIEvent.UpdateVolume(previousVolumeValue.coerceIn(0.1f, 1f)),
                        )
                    }
                },
            ) {
                Icon(
                    imageVector =
                        if (controllerState.volume > 0f) {
                            SimpIcons.VolumeUp
                        } else {
                            SimpIcons.VolumeOff
                        },
                    tint = Color.White,
                    contentDescription = if (controllerState.volume > 0f) "Mute" else "Unmute",
                )
            }
            CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                Slider(
                    value = volumeValue,
                    onValueChangeFinished = {
                        isVolumeSliding = false
                        sharedViewModel.onUIEvent(
                            UIEvent.UpdateVolume(volumeValue.coerceIn(0f, 1f)),
                        )
                    },
                    onValueChange = {
                        isVolumeSliding = true
                        volumeValue = it
                    },
                    valueRange = 0f..1f,
                    modifier = Modifier.width(CHROME_VOLUME_SLIDER_WIDTH),
                    track = { sliderState ->
                        SliderDefaults.Track(
                            modifier =
                                Modifier
                                    .height(4.dp),
                            enabled = true,
                            sliderState = sliderState,
                            colors =
                                SliderDefaults.colors().copy(
                                    thumbColor = Color.White,
                                    activeTrackColor = Color.White,
                                    inactiveTrackColor = Color.White.copy(alpha = 0.3f),
                                ),
                            thumbTrackGapSize = 0.dp,
                            drawTick = { _, _ -> },
                            drawStopIndicator = null,
                        )
                    },
                    thumb = {
                        // No thumb, as on the capsule's volume slider — the active/inactive split
                        // marks the level.
                        Spacer(Modifier.size(0.dp))
                    },
                )
            }
        }
    }
}

// The lyrics themselves, or the "unavailable" line when the track has none. The portrait and
// landscape layouts show exactly the same thing, only boxed differently.
@Composable
private fun FullscreenLyricsList(
    lyricsData: NowPlayingScreenData.LyricsData?,
    sharedViewModel: SharedViewModel,
    color: Color,
) {
    Crossfade(
        targetState = lyricsData != null,
        modifier = Modifier.fillMaxSize(),
    ) {
        if (it) {
            lyricsData?.let { lyrics ->
                LyricsView(
                    lyricsData = lyrics,
                    timeLine = sharedViewModel.timeline,
                    onLineClick = { f ->
                        sharedViewModel.onUIEvent(UIEvent.UpdateProgress(f))
                    },
                    modifier = Modifier.fillMaxSize(),
                    showScrollShadows = true,
                    backgroundColor = color,
                )
            }
        } else {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(Res.string.unavailable),
                    style = typo().bodyMedium,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/**
 * The fullscreen lyrics page's background: an expressive, living ambient gradient mesh.
 * Combines an organic moving linear gradient with floating ambient glow orbs that softly
 * breathe and drift behind the lyrics, plus a subtle vertical vignette for text legibility.
 */
@Composable
internal fun AnimatedLyricsGradientBackground(
    color: Color,
    modifier: Modifier = Modifier,
    secondaryColor: Color = Color.Unspecified,
) {
    val animatedPrimary by animateColorAsState(
        targetValue = color,
        animationSpec = tween(1000, easing = FastOutSlowInEasing),
        label = "lyricsPrimaryColor",
    )
    val effectiveSecondary = if (secondaryColor != Color.Unspecified && secondaryColor != Color.Transparent) {
        secondaryColor
    } else {
        // Derive a rich harmonic tone with slightly adjusted saturation/alpha
        color.copy(alpha = 0.85f)
    }
    val animatedSecondary by animateColorAsState(
        targetValue = effectiveSecondary,
        animationSpec = tween(1000, easing = FastOutSlowInEasing),
        label = "lyricsSecondaryColor",
    )

    val infiniteTransition = rememberInfiniteTransition(label = "lyricsMeshAnim")

    val angle by infiniteTransition.animateFloat(
        initialValue = -30f,
        targetValue = 35f,
        animationSpec =
            infiniteRepeatable(
                animation = tween(10000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse,
            ),
        label = "meshAngle",
    )
    val driftX by infiniteTransition.animateFloat(
        initialValue = -120f,
        targetValue = 120f,
        animationSpec =
            infiniteRepeatable(
                animation = tween(14000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
        label = "meshDriftX",
    )
    val driftY by infiniteTransition.animateFloat(
        initialValue = -80f,
        targetValue = 80f,
        animationSpec =
            infiniteRepeatable(
                animation = tween(12000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
        label = "meshDriftY",
    )

    val orb1Scale by infiniteTransition.animateFloat(
        initialValue = 0.90f,
        targetValue = 1.15f,
        animationSpec =
            infiniteRepeatable(
                animation = tween(6500, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
        label = "orb1Scale",
    )
    val orb2Scale by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.18f,
        animationSpec =
            infiniteRepeatable(
                animation = tween(7800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
                initialStartOffset = StartOffset(1500),
            ),
        label = "orb2Scale",
    )

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(Color(0xFF09090D)),
    ) {
        // Base linear gradient with subtle drifting angle
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors =
                                listOf(
                                    animatedPrimary.copy(alpha = 0.65f),
                                    lerp(animatedPrimary, animatedSecondary, 0.45f).copy(alpha = 0.40f),
                                    animatedSecondary.copy(alpha = 0.30f),
                                    Color(0xFF09090D),
                                ),
                            start = Offset(driftX, driftY),
                            end =
                                Offset(
                                    x = 1000f + (cos(angle * PI.toFloat() / 180f) * 600f),
                                    y = 1800f + (sin(angle * PI.toFloat() / 180f) * 600f),
                                ),
                        ),
                    ),
        )

        // Top-Start primary ambient orb
        Box(
            modifier =
                Modifier
                    .size(420.dp)
                    .align(Alignment.TopStart)
                    .scale(orb1Scale)
                    .background(
                        Brush.radialGradient(
                            colors =
                                listOf(
                                    animatedPrimary.copy(alpha = 0.45f),
                                    animatedPrimary.copy(alpha = 0.18f),
                                    Color.Transparent,
                                ),
                            radius = 600f,
                        ),
                    ),
        )

        // Center-End secondary ambient orb
        Box(
            modifier =
                Modifier
                    .size(460.dp)
                    .align(Alignment.BottomEnd)
                    .scale(orb2Scale)
                    .background(
                        Brush.radialGradient(
                            colors =
                                listOf(
                                    animatedSecondary.copy(alpha = 0.38f),
                                    animatedSecondary.copy(alpha = 0.14f),
                                    Color.Transparent,
                                ),
                            radius = 650f,
                        ),
                    ),
        )

        // Subtle readability vignette overlay (darker at bottom for controls contrast)
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Black.copy(alpha = 0.20f),
                            0.45f to Color.Transparent,
                            0.78f to Color.Black.copy(alpha = 0.35f),
                            1.0f to Color.Black.copy(alpha = 0.70f),
                        ),
                    ),
        )
    }
}
