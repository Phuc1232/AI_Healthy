package com.aihealthy.app.feature.nutrition

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aihealthy.app.core.components.AppTextField
import com.aihealthy.app.core.components.ConfirmDialog
import com.aihealthy.app.core.components.EmptyState
import com.aihealthy.app.core.components.PrimaryButton
import com.aihealthy.app.core.components.SecondaryButton
import com.aihealthy.app.core.design.colors.AiHealthyColors
import com.aihealthy.app.core.design.motion.AiHealthyMotion
import com.aihealthy.app.core.design.motion.pressScale
import com.aihealthy.app.core.design.typography.tabular
import com.aihealthy.app.domain.model.CatalogFoodItem
import com.aihealthy.app.domain.model.FoodSourceType
import com.aihealthy.app.domain.model.FoodUnitOption
import kotlin.math.roundToInt

/**
 * Reusable food catalog search & USER_CUSTOM creation sheet (SRS UC-04: GET/POST/DELETE /foods).
 * Used by both NutritionScreen (+ add to meal) and FoodConfirmationScreen (+ add missing item).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodSearchSheet(
    title: String,
    catalog: List<CatalogFoodItem>,
    onSelectFood: (CatalogFoodItem) -> Unit,
    onCreateCustomFood: (CatalogFoodItem) -> Unit,
    onDeleteCustomFood: (CatalogFoodItem) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var searchQuery by remember { mutableStateOf("") }
    var selectedSource by remember { mutableStateOf<FoodSourceType?>(null) } // null = All
    var isCreatingCustom by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<CatalogFoodItem?>(null) }

    // Create custom food form state
    var customName by remember { mutableStateOf("") }
    var customUnitLabel by remember { mutableStateOf("phần") }
    var customUnitGrams by remember { mutableStateOf("100") }
    var customKcal by remember { mutableStateOf("") }
    var customProtein by remember { mutableStateOf("") }
    var customCarbs by remember { mutableStateOf("") }
    var customFat by remember { mutableStateOf("") }
    var formError by remember { mutableStateOf<String?>(null) }

    val filteredFoods = remember(catalog, searchQuery, selectedSource) {
        catalog.filter { item ->
            val matchesSource = selectedSource == null || item.sourceType == selectedSource
            val matchesQuery = searchQuery.isBlank() ||
                item.name.contains(searchQuery.trim(), ignoreCase = true)
            matchesSource && matchesQuery
        }
    }

    pendingDelete?.let { target ->
        ConfirmDialog(
            title = "Xóa món tự tạo?",
            message = "Xóa \"${target.name}\" khỏi danh mục cá nhân của bạn? Các bữa ăn đã lưu trước đó vẫn giữ nguyên snapshot dinh dưỡng.",
            confirmLabel = "Xóa món",
            isDestructive = true,
            onConfirm = {
                onDeleteCustomFood(target)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = AiHealthyColors.Surface
    ) {
        AnimatedContent(
            targetState = isCreatingCustom,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "foodSearchMode"
        ) { creating ->
            if (creating) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IconButton(onClick = { isCreatingCustom = false }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Quay lại danh sách",
                                tint = AiHealthyColors.TextPrimary
                            )
                        }
                        Column {
                            Text(
                                text = "Tạo món tự khai báo",
                                style = MaterialTheme.typography.titleLarge,
                                color = AiHealthyColors.TextPrimary
                            )
                            Text(
                                text = "Nguồn: USER_CUSTOM (chỉ hiển thị với tài khoản của bạn)",
                                style = MaterialTheme.typography.bodySmall,
                                color = AiHealthyColors.TextSecondary
                            )
                        }
                    }

                    AppTextField(
                        value = customName,
                        onValueChange = {
                            customName = it
                            formError = null
                        },
                        label = "Tên món ăn *",
                        placeholder = "Ví dụ: Cơm trộn ức gà nhà làm"
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AppTextField(
                            value = customUnitLabel,
                            onValueChange = { customUnitLabel = it },
                            label = "Đơn vị khẩu phần",
                            placeholder = "chén, đĩa, phần",
                            modifier = Modifier.weight(1f)
                        )
                        AppTextField(
                            value = customUnitGrams,
                            onValueChange = { customUnitGrams = it },
                            label = "Gram / 1 đơn vị",
                            placeholder = "100",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Text(
                        text = "Dinh dưỡng chuẩn trên 100g (hoặc 100ml)",
                        style = MaterialTheme.typography.labelLarge,
                        color = AiHealthyColors.TextPrimary
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AppTextField(
                            value = customKcal,
                            onValueChange = {
                                customKcal = it
                                formError = null
                            },
                            label = "Calo (kcal) *",
                            placeholder = "165",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        AppTextField(
                            value = customProtein,
                            onValueChange = { customProtein = it },
                            label = "Đạm (g)",
                            placeholder = "0",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AppTextField(
                            value = customCarbs,
                            onValueChange = { customCarbs = it },
                            label = "Carb (g)",
                            placeholder = "0",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        AppTextField(
                            value = customFat,
                            onValueChange = { customFat = it },
                            label = "Béo (g)",
                            placeholder = "0",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (!formError.isNullOrBlank()) {
                        Text(
                            text = formError!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = AiHealthyColors.Error
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SecondaryButton(
                            text = "Quay lại",
                            onClick = { isCreatingCustom = false },
                            modifier = Modifier.weight(0.38f)
                        )
                        PrimaryButton(
                            text = "Lưu & Chọn món",
                            onClick = {
                                val trimmedName = customName.trim()
                                val kcal = customKcal.replace(",", ".").toDoubleOrNull()
                                val unitG = customUnitGrams.replace(",", ".").toDoubleOrNull() ?: 100.0
                                if (trimmedName.length < 2) {
                                    formError = "Vui lòng nhập tên món (tối thiểu 2 ký tự)"
                                    return@PrimaryButton
                                }
                                if (kcal == null || kcal < 0.0 || kcal > 950.0) {
                                    formError = "Vui lòng nhập kcal hợp lệ (0 – 950 kcal / 100g)"
                                    return@PrimaryButton
                                }
                                if (unitG <= 0.0) {
                                    formError = "Khối lượng đơn vị cần lớn hơn 0g"
                                    return@PrimaryButton
                                }
                                val newItem = CatalogFoodItem(
                                    id = "custom-${System.currentTimeMillis()}",
                                    name = trimmedName,
                                    sourceType = FoodSourceType.USER_CUSTOM,
                                    unitOptions = listOf(
                                        FoodUnitOption(
                                            label = customUnitLabel.trim().ifBlank { "phần" },
                                            gramsPerUnit = unitG
                                        )
                                    ),
                                    kcalPer100g = kcal,
                                    proteinPer100g = customProtein.replace(",", ".").toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0,
                                    carbsPer100g = customCarbs.replace(",", ".").toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0,
                                    fatPer100g = customFat.replace(",", ".").toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0,
                                    isOwnedByUser = true
                                )
                                onCreateCustomFood(newItem)
                                onSelectFood(newItem)
                            },
                            modifier = Modifier.weight(0.62f)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            color = AiHealthyColors.TextPrimary
                        )
                        TextButton(
                            onClick = {
                                customName = searchQuery.trim()
                                formError = null
                                isCreatingCustom = true
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = AiHealthyColors.PrimaryDark,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Tự tạo",
                                color = AiHealthyColors.PrimaryDark,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    AppTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = "Tìm món ăn",
                        placeholder = "Cơm trắng, phở gà, ức gà...",
                        leadingIcon = Icons.Rounded.Search
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedSource == null,
                            onClick = { selectedSource = null },
                            label = { Text("Tất cả (${catalog.size})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AiHealthyColors.PrimaryContainer,
                                selectedLabelColor = AiHealthyColors.OnPrimaryContainer
                            )
                        )
                        FoodSourceType.entries.forEach { src ->
                            FilterChip(
                                selected = selectedSource == src,
                                onClick = { selectedSource = src },
                                label = { Text(src.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = sourceBadgeBg(src),
                                    selectedLabelColor = sourceBadgeFg(src)
                                )
                            )
                        }
                    }

                    if (filteredFoods.isEmpty()) {
                        EmptyState(
                            icon = Icons.Rounded.Restaurant,
                            title = "Không tìm thấy món phù hợp",
                            description = "Bạn có thể tự khai báo món này vào danh mục riêng (USER_CUSTOM).",
                            ctaLabel = "Tự tạo món mới",
                            onCtaClick = {
                                customName = searchQuery.trim()
                                formError = null
                                isCreatingCustom = true
                            }
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 180.dp, max = 380.dp)
                                .animateContentSize(animationSpec = AiHealthyMotion.progressSpring()),
                            contentPadding = PaddingValues(vertical = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(
                                items = filteredFoods,
                                key = { it.id },
                                contentType = { "catalog_food" }
                            ) { food ->
                                CatalogFoodRow(
                                    food = food,
                                    onClick = { onSelectFood(food) },
                                    onDelete = if (food.isOwnedByUser) {
                                        { pendingDelete = food }
                                    } else null,
                                    modifier = Modifier.animateItem(
                                        placementSpec = AiHealthyMotion.progressSpring()
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CatalogFoodRow(
    food: CatalogFoodItem,
    onClick: () -> Unit,
    onDelete: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val unitHint = food.unitOptions.firstOrNull()?.let {
        "1 ${it.label} ≈ ${it.gramsPerUnit.roundToInt()}g"
    } ?: "Theo 100g"
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .pressScale(interactionSource, pressedScale = 0.98f)
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                onClick = onClick
            ),
        shape = RoundedCornerShape(16.dp),
        color = AiHealthyColors.SurfaceLow,
        border = BorderStroke(1.dp, AiHealthyColors.Border)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = food.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = AiHealthyColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(100.dp))
                            .background(sourceBadgeBg(food.sourceType))
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = food.sourceType.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = sourceBadgeFg(food.sourceType),
                            maxLines = 1
                        )
                    }
                }
                Text(
                    text = "$unitHint · P ${food.proteinPer100g.roundToInt()}g · C ${food.carbsPer100g.roundToInt()}g · F ${food.fatPer100g.roundToInt()}g / 100g",
                    style = MaterialTheme.typography.bodySmall.tabular(),
                    color = AiHealthyColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${food.kcalPer100g.roundToInt()}",
                        style = MaterialTheme.typography.titleMedium.tabular(),
                        color = AiHealthyColors.TextPrimary
                    )
                    Text(
                        text = "kcal/100g",
                        style = MaterialTheme.typography.labelSmall,
                        color = AiHealthyColors.TextMuted
                    )
                }
                if (onDelete != null) {
                    Spacer(Modifier.width(4.dp))
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Xóa ${food.name}",
                            tint = AiHealthyColors.Error.copy(alpha = 0.8f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun sourceBadgeBg(source: FoodSourceType): Color = when (source) {
    FoodSourceType.VN_TABLE -> AiHealthyColors.PrimaryContainer
    FoodSourceType.USDA -> AiHealthyColors.AccentBlueContainer
    FoodSourceType.USER_CUSTOM -> AiHealthyColors.AccentPurpleContainer
}

private fun sourceBadgeFg(source: FoodSourceType): Color = when (source) {
    FoodSourceType.VN_TABLE -> AiHealthyColors.PrimaryDark
    FoodSourceType.USDA -> AiHealthyColors.AccentBlueDark
    FoodSourceType.USER_CUSTOM -> AiHealthyColors.AccentPurpleDark
}
