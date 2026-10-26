package com.maxrave.simpmusic.ui.screen.player.content.expressive

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.maxrave.domain.mediaservice.handler.RepeatState
import com.maxrave.simpmusic.expect.ui.isPlatformCastAvailable
import com.maxrave.simpmusic.ui.component.CastSlot
import com.maxrave.simpmusic.ui.icon.Info
import com.maxrave.simpmusic.ui.icon.PlaylistAdd
import com.maxrave.simpmusic.ui.icon.QueueMusic
import com.maxrave.simpmusic.ui.icon.Repeat
import com.maxrave.simpmusic.ui.icon.RepeatOne
import com.maxrave.simpmusic.ui.icon.Shuffle
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.screen.player.content.NowPlayingContentActions
import com.maxrave.simpmusic.ui.screen.player.content.NowPlayingContentState
import com.maxrave.simpmusic.viewModel.UIEvent
import kotlinx.coroutines.launch

/**
 * Material 3 Expressive Button Group design tokens
 */
internal object M3ExpressiveButtonTokens {
    val Container = Color(0xFFD0A9FF)
    val OnContainer = Color(0xFF3A0F6E)
    val Selected = Color(0xFFFFABA1)
    val OnSelected = Color(0xFF5A1710)
    val Pressed = Color(0xFFFFC4BE)
}

/**
 * Calculates corner shape for connected button group based on M3 Expressive spec:
 * - Resting: first has outer 28dp & inner 10dp, middle has 10dp, last has inner 10dp & outer 28dp
 * - Pressed: inner corners morph to 8dp (outer stay 28dp)
 * - Selected: morphs to full pill 28dp on all corners
 */
@Composable
internal fun rememberConnectedSlotShape(
    isFirst: Boolean,
    isLast: Boolean,
    isSelected: Boolean,
    isPressed: Boolean,
): Shape {
    val startRadius = when {
        isSelected && !isPressed -> 28.dp
        isFirst -> 28.dp
        isPressed -> 8.dp
        else -> 10.dp
    }
    val endRadius = when {
        isSelected && !isPressed -> 28.dp
        isLast -> 28.dp
        isPressed -> 8.dp
        else -> 10.dp
    }

    val animStartRadius by animateDpAsState(
        targetValue = startRadius,
        animationSpec = spring(
            dampingRatio = 0.65f,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "slotStartRadius",
    )
    val animEndRadius by animateDpAsState(
        targetValue = endRadius,
        animationSpec = spring(
            dampingRatio = 0.65f,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "slotEndRadius",
    )

    return remember(animStartRadius, animEndRadius) {
        RoundedCornerShape(
            topStart = animStartRadius,
            bottomStart = animStartRadius,
            topEnd = animEndRadius,
            bottomEnd = animEndRadius,
        )
    }
}

/**
 * Material 3 Expressive Connected Button Group:
 * Features fluid interactions between adjacent buttons.
 *
 * When a button is pressed or active/selected:
 * 1. Its width/weight expands with an expressive overshoot spring (flex-grow: 1.2).
 * 2. Surrounding/adjacent buttons react by compressing (flex-grow: 0.9).
 * 3. Shape morphs between connected 10dp/28dp, active 8dp, and selected full pill 28dp.
 * 4. Fades cleanly between container (#D0A9FF), pressed (#FFC4BE), and selected (#FFABA1) with no ripple.
 */
@Composable
fun ExpressiveFunctionButtonGroup(
    state: NowPlayingContentState,
    actions: NowPlayingContentActions,
    modifier: Modifier = Modifier,
) {
    val isCastAvailable = isPlatformCastAvailable()

    // Interaction sources to detect press states
    val infoInteraction = remember { MutableInteractionSource() }
    val castInteraction = remember { MutableInteractionSource() }
    val shuffleInteraction = remember { MutableInteractionSource() }
    val repeatInteraction = remember { MutableInteractionSource() }
    val playlistInteraction = remember { MutableInteractionSource() }
    val queueInteraction = remember { MutableInteractionSource() }

    val isInfoPressed by infoInteraction.collectIsPressedAsState()
    val isCastPressed by castInteraction.collectIsPressedAsState()
    val isShufflePressed by shuffleInteraction.collectIsPressedAsState()
    val isRepeatPressed by repeatInteraction.collectIsPressedAsState()
    val isPlaylistPressed by playlistInteraction.collectIsPressedAsState()
    val isQueuePressed by queueInteraction.collectIsPressedAsState()

    val isCastActive = state.castState.isRemote
    val isShuffleActive = state.controllerState.isShuffle
    val isRepeatActive = state.controllerState.repeatState !is RepeatState.None

    val isInfoExpanded = isInfoPressed
    val isCastExpanded = isCastPressed || isCastActive
    val isShuffleExpanded = isShufflePressed || isShuffleActive
    val isRepeatExpanded = isRepeatPressed || isRepeatActive
    val isPlaylistExpanded = isPlaylistPressed
    val isQueueExpanded = isQueuePressed

    val weightSpring = spring<Float>(
        dampingRatio = 0.65f,
        stiffness = Spring.StiffnessMediumLow,
    )

    val targetInfoWeight = when {
        isInfoExpanded -> 1.2f
        (if (isCastAvailable) isCastExpanded else isShuffleExpanded) -> 0.9f
        else -> 1.0f
    }
    val targetCastWeight = when {
        isCastExpanded -> 1.2f
        isInfoExpanded || isShuffleExpanded -> 0.9f
        else -> 1.0f
    }
    val targetShuffleWeight = when {
        isShuffleExpanded -> 1.2f
        (if (isCastAvailable) isCastExpanded else isInfoExpanded) || isRepeatExpanded -> 0.9f
        else -> 1.0f
    }
    val targetRepeatWeight = when {
        isRepeatExpanded -> 1.2f
        isShuffleExpanded || isPlaylistExpanded -> 0.9f
        else -> 1.0f
    }
    val targetPlaylistWeight = when {
        isPlaylistExpanded -> 1.2f
        isRepeatExpanded || isQueueExpanded -> 0.9f
        else -> 1.0f
    }
    val targetQueueWeight = when {
        isQueueExpanded -> 1.2f
        isPlaylistExpanded -> 0.9f
        else -> 1.0f
    }

    val infoWeight by animateFloatAsState(targetValue = targetInfoWeight, animationSpec = weightSpring, label = "infoWeight")
    val castWeight by animateFloatAsState(targetValue = targetCastWeight, animationSpec = weightSpring, label = "castWeight")
    val shuffleWeight by animateFloatAsState(targetValue = targetShuffleWeight, animationSpec = weightSpring, label = "shuffleWeight")
    val repeatWeight by animateFloatAsState(targetValue = targetRepeatWeight, animationSpec = weightSpring, label = "repeatWeight")
    val playlistWeight by animateFloatAsState(targetValue = targetPlaylistWeight, animationSpec = weightSpring, label = "playlistWeight")
    val queueWeight by animateFloatAsState(targetValue = targetQueueWeight, animationSpec = weightSpring, label = "queueWeight")

    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(56.dp),
    ) {
        // 1. Info Button (First child)
        val infoShape = rememberConnectedSlotShape(
            isFirst = true,
            isLast = false,
            isSelected = false,
            isPressed = isInfoPressed,
        )
        ExpressiveReactiveSlot(
            weight = infoWeight,
            isPressed = isInfoPressed,
            isSelected = false,
            shape = infoShape,
            interactionSource = infoInteraction,
            onClick = { actions.onShowInfo() },
        ) { contentColor ->
            Icon(
                imageVector = SimpIcons.Info,
                contentDescription = "Song Info",
                tint = contentColor,
                modifier = Modifier.size(24.dp),
            )
        }

        // 2. Cast Button (Middle child, if available)
        if (isCastAvailable) {
            val castShape = rememberConnectedSlotShape(
                isFirst = false,
                isLast = false,
                isSelected = isCastActive,
                isPressed = isCastPressed,
            )
            val castTargetBg = when {
                isCastPressed -> M3ExpressiveButtonTokens.Pressed
                isCastActive -> M3ExpressiveButtonTokens.Selected
                else -> M3ExpressiveButtonTokens.Container
            }
            val castTargetTint = when {
                isCastPressed || isCastActive -> M3ExpressiveButtonTokens.OnSelected
                else -> M3ExpressiveButtonTokens.OnContainer
            }
            val animCastBg by animateColorAsState(targetValue = castTargetBg, animationSpec = tween(200), label = "castBg")
            val animCastTint by animateColorAsState(targetValue = castTargetTint, animationSpec = tween(200), label = "castTint")

            CastSlot(
                tint = animCastTint,
                shape = castShape,
                color = animCastBg,
                iconSize = 24.dp,
                modifier = Modifier.weight(castWeight).fillMaxHeight(),
            )
        }

        // 3. Shuffle Button (Middle child)
        val shuffleShape = rememberConnectedSlotShape(
            isFirst = false,
            isLast = false,
            isSelected = isShuffleActive,
            isPressed = isShufflePressed,
        )
        ExpressiveReactiveSlot(
            weight = shuffleWeight,
            isPressed = isShufflePressed,
            isSelected = isShuffleActive,
            shape = shuffleShape,
            interactionSource = shuffleInteraction,
            onClick = { actions.onUIEvent(UIEvent.Shuffle) },
        ) { contentColor ->
            ExpressiveShuffleIcon(
                active = isShuffleActive,
                color = contentColor,
            )
        }

        // 4. Repeat / Loop Button (Middle child)
        val repeatShape = rememberConnectedSlotShape(
            isFirst = false,
            isLast = false,
            isSelected = isRepeatActive,
            isPressed = isRepeatPressed,
        )
        ExpressiveReactiveSlot(
            weight = repeatWeight,
            isPressed = isRepeatPressed,
            isSelected = isRepeatActive,
            shape = repeatShape,
            interactionSource = repeatInteraction,
            onClick = { actions.onUIEvent(UIEvent.Repeat) },
        ) { contentColor ->
            ExpressiveRepeatIcon(
                repeatState = state.controllerState.repeatState,
                color = contentColor,
            )
        }

        // 5. Add to Playlist Button (Middle child)
        val playlistShape = rememberConnectedSlotShape(
            isFirst = false,
            isLast = false,
            isSelected = false,
            isPressed = isPlaylistPressed,
        )
        ExpressiveReactiveSlot(
            weight = playlistWeight,
            isPressed = isPlaylistPressed,
            isSelected = false,
            shape = playlistShape,
            interactionSource = playlistInteraction,
            onClick = { actions.onShowAddToPlaylist() },
        ) { contentColor ->
            ExpressivePlaylistAddIcon(
                isPressed = isPlaylistPressed,
                color = contentColor,
            )
        }

        // 6. Queue Button (Last child)
        val queueShape = rememberConnectedSlotShape(
            isFirst = false,
            isLast = true,
            isSelected = false,
            isPressed = isQueuePressed,
        )
        ExpressiveReactiveSlot(
            weight = queueWeight,
            isPressed = isQueuePressed,
            isSelected = false,
            shape = queueShape,
            interactionSource = queueInteraction,
            onClick = { actions.onShowQueue() },
        ) { contentColor ->
            Icon(
                imageVector = SimpIcons.QueueMusic,
                contentDescription = "Queue",
                tint = contentColor,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

/**
 * Individual reactive slot that morphs shape, expands width, and smoothly tints
 * based on press and active selection states without ripple.
 */
@Composable
private fun RowScope.ExpressiveReactiveSlot(
    weight: Float,
    isPressed: Boolean,
    isSelected: Boolean,
    shape: Shape,
    interactionSource: MutableInteractionSource,
    onClick: () -> Unit,
    content: @Composable (contentColor: Color) -> Unit,
) {
    val targetBg = when {
        isPressed -> M3ExpressiveButtonTokens.Pressed
        isSelected -> M3ExpressiveButtonTokens.Selected
        else -> M3ExpressiveButtonTokens.Container
    }
    val targetContent = when {
        isPressed || isSelected -> M3ExpressiveButtonTokens.OnSelected
        else -> M3ExpressiveButtonTokens.OnContainer
    }

    val animBg by animateColorAsState(
        targetValue = targetBg,
        animationSpec = tween(durationMillis = 200),
        label = "slotContainerColor",
    )
    val animContent by animateColorAsState(
        targetValue = targetContent,
        animationSpec = tween(durationMillis = 200),
        label = "slotContentColor",
    )

    Box(
        modifier =
            Modifier
                .weight(weight)
                .fillMaxHeight()
                .clip(shape)
                .background(animBg)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick,
                ),
        contentAlignment = Alignment.Center,
    ) {
        content(animContent)
    }
}

/**
 * Animated Material 3 Expressive Shuffle Icon.
 * Features a playful rotational spring twist and active state dot indicator.
 */
@Composable
private fun ExpressiveShuffleIcon(
    active: Boolean,
    color: Color,
) {
    val rotation = remember { Animatable(0f) }
    val scale = remember { Animatable(1f) }
    var isFirstComposition by remember { mutableStateOf(true) }

    LaunchedEffect(active) {
        if (isFirstComposition) {
            isFirstComposition = false
            return@LaunchedEffect
        }
        // Playful shuffle crossing twist animation on toggle
        launch {
            rotation.animateTo(if (active) -18f else 18f, tween(90, easing = FastOutSlowInEasing))
            rotation.animateTo(0f, spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow))
        }
        launch {
            scale.animateTo(1.22f, tween(90, easing = FastOutSlowInEasing))
            scale.animateTo(1f, spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow))
        }
    }

    Icon(
        imageVector = SimpIcons.Shuffle,
        contentDescription = "Shuffle",
        tint = color,
        modifier =
            Modifier
                .size(24.dp)
                .graphicsLayer {
                    rotationZ = rotation.value
                    scaleX = scale.value
                    scaleY = scale.value
                },
    )
}

/**
 * Animated Material 3 Expressive Loop/Repeat Icon.
 * Features fluid 180° rotation on state changes and distinct RepeatOne badge.
 */
@Composable
private fun ExpressiveRepeatIcon(
    repeatState: RepeatState,
    color: Color,
) {
    val rotation = remember { Animatable(0f) }
    val scale = remember { Animatable(1f) }
    var isFirstComposition by remember { mutableStateOf(true) }

    LaunchedEffect(repeatState) {
        if (isFirstComposition) {
            isFirstComposition = false
            return@LaunchedEffect
        }
        // Spin on state change
        launch {
            rotation.snapTo(-60f)
            rotation.animateTo(0f, spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow))
        }
        launch {
            scale.animateTo(1.20f, tween(90, easing = FastOutSlowInEasing))
            scale.animateTo(1f, spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow))
        }
    }

    val icon = if (repeatState is RepeatState.One) SimpIcons.RepeatOne else SimpIcons.Repeat
    Icon(
        imageVector = icon,
        contentDescription = "Repeat",
        tint = color,
        modifier =
            Modifier
                .size(24.dp)
                .graphicsLayer {
                    rotationZ = rotation.value
                    scaleX = scale.value
                    scaleY = scale.value
                },
    )
}

/**
 * Animated Material 3 Expressive Add to Playlist Icon.
 * Features tactile spring scaling and punch feedback on press.
 */
@Composable
private fun ExpressivePlaylistAddIcon(
    isPressed: Boolean,
    color: Color,
) {
    val iconScale by animateFloatAsState(
        targetValue = if (isPressed) 1.15f else 1.0f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow),
        label = "playlistIconScale",
    )

    Icon(
        imageVector = SimpIcons.PlaylistAdd,
        contentDescription = "Add to Playlist",
        tint = color,
        modifier =
            Modifier
                .size(24.dp)
                .graphicsLayer {
                    scaleX = iconScale
                    scaleY = iconScale
                },
    )
}
