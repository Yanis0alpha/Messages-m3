package com.anindra.messages.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.anindra.messages.ui.theme.LocalReduceMotion
import com.anindra.messages.ui.theme.Motion
import com.anindra.messages.ui.theme.motionSpring
import com.anindra.messages.ui.theme.motionTween

private const val PIN_HINT_MARKERS = 4
private const val MAX_PIN_MARKERS = 16

/** Password input that obscures each digit with a position-based expressive shape, never a glyph. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun ExpressivePinField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    isError: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val reduceMotion = LocalReduceMotion.current
    val markerScaleSpec = remember(reduceMotion) {
        motionSpring<Float>(
            reduceMotion = reduceMotion,
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        )
    }
    val markerOffsetSpec = remember(reduceMotion) {
        motionSpring<IntOffset>(
            reduceMotion = reduceMotion,
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        )
    }
    val markerSizeSpec = remember(reduceMotion) {
        motionSpring<IntSize>(
            reduceMotion = reduceMotion,
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        )
    }
    val markerFadeSpec = remember(reduceMotion) {
        motionTween<Float>(
            reduceMotion = reduceMotion,
            durationMs = Motion.DURATION_SHORT4,
            easing = Motion.emphasizedDecelerate(reduceMotion)
        )
    }
    val markerExitSpec = remember(reduceMotion) {
        motionTween<Float>(
            reduceMotion = reduceMotion,
            durationMs = Motion.DURATION_SHORT4,
            easing = Motion.emphasizedAccelerate(reduceMotion)
        )
    }
    val fieldShape = RoundedCornerShape(18.dp)
    val borderColor = when {
        isError -> MaterialTheme.colorScheme.error
        focused -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outline
    }
    val labelColor = when {
        isError -> MaterialTheme.colorScheme.error
        focused -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val markerColors = listOf(
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.secondary,
        MaterialTheme.colorScheme.tertiary,
        MaterialTheme.colorScheme.inversePrimary
    )
    val markerShapes = listOf(
        MaterialShapes.Cookie7Sided,
        MaterialShapes.Sunny,
        MaterialShapes.Clover8Leaf,
        MaterialShapes.Arch,
        MaterialShapes.Cookie9Sided,
        MaterialShapes.Cookie12Sided
    )

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.Transparent),
        cursorBrush = SolidColor(Color.Transparent),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        visualTransformation = PasswordVisualTransformation(),
        interactionSource = interactionSource,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp),
        decorationBox = { innerTextField ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, borderColor, fieldShape)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                // Keep the real password editor in the tree for focus, IME and accessibility.
                Box(Modifier.matchParentSize().alpha(0f)) {
                    innerTextField()
                }
                Column {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = labelColor
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val enteredCount = value.length.coerceAtMost(MAX_PIN_MARKERS)
                        val visibleSlotCount = maxOf(PIN_HINT_MARKERS, enteredCount)
                        repeat(MAX_PIN_MARKERS) { index ->
                            AnimatedVisibility(
                                visible = index < visibleSlotCount,
                                enter = fadeIn(markerFadeSpec) +
                                    scaleIn(
                                        initialScale = 0.25f,
                                        animationSpec = markerScaleSpec
                                    ) +
                                    expandHorizontally(
                                        expandFrom = Alignment.Start,
                                        animationSpec = markerSizeSpec
                                    ),
                                exit = fadeOut(markerExitSpec) +
                                    scaleOut(
                                        targetScale = 0.45f,
                                        animationSpec = markerExitSpec
                                    ) +
                                    shrinkHorizontally(
                                        shrinkTowards = Alignment.Start,
                                        animationSpec = markerSizeSpec
                                    )
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (index > 0) Spacer(Modifier.size(3.dp))
                                    val markerShape = markerShapes[
                                        index % markerShapes.size
                                    ].toShape()
                                    ExpressivePinMarker(
                                        filled = index < enteredCount,
                                        shape = markerShape,
                                        color = markerColors[index % markerColors.size],
                                        scaleSpec = markerScaleSpec,
                                        offsetSpec = markerOffsetSpec,
                                        fadeSpec = markerFadeSpec,
                                        exitSpec = markerExitSpec
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    )
}

/** Kept outside the marker Row so the non-Row AnimatedVisibility overload is unambiguous. */
@Composable
private fun ExpressivePinMarker(
    filled: Boolean,
    shape: Shape,
    color: Color,
    scaleSpec: FiniteAnimationSpec<Float>,
    offsetSpec: FiniteAnimationSpec<IntOffset>,
    fadeSpec: FiniteAnimationSpec<Float>,
    exitSpec: FiniteAnimationSpec<Float>
) {
    Box(
        modifier = Modifier.size(14.dp),
        contentAlignment = Alignment.Center
    ) {
        // The outline is only an empty-slot preview. Removing it as soon as a digit exists avoids
        // a hollow rim showing through the animated Material shape.
        if (!filled) {
            Surface(
                modifier = Modifier.matchParentSize(),
                shape = shape,
                color = Color.Transparent,
                border = BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant
                )
            ) {}
        }
        AnimatedVisibility(
            visible = filled,
            modifier = Modifier.matchParentSize(),
            enter = fadeIn(fadeSpec) +
                scaleIn(
                    initialScale = 0.18f,
                    animationSpec = scaleSpec
                ) +
                slideInVertically(
                    initialOffsetY = { height -> height / 2 },
                    animationSpec = offsetSpec
                ),
            exit = fadeOut(exitSpec) +
                scaleOut(
                    targetScale = 0.35f,
                    animationSpec = exitSpec
                ) +
                slideOutVertically(
                    targetOffsetY = { height -> -height / 3 },
                    animationSpec = offsetSpec
                )
        ) {
            // AnimatedVisibility must own the 14 dp bounds. A matchParentSize child alone does not
            // contribute measurement and produced a tiny, apparently unfilled marker.
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = shape,
                color = color
            ) {}
        }
    }
}
