package com.maxrave.simpmusic.ui.screen.other

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.maxrave.simpmusic.ui.component.expressive.ShapeIconContainer
import com.maxrave.simpmusic.ui.component.expressive.ShapeTables
import com.maxrave.simpmusic.ui.icon.ArrowOutward
import com.maxrave.simpmusic.ui.icon.Delete
import com.maxrave.simpmusic.ui.icon.History
import com.maxrave.simpmusic.ui.icon.Search
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.theme.typo
import org.jetbrains.compose.resources.stringResource
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.cancel
import simpmusic.composeapp.generated.resources.clear
import simpmusic.composeapp.generated.resources.clear_recent_queries_message
import simpmusic.composeapp.generated.resources.clear_search_history
import simpmusic.composeapp.generated.resources.edit_search_query
import simpmusic.composeapp.generated.resources.recent_queries

@Composable
internal fun SearchSection(
    title: String,
    icon: ImageVector,
    count: Int? = null,
    action: @Composable () -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ShapeIconContainer(
            icon = icon,
            shape = if (icon == SimpIcons.History) ShapeTables.CookieShape else ShapeTables.FlowerShape,
            containerColor = colors.primaryContainer,
            contentColor = colors.onPrimaryContainer,
            size = 42.dp,
            iconSize = 22.dp,
        )
        Text(
            title,
            modifier = Modifier.weight(1f).semantics { heading() },
            style = typo().titleLarge,
            fontWeight = FontWeight.Bold,
            color = colors.onSurface,
        )
        if (count != null) {
            Text(
                count.toString(),
                Modifier.background(colors.secondaryContainer, RoundedCornerShape(20.dp)).padding(12.dp, 5.dp),
                color = colors.onSecondaryContainer,
                style = typo().labelLarge,
            )
        }
        action()
    }
}

@Composable
internal fun RecentSearchHeader(count: Int, onClear: () -> Unit) {
    var confirm by rememberSaveable { mutableStateOf(false) }
    val title = stringResource(Res.string.clear_search_history)
    SearchSection(stringResource(Res.string.recent_queries), SimpIcons.History, count) {
        FilledTonalIconButton(onClick = { confirm = true }) {
            Icon(SimpIcons.Delete, title)
        }
    }
    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            icon = { Icon(SimpIcons.History, null) },
            title = { Text(title) },
            text = { Text(stringResource(Res.string.clear_recent_queries_message)) },
            dismissButton = {
                TextButton(onClick = { confirm = false }) { Text(stringResource(Res.string.cancel)) }
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirm = false
                        onClear()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                ) { Text(stringResource(Res.string.clear)) }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun searchRowShape(first: Boolean, last: Boolean, pressed: Boolean): RoundedCornerShape {
    val corner by animateDpAsState(
        if (pressed) 25.dp else 6.dp,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "Search row corners",
    )
    val top = if (first) 25.dp else corner.coerceAtLeast(0.dp)
    val bottom = if (last) 25.dp else corner.coerceAtLeast(0.dp)
    return RoundedCornerShape(top, top, bottom, bottom)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SearchQueryRow(
    query: String,
    index: Int,
    count: Int,
    recent: Boolean,
    onSubmit: (String) -> Unit,
    onEdit: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val colors = MaterialTheme.colorScheme
    val scale by animateFloatAsState(
        if (pressed) 0.975f else 1f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "Query press",
    )
    val fill by animateColorAsState(
        if (pressed) colors.surfaceContainerHighest else colors.surfaceContainer,
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "Query surface",
    )
    Row(
        modifier.fillMaxWidth()
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(searchRowShape(index == 0, index == count - 1, pressed))
            .background(fill)
            .clickable(interactionSource = source, indication = ripple(), role = Role.Button) { onSubmit(query) }
            .padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(if (recent) SimpIcons.History else SimpIcons.Search, null, Modifier.size(22.dp), tint = colors.onSurfaceVariant)
        Text(
            query,
            modifier = Modifier.weight(1f),
            style = typo().bodyLarge,
            color = colors.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        IconButton(onClick = { onEdit(query) }, modifier = Modifier.size(48.dp)) {
            Icon(SimpIcons.ArrowOutward, stringResource(Res.string.edit_search_query, query), tint = colors.primary)
        }
    }
}
