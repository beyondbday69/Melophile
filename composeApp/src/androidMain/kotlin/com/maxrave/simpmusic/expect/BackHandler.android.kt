package com.maxrave.simpmusic.expect

import androidx.compose.runtime.Composable
import kotlinx.coroutines.CancellationException
import androidx.activity.compose.BackHandler as AndroidBackHandler
import androidx.activity.compose.PredictiveBackHandler as AndroidPredictiveBackHandler

@Composable
actual fun BackHandler(
    enabled: Boolean,
    onBack: () -> Unit,
) {
    AndroidBackHandler(enabled = enabled, onBack = onBack)
}

@Composable
actual fun PredictiveBackHandler(
    enabled: Boolean,
    onProgress: (Float) -> Unit,
    onCancel: () -> Unit,
    onBack: () -> Unit,
) {
    AndroidPredictiveBackHandler(enabled = enabled) { progressFlow ->
        try {
            progressFlow.collect { event ->
                onProgress(event.progress.coerceIn(0f, 1f))
            }
            onBack()
        } catch (_: CancellationException) {
            onCancel()
        }
    }
}
