package com.maxrave.simpmusic.ui.component.expressive

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maxrave.simpmusic.ui.icon.Error
import com.maxrave.simpmusic.ui.icon.SimpIcons
import kotlin.math.roundToInt

/**
 * Expected platform font-family builder with variable font settings.
 * On Android (API 26+), maps to variable font variationSettings.
 */
@Composable
expect fun rememberExpressiveFontFamily(
    weight: Int,
    width: Float? = null,
    slant: Float = 0f,
    opticalSize: Float? = null,
): FontFamily

/** Google Sans Flex display cut used only for short, high-emphasis hero text. */
@Composable
fun rememberGoogleSansFlexDisplayFamily(
    opticalSize: Float,
    width: Float = 110f,
): FontFamily =
    rememberExpressiveFontFamily(
        weight = 900,
        width = width,
        slant = -10f,
        opticalSize = opticalSize,
    )

/**
 * Expected platform check for reduced motion / disabled animations.
 */
@Composable
expect fun isReducedMotionEnabled(): Boolean

/**
 * Material 3 Expressive Animated Text Composable.
 *
 * Smoothly morphs font weight (and optionally font width) using a variable font (Roboto Flex / Google Sans Flex).
 *
 * Behavior:
 * - Starts at [fromWeight] (default 300) and animates to [toWeight] (default 800) when the composable enters
 *   or when [trigger] changes.
 * - Easing: CubicBezierEasing(0.3f, 0f, 0.1f, 1f) over [durationMs] (default 550ms).
 * - Rebuilds FontFamily with remembered rounded integer values to avoid per-frame recomposition.
 * - Respects reduced motion settings (instant transition to [toWeight] when animations are disabled).
 */
@Composable
fun ExpressiveText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    fromWeight: Int = 300,
    toWeight: Int = 800,
    fromWidth: Float? = null,
    toWidth: Float? = null,
    durationMs: Int = 550,
    trigger: Any = Unit,
    color: Color = Color.Unspecified,
    textAlign: TextAlign? = null,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    onTextLayout: ((TextLayoutResult) -> Unit)? = null,
) {
    val reducedMotion = isReducedMotionEnabled()

    // Internal animation target state for enter / trigger updates
    var targetActive by remember { mutableStateOf(false) }

    LaunchedEffect(trigger) {
        if (trigger !is Boolean) {
            targetActive = false
            targetActive = true
        }
    }

    val isActive = when (trigger) {
        is Boolean -> trigger
        else -> targetActive
    }

    val targetWeight = if (isActive) toWeight.toFloat() else fromWeight.toFloat()
    val animatedWeight by animateFloatAsState(
        targetValue = targetWeight,
        animationSpec = tween(
            durationMillis = if (reducedMotion) 0 else durationMs,
            easing = CubicBezierEasing(0.3f, 0f, 0.1f, 1f),
        ),
        label = "expressiveWeight",
    )

    val animatedWidth: Float? = if (fromWidth != null && toWidth != null) {
        val targetWidth = if (isActive) toWidth else fromWidth
        val widthState by animateFloatAsState(
            targetValue = targetWidth,
            animationSpec = tween(
                durationMillis = if (reducedMotion) 0 else durationMs,
                easing = CubicBezierEasing(0.3f, 0f, 0.1f, 1f),
            ),
            label = "expressiveWidth",
        )
        widthState
    } else {
        toWidth ?: fromWidth
    }

    val currentWeight = if (reducedMotion) toWeight.toFloat() else animatedWeight
    val currentWidth = if (reducedMotion) toWidth else animatedWidth

    val weightRounded = currentWeight.roundToInt().coerceIn(100, 1000)
    val widthRounded = currentWidth?.let { (it * 10f).roundToInt() / 10f }

    val fontFamily = rememberExpressiveFontFamily(weightRounded, widthRounded)

    Text(
        text = text,
        modifier = modifier,
        color = color,
        textAlign = textAlign,
        overflow = overflow,
        softWrap = softWrap,
        maxLines = maxLines,
        minLines = minLines,
        onTextLayout = onTextLayout,
        style = style.copy(fontFamily = fontFamily),
    )
}

/**
 * Expressive Button whose label font weight morphs from [fromWeight] (600) to [toWeight] (900)
 * on press over 200ms, and animates smoothly back on release.
 */
@Composable
fun ExpressiveButton(
    onClick: () -> Unit,
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = RoundedCornerShape(50),
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    fromWeight: Int = 600,
    toWeight: Int = 900,
    durationMs: Int = 200,
) {
    val isPressed by interactionSource.collectIsPressedAsState()

    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = shape,
        interactionSource = interactionSource,
        contentPadding = contentPadding,
    ) {
        ExpressiveText(
            text = text,
            fromWeight = fromWeight,
            toWeight = toWeight,
            durationMs = durationMs,
            trigger = isPressed,
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

// =============================================================================
// USAGE EXAMPLES
// =============================================================================

/**
 * Example 1: Big Numerals, Screen Titles & Alert Title ("Failed").
 */
@Composable
fun ExpressiveNumeralsAndAlertExample(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // 1. Screen Title (Enter morph from 300 to 800)
        Column {
            Text(
                text = "SCREEN TITLE EXAMPLE",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(4.dp))
            ExpressiveText(
                text = "My Playlist",
                style = MaterialTheme.typography.headlineLarge.copy(fontSize = 32.sp),
                fromWeight = 300,
                toWeight = 800,
                durationMs = 550,
            )
        }

        // 2. Big Numerals (Failed download count)
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            ),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        text = "FAILED TRACKS",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                    Text(
                        text = "Network errors encountered",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                ExpressiveText(
                    text = "14",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 56.sp,
                        color = MaterialTheme.colorScheme.error,
                    ),
                    fromWeight = 200,
                    toWeight = 900,
                    durationMs = 600,
                )
            }
        }

        // 3. Alert Title ("Failed" - matching reference HTML)
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(
                    imageVector = SimpIcons.Error,
                    contentDescription = "Error",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(32.dp),
                )

                Column {
                    ExpressiveText(
                        text = "Failed",
                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 30.sp),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        fromWeight = 300,
                        toWeight = 800,
                        durationMs = 550,
                    )
                    Text(
                        text = "Download could not be completed. Please check your connection.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f),
                    )
                }
            }
        }
    }
}

/**
 * Example 2: Interactive Button Press (Weight punches to 900 on press over 200ms).
 */
@Composable
fun ExpressiveButtonPressExample(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = "BUTTON PRESS MORPH (600 -> 900 in 200ms)",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ExpressiveButton(
                onClick = {},
                text = "Retry All",
                fromWeight = 600,
                toWeight = 900,
                durationMs = 200,
            )

            ExpressiveButton(
                onClick = {},
                text = "Dismiss",
                fromWeight = 600,
                toWeight = 900,
                durationMs = 200,
            )
        }
    }
}

// =============================================================================
// PREVIEWS (Light & Dark)
// =============================================================================

@Preview
@Composable
fun ExpressiveTextLightPreview() {
    MaterialTheme(colorScheme = lightColorScheme()) {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(modifier = Modifier.padding(8.dp)) {
                ExpressiveNumeralsAndAlertExample()
                Spacer(modifier = Modifier.height(10.dp))
                ExpressiveButtonPressExample()
            }
        }
    }
}

@Preview
@Composable
fun ExpressiveTextDarkPreview() {
    MaterialTheme(colorScheme = darkColorScheme()) {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(modifier = Modifier.padding(8.dp)) {
                ExpressiveNumeralsAndAlertExample()
                Spacer(modifier = Modifier.height(10.dp))
                ExpressiveButtonPressExample()
            }
        }
    }
}
