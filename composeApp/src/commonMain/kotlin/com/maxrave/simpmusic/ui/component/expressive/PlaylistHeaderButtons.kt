package com.maxrave.simpmusic.ui.component.expressive

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.maxrave.domain.data.entities.DownloadState
import com.maxrave.simpmusic.ui.component.DownloadingIndicator
import com.maxrave.simpmusic.ui.icon.ArrowBack
import com.maxrave.simpmusic.ui.icon.DownloadForOffline
import com.maxrave.simpmusic.ui.icon.Pause
import com.maxrave.simpmusic.ui.icon.PlayArrow
import com.maxrave.simpmusic.ui.icon.Shuffle
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.theme.typo
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.artist_back
import simpmusic.composeapp.generated.resources.baseline_downloaded

/** Tonal squircle shared by playlist headers; feedback never overshoots. */
@Composable
internal fun PlaylistHeaderIconButton(
    imageVector: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing),
        label = "playlistHeaderIconScale",
    )
    val containerColor by animateColorAsState(
        targetValue =
            if (isPressed) {
                MaterialTheme.colorScheme.surfaceContainerHighest
            } else {
                MaterialTheme.colorScheme.surfaceContainerHigh
            },
        animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
        label = "playlistHeaderIconColor",
    )
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier =
            modifier
                .size(46.dp)
                .semantics { this.contentDescription = contentDescription }
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                },
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Icon(
                imageVector = imageVector,
                contentDescription = null,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

/** Connected tonal segment: rounded outer caps, narrow inner seams, and tweened press morphing. */
@Composable
internal fun PlaylistHeaderGroupButton(
    contentDescription: String,
    onClick: () -> Unit,
    isFirst: Boolean,
    isLast: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val restingStart = if (isFirst) 20.dp else 8.dp
    val restingEnd = if (isLast) 20.dp else 8.dp
    val startCorner by animateDpAsState(
        targetValue = if (isPressed) 20.dp else restingStart,
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
        label = "playlistHeaderGroupStartCorner",
    )
    val endCorner by animateDpAsState(
        targetValue = if (isPressed) 20.dp else restingEnd,
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
        label = "playlistHeaderGroupEndCorner",
    )
    val containerColor by animateColorAsState(
        targetValue =
            if (isPressed) {
                MaterialTheme.colorScheme.surfaceContainerHighest
            } else {
                MaterialTheme.colorScheme.surfaceContainerHigh
            },
        animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
        label = "playlistHeaderGroupColor",
    )
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing),
        label = "playlistHeaderGroupScale",
    )
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape =
            RoundedCornerShape(
                topStart = startCorner,
                bottomStart = startCorner,
                topEnd = endCorner,
                bottomEnd = endCorner,
            ),
        color = containerColor,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier =
            modifier
                .size(46.dp)
                .semantics { this.contentDescription = contentDescription }
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                },
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            content()
        }
    }
}

/** Download segment shared by online and local playlist headers. */
@Composable
internal fun PlaylistHeaderDownloadButton(
    downloadState: Int,
    onClick: () -> Unit,
    isFirst: Boolean,
    isLast: Boolean,
    modifier: Modifier = Modifier,
) {
    PlaylistHeaderGroupButton(
        contentDescription =
            when (downloadState) {
                DownloadState.STATE_DOWNLOADED -> "Downloaded"
                DownloadState.STATE_DOWNLOADING -> "Downloading"
                else -> "Download"
            },
        onClick = onClick,
        isFirst = isFirst,
        isLast = isLast,
        modifier = modifier,
    ) {
        Crossfade(targetState = downloadState, label = "playlistHeaderDownload") { state ->
            when (state) {
                DownloadState.STATE_DOWNLOADED ->
                    Icon(
                        painter = painterResource(Res.drawable.baseline_downloaded),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                    )

                DownloadState.STATE_DOWNLOADING ->
                    DownloadingIndicator(modifier = Modifier.size(24.dp))

                else ->
                    Icon(
                        imageVector = SimpIcons.DownloadForOffline,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                    )
            }
        }
    }
}

/** Connected Play/Pause + Shuffle controls using the online playlist's sizing and motion. */
@Composable
internal fun PlaylistHeaderActions(
    isThisPlaying: Boolean,
    onShuffle: () -> Unit,
    onPlay: () -> Unit,
    modifier: Modifier = Modifier,
    isRadio: Boolean = false,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val playLabel = if (isThisPlaying) "Pause" else "Play"
        PlaylistActionSegment(
            onClick = onPlay,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            startCorner = 25.dp,
            endCorner = if (isRadio) 25.dp else 8.dp,
            contentDescription = playLabel,
            contentPadding = PaddingValues(horizontal = 22.dp),
        ) {
            AnimatedContent(
                targetState = isThisPlaying,
                transitionSpec = {
                    (scaleIn(tween(180, easing = FastOutSlowInEasing), initialScale = 0.6f) + fadeIn(tween(150)))
                        .togetherWith(scaleOut(tween(120, easing = FastOutSlowInEasing), targetScale = 0.6f) + fadeOut(tween(100)))
                },
                label = "playlistPlayPauseIconAnim",
            ) { playing ->
                Icon(
                    imageVector = if (playing) SimpIcons.Pause else SimpIcons.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            AnimatedContent(
                targetState = playLabel,
                transitionSpec = {
                    (slideInVertically(tween(180, easing = FastOutSlowInEasing)) { it / 2 } + fadeIn(tween(150)))
                        .togetherWith(slideOutVertically(tween(120, easing = FastOutSlowInEasing)) { -it / 2 } + fadeOut(tween(100)))
                },
                label = "playlistPlayPauseTextAnim",
            ) { label ->
                Text(
                    text = label,
                    style = typo().jakarta().titleSmall.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                )
            }
        }

        if (!isRadio) {
            PlaylistActionSegment(
                onClick = onShuffle,
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface,
                startCorner = 8.dp,
                endCorner = 25.dp,
                contentDescription = "Shuffle",
                fixedWidth = 52.dp,
                contentPadding = PaddingValues(0.dp),
            ) {
                Icon(
                    imageVector = SimpIcons.Shuffle,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
private fun PlaylistActionSegment(
    onClick: () -> Unit,
    containerColor: Color,
    contentColor: Color,
    startCorner: Dp,
    endCorner: Dp,
    contentDescription: String,
    modifier: Modifier = Modifier,
    fixedWidth: Dp? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp),
    content: @Composable RowScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val restingStart = startCorner
    val restingEnd = endCorner
    val start by animateDpAsState(
        targetValue = if (isPressed) 25.dp else restingStart,
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
        label = "playlistActionStartCorner",
    )
    val end by animateDpAsState(
        targetValue = if (isPressed) 25.dp else restingEnd,
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
        label = "playlistActionEndCorner",
    )
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
        label = "playlistActionScale",
    )
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape =
            RoundedCornerShape(
                topStart = start,
                bottomStart = start,
                topEnd = end,
                bottomEnd = end,
            ),
        color = containerColor,
        contentColor = contentColor,
        modifier =
            modifier
                .then(if (fixedWidth != null) Modifier.size(fixedWidth, 50.dp) else Modifier.height(50.dp))
                .semantics { this.contentDescription = contentDescription }
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                },
    ) {
        Row(
            modifier = Modifier.padding(contentPadding).animateContentSize(tween(200, easing = FastOutSlowInEasing)),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}


@Composable
internal fun CollectionBackButton(onBack: () -> Unit) {
    PlaylistHeaderIconButton(
        imageVector = SimpIcons.ArrowBack,
        contentDescription = stringResource(Res.string.artist_back),
        onClick = onBack,
        modifier = Modifier.padding(horizontal = 8.dp).size(48.dp),
    )
}
