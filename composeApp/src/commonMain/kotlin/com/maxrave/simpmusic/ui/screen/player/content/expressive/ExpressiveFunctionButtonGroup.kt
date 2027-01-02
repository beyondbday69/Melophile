package com.maxrave.simpmusic.ui.screen.player.content.expressive

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.maxrave.domain.mediaservice.handler.RepeatState
import com.maxrave.simpmusic.expect.ui.PlatformCastButton
import com.maxrave.simpmusic.expect.ui.isPlatformCastAvailable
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
import kotlin.time.TimeSource
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterIsInstance
import org.jetbrains.compose.resources.stringResource
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.add_to_a_playlist
import simpmusic.composeapp.generated.resources.queue
import simpmusic.composeapp.generated.resources.repeat_all
import simpmusic.composeapp.generated.resources.repeat_off
import simpmusic.composeapp.generated.resources.repeat_one
import simpmusic.composeapp.generated.resources.shuffle

@Composable
fun ExpressiveFunctionButtonGroup(
    state: NowPlayingContentState,
    actions: NowPlayingContentActions,
    modifier: Modifier = Modifier,
) {
    val cast = isPlatformCastAvailable()
    val repeat = state.controllerState.repeatState
    val haptics = LocalHapticFeedback.current
    val shuffle = state.controllerState.isShuffle
    val repeatLabel = stringResource(
        when (repeat) {
            is RepeatState.None -> Res.string.repeat_off
            is RepeatState.One -> Res.string.repeat_one
            else -> Res.string.repeat_all
        },
    )
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val count = if (cast) 6 else 5
        val gap = if (maxWidth < 340.dp) 2.dp else 4.dp
        val spare = maxWidth - 48.dp * count - gap * (count - 1)
        val inset = (spare / 4).coerceIn(4.dp, 20.dp)
        // Reserve room for the other touch targets before expanding a pressed control.
        val travel = ((spare - inset * 2) / 32.dp).coerceIn(0f, 1f)
        Row(
            horizontalArrangement = Arrangement.spacedBy(gap),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(horizontal = inset).height(48.dp),
        ) {
            FunctionSlot(travel, "Song info", first = true, onClick = actions.onShowInfo) { color ->
                Icon(SimpIcons.Info, null, Modifier.size(22.dp), tint = color)
            }
            if (cast) {
                FunctionSlot(travel, "Cast", active = state.castState.isRemote, onClick = null) { color ->
                    PlatformCastButton(modifier = Modifier.fillMaxSize(), tint = color)
                }
            }
            FunctionSlot(
                travel, stringResource(Res.string.shuffle), active = shuffle,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    actions.onUIEvent(UIEvent.Shuffle)
                },
            ) { color ->
                ToggleGlyph(shuffle, -14f) {
                    Icon(SimpIcons.Shuffle, null, Modifier.size(22.dp), tint = color)
                }
            }
            FunctionSlot(
                travel, repeatLabel, active = repeat !is RepeatState.None,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    actions.onUIEvent(UIEvent.Repeat)
                },
            ) { color ->
                ToggleGlyph(repeat, 26f) {
                    Crossfade(repeat is RepeatState.One, animationSpec = tween(150), label = "Repeat mode") { one ->
                        Icon(if (one) SimpIcons.RepeatOne else SimpIcons.Repeat, null, Modifier.size(22.dp), tint = color)
                    }
                }
            }
            FunctionSlot(travel, stringResource(Res.string.add_to_a_playlist), onClick = actions.onShowAddToPlaylist) { color ->
                Icon(SimpIcons.PlaylistAdd, null, Modifier.size(22.dp), tint = color)
            }
            FunctionSlot(travel, stringResource(Res.string.queue), last = true, onClick = actions.onShowQueue) { color ->
                Icon(SimpIcons.QueueMusic, null, Modifier.size(22.dp), tint = color)
            }
        }
    }
}

@Composable
private fun RowScope.FunctionSlot(
    travel: Float,
    label: String,
    first: Boolean = false,
    last: Boolean = false,
    active: Boolean? = null,
    onClick: (() -> Unit)?,
    content: @Composable (Color) -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val pressure = remember { Animatable(0f) }
    LaunchedEffect(source) {
        var start = TimeSource.Monotonic.markNow()
        source.interactions.filterIsInstance<PressInteraction>().collectLatest { event ->
            when (event) {
                is PressInteraction.Press -> {
                    start = TimeSource.Monotonic.markNow()
                    pressure.animateTo(1f, spring(dampingRatio = 0.88f, stiffness = 750f))
                }
                is PressInteraction.Release, is PressInteraction.Cancel -> {
                    if (event is PressInteraction.Release) {
                        // A fast tap still gets a visible squeeze. Never delay the actual action.
                        val remaining = 90L - start.elapsedNow().inWholeMilliseconds
                        if (remaining > 0L) pressure.animateTo(1f, tween(remaining.toInt()))
                    }
                    pressure.animateTo(0f, spring(dampingRatio = 0.82f, stiffness = 420f))
                }
            }
        }
    }
    val selection by animateFloatAsState(
        if (active == true) 1f else 0f, spring(dampingRatio = 1f, stiffness = 400f), label = "Tool selection",
    )
    val press = pressure.value.coerceIn(0f, 1f)
    val roundness = selection + (1f - 1.48f * selection) * press
    val inner = (8f + 16f * roundness).dp
    val start = if (first) 24.dp else inner
    val end = if (last) 24.dp else inner
    val shape = RoundedCornerShape(start, end, end, start)
    val colors = MaterialTheme.colorScheme
    val base = lerp(colors.surfaceContainerHigh, colors.primaryContainer, selection)
    val background = lerp(base, colors.primary, press * 0.14f)
    val foreground = lerp(colors.onSurfaceVariant, colors.onPrimaryContainer, selection)
    val expansion = 0.09f * selection + (0.28f - 0.09f * selection) * press
    val bounds = Modifier.weight(1f + travel * expansion).fillMaxHeight()
    if (onClick == null) {
        // Observe the native route button without consuming its down, move or up events.
        Box(bounds.clip(shape).background(background).pointerInput(source) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                val interaction = PressInteraction.Press(down.position)
                source.tryEmit(interaction)
                try {
                    while (awaitPointerEvent(PointerEventPass.Initial).changes.any { it.pressed }) Unit
                } finally {
                    source.tryEmit(PressInteraction.Release(interaction))
                }
            }
        }) { content(foreground) }
    } else {
        Surface(
            onClick = onClick,
            interactionSource = source,
            shape = shape,
            color = background,
            contentColor = foreground,
            modifier = bounds.semantics {
                role = Role.Button
                contentDescription = label
                if (active != null) selected = active
            },
        ) {
            Box(
                Modifier.fillMaxSize().graphicsLayer {
                    scaleX = 1f - 0.105f * pressure.value
                    scaleY = scaleX
                },
                contentAlignment = Alignment.Center,
            ) { content(foreground) }
        }
    }
}

@Composable
private fun ToggleGlyph(mode: Any, angle: Float, content: @Composable () -> Unit) {
    val pulse = remember { Animatable(0f) }
    val previous = remember { mutableStateOf(mode) }
    LaunchedEffect(mode) {
        if (previous.value != mode) {
            previous.value = mode
            pulse.animateTo(1f, tween(105))
            pulse.animateTo(0f, spring(dampingRatio = 0.78f, stiffness = 420f))
        }
    }
    Box(Modifier.graphicsLayer {
        rotationZ = pulse.value * angle
        scaleX = 1f + 0.12f * pulse.value
        scaleY = scaleX
    }) { content() }
}
