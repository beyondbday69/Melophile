package com.maxrave.simpmusic

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.graphics.graphicsLayer
import com.maxrave.simpmusic.expect.BackHandler
import com.maxrave.simpmusic.expect.PredictiveBackHandler
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.key
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import com.kmpalette.rememberPaletteState
import com.maxrave.simpmusic.extension.getColorFromPalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.window.core.layout.WindowSizeClass.Companion.HEIGHT_DP_MEDIUM_LOWER_BOUND
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_MEDIUM_LOWER_BOUND
import com.maxrave.domain.data.player.GenericMediaItem
import com.maxrave.domain.manager.DataStoreManager
import com.maxrave.domain.manager.DataStoreManager.Values.TRUE
import com.maxrave.logger.Logger
import com.maxrave.simpmusic.expect.Orientation
import com.maxrave.simpmusic.expect.currentOrientation
import com.maxrave.simpmusic.expect.openUrl
import com.maxrave.simpmusic.expect.ui.layerBackdrop
import com.maxrave.simpmusic.expect.ui.rememberBackdrop
import com.maxrave.simpmusic.expect.ui.PlatformBackdrop
import com.maxrave.simpmusic.extension.copy
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.statusBarsPadding
import com.maxrave.domain.extension.isVideo
import com.maxrave.simpmusic.ui.component.AppBottomDock
import com.maxrave.simpmusic.ui.component.island.IslandRenderTarget
import com.maxrave.simpmusic.ui.component.island.IslandVisibilityInput
import com.maxrave.simpmusic.ui.component.island.MelophileIslandActions
import com.maxrave.simpmusic.ui.component.island.MelophileIslandOverlay
import com.maxrave.simpmusic.ui.component.island.MelophileIslandPreferences
import com.maxrave.simpmusic.ui.component.island.MelophileIslandStateHolder
import com.maxrave.simpmusic.ui.component.island.MelophileIslandUiState
import com.maxrave.simpmusic.ui.component.island.resolveIslandRenderTarget
import com.maxrave.simpmusic.viewModel.UIEvent
import com.maxrave.simpmusic.ui.icon.ArrowForwardIos
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.navigation.DeepLinkHandler
import com.maxrave.simpmusic.ui.navigation.destination.home.AnalyticsDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.HomeDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.WrappedDestination
import com.maxrave.simpmusic.ui.navigation.destination.library.LibraryDestination
import com.maxrave.simpmusic.ui.navigation.destination.library.MixForYouDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.AlbumDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.ArtistDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.LocalPlaylistDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.PlaylistDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.PodcastDestination
import com.maxrave.simpmusic.ui.navigation.destination.player.FullscreenDestination
import com.maxrave.simpmusic.ui.navigation.graph.AppNavigationGraph
import com.maxrave.simpmusic.ui.screen.MiniPlayer
import com.maxrave.simpmusic.ui.screen.other.UnofficialBuildScreen
import com.maxrave.simpmusic.ui.screen.player.LocalPlayerFullBounds
import com.maxrave.simpmusic.ui.screen.player.LocalPlayerMiniBounds
import com.maxrave.simpmusic.ui.screen.player.LocalPlayerMorphController
import com.maxrave.simpmusic.ui.screen.player.NowPlayingScreen
import com.maxrave.simpmusic.ui.screen.player.NowPlayingScreenContent
import com.maxrave.simpmusic.ui.screen.player.PlayerElementBounds
import com.maxrave.simpmusic.ui.screen.player.PlayerMorphCurves
import com.maxrave.simpmusic.ui.screen.player.SharedPlayerCardLayer
import com.maxrave.simpmusic.ui.screen.player.SharedPlayerMorphLayer
import com.maxrave.simpmusic.ui.screen.player.content.LocalNowPlayingArtworkBounds
import com.maxrave.simpmusic.ui.screen.player.content.LocalNowPlayingMorphProgress
import com.maxrave.simpmusic.ui.screen.player.content.LocalNowPlayingTextBounds
import com.maxrave.simpmusic.ui.screen.player.lerp
import com.maxrave.simpmusic.ui.screen.player.nowPlayingContentAlpha
import com.maxrave.simpmusic.ui.screen.player.rememberPlayerMorphController
import com.maxrave.domain.utils.connectArtists
import com.maxrave.simpmusic.ui.theme.AppTheme
import com.maxrave.simpmusic.ui.theme.isDarkTheme
import com.maxrave.simpmusic.ui.theme.ForceDarkContent
import com.maxrave.simpmusic.ui.theme.desktopPanelDark
import com.maxrave.simpmusic.ui.theme.desktopWindowDark
import com.maxrave.simpmusic.ui.theme.desktopWindowLight
import com.maxrave.simpmusic.ui.theme.fontFamily
import com.maxrave.simpmusic.ui.theme.parseThemeColorHex
import com.maxrave.simpmusic.ui.theme.typo
import com.maxrave.simpmusic.viewModel.SharedViewModel
import com.maxrave.simpmusic.ui.component.update.AppUpdateDialog
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.cancel
import simpmusic.composeapp.generated.resources.do_not_show_again
import simpmusic.composeapp.generated.resources.download
import simpmusic.composeapp.generated.resources.good_night
import simpmusic.composeapp.generated.resources.notification
import simpmusic.composeapp.generated.resources.settings
import simpmusic.composeapp.generated.resources.sleep_timer_off
import simpmusic.composeapp.generated.resources.this_app_needs_to_access_your_notification
import simpmusic.composeapp.generated.resources.unknown
import simpmusic.composeapp.generated.resources.version_format
import simpmusic.composeapp.generated.resources.yes
import kotlin.time.ExperimentalTime
import kotlin.math.roundToInt
import kotlin.reflect.KClass

@Composable
fun AppMiniPlayer(
    isShowMiniPlayer: Boolean,
    isTablet: Boolean,
    isLandscape: Boolean = false,
    backdrop: PlatformBackdrop,
    onClick: () -> Unit,
    onClose: () -> Unit,
    onArtworkPositioned: ((Rect) -> Unit)? = null,
    onTextPositioned: ((Rect) -> Unit)? = null,
) {
    AnimatedVisibility(
        visible = isShowMiniPlayer,
        enter =
            if (isLandscape) {
                fadeIn(animationSpec = tween(240, easing = FastOutSlowInEasing)) +
                    expandHorizontally(
                        animationSpec =
                            spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessMediumLow,
                            ),
                        expandFrom = Alignment.Start,
                    )
            } else {
                fadeIn(animationSpec = tween(240, easing = FastOutSlowInEasing))
            },
        exit =
            if (isLandscape) {
                fadeOut(animationSpec = tween(180, easing = FastOutSlowInEasing)) +
                    shrinkHorizontally(
                        animationSpec =
                            spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = Spring.StiffnessMediumLow,
                            ),
                        shrinkTowards = Alignment.Start,
                    )
            } else {
                fadeOut(animationSpec = tween(180, easing = FastOutSlowInEasing))
            },
    ) {
        MiniPlayer(
            modifier = if (isLandscape) Modifier.padding(start = 8.dp) else Modifier.padding(bottom = 6.dp),
            isTablet = isTablet,
            isLandscape = isLandscape,
            backdrop = backdrop,
            onClick = onClick,
            onClose = onClose,
            onArtworkPositioned = onArtworkPositioned,
            onTextPositioned = onTextPositioned,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalTime::class, ExperimentalFoundationApi::class, ExperimentalSharedTransitionApi::class)
@Composable
fun App(
    viewModel: SharedViewModel = koinInject(),
    showDesktopNotificationPermissionDialog: Boolean = false,
    onDismissDesktopNotificationPermissionDialog: (doNotShowAgain: Boolean) -> Unit = {},
    onOpenDesktopNotificationSettings: (doNotShowAgain: Boolean) -> Unit = {},
) {
    val windowSize = currentWindowAdaptiveInfo().windowSizeClass
    val navController = rememberNavController()
    val isDesktopShell = getPlatform() == Platform.Desktop

    val sleepTimerStateState = viewModel.sleepTimerState.collectAsStateWithLifecycle()
    val nowPlayingDataState = viewModel.nowPlayingState.collectAsStateWithLifecycle()
    val updateData by viewModel.updateResponse.collectAsStateWithLifecycle()
    val intent by viewModel.intent.collectAsStateWithLifecycle()
    val showNotificationPermissionDialog by viewModel.showNotificationPermissionDialog.collectAsStateWithLifecycle()

    val isLiquidGlassEnabled by viewModel.getEnableLiquidGlass().collectAsStateWithLifecycle(DataStoreManager.FALSE)
    // Analytics only makes sense with local tracking on, so its tab follows that setting.
    val isLocalTrackingEnabled by viewModel.getLocalTrackingEnabled().collectAsStateWithLifecycle(DataStoreManager.FALSE)
    val showAnalyticsTab = isLocalTrackingEnabled == TRUE
    // Mix for you comes from the signed-in YouTube account, so its tab follows the session — the
    // same condition that used to hide the chip inside Library.
    val isYouTubeLoggedIn by viewModel.getYouTubeLoggedIn().collectAsStateWithLifecycle(DataStoreManager.FALSE)
    val showMixForYouTab = isYouTubeLoggedIn == TRUE

    val themeMode by viewModel.getThemeMode().collectAsStateWithLifecycle(DataStoreManager.THEME_MODE_DARK)
    val themeColorSource by viewModel.getThemeColorSource().collectAsStateWithLifecycle(DataStoreManager.THEME_COLOR_DEFAULT)
    val customThemeColorHex by viewModel.getCustomThemeColor().collectAsStateWithLifecycle(DataStoreManager.DEFAULT_THEME_COLOR_HEX)
    val isOfficialBuild by viewModel.isOfficialBuild.collectAsStateWithLifecycle()
    val melophileIslandStateHolder: MelophileIslandStateHolder = koinInject()
    val dataStoreManager: DataStoreManager = koinInject()

    val isMaterialDynamicColorEnabled by viewModel.getMaterialDynamicColor().collectAsStateWithLifecycle(true)
    val nowPlayingScreenData by viewModel.nowPlayingScreenData.collectAsStateWithLifecycle()
    val dynamicTrackColor by viewModel.trackArtworkColor.collectAsStateWithLifecycle()
    val artwork = nowPlayingScreenData.bitmap
    // Each bitmap owns its palette state. Late results from a skipped track cannot replace it.
    key(artwork) {
        if (artwork != null) {
            val palette = rememberPaletteState()
            LaunchedEffect(artwork) { palette.generate(artwork) }
            val result = palette.palette
            LaunchedEffect(result) {
                if (result != null) viewModel.setTrackArtworkColor(artwork, result.getColorFromPalette())
            }
        } else {
            LaunchedEffect(nowPlayingDataState.value?.mediaItem?.mediaId) {
                // Keep the outgoing palette during a normal image load, but clear it if art is missing.
                delay(750)
                viewModel.setTrackArtworkColor(null, null)
            }
        }
    }

    // MiniPlayer visibility: derived, never stored.
    //
    // This used to be a rememberSaveable Boolean written by a LaunchedEffect. Two things went
    // wrong with that. The effect only runs AFTER the first composition, so the first frame drew
    // whatever the initial value said — and rememberSaveable RESTORES a previously saved value,
    // so flipping that initial value from true to false changed nothing on a process that had
    // already saved true. The bar therefore showed, hid, and showed again on every start.
    //
    // Reading it straight from nowPlayingData removes both failure modes: there is no first-frame
    // guess to be wrong, and no saved copy to disagree with the source.
    val isShowMiniPlayer by remember {
        derivedStateOf {
            val item = nowPlayingDataState.value?.mediaItem
            item != null && item != GenericMediaItem.EMPTY
        }
    }

    // Now playing screen
    var isShowNowPlaylistScreen by rememberSaveable {
        mutableStateOf(false)
    }
    val miniPlayerArtworkBoundsState = remember { mutableStateOf<Rect?>(null) }
    val nowPlayingArtworkBoundsState = remember { mutableStateOf<Rect?>(null) }
    val miniPlayerTextBoundsState = remember { mutableStateOf<Rect?>(null) }
    val nowPlayingTextBoundsState = remember { mutableStateOf<Rect?>(null) }

    // Fullscreen
    var isInFullscreen by rememberSaveable {
        mutableStateOf(false)
    }

    var isNavBarVisible by rememberSaveable {
        mutableStateOf(true)
    }

    var isScrolledToTop by rememberSaveable {
        mutableStateOf(false)
    }


    LaunchedEffect(intent) {
        val currentIntent = intent ?: return@LaunchedEffect
        if (currentIntent.action == SharedViewModel.OPEN_CURRENT_PLAYER && currentIntent.data == null) {
            // Allow a cold-start service bind to restore the track. Never start playback here.
            val active = withTimeoutOrNull(3000L) {
                viewModel.nowPlayingState.first { state ->
                    val item = state?.mediaItem
                    item != null && item != GenericMediaItem.EMPTY
                }
            }
            if (active != null && !isInFullscreen) isShowNowPlaylistScreen = true
            viewModel.setIntent(null)
            return@LaunchedEffect
        }
        DeepLinkHandler.handle(
            intent = currentIntent,
            navController = navController,
            viewModel = viewModel,
        )
    }

    LaunchedEffect(navController) {
        navController.currentBackStackEntryFlow.collect { entry ->
            Logger.d("MainActivity", "Current destination: ${entry.destination.route}")
            if (entry.destination.route?.contains("FullscreenDestination") == true) {
                isShowNowPlaylistScreen = false
            }
            isInFullscreen = entry.destination.hierarchy.any {
                it.hasRoute(FullscreenDestination::class) || it.hasRoute(WrappedDestination::class)
            }
            
            if (!showAnalyticsTab &&
                entry.destination.hierarchy.any {
                    it.hasRoute(AnalyticsDestination::class)
                }
            ) {
                navController.navigate(HomeDestination) {
                    popUpTo(navController.graph.startDestinationId) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            }
            
            if (!showMixForYouTab &&
                entry.destination.hierarchy.any {
                    it.hasRoute(MixForYouDestination::class)
                }
            ) {
                navController.navigate(HomeDestination) {
                    popUpTo(navController.graph.startDestinationId) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        }
    }

    val isLandscapeOrientation = currentOrientation() == Orientation.LANDSCAPE
    val isTablet =
        !isDesktopShell &&
            windowSize.isWidthAtLeastBreakpoint(WIDTH_DP_MEDIUM_LOWER_BOUND) &&
            windowSize.isHeightAtLeastBreakpoint(HEIGHT_DP_MEDIUM_LOWER_BOUND)
    val isTabletLandscape = (isTablet || isDesktopShell) && isLandscapeOrientation

    val morphController = rememberPlayerMorphController(initialExpanded = false)
    val morphProgressState = morphController.progressState
    val miniElementBounds = remember { PlayerElementBounds() }
    val fullElementBounds = remember { PlayerElementBounds() }
    val isMorphActive by remember {
        derivedStateOf {
            !isTabletLandscape && (isShowNowPlaylistScreen || morphController.progress > 0.001f || morphController.isGestureActive.value)
        }
    }

    LaunchedEffect(isShowNowPlaylistScreen, isTabletLandscape) {
        when {
            isTabletLandscape -> {
                morphController.snapTo(false)
            }

            isShowNowPlaylistScreen -> {
                // Only trigger spring expand if not already targeting expanded (avoids resetting an active drag settle)
                if (!morphController.isExpandedTarget.value) {
                    morphController.expand()
                }
            }

            else -> {
                if (morphController.isExpandedTarget.value || morphController.progress > 0.001f) {
                    morphController.collapse()
                }
            }
        }
    }

    val bgBlurRadius by animateDpAsState(
        targetValue = if (isTabletLandscape && isShowNowPlaylistScreen && !isInFullscreen) 4.94.dp else 0.dp,
        animationSpec =
            tween(
                durationMillis = 240,
                easing = FastOutSlowInEasing,
            ),
        label = "landscapeNowPlayingBgBlur",
    )
    val bgDimAlpha by animateFloatAsState(
        targetValue = if (isTabletLandscape && isShowNowPlaylistScreen && !isInFullscreen) 0.55f else 0.0f,
        animationSpec =
            tween(
                durationMillis = 240,
                easing = FastOutSlowInEasing,
            ),
        label = "landscapeNowPlayingBgDim",
    )

    val activeDynamicSeed = if (isMaterialDynamicColorEnabled && isShowMiniPlayer) dynamicTrackColor else null

    // The status bar is transparent. Immersive destinations draw dark surfaces
    // even when the rest of the app is light. Keep one owner during transitions.
    val currentEntry by navController.currentBackStackEntryAsState()
    val darkArtworkVisible = currentEntry?.destination?.hierarchy?.any {
        it.hasRoute(AlbumDestination::class) || it.hasRoute(ArtistDestination::class) ||
            it.hasRoute(LocalPlaylistDestination::class) || it.hasRoute(PlaylistDestination::class) ||
            it.hasRoute(PodcastDestination::class) || it.hasRoute(AnalyticsDestination::class) ||
            it.hasRoute(WrappedDestination::class) || it.hasRoute(FullscreenDestination::class)
    } == true
    val playerCoversStatusBar by remember(morphController, isTabletLandscape) {
        derivedStateOf { !isTabletLandscape && morphController.progress >= 0.9f }
    }
    AppTheme(
        themeMode = themeMode,
        darkSystemBarBackground = darkArtworkVisible || playerCoversStatusBar,
        themeColorSource = themeColorSource,
        customThemeColor = parseThemeColorHex(customThemeColorHex),
        // Desktop is unconditionally true — the liquid-glass setting row is Android-only, and the
        // Desktop capsule player is glass by design. Same rule as MiniPlayer's useGlassSurface.
        liquidGlassEnabled = isLiquidGlassEnabled == TRUE || getPlatform() == Platform.Desktop,
        dynamicSeedColor = activeDynamicSeed,
    ) {
        // Backdrop base must match the theme: white page → white glass, dark/AMOLED → black glass.
        // Read inside AppTheme so MaterialTheme reflects the resolved scheme (light background is #FFFFFF).
        val isLightScheme = MaterialTheme.colorScheme.background.luminance() > 0.5f
        val backdrop = rememberBackdrop(if (isLightScheme) Color.White else Color.Black)

        // The desktop shell is a window colour with panels floating on it. The two schemes mirror
        // each other: the window takes the extreme (pure black / pure white) and the panel steps
        // one shade back towards the middle, so the panels read as raised either way.
        val desktopWindow = if (isLightScheme) desktopWindowLight else desktopWindowDark
        val desktopPanel =
            if (isLightScheme) MaterialTheme.colorScheme.surfaceContainer else desktopPanelDark
        val fullyExpandedMorphProgress = remember { mutableFloatStateOf(1f) }
        CompositionLocalProvider(
            LocalNowPlayingMorphProgress provides morphProgressState,
            LocalNowPlayingArtworkBounds provides nowPlayingArtworkBoundsState,
            LocalNowPlayingTextBounds provides nowPlayingTextBoundsState,
            LocalPlayerMorphController provides morphController,
            LocalPlayerMiniBounds provides miniElementBounds,
            LocalPlayerFullBounds provides fullElementBounds,
        ) {
            SharedTransitionLayout(Modifier.fillMaxSize()) {
                val playerSharedTransitionScope = this
                val morphTransition = rememberTransition(morphController.transitionState, label = "PlayerMorphTransition")
                BoxWithConstraints(Modifier.fillMaxSize()) {
                val density = LocalDensity.current
                val screenWidthPx = with(density) { maxWidth.toPx() }
                val screenHeightPx = with(density) { maxHeight.toPx() }
                val isLandscape = currentOrientation() == Orientation.LANDSCAPE
                val horizontalPaddingPx = with(density) { 20.dp.toPx() }
                val artworkSizePx =
                    if (isLandscape) {
                        (screenHeightPx * 0.58f).coerceAtLeast(0f)
                    } else {
                        (screenWidthPx - 2 * horizontalPaddingPx).coerceAtLeast(0f)
                    }
                val fallbackTargetArtwork = remember(screenWidthPx, screenHeightPx, isLandscape) {
                    val topPx = if (isLandscape) with(density) { 36.dp.toPx() } else with(density) { 100.dp.toPx() }
                    val leftPx = if (isLandscape) (screenWidthPx / 2f - artworkSizePx / 2f) else horizontalPaddingPx
                    Rect(
                        left = leftPx,
                        top = topPx,
                        right = leftPx + artworkSizePx,
                        bottom = topPx + artworkSizePx,
                    )
                }
                val fallbackTargetText = remember(screenWidthPx, screenHeightPx, isLandscape) {
                    val topPx =
                        if (isLandscape) {
                            with(density) { 36.dp.toPx() } + artworkSizePx + with(density) { 12.dp.toPx() }
                        } else {
                            with(density) { 100.dp.toPx() } + artworkSizePx + with(density) { 28.dp.toPx() }
                        }
                    val bottomPx = topPx + with(density) { 48.dp.toPx() }
                    val leftPx = if (isLandscape) (screenWidthPx * 0.15f) else horizontalPaddingPx
                    val rightPx = if (isLandscape) (screenWidthPx * 0.85f) else (screenWidthPx - horizontalPaddingPx)
                    Rect(
                        left = leftPx,
                        top = topPx,
                        right = rightPx,
                        bottom = bottomPx,
                    )
                }

                var lastKnownArtworkTargetBounds by remember { mutableStateOf<Rect?>(null) }
                var lastKnownTextTargetBounds by remember { mutableStateOf<Rect?>(null) }
                LaunchedEffect(isLandscape) {
                    lastKnownArtworkTargetBounds = null
                    lastKnownTextTargetBounds = null
                }
                nowPlayingArtworkBoundsState.value?.let {
                    if (it.width > 0f && it.height > 0f) {
                        lastKnownArtworkTargetBounds = it
                    }
                }
                nowPlayingTextBoundsState.value?.let {
                    if (it.width > 0f && it.height > 0f) {
                        lastKnownTextTargetBounds = it
                    }
                }
                val targetArtworkBounds =
                    nowPlayingArtworkBoundsState.value
                        ?: lastKnownArtworkTargetBounds
                        ?: fallbackTargetArtwork
                val targetTextBounds =
                    nowPlayingTextBoundsState.value
                        ?: lastKnownTextTargetBounds
                        ?: fallbackTargetText

                var lastKnownMiniPlayerArtworkBounds by remember { mutableStateOf<Rect?>(null) }
                var lastKnownMiniPlayerTextBounds by remember { mutableStateOf<Rect?>(null) }
                miniPlayerArtworkBoundsState.value?.let {
                    if (it.width > 0f && it.height > 0f) {
                        lastKnownMiniPlayerArtworkBounds = it
                    }
                }
                miniPlayerTextBoundsState.value?.let {
                    if (it.width > 0f && it.height > 0f) {
                        lastKnownMiniPlayerTextBounds = it
                    }
                }
                val sourceArtworkBounds =
                    miniPlayerArtworkBoundsState.value
                        ?: lastKnownMiniPlayerArtworkBounds
                val sourceTextBounds =
                    miniPlayerTextBoundsState.value
                        ?: lastKnownMiniPlayerTextBounds

                Scaffold(
                    containerColor =
                        if (isDesktopShell) desktopWindow else MaterialTheme.colorScheme.background,
                    bottomBar = {
                        AnimatedVisibility(
                            visible = isNavBarVisible && !isInFullscreen,
                            enter =
                                fadeIn(animationSpec = tween(260)) +
                                    slideInVertically(
                                        animationSpec = tween(320, easing = FastOutSlowInEasing),
                                        initialOffsetY = { it },
                                    ),
                            exit =
                                fadeOut(animationSpec = tween(200)) +
                                    slideOutVertically(
                                        animationSpec = tween(280, easing = FastOutSlowInEasing),
                                        targetOffsetY = { it },
                                    ),
                        ) {
                            val reloadDestination = remember(viewModel) {
                                { klass: KClass<*> -> viewModel.reloadDestination(klass) }
                            }
                            val isLandscape = currentOrientation() == Orientation.LANDSCAPE

                            if (isLandscape) {
                                Row(
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 10.dp, start = 12.dp, end = 12.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    AppBottomDock(
                                        navController = navController,
                                        showAnalyticsTab = showAnalyticsTab,
                                        reloadDestinationIfNeeded = reloadDestination,
                                        onItemClick = { isShowNowPlaylistScreen = false },
                                    )
                                    AppMiniPlayer(
                                        isShowMiniPlayer = isShowMiniPlayer && !isShowNowPlaylistScreen,
                                        isTablet = isTablet,
                                        isLandscape = true,
                                        backdrop = backdrop,
                                        onClick = { isShowNowPlaylistScreen = true },
                                        onClose = {
                                            viewModel.stopPlayer()
                                            viewModel.isServiceRunning = false
                                        },
                                        onArtworkPositioned = { miniPlayerArtworkBoundsState.value = it },
                                        onTextPositioned = { miniPlayerTextBoundsState.value = it },
                                    )
                                }
                            } else {
                                Column(
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    AppMiniPlayer(
                                        isShowMiniPlayer = isShowMiniPlayer,
                                        isTablet = isTablet,
                                        isLandscape = false,
                                        backdrop = backdrop,
                                        onClick = { isShowNowPlaylistScreen = true },
                                        onClose = {
                                            viewModel.stopPlayer()
                                            viewModel.isServiceRunning = false
                                        },
                                        onArtworkPositioned = { miniPlayerArtworkBoundsState.value = it },
                                        onTextPositioned = { miniPlayerTextBoundsState.value = it },
                                    )
                                    Box(
                                        modifier =
                                            Modifier.graphicsLayer {
                                                val p = morphProgressState.value
                                                if (p > 0.001f) {
                                                    val s = PlayerMorphCurves.behindScale(p)
                                                    scaleX = s
                                                    scaleY = s
                                                    alpha = PlayerMorphCurves.behindAlpha(p)
                                                } else {
                                                    scaleX = 1f
                                                    scaleY = 1f
                                                    alpha = 1f
                                                }
                                            },
                                    ) {
                                        AppBottomDock(
                                            navController = navController,
                                            showAnalyticsTab = showAnalyticsTab,
                                            reloadDestinationIfNeeded = reloadDestination,
                                            onItemClick = { isShowNowPlaylistScreen = false },
                                        )
                                    }
                                }
                            }
                        }
                    },
            content = { innerPadding ->
                Box(
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            if (!isTabletLandscape) {
                                val p = morphProgressState.value
                                if (p > 0.001f) {
                                    val s = PlayerMorphCurves.behindScale(p)
                                    scaleX = s
                                    scaleY = s
                                    alpha = PlayerMorphCurves.behindAlpha(p)
                                } else {
                                    scaleX = 1f
                                    scaleY = 1f
                                    alpha = 1f
                                }
                            }
                        }
                        .then(
                            if (isLiquidGlassEnabled == TRUE && !isTablet) {
                                Modifier.layerBackdrop(backdrop)
                            } else {
                                Modifier
                            },
                        ),
                ) {
                    Box(
                        Modifier.fillMaxSize(),
                    ) {
                        // Desktop only: the content sits in its own rounded panel floating on a
                        // pure black window, Spotify style, while the rail stays flat black
                        // outside it. Phones keep one continuous surface — the inset only reads
                        // as deliberate when there is a window frame around it.
                        Box(
                            Modifier
                                .fillMaxSize()
                                .then(
                                    if (isDesktopShell) {
                                        Modifier
                                            .padding(8.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(desktopPanel)
                                    } else {
                                        Modifier
                                    },
                                )
                                .then(
                                    if (bgBlurRadius > 0.dp) {
                                        Modifier.blur(bgBlurRadius)
                                    } else {
                                        Modifier
                                    },
                                ),
                        ) {
                            Box(
                                Modifier
                                    .fillMaxSize()
                                    .then(
                                        // Desktop is unconditional: the floating capsule player is ALWAYS
                                        // liquid glass there, and glass with no recorded source draws as
                                        // plain transparency. Gating the source on the setting while the
                                        // capsule ignored it was exactly the nested-flag split that kept
                                        // the capsule see-through.
                                        if ((isLiquidGlassEnabled == TRUE || getPlatform() == Platform.Desktop) &&
                                            isTablet &&
                                            !isInFullscreen
                                        ) {
                                            Modifier.layerBackdrop(backdrop)
                                        } else {
                                            Modifier
                                        },
                                    ),
                            ) {
                                AppNavigationGraph(
                                    innerPadding = innerPadding,
                                    navController = navController,
                                    hideNavBar = {
                                        isNavBarVisible = false
                                    },
                                    showNavBar = {
                                        isNavBarVisible = true
                                    },
                                    showNowPlayingSheet = {
                                        isShowNowPlaylistScreen = true
                                    },
                                    onScrolling = {
                                        isScrolledToTop = it
                                    },
                                )
                            }
                        }
                        if (isTabletLandscape && !isInFullscreen) {
                            BackHandler(enabled = isShowNowPlaylistScreen) {
                                isShowNowPlaylistScreen = false
                            }

                            if (bgDimAlpha > 0.001f) {
                                Box(
                                    Modifier
                                        .fillMaxSize()
                                        .background(Color.Black.copy(alpha = bgDimAlpha))
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null,
                                            onClick = { isShowNowPlaylistScreen = false },
                                        ),
                                )
                            }

                            AnimatedVisibility(
                                visible = isShowNowPlaylistScreen,
                                modifier = Modifier.align(Alignment.CenterEnd),
                                enter =
                                    slideInHorizontally(
                                        animationSpec = spring(
                                            dampingRatio = 0.86f,
                                            stiffness = Spring.StiffnessMediumLow,
                                        ),
                                        initialOffsetX = { it },
                                    ) + fadeIn(
                                        animationSpec = tween(
                                            durationMillis = 220,
                                            easing = FastOutSlowInEasing,
                                        ),
                                    ),
                                exit =
                                    slideOutHorizontally(
                                        animationSpec = spring(
                                            dampingRatio = 0.90f,
                                            stiffness = Spring.StiffnessMediumLow,
                                        ),
                                        targetOffsetX = { it },
                                    ) + fadeOut(
                                        animationSpec = tween(
                                            durationMillis = 180,
                                            easing = FastOutSlowInEasing,
                                        ),
                                    ),
                            ) {
                                Box(
                                    Modifier
                                        .fillMaxHeight()
                                        .widthIn(min = 380.dp, max = 460.dp)
                                        .fillMaxWidth(0.38f)
                                        .padding(
                                            top = if (isDesktopShell) 8.dp else 12.dp,
                                            bottom = if (isDesktopShell) 8.dp else 12.dp,
                                            end = if (isDesktopShell) 8.dp else 12.dp,
                                        )
                                        .clip(RoundedCornerShape(if (isDesktopShell) 16.dp else 24.dp))
                                        .background(
                                            if (isDesktopShell) desktopPanel else MaterialTheme.colorScheme.surfaceContainer
                                        )
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null,
                                            onClick = {},
                                        ),
                                ) {
                                    CompositionLocalProvider(
                                        LocalNowPlayingMorphProgress provides fullyExpandedMorphProgress,
                                    ) {
                                        ForceDarkContent {
                                            NowPlayingScreenContent(
                                                navController = navController,
                                                sharedViewModel = viewModel,
                                                isExpanded = true,
                                                dismissIcon = SimpIcons.ArrowForwardIos,
                                            ) {
                                                isShowNowPlaylistScreen = false
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (!isTabletLandscape && isMorphActive) {
                    SharedPlayerCardLayer(
                        progress = morphProgressState,
                        miniBounds = miniElementBounds,
                        fullBounds = fullElementBounds,
                        screenWidthPx = screenWidthPx,
                        screenHeightPx = screenHeightPx,
                        defaultCardStartColor = MaterialTheme.colorScheme.surfaceContainer,
                        defaultCardEndColor = Color(0xFF121212),
                        sharedTransitionScope = playerSharedTransitionScope,
                    )
                }

                if (isMorphActive && !isTabletLandscape) {
                    PredictiveBackHandler(
                        enabled = isShowNowPlaylistScreen || morphController.progress > 0.001f,
                        onProgress = { backProgress ->
                            morphController.seekToProgress(1f - backProgress)
                        },
                        onCancel = {
                            morphController.expand()
                        },
                        onBack = {
                            isShowNowPlaylistScreen = false
                            morphController.collapse()
                        },
                    )
                    ForceDarkContent {
                        Box(
                            Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    val progress = morphProgressState.value
                                    val f = PlayerMorphCurves.fullControlsProgress(progress)
                                    alpha = f
                                    translationY = (1f - f) * 24.dp.toPx()
                                    clip = true
                                    shape = RoundedCornerShape(lerp(28f, 0f, progress.coerceIn(0f, 1f)).dp)
                                },
                        ) {
                            NowPlayingScreen(
                                navController = navController,
                            ) {
                                isShowNowPlaylistScreen = false
                            }
                        }
                    }
                }

                val isSleepTimerDone by remember {
                    derivedStateOf { sleepTimerStateState.value.isDone }
                }
                if (isSleepTimerDone) {
                    Logger.w("MainActivity", "Sleep Timer Done")
                    AlertDialog(
                        properties =
                            DialogProperties(
                                dismissOnBackPress = false,
                                dismissOnClickOutside = false,
                            ),
                        onDismissRequest = {
                            viewModel.stopSleepTimer()
                        },
                        confirmButton = {
                            TextButton(onClick = {
                                viewModel.stopSleepTimer()
                            }) {
                                Text(
                                    stringResource(Res.string.yes),
                                    style = typo().bodySmall,
                                )
                            }
                        },
                        text = {
                            Text(
                                stringResource(Res.string.sleep_timer_off),
                                style = typo().labelSmall,
                            )
                        },
                        title = {
                            Text(
                                stringResource(Res.string.good_night),
                                style = typo().bodySmall,
                            )
                        },
                    )
                }

                updateData?.let { response ->
                    val downloadState by viewModel.updateDownloadState.collectAsStateWithLifecycle()

                    AppUpdateDialog(
                        response = response,
                        downloadState = downloadState,
                        onDismissRequest = {
                            viewModel.dismissUpdateDialog()
                        },
                        onStartDownload = {
                            viewModel.startDownloadUpdate(response)
                        },
                        onCancelDownload = {
                            viewModel.cancelDownloadUpdate()
                        },
                        onInstallUpdate = { filePath ->
                            viewModel.installUpdate(filePath)
                        },
                        onRetryDownload = {
                            viewModel.startDownloadUpdate(response)
                        },
                        onOpenUrl = { url ->
                            openUrl(url)
                        },
                    )
                }

                if (showNotificationPermissionDialog || showDesktopNotificationPermissionDialog) {
                    var doNotShowAgain by remember { mutableStateOf(false) }
                    val dismissPermissionDialog = {
                        if (showDesktopNotificationPermissionDialog) {
                            onDismissDesktopNotificationPermissionDialog(doNotShowAgain)
                        } else {
                            viewModel.dismissNotificationPermissionDialog(doNotShowAgain)
                        }
                    }
                    AlertDialog(
                        onDismissRequest = {
                            dismissPermissionDialog()
                        },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    if (showDesktopNotificationPermissionDialog) {
                                        onOpenDesktopNotificationSettings(doNotShowAgain)
                                    } else {
                                        viewModel.dismissNotificationPermissionDialog(doNotShowAgain)
                                    }
                                },
                            ) {
                                Text(
                                    stringResource(
                                        if (showDesktopNotificationPermissionDialog) {
                                            Res.string.settings
                                        } else {
                                            Res.string.yes
                                        },
                                    ),
                                    style = typo().bodySmall,
                                )
                            }
                        },
                        dismissButton =
                            if (showDesktopNotificationPermissionDialog) {
                                {
                                    TextButton(onClick = dismissPermissionDialog) {
                                        Text(
                                            stringResource(Res.string.cancel),
                                            style = typo().bodySmall,
                                        )
                                    }
                                }
                            } else {
                                null
                            },
                        title = {
                            Text(
                                stringResource(Res.string.notification),
                                style = typo().labelSmall,
                            )
                        },
                        text = {
                            Column {
                                Text(
                                    stringResource(Res.string.this_app_needs_to_access_your_notification),
                                    style = typo().bodySmall,
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier =
                                        Modifier
                                            .clickable { doNotShowAgain = !doNotShowAgain }
                                            .fillMaxWidth(),
                                ) {
                                    Checkbox(
                                        checked = doNotShowAgain,
                                        onCheckedChange = { doNotShowAgain = it },
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        stringResource(Res.string.do_not_show_again),
                                        style = typo().bodySmall,
                                    )
                                }
                            }
                        },
                    )
                }
            },
                )
                val currentArtworkUrl =
                    nowPlayingDataState.value?.songEntity?.thumbnails
                        ?: nowPlayingDataState.value?.mediaItem?.metadata?.artworkUri
                if (!isTabletLandscape) {
                    val currentSong = nowPlayingDataState.value?.songEntity
                    val currentTitle =
                        currentSong?.title
                            ?: nowPlayingDataState.value?.mediaItem?.metadata?.title?.toString()
                    val currentArtist =
                        currentSong?.artistName?.connectArtists()
                            ?: nowPlayingDataState.value?.mediaItem?.metadata?.artist?.toString()
                    val isExplicit = currentSong?.isExplicit == true
                    val controllerSnapshot by viewModel.controllerState.collectAsStateWithLifecycle()
                    val timelineSnapshot = viewModel.timeline.collectAsStateWithLifecycle()
                    val trackProgressState = remember {
                        derivedStateOf {
                            val tl = timelineSnapshot.value
                            if (tl.total > 0L && tl.current >= 0L) {
                                (tl.current.toFloat() / tl.total.toFloat()).coerceIn(0f, 1f)
                            } else {
                                0f
                            }
                        }
                    }
                    val waveStyle by viewModel.getWaveStyle().collectAsStateWithLifecycle(SharedViewModel.WAVE_STYLE_EXPRESSIVE)
                    SharedPlayerMorphLayer(
                        progress = morphProgressState,
                        miniBounds = miniElementBounds,
                        fullBounds = fullElementBounds,
                        artworkUrl = currentArtworkUrl,
                        title = currentTitle,
                        artist = currentArtist,
                        isExplicit = isExplicit,
                        isLiked = controllerSnapshot.isLiked,
                        isPlaying = controllerSnapshot.isPlaying,
                        trackProgress = trackProgressState,
                        screenWidthPx = screenWidthPx,
                        screenHeightPx = screenHeightPx,
                        defaultCardStartColor = MaterialTheme.colorScheme.surfaceContainer,
                        defaultCardEndColor = Color(0xFF121212),
                        defaultPlayStartColor = if (!controllerSnapshot.isPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                        defaultPlayEndColor = MaterialTheme.colorScheme.primary,
                        defaultPlayStartContentColor = if (!controllerSnapshot.isPlaying) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                        defaultPlayEndContentColor = MaterialTheme.colorScheme.onPrimary,
                        defaultHeartStartTint = MaterialTheme.colorScheme.onSurface,
                        defaultHeartEndTint = Color.White,
                        defaultRingColor = MaterialTheme.colorScheme.primary,
                        defaultRingTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        waveStyle = waveStyle,
                        sharedTransitionScope = playerSharedTransitionScope,
                    )
                }

                if (getPlatform() == Platform.Android) {
                    val islandHostState by melophileIslandStateHolder.hostState.collectAsStateWithLifecycle()
                    val islandEnabled by MelophileIslandPreferences.enabled(dataStoreManager).collectAsStateWithLifecycle(false)
                    val islandShowLyric by MelophileIslandPreferences.showLyric(dataStoreManager).collectAsStateWithLifecycle(true)
                    val islandOffsetX by MelophileIslandPreferences.offsetX(dataStoreManager).collectAsStateWithLifecycle(0f)
                    val islandOffsetY by MelophileIslandPreferences.offsetY(dataStoreManager).collectAsStateWithLifecycle(0f)
                    val islandScale by MelophileIslandPreferences.scale(dataStoreManager).collectAsStateWithLifecycle(1f)
                    val controllerSnapshot by viewModel.controllerState.collectAsStateWithLifecycle()
                    val timelineSnapshot by viewModel.timeline.collectAsStateWithLifecycle()
                    val activeLyric =
                        remember(nowPlayingScreenData.lyricsData, timelineSnapshot.current) {
                            val lines = nowPlayingScreenData.lyricsData?.lyrics?.lines
                            val pos = timelineSnapshot.current
                            lines?.lastOrNull { (it.startTimeMs.toLongOrNull() ?: Long.MAX_VALUE) <= pos }?.words
                        }

                    LaunchedEffect(isShowNowPlaylistScreen, isInFullscreen, isMorphActive) {
                        melophileIslandStateHolder.setExpandedOrMorph(
                            expandedVisible = isShowNowPlaylistScreen || isInFullscreen,
                            morphActive = isMorphActive,
                        )
                    }
                    LaunchedEffect(dynamicTrackColor) {
                        melophileIslandStateHolder.setArtworkSeedColor(dynamicTrackColor)
                    }
                    LaunchedEffect(nowPlayingScreenData.isVideo) {
                        melophileIslandStateHolder.setVideoSurfaceActive(nowPlayingScreenData.isVideo)
                    }
                    LaunchedEffect(activeLyric) {
                        melophileIslandStateHolder.setCurrentSyncedLyric(activeLyric)
                    }

                    val item = nowPlayingDataState.value?.mediaItem
                    val hasActiveTrack = item != null && item != GenericMediaItem.EMPTY && item.mediaId.isNotBlank()
                    val visibilityInput =
                        IslandVisibilityInput(
                            enabled = islandEnabled,
                            hasActiveTrack = hasActiveTrack,
                            isPlaybackEnded = false,
                            isScreenOff = false,
                            isKeyguardLocked = false,
                            isInPictureInPicture = islandHostState.isInPictureInPicture,
                            isVideoPlaying = nowPlayingScreenData.isVideo || (item?.isVideo() == true),
                            isExpandedPlayerVisible = isShowNowPlaylistScreen || isInFullscreen,
                            isMorphActive = isMorphActive,
                            isAppInForeground = true,
                            hasOverlayPermission = islandHostState.hasOverlayPermission,
                        )
                    if (resolveIslandRenderTarget(visibilityInput) == IslandRenderTarget.IN_APP_FALLBACK && item != null) {
                        var inAppExpanded by rememberSaveable { mutableStateOf(false) }
                        val progressFraction =
                            if (timelineSnapshot.total > 0L && timelineSnapshot.current >= 0L) {
                                (timelineSnapshot.current.toFloat() / timelineSnapshot.total.toFloat()).coerceIn(0f, 1f)
                            } else {
                                0f
                            }
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxSize()
                                    .statusBarsPadding()
                                    .displayCutoutPadding()
                                    .padding(top = 8.dp),
                            contentAlignment = Alignment.TopCenter,
                        ) {
                            MelophileIslandOverlay(
                                state =
                                    MelophileIslandUiState(
                                        trackId = item.mediaId,
                                        title = nowPlayingScreenData.nowPlayingTitle.ifBlank { item.metadata.title ?: "" },
                                        artist = nowPlayingScreenData.artistName.ifBlank { item.metadata.artist ?: "" },
                                        artworkUrl = nowPlayingScreenData.thumbnailURL ?: item.metadata.artworkUri?.toString(),
                                        isPlaying = controllerSnapshot.isPlaying,
                                        isLiked = controllerSnapshot.isLiked,
                                        progressFraction = progressFraction,
                                        syncedLyric = activeLyric,
                                        showSyncedLyric = islandShowLyric,
                                        artworkSeedColor = dynamicTrackColor,
                                        isNextAvailable = controllerSnapshot.isNextAvailable,
                                        isPreviousAvailable = controllerSnapshot.isPreviousAvailable,
                                    ),
                                actions =
                                    MelophileIslandActions(
                                        onPlayPause = { viewModel.onUIEvent(UIEvent.PlayPause) },
                                        onNext = { viewModel.onUIEvent(UIEvent.Next) },
                                        onPrevious = { viewModel.onUIEvent(UIEvent.Previous) },
                                        onToggleLike = { viewModel.onUIEvent(UIEvent.ToggleLike) },
                                        onOpenPlayer = { isShowNowPlaylistScreen = true },
                                    ),
                                availableWidthDp = with(LocalDensity.current) { screenWidthPx.toDp().value },
                                scale = islandScale,
                                isDark = isDarkTheme(themeMode),
                                expanded = inAppExpanded,
                                onExpandedChange = { inAppExpanded = it },
                                modifier =
                                    Modifier.offset(
                                        x = islandOffsetX.dp,
                                        y = islandOffsetY.coerceAtLeast(0f).dp,
                                    ),
                            )
                        }
                    }
                }
                }
            }
        }
    }
}


