package com.maxrave.simpmusic.ui.component.island

import android.annotation.SuppressLint
import android.app.KeyguardManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.util.DisplayMetrics
import android.view.Gravity
import android.view.MotionEvent
import android.view.WindowInsets
import android.view.WindowManager
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.maxrave.domain.extension.isVideo
import com.maxrave.domain.manager.DataStoreManager
import com.maxrave.domain.mediaservice.handler.MediaPlayerHandler
import com.maxrave.domain.mediaservice.handler.PlayerEvent
import com.maxrave.domain.mediaservice.handler.SimpleMediaState
import com.maxrave.logger.Logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "MelophileIslandOverlay"

/**
 * Manages the Android system-wide TYPE_APPLICATION_OVERLAY ComposeView for Melophile Island.
 * Uses flow-driven updates (no background polling), hides on lock screen/screen off,
 * keeps touch bounds tight, and falls back safely if overlay permission is denied or revoked.
 */
class MelophileIslandOverlayController(
    private val context: Context,
    private val dataStoreManager: DataStoreManager,
    private val mediaPlayerHandler: MediaPlayerHandler,
    private val stateHolder: MelophileIslandStateHolder,
) {
    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
    private val keyguardManager = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
    private val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var collectorJob: Job? = null
    private var receiverRegistered = false

    private val screenLockedFlow = MutableStateFlow(isScreenOffOrLocked())
    private val expandedState = mutableStateOf(false)
    private var lastPlacement: IslandPlacement? = null
    private var latestSettings: SettingsSnapshot? = null
    private var overlayView: ComposeView? = null
    private var overlayLifecycleOwner: OverlayLifecycleOwner? = null
    private var layoutParams: WindowManager.LayoutParams? = null

    private data class SettingsSnapshot(
        val enabled: Boolean,
        val showLyric: Boolean,
        val offsetX: Float,
        val offsetY: Float,
        val scale: Float,
        val themeMode: String,
    )

    private val screenReceiver =
        object : BroadcastReceiver() {
            override fun onReceive(
                ctx: Context?,
                intent: Intent?,
            ) {
                when (intent?.action) {
                    Intent.ACTION_SCREEN_OFF -> {
                        expandedState.value = false
                        screenLockedFlow.value = true
                    }
                    Intent.ACTION_SCREEN_ON, Intent.ACTION_USER_PRESENT -> {
                        screenLockedFlow.value = isScreenOffOrLocked()
                    }
                }
            }
        }

    fun start() {
        if (collectorJob != null) return
        refreshPermissionState()
        registerScreenReceiver()

        val settingsFlow =
            combine(
                MelophileIslandPreferences.enabled(dataStoreManager),
                MelophileIslandPreferences.showLyric(dataStoreManager),
                MelophileIslandPreferences.offsetX(dataStoreManager),
                MelophileIslandPreferences.offsetY(dataStoreManager),
                MelophileIslandPreferences.scale(dataStoreManager),
            ) { enabled, showLyric, offsetX, offsetY, scale ->
                SettingsSnapshot(enabled, showLyric, offsetX, offsetY, scale, DataStoreManager.THEME_MODE_DARK)
            }.combine(dataStoreManager.themeMode) { snap, themeMode ->
                snap.copy(themeMode = themeMode)
            }

        collectorJob =
            scope.launch {
                combine(
                    settingsFlow,
                    mediaPlayerHandler.nowPlayingState,
                    mediaPlayerHandler.controlState,
                    mediaPlayerHandler.simpleMediaState,
                    stateHolder.hostState,
                ) { settings, trackState, controlState, mediaState, hostState ->
                    arrayOf(settings, trackState, controlState, mediaState, hostState)
                }.combine(screenLockedFlow) { arr, screenOffOrLocked ->
                    val settings = arr[0] as SettingsSnapshot
                    val trackState = arr[1] as com.maxrave.domain.mediaservice.handler.NowPlayingTrackState
                    val controlState = arr[2] as com.maxrave.domain.mediaservice.handler.ControlState
                    val mediaState = arr[3] as SimpleMediaState
                    val hostState = arr[4] as MelophileIslandHostState

                    val canDraw = canDrawOverlays(context)
                    if (hostState.hasOverlayPermission != canDraw) {
                        stateHolder.setHasOverlayPermission(canDraw)
                    }

                    val hasActiveTrack = trackState.isNotEmpty() && trackState.mediaItem.mediaId.isNotBlank()
                    val isVideo = trackState.mediaItem.isVideo() || hostState.isVideoSurfaceActive
                    val visibilityInput =
                        IslandVisibilityInput(
                            enabled = settings.enabled,
                            hasActiveTrack = hasActiveTrack,
                            isPlaybackEnded = mediaState is SimpleMediaState.Ended && !controlState.isPlaying && !hasActiveTrack,
                            isScreenOff = screenOffOrLocked,
                            isKeyguardLocked = isKeyguardLockedSafe(),
                            isInPictureInPicture = hostState.isInPictureInPicture,
                            isVideoPlaying = isVideo,
                            isExpandedPlayerVisible = hostState.isExpandedPlayerVisible,
                            isMorphActive = hostState.isMorphActive,
                            isAppInForeground = hostState.isAppInForeground,
                            hasOverlayPermission = canDraw,
                        )
                    Triple(settings, visibilityInput, Unit)
                }.collect { (settings, visibilityInput, _) ->
                    val target = resolveIslandRenderTarget(visibilityInput)
                    if (target == IslandRenderTarget.SYSTEM_OVERLAY) {
                        attachOrUpdateOverlay(settings)
                    } else {
                        detachOverlay()
                    }
                }
            }
    }

    fun refreshPermissionState() {
        val granted = canDrawOverlays(context)
        stateHolder.setHasOverlayPermission(granted)
        if (!granted) {
            detachOverlay()
        }
    }

    fun onConfigurationChanged() {
        if (overlayView != null) {
            updateWindowPosition()
        }
    }

    fun stop() {
        collectorJob?.cancel()
        collectorJob = null
        unregisterScreenReceiver()
        detachOverlay()
        scope.cancel()
    }

    private fun isScreenOffOrLocked(): Boolean {
        val interactive = powerManager?.isInteractive ?: true
        return !interactive || isKeyguardLockedSafe()
    }

    private fun isKeyguardLockedSafe(): Boolean =
        try {
            keyguardManager?.isKeyguardLocked == true
        } catch (_: SecurityException) {
            false
        }

    @SuppressLint("ClickableViewAccessibility")
    private fun attachOrUpdateOverlay(settings: SettingsSnapshot) {
        val wm = windowManager ?: return
        if (!canDrawOverlays(context)) {
            detachOverlay()
            return
        }

        val (availableWidthDp, availableHeightDp, topInsetDp, cutouts) = readDisplayGeometry()
        val progressTarget = if (expandedState.value) 1f else 0f
        val placement =
            computeIslandPlacement(
                availableWidthDp = availableWidthDp,
                availableHeightDp = availableHeightDp,
                topInsetDp = topInsetDp,
                cutoutRects = cutouts,
                userOffsetXDp = settings.offsetX,
                userOffsetYDp = settings.offsetY,
                scale = settings.scale,
                progress = progressTarget,
            )
        lastPlacement = placement
        latestSettings = settings

        val density = context.resources.displayMetrics.density
        val xPx = (placement.xDp * density).toInt()
        val yPx = (placement.yDp * density).toInt()
        val flags = windowFlagsFor(expandedState.value)

        if (overlayView == null) {
            val owner = OverlayLifecycleOwner()
            val lp =
                WindowManager.LayoutParams(
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                    flags,
                    PixelFormat.TRANSLUCENT,
                ).apply {
                    gravity = Gravity.TOP or Gravity.START
                    x = xPx
                    y = yPx
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                    }
                }

            val composeView =
                ComposeView(context).apply {
                    setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
                    setViewTreeLifecycleOwner(owner)
                    setViewTreeSavedStateRegistryOwner(owner)
                    setOnTouchListener { _, event ->
                        if (event.action == MotionEvent.ACTION_OUTSIDE && expandedState.value) {
                            expandedState.value = false
                            updateWindowPosition()
                        }
                        false
                    }
                    setContent {
                        OverlayContent()
                    }
                }

            try {
                owner.moveToResumed()
                wm.addView(composeView, lp)
                overlayView = composeView
                overlayLifecycleOwner = owner
                layoutParams = lp
            } catch (e: Throwable) {
                Logger.w(TAG, "Failed to add overlay window: ${e.message}")
                owner.destroy()
                stateHolder.setHasOverlayPermission(canDrawOverlays(context))
            }
        } else {
            val lp = layoutParams ?: return
            if (lp.x != xPx || lp.y != yPx || lp.flags != flags) {
                lp.x = xPx
                lp.y = yPx
                lp.flags = flags
                try {
                    wm.updateViewLayout(overlayView, lp)
                } catch (e: Throwable) {
                    Logger.w(TAG, "Failed to update overlay layout (permission revoked?): ${e.message}")
                    detachOverlay()
                    stateHolder.setHasOverlayPermission(canDrawOverlays(context))
                }
            }
        }
    }

    @Composable
    private fun OverlayContent() {
        val trackState by mediaPlayerHandler.nowPlayingState.collectAsState()
        val controlState by mediaPlayerHandler.controlState.collectAsState()
        val mediaState by mediaPlayerHandler.simpleMediaState.collectAsState()
        val hostState by stateHolder.hostState.collectAsState()
        val showLyric by MelophileIslandPreferences.showLyric(dataStoreManager).collectAsState(initial = true)
        val scale by MelophileIslandPreferences.scale(dataStoreManager).collectAsState(initial = 1f)
        val themeMode by dataStoreManager.themeMode.collectAsState(initial = DataStoreManager.THEME_MODE_DARK)

        val isDark =
            when (themeMode) {
                DataStoreManager.THEME_MODE_LIGHT -> false
                DataStoreManager.THEME_MODE_SYSTEM -> isSystemInDarkTheme()
                else -> true
            }

        val duration = mediaPlayerHandler.getPlayerDuration().coerceAtLeast(1L)
        val position =
            when (val ms = mediaState) {
                is SimpleMediaState.Progress -> ms.progress
                is SimpleMediaState.Buffering -> ms.position
                else -> mediaPlayerHandler.getProgress()
            }
        val progressFraction = (position.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
        val (availableWidthDp, _, _, _) = readDisplayGeometry()

        val uiState =
            MelophileIslandUiState(
                trackId = trackState.mediaItem.mediaId,
                title = trackState.mediaItem.metadata.title ?: "",
                artist = trackState.mediaItem.metadata.artist ?: "",
                artworkUrl = trackState.mediaItem.metadata.artworkUri?.toString(),
                isPlaying = controlState.isPlaying,
                isLiked = controlState.isLiked,
                progressFraction = progressFraction,
                syncedLyric = hostState.currentSyncedLyric,
                showSyncedLyric = showLyric,
                artworkSeedColor = hostState.artworkSeedColor,
                isNextAvailable = controlState.isNextAvailable,
                isPreviousAvailable = controlState.isPreviousAvailable,
            )

        val actions =
            MelophileIslandActions(
                onPlayPause = { scope.launch { mediaPlayerHandler.onPlayerEvent(PlayerEvent.PlayPause) } },
                onNext = { scope.launch { mediaPlayerHandler.onPlayerEvent(PlayerEvent.Next) } },
                onPrevious = { scope.launch { mediaPlayerHandler.onPlayerEvent(PlayerEvent.SkipToPrevious) } },
                onToggleLike = { mediaPlayerHandler.toggleLike() },
                onOpenPlayer = { openPlayerActivity() },
            )

        MaterialTheme {
            MelophileIslandOverlay(
                state = uiState,
                actions = actions,
                availableWidthDp = availableWidthDp,
                cameraGapDp = lastPlacement?.cameraGapDp ?: MelophileIslandSpec.DEFAULT_CAMERA_GAP_DP,
                scale = scale,
                isDark = isDark,
                reducedMotion = isReducedMotionEnabled(context),
                expanded = expandedState.value,
                onExpandedChange = { newExpanded ->
                    expandedState.value = newExpanded
                    updateWindowPosition()
                },
            )
        }
    }

    private fun updateWindowPosition() {
        val view = overlayView ?: return
        val wm = windowManager ?: return
        val lp = layoutParams ?: return
        val settings = latestSettings ?: SettingsSnapshot(true, true, 0f, 0f, 1f, DataStoreManager.THEME_MODE_DARK)
        scope.launch {
            val (availableWidthDp, availableHeightDp, topInsetDp, cutouts) = readDisplayGeometry()
            val placement =
                computeIslandPlacement(
                    availableWidthDp = availableWidthDp,
                    availableHeightDp = availableHeightDp,
                    topInsetDp = topInsetDp,
                    cutoutRects = cutouts,
                    userOffsetXDp = settings.offsetX,
                    userOffsetYDp = settings.offsetY,
                    scale = settings.scale,
                    progress = if (expandedState.value) 1f else 0f,
                )
            lastPlacement = placement
            val density = context.resources.displayMetrics.density
            lp.flags = windowFlagsFor(expandedState.value)
            lp.x = (placement.xDp * density).toInt()
            lp.y = (placement.yDp * density).toInt()
            try {
                wm.updateViewLayout(view, lp)
            } catch (_: Throwable) {
                detachOverlay()
            }
        }
    }

    private fun detachOverlay() {
        expandedState.value = false
        val view = overlayView ?: return
        overlayView = null
        layoutParams = null
        try {
            view.disposeComposition()
            windowManager?.removeViewImmediate(view)
        } catch (_: Throwable) {
        }
        overlayLifecycleOwner?.destroy()
        overlayLifecycleOwner = null
    }

    private fun openPlayerActivity() {
        try {
            val activityClass = Class.forName("com.maxrave.simpmusic.MainActivity")
            val intent =
                Intent(context, activityClass).apply {
                    action = "android.intent.action.MUSIC_PLAYER"
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                }
            context.startActivity(intent)
        } catch (e: Throwable) {
            Logger.w(TAG, "Failed to open MainActivity from island: ${e.message}")
        }
    }

    private fun windowFlagsFor(expanded: Boolean): Int {
        val base = WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
        return if (expanded) {
            base or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH
        } else {
            base or WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
        }
    }

    private data class DisplayGeometry(
        val widthDp: Float,
        val heightDp: Float,
        val topInsetDp: Float,
        val cutouts: List<IslandCutoutRectDp>,
    )

    @Suppress("DEPRECATION")
    private fun readDisplayGeometry(): DisplayGeometry {
        val density = context.resources.displayMetrics.density.coerceAtLeast(1f)
        val wm = windowManager ?: return DisplayGeometry(360f, 800f, 24f, emptyList())
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val metrics = wm.currentWindowMetrics
            val bounds = metrics.bounds
            val insets = metrics.windowInsets
            val statusTop = insets.getInsetsIgnoringVisibility(WindowInsets.Type.statusBars()).top / density
            val cutoutRects =
                insets.displayCutout?.boundingRects?.map { r ->
                    IslandCutoutRectDp(
                        left = r.left / density,
                        top = r.top / density,
                        right = r.right / density,
                        bottom = r.bottom / density,
                    )
                } ?: emptyList()
            DisplayGeometry(
                widthDp = bounds.width() / density,
                heightDp = bounds.height() / density,
                topInsetDp = statusTop,
                cutouts = cutoutRects,
            )
        } else {
            val dm = DisplayMetrics()
            wm.defaultDisplay.getRealMetrics(dm)
            val statusHeightRes = context.resources.getIdentifier("status_bar_height", "dimen", "android")
            val topInset = if (statusHeightRes > 0) context.resources.getDimensionPixelSize(statusHeightRes) / density else 24f
            DisplayGeometry(
                widthDp = dm.widthPixels / density,
                heightDp = dm.heightPixels / density,
                topInsetDp = topInset,
                cutouts = emptyList(),
            )
        }
    }

    private fun registerScreenReceiver() {
        if (receiverRegistered) return
        val filter =
            IntentFilter().apply {
                addAction(Intent.ACTION_SCREEN_OFF)
                addAction(Intent.ACTION_SCREEN_ON)
                addAction(Intent.ACTION_USER_PRESENT)
            }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(screenReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            context.registerReceiver(screenReceiver, filter)
        }
        receiverRegistered = true
    }

    private fun unregisterScreenReceiver() {
        if (!receiverRegistered) return
        try {
            context.unregisterReceiver(screenReceiver)
        } catch (_: Throwable) {
        }
        receiverRegistered = false
    }

    companion object {
        fun canDrawOverlays(context: Context): Boolean =
            Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.canDrawOverlays(context)

        fun isReducedMotionEnabled(context: Context): Boolean =
            try {
                Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
            } catch (_: Throwable) {
                false
            }
    }
}

private class OverlayLifecycleOwner :
    LifecycleOwner,
    SavedStateRegistryOwner {
    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateController = SavedStateRegistryController.create(this)

    init {
        savedStateController.performRestore(null)
        lifecycleRegistry.currentState = Lifecycle.State.CREATED
    }

    fun moveToResumed() {
        lifecycleRegistry.currentState = Lifecycle.State.STARTED
        lifecycleRegistry.currentState = Lifecycle.State.RESUMED
    }

    fun destroy() {
        if (lifecycleRegistry.currentState != Lifecycle.State.DESTROYED) {
            lifecycleRegistry.currentState = Lifecycle.State.DESTROYED
        }
    }

    override val lifecycle: Lifecycle
        get() = lifecycleRegistry

    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateController.savedStateRegistry
}
