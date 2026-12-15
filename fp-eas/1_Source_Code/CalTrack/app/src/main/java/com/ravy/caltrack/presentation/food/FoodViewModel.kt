package com.ravy.caltrack.presentation.food



import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ravy.caltrack.core.AppContainer
import com.ravy.caltrack.core.isValidDateTime
import com.ravy.caltrack.core.toDecimalOrNull
import com.ravy.caltrack.data.local.entity.FoodEntryEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDateTime

data class FoodUiState(
    val foodName: String = "",
    val calories: String = "",
    val quantity: String = "1",
    val mealType: String = "BREAKFAST",
    val consumedAt: String = LocalDateTime.now().withNano(0).toString(),
    val isSaving: Boolean = false,
    val error: String? = null,
    val saved: Boolean = false
)

class FoodViewModel(
    private val appContainer: AppContainer
) : ViewModel() {

    private val _uiState = MutableStateFlow(FoodUiState())
    val uiState: StateFlow<FoodUiState> = _uiState.asStateFlow()

    fun updateState(update: FoodUiState.() -> FoodUiState) {
        // Pesan error dihapus begitu pengguna memperbaiki isian.
        _uiState.value = _uiState.value.update().copy(error = null)
    }

    fun saveFood(profileId: Int) {
        val state = _uiState.value

        val calories = state.calories.toDecimalOrNull()
        val quantity = state.quantity.toDecimalOrNull()

        if (state.foodName.isBlank()) {
            showError("Nama makanan tidak boleh kosong.")
            return
        }

        if (calories == null || calories <= 0 ||
            !calories.isFinite()
        ) {
            showError("Kalori harus berupa angka lebih dari 0.")
            return
        }

        if (quantity == null || quantity <= 0 ||
            !quantity.isFinite()
        ) {
            showError("Jumlah porsi harus lebih dari 0.")
            return
        }

        if (!isValidDateTime(state.consumedAt)) {
            showError("Format tanggal dan waktu tidak valid. Contoh: 2026-12-14T08:30")
            return
        }

        viewModelScope.launch {
            _uiState.value = state.copy(
                isSaving = true,
                error = null
            )

            try {
                val now = LocalDateTime.now().toString()

                val food = FoodEntryEntity(
                    profileId = profileId,
                    foodName = state.foodName.trim(),
                    caloriesPerServing = calories,
                    quantity = quantity,
                    totalCalories = calories * quantity,
                    mealType = state.mealType,
                    consumedAt = state.consumedAt.trim(),
                    createdAt = now,
                    updatedAt = now
                )

                appContainer.foodRepository.saveFood(food)

                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    saved = true,
                    error = null
                )

            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    error = exception.message
                        ?: "Gagal menyimpan makanan."
                )
            }
        }
    }

    fun resetForm() {
        _uiState.value = FoodUiState()
    }

    private fun showError(message: String) {
        _uiState.value = _uiState.value.copy(error = message)
    }
}

class FoodViewModelFactory(
    private val appContainer: AppContainer
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        if (modelClass.isAssignableFrom(FoodViewModel::class.java)) {
            return FoodViewModel(appContainer) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
