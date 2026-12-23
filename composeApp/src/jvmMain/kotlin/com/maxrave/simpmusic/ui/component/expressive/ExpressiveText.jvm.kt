package com.maxrave.simpmusic.ui.component.expressive

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.Font
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.google_sans_flex

@Composable
actual fun rememberExpressiveFontFamily(
    weight: Int,
    width: Float?,
    slant: Float,
    opticalSize: Float?,
): FontFamily {
    val safeWeight = weight.coerceIn(100, 1000)
    val variationSettings =
        remember(safeWeight, width, slant, opticalSize) {
            FontVariation.Settings(
                FontVariation.weight(safeWeight),
                FontVariation.width((width ?: 100f).coerceIn(25f, 151f)),
                FontVariation.slant(slant.coerceIn(-10f, 0f)),
                FontVariation.opticalSizing((opticalSize ?: 14f).coerceIn(6f, 144f).sp),
            )
        }
    val font =
        Font(
            resource = Res.font.google_sans_flex,
            weight = FontWeight(safeWeight),
            variationSettings = variationSettings,
        )
    return remember(font) { FontFamily(font) }
}

@Composable
actual fun isReducedMotionEnabled(): Boolean = false
