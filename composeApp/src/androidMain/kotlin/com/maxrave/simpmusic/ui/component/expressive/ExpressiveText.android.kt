package com.maxrave.simpmusic.ui.component.expressive

import android.os.Build
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.maxrave.simpmusic.composeapp.R

@Composable
actual fun rememberExpressiveFontFamily(weight: Int, width: Float?): FontFamily {
    return remember(weight, width) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val settings = if (width != null) {
                FontVariation.Settings(
                    FontVariation.weight(weight),
                    FontVariation.width(width),
                )
            } else {
                FontVariation.Settings(
                    FontVariation.weight(weight),
                )
            }
            FontFamily(
                Font(
                    resId = R.font.roboto_flex,
                    variationSettings = settings,
                )
            )
        } else {
            FontFamily(
                Font(
                    resId = R.font.roboto_flex,
                    weight = FontWeight(weight),
                )
            )
        }
    }
}

@Composable
actual fun isReducedMotionEnabled(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        try {
            val resolver = context.contentResolver
            val animatorScale = Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
            val transitionScale = Settings.Global.getFloat(resolver, Settings.Global.TRANSITION_ANIMATION_SCALE, 1f)
            animatorScale == 0f || transitionScale == 0f
        } catch (_: Exception) {
            false
        }
    }
}
