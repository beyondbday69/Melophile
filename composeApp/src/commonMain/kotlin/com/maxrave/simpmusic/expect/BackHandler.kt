package com.maxrave.simpmusic.expect

import androidx.compose.runtime.Composable

@Composable
expect fun BackHandler(
    enabled: Boolean = true,
    onBack: () -> Unit,
)

/**
 * Predictive back handler for interactive collapse transitions.
 * [onProgress] receives gesture progress from 0f (just started) to 1f (threshold reached).
 * [onCancel] fires when the user cancels the back gesture.
 * [onBack] fires when the back gesture completes.
 */
@Composable
expect fun PredictiveBackHandler(
    enabled: Boolean = true,
    onProgress: (Float) -> Unit,
    onCancel: () -> Unit,
    onBack: () -> Unit,
)
