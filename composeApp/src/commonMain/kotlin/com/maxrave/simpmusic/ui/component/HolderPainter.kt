package com.maxrave.simpmusic.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import org.jetbrains.compose.resources.painterResource
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.mono

@Composable
internal fun MelophileBadge(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Box(modifier.background(colors.primary, CircleShape), contentAlignment = Alignment.Center) {
        Icon(
            painter = painterResource(Res.drawable.mono),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(0.76f),
            tint = colors.onPrimary,
        )
    }
}

@Composable
fun rememberHolderPainter(isVideo: Boolean = false): Painter {
    val mark = painterResource(Res.drawable.mono)
    val background = MaterialTheme.colorScheme.surfaceContainerHigh
    val accent = MaterialTheme.colorScheme.primary
    return remember(mark, background, accent, isVideo) {
        ArtworkPlaceholder(mark, background, accent, isVideo)
    }
}

private class ArtworkPlaceholder(
    private val mark: Painter,
    private val background: Color,
    accent: Color,
    isVideo: Boolean,
) : Painter() {
    override val intrinsicSize = if (isVideo) Size(160f, 90f) else Size(90f, 90f)
    private val tint = ColorFilter.tint(accent)

    override fun DrawScope.onDraw() {
        drawRect(background)
        // Keep the mark square even when a video tile stretches its placeholder.
        val side = size.minDimension * 0.46f
        translate((size.width - side) / 2f, (size.height - side) / 2f) {
            with(mark) {
                draw(Size(side, side), alpha = 0.34f, colorFilter = tint)
            }
        }
    }
}
