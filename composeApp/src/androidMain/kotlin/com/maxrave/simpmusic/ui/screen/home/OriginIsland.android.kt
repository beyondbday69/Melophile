package com.maxrave.simpmusic.ui.screen.home

import android.app.Notification
import android.app.NotificationManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.maxrave.simpmusic.ui.component.SettingItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.stringResource
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.checking
import simpmusic.composeapp.generated.resources.ok
import simpmusic.composeapp.generated.resources.origin_island
import simpmusic.composeapp.generated.resources.origin_island_guide
import simpmusic.composeapp.generated.resources.origin_island_metadata
import simpmusic.composeapp.generated.resources.origin_island_play
import simpmusic.composeapp.generated.resources.origin_island_ready
import simpmusic.composeapp.generated.resources.origin_island_summary
import simpmusic.composeapp.generated.resources.origin_island_unavailable
import simpmusic.composeapp.generated.resources.settings

private enum class SessionStatus { Idle, MissingTitle, Playing, Unavailable }

// Inspect only our own posted media notification. OriginOS makes the separate
// decision to display a capsule and does not expose that decision here.
@Suppress("DEPRECATION")
private fun sessionStatus(context: Context): SessionStatus {
    val manager = context.getSystemService(NotificationManager::class.java) ?: return SessionStatus.Unavailable
    return try {
        for (entry in manager.activeNotifications) {
            val token = entry.notification.extras.getParcelable<MediaSession.Token>(Notification.EXTRA_MEDIA_SESSION) ?: continue
            val controller = MediaController(context, token)
            if (controller.packageName != context.packageName || controller.playbackState?.state != PlaybackState.STATE_PLAYING) continue
            val title = controller.metadata?.getText(MediaMetadata.METADATA_KEY_TITLE)
            return if (title.isNullOrBlank()) SessionStatus.MissingTitle else SessionStatus.Playing
        }
        SessionStatus.Idle
    } catch (_: RuntimeException) {
        SessionStatus.Unavailable
    }
}

@Composable
internal actual fun OriginIslandSetting() {
    if (listOf(Build.MANUFACTURER, Build.BRAND).none { it.equals("vivo", true) || it.equals("iqoo", true) }) return

    val context = LocalContext.current
    var visible by rememberSaveable { mutableStateOf(false) }
    SettingItem(
        title = stringResource(Res.string.origin_island),
        subtitle = stringResource(Res.string.origin_island_summary),
        smallSubtitle = true,
        onClick = { visible = true },
    )
    if (!visible) return

    var status by remember { mutableStateOf<SessionStatus?>(null) }
    LaunchedEffect(context) {
        status = withContext(Dispatchers.IO) { sessionStatus(context.applicationContext) }
    }
    AlertDialog(
        onDismissRequest = { visible = false },
        title = { Text(stringResource(Res.string.origin_island)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    stringResource(
                        when (status) {
                            null -> Res.string.checking
                            SessionStatus.Idle -> Res.string.origin_island_play
                            SessionStatus.MissingTitle -> Res.string.origin_island_metadata
                            SessionStatus.Playing -> Res.string.origin_island_ready
                            SessionStatus.Unavailable -> Res.string.origin_island_unavailable
                        },
                    ),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(stringResource(Res.string.origin_island_guide))
            }
        },
        confirmButton = {
            TextButton(onClick = {
                visible = false
                try {
                    context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                } catch (_: ActivityNotFoundException) {
                    // The manual navigation path remains available in the dialog.
                    visible = true
                }
            }) { Text(stringResource(Res.string.settings)) }
        },
        dismissButton = {
            TextButton(onClick = { visible = false }) { Text(stringResource(Res.string.ok)) }
        },
    )
}
