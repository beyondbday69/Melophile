@file:OptIn(ExperimentalSharedTransitionApi::class)

package com.maxrave.simpmusic.ui.screen.player

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp as lerpColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.maxrave.simpmusic.ui.component.ExplicitBadge
import com.maxrave.simpmusic.ui.component.HeartCheckBox
import com.maxrave.simpmusic.ui.icon.Favorite
import com.maxrave.simpmusic.ui.icon.FavoriteBorder
import com.maxrave.simpmusic.ui.icon.Pause
import com.maxrave.simpmusic.ui.icon.PlayArrow
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.theme.typo
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Single zero-duplicate morph layer drawn strictly while 0 < p < 1.
 *
 * Driven entirely by [progress] inside layout/draw/graphicsLayer lambdas so every animation
 * frame runs at 60 fps with zero per-frame recomposition.
 *
 * Shares the 7 required elements once (no duplicates, no crossfade copies):
 *  1. Card background (asymmetric mini pill corners -> full screen 0dp, surfaceContainer -> backdrop)
 *  2. Album art (circle -> full artwork rounded rect, corner radius easing q*q)
 *  3. Title (keeps mini player font typo().titleSmall in both states, scaled via TransformOrigin(0,0))
 *  4. Artist (keeps mini player font typo().bodySmall(10sp) in both states, scaled via TransformOrigin(0,0))
 *  5. Explicit badge
 *  6. Heart toggle
 *  7. Play/Pause pill (position, size, corners, container color, icon color)
 *
 * Plus the non-shared mini progress ring following the art and fading out in the first 25%.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SharedPlayerMorphLayer(
    progress: State<Float>,
    miniBounds: PlayerElementBounds,
    fullBounds: PlayerElementBounds,
    artworkUrl: String?,
    title: String?,
    artist: String?,
    isExplicit: Boolean,
    isLiked: Boolean,
    isPlaying: Boolean,
    trackProgress: State<Float>,
    screenWidthPx: Float,
    screenHeightPx: Float,
    defaultCardStartColor: Color,
    defaultCardEndColor: Color,
    defaultPlayStartColor: Color,
    defaultPlayEndColor: Color,
    defaultPlayStartContentColor: Color,
    defaultPlayEndContentColor: Color,
    defaultHeartStartTint: Color,
    defaultHeartEndTint: Color,
    defaultRingColor: Color,
    defaultRingTrackColor: Color,
    waveStyle: String = com.maxrave.simpmusic.viewModel.SharedViewModel.WAVE_STYLE_EXPRESSIVE,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val fallbackCardFrom = miniBounds.card ?: Rect(
        left = with(density) { 11.dp.toPx() },
        top = screenHeightPx - with(density) { 130.dp.toPx() },
        right = screenWidthPx - with(density) { 74.dp.toPx() },
        bottom = screenHeightPx - with(density) { 72.dp.toPx() },
    )
    val fallbackCardTo = fullBounds.card ?: Rect(0f, 0f, screenWidthPx, screenHeightPx)

    val fallbackArtFrom = miniBounds.art ?: Rect(
        left = fallbackCardFrom.left + with(density) { 15.dp.toPx() },
        top = fallbackCardFrom.top + (fallbackCardFrom.height - with(density) { 28.dp.toPx() }) / 2f,
        right = fallbackCardFrom.left + with(density) { 43.dp.toPx() },
        bottom = fallbackCardFrom.top + (fallbackCardFrom.height + with(density) { 28.dp.toPx() }) / 2f,
    )
    val fallbackArtTo = fullBounds.art ?: run {
        val hPad = with(density) { 20.dp.toPx() }
        val artSize = (screenWidthPx - 2 * hPad).coerceAtLeast(1f)
        val top = with(density) { 100.dp.toPx() }
        Rect(hPad, top, hPad + artSize, top + artSize)
    }

    val fallbackTitleFrom = miniBounds.title ?: Rect(
        left = fallbackArtFrom.right + with(density) { 16.dp.toPx() },
        top = fallbackCardFrom.top + with(density) { 12.dp.toPx() },
        right = fallbackCardFrom.right - with(density) { 48.dp.toPx() },
        bottom = fallbackCardFrom.top + with(density) { 30.dp.toPx() },
    )
    val fallbackTitleTo = fullBounds.title ?: Rect(
        left = with(density) { 20.dp.toPx() },
        top = fallbackArtTo.bottom + with(density) { 24.dp.toPx() },
        right = screenWidthPx - with(density) { 80.dp.toPx() },
        bottom = fallbackArtTo.bottom + with(density) { 52.dp.toPx() },
    )

    val fallbackArtistFrom = miniBounds.artist ?: Rect(
        left = fallbackTitleFrom.left,
        top = fallbackTitleFrom.bottom,
        right = fallbackTitleFrom.right,
        bottom = fallbackTitleFrom.bottom + with(density) { 14.dp.toPx() },
    )
    val fallbackArtistTo = fullBounds.artist ?: Rect(
        left = fallbackTitleTo.left,
        top = fallbackTitleTo.bottom + with(density) { 4.dp.toPx() },
        right = fallbackTitleTo.right,
        bottom = fallbackTitleTo.bottom + with(density) { 24.dp.toPx() },
    )

    val fallbackHeartFrom = miniBounds.heart ?: Rect(
        left = fallbackCardFrom.right - with(density) { 42.dp.toPx() },
        top = fallbackCardFrom.center.y - with(density) { 18.dp.toPx() },
        right = fallbackCardFrom.right - with(density) { 6.dp.toPx() },
        bottom = fallbackCardFrom.center.y + with(density) { 18.dp.toPx() },
    )
    val fallbackHeartTo = fullBounds.heart ?: Rect(
        left = screenWidthPx - with(density) { 68.dp.toPx() },
        top = fallbackTitleTo.top,
        right = screenWidthPx - with(density) { 20.dp.toPx() },
        bottom = fallbackTitleTo.top + with(density) { 48.dp.toPx() },
    )

    val fallbackPlayFrom = miniBounds.play ?: Rect(
        left = fallbackCardFrom.right + with(density) { 5.dp.toPx() },
        top = fallbackCardFrom.top,
        right = fallbackCardFrom.right + with(density) { 61.dp.toPx() },
        bottom = fallbackCardFrom.bottom,
    )
    val fallbackPlayTo = fullBounds.play ?: Rect(
        left = screenWidthPx * 0.28f,
        top = fallbackArtistTo.bottom + with(density) { 80.dp.toPx() },
        right = screenWidthPx * 0.72f,
        bottom = fallbackArtistTo.bottom + with(density) { 148.dp.toPx() },
    )

    val cardStartColor = if (miniBounds.cardColor != Color.Unspecified) miniBounds.cardColor else defaultCardStartColor
    val cardEndColor = if (fullBounds.cardColor != Color.Unspecified) fullBounds.cardColor else defaultCardEndColor
    val playStartColor = if (miniBounds.playColor != Color.Unspecified) miniBounds.playColor else defaultPlayStartColor
    val playEndColor = if (fullBounds.playColor != Color.Unspecified) fullBounds.playColor else defaultPlayEndColor
    val playStartContent = if (miniBounds.playContentColor != Color.Unspecified) miniBounds.playContentColor else defaultPlayStartContentColor
    val playEndContent = if (fullBounds.playContentColor != Color.Unspecified) fullBounds.playContentColor else defaultPlayEndContentColor
    val heartStartTint = if (miniBounds.heartTint != Color.Unspecified) miniBounds.heartTint else defaultHeartStartTint
    val heartEndTint = if (fullBounds.heartTint != Color.Unspecified) fullBounds.heartTint else defaultHeartEndTint

    val context = LocalPlatformContext.current
    val imageRequest = remember(artworkUrl, context) {
        ImageRequest.Builder(context)
            .data(artworkUrl)
            .crossfade(false)
            .build()
    }

    val targetArtCornerPx = with(density) { 28.dp.toPx() }
    val ringStrokePx = with(density) { 3.dp.toPx() }
    // Match MiniPlayer's exact 44dp ring container with 3dp stroke (centerline radius = 20.5dp)
    val miniRingCenterRadiusPx = with(density) { (44.dp - 3.dp).toPx() / 2f }
    val miniCardStartRadiusPx = with(density) { 29.dp.toPx() }
    val miniCardEndRadiusPx = with(density) { 16.dp.toPx() }
    val miniPlayStartRadiusPx = with(density) { miniBounds.playCornerStart.toPx() }
    val miniPlayEndRadiusPx = with(density) { miniBounds.playCornerEnd.toPx() }
    val fullPlayRadiusPx = with(density) { if (isPlaying) 22.dp.toPx() else 34.dp.toPx() }

    val playPath = remember { Path() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                // Only render strictly between 0 and 1 to guarantee zero duplicates at rest
                alpha = if (PlayerMorphCurves.isMorphing(progress.value)) 1f else 0f
            },
    ) {

        // 2. Non-shared Progress Ring: uses the exact same CircularWavyProgressIndicator / waveStyle
        // as MiniPlayer so the wave never snaps from flat to wavy when returning to MiniPlayer.
        val ringStroke = remember(density) {
            Stroke(width = with(density) { 3.dp.toPx() }, cap = StrokeCap.Round)
        }
        val ringBaseSizePx = with(density) { 44.dp.toPx() }
        Box(
            modifier = Modifier
                .size(44.dp)
                .graphicsLayer {
                    val p = progress.value
                    val ringAlpha = PlayerMorphCurves.ringAlpha(p)
                    alpha = ringAlpha
                    if (ringAlpha > 0.001f) {
                        val artSize = lerp(fallbackArtFrom.width, fallbackArtTo.width, p).coerceAtLeast(1f)
                        val ax = lerp(fallbackArtFrom.left, fallbackArtTo.left, p)
                        val ay = PlayerMorphCurves.artTop(fallbackArtFrom.top, fallbackArtTo.top, p)
                        val cx = ax + artSize / 2f
                        val cy = ay + artSize / 2f
                        val targetDiameter = (miniRingCenterRadiusPx + (artSize - fallbackArtFrom.width) / 2f) * 2f + ringStrokePx
                        val scale = (targetDiameter / ringBaseSizePx).coerceAtLeast(0.01f)
                        transformOrigin = TransformOrigin(0.5f, 0.5f)
                        translationX = cx - ringBaseSizePx / 2f
                        translationY = cy - ringBaseSizePx / 2f
                        scaleX = scale
                        scaleY = scale
                    }
                },
        ) {
            when (waveStyle) {
                com.maxrave.simpmusic.viewModel.SharedViewModel.WAVE_STYLE_FLAT -> {
                    CircularProgressIndicator(
                        progress = { trackProgress.value },
                        modifier = Modifier.fillMaxSize(),
                        color = defaultRingColor,
                        trackColor = defaultRingTrackColor,
                        strokeWidth = 3.dp,
                        strokeCap = StrokeCap.Round,
                    )
                }
                com.maxrave.simpmusic.viewModel.SharedViewModel.WAVE_STYLE_GENTLE -> {
                    CircularWavyProgressIndicator(
                        progress = { trackProgress.value },
                        modifier = Modifier.fillMaxSize(),
                        color = defaultRingColor,
                        trackColor = defaultRingTrackColor,
                        stroke = ringStroke,
                        trackStroke = ringStroke,
                        amplitude = { p -> if (p > 0f && isPlaying) 0.5f else 0f },
                    )
                }
                else -> {
                    CircularWavyProgressIndicator(
                        progress = { trackProgress.value },
                        modifier = Modifier.fillMaxSize(),
                        color = defaultRingColor,
                        trackColor = defaultRingTrackColor,
                        stroke = ringStroke,
                        trackStroke = ringStroke,
                        amplitude = { p -> if (p > 0f && isPlaying) 1f else 0f },
                    )
                }
            }
        }

        // 3. Shared Album Art (single AsyncImage, GPU sub-pixel scale+translate with q*q corner easing, zero re-measure jitter)
        val artBaseW = fallbackArtTo.width.coerceAtLeast(1f)
        val artBaseH = fallbackArtTo.height.coerceAtLeast(1f)
        Box(
            modifier = Modifier
                .layout { measurable, _ ->
                    val placeable = measurable.measure(
                        Constraints.fixed(
                            artBaseW.roundToInt().coerceAtLeast(1),
                            artBaseH.roundToInt().coerceAtLeast(1),
                        ),
                    )
                    layout(screenWidthPx.roundToInt().coerceAtLeast(1), screenHeightPx.roundToInt().coerceAtLeast(1)) {
                        placeable.place(0, 0)
                    }
                }
                .graphicsLayer {
                    val p = progress.value
                    val w = lerp(fallbackArtFrom.width, fallbackArtTo.width, p).coerceAtLeast(1f)
                    val h = lerp(fallbackArtFrom.height, fallbackArtTo.height, p).coerceAtLeast(1f)
                    val sx = w / artBaseW
                    val sy = h / artBaseH
                    transformOrigin = TransformOrigin(0f, 0f)
                    translationX = lerp(fallbackArtFrom.left, fallbackArtTo.left, p)
                    translationY = PlayerMorphCurves.artTop(fallbackArtFrom.top, fallbackArtTo.top, p)
                    scaleX = sx
                    scaleY = sy
                    val visualRadiusPx = PlayerMorphCurves.artCornerRadiusPx(w, targetArtCornerPx, p)
                    val unscaledRadiusPx = (visualRadiusPx / sx.coerceAtLeast(0.01f)).coerceAtLeast(0f)
                    clip = true
                    shape = RoundedCornerShape(with(density) { unscaledRadiusPx.toDp() })
                },
        ) {
            AsyncImage(
                model = imageRequest,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }

        // 4. Shared Title (keeps mini player font typo().titleSmall in BOTH states, scaled smoothly without premature ellipsis)
        if (!title.isNullOrBlank()) {
            val titleScaleTarget = remember(fallbackTitleFrom.height, fallbackTitleTo.height) {
                if (fallbackTitleFrom.height > 1f && fallbackTitleTo.height > 1f) {
                    (fallbackTitleTo.height / fallbackTitleFrom.height).coerceIn(1f, 1.8f)
                } else {
                    1.5f
                }
            }
            val titleMeasureMaxW = remember(fallbackTitleFrom.width, fallbackTitleTo.width, titleScaleTarget) {
                val unscaledFullW = fallbackTitleTo.width / titleScaleTarget.coerceAtLeast(1f)
                maxOf(fallbackTitleFrom.width, unscaledFullW).coerceAtLeast(1f).roundToInt()
            }
            val fullTitleColor = if (fullBounds.titleColor != Color.Unspecified) fullBounds.titleColor else Color.White
            Text(
                text = title,
                style = typo().titleSmall,
                color = lerpColor(miniBounds.titleColor, fullTitleColor, progress.value.coerceIn(0f, 1f)),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .layout { measurable, constraints ->
                        val placeable = measurable.measure(constraints.copy(minWidth = 0, maxWidth = titleMeasureMaxW))
                        layout(placeable.width, placeable.height) {
                            placeable.place(0, 0)
                        }
                    }
                    .graphicsLayer {
                        val p = progress.value
                        val scale = lerp(1f, titleScaleTarget, p)
                        transformOrigin = TransformOrigin(0f, 0f)
                        translationX = lerp(fallbackTitleFrom.left, fallbackTitleTo.left, p)
                        translationY = lerp(fallbackTitleFrom.top, fallbackTitleTo.top, p)
                        scaleX = scale
                        scaleY = scale
                    },
            )
        }

        // 5. Shared Explicit Badge (moves and scales smoothly with artist row)
        if (isExplicit) {
            val badgeFrom = miniBounds.badge ?: Rect(
                left = fallbackArtistFrom.left,
                top = fallbackArtistFrom.top + with(density) { 1.dp.toPx() },
                right = fallbackArtistFrom.left + with(density) { 16.dp.toPx() },
                bottom = fallbackArtistFrom.top + with(density) { 17.dp.toPx() },
            )
            val badgeTo = fullBounds.badge ?: Rect(
                left = fallbackArtistTo.left,
                top = fallbackArtistTo.top + with(density) { 1.dp.toPx() },
                right = fallbackArtistTo.left + with(density) { 16.dp.toPx() },
                bottom = fallbackArtistTo.top + with(density) { 17.dp.toPx() },
            )
            val badgeBasePx = with(density) { 20.dp.toPx() }
            ExplicitBadge(
                modifier = Modifier
                    .size(20.dp)
                    .graphicsLayer {
                        val p = progress.value
                        val targetW = lerp(badgeFrom.width.coerceAtLeast(1f), badgeTo.width.coerceAtLeast(1f), p)
                        val scale = (targetW / badgeBasePx).coerceIn(0.8f, 1.3f)
                        transformOrigin = TransformOrigin(0f, 0f)
                        translationX = lerp(badgeFrom.left, badgeTo.left, p)
                        translationY = lerp(badgeFrom.top, badgeTo.top, p)
                        scaleX = scale
                        scaleY = scale
                    }
                    .padding(end = 4.dp),
            )
        }

        // 6. Shared Artist (keeps mini player font typo().bodySmall(10sp) in BOTH states, scaled smoothly with exact badge gap & color morph)
        if (!artist.isNullOrBlank()) {
            val artistScaleTarget = remember(fallbackArtistFrom.height, fallbackArtistTo.height) {
                if (fallbackArtistFrom.height > 1f && fallbackArtistTo.height > 1f) {
                    (fallbackArtistTo.height / fallbackArtistFrom.height).coerceIn(1f, 1.5f)
                } else {
                    1.2f
                }
            }
            val artistMeasureMaxW = remember(fallbackArtistFrom.width, fallbackArtistTo.width, artistScaleTarget) {
                val unscaledFullW = fallbackArtistTo.width / artistScaleTarget.coerceAtLeast(1f)
                maxOf(fallbackArtistFrom.width, unscaledFullW).coerceAtLeast(1f).roundToInt()
            }
            val miniArtistColor = MaterialTheme.colorScheme.onSurfaceVariant
            val fullArtistColor = Color.White.copy(alpha = 0.8f)
            Text(
                text = artist,
                style = typo().bodySmall.copy(fontSize = 10.sp),
                color = lerpColor(miniArtistColor, fullArtistColor, progress.value.coerceIn(0f, 1f)),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .layout { measurable, constraints ->
                        val placeable = measurable.measure(constraints.copy(minWidth = 0, maxWidth = artistMeasureMaxW))
                        layout(placeable.width, placeable.height) {
                            placeable.place(0, 0)
                        }
                    }
                    .graphicsLayer {
                        val p = progress.value
                        val scale = lerp(1f, artistScaleTarget, p)
                        transformOrigin = TransformOrigin(0f, 0f)
                        translationX = lerp(fallbackArtistFrom.left, fallbackArtistTo.left, p)
                        translationY = lerp(fallbackArtistFrom.top, fallbackArtistTo.top, p)
                        scaleX = scale
                        scaleY = scale
                    },
            )
        }

        // 7. Shared Heart / Like Button (sub-pixel Canvas circle + GPU-transformed Icon, zero re-measure jitter or snap)
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val p = progress.value
                val q = p.coerceIn(0f, 1f)
                val bg = fullBounds.heartContainerColor.copy(alpha = fullBounds.heartContainerColor.alpha * q)
                if (bg.alpha > 0.001f) {
                    val diameter = lerp(fallbackHeartFrom.width, fallbackHeartTo.width, p).coerceAtLeast(1f)
                    val cx = lerp(fallbackHeartFrom.center.x, fallbackHeartTo.center.x, p)
                    val cy = lerp(fallbackHeartFrom.center.y, fallbackHeartTo.center.y, p)
                    drawCircle(color = bg, radius = diameter / 2f, center = Offset(cx, cy))
                }
            }
            val heartIconBasePx = with(density) { 24.dp.toPx() }
            Icon(
                imageVector = if (isLiked) SimpIcons.Favorite else SimpIcons.FavoriteBorder,
                contentDescription = null,
                tint = lerpColor(
                    if (isLiked) MaterialTheme.colorScheme.primary else heartStartTint,
                    heartEndTint,
                    progress.value.coerceIn(0f, 1f),
                ),
                modifier = Modifier
                    .size(24.dp)
                    .graphicsLayer {
                        val p = progress.value
                        val q = p.coerceIn(0f, 1f)
                        val cx = lerp(fallbackHeartFrom.center.x, fallbackHeartTo.center.x, p)
                        val cy = lerp(fallbackHeartFrom.center.y, fallbackHeartTo.center.y, p)
                        val scale = lerp(26f / 24f, 1f, q)
                        transformOrigin = TransformOrigin(0.5f, 0.5f)
                        translationX = cx - heartIconBasePx / 2f
                        translationY = cy - heartIconBasePx / 2f
                        scaleX = scale
                        scaleY = scale
                    },
            )
        }

        // 8. Shared Play/Pause Pill (sub-pixel Canvas rect + GPU-transformed Icon, zero re-measure jitter, exact 24dp -> 36dp icon)
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val p = progress.value
                val q = p.coerceIn(0f, 1f)
                val left = lerp(fallbackPlayFrom.left, fallbackPlayTo.left, p)
                val top = lerp(fallbackPlayFrom.top, fallbackPlayTo.top, p)
                val width = lerp(fallbackPlayFrom.width, fallbackPlayTo.width, p).coerceAtLeast(1f)
                val height = lerp(fallbackPlayFrom.height, fallbackPlayTo.height, p).coerceAtLeast(1f)
                val startR = lerp(miniPlayStartRadiusPx, fullPlayRadiusPx, q).coerceAtLeast(0f)
                val endR = lerp(miniPlayEndRadiusPx, fullPlayRadiusPx, q).coerceAtLeast(0f)
                val bg = lerpColor(playStartColor, playEndColor, q)
                playPath.reset()
                playPath.addRoundRect(
                    androidx.compose.ui.geometry.RoundRect(
                        left = left,
                        top = top,
                        right = left + width,
                        bottom = top + height,
                        topLeftCornerRadius = CornerRadius(startR, startR),
                        bottomLeftCornerRadius = CornerRadius(startR, startR),
                        topRightCornerRadius = CornerRadius(endR, endR),
                        bottomRightCornerRadius = CornerRadius(endR, endR),
                    ),
                )
                drawPath(path = playPath, color = bg)
            }
            val iconBasePx = with(density) { 24.dp.toPx() }
            Icon(
                imageVector = if (isPlaying) SimpIcons.Pause else SimpIcons.PlayArrow,
                contentDescription = null,
                tint = lerpColor(playStartContent, playEndContent, progress.value.coerceIn(0f, 1f)),
                modifier = Modifier
                    .size(24.dp)
                    .graphicsLayer {
                        val p = progress.value
                        val q = p.coerceIn(0f, 1f)
                        val cx = lerp(fallbackPlayFrom.center.x, fallbackPlayTo.center.x, p)
                        val cy = lerp(fallbackPlayFrom.center.y, fallbackPlayTo.center.y, p)
                        val scale = lerp(1f, 1.5f, q)
                        transformOrigin = TransformOrigin(0.5f, 0.5f)
                        translationX = cx - iconBasePx / 2f
                        translationY = cy - iconBasePx / 2f
                        scaleX = scale
                        scaleY = scale
                    },
            )
        }
    }
}

/**
 * Expanding card background layer rendered strictly BEHIND [NowPlayingScreen] while 0 < p < 1,
 * so full-only controls (header, down button, seek bar, prev/next, action row) visibly fade in
 * and slide up on top of it during the last 45%.
 */
@Composable
fun SharedPlayerCardLayer(
    progress: State<Float>,
    miniBounds: PlayerElementBounds,
    fullBounds: PlayerElementBounds,
    screenWidthPx: Float,
    screenHeightPx: Float,
    defaultCardStartColor: Color,
    defaultCardEndColor: Color,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val fallbackCardFrom = miniBounds.card ?: Rect(
        left = with(density) { 11.dp.toPx() },
        top = screenHeightPx - with(density) { 130.dp.toPx() },
        right = screenWidthPx - with(density) { 74.dp.toPx() },
        bottom = screenHeightPx - with(density) { 72.dp.toPx() },
    )
    val fallbackCardTo = fullBounds.card ?: Rect(0f, 0f, screenWidthPx, screenHeightPx)
    val cardStartColor = if (miniBounds.cardColor != Color.Unspecified) miniBounds.cardColor else defaultCardStartColor
    val cardEndColor = if (fullBounds.cardColor != Color.Unspecified) fullBounds.cardColor else defaultCardEndColor
    val miniCardStartRadiusPx = with(density) { 29.dp.toPx() }
    val miniCardEndRadiusPx = with(density) { 16.dp.toPx() }
    val cardPath = remember { Path() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                alpha = if (PlayerMorphCurves.isMorphing(progress.value)) 1f else 0f
            }
            .then(
                if (sharedTransitionScope != null && animatedVisibilityScope != null) {
                    with(sharedTransitionScope) {
                        Modifier.sharedElement(
                            sharedContentState = rememberSharedContentState(PlayerSharedKeys.CARD),
                            animatedVisibilityScope = animatedVisibilityScope,
                        )
                    }
                } else {
                    Modifier
                },
            ),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val p = progress.value
            val q = p.coerceIn(0f, 1f)
            val left = lerp(fallbackCardFrom.left, fallbackCardTo.left, p)
            val top = lerp(fallbackCardFrom.top, fallbackCardTo.top, p)
            val width = lerp(fallbackCardFrom.width, fallbackCardTo.width, p).coerceAtLeast(1f)
            val height = lerp(fallbackCardFrom.height, fallbackCardTo.height, p).coerceAtLeast(1f)
            val startR = lerp(miniCardStartRadiusPx, 0f, q).coerceAtLeast(0f)
            val endR = lerp(miniCardEndRadiusPx, 0f, q).coerceAtLeast(0f)
            val color = lerpColor(cardStartColor, cardEndColor, q)

            cardPath.reset()
            cardPath.addRoundRect(
                androidx.compose.ui.geometry.RoundRect(
                    left = left,
                    top = top,
                    right = left + width,
                    bottom = top + height,
                    topLeftCornerRadius = CornerRadius(startR, startR),
                    bottomLeftCornerRadius = CornerRadius(startR, startR),
                    topRightCornerRadius = CornerRadius(endR, endR),
                    bottomRightCornerRadius = CornerRadius(endR, endR),
                ),
            )
            drawPath(path = cardPath, color = color)
        }
    }
}

/**
 * Full-only controls fade in and slide up 24dp over the last 45% (0.55..1.00).
 * Collapse reverses it smoothly because everything reads the single morph progress.
 */
fun nowPlayingContentAlpha(progress: Float): Float =
    PlayerMorphCurves.fullControlsProgress(progress)

fun lerp(start: Float, stop: Float, fraction: Float): Float =
    start + (stop - start) * fraction
