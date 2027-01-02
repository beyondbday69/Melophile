package com.maxrave.simpmusic.ui.screen.home

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.maxrave.simpmusic.ui.component.SettingItem
import com.maxrave.simpmusic.ui.component.island.MelophileIslandActions
import com.maxrave.simpmusic.ui.component.island.MelophileIslandOverlay
import com.maxrave.simpmusic.ui.component.island.MelophileIslandOverlayController
import com.maxrave.simpmusic.ui.component.island.MelophileIslandSpec
import com.maxrave.simpmusic.ui.component.island.MelophileIslandStateHolder
import com.maxrave.simpmusic.ui.component.island.MelophileIslandUiState
import com.maxrave.simpmusic.ui.theme.LocalArtworkSeed
import com.maxrave.simpmusic.ui.theme.LocalIsDarkTheme
import com.maxrave.simpmusic.viewModel.SettingsViewModel
import com.maxrave.simpmusic.viewModel.SharedViewModel
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.cancel
import simpmusic.composeapp.generated.resources.melophile_island
import simpmusic.composeapp.generated.resources.melophile_island_allow_overlay
import simpmusic.composeapp.generated.resources.melophile_island_in_app_fallback_notice
import simpmusic.composeapp.generated.resources.melophile_island_offset_x
import simpmusic.composeapp.generated.resources.melophile_island_offset_y
import simpmusic.composeapp.generated.resources.melophile_island_permission_body
import simpmusic.composeapp.generated.resources.melophile_island_permission_title
import simpmusic.composeapp.generated.resources.melophile_island_preview
import simpmusic.composeapp.generated.resources.melophile_island_reset
import simpmusic.composeapp.generated.resources.melophile_island_show_lyric
import simpmusic.composeapp.generated.resources.melophile_island_show_lyric_summary
import simpmusic.composeapp.generated.resources.melophile_island_size
import simpmusic.composeapp.generated.resources.melophile_island_summary
import simpmusic.composeapp.generated.resources.melophile_island_use_in_app

@Composable
internal actual fun MelophileIslandSetting(viewModel: SettingsViewModel) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val stateHolder: MelophileIslandStateHolder = koinInject()

    val enabled by viewModel.melophileIslandEnabled.collectAsStateWithLifecycle()
    val showLyric by viewModel.melophileIslandShowLyric.collectAsStateWithLifecycle()
    val offsetX by viewModel.melophileIslandOffsetX.collectAsStateWithLifecycle()
    val offsetY by viewModel.melophileIslandOffsetY.collectAsStateWithLifecycle()
    val scale by viewModel.melophileIslandScale.collectAsStateWithLifecycle()

    var hasOverlayPermission by remember { mutableStateOf(MelophileIslandOverlayController.canDrawOverlays(context)) }
    var showPermissionDialog by rememberSaveable { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner, context) {
        val observer =
            LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    val granted = MelophileIslandOverlayController.canDrawOverlays(context)
                    hasOverlayPermission = granted
                    stateHolder.setHasOverlayPermission(granted)
                }
            }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    fun openOverlayPermissionSettings() {
        try {
            val intent =
                Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:${context.packageName}"),
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            try {
                context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            } catch (_: ActivityNotFoundException) {
            }
        }
    }

    SettingItem(
        title = stringResource(Res.string.melophile_island),
        subtitle = stringResource(Res.string.melophile_island_summary),
        smallSubtitle = true,
        switch =
            enabled to { newValue ->
                if (newValue && !MelophileIslandOverlayController.canDrawOverlays(context)) {
                    showPermissionDialog = true
                } else {
                    viewModel.setMelophileIslandEnabled(newValue)
                }
            },
    )

    if (showPermissionDialog) {
        AlertDialog(
            onDismissRequest = { showPermissionDialog = false },
            title = { Text(stringResource(Res.string.melophile_island_permission_title)) },
            text = { Text(stringResource(Res.string.melophile_island_permission_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showPermissionDialog = false
                        viewModel.setMelophileIslandEnabled(true)
                        openOverlayPermissionSettings()
                    },
                ) {
                    Text(stringResource(Res.string.melophile_island_allow_overlay))
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = {
                            showPermissionDialog = false
                        },
                    ) {
                        Text(stringResource(Res.string.cancel))
                    }
                    TextButton(
                        onClick = {
                            showPermissionDialog = false
                            viewModel.setMelophileIslandEnabled(true)
                        },
                    ) {
                        Text(stringResource(Res.string.melophile_island_use_in_app))
                    }
                }
            },
        )
    }

    AnimatedVisibility(visible = enabled) {
        var previewExpanded by rememberSaveable { mutableStateOf(false) }
        var previewPlaying by rememberSaveable { mutableStateOf(true) }
        var previewLiked by rememberSaveable { mutableStateOf(false) }
        val hostState by stateHolder.hostState.collectAsStateWithLifecycle()
        val isDark = LocalIsDarkTheme.current
        val player = koinInject<SharedViewModel>()
        val track by player.nowPlayingScreenData.collectAsStateWithLifecycle()
        val artworkSeed = hostState.artworkSeedColor ?: LocalArtworkSeed.current

        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (!hasOverlayPermission) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = stringResource(Res.string.melophile_island_in_app_fallback_notice),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.weight(1f).padding(end = 8.dp),
                        )
                        TextButton(onClick = { openOverlayPermissionSettings() }) {
                            Text(stringResource(Res.string.melophile_island_allow_overlay))
                        }
                    }
                }
            }

            Text(
                text = stringResource(Res.string.melophile_island_preview),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth(),
            ) {
                BoxWithConstraints(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    MelophileIslandOverlay(
                        state =
                            MelophileIslandUiState(
                                trackId = track.thumbnailURL ?: "preview",
                                title = track.nowPlayingTitle.ifBlank { "Melophile" },
                                artist = track.artistName.ifBlank { stringResource(Res.string.melophile_island_preview) },
                                artworkUrl = track.thumbnailURL,
                                isPlaying = previewPlaying,
                                isLiked = previewLiked,
                                progressFraction = 0.42f,
                                syncedLyric = hostState.currentSyncedLyric,
                                showSyncedLyric = showLyric,
                                artworkSeedColor = artworkSeed,
                            ),
                        actions =
                            MelophileIslandActions(
                                onPlayPause = { previewPlaying = !previewPlaying },
                                onNext = {},
                                onPrevious = {},
                                onToggleLike = { previewLiked = !previewLiked },
                                onOpenPlayer = { previewExpanded = !previewExpanded },
                            ),
                        availableWidthDp = maxWidth.value,
                        scale = scale,
                        isDark = isDark,
                        reducedMotion = MelophileIslandOverlayController.isReducedMotionEnabled(context),
                        expanded = previewExpanded,
                        onExpandedChange = { previewExpanded = it },
                    )
                }
            }

            SettingItem(
                title = stringResource(Res.string.melophile_island_show_lyric),
                subtitle = stringResource(Res.string.melophile_island_show_lyric_summary),
                smallSubtitle = true,
                switch = showLyric to { viewModel.setMelophileIslandShowLyric(it) },
            )

            Column {
                Text(
                    text = "${stringResource(Res.string.melophile_island_offset_x)}: ${offsetX.roundToInt()} dp",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Slider(
                    value = offsetX,
                    onValueChange = { viewModel.setMelophileIslandOffsetX(it) },
                    valueRange = MelophileIslandSpec.MIN_OFFSET_X_DP..MelophileIslandSpec.MAX_OFFSET_X_DP,
                )
            }

            Column {
                Text(
                    text = "${stringResource(Res.string.melophile_island_offset_y)}: ${offsetY.roundToInt()} dp",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Slider(
                    value = offsetY,
                    onValueChange = { viewModel.setMelophileIslandOffsetY(it) },
                    valueRange = MelophileIslandSpec.MIN_OFFSET_Y_DP..MelophileIslandSpec.MAX_OFFSET_Y_DP,
                )
            }

            Column {
                Text(
                    text = "${stringResource(Res.string.melophile_island_size)}: ${(scale * 100f).roundToInt()}%",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Slider(
                    value = scale,
                    onValueChange = { viewModel.setMelophileIslandScale(it) },
                    valueRange = MelophileIslandSpec.MIN_SCALE..MelophileIslandSpec.MAX_SCALE,
                )
            }

            OutlinedButton(
                onClick = { viewModel.resetMelophileIslandSettings() },
                modifier = Modifier.align(Alignment.End),
            ) {
                Text(stringResource(Res.string.melophile_island_reset))
            }
        }
    }
}
