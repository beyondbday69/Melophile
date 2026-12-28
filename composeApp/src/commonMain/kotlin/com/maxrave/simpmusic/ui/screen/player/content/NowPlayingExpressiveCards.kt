package com.maxrave.simpmusic.ui.screen.player.content

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.maxrave.common.Config.MAIN_PLAYER
import com.maxrave.simpmusic.Platform
import com.maxrave.simpmusic.expect.ui.MediaPlayerView
import com.maxrave.simpmusic.expect.ui.MediaPlayerViewWithSubtitle
import com.maxrave.simpmusic.expect.ui.toImageBitmap
import com.maxrave.simpmusic.extension.parseTimestampToMilliseconds
import com.maxrave.simpmusic.extension.smoothScrimBrush
import com.maxrave.simpmusic.getPlatform
import com.maxrave.simpmusic.ui.component.AIBadge
import com.maxrave.simpmusic.ui.component.DescriptionView
import com.maxrave.simpmusic.ui.component.LyricsView
import com.maxrave.simpmusic.ui.component.heartBurst
import com.maxrave.simpmusic.ui.component.lyrics.ShareLyricsSheet
import com.maxrave.simpmusic.ui.component.lyrics.toShareLyricsLines
import com.maxrave.simpmusic.ui.component.rememberHeartBurstState
import com.maxrave.simpmusic.ui.component.rememberHolderPainter
import com.maxrave.simpmusic.ui.icon.ArrowOutward
import com.maxrave.simpmusic.ui.icon.CalendarToday
import com.maxrave.simpmusic.ui.icon.Explicit
import com.maxrave.simpmusic.ui.icon.Favorite
import com.maxrave.simpmusic.ui.icon.FavoriteBorder
import com.maxrave.simpmusic.ui.icon.Forward5
import com.maxrave.simpmusic.ui.icon.Fullscreen
import com.maxrave.simpmusic.ui.icon.Pause
import com.maxrave.simpmusic.ui.icon.PlayArrow
import com.maxrave.simpmusic.ui.icon.Replay5
import com.maxrave.simpmusic.ui.icon.Share
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.icon.Subtitles
import com.maxrave.simpmusic.ui.icon.SubtitlesOff
import com.maxrave.simpmusic.ui.icon.ThumbDown
import com.maxrave.simpmusic.ui.icon.ThumbUp
import com.maxrave.simpmusic.ui.icon.ThumbsUpDown
import com.maxrave.simpmusic.ui.theme.blackMoreOverlay
import com.maxrave.simpmusic.ui.theme.overlay
import com.maxrave.simpmusic.ui.theme.trackArtist
import com.maxrave.simpmusic.ui.theme.trackTitle
import com.maxrave.simpmusic.ui.theme.typo
import com.maxrave.simpmusic.viewModel.LyricsProvider
import com.maxrave.simpmusic.viewModel.UIEvent
import org.jetbrains.compose.resources.stringResource
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.artists
import simpmusic.composeapp.generated.resources.description
import simpmusic.composeapp.generated.resources.like
import simpmusic.composeapp.generated.resources.line_synced
import simpmusic.composeapp.generated.resources.lyrics
import simpmusic.composeapp.generated.resources.lyrics_provider_betterlyrics
import simpmusic.composeapp.generated.resources.lyrics_provider_lrc
import simpmusic.composeapp.generated.resources.lyrics_provider_simpmusic
import simpmusic.composeapp.generated.resources.lyrics_provider_youtube
import simpmusic.composeapp.generated.resources.offline_mode
import simpmusic.composeapp.generated.resources.player_dislikes
import simpmusic.composeapp.generated.resources.player_explicit
import simpmusic.composeapp.generated.resources.player_likes
import simpmusic.composeapp.generated.resources.player_pause
import simpmusic.composeapp.generated.resources.player_play
import simpmusic.composeapp.generated.resources.published_at
import simpmusic.composeapp.generated.resources.rate_lyrics
import simpmusic.composeapp.generated.resources.rich_synced
import simpmusic.composeapp.generated.resources.share_lyrics
import simpmusic.composeapp.generated.resources.show
import simpmusic.composeapp.generated.resources.spotify_lyrics_provider
import simpmusic.composeapp.generated.resources.unsynced
import simpmusic.composeapp.generated.resources.view_count

// Shared shape for the below-the-fold tonal cards.
private val ExpressiveCardShape = RoundedCornerShape(20.dp)

// Artwork card corner radius — the signature shape of the "Tonal pills" design.
private val ArtworkCardShape = RoundedCornerShape(28.dp)

/**
 * One pager page: a rounded square card (width = screen − 40dp, 1:1, 28dp corners).
 *
 * Current page: live artwork (feeds the palette via [NowPlayingContentActions.onArtworkBitmap])
 * and the inline video player with the Classic overlay controls when watch-video mode is
 * active. When Spotify canvas data is present the canvas plays FULLSCREEN as the bottom
 * layer of the page and the card hides (alpha 0, layout slot kept) — Classic's canvas mode
 * verbatim; a tap on the page then toggles the controls via
 * [NowPlayingContentActions.onToggleControls]. Adjacent pages: the track's static thumbnail
 * as a card.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun ExpressiveArtworkCardPage(
    state: NowPlayingContentState,
    actions: NowPlayingContentActions,
    page: Int,
    topAppBarHeightDp: Int,
    middleLayoutPaddingDp: Int,
    showHideFullscreenOverlay: Boolean,
    onToggleFullscreenOverlay: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val pageTrack = state.artworkQueue.getOrNull(page)
    val isCurrentArtworkPage = page == state.currentOrderIndex
    val pageHasCanvas = isCurrentArtworkPage && state.screenData.canvasData != null
    // While a video plays, the card frame itself shrinks to the video's 16:9 — no letterbox
    // bands inside a square card. Every page shares the ratio so the pager height matches the
    // measuring spacer in the content column (which uses the same condition).
    val cardAspectRatio = if (state.screenData.isVideo && state.shouldShowVideo) 16f / 9 else 1f

    Box(
        contentAlignment = Alignment.Center,
        modifier =
            Modifier
                .fillMaxSize()
                // Prevent the canvas video (9:16 aspect, can be wider than the
                // page) and any other content from bleeding into adjacent pages.
                .clipToBounds()
                // Tap toggles controls only when the canvas is covering this page;
                // otherwise no-op — Classic verbatim.
                .clickable(
                    enabled = pageHasCanvas,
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
    ) {
        // ── Fullscreen canvas backdrop (current track + canvas data) — Classic verbatim ──
        // The canvas is the bottom layer of the page: a 9:16 video keeps its full height and
        // is center-cropped by the page clip on mobile; Desktop keeps the plain modifier.
        if (pageHasCanvas) {
            Crossfade(targetState = state.screenData.canvasData?.isVideo) { isVideo ->
                if (isVideo == true) {
                    state.screenData.canvasData?.url?.let { url ->
                        MediaPlayerView(
                            url = url,
                            modifier =
                                Modifier
                                    .fillMaxHeight()
                                    .then(
                                        if (getPlatform() == Platform.Desktop) {
                                            Modifier
                                        } else {
                                            Modifier
                                                .wrapContentWidth(unbounded = true, align = Alignment.CenterHorizontally)
                                                .align(Alignment.Center)
                                        },
                                    ),
                        )
                    }
                } else if (isVideo == false) {
                    AsyncImage(
                        model =
                            ImageRequest
                                .Builder(LocalPlatformContext.current)
                                .data(state.screenData.canvasData?.url)
                                .diskCachePolicy(CachePolicy.ENABLED)
                                .diskCacheKey(state.screenData.canvasData?.url)
                                
                                .build(),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
            // Bottom gradient overlay — different intensity per state (Classic verbatim):
            // - Focus: full-height heavy gradient (controls readability)
            // - Unfocus: compact dark coverage at the very bottom only, just enough for
            //   the metadata overlay, letting more canvas show through.
            Crossfade(
                targetState = state.showControlLayout,
                modifier =
                    Modifier
                        .fillMaxSize()
                        .align(Alignment.BottomCenter),
            ) { focused ->
                if (focused) {
                    Box(
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .background(
                                    smoothScrimBrush(
                                        from = overlay,
                                        to = Color.Black,
                                        startFraction = 0.2f,
                                    ),
                                ),
                    )
                } else {
                    Box(
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .background(
                                    smoothScrimBrush(
                                        from = Color.Black.copy(alpha = 0f),
                                        to = Color.Black,
                                        startFraction = 0.92f,
                                        endFraction = 0.97f,
                                    ),
                                ),
                    )
                }
            }
        }

        Column(modifier = Modifier.fillMaxSize()) {
            Spacer(modifier = Modifier.height(topAppBarHeightDp.dp))
            Spacer(
                modifier =
                    Modifier
                        .animateContentSize()
                        .height(middleLayoutPaddingDp.dp)
                        .fillMaxWidth(),
            )
            // While the canvas covers the page the card hides (alpha 0) but keeps its
            // layout slot occupied — Classic's exact approach, so nothing below moves.
            val morphProgress = LocalNowPlayingMorphProgress.current
            val artworkBoundsHolder = LocalNowPlayingArtworkBounds.current
            val fullBounds = com.maxrave.simpmusic.ui.screen.player.LocalPlayerFullBounds.current
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .graphicsLayer {
                            alpha = if (pageHasCanvas) 0f else restingNowPlayingAlpha(morphProgress.value)
                        }
                        .aspectRatio(cardAspectRatio)
                        .clip(ArtworkCardShape)
                        .background(colorScheme.surfaceContainer)
                        .onGloballyPositioned { coordinates ->
                            if (isCurrentArtworkPage) {
                                val rect = coordinates.boundsInRoot()
                                artworkBoundsHolder?.value = rect
                                fullBounds?.art = rect
                            }
                        },
            ) {
                if (isCurrentArtworkPage) {
                    // Live artwork — kept composed even under canvas/video (alpha 0) so
                    // onSuccess keeps feeding the palette that drives the whole scheme.
                    // The artwork URL that is actually loading. `maxresdefault.jpg` — the fallback
                    // artworkUri many video tracks carry — only EXISTS for videos with an HD
                    // thumbnail; everything else 404s, onSuccess never fires, the palette never
                    // generates, and the whole M3E scheme sits on the app-seed cyan for a grey
                    // song. On error we retry once with `hqdefault.jpg`, which YouTube guarantees
                    // for every video. Song artwork (googleusercontent) never matches the replace,
                    // so this is a no-op for it.
                    var artworkUrl by remember(state.screenData.thumbnailURL) {
                        mutableStateOf(state.screenData.thumbnailURL)
                    }
                    AsyncImage(
                        model =
                            ImageRequest
                                .Builder(LocalPlatformContext.current)
                                .data(artworkUrl)
                                .diskCachePolicy(CachePolicy.ENABLED)
                                .diskCacheKey(artworkUrl + "BIGGER")
                                
                                .build(),
                        contentDescription = "",
                        onSuccess = {
                            actions.onArtworkBitmap(
                                it.result.image.toImageBitmap(),
                            )
                        },
                        onError = {
                            val fallback = artworkUrl?.replace("maxresdefault", "hqdefault")
                            if (fallback != null && fallback != artworkUrl) artworkUrl = fallback
                        },
                        contentScale = ContentScale.Crop,
                        placeholder = rememberHolderPainter(),
                        error = rememberHolderPainter(),
                        modifier =
                            Modifier
                                .align(Alignment.Center)
                                .then(
                                    if (state.screenData.isVideo) {
                                        Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(16f / 9)
                                    } else {
                                        Modifier.fillMaxSize()
                                    },
                                ).alpha(
                                    if (pageHasCanvas || (state.screenData.isVideo && state.shouldShowVideo)) 0f else 1f,
                                ),
                    )

                    // Inline video player — same condition as Classic, rendered inside the card.
                    // Fully qualified: the outer Column's ColumnScope.AnimatedVisibility member
                    // otherwise shadows the top-level overload (same workaround as Classic).
                    androidx.compose.animation.AnimatedVisibility(
                        visible = state.screenData.isVideo && state.shouldShowVideo,
                        modifier = Modifier.align(Alignment.Center),
                    ) {
                        var internalShowSubtitle by rememberSaveable {
                            mutableStateOf(true)
                        }
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9)
                                    .background(Color.Black),
                        ) {
                            Box(Modifier.fillMaxSize()) {
                                MediaPlayerViewWithSubtitle(
                                    playerName = MAIN_PLAYER,
                                    modifier = Modifier.align(Alignment.Center),
                                    shouldShowSubtitle = internalShowSubtitle,
                                    shouldPip = false,
                                    shouldScaleDownSubtitle = true,
                                    timelineState = state.timelineState,
                                    lyricsData = state.screenData.lyricsData?.lyrics,
                                    translatedLyricsData = state.screenData.lyricsData?.translatedLyrics?.first,
                                    isInPipMode = state.isInPipMode,
                                    mainTextStyle = typo().bodyLarge,
                                    translatedTextStyle = typo().bodyMedium,
                                )
                            }
                            Box(
                                modifier =
                                    Modifier
                                        .fillMaxSize()
                                        .clickable(
                                            onClick = onToggleFullscreenOverlay,
                                            indication = null,
                                            interactionSource =
                                                remember {
                                                    MutableInteractionSource()
                                                },
                                        ),
                            ) {
                                Crossfade(targetState = showHideFullscreenOverlay) {
                                    if (it) {
                                        Box(
                                            modifier =
                                                Modifier
                                                    .fillMaxSize()
                                                    .background(
                                                        smoothScrimBrush(
                                                            from = blackMoreOverlay,
                                                            to = overlay.copy(alpha = 0f),
                                                            startFraction = 0.03f,
                                                            endFraction = 0.8f,
                                                        ),
                                                    ),
                                        ) {
                                            IconButton(
                                                onClick = {
                                                    actions.onEnterFullscreenVideo()
                                                },
                                                modifier = Modifier.align(Alignment.TopEnd),
                                            ) {
                                                Icon(
                                                    imageVector = SimpIcons.Fullscreen,
                                                    contentDescription = "",
                                                    // Over-video control, not a semantic surface
                                                    // foreground — stays white like Classic.
                                                    tint = Color.White,
                                                )
                                            }
                                            Row(
                                                Modifier
                                                    .align(Alignment.Center)
                                                    .fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceEvenly,
                                            ) {
                                                FilledTonalIconButton(
                                                    colors =
                                                        IconButtonDefaults.iconButtonColors().copy(
                                                            containerColor = Color.Transparent,
                                                        ),
                                                    modifier =
                                                        Modifier
                                                            .size(48.dp)
                                                            .aspectRatio(1f)
                                                            .clip(CircleShape),
                                                    onClick = {
                                                        actions.onUIEvent(UIEvent.Backward)
                                                    },
                                                ) {
                                                    Icon(
                                                        imageVector = SimpIcons.Replay5,
                                                        tint = Color.White,
                                                        contentDescription = "",
                                                        modifier =
                                                            Modifier
                                                                .size(36.dp)
                                                                .alpha(0.8f),
                                                    )
                                                }
                                                FilledTonalIconButton(
                                                    colors =
                                                        IconButtonDefaults.iconButtonColors().copy(
                                                            containerColor = Color.Transparent,
                                                        ),
                                                    modifier =
                                                        Modifier
                                                            .size(48.dp)
                                                            .aspectRatio(1f)
                                                            .clip(CircleShape),
                                                    onClick = {
                                                        actions.onUIEvent(UIEvent.Forward)
                                                    },
                                                ) {
                                                    Icon(
                                                        imageVector = SimpIcons.Forward5,
                                                        tint = Color.White,
                                                        contentDescription = "",
                                                        modifier =
                                                            Modifier
                                                                .size(36.dp)
                                                                .alpha(0.8f),
                                                    )
                                                }
                                            }
                                            if (state.screenData.lyricsData != null) {
                                                IconButton(
                                                    onClick = {
                                                        internalShowSubtitle = !internalShowSubtitle
                                                    },
                                                    modifier = Modifier.align(Alignment.BottomEnd),
                                                ) {
                                                    Icon(
                                                        imageVector =
                                                            if (internalShowSubtitle) {
                                                                SimpIcons.SubtitlesOff
                                                            } else {
                                                                SimpIcons.Subtitles
                                                            },
                                                        contentDescription = "",
                                                        tint = Color.White,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else if (pageTrack != null) {
                    // Adjacent page — static thumbnail card.
                    val staticThumb =
                        pageTrack.thumbnails
                            ?.maxByOrNull { it.width * it.height }
                            ?.url
                    AsyncImage(
                        model =
                            ImageRequest
                                .Builder(LocalPlatformContext.current)
                                .data(staticThumb)
                                .diskCachePolicy(CachePolicy.ENABLED)
                                .diskCacheKey(staticThumb)
                                .crossfade(300)
                                .build(),
                        contentDescription = pageTrack.title,
                        contentScale = ContentScale.Crop,
                        placeholder = rememberHolderPainter(),
                        error = rememberHolderPainter(),
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
    }
}

/**
 * Below-the-fold content of the M3 Expressive style: lyrics, artist and description cards.
 * All logic (visibility conditions, vote gating, timestamp seeking, link opening) is ported
 * verbatim from [NowPlayingContentSpotify]; only the containers are tonal.
 */
@Composable
internal fun ExpressiveBelowTheFold(
    state: NowPlayingContentState,
    actions: NowPlayingContentActions,
) {
    val colorScheme = MaterialTheme.colorScheme
    val localDensity = LocalDensity.current
    var showShareLyricsSheet by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.padding(horizontal = 20.dp)) {
        // Lyrics card
        AnimatedVisibility(
            visible = state.screenData.lyricsData != null,
            modifier = Modifier.padding(top = 10.dp),
        ) {
            Surface(
                shape = ExpressiveCardShape,
                color = colorScheme.surfaceContainer,
            ) {
                Column(modifier = Modifier.padding(15.dp)) {
                    Spacer(modifier = Modifier.height(5.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stringResource(Res.string.lyrics),
                            style = typo().labelMedium,
                            color = Color.White,
                        )
                        if (state.screenData.lyricsData?.translatedLyrics?.second == LyricsProvider.AI) {
                            Spacer(modifier = Modifier.width(8.dp))
                            AIBadge()
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        // Vote button — only when the lyrics or the translation come from SimpMusic
                        // Lyrics. The rule itself lives on the shared contract (canVote), so a style
                        // cannot ship without it the way the Apple Music tab did.
                        if (state.screenData.lyricsData.canVote()) {
                            CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                                IconButton(
                                    onClick = {
                                        actions.onShowVoteDialog()
                                    },
                                ) {
                                    Icon(
                                        imageVector = SimpIcons.ThumbsUpDown,
                                        contentDescription = stringResource(Res.string.rate_lyrics),
                                        tint = colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                            IconButton(
                                onClick = { showShareLyricsSheet = true },
                            ) {
                                Icon(
                                    imageVector = SimpIcons.Share,
                                    contentDescription = stringResource(Res.string.share_lyrics),
                                    tint = colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                            TextButton(
                                onClick = {
                                    actions.onShowFullscreenLyrics()
                                },
                                contentPadding = PaddingValues(0.dp),
                                modifier =
                                    Modifier
                                        .height(20.dp)
                                        .wrapContentWidth(),
                            ) {
                                Text(text = stringResource(Res.string.show), color = Color.White)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(18.dp))
                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .height(300.dp),
                    ) {
                        state.screenData.lyricsData?.let {
                            LyricsView(
                                lyricsData = it,
                                timeLine = state.timelineFlow,
                                onLineClick = { f ->
                                    actions.onUIEvent(UIEvent.UpdateProgress(f))
                                },
                                backgroundColor = colorScheme.surfaceContainer,
                            )
                        }
                    }

                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.End) {
                        Text(
                            text =
                                when (state.screenData.lyricsData?.lyrics?.syncType) {
                                    "LINE_SYNCED" -> stringResource(Res.string.line_synced)
                                    "RICH_SYNCED" -> stringResource(Res.string.rich_synced)
                                    else -> stringResource(Res.string.unsynced)
                                },
                            style = typo().bodySmall,
                            textAlign = TextAlign.End,
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(top = 10.dp),
                        )
                        Text(
                            text =
                                when (state.screenData.lyricsData?.lyricsProvider) {
                                    LyricsProvider.SIMPMUSIC -> {
                                        stringResource(Res.string.lyrics_provider_simpmusic)
                                    }

                                    LyricsProvider.LRCLIB -> {
                                        stringResource(Res.string.lyrics_provider_lrc)
                                    }

                                    LyricsProvider.YOUTUBE -> {
                                        stringResource(Res.string.lyrics_provider_youtube)
                                    }

                                    LyricsProvider.SPOTIFY -> {
                                        stringResource(Res.string.spotify_lyrics_provider)
                                    }

                                    LyricsProvider.OFFLINE -> {
                                        stringResource(Res.string.offline_mode)
                                    }

                                    LyricsProvider.BETTER_LYRICS -> {
                                        stringResource(Res.string.lyrics_provider_betterlyrics)
                                    }

                                    else -> {
                                        ""
                                    }
                                },
                            style = typo().bodySmall,
                            textAlign = TextAlign.End,
                            modifier =
                                Modifier
                                    .fillMaxWidth(),
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        AnimatedVisibility(visible = state.screenData.songInfoData != null) {
            PlayerInfoCards(state, actions)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Spacer(
            modifier =
                Modifier.height(
                    with(localDensity) { WindowInsets.systemBars.getBottom(localDensity).toDp() },
                ),
        )
    }

    state.screenData.lyricsData?.let { lyricsData ->
        if (showShareLyricsSheet) {
            ShareLyricsSheet(
                lines = lyricsData.toShareLyricsLines(),
                songTitle = state.screenData.nowPlayingTitle,
                artistName = state.screenData.artistName,
                artwork = state.screenData.bitmap,
                seedColor = state.startColor.value,
                initialLineIndex = state.currentLyricLineIndex,
                onDismiss = { showShareLyricsSheet = false },
            )
        }
    }
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
internal fun PlayerInfoCards(state: NowPlayingContentState, actions: NowPlayingContentActions) {
    val info = state.screenData.songInfoData ?: return
    val colors = MaterialTheme.colorScheme
    val uriHandler = LocalUriHandler.current
    val details = !info.description.isNullOrBlank() || !info.uploadDate.isNullOrBlank() ||
        info.viewCount != null || info.like != null || info.dislike != null
    val seam = if (details) 8.dp else 28.dp
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Surface(
            onClick = { actions.onNavigateToArtist() },
            shape = RoundedCornerShape(28.dp, 28.dp, seam, seam),
            color = colors.surfaceContainerHigh,
        ) {
            Column {
                info.authorThumbnail?.takeIf { it.isNotBlank() }?.let { thumb ->
                    Box(Modifier.fillMaxWidth().height(250.dp)) {
                        AsyncImage(
                            model = thumb,
                            placeholder = rememberHolderPainter(isVideo = true),
                            error = rememberHolderPainter(isVideo = true),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Surface(
                            modifier = Modifier.padding(14.dp),
                            shape = CircleShape,
                            color = colors.secondaryContainer,
                            contentColor = colors.onSecondaryContainer,
                        ) {
                            Text(
                                text = stringResource(Res.string.artists),
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            )
                        }
                    }
                }
                Row(
                    Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = info.author?.takeIf { it.isNotBlank() } ?: state.screenData.artistName,
                            style = typo().titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface,
                        )
                        info.subscribers?.takeIf { it.isNotBlank() }?.let {
                            Text(it, style = typo().bodyMedium, color = colors.onSurfaceVariant)
                        }
                    }
                    Box(
                        modifier = Modifier.size(44.dp).background(colors.primaryContainer, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(SimpIcons.ArrowOutward, contentDescription = null, tint = colors.onPrimaryContainer)
                    }
                }
            }
        }
        if (details) {
            Surface(
                shape = RoundedCornerShape(8.dp, 8.dp, 28.dp, 28.dp),
                color = colors.surfaceContainer,
            ) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    info.viewCount?.let {
                        Text(
                            text = stringResource(Res.string.view_count, "%,d".format(it)),
                            style = typo().titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface,
                        )
                    }
                    info.uploadDate?.takeIf { it.isNotBlank() }?.let {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(SimpIcons.CalendarToday, null, Modifier.size(16.dp), tint = colors.onSurfaceVariant)
                            Text(stringResource(Res.string.published_at, it), style = typo().bodyMedium, color = colors.onSurfaceVariant)
                        }
                    }
                    if (info.like != null || info.dislike != null) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            info.like?.let { ReactionCount(it, positive = true) }
                            info.dislike?.let { ReactionCount(it, positive = false) }
                        }
                    }
                    info.description?.takeIf { it.isNotBlank() }?.let { description ->
                        HorizontalDivider(color = colors.outlineVariant)
                        Text(
                            text = stringResource(Res.string.description),
                            style = typo().titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface,
                        )
                        key(info.videoId, description) {
                            DescriptionView(
                                text = description.trim(),
                                expressive = true,
                                onTimeClicked = { raw ->
                                    val timestamp = parseTimestampToMilliseconds(raw)
                                    val duration = state.timelineState.total
                                    if (timestamp >= 0.0 && timestamp < duration) {
                                        actions.onUIEvent(UIEvent.UpdateProgress(((timestamp * 100) / duration).toFloat()))
                                    }
                                },
                                onURLClicked = { uriHandler.openUri(it) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReactionCount(count: Int, positive: Boolean) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = CircleShape,
        color = if (positive) colors.secondaryContainer else colors.surfaceContainerHighest,
        contentColor = if (positive) colors.onSecondaryContainer else colors.onSurfaceVariant,
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Icon(
                imageVector = if (positive) SimpIcons.ThumbUp else SimpIcons.ThumbDown,
                contentDescription = stringResource(if (positive) Res.string.player_likes else Res.string.player_dislikes),
                modifier = Modifier.size(17.dp),
            )
            Text("%,d".format(count), style = MaterialTheme.typography.labelLarge)
        }
    }
}

/** Pinned playback controls while the main seek bar is above the viewport. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun ExpressiveCollapsedToolbar(
    state: NowPlayingContentState,
    actions: NowPlayingContentActions,
) {
    AnimatedVisibility(
        visible = state.shouldShowToolbar && state.isExpanded,
        enter = fadeIn() + slideInVertically { -it },
        exit = fadeOut() + slideOutVertically { -it },
    ) {
        val colors = MaterialTheme.colorScheme
        val track = state.screenData
        val playing = state.controllerState.isPlaying
        val loading = state.timelineState.loading
        val liked = state.controllerState.isLiked
        val burst = rememberHeartBurstState()
        val playCorner by animateDpAsState(if (playing) 16.dp else 28.dp, label = "Playback shape")
        val wave by animateFloatAsState(if (playing && !loading) 1f else 0f, label = "Playback wave")

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(bottomStart = 26.dp, bottomEnd = 26.dp),
            color = colors.surfaceContainerHigh,
            shadowElevation = 3.dp,
        ) {
            Column(
                Modifier.windowInsetsPadding(WindowInsets.statusBars)
                    .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    AsyncImage(
                        model = track.thumbnailURL,
                        contentDescription = null,
                        placeholder = rememberHolderPainter(),
                        error = rememberHolderPainter(),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(46.dp).clip(RoundedCornerShape(14.dp)),
                    )
                    Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                        Text(
                            text = track.nowPlayingTitle,
                            style = typo().trackTitle,
                            color = colors.onSurface,
                            maxLines = 1,
                            modifier = Modifier.fillMaxWidth().basicMarquee(iterations = Int.MAX_VALUE),
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (track.isExplicit) {
                                Icon(
                                    imageVector = SimpIcons.Explicit,
                                    contentDescription = stringResource(Res.string.player_explicit),
                                    tint = colors.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                            }
                            Text(
                                text = track.artistName,
                                style = typo().trackArtist,
                                color = colors.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    FilledIconToggleButton(
                        checked = liked,
                        onCheckedChange = { checked ->
                            if (checked) burst.fire()
                            actions.onUIEvent(UIEvent.ToggleLike)
                        },
                        modifier = Modifier.size(48.dp).heartBurst(burst),
                        shape = RoundedCornerShape(24.dp, 6.dp, 6.dp, 24.dp),
                        colors = IconButtonDefaults.filledIconToggleButtonColors(
                            containerColor = colors.surfaceContainerHighest,
                            contentColor = colors.onSurfaceVariant,
                            checkedContainerColor = colors.primaryContainer,
                            checkedContentColor = colors.onPrimaryContainer,
                        ),
                    ) {
                        Icon(
                            imageVector = if (liked) SimpIcons.Favorite else SimpIcons.FavoriteBorder,
                            contentDescription = stringResource(Res.string.like),
                        )
                    }
                    Spacer(Modifier.width(3.dp))
                    FilledIconButton(
                        onClick = { actions.onUIEvent(UIEvent.PlayPause) },
                        enabled = !loading,
                        modifier = Modifier.size(width = 56.dp, height = 48.dp),
                        shape = RoundedCornerShape(6.dp, playCorner, playCorner, 6.dp),
                    ) {
                        if (loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = colors.onSurfaceVariant,
                            )
                        } else {
                            Icon(
                                imageVector = if (playing) SimpIcons.Pause else SimpIcons.PlayArrow,
                                contentDescription = stringResource(if (playing) Res.string.player_pause else Res.string.player_play),
                                modifier = Modifier.size(26.dp),
                            )
                        }
                    }
                }
                LinearWavyProgressIndicator(
                    progress = {
                        val timeline = state.timelineState
                        if (timeline.total > 0) (timeline.current.toFloat() / timeline.total).coerceIn(0f, 1f) else 0f
                    },
                    amplitude = { wave },
                    color = colors.primary,
                    trackColor = colors.outlineVariant,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                )
            }
        }
    }
}
