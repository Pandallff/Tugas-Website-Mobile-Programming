
package com.ravy.caltrack.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ravy.caltrack.core.AppContainer
import com.ravy.caltrack.core.toDecimalOrNull
import com.ravy.caltrack.data.local.entity.CalorieGoalEntity
import com.ravy.caltrack.data.local.entity.UserProfileEntity
import com.ravy.caltrack.domain.model.ActivityLevel
import com.ravy.caltrack.domain.model.CalorieCalculationInput
import com.ravy.caltrack.domain.model.GoalType
import com.ravy.caltrack.domain.model.SexParameter
import com.ravy.caltrack.domain.usecase.CalorieCalculator
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDateTime

data class ProfileUiState(
    val profile: UserProfileEntity? = null,
    val activeGoal: CalorieGoalEntity? = null,
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val message: String? = null,
    val error: String? = null
)

class ProfileViewModel(
    private val appContainer: AppContainer
) : ViewModel() {

    private val calculator = CalorieCalculator()

    private val isSaving = MutableStateFlow(false)
    private val message = MutableStateFlow<String?>(null)
    private val error = MutableStateFlow<String?>(null)

    val uiState = combine(
        appContainer.userProfileRepository.getProfile(),
        appContainer.calorieGoalRepository.getActiveGoal(),
        isSaving,
        message,
        error
    ) { profile, goal, saving, msg, err ->
        ProfileUiState(
            profile = profile,
            activeGoal = goal,
            isLoading = false,
            isSaving = saving,
            message = msg,
            error = err
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        ProfileUiState()
    )

    fun clearFeedback() {
        message.value = null
        error.value = null
    }

    fun saveChanges(
        name: String,
        ageText: String,
        sexParameter: String,
        heightText: String,
        weightText: String,
        activityLevel: String,
        goalType: String,
        durationWeeks: Int
    ) {
        if (isSaving.value) return

        viewModelScope.launch {
            isSaving.value = true
            message.value = null
            error.value = null

            try {
                val profile = uiState.value.profile
                    ?: throw IllegalStateException("Profil tidak ditemukan")

                val age = ageText.trim().toIntOrNull()
                    ?: throw IllegalArgumentException("Usia harus berupa angka")

                val height = heightText.toDecimalOrNull()
                    ?: throw IllegalArgumentException("Tinggi badan tidak valid")

                val weight = weightText.toDecimalOrNull()
                    ?: throw IllegalArgumentException("Berat badan tidak valid")

                require(name.isNotBlank()) {
                    "Nama tidak boleh kosong"
                }

                val sex = SexParameter.valueOf(sexParameter)
                val activity = ActivityLevel.valueOf(activityLevel)
                val goal = GoalType.valueOf(goalType)

                val calculation = calculator.calculate(
                    CalorieCalculationInput(
                        age = age,
                        sexParameter = sex,
                        heightCm = height,
                        weightKg = weight,
                        activityLevel = activity,
                        goalType = goal,
                        targetChangeKg = 1.0,
                        durationWeeks = durationWeeks
                    )
                )

                val now = LocalDateTime.now().toString()

                val updatedProfile = profile.copy(
                    name = name.trim(),
                    age = age,
                    sexParameter = sex.name,
                    heightCm = height,
                    weightKg = weight,
                    activityLevel = activity.name,
                    updatedAt = now
                )

                appContainer.runInTransaction {
                    appContainer.userProfileRepository.saveProfile(
                        updatedProfile
                    )

                    appContainer.calorieGoalRepository.saveGoal(
                        CalorieGoalEntity(
                            profileId = profile.id,
                            goalType = goal.name,
                            targetChangeKg = 1.0,
                            durationWeeks = durationWeeks,
                            bmr = calculation.bmr,
                            tdee = calculation.tdee,
                            dailyCalorieTarget = calculation.dailyCalorieTarget,
                            createdAt = now,
                            isActive = true
                        )
                    )
                }

                message.value = "Profil dan target kalori berhasil diperbarui."

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error.value = e.message ?: "Terjadi kesalahan saat menyimpan data."
            } finally {
                isSaving.value = false
            }
        }
    }
}
