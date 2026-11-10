package com.maxrave.simpmusic.ui.navigation

import androidx.navigation.NavController
import com.eygraber.uri.Uri
import com.maxrave.domain.data.model.intent.GenericIntent
import com.maxrave.logger.Logger
import com.maxrave.simpmusic.ui.navigation.destination.home.NotificationDestination
import com.maxrave.simpmusic.ui.navigation.destination.library.LibraryDestination
import com.maxrave.simpmusic.ui.navigation.destination.library.LibraryDynamicPlaylistDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.AlbumDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.ArtistDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.PlaylistDestination
import com.maxrave.simpmusic.viewModel.SharedViewModel
import org.jetbrains.compose.resources.getString
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.this_link_is_not_supported

object DeepLinkHandler {
    suspend fun handle(
        intent: GenericIntent,
        navController: NavController,
        viewModel: SharedViewModel,
    ) {
        val data = intent.data ?: return
        Logger.d("MainActivity", "onCreate: $data")

        if (data == Uri.parse("simpmusic://notification")) {
            viewModel.setIntent(null)
            navController.navigate(NotificationDestination)
            return
        }

        if (data.scheme == "wordbyword" && data.host == "lastfm-auth") {
            val token = data.getQueryParameter("token")
            Logger.d("MainActivity", "Last.fm callback, token present: ${!token.isNullOrEmpty()}")
            viewModel.setIntent(null)
            token?.let { viewModel.completeLastfmLogin(it) }
            return
        }

        if (data.host == "simpmusic.org" || data.scheme == "simpmusic") {
            val segments = data.pathSegments
            val appPath =
                if (data.scheme == "simpmusic") {
                    data.host
                } else {
                    segments.getOrNull(1)
                }
            Logger.d("MainActivity", "simpmusic.org deep link, appPath: $appPath")
            viewModel.setIntent(null)
            when (appPath) {
                "watch" -> {
                    data.getQueryParameter("v")?.let { videoId ->
                        viewModel.loadSharedMediaItem(videoId)
                    }
                }

                "playlist" -> {
                    data.getQueryParameter("list")?.let { playlistId ->
                        if (playlistId.startsWith("OLAK5uy_")) {
                            navController.navigate(AlbumDestination(browseId = playlistId))
                        } else if (playlistId.startsWith("VL")) {
                            navController.navigate(PlaylistDestination(playlistId = playlistId))
                        } else {
                            navController.navigate(PlaylistDestination(playlistId = "VL$playlistId"))
                        }
                    }
                }

                "channel", "c" -> {
                    val artistId =
                        if (data.scheme == "simpmusic") {
                            segments.firstOrNull()
                        } else {
                            segments.getOrNull(2)
                        }
                    artistId?.let {
                        if (it.startsWith("UC")) {
                            navController.navigate(ArtistDestination(channelId = it))
                        } else {
                            viewModel.makeToast(getString(Res.string.this_link_is_not_supported))
                        }
                    }
                }

                "album" -> {
                    data.getQueryParameter("id")?.let { albumId ->
                        navController.navigate(AlbumDestination(browseId = albumId))
                    }
                }

                "library" -> {
                    val type = data.getQueryParameter("type")
                    if (type.isNullOrBlank()) {
                        navController.navigate(LibraryDestination)
                    } else {
                        navController.navigate(LibraryDynamicPlaylistDestination(type = type))
                    }
                }

                else -> {
                    viewModel.makeToast(getString(Res.string.this_link_is_not_supported))
                }
            }
        } else {
            Logger.d("MainActivity", "onCreate: $data")
            when (val path = data.pathSegments.firstOrNull()) {
                "playlist" -> {
                    data.getQueryParameter("list")?.let { playlistId ->
                        viewModel.setIntent(null)
                        if (playlistId.startsWith("OLAK5uy_")) {
                            navController.navigate(AlbumDestination(browseId = playlistId))
                        } else if (playlistId.startsWith("VL")) {
                            navController.navigate(PlaylistDestination(playlistId = playlistId))
                        } else {
                            navController.navigate(PlaylistDestination(playlistId = "VL$playlistId"))
                        }
                    }
                }

                "channel", "c" -> {
                    data.lastPathSegment?.let { artistId ->
                        if (artistId.startsWith("UC")) {
                            viewModel.setIntent(null)
                            navController.navigate(ArtistDestination(channelId = artistId))
                        } else {
                            viewModel.makeToast(getString(Res.string.this_link_is_not_supported))
                        }
                    }
                }

                else -> {
                    when {
                        path == "watch" -> data.getQueryParameter("v")
                        data.host == "youtu.be" -> path
                        else -> null
                    }?.let { videoId ->
                        viewModel.loadSharedMediaItem(videoId)
                    }
                }
            }
        }
    }
}
