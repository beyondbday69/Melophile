package com.maxrave.simpmusic.ui.screen.other

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.materialkolor.rememberDynamicColorScheme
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
import com.maxrave.simpmusic.expect.ui.toImageBitmap
import com.maxrave.simpmusic.extension.getColorFromPalette
import com.maxrave.simpmusic.extension.getStringBlocking
import com.maxrave.simpmusic.extension.toSquareThumbnailUrl
import com.maxrave.simpmusic.ui.component.AddToPlaylistModalBottomSheet
import com.maxrave.simpmusic.ui.component.CastSlot
import com.maxrave.simpmusic.ui.component.CenterLoadingBox
import com.maxrave.simpmusic.ui.component.DescriptionView
import com.maxrave.simpmusic.ui.component.EndOfPage
import com.maxrave.simpmusic.ui.component.HomeItemArtist
import com.maxrave.simpmusic.ui.component.HomeItemContentPlaylist
import com.maxrave.simpmusic.ui.component.HomeItemVideo
import com.maxrave.simpmusic.ui.component.NowPlayingBottomSheet
import com.maxrave.simpmusic.ui.component.SongFullWidthItems
import com.maxrave.simpmusic.ui.component.expressive.PlaylistHeaderGroupButton
import com.maxrave.simpmusic.ui.component.rememberHolderPainter
import com.maxrave.simpmusic.ui.component.selection.SelectedSongsBottomSheet
import com.maxrave.simpmusic.ui.component.selection.SongSelectionState
import com.maxrave.simpmusic.ui.component.selection.SongSelectionTopAppBar
import com.maxrave.simpmusic.ui.component.selection.rememberSongSelectionState
import com.maxrave.simpmusic.ui.icon.ArrowBackIosNew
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
import com.maxrave.simpmusic.ui.theme.ForceDarkContent
import com.maxrave.simpmusic.ui.theme.LocalArtworkSeed
import com.maxrave.simpmusic.ui.theme.artworkPaletteStyle
import com.maxrave.simpmusic.ui.theme.typo
import com.maxrave.simpmusic.viewModel.ArtistScreenState
import com.maxrave.simpmusic.viewModel.ArtistViewModel
import com.maxrave.simpmusic.viewModel.SharedViewModel
import com.maxrave.simpmusic.viewModel.SongSelectionViewModel
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.albums
import simpmusic.composeapp.generated.resources.artist_back
import simpmusic.composeapp.generated.resources.baseline_favorite_24
import simpmusic.composeapp.generated.resources.description
import simpmusic.composeapp.generated.resources.error
import simpmusic.composeapp.generated.resources.featured_inArtist
import simpmusic.composeapp.generated.resources.follow
import simpmusic.composeapp.generated.resources.followed
import simpmusic.composeapp.generated.resources.liked_songs
import simpmusic.composeapp.generated.resources.liked_songs_by
import simpmusic.composeapp.generated.resources.liked_songs_count
import simpmusic.composeapp.generated.resources.more
import simpmusic.composeapp.generated.resources.no_description
import simpmusic.composeapp.generated.resources.popular
import simpmusic.composeapp.generated.resources.radio
import simpmusic.composeapp.generated.resources.related_artists
import simpmusic.composeapp.generated.resources.retry
import simpmusic.composeapp.generated.resources.share
import simpmusic.composeapp.generated.resources.show_artist_photo
import simpmusic.composeapp.generated.resources.show_artist_video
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

    val currentImageUrl = (artistScreenState as? ArtistScreenState.Success)?.data?.imageUrl?.toSquareThumbnailUrl()
    val paletteState = com.kmpalette.rememberPaletteState()
    var bitmap by remember(currentImageUrl) { mutableStateOf<ImageBitmap?>(null) }
    var artworkSeed by remember(currentImageUrl) { mutableStateOf<Color?>(null) }
    LaunchedEffect(bitmap) {
        bitmap?.let {
            paletteState.generate(it)
            artworkSeed = paletteState.palette.getColorFromPalette().takeUnless { color -> color == Color.Black }
        }
    }
    val seed = LocalArtworkSeed.current ?: artworkSeed ?: MaterialTheme.colorScheme.primary
    val artistColors = rememberDynamicColorScheme(
        seedColor = seed,
        isDark = true,
        isAmoled = false,
        style = artworkPaletteStyle(seed),
    )

    // Cast session state, so the row's Cast slot tints to signal an active route.
    val castState by sharedViewModel.castState.collectAsStateWithLifecycle()
    val lazyState = rememberLazyListState()
    val collapseOffset = with(LocalDensity.current) { 88.dp.roundToPx() }
    val showTopBar by remember(lazyState, collapseOffset) {
        derivedStateOf { lazyState.firstVisibleItemIndex > 0 || lazyState.firstVisibleItemScrollOffset >= collapseOffset }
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
                ForceDarkContent(darkScheme = artistColors) {
                    Box(Modifier.fillMaxSize().background(artistColors.surface)) {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            state = lazyState,
                        ) {
                            item(contentType = "header") {
                                ArtistHero(
                                    imageUrl = currentImageUrl,
                                    logoUrl = artistLogo?.logoUrl,
                                    title = state.data.title ?: stringResource(Res.string.unknown),
                                    metadata = listOfNotNull(state.data.subscribers, state.data.playCount)
                                        .filter { it.isNotBlank() }.joinToString(" · "),
                                    onImage = { bitmap = it },
                                    onBack = { navController.navigateUp() },
                                    onShare = { shareUrl(shareTitle, "https://music.youtube.com/channel/$channelId") },
                                    hasCanvas = canvasUrl != null,
                                    showingCanvas = headerCanvas != null,
                                    toggleCanvas = { showCanvasVideo = !showCanvasVideo },
                                    video = {
                                        headerCanvas?.let { canvas ->
                                            MediaPlayerView(
                                                url = canvas.first,
                                                modifier = Modifier.fillMaxSize(),
                                                cropToBounds = true,
                                            )
                                        }
                                    },
                                    actions = { ArtistActionRow(state, isFollowed, castState, viewModel) },
                                )
                            }
                            item(contentType = "sections") {
                                ArtistSections(
                                    channelId = channelId,
                                    state = state,
                                    selectionState = selectionState,
                                    playingTrack = playingTrack,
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

                        AnimatedVisibility(
                            visible = showTopBar && !selectionState.isActive,
                            enter = fadeIn() + slideInVertically(),
                            exit = fadeOut() + slideOutVertically(),
                        ) {
                            TopAppBar(
                                title = {
                                    Text(
                                        text = state.data.title.orEmpty(),
                                        style = typo().titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                navigationIcon = {
                                    IconButton(onClick = { navController.navigateUp() }) {
                                        Icon(SimpIcons.ArrowBackIosNew, stringResource(Res.string.artist_back))
                                    }
                                },
                                actions = {
                                    IconButton(onClick = { shareUrl(shareTitle, "https://music.youtube.com/channel/$channelId") }) {
                                        Icon(SimpIcons.IosShare, shareTitle)
                                    }
                                },
                                colors = TopAppBarDefaults.topAppBarColors(containerColor = artistColors.surfaceContainerHigh),
                            )
                        }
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
                Column(
                    modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                ) {
                    Text(state.message ?: stringResource(Res.string.error), textAlign = TextAlign.Center)
                    Button(onClick = { viewModel.browseArtist(channelId) }) { Text(stringResource(Res.string.retry)) }
                    TextButton(onClick = { navController.navigateUp() }) { Text(stringResource(Res.string.artist_back)) }
                }
            }
        }
    }
}

@Composable
private fun ArtistHero(
    imageUrl: String?,
    logoUrl: String?,
    title: String,
    metadata: String,
    onImage: (ImageBitmap) -> Unit,
    onBack: () -> Unit,
    onShare: () -> Unit,
    hasCanvas: Boolean,
    showingCanvas: Boolean,
    toggleCanvas: () -> Unit,
    video: @Composable () -> Unit,
    actions: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    BoxWithConstraints(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
            .background(colors.surfaceContainer)
            .padding(bottom = 20.dp),
    ) {
        val wide = maxWidth >= 640.dp
        val coverSize = (maxWidth * 0.42f).coerceAtMost(408.dp)
        val portrait: @Composable () -> Unit = {
            Box(
                Modifier
                    .then(if (wide) Modifier.size(coverSize) else Modifier.fillMaxWidth().aspectRatio(1.18f))
                    .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                    .background(colors.surfaceContainerHighest),
            ) {
                // Decode the still even while the canvas is playing so the palette stays stable.
                AsyncImage(
                    model = ImageRequest.Builder(LocalPlatformContext.current).data(imageUrl).crossfade(false).build(),
                    placeholder = rememberHolderPainter(),
                    error = rememberHolderPainter(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    onSuccess = { onImage(it.result.image.toImageBitmap()) },
                    modifier = Modifier.fillMaxSize().alpha(if (showingCanvas) 0f else 1f),
                )
                video()
                Row(
                    modifier = Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.statusBars).padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp).background(colors.surface, CircleShape)) {
                        Icon(SimpIcons.ArrowBackIosNew, stringResource(Res.string.artist_back), tint = colors.onSurface)
                    }
                    Row(Modifier.background(colors.surface, RoundedCornerShape(18.dp))) {
                        if (hasCanvas) {
                            IconButton(onClick = toggleCanvas) {
                                Icon(
                                    if (showingCanvas) SimpIcons.MovieOff else SimpIcons.Movie,
                                    stringResource(if (showingCanvas) Res.string.show_artist_photo else Res.string.show_artist_video),
                                    tint = colors.onSurface,
                                )
                            }
                        }
                        IconButton(onClick = onShare) {
                            Icon(SimpIcons.IosShare, stringResource(Res.string.share), tint = colors.onSurface)
                        }
                    }
                }
            }
        }
        val details: @Composable () -> Unit = {
            Column(
                Modifier.fillMaxWidth()
                    .then(if (wide) Modifier.windowInsetsPadding(WindowInsets.statusBars) else Modifier)
                    .padding(horizontal = if (wide) 28.dp else 20.dp)
                    .padding(top = 16.dp),
            ) {
                var logoFailed by remember(logoUrl) { mutableStateOf(false) }
                if (!logoUrl.isNullOrBlank() && !logoFailed) {
                    AsyncImage(
                        model = logoUrl,
                        contentDescription = title,
                        contentScale = ContentScale.Fit,
                        alignment = Alignment.CenterStart,
                        onError = { logoFailed = true },
                        modifier = Modifier.fillMaxWidth(0.8f).heightIn(max = 80.dp).semantics { heading() },
                    )
                } else {
                    Text(
                        text = title,
                        style = typo().displaySmall,
                        fontSize = if (wide) 44.sp else 36.sp,
                        lineHeight = if (wide) 48.sp else 40.sp,
                        fontWeight = FontWeight.Black,
                        color = colors.onSurface,
                        modifier = Modifier.semantics { heading() },
                    )
                }
                if (metadata.isNotBlank()) {
                    Text(metadata, style = typo().bodyMedium, color = colors.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp))
                }
                Spacer(Modifier.height(18.dp))
                actions()
            }
        }
        if (wide) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                portrait()
                Box(Modifier.weight(1f)) { details() }
            }
        } else {
            Column {
                portrait()
                details()
            }
        }
    }
}

@Composable
private fun ArtistActionRow(
    state: ArtistScreenState.Success,
    isFollowed: Boolean,
    castState: GenericCastState,
    viewModel: ArtistViewModel,
) {
    val colors = MaterialTheme.colorScheme
    val data = state.data
    val shuffle = data.shuffleParam
    val radio = data.radioParam
    val channelId = data.channelId
    val followLabel = stringResource(if (isFollowed) Res.string.followed else Res.string.follow)
    val shuffleLabel = stringResource(Res.string.shuffle)
    val padding = PaddingValues(horizontal = 10.dp, vertical = 12.dp)
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val fontScale = LocalDensity.current.fontScale
        val compact = maxWidth.value < 352f * fontScale.coerceAtLeast(1f)
        val iconOnly = compact && maxWidth.value < 208f + 58f * fontScale
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Button(
                onClick = { shuffle?.let { viewModel.onShuffleClick(it) } },
                enabled = shuffle != null,
                modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                shape = RoundedCornerShape(26.dp, 10.dp, 10.dp, 26.dp),
                contentPadding = padding,
            ) {
                Icon(SimpIcons.Shuffle, if (iconOnly) shuffleLabel else null, modifier = Modifier.size(22.dp))
                if (!iconOnly) {
                    Spacer(Modifier.width(6.dp))
                    Text(shuffleLabel, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            if (radio != null) {
                PlaylistHeaderGroupButton(
                    contentDescription = stringResource(Res.string.radio),
                    onClick = { viewModel.onRadioClick(radio) },
                    isFirst = false,
                    isLast = false,
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(SimpIcons.Sensors, null, modifier = Modifier.size(22.dp))
                }
            }
            CastSlot(
                tint = if (castState.isRemote) colors.primary else colors.onSurfaceVariant,
                shape = RoundedCornerShape(10.dp),
                color = colors.surfaceContainerHigh,
                iconSize = 22.dp,
                modifier = Modifier.size(48.dp),
            )
            FilledTonalButton(
                onClick = { channelId?.let { viewModel.updateFollowed(if (isFollowed) 0 else 1, it) } },
                enabled = channelId != null,
                modifier = if (compact) Modifier.size(52.dp) else Modifier.weight(1f).heightIn(min = 52.dp),
                shape = RoundedCornerShape(10.dp, 26.dp, 26.dp, 10.dp),
                contentPadding = padding,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = if (isFollowed) colors.primaryContainer else colors.secondaryContainer,
                    contentColor = if (isFollowed) colors.onPrimaryContainer else colors.onSecondaryContainer,
                ),
            ) {
                Crossfade(targetState = isFollowed, label = "artistFollowIcon") { followed ->
                    Icon(if (followed) SimpIcons.Check else SimpIcons.PersonAdd, if (compact) followLabel else null, Modifier.size(22.dp))
                }
                if (!compact) {
                    Spacer(Modifier.width(6.dp))
                    Text(followLabel, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun ArtistSectionHeading(
    title: String,
    destinationId: String?,
    onMore: (String) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = 14.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = typo().headlineLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f).semantics { heading() },
        )
        if (!destinationId.isNullOrBlank()) {
            FilledTonalButton(
                contentPadding = PaddingValues(horizontal = 16.dp),
                onClick = { onMore(destinationId) },
            ) {
                Text(stringResource(Res.string.more))
            }
        }
    }
}

@Composable
private fun ArtistSections(
    channelId: String,
    state: ArtistScreenState.Success,
    selectionState: SongSelectionState,
    playingTrack: String?,
    navController: NavController,
    viewModel: ArtistViewModel,
    sharedViewModel: SharedViewModel,
    onTrackMore: (Track) -> Unit,
) {
    val likedSongCount by viewModel.likedSongCount.collectAsStateWithLifecycle()
    Column {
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
                    destinationId = state.data.listSongParam,
                ) { id ->
                    navController.navigate(PlaylistDestination(id))
                }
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
                    destinationId = state.data.channelId,
                ) { id ->
                    navController.navigate(MoreAlbumsDestination(id = "MPAD$id", type = MoreAlbumsDestination.SINGLE_TYPE))
                }
                LazyRow(
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    item {
                        Spacer(Modifier.size(10.dp))
                    }
                    items(state.data.singles?.results ?: emptyList()) { single ->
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
                            thumbSize = 180.dp,
                        )
                    }
                    item {
                        Spacer(Modifier.size(10.dp))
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
                    destinationId = state.data.channelId,
                ) { id ->
                    navController.navigate(MoreAlbumsDestination(id = "MPAD$id", type = MoreAlbumsDestination.ALBUM_TYPE))
                }
                LazyRow(
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    item {
                        Spacer(Modifier.size(10.dp))
                    }
                    items(state.data.albums?.results ?: emptyList()) { album ->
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
                            thumbSize = 180.dp,
                        )
                    }
                    item {
                        Spacer(Modifier.size(10.dp))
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
                    destinationId = state.data.video?.videoListParam,
                ) { id ->
                    navController.navigate(PlaylistDestination(id))
                }
                LazyRow(
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    item {
                        Spacer(Modifier.size(10.dp))
                    }
                    items(state.data.video?.video ?: emptyList()) { video ->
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
                    item {
                        Spacer(Modifier.size(10.dp))
                    }
                }
            }
        }

        // Feature on
        AnimatedVisibility(state.data.featuredOn.isNotEmpty()) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 20.dp),
                ) {
                    Text(
                        text = stringResource(Res.string.featured_inArtist),
                        style = typo().headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier =
                            Modifier
                                .weight(1f)
                                .padding(vertical = 10.dp),
                    )
                }
                LazyRow(
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    item {
                        Spacer(Modifier.size(10.dp))
                    }
                    items(state.data.featuredOn) { feature ->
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
                            thumbSize = 180.dp,
                        )
                    }
                    item {
                        Spacer(Modifier.size(10.dp))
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 20.dp),
                ) {
                    Text(
                        text = stringResource(Res.string.related_artists),
                        style = typo().headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier =
                            Modifier
                                .weight(1f)
                                .padding(vertical = 10.dp),
                    )
                }
                LazyRow(
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    item {
                        Spacer(Modifier.size(10.dp))
                    }
                    items(state.data.related?.results ?: emptyList()) { related ->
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
                    item {
                        Spacer(Modifier.size(10.dp))
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 20.dp),
        ) {
            Text(
                text = stringResource(Res.string.description),
                style = typo().headlineLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier =
                    Modifier
                        .weight(1f)
                        .padding(vertical = 12.dp),
            )
        }
        val urlHandler = LocalUriHandler.current
        Card(
            modifier = Modifier.padding(horizontal = 20.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        ) {
            DescriptionView(
                modifier = Modifier.padding(16.dp),
                text = state.data.description ?: stringResource(Res.string.no_description),
                limitLine = 5,
                expressive = true,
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
        // No "More" button beside it, so the padding stands in for the height the TextButton gives
        // the Popular and Singles headings.
        Text(
            text = stringResource(Res.string.liked_songs),
            style = typo().headlineLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .clickable(onClick = onClick)
                    .padding(14.dp),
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
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(3.dp),
                )
            }
            Column(modifier = Modifier.padding(start = 12.dp)) {
                Text(
                    text = pluralStringResource(Res.plurals.liked_songs_count, count, count),
                    style = typo().titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                )
                Text(
                    text = stringResource(Res.string.liked_songs_by, artistName),
                    style = typo().bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
