package com.aihealthy.app.feature.dashboard

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aihealthy.app.core.components.AiHealthyBackground
import com.aihealthy.app.core.components.AIInsightCard
import com.aihealthy.app.core.components.BannerTone
import com.aihealthy.app.core.components.CalorieBalanceCard
import com.aihealthy.app.core.components.ErrorState
import com.aihealthy.app.core.components.InfoCard
import com.aihealthy.app.core.components.InlineBanner
import com.aihealthy.app.core.components.LoadingState
import com.aihealthy.app.core.components.MacroProgressCard
import com.aihealthy.app.core.components.MascotIllustration
import com.aihealthy.app.core.components.MascotType
import com.aihealthy.app.core.components.ScreenWorld
import com.aihealthy.app.core.components.SectionHeader
import com.aihealthy.app.core.components.WorkoutCard
import com.aihealthy.app.core.components.visualStyle
import com.aihealthy.app.core.design.colors.AiHealthyColors
import com.aihealthy.app.core.design.dimensions.AiHealthySpacing
import com.aihealthy.app.core.design.motion.pressScale
import com.aihealthy.app.core.design.motion.staggeredEntrance
import com.aihealthy.app.core.design.theme.AiHealthyTheme
import com.aihealthy.app.core.design.typography.tabular
import com.aihealthy.app.data.demo.DemoUiDataSource
import com.aihealthy.app.domain.model.DailyEnergySnapshot
import com.aihealthy.app.domain.model.MacroNutrients
import com.aihealthy.app.domain.model.MealGroup
import com.aihealthy.app.domain.model.WorkoutLog

data class HomeUiState(
    val isLoading: Boolean = false,
    val isOffline: Boolean = false,
    val errorMessage: String? = null,
    val userName: String = "",
    val dateLabel: String = "",
    val energySnapshot: DailyEnergySnapshot? = null,
    val currentMacros: MacroNutrients = MacroNutrients.Zero,
    val targetMacros: MacroNutrients = MacroNutrients.Zero,
    val meals: List<MealGroup> = emptyList(),
    val workouts: List<WorkoutLog> = emptyList(),
    val dailyInsight: String? = null,
    val isGeneratingInsight: Boolean = false
)

@Composable
fun HomeScreen(
    state: HomeUiState,
    onAddMeal: () -> Unit,
    onLogWorkout: () -> Unit,
    onAskAi: () -> Unit,
    onGenerateInsight: () -> Unit = {},
    onOpenJournal: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenNutrition: () -> Unit,
    onOpenActivity: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val entranceClock = remember { Animatable(0f) }
    val density = LocalDensity.current
    val liftPx = with(density) { 14.dp.toPx() }
    val collapseRangePx = with(density) { 260.dp.toPx() }
    val headerReservePx = with(density) { 80.dp.toPx() }

    LaunchedEffect(Unit) {
        entranceClock.snapTo(0f)
        entranceClock.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 720, easing = LinearEasing)
        )
    }

    AiHealthyBackground(world = ScreenWorld.HOME, modifier = modifier) {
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
        verticalArrangement = Arrangement.spacedBy(AiHealthySpacing.SectionGap)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .staggeredEntrance(clockProvider = { entranceClock.value }, index = 0, liftPx = liftPx),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MascotIllustration(
                        mascot = MascotType.NOURI,
                        size = 52.dp,
                        contentDescription = null
                    )
                    Column {
                        Text(
                            text = if (state.userName.isNotBlank()) "Chào ${state.userName}" else "AI Healthy",
                            style = MaterialTheme.typography.headlineMedium,
                            color = AiHealthyColors.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = state.dateLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = AiHealthyColors.TextSecondary
                        )
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onOpenJournal,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(AiHealthyColors.Surface.copy(alpha = 0.88f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = "Mở nhật ký sức khỏe",
                            tint = AiHealthyColors.TextPrimary
                        )
                    }
                    IconButton(
                        onClick = onOpenProfile,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(AiHealthyColors.Surface.copy(alpha = 0.88f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = "Mở hồ sơ và cài đặt",
                            tint = AiHealthyColors.PrimaryDark
                        )
                    }
                }
            }
        }

        if (state.isOffline) {
            item {
                InlineBanner(
                    message = "Đang ngoại tuyến. Bạn vẫn xem được dữ liệu đã tải gần nhất; quét ảnh AI và AI Coach cần kết nối mạng.",
                    tone = BannerTone.INFO
                )
            }
        }

        when {
            state.isLoading -> item { LoadingState("Đang tổng hợp năng lượng hôm nay...") }
            state.errorMessage != null -> item {
                ErrorState(
                    title = "Không thể tải tổng quan",
                    description = state.errorMessage,
                    onRetry = onRetry
                )
            }
            state.energySnapshot != null -> {
                item {
                    CalorieBalanceCard(
                        snapshot = state.energySnapshot,
                        modifier = Modifier
                            .staggeredEntrance(clockProvider = { entranceClock.value }, index = 1, liftPx = liftPx)
                            .graphicsLayer {
                                val scrollPx = when (listState.firstVisibleItemIndex) {
                                    0 -> (listState.firstVisibleItemScrollOffset - headerReservePx).coerceAtLeast(0f)
                                    1 -> (headerReservePx + listState.firstVisibleItemScrollOffset).coerceAtLeast(0f)
                                    else -> collapseRangePx
                                }
                                val t = (scrollPx / collapseRangePx).coerceIn(0f, 1f)
                                val scale = 1f - (t * 0.045f)
                                scaleX = scale
                                scaleY = scale
                                alpha = 1f - (t * 0.14f)
                                translationY = scrollPx * 0.12f
                            }
                    )
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .staggeredEntrance(clockProvider = { entranceClock.value }, index = 2, liftPx = liftPx),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickActionPill(
                            label = "Thêm bữa",
                            icon = Icons.Rounded.Add,
                            containerColor = AiHealthyColors.Surface.copy(alpha = 0.94f),
                            iconContainerColor = AiHealthyColors.PrimaryContainer,
                            iconColor = AiHealthyColors.PrimaryDark,
                            contentColor = AiHealthyColors.TextPrimary,
                            borderColor = AiHealthyColors.Border,
                            onClick = onAddMeal,
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionPill(
                            label = "Ghi tập",
                            icon = Icons.AutoMirrored.Rounded.DirectionsRun,
                            containerColor = AiHealthyColors.AccentBlueContainer.copy(alpha = 0.92f),
                            iconContainerColor = AiHealthyColors.Surface.copy(alpha = 0.85f),
                            iconColor = AiHealthyColors.AccentBlueDark,
                            contentColor = AiHealthyColors.OnAccentBlueContainer,
                            borderColor = null,
                            onClick = onLogWorkout,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    MacroProgressCard(
                        current = state.currentMacros,
                        target = state.targetMacros,
                        modifier = Modifier.staggeredEntrance(
                            clockProvider = { entranceClock.value },
                            index = 3,
                            liftPx = liftPx
                        )
                    )
                }

                item {
                    AIInsightCard(
                        title = "AI Daily Insight",
                        message = state.dailyInsight,
                        isGenerating = state.isGeneratingInsight,
                        onGenerateInsight = onGenerateInsight,
                        onAskAiClick = onAskAi,
                        modifier = Modifier.staggeredEntrance(
                            clockProvider = { entranceClock.value },
                            index = 4,
                            liftPx = liftPx
                        )
                    )
                }

                item {
                    Column(
                        modifier = Modifier.staggeredEntrance(
                            clockProvider = { entranceClock.value },
                            index = 5,
                            liftPx = liftPx
                        ),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SectionHeader(
                            title = "Bữa ăn hôm nay",
                            actionLabel = "Xem tất cả",
                            onActionClick = onOpenNutrition
                        )
                        val loggedMeals = state.meals.filter { it.items.isNotEmpty() }
                        if (loggedMeals.isEmpty()) {
                            InfoCard(containerColor = AiHealthyColors.SurfaceLow, borderColor = null) {
                                Text(
                                    text = "Chưa có bữa ăn nào được xác nhận hôm nay. Chạm nút Quét ảnh ở giữa hoặc Thêm bữa để bắt đầu.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = AiHealthyColors.TextSecondary
                                )
                            }
                        } else {
                            InfoCard(contentPadding = PaddingValues(16.dp)) {
                                loggedMeals.forEachIndexed { idx, group ->
                                    val rowInteraction = remember { MutableInteractionSource() }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .pressScale(rowInteraction, pressedScale = 0.975f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable(
                                                interactionSource = rowInteraction,
                                                indication = ripple(),
                                                onClick = onOpenNutrition
                                            )
                                            .padding(vertical = 8.dp, horizontal = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            val mealStyle = group.type.visualStyle()
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(mealStyle.containerColor),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = mealStyle.icon,
                                                    contentDescription = null,
                                                    tint = mealStyle.iconColor,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            Column {
                                                Text(
                                                    text = group.type.label,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = AiHealthyColors.TextPrimary
                                                )
                                                Text(
                                                    text = "${group.items.size} món đã ghi nhận",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = AiHealthyColors.TextSecondary
                                                )
                                            }
                                        }
                                        Text(
                                            text = "${group.totalKcal} kcal",
                                            style = MaterialTheme.typography.labelLarge.tabular(),
                                            color = AiHealthyColors.TextPrimary
                                        )
                                    }
                                    if (idx < loggedMeals.lastIndex) {
                                        HorizontalDivider(color = AiHealthyColors.Border)
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Column(
                        modifier = Modifier.staggeredEntrance(
                            clockProvider = { entranceClock.value },
                            index = 6,
                            liftPx = liftPx
                        ),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SectionHeader(
                            title = "Hoạt động trong ngày",
                            actionLabel = "Chi tiết",
                            onActionClick = onOpenActivity
                        )
                        if (state.workouts.isEmpty()) {
                            InfoCard(containerColor = AiHealthyColors.SurfaceLow, borderColor = null) {
                                Text(
                                    text = "Chưa ghi nhận buổi tập nào hôm nay. Calo vận động được ước tính theo công thức Net MET.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = AiHealthyColors.TextSecondary
                                )
                            }
                        } else {
                            state.workouts.forEach { workout ->
                                WorkoutCard(workout = workout, onEdit = onOpenActivity)
                            }
                        }
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun QuickActionPill(
    label: String,
    icon: ImageVector,
    containerColor: Color,
    iconContainerColor: Color,
    iconColor: Color,
    contentColor: Color,
    borderColor: Color?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        modifier = modifier
            .height(54.dp)
            .pressScale(interactionSource, pressedScale = 0.95f)
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                onClick = onClick
            ),
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = borderColor?.let { BorderStroke(1.dp, it) }
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(iconContainerColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.size(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    AiHealthyTheme {
        val currentMacros = DemoUiDataSource.sampleMeals
            .flatMap { it.items }
            .fold(MacroNutrients.Zero) { acc, item -> acc + item.macros }
        HomeScreen(
            state = HomeUiState(
                userName = DemoUiDataSource.sampleProfile.fullName,
                dateLabel = DemoUiDataSource.sampleEnergySnapshot.dateLabel,
                energySnapshot = DemoUiDataSource.sampleEnergySnapshot,
                currentMacros = currentMacros,
                targetMacros = DemoUiDataSource.sampleTargetMacros,
                meals = DemoUiDataSource.sampleMeals,
                workouts = DemoUiDataSource.sampleWorkouts,
                dailyInsight = "Bạn đã đạt 90% mục tiêu đạm hôm nay. Bữa tối có thể ưu tiên rau xanh và nguồn đạm nhẹ để cân bằng năng lượng."
            ),
            onAddMeal = {},
            onLogWorkout = {},
            onAskAi = {},
            onOpenJournal = {},
            onOpenProfile = {},
            onOpenNutrition = {},
            onOpenActivity = {},
            onRetry = {}
        )
    }
}
