package com.maxrave.simpmusic.ui.component.expressive

import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.contentColorFor
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Material 3 Expressive motion tokens and animation values for Bottom Sheets,
 * verified from Android and Compose Material 3 sources:
 *
 * - Show: Spatial default spring (Standard: 700 / 0.9, Expressive: 380 / 0.8)
 * - Hide / Dismiss: Fast effects spring (3800 / 1.0, critically damped, no overshoot)
 * - Settle on drag release: Spatial default spring (or 300ms cubic-bezier(0.4, 0, 0.2, 1))
 * - Scrim: Black with 0.32 alpha (#000000 @ 32%), faded with 1600 / 1.0 effects spring
 * - Top corners: Extra-Large Top (28dp resting); morphs to 0dp when fully expanded
 * - Dimensions: Max width 640dp, container surfaceContainerLow, elevation Level 1
 * - Drag handle: 32dp x 4dp with 48dp minimum accessible touch area
 */
object ExpressiveSheetTokens {
    /** Black scrim with 0.32 alpha (#000000 @ 32%) */
    val ScrimColor: Color = Color.Black.copy(alpha = 0.32f)

    /** Top corner radius for standard resting/partially expanded bottom sheet */
    val CornerRadius: Dp = 28.dp

    /** Extra-Large Top shape (28dp top corners) */
    val Shape: Shape = RoundedCornerShape(topStart = CornerRadius, topEnd = CornerRadius)

    /** Max sheet width for large screens/tablets/desktop */
    val MaxWidth: Dp = 640.dp

    /** Drag handle dimensions (32dp x 4dp with 48dp minimum accessible touch area) */
    val DragHandleWidth: Dp = 32.dp
    val DragHandleHeight: Dp = 4.dp
    val DragHandleTouchTarget: Dp = 48.dp

    // --- Spatial Springs (Position & Bounds) ---

    /** Spatial Default Expressive spring (Stiffness 380, Damping 0.8) - Show & Settle */
    fun <T> spatialDefaultExpressive(): SpringSpec<T> =
        spring(
            dampingRatio = 0.8f,
            stiffness = 380f,
        )

    /** Spatial Default Standard spring (Stiffness 700, Damping 0.9) - Crisp, minimal overshoot */
    fun <T> spatialDefaultStandard(): SpringSpec<T> =
        spring(
            dampingRatio = 0.9f,
            stiffness = 700f,
        )

    /** Spatial Fast Expressive spring (Stiffness 800, Damping 0.6) */
    fun <T> spatialFastExpressive(): SpringSpec<T> =
        spring(
            dampingRatio = 0.6f,
            stiffness = 800f,
        )

    /** Spatial Slow Expressive spring (Stiffness 200, Damping 0.8) */
    fun <T> spatialSlowExpressive(): SpringSpec<T> =
        spring(
            dampingRatio = 0.8f,
            stiffness = 200f,
        )

    // --- Effects Springs (Opacity & Dismiss) ---

    /** Fast Effects spring (Stiffness 3800, Damping 1.0) - Dismiss / Hide with zero overshoot */
    fun <T> effectsFast(): SpringSpec<T> =
        spring(
            dampingRatio = 1.0f,
            stiffness = 3800f,
        )

    /** Effects Scrim Fade spring (Stiffness 1600, Damping 1.0) */
    fun <T> effectsScrimFade(): SpringSpec<T> =
        spring(
            dampingRatio = 1.0f,
            stiffness = 1600f,
        )
}

/**
 * Standard Expressive drag handle matching M3 specs:
 * 32dp x 4dp rounded pill in [onSurfaceVariant] centered inside a 48dp touch target box.
 */
@Composable
fun ExpressiveDragHandle(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
    width: Dp = ExpressiveSheetTokens.DragHandleWidth,
    height: Dp = ExpressiveSheetTokens.DragHandleHeight,
    touchTargetHeight: Dp = ExpressiveSheetTokens.DragHandleTouchTarget,
) {
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .height(touchTargetHeight)
                .semantics { contentDescription = "Drag handle" },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier =
                Modifier
                    .size(width = width, height = height)
                    .clip(CircleShape)
                    .background(color),
        )
    }
}

/**
 * Material 3 Expressive Modal Bottom Sheet adhering to verified Compose / Android motion tokens:
 * - Scrim: Black 0.32 alpha
 * - Shape: Extra-Large Top (28dp)
 * - Container: surfaceContainerLow
 * - Centered max width: 640dp
 * - Drag Handle: 32x4dp with 48dp touch target
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpressiveModalBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState(),
    shape: Shape = ExpressiveSheetTokens.Shape,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    contentColor: Color = contentColorFor(containerColor),
    scrimColor: Color = ExpressiveSheetTokens.ScrimColor,
    dragHandle: @Composable (() -> Unit)? = { ExpressiveDragHandle() },
    contentWindowInsets: @Composable () -> WindowInsets = { WindowInsets(0, 0, 0, 0) },
    content: @Composable ColumnScope.() -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier.widthIn(max = ExpressiveSheetTokens.MaxWidth),
        sheetState = sheetState,
        shape = shape,
        containerColor = containerColor,
        contentColor = contentColor,
        scrimColor = scrimColor,
        dragHandle = dragHandle,
        contentWindowInsets = contentWindowInsets,
        content = content,
    )
}
