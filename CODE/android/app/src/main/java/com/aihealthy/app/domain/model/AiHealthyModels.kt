package com.aihealthy.app.domain.model

import androidx.compose.runtime.Immutable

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
    val isMissingNutrition: Boolean = false
)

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
    val kcal: Int,
    val type: JournalEntryType,
    val isEstimated: Boolean = true
)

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
    val age: Int,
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
)
