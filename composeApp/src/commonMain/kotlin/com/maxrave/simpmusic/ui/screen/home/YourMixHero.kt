package com.maxrave.simpmusic.ui.screen.home

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import com.maxrave.simpmusic.ui.component.rememberHolderPainter
import com.maxrave.simpmusic.ui.icon.MoreVert
import com.maxrave.simpmusic.ui.icon.PlayArrow
import com.maxrave.simpmusic.ui.icon.Settings
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.theme.LocalForceDarkText
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.home_avatar_default
import simpmusic.composeapp.generated.resources.home_birds_pill
import simpmusic.composeapp.generated.resources.home_mountain_moon
import simpmusic.composeapp.generated.resources.home_ocean_wave
import simpmusic.composeapp.generated.resources.home_water_lilies
import simpmusic.composeapp.generated.resources.home_your_mix_title

private val HeroBlue = Color(0xFFAAC8FC)
private val HeroControl = Color(0xFF1E1E1E)
private val HeroSecondaryText = Color(0xFF8E8E93)

@Composable
fun YourMixHero(
    subtitle: String,
    artworkUrls: List<String>,
    accountImageUrl: String?,
    onPlay: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenMenu: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
    playEnabled: Boolean = true,
) {
    CompositionLocalProvider(LocalForceDarkText provides true) {
        BoxWithConstraints(
            modifier = modifier.fillMaxWidth().background(Color.Black),
        ) {
            val containerWidth = maxWidth
            val expanded = maxWidth >= 700.dp
            val heroHeight =
                if (expanded) {
                    (containerWidth * (924f / 1518f)).coerceIn(520.dp, 960.dp)
                } else {
                    (containerWidth * 1.55f).coerceIn(620.dp, 860.dp)
                }
            val mainArtwork = artworkUrls.getOrNull(0)
            val upperArtwork = artworkUrls.getOrNull(1) ?: mainArtwork
            val lowerArtwork = artworkUrls.getOrNull(2) ?: upperArtwork
            val oceanArtwork = artworkUrls.getOrNull(3) ?: lowerArtwork

            val effectiveSubtitle = subtitle.ifBlank { "Traveler, Water Houses" }

            Box(
                modifier = Modifier.fillMaxWidth().height(heroHeight).background(Color.Black),
            ) {
                if (expanded) {
                    // 1. Bottom-Left Ocean Wave Dome
                    MixArtwork(
                        imageUrl = oceanArtwork,
                        defaultDrawable = Res.drawable.home_ocean_wave,
                        shape = RectangleShape,
                        modifier =
                            Modifier
                                .align(Alignment.BottomStart)
                                .width(containerWidth * 0.435f)
                                .height(heroHeight * 0.285f),
                        contentScale = ContentScale.FillBounds,
                    )

                    // 2. Center Tilted Stadium Pill with Birds
                    MixArtwork(
                        imageUrl = mainArtwork,
                        defaultDrawable = Res.drawable.home_birds_pill,
                        shape = OrganicArtworkShape,
                        modifier =
                            Modifier
                                .offset(
                                    x = containerWidth * 0.581f - (containerWidth * 0.445f) / 2f,
                                    y = heroHeight * 0.508f - (heroHeight * 0.710f) / 2f,
                                )
                                .width(containerWidth * 0.445f)
                                .height(heroHeight * 0.710f),
                        contentScale = ContentScale.Fit,
                    )

                    // 3. Top-Center Mountain Moon Circle
                    MixArtwork(
                        imageUrl = upperArtwork,
                        defaultDrawable = Res.drawable.home_mountain_moon,
                        shape = CircleShape,
                        modifier =
                            Modifier
                                .offset(
                                    x = containerWidth * 0.398f - (containerWidth * 0.171f) / 2f,
                                    y = heroHeight * 0.281f - (containerWidth * 0.171f) / 2f,
                                )
                                .size(containerWidth * 0.171f),
                    )

                    // 4. Bottom-Right Water Lilies Circle
                    MixArtwork(
                        imageUrl = lowerArtwork,
                        defaultDrawable = Res.drawable.home_water_lilies,
                        shape = CircleShape,
                        modifier =
                            Modifier
                                .offset(
                                    x = containerWidth * 0.758f - (containerWidth * 0.235f) / 2f,
                                    y = heroHeight * 0.758f - (containerWidth * 0.235f) / 2f,
                                )
                                .size(containerWidth * 0.235f),
                    )

                    // 5. "Your Mix" Display Typography & Subtitle
                    HeroTitle(
                        subtitle = effectiveSubtitle,
                        titleWidth = containerWidth * 0.246f,
                        scale = (containerWidth.value / 1518f).coerceIn(0.75f, 1.25f),
                        modifier =
                            Modifier
                                .offset(x = containerWidth * 0.055f, y = heroHeight * 0.318f)
                                .width(containerWidth * 0.30f),
                    )

                    // 6. Large Periwinkle Play Button
                    val playDiameter = (containerWidth * 0.184f).coerceIn(120.dp, 200.dp)
                    HeroPlayButton(
                        enabled = playEnabled,
                        onClick = onPlay,
                        modifier =
                            Modifier
                                .offset(
                                    x = containerWidth * 0.865f - playDiameter / 2f,
                                    y = heroHeight * 0.420f - playDiameter / 2f,
                                )
                                .size(playDiameter),
                    )
                } else {
                    // Compact layout reserves the upper black field for title and subtitle.
                    MixArtwork(
                        imageUrl = oceanArtwork,
                        defaultDrawable = Res.drawable.home_ocean_wave,
                        shape = RectangleShape,
                        modifier =
                            Modifier
                                .align(Alignment.BottomStart)
                                .width(containerWidth * 0.58f)
                                .height(heroHeight * 0.25f),
                        contentScale = ContentScale.FillBounds,
                    )

                    MixArtwork(
                        imageUrl = mainArtwork,
                        defaultDrawable = Res.drawable.home_birds_pill,
                        shape = OrganicArtworkShape,
                        modifier =
                            Modifier
                                .offset(
                                    x = containerWidth * 0.46f - (containerWidth * 0.72f) / 2f,
                                    y = heroHeight * 0.62f - (heroHeight * 0.46f) / 2f,
                                )
                                .width(containerWidth * 0.72f)
                                .height(heroHeight * 0.46f),
                        contentScale = ContentScale.Fit,
                    )

                    MixArtwork(
                        imageUrl = upperArtwork,
                        defaultDrawable = Res.drawable.home_mountain_moon,
                        shape = CircleShape,
                        modifier =
                            Modifier
                                .offset(x = containerWidth * 0.68f, y = heroHeight * 0.34f)
                                .size(containerWidth * 0.26f),
                    )

                    MixArtwork(
                        imageUrl = lowerArtwork,
                        defaultDrawable = Res.drawable.home_water_lilies,
                        shape = CircleShape,
                        modifier =
                            Modifier
                                .offset(x = containerWidth * 0.60f, y = heroHeight * 0.72f)
                                .size(containerWidth * 0.34f),
                    )

                    HeroTitle(
                        subtitle = effectiveSubtitle,
                        titleWidth = containerWidth * 0.55f,
                        scale = (containerWidth.value / 400f).coerceIn(0.85f, 1.15f),
                        modifier = Modifier.offset(x = 24.dp, y = 100.dp).width(containerWidth * 0.70f),
                    )

                    HeroPlayButton(
                        enabled = playEnabled,
                        onClick = onPlay,
                        modifier =
                            Modifier
                                .offset(x = containerWidth - 96.dp, y = heroHeight * 0.52f)
                                .size(76.dp),
                    )
                }

                // Status bar & Top Action Controls
                HeroControls(
                    accountImageUrl = accountImageUrl,
                    onOpenProfile = onOpenProfile,
                    onOpenMenu = onOpenMenu,
                    onOpenSettings = onOpenSettings,
                    modifier = Modifier.align(Alignment.TopCenter),
                )
            }
        }
    }
}

@Composable
private fun HeroControls(
    accountImageUrl: String?,
    onOpenProfile: () -> Unit,
    onOpenMenu: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars.only(WindowInsetsSides.Top))
                .padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = onOpenProfile,
            modifier = Modifier.size(48.dp).semantics { contentDescription = "Account" },
        ) {
            Box(
                modifier =
                    Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .padding(1.5.dp)
                        .clip(CircleShape),
            ) {
                if (!accountImageUrl.isNullOrBlank()) {
                    AsyncImage(
                        model =
                            ImageRequest
                                .Builder(LocalPlatformContext.current)
                                .data(accountImageUrl)
                                .diskCachePolicy(CachePolicy.ENABLED)
                                .build(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Image(
                        painter = painterResource(Res.drawable.home_avatar_default),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            var menuExpanded by remember { mutableStateOf(false) }
            Box {
                HeroControlButton(
                    contentDescription = "More options",
                    onClick = { menuExpanded = true },
                ) {
                    Icon(
                        imageVector = SimpIcons.MoreVert,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp),
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                ) {
                    DropdownMenuItem(
                        text = { Text("History") },
                        onClick = {
                            menuExpanded = false
                            onOpenMenu()
                        },
                    )
                }
            }
            HeroControlButton(
                contentDescription = "Settings",
                onClick = onOpenSettings,
            ) {
                Icon(
                    imageVector = SimpIcons.Settings,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun HeroControlButton(
    contentDescription: String,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    IconButton(
        onClick = onClick,
        modifier =
            Modifier
                .size(48.dp)
                .semantics { this.contentDescription = contentDescription }
                .background(HeroControl, CircleShape),
    ) {
        content()
    }
}

@Composable
private fun HeroTitle(
    subtitle: String,
    titleWidth: androidx.compose.ui.unit.Dp,
    scale: Float = 1.0f,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        // High fidelity display typography matching the reference image
        Image(
            painter = painterResource(Res.drawable.home_your_mix_title),
            contentDescription = "Your Mix",
            contentScale = ContentScale.Fit,
            modifier = Modifier.width(titleWidth).semantics { heading() },
        )
        Text(
            text = subtitle,
            color = HeroSecondaryText,
            fontSize = (18f * scale).coerceIn(14f, 22f).sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 16.dp),
        )
    }
}

@Composable
private fun HeroPlayButton(
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1.0f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 400f),
        label = "HeroPlayButtonScale",
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier =
            modifier
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .background(if (enabled) HeroBlue else HeroBlue.copy(alpha = 0.42f), CircleShape)
                .clip(CircleShape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = LocalIndication.current,
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onClick,
                )
                .semantics { contentDescription = "Play Your Mix" },
    ) {
        Icon(
            imageVector = SimpIcons.PlayArrow,
            contentDescription = null,
            tint = Color.Black,
            modifier = Modifier.fillMaxSize(0.34f),
        )
    }
}

@Composable
private fun MixArtwork(
    imageUrl: String?,
    defaultDrawable: DrawableResource? = null,
    shape: Shape = CircleShape,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    contentDescription: String? = null,
) {
    val baseModifier = modifier.clip(shape)

    if (defaultDrawable != null) {
        Image(
            painter = painterResource(defaultDrawable),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = baseModifier,
        )
    } else if (!imageUrl.isNullOrBlank()) {
        val holder = rememberHolderPainter()
        AsyncImage(
            model =
                ImageRequest
                    .Builder(LocalPlatformContext.current)
                    .data(imageUrl)
                    .diskCachePolicy(CachePolicy.ENABLED)
                    .diskCacheKey(imageUrl)
                    .build(),
            placeholder = holder,
            error = holder,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = baseModifier,
        )
    } else {
        Box(modifier = baseModifier.background(Color(0xFF1E1E1E)))
    }
}

private object OrganicArtworkShape : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        return Outline.Rectangle(Rect(Offset.Zero, size))
    }
}
