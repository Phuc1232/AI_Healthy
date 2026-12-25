package com.aihealthy.app.feature.foodconfirmation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aihealthy.app.core.components.AppTextField
import com.aihealthy.app.core.components.EstimatedBadge
import com.aihealthy.app.core.components.InfoCard
import com.aihealthy.app.core.components.PrimaryButton
import com.aihealthy.app.core.components.SecondaryButton
import com.aihealthy.app.core.design.colors.AiHealthyColors
import com.aihealthy.app.core.design.dimensions.AiHealthySpacing
import com.aihealthy.app.core.design.typography.tabular
import com.aihealthy.app.domain.model.DetectedFoodDraft
import com.aihealthy.app.domain.usecase.EnergyCalculations
import java.util.Locale
import kotlin.math.roundToInt

private enum class NutritionInputBasis(val label: String) {
    PER_PORTION("Theo khẩu phần này"),
    PER_100G("Theo 100g")
}

private val quickPortionQuantities = listOf(0.5, 1.0, 1.5, 2.0)

private fun formatCleanNumber(value: Double): String =
    if (value % 1.0 == 0.0) value.toInt().toString()
    else String.format(Locale.US, "%.2f", value).trimEnd('0').trimEnd('.')

/**
 * Reusable ModalBottomSheet for editing an AI-detected food item OR adding a custom ingredient.
 * Supports natural portion-unit quantities (e.g., 0.5 / 1 / 1.5 / 2 bowls) whenever trusted
 * unit-to-gram data exists (SRS §5.7), plus exact gram input and per-portion/per-100g nutrition.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodDraftEditorSheet(
    initialDraft: DetectedFoodDraft?, // null = add new custom item
    focusGramsOnOpen: Boolean = false,
    onDismiss: () -> Unit,
    onSave: (DetectedFoodDraft) -> Unit
) {
    val isCreateMode = initialDraft == null
    val haptics = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val unitOptions = initialDraft?.unitOptions.orEmpty()

    var name by remember { mutableStateOf(initialDraft?.name.orEmpty()) }
    var selectedUnitIndex by remember {
        mutableIntStateOf(
            when {
                focusGramsOnOpen -> -1
                initialDraft != null -> initialDraft.selectedUnitIndex
                else -> -1
            }
        )
    }
    var unitQtyText by remember {
        mutableStateOf(formatCleanNumber(initialDraft?.selectedUnitQuantity ?: 1.0))
    }
    var gramsText by remember {
        mutableStateOf(formatCleanNumber(initialDraft?.grams ?: 100.0))
    }

    var nutritionExpanded by remember {
        mutableStateOf(isCreateMode || initialDraft?.hasCompleteNutrition != true)
    }
    var nutritionBasis by remember {
        mutableStateOf(
            if (isCreateMode || initialDraft?.hasCompleteNutrition != true) NutritionInputBasis.PER_PORTION
            else NutritionInputBasis.PER_100G
        )
    }

    fun initialNutrientText(per100g: Double?): String {
        if (per100g == null) return ""
        val value = if (nutritionBasis == NutritionInputBasis.PER_100G) {
            per100g
        } else {
            val baseGrams = initialDraft?.grams ?: 100.0
            EnergyCalculations.scalePer100g(per100g, baseGrams)
        }
        return formatCleanNumber(value)
    }

    var kcalText by remember { mutableStateOf(initialNutrientText(initialDraft?.kcalPer100g)) }
    var proteinText by remember { mutableStateOf(initialNutrientText(initialDraft?.proteinPer100g)) }
    var carbsText by remember { mutableStateOf(initialNutrientText(initialDraft?.carbsPer100g)) }
    var fatText by remember { mutableStateOf(initialNutrientText(initialDraft?.fatPer100g)) }

    var nameError by remember { mutableStateOf<String?>(null) }
    var portionError by remember { mutableStateOf<String?>(null) }
    var nutritionError by remember { mutableStateOf<String?>(null) }

    val activeUnit = unitOptions.getOrNull(selectedUnitIndex)
    val parsedUnitQty = unitQtyText.replace(",", ".").toDoubleOrNull()
    val parsedGrams = gramsText.replace(",", ".").toDoubleOrNull()

    val effectiveGrams = if (activeUnit != null) {
        (parsedUnitQty ?: 0.0) * activeUnit.gramsPerUnit
    } else {
        parsedGrams ?: 0.0
    }

    fun toPer100gOrNull(rawText: String, gramsForConversion: Double): Double? {
        val cleaned = rawText.trim().replace(",", ".")
        if (cleaned.isEmpty()) return null
        val value = cleaned.toDoubleOrNull() ?: return null
        return if (nutritionBasis == NutritionInputBasis.PER_100G) {
            value
        } else {
            if (gramsForConversion <= 0.0) null else (value * 100.0) / gramsForConversion
        }
    }

    fun switchNutritionBasis(next: NutritionInputBasis) {
        if (next == nutritionBasis) return
        val g = effectiveGrams.coerceAtLeast(1.0)
        fun convert(text: String): String {
            val v = text.trim().replace(",", ".").toDoubleOrNull() ?: return text
            val converted = if (next == NutritionInputBasis.PER_100G) (v * 100.0) / g else (v * g) / 100.0
            return formatCleanNumber(converted)
        }
        kcalText = convert(kcalText)
        proteinText = convert(proteinText)
        carbsText = convert(carbsText)
        fatText = convert(fatText)
        nutritionBasis = next
    }

    val previewKcalPer100g = toPer100gOrNull(kcalText, effectiveGrams)
    val previewProteinPer100g = toPer100gOrNull(proteinText, effectiveGrams)
    val previewCarbsPer100g = toPer100gOrNull(carbsText, effectiveGrams)
    val previewFatPer100g = toPer100gOrNull(fatText, effectiveGrams)

    val previewTotalKcal = previewKcalPer100g?.let {
        EnergyCalculations.scalePer100g(it, effectiveGrams).roundToInt()
    }
    val previewMacros = if (
        previewProteinPer100g != null || previewCarbsPer100g != null || previewFatPer100g != null
    ) {
        EnergyCalculations.calculateMacrosForGrams(
            previewProteinPer100g,
            previewCarbsPer100g,
            previewFatPer100g,
            effectiveGrams
        )
    } else null

    fun applyAndSave() {
        val trimmedName = name.trim()
        nameError = if (trimmedName.isEmpty()) "Vui lòng nhập tên món ăn" else null

        portionError = if (activeUnit != null) {
            if (parsedUnitQty == null || parsedUnitQty <= 0.0) "Nhập số lượng lớn hơn 0" else null
        } else {
            if (parsedGrams == null || parsedGrams <= 0.0) "Nhập khối lượng lớn hơn 0g" else null
        }

        val allNums = listOf(kcalText, proteinText, carbsText, fatText)
        val hasBadNum = allNums.any { raw ->
            val c = raw.trim().replace(",", ".")
            c.isNotEmpty() && (c.toDoubleOrNull() == null || c.toDouble() < 0.0)
        }
        nutritionError = if (hasBadNum) "Các giá trị dinh dưỡng phải là số không âm." else null

        if (nameError != null || portionError != null || nutritionError != null) return

        val finalQty = if (activeUnit != null) parsedUnitQty ?: 1.0 else 1.0
        val finalGrams = effectiveGrams.coerceAtLeast(1.0)
        val newKcal100 = toPer100gOrNull(kcalText, finalGrams)
        val newP100 = toPer100gOrNull(proteinText, finalGrams)
        val newC100 = toPer100gOrNull(carbsText, finalGrams)
        val newF100 = toPer100gOrNull(fatText, finalGrams)

        val changedNameOrNutrition = initialDraft == null ||
            trimmedName != initialDraft.name ||
            newKcal100 != initialDraft.kcalPer100g ||
            newP100 != initialDraft.proteinPer100g ||
            newC100 != initialDraft.carbsPer100g ||
            newF100 != initialDraft.fatPer100g

        val result = DetectedFoodDraft(
            id = initialDraft?.id ?: "custom-${System.currentTimeMillis()}",
            name = trimmedName,
            grams = finalGrams,
            unitOptions = unitOptions,
            selectedUnitIndex = selectedUnitIndex,
            selectedUnitQuantity = finalQty,
            kcalPer100g = newKcal100,
            proteinPer100g = newP100,
            carbsPer100g = newC100,
            fatPer100g = newF100,
            confidenceLabel = when {
                isCreateMode -> "Thêm thủ công"
                changedNameOrNutrition -> "Đã chỉnh sửa tay"
                else -> initialDraft.confidenceLabel
            },
            isManuallyEdited = isCreateMode || changedNameOrNutrition || initialDraft.isManuallyEdited
        )
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        onSave(result)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = AiHealthyColors.Surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AiHealthySpacing.ScreenHorizontal, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = if (isCreateMode) "Thêm thành phần mới" else "Chỉnh sửa món ăn",
                style = MaterialTheme.typography.headlineSmall,
                color = AiHealthyColors.TextPrimary
            )

            // Live estimated preview card
            InfoCard(
                containerColor = AiHealthyColors.PrimaryContainer,
                borderColor = null,
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (activeUnit != null) {
                                "${formatCleanNumber(parsedUnitQty ?: 0.0)} ${activeUnit.label} (${effectiveGrams.roundToInt()}g)"
                            } else {
                                "${effectiveGrams.roundToInt()}g"
                            },
                            style = MaterialTheme.typography.labelMedium.tabular(),
                            color = AiHealthyColors.OnPrimaryContainer
                        )
                        Text(
                            text = if (previewTotalKcal != null) "$previewTotalKcal kcal" else "Chưa rõ kcal",
                            style = MaterialTheme.typography.titleLarge.tabular(),
                            color = AiHealthyColors.OnPrimaryContainer
                        )
                    }
                    EstimatedBadge(label = "Ước tính")
                }
                if (previewMacros != null) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "P ${previewMacros.proteinG.roundToInt()}g · C ${previewMacros.carbsG.roundToInt()}g · F ${previewMacros.fatG.roundToInt()}g",
                        style = MaterialTheme.typography.bodySmall.tabular(),
                        color = AiHealthyColors.OnPrimaryContainer
                    )
                }
            }

            AppTextField(
                value = name,
                onValueChange = {
                    name = it
                    nameError = null
                },
                label = "Tên món ăn",
                placeholder = "Ví dụ: Cơm tấm sườn bì, Canh chua...",
                errorMessage = nameError
            )

            // Portion section: natural units (when trusted conversion exists) + Gram fallback
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Khẩu phần ăn",
                    style = MaterialTheme.typography.titleSmall,
                    color = AiHealthyColors.TextPrimary
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    unitOptions.forEachIndexed { index, unit ->
                        FilterChip(
                            selected = selectedUnitIndex == index,
                            onClick = {
                                if (selectedUnitIndex != index) {
                                    selectedUnitIndex = index
                                    unitQtyText = formatCleanNumber(1.0)
                                    gramsText = formatCleanNumber(unit.gramsPerUnit)
                                    portionError = null
                                }
                            },
                            label = { Text("${unit.label} (${unit.gramsPerUnit.roundToInt()}g)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AiHealthyColors.PrimaryContainer,
                                selectedLabelColor = AiHealthyColors.OnPrimaryContainer
                            )
                        )
                    }
                    FilterChip(
                        selected = selectedUnitIndex == -1,
                        onClick = {
                            if (selectedUnitIndex != -1) {
                                gramsText = formatCleanNumber(effectiveGrams.coerceAtLeast(1.0))
                                selectedUnitIndex = -1
                                portionError = null
                            }
                        },
                        label = { Text("Gram (g)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AiHealthyColors.PrimaryContainer,
                            selectedLabelColor = AiHealthyColors.OnPrimaryContainer
                        )
                    )
                }

                if (unitOptions.isEmpty()) {
                    Text(
                        text = "Chưa có dữ liệu quy đổi chén/đĩa/muỗng cho món này nên mặc định nhập theo gram.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AiHealthyColors.TextSecondary
                    )
                }

                if (activeUnit != null) {
                    // Quick multiplier chips: 0.5 / 1 / 1.5 / 2
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        quickPortionQuantities.forEach { preset ->
                            val isSelected = parsedUnitQty != null && kotlin.math.abs(parsedUnitQty - preset) < 0.01
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    unitQtyText = formatCleanNumber(preset)
                                    portionError = null
                                },
                                label = {
                                    Box(
                                        modifier = Modifier.fillMaxWidth(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = formatCleanNumber(preset),
                                            style = MaterialTheme.typography.labelLarge.tabular(),
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AiHealthyColors.AccentBlueContainer,
                                    selectedLabelColor = AiHealthyColors.OnAccentBlueContainer
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Stepper -0.5 | decimal qty | +0.5
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StepperButton(
                            icon = Icons.Rounded.Remove,
                            contentDescription = "Giảm 0.5 ${activeUnit.label}",
                            onClick = {
                                val next = ((parsedUnitQty ?: 1.0) - 0.5).coerceAtLeast(0.5)
                                unitQtyText = formatCleanNumber(next)
                                portionError = null
                            }
                        )
                        OutlinedTextField(
                            value = unitQtyText,
                            onValueChange = {
                                unitQtyText = it
                                portionError = null
                            },
                            label = { Text("Số lượng (${activeUnit.label})") },
                            singleLine = true,
                            isError = portionError != null,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AiHealthyColors.PrimaryDark,
                                unfocusedBorderColor = AiHealthyColors.Border
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        StepperButton(
                            icon = Icons.Rounded.Add,
                            contentDescription = "Tăng 0.5 ${activeUnit.label}",
                            onClick = {
                                val next = (parsedUnitQty ?: 0.0) + 0.5
                                unitQtyText = formatCleanNumber(next)
                                portionError = null
                            }
                        )
                    }

                    Text(
                        text = "${formatCleanNumber(parsedUnitQty ?: 0.0)} × ${activeUnit.label} (${activeUnit.gramsPerUnit.roundToInt()}g) = ${effectiveGrams.roundToInt()}g",
                        style = MaterialTheme.typography.bodySmall.tabular(),
                        color = AiHealthyColors.TextSecondary
                    )
                } else {
                    // Gram mode stepper -15 | g | +15
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StepperButton(
                            icon = Icons.Rounded.Remove,
                            contentDescription = "Giảm 15 gram",
                            onClick = {
                                val next = ((parsedGrams ?: 100.0) - 15.0).coerceAtLeast(5.0)
                                gramsText = formatCleanNumber(next)
                                portionError = null
                            }
                        )
                        OutlinedTextField(
                            value = gramsText,
                            onValueChange = {
                                gramsText = it
                                portionError = null
                            },
                            label = { Text("Khối lượng (gram)") },
                            singleLine = true,
                            isError = portionError != null,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AiHealthyColors.PrimaryDark,
                                unfocusedBorderColor = AiHealthyColors.Border
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        StepperButton(
                            icon = Icons.Rounded.Add,
                            contentDescription = "Tăng 15 gram",
                            onClick = {
                                val next = (parsedGrams ?: 0.0) + 15.0
                                gramsText = formatCleanNumber(next)
                                portionError = null
                            }
                        )
                    }
                }

                if (!portionError.isNullOrBlank()) {
                    Text(
                        text = portionError!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = AiHealthyColors.Error
                    )
                }
            }

            HorizontalDivider(color = AiHealthyColors.Border)

            // Expandable nutrition editor
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { nutritionExpanded = !nutritionExpanded }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (initialDraft?.hasCompleteNutrition == false) {
                            "Bổ sung dinh dưỡng còn thiếu"
                        } else {
                            "Chỉnh sửa giá trị dinh dưỡng"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = AiHealthyColors.TextPrimary
                    )
                    Text(
                        text = "Để trống nếu chưa rõ — app không tự bịa số 0",
                        style = MaterialTheme.typography.bodySmall,
                        color = AiHealthyColors.TextSecondary
                    )
                }
                Icon(
                    imageVector = if (nutritionExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = AiHealthyColors.TextSecondary
                )
            }

            AnimatedVisibility(visible = nutritionExpanded) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NutritionInputBasis.entries.forEach { basis ->
                            FilterChip(
                                selected = nutritionBasis == basis,
                                onClick = { switchNutritionBasis(basis) },
                                label = { Text(basis.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AiHealthyColors.SurfaceHigh,
                                    selectedLabelColor = AiHealthyColors.TextPrimary
                                )
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AppTextField(
                            value = kcalText,
                            onValueChange = {
                                kcalText = it
                                nutritionError = null
                            },
                            label = "Kcal",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        AppTextField(
                            value = proteinText,
                            onValueChange = {
                                proteinText = it
                                nutritionError = null
                            },
                            label = "Protein (g)",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AppTextField(
                            value = carbsText,
                            onValueChange = {
                                carbsText = it
                                nutritionError = null
                            },
                            label = "Carbs (g)",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        AppTextField(
                            value = fatText,
                            onValueChange = {
                                fatText = it
                                nutritionError = null
                            },
                            label = "Fat (g)",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (!nutritionError.isNullOrBlank()) {
                        Text(
                            text = nutritionError!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = AiHealthyColors.Error
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SecondaryButton(
                    text = "Hủy",
                    onClick = onDismiss,
                    modifier = Modifier.weight(0.36f)
                )
                PrimaryButton(
                    text = if (isCreateMode) "Thêm món" else "Áp dụng",
                    leadingIcon = Icons.Rounded.Check,
                    onClick = ::applyAndSave,
                    modifier = Modifier.weight(0.64f)
                )
            }

            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun StepperButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = AiHealthyColors.SurfaceLow,
        border = BorderStroke(1.dp, AiHealthyColors.Border),
        modifier = Modifier
            .size(50.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = AiHealthyColors.TextPrimary
            )
        }
    }
}
