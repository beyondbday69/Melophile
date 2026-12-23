package com.maxrave.simpmusic.ui.component.expressive

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import com.maxrave.simpmusic.ui.icon.ArrowBack
import com.maxrave.simpmusic.ui.icon.Close
import com.maxrave.simpmusic.ui.icon.Search
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.theme.typo
import kotlin.math.roundToInt

/**
 * Back button plus a search bar that grows out of the header's search button.
 *
 * [progress] is 0 when the bar sits exactly on that button and 1 when it is fully open. It is only
 * read during layout and draw, so the morph does not recompose on every frame. The offsets assume
 * the header's button group: 46.dp buttons, 4.dp apart, with one button (More) after Search.
 */
@Composable
internal fun PlaylistSearchBar(
    query: String,
    placeholder: String,
    progress: () -> Float,
    focusRequester: FocusRequester,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    searching: Boolean = false,
) {
    val font = searchFontFamily()
    val container = MaterialTheme.colorScheme.surfaceContainerHigh
    val onContainer = MaterialTheme.colorScheme.onSurface
    val muted = MaterialTheme.colorScheme.onSurfaceVariant

    Box(modifier = modifier.fillMaxWidth().height(46.dp)) {
        Box(
            modifier =
                Modifier
                    .size(46.dp)
                    .graphicsLayer {
                        val join = ((progress() - 0.5f) / 0.5f).coerceIn(0f, 1f)
                        val inner = lerp(20.dp, 8.dp, join)
                        shape =
                            RoundedCornerShape(
                                topStart = 20.dp,
                                bottomStart = 20.dp,
                                topEnd = inner,
                                bottomEnd = inner,
                            )
                        clip = true
                    }.background(container)
                    .clickable(onClickLabel = "Back", onClick = onBack),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = SimpIcons.ArrowBack,
                contentDescription = "Back",
                tint = onContainer,
                modifier = Modifier.size(22.dp),
            )
        }

        Row(
            modifier =
                Modifier
                    .layout { measurable, constraints ->
                        val p = progress().coerceIn(0f, 1f)
                        val full = constraints.maxWidth
                        val start = lerp((full - 96.dp.roundToPx()).toFloat(), 50.dp.toPx(), p)
                        val end = lerp((full - 50.dp.roundToPx()).toFloat(), full.toFloat(), p)
                        val placeable =
                            measurable.measure(
                                Constraints.fixed((end - start).roundToInt(), constraints.maxHeight),
                            )
                        layout(full, constraints.maxHeight) {
                            placeable.placeRelative(start.roundToInt(), 0)
                        }
                    }.graphicsLayer {
                        val outer = lerp(8.dp, 20.dp, progress().coerceIn(0f, 1f))
                        shape =
                            RoundedCornerShape(
                                topStart = 8.dp,
                                bottomStart = 8.dp,
                                topEnd = outer,
                                bottomEnd = outer,
                            )
                        clip = true
                    }.background(container),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Spacer(Modifier.width(12.dp))
            SearchingGlass(
                searching = searching,
                idleColor = muted,
                activeColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.width(10.dp))
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = typo().jakarta().bodyMedium.copy(color = onContainer, fontFamily = font),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearch() }),
                modifier =
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .focusRequester(focusRequester)
                        .graphicsLayer { alpha = ((progress() - 0.35f) / 0.6f).coerceIn(0f, 1f) },
                decorationBox = { field ->
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.CenterStart) {
                        if (query.isEmpty()) {
                            Text(
                                text = placeholder,
                                style = typo().jakarta().bodyMedium.copy(fontFamily = font),
                                color = muted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        field()
                    }
                },
            )
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = SimpIcons.Close,
                        contentDescription = "Clear search",
                        tint = muted,
                        modifier = Modifier.size(20.dp),
                    )
                }
            } else {
                Spacer(Modifier.width(12.dp))
            }
        }
    }
}

private fun lerp(
    start: Float,
    stop: Float,
    fraction: Float,
): Float = start + (stop - start) * fraction
