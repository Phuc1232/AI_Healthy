package com.aihealthy.app.core.design.motion

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import com.aihealthy.app.core.navigation.AuthRoute
import com.aihealthy.app.core.navigation.BottomNavTab
import com.aihealthy.app.core.navigation.HomeRoute
import com.aihealthy.app.core.navigation.OnboardingRoute
import com.aihealthy.app.core.navigation.ProfileSetupRoute

/**
 * Centralized motion tokens and Navigation 3 transitions tuned for 120 Hz displays
 * while staying safe and lightweight down to minSdk = 26 (transform + alpha only).
 */
object AiHealthyMotion {
    // Durations (ms) — fast for frequent utility actions, expressive only where helpful
    const val TabDurationMs = 220
    const val PushDurationMs = 280
    const val ModalDurationMs = 300
    const val ChromeDurationMs = 220
    const val ProgressSpringStiffness = 380f

    // Material 3 emphasized decelerate curve for natural settling on 120 Hz
    val EmphasizedEasing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)
    val StandardEasing = CubicBezierEasing(0.25f, 0.1f, 0.25f, 1.0f)

    fun <T> progressSpring() = spring<T>(
        dampingRatio = 0.85f,
        stiffness = ProgressSpringStiffness
    )

    private fun intOffsetTween(duration: Int) = tween<IntOffset>(
        durationMillis = duration,
        easing = EmphasizedEasing
    )

    private fun floatTween(duration: Int) = tween<Float>(
        durationMillis = duration,
        easing = StandardEasing
    )

    /** Resolves BottomNavTab ordinal from a Navigation 3 contentKey. */
    private fun tabIndexOf(contentKey: Any?): Int? {
        if (contentKey == null) return null
        return BottomNavTab.entries.indexOfFirst { tab ->
            contentKey == tab.route || contentKey == tab.route.toString() ||
                contentKey.toString().contains(tab.route::class.simpleName ?: "")
        }.takeIf { it >= 0 }
    }

    private fun isRootFlowKey(contentKey: Any?): Boolean {
        val text = contentKey?.toString() ?: return false
        return contentKey == OnboardingRoute || contentKey == HomeRoute ||
            text.contains("OnboardingRoute") || text.contains("AuthRoute") ||
            text.contains("ProfileSetupRoute")
    }

    /** Smart forward transition: subtle slide between tabs, fade-scale for root flows, push+parallax otherwise. */
    fun forwardTransition(initialKey: Any?, targetKey: Any?): ContentTransform {
        val fromTab = tabIndexOf(initialKey)
        val toTab = tabIndexOf(targetKey)
        if (fromTab != null && toTab != null && fromTab != toTab) {
            return tabSwitch(direction = if (toTab > fromTab) 1 else -1)
        }
        if (isRootFlowKey(initialKey) && isRootFlowKey(targetKey) && fromTab != toTab) {
            return rootFlowTransition()
        }
        return pushForward()
    }

    /** Subtle directional shift (8% width) + crossfade for frequent bottom-tab switching. */
    fun tabSwitch(direction: Int): ContentTransform {
        val enter = slideInHorizontally(
            animationSpec = intOffsetTween(TabDurationMs),
            initialOffsetX = { fullWidth -> (fullWidth * 0.08f * direction).toInt() }
        ) + fadeIn(animationSpec = floatTween(TabDurationMs))
        val exit = slideOutHorizontally(
            animationSpec = intOffsetTween(TabDurationMs),
            targetOffsetX = { fullWidth -> (-fullWidth * 0.06f * direction).toInt() }
        ) + fadeOut(animationSpec = floatTween(TabDurationMs / 2 + 40))
        return enter togetherWith exit
    }

    /** Calm fade + gentle scale when transitioning between Onboarding -> Auth -> Home. */
    fun rootFlowTransition(): ContentTransform {
        val enter = fadeIn(animationSpec = floatTween(PushDurationMs)) +
            scaleIn(initialScale = 0.97f, animationSpec = floatTween(PushDurationMs))
        val exit = fadeOut(animationSpec = floatTween(TabDurationMs))
        return enter togetherWith exit
    }

    /** Forward push with parallax depth for detail screens. */
    fun pushForward(): ContentTransform {
        val enter = slideInHorizontally(
            animationSpec = intOffsetTween(PushDurationMs),
            initialOffsetX = { fullWidth -> (fullWidth * 0.28f).toInt() }
        ) + fadeIn(animationSpec = floatTween(PushDurationMs))
        val exit = slideOutHorizontally(
            animationSpec = intOffsetTween(PushDurationMs),
            targetOffsetX = { fullWidth -> -(fullWidth * 0.10f).toInt() }
        ) + fadeOut(animationSpec = floatTween(TabDurationMs))
        return enter togetherWith exit
    }

    /** Back / predictive-back pop matching pushForward(). */
    fun popBackward(): ContentTransform {
        val enter = slideInHorizontally(
            animationSpec = intOffsetTween(PushDurationMs),
            initialOffsetX = { fullWidth -> -(fullWidth * 0.12f).toInt() }
        ) + fadeIn(animationSpec = floatTween(PushDurationMs))
        val exit = slideOutHorizontally(
            animationSpec = intOffsetTween(PushDurationMs),
            targetOffsetX = { fullWidth -> (fullWidth * 0.30f).toInt() }
        ) + fadeOut(animationSpec = floatTween(TabDurationMs))
        return enter togetherWith exit
    }

    /** Vertical modal sheet-like entrance for Food Scanner camera. */
    fun modalUpEnter(): ContentTransform =
        (slideInVertically(
            animationSpec = intOffsetTween(ModalDurationMs),
            initialOffsetY = { fullHeight -> fullHeight }
        ) + fadeIn(animationSpec = floatTween(180))) togetherWith (
            scaleOut(targetScale = 0.96f, animationSpec = floatTween(ModalDurationMs)) +
                fadeOut(animationSpec = floatTween(ModalDurationMs))
            )

    fun modalDownExit(): ContentTransform =
        (scaleIn(initialScale = 0.96f, animationSpec = floatTween(ModalDurationMs)) +
            fadeIn(animationSpec = floatTween(ModalDurationMs))) togetherWith (
            slideOutVertically(
                animationSpec = intOffsetTween(ModalDurationMs),
                targetOffsetY = { fullHeight -> fullHeight }
            ) + fadeOut(animationSpec = floatTween(200))
            )

    /** Cosmic lift + gentle scale when entering Mindi's deep AI Coach space. */
    fun coachLiftEnter(): ContentTransform {
        val enter = slideInVertically(
            animationSpec = intOffsetTween(ModalDurationMs),
            initialOffsetY = { fullHeight -> (fullHeight * 0.14f).toInt() }
        ) + scaleIn(
            initialScale = 0.95f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 360f)
        ) + fadeIn(animationSpec = floatTween(ModalDurationMs))
        val exit = scaleOut(
            targetScale = 0.97f,
            animationSpec = floatTween(ModalDurationMs)
        ) + fadeOut(animationSpec = floatTween(180))
        return enter togetherWith exit
    }

    fun coachLiftExit(): ContentTransform {
        val enter = scaleIn(
            initialScale = 0.97f,
            animationSpec = floatTween(PushDurationMs)
        ) + fadeIn(animationSpec = floatTween(PushDurationMs))
        val exit = slideOutVertically(
            animationSpec = intOffsetTween(PushDurationMs),
            targetOffsetY = { fullHeight -> (fullHeight * 0.14f).toInt() }
        ) + scaleOut(
            targetScale = 0.95f,
            animationSpec = floatTween(PushDurationMs)
        ) + fadeOut(animationSpec = floatTween(180))
        return enter togetherWith exit
    }

    /** Bottom navigation bar show/hide motion. */
    fun bottomBarEnter(): EnterTransition =
        slideInVertically(
            animationSpec = intOffsetTween(ChromeDurationMs),
            initialOffsetY = { it }
        ) + fadeIn(animationSpec = floatTween(180))

    fun bottomBarExit(): ExitTransition =
        slideOutVertically(
            animationSpec = intOffsetTween(ChromeDurationMs),
            targetOffsetY = { it }
        ) + fadeOut(animationSpec = floatTween(140))

    /** Scanner FAB show/hide motion. */
    fun fabEnter(): EnterTransition =
        scaleIn(
            initialScale = 0.72f,
            animationSpec = spring(dampingRatio = 0.75f, stiffness = 420f)
        ) + fadeIn(animationSpec = floatTween(160))

    fun fabExit(): ExitTransition =
        scaleOut(
            targetScale = 0.72f,
            animationSpec = floatTween(140)
        ) + fadeOut(animationSpec = floatTween(120))
}

/**
 * Draw/layer-phase-only tactile press scale feedback implemented with [Modifier.Node]
 * to eliminate `Modifier.composed` subcomposition overhead and enable node reuse.
 */
fun Modifier.pressScale(
    interactionSource: InteractionSource,
    pressedScale: Float = 0.965f
): Modifier = this then PressScaleElement(interactionSource, pressedScale)

private data class PressScaleElement(
    val interactionSource: InteractionSource,
    val pressedScale: Float
) : ModifierNodeElement<PressScaleNode>() {
    override fun create(): PressScaleNode = PressScaleNode(interactionSource, pressedScale)

    override fun update(node: PressScaleNode) {
        node.updateParams(interactionSource, pressedScale)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "pressScale"
        properties["interactionSource"] = interactionSource
        properties["pressedScale"] = pressedScale
    }
}

private class PressScaleNode(
    private var interactionSource: InteractionSource,
    private var pressedScale: Float
) : Modifier.Node(), LayoutModifierNode {

    private val scaleAnim = Animatable(1f)
    private var collectJob: Job? = null
    private var activePressCount = 0

    override val shouldAutoInvalidate: Boolean
        get() = false

    override fun onAttach() {
        startCollecting()
    }

    override fun onReset() {
        collectJob?.cancel()
        collectJob = null
        activePressCount = 0
        coroutineScope.launch { scaleAnim.snapTo(1f) }
    }

    override fun onDetach() {
        collectJob?.cancel()
        collectJob = null
        activePressCount = 0
    }

    fun updateParams(newSource: InteractionSource, newPressedScale: Float) {
        val sourceChanged = interactionSource !== newSource
        interactionSource = newSource
        pressedScale = newPressedScale
        if (sourceChanged && isAttached) {
            activePressCount = 0
            startCollecting()
        }
    }

    private fun startCollecting() {
        collectJob?.cancel()
        collectJob = coroutineScope.launch {
            interactionSource.interactions.collect { interaction ->
                when (interaction) {
                    is PressInteraction.Press -> {
                        activePressCount++
                        animateTo(pressedScale)
                    }
                    is PressInteraction.Release, is PressInteraction.Cancel -> {
                        activePressCount = (activePressCount - 1).coerceAtLeast(0)
                        if (activePressCount == 0) {
                            animateTo(1f)
                        }
                    }
                }
            }
        }
    }

    private fun animateTo(target: Float) {
        coroutineScope.launch {
            scaleAnim.animateTo(
                targetValue = target,
                animationSpec = spring(dampingRatio = 0.65f, stiffness = 520f)
            )
        }
    }

    override fun MeasureScope.measure(
        measurable: Measurable,
        constraints: Constraints
    ): MeasureResult {
        val placeable = measurable.measure(constraints)
        return layout(placeable.width, placeable.height) {
            placeable.placeWithLayer(0, 0) {
                val currentScale = scaleAnim.value
                scaleX = currentScale
                scaleY = currentScale
            }
        }
    }
}

/**
 * Draw-phase-only staggered card entrance driven by a single shared clock (0f..1f).
 * Zero per-item coroutines and zero recompositions during the animation.
 */
fun Modifier.staggeredEntrance(
    clockProvider: () -> Float,
    index: Int,
    stepFraction: Float = 0.09f,
    spanFraction: Float = 0.46f,
    liftPx: Float = 36f
): Modifier = this.graphicsLayer {
    val start = (index * stepFraction).coerceAtMost(0.54f)
    val raw = ((clockProvider() - start) / spanFraction).coerceIn(0f, 1f)
    val eased = AiHealthyMotion.EmphasizedEasing.transform(raw)
    alpha = eased
    translationY = (1f - eased) * liftPx
}

/**
 * Draw-phase-only linear shimmer for skeleton loading placeholders.
 * Reads [progressProvider] inside drawWithContent to prevent recomposition per frame.
 */
fun Modifier.shimmerSweep(
    progressProvider: () -> Float,
    highlightColor: androidx.compose.ui.graphics.Color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.55f)
): Modifier = this.drawWithContent {
    drawContent()
    val p = progressProvider()
    val startX = size.width * (p * 1.8f - 0.8f)
    val band = size.width * 0.48f
    drawRect(
        brush = androidx.compose.ui.graphics.Brush.linearGradient(
            colors = listOf(
                androidx.compose.ui.graphics.Color.Transparent,
                highlightColor,
                androidx.compose.ui.graphics.Color.Transparent
            ),
            start = androidx.compose.ui.geometry.Offset(startX, 0f),
            end = androidx.compose.ui.geometry.Offset(startX + band, size.height)
        )
    )
}
