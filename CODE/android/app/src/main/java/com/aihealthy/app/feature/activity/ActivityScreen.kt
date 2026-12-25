package com.aihealthy.app.feature.activity

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aihealthy.app.core.components.AiHealthyBackground
import com.aihealthy.app.core.components.AnimatedOdometerNumber
import com.aihealthy.app.core.components.AppTextField
import com.aihealthy.app.core.components.ConfirmDialog
import com.aihealthy.app.core.components.EmptyState
import com.aihealthy.app.core.components.EstimatedBadge
import com.aihealthy.app.core.components.InfoCard
import com.aihealthy.app.core.components.MascotIllustration
import com.aihealthy.app.core.components.MascotType
import com.aihealthy.app.core.components.PrimaryButton
import com.aihealthy.app.core.components.ScreenWorld
import com.aihealthy.app.core.components.SectionHeader
import com.aihealthy.app.core.components.WorkoutCard
import com.aihealthy.app.core.components.visualStyle
import com.aihealthy.app.core.design.colors.AiHealthyColors
import com.aihealthy.app.core.design.dimensions.AiHealthySpacing
import com.aihealthy.app.core.design.motion.AiHealthyMotion
import com.aihealthy.app.core.design.motion.staggeredEntrance
import com.aihealthy.app.core.design.theme.AiHealthyTheme
import com.aihealthy.app.core.design.typography.tabular
import com.aihealthy.app.data.demo.DemoUiDataSource
import com.aihealthy.app.domain.model.ExerciseCatalogItem
import com.aihealthy.app.domain.model.WorkoutLog
import kotlin.math.roundToInt

data class ActivityUiState(
    val workouts: List<WorkoutLog> = emptyList(),
    val catalog: List<ExerciseCatalogItem> = emptyList(),
    val eatBackRatio: Double = 0.75
) {
    val totalExerciseBurnKcal: Int get() = workouts.sumOf { it.estimatedBurnKcal }
}

@Composable
fun ActivityScreen(
    state: ActivityUiState,
    onLogWorkoutClick: (ExerciseCatalogItem?) -> Unit,
    onEditWorkout: (WorkoutLog) -> Unit,
    onConfirmDeleteWorkout: (WorkoutLog) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var pendingDelete by remember { mutableStateOf<WorkoutLog?>(null) }

    pendingDelete?.let { workout ->
        ConfirmDialog(
            title = "Xóa buổi tập?",
            message = "Xóa \"${workout.exerciseName}\" (${workout.durationMinutes} phút). Tổng calo vận động trong ngày sẽ được cập nhật.",
            confirmLabel = "Xóa buổi tập",
            isDestructive = true,
            onConfirm = {
                onConfirmDeleteWorkout(workout)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }

    val filteredCatalog = remember(searchQuery, state.catalog) {
        if (searchQuery.isBlank()) state.catalog
        else state.catalog.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
                it.category.contains(searchQuery, ignoreCase = true)
        }
    }
    val listState = rememberLazyListState()
    val entranceClock = remember { Animatable(0f) }
    val heroMountFactor = remember { Animatable(0f) }
    val density = LocalDensity.current
    val liftPx = with(density) { 14.dp.toPx() }
    val collapseRangePx = with(density) { 240.dp.toPx() }
    val headerReservePx = with(density) { 80.dp.toPx() }

    LaunchedEffect(Unit) {
        entranceClock.snapTo(0f)
        entranceClock.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 680, easing = LinearEasing)
        )
    }
    LaunchedEffect(Unit) {
        heroMountFactor.snapTo(0f)
        heroMountFactor.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 620, easing = AiHealthyMotion.EmphasizedEasing)
        )
    }

    val animatedExerciseBurn by animateIntAsState(
        targetValue = state.totalExerciseBurnKcal,
        animationSpec = tween(durationMillis = 380, easing = AiHealthyMotion.EmphasizedEasing),
        label = "exerciseBurnCounter"
    )
    val displayedBurn = (animatedExerciseBurn * heroMountFactor.value).roundToInt()

    AiHealthyBackground(world = ScreenWorld.ACTIVITY, modifier = modifier) {
    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(
            start = AiHealthySpacing.ScreenHorizontal,
            end = AiHealthySpacing.ScreenHorizontal,
            top = 16.dp,
            bottom = 148.dp
        ),
        verticalArrangement = Arrangement.spacedBy(AiHealthySpacing.Lg)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .staggeredEntrance(clockProvider = { entranceClock.value }, index = 0, liftPx = liftPx),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Vận động",
                        style = MaterialTheme.typography.headlineMedium,
                        color = AiHealthyColors.TextPrimary
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Cùng Movi ước tính Net MET rõ ràng",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AiHealthyColors.TextSecondary
                    )
                }
                MascotIllustration(
                    mascot = MascotType.MOVI,
                    size = 58.dp,
                    contentDescription = "Movi — huấn luyện viên vận động"
                )
            }
        }

        item {
            val cardShape = RoundedCornerShape(AiHealthySpacing.CardRadius)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .staggeredEntrance(clockProvider = { entranceClock.value }, index = 1, liftPx = liftPx)
                    .graphicsLayer {
                        val scrollPx = when (listState.firstVisibleItemIndex) {
                            0 -> (listState.firstVisibleItemScrollOffset - headerReservePx).coerceAtLeast(0f)
                            1 -> listState.firstVisibleItemScrollOffset.toFloat()
                            else -> collapseRangePx
                        }
                        val t = (scrollPx / collapseRangePx).coerceIn(0f, 1f)
                        val scale = 1f - (t * 0.035f)
                        scaleX = scale
                        scaleY = scale
                        alpha = 1f - (t * 0.12f)
                        translationY = scrollPx * 0.10f
                    }
                    .clip(cardShape)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                AiHealthyColors.AccentBlueContainer,
                                Color.White.copy(alpha = 0.94f),
                                AiHealthyColors.ActivityLavenderGlow.copy(alpha = 0.90f)
                            )
                        )
                    )
                    .border(
                        width = 1.dp,
                        color = AiHealthyColors.AccentBlue.copy(alpha = 0.34f),
                        shape = cardShape
                    )
                    .padding(AiHealthySpacing.CardPadding)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Exercise Burn hôm nay (100%)",
                            style = MaterialTheme.typography.titleSmall,
                            color = AiHealthyColors.OnAccentBlueContainer
                        )
                        EstimatedBadge(label = "Net MET")
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = AiHealthyColors.AccentCoral,
                            modifier = Modifier
                                .padding(bottom = 4.dp)
                                .size(28.dp)
                        )
                        AnimatedOdometerNumber(
                            value = state.totalExerciseBurnKcal,
                            style = MaterialTheme.typography.displaySmall,
                            color = AiHealthyColors.OnAccentBlueContainer
                        )
                        Text(
                            text = "kcal ước tính",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AiHealthyColors.OnAccentBlueContainer,
                            modifier = Modifier.padding(bottom = 5.dp)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Mục tiêu ăn động trên Trang chủ sẽ tính bù ${(state.eatBackRatio * 100).toInt()}% lượng calo này.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AiHealthyColors.OnAccentBlueContainer.copy(alpha = 0.85f)
                    )
                }
            }
        }

        item {
            PrimaryButton(
                text = "Ghi nhận buổi tập mới",
                leadingIcon = Icons.Rounded.Add,
                onClick = { onLogWorkoutClick(null) },
                modifier = Modifier.staggeredEntrance(
                    clockProvider = { entranceClock.value },
                    index = 2,
                    liftPx = liftPx
                )
            )
        }

        item {
            SectionHeader(
                title = "Đã ghi nhận hôm nay (${state.workouts.size})",
                modifier = Modifier.staggeredEntrance(
                    clockProvider = { entranceClock.value },
                    index = 3,
                    liftPx = liftPx
                )
            )
        }

        if (state.workouts.isEmpty()) {
            item {
                EmptyState(
                    icon = Icons.AutoMirrored.Rounded.DirectionsRun,
                    title = "Chưa có buổi tập nào",
                    description = "Chọn một hoạt động từ danh mục phổ biến bên dưới để ghi nhận buổi tập.",
                    iconContainerColor = AiHealthyColors.AccentBlueContainer,
                    iconTint = AiHealthyColors.AccentBlueDark,
                    modifier = Modifier.staggeredEntrance(
                        clockProvider = { entranceClock.value },
                        index = 4,
                        liftPx = liftPx
                    )
                )
            }
        } else {
            itemsIndexed(state.workouts, key = { _, w -> w.id }) { idx, workout ->
                WorkoutCard(
                    workout = workout,
                    onEdit = { onEditWorkout(workout) },
                    onDelete = { pendingDelete = workout },
                    modifier = Modifier
                        .animateItem(placementSpec = AiHealthyMotion.progressSpring())
                        .staggeredEntrance(
                            clockProvider = { entranceClock.value },
                            index = 4 + idx,
                            liftPx = liftPx
                        )
                )
            }
        }

        item {
            SectionHeader(
                title = "Danh mục bài tập phổ biến",
                modifier = Modifier.staggeredEntrance(
                    clockProvider = { entranceClock.value },
                    index = 5,
                    liftPx = liftPx
                )
            )
        }

        item {
            AppTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = "Tìm bài tập",
                placeholder = "Đi bộ, chạy bộ, yoga...",
                leadingIcon = Icons.Rounded.Search,
                modifier = Modifier.staggeredEntrance(
                    clockProvider = { entranceClock.value },
                    index = 6,
                    liftPx = liftPx
                )
            )
        }

        items(filteredCatalog, key = { it.id }) { item ->
            val intensityStyle = item.defaultIntensity.visualStyle()
            InfoCard(
                modifier = Modifier.animateItem(placementSpec = AiHealthyMotion.progressSpring()),
                contentPadding = PaddingValues(14.dp),
                onClick = { onLogWorkoutClick(item) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(intensityStyle.containerColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.DirectionsRun,
                                contentDescription = null,
                                tint = intensityStyle.textColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = AiHealthyColors.TextPrimary
                            )
                            Spacer(Modifier.height(2.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${item.category} · MET ${item.grossMet}",
                                    style = MaterialTheme.typography.bodySmall.tabular(),
                                    color = AiHealthyColors.TextSecondary
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(100.dp))
                                        .background(intensityStyle.containerColor)
                                        .padding(horizontal = 6.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = item.defaultIntensity.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = intensityStyle.textColor,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                    Text(
                        text = "Chọn",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = AiHealthyColors.PrimaryDark
                    )
                }
            }
        }
    }
    }
}

@Preview(showBackground = true)
@Composable
private fun ActivityScreenPreview() {
    AiHealthyTheme {
        ActivityScreen(
            state = ActivityUiState(
                workouts = DemoUiDataSource.sampleWorkouts,
                catalog = DemoUiDataSource.exerciseCatalog,
                eatBackRatio = 0.75
            ),
            onLogWorkoutClick = {},
            onEditWorkout = {},
            onConfirmDeleteWorkout = {}
        )
    }
}
