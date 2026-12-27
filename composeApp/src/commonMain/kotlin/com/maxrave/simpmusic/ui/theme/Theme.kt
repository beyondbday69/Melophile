package com.maxrave.simpmusic.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material.ripple.RippleAlpha
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.RippleConfiguration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.materialkolor.PaletteStyle
import com.materialkolor.rememberDynamicColorScheme
import com.maxrave.domain.manager.DataStoreManager
import com.maxrave.simpmusic.expect.ui.SystemBarAppearanceEffect
import com.maxrave.simpmusic.expect.ui.platformDynamicColorScheme

/**
 * Semantic colors that sit outside the Material 3 ColorScheme.
 * Read them via [LocalAppColors] inside composables.
 */
@Immutable
data class AppColors(
    val favorite: Color,
    val lyricActive: Color,
    val shimmerBackground: Color,
    val shimmerLine: Color,
    val overlay: Color,
    val overlayHeavy: Color,
)

private val DarkAppColors =
    AppColors(
        favorite = favoriteColor,
        lyricActive = lyricActiveColor,
        shimmerBackground = shimmerBackground,
        shimmerLine = shimmerLine,
        overlay = overlay,
        overlayHeavy = blackMoreOverlay,
    )

// Overlays stay dark in both themes: they cover artwork, where content is always light.
private val LightAppColors =
    DarkAppColors.copy(
        shimmerBackground = shimmerBackgroundLight,
        shimmerLine = shimmerLineLight,
    )

val LocalAppColors = staticCompositionLocalOf { DarkAppColors }

/** True in dark theme. Provided by [AppTheme] so platform glass (blur/tint) can adapt reliably. */
val LocalIsDarkTheme = staticCompositionLocalOf { true }

/**
 * Whether liquid-glass surfaces may actually draw glass.
 *
 * Provided by [AppTheme] from the user's setting; the default is true so previews and anything
 * composed outside [AppTheme] keep today's look. The setting row is Android-only, so Desktop always
 * provides true — its capsule player and detail-screen buttons are glass by design, with no switch.
 */
val LocalLiquidGlassEnabled = staticCompositionLocalOf { true }

/**
 * The dark scheme to use for immersive screens while the app itself is on the light theme.
 * Provided by [AppTheme], consumed by [ForceDarkContent]; null only outside of [AppTheme].
 */
val LocalForcedDarkColorScheme = staticCompositionLocalOf<ColorScheme?> { null }

internal val LocalArtworkSeed = compositionLocalOf<Color?> { null }

internal fun artworkPaletteStyle(color: Color): PaletteStyle {
    val chroma = maxOf(color.red, color.green, color.blue) - minOf(color.red, color.green, color.blue)
    return if (chroma < 0.055f) PaletteStyle.Monochrome else PaletteStyle.Fidelity
}

/** Parses "RRGGBB" or "AARRGGBB" (optionally "#"-prefixed) into a [Color]; null if malformed. */
fun parseThemeColorHex(hex: String): Color? {
    val clean = hex.trim().removePrefix("#")
    val argb =
        when (clean.length) {
            6 -> "FF$clean"
            8 -> clean
            else -> return null
        }
    return argb.toLongOrNull(16)?.let { Color(it) }
}

/**
 * Neutral surfaces for the light theme, on a pure neutral-grey ramp (R=G=B, no seed tint);
 * primary/secondary/tertiary stay seed-derived. The page background is #FAFAFA (neutral tone 98,
 * the Material 3 stance) rather than pure white: a full-bleed #FFFFFF expanse glares on a large
 * desktop window, and even Apple — who pins systemBackground to white — puts #F2F2F7 behind
 * list pages. Pure white is kept for surfaceBright/surfaceContainerLowest so cards and sheets
 * still have a brighter-than-page tier to lift onto. Dark stays pure-black AMOLED: black does
 * not glare and saves OLED.
 */
private fun ColorScheme.withAppLightSurfaces(): ColorScheme =
    copy(
        primary = appPrimary,
        onPrimary = appBlack,
        primaryContainer = appLight,
        onPrimaryContainer = appBlack,
        inversePrimary = Color(0xFFE4C5FF),
        secondary = appSecondary,
        onSecondary = appBlack,
        secondaryContainer = Color(0xFFEADBEE),
        onSecondaryContainer = appBlack,
        tertiary = appAccent,
        onTertiary = appBlack,
        tertiaryContainer = Color(0xFFFFDDD9),
        onTertiaryContainer = appBlack,
        background = appBackground,
        onBackground = appBlack,
        surface = appBackground,
        onSurface = appBlack,
        surfaceVariant = appLight,
        onSurfaceVariant = Color(0xFF4A3E52),
        surfaceTint = appPrimary,
        surfaceBright = appLight,
        surfaceDim = Color(0xFFF0B5B4),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFFEDBD9),
        surfaceContainer = appLight,
        surfaceContainerHigh = Color(0xFFEED7F7),
        surfaceContainerHighest = Color(0xFFE5C8EF),
        outline = appSecondary,
        outlineVariant = appSecondary.copy(alpha = 0.5f),
        inverseSurface = appBlack,
        inverseOnSurface = appLight,
        error = Color(0xFFBA1A1A),
        onError = Color.White,
        errorContainer = Color(0xFFFFDAD6),
        onErrorContainer = Color(0xFF410002),
        scrim = appBlack,
    )

private fun ColorScheme.withAppDarkSurfaces(): ColorScheme =
    copy(
        primary = appPrimary,
        onPrimary = appBlack,
        primaryContainer = Color(0xFF4A286E),
        onPrimaryContainer = appLight,
        inversePrimary = Color(0xFF7A35B3),
        secondary = appSecondary,
        onSecondary = appBlack,
        secondaryContainer = Color(0xFF3B3342),
        onSecondaryContainer = appLight,
        tertiary = appAccent,
        onTertiary = appBlack,
        tertiaryContainer = Color(0xFF5D2423),
        onTertiaryContainer = appBackground,
        background = appBlack,
        onBackground = appLight,
        surface = appBlack,
        onSurface = appLight,
        surfaceVariant = Color(0xFF1E1528),
        onSurfaceVariant = appSecondary,
        surfaceTint = appPrimary,
        surfaceBright = Color(0xFF281E34),
        surfaceDim = Color(0xFF09050F),
        surfaceContainerLowest = appBlack,
        surfaceContainerLow = Color(0xFF0E0817),
        surfaceContainer = Color(0xFF150D21),
        surfaceContainerHigh = Color(0xFF1D142D),
        surfaceContainerHighest = Color(0xFF261B3A),
        outline = Color(0xFF6E5F78),
        outlineVariant = Color(0xFF3A3043),
        inverseSurface = appLight,
        inverseOnSurface = appBlack,
        error = Color(0xFFFFB4AB),
        onError = Color(0xFF690005),
        errorContainer = Color(0xFF93000A),
        onErrorContainer = Color(0xFFFFDAD6),
        scrim = appBlack,
    )

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AppTheme(
    themeMode: String = DataStoreManager.THEME_MODE_DARK,
    themeColorSource: String = DataStoreManager.THEME_COLOR_DEFAULT,
    customThemeColor: Color? = null,
    liquidGlassEnabled: Boolean = true,
    dynamicSeedColor: Color? = null,
    content:
        @Composable()
        () -> Unit,
) {
    val isDark = isDarkTheme(themeMode)
    val wallpaperScheme =
        if (themeColorSource == DataStoreManager.THEME_COLOR_WALLPAPER && dynamicSeedColor == null) {
            platformDynamicColorScheme(isDark)
        } else {
            null
        }
    val baseSeedColor =
        if (themeColorSource == DataStoreManager.THEME_COLOR_CUSTOM) {
            customThemeColor ?: seed
        } else {
            seed
        }
    val effectiveSeedColor = dynamicSeedColor ?: baseSeedColor
    val animatedSeedColor by animateColorAsState(
        targetValue = effectiveSeedColor,
        animationSpec = tween(durationMillis = if (dynamicSeedColor != null) 480 else 800),
        label = "appThemeSeedColor",
    )
    val paletteStyle = if (dynamicSeedColor != null) artworkPaletteStyle(animatedSeedColor) else PaletteStyle.TonalSpot
    val colorScheme =
        wallpaperScheme
            ?: rememberDynamicColorScheme(
                seedColor = animatedSeedColor,
                isDark = isDark,
                isAmoled = false,
                style = paletteStyle,
                modifyColorScheme = { cs ->
                    if (dynamicSeedColor != null) {
                        if (isDark) cs.copy(background = appBlack, surface = appBlack, onBackground = appLight, onSurface = appLight)
                        else cs.copy(background = appBackground, surface = appBackground, onBackground = appBlack, onSurface = appBlack)
                    } else {
                        if (isDark) cs.withAppDarkSurfaces() else cs.withAppLightSurfaces()
                    }
                },
            )
    // Immersive screens stay dark even at light theme (see [ForceDarkContent]). Resolve their scheme
    // once here instead of letting every such subtree build a palette of its own.
    val forcedDarkScheme =
        if (isDark) {
            colorScheme
        } else {
            rememberDynamicColorScheme(
                seedColor = animatedSeedColor,
                isDark = true,
                isAmoled = false,
                style = paletteStyle,
                modifyColorScheme = { cs ->
                    if (dynamicSeedColor != null) {
                        cs.copy(background = appBlack, surface = appBlack, onBackground = appLight, onSurface = appLight)
                    } else {
                        cs.withAppDarkSurfaces()
                    }
                },
            )
        }
    SystemBarAppearanceEffect(isDark)
    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        content = {
            CompositionLocalProvider(
                LocalRippleConfiguration provides SoftRippleConfiguration,
                LocalContentColor provides colorScheme.onSurfaceVariant,
                LocalAppColors provides if (isDark) DarkAppColors else LightAppColors,
                LocalIsDarkTheme provides isDark,
                LocalForcedDarkColorScheme provides forcedDarkScheme,
                LocalArtworkSeed provides animatedSeedColor.takeIf { dynamicSeedColor != null },
                LocalLiquidGlassEnabled provides liquidGlassEnabled,
                content = content,
            )
        },
        typography = typo(colorScheme),
    )
}

/**
 * A quieter ripple than the Material default, applied app-wide.
 *
 * Material 3's own alphas are tuned for light surfaces; on the near-black background this app
 * uses they read as a grey flash rather than a touch response. Each value is roughly 40% of
 * the default — enough to register the touch, not enough to wash the surface.
 *
 * The colour is left unspecified on purpose, so the ripple keeps deriving from LocalContentColor
 * and stays correct inside [ForceDarkContent] subtrees, which run a different scheme.
 *
 * This reaches bare `Modifier.clickable` too, not just Material components: MaterialTheme
 * already provides `material3.ripple()` as LocalIndication, and that is the one indication that
 * reads this configuration. Nothing extra has to be provided for it.
 *
 * The (color, rippleAlpha) constructor is deprecated in favour of one that also takes a `focus`,
 * but that three-argument version is internal to material3, and the two public replacements —
 * (color) and (focus, color) — drop rippleAlpha entirely. Adjusting ripple alpha therefore has
 * no non-deprecated path in this version, so the warning is suppressed rather than designed
 * around. Revisit once material3 opens up the full constructor.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Suppress("DEPRECATION")
private val SoftRippleConfiguration =
    RippleConfiguration(
        // Colour is deliberately left alone. Ripple derives it from LocalContentColor, which is
        // light on the dark theme and dark on the light one — always contrasting with what it
        // covers. Pinning a dark grey here instead made the ripple paint *darker* than the black
        // surface underneath, so a tap read as a sooty smudge rather than a highlight.
        // Alpha is the only lever that softens without changing which way the contrast runs.
        rippleAlpha =
            RippleAlpha(
                draggedAlpha = 0.06f,
                focusedAlpha = 0.04f,
                hoveredAlpha = 0.03f,
                pressedAlpha = 0.04f,
            ),
    )

/**
 * Wraps immersive screens — artist, album, playlist, local playlist, podcast and the players — which
 * always draw over dark artwork and must therefore render dark even on the light theme.
 *
 * [LocalForceDarkText] alone is not enough: it only recolors text through [typo]. Icons, buttons and
 * every other Material default read [LocalContentColor] and [MaterialTheme.colorScheme], which at
 * light theme resolve to dark-on-light and turn grey and unreadable over the artwork. Providing the
 * dark scheme here fixes the whole subtree in one place.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ForceDarkContent(content: @Composable () -> Unit) {
    val darkScheme = LocalForcedDarkColorScheme.current ?: MaterialTheme.colorScheme
    MaterialExpressiveTheme(
        colorScheme = darkScheme,
        content = {
            CompositionLocalProvider(
                LocalForceDarkText provides true,
                LocalIsDarkTheme provides true,
                LocalContentColor provides darkScheme.onSurfaceVariant,
                LocalAppColors provides DarkAppColors,
                content = content,
            )
        },
        typography = typo(darkScheme, forceDark = true),
    )
}

/**
 * Resolves the stored theme mode to a plain boolean.
 *
 * Pulled out of [AppTheme] so chrome living *outside* it can ask the same question — the desktop
 * title bar is drawn before AppTheme is entered, so it has no MaterialTheme to read and would
 * otherwise need its own copy of this `when`.
 */
@Composable
fun isDarkTheme(themeMode: String): Boolean =
    when (themeMode) {
        DataStoreManager.THEME_MODE_LIGHT -> false
        DataStoreManager.THEME_MODE_SYSTEM -> isSystemInDarkTheme()
        else -> true
    }
