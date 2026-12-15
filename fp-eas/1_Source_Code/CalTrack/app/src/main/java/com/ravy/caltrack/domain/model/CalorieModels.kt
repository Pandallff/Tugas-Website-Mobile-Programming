package com.ravy.caltrack.domain.model



enum class SexParameter {
    MALE,
    FEMALE
}

enum class ActivityLevel(val factor: Double) {
    SEDENTARY(1.2),
    LIGHTLY_ACTIVE(1.375),
    MODERATELY_ACTIVE(1.55),
    VERY_ACTIVE(1.725),
    EXTRA_ACTIVE(1.9)
}

enum class GoalType {
    LOSE_WEIGHT,
    GAIN_WEIGHT
}

data class CalorieCalculationInput(
    val age: Int,
    val sexParameter: SexParameter,
    val heightCm: Double,
    val weightKg: Double,
    val activityLevel: ActivityLevel,
    val goalType: GoalType,
    val targetChangeKg: Double = 1.0,
    val durationWeeks: Int
)

data class CalorieCalculationResult(
    val bmr: Double,
    val tdee: Double,
    val dailyAdjustment: Double,
    val dailyCalorieTarget: Double,
    val goalType: GoalType,
    val durationWeeks: Int
)
