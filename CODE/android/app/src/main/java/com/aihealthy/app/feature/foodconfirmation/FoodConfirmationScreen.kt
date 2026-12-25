package com.aihealthy.app.feature.foodconfirmation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.aihealthy.app.core.components.AiHealthyBackground
import com.aihealthy.app.core.components.AnimatedOdometerNumber
import com.aihealthy.app.core.components.AppTopBar
import com.aihealthy.app.core.components.BannerTone
import com.aihealthy.app.core.components.ConfirmDialog
import com.aihealthy.app.core.components.EstimatedBadge
import com.aihealthy.app.core.components.InfoCard
import com.aihealthy.app.core.components.InlineBanner
import com.aihealthy.app.core.components.MorphingConfirmButton
import com.aihealthy.app.core.components.PrimaryButton
import com.aihealthy.app.core.components.ScreenWorld
import com.aihealthy.app.core.components.SecondaryButton
import com.aihealthy.app.core.components.StatusPill
import com.aihealthy.app.core.design.colors.AiHealthyColors
import com.aihealthy.app.core.design.dimensions.AiHealthySpacing
import com.aihealthy.app.core.design.theme.AiHealthyTheme
import com.aihealthy.app.core.design.typography.tabular
import com.aihealthy.app.data.demo.DemoUiDataSource
import com.aihealthy.app.domain.model.CatalogFoodItem
import com.aihealthy.app.domain.model.DetectedFoodDraft
import com.aihealthy.app.domain.model.MealType
import com.aihealthy.app.domain.usecase.EnergyCalculations
import com.aihealthy.app.feature.nutrition.FoodSearchSheet
import kotlin.math.roundToInt

/**
 * Mandatory human-in-the-loop confirmation screen (BR-003).
 * AI outputs remain temporary drafts until the user explicitly taps Confirm & Save.
 */
@Composable
fun FoodConfirmationScreen(
    draftItems: List<DetectedFoodDraft>,
    selectedMealType: MealType,
    isSaving: Boolean,
    photoUri: String? = null,
    foodCatalog: List<CatalogFoodItem> = emptyList(),
    onCreateCustomFood: (CatalogFoodItem) -> Unit = {},
    onDeleteCustomFood: (CatalogFoodItem) -> Unit = {},
    onSelectMealType: (MealType) -> Unit,
    onAdjustPortion: (itemId: String, stepUp: Boolean) -> Unit,
    onSelectUnit: (itemId: String, unitIndex: Int) -> Unit,
    onUpdateItem: (DetectedFoodDraft) -> Unit,
    onAddItem: (DetectedFoodDraft) -> Unit,
    onRemoveItem: (itemId: String) -> Unit,
    onConfirmSave: () -> Unit,
    onDiscard: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showDiscardDialog by remember { mutableStateOf(false) }
    var editingDraft by remember { mutableStateOf<DetectedFoodDraft?>(null) }
    var showAddSheet by remember { mutableStateOf(false) }
    var focusGramsInEditor by remember { mutableStateOf(false) }
    var isConfirmMorphed by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current

    LaunchedEffect(isConfirmMorphed) {
        if (isConfirmMorphed) {
            delay(520)
            onConfirmSave()
        }
    }

    if (showAddSheet) {
        if (foodCatalog.isNotEmpty()) {
            FoodSearchSheet(
                title = "Thêm món vào bữa ăn",
                catalog = foodCatalog,
                onSelectFood = { selected ->
                    showAddSheet = false
                    focusGramsInEditor = false
                    editingDraft = selected.toDraft()
                },
                onCreateCustomFood = onCreateCustomFood,
                onDeleteCustomFood = onDeleteCustomFood,
                onDismiss = { showAddSheet = false }
            )
        } else {
            FoodDraftEditorSheet(
                initialDraft = null,
                onDismiss = { showAddSheet = false },
                onSave = { newDraft ->
                    onAddItem(newDraft)
                    showAddSheet = false
                }
            )
        }
    }

    editingDraft?.let { draft ->
        val isExisting = draftItems.any { it.id == draft.id }
        FoodDraftEditorSheet(
            initialDraft = draft,
            focusGramsOnOpen = focusGramsInEditor,
            onDismiss = {
                editingDraft = null
                focusGramsInEditor = false
            },
            onSave = { updated ->
                if (isExisting) onUpdateItem(updated) else onAddItem(updated)
                editingDraft = null
                focusGramsInEditor = false
            }
        )
    }

    if (showDiscardDialog) {
        ConfirmDialog(
            title = "Hủy kết quả nhận diện?",
            message = "Các món AI nhận diện đang là dữ liệu tạm và sẽ không được lưu vào nhật ký bữa ăn.",
            confirmLabel = "Hủy bỏ",
            dismissLabel = "Tiếp tục sửa",
            isDestructive = true,
            onConfirm = {
                showDiscardDialog = false
                onDiscard()
            },
            onDismiss = { showDiscardDialog = false }
        )
    }

    val totalKcal = draftItems.sumOf { item ->
        item.kcalPer100g?.let { EnergyCalculations.scalePer100g(it, item.grams).roundToInt() } ?: 0
    }
    val totalProtein = draftItems.sumOf { item ->
        item.proteinPer100g?.let { EnergyCalculations.scalePer100g(it, item.grams) } ?: 0.0
    }
    val totalCarbs = draftItems.sumOf { item ->
        item.carbsPer100g?.let { EnergyCalculations.scalePer100g(it, item.grams) } ?: 0.0
    }
    val totalFat = draftItems.sumOf { item ->
        item.fatPer100g?.let { EnergyCalculations.scalePer100g(it, item.grams) } ?: 0.0
    }
    val hasMissingNutrition = draftItems.any { !it.hasCompleteNutrition }

    AiHealthyBackground(world = ScreenWorld.CONFIRMATION, modifier = modifier) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        topBar = {
            AppTopBar(
                title = "Xác nhận bữa ăn",
                subtitle = "Dữ liệu AI tạm thời — kiểm tra trước khi lưu",
                onBackClick = { showDiscardDialog = true },
                containerColor = Color.Transparent
            )
        },
        bottomBar = {
            Surface(
                color = AiHealthyColors.Surface,
                border = BorderStroke(1.dp, AiHealthyColors.Border)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = AiHealthySpacing.ScreenHorizontal, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Tổng ước tính (${draftItems.size} món)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AiHealthyColors.TextSecondary
                        )
                        AnimatedOdometerNumber(
                            value = totalKcal,
                            suffix = " kcal",
                            style = MaterialTheme.typography.titleLarge,
                            color = AiHealthyColors.TextPrimary
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SecondaryButton(
                            text = "Hủy",
                            onClick = { showDiscardDialog = true },
                            enabled = !isConfirmMorphed,
                            modifier = Modifier.weight(0.38f)
                        )
                        MorphingConfirmButton(
                            text = "Xác nhận & Lưu",
                            isConfirmed = isConfirmMorphed,
                            leadingIcon = Icons.Rounded.Check,
                            enabled = draftItems.isNotEmpty(),
                            isLoading = isSaving,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                isConfirmMorphed = true
                            },
                            modifier = Modifier.weight(0.62f)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                horizontal = AiHealthySpacing.ScreenHorizontal,
                vertical = 12.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                // Original photo preview container (renders real captured/picked image via Coil)
                val context = LocalContext.current
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(196.dp),
                    shape = RoundedCornerShape(22.dp),
                    color = AiHealthyColors.SurfaceHigh,
                    border = BorderStroke(1.dp, AiHealthyColors.Border)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (!photoUri.isNullOrBlank()) {
                            AsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data(photoUri)
                                    .crossfade(true)
                                    .build(),
                                contentDescription = "Ảnh món ăn đã chụp hoặc chọn",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Rounded.PhotoCamera,
                                    contentDescription = null,
                                    tint = AiHealthyColors.TextSecondary,
                                    modifier = Modifier.size(34.dp)
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "Chưa có ảnh đính kèm",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = AiHealthyColors.TextPrimary
                                )
                                Text(
                                    text = "Bạn có thể nhập khẩu phần thủ công hoặc quay lại chụp ảnh",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AiHealthyColors.TextSecondary
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp)
                        ) {
                            StatusPill(
                                text = "AI tạm thời",
                                icon = Icons.Rounded.AutoAwesome,
                                containerColor = AiHealthyColors.AccentPurpleContainer.copy(alpha = 0.94f),
                                contentColor = AiHealthyColors.OnAccentPurpleContainer
                            )
                        }
                    }
                }
            }

            if (hasMissingNutrition) {
                item {
                    InlineBanner(
                        message = "Một số thành phần chưa có dữ liệu dinh dưỡng chuẩn. Giá trị thiếu không được tự bịa — bạn có thể chỉnh sửa hoặc xóa trước khi lưu.",
                        tone = BannerTone.WARNING
                    )
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Lưu vào bữa ăn",
                        style = MaterialTheme.typography.titleSmall,
                        color = AiHealthyColors.TextPrimary
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MealType.entries.forEach { mealType ->
                            FilterChip(
                                selected = selectedMealType == mealType,
                                onClick = { onSelectMealType(mealType) },
                                label = { Text(mealType.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AiHealthyColors.PrimaryContainer,
                                    selectedLabelColor = AiHealthyColors.OnPrimaryContainer
                                )
                            )
                        }
                    }
                }
            }

            item {
                InfoCard(contentPadding = PaddingValues(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Tổng macro sau chỉnh sửa",
                            style = MaterialTheme.typography.titleSmall,
                            color = AiHealthyColors.TextPrimary
                        )
                        EstimatedBadge()
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        SummaryMiniMetric("Protein", "${totalProtein.roundToInt()}g", AiHealthyColors.PrimaryDark)
                        SummaryMiniMetric("Carbs", "${totalCarbs.roundToInt()}g", AiHealthyColors.AccentBlueDark)
                        SummaryMiniMetric("Fat", "${totalFat.roundToInt()}g", AiHealthyColors.OnAccentCoralContainer)
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Thành phần AI nhận diện",
                        style = MaterialTheme.typography.titleMedium,
                        color = AiHealthyColors.TextPrimary
                    )
                    TextButton(onClick = { showAddSheet = true }) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Thêm món", color = AiHealthyColors.PrimaryDark)
                    }
                }
            }

            itemsIndexed(draftItems, key = { _, item -> item.id }) { _, item ->
                DraftFoodItemCard(
                    item = item,
                    onAdjustPortion = { stepUp -> onAdjustPortion(item.id, stepUp) },
                    onSelectUnit = { idx -> onSelectUnit(item.id, idx) },
                    onEdit = {
                        focusGramsInEditor = false
                        editingDraft = item
                    },
                    onTapPortionText = {
                        focusGramsInEditor = item.activeUnit == null
                        editingDraft = item
                    },
                    onRemove = { onRemoveItem(item.id) }
                )
            }
        }
    }
    }
}

@Composable
private fun SummaryMiniMetric(label: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, style = MaterialTheme.typography.titleMedium.tabular(), color = color)
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = AiHealthyColors.TextSecondary)
    }
}

@Composable
private fun DraftFoodItemCard(
    item: DetectedFoodDraft,
    onAdjustPortion: (stepUp: Boolean) -> Unit,
    onSelectUnit: (Int) -> Unit,
    onEdit: () -> Unit,
    onTapPortionText: () -> Unit,
    onRemove: () -> Unit
) {
    val estKcal = item.kcalPer100g?.let { EnergyCalculations.scalePer100g(it, item.grams).roundToInt() }
    val macros = if (item.hasCompleteNutrition) {
        EnergyCalculations.calculateMacrosForGrams(item.proteinPer100g, item.carbsPer100g, item.fatPer100g, item.grams)
    } else null

    InfoCard(
        contentPadding = PaddingValues(16.dp),
        onClick = onEdit
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = AiHealthyColors.TextPrimary
                )
                Spacer(Modifier.height(4.dp))
                StatusPill(
                    text = item.confidenceLabel,
                    containerColor = when {
                        item.isManuallyEdited -> AiHealthyColors.AccentBlueContainer
                        item.hasCompleteNutrition -> AiHealthyColors.PrimaryContainer
                        else -> AiHealthyColors.WarningContainer
                    },
                    contentColor = when {
                        item.isManuallyEdited -> AiHealthyColors.OnAccentBlueContainer
                        item.hasCompleteNutrition -> AiHealthyColors.OnPrimaryContainer
                        else -> AiHealthyColors.OnWarningContainer
                    }
                )
            }
            Row {
                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Chỉnh sửa ${item.name}",
                        tint = AiHealthyColors.PrimaryDark
                    )
                }
                IconButton(onClick = onRemove) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Loại bỏ ${item.name}",
                        tint = AiHealthyColors.TextMuted
                    )
                }
            }
        }

        if (item.unitOptions.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item.unitOptions.forEachIndexed { index, unit ->
                    FilterChip(
                        selected = item.selectedUnitIndex == index,
                        onClick = { onSelectUnit(index) },
                        label = { Text("${unit.label} (${unit.gramsPerUnit.roundToInt()}g)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AiHealthyColors.SurfaceHigh,
                            selectedLabelColor = AiHealthyColors.TextPrimary
                        )
                    )
                }
                FilterChip(
                    selected = item.selectedUnitIndex == -1,
                    onClick = { onSelectUnit(-1) },
                    label = { Text("Gram") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AiHealthyColors.SurfaceHigh,
                        selectedLabelColor = AiHealthyColors.TextPrimary
                    )
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        HorizontalDivider(color = AiHealthyColors.Border)
        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = AiHealthyColors.SurfaceLow,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onAdjustPortion(false) }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Rounded.Remove,
                            contentDescription = if (item.activeUnit != null) "Giảm 0.5 ${item.activeUnit?.label}" else "Giảm khối lượng",
                            tint = AiHealthyColors.TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Text(
                    text = item.portionDisplayLabel,
                    style = MaterialTheme.typography.titleSmall.tabular(),
                    fontWeight = FontWeight.SemiBold,
                    color = AiHealthyColors.PrimaryDark,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onTapPortionText)
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = AiHealthyColors.SurfaceLow,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onAdjustPortion(true) }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Rounded.Add,
                            contentDescription = if (item.activeUnit != null) "Tăng 0.5 ${item.activeUnit?.label}" else "Tăng khối lượng",
                            tint = AiHealthyColors.TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (estKcal != null) "$estKcal kcal" else "Chưa rõ kcal",
                    style = MaterialTheme.typography.titleMedium.tabular(),
                    fontWeight = FontWeight.SemiBold,
                    color = if (estKcal != null) AiHealthyColors.TextPrimary else AiHealthyColors.Warning,
                    maxLines = 1
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = if (macros != null) {
                "Protein ${macros.proteinG.roundToInt()}g · Carbs ${macros.carbsG.roundToInt()}g · Fat ${macros.fatG.roundToInt()}g"
            } else {
                "Thiếu số liệu dinh dưỡng — chạm thẻ để bổ sung thủ công"
            },
            style = MaterialTheme.typography.bodySmall.tabular(),
            color = AiHealthyColors.TextSecondary
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun FoodConfirmationPreview() {
    AiHealthyTheme {
        FoodConfirmationScreen(
            draftItems = DemoUiDataSource.sampleDetectedDrafts,
            selectedMealType = MealType.LUNCH,
            isSaving = false,
            onSelectMealType = {},
            onAdjustPortion = { _, _ -> },
            onSelectUnit = { _, _ -> },
            onUpdateItem = {},
            onAddItem = {},
            onRemoveItem = {},
            onConfirmSave = {},
            onDiscard = {}
        )
    }
}
