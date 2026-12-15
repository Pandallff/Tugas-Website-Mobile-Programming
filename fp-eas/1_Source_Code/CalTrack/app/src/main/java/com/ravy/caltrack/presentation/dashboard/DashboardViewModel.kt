package com.ravy.caltrack.presentation.dashboard



import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ravy.caltrack.core.AppContainer
import com.ravy.caltrack.core.currentDateFlow
import com.ravy.caltrack.data.local.entity.FoodEntryEntity
import com.ravy.caltrack.domain.model.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*

data class DashboardUiState(
    val profileName: String = "",
    val dailyTarget: Double = 0.0,
    val consumedCalories: Double = 0.0,
    val remainingCalories: Double = 0.0,
    val foodEntries: List<FoodEntryEntity> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

class DashboardViewModel(
    appContainer: AppContainer
) : ViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<DashboardUiState> =
        combine(
            appContainer.userProfileRepository.getProfile(),
            currentDateFlow()
        ) { profile, today -> profile to today }
            .flatMapLatest { (profile, today) ->
                val startDate = today.atStartOfDay().toString()
                val endDate = today.plusDays(1).atStartOfDay().toString()

                if (profile == null) {
                    flowOf(
                        DashboardUiState(
                            isLoading = false,
                            error = "Profil pengguna belum tersedia."
                        )
                    )
                } else {
                    combine(
                        appContainer.calorieGoalRepository.getActiveGoal(),
                        appContainer.foodRepository.getFoodsByDate(
                            profile.id,
                            startDate,
                            endDate
                        )
                    ) { goal, foods ->

                        val consumed = foods.sumOf {
                            it.totalCalories
                        }

                        DashboardUiState(
                            profileName = profile.name,
                            dailyTarget = goal?.dailyCalorieTarget ?: 0.0,
                            consumedCalories = consumed,
                            remainingCalories =
                                (goal?.dailyCalorieTarget ?: 0.0) - consumed,
                            foodEntries = foods,
                            isLoading = false
                        )
                    }
                }
            }
            .catch { exception ->
                emit(
                    DashboardUiState(
                        isLoading = false,
                        error = exception.message
                            ?: "Gagal memuat Dashboard."
                    )
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = DashboardUiState()
            )
}

class DashboardViewModelFactory(
    private val appContainer: AppContainer
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        if (modelClass.isAssignableFrom(DashboardViewModel::class.java)) {
            return DashboardViewModel(appContainer) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
