package com.aihealthy.app.core.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aihealthy.app.core.design.colors.AiHealthyColors
import com.aihealthy.app.core.design.dimensions.AiHealthySpacing
import com.aihealthy.app.core.design.motion.AiHealthyMotion
import com.aihealthy.app.core.design.motion.pressScale
import com.aihealthy.app.core.design.motion.shimmerSweep
import com.aihealthy.app.core.design.typography.tabular
import com.aihealthy.app.domain.model.ChatMessage
import com.aihealthy.app.domain.model.DailyEnergySnapshot
import com.aihealthy.app.domain.model.EnergyStatEntry
import com.aihealthy.app.domain.model.FoodItem
import com.aihealthy.app.domain.model.MacroNutrients
import com.aihealthy.app.domain.model.MealGroup
import com.aihealthy.app.domain.model.MealType
import com.aihealthy.app.domain.model.WeightRecord
import com.aihealthy.app.domain.model.WorkoutIntensity
import com.aihealthy.app.domain.model.WorkoutLog
import com.aihealthy.app.domain.usecase.EnergyCalculations
import java.util.Locale
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun CalorieBalanceCard(
    snapshot: DailyEnergySnapshot,
    modifier: Modifier = Modifier
) {
    val summary = EnergyCalculations.evaluateDailyEnergy(snapshot)
    val targetProgress = if (summary.effectiveCalorieTargetKcal > 0) {
        (snapshot.intakeKcal.toFloat() / summary.effectiveCalorieTargetKcal.toFloat()).coerceIn(0f, 1f)
    } else 0f
    val mountFactor = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        mountFactor.snapTo(0f)
        mountFactor.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 680, easing = AiHealthyMotion.EmphasizedEasing)
        )
    }
    val progress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = AiHealthyMotion.progressSpring(),
        label = "calorieArcProgress"
    )
    val animatedRemaining by animateIntAsState(
        targetValue = abs(summary.remainingKcal),
        animationSpec = tween(durationMillis = 380, easing = AiHealthyMotion.EmphasizedEasing),
        label = "remainingKcalCounter"
    )
    val isOverTarget = summary.remainingKcal < 0
    val isNearCalorieGoal = !isOverTarget && targetProgress >= 0.85f
    val haloAlphaState = if (isNearCalorieGoal || isOverTarget) {
        val pulseTransition = rememberInfiniteTransition(label = "calorieGoalPulse")
        pulseTransition.animateFloat(
            initialValue = 0.08f,
            targetValue = 0.28f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1500, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "calorieHaloAlpha"
        )
    } else null
    val displayedRemaining = (animatedRemaining * mountFactor.value).roundToInt()
    val eatBackPercent = (snapshot.eatBackRatio * 100).roundToInt()

    InfoCard(
        modifier = modifier.semantics {
            contentDescription = "Còn lại ${summary.remainingKcal} kcal trên mục tiêu động ${summary.effectiveCalorieTargetKcal} kcal (ước tính)"
        },
        containerColor = AiHealthyColors.Surface
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Cân bằng năng lượng",
                style = MaterialTheme.typography.titleMedium,
                color = AiHealthyColors.TextPrimary
            )
            EstimatedBadge(label = "Ước tính")
        }

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Box(
                modifier = Modifier.size(124.dp),
                contentAlignment = Alignment.Center
            ) {
                val trackColor = AiHealthyColors.SurfaceHigh
                val arcColor = if (isOverTarget) AiHealthyColors.AccentCoral else AiHealthyColors.Primary
                Canvas(modifier = Modifier.size(124.dp)) {
                    val strokeWidth = 12.dp.toPx()
                    val inset = strokeWidth / 2f
                    val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                    val animatedSweep = 260f * progress * mountFactor.value
                    drawArc(
                        color = trackColor,
                        startAngle = 140f,
                        sweepAngle = 260f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    val haloAlpha = haloAlphaState?.value ?: 0f
                    if (haloAlpha > 0f && animatedSweep > 1f) {
                        drawArc(
                            color = arcColor.copy(alpha = haloAlpha),
                            startAngle = 140f,
                            sweepAngle = animatedSweep,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = strokeWidth + 8.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    drawArc(
                        color = arcColor,
                        startAngle = 140f,
                        sweepAngle = animatedSweep,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    AnimatedOdometerNumber(
                        value = abs(summary.remainingKcal),
                        prefix = if (isOverTarget) "+" else "",
                        style = MaterialTheme.typography.headlineMedium,
                        color = if (isOverTarget) AiHealthyColors.OnAccentCoralContainer else AiHealthyColors.TextPrimary
                    )
                    Text(
                        text = if (isOverTarget) "kcal vượt" else "kcal còn lại",
                        style = MaterialTheme.typography.labelSmall,
                        color = AiHealthyColors.TextSecondary
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                EnergyStatRow(
                    label = "Mục tiêu động",
                    value = "${summary.effectiveCalorieTargetKcal} kcal",
                    dotColor = AiHealthyColors.PrimaryDark
                )
                EnergyStatRow(
                    label = "Đã nạp",
                    value = "${snapshot.intakeKcal} kcal",
                    dotColor = AiHealthyColors.AccentCoral
                )
                EnergyStatRow(
                    label = "Bù tập ($eatBackPercent%)",
                    value = "+${summary.addedExerciseKcal} / ${snapshot.exerciseBurnKcal}",
                    dotColor = AiHealthyColors.AccentBlueDark
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        HorizontalDivider(color = AiHealthyColors.Divider)
        Spacer(Modifier.height(10.dp))

        Text(
            text = "TDEE nền ${snapshot.baseTdeeKcal} + Bù ${summary.addedExerciseKcal} ($eatBackPercent%×${snapshot.exerciseBurnKcal}) ${if (snapshot.goalDeltaKcal >= 0) "+ ${snapshot.goalDeltaKcal}" else "− ${abs(snapshot.goalDeltaKcal)}"}",
            style = MaterialTheme.typography.bodySmall.tabular(),
            color = AiHealthyColors.TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        if (summary.isBelowCalorieFloor) {
            Spacer(Modifier.height(10.dp))
            InlineBanner(
                message = if (summary.wasClampedToFloor) {
                    "Mục tiêu đã được giữ ở ngưỡng sàn ${snapshot.minCalorieFloorKcal} kcal (chế độ CLAMP). Đây là giá trị ước tính tham khảo."
                } else {
                    "Mục tiêu hiện thấp hơn ngưỡng sàn ${snapshot.minCalorieFloorKcal} kcal (chế độ WARN). Cân nhắc điều chỉnh mục tiêu."
                },
                tone = BannerTone.WARNING
            )
        }
    }
}

@Composable
private fun EnergyStatRow(
    label: String,
    value: String,
    dotColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = AiHealthyColors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.tabular(),
            color = AiHealthyColors.TextPrimary,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun MacroProgressCard(
    current: MacroNutrients,
    target: MacroNutrients,
    modifier: Modifier = Modifier
) {
    InfoCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Dinh dưỡng đa lượng",
                style = MaterialTheme.typography.titleMedium,
                color = AiHealthyColors.TextPrimary
            )
            Text(
                text = "Đạm · Carb · Béo",
                style = MaterialTheme.typography.bodySmall,
                color = AiHealthyColors.TextSecondary
            )
        }
        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MacroColumn(
                label = "Protein",
                currentG = current.proteinG,
                targetG = target.proteinG,
                color = AiHealthyColors.Primary,
                trackColor = AiHealthyColors.PrimaryContainer,
                mountDelayMs = 80L,
                modifier = Modifier.weight(1f)
            )
            MacroColumn(
                label = "Carbs",
                currentG = current.carbsG,
                targetG = target.carbsG,
                color = AiHealthyColors.AccentBlue,
                trackColor = AiHealthyColors.AccentBlueContainer,
                mountDelayMs = 150L,
                modifier = Modifier.weight(1f)
            )
            MacroColumn(
                label = "Fat",
                currentG = current.fatG,
                targetG = target.fatG,
                color = AiHealthyColors.AccentCoral,
                trackColor = AiHealthyColors.AccentCoralContainer,
                mountDelayMs = 220L,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MacroColumn(
    label: String,
    currentG: Double,
    targetG: Double,
    color: Color,
    trackColor: Color,
    mountDelayMs: Long = 0L,
    modifier: Modifier = Modifier
) {
    val rawRatio = if (targetG > 0.0) (currentG / targetG).toFloat() else 0f
    val targetProgress = rawRatio.coerceIn(0f, 1f)
    val mountFactor = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        mountFactor.snapTo(0f)
        if (mountDelayMs > 0L) delay(mountDelayMs)
        mountFactor.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 560, easing = AiHealthyMotion.EmphasizedEasing)
        )
    }
    val progress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = AiHealthyMotion.progressSpring(),
        label = "macroBarProgress"
    )
    val displayedGrams = (currentG * mountFactor.value).roundToInt()
    val isMilestoneReached = rawRatio >= 0.9f
    val milestonePulseState = if (isMilestoneReached) {
        val pulseTransition = rememberInfiniteTransition(label = "macroMilestone_$label")
        pulseTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.07f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1200, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "milestoneScale_$label"
        )
    } else null

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = AiHealthyColors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (isMilestoneReached) {
                Box(
                    modifier = Modifier
                        .graphicsLayer {
                            val pulse = milestonePulseState?.value ?: 1f
                            scaleX = pulse
                            scaleY = pulse
                            alpha = 0.45f + (0.55f * mountFactor.value)
                        }
                        .clip(RoundedCornerShape(100.dp))
                        .background(trackColor)
                        .padding(horizontal = 5.dp, vertical = 1.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${(rawRatio * 100).roundToInt()}%",
                        style = MaterialTheme.typography.labelSmall.tabular(),
                        color = color,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = "${displayedGrams}g",
            style = MaterialTheme.typography.titleMedium.tabular(),
            color = AiHealthyColors.TextPrimary
        )
        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { (progress * mountFactor.value).coerceIn(0f, 1f) },
            gapSize = 0.dp,
            drawStopIndicator = {},
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(100.dp)),
            color = color,
            trackColor = trackColor
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "/ ${targetG.roundToInt()}g",
            style = MaterialTheme.typography.labelSmall.tabular(),
            color = AiHealthyColors.TextSecondary
        )
    }
}

internal data class MealVisualStyle(
    val containerColor: Color,
    val iconColor: Color,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

internal fun MealType.visualStyle(): MealVisualStyle = when (this) {
    MealType.BREAKFAST -> MealVisualStyle(
        containerColor = AiHealthyColors.AccentYellowContainer,
        iconColor = AiHealthyColors.OnAccentYellowContainer,
        icon = Icons.Rounded.WbSunny
    )
    MealType.LUNCH -> MealVisualStyle(
        containerColor = AiHealthyColors.PrimaryContainer,
        iconColor = AiHealthyColors.PrimaryDark,
        icon = Icons.Rounded.Restaurant
    )
    MealType.DINNER -> MealVisualStyle(
        containerColor = AiHealthyColors.AccentBlueContainer,
        iconColor = AiHealthyColors.AccentBlueDark,
        icon = Icons.Rounded.NightsStay
    )
    MealType.SNACK -> MealVisualStyle(
        containerColor = AiHealthyColors.AccentPurpleContainer,
        iconColor = AiHealthyColors.AccentPurpleDark,
        icon = Icons.Rounded.LocalCafe
    )
}

@Composable
fun MealCard(
    mealGroup: MealGroup,
    onAddFood: () -> Unit,
    onFoodClick: (FoodItem) -> Unit,
    onDeleteFood: (FoodItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val visual = mealGroup.type.visualStyle()
    val addInteraction = remember { MutableInteractionSource() }
    InfoCard(
        modifier = modifier.animateContentSize(
            animationSpec = AiHealthyMotion.progressSpring()
        ),
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(visual.containerColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = visual.icon,
                        contentDescription = null,
                        tint = visual.iconColor,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Column {
                    Text(
                        text = mealGroup.type.label,
                        style = MaterialTheme.typography.titleMedium,
                        color = AiHealthyColors.TextPrimary
                    )
                    Text(
                        text = if (mealGroup.items.isEmpty()) mealGroup.type.suggestedTime else "${mealGroup.totalKcal} kcal (ước tính)",
                        style = MaterialTheme.typography.bodySmall.tabular(),
                        color = AiHealthyColors.TextSecondary
                    )
                }
            }
            IconButton(
                onClick = onAddFood,
                interactionSource = addInteraction,
                modifier = Modifier.pressScale(addInteraction, pressedScale = 0.88f)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(visual.containerColor.copy(alpha = 0.72f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Thêm món vào ${mealGroup.type.label}",
                        tint = visual.iconColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        if (mealGroup.items.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = AiHealthyColors.Divider)
            mealGroup.items.forEachIndexed { index, item ->
                FoodItemRow(
                    item = item,
                    onClick = { onFoodClick(item) },
                    onDelete = { onDeleteFood(item) }
                )
                if (index < mealGroup.items.lastIndex) {
                    HorizontalDivider(color = AiHealthyColors.Border)
                }
            }
        }
    }
}

@Composable
fun FoodItemRow(
    item: FoodItem,
    onClick: () -> Unit,
    onDelete: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val rowInteraction = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .pressScale(rowInteraction, pressedScale = 0.98f)
            .clip(RoundedCornerShape(10.dp))
            .clickable(
                interactionSource = rowInteraction,
                indication = ripple(),
                onClick = onClick
            )
            .padding(vertical = 10.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = AiHealthyColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (item.isAiEstimated) {
                    StatusPill(
                        text = "AI đã xác nhận",
                        containerColor = AiHealthyColors.AccentPurpleContainer,
                        contentColor = AiHealthyColors.OnAccentPurpleContainer
                    )
                }
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = "${item.portionLabel} · P ${item.macros.proteinG.roundToInt()}g · C ${item.macros.carbsG.roundToInt()}g · F ${item.macros.fatG.roundToInt()}g",
                style = MaterialTheme.typography.bodySmall.tabular(),
                color = AiHealthyColors.TextSecondary
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "${item.kcal} kcal",
                style = MaterialTheme.typography.labelMedium.tabular(),
                fontWeight = FontWeight.SemiBold,
                color = AiHealthyColors.TextPrimary
            )
            if (onDelete != null) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Xóa ${item.name}",
                        tint = AiHealthyColors.TextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

internal data class IntensityVisualStyle(
    val containerColor: Color,
    val textColor: Color
)

internal fun WorkoutIntensity.visualStyle(): IntensityVisualStyle = when (this) {
    WorkoutIntensity.LIGHT -> IntensityVisualStyle(
        containerColor = AiHealthyColors.PrimaryContainer,
        textColor = AiHealthyColors.PrimaryDark
    )
    WorkoutIntensity.MODERATE -> IntensityVisualStyle(
        containerColor = AiHealthyColors.AccentYellowContainer,
        textColor = AiHealthyColors.OnAccentYellowContainer
    )
    WorkoutIntensity.VIGOROUS -> IntensityVisualStyle(
        containerColor = AiHealthyColors.AccentCoralContainer,
        textColor = AiHealthyColors.OnAccentCoralContainer
    )
}

@Composable
fun WorkoutCard(
    workout: WorkoutLog,
    onEdit: () -> Unit,
    onDelete: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val intensityStyle = workout.intensity.visualStyle()
    InfoCard(
        modifier = modifier,
        contentPadding = PaddingValues(14.dp),
        onClick = onEdit
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(intensityStyle.containerColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.DirectionsRun,
                    contentDescription = null,
                    tint = intensityStyle.textColor,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = workout.exerciseName,
                    style = MaterialTheme.typography.titleMedium,
                    color = AiHealthyColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${workout.timeLabel} · ${workout.durationMinutes} phút",
                        style = MaterialTheme.typography.bodySmall,
                        color = AiHealthyColors.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(100.dp))
                            .background(intensityStyle.containerColor)
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = workout.intensity.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = intensityStyle.textColor,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = null,
                        tint = AiHealthyColors.AccentCoral,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${workout.estimatedBurnKcal}",
                        style = MaterialTheme.typography.titleMedium.tabular(),
                        color = AiHealthyColors.TextPrimary
                    )
                }
                Text(
                    text = "kcal ước tính",
                    style = MaterialTheme.typography.labelSmall,
                    color = AiHealthyColors.TextSecondary
                )
            }
            if (onDelete != null) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Xóa ${workout.exerciseName}",
                        tint = AiHealthyColors.TextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            } else {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = "Chỉnh sửa",
                    tint = AiHealthyColors.TextMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun AIInsightCard(
    title: String,
    message: String?,
    onAskAiClick: () -> Unit,
    isGenerating: Boolean = false,
    onGenerateInsight: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(AiHealthySpacing.CardRadius)
    val transition = rememberInfiniteTransition(label = "aiInsightGlow")
    val sheenProgressState = transition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "insightSheen"
    )
    val sparkleScaleState = transition.animateFloat(
        initialValue = 0.90f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sparkleScale"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .pressScale(interactionSource, pressedScale = 0.975f)
            .clip(shape)
            .background(AiHealthyColors.AccentPurpleContainer)
            .drawWithContent {
                drawContent()
                val sheenX = size.width * sheenProgressState.value
                val sheenWidth = size.width * 0.36f
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.28f),
                            Color.Transparent
                        ),
                        start = Offset(sheenX - sheenWidth, 0f),
                        end = Offset(sheenX + sheenWidth, size.height)
                    )
                )
                val borderBrush = Brush.linearGradient(
                    colors = listOf(
                        AiHealthyColors.AccentPurple.copy(alpha = 0.25f),
                        Color.White.copy(alpha = 0.65f),
                        AiHealthyColors.AccentPurpleDark.copy(alpha = 0.28f)
                    ),
                    start = Offset(sheenX - sheenWidth, 0f),
                    end = Offset(sheenX + sheenWidth, size.height)
                )
                drawRoundRect(
                    brush = borderBrush,
                    cornerRadius = CornerRadius(AiHealthySpacing.CardRadius.toPx()),
                    style = Stroke(width = 1.4.dp.toPx())
                )
            }
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                onClick = onAskAiClick
            )
            .padding(AiHealthySpacing.CardPadding)
    ) {
        Column(modifier = Modifier.animateContentSize(animationSpec = AiHealthyMotion.progressSpring())) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MascotIllustration(
                        mascot = MascotType.MINDI,
                        size = 40.dp,
                        showRing = true,
                        contentDescription = "Mindi AI Coach"
                    )
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = AiHealthyColors.OnAccentPurpleContainer
                        )
                        Text(
                            text = if (message != null) "Theo yêu cầu · Ước tính" else "Cùng Mindi · Chưa tạo hôm nay",
                            style = MaterialTheme.typography.labelSmall,
                            color = AiHealthyColors.AccentPurpleDark
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = AiHealthyColors.AccentPurpleDark,
                        modifier = Modifier
                            .size(14.dp)
                            .graphicsLayer {
                                val s = sparkleScaleState.value
                                scaleX = s
                                scaleY = s
                            }
                    )
                    Text(
                        text = if (message != null) "Mở chat" else "Xem",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = AiHealthyColors.AccentPurpleDark
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = AiHealthyColors.AccentPurpleDark,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            AnimatedContent(
                targetState = isGenerating,
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                label = "insightBodySkeleton"
            ) { generating ->
                if (generating) {
                    val shimmerTransition = rememberInfiniteTransition(label = "insightSkeletonShimmer")
                    val shimmerProgress = shimmerTransition.animateFloat(
                        initialValue = 0f,
                        targetValue = 1f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(durationMillis = 1200, easing = LinearEasing),
                            repeatMode = RepeatMode.Restart
                        ),
                        label = "shimmerOffset"
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(1f, 0.92f, 0.62f).forEach { widthFraction ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(widthFraction)
                                    .height(12.dp)
                                    .clip(RoundedCornerShape(100.dp))
                                    .background(AiHealthyColors.AccentPurple.copy(alpha = 0.22f))
                                    .shimmerSweep(
                                        progressProvider = { shimmerProgress.value },
                                        highlightColor = Color.White.copy(alpha = 0.68f)
                                    )
                            )
                        }
                    }
                } else {
                    Text(
                        text = message ?: "Chưa có nhận xét nào được tạo. Hệ thống không tự động chạy AI nền — hãy bấm \"Tạo nhận xét\" khi bạn cần tổng kết hôm nay.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AiHealthyColors.OnAccentPurpleContainer
                    )
                }
            }
            if (onGenerateInsight != null) {
                Spacer(Modifier.height(12.dp))
                val btnInteraction = remember { MutableInteractionSource() }
                Surface(
                    modifier = Modifier
                        .pressScale(btnInteraction, pressedScale = 0.95f)
                        .clip(RoundedCornerShape(100.dp))
                        .clickable(
                            interactionSource = btnInteraction,
                            indication = ripple(),
                            enabled = !isGenerating,
                            onClick = onGenerateInsight
                        ),
                    shape = RoundedCornerShape(100.dp),
                    color = if (message == null) AiHealthyColors.AccentPurpleDark else AiHealthyColors.Surface.copy(alpha = 0.92f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (isGenerating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                strokeWidth = 2.dp,
                                color = if (message == null) Color.White else AiHealthyColors.AccentPurpleDark
                            )
                        } else {
                            Icon(
                                imageVector = if (message == null) Icons.Rounded.AutoAwesome else Icons.Rounded.Refresh,
                                contentDescription = null,
                                tint = if (message == null) Color.White else AiHealthyColors.AccentPurpleDark,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Text(
                            text = when {
                                isGenerating -> "Đang tạo nhận xét..."
                                message == null -> "Tạo nhận xét"
                                else -> "Làm mới nhận xét"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (message == null) Color.White else AiHealthyColors.AccentPurpleDark
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WeightTrendChart(
    records: List<WeightRecord>,
    targetWeightKg: Double,
    modifier: Modifier = Modifier
) {
    if (records.size < 2) {
        InfoCard(modifier = modifier, containerColor = AiHealthyColors.SurfaceLow, borderColor = null) {
            Text(
                text = "Cần ít nhất 2 bản ghi cân nặng để hiển thị đường xu hướng.",
                style = MaterialTheme.typography.bodyMedium,
                color = AiHealthyColors.TextSecondary
            )
        }
        return
    }

    val minValue = minOf(records.minOf { it.weightKg }, targetWeightKg) - 1.0
    val maxValue = maxOf(records.maxOf { it.weightKg }, targetWeightKg) + 1.0
    val range = (maxValue - minValue).coerceAtLeast(1.0)
    val latest = records.last().weightKg
    val first = records.first().weightKg
    val delta = latest - first
    val drawProgress = remember(records) { Animatable(0f) }
    LaunchedEffect(records) {
        drawProgress.snapTo(0f)
        drawProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 680, easing = AiHealthyMotion.EmphasizedEasing)
        )
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
                .semantics {
                    contentDescription = "Biểu đồ cân nặng từ ${records.first().dateLabel} (${first} kg) đến ${records.last().dateLabel} (${latest} kg). Mục tiêu ${targetWeightKg} kg."
                }
        ) {
            val hPad = 14.dp.toPx()
            val vPad = 14.dp.toPx()
            val chartW = size.width - hPad * 2
            val chartH = size.height - vPad * 2
            val progress = drawProgress.value

            fun yFor(value: Double): Float {
                val ratio = ((value - minValue) / range).toFloat()
                return vPad + chartH * (1f - ratio)
            }

            // Soft horizontal guides
            repeat(3) { step ->
                val y = vPad + (chartH / 2f) * step
                drawLine(
                    color = AiHealthyColors.Border,
                    start = Offset(hPad, y),
                    end = Offset(size.width - hPad, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            // Target line
            val targetY = yFor(targetWeightKg)
            drawLine(
                color = AiHealthyColors.PrimaryDark.copy(alpha = 0.55f),
                start = Offset(hPad, targetY),
                end = Offset(size.width - hPad, targetY),
                strokeWidth = 1.5.dp.toPx()
            )

            // Self-drawing line path via PathMeasure
            val fullPath = Path()
            val points = records.mapIndexed { idx, rec ->
                val x = hPad + (chartW * idx / (records.lastIndex.coerceAtLeast(1)))
                val y = yFor(rec.weightKg)
                Offset(x, y)
            }
            points.forEachIndexed { idx, pt ->
                if (idx == 0) fullPath.moveTo(pt.x, pt.y) else fullPath.lineTo(pt.x, pt.y)
            }
            val partialPath = Path()
            val measure = PathMeasure().apply { setPath(fullPath, false) }
            measure.getSegment(0f, measure.length * progress, partialPath, true)
            drawPath(
                path = partialPath,
                color = AiHealthyColors.Primary,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )
            points.forEachIndexed { idx, pt ->
                val threshold = if (points.size <= 1) 0f else (idx.toFloat() / points.lastIndex) * 0.8f
                val pointScale = ((progress - threshold) * 5f).coerceIn(0f, 1f)
                if (pointScale > 0f) {
                    val isLast = idx == points.lastIndex
                    val radius = (if (isLast) 6.dp.toPx() else 4.5.dp.toPx()) * pointScale
                    drawCircle(
                        color = if (isLast) AiHealthyColors.PrimaryDark else AiHealthyColors.Surface,
                        radius = radius,
                        center = pt
                    )
                    drawCircle(
                        color = AiHealthyColors.Primary,
                        radius = radius,
                        center = pt,
                        style = Stroke(width = 2.dp.toPx())
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = records.first().dateLabel,
                style = MaterialTheme.typography.labelSmall,
                color = AiHealthyColors.TextSecondary
            )
            Text(
                text = "Thay đổi: ${String.format(Locale.US, "%+.1f", delta)} kg · Mục tiêu ${String.format(Locale.US, "%.1f", targetWeightKg)} kg",
                style = MaterialTheme.typography.labelSmall.tabular(),
                color = AiHealthyColors.TextSecondary
            )
            Text(
                text = records.last().dateLabel,
                style = MaterialTheme.typography.labelSmall,
                color = AiHealthyColors.TextSecondary
            )
        }
    }
}

/**
 * Draw-phase-animated grouped bar chart comparing Intake kcal vs Dynamic TDEE (FR-027 / UC-06).
 * Tapping any period column selects it to show exact estimated numbers without cluttering bars.
 */
@Composable
fun EnergyStatsBarChart(
    entries: List<EnergyStatEntry>,
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (entries.isEmpty()) {
        InfoCard(modifier = modifier, containerColor = AiHealthyColors.SurfaceLow, borderColor = null) {
            Text(
                text = "Chưa có dữ liệu thống kê năng lượng trong khoảng thời gian này.",
                style = MaterialTheme.typography.bodyMedium,
                color = AiHealthyColors.TextSecondary
            )
        }
        return
    }

    val safeSelected = selectedIndex.coerceIn(0, entries.lastIndex)
    val selectedEntry = entries[safeSelected]
    val avgTargetKcal = entries.map { it.targetKcal }.average().roundToInt()
    val maxVal = maxOf(
        entries.maxOf { maxOf(it.intakeKcal, it.dynamicTdeeKcal) },
        avgTargetKcal,
        1500
    ).toFloat() * 1.12f

    val drawProgress = remember(entries) { Animatable(0f) }
    LaunchedEffect(entries) {
        drawProgress.snapTo(0f)
        drawProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 640, easing = AiHealthyMotion.EmphasizedEasing)
        )
    }

    Column(modifier = modifier.fillMaxWidth()) {
        // Compact Legend
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendDot(color = AiHealthyColors.Primary, label = "Đã nạp")
            LegendDot(color = AiHealthyColors.AccentBlue, label = "Tiêu hao (TDEE)")
            LegendDot(color = AiHealthyColors.AccentPurpleDark.copy(alpha = 0.7f), label = "TB mục tiêu")
        }

        Spacer(Modifier.height(12.dp))

        // Animated Bars Canvas with touch/drag scrubbing + floating peak value badge (draw-phase only)
        val haptics = LocalHapticFeedback.current
        val textMeasurer = rememberTextMeasurer()
        val badgeTextStyle = MaterialTheme.typography.labelSmall.tabular().copy(
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        fun indexForX(xPx: Float, widthPx: Float): Int {
            val hPadPx = with(androidx.compose.ui.unit.Density(1f)) { 0f }
            val safeW = widthPx.coerceAtLeast(1f)
            return ((xPx - hPadPx) / safeW * entries.size).toInt().coerceIn(0, entries.lastIndex)
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(186.dp)
                .pointerInput(entries) {
                    detectTapGestures { offset ->
                        val next = indexForX(offset.x, size.width.toFloat())
                        if (next != safeSelected) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectIndex(next)
                        }
                    }
                }
                .pointerInput(entries) {
                    detectHorizontalDragGestures { change, _ ->
                        change.consume()
                        val next = indexForX(change.position.x, size.width.toFloat())
                        if (next != safeSelected) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectIndex(next)
                        }
                    }
                }
                .semantics {
                    contentDescription = "Biểu đồ cột năng lượng nạp và tiêu hao gồm ${entries.size} mốc (ước tính). Chạm hoặc kéo ngang để xem từng cột. Mục tiêu trung bình $avgTargetKcal kcal."
                }
        ) {
            val hPad = 8.dp.toPx()
            val vPadTop = 28.dp.toPx() // room for floating peak value badge
            val vPadBottom = 4.dp.toPx()
            val chartW = size.width - hPad * 2
            val chartH = size.height - vPadTop - vPadBottom
            val progress = drawProgress.value

            // Soft horizontal grid lines
            repeat(4) { step ->
                val y = vPadTop + (chartH / 3f) * step
                drawLine(
                    color = AiHealthyColors.Border,
                    start = Offset(hPad, y),
                    end = Offset(size.width - hPad, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            val groupW = chartW / entries.size
            val barW = (groupW * 0.28f).coerceIn(10.dp.toPx(), 24.dp.toPx())
            val barGap = 4.dp.toPx()
            val corner = CornerRadius(6.dp.toPx(), 6.dp.toPx())

            entries.forEachIndexed { idx, entry ->
                val centerX = hPad + groupW * idx + groupW / 2f
                val isSelected = idx == safeSelected
                val alphaFactor = if (isSelected) 1f else 0.40f
                val staggerStart = (idx.toFloat() / entries.size) * 0.25f
                val localProgress = ((progress - staggerStart) / 0.75f).coerceIn(0f, 1f)

                if (isSelected) {
                    drawRoundRect(
                        color = AiHealthyColors.PrimaryContainer.copy(alpha = 0.55f),
                        topLeft = Offset(centerX - barW - barGap - 5.dp.toPx(), vPadTop - 4.dp.toPx()),
                        size = Size((barW * 2) + barGap + 10.dp.toPx(), chartH + 8.dp.toPx()),
                        cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                    )
                }

                val intakeH = ((entry.intakeKcal / maxVal) * chartH * localProgress).coerceAtLeast(3.dp.toPx())
                val burnH = ((entry.dynamicTdeeKcal / maxVal) * chartH * localProgress).coerceAtLeast(3.dp.toPx())
                val intakeTop = vPadTop + chartH - intakeH
                val burnTop = vPadTop + chartH - burnH

                drawRoundRect(
                    color = AiHealthyColors.Primary.copy(alpha = alphaFactor),
                    topLeft = Offset(centerX - barW - barGap / 2f, intakeTop),
                    size = Size(barW, intakeH),
                    cornerRadius = corner
                )
                drawRoundRect(
                    color = AiHealthyColors.AccentBlue.copy(alpha = alphaFactor),
                    topLeft = Offset(centerX + barGap / 2f, burnTop),
                    size = Size(barW, burnH),
                    cornerRadius = corner
                )

                // Floating dark numeric badge directly above the selected bar group
                if (isSelected && localProgress > 0.55f) {
                    val peakY = minOf(intakeTop, burnTop)
                    val measured = textMeasurer.measure(
                        text = "${entry.intakeKcal}",
                        style = badgeTextStyle
                    )
                    val padH = 6.dp.toPx()
                    val padV = 2.dp.toPx()
                    val pillW = measured.size.width + padH * 2
                    val pillH = measured.size.height + padV * 2
                    val pillLeft = (centerX - pillW / 2f).coerceIn(2.dp.toPx(), size.width - pillW - 2.dp.toPx())
                    val pillTop = (peakY - pillH - 6.dp.toPx()).coerceAtLeast(0f)
                    drawRoundRect(
                        color = AiHealthyColors.TextPrimary.copy(alpha = ((localProgress - 0.55f) / 0.45f).coerceIn(0f, 1f)),
                        topLeft = Offset(pillLeft, pillTop),
                        size = Size(pillW, pillH),
                        cornerRadius = CornerRadius(100.dp.toPx(), 100.dp.toPx())
                    )
                    drawText(
                        textLayoutResult = measured,
                        topLeft = Offset(pillLeft + padH, pillTop + padV)
                    )
                }
            }

            // Average dynamic target reference line (dashed effect)
            val targetY = vPadTop + chartH * (1f - (avgTargetKcal / maxVal).coerceIn(0f, 1f))
            val dash = 8.dp.toPx()
            val gap = 6.dp.toPx()
            var x = hPad
            val endX = size.width - hPad
            while (x < endX) {
                val segEnd = (x + dash).coerceAtMost(endX)
                drawLine(
                    color = AiHealthyColors.AccentPurpleDark.copy(alpha = 0.65f),
                    start = Offset(x, targetY),
                    end = Offset(segEnd, targetY),
                    strokeWidth = 1.6.dp.toPx(),
                    cap = StrokeCap.Round
                )
                x += dash + gap
            }
        }

        Spacer(Modifier.height(6.dp))

        // Interactive X-axis labels
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            entries.forEachIndexed { idx, entry ->
                val isSelected = idx == safeSelected
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(100.dp))
                        .background(
                            if (isSelected) AiHealthyColors.PrimaryContainer else Color.Transparent
                        )
                        .clickable { onSelectIndex(idx) }
                        .padding(vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = entry.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) AiHealthyColors.PrimaryDark else AiHealthyColors.TextSecondary,
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Selected bar detail pill
        val net = selectedEntry.netBalanceKcal
        val netColor = if (net <= 0) AiHealthyColors.PrimaryDark else AiHealthyColors.OnAccentCoralContainer
        val netBg = if (net <= 0) AiHealthyColors.PrimaryContainer else AiHealthyColors.AccentCoralContainer
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(AiHealthyColors.SurfaceLow)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "${selectedEntry.label} · Ước tính",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = AiHealthyColors.TextPrimary
                )
                Text(
                    text = "Nạp ${selectedEntry.intakeKcal} · Tiêu ${selectedEntry.dynamicTdeeKcal} kcal (tập ${selectedEntry.exerciseBurnKcal})",
                    style = MaterialTheme.typography.bodySmall.tabular(),
                    color = AiHealthyColors.TextSecondary
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(100.dp))
                    .background(netBg)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "${if (net > 0) "+" else ""}$net kcal",
                    style = MaterialTheme.typography.labelSmall.tabular(),
                    fontWeight = FontWeight.Bold,
                    color = netColor
                )
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = AiHealthyColors.TextSecondary
        )
    }
}

@Composable
fun ChatMessageBubble(
    message: ChatMessage,
    onRetry: (() -> Unit)? = null,
    isDarkSurface: Boolean = false,
    modifier: Modifier = Modifier
) {
    val bgColor = when {
        message.isError && isDarkSurface -> AiHealthyColors.Error.copy(alpha = 0.28f)
        message.isError -> AiHealthyColors.ErrorContainer
        message.isUser && isDarkSurface -> AiHealthyColors.Primary.copy(alpha = 0.90f)
        message.isUser -> AiHealthyColors.PrimaryContainer
        isDarkSurface -> AiHealthyColors.OnDeepGlassFill
        else -> AiHealthyColors.Surface
    }
    val textColor = when {
        message.isError && isDarkSurface -> Color(0xFFFFD6D6)
        message.isError -> AiHealthyColors.OnErrorContainer
        message.isUser && isDarkSurface -> AiHealthyColors.OnPrimary
        message.isUser -> AiHealthyColors.OnPrimaryContainer
        isDarkSurface -> AiHealthyColors.OnDeepPrimary
        else -> AiHealthyColors.TextPrimary
    }
    val borderStroke = when {
        isDarkSurface && !message.isUser -> androidx.compose.foundation.BorderStroke(1.dp, AiHealthyColors.OnDeepGlassBorder)
        !isDarkSurface && !message.isUser && !message.isError -> androidx.compose.foundation.BorderStroke(1.dp, AiHealthyColors.Border)
        else -> null
    }
    val enterAnim = remember(message.id) { Animatable(0f) }
    LaunchedEffect(message.id) {
        enterAnim.animateTo(1f, tween(durationMillis = 240, easing = AiHealthyMotion.EmphasizedEasing))
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = enterAnim.value
                translationY = (1f - enterAnim.value) * 18.dp.toPx()
            },
        horizontalAlignment = if (message.isUser) Alignment.End else Alignment.Start
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (message.isUser) 18.dp else 4.dp,
                bottomEnd = if (message.isUser) 4.dp else 18.dp
            ),
            color = bgColor,
            border = borderStroke,
            modifier = Modifier.fillMaxWidth(0.86f)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                if (!message.isUser && !message.sourceBadge.isNullOrBlank()) {
                    StatusPill(
                        text = message.sourceBadge,
                        containerColor = if (isDarkSurface) AiHealthyColors.OnDeepGlassStrong else AiHealthyColors.AccentPurpleContainer,
                        contentColor = if (isDarkSurface) AiHealthyColors.OnDeepPrimary else AiHealthyColors.OnAccentPurpleContainer
                    )
                    Spacer(Modifier.height(6.dp))
                }
                Text(
                    text = message.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = textColor
                )
                if (message.isError && onRetry != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Thử gửi lại",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkSurface) Color(0xFFFFB4B4) else AiHealthyColors.Error,
                        modifier = Modifier.clickable(onClick = onRetry)
                    )
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = message.timestampLabel,
            style = MaterialTheme.typography.labelSmall,
            color = if (isDarkSurface) AiHealthyColors.OnDeepSecondary.copy(alpha = 0.8f) else AiHealthyColors.TextSecondary,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
    }
}
