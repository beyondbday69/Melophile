package com.maxrave.simpmusic.ui.screen.player.content.expressive

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.maxrave.domain.mediaservice.handler.ControlState
import com.maxrave.domain.mediaservice.handler.RepeatState
import com.maxrave.simpmusic.ui.icon.Pause
import com.maxrave.simpmusic.ui.icon.PlayArrow
import com.maxrave.simpmusic.ui.icon.Repeat
import com.maxrave.simpmusic.ui.icon.RepeatOne
import com.maxrave.simpmusic.ui.icon.Shuffle
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.icon.SkipNext
import com.maxrave.simpmusic.ui.icon.SkipPrevious
import com.maxrave.simpmusic.viewModel.UIEvent

// Shuffle and repeat, when the row carries them:
private const val TOGGLE_WEIGHT = 0.4f
private val TOGGLE_SEPARATION = 8.dp

/**
 * Material 3 Expressive Player Button Group:
 * Three connected buttons (Previous, Play/Pause, Next) with fluid reactive morphing.
 *
 * Spec:
 * - Resting: Previous (28dp 10dp 10dp 28dp, weight 1.0f), Play (10dp, weight 2.0f), Next (10dp 28dp 28dp 10dp, weight 1.0f)
 * - Playing (selected): Play morphs to full pill (28dp) and weight 2.2f, neighbours shrink to 0.9f
 * - Pressed: inner corners morph to 8dp, background tints with cream/pressed coral, no ripple
 */
@Composable
fun ExpressiveTransportRow(
    controllerState: ControlState,
    loading: Boolean,
    onUIEvent: (UIEvent) -> Unit,
    modifier: Modifier = Modifier,
    showShuffleAndRepeat: Boolean = false,
) {
    val motionScheme = MaterialTheme.motionScheme

    val prevInteraction = remember { MutableInteractionSource() }
    val playInteraction = remember { MutableInteractionSource() }
    val nextInteraction = remember { MutableInteractionSource() }

    val prevPressed by prevInteraction.collectIsPressedAsState()
    val playPressed by playInteraction.collectIsPressedAsState()
    val nextPressed by nextInteraction.collectIsPressedAsState()

    val isPlaying = controllerState.isPlaying
    val isPlayActiveOrSelected = isPlaying || playPressed

    // Weights calculation matching CSS flex rules:
    // .btn.play { flex-grow: 2 }
    // .btn.play.selected, .btn.play:active { flex-grow: 2.2 }
    // neighbours shrink to .9
    val targetPlayWeight = if (isPlayActiveOrSelected) 2.2f else if (prevPressed || nextPressed) 1.8f else 2.0f
    val targetPrevWeight = when {
        prevPressed -> 1.2f
        isPlayActiveOrSelected -> 0.9f
        else -> 1.0f
    }
    val targetNextWeight = when {
        nextPressed -> 1.2f
        isPlayActiveOrSelected -> 0.9f
        else -> 1.0f
    }

    val weightSpring = spring<Float>(
        dampingRatio = 0.65f,
        stiffness = Spring.StiffnessMediumLow,
    )

    val prevWeight by animateFloatAsState(targetValue = targetPrevWeight, animationSpec = weightSpring, label = "prevWeight")
    val playWeight by animateFloatAsState(targetValue = targetPlayWeight, animationSpec = weightSpring, label = "playWeight")
    val nextWeight by animateFloatAsState(targetValue = targetNextWeight, animationSpec = weightSpring, label = "nextWeight")

    // Corner shapes
    val prevShape = rememberConnectedSlotShape(
        isFirst = true,
        isLast = false,
        isSelected = false,
        isPressed = prevPressed,
    )
    val playShape = rememberConnectedSlotShape(
        isFirst = false,
        isLast = false,
        isSelected = isPlaying,
        isPressed = playPressed,
    )
    val nextShape = rememberConnectedSlotShape(
        isFirst = false,
        isLast = true,
        isSelected = false,
        isPressed = nextPressed,
    )

    // Colors
    val prevTargetBg = if (prevPressed) M3ExpressiveButtonTokens.Pressed else M3ExpressiveButtonTokens.Container
    val prevTargetContent = if (prevPressed) M3ExpressiveButtonTokens.OnSelected else M3ExpressiveButtonTokens.OnContainer
    val animPrevBg by animateColorAsState(targetValue = prevTargetBg, animationSpec = tween(200), label = "prevBg")
    val animPrevContent by animateColorAsState(targetValue = prevTargetContent, animationSpec = tween(200), label = "prevContent")

    val playTargetBg = when {
        playPressed -> M3ExpressiveButtonTokens.Pressed
        isPlaying -> M3ExpressiveButtonTokens.Selected
        else -> M3ExpressiveButtonTokens.Container
    }
    val playTargetContent = when {
        playPressed || isPlaying -> M3ExpressiveButtonTokens.OnSelected
        else -> M3ExpressiveButtonTokens.OnContainer
    }
    val animPlayBg by animateColorAsState(targetValue = playTargetBg, animationSpec = tween(200), label = "playBg")
    val animPlayContent by animateColorAsState(targetValue = playTargetContent, animationSpec = tween(200), label = "playContent")

    val nextTargetBg = if (nextPressed) M3ExpressiveButtonTokens.Pressed else M3ExpressiveButtonTokens.Container
    val nextTargetContent = if (nextPressed) M3ExpressiveButtonTokens.OnSelected else M3ExpressiveButtonTokens.OnContainer
    val animNextBg by animateColorAsState(targetValue = nextTargetBg, animationSpec = tween(200), label = "nextBg")
    val animNextContent by animateColorAsState(targetValue = nextTargetContent, animationSpec = tween(200), label = "nextContent")

    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            modifier
                .fillMaxWidth()
                .height(56.dp),
    ) {
        if (showShuffleAndRepeat) {
            ExpressiveToggleButton(
                icon = SimpIcons.Shuffle,
                active = controllerState.isShuffle,
                onClick = { onUIEvent(UIEvent.Shuffle) },
            )
            Spacer(modifier = Modifier.width(TOGGLE_SEPARATION))
        }

        // Previous
        Box(
            modifier =
                Modifier
                    .weight(prevWeight)
                    .fillMaxHeight()
                    .clip(prevShape)
                    .background(animPrevBg)
                    .clickable(
                        interactionSource = prevInteraction,
                        indication = null,
                    ) {
                        if (controllerState.isPreviousAvailable) {
                            onUIEvent(UIEvent.Previous)
                        }
                    },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = SimpIcons.SkipPrevious,
                contentDescription = "Previous",
                tint = animPrevContent.copy(
                    alpha = if (controllerState.isPreviousAvailable) 1f else 0.4f,
                ),
                modifier = Modifier.size(28.dp),
            )
        }

        // Play / Pause
        Box(
            modifier =
                Modifier
                    .weight(playWeight)
                    .fillMaxHeight()
                    .clip(playShape)
                    .background(animPlayBg)
                    .clickable(
                        interactionSource = playInteraction,
                        indication = null,
                    ) {
                        if (!loading) {
                            onUIEvent(UIEvent.PlayPause)
                        }
                    },
            contentAlignment = Alignment.Center,
        ) {
            Crossfade(
                targetState = loading,
                animationSpec = motionScheme.fastEffectsSpec(),
                label = "playLoading",
                modifier = Modifier.fillMaxSize(),
            ) { isLoading ->
                if (isLoading) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = animPlayContent,
                            strokeWidth = 3.dp,
                        )
                    }
                } else {
                    Crossfade(
                        targetState = isPlaying,
                        animationSpec = motionScheme.fastEffectsSpec(),
                        label = "playPauseIcon",
                        modifier = Modifier.fillMaxSize(),
                    ) { playing ->
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                            Icon(
                                imageVector = if (playing) SimpIcons.Pause else SimpIcons.PlayArrow,
                                contentDescription = if (playing) "Pause" else "Play",
                                tint = animPlayContent,
                                modifier = Modifier.size(30.dp),
                            )
                        }
                    }
                }
            }
        }

        // Next
        Box(
            modifier =
                Modifier
                    .weight(nextWeight)
                    .fillMaxHeight()
                    .clip(nextShape)
                    .background(animNextBg)
                    .clickable(
                        interactionSource = nextInteraction,
                        indication = null,
                    ) {
                        if (controllerState.isNextAvailable) {
                            onUIEvent(UIEvent.Next)
                        }
                    },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = SimpIcons.SkipNext,
                contentDescription = "Next",
                tint = animNextContent.copy(
                    alpha = if (controllerState.isNextAvailable) 1f else 0.4f,
                ),
                modifier = Modifier.size(28.dp),
            )
        }

        if (showShuffleAndRepeat) {
            Spacer(modifier = Modifier.width(TOGGLE_SEPARATION))
            val repeatState = controllerState.repeatState
            ExpressiveToggleButton(
                icon = if (repeatState is RepeatState.One) SimpIcons.RepeatOne else SimpIcons.Repeat,
                active = repeatState !is RepeatState.None,
                onClick = { onUIEvent(UIEvent.Repeat) },
            )
        }
    }
}

/**
 * Toggle pill for shuffle / repeat when carried alongside transport (e.g. fullscreen lyrics)
 */
@Composable
private fun RowScope.ExpressiveToggleButton(
    icon: ImageVector,
    active: Boolean,
    onClick: () -> Unit,
) {
    val targetBg = if (active) M3ExpressiveButtonTokens.Selected else M3ExpressiveButtonTokens.Container
    val targetContent = if (active) M3ExpressiveButtonTokens.OnSelected else M3ExpressiveButtonTokens.OnContainer

    val animBg by animateColorAsState(targetValue = targetBg, animationSpec = tween(200), label = "toggleBg")
    val animContent by animateColorAsState(targetValue = targetContent, animationSpec = tween(200), label = "toggleContent")

    Box(
        modifier =
            Modifier
                .weight(TOGGLE_WEIGHT)
                .fillMaxHeight()
                .clip(RoundedCornerShape(28.dp))
                .background(animBg)
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() },
                    onClick = onClick,
                ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = "",
            tint = animContent,
            modifier = Modifier.size(22.dp),
        )
    }
}
