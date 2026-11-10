package com.maxrave.simpmusic.ui.screen.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.SnapLayoutInfoProvider
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import kotlinx.coroutines.flow.distinctUntilChanged
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.kmpalette.loader.rememberNetworkLoader
import com.kmpalette.rememberDominantColorState
import com.maxrave.common.CHART_SUPPORTED_COUNTRY
import com.maxrave.common.Config
import com.maxrave.domain.data.model.browse.album.Track
import com.maxrave.domain.data.model.home.HomeItem
import com.maxrave.domain.data.model.home.chart.Chart
import com.maxrave.domain.data.model.mood.Mood
import com.maxrave.domain.mediaservice.handler.PlaylistType
import com.maxrave.domain.mediaservice.handler.QueueData
import com.maxrave.domain.utils.addThumbnails
import com.maxrave.domain.utils.toSongEntity
import com.maxrave.domain.utils.toTrack
import com.maxrave.logger.Logger
import com.maxrave.simpmusic.Platform
import com.maxrave.simpmusic.expect.ui.HorizontalScrollBar
import com.maxrave.simpmusic.extension.isScrollingUp
import com.maxrave.simpmusic.extension.rgbFactor
import com.maxrave.simpmusic.extension.smoothScrimBrush
import com.maxrave.simpmusic.getPlatform
import com.maxrave.simpmusic.ui.component.CenterLoadingBox
import com.maxrave.simpmusic.ui.component.CenterLoadingPullToRefreshIndicator
import com.maxrave.simpmusic.ui.component.DropdownButton
import com.maxrave.simpmusic.ui.component.EndOfPage
import com.maxrave.simpmusic.ui.component.ExpressiveHomeButtonGroup
import com.maxrave.simpmusic.ui.component.HomeItem
import com.maxrave.simpmusic.ui.component.HomeItemContentPlaylist
import com.maxrave.simpmusic.ui.component.HomeShimmer
import com.maxrave.simpmusic.ui.component.ItemArtistChart
import com.maxrave.simpmusic.ui.component.ListenTogetherIconButton
import com.maxrave.simpmusic.ui.component.MoodMomentAndGenreHomeItem
import com.maxrave.simpmusic.ui.component.NowPlayingBottomSheet
import com.maxrave.simpmusic.ui.component.OfflineErrorState
import com.maxrave.simpmusic.ui.component.QuickPicksItem
import com.maxrave.simpmusic.ui.component.ShareSavedLyricsDialog
import com.maxrave.simpmusic.ui.component.expressive.PlaylistHeaderGroupButton
import com.maxrave.simpmusic.ui.component.rememberHolderPainter
import com.maxrave.simpmusic.ui.icon.Groups
import com.maxrave.simpmusic.ui.icon.History
import com.maxrave.simpmusic.ui.icon.ArrowForwardIos
import com.maxrave.simpmusic.ui.icon.Notifications
import com.maxrave.simpmusic.ui.icon.Settings
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.navigation.destination.home.HomeDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.ListenTogetherDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.MoodDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.NotificationDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.RecentlySongsDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.SettingsDestination
import com.maxrave.simpmusic.ui.navigation.destination.library.LibraryDynamicPlaylistDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.ArtistDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.PlaylistDestination
import com.maxrave.simpmusic.ui.navigation.destination.login.LoginDestination
import com.maxrave.simpmusic.ui.screen.library.LibraryDynamicPlaylistType
import com.maxrave.simpmusic.ui.theme.desktopPanelDark
import com.maxrave.simpmusic.ui.theme.typo
import com.maxrave.simpmusic.viewModel.HomeViewModel
import com.maxrave.simpmusic.viewModel.ListState
import com.maxrave.simpmusic.viewModel.SharedViewModel

import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazePerformanceMode
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.http.Url
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.all
import simpmusic.composeapp.generated.resources.app_name
import simpmusic.composeapp.generated.resources.cancel
import simpmusic.composeapp.generated.resources.chart
import simpmusic.composeapp.generated.resources.commute
import simpmusic.composeapp.generated.resources.do_not_show_again
import simpmusic.composeapp.generated.resources.energize
import simpmusic.composeapp.generated.resources.feel_good
import simpmusic.composeapp.generated.resources.focus
import simpmusic.composeapp.generated.resources.go_to_log_in_page
import simpmusic.composeapp.generated.resources.google_sans_flex_home_black_italic
import simpmusic.composeapp.generated.resources.home
import simpmusic.composeapp.generated.resources.home_next_quick_picks
import simpmusic.composeapp.generated.resources.home_previous_quick_picks
import simpmusic.composeapp.generated.resources.log_in_warning
import simpmusic.composeapp.generated.resources.party
import simpmusic.composeapp.generated.resources.quick_picks
import simpmusic.composeapp.generated.resources.relax
import simpmusic.composeapp.generated.resources.romance
import simpmusic.composeapp.generated.resources.sad
import simpmusic.composeapp.generated.resources.sleep
import simpmusic.composeapp.generated.resources.top_artists
import simpmusic.composeapp.generated.resources.warning
import simpmusic.composeapp.generated.resources.welcome_back
import simpmusic.composeapp.generated.resources.workout
import simpmusic.composeapp.generated.resources.you

@OptIn(ExperimentalMaterial3Api::class)
@ExperimentalFoundationApi
@Composable
fun HomeScreen(
    onScrolling: (onTop: Boolean) -> Unit = {},
    viewModel: HomeViewModel =
        koinViewModel(),
    sharedViewModel: SharedViewModel =
        koinInject(),
    navController: NavController,
) {
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberLazyListState()
    val headerHazeState = rememberHazeState()
    val isScrollingUp by scrollState.isScrollingUp()
    val isHeaderScrolled by remember(scrollState) {
        derivedStateOf {
            scrollState.firstVisibleItemIndex != 0 || scrollState.firstVisibleItemScrollOffset != 0
        }
    }
    var heroRevealOffsetPx by remember { mutableIntStateOf(Int.MAX_VALUE) }
    val isHeroScrolled by remember(scrollState) {
        derivedStateOf {
            scrollState.firstVisibleItemIndex != 0 ||
                scrollState.firstVisibleItemScrollOffset > heroRevealOffsetPx
        }
    }
    val headerBlurAlpha = animateFloatAsState(
        targetValue = if (isHeaderScrolled) 1f else 0f,
        animationSpec = tween(300),
        label = "Home header blur",
    )
    val accountInfo by viewModel.accountInfo.collectAsStateWithLifecycle()
    val recentSongs by viewModel.recentSongs.collectAsStateWithLifecycle()
    val nowPlayingState by sharedViewModel.nowPlayingState.collectAsStateWithLifecycle()
    val homeData by viewModel.homeItemList.collectAsStateWithLifecycle()
    val newRelease by viewModel.newRelease.collectAsStateWithLifecycle()
    val chart by viewModel.chart.collectAsStateWithLifecycle()
    val moodMomentAndGenre by viewModel.exploreMoodItem.collectAsStateWithLifecycle()
    val chartLoading by viewModel.loadingChart.collectAsStateWithLifecycle()
    val loading by viewModel.loading.collectAsStateWithLifecycle()
    val showPersistentHeader = loading || homeData.isEmpty() || (isHeroScrolled && isScrollingUp)
    val filterBarHeight by animateDpAsState(
        targetValue = if (showPersistentHeader) 56.dp else 0.dp,
        animationSpec = tween(300),
        label = "Home filter height",
    )
    var accountShow by rememberSaveable {
        mutableStateOf(false)
    }
    val regionChart by viewModel.regionCodeChart.collectAsStateWithLifecycle()
    val reloadDestination by sharedViewModel.reloadDestination.collectAsStateWithLifecycle()
    val pullToRefreshState = rememberPullToRefreshState()
    var isRefreshing by remember { mutableStateOf(false) }
    val chipRowState = rememberScrollState()
    val params by viewModel.params.collectAsStateWithLifecycle()
    val homeListState by viewModel.homeListState.collectAsStateWithLifecycle()
    val continuation by viewModel.continuation.collectAsStateWithLifecycle()

    val shouldShowLogInAlert by viewModel.showLogInAlert.collectAsStateWithLifecycle()

    val openAppTime by sharedViewModel.openAppTime.collectAsStateWithLifecycle()
    val shareLyricsPermissions by sharedViewModel.shareSavedLyrics.collectAsStateWithLifecycle()

    val backgroundColor = MaterialTheme.colorScheme.background
    val isLightTheme = backgroundColor.luminance() > 0.5f
    // What is ACTUALLY painted behind this screen. The desktop shell wraps content in a rounded
    // panel (App.kt: surfaceContainer on light, desktopPanelDark on dark) — deliberately not
    // colorScheme.background — so a gradient tail aimed at colorScheme.background ends on the
    // wrong colour and draws a seam where the first item stops. Same light check as App.kt's
    // isLightScheme.
    val pageBackground =
        if (getPlatform() == Platform.Desktop) {
            if (isLightTheme) MaterialTheme.colorScheme.surfaceContainer else desktopPanelDark
        } else {
            backgroundColor
        }
    val headerFadeHeight = 32.dp
    val headerFadeHeightPx = with(LocalDensity.current) { headerFadeHeight.roundToPx().toFloat() }
    val headerBlurMask = remember(headerFadeHeightPx) {
        object : ShaderBrush() {
            override fun createShader(size: Size): Shader {
                val paint = Paint()
                smoothScrimBrush(
                    from = Color.Black,
                    to = Color.Black.copy(alpha = 0f),
                    startY = (size.height - headerFadeHeightPx).coerceAtLeast(0f),
                    endY = size.height,
                ).applyTo(size, paint, 1f)
                return requireNotNull(paint.shader)
            }
        }
    }
    // Haze observes opacity without rebuilding the screen/style on every animation frame.
    val headerBlurStyle = remember(pageBackground, headerBlurMask) {
        HazeBlurStyle {
            blurEnabled(true)
            blurRadius(24.dp)
            backgroundColor(pageBackground)
            val tint = HazeColorEffect.tint(pageBackground.copy(alpha = 0.2f))
            colorEffects(listOf(tint))
            fallbackColorEffect(tint)
            mask(headerBlurMask)
            alpha(headerBlurAlpha.value)
        }
    }
    var topHeaderColor by remember {
        mutableStateOf(backgroundColor)
    }
    val animatedColor by animateColorAsState(topHeaderColor, tween(500))
    val mainHomeThumbnail by viewModel.mainHomeThumbnail.collectAsStateWithLifecycle()
    val networkLoader = rememberNetworkLoader(remember { HttpClient(CIO) })
    val dominantColorState =
        rememberDominantColorState(
            defaultColor = backgroundColor,
            defaultOnColor = backgroundColor,
            loader = networkLoader,
        )

    LaunchedEffect(mainHomeThumbnail) {
        mainHomeThumbnail?.let {
            dominantColorState.updateFrom(Url(it))
        }
    }

    LaunchedEffect(dominantColorState, isLightTheme) {
        snapshotFlow { dominantColorState.color }.collect {
            // Light theme: pull the artwork color toward white for a soft pastel header;
            // dark theme keeps the original darkened tone.
            topHeaderColor = if (isLightTheme) lerp(it, Color.White, 0.85f) else it.rgbFactor(0.3f)
        }
    }

    var showRequestShareLyricsPermissions by rememberSaveable {
        mutableStateOf(false)
    }

    var topAppBarHeightPx by rememberSaveable {
        mutableIntStateOf(0)
    }


    LaunchedEffect(scrollState) {
        snapshotFlow { if (scrollState.firstVisibleItemIndex <= 1) true else isScrollingUp }
            .distinctUntilChanged()
            .collect {
                onScrolling.invoke(it)
            }
    }

    val onRefresh: () -> Unit = {
        isRefreshing = true
        viewModel.getRecentSongs()
        viewModel.getHomeItemList(params)
        Logger.w("HomeScreen", "onRefresh")
    }
    LaunchedEffect(nowPlayingState?.songEntity?.videoId) {
        if (nowPlayingState?.songEntity?.videoId != null) viewModel.getRecentSongs()
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.getRecentSongs()
    }
    LaunchedEffect(key1 = reloadDestination) {
        if (reloadDestination == HomeDestination::class) {
            if (scrollState.firstVisibleItemIndex > 1) {
                Logger.w("HomeScreen", "scrollState.firstVisibleItemIndex: ${scrollState.firstVisibleItemIndex}")
                scrollState.animateScrollToItem(0)
                sharedViewModel.reloadDestinationDone()
            } else {
                Logger.w("HomeScreen", "scrollState.firstVisibleItemIndex: ${scrollState.firstVisibleItemIndex}")
                onRefresh.invoke()
            }
        }
    }
    LaunchedEffect(key1 = loading) {
        if (!loading) {
            isRefreshing = false
            sharedViewModel.reloadDestinationDone()
            coroutineScope.launch {
                pullToRefreshState.animateToHidden()
            }
        }
    }
    LaunchedEffect(key1 = homeData) {
        accountShow = homeData.find { it.subtitle == accountInfo?.first } == null
    }
    LaunchedEffect(openAppTime, shareLyricsPermissions) {
        Logger.w("HomeScreen", "openAppTime: $openAppTime, shareLyricsPermissions: $shareLyricsPermissions")
        if ((openAppTime == 1 || openAppTime % 15 == 0) && openAppTime <= 60 && !shareLyricsPermissions) {
            showRequestShareLyricsPermissions = true
        } else {
            showRequestShareLyricsPermissions = false
        }
    }

    val shouldStartPaginate =
        remember {
            derivedStateOf {
                homeListState != ListState.PAGINATION_EXHAUST &&
                    (
                        scrollState.layoutInfo.visibleItemsInfo
                            .lastOrNull()
                            ?.index ?: -9
                    ) >= (scrollState.layoutInfo.totalItemsCount - 1)
            }
        }

    LaunchedEffect(key1 = shouldStartPaginate.value) {
        Logger.d("HomeScreen", "shouldStartPaginate: ${shouldStartPaginate.value}")
        Logger.d("HomeScreen", "homeListState: $homeListState")
        Logger.d("HomeScreen", "Continuation: $continuation")
        if (shouldStartPaginate.value && homeListState == ListState.IDLE) {
            viewModel.getContinueHomeItem(
                continuation,
            )
        }
    }

//    if (shouldShowGetDataSyncIdBottomSheet) {
//        GetDataSyncIdBottomSheet(
//            cookie = youTubeCookie,
//            onDismissRequest = {
//                shouldShowGetDataSyncIdBottomSheet = false,
//            },
//        )
//    }

    if (showRequestShareLyricsPermissions) {
        ShareSavedLyricsDialog(
            onDismissRequest = {
                showRequestShareLyricsPermissions = false
                sharedViewModel.onDoneReview(
                    isDismissOnly = true,
                )
            },
            onConfirm = { contributor ->
                sharedViewModel.onDoneRequestingShareLyrics(
                    contributor,
                )
            },
        )
    }

    if (shouldShowLogInAlert) {
        var doNotShowAgain by rememberSaveable {
            mutableStateOf(false)
        }
        AlertDialog(
            title = {
                Text(stringResource(Res.string.warning))
            },
            text = {
                Column {
                    Text(text = stringResource(Res.string.log_in_warning))
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier =
                            Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    doNotShowAgain = !doNotShowAgain
                                }.fillMaxWidth(),
                    ) {
                        Checkbox(
                            checked = doNotShowAgain,
                            onCheckedChange = {
                                doNotShowAgain = it
                            },
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(stringResource(Res.string.do_not_show_again))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.doneShowLogInAlert(doNotShowAgain)
                    navController.navigate(LoginDestination)
                }) {
                    Text(stringResource(Res.string.go_to_log_in_page))
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    viewModel.doneShowLogInAlert(doNotShowAgain)
                }) {
                    Text(stringResource(Res.string.cancel))
                }
            },
            onDismissRequest = {
                viewModel.doneShowLogInAlert()
            },
        )
    }

    Box {
        PullToRefreshBox(
            modifier = Modifier.hazeSource(headerHazeState),
            state = pullToRefreshState,
            onRefresh = onRefresh,
            isRefreshing = isRefreshing,
            indicator = {
                CenterLoadingPullToRefreshIndicator(
                    state = pullToRefreshState,
                    isRefreshing = isRefreshing,
                    modifier =
                        Modifier
                            .align(Alignment.TopCenter)
                            .padding(
                                top =
                                    with(LocalDensity.current) {
                                        topAppBarHeightPx.toDp()
                                    },
                            ),
                    maxDistance = PullToRefreshDefaults.PositionalThreshold,
                )
            },
        ) {
            Crossfade(targetState = loading, label = "Home Shimmer") { loading ->
                if (!loading) {
                    if (homeData.isEmpty()) {
                        OfflineErrorState(
                            onRetry = onRefresh,
                            onOpenDownloaded = {
                                navController.navigate(
                                    LibraryDynamicPlaylistDestination(
                                        type = LibraryDynamicPlaylistType.Downloaded.toStringParams(),
                                    ),
                                )
                            },
                        )
                        return@Crossfade
                    }
                    val quickPicksTitle = stringResource(Res.string.quick_picks)
                    val quickPicksShelves = homeData.filter { it.title == quickPicksTitle }
                    val quickPicks = quickPicksShelves.firstOrNull()?.copy(
                        contents = quickPicksShelves.flatMap { it.contents },
                    )
                    val recommendations = homeData.filter { it.title != quickPicksTitle }
                    val heroContent =
                        remember(quickPicks, recommendations) {
                            (
                                quickPicks?.contents.orEmpty() +
                                    recommendations.flatMap { it.contents }
                            ).filterNotNull().firstOrNull { !it.videoId.isNullOrBlank() }
                        }
                    val heroArtworkUrls =
                        remember(recentSongs) {
                            recentSongs
                                .mapNotNull { it.thumbnails?.takeIf(String::isNotBlank) }
                                .take(4)
                        }
                    val heroSubtitle =
                        remember(recentSongs) {
                            recentSongs.firstOrNull()?.let { song ->
                                song.artistName.orEmpty().joinToString(", ").ifBlank { song.title }
                            } ?: "Recently played"
                        }
                    LazyColumn(
                        state = scrollState,
                        verticalArrangement = Arrangement.spacedBy(24.dp),
                    ) {
                        item(key = "home_intro") {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                YourMixHero(
                                    subtitle = heroSubtitle,
                                    artworkUrls = heroArtworkUrls,
                                    accountImageUrl = accountInfo?.second,
                                    playEnabled = heroContent != null,
                                    onPlay = {
                                        if (heroContent != null) {
                                            val rawTrack = heroContent.toTrack()
                                            val track =
                                                if (rawTrack.thumbnails.isNullOrEmpty()) {
                                                    rawTrack.addThumbnails()
                                                } else {
                                                    rawTrack
                                                }
                                            viewModel.setQueueData(
                                                QueueData.Data(
                                                    listTracks = arrayListOf(track),
                                                    firstPlayedTrack = track,
                                                    playlistId = "RDAMVM${heroContent.videoId}",
                                                    playlistName = "\"${heroContent.title}\" Radio",
                                                    playlistType = PlaylistType.RADIO,
                                                    continuation = null,
                                                ),
                                            )
                                            viewModel.loadMediaItem(track, type = Config.SONG_CLICK)
                                        }
                                    },
                                    onOpenProfile = {
                                        navController.navigate(LoginDestination)
                                    },
                                    onOpenMenu = {
                                        navController.navigate(RecentlySongsDestination)
                                    },
                                    onOpenSettings = {
                                        navController.navigate(SettingsDestination)
                                    },
                                    modifier =
                                        Modifier.onGloballyPositioned { coordinates ->
                                            heroRevealOffsetPx = (coordinates.size.height * 0.8f).toInt()
                                        },
                                )
                                Column(
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(animatedColor.copy(alpha = 0.45f), pageBackground),
                                                ),
                                            ).padding(horizontal = 16.dp, vertical = 16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    if (accountInfo != null && accountShow) {
                                        AccountLayout(
                                            accountName = accountInfo?.first ?: "",
                                            url = accountInfo?.second ?: "",
                                        )
                                    }
                                    quickPicks?.let {
                                        QuickPicks(
                                            homeItem = it,
                                            navController = navController,
                                            viewModel = viewModel,
                                        )
                                    }
                                }
                            }
                        }
                        itemsIndexed(
                            recommendations.take(3),
                            key = { index, item -> "home_${item.title}_${item.channelId}_$index" },
                            contentType = { _, _ -> "home_shelf" },
                        ) { _, item ->
                            HomeItem(homeViewModel = viewModel, navController = navController, data = item)
                        }
                        // Discovery stays reachable even when YouTube has more recommendation pages.
                        itemsIndexed(newRelease, key = { index, item -> "release_${item.title}_${item.channelId}_$index" }) { _, item ->
                            HomeItem(homeViewModel = viewModel, navController = navController, data = item)
                        }
                        if (moodMomentAndGenre?.sections?.any { it.items.isNotEmpty() } == true) {
                            item(key = "home_moods") {
                                moodMomentAndGenre?.let {
                                    MoodMomentAndGenre(mood = it, navController = navController)
                                }
                            }
                        }
                        if (regionChart != null || chart != null || chartLoading) {
                            item(key = "home_charts") {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        ChartTitle()
                                        Crossfade(targetState = regionChart) {
                                            if (it != null) {
                                                DropdownButton(
                                                    items = CHART_SUPPORTED_COUNTRY.itemsData.toList(),
                                                    defaultSelected =
                                                        CHART_SUPPORTED_COUNTRY.itemsData.getOrNull(
                                                            CHART_SUPPORTED_COUNTRY.items.indexOf(it),
                                                        )
                                                            ?: CHART_SUPPORTED_COUNTRY.itemsData[1],
                                                ) {
                                                    viewModel.exploreChart(
                                                        CHART_SUPPORTED_COUNTRY.items[
                                                            CHART_SUPPORTED_COUNTRY.itemsData.indexOf(
                                                                it,
                                                            ),
                                                        ],
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    Crossfade(targetState = chartLoading, label = "Chart") { loading ->
                                        if (!loading) {
                                            chart?.let {
                                                ChartData(chart = it, navController = navController)
                                            }
                                        } else {
                                            CenterLoadingBox(Modifier.fillMaxWidth().height(240.dp))
                                        }
                                    }
                                }
                            }
                        }
                        itemsIndexed(
                            recommendations.drop(3),
                            key = { index, item -> "home_${item.title}_${item.channelId}_${index + 3}" },
                            contentType = { _, _ -> "home_shelf" },
                        ) { _, item ->
                            HomeItem(homeViewModel = viewModel, navController = navController, data = item)
                        }
                        item(key = "home_pagination") {
                            AnimatedVisibility(
                                homeListState == ListState.PAGINATING,
                                enter = fadeIn() + expandVertically(),
                                exit = fadeOut() + shrinkVertically(),
                            ) {
                                CenterLoadingBox(Modifier.fillMaxWidth().height(160.dp))
                            }
                        }
                        item(key = "home_end") {
                            EndOfPage()
                        }
                    }
                } else {
                    Column {
                        Spacer(
                            Modifier.height(
                                with(LocalDensity.current) {
                                    topAppBarHeightPx.toDp()
                                },
                            ),
                        )
                        HomeShimmer()
                    }
                }
            }
        }
        // Persistent header backdrop: animate its opacity, never replace the controls or blur node.
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .hazeBlur(
                    input = HazeInput.Sources(headerHazeState),
                    style = headerBlurStyle,
                    // Keep sampling fixed; changing resolution can worsen Android blur shimmer.
                    performanceMode = HazePerformanceMode.Quality,
                ),
        ) {
            Column(
                modifier = Modifier
                    .onGloballyPositioned { coordinates ->
                        topAppBarHeightPx = coordinates.size.height
                    }
                    // The status-bar region must not shrink/fade with the title row.
                    .windowInsetsPadding(WindowInsets.statusBars.only(WindowInsetsSides.Top)),
            ) {
                AnimatedVisibility(
                    visible = showPersistentHeader,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    HomeTopAppBar(navController)
                }
                ExpressiveHomeButtonGroup(
                    selectedParam = params,
                    isLoading = loading,
                    onSelectParam = { newParam ->
                        viewModel.setParams(newParam)
                    },
                    scrollState = chipRowState,
                    modifier = Modifier.fillMaxWidth().height(filterBarHeight).clipToBounds(),
                )
            }
            // Extend the same backdrop without changing scrolling-content spacing.
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(headerFadeHeight),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeTopAppBar(navController: NavController) {
    // Baked 900/-10 axes keep this title independent of runtime variable-font support.
    val googleSansDisplay =
        FontFamily(
            Font(
                resource = Res.font.google_sans_flex_home_black_italic,
                weight = FontWeight.Black,
                style = FontStyle.Italic,
            ),
        )

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .windowInsetsPadding(
                    TopAppBarDefaults.windowInsets.exclude(
                        TopAppBarDefaults.windowInsets.only(WindowInsetsSides.Start),
                    ),
                )
                .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(Res.string.home),
            style =
                TextStyle(
                    fontFamily = googleSansDisplay,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    fontSynthesis = FontSynthesis.None,
                    fontSize = 32.sp,
                    letterSpacing = (-0.8).sp,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
            autoSize = TextAutoSize.StepBased(minFontSize = 12.sp, maxFontSize = 32.sp),
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip,
            modifier = Modifier.weight(1f, fill = false).padding(vertical = 4.dp),
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            PlaylistHeaderGroupButton(
                contentDescription = "Notifications",
                onClick = {
                    navController.navigate(NotificationDestination)
                },
                isFirst = true,
                isLast = false,
            ) {
                Icon(
                    imageVector = SimpIcons.Notifications,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                )
            }
            PlaylistHeaderGroupButton(
                contentDescription = "History",
                onClick = {
                    navController.navigate(RecentlySongsDestination)
                },
                isFirst = false,
                isLast = false,
            ) {
                Icon(
                    imageVector = SimpIcons.History,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                )
            }
            ListenTogetherIconButton(
                onClick = { navController.navigate(ListenTogetherDestination) },
                isFirst = false,
                isLast = false,
            )
            PlaylistHeaderGroupButton(
                contentDescription = "Settings",
                onClick = {
                    navController.navigate(SettingsDestination)
                },
                isFirst = false,
                isLast = true,
            ) {
                Icon(
                    imageVector = SimpIcons.Settings,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
fun AccountLayout(
    accountName: String,
    url: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
    ) {
        AsyncImage(
            model =
                ImageRequest
                    .Builder(LocalPlatformContext.current)
                    .data(url)
                    .diskCachePolicy(CachePolicy.ENABLED)
                    .diskCacheKey(url)
                    .build(),
            placeholder = rememberHolderPainter(),
            error = rememberHolderPainter(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(40.dp).clip(CircleShape),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = stringResource(Res.string.welcome_back),
                style = typo().bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = accountName,
                style = typo().titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@ExperimentalFoundationApi
@Composable
fun QuickPicks(
    homeItem: HomeItem,
    navController: NavController,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val picks = remember(homeItem.contents) { homeItem.contents.filterNotNull() }
    if (picks.isEmpty()) return
    val coroutineScope = rememberCoroutineScope()
    var bottomSheetShow by remember { mutableStateOf(false) }
    var track by remember { mutableStateOf<Track?>(null) }

    if (bottomSheetShow) {
        NowPlayingBottomSheet(
            onDismiss = { bottomSheetShow = false },
            song = track?.toSongEntity(),
            navController = navController,
        )
    }

    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val columns = if (maxWidth >= 600.dp) 4 else 2
        val pages = remember(picks, columns) { picks.chunked(columns * 4) }
        val pagerState = rememberPagerState(pageCount = { pages.size })
        val tileWidth = (maxWidth - 8.dp * (columns - 1)) / columns
        val tileHeight = 72.dp * LocalDensity.current.fontScale.coerceAtLeast(1f)
        val rows = minOf(4, (picks.size + columns - 1) / columns)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = stringResource(Res.string.quick_picks),
                    style = typo().headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                if (pages.size > 1) {
                    IconButton(
                        enabled = pagerState.currentPage > 0,
                        onClick = {
                            coroutineScope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                        },
                    ) {
                        Icon(
                            SimpIcons.ArrowForwardIos,
                            stringResource(Res.string.home_previous_quick_picks),
                            modifier = Modifier.rotate(180f),
                        )
                    }
                    Text(
                        text = "${pagerState.currentPage + 1}/${pages.size}",
                        style = typo().labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    IconButton(
                        enabled = pagerState.currentPage < pages.lastIndex,
                        onClick = {
                            coroutineScope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                        },
                    ) {
                        Icon(SimpIcons.ArrowForwardIos, stringResource(Res.string.home_next_quick_picks))
                    }
                }
            }
            HorizontalPager(
                state = pagerState,
                pageSpacing = 16.dp,
                verticalAlignment = Alignment.Top,
                modifier = Modifier.fillMaxWidth().height(tileHeight * rows + 8.dp * (rows - 1)),
            ) { page ->
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    pages[page].chunked(columns).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { it ->
                                QuickPicksItem(
                                    onClick = {
                                        val firstQueue: Track = it.toTrack()
                                        viewModel.setQueueData(
                                            QueueData.Data(
                                                listTracks = arrayListOf(firstQueue),
                                                firstPlayedTrack = firstQueue,
                                                playlistId = "RDAMVM${it.videoId}",
                                                playlistName = "\"${it.title}\" Radio",
                                                playlistType = PlaylistType.RADIO,
                                                continuation = null,
                                            ),
                                        )
                                        viewModel.loadMediaItem(firstQueue, type = Config.SONG_CLICK)
                                    },
                                    onLongClick = {
                                        track = it.toTrack()
                                        bottomSheetShow = true
                                    },
                                    data = it,
                                    widthDp = tileWidth,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MoodMomentAndGenre(
    mood: Mood,
    navController: NavController,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // One block per section YouTube returned, headed by ITS OWN title. Hard-coding
        // "Moods & moment" / "Genre" here (and reading mood.moodsMoments / mood.genres by
        // index) mislabelled every row as soon as a signed-in account got an extra
        // "For you" section, and hid the real Genres section altogether.
        mood.sections.forEach { section ->
            if (section.items.isEmpty()) return@forEach
            val gridState = rememberLazyGridState()
            val flingBehavior = rememberSnapFlingBehavior(SnapLayoutInfoProvider(lazyGridState = gridState))
            val tileHeight = 72.dp * LocalDensity.current.fontScale.coerceAtLeast(1f)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = section.title,
                    style = typo().headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                )
                LazyHorizontalGrid(
                    rows = GridCells.Fixed(2),
                    modifier = Modifier.height(tileHeight * 2 + 8.dp),
                    state = gridState,
                    flingBehavior = flingBehavior,
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(
                        count = section.items.size,
                        key = { index -> "${section.items[index].params}_$index" },
                    ) { index ->
                        val item = section.items[index]
                        MoodMomentAndGenreHomeItem(
                            title = item.title,
                            stripeColor = item.stripeColor,
                            heightDp = tileHeight,
                        ) {
                            navController.navigate(MoodDestination(item.params))
                        }
                    }
                }
                HorizontalScrollBar(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    scrollState = gridState,
                    flingBehavior = flingBehavior,
                )
            }
        }
    }
}

@Composable
fun ChartTitle() {
    Text(
        text = stringResource(Res.string.chart),
        style = typo().headlineMedium.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.padding(vertical = 10.dp),
    )
}

@Composable
fun ChartData(
    chart: Chart,
    navController: NavController,
) {
    val lazyListState2 = rememberLazyGridState()
    val snapperFlingBehavior2 = rememberSnapFlingBehavior(SnapLayoutInfoProvider(lazyGridState = lazyListState2))
    val artistRowHeight = 88.dp * LocalDensity.current.fontScale.coerceAtLeast(1f)
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val cardWidth = (maxWidth * 0.56f).coerceIn(196.dp, 256.dp)
        val artistWidth = (maxWidth - 52.dp).coerceAtMost(380.dp)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            chart.listChartItem.forEach { item ->
                if (item.playlists.isEmpty()) return@forEach
                Text(
                    text = item.title,
                    style = typo().titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                )
                val lazyListState = rememberLazyListState()
                val snapperFlingBehavior = rememberSnapFlingBehavior(SnapLayoutInfoProvider(lazyListState = lazyListState))
                LazyRow(
                    state = lazyListState,
                    flingBehavior = snapperFlingBehavior,
                    contentPadding = PaddingValues(horizontal = 6.dp),
                ) {
                    items(item.playlists.size, key = { index ->
                        val data = item.playlists[index]
                        "${data.id}_${data.title}_$index"
                    }) { index ->
                        val data = item.playlists[index]
                        Box(Modifier.width(cardWidth)) {
                            HomeItemContentPlaylist(
                                onClick = {
                                    navController.navigate(
                                        PlaylistDestination(playlistId = data.id, isYourYouTubePlaylist = false),
                                    )
                                },
                                data = data,
                                fillMaxWidth = true,
                            )
                        }
                    }
                }
                HorizontalScrollBar(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    scrollState = lazyListState,
                    flingBehavior = snapperFlingBehavior,
                )
            }
            if (chart.artists.itemArtists.isNotEmpty()) {
                Text(
                    text = stringResource(Res.string.top_artists),
                    style = typo().titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                )
                LazyHorizontalGrid(
                    rows = GridCells.Fixed(2),
                    modifier = Modifier.height(artistRowHeight * 2),
                    state = lazyListState2,
                    flingBehavior = snapperFlingBehavior2,
                    contentPadding = PaddingValues(horizontal = 16.dp),
                ) {
                    items(chart.artists.itemArtists.size, key = { index ->
                        val item = chart.artists.itemArtists[index]
                        "${item.title}_${item.browseId}_$index"
                    }) { index ->
                        val data = chart.artists.itemArtists[index]
                        ItemArtistChart(
                            onClick = { navController.navigate(ArtistDestination(channelId = data.browseId)) },
                            data = data,
                            widthDp = artistWidth,
                        )
                    }
                }
                HorizontalScrollBar(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    scrollState = lazyListState2,
                    flingBehavior = snapperFlingBehavior2,
                )
            }
        }
    }
}
