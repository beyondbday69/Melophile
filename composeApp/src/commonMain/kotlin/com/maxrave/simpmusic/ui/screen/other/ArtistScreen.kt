package com.maxrave.simpmusic.ui.screen.other

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.kyant.backdrop.highlight.Highlight
import com.maxrave.common.Config
import com.maxrave.domain.data.model.browse.album.Track
import com.maxrave.domain.data.model.home.Content
import com.maxrave.domain.data.model.searchResult.songs.Artist
import com.maxrave.domain.data.player.GenericCastState
import com.maxrave.domain.mediaservice.handler.PlaylistType
import com.maxrave.domain.mediaservice.handler.QueueData
import com.maxrave.domain.utils.toSongEntity
import com.maxrave.simpmusic.expect.shareUrl
import com.maxrave.simpmusic.expect.ui.MediaPlayerView
import com.maxrave.simpmusic.ui.component.CastSlot
import com.maxrave.simpmusic.expect.ui.layerBackdrop
import com.maxrave.simpmusic.expect.ui.rememberBackdrop
import com.maxrave.simpmusic.expect.ui.toImageBitmap
import com.maxrave.simpmusic.extension.artworkScrimBrush
import com.maxrave.simpmusic.extension.getColorFromPalette
import com.maxrave.simpmusic.extension.getScreenSizeInfo
import com.maxrave.simpmusic.extension.getStringBlocking
import com.maxrave.simpmusic.extension.hexToColorOrNull
import com.maxrave.simpmusic.extension.rgbFactor
import com.maxrave.simpmusic.extension.toImmersiveBackground
import com.maxrave.simpmusic.extension.toSquareThumbnailUrl
import com.maxrave.simpmusic.ui.component.AddToPlaylistModalBottomSheet
import com.maxrave.simpmusic.ui.component.CenterLoadingBox
import com.maxrave.simpmusic.ui.component.rememberHolderPainter
import com.maxrave.simpmusic.ui.component.DescriptionView
import com.maxrave.simpmusic.ui.component.EndOfPage
import com.maxrave.simpmusic.ui.component.HomeItemArtist
import com.maxrave.simpmusic.ui.component.HomeItemContentPlaylist
import com.maxrave.simpmusic.ui.component.HomeItemVideo
import com.maxrave.simpmusic.ui.component.LiquidGlassIconButton
import com.maxrave.simpmusic.ui.component.NowPlayingBottomSheet
import com.maxrave.simpmusic.ui.component.SongFullWidthItems
import com.maxrave.simpmusic.ui.component.liquidGlass
import com.maxrave.simpmusic.ui.component.selection.SelectedSongsBottomSheet
import com.maxrave.simpmusic.ui.component.selection.SongSelectionState
import com.maxrave.simpmusic.ui.component.selection.SongSelectionTopAppBar
import com.maxrave.simpmusic.ui.component.selection.rememberSongSelectionState
import com.maxrave.simpmusic.ui.component.expressive.isReducedMotionEnabled
import com.maxrave.simpmusic.ui.component.expressive.rememberGoogleSansFlexDisplayFamily
import com.maxrave.simpmusic.ui.icon.ArrowBack
import com.maxrave.simpmusic.ui.icon.Check
import com.maxrave.simpmusic.ui.icon.IosShare
import com.maxrave.simpmusic.ui.icon.Movie
import com.maxrave.simpmusic.ui.icon.MovieOff
import com.maxrave.simpmusic.ui.icon.PersonAdd
import com.maxrave.simpmusic.ui.icon.Sensors
import com.maxrave.simpmusic.ui.icon.Shuffle
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.navigation.destination.library.LibraryDynamicPlaylistDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.AlbumDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.ArtistDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.MoreAlbumsDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.PlaylistDestination
import com.maxrave.simpmusic.ui.screen.library.LibraryDynamicPlaylistType
import com.maxrave.simpmusic.ui.theme.typo
import com.maxrave.simpmusic.viewModel.ArtistScreenState
import com.maxrave.simpmusic.viewModel.ArtistViewModel
import com.maxrave.simpmusic.viewModel.SharedViewModel
import com.maxrave.simpmusic.viewModel.SongSelectionViewModel
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.albums
import simpmusic.composeapp.generated.resources.baseline_favorite_24
import simpmusic.composeapp.generated.resources.description
import simpmusic.composeapp.generated.resources.error
import simpmusic.composeapp.generated.resources.featured_inArtist
import simpmusic.composeapp.generated.resources.follow
import simpmusic.composeapp.generated.resources.followed
import simpmusic.composeapp.generated.resources.hide
import simpmusic.composeapp.generated.resources.liked_songs
import simpmusic.composeapp.generated.resources.liked_songs_by
import simpmusic.composeapp.generated.resources.liked_songs_count
import simpmusic.composeapp.generated.resources.more
import simpmusic.composeapp.generated.resources.no_description
import simpmusic.composeapp.generated.resources.popular
import simpmusic.composeapp.generated.resources.radio
import simpmusic.composeapp.generated.resources.related_artists
import simpmusic.composeapp.generated.resources.share
import simpmusic.composeapp.generated.resources.show
import simpmusic.composeapp.generated.resources.shuffle
import simpmusic.composeapp.generated.resources.singles
import simpmusic.composeapp.generated.resources.unknown
import simpmusic.composeapp.generated.resources.videos

@Composable
@ExperimentalMaterial3Api
fun ArtistScreen(
    channelId: String,
    viewModel: ArtistViewModel = koinViewModel(),
    sharedViewModel: SharedViewModel = koinInject(),
    navController: NavController,
) {
    val artistScreenState by viewModel.artistScreenState.collectAsStateWithLifecycle()
    val isFollowed by viewModel.followed.collectAsStateWithLifecycle()
    val canvasUrl by viewModel.canvasUrl.collectAsStateWithLifecycle()
    // Header shows the canvas video by default; the top-right toggle swaps it for the artist's
    // picture. Keyed on the canvas so a different artist's canvas starts as video again.
    var showCanvasVideo by rememberSaveable(canvasUrl?.first) { mutableStateOf(true) }
    val headerCanvas = canvasUrl?.takeIf { showCanvasVideo }
    val shareTitle = stringResource(Res.string.share)
    val artistLogo by viewModel.artistLogo.collectAsStateWithLifecycle()

    val playingTrack by remember {
        sharedViewModel.nowPlayingState.map { it?.track?.videoId }
    }.collectAsStateWithLifecycle(null)

    // Choosing song to show Bottom sheet
    var choosingTrack by remember {
        mutableStateOf<Track?>(null)
    }
    var showBottomSheet by remember {
        mutableStateOf(false)
    }

    val selectionState = rememberSongSelectionState()
    val selectionViewModel: SongSelectionViewModel = koinViewModel()
    var showSelectionSheet by rememberSaveable { mutableStateOf(false) }
    var showSelectionAddToPlaylist by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(channelId) {
        if (channelId != artistScreenState.data.channelId) {
            viewModel.browseArtist(channelId)
        }
    }

    // Keep the artwork immersive without making a tablet-width image a full-screen wall.
    // This is a minimum rather than a fixed height, so long names and large text can grow.
    val screenInfo = getScreenSizeInfo()
    val isPortrait = screenInfo.wDP < screenInfo.hDP
    val heroHeight =
        if (isPortrait) {
            (screenInfo.wDP * 1.05f).coerceIn(320f, 460f).dp
        } else {
            (screenInfo.hDP * 0.60f).coerceIn(220f, 360f).dp
        }
    val displayFamily = rememberGoogleSansFlexDisplayFamily(opticalSize = 144f)
    val reducedMotion = isReducedMotionEnabled()

    // Decode the artwork for the immersive page palette, even when a canvas is playing.
    val paletteState = com.kmpalette.rememberPaletteState()
    var bitmap by remember { mutableStateOf<ImageBitmap?>(null) }
    var paletteGeneratedFor by remember { mutableStateOf<String?>(null) }
    val currentImageUrl = (artistScreenState as? ArtistScreenState.Success)?.data?.imageUrl

    LaunchedEffect(bitmap) {
        val bm = bitmap
        if (bm != null && currentImageUrl != null && paletteGeneratedFor != currentImageUrl) {
            paletteState.generate(bm)
            paletteGeneratedFor = currentImageUrl
        }
    }

    // Apple Music-style page background from the artwork's dominant tone (see UIExt.toImmersiveBackground).
    val mutedPaletteBg = paletteState.palette.toImmersiveBackground()
    // Description tint remains in the same artwork-derived palette.
    val sectionTint = paletteState.palette.getColorFromPalette()

    // Accent color for the action buttons, sourced from the artist name-logo image's dominant
    // color (hidden catalog). Falls back to the theme's primary when no logo exists — a real
    // tonal colour rather than flat white, so the row still reads on light artwork.
    val logoAccent = artistLogo?.bgColorHex?.hexToColorOrNull()
    val themePrimary = MaterialTheme.colorScheme.primary
    val accentSeed = logoAccent ?: themePrimary
    // Glide between accents when the artist changes rather than snapping: the logo colour
    // arrives after the screen has already opened, and a hard swap reads as a flicker.
    val artistAccent by animateColorAsState(
        targetValue = accentSeed,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 600, easing = FastOutSlowInEasing),
        label = "artistAccent",
    )
    // Cast session state, so the row's Cast slot tints to signal an active route.
    val castState by sharedViewModel.castState.collectAsStateWithLifecycle()
    val lazyState = rememberLazyListState()
    val shouldHideTopBar by remember {
        derivedStateOf { lazyState.firstVisibleItemIndex > 0 }
    }

    Crossfade(artistScreenState) { state ->
        when (state) {
            is ArtistScreenState.Loading -> {
                Box(Modifier.fillMaxSize()) {
                    CenterLoadingBox(
                        Modifier
                            .align(Alignment.Center),
                    )
                }
            }

            is ArtistScreenState.Success -> {
                Box(Modifier.fillMaxSize()) {
                    LazyColumn(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                 .background(mutedPaletteBg),
                        state = lazyState,
                    ) {
                        item(key = "artist_header", contentType = "header") {
                            Column {
                                // Edge-to-edge artwork (canvas plays on top of it when available).
                                // Glass back button MUST be a sibling of the backdrop source
                                // (not a child) to avoid render feedback loop / RuntimeShader crash.
                                val artworkBackdrop = rememberBackdrop(Color.Black)
                                // Portrait uses the square source; wide windows retain the banner.
                                val headerImageUrl =
                                    state.data.imageUrl?.let {
                                        if (isPortrait) it.toSquareThumbnailUrl() else it
                                    }
                                Box(
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = heroHeight),
                                ) {
                                    // Only media and scrims feed the backdrop; controls stay siblings.
                                    // matchParentSize lets the identity determine height at large font scales.
                                    Box(modifier = Modifier.matchParentSize().clipToBounds().layerBackdrop(artworkBackdrop)) {
                                        // Media layer (artwork + canvas).
                                        Box(modifier = Modifier.fillMaxSize()) {
                                            AsyncImage(
                                                model =
                                                    ImageRequest
                                                        .Builder(LocalPlatformContext.current)
                                                        .data(headerImageUrl)
                                                        .diskCachePolicy(CachePolicy.ENABLED)
                                                        .memoryCachePolicy(CachePolicy.ENABLED)
                                                        .diskCacheKey(headerImageUrl)
                                                        .memoryCacheKey(headerImageUrl)
                                                        .crossfade(false)
                                                        .build(),
                                                placeholder = rememberHolderPainter(),
                                                error = rememberHolderPainter(),
                                                contentDescription = null,
                                                // Cover the adaptive header without stretching the media.
                                                contentScale = ContentScale.Crop,
                                                // Always decoded so the page background color can be extracted
                                                // from the artwork palette, even when a canvas is playing.
                                                onSuccess = {
                                                    bitmap = it.result.image.toImageBitmap()
                                                },
                                                // Hidden (but still decoded above) while a canvas is present —
                                                // the canvas is shown instead. No canvas -> artwork is shown.
                                                modifier =
                                                    Modifier
                                                        .fillMaxSize()
                                                        .alpha(if (headerCanvas != null) 0f else 1f),
                                            )
                                            // Canvas (Spotify) plays AS the background when present;
                                            // otherwise the static artwork above is the fallback.
                                            headerCanvas?.let { canvas ->
                                                // Canvas is a tall/portrait video. cropToBounds center
                                                // scale-to-covers it into the header frame (ContentScale.Crop):
                                                // true video aspect ratio, no stretch, overflow clipped.
                                                MediaPlayerView(
                                                    url = canvas.first,
                                                    modifier = Modifier.fillMaxSize(),
                                                    cropToBounds = true,
                                                )
                                            }
                                        } // end media layer
                                        // 5% black over the artwork/canvas, under the scrim, so
                                        // a bright photo sits back a little behind the title.
                                        Box(
                                            modifier =
                                                Modifier
                                                    .fillMaxSize()
                                                    .background(Color.Black.copy(alpha = 0.05f)),
                                        )
                                         // Blend the artwork into the page; identity contrast is protected separately.
                                        Box(
                                            modifier =
                                                Modifier
                                                    .fillMaxWidth()
                                                    .fillMaxHeight(0.70f)
                                                    .align(Alignment.BottomCenter)
                                                    .background(artworkScrimBrush(mutedPaletteBg)),
                                        )
                                    }
                                    Column(
                                        modifier =
                                            Modifier
                                                .align(Alignment.BottomStart)
                                                 .fillMaxWidth()
                                                 .windowInsetsPadding(WindowInsets.statusBars)
                                                 .padding(top = 88.dp)
                                                 .drawWithCache {
                                                     // Fixed 24dp fades stay in the padding, so every title line
                                                     // and metadata row has a dark floor as the identity grows.
                                                     val fadeFraction = (24.dp.toPx() / size.height).coerceIn(0f, 0.5f)
                                                     val identityScrim =
                                                         Brush.verticalGradient(
                                                             0f to Color.Transparent,
                                                             fadeFraction to Color.Black.copy(alpha = 0.72f),
                                                             (1f - fadeFraction) to Color.Black.copy(alpha = 0.72f),
                                                             1f to mutedPaletteBg,
                                                             endY = size.height,
                                                         )
                                                     onDrawBehind { drawRect(identityScrim) }
                                                 }
                                                 .padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 24.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        val logo = artistLogo
                                        if (logo != null) {
                                            AsyncImage(
                                                model = logo.logoUrl,
                                                contentDescription = state.data.title,
                                                contentScale = ContentScale.Fit,
                                                alignment = Alignment.CenterStart,
                                                modifier =
                                                    Modifier
                                                        .fillMaxWidth(0.8f)
                                                        .heightIn(max = 96.dp)
                                                        .semantics { heading() },
                                            )
                                        } else {
                                            Text(
                                                text = state.data.title ?: stringResource(Res.string.unknown),
                                                style =
                                                    MaterialTheme.typography.displaySmall.copy(
                                                        fontFamily = displayFamily,
                                                        fontWeight = FontWeight.Black,
                                                    ),
                                                color = Color.White,
                                                modifier = Modifier.semantics { heading() },
                                            )
                                        }
                                        val meta =
                                            listOfNotNull(
                                                state.data.subscribers?.takeIf { it.isNotBlank() },
                                                state.data.playCount?.takeIf { it.isNotBlank() },
                                            ).joinToString(" · ")
                                        if (meta.isNotBlank()) {
                                            Text(
                                                text = meta,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = Color.White.copy(alpha = 0.80f),
                                            )
                                        }
                                    }
                                    // Back button — liquid glass, sibling of the backdrop source.
                                    LiquidGlassIconButton(
                                        backdrop = artworkBackdrop,
                                        imageVector = SimpIcons.ArrowBack,
                                        shape = RoundedCornerShape(24.dp),
                                        // Matching the other three headers: the pill-style directional rim, thickened
                                        // from the 0.5.dp default so it stays visible around a 48dp circle.
                                        highlight = Highlight(width = 1.dp),
                                        modifier =
                                            Modifier
                                                .align(Alignment.TopStart)
                                                .padding(12.dp)
                                                .windowInsetsPadding(WindowInsets.statusBars)
                                                .size(48.dp)
                                                .semantics { contentDescription = "Back" },
                                    ) {
                                        navController.navigateUp()
                                    }
                                    // Top-right pill mirroring the back button, shaped like the
                                    // Playlist header's: [canvas ⇄ picture] when a canvas exists, then
                                    // share. A sibling of the backdrop source, like the back button.
                                    Row(
                                        modifier =
                                            Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(12.dp)
                                                .windowInsetsPadding(WindowInsets.statusBars)
                                                .height(48.dp)
                                                .liquidGlass(artworkBackdrop, RoundedCornerShape(24.dp)),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        if (canvasUrl != null) {
                                            IconButton(onClick = { showCanvasVideo = !showCanvasVideo }) {
                                                Icon(
                                                    imageVector = if (showCanvasVideo) SimpIcons.MovieOff else SimpIcons.Movie,
                                                    contentDescription =
                                                        "${stringResource(if (showCanvasVideo) Res.string.hide else Res.string.show)} ${stringResource(Res.string.videos)}",
                                                    tint = Color.White,
                                                )
                                            }
                                        }
                                        IconButton(
                                            onClick = { shareUrl(shareTitle, "https://music.youtube.com/channel/$channelId") },
                                        ) {
                                            Icon(SimpIcons.IosShare, contentDescription = shareTitle, tint = Color.White)
                                        }
                                    }
                                }

                                ArtistActionRow(
                                    state = state,
                                    artistAccent = artistAccent,
                                    isFollowed = isFollowed,
                                    castState = castState,
                                    viewModel = viewModel,
                                )
                            }
                        }
                        item(key = "artist_sections", contentType = "sections") {
                            ArtistSections(
                                channelId = channelId,
                                state = state,
                                selectionState = selectionState,
                                playingTrack = playingTrack,
                                descriptionTint = sectionTint,
                                navController = navController,
                                viewModel = viewModel,
                                sharedViewModel = sharedViewModel,
                                onTrackMore = { track ->
                                    choosingTrack = track
                                    showBottomSheet = true
                                },
                            )
                        }
                    }

                    // A compact, readable identity replaces the hero after it scrolls away.
                    AnimatedVisibility(
                        visible = shouldHideTopBar && !selectionState.isActive,
                        enter = fadeIn() + slideInVertically(),
                        exit = fadeOut() + slideOutVertically(),
                    ) {
                        TopAppBar(
                            title = {
                                Text(
                                    text = state.data.title ?: "",
                                    style = typo().titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            navigationIcon = {
                                Box(Modifier.padding(horizontal = 5.dp)) {
                                    IconButton(onClick = { navController.navigateUp() }) {
                                        Icon(
                                            imageVector = SimpIcons.ArrowBack,
                                            contentDescription = "Back",
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                            },
                            colors =
                                TopAppBarDefaults.topAppBarColors(
                                    containerColor = Color.Transparent,
                                ),
                            modifier =
                                Modifier.background(mutedPaletteBg),
                        )
                    }
                }

                AnimatedVisibility(
                    visible = selectionState.isActive,
                    enter = fadeIn() + slideInVertically(),
                    exit = fadeOut() + slideOutVertically(),
                ) {
                    SongSelectionTopAppBar(
                        state = selectionState,
                        onSelectAll = {
                            selectionState.toggleSelectAll(
                                (artistScreenState as? ArtistScreenState.Success)
                                    ?.data
                                    ?.popularSongs
                                    ?.map { it.videoId }
                                    ?: emptyList(),
                            )
                        },
                        onOpenActions = { showSelectionSheet = true },
                        containerColor = Color.Black,
                    )
                }
                if (showSelectionSheet) {
                    val selectedIds = selectionState.selected.toList()
                    SelectedSongsBottomSheet(
                        count = selectedIds.size,
                        onDismiss = { showSelectionSheet = false },
                        onPlayNext = {
                            selectionViewModel.playNext(selectedIds)
                            selectionState.exit()
                        },
                        onAddToQueue = {
                            selectionViewModel.addToQueue(selectedIds)
                            selectionState.exit()
                        },
                        onAddToPlaylist = { showSelectionAddToPlaylist = true },
                        onDownload = {
                            selectionViewModel.download(selectedIds)
                            selectionState.exit()
                        },
                        onAddToFavorite = {
                            selectionViewModel.addToFavorite(selectedIds)
                            selectionState.exit()
                        },
                    )
                }
                if (showSelectionAddToPlaylist) {
                    val selectedIds = selectionState.selected.toList()
                    val localPlaylists by selectionViewModel.listLocalPlaylist.collectAsStateWithLifecycle()
                    AddToPlaylistModalBottomSheet(
                        isBottomSheetVisible = true,
                        listLocalPlaylist = localPlaylists,
                        listYouTubePlaylist = emptyList(),
                        onDismiss = { showSelectionAddToPlaylist = false },
                        onClick = { playlist ->
                            selectionViewModel.addToPlaylist(playlist.id, selectedIds)
                            selectionState.exit()
                        },
                        onYTPlaylistClick = {},
                    )
                }
                if (showBottomSheet && choosingTrack != null) {
                    NowPlayingBottomSheet(
                        onDismiss = {
                            showBottomSheet = false
                            choosingTrack = null
                        },
                        navController = navController,
                        song = choosingTrack?.toSongEntity(),
                    )
                }
            }

            is ArtistScreenState.Error -> {
                viewModel.makeToast(state.message ?: stringResource(Res.string.error))
                navController.navigateUp()
            }
        }
    }
}

/** Primary listening actions reflow before secondary controls; Cast keeps its native tap owner. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ArtistActionRow(
    state: ArtistScreenState.Success,
    artistAccent: Color,
    isFollowed: Boolean,
    castState: GenericCastState,
    viewModel: ArtistViewModel,
    modifier: Modifier = Modifier,
) {
    val compactActions = getScreenSizeInfo().wDP < 360f || LocalDensity.current.fontScale >= 1.3f
    val actionColor = artistAccent.copy(alpha = 1f)
    // Pick a contrasting foreground even when a catalog logo supplies a very dark accent.
    val onActionColor = if (actionColor.luminance() > 0.179f) Color.Black else Color.White
    val actionShape = RoundedCornerShape(20.dp)
    val secondaryColor = Color.White.copy(alpha = 0.08f)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            maxItemsInEachRow = if (compactActions) 1 else 2,
        ) {
            Button(
                onClick = {
                    val param = state.data.shuffleParam
                    if (param != null) {
                        viewModel.onShuffleClick(param)
                    } else {
                        viewModel.makeToast(runBlocking { getString(Res.string.error) })
                    }
                },
                modifier = Modifier.weight(1f).heightIn(min = 56.dp),
                shape = actionShape,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = actionColor, contentColor = onActionColor),
            ) {
                Icon(
                    imageVector = SimpIcons.Shuffle,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(Res.string.shuffle),
                    style = MaterialTheme.typography.titleSmall,
                    color = onActionColor,
                    textAlign = TextAlign.Center,
                )
            }
            OutlinedButton(
                onClick = {
                    state.data.channelId?.let { chId ->
                        viewModel.updateFollowed(
                            if (isFollowed) 0 else 1,
                            chId,
                        )
                    }
                },
                modifier = Modifier.weight(1f).heightIn(min = 56.dp),
                shape = actionShape,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = if (isFollowed) 0.5f else 0.3f)),
                colors =
                    ButtonDefaults.outlinedButtonColors(
                        containerColor = if (isFollowed) secondaryColor else Color.Transparent,
                        contentColor = Color.White,
                    ),
            ) {
                Icon(
                    imageVector = if (isFollowed) SimpIcons.Check else SimpIcons.PersonAdd,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(if (isFollowed) Res.string.followed else Res.string.follow),
                    style = MaterialTheme.typography.titleSmall,
                    textAlign = TextAlign.Center,
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Button(
                onClick = {
                    val param = state.data.radioParam
                    if (param != null) {
                        viewModel.onRadioClick(param)
                    } else {
                        viewModel.makeToast(runBlocking { getString(Res.string.error) })
                    }
                },
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = secondaryColor, contentColor = Color.White),
            ) {
                Icon(SimpIcons.Sensors, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(text = stringResource(Res.string.radio), style = MaterialTheme.typography.labelLarge)
            }
            CastSlot(
                tint = if (castState.isRemote) onActionColor else Color.White,
                shape = RoundedCornerShape(16.dp),
                color = if (castState.isRemote) actionColor else secondaryColor,
                // CastSlot's iconSize is the native button's touch size as well as its glyph.
                iconSize = 48.dp,
                modifier = Modifier.size(48.dp),
            )
        }
    }
}

/** One heading rhythm for songs, releases, and artist context. */
@Composable
private fun ArtistSectionHeading(
    title: String,
    onMoreClick: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier.padding(start = 24.dp, end = 16.dp, top = 24.dp, bottom = 8.dp).heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.weight(1f).semantics { heading() },
        )
        if (onMoreClick != null) {
            TextButton(
                onClick = onMoreClick,
                colors = ButtonDefaults.textButtonColors(contentColor = Color.White.copy(alpha = 0.80f)),
            ) {
                Text(text = stringResource(Res.string.more), style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

/** Artist catalog and context; playback, queue, selection, and routes remain unchanged. */
@Composable
private fun ArtistSections(
    channelId: String,
    state: ArtistScreenState.Success,
    selectionState: SongSelectionState,
    playingTrack: String?,
    descriptionTint: Color,
    navController: NavController,
    viewModel: ArtistViewModel,
    sharedViewModel: SharedViewModel,
    onTrackMore: (Track) -> Unit,
) {
    val likedSongCount by viewModel.likedSongCount.collectAsStateWithLifecycle()
    Column {
        // Liked songs by this artist (issue #2524), shaped like Spotify's section: a heading, then
        // the artist's picture wearing the liked heart beside the count. Shown only once at least
        // one song is liked; opens the full list with the route's channelId, the id it was counted by.
        androidx.compose.animation.AnimatedVisibility(likedSongCount > 0) {
            LikedSongsSection(
                imageUrl = state.data.imageUrl?.toSquareThumbnailUrl(),
                count = likedSongCount,
                artistName = state.data.title.orEmpty(),
                onClick = {
                    navController.navigate(
                        LibraryDynamicPlaylistDestination(
                            type = LibraryDynamicPlaylistType.ArtistLiked(channelId).toStringParams(),
                        ),
                    )
                },
            )
        }

        // Popular Songs
        AnimatedVisibility(state.data.popularSongs.isNotEmpty()) {
            Column {
                ArtistSectionHeading(
                    title = stringResource(Res.string.popular),
                    onMoreClick = {
                        val id = state.data.listSongParam
                        if (id != null) {
                            navController.navigate(PlaylistDestination(id))
                        } else {
                            viewModel.makeToast(runBlocking { getString(Res.string.error) })
                        }
                    },
                )
                state.data.popularSongs.forEach { song ->
                    SongFullWidthItems(
                        forceDark = true,
                        track = song,
                        isPlaying = song.videoId == playingTrack,
                        modifier = Modifier.fillMaxWidth(),
                        onMoreClickListener = {
                            onTrackMore(song)
                        },
                        onClickListener = {
                            val firstQueue: Track = song
                            viewModel.setQueueData(
                                QueueData.Data(
                                    listTracks = arrayListOf(firstQueue),
                                    firstPlayedTrack = firstQueue,
                                    playlistId = "RDAMVM${song.videoId}",
                                    playlistName = "\"${state.data.title ?: ""}\" ${getStringBlocking(Res.string.popular)}",
                                    playlistType = PlaylistType.RADIO,
                                    continuation = null,
                                ),
                            )
                            viewModel.loadMediaItem(
                                firstQueue,
                                type = Config.SONG_CLICK,
                            )
                        },
                        onAddToQueue = {
                            sharedViewModel.addListToQueue(
                                arrayListOf(song),
                            )
                        },
                        selectionMode = selectionState.isActive,
                        isSelected = selectionState.isSelected(song.videoId),
                        onLongClick = { selectionState.start(it) },
                        onSelectToggle = { selectionState.toggle(it) },
                    )
                }
            }
        }

        // Singles
        AnimatedVisibility(
            state.data.singles != null &&
                state.data.singles!!
                    .results
                    .isNotEmpty(),
        ) {
            Column {
                ArtistSectionHeading(
                    title = stringResource(Res.string.singles),
                    onMoreClick = {
                        if (state.data.channelId != null) {
                            val id = "MPAD${state.data.channelId}"
                            navController.navigate(
                                MoreAlbumsDestination(
                                    id = id,
                                    type = MoreAlbumsDestination.SINGLE_TYPE,
                                ),
                            )
                        } else {
                            viewModel.makeToast(getStringBlocking(Res.string.error))
                        }
                    },
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    items(state.data.singles?.results ?: emptyList(), key = { it.browseId }) { single ->
                        HomeItemContentPlaylist(
                            forceDark = true,
                            onClick = {
                                navController.navigate(
                                    AlbumDestination(
                                        single.browseId,
                                    ),
                                )
                            },
                            data = single,
                            thumbSize = 200.dp,
                        )
                    }
                }
            }
        }

        // Albums
        AnimatedVisibility(
            state.data.albums != null &&
                state.data.albums!!
                    .results
                    .isNotEmpty(),
        ) {
            Column {
                ArtistSectionHeading(
                    title = stringResource(Res.string.albums),
                    onMoreClick = {
                        if (state.data.channelId != null) {
                            val id = "MPAD${state.data.channelId}"
                            navController.navigate(
                                MoreAlbumsDestination(
                                    id = id,
                                    type = MoreAlbumsDestination.ALBUM_TYPE,
                                ),
                            )
                        } else {
                            viewModel.makeToast(getStringBlocking(Res.string.error))
                        }
                    },
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    items(state.data.albums?.results ?: emptyList(), key = { it.browseId }) { album ->
                        HomeItemContentPlaylist(
                            forceDark = true,
                            onClick = {
                                navController.navigate(
                                    AlbumDestination(
                                        browseId = album.browseId,
                                    ),
                                )
                            },
                            data = album,
                            thumbSize = 200.dp,
                        )
                    }
                }
            }
        }

        // Videos
        AnimatedVisibility(
            state.data.video != null &&
                state.data.video!!
                    .video
                    .isNotEmpty(),
        ) {
            Column {
                ArtistSectionHeading(
                    title = stringResource(Res.string.videos),
                    onMoreClick = {
                        val videoListParam = state.data.video?.videoListParam
                        if (videoListParam != null) {
                            navController.navigate(
                                PlaylistDestination(
                                    videoListParam,
                                ),
                            )
                        } else {
                            viewModel.makeToast(getStringBlocking(Res.string.error))
                        }
                    },
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    items(state.data.video?.video ?: emptyList(), key = { it.videoId }) { video ->
                        HomeItemVideo(
                            forceDark = true,
                            onClick = {
                                val firstQueue: Track = video
                                viewModel.setQueueData(
                                    QueueData.Data(
                                        listTracks = arrayListOf(firstQueue),
                                        firstPlayedTrack = firstQueue,
                                        playlistId = "RDAMVM${video.videoId}",
                                        playlistName = (state.data.title ?: "") + getStringBlocking(Res.string.videos),
                                        playlistType = PlaylistType.RADIO,
                                        continuation = null,
                                    ),
                                )
                                viewModel.loadMediaItem(
                                    firstQueue,
                                    type = Config.VIDEO_CLICK,
                                )
                            },
                            onLongClick = {
                                onTrackMore(video)
                            },
                            data =
                                Content(
                                    album = null,
                                    artists = video.artists,
                                    description = null,
                                    isExplicit = video.isExplicit,
                                    playlistId = null,
                                    browseId = null,
                                    thumbnails = video.thumbnails ?: emptyList(),
                                    title = video.title,
                                    videoId = video.videoId,
                                    views = video.views,
                                ),
                        )
                    }
                }
            }
        }

        // Feature on
        AnimatedVisibility(state.data.featuredOn.isNotEmpty()) {
            Column {
                ArtistSectionHeading(title = stringResource(Res.string.featured_inArtist))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    items(state.data.featuredOn, key = { it.id }) { feature ->
                        HomeItemContentPlaylist(
                            forceDark = true,
                            onClick = {
                                navController.navigate(
                                    PlaylistDestination(
                                        feature.id,
                                    ),
                                )
                            },
                            data = feature,
                            thumbSize = 200.dp,
                        )
                    }
                }
            }
        }

        // Related
        AnimatedVisibility(
            state.data.related != null &&
                state.data.related!!
                    .results
                    .isNotEmpty(),
        ) {
            Column {
                ArtistSectionHeading(title = stringResource(Res.string.related_artists))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    items(state.data.related?.results ?: emptyList(), key = { it.browseId }) { related ->
                        HomeItemArtist(
                            forceDark = true,
                            onClick = {
                                navController.navigate(
                                    ArtistDestination(
                                        channelId = related.browseId,
                                    ),
                                )
                            },
                            data =
                                Content(
                                    album = null,
                                    artists =
                                        listOf(
                                            Artist(
                                                id = related.browseId,
                                                name = related.title,
                                            ),
                                        ),
                                    description = related.subscribers,
                                    isExplicit = null,
                                    playlistId = null,
                                    browseId = related.browseId,
                                    thumbnails = related.thumbnails,
                                    title = related.title,
                                    videoId = null,
                                    views = null,
                                    durationSeconds = null,
                                    radio = null,
                                ),
                        )
                    }
                }
            }
        }
        ArtistSectionHeading(title = stringResource(Res.string.description))
        val urlHandler = LocalUriHandler.current
        Card(
            modifier = Modifier.padding(horizontal = 24.dp),
            shape = RoundedCornerShape(20.dp),
            colors =
                CardDefaults.elevatedCardColors().copy(
                    containerColor = descriptionTint.rgbFactor(0.5f),
                ),
        ) {
            DescriptionView(
                modifier = Modifier.padding(20.dp),
                text = state.data.description ?: stringResource(Res.string.no_description),
                limitLine = 5,
                onTimeClicked = {},
                onURLClicked = { url ->
                    urlHandler.openUri(url)
                },
            )
        }
        EndOfPage()
    }
}

/**
 * "Liked songs" as a section of its own: the heading, then the artist's picture wearing the liked
 * heart beside "3 songs" / "By <artist>". The whole block opens
 * [LibraryDynamicPlaylistType.ArtistLiked]. Heading and text colours follow the sections around it,
 * which draw white on the artwork-tinted page.
 */
@Composable
private fun LikedSongsSection(
    imageUrl: String?,
    count: Int,
    artistName: String,
    onClick: () -> Unit,
) {
    Column {
        ArtistSectionHeading(title = stringResource(Res.string.liked_songs))
        Surface(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
            shape = RoundedCornerShape(20.dp),
            color = Color.White.copy(alpha = 0.08f),
            contentColor = Color.White,
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(modifier = Modifier.size(48.dp)) {
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                    )
                    Image(
                        painter = painterResource(Res.drawable.baseline_favorite_24),
                        contentDescription = null,
                        modifier =
                            Modifier
                                .align(Alignment.BottomEnd)
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(Color.Black)
                                .padding(3.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f).padding(start = 16.dp)) {
                    Text(
                        text = pluralStringResource(Res.plurals.liked_songs_count, count, count),
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 1,
                    )
                    Text(
                        text = stringResource(Res.string.liked_songs_by, artistName),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xC4FFFFFF),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
