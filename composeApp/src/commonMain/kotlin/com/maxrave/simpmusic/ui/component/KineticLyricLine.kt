package com.maxrave.simpmusic.ui.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.ResolvedTextDirection
import androidx.compose.ui.text.style.TextMotion
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maxrave.simpmusic.extension.ParsedRichSyncLine
import com.maxrave.simpmusic.ui.theme.typo
import kotlin.math.PI
import kotlin.math.sin

private val wordPattern = Regex("""\S+""")

private data class LyricFragment(
    val bounds: Rect,
    val rtl: Boolean,
    val startMs: Long,
    val durationMs: Long,
)

// Measure the shaped paragraph once. Even during a lift, the text remains a single
// accessible node with the same wrapping, ligatures and right-to-left runs.
private fun TextLayoutResult.fragments(
    timed: ParsedRichSyncLine?,
    lineStart: Long,
): List<LyricFragment> {
    val ranges = if (timed == null) {
        wordPattern.findAll(layoutInput.text.text).map { it.range }.toList()
    } else {
        var offset = 0
        timed.words.map { word ->
            val range = offset until offset + word.text.length
            offset += word.text.length + 1
            range
        }
    }
    return buildList {
        ranges.forEachIndexed { index, range ->
            // Plain lines have one short entrance. Only provider timings drive karaoke.
            val start = timed?.words?.get(index)?.startTimeMs
                ?: (lineStart + index * minOf(42L, 220L / ranges.size))
            val end = timed?.words?.getOrNull(index + 1)?.startTimeMs
                ?: timed?.lineEndTimeMs?.takeIf { it > start && it != Long.MAX_VALUE }
                ?: (start + if (timed == null) 280L else 500L)
            val first = getLineForOffset(range.first)
            val last = getLineForOffset(range.last)
            for (row in first..last) {
                val left = maxOf(range.first, getLineStart(row))
                val right = minOf(range.last + 1, getLineEnd(row, visibleEnd = true))
                if (right <= left) continue
                val bounds = getPathForRange(left, right).getBounds()
                if (bounds.width <= 0f) continue
                add(LyricFragment(bounds, getBidiRunDirection(left) == ResolvedTextDirection.Rtl, start, (end - start).coerceAtLeast(1L)))
            }
        }
    }
}

@Composable
internal fun KineticLyricLine(
    text: String,
    timed: ParsedRichSyncLine?,
    startMs: Long?,
    positionMs: Long,
    current: Boolean,
    unsynced: Boolean,
    distance: Int,
    playing: Boolean,
    reading: Boolean,
    reducedMotion: Boolean,
    fontSize: TextUnit,
    accent: Color,
    romanized: String?,
    translation: String?,
    onSeek: () -> Unit,
) {
    val typography = typo()
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val focus by animateFloatAsState(
        targetValue = if (current || unsynced || reading) 1f else 0f,
        animationSpec = tween(if (reducedMotion) 0 else 320),
        label = "Lyric focus",
    )
    val idleAlpha = when {
        distance == 0 -> 0.68f
        distance == 1 -> 0.62f
        distance == -1 -> 0.48f
        else -> 0.36f
    }
    var layout by remember(text) { mutableStateOf<TextLayoutResult?>(null) }
    val motion = if (current && !reading && !reducedMotion && startMs != null) {
        val playhead = rememberSmoothPlayhead(positionMs, enabled = playing && (timed != null || positionMs - startMs < 500L))
        remember(layout, timed, startMs, playhead, accent) {
            Modifier.lyricMotion(layout, timed, startMs, playhead, accent)
        }
    } else {
        Modifier
    }
    Column(
        modifier = Modifier.fillMaxWidth()
            .clickable(enabled = !unsynced && startMs != null, onClick = onSeek)
            .padding(vertical = 13.dp)
            .graphicsLayer {
                alpha = idleAlpha + (1f - idleAlpha) * focus
                transformOrigin = TransformOrigin(if (rtl) 1f else 0f, 0.5f)
                scaleX = if (reducedMotion) 1f else 0.93f + 0.07f * focus
                scaleY = scaleX
            },
    ) {
        Text(
            text = text,
            style = typography.titleLarge.copy(
                fontSize = fontSize,
                lineHeight = fontSize * 1.22f,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.55).sp,
                textMotion = TextMotion.Animated,
            ),
            color = Color.White,
            onTextLayout = { layout = it },
            modifier = motion,
        )
        val secondary = typography.bodyMedium.copy(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.Medium)
        if (!romanized.isNullOrBlank()) {
            Text(romanized, Modifier.padding(top = 6.dp), color = Color.White.copy(alpha = 0.76f), style = secondary)
        }
        if (!translation.isNullOrBlank()) {
            Text(translation, Modifier.padding(top = 6.dp), color = accent, style = secondary)
        }
    }
}

private fun Modifier.lyricMotion(
    layout: TextLayoutResult?,
    timed: ParsedRichSyncLine?,
    startMs: Long,
    playhead: State<Long>,
    accent: Color,
): Modifier = drawWithCache {
    val fragments = layout?.fragments(timed, startMs).orEmpty()
    val pending = Color.White.copy(alpha = 0.53f)
    onDrawWithContent {
        val now = playhead.value
        if (layout == null || fragments.isEmpty() || (timed == null && now >= startMs + 500L)) {
            drawContent()
            return@onDrawWithContent
        }
        for (part in fragments) {
            val box = part.bounds
            val phase = ((now - part.startMs).toFloat() / part.durationMs).coerceIn(0f, 1f)
            val pulse = sin(PI * phase).toFloat()
            val settle = (1f - phase) * (1f - phase)
            val lift = if (timed == null) 0.24f * settle - 0.06f * pulse else -0.11f * pulse
            val zoom = if (timed == null) 1f - 0.14f * settle + 0.035f * pulse else 1f + 0.045f * pulse
            withTransform({
                translate(0f, box.height * lift)
                scale(zoom, zoom, box.center)
            }) {
                clipRect(box.left - 1f, box.top, box.right + 1f, box.bottom) {
                    when {
                        timed == null -> drawText(layout, color = lerp(lerp(pending, accent, pulse), Color.White, phase))
                        phase >= 1f -> drawText(layout, color = Color.White)
                        phase <= 0f -> drawText(layout, color = pending)
                        else -> {
                            drawText(layout, color = pending)
                            val edge = if (part.rtl) box.right - box.width * phase else box.left + box.width * phase
                            clipRect(
                                left = if (part.rtl) edge else box.left - 1f,
                                right = if (part.rtl) box.right + 1f else edge,
                            ) {
                                drawText(layout, color = accent)
                            }
                        }
                    }
                }
            }
        }
    }
}
