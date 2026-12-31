package com.maxrave.simpmusic.ui.screen.other

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.maxrave.common.Config
import com.maxrave.domain.data.entities.SongEntity
import com.maxrave.domain.data.model.browse.album.Track
import com.maxrave.domain.data.model.intent.GenericIntent
import com.maxrave.domain.data.model.searchResult.albums.AlbumsResult
import com.maxrave.domain.data.model.searchResult.artists.ArtistsResult
import com.maxrave.domain.data.model.searchResult.playlists.PlaylistsResult
import com.maxrave.domain.data.model.searchResult.songs.SongsResult
import com.maxrave.domain.data.model.searchResult.videos.VideosResult
import com.maxrave.domain.data.type.SearchResultType
import com.maxrave.domain.mediaservice.handler.PlaylistType
import com.maxrave.domain.mediaservice.handler.QueueData
import com.maxrave.domain.utils.connectArtists
import com.maxrave.domain.utils.toSongEntity
import com.maxrave.domain.utils.toTrack
import com.maxrave.simpmusic.Platform
import com.maxrave.simpmusic.expect.BackHandler
import com.maxrave.simpmusic.extension.getScreenSizeInfo
import com.maxrave.simpmusic.extension.getStringBlocking
import com.maxrave.simpmusic.extension.toAppDeepLinkOrNull
import com.maxrave.simpmusic.getPlatform
import com.maxrave.simpmusic.ui.component.AddToPlaylistModalBottomSheet
import com.maxrave.simpmusic.ui.component.ArtistFullWidthItems
import com.maxrave.simpmusic.ui.component.AudioPlayingIndicator
import com.maxrave.simpmusic.ui.component.CenterLoadingBox
import com.maxrave.simpmusic.ui.component.CenterLoadingPullToRefreshIndicator
import com.maxrave.simpmusic.ui.component.Chip
import com.maxrave.simpmusic.ui.component.EndOfPage
import com.maxrave.simpmusic.ui.component.ExpressiveSearchButtonGroup
import com.maxrave.simpmusic.ui.component.MoodCategoryCard
import com.maxrave.simpmusic.ui.component.MoodCategoryCardShimmer
import com.maxrave.simpmusic.ui.component.NowPlayingBottomSheet
import com.maxrave.simpmusic.ui.component.PlaylistFullWidthItems
import com.maxrave.simpmusic.ui.component.ShimmerSearchItem
import com.maxrave.simpmusic.ui.component.SongFullWidthItems
import com.maxrave.simpmusic.ui.component.expressive.CollectionState
import com.maxrave.simpmusic.ui.component.rememberHolderPainter
import com.maxrave.simpmusic.ui.component.selection.SelectedSongsBottomSheet
import com.maxrave.simpmusic.ui.component.selection.SongSelectionTopAppBar
import com.maxrave.simpmusic.ui.component.selection.rememberSongSelectionState
import com.maxrave.simpmusic.ui.icon.ArrowBackIosNew
import com.maxrave.simpmusic.ui.icon.ArrowForwardIos
import com.maxrave.simpmusic.ui.icon.Check
import com.maxrave.simpmusic.ui.icon.Close
import com.maxrave.simpmusic.ui.icon.Error
import com.maxrave.simpmusic.ui.icon.GraphicEq
import com.maxrave.simpmusic.ui.icon.History
import com.maxrave.simpmusic.ui.icon.LibraryMusic
import com.maxrave.simpmusic.ui.icon.MoreVert
import com.maxrave.simpmusic.ui.icon.PlayArrow
import com.maxrave.simpmusic.ui.icon.Search
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.icon.TrendingUp
import com.maxrave.simpmusic.ui.navigation.destination.home.MoodDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.AlbumDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.ArtistDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.PlaylistDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.PodcastDestination
import com.maxrave.simpmusic.ui.navigation.destination.search.SearchDestination
import com.maxrave.simpmusic.ui.theme.typo
import com.maxrave.simpmusic.viewModel.SearchScreenUIState
import com.maxrave.simpmusic.viewModel.SearchType
import com.maxrave.simpmusic.viewModel.SearchViewModel
import com.maxrave.simpmusic.viewModel.SharedViewModel
import com.maxrave.simpmusic.viewModel.SongSelectionViewModel
import com.maxrave.simpmusic.viewModel.toStringRes
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.album
import simpmusic.composeapp.generated.resources.albums
import simpmusic.composeapp.generated.resources.artist_back
import simpmusic.composeapp.generated.resources.artists
import simpmusic.composeapp.generated.resources.clear
import simpmusic.composeapp.generated.resources.in_search
import simpmusic.composeapp.generated.resources.more
import simpmusic.composeapp.generated.resources.player_play
import simpmusic.composeapp.generated.resources.playlist
import simpmusic.composeapp.generated.resources.playlists
import simpmusic.composeapp.generated.resources.podcasts
import simpmusic.composeapp.generated.resources.popular
import simpmusic.composeapp.generated.resources.recent_queries
import simpmusic.composeapp.generated.resources.recent_queries_empty
import simpmusic.composeapp.generated.resources.search
import simpmusic.composeapp.generated.resources.search_for
import simpmusic.composeapp.generated.resources.search_query_action
import simpmusic.composeapp.generated.resources.search_query_suggestions
import simpmusic.composeapp.generated.resources.song
import simpmusic.composeapp.generated.resources.songs
import simpmusic.composeapp.generated.resources.videos
import simpmusic.composeapp.generated.resources.what_do_you_want_to_listen_to

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    searchViewModel: SearchViewModel = koinInject(),
    sharedViewModel: SharedViewModel = koinInject(),
    navController: NavController,
) {
    val focusManager = LocalFocusManager.current
    val motionScheme = MaterialTheme.motionScheme
    val searchScreenState by searchViewModel.searchScreenState.collectAsStateWithLifecycle()
    val uiState by searchViewModel.searchScreenUIState.collectAsStateWithLifecycle()
    val savedQueries by searchViewModel.searchHistory.collectAsStateWithLifecycle()
    val searchHistory = remember(savedQueries) {
        savedQueries.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
    }
    val moodAndGenres by searchViewModel.moodAndGenres.collectAsStateWithLifecycle()
    val moodArtwork by searchViewModel.moodArtwork.collectAsStateWithLifecycle()

    var searchUIType by rememberSaveable { mutableStateOf(SearchUIType.EMPTY) }
    var searchText by rememberSaveable { mutableStateOf("") }
    var isSearchSubmitted by rememberSaveable { mutableStateOf(false) }
    var isExpanded by rememberSaveable { mutableStateOf(false) }

    val focusRequester = remember { FocusRequester() }

    var isFocused by rememberSaveable { mutableStateOf(false) }
    var isPanelOpen by rememberSaveable { mutableStateOf(false) }
    val panelProgress = remember { Animatable(0f) }

    LaunchedEffect(isFocused, isExpanded, isSearchSubmitted) {
        if (isFocused || isExpanded || isSearchSubmitted) {
            isPanelOpen = true
        }
    }

    LaunchedEffect(isPanelOpen) {
        if (isPanelOpen) {
            // Reference open: 300ms cubic ease-out 1 - (1 - t)^3
            panelProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 300, easing = CubicBezierEasing(0.33f, 1f, 0.68f, 1f)),
            )
        } else {
            // Reference close: 380ms smoothstep t*t*(3 - 2*t)
            panelProgress.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 380, easing = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)),
            )
            // Clear query and results only AFTER the panel finishes shrinking
            if (!isPanelOpen && searchText.isNotEmpty()) {
                isSearchSubmitted = false
                isExpanded = false
                searchText = ""
            }
        }
    }

    // The bar floats OVER the content (a Box, not a Column) so there is something behind it to
    // blur — same arrangement HomeScreen uses. Each branch owns a scroll state, hoisted here so
    // the bar can tell whether the branch currently on screen is scrolled away from the top.
    // Two columns only on a phone held upright. Anywhere wider — tablet, landscape, desktop — two
    // columns stretch each tile to half the window, and since the tile keeps a 2:1 ratio it grows
    // absurdly tall with it.
    val screenInfo = getScreenSizeInfo()
    val isMobilePortrait = getPlatform() == Platform.Android && screenInfo.wDP < screenInfo.hDP
    val moodGridColumns = if (isMobilePortrait) 2 else 4
    val suggestionsState = rememberLazyListState()
    val historyState = rememberLazyListState()
    val moodGridState = rememberLazyGridState()
    val resultsState = rememberLazyListState()
    var searchBarHeightPx by remember { mutableIntStateOf(0) }
    val searchBarHeight = with(LocalDensity.current) { searchBarHeightPx.toDp() }
    val isContentAtTop by remember {
        derivedStateOf {
            when (searchUIType) {
                SearchUIType.EMPTY ->
                    moodGridState.firstVisibleItemIndex == 0 && moodGridState.firstVisibleItemScrollOffset == 0
                SearchUIType.SEARCH_HISTORY ->
                    historyState.firstVisibleItemIndex == 0 && historyState.firstVisibleItemScrollOffset == 0
                SearchUIType.SEARCH_SUGGESTIONS ->
                    suggestionsState.firstVisibleItemIndex == 0 && suggestionsState.firstVisibleItemScrollOffset == 0
                SearchUIType.SEARCH_RESULTS ->
                    resultsState.firstVisibleItemIndex == 0 && resultsState.firstVisibleItemScrollOffset == 0
            }
        }
    }

    val searchForString = stringResource(Res.string.search_for)
    val songString = stringResource(Res.string.song).lowercase()
    val artistString = stringResource(Res.string.artists).lowercase()
    val albumString = stringResource(Res.string.albums).lowercase()
    val playlistString = stringResource(Res.string.playlists).lowercase()
    val videoString = stringResource(Res.string.videos).lowercase()
    val podcastString = stringResource(Res.string.podcasts).lowercase()

    // Animated Placeholder
    val placeholderTexts =
        remember(searchForString, songString, artistString, albumString, playlistString, videoString, podcastString) {
            listOf(
                "$searchForString $songString...",
                "$searchForString $artistString...",
                "$searchForString $albumString...",
                "$searchForString $playlistString...",
                "$searchForString $videoString...",
                "$searchForString $podcastString...",
            )
        }

    var currentPlaceholderIndex by remember { mutableIntStateOf(0) }

    // Animate placeholder - pause when focused
    LaunchedEffect(isFocused, searchText.isEmpty()) {
        while (!isFocused && searchText.isEmpty()) {
            delay(3000) // Change every 3 seconds
            currentPlaceholderIndex = (currentPlaceholderIndex + 1) % placeholderTexts.size
        }
    }

    var sheetSong by remember { mutableStateOf<SongEntity?>(null) }
    var showBottomSheet by remember { mutableStateOf(false) }

    val selectionState = rememberSongSelectionState()
    val selectionViewModel: SongSelectionViewModel = koinViewModel()
    var showSelectionSheet by rememberSaveable { mutableStateOf(false) }
    var showSelectionAddToPlaylist by rememberSaveable { mutableStateOf(false) }
    val currentVideoId by searchViewModel.nowPlayingVideoId.collectAsStateWithLifecycle()
    val chipRowState = rememberScrollState()
    val pullToRefreshState = rememberPullToRefreshState()

    val onMoreClick: (SongEntity) -> Unit = { song ->
        sheetSong = song
        showBottomSheet = true
    }

    fun search(query: String, type: SearchType = searchScreenState.searchType) {
        if (query.isBlank()) return
        when (type) {
            SearchType.ALL -> searchViewModel.searchAll(query)
            SearchType.SONGS -> searchViewModel.searchSongs(query)
            SearchType.VIDEOS -> searchViewModel.searchVideos(query)
            SearchType.ALBUMS -> searchViewModel.searchAlbums(query)
            SearchType.ARTISTS -> searchViewModel.searchArtists(query)
            SearchType.PLAYLISTS -> searchViewModel.searchPlaylists(query)
            SearchType.FEATURED_PLAYLISTS -> searchViewModel.searchFeaturedPlaylist(query)
            SearchType.PODCASTS -> searchViewModel.searchPodcast(query)
        }
    }

    fun submit(raw: String) {
        val query = raw.trim()
        if (query.isEmpty()) return
        focusManager.clearFocus()
        val link = query.toAppDeepLinkOrNull()
        if (link != null) {
            sharedViewModel.setIntent(GenericIntent(data = link))
            return
        }
        searchText = query
        isSearchSubmitted = true
        isExpanded = false
        searchViewModel.insertSearchHistory(query)
        search(query)
    }

    fun edit(query: String) {
        isSearchSubmitted = false
        isExpanded = true
        searchText = query
        focusRequester.requestFocus()
    }

    fun closeSearch() {
        focusManager.clearFocus()
        isExpanded = false
        isSearchSubmitted = false
        isPanelOpen = false
    }

    BackHandler(enabled = isPanelOpen && !selectionState.isActive && !showBottomSheet) { closeSearch() }

    LaunchedEffect(searchText, isExpanded) {
        searchViewModel.suggestQuery(if (isExpanded) searchText.trim() else "")
        if (isExpanded) suggestionsState.scrollToItem(0)
    }

    LaunchedEffect(isSearchSubmitted, searchScreenState.searchType, searchText) {
        if (isSearchSubmitted) resultsState.scrollToItem(0)
    }

    LaunchedEffect(isSearchSubmitted) {
        if (isSearchSubmitted) {
            isExpanded = false
        }
    }

    LaunchedEffect(isFocused) {
        if (isFocused) {
            isSearchSubmitted = false
            isExpanded = true
        }
    }

    LaunchedEffect(isExpanded, searchText, isFocused) {
        searchUIType =
            if (searchText.isNotBlank() && isExpanded) {
                SearchUIType.SEARCH_SUGGESTIONS
            } else if (isExpanded) {
                SearchUIType.SEARCH_HISTORY
            } else if (searchText.isBlank()) {
                SearchUIType.EMPTY
            } else {
                SearchUIType.SEARCH_RESULTS
            }
    }

    //On search icon click while on search screen, open keyboard. Android only feature
    if (getPlatform() == Platform.Android) {
        val reloadDestination by sharedViewModel.reloadDestination.collectAsStateWithLifecycle()
        val keyboardController = LocalSoftwareKeyboardController.current
        LaunchedEffect(reloadDestination) {
            if (reloadDestination == SearchDestination::class) {
                if (!selectionState.isActive && searchUIType == SearchUIType.EMPTY) {
                    isExpanded = true
                    focusRequester.requestFocus()
                    keyboardController?.show()
                }
                sharedViewModel.reloadDestinationDone()
            }
        }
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
    if (showBottomSheet) {
        NowPlayingBottomSheet(
            onDismiss = {
                showBottomSheet = false
                sheetSong = null
            },
            navController = navController,
            song = sheetSong,
        )
    }

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(Color.Transparent),
    ) {
        // Content scrolls under the bar (it is the haze source), so it needs top padding
        // equal to the bar's measured height to keep its first item clear of it.
        Crossfade(
            targetState = searchUIType,
            animationSpec = tween(durationMillis = 160, easing = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)),
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val s = panelProgress.value
                            if (it == SearchUIType.EMPTY) {
                                // Dim moods grid behind while search panel is open: 1 - 0.7 * s
                                alpha = (1f - 0.7f * s).coerceIn(0.3f, 1f)
                            } else {
                                // Suggestions/results fade cleanly inside the expanding panel
                                alpha =
                                    if (isPanelOpen) {
                                        ((s - 0.2f) / 0.8f).coerceIn(0f, 1f)
                                    } else {
                                        ((s - 0.2f) / 0.65f).coerceIn(0f, 1f)
                                    }
                            }
                        },
            ) {
            when (it) {
                SearchUIType.SEARCH_SUGGESTIONS -> {
                    val suggestSongs = remember(searchScreenState.suggestYTItems) {
                        searchScreenState.suggestYTItems
                            .filter { it is SongsResult || it is VideosResult }
                            .distinctBy {
                                when (it) {
                                    is SongsResult -> "song_${it.videoId}"
                                    is VideosResult -> "video_${it.videoId}"
                                    else -> it
                                }
                            }
                    }
                    val suggestOtherEntities = remember(searchScreenState.suggestYTItems) {
                        searchScreenState.suggestYTItems
                            .filter { it !is SongsResult && it !is VideosResult }
                            .distinctBy {
                                when (it) {
                                    is ArtistsResult -> "artist_${it.browseId}"
                                    is AlbumsResult -> "album_${it.browseId}"
                                    is PlaylistsResult -> "playlist_${it.browseId}"
                                    else -> it
                                }
                            }
                    }

                    val matches = remember(searchHistory, searchText) {
                        val term = searchText.trim()
                        searchHistory.asSequence().filter { it.contains(term, ignoreCase = true) }.take(3).toList()
                    }
                    val queries = remember(searchScreenState.suggestQueries, matches) {
                        searchScreenState.suggestQueries.filter { it.isNotBlank() && it !in matches }
                    }
                    LazyColumn(
                        modifier = Modifier.align(Alignment.TopCenter).widthIn(max = 720.dp)
                            .fillMaxSize().padding(horizontal = 16.dp).imePadding(),
                        state = suggestionsState,
                        contentPadding = PaddingValues(top = searchBarHeight + 8.dp, bottom = 120.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        if (matches.isNotEmpty()) {
                            item(key = "matched_history") {
                                SearchSection(stringResource(Res.string.recent_queries), SimpIcons.History)
                            }
                            itemsIndexed(matches, key = { _, value -> "recent_$value" }) { index, value ->
                                SearchQueryRow(value, index, matches.size, true, ::submit, ::edit, Modifier.animateItem())
                            }
                        }
                        if (suggestSongs.isEmpty() && suggestOtherEntities.isEmpty() && queries.isEmpty() &&
                            searchText.isNotBlank() && searchText.trim() !in matches
                        ) {
                            item(key = "submit_query") {
                                FilledTonalButton(
                                    onClick = { submit(searchText) },
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                                ) {
                                    Icon(SimpIcons.Search, null)
                                    Spacer(Modifier.width(10.dp))
                                    Text(stringResource(Res.string.search_query_action, searchText.trim()),
                                        maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                        if (suggestSongs.isNotEmpty()) {
                            item(key = "header_songs") {
                                SearchSection(stringResource(Res.string.songs), SimpIcons.GraphicEq)
                            }
                            itemsIndexed(
                                items = suggestSongs,
                                key = { index, item ->
                                    when (item) {
                                        is SongsResult -> "song_${item.videoId}_$index"
                                        is VideosResult -> "video_${item.videoId}_$index"
                                        else -> "suggest_${item.hashCode()}_$index"
                                    }
                                },
                                contentType = { _, _ -> "suggest_entity_row" },
                            ) { index, item ->
                                SuggestItemRow(
                                    searchResult = item,
                                    first = index == 0,
                                    last = index == suggestSongs.lastIndex,
                                    onItemClick = { clickedItem ->
                                        when (clickedItem) {
                                            is SongsResult, is VideosResult -> {
                                                val firstTrack: Track = (clickedItem as? SongsResult)?.toTrack() ?: (clickedItem as VideosResult).toTrack()
                                                searchViewModel.setQueueData(
                                                    QueueData.Data(
                                                        listTracks = arrayListOf(firstTrack),
                                                        firstPlayedTrack = firstTrack,
                                                        playlistId = "RDAMVM${firstTrack.videoId}",
                                                        playlistName = "\"${searchText}\" ${getStringBlocking(Res.string.in_search)}",
                                                        playlistType = PlaylistType.RADIO,
                                                        continuation = null,
                                                    ),
                                                )
                                                searchViewModel.loadMediaItem(firstTrack, type = Config.SONG_CLICK)
                                            }

                                            is ArtistsResult -> {
                                                navController.navigate(
                                                    ArtistDestination(clickedItem.browseId),
                                                )
                                            }

                                            is AlbumsResult -> {
                                                navController.navigate(
                                                    AlbumDestination(clickedItem.browseId),
                                                )
                                            }

                                            is PlaylistsResult -> {
                                                navController.navigate(
                                                    PlaylistDestination(
                                                        clickedItem.browseId,
                                                    ),
                                                )
                                            }
                                        }
                                    },
                                    modifier =
                                        Modifier.animateItem(
                                            fadeInSpec = motionScheme.fastEffectsSpec(),
                                            fadeOutSpec = motionScheme.fastEffectsSpec(),
                                            placementSpec = motionScheme.defaultSpatialSpec(),
                                        ),
                                )
                            }
                        }

                        // 2. Suggestions Keywords SECOND
                        if (queries.isNotEmpty()) {
                            item(key = "header_suggestions") {
                                SearchSection(stringResource(Res.string.search_query_suggestions), SimpIcons.Search)
                            }
                            itemsIndexed(queries, key = { _, query -> "query_$query" }) { index, suggestion ->
                                SearchQueryRow(suggestion, index, queries.size, false, ::submit, ::edit, Modifier.animateItem())
                            }
                        }

                        // 3. Other Entities (Artists, Albums, Playlists) THIRD
                        if (suggestOtherEntities.isNotEmpty()) {
                            item(key = "header_other_entities") {
                                SearchSection(stringResource(Res.string.popular), SimpIcons.TrendingUp)
                            }
                            itemsIndexed(
                                items = suggestOtherEntities,
                                key = { index, item ->
                                    when (item) {
                                        is ArtistsResult -> "artist_${item.browseId}_$index"
                                        is AlbumsResult -> "album_${item.browseId}_$index"
                                        is PlaylistsResult -> "playlist_${item.browseId}_$index"
                                        else -> "entity_${item.hashCode()}_$index"
                                    }
                                },
                                contentType = { _, _ -> "suggest_entity_row" },
                            ) { index, item ->
                                SuggestItemRow(
                                    searchResult = item,
                                    first = index == 0,
                                    last = index == suggestOtherEntities.lastIndex,
                                    onItemClick = { clickedItem ->
                                        when (clickedItem) {
                                            is SongsResult, is VideosResult -> {
                                                val firstTrack: Track = (clickedItem as? SongsResult)?.toTrack() ?: (clickedItem as VideosResult).toTrack()
                                                searchViewModel.setQueueData(
                                                    QueueData.Data(
                                                        listTracks = arrayListOf(firstTrack),
                                                        firstPlayedTrack = firstTrack,
                                                        playlistId = "RDAMVM${firstTrack.videoId}",
                                                        playlistName = "\"${searchText}\" ${getStringBlocking(Res.string.in_search)}",
                                                        playlistType = PlaylistType.RADIO,
                                                        continuation = null,
                                                    ),
                                                )
                                                searchViewModel.loadMediaItem(firstTrack, type = Config.SONG_CLICK)
                                            }

                                            is ArtistsResult -> {
                                                navController.navigate(
                                                    ArtistDestination(clickedItem.browseId),
                                                )
                                            }

                                            is AlbumsResult -> {
                                                navController.navigate(
                                                    AlbumDestination(clickedItem.browseId),
                                                )
                                            }

                                            is PlaylistsResult -> {
                                                navController.navigate(
                                                    PlaylistDestination(
                                                        clickedItem.browseId,
                                                    ),
                                                )
                                            }
                                        }
                                    },
                                    modifier =
                                        Modifier.animateItem(
                                            fadeInSpec = motionScheme.fastEffectsSpec(),
                                            fadeOutSpec = motionScheme.fastEffectsSpec(),
                                            placementSpec = motionScheme.defaultSpatialSpec(),
                                        ),
                                )
                            }
                        }

                        item(key = "end_of_page") {
                            Box(
                                modifier =
                                    Modifier.animateItem(
                                        fadeInSpec = motionScheme.fastEffectsSpec(),
                                        fadeOutSpec = motionScheme.fastEffectsSpec(),
                                        placementSpec = motionScheme.defaultSpatialSpec(),
                                    ),
                            ) {
                                EndOfPage(
                                    withoutCredit = true,
                                )
                            }
                        }
                    }
                }

                SearchUIType.SEARCH_HISTORY -> {
                    LazyColumn(
                        state = historyState,
                        modifier = Modifier.align(Alignment.TopCenter).widthIn(max = 720.dp)
                            .fillMaxSize().padding(horizontal = 16.dp).imePadding(),
                        contentPadding = PaddingValues(top = searchBarHeight + 8.dp, bottom = 120.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        if (searchHistory.isEmpty()) {
                            item(key = "no_history") {
                                CollectionState(
                                    icon = SimpIcons.History,
                                    message = stringResource(Res.string.recent_queries_empty),
                                    modifier = Modifier.animateItem().padding(top = 16.dp),
                                )
                            }
                        } else {
                            item(key = "recent_header") {
                                RecentSearchHeader(searchHistory.size, searchViewModel::deleteSearchHistory)
                            }
                            itemsIndexed(searchHistory, key = { _, query -> "history_$query" }) { index, query ->
                                SearchQueryRow(
                                    query, index, searchHistory.size, true, ::submit, ::edit,
                                    modifier = Modifier.animateItem(
                                        fadeInSpec = motionScheme.fastEffectsSpec(),
                                        fadeOutSpec = motionScheme.fastEffectsSpec(),
                                        placementSpec = motionScheme.defaultSpatialSpec(),
                                    ),
                                )
                            }
                        }
                    }
                }

                SearchUIType.EMPTY -> {
                    val mood = moodAndGenres
                    if (mood == null) {
                        // Material 3 Expressive Mood & Genres Skeleton Grid
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.TopCenter,
                        ) {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(moodGridColumns),
                                modifier =
                                    Modifier
                                        .fillMaxHeight()
                                        .widthIn(max = 1100.dp)
                                        .padding(horizontal = 16.dp),
                                contentPadding = PaddingValues(top = searchBarHeight + 16.dp, bottom = 120.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                userScrollEnabled = false,
                            ) {
                                items(12) {
                                    MoodCategoryCardShimmer()
                                }
                            }
                        }
                    } else {
                        // Capped and centred: on a wide desktop window the grid would otherwise
                        // span the whole width, stretching four tiles into long bars. 1100.dp
                        // keeps a tile near 250.dp, which is its natural size.
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.TopCenter,
                        ) {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(moodGridColumns),
                                modifier =
                                    Modifier
                                        .fillMaxHeight()
                                        .widthIn(max = 1100.dp)
                                        .padding(horizontal = 16.dp),
                                state = moodGridState,
                                contentPadding = PaddingValues(top = searchBarHeight + 16.dp, bottom = 120.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                mood.sections.forEachIndexed { index, section ->
                                    item(span = { GridItemSpan(maxLineSpan) }, key = "header_${section.title}") {
                                        SearchSection(
                                            section.title,
                                            if (index == 0) SimpIcons.GraphicEq else SimpIcons.LibraryMusic,
                                        )
                                    }
                                    // Key must include the section: every section lives in this ONE
                                    // grid, and "For you" repeats categories that also appear under
                                    // Moods or Genres, so params alone collides.
                                    items(section.items, key = { "${section.title}/${it.params}" }) { item ->
                                        // LazyVerticalGrid only composes tiles inside the viewport, so
                                        // putting the request here IS the laziness — a category the
                                        // user never scrolls to never costs a browse.
                                        LaunchedEffect(item.params) {
                                            searchViewModel.loadMoodArtwork(item.params)
                                        }
                                        MoodCategoryCard(
                                            title = item.title,
                                            artworkUrl = moodArtwork[item.params],
                                        ) {
                                            navController.navigate(MoodDestination(item.params))
                                        }
                                    }
                                }
                                item(span = { GridItemSpan(maxLineSpan) }) {
                                    EndOfPage()
                                }
                            }
                        }
                    }
                }

                SearchUIType.SEARCH_RESULTS -> {
                    // Content area — chips now live in the blurred bar block above.
                    Column(modifier = Modifier.fillMaxSize()) {
                        PullToRefreshBox(
                            modifier = Modifier.fillMaxSize(),
                            state = pullToRefreshState,
                            onRefresh = { search(searchText.trim()) },
                            isRefreshing = uiState is SearchScreenUIState.Loading,
                            indicator = {
                                CenterLoadingPullToRefreshIndicator(
                                    state = pullToRefreshState,
                                    isRefreshing = uiState is SearchScreenUIState.Loading,
                                    // Anchored to the top of the box, which now starts under the
                                    // bar — without this offset the spinner sits behind the bar
                                    // and only its top sliver shows.
                                    modifier =
                                        Modifier
                                            .align(Alignment.TopCenter)
                                            .padding(top = searchBarHeight),
                                    maxDistance = PullToRefreshDefaults.PositionalThreshold - 5.dp,
                                )
                            },
                        ) {
                            Crossfade(
                                targetState = uiState,
                                animationSpec = motionScheme.fastEffectsSpec(),
                            ) { uiState ->
                                when (uiState) {
                                    is SearchScreenUIState.Loading -> {
                                        // Loading state — same top inset as the results list, or
                                        // the first shimmer row hides behind the bar and chips.
                                        LazyColumn(
                                            contentPadding =
                                                PaddingValues(
                                                    start = 12.dp,
                                                    end = 12.dp,
                                                    top = searchBarHeight + 8.dp,
                                                    bottom = 120.dp,
                                                ),
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            items(10, contentType = { "shimmer_row" }) { index ->
                                                Box(
                                                    modifier =
                                                        Modifier.animateItem(
                                                            fadeInSpec = motionScheme.fastEffectsSpec(),
                                                            fadeOutSpec = motionScheme.fastEffectsSpec(),
                                                            placementSpec = motionScheme.defaultSpatialSpec(),
                                                        ),
                                                ) {
                                                    ShimmerSearchItem(index = index)
                                                }
                                            }
                                        }
                                    }

                                    is SearchScreenUIState.Success -> {
                                        // Success state with results
                                        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                                            // Search Results List
                                            val currentResults =
                                                when (searchScreenState.searchType) {
                                                    SearchType.ALL -> searchScreenState.searchAllResult
                                                    SearchType.SONGS -> searchScreenState.searchSongsResult
                                                    SearchType.VIDEOS -> searchScreenState.searchVideosResult
                                                    SearchType.ALBUMS -> searchScreenState.searchAlbumsResult
                                                    SearchType.ARTISTS -> searchScreenState.searchArtistsResult
                                                    SearchType.PLAYLISTS -> searchScreenState.searchPlaylistsResult
                                                    SearchType.FEATURED_PLAYLISTS -> searchScreenState.searchFeaturedPlaylistsResult
                                                    SearchType.PODCASTS -> searchScreenState.searchPodcastsResult
                                                }

                                            Crossfade(
                                                targetState = currentResults.isNotEmpty(),
                                                animationSpec = motionScheme.fastEffectsSpec(),
                                            ) { hasResults ->
                                                if (hasResults) {
                                                    LazyColumn(
                                                        contentPadding =
                                                            PaddingValues(
                                                                start = 12.dp,
                                                                end = 12.dp,
                                                                top = searchBarHeight + 8.dp,
                                                                bottom = 120.dp,
                                                            ),
                                                        modifier = Modifier.widthIn(max = 800.dp).fillMaxWidth(),
                                                        state = resultsState,
                                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                                    ) {
                                                        itemsIndexed(
                                                            items = currentResults,
                                                            key = { index, result ->
                                                                when (result) {
                                                                    is SongsResult -> "song_${result.videoId}_$index"
                                                                    is VideosResult -> "video_${result.videoId}_$index"
                                                                    is AlbumsResult -> "album_${result.browseId}_$index"
                                                                    is ArtistsResult -> "artist_${result.browseId}_$index"
                                                                    is PlaylistsResult -> "playlist_${result.browseId}_$index"
                                                                    else -> "result_${result.hashCode()}_$index"
                                                                }
                                                            },
                                                            contentType = { _, _ -> "search_result_row" },
                                                        ) { index, result ->
                                                            SearchResultItemRow(
                                                                searchResult = result,
                                                                first = index == 0,
                                                                last = index == currentResults.lastIndex,
                                                                isPlaying =
                                                                    when (result) {
                                                                        is SongsResult -> result.videoId == currentVideoId
                                                                        is VideosResult -> result.videoId == currentVideoId
                                                                        else -> false
                                                                    },
                                                                selectionMode = selectionState.isActive,
                                                                isSelected =
                                                                    when (result) {
                                                                        is SongsResult -> selectionState.isSelected(result.videoId)
                                                                        is VideosResult -> selectionState.isSelected(result.videoId)
                                                                        else -> false
                                                                    },
                                                                onItemClick = {
                                                                    if (selectionState.isActive) {
                                                                        when (result) {
                                                                            is SongsResult -> selectionState.toggle(result.videoId)
                                                                            is VideosResult -> selectionState.toggle(result.videoId)
                                                                            else -> {}
                                                                        }
                                                                    } else {
                                                                        when (result) {
                                                                            is SongsResult -> {
                                                                                val firstTrack = result.toTrack()
                                                                                searchViewModel.setQueueData(
                                                                                    QueueData.Data(
                                                                                        listTracks = arrayListOf(firstTrack),
                                                                                        firstPlayedTrack = firstTrack,
                                                                                        playlistId = "RDAMVM${result.videoId}",
                                                                                        playlistName =
                                                                                            "\"${searchText}\" ${
                                                                                                getStringBlocking(
                                                                                                    Res.string.in_search,
                                                                                                )
                                                                                            }",
                                                                                        playlistType = PlaylistType.RADIO,
                                                                                        continuation = null,
                                                                                    ),
                                                                                )
                                                                                searchViewModel.loadMediaItem(firstTrack, Config.SONG_CLICK)
                                                                            }

                                                                            is VideosResult -> {
                                                                                val firstTrack = result.toTrack()
                                                                                searchViewModel.setQueueData(
                                                                                    QueueData.Data(
                                                                                        listTracks = arrayListOf(firstTrack),
                                                                                        firstPlayedTrack = firstTrack,
                                                                                        playlistId = "RDAMVM${result.videoId}",
                                                                                        playlistName =
                                                                                            "\"${searchText}\" ${
                                                                                                getStringBlocking(
                                                                                                    Res.string.in_search,
                                                                                                )
                                                                                            }",
                                                                                        playlistType = PlaylistType.RADIO,
                                                                                        continuation = null,
                                                                                    ),
                                                                                )
                                                                                searchViewModel.loadMediaItem(firstTrack, Config.VIDEO_CLICK)
                                                                            }

                                                                            is AlbumsResult -> {
                                                                                navController.navigate(
                                                                                    AlbumDestination(
                                                                                        result.browseId,
                                                                                    ),
                                                                                )
                                                                            }

                                                                            is ArtistsResult -> {
                                                                                navController.navigate(
                                                                                    ArtistDestination(
                                                                                        result.browseId,
                                                                                    ),
                                                                                )
                                                                            }

                                                                            is PlaylistsResult -> {
                                                                                if (result.resultType == "Podcast") {
                                                                                    navController.navigate(
                                                                                        PodcastDestination(
                                                                                            result.browseId,
                                                                                        ),
                                                                                    )
                                                                                } else {
                                                                                    navController.navigate(
                                                                                        PlaylistDestination(
                                                                                            result.browseId,
                                                                                        ),
                                                                                    )
                                                                                }
                                                                            }
                                                                        }
                                                                    }
                                                                },
                                                                onLongClick = {
                                                                    when (result) {
                                                                        is SongsResult -> selectionState.start(result.videoId)
                                                                        is VideosResult -> selectionState.start(result.videoId)
                                                                        else -> {}
                                                                    }
                                                                },
                                                                onMoreClick = {
                                                                    when (result) {
                                                                        is SongsResult -> onMoreClick(result.toTrack().toSongEntity())
                                                                        is VideosResult -> onMoreClick(result.toTrack().toSongEntity())
                                                                        else -> {}
                                                                    }
                                                                },
                                                                onPlayClick = {
                                                                    when (result) {
                                                                        is SongsResult -> {
                                                                            val firstTrack = result.toTrack()
                                                                            searchViewModel.setQueueData(
                                                                                QueueData.Data(
                                                                                    listTracks = arrayListOf(firstTrack),
                                                                                    firstPlayedTrack = firstTrack,
                                                                                    playlistId = "RDAMVM${result.videoId}",
                                                                                    playlistName =
                                                                                        "\"${searchText}\" ${
                                                                                            getStringBlocking(
                                                                                                Res.string.in_search,
                                                                                            )
                                                                                        }",
                                                                                    playlistType = PlaylistType.RADIO,
                                                                                    continuation = null,
                                                                                ),
                                                                            )
                                                                            searchViewModel.loadMediaItem(firstTrack, Config.SONG_CLICK)
                                                                        }

                                                                        is VideosResult -> {
                                                                            val firstTrack = result.toTrack()
                                                                            searchViewModel.setQueueData(
                                                                                QueueData.Data(
                                                                                    listTracks = arrayListOf(firstTrack),
                                                                                    firstPlayedTrack = firstTrack,
                                                                                    playlistId = "RDAMVM${result.videoId}",
                                                                                    playlistName =
                                                                                        "\"${searchText}\" ${
                                                                                            getStringBlocking(
                                                                                                Res.string.in_search,
                                                                                            )
                                                                                        }",
                                                                                    playlistType = PlaylistType.RADIO,
                                                                                    continuation = null,
                                                                                ),
                                                                            )
                                                                            searchViewModel.loadMediaItem(firstTrack, Config.VIDEO_CLICK)
                                                                        }

                                                                        else -> {}
                                                                    }
                                                                },
                                                                modifier =
                                                                    Modifier.animateItem(
                                                                        fadeInSpec = motionScheme.fastEffectsSpec(),
                                                                        fadeOutSpec = motionScheme.fastEffectsSpec(),
                                                                        placementSpec = motionScheme.defaultSpatialSpec(),
                                                                    ),
                                                            )
                                                        }
                                                    }
                                                } else {
                                                    CollectionState(
                                                        modifier = Modifier.fillMaxSize().padding(top = searchBarHeight),
                                                        icon = SimpIcons.Search,
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    is SearchScreenUIState.Error -> {
                                        CollectionState(
                                            modifier = Modifier.fillMaxSize().padding(top = searchBarHeight),
                                            onRetry = { search(searchText.trim()) },
                                        )
                                    }

                                    SearchScreenUIState.Empty -> {
                                        CollectionState(
                                            modifier = Modifier.fillMaxSize().padding(top = searchBarHeight),
                                            icon = SimpIcons.Search,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            }
        }
        val motionScheme = MaterialTheme.motionScheme

        // The field opens into a rounded search panel.
        val searchBarCorner by animateDpAsState(
            targetValue = if (isFocused) 18.dp else 30.dp,
            animationSpec = motionScheme.defaultSpatialSpec(),
            label = "searchBarCorner",
        )
        val searchBarPaddingHorizontal = 16.dp
        // M3 tonal container color transition
        val searchBarContainerColor by animateColorAsState(
            targetValue =
                if (isFocused) {
                    MaterialTheme.colorScheme.surfaceContainerHighest
                } else if (isPanelOpen) {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                } else if (!isContentAtTop) {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                } else {
                    MaterialTheme.colorScheme.surfaceContainer
                },
            animationSpec = motionScheme.fastEffectsSpec(),
            label = "searchBarContainerColor",
        )

        Column(
            modifier =
                Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .background(if (isContentAtTop) Color.Transparent else MaterialTheme.colorScheme.surface)
                    .onGloballyPositioned { searchBarHeightPx = it.size.height }
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(vertical = 10.dp),
        ) {
                AnimatedVisibility(visible = selectionState.isActive) {
                    SongSelectionTopAppBar(
                        state = selectionState,
                        onSelectAll = {
                            val visible =
                                when (searchScreenState.searchType) {
                                    SearchType.SONGS -> searchScreenState.searchSongsResult.map { it.videoId }
                                    SearchType.VIDEOS -> searchScreenState.searchVideosResult.map { it.videoId }
                                    SearchType.ALL ->
                                        searchScreenState.searchAllResult.mapNotNull {
                                            (it as? SongsResult)?.videoId ?: (it as? VideosResult)?.videoId
                                        }
                                    else -> emptyList()
                                }
                            selectionState.toggleSelectAll(visible)
                        },
                        onOpenActions = { showSelectionSheet = true },
                        containerColor = Color.Transparent,
                        // Zero here AND on the SearchBar below: the Column that holds them both consumes
                        // the status bar once, for the whole stack. Leaving it on either child reserves it
                        // a second time — which is the slab of padding this screen used to show.
                        windowInsets = WindowInsets(0),
                    )
                }
                // Material 3 SearchBar with motion physics
                SearchBar(
                    inputField = {
                        SearchBarDefaults.InputField(
                            query = searchText,
                            onQueryChange = { newText ->
                                searchText = newText
                                isSearchSubmitted = false
                                isExpanded = true
                            },
                            onSearch = ::submit,
                            expanded = false,
                            onExpandedChange = {},
                            enabled = true,
                            placeholder = {
                                // Animated placeholder text with M3 motion physics
                                AnimatedContent(
                                    targetState = currentPlaceholderIndex,
                                    transitionSpec = {
                                        (
                                            fadeIn(animationSpec = motionScheme.fastEffectsSpec()) +
                                                slideInVertically(animationSpec = motionScheme.defaultSpatialSpec()) { height -> height / 2 }
                                        ).togetherWith(
                                            fadeOut(animationSpec = motionScheme.fastEffectsSpec()) +
                                                slideOutVertically(animationSpec = motionScheme.defaultSpatialSpec()) { height -> -height / 2 },
                                        )
                                    },
                                    label = "placeholder_animation",
                                ) { index ->
                                    Text(
                                        text = placeholderTexts[index],
                                        style = typo().bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            },
                            leadingIcon = {
                                IconButton(onClick = {
                                    if (isPanelOpen) closeSearch() else edit("")
                                }) {
                                    Crossfade(isPanelOpen, animationSpec = motionScheme.fastEffectsSpec(), label = "Search navigation") { panelVisible ->
                                        Icon(
                                            imageVector = if (panelVisible) SimpIcons.ArrowBackIosNew else SimpIcons.Search,
                                            contentDescription = stringResource(if (panelVisible) Res.string.artist_back else Res.string.search),
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(if (panelVisible) 20.dp else 24.dp),
                                        )
                                    }
                                }
                            },
                            trailingIcon = {
                                if (searchText.isNotEmpty()) {
                                    IconButton(onClick = { edit("") }) {
                                        Icon(SimpIcons.Close, stringResource(Res.string.clear), tint = MaterialTheme.colorScheme.onSurface)
                                    }
                                } else if (!isPanelOpen && searchHistory.isNotEmpty()) {
                                    FilledTonalIconButton(onClick = { edit("") }) {
                                        Icon(SimpIcons.History, stringResource(Res.string.recent_queries))
                                    }
                                }
                            },
                        )
                    },
                    expanded = false,
                    onExpandedChange = {},
                    modifier =
                        Modifier
                            .widthIn(max = 720.dp)
                            .fillMaxWidth()
                            .align(Alignment.CenterHorizontally)
                            .padding(horizontal = searchBarPaddingHorizontal)
                            .focusRequester(focusRequester)
                            .onFocusChanged {
                                isFocused = it.isFocused
                                if (it.isFocused) {
                                    isPanelOpen = true
                                }
                            },
                    shape = RoundedCornerShape(searchBarCorner),
                    colors =
                        SearchBarDefaults.colors(
                            containerColor = searchBarContainerColor,
                        ),
                    // See the note on SongSelectionTopAppBar above — the Column owns the status-bar inset.
                    windowInsets = WindowInsets(0),
                    content = {},
                )
                // Let people pick a category before submitting a query.
                AnimatedVisibility(
                    visible = searchUIType != SearchUIType.EMPTY,
                    enter = fadeIn(motionScheme.fastEffectsSpec()) + expandVertically(motionScheme.defaultSpatialSpec()),
                    exit =
                        fadeOut(animationSpec = tween(durationMillis = 160)) +
                            shrinkVertically(animationSpec = motionScheme.defaultSpatialSpec()),
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                ) {
                    ExpressiveSearchButtonGroup(
                        selectedType = searchScreenState.searchType,
                        onSelectType = { category ->
                            if (category != searchScreenState.searchType) {
                                searchViewModel.setSearchType(category)
                                if (isSearchSubmitted) search(searchText.trim(), category)
                            }
                        },
                        scrollState = chipRowState,
                        modifier =
                            Modifier
                                .widthIn(max = 720.dp)
                                .padding(top = 4.dp),
                    )
                }
            }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SuggestItemRow(
    searchResult: SearchResultType,
    onItemClick: (SearchResultType) -> Unit,
    first: Boolean,
    last: Boolean,
    modifier: Modifier = Modifier,
) {
    val motionScheme = MaterialTheme.motionScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = motionScheme.fastSpatialSpec(),
    )

    val url =
        when (searchResult) {
            is SongsResult -> {
                searchResult.thumbnails?.lastOrNull()?.url
            }

            is AlbumsResult -> {
                searchResult.thumbnails.lastOrNull()?.url
            }

            is ArtistsResult -> {
                searchResult.thumbnails.lastOrNull()?.url
            }

            is PlaylistsResult -> {
                searchResult.thumbnails.lastOrNull()?.url
            }

            is VideosResult -> {
                searchResult.thumbnails?.lastOrNull()?.url
            }

            else -> {
                null
            }
        }

    val title =
        when (searchResult) {
            is SongsResult -> {
                searchResult.title
            }

            is AlbumsResult -> {
                searchResult.title
            }

            is ArtistsResult -> {
                searchResult.artist
            }

            is PlaylistsResult -> {
                searchResult.title
            }

            is VideosResult -> {
                searchResult.title
            }

            else -> {
                null
            }
        } ?: "Unknown"

    val subtitle =
        when (searchResult) {
            is SongsResult -> searchResult.artists?.map { it.name }?.connectArtists()
            is AlbumsResult -> searchResult.artists.map { it.name }.connectArtists()
            is PlaylistsResult -> searchResult.author.ifEmpty { "YouTube Music" }
            is ArtistsResult -> null
            is VideosResult -> searchResult.artists?.map { it.name }?.connectArtists()
            else -> null
        } ?: ""

    val badgeText =
        when (searchResult) {
            is SongsResult -> stringResource(Res.string.song)
            is ArtistsResult -> stringResource(Res.string.artists)
            is AlbumsResult -> stringResource(Res.string.album)
            is PlaylistsResult -> stringResource(Res.string.playlist)
            is VideosResult -> stringResource(Res.string.videos)
            else -> null
        }

    val isPlayable = searchResult is SongsResult || searchResult is VideosResult

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clip(searchRowShape(first, last, isPressed))
                .background(if (isPressed) MaterialTheme.colorScheme.surfaceContainerHighest else MaterialTheme.colorScheme.surfaceContainer)
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(),
                    onClick = { onItemClick(searchResult) },
                )
                .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier
                    .size(52.dp)
                    .clip(
                        if (searchResult is ArtistsResult) {
                            CircleShape
                        } else {
                            RoundedCornerShape(12.dp)
                        },
                    ),
        ) {
            AsyncImage(
                model =
                    ImageRequest
                        .Builder(LocalPlatformContext.current)
                        .data(url)
                        .diskCachePolicy(CachePolicy.ENABLED)
                        .diskCacheKey(url)
                        .crossfade(true)
                        .build(),
                placeholder = rememberHolderPainter(),
                error = rememberHolderPainter(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }

        Column(
            modifier =
                Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp),
        ) {
            if (badgeText != null) {
                Box(
                    modifier =
                        Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.secondaryContainer)
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = badgeText,
                        style = typo().labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
            }

            Text(
                text = title,
                style = typo().titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            if (subtitle.isNotEmpty()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = typo().bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        if (isPlayable) {
            Box(
                modifier =
                    Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = SimpIcons.PlayArrow,
                    contentDescription = "Play",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(20.dp),
                )
            }
        } else {
            Box(
                modifier =
                    Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = SimpIcons.ArrowForwardIos,
                    contentDescription = "Open",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun SearchResultItemRow(
    searchResult: SearchResultType,
    isPlaying: Boolean,
    selectionMode: Boolean,
    isSelected: Boolean,
    onItemClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    onMoreClick: (() -> Unit)? = null,
    onPlayClick: (() -> Unit)? = null,
    first: Boolean,
    last: Boolean,
    modifier: Modifier = Modifier,
) {
    val motionScheme = MaterialTheme.motionScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        animationSpec = motionScheme.fastSpatialSpec(),
    )

    val url =
        when (searchResult) {
            is SongsResult -> searchResult.thumbnails?.lastOrNull()?.url
            is AlbumsResult -> searchResult.thumbnails.lastOrNull()?.url
            is ArtistsResult -> searchResult.thumbnails.lastOrNull()?.url
            is PlaylistsResult -> searchResult.thumbnails.lastOrNull()?.url
            is VideosResult -> searchResult.thumbnails?.lastOrNull()?.url
            else -> null
        }

    val title =
        when (searchResult) {
            is SongsResult -> searchResult.title
            is AlbumsResult -> searchResult.title
            is ArtistsResult -> searchResult.artist
            is PlaylistsResult -> searchResult.title
            is VideosResult -> searchResult.title
            else -> null
        } ?: "Unknown"

    val subtitle =
        when (searchResult) {
            is SongsResult -> searchResult.artists?.map { it.name }?.connectArtists()
            is AlbumsResult -> searchResult.artists.map { it.name }.connectArtists()
            is PlaylistsResult -> searchResult.author.ifEmpty { "YouTube Music" }
            is ArtistsResult -> null
            is VideosResult -> searchResult.artists?.map { it.name }?.connectArtists()
            else -> null
        } ?: ""

    val badgeText =
        when (searchResult) {
            is SongsResult -> stringResource(Res.string.song)
            is ArtistsResult -> stringResource(Res.string.artists)
            is AlbumsResult -> stringResource(Res.string.album)
            is PlaylistsResult -> {
                if (searchResult.resultType == "Podcast") {
                    stringResource(Res.string.podcasts)
                } else {
                    stringResource(Res.string.playlist)
                }
            }
            is VideosResult -> stringResource(Res.string.videos)
            else -> null
        }

    val isPlayable = searchResult is SongsResult || searchResult is VideosResult

    val colors = MaterialTheme.colorScheme
    val containerColor by animateColorAsState(
        when {
            isSelected -> colors.primaryContainer
            isPlaying -> colors.secondaryContainer
            isPressed -> colors.surfaceContainerHighest
            else -> colors.surfaceContainer
        },
        animationSpec = motionScheme.fastEffectsSpec(),
        label = "Search result",
    )
    val titleColor = when {
        isSelected -> colors.onPrimaryContainer
        isPlaying -> colors.onSecondaryContainer
        else -> colors.onSurface
    }

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clip(searchRowShape(first, last, isPressed || isSelected || isPlaying))
                .background(containerColor)
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = ripple(),
                    onClick = onItemClick,
                    onLongClick = onLongClick,
                )
                .padding(start = 12.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AnimatedVisibility(
            visible = selectionMode,
            enter = fadeIn(motionScheme.fastEffectsSpec()) + expandHorizontally(motionScheme.fastSpatialSpec()),
            exit = fadeOut(motionScheme.fastEffectsSpec()) + shrinkHorizontally(motionScheme.fastSpatialSpec()),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier =
                        Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                            .border(
                                width = 2.dp,
                                color =
                                    if (isSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                    },
                                shape = CircleShape,
                            ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = SimpIcons.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
            }
        }

        Box(
            modifier =
                Modifier
                    .size(54.dp)
                    .clip(
                        if (searchResult is ArtistsResult) {
                            CircleShape
                        } else {
                            RoundedCornerShape(12.dp)
                        },
                    ),
            contentAlignment = Alignment.Center,
        ) {
            AsyncImage(
                model =
                    ImageRequest
                        .Builder(LocalPlatformContext.current)
                        .data(url)
                        .diskCachePolicy(CachePolicy.ENABLED)
                        .diskCacheKey(url)
                        .crossfade(true)
                        .build(),
                placeholder = rememberHolderPainter(),
                error = rememberHolderPainter(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            if (isPlaying) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.45f)),
                    contentAlignment = Alignment.Center,
                ) {
                    AudioPlayingIndicator(
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier =
                Modifier
                    .weight(1f)
                    .padding(vertical = 2.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = title,
                style = typo().titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (badgeText != null) {
                    Box(
                        modifier =
                            Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(MaterialTheme.colorScheme.secondaryContainer)
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = badgeText,
                            style = typo().labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                }
                if (subtitle.isNotEmpty()) {
                    Text(
                        text = subtitle,
                        style = typo().bodyMedium,
                        color = if (isSelected || isPlaying) titleColor else colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        if (!selectionMode) {
            if (isPlayable) {
                if (onPlayClick != null) {
                    Box(
                        modifier =
                            Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .clickable(role = androidx.compose.ui.semantics.Role.Button, onClick = onPlayClick),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = SimpIcons.PlayArrow,
                            contentDescription = stringResource(Res.string.player_play),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                if (onMoreClick != null) {
                    IconButton(
                        onClick = onMoreClick,
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(
                            imageVector = SimpIcons.MoreVert,
                            contentDescription = stringResource(Res.string.more),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            } else {
                Box(
                    modifier =
                        Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = SimpIcons.ArrowForwardIos,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

enum class SearchUIType {
    EMPTY,
    SEARCH_HISTORY,
    SEARCH_SUGGESTIONS,
    SEARCH_RESULTS,
}