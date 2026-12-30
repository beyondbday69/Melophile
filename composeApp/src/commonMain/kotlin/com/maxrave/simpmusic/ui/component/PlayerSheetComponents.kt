package com.maxrave.simpmusic.ui.component

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.maxrave.simpmusic.ui.component.expressive.ShapeIconContainer
import com.maxrave.simpmusic.ui.component.expressive.ShapeTables
import com.maxrave.simpmusic.ui.icon.*
import com.maxrave.simpmusic.viewModel.NowPlayingScreenData
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import simpmusic.composeapp.generated.resources.*

@Composable
internal fun PlayerSheetHeader(
    title: String,
    icon: ImageVector,
    close: () -> Unit,
    count: Int? = null,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().padding(start = 16.dp, end = 12.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        ShapeIconContainer(
            icon = icon,
            shape = ShapeTables.CookieShape,
            containerColor = colors.primaryContainer,
            contentColor = colors.onPrimaryContainer,
            iconSize = 22.dp,
        )
        Text(title, Modifier.weight(1f), colors.onSurface, style = MaterialTheme.typography.titleLarge,
            maxLines = 2, overflow = TextOverflow.Ellipsis)
        if (count != null) {
            Text(
                count.toString(),
                Modifier.background(colors.secondaryContainer, RoundedCornerShape(16.dp)).padding(12.dp, 5.dp),
                colors.onSecondaryContainer,
                style = MaterialTheme.typography.labelLarge,
            )
        }
        FilledTonalIconButton(onClick = close) {
            Icon(SimpIcons.KeyboardArrowDown, stringResource(Res.string.artist_back))
        }
    }
}

@Composable
internal fun PlayerTrackCard(
    data: NowPlayingScreenData,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    trailing: @Composable () -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier.fillMaxWidth().padding(if (compact) 8.dp else 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Crossfade(data.thumbnailURL, label = "Sheet cover") { url ->
            AsyncImage(
                model = url,
                placeholder = rememberHolderPainter(),
                error = rememberHolderPainter(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(if (compact) 56.dp else 76.dp).clip(RoundedCornerShape(16.dp)),
            )
        }
        Column(Modifier.weight(1f)) {
            Text(data.nowPlayingTitle, color = colors.onPrimaryContainer, style = MaterialTheme.typography.titleMedium,
                maxLines = if (compact) 1 else Int.MAX_VALUE, overflow = TextOverflow.Ellipsis)
            Text(data.artistName, color = colors.onPrimaryContainer, style = MaterialTheme.typography.bodyMedium,
                maxLines = if (compact) 1 else Int.MAX_VALUE, overflow = TextOverflow.Ellipsis)
        }
        trailing()
    }
}

@Composable
internal fun SongDetails(vararg fields: Pair<StringResource, String?>) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().background(colors.surfaceContainerHigh, RoundedCornerShape(22.dp)).padding(16.dp, 4.dp)) {
        fields.forEachIndexed { index, (label, value) ->
            if (index > 0) HorizontalDivider(color = colors.outlineVariant)
            Row(Modifier.fillMaxWidth().padding(vertical = 11.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(label), Modifier.weight(0.4f), colors.onSurfaceVariant, style = MaterialTheme.typography.labelLarge)
                Text(value ?: stringResource(Res.string.unknown), Modifier.weight(0.6f), colors.onSurface,
                    textAlign = TextAlign.End, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
internal fun PlaylistSourceSelector(youtube: Boolean, select: (Boolean) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().selectableGroup().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        listOf(false, true).forEach { remote ->
            val selected = youtube == remote
            val fill by animateColorAsState(if (selected) colors.primary else colors.surfaceContainerHigh)
            val ink by animateColorAsState(if (selected) colors.onPrimary else colors.onSurface)
            val radius by androidx.compose.animation.core.animateDpAsState(if (selected) 24.dp else 8.dp)
            val left = if (remote) radius else 24.dp
            val right = if (remote) 24.dp else radius
            Box(
                Modifier.weight(1f).heightIn(min = 48.dp).fillMaxHeight()
                    .clip(RoundedCornerShape(left, right, right, left)).background(fill)
                    .selectable(selected, role = Role.Tab, onClick = { select(remote) }).padding(10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(stringResource(if (remote) Res.string.your_youtube_playlists else Res.string.your_playlists),
                    color = ink, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
internal fun PlaylistDestination(title: String, added: Boolean, count: Int? = null, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
            .background(if (added) colors.secondaryContainer else colors.surfaceContainer)
            .clickable(enabled = !added, onClick = onClick).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(if (added) SimpIcons.Done else SimpIcons.PlaylistAdd, null,
            tint = if (added) colors.onSecondaryContainer else colors.primary)
        Column(Modifier.weight(1f)) {
            Text(title, color = if (added) colors.onSecondaryContainer else colors.onSurface,
                style = MaterialTheme.typography.titleMedium)
            if (count != null) {
                Text("$count " + stringResource(Res.string.songs),
                    color = if (added) colors.onSecondaryContainer else colors.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
