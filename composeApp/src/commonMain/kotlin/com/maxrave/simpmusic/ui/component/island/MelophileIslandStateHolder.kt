package com.maxrave.simpmusic.ui.component.island

import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Shared in-process state bridging UI-level context (expanded player, morph, PiP, video surface,
 * foreground state, active synced lyric line, and artwork seed color) to the Android system-wide
 * Melophile Island overlay and the in-app fallback without background polling.
 */
data class MelophileIslandHostState(
    val isAppInForeground: Boolean = false,
    val isExpandedPlayerVisible: Boolean = false,
    val isMorphActive: Boolean = false,
    val isInPictureInPicture: Boolean = false,
    val isVideoSurfaceActive: Boolean = false,
    val currentSyncedLyric: String? = null,
    val artworkSeedColor: Color? = null,
    val hasOverlayPermission: Boolean = false,
)

class MelophileIslandStateHolder {
    private val _hostState = MutableStateFlow(MelophileIslandHostState())
    val hostState: StateFlow<MelophileIslandHostState> = _hostState.asStateFlow()

    fun setAppForeground(inForeground: Boolean) {
        _hostState.update { if (it.isAppInForeground == inForeground) it else it.copy(isAppInForeground = inForeground) }
    }

    fun setExpandedOrMorph(
        expandedVisible: Boolean,
        morphActive: Boolean,
    ) {
        _hostState.update {
            if (it.isExpandedPlayerVisible == expandedVisible && it.isMorphActive == morphActive) {
                it
            } else {
                it.copy(
                    isExpandedPlayerVisible = expandedVisible,
                    isMorphActive = morphActive,
                )
            }
        }
    }

    fun setInPictureInPicture(inPip: Boolean) {
        _hostState.update { if (it.isInPictureInPicture == inPip) it else it.copy(isInPictureInPicture = inPip) }
    }

    fun setVideoSurfaceActive(active: Boolean) {
        _hostState.update { if (it.isVideoSurfaceActive == active) it else it.copy(isVideoSurfaceActive = active) }
    }

    fun setCurrentSyncedLyric(lyric: String?) {
        val clean = lyric?.takeIf { it.isNotBlank() }
        _hostState.update { if (it.currentSyncedLyric == clean) it else it.copy(currentSyncedLyric = clean) }
    }

    fun setArtworkSeedColor(color: Color?) {
        _hostState.update { if (it.artworkSeedColor == color) it else it.copy(artworkSeedColor = color) }
    }

    fun setHasOverlayPermission(granted: Boolean) {
        _hostState.update { if (it.hasOverlayPermission == granted) it else it.copy(hasOverlayPermission = granted) }
    }
}
