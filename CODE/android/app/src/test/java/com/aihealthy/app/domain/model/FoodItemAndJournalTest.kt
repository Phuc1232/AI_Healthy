package com.aihealthy.app.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FoodItemAndJournalTest {

    @Test
    fun `FoodItem fromDraft and toDraft preserve unit metadata and per-100g values`() {
        val draft = DetectedFoodDraft(
            id = "d-rice",
            name = "Cơm trắng",
            grams = 225.0,
            unitOptions = listOf(FoodUnitOption("chén cơm", 150.0)),
            selectedUnitIndex = 0,
            selectedUnitQuantity = 1.5,
            kcalPer100g = 130.0,
            proteinPer100g = 2.7,
            carbsPer100g = 28.0,
            fatPer100g = 0.3,
            confidenceLabel = "Bảng dinh dưỡng VN",
            isManuallyEdited = true
        )
        val saved = FoodItem.fromDraft(draft, id = "saved-1", isAiEstimated = false)
        assertEquals("saved-1", saved.id)
        assertEquals("chén cơm", saved.unitLabel)
        assertEquals(1.5, saved.unitQuantity!!, 0.001)
        assertEquals(293, saved.kcal)
        assertFalse(saved.isAiEstimated)

        val roundTrip = saved.toDraft()
        assertEquals(0, roundTrip.selectedUnitIndex)
        assertEquals(1.5, roundTrip.selectedUnitQuantity, 0.001)
        assertEquals(225.0, roundTrip.grams, 0.001)
        assertEquals(130.0, roundTrip.kcalPer100g!!, 0.001)
        assertTrue(roundTrip.isManuallyEdited)
    }

    @Test
    fun `JournalEntry exposes absolute kcal from signed kcalDelta`() {
        val food = JournalEntry("1", "07:20", "Phở gà", "Bữa sáng", +390, JournalEntryType.FOOD)
        val workout = JournalEntry("2", "17:30", "Yoga", "49 phút", -85, JournalEntryType.ACTIVITY)
        assertEquals(390, food.kcalDelta)
        assertEquals(390, food.kcal)
        assertEquals(-85, workout.kcalDelta)
        assertEquals(85, workout.kcal)
    }
}
