package com.maxrave.simpmusic.service.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.os.Build
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import coil3.ImageLoader
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.toBitmap
import com.maxrave.common.MEDIA_NOTIFICATION
import com.maxrave.domain.data.player.GenericMediaItem
import com.maxrave.domain.mediaservice.handler.MediaPlayerHandler
import com.maxrave.domain.mediaservice.handler.RepeatState
import com.maxrave.domain.mediaservice.handler.SimpleMediaState
import com.maxrave.logger.Logger
import com.maxrave.simpmusic.MainActivity
import com.maxrave.simpmusic.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * Manages the custom Material 3 Expressive notification player for Melophile / SimpMusic.
 * Observes MediaPlayerHandler and renders dynamic collapsed and expanded RemoteViews.
 */
class CustomNotificationPlayerManager(
    private val context: Context,
) : KoinComponent {

    private val mediaPlayerHandler: MediaPlayerHandler by inject()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val notificationManager = NotificationManagerCompat.from(context)
    private val imageLoader = ImageLoader(context)

    private var observeJob: Job? = null
    private var lastThumbnailUrl: String? = null
    private var cachedArtwork: Bitmap? = null
    private var cachedDominantColor: Int? = null

    companion object {
        private const val REQ_CONTENT = 100
        private const val REQ_PLAY_PAUSE = 101
        private const val REQ_NEXT = 102
        private const val REQ_PREV = 103
        private const val REQ_LIKE = 104
        private const val REQ_SHUFFLE = 105
        private const val REQ_REPEAT = 106
        private const val REQ_CLOSE = 107
    }

    fun start() {
        if (observeJob != null) return
        ensureNotificationChannel()

        observeJob = scope.launch {
            // Combine state updates to refresh notification smoothly
            launch {
                mediaPlayerHandler.nowPlaying.collectLatest { item ->
                    if (item == null) {
                        cancelNotification()
                    } else {
                        updateNotification(item)
                    }
                }
            }
            launch {
                mediaPlayerHandler.simpleMediaState.collectLatest {
                    mediaPlayerHandler.nowPlaying.value?.let { item ->
                        updateNotification(item)
                    }
                }
            }
            launch {
                mediaPlayerHandler.nowPlayingState.collectLatest {
                    mediaPlayerHandler.nowPlaying.value?.let { item ->
                        updateNotification(item)
                    }
                }
            }
            launch {
                mediaPlayerHandler.controlState.collectLatest {
                    mediaPlayerHandler.nowPlaying.value?.let { item ->
                        updateNotification(item)
                    }
                }
            }
        }
    }

    fun stop() {
        observeJob?.cancel()
        observeJob = null
        cancelNotification()
    }

    private fun cancelNotification() {
        try {
            notificationManager.cancel(MEDIA_NOTIFICATION.NOTIFICATION_ID)
        } catch (e: Exception) {
            Logger.e("CustomNotification", "Error cancelling notification: ${e.message}")
        }
    }

    private suspend fun updateNotification(item: GenericMediaItem) {
        val nowPlayingState = mediaPlayerHandler.nowPlayingState.value
        val controlState = mediaPlayerHandler.controlState.value
        val player = mediaPlayerHandler.player

        val title: String = item.metadata.title?.ifEmpty { null } ?: "Melophile"
        val artist: String = item.metadata.artist ?: ""
        val album: String = item.metadata.albumTitle ?: ""
        val isPlaying = controlState.isPlaying || player.isPlaying

        // Asynchronously prepare artwork if needed
        val thumbUrl = item.metadata.artworkUri
        if (thumbUrl != null && thumbUrl != lastThumbnailUrl) {
            lastThumbnailUrl = thumbUrl
            loadArtwork(thumbUrl)
        }

        val collapsedViews = RemoteViews(context.packageName, R.layout.notification_player_collapsed)
        val expandedViews = RemoteViews(context.packageName, R.layout.notification_player_expanded)

        // Set text content
        val headerTitle = if (album.isNotBlank()) "NOW PLAYING • ${album.uppercase()}" else "NOW PLAYING • MELOPHILE"
        expandedViews.setTextViewText(R.id.notification_header_title, headerTitle)

        collapsedViews.setTextViewText(R.id.notification_title, title)
        collapsedViews.setTextViewText(R.id.notification_artist, artist)

        expandedViews.setTextViewText(R.id.notification_title_expanded, title)
        expandedViews.setTextViewText(R.id.notification_artist_expanded, artist)
        expandedViews.setTextViewText(R.id.notification_album_expanded, album)

        // Play/Pause State Icon
        val playPauseRes = if (isPlaying) R.drawable.baseline_pause_24 else R.drawable.baseline_play_arrow_24
        collapsedViews.setImageViewResource(R.id.notification_btn_play_pause, playPauseRes)
        expandedViews.setImageViewResource(R.id.notification_btn_play_pause_expanded, playPauseRes)

        // Progress & Duration
        val duration = player.duration.coerceAtLeast(0L)
        val position = player.currentPosition.coerceAtLeast(0L)
        val progressPercent = if (duration > 0L) {
            ((position * 100L) / duration).toInt().coerceIn(0, 100)
        } else {
            0
        }

        collapsedViews.setProgressBar(R.id.notification_progress_thin, 100, progressPercent, false)
        expandedViews.setProgressBar(R.id.notification_progress_bar, 100, progressPercent, false)
        expandedViews.setTextViewText(R.id.notification_time_current, formatTime(position))
        expandedViews.setTextViewText(R.id.notification_time_total, formatTime(duration))

        // Like / Favorite State
        val isLiked = controlState.isLiked || nowPlayingState.songEntity?.liked == true
        val likeIconRes = if (isLiked) R.drawable.baseline_favorite_24 else R.drawable.baseline_favorite_border_24
        expandedViews.setImageViewResource(R.id.notification_btn_like, likeIconRes)
        if (isLiked) {
            expandedViews.setInt(R.id.notification_btn_like, "setColorFilter", Color.parseColor("#FF4081"))
        } else {
            expandedViews.setInt(R.id.notification_btn_like, "setColorFilter", Color.parseColor("#A0A4B8"))
        }

        // Shuffle & Repeat State
        val isShuffled = controlState.isShuffle
        expandedViews.setInt(
            R.id.notification_btn_shuffle,
            "setColorFilter",
            if (isShuffled) Color.parseColor("#D0BCFF") else Color.parseColor("#A0A4B8"),
        )

        val repeatState = controlState.repeatState
        val repeatRes = when (repeatState) {
            RepeatState.One -> R.drawable.baseline_repeat_one_24
            else -> R.drawable.baseline_repeat_24
        }
        expandedViews.setImageViewResource(R.id.notification_btn_repeat, repeatRes)
        expandedViews.setInt(
            R.id.notification_btn_repeat,
            "setColorFilter",
            if (repeatState != RepeatState.None) Color.parseColor("#D0BCFF") else Color.parseColor("#A0A4B8"),
        )

        // Apply cached artwork & dynamic palette
        cachedArtwork?.let {
            collapsedViews.setImageViewBitmap(R.id.notification_artwork, it)
            expandedViews.setImageViewBitmap(R.id.notification_artwork_expanded, it)
        }
        applyPalette(collapsedViews, expandedViews, cachedDominantColor)

        // Bind pending intents
        bindPendingIntents(collapsedViews, expandedViews)

        val contentIntent = PendingIntent.getActivity(
            context,
            REQ_CONTENT,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, MEDIA_NOTIFICATION.NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(R.drawable.mono)
            .setCustomContentView(collapsedViews)
            .setCustomBigContentView(expandedViews)
            .setContentIntent(contentIntent)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(isPlaying)
            .setShowWhen(false)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .build()

        try {
            notificationManager.notify(MEDIA_NOTIFICATION.NOTIFICATION_ID, notification)
        } catch (e: SecurityException) {
            Logger.e("CustomNotification", "Notification permission missing: ${e.message}")
        } catch (e: Exception) {
            Logger.e("CustomNotification", "Error posting notification: ${e.message}")
        }
    }

    private suspend fun loadArtwork(url: String) {
        withContext(Dispatchers.IO) {
            try {
                val request = ImageRequest.Builder(context)
                    .data(url)
                    .allowHardware(false)
                    .build()
                val result = imageLoader.execute(request)
                if (result is SuccessResult) {
                    val rawBitmap = result.image.toBitmap()
                    cachedArtwork = rawBitmap.toNotificationArtwork(256, 28f)
                    cachedDominantColor = rawBitmap.extractDominantColor()
                }
            } catch (e: Exception) {
                Logger.e("CustomNotification", "Artwork load error: ${e.message}")
            }
        }
    }

    private fun bindPendingIntents(
        collapsedViews: RemoteViews,
        expandedViews: RemoteViews,
    ) {
        collapsedViews.setOnClickPendingIntent(
            R.id.notification_btn_prev,
            createBroadcastPendingIntent(CustomNotificationReceiver.ACTION_PREV, REQ_PREV),
        )
        collapsedViews.setOnClickPendingIntent(
            R.id.notification_btn_play_pause,
            createBroadcastPendingIntent(CustomNotificationReceiver.ACTION_PLAY_PAUSE, REQ_PLAY_PAUSE),
        )
        collapsedViews.setOnClickPendingIntent(
            R.id.notification_btn_next,
            createBroadcastPendingIntent(CustomNotificationReceiver.ACTION_NEXT, REQ_NEXT),
        )

        expandedViews.setOnClickPendingIntent(
            R.id.notification_btn_prev_expanded,
            createBroadcastPendingIntent(CustomNotificationReceiver.ACTION_PREV, REQ_PREV),
        )
        expandedViews.setOnClickPendingIntent(
            R.id.notification_btn_play_pause_expanded,
            createBroadcastPendingIntent(CustomNotificationReceiver.ACTION_PLAY_PAUSE, REQ_PLAY_PAUSE),
        )
        expandedViews.setOnClickPendingIntent(
            R.id.notification_btn_next_expanded,
            createBroadcastPendingIntent(CustomNotificationReceiver.ACTION_NEXT, REQ_NEXT),
        )
        expandedViews.setOnClickPendingIntent(
            R.id.notification_btn_like,
            createBroadcastPendingIntent(CustomNotificationReceiver.ACTION_LIKE, REQ_LIKE),
        )
        expandedViews.setOnClickPendingIntent(
            R.id.notification_btn_shuffle,
            createBroadcastPendingIntent(CustomNotificationReceiver.ACTION_SHUFFLE, REQ_SHUFFLE),
        )
        expandedViews.setOnClickPendingIntent(
            R.id.notification_btn_repeat,
            createBroadcastPendingIntent(CustomNotificationReceiver.ACTION_REPEAT, REQ_REPEAT),
        )
        expandedViews.setOnClickPendingIntent(
            R.id.notification_btn_close,
            createBroadcastPendingIntent(CustomNotificationReceiver.ACTION_CLOSE, REQ_CLOSE),
        )

        // Queue / Open App intent
        val openAppIntent = PendingIntent.getActivity(
            context,
            REQ_CONTENT,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        expandedViews.setOnClickPendingIntent(R.id.notification_btn_queue, openAppIntent)
    }

    private fun createBroadcastPendingIntent(action: String, requestCode: Int): PendingIntent {
        val intent = Intent(context, CustomNotificationReceiver::class.java).apply {
            this.action = action
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun applyPalette(
        collapsedViews: RemoteViews,
        expandedViews: RemoteViews,
        dominant: Int?,
    ) {
        if (dominant == null) return
        try {
            val domR = Color.red(dominant)
            val domG = Color.green(dominant)
            val domB = Color.blue(dominant)
            val containerColor = Color.rgb(
                (0x12 * 0.75f + domR * 0.25f).toInt().coerceIn(0, 255),
                (0x13 * 0.75f + domG * 0.25f).toInt().coerceIn(0, 255),
                (0x1A * 0.75f + domB * 0.25f).toInt().coerceIn(0, 255),
            )

            val hsv = FloatArray(3)
            Color.colorToHSV(dominant, hsv)
            hsv[1] = hsv[1].coerceAtMost(0.65f)
            hsv[2] = 0.95f
            val accentColor = Color.HSVToColor(hsv)

            collapsedViews.setInt(R.id.notification_collapsed_root, "setBackgroundColor", containerColor)
            expandedViews.setInt(R.id.notification_expanded_root, "setBackgroundColor", containerColor)

            collapsedViews.setInt(R.id.notification_btn_prev, "setColorFilter", accentColor)
            collapsedViews.setInt(R.id.notification_btn_next, "setColorFilter", accentColor)
            expandedViews.setInt(R.id.notification_btn_prev_expanded, "setColorFilter", accentColor)
            expandedViews.setInt(R.id.notification_btn_next_expanded, "setColorFilter", accentColor)
        } catch (e: Exception) {
            Logger.e("CustomNotification", "Palette tint error: ${e.message}")
        }
    }

    private fun Bitmap.toNotificationArtwork(targetSizePx: Int = 256, cornerRadiusPx: Float = 28f): Bitmap {
        val scaled = if (width > targetSizePx || height > targetSizePx) {
            Bitmap.createScaledBitmap(this, targetSizePx, targetSizePx, true)
        } else {
            this
        }
        val output = Bitmap.createBitmap(scaled.width, scaled.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            isAntiAlias = true
            isFilterBitmap = true
            shader = BitmapShader(scaled, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
        }
        val rect = RectF(0f, 0f, scaled.width.toFloat(), scaled.height.toFloat())
        canvas.drawRoundRect(rect, cornerRadiusPx, cornerRadiusPx, paint)
        return output
    }

    private fun Bitmap.extractDominantColor(): Int {
        val scaled = Bitmap.createScaledBitmap(this, 16, 16, false)
        var rTotal = 0L
        var gTotal = 0L
        var bTotal = 0L
        val count = 16 * 16
        for (x in 0 until 16) {
            for (y in 0 until 16) {
                val pixel = scaled.getPixel(x, y)
                rTotal += Color.red(pixel)
                gTotal += Color.green(pixel)
                bTotal += Color.blue(pixel)
            }
        }
        if (scaled != this) scaled.recycle()
        return Color.rgb(
            (rTotal / count).toInt().coerceIn(0, 255),
            (gTotal / count).toInt().coerceIn(0, 255),
            (bTotal / count).toInt().coerceIn(0, 255),
        )
    }

    private fun formatTime(ms: Long): String {
        val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
        val minutes = totalSeconds / 60L
        val seconds = totalSeconds % 60L
        val mStr = if (minutes < 10) "0$minutes" else "$minutes"
        val sStr = if (seconds < 10) "0$seconds" else "$seconds"
        return "$mStr:$sStr"
    }

    private fun ensureNotificationChannel() {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val existing = manager.getNotificationChannel(MEDIA_NOTIFICATION.NOTIFICATION_CHANNEL_ID)
        if (existing == null) {
            val channel = NotificationChannel(
                MEDIA_NOTIFICATION.NOTIFICATION_CHANNEL_ID,
                MEDIA_NOTIFICATION.NOTIFICATION_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                description = "Playback controls and now playing notification"
                setShowBadge(false)
                setSound(null, null)
                enableVibration(false)
            }
            manager.createNotificationChannel(channel)
        }
    }
}
