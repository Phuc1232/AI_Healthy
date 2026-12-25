package com.aihealthy.app.domain.usecase

import com.aihealthy.app.domain.model.ActivityLevel
import com.aihealthy.app.domain.model.BiologicalSex
import com.aihealthy.app.domain.model.CalorieFloorMode
import com.aihealthy.app.domain.model.DailyEnergySnapshot
import com.aihealthy.app.domain.model.DetectedFoodDraft
import com.aihealthy.app.domain.model.EnergyStatEntry
import com.aihealthy.app.domain.model.FoodUnitOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EnergyCalculationsTest {

    @Test
    fun `calculateBmr matches Mifflin-St Jeor for male and female`() {
        val male = EnergyCalculations.calculateBmr(weightKg = 70.0, heightCm = 175, age = 25, sex = BiologicalSex.MALE)
        val female = EnergyCalculations.calculateBmr(weightKg = 57.6, heightCm = 162, age = 24, sex = BiologicalSex.FEMALE)
        assertEquals(1673.75, male, 0.01)
        assertEquals(1307.5, female, 0.01)
    }

    @Test
    fun `calculateBaseTdee multiplies BMR by supported activity factor`() {
        val sedentary = EnergyCalculations.calculateBaseTdee(1500.0, ActivityLevel.SEDENTARY)
        val light = EnergyCalculations.calculateBaseTdee(1500.0, ActivityLevel.LIGHTLY_ACTIVE)
        assertEquals(1800, sedentary)
        assertEquals(2063, light)
    }

    @Test
    fun `calculateNetMetBurnKcal uses net MET instead of gross MET`() {
        // (8.0 - 1) * 60kg * 0.5h = 210 kcal
        val burn = EnergyCalculations.calculateNetMetBurnKcal(
            grossMet = 8.0,
            referenceWeightKg = 60.0,
            durationMinutes = 30
        )
        assertEquals(210, burn)
    }

    @Test
    fun `evaluateDailyEnergy applies eatBackRatio without double counting exercise`() {
        val snapshot = DailyEnergySnapshot(
            dateLabel = "19/12",
            baseTdeeKcal = 1800,
            exerciseBurnKcal = 400,
            goalDeltaKcal = -300,
            eatBackRatio = 0.5,
            intakeKcal = 1400,
            minCalorieFloorKcal = 1200,
            floorMode = CalorieFloorMode.WARN
        )
        val result = EnergyCalculations.evaluateDailyEnergy(snapshot)
        assertEquals(2200, result.dynamicTdeeKcal)
        assertEquals(200, result.addedExerciseKcal)
        assertEquals(1700, result.effectiveCalorieTargetKcal)
        assertEquals(300, result.remainingKcal)
        assertFalse(result.isBelowCalorieFloor)
    }

    @Test
    fun `evaluateDailyEnergy respects WARN and CLAMP calorie floor modes`() {
        val base = DailyEnergySnapshot(
            dateLabel = "19/12",
            baseTdeeKcal = 1400,
            exerciseBurnKcal = 0,
            goalDeltaKcal = -400,
            eatBackRatio = 0.5,
            intakeKcal = 900,
            minCalorieFloorKcal = 1200
        )
        val warn = EnergyCalculations.evaluateDailyEnergy(base.copy(floorMode = CalorieFloorMode.WARN))
        assertTrue(warn.isBelowCalorieFloor)
        assertFalse(warn.wasClampedToFloor)
        assertEquals(1000, warn.effectiveCalorieTargetKcal)

        val clamp = EnergyCalculations.evaluateDailyEnergy(base.copy(floorMode = CalorieFloorMode.CLAMP))
        assertTrue(clamp.isBelowCalorieFloor)
        assertTrue(clamp.wasClampedToFloor)
        assertEquals(1200, clamp.effectiveCalorieTargetKcal)
        assertEquals(300, clamp.remainingKcal)
    }

    @Test
    fun `scalePer100g returns expected nutrient amount`() {
        assertEquals(25.0, EnergyCalculations.scalePer100g(10.0, 250.0), 0.001)
        assertEquals(0.0, EnergyCalculations.scalePer100g(10.0, 0.0), 0.001)
    }

    @Test
    fun `portionDisplayLabel formats unit quantities and gram fallback cleanly`() {
        val bowlDraft = DetectedFoodDraft(
            id = "t1",
            name = "Cơm",
            grams = 300.0,
            unitOptions = listOf(FoodUnitOption("chén cơm", 150.0)),
            selectedUnitIndex = 0,
            selectedUnitQuantity = 2.0,
            kcalPer100g = 130.0,
            proteinPer100g = 2.7,
            carbsPer100g = 28.0,
            fatPer100g = 0.3,
            confidenceLabel = "Test"
        )
        assertEquals("2 chén cơm (300g)", bowlDraft.portionDisplayLabel)
        assertEquals(
            "0.5 chén cơm (75g)",
            bowlDraft.copy(selectedUnitQuantity = 0.5, grams = 75.0).portionDisplayLabel
        )
        assertEquals(
            "1.5 chén cơm (225g)",
            bowlDraft.copy(selectedUnitQuantity = 1.5, grams = 225.0).portionDisplayLabel
        )
        assertEquals(
            "180g",
            bowlDraft.copy(selectedUnitIndex = -1, grams = 180.0).portionDisplayLabel
        )
    }

    @Test
    fun `summarizeEnergyStats computes rounded period averages cleanly`() {
        val entries = listOf(
            EnergyStatEntry("1", "T2", intakeKcal = 1500, exerciseBurnKcal = 200, baseTdeeKcal = 1800, targetKcal = 1450),
            EnergyStatEntry("2", "T3", intakeKcal = 1700, exerciseBurnKcal = 400, baseTdeeKcal = 1800, targetKcal = 1600)
        )
        val summary = EnergyCalculations.summarizeEnergyStats(entries)
        assertEquals(1600, summary.avgIntakeKcal)
        assertEquals(2100, summary.avgDynamicTdeeKcal)
        assertEquals(300, summary.avgExerciseBurnKcal)
        assertEquals(1525, summary.avgTargetKcal)
        assertEquals(-500, summary.avgNetBalanceKcal)

        val empty = EnergyCalculations.summarizeEnergyStats(emptyList())
        assertEquals(0, empty.avgIntakeKcal)
        assertEquals(0, empty.avgNetBalanceKcal)
    }
}
