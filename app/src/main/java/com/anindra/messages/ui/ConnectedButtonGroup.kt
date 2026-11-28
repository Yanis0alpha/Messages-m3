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
import androidx.compose.ui.graphics.TransformOrigin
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
    private const val PRESSED_GROWTH = PRESSED_HORIZONTAL_SCALE - 1f

    fun horizontalScale(index: Int, count: Int, pressedIndex: Int): Float = when {
        pressedIndex < 0 || count <= 1 -> 1f
        index == pressedIndex -> PRESSED_HORIZONTAL_SCALE
        else -> 1f - PRESSED_GROWTH / (count - 1)
    }

    /**
     * Keep the group's outside edges still: a right-hand press grows left while
     * every button before it yields left, and the inverse happens from the left.
     */
    fun pivotFraction(index: Int, count: Int, pressedIndex: Int): Float = when {
        pressedIndex < 0 -> 0.5f
        index < pressedIndex -> 0f
        index > pressedIndex -> 1f
        index == 0 -> 0f
        index == count - 1 -> 1f
        else -> 0.5f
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
    count: Int,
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
        targetValue = ExpressiveButtonGroupMotion.horizontalScale(
            index,
            count,
            state.pressedIndex
        ),
        animationSpec = motionSpring(reduceMotion),
        label = "expressiveButtonGroupHorizontalScale"
    )
    val pivotFraction = ExpressiveButtonGroupMotion.pivotFraction(
        index,
        count,
        state.pressedIndex
    )

    return this
        .graphicsLayer {
            scaleX = horizontalScale
            transformOrigin = TransformOrigin(
                pivotFractionX = pivotFraction,
                pivotFractionY = 0.5f
            )
        }
        .zIndex(if (state.pressedIndex == index) 2f else 0f)
}
