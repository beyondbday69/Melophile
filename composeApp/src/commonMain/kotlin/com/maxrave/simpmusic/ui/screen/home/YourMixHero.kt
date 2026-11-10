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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import com.maxrave.simpmusic.ui.icon.MoreVert
import com.maxrave.simpmusic.ui.icon.PlayArrow
import com.maxrave.simpmusic.ui.icon.SettingsOutlined
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.theme.ForceDarkContent
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.home_avatar_default
import simpmusic.composeapp.generated.resources.home_birds_pill
import simpmusic.composeapp.generated.resources.home_mountain_moon
import simpmusic.composeapp.generated.resources.home_ocean_wave
import simpmusic.composeapp.generated.resources.home_water_lilies
import simpmusic.composeapp.generated.resources.home_your_mix_title

// Coordinates are measured inside the reference's screen, excluding its bezel.
private const val ReferenceWidth = 1520f
private const val ReferenceHeight = 916f
private val HeroBackground = Color(0xFF080808)
private val HeroBlue = Color(0xFFACC9FC)
private val HeroControl = Color(0xFF202020)
private val HeroSecondaryText = Color(0xFF969695)

@Composable
fun YourMixHero(
    accountImageUrl: String?,
    onPlay: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenMenu: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
    playEnabled: Boolean = true,
) {
    ForceDarkContent {
        BoxWithConstraints(
            modifier =
                modifier
                    .fillMaxWidth()
                    .background(HeroBackground)
                    .windowInsetsPadding(WindowInsets.statusBars.only(WindowInsetsSides.Top)),
        ) {
            val containerWidth = maxWidth
            val expanded = maxWidth >= 700.dp
            val referenceScale = containerWidth.value / ReferenceWidth
            val heroHeight =
                if (expanded) {
                    (ReferenceHeight * referenceScale).dp
                } else {
                    (containerWidth * 1.9f).coerceIn(700.dp, 1100.dp)
                }

            Box(
                modifier = Modifier.fillMaxWidth().height(heroHeight),
            ) {
                if (expanded) {
                    // 1. Bottom-Left Ocean Wave Dome
                    MixArtwork(
                        drawable = Res.drawable.home_ocean_wave,
                        modifier =
                            Modifier
                                .align(Alignment.BottomStart)
                                .size(width = (697f * referenceScale).dp, height = (244f * referenceScale).dp),
                    )

                    // 2. Center Tilted Stadium Pill with Birds
                    MixArtwork(
                        drawable = Res.drawable.home_birds_pill,
                        modifier =
                            Modifier
                                .offset(
                                    x = (561f * referenceScale).dp,
                                    y = (137f * referenceScale).dp,
                                )
                                .size(width = (645f * referenceScale).dp, height = (673f * referenceScale).dp),
                    )

                    // 3. Top-Center Mountain Moon Circle
                    MixArtwork(
                        drawable = Res.drawable.home_mountain_moon,
                        modifier =
                            Modifier
                                .offset(
                                    x = (517f * referenceScale).dp,
                                    y = (137f * referenceScale).dp,
                                )
                                .size((224f * referenceScale).dp),
                    )

                    // 4. Bottom-Right Water Lilies Circle
                    MixArtwork(
                        drawable = Res.drawable.home_water_lilies,
                        modifier =
                            Modifier
                                .offset(
                                    x = (1044f * referenceScale).dp,
                                    y = (558f * referenceScale).dp,
                                )
                                .size((288f * referenceScale).dp),
                    )

                    // 5. "Your Mix" Display Typography & Subtitle
                    HeroTitle(
                        referenceScale = referenceScale,
                        modifier =
                            Modifier
                                .offset(x = (81f * referenceScale).dp, y = (290f * referenceScale).dp)
                                .width((480f * referenceScale).dp),
                    )

                    // 6. Large Periwinkle Play Button
                    val playDiameter = (208f * referenceScale).dp
                    HeroPlayButton(
                        enabled = playEnabled,
                        onClick = onPlay,
                        modifier =
                            Modifier
                                .offset(
                                    x = (1244f * referenceScale).dp,
                                    y = (281f * referenceScale).dp,
                                )
                                .size(playDiameter),
                    )
                } else {
                    // Compact layout reserves the upper black field for title and subtitle.
                    MixArtwork(
                        drawable = Res.drawable.home_ocean_wave,
                        modifier =
                            Modifier
                                .align(Alignment.BottomStart)
                                .size(width = containerWidth * 0.86f, height = containerWidth * (0.86f * 244f / 697f)),
                    )

                    MixArtwork(
                        drawable = Res.drawable.home_birds_pill,
                        modifier =
                            Modifier
                                .offset(
                                    x = 16.dp,
                                    y = heroHeight * 0.40f,
                                )
                                .size(width = containerWidth * 0.72f, height = containerWidth * (0.72f * 673f / 645f)),
                    )

                    MixArtwork(
                        drawable = Res.drawable.home_mountain_moon,
                        modifier =
                            Modifier
                                .offset(x = containerWidth * 0.67f, y = heroHeight * 0.36f)
                                .size(containerWidth * 0.25f),
                    )

                    MixArtwork(
                        drawable = Res.drawable.home_water_lilies,
                        modifier =
                            Modifier
                                .offset(x = containerWidth * 0.65f, y = heroHeight * 0.73f)
                                .size(containerWidth * 0.33f),
                    )

                    HeroTitle(
                        referenceScale = containerWidth.value / 580f,
                        modifier = Modifier.offset(x = 24.dp, y = 96.dp).width(containerWidth - 48.dp),
                    )

                    HeroPlayButton(
                        enabled = playEnabled,
                        onClick = onPlay,
                        modifier =
                            Modifier
                                .offset(x = containerWidth - 96.dp, y = heroHeight * 0.50f)
                                .size(76.dp),
                    )
                }

                // Real system indicators are supplied by the OS above this canvas.
                HeroControls(
                    accountImageUrl = accountImageUrl,
                    onOpenProfile = onOpenProfile,
                    onOpenMenu = onOpenMenu,
                    onOpenSettings = onOpenSettings,
                    controlSize = if (expanded) (58f * referenceScale).dp.coerceAtLeast(48.dp) else 48.dp,
                    iconSize = if (expanded) (28f * referenceScale).dp.coerceAtLeast(20.dp) else 24.dp,
                    spacing = if (expanded) (16f * referenceScale).dp.coerceAtLeast(12.dp) else 12.dp,
                    modifier =
                        Modifier
                            .align(Alignment.TopCenter)
                            .padding(
                                start = if (expanded) (50f * referenceScale).dp else 24.dp,
                                end = if (expanded) (44f * referenceScale).dp else 24.dp,
                                top = if (expanded) (63f * referenceScale).dp else 16.dp,
                            ),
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
    controlSize: Dp,
    iconSize: Dp,
    spacing: Dp,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = onOpenProfile,
            modifier = Modifier.size(controlSize).semantics { contentDescription = "Account" },
        ) {
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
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
                        placeholder = painterResource(Res.drawable.home_avatar_default),
                        error = painterResource(Res.drawable.home_avatar_default),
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
            horizontalArrangement = Arrangement.spacedBy(spacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            var menuExpanded by remember { mutableStateOf(false) }
            Box {
                HeroControlButton(
                    contentDescription = "More options",
                    onClick = { menuExpanded = true },
                    size = controlSize,
                ) {
                    Icon(
                        imageVector = SimpIcons.MoreVert,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(iconSize),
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
                size = controlSize,
            ) {
                Icon(
                    imageVector = SimpIcons.SettingsOutlined,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(iconSize),
                )
            }
        }
    }
}

@Composable
private fun HeroControlButton(
    contentDescription: String,
    onClick: () -> Unit,
    size: Dp,
    content: @Composable () -> Unit,
) {
    IconButton(
        onClick = onClick,
        modifier =
            Modifier
                .size(size)
                .semantics { this.contentDescription = contentDescription }
                .background(HeroControl, CircleShape),
    ) {
        content()
    }
}

@Composable
private fun HeroTitle(
    referenceScale: Float,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        // High fidelity display typography matching the reference image
        Image(
            painter = painterResource(Res.drawable.home_your_mix_title),
            contentDescription = "Your Mix",
            contentScale = ContentScale.Fit,
            modifier = Modifier.width((374f * referenceScale).dp).semantics { heading() },
        )
        Text(
            text = "Traveler, Water Houses",
            color = HeroSecondaryText,
            fontFamily = FontFamily.Default,
            fontSize = (28f * referenceScale).coerceAtLeast(14f).sp,
            lineHeight = (34f * referenceScale).coerceAtLeast(18f).sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = (10f * referenceScale).dp, top = (22f * referenceScale).dp),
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
            modifier = Modifier.fillMaxSize(0.26f),
        )
    }
}

@Composable
private fun MixArtwork(
    drawable: DrawableResource,
    modifier: Modifier = Modifier,
) {
    // Each bundled asset has its own clean alpha silhouette. Do not clip or rotate
    // the already-tilted birds a second time, or stretch the wave into a new shape.
    Image(
        painter = painterResource(drawable),
        contentDescription = null,
        contentScale = ContentScale.FillBounds,
        modifier = modifier,
    )
}
