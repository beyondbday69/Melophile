package com.maxrave.simpmusic.ui.component

import androidx.compose.animation.Animatable
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import com.maxrave.simpmusic.ui.component.expressive.ExpressiveSheetTokens
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maxrave.simpmusic.ui.component.expressive.isReducedMotionEnabled
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.maxrave.domain.manager.DataStoreManager
import com.maxrave.domain.data.model.lyrics.RomanizationLanguage
import com.maxrave.domain.repository.LyricsRomanizerRepository
import com.maxrave.domain.data.model.metadata.Line
import com.maxrave.simpmusic.ui.screen.player.content.NowPlayingContentActions
import com.maxrave.simpmusic.ui.screen.player.content.NowPlayingContentState
import com.maxrave.simpmusic.ui.screen.player.content.stripRichSyncTimestamps
import org.koin.compose.koinInject
import androidx.navigation.NavController
import com.maxrave.domain.data.model.streams.TimeLine
import com.maxrave.simpmusic.extension.ParsedRichSyncLine
import com.maxrave.simpmusic.extension.animateScrollAndCentralizeItem
import com.maxrave.simpmusic.extension.getScreenSizeInfo
import com.maxrave.simpmusic.extension.parseRichSyncWords
import com.maxrave.simpmusic.ui.theme.typo
import com.maxrave.simpmusic.viewModel.NowPlayingScreenData
import com.maxrave.simpmusic.viewModel.SharedViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlin.math.abs

private const val TAG = "LyricsView"

// The interval the player publishes its position on, on BOTH platforms (MediaServiceHandlerImpl
// and JvmMediaPlayerHandlerImpl both tick on `tickIntervalMs`). It is the ceiling on how far the interpolated
// playhead below is allowed to run ahead of the last real tick, so a stalled tick — paused
// playback, a wedged player — can never drift further than the granularity we already live with.
private const val PLAYHEAD_TICK_MS = 50L

// A rich-synced line followed by a silence at least this long gets a row of dots standing in for
// the instrumental. Rich sync only: it is the one format that knows
// where a line actually STOPS, so it is the one format that can tell a real pause from a line whose
// end time was never written down.
private const val INTERLUDE_MIN_GAP_MS = 3_000L

// Three dots, each owning an equal third of the silence: the first fills over the first third, and
// the row is full exactly as the next line begins.
private const val INTERLUDE_DOT_COUNT = 3
private const val INTERLUDE_DOT = "\u2022"

// Repeated lyrics palette tokens hoisted to file scope: avoids re-allocating
// the same Color() objects on every recomposition of every line item.
private val DimOriginalColor = Color.LightGray.copy(alpha = 0.35f)
private val DimTranslatedColor = Color(0xFF97971A).copy(alpha = 0.3f)

// A pronunciation guide sits BETWEEN the original and its translation in meaning, so it does the
// same visually: neutral grey rather than the translation's yellow, dimmer than the original it
// belongs to. Two values because the sung line lifts everything on it.
private val DimRomanizedCurrentColor = Color.White.copy(alpha = 0.7f)
private val DimRomanizedColor = Color.LightGray.copy(alpha = 0.3f)
private val DimRichPendingColor = Color.LightGray.copy(alpha = 0.6f)

/**
 * The sheet's lines as they are RENDERED, plus the indices of the dots lines that were inserted
 * into them.
 *
 * One list, one index space. The sung line, the blur distance, the scroll target and the
 * translation lookup are all line INDICES, so a display-only list running alongside the real one
 * would leave four call sites quietly disagreeing about which line is which.
 */
private data class DisplayLines(
    val lines: List<Line>,
    val interludeIndices: Set<Int>,
)

/**
 * Inserts a dots line into every silence of at least [INTERLUDE_MIN_GAP_MS] between two lines.
 *
 * The inserted line is an ordinary rich-synced [Line] carrying three dots, one timestamp each,
 * dividing the silence into equal thirds. Written as real markup rather than handled by a special
 * case in the renderer: it then goes through the same parser, the same wipe and the same layout as
 * a sung line, which is the only way its dots land on the same baseline and left edge as the words
 * above them.
 *
 * Rich sync only. It is the one format that records where a line STOPS, so it is the one format
 * that can tell a real pause from a line whose end was simply never written down.
 */
private fun buildDisplayLines(
    lines: List<Line>?,
    syncType: String?,
): DisplayLines {
    val source = lines.orEmpty()
    if (syncType != "RICH_SYNCED" || source.size < 2) return DisplayLines(source, emptySet())

    val out = ArrayList<Line>(source.size)
    val inserted = mutableSetOf<Int>()
    source.forEachIndexed { index, line ->
        out += line
        val nextStartMs = source.getOrNull(index + 1)?.startTimeMs?.toLongOrNull() ?: return@forEachIndexed
        // The rule, literally: once the line's LAST WORD has been lit for INTERLUDE_MIN_GAP_MS and
        // the next line still has not begun, the dots take over from there.
        //
        // Measured from where that word STARTS, not where it ends, and the dots begin three seconds
        // later rather than at the end of the line. Both of those matter for the same reason: the
        // dots become the sung line the moment they start, so starting them any earlier drags the
        // sheet away from a word the listener is still watching light up. For those three seconds
        // the last lyric stays the sung line, which is what it still is.
        val lastWordStartMs =
            parseRichSyncWords(line.words, line.startTimeMs, line.endTimeMs)
                ?.words
                ?.lastOrNull()
                ?.startTimeMs
                ?: return@forEachIndexed
        val dotsStartMs = lastWordStartMs + INTERLUDE_MIN_GAP_MS
        if (nextStartMs <= dotsStartMs) return@forEachIndexed
        val interlude = interludeLine(dotsStartMs, nextStartMs) ?: return@forEachIndexed
        inserted += out.size
        out += interlude
    }
    return DisplayLines(out, inserted)
}

/** Null when a timestamp will not fit the `MM:SS.cc` shape the rich-sync parser reads. */
private fun interludeLine(
    startMs: Long,
    endMs: Long,
): Line? {
    val stepMs = (endMs - startMs) / INTERLUDE_DOT_COUNT
    val words =
        buildString {
            repeat(INTERLUDE_DOT_COUNT) { dot ->
                append(richSyncTimestamp(startMs + stepMs * dot) ?: return null)
                append(INTERLUDE_DOT)
            }
        }
    return Line(
        startTimeMs = startMs.toString(),
        endTimeMs = endMs.toString(),
        syllables = null,
        words = words,
    )
}

private fun richSyncTimestamp(ms: Long): String? {
    val centis = ms / 10
    val minutes = centis / 6000
    // The parser's regex reads exactly two digits of minutes, so anything past 99:59 has no
    // spelling here. Only reachable on a track over an hour and a half long.
    if (minutes > 99) return null
    return "<${twoDigits(minutes)}:${twoDigits((centis / 100) % 60)}.${twoDigits(centis % 100)}>"
}

private fun twoDigits(value: Long): String = if (value < 10) "0$value" else value.toString()

internal data class TimedLineIndex(
    val index: Int,
    val startTimeMs: Long,
)

/**
 * Returns the original line index of the last [TimedLineIndex] whose [TimedLineIndex.startTimeMs]
 * is `<= nowMs`. Assumes the receiver is sorted ascending by [TimedLineIndex.startTimeMs].
 *
 * Rules:
 *  - empty list -> -1
 *  - nowMs strictly before the first start time -> -1
 *  - nowMs after the last start time -> the last entry's original index (sticky last line)
 */
internal fun List<TimedLineIndex>.activeIndexAt(nowMs: Long): Int {
    if (isEmpty()) return -1
    if (nowMs < first().startTimeMs) return -1
    // Binary search for the last item whose startTimeMs <= nowMs.
    var lo = 0
    var hi = size - 1
    var ans = -1
    while (lo <= hi) {
        val mid = (lo + hi) ushr 1
        if (this[mid].startTimeMs <= nowMs) {
            ans = mid
            lo = mid + 1
        } else {
            hi = mid - 1
        }
    }
    return if (ans >= 0) this[ans].index else -1
}

/**
 * Builds a [Map] from each ORIGINAL line index to its closest synced translated `words`
 * within [thresholdMs]. Two-pointer over both sorted lists; on ties an earlier translated
 * line (smaller startTimeMs in the sorted list) wins for determinism.
 *
 * Lines with invalid `startTimeMs` on either side are skipped.
 */
private fun buildSyncedTranslatedWordsByLineIndex(
    originalLines: List<com.maxrave.domain.data.model.metadata.Line>,
    translatedLines: List<com.maxrave.domain.data.model.metadata.Line>,
    thresholdMs: Long = 1000L,
): Map<Int, String> {
    if (originalLines.isEmpty() || translatedLines.isEmpty()) return emptyMap()

    // Sort translated entries by start time. We keep the original list order as a
    // tie-breaker via stable sort: the FIRST translated line in the SORTED list wins
    // when the time delta is equal.
    val sortedTranslated =
        translatedLines
            .mapNotNull { line ->
                val ts = line.startTimeMs.toLongOrNull() ?: return@mapNotNull null
                ts to line.words
            }.sortedBy { it.first }

    if (sortedTranslated.isEmpty()) return emptyMap()

    // Original lines paired with their parsed timestamp + original index, sorted by time.
    data class OriginalEntry(val index: Int, val ts: Long)

    val sortedOriginal =
        originalLines
            .mapIndexedNotNull { index, line ->
                val ts = line.startTimeMs.toLongOrNull() ?: return@mapIndexedNotNull null
                OriginalEntry(index, ts)
            }.sortedBy { it.ts }

    if (sortedOriginal.isEmpty()) return emptyMap()

    val result = HashMap<Int, String>(sortedOriginal.size)
    var j = 0
    for (orig in sortedOriginal) {
        // Advance j so that sortedTranslated[j] is the first translated entry with ts >= orig.ts,
        // or the last entry if everything is smaller.
        while (j + 1 < sortedTranslated.size && sortedTranslated[j + 1].first <= orig.ts) {
            j++
        }
        // Candidate window: j and j+1 (the next one), pick whichever is closer.
        val candA = sortedTranslated[j]
        val diffA = abs(candA.first - orig.ts)
        var bestTs = candA.first
        var bestWords = candA.second
        var bestDiff = diffA
        if (j + 1 < sortedTranslated.size) {
            val candB = sortedTranslated[j + 1]
            val diffB = abs(candB.first - orig.ts)
            // Tie-break: prefer earlier (smaller startTimeMs) translated line.
            if (diffB < bestDiff) {
                bestTs = candB.first
                bestWords = candB.second
                bestDiff = diffB
            }
        }
        if (bestDiff < thresholdMs) {
            result[orig.index] = bestWords
            // Suppress unused warning while keeping the chosen ts visible for future tweaks.
            @Suppress("UNUSED_VARIABLE")
            val _bt = bestTs
        }
    }
    return result
}

// Only mask the card's scrolling text. Read scroll geometry during drawing so
// dragging and automatic lyric tracking use the same fade without recomposing.
private fun Modifier.lyricCardFade(state: LazyListState): Modifier =
    graphicsLayer {
        compositingStrategy = if (state.canScrollBackward || state.canScrollForward) {
            CompositingStrategy.Offscreen
        } else {
            CompositingStrategy.Auto
        }
    }
        .drawWithCache {
            val depth = 24.dp.toPx().coerceAtMost(size.height / 2f)
            val strip = Size(size.width, depth)
            val bottomStart = size.height - depth
            val top = Brush.verticalGradient(listOf(Color.Black, Color.Transparent), endY = depth)
            val bottom = Brush.verticalGradient(
                listOf(Color.Transparent, Color.Black),
                startY = bottomStart,
                endY = size.height,
            )
            onDrawWithContent {
                drawContent()
                if (depth <= 0f) return@onDrawWithContent
                val layout = state.layoutInfo
                val first = layout.visibleItemsInfo.firstOrNull() ?: return@onDrawWithContent
                val last = layout.visibleItemsInfo.last()
                if (state.canScrollBackward) {
                    val alpha = if (first.index == 0) {
                        ((layout.viewportStartOffset - first.offset) / depth).coerceIn(0f, 1f)
                    } else 1f
                    drawRect(top, size = strip, alpha = alpha, blendMode = BlendMode.DstOut)
                }
                if (state.canScrollForward) {
                    val alpha = if (last.index == layout.totalItemsCount - 1) {
                        ((last.offset + last.size - layout.viewportEndOffset) / depth).coerceIn(0f, 1f)
                    } else 1f
                    drawRect(bottom, Offset(0f, bottomStart), strip, alpha, blendMode = BlendMode.DstOut)
                }
            }
        }

@Composable
fun LyricsView(
    lyricsData: NowPlayingScreenData.LyricsData,
    timeLine: StateFlow<TimeLine>,
    onLineClick: (Float) -> Unit,
    modifier: Modifier = Modifier,
    backgroundColor: Color = Color(0xFF242424),
    // Optional trailing slot rendered as the LAST list item, so a caller's caption scrolls with
    // the lyrics instead of sitting anchored below them. Null by default: every existing caller
    // renders exactly as before.
    footerContent: (@Composable () -> Unit)? = null,
    dataStoreManager: DataStoreManager = koinInject(),
    romanizer: LyricsRomanizerRepository = koinInject(),
    fullscreen: Boolean = false,
    playing: Boolean = true,
) {
    val reducedMotion = fullscreen && isReducedMotionEnabled()
    val listState = rememberLazyListState()
    // Pause automatic tracking only during a manual scroll.
    val isDragging by listState.interactionSource.collectIsDraggedAsState()
    val current by timeLine.collectAsStateWithLifecycle()

    // The listener's audio-delay correction, applied HERE rather than to the lyric rows: the rows
    // are cached in Room and shared with the community lyrics database, so a local correction must
    // never be written into them. Reading it at this end also means a change lands on the next
    // frame instead of the next track.
    //
    // SUBTRACTED. Bluetooth buffers, so at player position P the ear is hearing P - offset; that
    // earlier moment is the one the sheet must light up for. Early in a track this can go negative,
    // which the `now <= 0L` guard below already reads as "no line yet" — correct, since in heard
    // time the song has not reached its first line.
    val lyricsOffsetMs by dataStoreManager.lyricsOffsetMs.collectAsStateWithLifecycle(0)

    val romanizationStored by dataStoreManager.romanizationLanguages.collectAsStateWithLifecycle("")
    val romanizationLanguages =
        remember(romanizationStored) { RomanizationLanguage.parse(romanizationStored) }

    // The lines this sheet actually renders: the sheet's own, plus a dots line inserted into every
    // long silence. Everything below counts indices against THIS list — the sung line, the blur
    // distance, the scroll target and the translation lookup — so the dots line is a line like any
    // other rather than something drawn on top of one.
    val displayLines =
        remember(lyricsData.lyrics.lines, lyricsData.lyrics.syncType) {
            buildDisplayLines(lyricsData.lyrics.lines, lyricsData.lyrics.syncType)
        }

    val timedLineIndexes =
        remember(displayLines) {
            val timed =
                displayLines.lines
                    .mapIndexedNotNull { index, line ->
                        line.startTimeMs.toLongOrNull()?.let { TimedLineIndex(index, it) }
                    }
            // An unsynced sheet still carries a startTimeMs on every line — the literal "0", on all
            // 307 unsynced rows of the author's own library. Those parse perfectly well, so this
            // list came out full of zeros and [activeIndexAt], asked for "the last line at or before
            // now", answered with the LAST LINE OF THE SONG from the first second onward. Every
            // other line then sat at a huge distance from it and blurred to maximum: the whole
            // sheet unreadable, with the one sharp line parked off the bottom of the screen.
            //
            // Tested on the timestamps rather than on syncType because it is the timestamps the
            // search actually reads: one distinct value cannot order anything, whatever the sheet
            // calls itself. With the list empty, currentLineIndex stays -1, and the renderer's
            // no-active-line branch dims every line uniformly and blurs none of them.
            if (timed.distinctBy { it.startTimeMs }.size <= 1) {
                emptyList()
            } else {
                timed.sortedBy { it.startTimeMs }
            }
        }

    val currentLineIndex by remember(timedLineIndexes) {
        derivedStateOf {
            val now = current.current - lyricsOffsetMs
            if (now <= 0L) -1 else timedLineIndexes.activeIndexAt(now)
        }
    }

    // Read off the SAME list the blur fix built, not off syncType: it is the timestamps that decide
    // whether a line can ever be "the sung one", and [timedLineIndexes] is already empty exactly
    // when they cannot order anything. Every line then renders as the current line — white, fully
    // opaque, unblurred — because a sheet with no sung line has no line to contrast one against.
    // Distinct from a SYNCED sheet's pre-roll, where currentLineIndex is also -1 but a sung line is
    // on its way and PRE_ROLL_LINE_ALPHA deliberately keeps the page dimmer than it.
    val allLinesCurrent = timedLineIndexes.isEmpty()

    val syncedTranslatedWordsByLineIndex =
        remember(
            displayLines,
            lyricsData.translatedLyrics?.first?.lines,
        ) {
            buildSyncedTranslatedWordsByLineIndex(
                originalLines = displayLines.lines,
                translatedLines = lyricsData.translatedLyrics?.first?.lines.orEmpty(),
                thresholdMs = 1000L,
            )
        }
    var reading by remember(displayLines) { mutableStateOf(false) }
    if (fullscreen) {
        LaunchedEffect(isDragging) {
            if (isDragging) {
                reading = true
            } else if (reading) {
                delay(2600)
                reading = false
            }
        }
    }
    LaunchedEffect(currentLineIndex, lyricsData.lyrics.syncType, reading) {
        if (reading) return@LaunchedEffect
        if (currentLineIndex > -1 &&
            (lyricsData.lyrics.syncType == "LINE_SYNCED" || lyricsData.lyrics.syncType == "RICH_SYNCED")
        ) {
            if (reducedMotion) {
                listState.scrollToItem(currentLineIndex)
            } else {
                listState.animateScrollAndCentralizeItem(currentLineIndex)
            }
        }
    }

    BoxWithConstraints(modifier = modifier) {
        val centered = fullscreen && !allLinesCurrent
        val headPadding = if (centered) maxHeight * 0.32f else if (fullscreen) 18.dp else 0.dp
        val tailPadding = when {
            centered -> maxHeight * 0.48f
            fullscreen -> 32.dp
            else -> 0.dp
        }
        val lyricSize = when {
            maxWidth >= 580.dp -> 40.sp
            maxWidth >= 400.dp -> 34.sp
            maxWidth >= 310.dp -> 30.sp
            else -> 26.sp
        }
        val accent = lerp(backgroundColor, Color.White, 0.58f)
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().then(if (fullscreen) Modifier else Modifier.lyricCardFade(listState)),
            contentPadding = PaddingValues(top = headPadding, bottom = tailPadding),
        ) {
            items(
                count = displayLines.lines.size,
                key = { index ->
                    val line = displayLines.lines.getOrNull(index)
                    "${line?.startTimeMs}_$index"
                },
            ) { index ->
                val line = displayLines.lines.getOrNull(index)
                // A dots line stands for silence, so it has nothing to translate or romanize. Worth
                // saying out loud for the translation: that map matches by TIME, and the silence
                // begins close enough to the line before it that it would otherwise pick up that
                // line's translation and print it under the dots.
                val isInterlude = index in displayLines.interludeIndices
                // Translated lyrics: synced -> precomputed map by line index, unsynced -> by index.
                val translatedWords =
                    when {
                        isInterlude -> null
                        lyricsData.lyrics.syncType == "LINE_SYNCED" || lyricsData.lyrics.syncType == "RICH_SYNCED" ->
                            syncedTranslatedWordsByLineIndex[index]
                        else ->
                            lyricsData.translatedLyrics
                                ?.first
                                ?.lines
                                ?.getOrNull(index)
                                ?.words
                    }

                line?.words?.let lyric@{ words ->
                    val distanceFromCurrent = if (currentLineIndex < 0) 0 else index - currentLineIndex

                    // Romanization is its OWN row, between the original and the translation, so the
                    // reader can follow the original script and still know how to pronounce it.
                    //
                    // Being a separate row is also what makes rich sync painless: the original
                    // keeps its <mm:ss.xx> markers untouched and goes on lighting up word by word,
                    // while this row is plain static text. It only has to have the markers STRIPPED
                    // before romanizing, or the timestamps themselves would be transliterated.
                    val romanizedWords =
                        if (isInterlude || romanizationLanguages.isEmpty()) {
                            null
                        } else {
                            remember(words, romanizationLanguages) {
                                val source =
                                    if (lyricsData.lyrics.syncType == "RICH_SYNCED") words.stripRichSyncTimestamps() else words
                                romanizer.romanize(source, romanizationLanguages)
                            }
                        }

                    if (fullscreen) {
                        val rich = lyricsData.lyrics.syncType == "RICH_SYNCED"
                        val parsed = remember(rich, line) {
                            if (rich) parseRichSyncWords(words, line.startTimeMs, line.endTimeMs) else null
                        }
                        val text = remember(parsed, words, rich) {
                            parsed?.words?.joinToString(" ") { it.text }
                                ?: if (rich) words.stripRichSyncTimestamps() else words
                        }
                        val start = line.startTimeMs.toLongOrNull()
                        val active = index == currentLineIndex
                        KineticLyricLine(
                            text = text,
                            timed = parsed,
                            startMs = start,
                            positionMs = if (active) current.current - lyricsOffsetMs else 0L,
                            current = active,
                            unsynced = allLinesCurrent,
                            distance = distanceFromCurrent,
                            playing = playing,
                            reading = reading,
                            reducedMotion = reducedMotion,
                            fontSize = lyricSize,
                            accent = accent,
                            romanized = romanizedWords,
                            translation = translatedWords,
                        ) {
                            val total = timeLine.value.total
                            if (start != null && total > 0L) {
                                reading = false
                                onLineClick((start.toFloat() * 100f / total).coerceIn(0f, 100f))
                            }
                        }
                        return@lyric
                    }

                    when {
                        // Rich sync: parse and use RichSyncLyricsLineItem
                        lyricsData.lyrics.syncType == "RICH_SYNCED" -> {
                            val parsedLine =
                                remember(words, line.startTimeMs, line.endTimeMs) {
                                    parseRichSyncWords(words, line.startTimeMs, line.endTimeMs)
                                }

                            if (parsedLine != null) {
                                RichSyncLyricsLineItem(
                                    parsedLine = parsedLine,
                                    translatedWords = translatedWords,
                                    romanizedWords = romanizedWords,
                                    currentTimeMs = if (index == currentLineIndex) current.current - lyricsOffsetMs else 0L,
                                    isCurrent = index == currentLineIndex,
                                    modifier = Modifier.clickable {
                                        onLineClick(line.startTimeMs.toFloat() * 100 / timeLine.value.total)
                                    },
                                )
                            } else {
                                // Fallback to regular line item if parsing fails
                                LyricsLineItem(
                                    originalWords = words,
                                    translatedWords = translatedWords,
                                    isBold = index <= currentLineIndex,
                                    isCurrent = index == currentLineIndex,
                                    romanizedWords = romanizedWords,
                                    modifier =
                                        Modifier
                                            .clickable {
                                                onLineClick(line.startTimeMs.toFloat() * 100 / timeLine.value.total)
                                            },
                                )
                            }
                        }

                        // Line sync or unsynced: use existing LyricsLineItem
                        else -> {
                            LyricsLineItem(
                                originalWords = words,
                                translatedWords = translatedWords,
                                romanizedWords = romanizedWords,
                                isBold = index <= currentLineIndex || lyricsData.lyrics.syncType != "LINE_SYNCED",
                                isCurrent = index == currentLineIndex || lyricsData.lyrics.syncType != "LINE_SYNCED",
                                modifier =
                                    Modifier
                                        .clickable(enabled = lyricsData.lyrics.syncType == "LINE_SYNCED") {
                                            onLineClick(line.startTimeMs.toFloat() * 100 / timeLine.value.total)
                                        },
                            )
                        }
                    }
                }
            }
            footerContent?.let { footer ->
                item {
                    footer()
                }
            }
        }
    }
}

@Composable
fun LyricsLineItem(
    originalWords: String,
    translatedWords: String?,
    isBold: Boolean,
    isCurrent: Boolean = false,
    // Between the original and the translation, never in place of either: the point is to read the
    // original script AND know how to say it. Null when romanization is off for this language.
    romanizedWords: String? = null,
    modifier: Modifier = Modifier,
) {
    // Both halves live INSIDE the Crossfade. They did not before: the large one was in here and the
    // small one sat outside behind a plain `if`, so the small one was removed the instant the state
    // flipped while the large one was still fading in — the line appeared to blink out and come
    // back. Overlapped, one fades down as the other fades up.
    //
    // What this does NOT fix, and cannot: the two halves are different FONT SIZES, so they wrap
    // differently, and a Crossfade composes both during the transition — the box takes the taller
    // of the two the moment the transition starts. Re-wrapping is a measurement, and a crossfade
    // only touches opacity.
    Crossfade(targetState = isBold) { bold ->
        Column(
            modifier = modifier,
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = originalWords,
                style = if (bold) typo().headlineLarge else typo().headlineMedium,
                color = if (bold && isCurrent) Color.White else DimOriginalColor,
            )
            if (romanizedWords != null) {
                Text(
                    text = romanizedWords,
                    style = typo().bodyMedium,
                    // Neither the original's white nor the translation's yellow: a reading is a
                    // third KIND of thing, and giving it the translation's colour would read as
                    // two translations stacked.
                    color = if (bold && isCurrent) DimRomanizedCurrentColor else DimRomanizedColor,
                )
            }
            if (translatedWords != null) {
                Text(
                    text = translatedWords,
                    style = typo().bodyMedium,
                    color = if (bold && isCurrent) Color.Yellow else DimTranslatedColor,
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

/**
 * The playback position, carried forward between the player's 100 ms position ticks so that it
 * advances once per FRAME instead of ten times a second.
 *
 * Rich sync needs this and a line-level sheet does not. Word timings routinely sit tens of
 * milliseconds apart — the parser's own doc example is `<00:16.62> Và <00:16.64> em`, a gap of 20 ms
 * — so several words can begin inside one tick. Picking the sung word straight off the tick jumps
 * over every one of them but the last, and a word that is jumped over goes from "not yet" to "past"
 * without ever being active: no wipe, and the travelling flare never touches it, because the flare
 * is off whenever a word is not active. That is the stutter this exists to remove.
 *
 * Returned as [State] rather than as a value on purpose. Reading it during composition would
 * recompose the caller, and every word in the line with it, sixty times a second; feeding a
 * `derivedStateOf` instead means the caller only recomposes when the sung word actually changes.
 *
 * Drift is bounded by [PLAYHEAD_TICK_MS]: while the ticks keep coming this never runs more than one
 * tick ahead, and when they stop — paused playback — it settles one tick ahead and stays there.
 */
@Composable
internal fun rememberSmoothPlayhead(
    rawMs: Long,
    enabled: Boolean,
): State<Long> {
    val playhead = remember { mutableLongStateOf(rawMs) }
    LaunchedEffect(rawMs, enabled) {
        if (!enabled) {
            playhead.longValue = rawMs
            return@LaunchedEffect
        }
        // Keyed on rawMs, so the next real tick cancels this loop and restarts it from the truth —
        // the interpolation can accumulate error for at most one tick before being corrected.
        playhead.longValue = rawMs
        var baseNanos = -1L
        while (playhead.longValue - rawMs < PLAYHEAD_TICK_MS) {
            withFrameNanos { frameNanos ->
                if (baseNanos < 0L) baseNanos = frameNanos
                val elapsedMs = (frameNanos - baseNanos) / 1_000_000L
                playhead.longValue = rawMs + elapsedMs.coerceIn(0L, PLAYHEAD_TICK_MS)
            }
        }
    }
    return playhead
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RichSyncLyricsLineItem(
    parsedLine: ParsedRichSyncLine,
    translatedWords: String?,
    // Static text under a line that lights up word by word. Keeping it out of the FlowRow above is
    // deliberate: the wipe is driven by per-word timings this row does not have and must not fake.
    romanizedWords: String? = null,
    currentTimeMs: Long,
    isCurrent: Boolean,
    customFontSize: TextUnit? = null,
    customPadding: Dp = 12.dp,
    modifier: Modifier = Modifier,
) {
    val playhead = rememberSmoothPlayhead(currentTimeMs, enabled = isCurrent)

    // Remembered on the LINE rather than on the clock. The previous `remember(currentTimeMs, …)`
    // rebuilt this derived state on every tick, which gave away the one thing derivedStateOf is
    // for: it notifies only when the RESULT changes. Keyed this way, the playhead can move sixty
    // times a second inside it while this composable recomposes only when the sung word changes.
    val currentWordIndex by remember(parsedLine.words, isCurrent) {
        derivedStateOf {
            if (!isCurrent) return@derivedStateOf -1
            parsedLine.words.indexOfLast { it.startTimeMs <= playhead.value }
        }
    }

    Column(
        modifier = modifier,
    ) {
        Spacer(modifier = Modifier.height(customPadding))

        // Original lyrics with rich sync highlighting - using FlowRow for word wrapping
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            parsedLine.words.forEachIndexed { index, wordTiming ->
                // Calculate word end time (start time of next word or line end time)
                // If last word and lineEndTimeMs is invalid (Long.MAX_VALUE), estimate based on previous word duration
                val wordEndTimeMs =
                    if (index < parsedLine.words.size - 1) {
                        parsedLine.words[index + 1].startTimeMs
                    } else if (parsedLine.lineEndTimeMs == Long.MAX_VALUE || parsedLine.lineEndTimeMs <= wordTiming.startTimeMs) {
                        // Estimate: use previous word duration or default 500ms
                        if (index > 0 && parsedLine.words[index - 1].startTimeMs < wordTiming.startTimeMs) {
                            val prevWordDuration = wordTiming.startTimeMs - parsedLine.words[index - 1].startTimeMs
                            wordTiming.startTimeMs + prevWordDuration
                        } else {
                            wordTiming.startTimeMs + 500L // Default 500ms if no reference
                        }
                    } else {
                        parsedLine.lineEndTimeMs
                    }
                AnimatedWord(
                    word = wordTiming.text,
                    wordStartTimeMs = wordTiming.startTimeMs,
                    wordEndTimeMs = wordEndTimeMs,
                    currentTimeMs = currentTimeMs,
                    playheadMs = playhead,
                    isActive = isCurrent && index == currentWordIndex,
                    isPast = isCurrent && index < currentWordIndex,
                    isCurrent = isCurrent,
                    customFontSize = customFontSize,
                )
            }
        }

        if (romanizedWords != null) {
            Text(
                text = romanizedWords,
                style = typo().bodyMedium,
                color = if (isCurrent) DimRomanizedCurrentColor else DimRomanizedColor,
            )
        }

        // Translated lyrics (line-level, no word sync)
        if (translatedWords != null) {
            Text(
                text = translatedWords,
                style = typo().bodyMedium,
                color = if (isCurrent) Color.Yellow else DimTranslatedColor,
            )
        }

        Spacer(modifier = Modifier.height(customPadding))
    }
}

@Composable
private fun AnimatedWord(
    word: String,
    wordStartTimeMs: Long,
    wordEndTimeMs: Long,
    currentTimeMs: Long,
    // The frame-interpolated playhead, taken as State and read ONLY inside the effect below. Taking
    // it as a plain Long would recompose every word in the line on every frame; a State read from a
    // suspend body is not a composition read at all.
    playheadMs: State<Long>,
    isActive: Boolean,
    isPast: Boolean,
    isCurrent: Boolean,
    customFontSize: TextUnit? = null,
) {
    val style =
        typo().headlineLarge.copy(
            fontSize = customFontSize ?: typo().headlineLarge.fontSize,
        )

    if (!isCurrent) {
        Text(text = word, style = style, color = DimOriginalColor)
        return
    }

    // Wall-clock wipe driven by an Animatable.
    // - Future word (not active, not past): progress stays at 0.
    // - Active word: snap to current % then animateTo(1f) over the remaining duration of the
    //   word, in real wall-clock time. Independent of timeline emit rate, so wipe is smooth.
    // - Past word: snap to 1f.

    // The gap to the next word, and nothing else. Both the floor that used to sit here (100 ms) and
    // the one on the wipe below (150 ms) made a short word's animation outlive the word, so by the
    // time it finished the next two or three had started their own and the line looked like the
    // words were chasing each other. A syllable sung in 40 ms gets a 40 ms wipe; only the divide
    // needs protecting.
    val wordDurationMs = (wordEndTimeMs - wordStartTimeMs).coerceAtLeast(1L)
    val anim =
        remember(wordStartTimeMs, wordEndTimeMs) {
            val initial =
                ((currentTimeMs - wordStartTimeMs).toFloat() / wordDurationMs.toFloat())
                    .coerceIn(0f, 1f)
            androidx.compose.animation.core.Animatable(initial)
        }

    LaunchedEffect(wordStartTimeMs, wordEndTimeMs, isActive, isPast) {
        when {
            // Nothing to carry over any more: the wipe now runs for exactly the word's own span,
            // so it reaches 1f on the same frame this flips. Only a word shorter than one frame
            // arrives unfinished, and that one has no time to animate in anyway.
            isPast -> anim.snapTo(1f)
            isActive -> {
                // From the interpolated playhead, not from the last tick. isActive now flips within
                // a frame of the word's real start, so a tick-aged `now` would snap the wipe behind
                // where it belongs and then stretch it past the end of the word.
                val now = playheadMs.value
                val current =
                    ((now - wordStartTimeMs).toFloat() / wordDurationMs.toFloat())
                        .coerceIn(0f, 1f)
                anim.snapTo(current)
                // Exactly what is left of this word, so it finishes as the next one starts and no
                // two wipes are ever in flight at once.
                val remainingMs = (wordEndTimeMs - now).coerceAtLeast(0L).toInt().coerceAtLeast(1)
                anim.animateTo(1f, tween(remainingMs, easing = LinearEasing))
            }
            // Future word (not active, not past): keep current value.
            // Don't snap to 0 — playback position can jitter backwards by a few ms,
            // briefly flipping isActive false. Snapping would jerk the wipe back.
        }
    }

    val progress = anim.value

    // The word's position, resolved by STATE rather than read raw. The Animatable is what carries
    // the 100ms timeline ticks at frame rate — it snaps to the real position and then animates to
    // the end of the word in wall-clock time, so the wipe keeps moving between ticks instead of
    // stepping ten times a second.
    //
    // But it is only ever snapped on the isActive and isPast branches. A word that has not started
    // holds whatever it was constructed with, which is why reading it directly lit the first letter
    // of every upcoming word. Deciding 0 / anim / 1 from the state fixes that without giving up the
    // interpolation.
    val wordProgress =
        when {
            isPast -> 1f
            isActive -> progress
            else -> 0f
        }

    Row {
        val length = word.length.coerceAtLeast(1).toFloat()
        word.forEachIndexed { index, character ->
            val characterProgress = (wordProgress * length - index).coerceIn(0f, 1f)
            Text(
                text = character.toString(),
                style = style,
                color = lerp(DimRichPendingColor, Color.White, characterProgress),
            )
        }
    }
}

/**
 * Android's host for [FullscreenLyricsContent]: the page as a full-height bottom sheet. Desktop
 * hosts the same content in a full-window Popup instead (NowPlayingScreenContent).
 */
@ExperimentalMaterial3Api
@ExperimentalFoundationApi
@Composable
fun FullscreenLyricsSheet(
    sharedViewModel: SharedViewModel,
    navController: NavController,
    color: Color = Color(0xFF242424),
    state: NowPlayingContentState,
    actions: NowPlayingContentActions,
    onDismiss: () -> Unit,
) {
    val sheetState =
        rememberModalBottomSheetState(
            skipPartiallyExpanded = true,
        )
    val coroutineScope = rememberCoroutineScope()
    // ModalBottomSheet caps its width at 640dp by default, which would squeeze the two-column
    // landscape layout into a centred strip on a phone turned sideways. Portrait keeps the default.
    val screenInfo = getScreenSizeInfo()
    val isLandscape = screenInfo.wDP > screenInfo.hDP

    ModalBottomSheet(
        onDismissRequest = {
            onDismiss()
        },
        containerColor = Color.Black,
        contentColor = Color.Transparent,
        dragHandle = {},
        scrimColor = ExpressiveSheetTokens.ScrimColor,
        sheetMaxWidth = if (isLandscape) Dp.Unspecified else ExpressiveSheetTokens.MaxWidth,
        sheetState = sheetState,
        modifier =
            Modifier
                .fillMaxHeight(),
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        shape = RectangleShape,
    ) {
        FullscreenLyricsContent(
            sharedViewModel = sharedViewModel,
            navController = navController,
            color = color,
            state = state,
            actions = actions,
            // A dismiss the page asks for itself slides the sheet away before it leaves
            // composition, instead of cutting it off mid-screen.
            onDismiss = {
                coroutineScope.launch {
                    sheetState.hide()
                    onDismiss()
                }
            },
        )
    }
}
