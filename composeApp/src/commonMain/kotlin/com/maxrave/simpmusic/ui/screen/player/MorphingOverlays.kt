package com.maxrave.simpmusic.ui.screen.player

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.maxrave.simpmusic.ui.component.ExplicitBadge
import com.maxrave.simpmusic.ui.theme.typo
import kotlin.math.roundToInt

@Composable
fun MorphingArtworkOverlay(
    artworkUrl: String?,
    progress: State<Float>,
    fromBounds: Rect?,
    toBounds: Rect?,
) {
    val progressValue = progress.value
    if (progressValue !in 0.001f..0.999f || fromBounds == null || toBounds == null || fromBounds.width <= 0f || toBounds.width <= 0f) {
        return
    }

    val safeProgress = progressValue.coerceIn(0f, 1f)
    val density = LocalDensity.current
    val currentLeft = lerp(fromBounds.left, toBounds.left, safeProgress)
    val currentTop = lerp(fromBounds.top, toBounds.top, safeProgress)
    val currentWidth = lerp(fromBounds.width, toBounds.width, safeProgress)
    val currentHeight = lerp(fromBounds.height, toBounds.height, safeProgress)

    // Corner radius: smoothly scales from MiniPlayer circle to NowPlaying card corner
    val startRadius = fromBounds.width / 2f
    val targetRadius = with(density) { 28.dp.toPx() }
    val currentRadius = lerp(startRadius, targetRadius, safeProgress).coerceAtLeast(0f)
    val shape = RoundedCornerShape(with(density) { currentRadius.toDp() })

    // Continuous symmetric cross-fade:
    // Seamless handoff from MiniPlayer (0.00..0.15) and into NowPlaying resting card (0.85..1.00)
    val alpha =
        when {
            progressValue < 0.15f -> (progressValue / 0.15f).coerceIn(0f, 1f)
            progressValue > 0.85f -> ((1f - progressValue) / 0.15f).coerceIn(0f, 1f)
            else -> 1f
        }

    val context = LocalPlatformContext.current
    val imageRequest =
        remember(artworkUrl) {
            ImageRequest.Builder(context)
                .data(artworkUrl)
                .crossfade(false)
                .build()
        }

    Box(
        modifier =
            Modifier
                .offset { IntOffset(currentLeft.roundToInt(), currentTop.roundToInt()) }
                .size(
                    width = with(density) { currentWidth.toDp() },
                    height = with(density) { currentHeight.toDp() },
                )
                .clip(shape)
                .graphicsLayer { this.alpha = alpha },
    ) {
        AsyncImage(
            model = imageRequest,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
fun MorphingTextOverlay(
    title: String?,
    artist: String?,
    isExplicit: Boolean,
    progress: State<Float>,
    fromBounds: Rect?,
    toBounds: Rect?,
) {
    val progressValue = progress.value
    if (progressValue !in 0.001f..0.999f || fromBounds == null || toBounds == null || fromBounds.width <= 0f || toBounds.width <= 0f || title.isNullOrBlank()) {
        return
    }

    val safeProgress = progressValue.coerceIn(0f, 1f)
    val density = LocalDensity.current
    val currentLeft = lerp(fromBounds.left, toBounds.left, safeProgress)
    val currentTop = lerp(fromBounds.top, toBounds.top, safeProgress)
    val currentWidth = lerp(fromBounds.width, toBounds.width, safeProgress)

    // Dynamic typography scaling between MiniPlayer and NowPlaying
    // MiniPlayer title is ~13.sp (titleSmall), NowPlaying title is 18.sp (titleMedium)
    val currentTitleSize = lerp(13f, 18f, safeProgress).coerceAtLeast(1f).sp
    // MiniPlayer artist is ~10.5sp (bodySmall), NowPlaying artist is 13.5sp (bodyMedium)
    val currentArtistSize = lerp(10.5f, 13.5f, safeProgress).coerceAtLeast(1f).sp
    // Dynamic vertical spacing between title and artist row
    val currentSpacing = lerp(0f, 3.5f, safeProgress).coerceAtLeast(0f).dp

    // Continuous symmetric cross-fade matching artwork overlay
    val alpha =
        when {
            progressValue < 0.15f -> (progressValue / 0.15f).coerceIn(0f, 1f)
            progressValue > 0.85f -> ((1f - progressValue) / 0.15f).coerceIn(0f, 1f)
            else -> 1f
        }

    Column(
        modifier =
            Modifier
                .offset { IntOffset(currentLeft.roundToInt(), currentTop.roundToInt()) }
                .width(with(density) { currentWidth.toDp() })
                .graphicsLayer { this.alpha = alpha },
    ) {
        Text(
            text = title,
            style = typo().titleMedium.copy(fontSize = currentTitleSize),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(currentSpacing))
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (isExplicit) {
                ExplicitBadge(
                    modifier =
                        Modifier
                            .size(lerp(16f, 20f, progressValue).dp)
                            .padding(end = 4.dp),
                )
            }
            Text(
                text = artist ?: "",
                style = typo().bodyMedium.copy(fontSize = currentArtistSize),
                color = Color.White.copy(alpha = lerp(0.7f, 0.85f, progressValue)),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

fun nowPlayingContentAlpha(progress: Float): Float =
    ((progress - 0.05f) / 0.95f).coerceIn(0f, 1f)

fun lerp(start: Float, stop: Float, fraction: Float): Float =
    start + (stop - start) * fraction
