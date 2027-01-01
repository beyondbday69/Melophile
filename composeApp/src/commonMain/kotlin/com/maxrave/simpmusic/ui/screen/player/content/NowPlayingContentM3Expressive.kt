package com.maxrave.simpmusic.ui.screen.player.content

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.structuralEqualityPolicy
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.materialkolor.rememberDynamicColorScheme
import com.maxrave.domain.mediaservice.handler.RepeatState
import com.maxrave.simpmusic.Platform
import com.maxrave.simpmusic.extension.formatDuration
import com.maxrave.simpmusic.extension.getScreenSizeInfo
import com.maxrave.simpmusic.extension.isElementVisible
import com.maxrave.simpmusic.extension.smoothScrimBrush
import com.maxrave.simpmusic.getPlatform
import com.maxrave.simpmusic.ui.component.expressive.rememberGoogleSansFlexDisplayFamily
import com.maxrave.simpmusic.ui.component.heartBurst
import com.maxrave.simpmusic.ui.component.rememberHeartBurstState
import com.maxrave.simpmusic.ui.component.rememberHolderPainter
import com.maxrave.simpmusic.ui.icon.AddCircleOutline
import com.maxrave.simpmusic.ui.icon.CheckCircle
import com.maxrave.simpmusic.ui.icon.Favorite
import com.maxrave.simpmusic.ui.icon.FavoriteBorder
import com.maxrave.simpmusic.ui.icon.MoreVert
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.screen.player.LocalPlayerFullBounds
import com.maxrave.simpmusic.ui.screen.player.content.expressive.ExpressiveFunctionButtonGroup
import com.maxrave.simpmusic.ui.screen.player.content.expressive.ExpressiveTransportRow
import com.maxrave.simpmusic.ui.screen.player.content.expressive.WavySeekBar
import com.maxrave.simpmusic.ui.theme.ForceDarkContent
import com.maxrave.simpmusic.ui.theme.LocalArtworkSeed
import com.maxrave.simpmusic.ui.theme.LocalForcedDarkColorScheme
import com.maxrave.simpmusic.ui.theme.artworkPaletteStyle
import com.maxrave.simpmusic.ui.theme.trackArtist
import com.maxrave.simpmusic.ui.theme.trackTitle
import com.maxrave.simpmusic.ui.theme.typo
import com.maxrave.simpmusic.viewModel.SharedViewModel
import com.maxrave.simpmusic.viewModel.UIEvent
import kotlin.math.roundToLong
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.crossfading
import simpmusic.composeapp.generated.resources.now_playing_upper

/** Artwork-themed player with a full-screen canvas behind the controls. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NowPlayingContentM3Expressive(
    state: NowPlayingContentState,
    actions: NowPlayingContentActions,
) {
    NowPlayingExpressiveTheme(state = state) {
        NowPlayingM3ExpressiveLayout(state = state, actions = actions)
    }
}

/**
 * This style's colour system, shared with the fullscreen lyrics landscape layout, which renders
 * this style's track row and playback controls and must colour them the same way.
 */
@Composable
internal fun NowPlayingExpressiveTheme(
    state: NowPlayingContentState,
    content: @Composable () -> Unit,
) {
    // Reuse the dock's animated seed. With app-wide dynamic colors off, only the player follows the cover.
    val activeDarkScheme = LocalForcedDarkColorScheme.current ?: MaterialTheme.colorScheme
    val seedColor = LocalArtworkSeed.current
        ?: state.startColor.value.takeUnless { it == Color.Black }
        ?: activeDarkScheme.primary
    val derivedScheme =
        rememberDynamicColorScheme(
            seedColor = seedColor,
            isDark = true,
            isAmoled = false,
            style = artworkPaletteStyle(seedColor),
        )
    ForceDarkContent(darkScheme = derivedScheme) {
        val fullBounds = com.maxrave.simpmusic.ui.screen.player.LocalPlayerFullBounds.current
        LaunchedEffect(derivedScheme.background) {
            fullBounds?.cardColor = derivedScheme.background
        }
        content()
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun NowPlayingM3ExpressiveLayout(
    state: NowPlayingContentState,
    actions: NowPlayingContentActions,
) {
    val morphBounds = LocalPlayerFullBounds.current
    SideEffect {
        morphBounds?.canvasThumbnail = state.screenData.canvasData != null
        morphBounds?.controlsVisible = state.showControlLayout
    }
    val screenInfo = getScreenSizeInfo()
    val localDensity = LocalDensity.current
    val colorScheme = MaterialTheme.colorScheme

    val isRepeatOne = state.controllerState.repeatState is RepeatState.One

    // Canvas mode fades the info block in and out. The shell's shared 500ms linear alpha exposes
    // a long half-blended phase in which container-backed buttons pick up the bright canvas
    // behind them and read lighter than the header's (which never fades, like Classic) — the
    // "top bar buttons are darker" report. Fading IN fast makes that frame effectively
    // invisible; fading OUT keeps Classic's relaxed 500ms feel. Steady states are untouched.
    val m3eControlsAlpha by animateFloatAsState(
        targetValue = if (state.showControlLayout) 1f else 0f,
        animationSpec =
            tween(
                durationMillis = if (state.showControlLayout) 180 else 500,
                easing = LinearEasing,
            ),
        label = "m3eControlsAlpha",
    )

    // === 2. Vertical rhythm ===
    // The pre-fold section fills exactly one screen: measured header/artwork/info heights,
    // and the artwork sits between two equal gaps of `middleLayoutPaddingDp`.
    var topAppBarHeightDp by rememberSaveable {
        mutableIntStateOf(0)
    }
    var middleLayoutHeightDp by rememberSaveable {
        mutableIntStateOf(0)
    }
    var infoLayoutHeightDp by rememberSaveable {
        mutableIntStateOf(0)
    }
    val tabletPortrait = getPlatform() == Platform.Android &&
        screenInfo.wDP >= 600 && screenInfo.hDP >= screenInfo.wDP
    val artworkRatio = if (state.screenData.isVideo && state.shouldShowVideo) 16f / 9 else 1f
    val measured = topAppBarHeightDp > 0 && infoLayoutHeightDp > 0 && screenInfo.hDP > 0
    // Reserve the controls, bottom clearance and two 30 dp gaps before sizing a tablet cover.
    val availableHeight = screenInfo.hDP - topAppBarHeightDp - infoLayoutHeightDp - 30
    val artworkInset =
        if (tabletPortrait && measured) {
            val maxArtworkWidth = (availableHeight - 60).coerceAtLeast(160) * artworkRatio
            ((screenInfo.wDP - maxArtworkWidth) / 2f).coerceAtLeast(20f).dp
        } else {
            20.dp
        }
    val middleLayoutPaddingDp =
        if (measured && middleLayoutHeightDp > 0) {
            val gap = ((availableHeight - middleLayoutHeightDp) / 2).coerceAtLeast(30)
            if (tabletPortrait && state.showHideMiddleLayout) gap.coerceAtMost(48) else gap
        } else {
            0
        }

    // Video overlay controls (fullscreen / ±5s / subtitles) auto-hide after 3s.
    var showHideFullscreenOverlay by rememberSaveable {
        mutableStateOf(false)
    }
    LaunchedEffect(key1 = showHideFullscreenOverlay) {
        if (showHideFullscreenOverlay) {
            delay(3000)
            showHideFullscreenOverlay = false
        }
    }

    Box {
        Column(
            Modifier
                .verticalScroll(
                    state.mainScrollState,
                    enabled = state.isExpanded,
                )
                // Tonal design: the page is a plain surface — the artwork card carries the
                // color. While a canvas is active (showHideMiddleLayout is false exactly
                // then) the page goes flat black instead, exactly like Classic.
                .background(if (state.showHideMiddleLayout) colorScheme.surface else Color.Black),
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                // === 4. Artwork pager — same state/sync as Classic, card presentation ===
                HorizontalPager(
                    state = state.artworkPagerState,
                    modifier =
                        Modifier
                            .height(screenInfo.hDP.dp)
                            .fillMaxWidth(),
                    beyondViewportPageCount = 1,
                    userScrollEnabled = !isRepeatOne && state.artworkQueue.isNotEmpty(),
                    key = { idx ->
                        val vid = state.artworkQueue.getOrNull(idx)?.videoId.orEmpty()
                        "artwork_${vid}_$idx"
                    },
                ) { page ->
                    ExpressiveArtworkCardPage(
                        state = state,
                        actions = actions,
                        page = page,
                        topAppBarHeightDp = topAppBarHeightDp,
                        middleLayoutPaddingDp = middleLayoutPaddingDp,
                        artworkInset = artworkInset,
                        cardAspectRatio = artworkRatio,
                        showHideFullscreenOverlay = showHideFullscreenOverlay,
                        onToggleFullscreenOverlay = {
                            showHideFullscreenOverlay = !showHideFullscreenOverlay
                        },
                    )
                }

                // === 3. Header row ===
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .onGloballyPositioned {
                                topAppBarHeightDp =
                                    with(localDensity) {
                                        it.size.height
                                            .toDp()
                                            .value
                                            .toInt()
                                    }
                            }.padding(
                                top = with(localDensity) { WindowInsets.statusBars.getTop(localDensity).toDp() },
                            ).padding(top = 8.dp, start = 20.dp, end = 20.dp),
                ) {
                    IconButton(
                        onClick = { actions.onDismiss() },
                        shape = CircleShape,
                        colors =
                            IconButtonDefaults.iconButtonColors(
                                containerColor = colorScheme.surfaceContainerHigh,
                                contentColor = colorScheme.onSurface,
                            ),
                        modifier = Modifier.size(44.dp),
                    ) {
                        Icon(
                            imageVector = state.dismissIcon,
                            contentDescription = "",
                        )
                    }
                    Column(
                        modifier =
                            Modifier
                                .weight(1f)
                                .padding(horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = stringResource(Res.string.now_playing_upper),
                            style =
                                typo().labelSmall.copy(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.2f.sp,
                                    color = Color.White.copy(alpha = 0.7f),
                                ),
                        )
                        Text(
                            text = state.screenData.playlistName,
                            style =
                                typo().labelMedium.copy(
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                ),
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .wrapContentHeight(align = Alignment.CenterVertically)
                                    .basicMarquee(
                                        iterations = Int.MAX_VALUE,
                                        animationMode = MarqueeAnimationMode.Immediately,
                                    ).focusable(),
                        )
                    }
                    IconButton(
                        onClick = { actions.onShowMoreSheet() },
                        shape = RoundedCornerShape(14.dp),
                        colors =
                            IconButtonDefaults.iconButtonColors(
                                containerColor = colorScheme.surfaceContainerHigh,
                                contentColor = colorScheme.onSurface,
                            ),
                        modifier = Modifier.size(44.dp),
                    ) {
                        Icon(
                            imageVector = SimpIcons.MoreVert,
                            contentDescription = "",
                        )
                    }
                }

                Column {
                    Spacer(
                        modifier =
                            Modifier.height(
                                topAppBarHeightDp.dp,
                            ),
                    )
                    Column(
                        Modifier
                            .fillMaxWidth(),
                    ) {
                        Spacer(
                            modifier =
                                Modifier
                                    .animateContentSize()
                                    .height(
                                        middleLayoutPaddingDp.dp,
                                    ).fillMaxWidth(),
                        )

                        // The artwork card is rendered by the pager above; reserve the same
                        // vertical space so the info layout keeps its Y position. Spacer has
                        // no pointer input so pager swipes fall through. Its ratio MUST match
                        // the card's (16:9 while a video plays, else square) or the fold math
                        // drifts from what the pager actually draws.
                        Spacer(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = artworkInset)
                                    .onGloballyPositioned { coords ->
                                        middleLayoutHeightDp =
                                            with(localDensity) {
                                                coords.size.height
                                                    .toDp()
                                                    .value
                                                    .toInt()
                                            }
                                    }.aspectRatio(artworkRatio),
                        )

                        // === 5. Inline current-lyric line, centered in the lower gap ===
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier =
                                Modifier
                                    .animateContentSize()
                                    .height(
                                        middleLayoutPaddingDp.dp,
                                    ).fillMaxWidth(),
                        ) {
                            val inlineLyrics = state.screenData.lyricsData?.lyrics
                            val hasSyncedLyrics =
                                inlineLyrics != null &&
                                    inlineLyrics.syncType != null &&
                                    inlineLyrics.syncType != "UNSYNCED" &&
                                    inlineLyrics.lines != null
                            val currentLyricLineText =
                                if (!hasSyncedLyrics ||
                                    state.screenData.canvasData != null ||
                                    state.currentLyricLineIndex < 0
                                ) {
                                    ""
                                } else {
                                    inlineLyrics
                                        ?.lines
                                        ?.getOrNull(state.currentLyricLineIndex)
                                        ?.words
                                        ?.stripRichSyncTimestamps()
                                        .orEmpty()
                                }
                            Crossfade(
                                targetState = currentLyricLineText,
                                animationSpec = tween(durationMillis = 300),
                                label = "inlineLyricLineExpressive",
                            ) { lineText ->
                                Text(
                                    text = lineText,
                                    style = typo().labelSmall,
                                    color = Color.White,
                                    maxLines = 1,
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 20.dp)
                                            .basicMarquee(
                                                iterations = Int.MAX_VALUE,
                                                animationMode = MarqueeAnimationMode.Immediately,
                                            ).focusable(),
                                )
                            }
                        }

                        // === 6. Info block ===
                        Box {
                            Column(
                                Modifier
                                    .alpha(m3eControlsAlpha)
                                    .onGloballyPositioned {
                                        infoLayoutHeightDp =
                                            with(localDensity) {
                                                it.size.height
                                                    .toDp()
                                                    .value
                                                    .toInt()
                                            }
                                    },
                            ) {
                                CompositionLocalProvider(
                                    LocalPlayerFullBounds provides morphBounds.takeIf { state.showControlLayout },
                                    LocalNowPlayingTextBounds provides LocalNowPlayingTextBounds.current.takeIf { state.showControlLayout },
                                    LocalNowPlayingArtworkBounds provides LocalNowPlayingArtworkBounds.current.takeIf { state.showControlLayout },
                                ) {
                                    ExpressiveTrackInfoRow(state, actions)
                                }
                                if (getPlatform() == Platform.Android) {
                                    ExpressivePlaybackControls(
                                        state = state,
                                        actions = actions,
                                        sliderModifier =
                                            Modifier.isElementVisible {
                                                actions.onToolbarVisibilityChange(!it && state.isExpanded && state.mainScrollState.value > 0)
                                            },
                                    )
                                } else {
                                    Spacer(Modifier.height(16.dp))
                                }
                                Spacer(Modifier.height(12.dp))
                                ExpressiveFunctionButtonGroup(state = state, actions = actions)
                            }
                            // Canvas-unfocused overlay — Classic verbatim: covers the info
                            // area, a tap re-shows the controls, and the metadata row (plus
                            // the current lyric line) sits over a black-fading scrim.
                            this@Column.AnimatedVisibility(
                                visible = !state.showControlLayout,
                                enter = fadeIn(),
                                exit = fadeOut(),
                            ) {
                                Box(
                                    modifier =
                                        Modifier
                                            .height(
                                                infoLayoutHeightDp.dp,
                                            ).fillMaxWidth()
                                            .clickable(
                                                onClick = {
                                                    if (state.mainScrollState.value == 0) {
                                                        actions.onToggleControls()
                                                    }
                                                },
                                                indication = null,
                                                interactionSource =
                                                    remember {
                                                        MutableInteractionSource()
                                                    },
                                            ),
                                    contentAlignment = Alignment.BottomStart,
                                ) {
                                    // Gradient backdrop — transparent at top so the canvas
                                    // shows through, fading to dark under the metadata row.
                                    Box(
                                        modifier =
                                            Modifier
                                                .fillMaxSize()
                                                .background(
                                                    smoothScrimBrush(
                                                        from = Color.Black.copy(alpha = 0f),
                                                        to = Color.Black.copy(alpha = 0.85f),
                                                    ),
                                                ),
                                    )

                                    Column(
                                        modifier =
                                            Modifier
                                                .fillMaxWidth()
                                                .animateContentSize(),
                                    ) {
                                        this@Column.AnimatedVisibility(
                                            visible = state.currentLyricLineIndex > -1,
                                            enter = fadeIn() + expandVertically(),
                                            exit = fadeOut() + shrinkVertically(),
                                        ) {
                                            // Canvas subtitle — lyric line above the metadata
                                            // row. White/yellow kept from Classic: the backdrop
                                            // is black in both styles.
                                            val lineText =
                                                state.screenData.lyricsData
                                                    ?.lyrics
                                                    ?.lines
                                                    ?.getOrNull(state.currentLyricLineIndex)
                                                    ?.words
                                                    ?.stripRichSyncTimestamps()
                                            if (!lineText.isNullOrBlank()) {
                                                Column(
                                                    modifier = Modifier.fillMaxWidth(),
                                                ) {
                                                    Text(
                                                        modifier =
                                                            Modifier
                                                                .fillMaxWidth()
                                                                .padding(horizontal = 20.dp)
                                                                .padding(bottom = 4.dp)
                                                                .basicMarquee(
                                                                    iterations = Int.MAX_VALUE,
                                                                    animationMode = MarqueeAnimationMode.Immediately,
                                                                ).focusable(),
                                                        text = lineText,
                                                        style = typo().bodyMedium,
                                                        color = Color.White,
                                                        maxLines = 1,
                                                    )
                                                    val translatedLineText =
                                                        state.screenData.lyricsData
                                                            ?.translatedLyrics
                                                            ?.first
                                                            ?.lines
                                                            ?.getOrNull(state.currentLyricLineIndex)
                                                            ?.words
                                                            ?.stripRichSyncTimestamps()
                                                    if (!translatedLineText.isNullOrBlank()) {
                                                        Text(
                                                            modifier =
                                                                Modifier
                                                                    .fillMaxWidth()
                                                                    .padding(horizontal = 20.dp)
                                                                    .padding(bottom = 8.dp)
                                                                    .basicMarquee(
                                                                        iterations = Int.MAX_VALUE,
                                                                        animationMode = MarqueeAnimationMode.Immediately,
                                                                    ).focusable(),
                                                            text = translatedLineText,
                                                            style = typo().bodyMedium,
                                                            color = Color.Yellow,
                                                            maxLines = 1,
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        CompositionLocalProvider(
                                            LocalPlayerFullBounds provides morphBounds.takeIf { !state.showControlLayout },
                                            LocalNowPlayingTextBounds provides LocalNowPlayingTextBounds.current.takeIf { !state.showControlLayout },
                                            LocalNowPlayingArtworkBounds provides LocalNowPlayingArtworkBounds.current.takeIf { !state.showControlLayout },
                                        ) {
                                            ExpressiveTrackInfoRow(state, actions)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    // === 7. Below the fold ===
                    ExpressiveBelowTheFold(state = state, actions = actions)
                }
            }
        }
        // === 8. Collapsed sticky toolbar ===
        ExpressiveCollapsedToolbar(state = state, actions = actions)
    }
}

/**
 * Title + artist + the two 48dp tonal circles (YouTube liked, favourite heart).
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun ExpressiveTrackInfoRow(
    state: NowPlayingContentState,
    actions: NowPlayingContentActions,
    showCanvasThumbnail: Boolean = true,
) {
    val colorScheme = MaterialTheme.colorScheme
    val displayFont = rememberGoogleSansFlexDisplayFamily(opticalSize = 22f, width = 105f)
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val morphProgress = LocalNowPlayingMorphProgress.current
        val textBoundsHolder = LocalNowPlayingTextBounds.current
        val fullBounds = com.maxrave.simpmusic.ui.screen.player.LocalPlayerFullBounds.current
        val localDensity = LocalDensity.current
        val restingOffsetY = {
            with(localDensity) {
                com.maxrave.simpmusic.ui.screen.player.PlayerMorphCurves
                    .fullControlsOffsetDp(morphProgress.value)
                    .dp
                    .toPx()
            }
        }
        val artBounds = LocalNowPlayingArtworkBounds.current
        if (showCanvasThumbnail && state.screenData.canvasData != null) {
            // The visible thumbnail owns the morph destination, never the hidden pager card.
            AsyncImage(
                model = state.screenData.thumbnailURL,
                placeholder = rememberHolderPainter(),
                error = rememberHolderPainter(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.padding(end = 10.dp).size(45.dp)
                    .graphicsLayer { alpha = restingNowPlayingAlpha(morphProgress.value) }
                    .clip(RoundedCornerShape(4.dp))
                    .onGloballyPositioned { coordinates ->
                        val rect = coordinates.boundsInRoot().translate(0f, -restingOffsetY())
                        artBounds?.value = rect
                        fullBounds?.art = rect
                    },
            )
        }
        Column(
            modifier =
                Modifier
                    .weight(1f)
                    .graphicsLayer { alpha = restingNowPlayingAlpha(morphProgress.value) }
                    .onGloballyPositioned { coordinates ->
                        textBoundsHolder?.value = coordinates.boundsInRoot().translate(0f, -restingOffsetY())
                    },
        ) {
            FullPlayerTrackLabels(
                track = state.screenData,
                titleStyle = typo().trackTitle.copy(fontSize = 22.sp, color = Color.White),
                artistStyle = typo().trackArtist.copy(fontSize = 15.sp, color = Color.White.copy(alpha = 0.8f)),
                onArtistClick = actions.onNavigateToArtist,
                offsetY = restingOffsetY,
            )
        }
        if (state.isUserLoggedIn) {
            Spacer(modifier = Modifier.size(12.dp))
            IconButton(
                onClick = { actions.onAddToYouTubeLiked() },
                shape = CircleShape,
                colors =
                    IconButtonDefaults.iconButtonColors(
                        containerColor = colorScheme.surfaceContainerHigh,
                        contentColor = colorScheme.onSurface,
                    ),
                modifier = Modifier.size(48.dp),
            ) {
                Crossfade(targetState = state.likeStatus) { liked ->
                    Icon(
                        imageVector = if (liked) SimpIcons.CheckCircle else SimpIcons.AddCircleOutline,
                        contentDescription = "",
                    )
                }
            }
        }
        Spacer(modifier = Modifier.size(8.dp))
        val likeBurst = rememberHeartBurstState()
        val heartBg = if (state.controllerState.isLiked) colorScheme.primaryContainer else colorScheme.surfaceContainerHigh
        val heartFg = if (state.controllerState.isLiked) colorScheme.onPrimaryContainer else colorScheme.onSurfaceVariant
        LaunchedEffect(fullBounds, heartBg, heartFg) {
            fullBounds?.heartContainerColor = heartBg
            fullBounds?.heartTint = heartFg
        }
        FilledIconToggleButton(
            checked = state.controllerState.isLiked,
            onCheckedChange = {
                // Fire on the TAP that likes, never on the state — see HeartBurstState's doc.
                if (!state.controllerState.isLiked) likeBurst.fire()
                actions.onUIEvent(UIEvent.ToggleLike)
            },
            shape = CircleShape,
            colors =
                IconButtonDefaults.filledIconToggleButtonColors(
                    containerColor = colorScheme.surfaceContainerHigh,
                    contentColor = colorScheme.onSurfaceVariant,
                    checkedContainerColor = colorScheme.primaryContainer,
                    checkedContentColor = colorScheme.onPrimaryContainer,
                ),
            // The burst draws outside the 48dp bounds; the button's own shape clip is internal
            // (on its Surface), so sparks fired from this outer modifier are not trimmed.
            modifier =
                Modifier
                    .size(48.dp)
                    .graphicsLayer { alpha = restingNowPlayingAlpha(morphProgress.value) }
                    .onGloballyPositioned { coordinates ->
                        fullBounds?.heart = coordinates.boundsInRoot().translate(0f, -restingOffsetY())
                    }
                    .heartBurst(likeBurst),
        ) {
            Crossfade(targetState = state.controllerState.isLiked) { liked ->
                Icon(
                    imageVector = if (liked) SimpIcons.Favorite else SimpIcons.FavoriteBorder,
                    contentDescription = "",
                )
            }
        }
    }
}

/**
 * Wavy seek bar + time row + transport — the playback half of the info block, shared with the
 * fullscreen lyrics landscape layout. Must be composed inside [NowPlayingExpressiveTheme]. Emits
 * straight into the caller's Column: isElementVisible (passed in through [sliderModifier]) compares
 * the seek bar against its PARENT layout, so a wrapper here would change what it compares against.
 */
@Composable
internal fun ColumnScope.ExpressivePlaybackControls(
    state: NowPlayingContentState,
    actions: NowPlayingContentActions,
    sliderModifier: Modifier = Modifier,
    showShuffleAndRepeat: Boolean = false,
) {
    val total by remember(state) { derivedStateOf(structuralEqualityPolicy()) { state.timelineState.total } }
    val isCrossfading by remember(state) { derivedStateOf(structuralEqualityPolicy()) { state.timelineState.isCrossfading } }
    val loading by remember(state) { derivedStateOf(structuralEqualityPolicy()) { state.timelineState.loading } }
    val elapsed by remember(state) {
        derivedStateOf(structuralEqualityPolicy()) {
            val ms = (state.timelineState.total * (state.sliderValue / 100f)).roundToLong()
            if (ms < 0L) -1L else ms / 1000L * 1000L
        }
    }
    val colorScheme = MaterialTheme.colorScheme
    val sharedViewModel = koinInject<SharedViewModel>()
    val waveStyle by sharedViewModel.getWaveStyle().collectAsStateWithLifecycle(SharedViewModel.WAVE_STYLE_EXPRESSIVE)
    val morphProgress = LocalNowPlayingMorphProgress.current
    Box(
        Modifier
            .padding(
                top = 15.dp,
            ).padding(horizontal = 20.dp)
            .graphicsLayer {
                alpha = com.maxrave.simpmusic.ui.screen.player.PlayerMorphCurves.seekBarAlpha(morphProgress.value)
            }
            .then(sliderModifier),
    ) {
        WavySeekBar(
            progressFraction = { state.sliderValue / 100f },
            isPlaying = state.controllerState.isPlaying,
            // Classic swaps the slider color to the rainbow while
            // crossfading (state.sliderTrackColor); tonal primary
            // otherwise.
            activeColor =
                if (isCrossfading) {
                    state.sliderTrackColor
                } else {
                    colorScheme.primary
                },
            trackColor = colorScheme.secondaryContainer,
            thumbColor = colorScheme.primary,
            onSliderChange = actions.onSliderChange,
            onSliderChangeFinished = actions.onSliderChangeFinished,
            waveStyle = waveStyle,
        )
    }
    // Time row — same math and negative guard as Classic
    // (formatDuration renders any negative as NA:NA).
    Row(
        Modifier
            .fillMaxWidth()
            // Drawn 8dp closer to the wave without shrinking the
            // seekbar's 40dp touch target or moving the layout slot:
            // the same 8dp visually opens the gap to the transport
            // row below (owner: times sat too far from the slider,
            // too close to the controls).
            .offset(y = (-8).dp)
            .padding(horizontal = 20.dp),
    ) {
        Text(
            text = formatDuration(elapsed),
            style =
                typo().labelMedium.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                ),
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Left,
        )
        AnimatedVisibility(
            enter = fadeIn(),
            exit = fadeOut(),
            visible = isCrossfading,
        ) {
            val sweepTransition = rememberInfiniteTransition(label = "m3eCrossfadeSweep")
            val crossfadeSweep by sweepTransition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec =
                    infiniteRepeatable(
                        animation = tween(3200, easing = LinearEasing),
                        repeatMode = RepeatMode.Restart,
                    ),
                label = "m3eSweepHead",
            )
            // Same effect as the desktop MiniPlayer label: a
            // highlight sweeping through the glyphs via a text
            // brush — no overlay, no clipping.
            val shimmerSpan = 140f
            val shimmerHead = crossfadeSweep * (shimmerSpan * 3f) - shimmerSpan
            val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
            Text(
                text = stringResource(Res.string.crossfading),
                style =
                    typo().bodyMedium.copy(
                        brush =
                            Brush.horizontalGradient(
                                0f to labelColor.copy(alpha = 0.45f),
                                // The sweep head is PURE white, not the resting label colour — the label
                                // colour is an adaptive grey, and a grey gleam reads as no gleam at all.
                                0.5f to Color.White,
                                1f to labelColor.copy(alpha = 0.45f),
                                startX = shimmerHead,
                                endX = shimmerHead + shimmerSpan,
                                tileMode = TileMode.Clamp,
                            ),
                    ),
                textAlign = TextAlign.Center,
            )
        }
        Text(
            text = formatDuration(total),
            style =
                typo().labelMedium.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                ),
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Right,
        )
    }
    Spacer(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(8.dp),
    )
    ExpressiveTransportRow(
        controllerState = state.controllerState,
        loading = loading,
        onUIEvent = actions.onUIEvent,
        modifier = Modifier.padding(horizontal = 20.dp),
        showShuffleAndRepeat = showShuffleAndRepeat,
    )
}

/**
 * Material 3 Expressive Standard Button Group:
 * Six interactive slots with adjacent button reaction, spring overshoot, and animated icons.
 */
@Composable
private fun ExpressiveConnectedGroup(
    state: NowPlayingContentState,
    actions: NowPlayingContentActions,
) {
    ExpressiveFunctionButtonGroup(state = state, actions = actions)
}
