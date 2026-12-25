package com.aihealthy.app.core.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aihealthy.app.R
import com.aihealthy.app.core.design.colors.AiHealthyColors
import com.aihealthy.app.core.design.dimensions.AiHealthySpacing

/**
 * Per-area visual world definitions for the Hybrid 3D Vibrant Wellness World.
 * Uses pure Compose Brush gradients + ambient radial glows (0 KB disk, light RAM,
 * crisp on all screen ratios, safe on minSdk = 26).
 */
enum class ScreenWorld {
    ONBOARDING_DEEP,
    AI_COACH_DEEP,
    HOME,
    NUTRITION,
    ACTIVITY,
    PROGRESS,
    JOURNAL,
    PROFILE,
    AUTH,
    CONFIRMATION
}

enum class MascotType(
    @param:DrawableRes val resId: Int,
    val displayName: String,
    val roleLabel: String,
    val ringColor: Color,
    val glowColor: Color
) {
    NOURI(
        resId = R.drawable.mascot_nouri,
        displayName = "Nouri",
        roleLabel = "Dinh dưỡng",
        ringColor = AiHealthyColors.Primary,
        glowColor = AiHealthyColors.PrimarySoft
    ),
    MOVI(
        resId = R.drawable.mascot_movi,
        displayName = "Movi",
        roleLabel = "Vận động",
        ringColor = AiHealthyColors.AccentBlue,
        glowColor = AiHealthyColors.AccentYellow
    ),
    MINDI(
        resId = R.drawable.mascot_mindi,
        displayName = "Mindi",
        roleLabel = "AI Coach",
        ringColor = AiHealthyColors.AccentPurple,
        glowColor = AiHealthyColors.AccentBlue
    )
}

@Composable
fun AiHealthyBackground(
    world: ScreenWorld,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    // Only deep hero worlds gently drift their ambient glows; data screens stay static for calm reading & battery.
    val isAmbientAnimated = world == ScreenWorld.ONBOARDING_DEEP || world == ScreenWorld.AI_COACH_DEEP
    val driftState: State<Float> = if (isAmbientAnimated) {
        rememberInfiniteTransition(label = "ambientGlowDrift").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 11000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "glowDrift"
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }

    // Non-interactive Compose Brush gradient + soft radial ambient glow cached per size via drawWithCache
    // (no extra Canvas layout node and zero shader/Brush allocations on static redraws).
    Box(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val w = size.width
                val h = size.height

                when (world) {
                    ScreenWorld.ONBOARDING_DEEP -> {
                        val baseBrush = Brush.verticalGradient(
                            colors = listOf(
                                AiHealthyColors.DeepWorldTop,
                                AiHealthyColors.DeepWorldMid,
                                AiHealthyColors.DeepWorldBottom
                            )
                        )
                        val emeraldRadius = w * 0.86f
                        val purpleRadius = w * 0.80f
                        val blueRadius = w * 0.72f
                        val emeraldColors = listOf(AiHealthyColors.DeepGlowEmerald.copy(alpha = 0.44f), Color.Transparent)
                        val purpleColors = listOf(AiHealthyColors.CoachGlowPurple.copy(alpha = 0.38f), Color.Transparent)
                        val blueColors = listOf(AiHealthyColors.DeepGlowBlue.copy(alpha = 0.24f), Color.Transparent)
                        onDrawBehind {
                            val drift = driftState.value
                            drawRect(brush = baseBrush)
                            val g1 = Offset(w * (0.14f + 0.14f * drift), h * (0.20f + 0.06f * drift))
                            val g2 = Offset(w * (0.88f - 0.14f * drift), h * (0.34f + 0.08f * drift))
                            val g3 = Offset(w * (0.50f + 0.08f * (0.5f - drift)), h * (0.84f - 0.05f * drift))
                            drawCircle(
                                brush = Brush.radialGradient(colors = emeraldColors, center = g1, radius = emeraldRadius),
                                center = g1,
                                radius = emeraldRadius
                            )
                            drawCircle(
                                brush = Brush.radialGradient(colors = purpleColors, center = g2, radius = purpleRadius),
                                center = g2,
                                radius = purpleRadius
                            )
                            drawCircle(
                                brush = Brush.radialGradient(colors = blueColors, center = g3, radius = blueRadius),
                                center = g3,
                                radius = blueRadius
                            )
                        }
                    }

                    ScreenWorld.AI_COACH_DEEP -> {
                        val baseBrush = Brush.verticalGradient(
                            colors = listOf(
                                AiHealthyColors.CoachDeepTop,
                                AiHealthyColors.CoachDeepMid,
                                AiHealthyColors.CoachDeepBottom
                            )
                        )
                        val purpleRadius = w * 0.80f
                        val cyanRadius = w * 0.74f
                        val purpleColors = listOf(AiHealthyColors.CoachGlowPurple.copy(alpha = 0.50f), Color.Transparent)
                        val cyanColors = listOf(AiHealthyColors.CoachGlowCyan.copy(alpha = 0.30f), Color.Transparent)
                        onDrawBehind {
                            val drift = driftState.value
                            drawRect(brush = baseBrush)
                            val c1 = Offset(w * (0.84f - 0.16f * drift), h * (0.14f + 0.08f * drift))
                            val c2 = Offset(w * (0.12f + 0.16f * drift), h * (0.54f - 0.08f * drift))
                            drawCircle(
                                brush = Brush.radialGradient(colors = purpleColors, center = c1, radius = purpleRadius),
                                center = c1,
                                radius = purpleRadius
                            )
                            drawCircle(
                                brush = Brush.radialGradient(colors = cyanColors, center = c2, radius = cyanRadius),
                                center = c2,
                                radius = cyanRadius
                            )
                        }
                    }

                    ScreenWorld.HOME -> {
                        val baseBrush = Brush.verticalGradient(
                            colors = listOf(
                                AiHealthyColors.HomeSkyTop,
                                AiHealthyColors.HomeMintMid,
                                AiHealthyColors.Background
                            )
                        )
                        val c1 = Offset(w * 0.90f, h * 0.08f)
                        val r1 = w * 0.65f
                        val glow1 = Brush.radialGradient(
                            colors = listOf(AiHealthyColors.PrimarySoft.copy(alpha = 0.34f), Color.Transparent),
                            center = c1,
                            radius = r1
                        )
                        val c2 = Offset(w * 0.08f, h * 0.28f)
                        val r2 = w * 0.62f
                        val glow2 = Brush.radialGradient(
                            colors = listOf(AiHealthyColors.AccentBlue.copy(alpha = 0.18f), Color.Transparent),
                            center = c2,
                            radius = r2
                        )
                        onDrawBehind {
                            drawRect(brush = baseBrush)
                            drawCircle(brush = glow1, center = c1, radius = r1)
                            drawCircle(brush = glow2, center = c2, radius = r2)
                        }
                    }

                    ScreenWorld.NUTRITION -> {
                        val baseBrush = Brush.verticalGradient(
                            colors = listOf(
                                AiHealthyColors.NutritionMintTop,
                                AiHealthyColors.Background,
                                AiHealthyColors.Background
                            )
                        )
                        val c1 = Offset(w * 0.88f, h * 0.06f)
                        val r1 = w * 0.62f
                        val glow1 = Brush.radialGradient(
                            colors = listOf(AiHealthyColors.NutritionLimeGlow.copy(alpha = 0.8f), Color.Transparent),
                            center = c1,
                            radius = r1
                        )
                        onDrawBehind {
                            drawRect(brush = baseBrush)
                            drawCircle(brush = glow1, center = c1, radius = r1)
                        }
                    }

                    ScreenWorld.ACTIVITY -> {
                        val baseBrush = Brush.verticalGradient(
                            colors = listOf(
                                AiHealthyColors.ActivitySkyTop,
                                AiHealthyColors.Background,
                                AiHealthyColors.Background
                            )
                        )
                        val c1 = Offset(w * 0.92f, h * 0.12f)
                        val r1 = w * 0.66f
                        val glow1 = Brush.radialGradient(
                            colors = listOf(AiHealthyColors.ActivityLavenderGlow.copy(alpha = 0.72f), Color.Transparent),
                            center = c1,
                            radius = r1
                        )
                        onDrawBehind {
                            drawRect(brush = baseBrush)
                            drawCircle(brush = glow1, center = c1, radius = r1)
                        }
                    }

                    ScreenWorld.PROGRESS -> {
                        val baseBrush = Brush.verticalGradient(
                            colors = listOf(
                                AiHealthyColors.ProgressMintTop,
                                AiHealthyColors.Background,
                                AiHealthyColors.Background
                            )
                        )
                        val c1 = Offset(w * 0.88f, h * 0.09f)
                        val r1 = w * 0.64f
                        val glow1 = Brush.radialGradient(
                            colors = listOf(AiHealthyColors.ProgressSunGlow.copy(alpha = 0.72f), Color.Transparent),
                            center = c1,
                            radius = r1
                        )
                        onDrawBehind {
                            drawRect(brush = baseBrush)
                            drawCircle(brush = glow1, center = c1, radius = r1)
                        }
                    }

                    ScreenWorld.PROFILE -> {
                        val baseBrush = Brush.verticalGradient(
                            colors = listOf(
                                AiHealthyColors.ProfileLavenderTop,
                                AiHealthyColors.ProfileSkyGlow.copy(alpha = 0.5f),
                                AiHealthyColors.Background
                            )
                        )
                        onDrawBehind {
                            drawRect(brush = baseBrush)
                        }
                    }

                    ScreenWorld.AUTH -> {
                        val baseBrush = Brush.verticalGradient(
                            colors = listOf(
                                AiHealthyColors.HomeMintMid,
                                AiHealthyColors.HomeSkyTop.copy(alpha = 0.4f),
                                AiHealthyColors.Background
                            )
                        )
                        val c1 = Offset(w * 0.85f, h * 0.05f)
                        val r1 = w * 0.6f
                        val glow1 = Brush.radialGradient(
                            colors = listOf(AiHealthyColors.PrimarySoft.copy(alpha = 0.28f), Color.Transparent),
                            center = c1,
                            radius = r1
                        )
                        onDrawBehind {
                            drawRect(brush = baseBrush)
                            drawCircle(brush = glow1, center = c1, radius = r1)
                        }
                    }

                    ScreenWorld.JOURNAL -> {
                        val baseBrush = Brush.verticalGradient(
                            colors = listOf(
                                AiHealthyColors.JournalMistTop,
                                AiHealthyColors.Background,
                                AiHealthyColors.Background
                            )
                        )
                        onDrawBehind {
                            drawRect(brush = baseBrush)
                        }
                    }

                    ScreenWorld.CONFIRMATION -> {
                        val c1 = Offset(w * 0.5f, 0f)
                        val r1 = w * 0.72f
                        val glow1 = Brush.radialGradient(
                            colors = listOf(AiHealthyColors.PrimaryContainer.copy(alpha = 0.6f), Color.Transparent),
                            center = c1,
                            radius = r1
                        )
                        onDrawBehind {
                            drawRect(color = AiHealthyColors.Background)
                            drawCircle(brush = glow1, center = c1, radius = r1)
                        }
                    }
                }
            },
        content = content
    )
}

/**
 * minSdk=26-safe frosted glass surface (translucent tint + crisp hairline border,
 * without hardware RenderEffect blur that drops frames or fails on Android 8–11).
 */
@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    isDark: Boolean = false,
    shape: Shape = RoundedCornerShape(AiHealthySpacing.CardRadius),
    contentPadding: PaddingValues = PaddingValues(AiHealthySpacing.CardPadding),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val bgColor = if (isDark) AiHealthyColors.OnDeepGlassFill else AiHealthyColors.Surface.copy(alpha = 0.86f)
    val borderColor = if (isDark) AiHealthyColors.OnDeepGlassBorder else Color.White.copy(alpha = 0.90f)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) Modifier.clip(shape).clickable(onClick = onClick) else Modifier
            ),
        shape = shape,
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

/**
 * Framed 3D mascot illustration (Nouri / Movi / Mindi).
 * Uses a soft circular/rounded halo frame so current JPG-cropped WebPs blend seamlessly;
 * swapping in transparent-background high-res WebPs later needs zero code changes.
 */
@Composable
fun MascotIllustration(
    mascot: MascotType,
    size: Dp,
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape,
    isDarkBackdrop: Boolean = false,
    showRing: Boolean = true,
    contentDescription: String? = null
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .drawWithCache {
                val haloBrush = Brush.radialGradient(
                    colors = listOf(
                        mascot.glowColor.copy(alpha = if (isDarkBackdrop) 0.45f else 0.35f),
                        Color.White.copy(alpha = if (isDarkBackdrop) 0.14f else 0.85f)
                    )
                )
                onDrawBehind {
                    drawRect(brush = haloBrush)
                }
            }
            .then(
                if (showRing) {
                    Modifier.border(
                        width = if (size >= 88.dp) 2.5.dp else 1.5.dp,
                        color = if (isDarkBackdrop) Color.White.copy(alpha = 0.55f) else mascot.ringColor.copy(alpha = 0.48f),
                        shape = shape
                    )
                } else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = mascot.resId),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}
