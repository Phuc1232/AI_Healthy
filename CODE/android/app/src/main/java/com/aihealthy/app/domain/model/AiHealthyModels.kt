package com.aihealthy.app.domain.model

import androidx.compose.runtime.Immutable
import com.aihealthy.app.domain.usecase.ValidationRules

enum class BiologicalSex(val label: String) {
    MALE("Nam"),
    FEMALE("Nữ")
}

enum class ActivityLevel(val label: String, val factor: Double, val description: String) {
    SEDENTARY("Ít vận động", 1.2, "Chủ yếu ngồi làm việc, ít đi lại"),
    LIGHTLY_ACTIVE("Đi lại nhẹ thường xuyên", 1.375, "Đi bộ hoặc vận động nhẹ trong ngày")
}

enum class FitnessGoal(val label: String, val defaultDeltaKcal: Int, val summary: String) {
    LOSE_WEIGHT("Giảm cân", -500, "Tạo thâm hụt năng lượng vừa phải, bền vững"),
    MAINTAIN("Duy trì cân nặng", 0, "Giữ cân nặng ổn định và cải thiện thể lực"),
    GAIN_WEIGHT("Tăng cân", 300, "Tăng năng lượng có kiểm soát để phát triển cơ thể")
}

enum class CalorieFloorMode(val label: String, val description: String) {
    WARN("Chỉ cảnh báo (WARN)", "Hiển thị nhắc nhở khi mục tiêu thấp hơn ngưỡng sàn"),
    CLAMP("Tự động kẹp (CLAMP)", "Giữ mục tiêu không thấp hơn ngưỡng sàn an toàn")
}

enum class MealType(val label: String, val suggestedTime: String) {
    BREAKFAST("Bữa sáng", "06:30 – 09:00"),
    LUNCH("Bữa trưa", "11:30 – 13:30"),
    DINNER("Bữa tối", "18:00 – 20:00"),
    SNACK("Bữa phụ", "Linh hoạt")
}

enum class WorkoutIntensity(val label: String) {
    LIGHT("Nhẹ"),
    MODERATE("Vừa"),
    VIGOROUS("Cao")
}

@Immutable
data class MacroNutrients(
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double
) {
    val estimatedKcal: Double
        get() = (proteinG * 4.0) + (carbsG * 4.0) + (fatG * 9.0)

    operator fun plus(other: MacroNutrients): MacroNutrients = MacroNutrients(
        proteinG = proteinG + other.proteinG,
        carbsG = carbsG + other.carbsG,
        fatG = fatG + other.fatG
    )

    companion object {
        val Zero = MacroNutrients(0.0, 0.0, 0.0)
    }
}

@Immutable
data class FoodUnitOption(
    val label: String,
    val gramsPerUnit: Double
)

@Immutable
data class FoodItem(
    val id: String,
    val name: String,
    val portionLabel: String,
    val grams: Double,
    val kcal: Int,
    val macros: MacroNutrients,
    val isAiEstimated: Boolean = false,
    val isMissingNutrition: Boolean = false,
    val unitLabel: String? = null,
    val unitQuantity: Double? = null,
    val unitOptions: List<FoodUnitOption> = emptyList(),
    val kcalPer100g: Double? = null,
    val proteinPer100g: Double? = null,
    val carbsPer100g: Double? = null,
    val fatPer100g: Double? = null
) {
    /**
     * Converts a saved FoodItem back into a [DetectedFoodDraft] for editing in FoodDraftEditorSheet (FR-015).
     * Prefers stored unit/per-100g metadata; falls back to [fallbackCatalog] unit options or derived per-100g values.
     */
    fun toDraft(fallbackCatalog: List<CatalogFoodItem> = emptyList()): DetectedFoodDraft {
        val matchedCatalog = fallbackCatalog.firstOrNull { it.name.equals(name, ignoreCase = true) }
        val resolvedUnits = unitOptions.ifEmpty { matchedCatalog?.unitOptions.orEmpty() }
        val selectedIdx = if (unitLabel != null) {
            resolvedUnits.indexOfFirst { it.label.equals(unitLabel, ignoreCase = true) }
        } else {
            -1
        }
        val safeGrams = grams.coerceAtLeast(1.0)
        val resolvedQty = when {
            selectedIdx >= 0 && unitQuantity != null -> unitQuantity
            selectedIdx >= 0 -> grams / resolvedUnits[selectedIdx].gramsPerUnit.coerceAtLeast(1.0)
            else -> 1.0
        }
        val factor = 100.0 / safeGrams
        return DetectedFoodDraft(
            id = id,
            name = name,
            grams = grams,
            unitOptions = resolvedUnits,
            selectedUnitIndex = selectedIdx,
            selectedUnitQuantity = resolvedQty,
            kcalPer100g = kcalPer100g ?: if (!isMissingNutrition) kcal * factor else null,
            proteinPer100g = proteinPer100g ?: if (!isMissingNutrition) macros.proteinG * factor else null,
            carbsPer100g = carbsPer100g ?: if (!isMissingNutrition) macros.carbsG * factor else null,
            fatPer100g = fatPer100g ?: if (!isMissingNutrition) macros.fatG * factor else null,
            confidenceLabel = if (isAiEstimated) "AI đã ước tính" else "Đã chỉnh sửa tay",
            isManuallyEdited = !isAiEstimated
        )
    }

    companion object {
        fun fromDraft(
            draft: DetectedFoodDraft,
            id: String = draft.id,
            isAiEstimated: Boolean = !draft.isManuallyEdited
        ): FoodItem {
            val computedKcal = draft.kcalPer100g?.let {
                Math.round((it * draft.grams) / 100.0).toInt()
            } ?: 0
            val activeUnit = draft.activeUnit
            return FoodItem(
                id = id,
                name = draft.name,
                portionLabel = draft.portionDisplayLabel,
                grams = draft.grams,
                kcal = computedKcal,
                macros = MacroNutrients(
                    proteinG = draft.proteinPer100g?.let { (it * draft.grams) / 100.0 } ?: 0.0,
                    carbsG = draft.carbsPer100g?.let { (it * draft.grams) / 100.0 } ?: 0.0,
                    fatG = draft.fatPer100g?.let { (it * draft.grams) / 100.0 } ?: 0.0
                ),
                isAiEstimated = isAiEstimated,
                isMissingNutrition = !draft.hasCompleteNutrition,
                unitLabel = activeUnit?.label,
                unitQuantity = activeUnit?.let { draft.selectedUnitQuantity },
                unitOptions = draft.unitOptions,
                kcalPer100g = draft.kcalPer100g,
                proteinPer100g = draft.proteinPer100g,
                carbsPer100g = draft.carbsPer100g,
                fatPer100g = draft.fatPer100g
            )
        }
    }
}

@Immutable
data class MealGroup(
    val type: MealType,
    val items: List<FoodItem>
) {
    val totalKcal: Int get() = items.sumOf { it.kcal }
    val totalMacros: MacroNutrients
        get() = items.fold(MacroNutrients.Zero) { acc, item -> acc + item.macros }
}

@Immutable
data class DetectedFoodDraft(
    val id: String,
    val name: String,
    val grams: Double,
    val unitOptions: List<FoodUnitOption>,
    val selectedUnitIndex: Int = 0, // -1 means Gram mode
    val selectedUnitQuantity: Double = 1.0,
    val kcalPer100g: Double?,
    val proteinPer100g: Double?,
    val carbsPer100g: Double?,
    val fatPer100g: Double?,
    val confidenceLabel: String,
    val isManuallyEdited: Boolean = false
) {
    val hasCompleteNutrition: Boolean
        get() = kcalPer100g != null && proteinPer100g != null && carbsPer100g != null && fatPer100g != null

    val activeUnit: FoodUnitOption?
        get() = unitOptions.getOrNull(selectedUnitIndex)

    /** Natural Vietnamese label like "2 chén cơm (300g)", "0.5 đĩa vừa (120g)", or "180g". */
    val portionDisplayLabel: String
        get() {
            val unit = activeUnit
            val gramsInt = Math.round(grams).toInt()
            if (unit == null) return "${gramsInt}g"
            val qtyStr = if (selectedUnitQuantity % 1.0 == 0.0) {
                selectedUnitQuantity.toInt().toString()
            } else {
                java.lang.String.format(java.util.Locale.US, "%.2f", selectedUnitQuantity)
                    .trimEnd('0')
                    .trimEnd('.')
            }
            return "$qtyStr ${unit.label} (${gramsInt}g)"
        }
}

@Immutable
data class ExerciseCatalogItem(
    val id: String,
    val name: String,
    val category: String,
    val grossMet: Double,
    val defaultIntensity: WorkoutIntensity
)

@Immutable
data class WorkoutLog(
    val id: String,
    val exerciseName: String,
    val category: String,
    val timeLabel: String,
    val durationMinutes: Int,
    val intensity: WorkoutIntensity,
    val grossMet: Double,
    val referenceWeightKg: Double,
    val estimatedBurnKcal: Int,
    val workoutDateIso: String = "2026-12-19"
)

@Immutable
data class DailyEnergySnapshot(
    val dateLabel: String,
    val baseTdeeKcal: Int,
    val exerciseBurnKcal: Int,
    val goalDeltaKcal: Int,
    val eatBackRatio: Double,
    val intakeKcal: Int,
    val minCalorieFloorKcal: Int = 1200,
    val floorMode: CalorieFloorMode = CalorieFloorMode.WARN
)

@Immutable
data class WeightRecord(
    val id: String,
    val dateLabel: String,
    val weightKg: Double,
    val note: String? = null,
    val isoDate: String = "2026-12-19"
)

@Immutable
data class EnergyStatEntry(
    val id: String,
    val label: String,
    val intakeKcal: Int,
    val exerciseBurnKcal: Int,
    val baseTdeeKcal: Int,
    val targetKcal: Int
) {
    val dynamicTdeeKcal: Int get() = baseTdeeKcal + exerciseBurnKcal
    val netBalanceKcal: Int get() = intakeKcal - dynamicTdeeKcal
}

@Immutable
data class JournalEntry(
    val id: String,
    val timeLabel: String,
    val title: String,
    val subtitle: String,
    /** Signed energy delta matching API DTO #5: positive = food intake, negative = exercise burn. */
    val kcalDelta: Int,
    val type: JournalEntryType,
    val isEstimated: Boolean = true,
    val sourceId: String? = null,
    val mealType: MealType? = null
) {
    val kcal: Int get() = kotlin.math.abs(kcalDelta)
}

enum class JournalEntryType(val label: String) {
    FOOD("Ăn uống"),
    ACTIVITY("Vận động")
}

enum class FoodSourceType(val label: String, val shortCode: String) {
    VN_TABLE("Món Việt", "VN_TABLE"),
    USDA("Cơ bản (USDA)", "USDA"),
    USER_CUSTOM("Tự tạo", "USER_CUSTOM")
}

@Immutable
data class CatalogFoodItem(
    val id: String,
    val name: String,
    val sourceType: FoodSourceType,
    val unitOptions: List<FoodUnitOption>,
    val kcalPer100g: Double,
    val proteinPer100g: Double,
    val carbsPer100g: Double,
    val fatPer100g: Double,
    val isOwnedByUser: Boolean = sourceType == FoodSourceType.USER_CUSTOM
) {
    fun toDraft(draftId: String = "manual-${System.currentTimeMillis()}"): DetectedFoodDraft {
        val defaultUnit = unitOptions.firstOrNull()
        return DetectedFoodDraft(
            id = draftId,
            name = name,
            grams = defaultUnit?.gramsPerUnit ?: 100.0,
            unitOptions = unitOptions,
            selectedUnitIndex = if (defaultUnit != null) 0 else -1,
            selectedUnitQuantity = 1.0,
            kcalPer100g = kcalPer100g,
            proteinPer100g = proteinPer100g,
            carbsPer100g = carbsPer100g,
            fatPer100g = fatPer100g,
            confidenceLabel = when (sourceType) {
                FoodSourceType.VN_TABLE -> "Bảng dinh dưỡng VN"
                FoodSourceType.USDA -> "USDA FoodData"
                FoodSourceType.USER_CUSTOM -> "Món bạn tự tạo"
            },
            isManuallyEdited = sourceType == FoodSourceType.USER_CUSTOM
        )
    }
}

@Immutable
data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val content: String,
    val timestampLabel: String,
    val sourceBadge: String? = null,
    val isError: Boolean = false
)

data class AiConversationSummary(
    val id: String,
    val title: String,
    val updatedLabel: String,
    val messages: List<ChatMessage>
)

@Immutable
data class UserProfile(
    val fullName: String,
    val email: String,
    val birthDate: String,
    val sex: BiologicalSex,
    val heightCm: Int,
    val currentWeightKg: Double,
    val targetWeightKg: Double,
    val activityLevel: ActivityLevel,
    val goal: FitnessGoal,
    val eatBackRatio: Double,
    val calorieFloorMode: CalorieFloorMode,
    val minCalorieFloorKcal: Int,
    val aiImageConsentGranted: Boolean
) {
    /** Age in completed years derived dynamically from ISO-8601 [birthDate]. */
    val age: Int
        get() = ValidationRules.calculateAge(birthDate) ?: 0
}
