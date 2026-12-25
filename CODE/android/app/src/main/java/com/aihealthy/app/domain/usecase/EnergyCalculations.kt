package com.aihealthy.app.domain.usecase

import com.aihealthy.app.domain.model.ActivityLevel
import com.aihealthy.app.domain.model.BiologicalSex
import com.aihealthy.app.domain.model.CalorieFloorMode
import com.aihealthy.app.domain.model.DailyEnergySnapshot
import com.aihealthy.app.domain.model.EnergyStatEntry
import com.aihealthy.app.domain.model.MacroNutrients
import kotlin.math.roundToInt

/**
 * Pure calculation helpers aligned with SRS v2.1 Section 6.5 (BR-001..008).
 * All returned energy values are estimates and must be labeled as such in UI.
 */
object EnergyCalculations {

    val supportedEatBackRatios: List<Double> = listOf(0.50, 0.75, 1.00)

    /** Mifflin-St Jeor BMR formula. */
    fun calculateBmr(
        weightKg: Double,
        heightCm: Int,
        age: Int,
        sex: BiologicalSex
    ): Double {
        val base = (10.0 * weightKg) + (6.25 * heightCm) - (5.0 * age)
        return when (sex) {
            BiologicalSex.MALE -> base + 5.0
            BiologicalSex.FEMALE -> base - 161.0
        }
    }

    /** Base TDEE = BMR * Activity Factor (excluding intentional exercise sessions). */
    fun calculateBaseTdee(bmr: Double, activityLevel: ActivityLevel): Int =
        (bmr * activityLevel.factor).roundToInt()

    /**
     * Net MET formula (never Gross MET):
     * Exercise Burn (kcal) = (MET - 1) * referenceWeightKg * (durationMinutes / 60.0)
     */
    fun calculateNetMetBurnKcal(
        grossMet: Double,
        referenceWeightKg: Double,
        durationMinutes: Int
    ): Int {
        if (grossMet <= 1.0 || referenceWeightKg <= 0.0 || durationMinutes <= 0) return 0
        val hours = durationMinutes / 60.0
        return ((grossMet - 1.0) * referenceWeightKg * hours).roundToInt()
    }

    /** Actual Nutrient = (Nutrient per 100g * Actual Weight in grams) / 100. */
    fun scalePer100g(nutrientPer100g: Double, grams: Double): Double {
        if (grams <= 0.0 || nutrientPer100g <= 0.0) return 0.0
        return (nutrientPer100g * grams) / 100.0
    }

    fun calculateMacrosForGrams(
        proteinPer100g: Double?,
        carbsPer100g: Double?,
        fatPer100g: Double?,
        grams: Double
    ): MacroNutrients = MacroNutrients(
        proteinG = scalePer100g(proteinPer100g ?: 0.0, grams),
        carbsG = scalePer100g(carbsPer100g ?: 0.0, grams),
        fatG = scalePer100g(fatPer100g ?: 0.0, grams)
    )

    data class EnergySummaryResult(
        val dynamicTdeeKcal: Int,
        val rawCalorieTargetKcal: Int,
        val effectiveCalorieTargetKcal: Int,
        val remainingKcal: Int,
        val isBelowCalorieFloor: Boolean,
        val wasClampedToFloor: Boolean,
        val addedExerciseKcal: Int
    )

    /**
     * Dynamic energy balance per BR-006..008:
     * - Dynamic TDEE = Base TDEE + Exercise Burn (100%)
     * - Dynamic Calorie Target = Base TDEE + (Exercise Burn * eatBackRatio) + Goal Delta
     * - Remaining = Dynamic Calorie Target - Intake kcal
     */
    fun evaluateDailyEnergy(snapshot: DailyEnergySnapshot): EnergySummaryResult {
        val addedExercise = (snapshot.exerciseBurnKcal * snapshot.eatBackRatio).roundToInt()
        val dynamicTdee = snapshot.baseTdeeKcal + snapshot.exerciseBurnKcal
        val rawTarget = snapshot.baseTdeeKcal + addedExercise + snapshot.goalDeltaKcal
        val isBelowFloor = rawTarget < snapshot.minCalorieFloorKcal
        val shouldClamp = isBelowFloor && snapshot.floorMode == CalorieFloorMode.CLAMP
        val effectiveTarget = if (shouldClamp) snapshot.minCalorieFloorKcal else rawTarget
        return EnergySummaryResult(
            dynamicTdeeKcal = dynamicTdee,
            rawCalorieTargetKcal = rawTarget,
            effectiveCalorieTargetKcal = effectiveTarget,
            remainingKcal = effectiveTarget - snapshot.intakeKcal,
            isBelowCalorieFloor = isBelowFloor,
            wasClampedToFloor = shouldClamp,
            addedExerciseKcal = addedExercise
        )
    }

    data class PeriodEnergyStatsSummary(
        val avgIntakeKcal: Int,
        val avgDynamicTdeeKcal: Int,
        val avgExerciseBurnKcal: Int,
        val avgTargetKcal: Int,
        val avgNetBalanceKcal: Int
    )

    /** Aggregates week/month EnergyStatEntry list into rounded averages for FR-027 / UC-06. */
    fun summarizeEnergyStats(entries: List<EnergyStatEntry>): PeriodEnergyStatsSummary {
        if (entries.isEmpty()) {
            return PeriodEnergyStatsSummary(0, 0, 0, 0, 0)
        }
        val avgIntake = entries.map { it.intakeKcal }.average().roundToInt()
        val avgBurn = entries.map { it.dynamicTdeeKcal }.average().roundToInt()
        val avgExercise = entries.map { it.exerciseBurnKcal }.average().roundToInt()
        val avgTarget = entries.map { it.targetKcal }.average().roundToInt()
        return PeriodEnergyStatsSummary(
            avgIntakeKcal = avgIntake,
            avgDynamicTdeeKcal = avgBurn,
            avgExerciseBurnKcal = avgExercise,
            avgTargetKcal = avgTarget,
            avgNetBalanceKcal = avgIntake - avgBurn
        )
    }
}
