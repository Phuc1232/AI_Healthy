package com.aihealthy.app.core.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aihealthy.app.core.design.colors.AiHealthyColors
import com.aihealthy.app.core.design.motion.AiHealthyMotion
import com.aihealthy.app.core.design.motion.pressScale
import com.aihealthy.app.core.navigation.AiHealthyRoute
import com.aihealthy.app.core.navigation.BottomNavTab

private val BarHeight = 68.dp
private val CenterScanProtrusion = 18.dp
private val CenterScanSize = 60.dp

/**
 * Balanced 4-tab bottom navigation bar with a raised center "Quét ảnh" camera action
 * and a spring-animated sliding active pill indicator (120 Hz draw-phase safe).
 */
@Composable
fun AiHealthyBottomBar(
    selectedRoute: AiHealthyRoute,
    onSelectTab: (BottomNavTab) -> Unit,
    onScanClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val selectedTab = BottomNavTab.entries.firstOrNull { it.route == selectedRoute } ?: BottomNavTab.HOME
    val indicatorSlot by animateFloatAsState(
        targetValue = selectedTab.slotIndex.toFloat(),
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
        label = "bottomNavIndicatorSlot"
    )
    val scanInteraction = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .height(BarHeight + CenterScanProtrusion),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Main bar surface sitting at the bottom
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(BarHeight),
            color = AiHealthyColors.Surface.copy(alpha = 0.96f),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            border = BorderStroke(1.dp, AiHealthyColors.Border.copy(alpha = 0.9f)),
            shadowElevation = 8.dp,
            tonalElevation = 0.dp
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val slotWidth = maxWidth / 5f
                val pillWidth = 58.dp
                val pillOffsetX = (slotWidth * indicatorSlot) + (slotWidth - pillWidth) / 2f

                // Sliding emerald pill indicator
                Box(
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .graphicsLayer {
                            translationX = pillOffsetX.toPx()
                        }
                        .width(pillWidth)
                        .height(34.dp)
                        .clip(RoundedCornerShape(100.dp))
                        .background(AiHealthyColors.PrimaryContainer)
                )

                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BottomNavSlotItem(
                        tab = BottomNavTab.HOME,
                        selected = selectedRoute == BottomNavTab.HOME.route,
                        onClick = {
                            if (selectedRoute != BottomNavTab.HOME.route) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            onSelectTab(BottomNavTab.HOME)
                        },
                        modifier = Modifier.weight(1f)
                    )
                    BottomNavSlotItem(
                        tab = BottomNavTab.NUTRITION,
                        selected = selectedRoute == BottomNavTab.NUTRITION.route,
                        onClick = {
                            if (selectedRoute != BottomNavTab.NUTRITION.route) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            onSelectTab(BottomNavTab.NUTRITION)
                        },
                        modifier = Modifier.weight(1f)
                    )

                    // Center label tucked neatly beneath the raised camera button
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Text(
                            text = "Quét ảnh",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = AiHealthyColors.PrimaryDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    BottomNavSlotItem(
                        tab = BottomNavTab.ACTIVITY,
                        selected = selectedRoute == BottomNavTab.ACTIVITY.route,
                        onClick = {
                            if (selectedRoute != BottomNavTab.ACTIVITY.route) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            onSelectTab(BottomNavTab.ACTIVITY)
                        },
                        modifier = Modifier.weight(1f)
                    )
                    BottomNavSlotItem(
                        tab = BottomNavTab.PROGRESS,
                        selected = selectedRoute == BottomNavTab.PROGRESS.route,
                        onClick = {
                            if (selectedRoute != BottomNavTab.PROGRESS.route) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            onSelectTab(BottomNavTab.PROGRESS)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Raised center "Quét ảnh" button (protrudes smoothly above the bar top edge)
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = 0.dp)
                .size(CenterScanSize)
                .pressScale(scanInteraction, pressedScale = 0.90f)
                .shadow(
                    elevation = 10.dp,
                    shape = CircleShape,
                    ambientColor = AiHealthyColors.Primary.copy(alpha = 0.45f),
                    spotColor = AiHealthyColors.Primary.copy(alpha = 0.45f)
                )
                .clip(CircleShape)
                .background(AiHealthyColors.Surface)
                .padding(4.dp)
                .clip(CircleShape)
                .background(AiHealthyColors.Primary)
                .clickable(
                    interactionSource = scanInteraction,
                    indication = androidx.compose.material3.ripple(color = AiHealthyColors.PrimarySoft),
                    role = Role.Button,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onScanClick()
                    }
                )
                .semantics { contentDescription = "Quét ảnh món ăn" },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.CameraAlt,
                contentDescription = null,
                tint = AiHealthyColors.OnPrimary,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

@Composable
private fun BottomNavSlotItem(
    tab: BottomNavTab,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val popScale = remember { Animatable(1f) }

    LaunchedEffect(selected) {
        if (selected) {
            popScale.snapTo(0.84f)
            popScale.animateTo(
                targetValue = 1.08f,
                animationSpec = tween(durationMillis = 120, easing = AiHealthyMotion.EmphasizedEasing)
            )
            popScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f)
            )
        }
    }

    val tint by animateColorAsState(
        targetValue = if (selected) AiHealthyColors.PrimaryDark else AiHealthyColors.TextSecondary,
        animationSpec = tween(durationMillis = 180, easing = AiHealthyMotion.StandardEasing),
        label = "tabTint"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .pressScale(interactionSource, pressedScale = 0.92f)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = onClick
            )
            .padding(top = 8.dp, bottom = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier
                .height(34.dp)
                .graphicsLayer {
                    scaleX = popScale.value
                    scaleY = popScale.value
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(23.dp)
            )
        }
        Text(
            text = tab.label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Floating bottom-right Mindi (AI Coach) orb with a gentle breathing purple aura.
 * Shown across the 4 main tabs so Mindi is always one thumb-tap away.
 */
@Composable
fun FloatingAiCoachButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pulseTransition = rememberInfiniteTransition(label = "mindiOrbPulse")
    val pulse = pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mindiAura"
    )

    Box(
        modifier = modifier
            .size(66.dp)
            .pressScale(interactionSource, pressedScale = 0.90f)
            .semantics { contentDescription = "Mở AI Fitness Coach (Mindi)" },
        contentAlignment = Alignment.Center
    ) {
        // Soft breathing purple halo read in draw phase
        Canvas(modifier = Modifier.fillMaxSize()) {
            val auraRadius = size.minDimension * (0.44f + 0.06f * pulse.value)
            drawCircle(
                color = AiHealthyColors.AccentPurple.copy(alpha = 0.16f + 0.14f * pulse.value),
                radius = auraRadius
            )
        }
        Box(
            modifier = Modifier
                .size(54.dp)
                .shadow(
                    elevation = 8.dp,
                    shape = CircleShape,
                    ambientColor = AiHealthyColors.AccentPurpleDark.copy(alpha = 0.35f),
                    spotColor = AiHealthyColors.AccentPurpleDark.copy(alpha = 0.35f)
                )
                .clip(CircleShape)
                .border(2.dp, Color.White, CircleShape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = androidx.compose.material3.ripple(color = AiHealthyColors.AccentPurple),
                    role = Role.Button,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onClick()
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            MascotIllustration(
                mascot = MascotType.MINDI,
                size = 54.dp,
                showRing = false,
                contentDescription = null
            )
        }
    }
}
