package com.maxrave.simpmusic.ui.screen.home

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.kmpalette.rememberPaletteState
import com.maxrave.domain.data.entities.AlbumEntity
import com.maxrave.domain.data.entities.PlaylistEntity
import com.maxrave.domain.data.model.home.Content
import com.maxrave.domain.data.model.home.HomeItem
import com.maxrave.domain.data.model.mood.MoodSection
import com.maxrave.domain.data.type.RecentlyType
import com.maxrave.domain.utils.isRadioPlaylistId
import com.maxrave.domain.utils.toSongEntity
import com.maxrave.domain.utils.toTrack
import com.maxrave.simpmusic.expect.ui.toImageBitmap
import com.maxrave.simpmusic.extension.getColorFromPalette
import com.maxrave.simpmusic.ui.component.MoodCategoryCard
import com.maxrave.simpmusic.ui.component.NowPlayingBottomSheet
import com.maxrave.simpmusic.ui.component.expressive.ExpressiveCarousel
import com.maxrave.simpmusic.ui.component.expressive.ExpressiveCarouselItem
import com.maxrave.simpmusic.ui.component.expressive.expressiveSpring
import com.maxrave.simpmusic.ui.component.expressive.rememberPlaylistBackgroundColor
import com.maxrave.simpmusic.ui.component.playRadio
import com.maxrave.simpmusic.ui.component.rememberHolderPainter
import com.maxrave.simpmusic.ui.navigation.destination.home.MoodDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.AlbumDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.PlaylistDestination
import com.maxrave.simpmusic.ui.theme.typo
import com.maxrave.simpmusic.viewModel.HomeViewModel
import com.maxrave.simpmusic.viewModel.SharedViewModel
import com.maxrave.simpmusic.viewModel.UIEvent
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.home_made_for_you
import simpmusic.composeapp.generated.resources.home_quick_access

internal data class HomeShortcut(val id: String, val title: String, val cover: String?, val album: Boolean)

internal fun homeShortcuts(recent: List<RecentlyType>, shelves: List<HomeItem>): List<HomeShortcut> {
    val library = recent.asReversed().asSequence().mapNotNull {
        when (it) {
            is AlbumEntity -> HomeShortcut(it.browseId, it.title, it.thumbnails, true)
            is PlaylistEntity -> HomeShortcut(it.id, it.title, it.thumbnails, false)
            else -> null
        }
    }
    val fallback = shelves.asSequence().flatMap { it.contents.asSequence() }.filterNotNull().mapNotNull {
        if (!it.videoId.isNullOrBlank()) return@mapNotNull null
        val playlist = it.playlistId?.takeIf(String::isNotBlank)
        val id = playlist ?: it.browseId?.takeIf { id -> id.startsWith("MPRE") } ?: return@mapNotNull null
        HomeShortcut(id, it.title, it.thumbnails.lastOrNull()?.url, playlist == null)
    }
    return (library + fallback)
        .filter { it.title.isNotBlank() && it.id.isNotBlank() && !it.id.startsWith("UC") && !it.id.isRadioPlaylistId() }
        .distinctBy { it.id.removePrefix("VL") }
        .take(6).toList()
}

@Composable
internal fun HomeSectionTitle(title: String, modifier: Modifier = Modifier) {
    Text(
        text = title,
        style = typo().titleLarge.copy(fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.45).sp),
        color = MaterialTheme.colorScheme.onSurface,
        modifier = modifier,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
internal fun HomeShortcuts(shortcuts: List<HomeShortcut>, navController: NavController) {
    if (shortcuts.isEmpty()) return
    Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        HomeSectionTitle(stringResource(Res.string.home_quick_access))
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val columns = when {
                maxWidth >= 1000.dp -> 6
                maxWidth >= 600.dp -> 3
                else -> 2
            }
            val rows = shortcuts.chunked(columns)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                rows.forEachIndexed { index, row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { item ->
                            key(item.id, item.cover) {
                                ShortcutTile(item, index == 0, index == rows.lastIndex, Modifier.weight(1f)) {
                                    if (item.album) navController.navigate(AlbumDestination(item.id))
                                    else navController.navigate(PlaylistDestination(item.id))
                                }
                            }
                        }
                        repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShortcutTile(item: HomeShortcut, first: Boolean, last: Boolean, modifier: Modifier, open: () -> Unit) {
    val palette = rememberPaletteState()
    val scope = rememberCoroutineScope()
    val colors = MaterialTheme.colorScheme
    val accent = remember(palette.palette) { palette.palette.getColorFromPalette() }
    val background = rememberPlaylistBackgroundColor(if (accent == Color.Black) colors.primary else accent)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.96f else 1f, expressiveSpring(), label = "Shortcut press")
    val top = if (first) 22.dp else 7.dp
    val bottom = if (last) 22.dp else 7.dp
    Row(
        modifier = modifier.graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(RoundedCornerShape(top, top, bottom, bottom))
            .background(background)
            .clickable(interactionSource = interaction, indication = ripple(), role = Role.Button, onClick = open)
            .heightIn(min = 60.dp).padding(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model = item.cover,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            placeholder = rememberHolderPainter(),
            error = rememberHolderPainter(),
            onSuccess = { result -> scope.launch { palette.generate(result.result.image.toImageBitmap()) } },
            modifier = Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)),
        )
        Text(
            item.title,
            style = typo().titleSmall.copy(fontWeight = FontWeight.Bold),
            color = colors.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(start = 9.dp, end = 4.dp),
        )
    }
}

@Composable
internal fun FeaturedTracks(
    tracks: List<Content>,
    viewModel: HomeViewModel,
    player: SharedViewModel,
    navController: NavController,
) {
    if (tracks.isEmpty()) return
    val items = remember(tracks) {
        tracks.map { track ->
            ExpressiveCarouselItem(
                id = requireNotNull(track.videoId),
                title = track.title,
                subtitle = track.artists.orEmpty().joinToString(", ") { it.name },
                imageUrl = track.thumbnails.lastOrNull()?.url,
                rawData = track,
            )
        }
    }
    var selected by rememberSaveable { mutableIntStateOf(0) }
    var menu by remember { mutableStateOf<Content?>(null) }
    val current by viewModel.nowPlayingVideoId.collectAsStateWithLifecycle()
    val controls by player.controllerState.collectAsStateWithLifecycle()
    val play: (ExpressiveCarouselItem) -> Unit = { item ->
        if (current == item.id) player.onUIEvent(UIEvent.PlayPause)
        else (item.rawData as Content).playRadio(viewModel)
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        HomeSectionTitle(stringResource(Res.string.home_made_for_you), Modifier.padding(horizontal = 16.dp))
        ExpressiveCarousel(
            items = items,
            activeHeroIndex = selected.coerceIn(0, items.lastIndex),
            isPlaying = controls.isPlaying,
            playingItemId = current,
            onHeroIndexChange = { selected = it },
            onItemClick = play,
            onPlayPauseClick = play,
            onItemLongClick = { menu = it.rawData as Content },
        )
    }
    menu?.let {
        NowPlayingBottomSheet(onDismiss = { menu = null }, song = it.toTrack().toSongEntity(), navController = navController)
    }
}

@Composable
internal fun HomeMoods(section: MoodSection, navController: NavController, viewModel: HomeViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        HomeSectionTitle(section.title, Modifier.padding(horizontal = 16.dp))
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(section.items.distinctBy { it.params }, key = { it.params }) { mood ->
                val cover by viewModel.moodCover(mood.params).collectAsStateWithLifecycle()
                MoodCategoryCard(mood.title, artworkUrl = cover, modifier = Modifier.width(182.dp)) {
                    navController.navigate(MoodDestination(mood.params))
                }
            }
        }
    }
}
