package com.ravy.caltrack.presentation.diary


import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ravy.caltrack.core.AppContainer
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.asStateFlow
import com.ravy.caltrack.data.local.entity.FoodEntryEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime

data class FoodDiaryUiState(
    val selectedDate: LocalDate = LocalDate.now(),
    val foodEntries: List<FoodEntryEntity> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

class FoodDiaryViewModel(
    private val appContainer: AppContainer,
    private val profileId: Int
) : ViewModel() {

    private val selectedDate = MutableStateFlow(LocalDate.now())

    private val _message = MutableStateFlow<String?>(null)

    /** Pesan untuk Snackbar (mis. gagal menghapus/menyimpan). */
    val message: StateFlow<String?> = _message.asStateFlow()

    fun clearMessage() {
        _message.value = null
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<FoodDiaryUiState> =
        selectedDate.flatMapLatest { date ->

            val startDate = date.atStartOfDay().toString()
            val endDate = date.plusDays(1).atStartOfDay().toString()

            appContainer.foodRepository
                .getFoodsByDate(profileId, startDate, endDate)
                .map { foods ->
                    FoodDiaryUiState(
                        selectedDate = date,
                        foodEntries = foods,
                        isLoading = false
                    )
                }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = FoodDiaryUiState()
        )

    fun previousDay() {
        selectedDate.value = selectedDate.value.minusDays(1)
    }

    fun nextDay() {
        selectedDate.value = selectedDate.value.plusDays(1)
    }

    fun goToToday() {
        selectedDate.value = LocalDate.now()
    }

    fun deleteFood(food: FoodEntryEntity) {
        viewModelScope.launch {
            try {
                appContainer.foodRepository.deleteFood(food)
                _message.value = "${food.foodName} dihapus."
            } catch (exception: Exception) {
                _message.value = "Gagal menghapus makanan: ${exception.message ?: "kesalahan tidak diketahui"}"
            }
        }
    }

    fun updateFood(
        food: FoodEntryEntity,
        foodName: String,
        calories: Double,
        quantity: Double,
        mealType: String,
        consumedAt: String
    ) {
        if (foodName.isBlank()) return
        if (!calories.isFinite() || calories <= 0) return
        if (!quantity.isFinite() || quantity <= 0) return

        viewModelScope.launch {
            try {
                val updatedFood = food.copy(
                    foodName = foodName.trim(),
                    caloriesPerServing = calories,
                    quantity = quantity,
                    totalCalories = calories * quantity,
                    mealType = mealType,
                    consumedAt = consumedAt,
                    updatedAt = LocalDateTime.now().toString()
                )

                appContainer.foodRepository.saveFood(updatedFood)
                _message.value = "Perubahan disimpan."
            } catch (exception: Exception) {
                _message.value = "Gagal menyimpan perubahan: ${exception.message ?: "kesalahan tidak diketahui"}"
            }
        }
    }
}

class FoodDiaryViewModelFactory(
    private val appContainer: AppContainer,
    private val profileId: Int
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        if (modelClass.isAssignableFrom(FoodDiaryViewModel::class.java)) {
            return FoodDiaryViewModel(
                appContainer,
                profileId
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
