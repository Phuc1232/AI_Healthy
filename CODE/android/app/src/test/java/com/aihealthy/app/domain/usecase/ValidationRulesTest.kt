package com.aihealthy.app.domain.usecase

import com.aihealthy.app.domain.model.BiologicalSex
import com.aihealthy.app.domain.model.FitnessGoal
import com.aihealthy.app.domain.model.WeightRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ValidationRulesTest {

    @Test
    fun `password validation enforces 8 to 72 characters per SRS 14_1`() {
        assertNotNull(ValidationRules.validatePassword(""))
        assertNotNull(ValidationRules.validatePassword("1234567"))
        assertNull(ValidationRules.validatePassword("12345678"))
        assertNull(ValidationRules.validatePassword("a".repeat(72)))
        assertNotNull(ValidationRules.validatePassword("a".repeat(73)))
    }

    @Test
    fun `weight validation enforces 25 to 300 kg uniformly`() {
        assertNotNull(ValidationRules.validateWeightKg(null))
        assertNotNull(ValidationRules.validateWeightKg(24.9))
        assertNull(ValidationRules.validateWeightKg(25.0))
        assertNull(ValidationRules.validateWeightKg(300.0))
        assertNotNull(ValidationRules.validateWeightKg(300.1))
    }

    @Test
    fun `weight delta warning triggers strictly above 20 kg`() {
        assertFalse(ValidationRules.exceedsWeightDeltaWarning(77.0, 57.0))
        assertTrue(ValidationRules.exceedsWeightDeltaWarning(77.1, 57.0))
        assertTrue(ValidationRules.exceedsWeightDeltaWarning(36.9, 57.0))
        assertFalse(ValidationRules.exceedsWeightDeltaWarning(60.0, null))
    }

    @Test
    fun `workout duration validation enforces 1 to 960 minutes`() {
        assertNotNull(ValidationRules.validateWorkoutDurationMinutes(0))
        assertNull(ValidationRules.validateWorkoutDurationMinutes(1))
        assertNull(ValidationRules.validateWorkoutDurationMinutes(960))
        assertNotNull(ValidationRules.validateWorkoutDurationMinutes(961))
    }

    @Test
    fun `lookupReferenceWeightKg matches TC-WORK-01 and TC-WORK-02`() {
        val records = listOf(
            WeightRecord("1", "10/12", 70.0, isoDate = "2026-12-10"),
            WeightRecord("2", "19/12", 68.0, isoDate = "2026-12-19")
        )
        // TC-WORK-01: past workout keeps historical weight 70 kg even after new 68 kg entry
        assertEquals(70.0, ValidationRules.lookupReferenceWeightKg(records, "2026-12-12")!!, 0.001)
        assertEquals(68.0, ValidationRules.lookupReferenceWeightKg(records, "2026-12-20")!!, 0.001)
        // TC-WORK-02: workout before earliest weight record returns null (REFERENCE_WEIGHT_MISSING)
        assertNull(ValidationRules.lookupReferenceWeightKg(records, "2026-12-05"))
    }

    @Test
    fun `goal defaults and sex-based floors align with SRS 6_5_4`() {
        assertEquals(-500, FitnessGoal.LOSE_WEIGHT.defaultDeltaKcal)
        assertEquals(1500, ValidationRules.defaultMinCalorieFloorKcal(BiologicalSex.MALE))
        assertEquals(1200, ValidationRules.defaultMinCalorieFloorKcal(BiologicalSex.FEMALE))
    }

    @Test
    fun `calculateAge and validateBirthDate handle birthday boundaries`() {
        val today = LocalDate.of(2026, 12, 25)
        assertEquals(24, ValidationRules.calculateAge("2002-05-15", today))
        assertEquals(13, ValidationRules.calculateAge("2013-12-25", today))
        assertEquals(12, ValidationRules.calculateAge("2013-12-26", today))
        assertNull(ValidationRules.calculateAge("2027-01-01", today))
        assertNull(ValidationRules.calculateAge("invalid", today))

        assertNull(ValidationRules.validateBirthDate("2013-12-25", today))
        assertNotNull(ValidationRules.validateBirthDate("2013-12-26", today))
        assertNull(ValidationRules.validateBirthDate("1926-12-25", today))
        assertNotNull(ValidationRules.validateBirthDate("1925-12-24", today))
    }
}
