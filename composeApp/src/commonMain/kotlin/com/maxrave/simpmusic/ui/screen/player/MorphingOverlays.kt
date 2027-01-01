@file:OptIn(ExperimentalSharedTransitionApi::class)

package com.maxrave.simpmusic.ui.screen.player

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp as lerpColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.maxrave.simpmusic.ui.component.ExplicitBadge
import com.maxrave.simpmusic.ui.icon.Favorite
import com.maxrave.simpmusic.ui.icon.FavoriteBorder
import com.maxrave.simpmusic.ui.icon.Pause
import com.maxrave.simpmusic.ui.icon.PlayArrow
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.screen.player.content.ExplicitGap
import com.maxrave.simpmusic.ui.screen.player.content.ExplicitSize
import com.maxrave.simpmusic.ui.theme.trackArtist
import com.maxrave.simpmusic.ui.theme.trackTitle
import com.maxrave.simpmusic.ui.theme.typo
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Single zero-duplicate morph layer drawn strictly while 0 < p < 1.
 *
 * Driven entirely by [progress] inside layout/draw/graphicsLayer lambdas so every animation
 * frame runs at 60 fps with zero per-frame recomposition.
 *
 * Shared elements:
 *  1. Card background (asymmetric mini pill corners -> full screen 0dp, surfaceContainer -> backdrop)
 *  2. Album art (circle -> full artwork rounded rect, corner radius easing q*q)
 *  3. Title
 *  4. Artist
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
        right = fallbackCardFrom.right - with(density) { 42.dp.toPx() },
        bottom = fallbackCardFrom.top + with(density) { 30.dp.toPx() },
    )
    val fallbackTitleTo = fullBounds.title ?: Rect(
        left = with(density) { 20.dp.toPx() },
        top = fallbackArtTo.bottom + with(density) { 24.dp.toPx() },
        right = screenWidthPx - with(density) { 80.dp.toPx() },
        bottom = fallbackArtTo.bottom + with(density) { 52.dp.toPx() },
    )

    val fallbackArtistFrom = miniBounds.artistRow ?: Rect(
        left = fallbackTitleFrom.left,
        top = fallbackTitleFrom.bottom,
        right = fallbackTitleFrom.right,
        bottom = fallbackTitleFrom.bottom + with(density) { 14.dp.toPx() },
    )
    val fallbackArtistTo = fullBounds.artistRow ?: Rect(
        left = fallbackTitleTo.left,
        top = fallbackTitleTo.bottom + with(density) { 4.dp.toPx() },
        right = fallbackTitleTo.right,
        bottom = fallbackTitleTo.bottom + with(density) { 24.dp.toPx() },
    )

    // The mini endpoint is the glyph inside the padded button, not its hit area.
    val fallbackHeartFrom = miniBounds.heart ?: Rect(
        left = fallbackCardFrom.right - with(density) { 33.dp.toPx() },
        top = fallbackCardFrom.center.y - with(density) { 9.dp.toPx() },
        right = fallbackCardFrom.right - with(density) { 15.dp.toPx() },
        bottom = fallbackCardFrom.center.y + with(density) { 9.dp.toPx() },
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

    val targetArtCornerPx = with(density) { (if (fullBounds.canvasThumbnail) 4.dp else 28.dp).toPx() }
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

        val typography = typo()
        if (!title.isNullOrBlank()) {
            MovingTrackLabel(
                title, typography.trackTitle, fullBounds.titleSp,
                fallbackTitleFrom, fallbackTitleTo, progress,
                miniBounds.titleColor, fullBounds.titleColor,
            )
        }

        val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
        val inset = if (isExplicit) with(density) { (ExplicitSize + ExplicitGap).toPx() } else 0f
        if (isExplicit) {
            ExplicitBadge(
                Modifier.align(AbsoluteAlignment.TopLeft).size(ExplicitSize).graphicsLayer {
                    val p = progress.value
                    val x = if (rtl) {
                        lerp(fallbackArtistFrom.right, fallbackArtistTo.right, p) - size.width
                    } else {
                        lerp(fallbackArtistFrom.left, fallbackArtistTo.left, p)
                    }
                    translationX = x
                    translationY = lerp(fallbackArtistFrom.center.y, fallbackArtistTo.center.y, p) - size.height / 2f
                },
            )
        }
        if (!artist.isNullOrBlank()) {
            MovingTrackLabel(
                artist, typography.trackArtist, fullBounds.artistSp,
                fallbackArtistFrom, fallbackArtistTo, progress,
                MaterialTheme.colorScheme.onSurfaceVariant, fullBounds.artistColor,
                startInset = inset,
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
            Icon(
                imageVector = if (isLiked) SimpIcons.Favorite else SimpIcons.FavoriteBorder,
                contentDescription = null,
                tint = lerpColor(
                    if (isLiked) MaterialTheme.colorScheme.primary else heartStartTint,
                    heartEndTint,
                    progress.value.coerceIn(0f, 1f),
                ),
                modifier = Modifier
                    .align(AbsoluteAlignment.TopLeft)
                    .size(24.dp)
                    .graphicsLayer {
                        val p = progress.value
                        val q = p.coerceIn(0f, 1f)
                        val cx = lerp(fallbackHeartFrom.center.x, fallbackHeartTo.center.x, p)
                        val cy = lerp(fallbackHeartFrom.center.y, fallbackHeartTo.center.y, p)
                        val scale = lerp(fallbackHeartFrom.width / size.width, 1f, q)
                        transformOrigin = TransformOrigin(0.5f, 0.5f)
                        translationX = cx - size.width / 2f
                        translationY = cy - size.height / 2f
                        scaleX = scale
                        scaleY = scale
                    },
            )
        }

        // 8. Shared Play/Pause Pill (sub-pixel Canvas rect + GPU-transformed Icon, zero re-measure jitter, exact 24dp -> 36dp icon)
        Box(
            modifier = Modifier.fillMaxSize().graphicsLayer {
                alpha = if (fullBounds.controlsVisible) 1f else 1f - PlayerMorphCurves.fullControlsProgress(progress.value)
            },
        ) {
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

// Font hinting and fallback glyphs change with size. Blend the two native layouts
// during travel so the last frames use exactly the resting mini player's glyphs.
@Composable
private fun BoxScope.MovingTrackLabel(
    text: String,
    style: TextStyle,
    fullSizeSp: Float,
    from: Rect,
    to: Rect,
    progress: State<Float>,
    fromColor: Color,
    toColor: Color,
    startInset: Float = 0f,
) {
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val density = LocalDensity.current
    val miniPx = with(density) { style.fontSize.toPx() }.coerceAtLeast(1f)
    val fullPx = with(density) { fullSizeSp.sp.toPx() }.coerceAtLeast(1f)
    val color = lerpColor(fromColor, toColor, progress.value.coerceIn(0f, 1f))
    repeat(2) { layer ->
        val mini = layer == 0
        val nativePx = if (mini) miniPx else fullPx
        val width = ceil(maxOf((from.width - startInset) / miniPx, (to.width - startInset) / fullPx) * nativePx)
            .toInt().coerceAtLeast(1)
        Text(
            text = text,
            style = if (mini) style else style.copy(fontSize = fullSizeSp.sp),
            color = color,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip,
            modifier = Modifier.align(AbsoluteAlignment.TopLeft)
                .clearAndSetSemantics { }
                .layout { measurable, constraints ->
                    val label = measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
                    layout(label.width, label.height) { label.place(0, 0) }
                }
                .graphicsLayer {
                    val p = progress.value
                    val blend = ((p - 0.06f) / 0.22f).coerceIn(0f, 1f)
                    alpha = if (mini) 1f - blend else blend
                    val scale = lerp(miniPx, fullPx, p) / nativePx
                    transformOrigin = TransformOrigin(0f, 0f)
                    translationX = if (rtl) {
                        lerp(from.right, to.right, p) - startInset - size.width * scale
                    } else {
                        lerp(from.left, to.left, p) + startInset
                    }
                    translationY = lerp(from.center.y, to.center.y, p) - size.height * scale / 2f
                    scaleX = scale
                    scaleY = scale
                }
                .drawWithContent {
                    val p = progress.value
                    val scale = lerp(miniPx, fullPx, p) / nativePx
                    val visible = ((lerp(from.width, to.width, p) - startInset) / scale).coerceIn(0f, size.width)
                    val left = if (rtl) size.width - visible else 0f
                    clipRect(left = left, right = left + visible) { this@drawWithContent.drawContent() }
                },
        )
    }
}
