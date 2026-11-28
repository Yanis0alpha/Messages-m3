package com.anindra.messages.ui

import android.graphics.RenderEffect as AndroidRenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.anindra.messages.data.BackdropBlurEngine
import dev.chrisbanes.haze.ExperimentalHazeApi
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeInputSharing
import dev.chrisbanes.haze.HazePerformanceMode
import dev.chrisbanes.haze.HazeSourceRetention
import dev.chrisbanes.haze.HazeSourceSelection
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.glass.GlassStyle
import dev.chrisbanes.haze.glass.OpticalSizeValue
import dev.chrisbanes.haze.glass.hazeGlass
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.BlurDefaults
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.drawBackdrop
import top.yukonga.miuix.kmp.blur.effect
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.blur.textureBlurEffect

/** Shared layer ordering for same-frame backdrop composition. */
private const val HAZE_NOISE_FACTOR = 0.0045f

/** Copies an already processed source into a clipped card without paying for a second blur pass. */
private val HazeSourceCopyStyle = HazeBlurStyle {
    blurEnabled(true)
    blurRadius(0.dp)
    noiseFactor(0f)
}

internal object DynamicBackdropLayer {
    const val BACKGROUND = 0f
    // Settings processes its static expressive background once; moving cards only sample it.
    const val SETTINGS_BLURRED_BACKGROUND = 0.5f
    const val SETTINGS_CARD = 0.75f
    const val CONTENT = 1f
    const val FLOATING_CONTENT = 2f
    const val HEADER = 3f
    const val NAVIGATION = 4f
    const val SHEET = 5f
    // Chat chrome is not part of either source: floating pills sample the clean page underneath
    // instead of re-blurring toolbar text and producing halos around the first menu rows.
    const val SHEET_BACKGROUND = 5.5f
    const val SHEET_CONTENT = 6f
    const val SHEET_FLOATING_CONTENT = 7f
}

private data class DynamicBackdropSource(
    val layer: Float,
    val backdrop: LayerBackdrop,
    val order: Long
)

@Stable
private class DynamicBackdropGraph {
    private val movingOwners = mutableStateMapOf<Any, Unit>()
    private val sources = mutableMapOf<Any, DynamicBackdropSource>()
    private val sourceCache = mutableMapOf<Float, Pair<Int, List<LayerBackdrop>>>()
    private val backdropCache = mutableMapOf<Float, Backdrop>()
    private var nextSourceOrder = 0L
    private var sourceRevisionState by mutableIntStateOf(0)

    var motionFrame by mutableIntStateOf(0)
        private set

    val motionActive: Boolean get() = movingOwners.isNotEmpty()
    val sourceRevision: Int get() = sourceRevisionState

    fun setMoving(owner: Any, moving: Boolean) {
        if (moving) movingOwners[owner] = Unit else movingOwners.remove(owner)
    }

    fun advanceMotionFrame() {
        motionFrame = if (motionFrame == Int.MAX_VALUE) 0 else motionFrame + 1
    }

    fun registerSource(owner: Any, layer: Float, backdrop: LayerBackdrop) {
        val current = sources[owner]
        if (current?.layer == layer && current.backdrop === backdrop) return
        nextSourceOrder += 1L
        sources[owner] = DynamicBackdropSource(layer, backdrop, nextSourceOrder)
        invalidateSources()
    }

    fun unregisterSource(owner: Any) {
        if (sources.remove(owner) != null) invalidateSources()
    }

    fun backdropBelow(layer: Float): Backdrop = backdropCache.getOrPut(layer) {
        RegisteredBackdrop(this, layer)
    }

    fun sourcesBelow(layer: Float): List<LayerBackdrop> {
        val revision = sourceRevisionState
        sourceCache[layer]?.takeIf { it.first == revision }?.let { return it.second }
        // Every attachment owns a separate graphics layer. Sorting by attachment order preserves
        // the real screen stack: the always-composed inbox stays below Settings or a chat route,
        // while two-pane sources retain their own non-overlapping window coordinates.
        val selected = sources.values.asSequence()
            .filter { source ->
                when (layer) {
                    DynamicBackdropLayer.SHEET_FLOATING_CONTENT ->
                        source.layer <= DynamicBackdropLayer.SHEET_CONTENT &&
                            source.layer != DynamicBackdropLayer.SETTINGS_BLURRED_BACKGROUND
                    DynamicBackdropLayer.SETTINGS_CARD ->
                        source.layer == DynamicBackdropLayer.SETTINGS_BLURRED_BACKGROUND
                    else ->
                        source.layer < layer &&
                            source.layer != DynamicBackdropLayer.SETTINGS_BLURRED_BACKGROUND
                }
            }
            .sortedBy { it.order }
            .map { it.backdrop }
            .toList()
        sourceCache[layer] = revision to selected
        return selected
    }

    private fun invalidateSources() {
        sourceCache.clear()
        sourceRevisionState = if (sourceRevisionState == Int.MAX_VALUE) {
            0
        } else {
            sourceRevisionState + 1
        }
    }
}

/**
 * Draws the currently attached sources into one effect. Adapted from BakaSU Manager's Apache-2.0
 * CombinedBackdrop approach: each owner keeps its own graphics layer and live coordinates, so two
 * simultaneously composed routes can never overwrite one another's sampled texture.
 */
private class RegisteredBackdrop(
    private val graph: DynamicBackdropGraph,
    private val consumerLayer: Float
) : Backdrop {
    override val isCoordinatesDependent: Boolean = true
    override val offsetResidualX: Float
        get() = graph.sourcesBelow(consumerLayer).firstOrNull()?.offsetResidualX ?: 0f
    override val offsetResidualY: Float
        get() = graph.sourcesBelow(consumerLayer).firstOrNull()?.offsetResidualY ?: 0f
    override val backdropCoordinates: LayoutCoordinates?
        get() = graph.sourcesBelow(consumerLayer).firstOrNull()?.backdropCoordinates

    override fun DrawScope.drawBackdrop(
        density: Density,
        coordinates: LayoutCoordinates?,
        layerBlock: (GraphicsLayerScope.() -> Unit)?,
        downscaleFactor: Float
    ) {
        graph.sourcesBelow(consumerLayer).forEach { backdrop ->
            with(backdrop) {
                drawBackdrop(density, coordinates, layerBlock, downscaleFactor)
            }
        }
    }
}

private val LocalDynamicBackdropGraph = staticCompositionLocalOf<DynamicBackdropGraph?> { null }

/** Texture is the validated default; the remaining engines are explicit user choices. */
internal val LocalBackdropBlurEngine = staticCompositionLocalOf {
    BackdropBlurEngine.TEXTURE
}

/** Haze shares the same source graph semantics as the existing miuix pipelines. */
internal val LocalBackdropHazeState = staticCompositionLocalOf<HazeState?> { null }

/**
 * One shared, hardware-accelerated source graph for all translucent surfaces.
 *
 * Changing [engineKey] disposes the complete old renderer tree before attaching the new one. Haze
 * and miuix keep different native layer types; mutating them in place while a modal sheet is drawing
 * can leave one frame wired to a disposed layer and crash the render thread.
 */
@Composable
internal fun DynamicBackdropHost(
    engineKey: Any? = Unit,
    content: @Composable () -> Unit
) {
    key(engineKey) {
        DynamicBackdropHostContent(content)
    }
}

@Composable
private fun DynamicBackdropHostContent(content: @Composable () -> Unit) {
    val hazeState = rememberHazeState()

    // The miuix dependency's manifest starts at API 33. Haze remains available on Android 10-12,
    // where its own renderer chooses the best supported fallback without initialising miuix.
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        CompositionLocalProvider(LocalBackdropHazeState provides hazeState, content = content)
        return
    }

    val graph = remember { DynamicBackdropGraph() }
    // Scrollers and draggable sheets are commonly translated as cached graphics layers. Refresh
    // only while one is moving so the sampled coordinates follow the current frame, then go idle.
    LaunchedEffect(graph) {
        snapshotFlow { graph.motionActive }.collectLatest { active ->
            if (!active) return@collectLatest
            while (true) {
                withFrameNanos { }
                graph.advanceMotionFrame()
            }
        }
    }
    CompositionLocalProvider(
        LocalDynamicBackdropGraph provides graph,
        LocalBackdropHazeState provides hazeState,
        content = content
    )
}

/** Keeps live glass aligned while a scroll or sheet offset is changing, then fully suspends. */
@Composable
internal fun DynamicBackdropMotionTracker(
    settleDelayMillis: Long = 80L,
    position: () -> Any?
) {
    val blurEngine = LocalBackdropBlurEngine.current
    if (blurEngine == BackdropBlurEngine.HAZE_BLUR ||
        blurEngine == BackdropBlurEngine.LIQUID_GLASS
    ) {
        // Haze owns source/effect geometry invalidation. Driving the miuix frame clock as well
        // forced every Glass node to redraw continuously during scroll and tanked frame rate.
        return
    }
    val graph = LocalDynamicBackdropGraph.current
    val owner = remember(graph) { Any() }
    val currentPosition by rememberUpdatedState(position)

    LaunchedEffect(graph, owner) {
        if (graph == null) return@LaunchedEffect
        var initial = true
        snapshotFlow { currentPosition() }.collectLatest {
            // Establish the laid-out resting position without waking HWUI. Only later changes are
            // movement; this also avoids a synthetic burst for every tracker during app startup.
            if (initial) {
                initial = false
                return@collectLatest
            }
            // Keep one frame-synchronised refresh loop alive through drags and flings. The graph,
            // not each moving owner, advances the tick so concurrent motions still emit once/frame.
            graph.setMoving(owner, true)
            delay(settleDelayMillis)
            graph.setMoving(owner, false)
        }
    }
    DisposableEffect(graph, owner) {
        onDispose { graph?.setMoving(owner, false) }
    }
}

/** Records this layer once for all higher glass surfaces, without root-view bitmap capture. */
@OptIn(ExperimentalHazeApi::class)
internal fun Modifier.dynamicBackdropSource(
    layer: Float,
    followMotion: Boolean = false
): Modifier = composed {
    val blurEngine = LocalBackdropBlurEngine.current
    val hazeState = LocalBackdropHazeState.current
    val usesHaze = hazeState != null &&
        (blurEngine == BackdropBlurEngine.HAZE_BLUR ||
            blurEngine == BackdropBlurEngine.LIQUID_GLASS)
    val sourceModifier = if (usesHaze) {
        val sharing = if (
            blurEngine == BackdropBlurEngine.HAZE_BLUR &&
            (layer == DynamicBackdropLayer.SHEET_BACKGROUND ||
                layer == DynamicBackdropLayer.SHEET_CONTENT)
        ) {
            // Haze documents that Auto switches allocation and clipping as the consumer count
            // crosses one/two. Staggered menu pills cross that threshold while appearing, so keep
            // this short-lived source on the stable default path instead of changing mid-reveal.
            HazeInputSharing.Never
        } else {
            // Settings lists have many persistent consumers and benefit from one shared replay.
            HazeInputSharing.Auto
        }
        this.hazeSource(
            state = requireNotNull(hazeState),
            zIndex = layer,
            inputSharing = sharing
        )
    } else {
        this
    }
    if (usesHaze) {
        // Haze tracks captured-source geometry itself; the miuix frame tick only adds duplicate work.
        return@composed sourceModifier
    }

    // miuix-blur uses Android RuntimeShader, just as BakaSU Manager does.
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return@composed sourceModifier
    val graph = LocalDynamicBackdropGraph.current ?: return@composed sourceModifier
    val owner = remember(graph) { Any() }
    val backdrop = rememberLayerBackdrop(onDraw = { drawContent() })
    DisposableEffect(graph, owner, layer, backdrop) {
        graph.registerSource(owner, layer, backdrop)
        onDispose { graph.unregisterSource(owner) }
    }
    val refreshed = if (followMotion) {
        sourceModifier.drawWithContent {
            graph.motionFrame
            drawContent()
        }
    } else {
        sourceModifier
    }
    refreshed.layerBackdrop(backdrop)
}

/** Samples every lower layer with the selected app-wide backdrop engine. */
internal fun Modifier.dynamicBackdropEffect(
    blurRadius: Dp = 25.dp,
    layer: Float = DynamicBackdropLayer.CONTENT,
    followMotion: Boolean = false,
    shape: Shape? = null
): Modifier = composed {
    val blurEngine = LocalBackdropBlurEngine.current
    val hazeState = LocalBackdropHazeState.current
    if (hazeState != null &&
        (blurEngine == BackdropBlurEngine.HAZE_BLUR ||
            blurEngine == BackdropBlurEngine.LIQUID_GLASS)
    ) {
        val selection = remember(layer) {
            HazeSourceSelection.All.where { source ->
                when (layer) {
                    DynamicBackdropLayer.SHEET_FLOATING_CONTENT ->
                        source.zIndex <= DynamicBackdropLayer.SHEET_CONTENT &&
                            source.zIndex != DynamicBackdropLayer.SETTINGS_BLURRED_BACKGROUND
                    DynamicBackdropLayer.SETTINGS_CARD ->
                        source.zIndex == DynamicBackdropLayer.SETTINGS_BLURRED_BACKGROUND
                    else ->
                        source.zIndex < layer &&
                            source.zIndex != DynamicBackdropLayer.SETTINGS_BLURRED_BACKGROUND
                }
            }
        }
        val input = remember(hazeState, selection) {
            HazeInput.Sources(
                state = hazeState,
                selection = selection,
                retention = HazeSourceRetention.ClearWhenUnavailable
            )
        }
        val roundedShape = shape as? RoundedCornerShape
        val hazeModifier = when (blurEngine) {
            BackdropBlurEngine.HAZE_BLUR -> {
                val style = remember(blurRadius) {
                    HazeBlurStyle {
                        // A zero-radius effect still copies the pre-blurred Settings source into
                        // each card. Skipping the modifier made those cards show only their tint.
                        blurEnabled(true)
                        blurRadius(blurRadius)
                        noiseFactor(if (blurRadius.value > 0f) HAZE_NOISE_FACTOR else 0f)
                    }
                }
                this.hazeBlur(
                    input = input,
                    style = style,
                    // Haze's documented workaround for downscaled edge leaks is Quality. The menu
                    // pills are small, so full-resolution blur fixes bright seams cheaply while
                    // larger surfaces retain the balanced default profile.
                    performanceMode = if (
                        layer == DynamicBackdropLayer.SHEET_FLOATING_CONTENT
                    ) {
                        HazePerformanceMode.Quality
                    } else {
                        HazePerformanceMode.Default
                    },
                    expandLayerBounds = blurRadius.value > 0f
                )
            }
            BackdropBlurEngine.LIQUID_GLASS -> {
                if (layer == DynamicBackdropLayer.SETTINGS_CARD) {
                    // Settings already owns one full-screen refractive Glass pass. Copying that
                    // prepared source avoids one expensive runtime shader for every visible row.
                    this.hazeBlur(
                        input = input,
                        style = HazeSourceCopyStyle,
                        performanceMode = HazePerformanceMode.Performance,
                        expandLayerBounds = false
                    )
                } else {
                    val style = remember(roundedShape) {
                        GlassStyle.regular.then {
                            if (roundedShape != null) this.shape(roundedShape)
                            optics {
                                copy(
                                    blurRadius = OpticalSizeValue.Fixed(12.dp),
                                    refractionDisplacement = 32.dp
                                )
                            }
                        }
                    }
                    // Unlike a tinted imitation, hazeGlass refracts captured lower-layer pixels.
                    // Performance mode keeps scrolling viable on mid-range devices.
                    this.hazeGlass(
                        input = input,
                        style = style,
                        performanceMode = HazePerformanceMode.Performance
                    )
                }
            }
            else -> this
        }
        // Haze invalidates moving source coordinates without the miuix motion clock.
        return@composed hazeModifier
    }

    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return@composed this
    val graph = LocalDynamicBackdropGraph.current ?: return@composed this
    val backdrop = remember(graph, layer) { graph.backdropBelow(layer) }
    val density = LocalDensity.current
    val blurRadiusPx = with(density) { blurRadius.toPx() }
    val platformBlurEffect = remember(blurEngine, blurRadiusPx) {
        if (blurEngine == BackdropBlurEngine.PLATFORM && blurRadiusPx > 0f) {
            AndroidRenderEffect.createBlurEffect(
                blurRadiusPx,
                blurRadiusPx,
                Shader.TileMode.CLAMP
            ).asComposeRenderEffect()
        } else {
            null
        }
    }
    drawBackdrop(
        backdrop = backdrop,
        shape = { RectangleShape },
        effects = {
            // Rebuild when a route source attaches or detaches; each source retains independent
            // coordinates instead of racing to overwrite a shared graphics layer.
            graph.sourceRevision
            // Match BakaSU: this state read makes miuix recompute its remembered consumer
            // coordinates on the current frame even when an ancestor only transforms the layer.
            if (followMotion) graph.motionFrame
            if (blurRadius.value > 0f) {
                when (blurEngine) {
                    BackdropBlurEngine.TEXTURE -> textureBlurEffect(
                        blurRadiusX = blurRadius.value,
                        noiseCoefficient = BlurDefaults.NoiseCoefficient
                    )
                    BackdropBlurEngine.PLATFORM -> platformBlurEffect?.let { nativeEffect ->
                        // Native blur stays full-resolution; padding prevents clipped dark edges.
                        padding = maxOf(padding, blurRadiusPx * 2f)
                        effect(nativeEffect)
                    }
                    BackdropBlurEngine.HAZE_BLUR,
                    BackdropBlurEngine.LIQUID_GLASS -> Unit
                }
            }
        }
    )
}

/** A live backdrop layer; callers draw their translucent Material tint above it. */
@Composable
internal fun BoxScope.DynamicBackdropBlur(
    modifier: Modifier,
    blurRadius: Dp = 25.dp,
    layer: Float = DynamicBackdropLayer.CONTENT
) {
    Box(modifier.dynamicBackdropEffect(blurRadius, layer))
}
