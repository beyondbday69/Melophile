@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.maxrave.simpmusic.ui.screen.player.content

import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.maxrave.simpmusic.ui.component.ExplicitBadge
import com.maxrave.simpmusic.ui.screen.player.LocalPlayerFullBounds
import com.maxrave.simpmusic.ui.screen.player.PlayerElementBounds
import com.maxrave.simpmusic.ui.screen.player.PlayerMorphCurves
import com.maxrave.simpmusic.viewModel.NowPlayingScreenData

internal val ExplicitSize = 16.dp
internal val ExplicitGap = 4.dp

@Composable
internal fun FullPlayerTrackLabels(
    track: NowPlayingScreenData,
    titleStyle: TextStyle,
    artistStyle: TextStyle,
    onArtistClick: () -> Unit,
    spacing: Dp = 4.dp,
    offsetY: () -> Float = { 0f },
) {
    val bounds = LocalPlayerFullBounds.current
    val progress = LocalNowPlayingMorphProgress.current
    val atRest by remember(progress) { derivedStateOf { PlayerMorphCurves.isFullRest(progress.value) } }
    SideEffect {
        bounds?.titleSp = titleStyle.fontSize.value
        bounds?.artistSp = artistStyle.fontSize.value
        bounds?.titleColor = titleStyle.color
        bounds?.artistColor = artistStyle.color
    }
    PlayerTrackLabels(
        title = track.nowPlayingTitle,
        artist = track.artistName,
        explicit = track.isExplicit,
        titleStyle = titleStyle,
        artistStyle = artistStyle,
        bounds = bounds,
        marquee = atRest,
        spacing = spacing,
        offsetY = offsetY,
        onArtistClick = onArtistClick,
    )
}

// The row always reserves the same height, even when the track changes while expanded.
// Its bounds include the badge and gap so a previous track's explicit flag cannot shift text.
@Composable
internal fun PlayerTrackLabels(
    title: String,
    artist: String,
    explicit: Boolean,
    titleStyle: TextStyle,
    artistStyle: TextStyle,
    bounds: PlayerElementBounds?,
    marquee: Boolean,
    spacing: Dp = 0.dp,
    offsetY: () -> Float = { 0f },
    onArtistClick: (() -> Unit)? = null,
) {
    val scroll = Modifier.basicMarquee(iterations = if (marquee) Int.MAX_VALUE else 0).focusable()
    val titleCoords = remember { object { var value: LayoutCoordinates? = null } }
    val artistRowCoords = remember { object { var value: LayoutCoordinates? = null } }
    LaunchedEffect(bounds, title, artist, explicit) {
        if (bounds != null) {
            titleCoords.value?.takeIf { it.isAttached }?.let {
                bounds.title = it.boundsInRoot().translate(0f, -offsetY())
            }
            artistRowCoords.value?.takeIf { it.isAttached }?.let {
                bounds.artistRow = it.boundsInRoot().translate(0f, -offsetY())
            }
        }
    }
    Text(
        text = title,
        style = titleStyle,
        maxLines = 1,
        modifier = Modifier.fillMaxWidth().onGloballyPositioned {
            titleCoords.value = it
            bounds?.title = it.boundsInRoot().translate(0f, -offsetY())
        }.then(scroll),
    )
    Spacer(Modifier.height(spacing))
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 20.dp).onGloballyPositioned {
            artistRowCoords.value = it
            bounds?.artistRow = it.boundsInRoot().translate(0f, -offsetY())
        },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (explicit) {
            ExplicitBadge(Modifier.size(ExplicitSize))
            Spacer(Modifier.width(ExplicitGap))
        }
        Text(
            text = artist,
            style = artistStyle,
            maxLines = 1,
            modifier = Modifier.weight(1f).then(scroll)
                .then(if (onArtistClick != null) Modifier.clickable(onClick = onArtistClick) else Modifier),
        )
    }
}
