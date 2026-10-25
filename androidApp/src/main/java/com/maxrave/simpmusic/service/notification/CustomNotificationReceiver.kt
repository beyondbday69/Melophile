package com.maxrave.simpmusic.service.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.maxrave.domain.mediaservice.handler.MediaPlayerHandler
import com.maxrave.domain.mediaservice.handler.PlayerEvent
import com.maxrave.logger.Logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class CustomNotificationReceiver : BroadcastReceiver(), KoinComponent {

    private val mediaPlayerHandler: MediaPlayerHandler by inject()
    private val receiverScope = CoroutineScope(Dispatchers.Main)

    companion object {
        const val ACTION_PLAY_PAUSE = "com.maxrave.simpmusic.ACTION_PLAY_PAUSE"
        const val ACTION_NEXT = "com.maxrave.simpmusic.ACTION_NEXT"
        const val ACTION_PREV = "com.maxrave.simpmusic.ACTION_PREV"
        const val ACTION_LIKE = "com.maxrave.simpmusic.ACTION_LIKE"
        const val ACTION_SHUFFLE = "com.maxrave.simpmusic.ACTION_SHUFFLE"
        const val ACTION_REPEAT = "com.maxrave.simpmusic.ACTION_REPEAT"
        const val ACTION_CLOSE = "com.maxrave.simpmusic.ACTION_CLOSE"
    }

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        Logger.d("CustomNotiReceiver", "Action received: $action")
        when (action) {
            ACTION_PLAY_PAUSE -> {
                receiverScope.launch {
                    mediaPlayerHandler.onPlayerEvent(PlayerEvent.PlayPause)
                }
            }
            ACTION_NEXT -> {
                receiverScope.launch {
                    mediaPlayerHandler.onPlayerEvent(PlayerEvent.Next)
                }
            }
            ACTION_PREV -> {
                receiverScope.launch {
                    mediaPlayerHandler.onPlayerEvent(PlayerEvent.Previous)
                }
            }
            ACTION_LIKE -> {
                mediaPlayerHandler.toggleLike()
            }
            ACTION_SHUFFLE -> {
                receiverScope.launch {
                    mediaPlayerHandler.onPlayerEvent(PlayerEvent.Shuffle)
                }
            }
            ACTION_REPEAT -> {
                receiverScope.launch {
                    mediaPlayerHandler.onPlayerEvent(PlayerEvent.Repeat)
                }
            }
            ACTION_CLOSE -> {
                receiverScope.launch {
                    mediaPlayerHandler.onPlayerEvent(PlayerEvent.Stop)
                }
            }
        }
    }
}
