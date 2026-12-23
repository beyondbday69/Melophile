package com.maxrave.simpmusic.ui.component.expressive

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.Font
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.plus_jakarta_sans_medium
import simpmusic.composeapp.generated.resources.plus_jakarta_sans_regular
import simpmusic.composeapp.generated.resources.plus_jakarta_sans_semibold

@Composable
internal fun searchFontFamily(): FontFamily =
    FontFamily(
        Font(Res.font.plus_jakarta_sans_regular, FontWeight.Normal),
        Font(Res.font.plus_jakarta_sans_medium, FontWeight.Medium),
        Font(Res.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
    )

/** The same text styles, set in Plus Jakarta Sans. */
@Composable
internal fun Typography.jakarta(): Typography {
    val font = searchFontFamily()
    return copy(
        displayLarge = displayLarge.copy(fontFamily = font),
        displayMedium = displayMedium.copy(fontFamily = font),
        displaySmall = displaySmall.copy(fontFamily = font),
        headlineLarge = headlineLarge.copy(fontFamily = font),
        headlineMedium = headlineMedium.copy(fontFamily = font),
        headlineSmall = headlineSmall.copy(fontFamily = font),
        titleLarge = titleLarge.copy(fontFamily = font),
        titleMedium = titleMedium.copy(fontFamily = font),
        titleSmall = titleSmall.copy(fontFamily = font),
        bodyLarge = bodyLarge.copy(fontFamily = font),
        bodyMedium = bodyMedium.copy(fontFamily = font),
        bodySmall = bodySmall.copy(fontFamily = font),
        labelLarge = labelLarge.copy(fontFamily = font),
        labelMedium = labelMedium.copy(fontFamily = font),
        labelSmall = labelSmall.copy(fontFamily = font),
    )
}

/** Magnifier whose handle retracts while the lens spins as a loader. */
@Composable
internal fun SearchingGlass(
    searching: Boolean,
    idleColor: Color,
    activeColor: Color,
    modifier: Modifier = Modifier,
) {
    val morph by animateFloatAsState(if (searching) 1f else 0f, tween(250))
    val color by animateColorAsState(if (searching) activeColor else idleColor)
    val angle =
        if (searching) {
            val spin by rememberInfiniteTransition().animateFloat(
                0f,
                360f,
                infiniteRepeatable(tween(700, easing = LinearEasing)),
            )
            spin
        } else {
            0f
        }
    Canvas(modifier) {
        val u = size.width / 24f
        val stroke = Stroke(2.2f * u, cap = StrokeCap.Round)
        drawArc(
            color = color,
            startAngle = 45f + angle,
            sweepAngle = 360f - 115f * morph,
            useCenter = false,
            topLeft = Offset(4f * u, 4f * u),
            size = Size(13f * u, 13f * u),
            style = stroke,
        )
        if (morph < 1f) {
            val end = 15.5f + 5.5f * (1f - morph)
            drawLine(color, Offset(15.5f * u, 15.5f * u), Offset(end * u, end * u), stroke.width, StrokeCap.Round)
        }
    }
}

/** New rows rise in one after another; rows already shown stay put. */
internal fun Modifier.searchEntrance(
    key: String,
    index: Int,
    seen: MutableSet<String>,
    dimmed: Boolean,
): Modifier =
    composed {
        val enter = remember(key) { Animatable(if (key in seen) 1f else 0f) }
        val alpha by animateFloatAsState(if (dimmed) 0.45f else 1f)
        LaunchedEffect(key) {
            seen.add(key)
            enter.animateTo(1f, tween(350, delayMillis = index.coerceIn(0, 6) * 50))
        }
        graphicsLayer {
            this.alpha = enter.value * alpha
            translationY = (1f - enter.value) * 12.dp.toPx()
        }
    }

/** Shimmering placeholder rows. */
@Composable
internal fun SearchSkeleton(modifier: Modifier = Modifier) {
    val pulse by rememberInfiniteTransition().animateFloat(
        0.35f,
        1f,
        infiniteRepeatable(tween(600), RepeatMode.Reverse),
    )
    val color = MaterialTheme.colorScheme.surfaceContainerHigh
    Column(modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        repeat(3) {
            Row(Modifier.graphicsLayer { alpha = pulse }, verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(50.dp).clip(RoundedCornerShape(6.dp)).background(color))
                Column(Modifier.padding(start = 14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.width(160.dp).height(12.dp).background(color))
                    Box(Modifier.width(100.dp).height(10.dp).background(color))
                }
            }
        }
    }
}
