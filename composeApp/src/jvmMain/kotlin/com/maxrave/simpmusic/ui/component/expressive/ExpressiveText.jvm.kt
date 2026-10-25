package com.maxrave.simpmusic.ui.component.expressive

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import org.jetbrains.compose.resources.Font
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.google_sans_flex

@Composable
actual fun rememberExpressiveFontFamily(weight: Int, width: Float?): FontFamily {
    return remember(weight) {
        FontFamily(
            Font(
                resource = Res.font.google_sans_flex,
                weight = FontWeight(weight),
            )
        )
    }
}

@Composable
actual fun isReducedMotionEnabled(): Boolean = false
