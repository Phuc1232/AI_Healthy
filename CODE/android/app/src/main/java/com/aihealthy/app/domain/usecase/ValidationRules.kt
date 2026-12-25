package com.aihealthy.app.domain.usecase

import com.aihealthy.app.domain.model.BiologicalSex
import com.aihealthy.app.domain.model.WeightRecord
import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeFormatter
import kotlin.math.abs

/**
 * Shared input boundary rules aligned with SRS v2.1 Section 6.5.4 & Section 14.1.
 */
object ValidationRules {
    const val PASSWORD_MIN_LENGTH = 8
    const val PASSWORD_MAX_LENGTH = 72 // BCrypt input limit

    const val AGE_MIN = 13
    const val AGE_MAX = 100

    const val HEIGHT_CM_MIN = 100
    const val HEIGHT_CM_MAX = 250

    const val WEIGHT_KG_MIN = 25.0
    const val WEIGHT_KG_MAX = 300.0
    const val WEIGHT_DELTA_WARNING_KG = 20.0

    const val WORKOUT_DURATION_MIN = 1
    const val WORKOUT_DURATION_MAX = 960 // 16 hours max

    const val DEFAULT_FLOOR_MALE_KCAL = 1500
    const val DEFAULT_FLOOR_FEMALE_KCAL = 1200

    const val REFERENCE_WEIGHT_MISSING_MESSAGE =
        "Chưa có dữ liệu cân nặng từ ngày này trở về trước. Vui lòng cập nhật cân nặng trước khi ghi nhận buổi tập."

    private val shortDisplayFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM")
    private val fullDisplayFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

    fun defaultMinCalorieFloorKcal(sex: BiologicalSex): Int = when (sex) {
        BiologicalSex.MALE -> DEFAULT_FLOOR_MALE_KCAL
        BiologicalSex.FEMALE -> DEFAULT_FLOOR_FEMALE_KCAL
    }

    fun validatePassword(password: String): String? = when {
        password.isBlank() -> "Vui lòng nhập mật khẩu"
        password.length < PASSWORD_MIN_LENGTH -> "Mật khẩu cần tối thiểu $PASSWORD_MIN_LENGTH ký tự"
        password.length > PASSWORD_MAX_LENGTH -> "Mật khẩu tối đa $PASSWORD_MAX_LENGTH ký tự"
        else -> null
    }

    /**
     * Computes completed years of age from an ISO-8601 [birthDateIso] (`yyyy-MM-dd`).
     * Returns null when the string is invalid or in the future relative to [today].
     */
    fun calculateAge(
        birthDateIso: String,
        today: LocalDate = LocalDate.now()
    ): Int? {
        val birthDate = parseIsoDateOrNull(birthDateIso) ?: return null
        if (birthDate.isAfter(today)) return null
        return Period.between(birthDate, today).years
    }

    /**
     * Validates an ISO-8601 birth date against SRS age bounds ([AGE_MIN]..[AGE_MAX]).
     */
    fun validateBirthDate(
        birthDateIso: String,
        today: LocalDate = LocalDate.now()
    ): String? {
        val age = calculateAge(birthDateIso, today)
            ?: return "Vui lòng chọn ngày sinh hợp lệ"
        return if (age !in AGE_MIN..AGE_MAX) {
            "Độ tuổi hợp lệ từ $AGE_MIN đến $AGE_MAX tuổi (hiện tại: $age tuổi)"
        } else null
    }

    fun validateWeightKg(weightKg: Double?): String? = when {
        weightKg == null -> "Vui lòng nhập cân nặng hợp lệ"
        weightKg < WEIGHT_KG_MIN || weightKg > WEIGHT_KG_MAX ->
            "Cân nặng hợp lệ từ ${WEIGHT_KG_MIN.toInt()} – ${WEIGHT_KG_MAX.toInt()} kg"
        else -> null
    }

    fun validateWorkoutDurationMinutes(durationMinutes: Int): String? = when {
        durationMinutes < WORKOUT_DURATION_MIN -> "Vui lòng nhập thời lượng tối thiểu $WORKOUT_DURATION_MIN phút"
        durationMinutes > WORKOUT_DURATION_MAX -> "Thời lượng tối đa $WORKOUT_DURATION_MAX phút (16 giờ)"
        else -> null
    }

    /**
     * Checks if [newWeightKg] differs from the adjacent prior record (or latest record)
     * by more than [WEIGHT_DELTA_WARNING_KG] (SRS FR-033 / UC-08).
     */
    fun exceedsWeightDeltaWarning(
        newWeightKg: Double,
        referenceRecordKg: Double?
    ): Boolean = referenceRecordKg != null && abs(newWeightKg - referenceRecordKg) > WEIGHT_DELTA_WARNING_KG

    /**
     * Looks up the reference weight on or before [workoutDateIso] per BR-005 / Sequence 12.4.
     * Returns null when no record exists on or before that date (triggers REFERENCE_WEIGHT_MISSING).
     */
    fun lookupReferenceWeightKg(
        records: List<WeightRecord>,
        workoutDateIso: String
    ): Double? {
        val targetDate = parseIsoDateOrNull(workoutDateIso) ?: return null
        return records
            .mapNotNull { rec -> parseIsoDateOrNull(rec.isoDate)?.let { date -> date to rec.weightKg } }
            .filter { (date, _) -> !date.isAfter(targetDate) }
            .maxByOrNull { (date, _) -> date }
            ?.second
    }

    /** Finds the closest record before (or excluding) [targetDateIso] for delta warning checks. */
    fun findAdjacentWeightKg(
        records: List<WeightRecord>,
        targetDateIso: String,
        excludeRecordId: String? = null
    ): Double? {
        val targetDate = parseIsoDateOrNull(targetDateIso)
        val candidates = records.filter { it.id != excludeRecordId }
        if (candidates.isEmpty()) return null
        if (targetDate == null) return candidates.lastOrNull()?.weightKg

        val dated = candidates.mapNotNull { rec ->
            parseIsoDateOrNull(rec.isoDate)?.let { date -> date to rec.weightKg }
        }
        val prior = dated.filter { (date, _) -> !date.isAfter(targetDate) }
            .maxByOrNull { (date, _) -> date }
            ?.second
        return prior ?: dated.minByOrNull { (date, _) -> date }?.second
    }

    fun parseIsoDateOrNull(iso: String): LocalDate? =
        runCatching { LocalDate.parse(iso) }.getOrNull()

    fun formatShortDate(iso: String): String =
        parseIsoDateOrNull(iso)?.format(shortDisplayFormatter) ?: iso

    fun formatFullDate(iso: String): String =
        parseIsoDateOrNull(iso)?.format(fullDisplayFormatter) ?: iso

    fun todayIso(): String = LocalDate.now().toString()
}
