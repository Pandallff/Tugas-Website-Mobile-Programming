package com.ravy.caltrack.presentation.onboarding



import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ravy.caltrack.core.AppContainer
import com.ravy.caltrack.core.toDecimalOrNull
import com.ravy.caltrack.data.local.entity.CalorieGoalEntity
import com.ravy.caltrack.data.local.entity.UserProfileEntity
import com.ravy.caltrack.domain.model.*
import com.ravy.caltrack.domain.usecase.CalorieCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDateTime

data class OnboardingUiState(
    val step: Int = 0,
    val name: String = "",
    val age: String = "",
    val sexParameter: SexParameter? = null,
    val height: String = "",
    val weight: String = "",
    val activityLevel: ActivityLevel? = null,
    val goalType: GoalType? = null,
    val durationWeeks: Int = 4,
    val isSaving: Boolean = false,
    val error: String? = null,
    val result: CalorieCalculationResult? = null,
    val completed: Boolean = false
)

class OnboardingViewModel(
    private val appContainer: AppContainer
) : ViewModel() {

    private val calculator = CalorieCalculator()

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    fun updateForm(update: OnboardingUiState.() -> OnboardingUiState) {
        _uiState.value = _uiState.value.update()
    }

    fun nextStep() {
        if (_uiState.value.step < 2) {
            _uiState.value = _uiState.value.copy(
                step = _uiState.value.step + 1,
                error = null
            )
        }
    }

    fun previousStep() {
        if (_uiState.value.step > 0) {
            _uiState.value = _uiState.value.copy(
                step = _uiState.value.step - 1,
                error = null
            )
        }
    }

    fun completeOnboarding() {
        val state = _uiState.value

        if (state.name.isBlank()) {
            showError("Nama tidak boleh kosong.")
            return
        }

        val age = state.age.trim().toIntOrNull()
        val height = state.height.toDecimalOrNull()
        val weight = state.weight.toDecimalOrNull()

        if (age == null || height == null || weight == null) {
            showError("Periksa kembali data usia, tinggi, dan berat badan.")
            return
        }

        val sex = state.sexParameter
        val activity = state.activityLevel
        val goal = state.goalType

        if (sex == null || activity == null || goal == null) {
            showError("Lengkapi seluruh pilihan terlebih dahulu.")
            return
        }

        viewModelScope.launch {
            _uiState.value = state.copy(
                isSaving = true,
                error = null
            )

            try {
                val calculation = calculator.calculate(
                    CalorieCalculationInput(
                        age = age,
                        sexParameter = sex,
                        heightCm = height,
                        weightKg = weight,
                        activityLevel = activity,
                        goalType = goal,
                        targetChangeKg = 1.0,
                        durationWeeks = state.durationWeeks
                    )
                )

                val now = LocalDateTime.now().toString()

                val profile = UserProfileEntity(
                    name = state.name.trim(),
                    age = age,
                    sexParameter = sex.name,
                    heightCm = height,
                    weightKg = weight,
                    activityLevel = activity.name,
                    createdAt = now,
                    updatedAt = now
                )

                // Profil dan target disimpan dalam satu transaksi:
                // kalau salah satu gagal, keduanya dibatalkan,
                // sehingga tidak ada profil tanpa target kalori.
                appContainer.runInTransaction {
                    appContainer.userProfileRepository.saveProfile(profile)

                    val savedProfile =
                        appContainer.userProfileRepository.getProfileOnce()
                            ?: throw IllegalStateException(
                                "Profil gagal disimpan."
                            )

                    val calorieGoal = CalorieGoalEntity(
                        profileId = savedProfile.id,
                        goalType = goal.name,
                        targetChangeKg = 1.0,
                        durationWeeks = state.durationWeeks,
                        bmr = calculation.bmr,
                        tdee = calculation.tdee,
                        dailyCalorieTarget = calculation.dailyCalorieTarget,
                        createdAt = now,
                        isActive = true
                    )

                    appContainer.calorieGoalRepository.saveGoal(calorieGoal)
                }

                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    result = calculation,
                    completed = true,
                    error = null
                )

            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    error = exception.message
                        ?: "Terjadi kesalahan saat menyimpan data."
                )
            }
        }
    }

    private fun showError(message: String) {
        _uiState.value = _uiState.value.copy(error = message)
    }
}

class OnboardingViewModelFactory(
    private val appContainer: AppContainer
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        if (modelClass.isAssignableFrom(OnboardingViewModel::class.java)) {
            return OnboardingViewModel(appContainer) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
