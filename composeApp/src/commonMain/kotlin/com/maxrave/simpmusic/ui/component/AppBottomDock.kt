package com.maxrave.simpmusic.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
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
import androidx.compose.ui.graphics.graphicsLayer
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow
import com.maxrave.simpmusic.expect.ui.PlatformBackdrop
import com.maxrave.simpmusic.ui.theme.LocalIsDarkTheme
import com.maxrave.simpmusic.ui.theme.LocalLiquidGlassEnabled
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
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
import com.maxrave.simpmusic.ui.navigation.destination.library.MixForYouDestination
import com.maxrave.simpmusic.ui.navigation.destination.search.SearchDestination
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
    showAnalyticsTab: Boolean = false,
    showMixForYouTab: Boolean = false,
    backdrop: PlatformBackdrop? = null,
    liquidGlassEnabled: Boolean = LocalLiquidGlassEnabled.current,
    reloadDestinationIfNeeded: (KClass<*>) -> Unit = { _ -> },
    onItemClick: () -> Unit = {},
) {
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val isDarkTheme = LocalIsDarkTheme.current
    val isGlass = liquidGlassEnabled && backdrop != null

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

        val mainDockModifier =
            if (isGlass) {
                Modifier
                    .wrapContentWidth()
                    .height(58.dp)
                    .drawBackdrop(
                        backdrop = backdrop,
                        shape = { mainDockShape },
                        effects = {
                            vibrancy()
                            blur(16f.dp.toPx())
                            lens(14f.dp.toPx(), 20f.dp.toPx())
                        },
                        highlight = { Highlight.Default.copy(alpha = if (isDarkTheme) 0.35f else 0.65f) },
                        shadow = {
                            Shadow(
                                radius = 16.dp,
                                color = Color.Black.copy(alpha = if (isDarkTheme) 0.35f else 0.12f),
                            )
                        },
                        innerShadow = {
                            InnerShadow(
                                radius = 8.dp,
                                color = if (isDarkTheme) Color.White.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.25f),
                            )
                        },
                        onDrawSurface = {
                            val glassSurfaceColor =
                                if (isDarkTheme) {
                                    Color(0xFF141416).copy(alpha = 0.55f)
                                } else {
                                    Color(0xFFFAFAFA).copy(alpha = 0.60f)
                                }
                            drawRect(glassSurfaceColor)
                        },
                    )
                    .clip(mainDockShape)
            } else {
                Modifier
                    .wrapContentWidth()
                    .height(58.dp)
                    .clip(mainDockShape)
                    .background(MaterialTheme.colorScheme.surfaceContainer)
            }

        Box(
            modifier = mainDockModifier,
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
                        isGlass = isGlass,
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
        val isSettingsHovered by settingsInteractionSource.collectIsHoveredAsState()

        val settingsLiftY by animateDpAsState(
            targetValue = when {
                isSettingsPressed -> (-2).dp
                isSettingsHovered -> (-6).dp
                isSettingsSelected -> (-2).dp
                else -> 0.dp
            },
            animationSpec = motionScheme.defaultSpatialSpec(),
            label = "settingsLiftY",
        )

        val settingsScale by animateFloatAsState(
            targetValue = when {
                isSettingsPressed -> 0.94f
                isSettingsHovered -> 1.08f
                isSettingsSelected -> 1.03f
                else -> 1.0f
            },
            animationSpec = motionScheme.fastSpatialSpec(),
            label = "settingsScale",
        )

        val settingsUnselectedColor =
            if (isGlass) {
                if (isDarkTheme) Color.White.copy(alpha = 0.85f) else Color(0xFF1F1F1F).copy(alpha = 0.80f)
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }

        val settingsContentColor by animateColorAsState(
            targetValue =
                if (isSettingsSelected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    settingsUnselectedColor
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

        val glassSettingsTint =
            if (isSettingsSelected) {
                if (isDarkTheme) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.70f)
                } else {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)
                }
            } else {
                if (isDarkTheme) {
                    Color(0xFF141416).copy(alpha = 0.55f)
                } else {
                    Color(0xFFFAFAFA).copy(alpha = 0.60f)
                }
            }

        val settingsModifier =
            if (isGlass) {
                Modifier
                    .height(58.dp)
                    .width(settingsWidth)
                    .drawBackdrop(
                        backdrop = backdrop,
                        shape = { settingsShape },
                        effects = {
                            vibrancy()
                            blur(16f.dp.toPx())
                            lens(14f.dp.toPx(), 20f.dp.toPx())
                        },
                        highlight = { Highlight.Default.copy(alpha = if (isDarkTheme) 0.35f else 0.65f) },
                        shadow = {
                            Shadow(
                                radius = 16.dp,
                                color = Color.Black.copy(alpha = if (isDarkTheme) 0.35f else 0.12f),
                            )
                        },
                        innerShadow = {
                            InnerShadow(
                                radius = 8.dp,
                                color = if (isDarkTheme) Color.White.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.25f),
                            )
                        },
                        onDrawSurface = {
                            drawRect(glassSettingsTint)
                        },
                    )
                    .clip(settingsShape)
                    .then(
                        if (isSettingsSelected) {
                            Modifier.border(
                                BorderStroke(0.5.dp, Color.White.copy(alpha = if (isDarkTheme) 0.30f else 0.50f)),
                                settingsShape,
                            )
                        } else {
                            Modifier
                        },
                    )
            } else {
                Modifier
                    .height(58.dp)
                    .width(settingsWidth)
                    .clip(settingsShape)
                    .background(settingsSurfaceColor)
            }

        Box(
            modifier = settingsModifier
                .hoverable(interactionSource = settingsInteractionSource)
                .graphicsLayer {
                    translationY = settingsLiftY.toPx()
                    scaleX = settingsScale
                    scaleY = settingsScale
                },
        ) {
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .clickable(
                            interactionSource = settingsInteractionSource,
                            indication = null,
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
    backdrop: PlatformBackdrop? = null,
    isGlass: Boolean = false,
    isDarkTheme: Boolean = true,
    onSelect: (BottomNavScreen) -> Unit,
) {
    val motionScheme = MaterialTheme.motionScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()

    // Hover lift & elevation: lifts up smoothly (-6dp) on hover or select
    val liftY by animateDpAsState(
        targetValue = when {
            isPressed -> (-2).dp
            isHovered -> (-6).dp
            selected -> (-2).dp
            else -> 0.dp
        },
        animationSpec = motionScheme.defaultSpatialSpec(),
        label = "dockItemLiftY",
    )

    val scale by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.94f
            isHovered -> 1.08f
            selected -> 1.03f
            else -> 1.0f
        },
        animationSpec = motionScheme.fastSpatialSpec(),
        label = "dockItemScale",
    )

    val unselectedContentColor =
        if (isGlass) {
            if (isDarkTheme) Color.White.copy(alpha = 0.85f) else Color(0xFF1F1F1F).copy(alpha = 0.80f)
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        }

    val contentColor by animateColorAsState(
        targetValue =
            if (selected) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                unselectedContentColor
            },
        animationSpec = motionScheme.fastEffectsSpec(),
        label = "dockContentColor",
    )

    val pillColor =
        if (isGlass) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
        } else {
            MaterialTheme.colorScheme.primaryContainer
        }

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

    val itemShape = CircleShape
    val primaryContainerColor = MaterialTheme.colorScheme.primaryContainer

    // Selected item is an authentic Liquid Glass lens!
    val itemBaseModifier = if (isGlass && backdrop != null && selected) {
        Modifier
            .height(44.dp)
            .width(itemWidth)
            .drawBackdrop(
                backdrop = backdrop,
                shape = { itemShape },
                effects = {
                    vibrancy()
                    blur(8.dp.toPx())
                    lens(10.dp.toPx(), 16.dp.toPx(), chromaticAberration = true)
                },
                highlight = { Highlight.Default.copy(alpha = 0.85f) },
                shadow = { Shadow(radius = 8.dp, color = Color.Black.copy(alpha = 0.25f)) },
                innerShadow = { InnerShadow(radius = 4.dp, color = Color.White.copy(alpha = 0.45f)) },
                onDrawSurface = {
                    drawRect(primaryContainerColor.copy(alpha = 0.72f))
                }
            )
            .clip(itemShape)
            .border(
                BorderStroke(0.5.dp, Color.White.copy(alpha = if (isDarkTheme) 0.50f else 0.70f)),
                itemShape
            )
    } else if (isGlass && isHovered && !selected) {
        Modifier
            .height(44.dp)
            .width(itemWidth)
            .clip(itemShape)
            .background(Color.White.copy(alpha = if (isDarkTheme) 0.12f else 0.20f))
            .border(
                BorderStroke(0.5.dp, Color.White.copy(alpha = if (isDarkTheme) 0.30f else 0.45f)),
                itemShape
            )
    } else {
        val itemBorder = if (isGlass && selected) {
            BorderStroke(0.5.dp, Color.White.copy(alpha = if (isDarkTheme) 0.35f else 0.50f))
        } else {
            null
        }
        Modifier
            .height(44.dp)
            .width(itemWidth)
            .clip(itemShape)
            .background(pillBackgroundColor)
            .then(
                if (itemBorder != null) {
                    Modifier.border(itemBorder, itemShape)
                } else {
                    Modifier
                }
            )
    }

    Box(
        modifier =
            itemBaseModifier
                .hoverable(interactionSource = interactionSource)
                .graphicsLayer {
                    translationY = liftY.toPx()
                    scaleX = scale
                    scaleY = scale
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
