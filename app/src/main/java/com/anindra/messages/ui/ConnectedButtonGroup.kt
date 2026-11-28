package com.anindra.messages.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.zIndex
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.anindra.messages.ui.theme.LocalReduceMotion
import com.anindra.messages.ui.theme.motionSpring

internal object ConnectedButtonGroupLayout {
    val HEIGHT = 40.dp
    val MIN_WIDTH = 48.dp
    val GAP = 2.dp
    val OUTER_CORNER = 20.dp
    val INNER_CORNER = 8.dp
    val PRESSED_INNER_CORNER = 4.dp

    fun startCorner(
        index: Int,
        count: Int,
        selected: Boolean,
        pressed: Boolean = false
    ): Dp = when {
        selected || count == 1 || index == 0 -> OUTER_CORNER
        pressed -> PRESSED_INNER_CORNER
        else -> INNER_CORNER
    }

    fun endCorner(
        index: Int,
        count: Int,
        selected: Boolean,
        pressed: Boolean = false
    ): Dp = when {
        selected || count == 1 || index == count - 1 -> OUTER_CORNER
        pressed -> PRESSED_INNER_CORNER
        else -> INNER_CORNER
    }
}

/** Scale targets shared by every connected, segmented and split button group. */
internal object ExpressiveButtonGroupMotion {
    const val PRESSED_HORIZONTAL_SCALE = 1.08f
    const val PRESSED_VERTICAL_SCALE = 1.04f
    const val SIBLING_HORIZONTAL_SCALE = 0.94f
    const val SIBLING_VERTICAL_SCALE = 0.98f

    fun horizontalScale(index: Int, pressedIndex: Int): Float = when {
        pressedIndex < 0 -> 1f
        index == pressedIndex -> PRESSED_HORIZONTAL_SCALE
        else -> SIBLING_HORIZONTAL_SCALE
    }

    fun verticalScale(index: Int, pressedIndex: Int): Float = when {
        pressedIndex < 0 -> 1f
        index == pressedIndex -> PRESSED_VERTICAL_SCALE
        else -> SIBLING_VERTICAL_SCALE
    }
}

@Stable
internal class ExpressiveButtonGroupState internal constructor() {
    var pressedIndex by mutableIntStateOf(-1)
        private set

    internal fun updatePressed(index: Int, pressed: Boolean) {
        if (pressed) {
            pressedIndex = index
        } else if (pressedIndex == index) {
            pressedIndex = -1
        }
    }
}

@Composable
internal fun rememberExpressiveButtonGroupState(): ExpressiveButtonGroupState =
    remember { ExpressiveButtonGroupState() }

/**
 * The pressed item expands while its siblings yield, then every item springs
 * back to its original size on release. Scaling keeps group layout stable.
 */
@Composable
internal fun Modifier.expressiveButtonGroupItem(
    state: ExpressiveButtonGroupState,
    index: Int,
    pressed: Boolean
): Modifier {
    LaunchedEffect(state, index, pressed) {
        state.updatePressed(index, pressed)
    }
    DisposableEffect(state, index) {
        onDispose { state.updatePressed(index, false) }
    }

    val reduceMotion = LocalReduceMotion.current
    val horizontalScale by animateFloatAsState(
        targetValue = ExpressiveButtonGroupMotion.horizontalScale(index, state.pressedIndex),
        animationSpec = motionSpring(reduceMotion),
        label = "expressiveButtonGroupHorizontalScale"
    )
    val verticalScale by animateFloatAsState(
        targetValue = ExpressiveButtonGroupMotion.verticalScale(index, state.pressedIndex),
        animationSpec = motionSpring(reduceMotion),
        label = "expressiveButtonGroupVerticalScale"
    )

    return this
        .graphicsLayer {
            scaleX = horizontalScale
            scaleY = verticalScale
        }
        .zIndex(if (state.pressedIndex == index) 2f else 0f)
}
