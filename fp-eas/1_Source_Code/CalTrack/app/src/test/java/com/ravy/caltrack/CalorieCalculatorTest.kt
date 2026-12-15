package com.ravy.caltrack



import com.ravy.caltrack.domain.model.*
import com.ravy.caltrack.domain.usecase.CalorieCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class CalorieCalculatorTest {

    private val calculator = CalorieCalculator()

    @Test
    fun `calculate BMR and TDEE correctly`() {
        val input = CalorieCalculationInput(
            age = 25,
            sexParameter = SexParameter.MALE,
            heightCm = 170.0,
            weightKg = 70.0,
            activityLevel = ActivityLevel.MODERATELY_ACTIVE,
            goalType = GoalType.LOSE_WEIGHT,
            durationWeeks = 8
        )

        val result = calculator.calculate(input)

        assertEquals(1642.5, result.bmr, 0.01)
        assertEquals(2545.875, result.tdee, 0.01)
        assertEquals(137.5, result.dailyAdjustment, 0.01)
        assertEquals(2408.375, result.dailyCalorieTarget, 0.01)
    }

    @Test
    fun `reject age below 18`() {
        val input = CalorieCalculationInput(
            age = 17,
            sexParameter = SexParameter.MALE,
            heightCm = 170.0,
            weightKg = 70.0,
            activityLevel = ActivityLevel.MODERATELY_ACTIVE,
            goalType = GoalType.LOSE_WEIGHT,
            durationWeeks = 8
        )

        assertThrows(IllegalArgumentException::class.java) {
            calculator.calculate(input)
        }
    }

    @Test
    fun `gain weight adds the daily adjustment`() {
        val result = calculator.calculate(
            CalorieCalculationInput(
                age = 25,
                sexParameter = SexParameter.MALE,
                heightCm = 170.0,
                weightKg = 70.0,
                activityLevel = ActivityLevel.MODERATELY_ACTIVE,
                goalType = GoalType.GAIN_WEIGHT,
                durationWeeks = 8
            )
        )

        assertEquals(2683.375, result.dailyCalorieTarget, 0.01)
    }

    @Test
    fun `reject adjustment above 20 percent of TDEE`() {
        // TDEE 1971 kkal, penyesuaian 2 minggu = 550 kkal (> 20% = 394,2)
        val error = assertThrows(IllegalArgumentException::class.java) {
            calculator.calculate(
                CalorieCalculationInput(
                    age = 25,
                    sexParameter = SexParameter.MALE,
                    heightCm = 170.0,
                    weightKg = 70.0,
                    activityLevel = ActivityLevel.SEDENTARY,
                    goalType = GoalType.LOSE_WEIGHT,
                    durationWeeks = 2
                )
            )
        }

        assertTrue(error.message!!.contains("Durasi terlalu singkat"))
    }

    @Test
    fun `reject target below 1200 kcal`() {
        // BMR 926,5; TDEE 1111,8; target turun = 1020 kkal (< 1200)
        val error = assertThrows(IllegalArgumentException::class.java) {
            calculator.calculate(
                CalorieCalculationInput(
                    age = 60,
                    sexParameter = SexParameter.FEMALE,
                    heightCm = 150.0,
                    weightKg = 45.0,
                    activityLevel = ActivityLevel.SEDENTARY,
                    goalType = GoalType.LOSE_WEIGHT,
                    durationWeeks = 12
                )
            )
        }

        assertTrue(error.message!!.contains("di bawah batas"))
    }

    @Test
    fun `reject infinite weight`() {
        val error = assertThrows(IllegalArgumentException::class.java) {
            calculator.calculate(
                CalorieCalculationInput(
                    age = 25,
                    sexParameter = SexParameter.MALE,
                    heightCm = 170.0,
                    weightKg = Double.POSITIVE_INFINITY,
                    activityLevel = ActivityLevel.SEDENTARY,
                    goalType = GoalType.LOSE_WEIGHT,
                    durationWeeks = 8
                )
            )
        }

        assertTrue(error.message!!.contains("angka yang valid"))
    }

    @Test
    fun `reject unsupported duration`() {
        val input = CalorieCalculationInput(
            age = 25,
            sexParameter = SexParameter.MALE,
            heightCm = 170.0,
            weightKg = 70.0,
            activityLevel = ActivityLevel.MODERATELY_ACTIVE,
            goalType = GoalType.LOSE_WEIGHT,
            durationWeeks = 5
        )

        assertThrows(IllegalArgumentException::class.java) {
            calculator.calculate(input)
        }
    }
}
