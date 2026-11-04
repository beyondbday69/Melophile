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
import androidx.compose.ui.unit.sp
import com.maxrave.simpmusic.composeapp.R

@Composable
actual fun rememberExpressiveFontFamily(
    weight: Int,
    width: Float?,
    slant: Float,
    opticalSize: Float?,
): FontFamily {
    return remember(weight, width, slant, opticalSize) {
        val safeWeight = weight.coerceIn(100, 1000)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val settings =
                FontVariation.Settings(
                    FontVariation.weight(safeWeight),
                    FontVariation.width((width ?: 100f).coerceIn(25f, 151f)),
                    FontVariation.slant(slant.coerceIn(-10f, 0f)),
                    FontVariation.opticalSizing((opticalSize ?: 14f).coerceIn(6f, 144f).sp),
                )
            FontFamily(
                Font(
                    resId = R.font.google_sans_flex,
                    weight = FontWeight(safeWeight),
                    variationSettings = settings,
                )
            )
        } else {
            FontFamily(
                Font(
                    resId = R.font.google_sans_flex,
                    weight = FontWeight(safeWeight),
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
