package com.maxrave.simpmusic.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow
import com.maxrave.simpmusic.expect.ui.PlatformBackdrop
import com.maxrave.simpmusic.ui.icon.Settings
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.navigation.destination.home.AnalyticsDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.HomeDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.SettingsDestination
import com.maxrave.simpmusic.ui.navigation.destination.library.LibraryDestination
import com.maxrave.simpmusic.ui.navigation.destination.library.MixForYouDestination
import com.maxrave.simpmusic.ui.navigation.destination.search.SearchDestination
import com.maxrave.simpmusic.ui.theme.LocalIsDarkTheme
import com.maxrave.simpmusic.ui.theme.typo
import org.jetbrains.compose.resources.stringResource
import simpmusic.composeapp.generated.resources.*
import kotlin.reflect.KClass

/**
 * A modern, clean floating bottom-center dock.
 * Uses uniform selected item widths and coordinated spring animations to ensure the dock container
 * remains perfectly stable without sub-pixel jitter or 1px resizing when switching options.
 */
@Composable
fun AppBottomDock(
    startDestination: Any = HomeDestination,
    navController: NavController,
    backdrop: PlatformBackdrop,
    liquidGlassEnabled: Boolean = false,
    showAnalyticsTab: Boolean = false,
    showMixForYouTab: Boolean = false,
    reloadDestinationIfNeeded: (KClass<*>) -> Unit = { _ -> },
    onItemClick: () -> Unit = {},
) {
    val currentBackStackEntry by navController.currentBackStackEntryAsState()

    val bottomNavScreens =
        remember(showAnalyticsTab, showMixForYouTab) {
            listOfNotNull(
                BottomNavScreen.Home,
                BottomNavScreen.Search,
                BottomNavScreen.Library,
                BottomNavScreen.MixForYou.takeIf { showMixForYouTab },
                BottomNavScreen.Analytics.takeIf { showAnalyticsTab },
            )
        }

    val currentDestination = currentBackStackEntry?.destination

    // Immediate optimistic selection state for 0ms instantaneous touch response
    var selectedOrdinal by rememberSaveable {
        mutableIntStateOf(
            when (startDestination) {
                is HomeDestination -> BottomNavScreen.Home.ordinal
                is SearchDestination -> BottomNavScreen.Search.ordinal
                is LibraryDestination -> BottomNavScreen.Library.ordinal
                is AnalyticsDestination -> BottomNavScreen.Analytics.ordinal
                is MixForYouDestination -> BottomNavScreen.MixForYou.ordinal
                else -> BottomNavScreen.Home.ordinal
            }
        )
    }

    // Keep optimistic state synchronized when destination changes from gestures or deep links
    LaunchedEffect(currentDestination) {
        val matching = bottomNavScreens.firstOrNull { screen ->
            currentDestination?.hierarchy?.any { it.hasRoute(screen.destination::class) } == true
        }
        if (matching != null) {
            if (selectedOrdinal != matching.ordinal) {
                selectedOrdinal = matching.ordinal
            }
        } else if (currentDestination?.hierarchy?.any { it.hasRoute(SettingsDestination::class) } == true) {
            if (selectedOrdinal != -1) {
                selectedOrdinal = -1
            }
        }
    }

    val selectTab: (BottomNavScreen) -> Unit = { screen ->
        onItemClick()
        val isScreenSelected =
            currentDestination?.hierarchy?.any {
                it.hasRoute(screen.destination::class)
            } == true
        if (isScreenSelected) {
            reloadDestinationIfNeeded(screen.destination::class)
        } else {
            // Immediate 0ms visual feedback on tap
            selectedOrdinal = screen.ordinal
            navController.navigate(screen.destination) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    // Cache typo once per composition — avoids re-allocating Typography on every item in the loop
    val labelStyle = typo().labelMedium
    val motionScheme = MaterialTheme.motionScheme
    val isDarkTheme = LocalIsDarkTheme.current
    val glassContainerColor =
        MaterialTheme.colorScheme.surface.copy(
            alpha = if (isDarkTheme) 0.26f else 0.38f,
        )

    // Uniform pill width across all tabs keeps the total dock width perfectly constant while switching
    val selectedItemWidth =
        when {
            bottomNavScreens.size <= 3 -> 106.dp
            bottomNavScreens.size == 4 -> 98.dp
            else -> 90.dp
        }

    Row(
        modifier = Modifier.wrapContentWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        // Main Navigation Dock Pill (Left)
        val mainDockShape =
            RoundedCornerShape(
                topStart = 29.dp,
                bottomStart = 29.dp,
                topEnd = 16.dp,
                bottomEnd = 16.dp,
            )

        Box(
            modifier =
                Modifier
                    .wrapContentWidth()
                    .height(58.dp)
                    .wateryDockSurface(
                        enabled = liquidGlassEnabled,
                        backdrop = backdrop,
                        shape = mainDockShape,
                        surfaceColor =
                            if (liquidGlassEnabled) {
                                glassContainerColor
                            } else {
                                MaterialTheme.colorScheme.surfaceContainer
                            },
                    ),
        ) {
            Row(
                modifier = Modifier.padding(start = 8.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                bottomNavScreens.forEach { screen ->
                    val selected = selectedOrdinal == screen.ordinal
                    AppBottomDockItem(
                        screen = screen,
                        selected = selected,
                        selectedWidth = selectedItemWidth,
                        labelStyle = labelStyle,
                        backdrop = backdrop,
                        liquidGlassEnabled = liquidGlassEnabled,
                        isDarkTheme = isDarkTheme,
                        onSelect = selectTab,
                    )
                }
            }
        }

        // Settings Button Pill (Right) - Compact slice with smoothed cut edge & morph animation
        val isSettingsSelected = currentDestination?.hierarchy?.any { it.hasRoute(SettingsDestination::class) } == true
        val settingsInteractionSource = remember { MutableInteractionSource() }
        val isSettingsPressed by settingsInteractionSource.collectIsPressedAsState()

        val settingsPressScale by animateFloatAsState(
            targetValue =
                when {
                    !isSettingsPressed -> 1f
                    liquidGlassEnabled -> 1.04f
                    else -> 0.90f
                },
            animationSpec = motionScheme.fastSpatialSpec(),
            label = "settingsPressScale",
        )
        val settingsPressProgress by animateFloatAsState(
            targetValue = if (isSettingsPressed) 1f else 0f,
            animationSpec = motionScheme.fastEffectsSpec(),
            label = "settingsPressProgress",
        )
        val settingsContentColor by animateColorAsState(
            targetValue =
                if (isSettingsSelected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            animationSpec = motionScheme.fastEffectsSpec(),
            label = "settingsContentColor",
        )

        // Whole pill background fills with primaryContainer when selected
        val settingsSurfaceColor by animateColorAsState(
            targetValue =
                if (isSettingsSelected) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceContainer
                },
            animationSpec = motionScheme.fastEffectsSpec(),
            label = "settingsSurfaceColor",
        )

        // Dynamic corner morph on the cut face (16dp -> 24dp)
        val settingsCutCorner by animateDpAsState(
            targetValue = if (isSettingsSelected) 24.dp else 16.dp,
            animationSpec = motionScheme.defaultSpatialSpec(),
            label = "settingsCutCorner",
        )

        // Tactile width morph (54dp -> 62dp)
        val settingsWidth by animateDpAsState(
            targetValue = if (isSettingsSelected) 62.dp else 54.dp,
            animationSpec = motionScheme.defaultSpatialSpec(),
            label = "settingsWidth",
        )

        // Gear icon fluid 90-degree elastic turn on selection
        val gearRotation by animateFloatAsState(
            targetValue = if (isSettingsSelected) 90f else 0f,
            animationSpec = motionScheme.defaultSpatialSpec(),
            label = "settingsGearRotation",
        )
        val gearScale by animateFloatAsState(
            targetValue = if (isSettingsSelected) 1.08f else 1.0f,
            animationSpec = motionScheme.defaultSpatialSpec(),
            label = "settingsGearScale",
        )

        val settingsShape =
            RoundedCornerShape(
                topStart = settingsCutCorner,
                bottomStart = settingsCutCorner,
                topEnd = 29.dp,
                bottomEnd = 29.dp,
            )
        Box(
            modifier =
                Modifier
                    .height(58.dp)
                    .width(settingsWidth)
                    .wateryDockSurface(
                        enabled = liquidGlassEnabled,
                        backdrop = backdrop,
                        shape = settingsShape,
                        surfaceColor =
                            if (liquidGlassEnabled) {
                                settingsSurfaceColor.copy(alpha = if (isDarkTheme) 0.30f else 0.42f)
                            } else {
                                settingsSurfaceColor
                            },
                        compact = true,
                        chromaticAberration = true,
                        pressProgress = { settingsPressProgress },
                    ),
        ) {
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = settingsPressScale
                            scaleY = settingsPressScale
                        }
                        .clickable(
                            interactionSource = settingsInteractionSource,
                            indication = null,
                            role = Role.Button,
                        ) {
                            onItemClick()
                            if (isSettingsSelected) {
                                reloadDestinationIfNeeded(SettingsDestination::class)
                            } else {
                                selectedOrdinal = -1
                                navController.navigate(SettingsDestination) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                contentAlignment = Alignment.Center,
            ) {
                CompositionLocalProvider(LocalContentColor provides settingsContentColor) {
                    Icon(
                        imageVector = SimpIcons.Settings,
                        contentDescription = "Settings",
                        modifier =
                            Modifier
                                .size(24.dp)
                                .graphicsLayer {
                                    rotationZ = gearRotation
                                    scaleX = gearScale
                                    scaleY = gearScale
                                },
                    )
                }
            }
        }
    }
}

@Composable
private fun AppBottomDockItem(
    screen: BottomNavScreen,
    selected: Boolean,
    selectedWidth: Dp,
    labelStyle: androidx.compose.ui.text.TextStyle,
    backdrop: PlatformBackdrop,
    liquidGlassEnabled: Boolean,
    isDarkTheme: Boolean,
    onSelect: (BottomNavScreen) -> Unit,
) {
    val motionScheme = MaterialTheme.motionScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val pressScale by animateFloatAsState(
        targetValue =
            when {
                !isPressed -> 1f
                liquidGlassEnabled -> 1.06f
                else -> 0.92f
            },
        animationSpec = motionScheme.fastSpatialSpec(),
        label = "dockPressScale",
    )
    val pressProgress by animateFloatAsState(
        targetValue = if (isPressed) 1f else 0f,
        animationSpec = motionScheme.fastEffectsSpec(),
        label = "dockPressProgress",
    )
    val contentColor by animateColorAsState(
        targetValue =
            if (selected) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        animationSpec = motionScheme.fastEffectsSpec(),
        label = "dockContentColor",
    )

    val pillColor = MaterialTheme.colorScheme.primaryContainer
    val pillBackgroundColor by animateColorAsState(
        targetValue =
            if (selected) {
                pillColor
            } else {
                androidx.compose.ui.graphics.Color.Transparent
            },
        animationSpec = motionScheme.fastEffectsSpec(),
        label = "dockPillBackgroundColor",
    )

    // Coordinated item width animation: as one collapses from selectedWidth to 44dp,
    // the other expands from 44dp to selectedWidth with the exact same spec, ensuring
    // their sum is constant and eliminating 1px resize jitter completely.
    val itemWidth by animateDpAsState(
        targetValue = if (selected) selectedWidth else 44.dp,
        animationSpec = motionScheme.defaultSpatialSpec(),
        label = "dockItemWidth",
    )

    Box(
        modifier =
            Modifier
                .height(44.dp)
                .width(itemWidth)
                .wateryDockSurface(
                    enabled = liquidGlassEnabled && selected,
                    backdrop = backdrop,
                    shape = CircleShape,
                    surfaceColor =
                        if (liquidGlassEnabled && selected) {
                            pillColor.copy(alpha = if (isDarkTheme) 0.30f else 0.42f)
                        } else {
                            pillBackgroundColor
                        },
                    compact = true,
                    chromaticAberration = true,
                    pressProgress = { pressProgress },
                )
                .graphicsLayer {
                    scaleX = pressScale
                    scaleY = pressScale
                }
                .selectable(
                    selected = selected,
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Tab,
                ) { onSelect(screen) },
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxHeight().padding(horizontal = 8.dp),
        ) {
            CompositionLocalProvider(
                LocalContentColor provides contentColor,
                LocalNavigationTabSelected provides selected,
            ) {
                screen.icon()
            }
            AnimatedVisibility(
                visible = selected,
                enter =
                    fadeIn(animationSpec = motionScheme.fastEffectsSpec()) +
                        expandHorizontally(
                            animationSpec = motionScheme.defaultSpatialSpec(),
                            expandFrom = Alignment.Start,
                            clip = true,
                        ),
                exit =
                    fadeOut(animationSpec = motionScheme.fastEffectsSpec()) +
                        shrinkHorizontally(
                            animationSpec = motionScheme.defaultSpatialSpec(),
                            shrinkTowards = Alignment.Start,
                            clip = true,
                        ),
            ) {
                Text(
                    text = stringResource(screen.title),
                    style = labelStyle,
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    softWrap = false,
                    modifier = Modifier.padding(start = 4.dp),
                )
            }
        }
    }
}

private fun Modifier.wateryDockSurface(
    enabled: Boolean,
    backdrop: PlatformBackdrop,
    shape: Shape,
    surfaceColor: Color,
    compact: Boolean = false,
    chromaticAberration: Boolean = false,
    pressProgress: () -> Float = { 0f },
): Modifier {
    if (!enabled) return clip(shape).background(surfaceColor)

    return drawBackdrop(
        backdrop = backdrop,
        shape = { shape },
        effects = {
            val progress = pressProgress().coerceIn(0f, 1f)
            val blurRadius = if (compact) 4f + 2f * progress else 6f + 3f * progress
            val lensX = if (compact) 18f + 8f * progress else 30f + 10f * progress
            val lensY = if (compact) 14f + 8f * progress else 24f + 8f * progress
            vibrancy()
            blur(blurRadius.dp.toPx())
            lens(
                lensX.dp.toPx(),
                lensY.dp.toPx(),
                chromaticAberration = chromaticAberration,
            )
        },
        highlight = {
            Highlight.Default.copy(alpha = 0.38f + 0.34f * pressProgress().coerceIn(0f, 1f))
        },
        shadow = {
            Shadow(alpha = 0.18f + 0.18f * pressProgress().coerceIn(0f, 1f))
        },
        innerShadow = {
            val progress = pressProgress().coerceIn(0f, 1f)
            InnerShadow(
                radius = (8f + 5f * progress).dp,
                alpha = 0.30f + 0.32f * progress,
            )
        },
        layerBlock = {
            val scale = 1f + 0.018f * pressProgress().coerceIn(0f, 1f)
            scaleX = scale
            scaleY = scale
        },
        onDrawSurface = { drawRect(surfaceColor) },
    )
}
