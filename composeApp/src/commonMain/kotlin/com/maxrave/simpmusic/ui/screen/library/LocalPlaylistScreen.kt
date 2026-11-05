package com.maxrave.simpmusic.ui.screen.library

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.basicMarquee
import com.maxrave.simpmusic.ui.component.rememberHolderPainter
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.MarqueeAnimationMode
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.maxrave.simpmusic.ui.component.expressive.ExpressiveCoverColors
import com.maxrave.simpmusic.ui.component.expressive.ExpressivePlaylistCover
import com.maxrave.simpmusic.ui.component.expressive.MaterialShapePreset
import com.maxrave.simpmusic.ui.component.expressive.PlaylistCoverCustomizerSheet
import com.maxrave.simpmusic.ui.component.expressive.PlaylistHeaderActions
import com.maxrave.simpmusic.ui.component.expressive.PlaylistHeaderDownloadButton
import com.maxrave.simpmusic.ui.component.expressive.PlaylistHeaderGroupButton
import com.maxrave.simpmusic.ui.component.expressive.PlaylistHeaderIconButton
import com.maxrave.simpmusic.ui.component.expressive.rememberPlaylistBackgroundColor
import com.maxrave.simpmusic.ui.icon.Album
import com.maxrave.simpmusic.ui.icon.Check
import com.maxrave.simpmusic.ui.icon.Close
import com.maxrave.simpmusic.ui.icon.DragHandle
import com.maxrave.simpmusic.ui.icon.Search
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBar
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.kmpalette.rememberPaletteState
import com.maxrave.common.LOCAL_PLAYLIST_ID
import com.maxrave.domain.data.entities.DownloadState
import com.maxrave.domain.data.entities.LocalPlaylistEntity
import com.maxrave.domain.data.entities.PairSongLocalPlaylist
import com.maxrave.domain.data.entities.SongEntity
import com.maxrave.domain.utils.FilterState
import com.maxrave.domain.utils.toTrack
import com.maxrave.logger.Logger
import com.maxrave.simpmusic.Platform
import com.maxrave.simpmusic.expect.BackHandler
import com.maxrave.simpmusic.expect.ui.toImageBitmap
import com.maxrave.simpmusic.extension.artworkScrimBrush
import com.maxrave.simpmusic.extension.displayNameRes
import com.maxrave.simpmusic.extension.getColorFromPalette
import com.maxrave.simpmusic.extension.getScreenSizeInfo
import com.maxrave.simpmusic.getPlatform
import com.maxrave.simpmusic.ui.component.SearchBarExit
import com.maxrave.simpmusic.ui.component.SearchBarEnter
import com.maxrave.simpmusic.ui.component.AddToPlaylistModalBottomSheet
import com.maxrave.simpmusic.ui.component.CenterLoadingBox
import com.maxrave.simpmusic.ui.component.rememberSurfaceDarkColors
import com.maxrave.simpmusic.ui.component.DraggableItem
import com.maxrave.simpmusic.ui.component.EndOfPage
import com.maxrave.simpmusic.ui.component.LoadingDialog
import com.maxrave.simpmusic.ui.component.LocalPlaylistBottomSheet
import com.maxrave.simpmusic.ui.component.NowPlayingBottomSheet
import com.maxrave.simpmusic.ui.component.SongFullWidthItems
import com.maxrave.simpmusic.ui.component.selection.SelectedSongsBottomSheet
import com.maxrave.simpmusic.ui.component.selection.SongSelectionAction
import com.maxrave.simpmusic.ui.component.selection.SongSelectionTopAppBar
import com.maxrave.simpmusic.ui.component.selection.rememberSongSelectionState
import com.maxrave.simpmusic.ui.component.SortPlaylistBottomSheet
import com.maxrave.simpmusic.ui.component.SuggestItems
import com.maxrave.simpmusic.ui.component.rememberDragDropState
import com.maxrave.simpmusic.ui.icon.ArrowBack
import com.maxrave.simpmusic.ui.icon.Delete
import com.maxrave.simpmusic.ui.icon.MoreVert
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.icon.Sort
import com.maxrave.simpmusic.ui.icon.TipsAndUpdates
import com.maxrave.simpmusic.ui.theme.seed
import com.maxrave.simpmusic.ui.theme.typo
import com.maxrave.simpmusic.viewModel.LocalPlaylistUIEvent
import com.maxrave.simpmusic.viewModel.LocalPlaylistViewModel
import com.maxrave.simpmusic.viewModel.SharedViewModel
import com.maxrave.simpmusic.viewModel.SongSelectionViewModel
import com.maxrave.simpmusic.viewModel.UIEvent
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.cancel
import simpmusic.composeapp.generated.resources.downloaded
import simpmusic.composeapp.generated.resources.downloading
import simpmusic.composeapp.generated.resources.no_results_found
import simpmusic.composeapp.generated.resources.reload
import simpmusic.composeapp.generated.resources.playlist
import simpmusic.composeapp.generated.resources.remove_from_playlist
import simpmusic.composeapp.generated.resources.sort_by
import simpmusic.composeapp.generated.resources.suggest
import simpmusic.composeapp.generated.resources.sync_playlist_warning
import simpmusic.composeapp.generated.resources.unsync_playlist_warning
import simpmusic.composeapp.generated.resources.warning
import simpmusic.composeapp.generated.resources.yes
import simpmusic.composeapp.generated.resources.search
import simpmusic.composeapp.generated.resources.search_min_characters
import simpmusic.composeapp.generated.resources.search_songs_in_playlist
import simpmusic.composeapp.generated.resources.no_songs_match_search
import simpmusic.composeapp.generated.resources.songs

private const val TAG = "LocalPlaylistScreen"

@ExperimentalFoundationApi
@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalCoroutinesApi::class,
)
@Composable
fun LocalPlaylistScreen(
    id: Long,
    sharedViewModel: SharedViewModel = koinInject(),
    viewModel: LocalPlaylistViewModel = koinViewModel(),
    navController: NavController,
) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val aiPainter = rememberVectorPainter(SimpIcons.TipsAndUpdates)
    val limit = 1.5f
    val transition = rememberInfiniteTransition(label = "shimmer")
    val progressAnimated by transition.animateFloat(
        initialValue = -limit,
        targetValue = limit,
        animationSpec =
            infiniteRepeatable(
                animation = tween(5000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse,
            ),
        label = "shimmer",
    )
    val infiniteTransition = rememberInfiniteTransition(label = "rotation")
    val angle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec =
            infiniteRepeatable(
                animation = tween(5000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
        label = "rotation",
    )

    val lazyState = rememberLazyListState()
    val firstItemVisible by remember {
        derivedStateOf {
            lazyState.firstVisibleItemIndex == 0
        }
    }
    val downloadState by viewModel.uiState.map { it.downloadState }.collectAsStateWithLifecycle(
        initialValue = DownloadState.STATE_NOT_DOWNLOADED,
    )
    var shouldHideTopBar by rememberSaveable { mutableStateOf(false) }
    var shouldShowSuggestions by rememberSaveable { mutableStateOf(false) }

    val selectionState = rememberSongSelectionState()
    val selectionViewModel: SongSelectionViewModel = koinViewModel()
    var showSelectionSheet by rememberSaveable { mutableStateOf(false) }
    var showSelectionAddToPlaylist by rememberSaveable { mutableStateOf(false) }
    var shouldShowSuggestButton by rememberSaveable { mutableStateOf(false) }

    val playingTrack by sharedViewModel.nowPlayingState
        .mapLatest {
            it?.songEntity
        }.collectAsStateWithLifecycle(initialValue = null)
    val isPlaying by sharedViewModel.controllerState.map { it.isPlaying }.collectAsStateWithLifecycle(initialValue = false)

    val queueData by sharedViewModel.getQueueDataState().collectAsStateWithLifecycle()
    val playingPlaylistId by remember {
        derivedStateOf {
            queueData?.data?.playlistId
        }
    }

    val suggestedTracks by viewModel.uiState.map { it.suggestions?.songs ?: emptyList() }.collectAsStateWithLifecycle(initialValue = emptyList())
    val suggestionsLoading by viewModel.loading.collectAsStateWithLifecycle()
    var showSyncAlertDialog by rememberSaveable { mutableStateOf(false) }
    var showUnsyncAlertDialog by rememberSaveable { mutableStateOf(false) }
    var firstTimeGetLocalPlaylist by rememberSaveable {
        mutableStateOf(false)
    }

    var showCoverCustomizer by rememberSaveable { mutableStateOf(false) }
    val shapeIdFlow = remember(uiState.id) { viewModel.getPlaylistShapeFlow(uiState.id.toString()) }
    val colorHexFlow = remember(uiState.id) { viewModel.getPlaylistColorFlow(uiState.id.toString()) }
    val savedShapeId by shapeIdFlow.collectAsStateWithLifecycle(null)
    val savedColorHex by colorHexFlow.collectAsStateWithLifecycle(null)

    val defaultShape = remember(uiState.id) {
        val idx = (uiState.id % MaterialShapePreset.entries.size).toInt().coerceAtLeast(0)
        MaterialShapePreset.entries[idx]
    }
    val defaultColor = remember(uiState.id) {
        val idx = (uiState.id % ExpressiveCoverColors.size).toInt().coerceAtLeast(0)
        ExpressiveCoverColors[idx]
    }
    val currentShape = savedShapeId?.let { MaterialShapePreset.fromId(it) } ?: defaultShape
    val currentCoverColor = savedColorHex?.let { hex ->
        try { Color(hex.toLong(16).toULong()) } catch (_: Exception) { null }
    } ?: defaultColor

    val paletteState = rememberPaletteState()
    var bitmap by remember {
        mutableStateOf<ImageBitmap?>(null)
    }
    var paletteGeneratedFor by remember {
        mutableStateOf<String?>(null)
    }
    val currentThumbnail = uiState.thumbnail

    LaunchedEffect(bitmap) {
        val bm = bitmap
        if (bm != null && currentThumbnail != null && paletteGeneratedFor != currentThumbnail) {
            paletteState.generate(bm)
            paletteGeneratedFor = currentThumbnail
        }
    }

    LaunchedEffect(Unit) {
        snapshotFlow { paletteState.palette }
            .distinctUntilChanged()
            .collectLatest {
                val color = it?.getColorFromPalette()
                if (color != null) {
                    viewModel.setBrush(listOf(color, Color.Black))
                }
            }
    }

    val listColors = uiState.colors ?: emptyList()
    val bgAccent = listColors.firstOrNull() ?: currentCoverColor
    // Solid Material 3 pastel page background, softened from the playlist's cover accent.
    val playlistBg = rememberPlaylistBackgroundColor(bgAccent)

    var currentItem by remember {
        mutableStateOf<SongEntity?>(null)
    }

    var itemBottomSheetShow by remember {
        mutableStateOf(false)
    }
    var playlistBottomSheetShow by remember {
        mutableStateOf(false)
    }

    var sortBottomSheetShow by remember {
        mutableStateOf(false)
    }

    var changingOrder by remember {
        mutableStateOf(false)
    }

    val trackPagingItems: LazyPagingItems<Pair<SongEntity, PairSongLocalPlaylist>> = viewModel.tracksPagingState.collectAsLazyPagingItems()
    LaunchedEffect(Unit) {
        snapshotFlow {
            trackPagingItems.loadState
        }.collectLatest {
            Logger.d("PlaylistScreen", "loadState: ${trackPagingItems.loadState}")
            viewModel.setLazyTrackPagingItems(trackPagingItems)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            firstTimeGetLocalPlaylist = true
        }
    }

    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()

    val onPlaylistItemClick: (videoId: String) -> Unit = { videoId ->
        viewModel.onUIEvent(
            LocalPlaylistUIEvent.ItemClick(
                videoId = videoId,
            ),
        )
    }
    val onItemMoreClick: (videoId: String) -> Unit = { videoId ->
        // Search results are a database query, not a slice of the paged list, so the
        // searched song may not be in `itemSnapshotList` at all. Fall back to the
        // search result itself or the overflow sheet would silently refuse to open.
        currentItem =
            trackPagingItems.itemSnapshotList.findLast { it?.first?.videoId == videoId }?.first
                ?: searchResults.find { it.first.videoId == videoId }?.first
        if (currentItem != null) {
            itemBottomSheetShow = true
        }
    }
    val onPlaylistMoreClick: () -> Unit = {
        playlistBottomSheetShow = true
    }
    val onDownloadClick: () -> Unit = {
        if (downloadState == DownloadState.STATE_DOWNLOADED) {
            viewModel.makeToast(runBlocking { getString(Res.string.downloaded) })
        } else if (downloadState == DownloadState.STATE_DOWNLOADING) {
            viewModel.makeToast(runBlocking { getString(Res.string.downloading) })
        } else {
            viewModel.downloadFullPlaylist()
        }
    }

    LaunchedEffect(key1 = shouldShowSuggestions) {
        // Only fetch suggestions when the panel is actually expanded/visible.
        if (shouldShowSuggestions && suggestedTracks.isEmpty() &&
            uiState.syncState != LocalPlaylistEntity.YouTubeSyncState.NotSynced
        ) {
            viewModel.getSuggestions(uiState.id)
        }
    }

    LaunchedEffect(key1 = id) {
        if (id != uiState.id) {
            Logger.w("PlaylistScreen", "new id: $id")
            viewModel.setOffset(0)
            viewModel.removeListSuggestion()
            viewModel.updatePlaylistState(id, true)
            delay(100)
            firstTimeGetLocalPlaylist = true
        }
    }
    LaunchedEffect(key1 = uiState) {
        shouldShowSuggestButton =
            !uiState.ytPlaylistId.isNullOrEmpty() &&
            uiState.syncState == LocalPlaylistEntity.YouTubeSyncState.Synced
    }
    LaunchedEffect(key1 = firstItemVisible) {
        shouldHideTopBar = !firstItemVisible
    }

    val screenInfo = getScreenSizeInfo()
    val isPortrait = screenInfo.wDP < screenInfo.hDP

    // Loading dialog
    val showLoadingDialog by viewModel.showLoadingDialog.collectAsStateWithLifecycle()
    if (showLoadingDialog.first) {
        LoadingDialog(
            true,
            showLoadingDialog.second,
        )
    }
    val coroutineScope = rememberCoroutineScope()
    val dragDropState =
        rememberDragDropState(lazyState) { from, to ->
            coroutineScope.launch {
                Logger.d(TAG, "onMove from $from to $to")
                viewModel.changeLocalPlaylistItemPosition(from - 1, to - 1)
                trackPagingItems.refresh()
            }
        }
    var overscrollJob by remember { mutableStateOf<Job?>(null) }
    var showSearchBar by rememberSaveable { mutableStateOf(false) }
    // Search is an overlay, not a destination: system back must close it before
    // it can pop the playlist.
    BackHandler(enabled = showSearchBar) {
        showSearchBar = false
        viewModel.setSearchQuery("")
    }
    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(playlistBg),
    ) {
        LazyColumn(
            modifier =
                Modifier
                    .fillMaxSize()
                    .pointerInput(changingOrder) {
                    if (!changingOrder) return@pointerInput
                    val onDrag: (change: androidx.compose.ui.input.pointer.PointerInputChange, offset: Offset) -> Unit =
                        { change, offset ->
                            Logger.d(TAG, "onDrag $offset")
                            change.consume()
                            dragDropState.onDrag(offset = offset)

                            if (overscrollJob?.isActive != true) {
                                dragDropState
                                    .checkForOverScroll()
                                    .takeIf { it != 0f }
                                    ?.let {
                                        overscrollJob =
                                            coroutineScope.launch {
                                                dragDropState.state.animateScrollBy(
                                                    it * 1.3f,
                                                    tween(easing = FastOutLinearInEasing),
                                                )
                                            }
                                    }
                                    ?: run { overscrollJob?.cancel() }
                            }
                        }
                    val onDragStart: (Offset) -> Unit = { offset ->
                        Logger.d(TAG, "onDragStart $offset")
                        dragDropState.onDragStart(offset)
                    }
                    val onDragEnd: () -> Unit = {
                        Logger.d(TAG, "onDragEnd")
                        dragDropState.onDragInterrupted(true)
                        overscrollJob?.cancel()
                    }
                    val onDragCancel: () -> Unit = {
                        Logger.d(TAG, "onDragCancel")
                        dragDropState.onDragInterrupted()
                        overscrollJob?.cancel()
                    }
                    if (getPlatform() == Platform.Desktop) {
                        // Desktop: normal drag (click-and-drag), no long press needed
                        detectDragGestures(
                            onDrag = onDrag,
                            onDragStart = onDragStart,
                            onDragEnd = onDragEnd,
                            onDragCancel = onDragCancel,
                        )
                    } else {
                        // Android: long press then drag (touch-friendly)
                        detectDragGesturesAfterLongPress(
                            onDrag = onDrag,
                            onDragStart = onDragStart,
                            onDragEnd = onDragEnd,
                            onDragCancel = onDragCancel,
                        )
                    }
                },
        state = lazyState,
    ) {
        item(contentType = "header") {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .background(Color.Transparent)
                        .animateItem(),
            ) {
                Column(
                    Modifier.background(Color.Transparent),
                ) {
                    Column(
                        horizontalAlignment = Alignment.Start,
                    ) {
                        if (isPortrait) {
                            // Edge-to-edge artwork with a Material 3 tonal control row.
                            Box(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .height((screenInfo.hDP / 2).dp),
                            ) {
                                // Inner Box — artwork + overlays.
                                Box(modifier = Modifier.fillMaxSize()) {
                                    if (!uiState.thumbnail.isNullOrEmpty()) {
                                        AsyncImage(
                                            model =
                                                ImageRequest
                                                    .Builder(LocalPlatformContext.current)
                                                    .data(uiState.thumbnail)
                                                    .diskCachePolicy(CachePolicy.ENABLED)
                                                    .memoryCachePolicy(CachePolicy.ENABLED)
                                                    .diskCacheKey(uiState.thumbnail)
                                                    .memoryCacheKey(uiState.thumbnail)
                                                    .crossfade(false)
                                                    .build(),
                                            placeholder = rememberHolderPainter(),
                                            error = rememberHolderPainter(),
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            onSuccess = {
                                                bitmap = it.result.image.toImageBitmap()
                                            },
                                            modifier = Modifier.fillMaxSize().clickable { showCoverCustomizer = true },
                                        )
                                    } else {
                                        Box(
                                            modifier =
                                                Modifier
                                                    .fillMaxSize()
                                                    .background(
                                                        Brush.linearGradient(
                                                            listOf(
                                                                currentCoverColor.copy(alpha = 0.85f),
                                                                playlistBg,
                                                            ),
                                                        ),
                                                    )
                                                    .clickable { showCoverCustomizer = true },
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            ExpressivePlaylistCover(
                                                thumbnailUrl = uiState.thumbnail,
                                                title = uiState.title,
                                                shapePreset = currentShape,
                                                containerColor = currentCoverColor,
                                                size = 180.dp,
                                            )
                                        }
                                    }
                                    // Scrim spans 35% of the screen height (70% of the artwork):
                                    Box(
                                        modifier =
                                            Modifier
                                                .fillMaxWidth()
                                                .height((screenInfo.hDP * 0.35f).dp)
                                                .align(Alignment.BottomCenter)
                                                .background(artworkScrimBrush(playlistBg)),
                                    )
                                    Column(
                                        modifier =
                                            Modifier
                                                .align(Alignment.BottomCenter)
                                                .fillMaxWidth()
                                                .padding(horizontal = 20.dp)
                                                .padding(bottom = 16.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        Text(
                                            text = uiState.title,
                                            style = typo().titleLarge,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 2,
                                            textAlign = TextAlign.Center,
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = if (uiState.syncState == LocalPlaylistEntity.YouTubeSyncState.Synced) "YouTube Synced" else "Local Playlist",
                                            style = typo().titleSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center,
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "${stringResource(Res.string.playlist)} • ${uiState.trackCount} ${if (uiState.trackCount == 1) "track" else "tracks"}",
                                            style = typo().bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center,
                                        )
                                    }
                                }
                                // Material 3 Expressive overlay controls:
                                Row(
                                    modifier =
                                        Modifier
                                            .align(Alignment.TopCenter)
                                            .fillMaxWidth()
                                            .padding(horizontal = 20.dp, vertical = 4.dp)
                                            .windowInsetsPadding(WindowInsets.statusBars),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    PlaylistHeaderIconButton(
                                        imageVector = SimpIcons.ArrowBack,
                                        contentDescription = "Back",
                                        onClick = { navController.navigateUp() },
                                    )
                                    Spacer(Modifier.weight(1f))
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        // AI Suggestion button (when synced with YouTube)
                                        if (shouldShowSuggestButton) {
                                            PlaylistHeaderGroupButton(
                                                contentDescription = "AI suggestions",
                                                onClick = { shouldShowSuggestions = !shouldShowSuggestions },
                                                isFirst = true,
                                                isLast = false,
                                            ) {
                                                Box(
                                                    modifier =
                                                        Modifier
                                                            .size(22.dp)
                                                            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                                                            .drawWithContent {
                                                                val width = size.width
                                                                val height = size.height
                                                                val offsetDraw = width * progressAnimated
                                                                val brush =
                                                                    Brush.linearGradient(
                                                                        colors = listOf(Color(0xFF4C82EF), Color(0xFFD96570)),
                                                                        start = Offset(offsetDraw, 0f),
                                                                        end = Offset(offsetDraw + width, height),
                                                                    )
                                                                with(aiPainter) { draw(size = Size(width, height)) }
                                                                drawRect(brush = brush, blendMode = BlendMode.SrcIn)
                                                            },
                                                )
                                            }
                                        }

                                        // Download in playlist
                                        PlaylistHeaderDownloadButton(
                                            downloadState = downloadState,
                                            onClick = onDownloadClick,
                                            isFirst = !shouldShowSuggestButton,
                                            isLast = false,
                                        )

                                        // Search in playlist
                                        PlaylistHeaderGroupButton(
                                            contentDescription = "Search in playlist",
                                            onClick = { showSearchBar = true },
                                            isFirst = false,
                                            isLast = false,
                                        ) {
                                            Icon(
                                                imageVector = SimpIcons.Search,
                                                contentDescription = null,
                                                modifier = Modifier.size(22.dp),
                                            )
                                        }

                                        // More options
                                        PlaylistHeaderGroupButton(
                                            contentDescription = "More",
                                            onClick = onPlaylistMoreClick,
                                            isFirst = false,
                                            isLast = true,
                                        ) {
                                            Icon(
                                                imageVector = SimpIcons.MoreVert,
                                                contentDescription = null,
                                                modifier = Modifier.size(22.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            // Landscape header: Material 3 controls on their own top row,
                            // then a square artwork with the text column and the action cluster beside it.
                            Box(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .windowInsetsPadding(WindowInsets.statusBars)
                                            .padding(horizontal = 32.dp, vertical = 16.dp),
                                ) {
                                    Spacer(modifier = Modifier.height(48.dp))
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                                        verticalAlignment = Alignment.Top,
                                    ) {
                                        if (!uiState.thumbnail.isNullOrEmpty()) {
                                            AsyncImage(
                                                model =
                                                    ImageRequest
                                                        .Builder(LocalPlatformContext.current)
                                                        .data(uiState.thumbnail)
                                                        .diskCachePolicy(CachePolicy.ENABLED)
                                                        .memoryCachePolicy(CachePolicy.ENABLED)
                                                        .diskCacheKey(uiState.thumbnail)
                                                        .memoryCacheKey(uiState.thumbnail)
                                                        .crossfade(false)
                                                        .build(),
                                                placeholder = rememberHolderPainter(),
                                                error = rememberHolderPainter(),
                                                contentDescription = null,
                                                contentScale = ContentScale.Crop,
                                                onSuccess = {
                                                    bitmap = it.result.image.toImageBitmap()
                                                },
                                                modifier =
                                                    Modifier
                                                        .size(280.dp)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .clickable { showCoverCustomizer = true },
                                            )
                                        } else {
                                            Box(
                                                modifier =
                                                    Modifier
                                                        .size(280.dp)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(
                                                            Brush.linearGradient(
                                                                listOf(
                                                                    currentCoverColor.copy(alpha = 0.85f),
                                                                    playlistBg,
                                                                ),
                                                            ),
                                                        )
                                                        .clickable { showCoverCustomizer = true },
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                ExpressivePlaylistCover(
                                                    thumbnailUrl = uiState.thumbnail,
                                                    title = uiState.title,
                                                    shapePreset = currentShape,
                                                    containerColor = currentCoverColor,
                                                    size = 180.dp,
                                                )
                                            }
                                        }
                                        Column(
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            Text(
                                                text = uiState.title,
                                                style = typo().headlineSmall,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 2,
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = if (uiState.syncState == LocalPlaylistEntity.YouTubeSyncState.Synced) "YouTube Synced" else "Local Playlist",
                                                style = typo().titleMedium,
                                                color = seed,
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = "${stringResource(Res.string.playlist)} • ${uiState.trackCount} ${if (uiState.trackCount == 1) "track" else "tracks"}",
                                                style = typo().labelMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                            Spacer(modifier = Modifier.height(20.dp))
                                            val isThisPlaying = isPlaying && playingPlaylistId == LOCAL_PLAYLIST_ID + uiState.id
                                            PlaylistHeaderActions(
                                                isThisPlaying = isThisPlaying,
                                                onShuffle = { viewModel.onUIEvent(LocalPlaylistUIEvent.ShuffleClick) },
                                                onPlay = {
                                                    if (isThisPlaying) {
                                                        sharedViewModel.onUIEvent(UIEvent.PlayPause)
                                                    } else {
                                                        viewModel.onUIEvent(LocalPlaylistUIEvent.PlayClick)
                                                    }
                                                },
                                                modifier =
                                                    Modifier
                                                        .fillMaxWidth()
                                                        .padding(vertical = 8.dp),
                                            )
                                        }
                                    }
                                }
                                PlaylistHeaderIconButton(
                                    imageVector = SimpIcons.ArrowBack,
                                    contentDescription = "Back",
                                    onClick = { navController.navigateUp() },
                                    modifier =
                                        Modifier
                                            .align(Alignment.TopStart)
                                            .padding(12.dp)
                                            .windowInsetsPadding(WindowInsets.statusBars),
                                )
                                Row(
                                    modifier =
                                        Modifier
                                            .align(Alignment.TopEnd)
                                            .windowInsetsPadding(WindowInsets.statusBars)
                                            .padding(end = 32.dp, top = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    if (shouldShowSuggestButton) {
                                        PlaylistHeaderGroupButton(
                                            contentDescription = "AI suggestions",
                                            onClick = { shouldShowSuggestions = !shouldShowSuggestions },
                                            isFirst = true,
                                            isLast = false,
                                        ) {
                                            Box(
                                                modifier =
                                                    Modifier
                                                        .size(22.dp)
                                                        .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                                                        .drawWithContent {
                                                            val width = size.width
                                                            val height = size.height
                                                            val offsetDraw = width * progressAnimated
                                                            val brush =
                                                                Brush.linearGradient(
                                                                    colors = listOf(Color(0xFF4C82EF), Color(0xFFD96570)),
                                                                    start = Offset(offsetDraw, 0f),
                                                                    end = Offset(offsetDraw + width, height),
                                                                )
                                                            with(aiPainter) { draw(size = Size(width, height)) }
                                                            drawRect(brush = brush, blendMode = BlendMode.SrcIn)
                                                        },
                                            )
                                        }
                                    }
                                    PlaylistHeaderDownloadButton(
                                        downloadState = downloadState,
                                        onClick = onDownloadClick,
                                        isFirst = !shouldShowSuggestButton,
                                        isLast = false,
                                    )
                                    PlaylistHeaderGroupButton(
                                        contentDescription = "Search in playlist",
                                        onClick = { showSearchBar = true },
                                        isFirst = false,
                                        isLast = false,
                                    ) {
                                        Icon(
                                            imageVector = SimpIcons.Search,
                                            contentDescription = null,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                    PlaylistHeaderGroupButton(
                                        contentDescription = "More",
                                        onClick = onPlaylistMoreClick,
                                        isFirst = false,
                                        isLast = true,
                                    ) {
                                        Icon(
                                            imageVector = SimpIcons.MoreVert,
                                            contentDescription = null,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                }
                            }
                        }
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .wrapContentHeight(),
                        ) {
                            Column(Modifier.padding(horizontal = 32.dp)) {
                                if (isPortrait) {
                                    val isThisPlaying = isPlaying && playingPlaylistId == LOCAL_PLAYLIST_ID + uiState.id
                                    PlaylistHeaderActions(
                                        isThisPlaying = isThisPlaying,
                                        onShuffle = { viewModel.onUIEvent(LocalPlaylistUIEvent.ShuffleClick) },
                                        onPlay = {
                                            if (isThisPlaying) {
                                                sharedViewModel.onUIEvent(UIEvent.PlayPause)
                                            } else {
                                                viewModel.onUIEvent(LocalPlaylistUIEvent.PlayClick)
                                            }
                                        },
                                        modifier =
                                            Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 8.dp),
                                    )
                                }

                                // 3. Suggestions Section (when opened)
                                AnimatedVisibility(visible = shouldShowSuggestions) {
                                    Column(
                                        modifier = Modifier.animateContentSize(),
                                    ) {
                                        Spacer(modifier = Modifier.size(8.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = stringResource(Res.string.suggest),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                modifier =
                                                    Modifier
                                                        .padding(vertical = 8.dp)
                                                        .weight(1f),
                                            )
                                            TextButton(
                                                onClick = { viewModel.reloadSuggestion() },
                                                modifier = Modifier.padding(horizontal = 8.dp),
                                            ) {
                                                Text(
                                                    text = stringResource(Res.string.reload),
                                                    color = MaterialTheme.colorScheme.primary,
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.size(8.dp))
                                        Crossfade(targetState = suggestionsLoading) {
                                            if (it) {
                                                CenterLoadingBox(
                                                    modifier =
                                                        Modifier
                                                            .fillMaxWidth()
                                                            .height(160.dp)
                                                            .align(Alignment.CenterHorizontally),
                                                )
                                            } else {
                                                Column {
                                                    suggestedTracks.forEachIndexed { index, track ->
                                                        SuggestItems(
                                                            forceDark = false,
                                                            track = track,
                                                            isPlaying = playingTrack?.videoId == track.videoId,
                                                            onAddClickListener = {
                                                                viewModel.addSuggestTrackToListTrack(track)
                                                            },
                                                            onClickListener = {
                                                                viewModel.onUIEvent(LocalPlaylistUIEvent.SuggestionsItemClick(track.videoId))
                                                            },
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.size(12.dp))
                                    }
                                }

                                // 4. Material 3 Expressive Sort and Order Toolbar
                                Row(
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 4.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    // Sort Pill with tonal elevation
                                    Surface(
                                        onClick = { sortBottomSheetShow = true },
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        tonalElevation = 2.dp,
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Icon(
                                                imageVector = SimpIcons.Sort,
                                                contentDescription = "Sort",
                                                modifier = Modifier.size(16.dp),
                                                tint = MaterialTheme.colorScheme.primary,
                                            )
                                            Text(
                                                text = stringResource(Res.string.sort_by) + ": " + stringResource(uiState.filterState.displayNameRes()),
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                                color = MaterialTheme.colorScheme.onSurface,
                                            )
                                        }
                                    }

                                    // Right-side actions: Reorder button (when CustomOrder active)
                                    AnimatedVisibility(
                                        visible = uiState.filterState == FilterState.CustomOrder,
                                        enter = fadeIn() + expandHorizontally(),
                                        exit = fadeOut() + shrinkHorizontally(),
                                    ) {
                                        Surface(
                                            onClick = { changingOrder = !changingOrder },
                                            shape = RoundedCornerShape(50),
                                            color = if (changingOrder) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                                            tonalElevation = if (changingOrder) 4.dp else 2.dp,
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            ) {
                                                Icon(
                                                    imageVector = if (changingOrder) SimpIcons.Check else SimpIcons.DragHandle,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp),
                                                    tint = if (changingOrder) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.primary,
                                                )
                                                Text(
                                                    text = if (changingOrder) "Done" else "Reorder",
                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                    color = if (changingOrder) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))
                            }
                        }
                    }
                }
            }
        }
        items(
            count = trackPagingItems.itemCount,
            key = { index -> trackPagingItems[index]?.second?.id ?: "placeholder_$index" },
            contentType = { "song_row" },
        ) { index ->
            val item = trackPagingItems[index]?.first
            if (item != null) {
                val isThisSongPlaying = playingTrack?.videoId == item.videoId && isPlaying
                val content = @Composable { mod: Modifier ->
                    SongFullWidthItems(
                        songEntity = item,
                        forceDark = false,
                        isPlaying = isThisSongPlaying,
                        shouldShowDragHandle = changingOrder,
                        selectionMode = selectionState.isActive,
                        isSelected = selectionState.isSelected(item.videoId),
                        onClickListener = {
                            Logger.w("PlaylistScreen", "index: $index")
                            onPlaylistItemClick(it)
                        },
                        onMoreClickListener = if (changingOrder) null else ({ onItemMoreClick(it) }),
                        onAddToQueue = if (changingOrder) null else ({
                            sharedViewModel.addListToQueue(
                                arrayListOf(item.toTrack()),
                            )
                        }),
                        onLongClick = if (changingOrder || selectionState.isActive) null else ({ selectionState.start(it) }),
                        onSelectToggle = { selectionState.toggle(it) },
                        modifier = mod,
                    )
                }
                if (changingOrder) {
                    DraggableItem(
                        dragDropState,
                        index + 1,
                        Modifier.animateItem(),
                    ) {
                        content(Modifier)
                    }
                } else {
                    Box(modifier = Modifier.animateItem()) {
                        content(Modifier)
                    }
                }
            }
        }
        if (trackPagingItems.itemCount == 0 && trackPagingItems.loadState.refresh !is LoadState.Loading) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 32.dp),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.6f),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHighest,
                            modifier = Modifier.size(64.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = SimpIcons.Album,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(32.dp),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "This playlist is empty",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Add songs to start listening",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
        trackPagingItems.apply {
            item {
                AnimatedVisibility(loadState.refresh is LoadState.Loading || loadState.append is LoadState.Loading) {
                    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Spacer(modifier = Modifier.height(15.dp))
                        CenterLoadingBox(modifier = Modifier.size(80.dp))
                        Spacer(modifier = Modifier.height(15.dp))
                    }
                }
            }
        }
        item {
            EndOfPage()
        }
    }
    if (showSelectionSheet) {
        val selectedIds = selectionState.selected.toList()
        val removeLabel = stringResource(Res.string.remove_from_playlist)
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
            extraActions =
                listOf(
                    SongSelectionAction(
                        icon = SimpIcons.Delete,
                        label = removeLabel,
                        tint = Color.Red,
                    ) {
                        selectionViewModel.removeFromLocalPlaylist(uiState.id, selectedIds)
                        selectionState.exit()
                    },
                ),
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
    if (itemBottomSheetShow && currentItem != null) {
        val track = currentItem ?: return
        NowPlayingBottomSheet(
            onDelete = { viewModel.deleteItem(uiState.id, track) },
            onDismiss = {
                itemBottomSheetShow = false
                currentItem = null
            },
            navController = navController,
            song = track,
        )
    }
    if (playlistBottomSheetShow) {
        Logger.w("PlaylistScreen", "PlaylistBottomSheet")
        LocalPlaylistBottomSheet(
            isBottomSheetVisible = playlistBottomSheetShow,
            onDismiss = { playlistBottomSheetShow = false },
            title = uiState.title,
            ytPlaylistId = uiState.ytPlaylistId,
            onEditTitle =
                { newTitle ->
                    viewModel.updatePlaylistTitle(newTitle, uiState.id)
                },
            onEditThumbnail =
                { thumbUri ->
                    viewModel.updatePlaylistThumbnail(thumbUri, uiState.id)
                },
            onAddToQueue = {
                viewModel.addAllToQueue()
            },
            onSync = {
                if (uiState.syncState == LocalPlaylistEntity.YouTubeSyncState.Synced) {
                    showUnsyncAlertDialog = true
                } else {
                    showSyncAlertDialog = true
                }
            },
            onUpdatePlaylist = {
                viewModel.updateListTrackSynced(uiState.id)
            },
            onDelete = {
                viewModel.deletePlaylist(uiState.id)
                navController.navigateUp()
            },
        )
    }
    if (showSyncAlertDialog) {
        AlertDialog(
            containerColor = rememberSurfaceDarkColors().container,
            titleContentColor = rememberSurfaceDarkColors().content,
            textContentColor = rememberSurfaceDarkColors().content,
            title = { Text(text = stringResource(Res.string.warning)) },
            text = { Text(text = stringResource(Res.string.sync_playlist_warning)) },
            onDismissRequest = { showSyncAlertDialog = false },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.syncPlaylistWithYouTubePlaylist(uiState.id)
                    showSyncAlertDialog = false
                }) {
                    Text(text = stringResource(Res.string.yes))
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showSyncAlertDialog = false
                }) {
                    Text(text = stringResource(Res.string.cancel))
                }
            },
        )
    }
    if (showUnsyncAlertDialog) {
        AlertDialog(
            containerColor = rememberSurfaceDarkColors().container,
            titleContentColor = rememberSurfaceDarkColors().content,
            textContentColor = rememberSurfaceDarkColors().content,
            title = { Text(text = stringResource(Res.string.warning)) },
            text = { Text(text = stringResource(Res.string.unsync_playlist_warning)) },
            onDismissRequest = { showUnsyncAlertDialog = false },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.unsyncPlaylistWithYouTubePlaylist(uiState.id)
                    showUnsyncAlertDialog = false
                }) {
                    Text(text = stringResource(Res.string.yes))
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showUnsyncAlertDialog = false
                }) {
                    Text(text = stringResource(Res.string.cancel))
                }
            },
        )
    }
    // A sibling of the paged list, not a branch inside it. The paged reader carries drag
    // reordering, in-place removal and its own scroll state; searching has none of that, and
    // threading a second data source through it would put all of that at risk for a feature that
    // only needs a flat list. This draws over it instead and leaves it untouched.
    //
    // Results come from LocalPlaylistViewModel.searchResults, which queries the database —
    // filtering trackPagingItems would only ever search the pages already scrolled through.
    AnimatedVisibility(
        visible = showSearchBar,
        enter = SearchBarEnter,
        exit = SearchBarExit,
    ) {
        val searchFocusRequester = remember { FocusRequester() }
        val keyboardController = LocalSoftwareKeyboardController.current
        var searchSettled by remember { mutableStateOf(false) }

        // The view model debounces queries by 250 ms. Wait a little longer before
        // declaring "no results" so the empty state never flashes mid-query.
        LaunchedEffect(searchQuery) {
            val trimmed = searchQuery.trim()
            searchSettled = trimmed.length < 2
            if (trimmed.length >= 2) {
                delay(500)
                searchSettled = true
            }
        }
        LaunchedEffect(Unit) {
            delay(150)
            searchFocusRequester.requestFocus()
            keyboardController?.show()
        }

        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(playlistBg)
                    .imePadding(),
        ) {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .windowInsetsPadding(WindowInsets.statusBars),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PlaylistHeaderIconButton(
                    imageVector = SimpIcons.ArrowBack,
                    contentDescription = "Back",
                    onClick = {
                        showSearchBar = false
                        viewModel.setSearchQuery("")
                        keyboardController?.hide()
                    },
                )
                SearchBar(
                    modifier =
                        Modifier
                            .padding(horizontal = 12.dp)
                            .weight(1f)
                            .focusRequester(searchFocusRequester),
                    colors = SearchBarDefaults.colors().copy(containerColor = Color.Transparent),
                    inputField = {
                        CompositionLocalProvider(LocalTextStyle provides typo().bodySmall) {
                            SearchBarDefaults.InputField(
                                query = searchQuery,
                                onQueryChange = { viewModel.setSearchQuery(it) },
                                onSearch = { keyboardController?.hide() },
                                expanded = false,
                                onExpandedChange = {},
                                placeholder = {
                                    Text(
                                        text = stringResource(Res.string.search),
                                        style = typo().bodyMedium,
                                    )
                                },
                                trailingIcon = {
                                    if (searchQuery.isNotEmpty()) {
                                        IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                            Icon(
                                                imageVector = SimpIcons.Close,
                                                contentDescription = "Clear search",
                                            )
                                        }
                                    }
                                },
                            )
                        }
                    },
                    expanded = false,
                    onExpandedChange = {},
                    windowInsets = WindowInsets(0, 0, 0, 0),
                    content = {},
                )
                PlaylistHeaderIconButton(
                    imageVector = SimpIcons.Close,
                    contentDescription = "Close search",
                    onClick = {
                        showSearchBar = false
                        viewModel.setSearchQuery("")
                        keyboardController?.hide()
                    },
                )
            }

            val trimmedQuery = searchQuery.trim()
            when {
                trimmedQuery.length < 2 ->
                    PlaylistSearchMessage(
                        icon = SimpIcons.Search,
                        title = stringResource(Res.string.search_songs_in_playlist),
                        subtitle = stringResource(Res.string.search_min_characters),
                        modifier = Modifier.weight(1f),
                    )

                searchResults.isNotEmpty() ->
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp),
                    ) {
                        item(key = "search-header", contentType = "header") {
                            Text(
                                text = stringResource(Res.string.songs),
                                style = typo().labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier =
                                    Modifier.padding(
                                        start = 20.dp,
                                        end = 20.dp,
                                        top = 4.dp,
                                        bottom = 6.dp,
                                    ),
                            )
                        }
                        items(
                            searchResults,
                            key = { (song, pair) -> song.videoId + "_" + pair.position },
                            contentType = { "search-song" },
                        ) { (song, _) ->
                            val isThisSongPlaying = playingTrack?.videoId == song.videoId && isPlaying
                            SongFullWidthItems(
                                songEntity = song,
                                forceDark = false,
                                isPlaying = isThisSongPlaying,
                                selectionMode = selectionState.isActive,
                                isSelected = selectionState.isSelected(song.videoId),
                                onClickListener = {
                                    keyboardController?.hide()
                                    onPlaylistItemClick(it)
                                },
                                onMoreClickListener = {
                                    keyboardController?.hide()
                                    onItemMoreClick(it)
                                },
                                onAddToQueue = {
                                    sharedViewModel.addListToQueue(
                                        arrayListOf(song.toTrack()),
                                    )
                                },
                                onLongClick = if (selectionState.isActive) null else ({ selectionState.start(it) }),
                                onSelectToggle = { selectionState.toggle(it) },
                                modifier = Modifier,
                            )
                        }
                    }

                !searchSettled ->
                    Box(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(36.dp),
                            strokeWidth = 3.dp,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }

                else ->
                    PlaylistSearchMessage(
                        icon = SimpIcons.Search,
                        title = stringResource(Res.string.no_results_found),
                        subtitle = stringResource(Res.string.no_songs_match_search),
                        modifier = Modifier.weight(1f),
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
                // Search queries the database, while the main list selects only loaded pages.
                selectionState.toggleSelectAll(
                    if (showSearchBar) {
                        searchResults.map { it.first.videoId }
                    } else {
                        (0 until trackPagingItems.itemCount).mapNotNull {
                            trackPagingItems.peek(it)?.first?.videoId
                        }
                    },
                )
            },
            onOpenActions = { showSelectionSheet = true },
            modifier = Modifier.background(playlistBg),
        )
    }
    if (sortBottomSheetShow) {
        SortPlaylistBottomSheet(
            selectedState = uiState.filterState,
            onDismiss = { sortBottomSheetShow = false },
            onSortChanged = {
                viewModel.onUIEvent(LocalPlaylistUIEvent.ChangeFilter(it))
                sortBottomSheetShow = false
            },
        )
    }
    AnimatedVisibility(
        visible = shouldHideTopBar && !showSearchBar && !selectionState.isActive,
        enter = fadeIn() + slideInVertically(),
        exit = fadeOut() + slideOutVertically(),
    ) {
        TopAppBar(
            windowInsets =
                TopAppBarDefaults.windowInsets.exclude(
                    TopAppBarDefaults.windowInsets.only(WindowInsetsSides.Start),
                ),
            title = {
                Text(
                    text = uiState.title,
                    style = typo().titleMedium,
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
            },
            navigationIcon = {
                PlaylistHeaderIconButton(
                    imageVector = SimpIcons.ArrowBack,
                    contentDescription = "Back",
                    onClick = { navController.navigateUp() },
                    modifier = Modifier.padding(horizontal = 5.dp),
                )
            },
            actions = {
                PlaylistHeaderIconButton(
                    imageVector = SimpIcons.Search,
                    contentDescription = "Search in playlist",
                    onClick = { showSearchBar = true },
                    modifier = Modifier.padding(end = 12.dp),
                )
            },
            colors =
                TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                ),
            modifier =
                Modifier.background(playlistBg),
        )
    }

    if (showCoverCustomizer) {
        PlaylistCoverCustomizerSheet(
            playlistTitle = uiState.title,
            currentThumbnail = uiState.thumbnail,
            initialShape = currentShape,
            initialColor = currentCoverColor,
            onDismiss = { showCoverCustomizer = false },
            getTracks = { viewModel.getPlaylistTracks(uiState.id) },
            onSave = { shapeId, colorHex, newThumbnail ->
                viewModel.savePlaylistShape(uiState.id.toString(), shapeId)
                viewModel.savePlaylistColor(uiState.id.toString(), colorHex)
                if (newThumbnail != null && newThumbnail != uiState.thumbnail) {
                    viewModel.updatePlaylistThumbnail(newThumbnail, uiState.id)
                }
                showCoverCustomizer = false
            },
        )
    }
    } // End of root Box
}

/**
 * Centered M3 hint / empty state for the in-playlist search overlay.
 */
@Composable
private fun PlaylistSearchMessage(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
) {
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp, vertical = 24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.size(72.dp),
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(32.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = title,
                style = typo().titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = subtitle,
                    style = typo().bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.widthIn(max = 280.dp),
                )
            }
        }
    }
}
