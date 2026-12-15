package com.ravy.caltrack.domain.usecase



import com.ravy.caltrack.domain.model.*

class CalorieCalculator {

    companion object {
        private const val CALORIES_PER_KG = 7700.0

        // Batas pemeriksaan konservatif aplikasi,
        // bukan standar medis universal.
        private const val MAX_ADJUSTMENT_RATIO = 0.20
        private const val MINIMUM_TARGET = 1200.0

        private val ALLOWED_DURATIONS =
            listOf(2, 3, 4, 6, 8, 12)
    }

    fun calculate(
        input: CalorieCalculationInput
    ): CalorieCalculationResult {

        validateInput(input)

        // 1. Hitung BMR
        val bmr = when (input.sexParameter) {
            SexParameter.MALE ->
                (10 * input.weightKg) +
                        (6.25 * input.heightCm) -
                        (5 * input.age) + 5

            SexParameter.FEMALE ->
                (10 * input.weightKg) +
                        (6.25 * input.heightCm) -
                        (5 * input.age) - 161
        }

        // 2. Hitung TDEE
        val tdee = bmr * input.activityLevel.factor

        // 3. Hitung penyesuaian kalori harian
        val adjustment =
            CALORIES_PER_KG /
                    (7 * input.durationWeeks)

        // 4. Periksa besarnya penyesuaian
        if (adjustment > tdee * MAX_ADJUSTMENT_RATIO) {
            throw IllegalArgumentException(
                "Durasi terlalu singkat untuk target perubahan berat badan ini."
            )
        }

        // 5. Hitung target kalori
        val target = when (input.goalType) {
            GoalType.LOSE_WEIGHT -> tdee - adjustment
            GoalType.GAIN_WEIGHT -> tdee + adjustment
        }

        // 6. Periksa batas target konservatif
        if (target < MINIMUM_TARGET) {
            throw IllegalArgumentException(
                "Target kalori berada di bawah batas pemeriksaan aplikasi. " +
                        "Silakan evaluasi kembali target bersama tenaga kesehatan."
            )
        }

        return CalorieCalculationResult(
            bmr = bmr,
            tdee = tdee,
            dailyAdjustment = adjustment,
            dailyCalorieTarget = target,
            goalType = input.goalType,
            durationWeeks = input.durationWeeks
        )
    }

    private fun validateInput(
        input: CalorieCalculationInput
    ) {
        require(input.weightKg.isFinite() && input.heightCm.isFinite()) {
            "Tinggi dan berat badan harus berupa angka yang valid."
        }

        require(input.age >= 18) {
            "Rekomendasi otomatis hanya tersedia untuk usia 18 tahun ke atas."
        }

        require(input.heightCm > 0 && input.weightKg > 0) {
            "Tinggi dan berat badan harus lebih dari 0."
        }

        require(input.targetChangeKg == 1.0) {
            "Target perubahan berat badan harus 1 kg."
        }

        require(input.durationWeeks in ALLOWED_DURATIONS) {
            "Durasi tidak tersedia."
        }
    }
}
