package com.maxrave.simpmusic.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import com.maxrave.simpmusic.ui.icon.Settings
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.navigation.destination.home.AnalyticsDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.HomeDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.SettingsDestination
import com.maxrave.simpmusic.ui.navigation.destination.library.LibraryDestination
import com.maxrave.simpmusic.ui.navigation.destination.search.SearchDestination
import com.maxrave.simpmusic.ui.theme.typo
import org.jetbrains.compose.resources.stringResource
import simpmusic.composeapp.generated.resources.*
import kotlin.math.roundToInt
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
    showAnalyticsTab: Boolean = false,
    reloadDestinationIfNeeded: (KClass<*>) -> Unit = { _ -> },
    onItemClick: () -> Unit = {},
) {
    val currentBackStackEntry by navController.currentBackStackEntryAsState()

    val bottomNavScreens =
        remember(showAnalyticsTab) {
            listOfNotNull(
                BottomNavScreen.Home,
                BottomNavScreen.Search,
                BottomNavScreen.Library,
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
                else -> BottomNavScreen.Home.ordinal
            }
        )
    }

    // Resolve direction using the visible order. Settings sits beyond the last tab.
    var travel by rememberSaveable { mutableIntStateOf(1) }
    fun selectOrdinal(ordinal: Int) {
        if (ordinal == selectedOrdinal) return
        fun position(value: Int) = bottomNavScreens.indexOfFirst { it.ordinal == value }
            .let { if (it < 0) bottomNavScreens.size else it }
        travel = position(ordinal).compareTo(position(selectedOrdinal))
        selectedOrdinal = ordinal
    }

    // Keep optimistic state synchronized when destination changes from gestures or deep links
    LaunchedEffect(currentDestination, bottomNavScreens) {
        val matching = bottomNavScreens.firstOrNull { screen ->
            currentDestination?.hierarchy?.any { it.hasRoute(screen.destination::class) } == true
        }
        if (matching != null) {
            if (selectedOrdinal != matching.ordinal) {
                selectOrdinal(matching.ordinal)
            }
        } else if (currentDestination?.hierarchy?.any { it.hasRoute(SettingsDestination::class) } == true) {
            if (selectedOrdinal != -1) {
                selectOrdinal(-1)
            }
        }
    }

    val selectTab: (BottomNavScreen) -> Unit =
        remember(currentDestination, bottomNavScreens, reloadDestinationIfNeeded, navController, onItemClick) {
            { screen ->
                onItemClick()
                val isScreenSelected =
                    currentDestination?.hierarchy?.any {
                        it.hasRoute(screen.destination::class)
                    } == true
                if (isScreenSelected) {
                    reloadDestinationIfNeeded(screen.destination::class)
                } else {
                    // Immediate 0ms visual feedback on tap
                    selectOrdinal(screen.ordinal)
                    navController.navigate(screen.destination) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            }
        }

    // Cache typo once per composition — avoids re-allocating Typography on every item in the loop
    val labelStyle = typo().labelMedium
    val motionScheme = MaterialTheme.motionScheme

    // Uniform pill width across all tabs keeps the total dock width perfectly constant while switching
    val selectedItemWidth =
        when {
            bottomNavScreens.size <= 3 -> 112.dp
            bottomNavScreens.size == 4 -> 102.dp
            else -> 92.dp
        }

    Row(
        modifier = Modifier.wrapContentWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        // Main Navigation Dock Pill (Left)
        val dockHeight = 58.dp
        val dockOuterCorner = dockHeight / 2
        val dockCutCorner = 16.dp
        // A uniform inset keeps the selected pill concentric with both outer corners.
        val dockInset = 6.dp
        val dockItemHeight = dockHeight - dockInset * 2
        val dockCutInnerCorner = (dockCutCorner - dockInset).coerceAtLeast(0.dp)

        val mainDockShape =
            RoundedCornerShape(
                topStart = dockOuterCorner,
                bottomStart = dockOuterCorner,
                topEnd = dockCutCorner,
                bottomEnd = dockCutCorner,
            )

        Surface(
            shape = mainDockShape,
            color = MaterialTheme.colorScheme.surfaceContainer,
            shadowElevation = 0.dp,
            tonalElevation = 0.dp,
            modifier =
                Modifier
                    .wrapContentWidth()
                    .height(dockHeight)
                    .clip(mainDockShape),
        ) {
            val compactWidth = 44.dp
            val tabGap = 4.dp
            val selectedIndex = bottomNavScreens.indexOfFirst { it.ordinal == selectedOrdinal }
            val active = selectedIndex >= 0
            val targetIndex = if (active) selectedIndex else bottomNavScreens.lastIndex
            // Every tab before the destination is compact at rest. A single moving
            // layer follows that slot even when a tap interrupts the previous spring.
            val indicatorPosition = animateFloatAsState(
                targetValue = targetIndex.toFloat(),
                animationSpec = motionScheme.defaultSpatialSpec(),
                label = "dockIndicatorX",
            )
            val indicatorAlpha = animateFloatAsState(
                targetValue = if (active) 1f else 0f,
                animationSpec = motionScheme.fastEffectsSpec(),
                label = "dockIndicatorAlpha",
            )
            val endRadius by animateDpAsState(
                targetValue = if (targetIndex == bottomNavScreens.lastIndex) dockCutInnerCorner else dockItemHeight / 2,
                animationSpec = motionScheme.defaultSpatialSpec(),
                label = "dockIndicatorEndRadius",
            )
            val pillRadius = dockItemHeight / 2
            val indicatorColor = MaterialTheme.colorScheme.primaryContainer
            Box(Modifier.padding(dockInset)) {
                // Match the row without contributing to its measurement. Logical offsets
                // mirror in RTL and the inner clip preserves the 6dp inset on overshoot.
                Box(
                    Modifier.matchParentSize()
                        .clip(RoundedCornerShape(pillRadius, dockCutInnerCorner, dockCutInnerCorner, pillRadius)),
                ) {
                    val end = endRadius.coerceIn(dockCutInnerCorner, pillRadius)
                    Box(
                        Modifier.offset {
                            val step = compactWidth.roundToPx() + tabGap.roundToPx()
                            IntOffset((indicatorPosition.value * step).roundToInt(), 0)
                        }
                            .width(selectedItemWidth)
                            .fillMaxHeight()
                            .graphicsLayer { alpha = indicatorAlpha.value }
                            .background(indicatorColor, RoundedCornerShape(pillRadius, end, end, pillRadius)),
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(tabGap),
                ) {
                    bottomNavScreens.forEach { screen ->
                        val selected = selectedOrdinal == screen.ordinal
                        AppBottomDockItem(
                            screen = screen,
                            selected = selected,
                            movingToStart = travel < 0,
                            compactWidth = compactWidth,
                            itemHeight = dockItemHeight,
                            selectedWidth = selectedItemWidth,
                            labelStyle = labelStyle,
                            onSelect = selectTab,
                        )
                    }
                }
            }
        }

        // Settings Button Pill (Right) - Compact slice with smoothed cut edge & morph animation
        val isSettingsSelected = currentDestination?.hierarchy?.any { it.hasRoute(SettingsDestination::class) } == true
        val settingsInteractionSource = remember { MutableInteractionSource() }
        val isSettingsPressed by settingsInteractionSource.collectIsPressedAsState()

        val settingsPressScale by animateFloatAsState(
            targetValue = if (isSettingsPressed) 0.90f else 1.0f,
            animationSpec = motionScheme.fastSpatialSpec(),
            label = "settingsPressScale",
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
            targetValue = if (isSettingsSelected) 24.dp else dockCutCorner,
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

        Surface(
            shape =
                RoundedCornerShape(
                    topStart = settingsCutCorner,
                    bottomStart = settingsCutCorner,
                    topEnd = dockOuterCorner,
                    bottomEnd = dockOuterCorner,
                ),
            color = settingsSurfaceColor,
            shadowElevation = 0.dp,
            tonalElevation = 0.dp,
            modifier =
                Modifier
                    .height(dockHeight)
                    .width(settingsWidth),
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
                        ) {
                            onItemClick()
                            if (isSettingsSelected) {
                                reloadDestinationIfNeeded(SettingsDestination::class)
                            } else {
                                selectOrdinal(-1)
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
    movingToStart: Boolean,
    compactWidth: Dp,
    itemHeight: Dp,
    selectedWidth: Dp,
    labelStyle: androidx.compose.ui.text.TextStyle,
    onSelect: (BottomNavScreen) -> Unit,
) {
    val motionScheme = MaterialTheme.motionScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1.0f,
        animationSpec = motionScheme.fastSpatialSpec(),
        label = "dockPressScale",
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

    // Coordinated item width animation: as one collapses from selectedWidth to 44dp,
    // the other expands from 44dp to selectedWidth with the exact same spec, ensuring
    // their sum is constant and eliminating 1px resize jitter completely.
    val itemWidth by animateDpAsState(
        targetValue = if (selected) selectedWidth else compactWidth,
        animationSpec = motionScheme.defaultSpatialSpec(),
        label = "dockItemWidth",
    )

    Box(
        modifier =
            Modifier
                .height(itemHeight)
                .width(itemWidth)
                .clip(RoundedCornerShape(itemHeight / 2))
                .graphicsLayer {
                    scaleX = pressScale
                    scaleY = pressScale
                }
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                ) { onSelect(screen) },
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxHeight().padding(horizontal = 6.dp),
        ) {
            // Leave room for the icon pulse even while the label is entering from the end.
            Box(
                modifier = Modifier.width(32.dp).fillMaxHeight().clipToBounds(),
                contentAlignment = Alignment.Center,
            ) {
                CompositionLocalProvider(
                    LocalContentColor provides contentColor,
                    LocalNavigationTabSelected provides selected,
                ) {
                    screen.icon()
                }
            }
            AnimatedVisibility(
                modifier = Modifier.weight(1f, fill = false).clipToBounds(),
                visible = selected,
                enter =
                    fadeIn(
                        animationSpec =
                            tween(
                                durationMillis = 160,
                                delayMillis = 70,
                                easing = FastOutSlowInEasing,
                            ),
                    ) +
                        expandHorizontally(
                            animationSpec = motionScheme.defaultSpatialSpec(),
                            expandFrom = if (movingToStart) Alignment.End else Alignment.Start,
                            clip = true,
                        ),
                exit =
                    fadeOut(
                        animationSpec =
                            tween(
                                durationMillis = 80,
                                easing = FastOutLinearInEasing,
                            ),
                    ) +
                        shrinkHorizontally(
                            animationSpec = motionScheme.defaultSpatialSpec(),
                            shrinkTowards = if (movingToStart) Alignment.Start else Alignment.End,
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
                    modifier = Modifier.padding(start = 2.dp),
                )
            }
        }
    }
}
