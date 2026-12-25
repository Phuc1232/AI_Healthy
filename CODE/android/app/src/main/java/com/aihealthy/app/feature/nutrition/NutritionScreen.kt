package com.aihealthy.app.feature.nutrition

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.LinearProgressIndicator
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
import com.aihealthy.app.core.components.ConfirmDialog
import com.aihealthy.app.core.components.DateSelector
import com.aihealthy.app.core.components.EmptyState
import com.aihealthy.app.core.components.EstimatedBadge
import com.aihealthy.app.core.components.LoadingState
import com.aihealthy.app.core.components.MacroProgressCard
import com.aihealthy.app.core.components.MascotIllustration
import com.aihealthy.app.core.components.MascotType
import com.aihealthy.app.core.components.MealCard
import com.aihealthy.app.core.components.ScreenWorld
import com.aihealthy.app.core.design.colors.AiHealthyColors
import com.aihealthy.app.core.design.dimensions.AiHealthySpacing
import com.aihealthy.app.core.design.motion.AiHealthyMotion
import com.aihealthy.app.core.design.motion.staggeredEntrance
import com.aihealthy.app.core.design.theme.AiHealthyTheme
import com.aihealthy.app.core.design.typography.tabular
import com.aihealthy.app.data.demo.DemoUiDataSource
import com.aihealthy.app.domain.model.CatalogFoodItem
import com.aihealthy.app.domain.model.DetectedFoodDraft
import com.aihealthy.app.domain.model.FoodItem
import com.aihealthy.app.domain.model.FoodSourceType
import com.aihealthy.app.domain.model.MacroNutrients
import com.aihealthy.app.domain.model.MealGroup
import com.aihealthy.app.domain.model.MealType
import com.aihealthy.app.domain.usecase.EnergyCalculations
import com.aihealthy.app.feature.foodconfirmation.FoodDraftEditorSheet
import kotlin.math.roundToInt

data class NutritionUiState(
    val isLoading: Boolean = false,
    val dateLabel: String = "",
    val totalIntakeKcal: Int = 0,
    val targetKcal: Int = 0,
    val currentMacros: MacroNutrients = MacroNutrients.Zero,
    val targetMacros: MacroNutrients = MacroNutrients.Zero,
    val mealGroups: List<MealGroup> = emptyList(),
    val foodCatalog: List<CatalogFoodItem> = emptyList()
)

@Composable
fun NutritionScreen(
    state: NutritionUiState,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onScanFood: () -> Unit,
    onAddFoodToMeal: (MealType, FoodItem) -> Unit,
    onUpdateFoodInMeal: (MealType, FoodItem) -> Unit = { _, _ -> },
    onCreateCustomFood: (CatalogFoodItem) -> Unit = {},
    onDeleteCustomFood: (CatalogFoodItem) -> Unit = {},
    onConfirmDeleteFood: (MealType, FoodItem) -> Unit,
    modifier: Modifier = Modifier
) {
    var pendingDelete by remember { mutableStateOf<Pair<MealType, FoodItem>?>(null) }
    var activeMealForSearch by remember { mutableStateOf<MealType?>(null) }
    var pendingDraftForPortion by remember { mutableStateOf<Pair<MealType, DetectedFoodDraft>?>(null) }
    var editingSavedItem by remember { mutableStateOf<Pair<MealType, FoodItem>?>(null) }

    activeMealForSearch?.let { targetMeal ->
        FoodSearchSheet(
            title = "Thêm món vào ${targetMeal.label}",
            catalog = state.foodCatalog,
            onSelectFood = { selected ->
                activeMealForSearch = null
                pendingDraftForPortion = targetMeal to selected.toDraft()
            },
            onCreateCustomFood = onCreateCustomFood,
            onDeleteCustomFood = onDeleteCustomFood,
            onDismiss = { activeMealForSearch = null }
        )
    }

    pendingDraftForPortion?.let { (targetMeal, draft) ->
        FoodDraftEditorSheet(
            initialDraft = draft,
            onDismiss = { pendingDraftForPortion = null },
            onSave = { finalized ->
                val foodItem = FoodItem.fromDraft(
                    draft = finalized,
                    id = finalized.id,
                    isAiEstimated = false
                )
                onAddFoodToMeal(targetMeal, foodItem)
                pendingDraftForPortion = null
            }
        )
    }

    editingSavedItem?.let { (targetMeal, originalItem) ->
        FoodDraftEditorSheet(
            initialDraft = originalItem.toDraft(state.foodCatalog),
            onDismiss = { editingSavedItem = null },
            onSave = { updatedDraft ->
                val updated = FoodItem.fromDraft(
                    draft = updatedDraft,
                    id = originalItem.id,
                    isAiEstimated = !updatedDraft.isManuallyEdited
                )
                onUpdateFoodInMeal(targetMeal, updated)
                editingSavedItem = null
            }
        )
    }

    pendingDelete?.let { (mealType, item) ->
        ConfirmDialog(
            title = "Xóa món ăn?",
            message = "Xóa \"${item.name}\" khỏi ${mealType.label}. Tổng calo và macro trong ngày sẽ được tính lại.",
            confirmLabel = "Xóa món",
            isDestructive = true,
            onConfirm = {
                onConfirmDeleteFood(mealType, item)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }

    val listState = rememberLazyListState()
    val entranceClock = remember { Animatable(0f) }
    val heroMountFactor = remember { Animatable(0f) }
    val density = LocalDensity.current
    val liftPx = with(density) { 14.dp.toPx() }
    val collapseRangePx = with(density) { 240.dp.toPx() }
    val headerReservePx = with(density) { 130.dp.toPx() }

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

    AiHealthyBackground(world = ScreenWorld.NUTRITION, modifier = modifier) {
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
                        text = "Dinh dưỡng",
                        style = MaterialTheme.typography.headlineMedium,
                        color = AiHealthyColors.TextPrimary
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Cùng Nouri theo dõi bữa ăn & macro",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AiHealthyColors.TextSecondary
                    )
                }
                MascotIllustration(
                    mascot = MascotType.NOURI,
                    size = 58.dp,
                    contentDescription = "Nouri — huấn luyện viên dinh dưỡng"
                )
            }
        }

        item {
            DateSelector(
                dateLabel = state.dateLabel,
                onPreviousDay = onPreviousDay,
                onNextDay = onNextDay,
                modifier = Modifier.staggeredEntrance(
                    clockProvider = { entranceClock.value },
                    index = 1,
                    liftPx = liftPx
                )
            )
        }

        if (state.isLoading) {
            item { LoadingState("Đang tải nhật ký bữa ăn...") }
        } else {
            item {
                val rawRatio = if (state.targetKcal > 0) {
                    state.totalIntakeKcal.toFloat() / state.targetKcal.toFloat()
                } else 0f
                val targetProgress = rawRatio.coerceIn(0f, 1f)
                val progress by animateFloatAsState(
                    targetValue = targetProgress,
                    animationSpec = AiHealthyMotion.progressSpring(),
                    label = "nutritionKcalProgress"
                )
                val animatedIntake by animateIntAsState(
                    targetValue = state.totalIntakeKcal,
                    animationSpec = tween(durationMillis = 360, easing = AiHealthyMotion.EmphasizedEasing),
                    label = "nutritionIntakeCounter"
                )
                val displayedIntake = (animatedIntake * heroMountFactor.value).roundToInt()
                val percentText = "${(rawRatio * 100).roundToInt()}%"
                val cardShape = RoundedCornerShape(AiHealthySpacing.CardRadius)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .staggeredEntrance(clockProvider = { entranceClock.value }, index = 2, liftPx = liftPx)
                        .graphicsLayer {
                            val scrollPx = when {
                                listState.firstVisibleItemIndex < 2 ->
                                    (listState.firstVisibleItemScrollOffset - headerReservePx).coerceAtLeast(0f)
                                listState.firstVisibleItemIndex == 2 ->
                                    listState.firstVisibleItemScrollOffset.toFloat()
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
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.96f),
                                    AiHealthyColors.PrimaryContainer.copy(alpha = 0.72f)
                                )
                            )
                        )
                        .border(
                            width = 1.dp,
                            color = AiHealthyColors.Primary.copy(alpha = 0.28f),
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
                            Column {
                                Text(
                                    text = "Tổng năng lượng đã nạp",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AiHealthyColors.OnPrimaryContainer.copy(alpha = 0.85f)
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "$displayedIntake / ${state.targetKcal} kcal",
                                    style = MaterialTheme.typography.headlineSmall.tabular(),
                                    color = AiHealthyColors.TextPrimary
                                )
                            }
                            Column(
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                EstimatedBadge()
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(100.dp))
                                        .background(AiHealthyColors.Surface.copy(alpha = 0.85f))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "$percentText mục tiêu",
                                        style = MaterialTheme.typography.labelSmall.tabular(),
                                        fontWeight = FontWeight.SemiBold,
                                        color = AiHealthyColors.PrimaryDark
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = { (progress * heroMountFactor.value).coerceIn(0f, 1f) },
                            gapSize = 0.dp,
                            drawStopIndicator = {},
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(100.dp)),
                            color = AiHealthyColors.Primary,
                            trackColor = AiHealthyColors.Surface.copy(alpha = 0.80f)
                        )
                    }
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

            val totalItems = state.mealGroups.sumOf { it.items.size }
            if (totalItems == 0) {
                item {
                    EmptyState(
                        icon = Icons.Rounded.Restaurant,
                        title = "Chưa có bữa ăn nào",
                        description = "Hãy quét ảnh món ăn hoặc thêm món thủ công để bắt đầu theo dõi dinh dưỡng hôm nay.",
                        ctaLabel = "Quét món ngay",
                        onCtaClick = onScanFood,
                        modifier = Modifier.staggeredEntrance(
                            clockProvider = { entranceClock.value },
                            index = 4,
                            liftPx = liftPx
                        )
                    )
                }
            } else {
                itemsIndexed(state.mealGroups, key = { _, group -> group.type.name }) { idx, mealGroup ->
                    MealCard(
                        mealGroup = mealGroup,
                        onAddFood = { activeMealForSearch = mealGroup.type },
                        onFoodClick = { item -> editingSavedItem = mealGroup.type to item },
                        onDeleteFood = { item -> pendingDelete = mealGroup.type to item },
                        modifier = Modifier
                            .animateItem(
                                placementSpec = AiHealthyMotion.progressSpring()
                            )
                            .staggeredEntrance(
                                clockProvider = { entranceClock.value },
                                index = 4 + idx,
                                liftPx = liftPx
                            )
                    )
                }
            }
        }
    }
    }
}

@Preview(showBackground = true)
@Composable
private fun NutritionScreenPreview() {
    AiHealthyTheme {
        val allItems = DemoUiDataSource.sampleMeals.flatMap { it.items }
        NutritionScreen(
            state = NutritionUiState(
                dateLabel = "Hôm nay, 19/12",
                totalIntakeKcal = allItems.sumOf { it.kcal },
                targetKcal = 1630,
                currentMacros = allItems.fold(MacroNutrients.Zero) { acc, item -> acc + item.macros },
                targetMacros = DemoUiDataSource.sampleTargetMacros,
                mealGroups = DemoUiDataSource.sampleMeals,
                foodCatalog = DemoUiDataSource.sampleFoodCatalog
            ),
            onPreviousDay = {},
            onNextDay = {},
            onScanFood = {},
            onAddFoodToMeal = { _, _ -> },
            onConfirmDeleteFood = { _, _ -> }
        )
    }
}
