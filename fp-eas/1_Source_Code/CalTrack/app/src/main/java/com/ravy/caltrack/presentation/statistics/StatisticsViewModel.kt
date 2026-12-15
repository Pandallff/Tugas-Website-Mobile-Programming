package com.ravy.caltrack.presentation.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ravy.caltrack.core.AppContainer
import com.ravy.caltrack.core.currentDateFlow
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flatMapLatest
import com.ravy.caltrack.data.local.entity.FoodEntryEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

data class DailyCalorieStat(
    val date: LocalDate,
    val totalCalories: Double,
    val foodCount: Int,
    val hasEntries: Boolean
)

data class StatisticsUiState(
    val dailyStats: List<DailyCalorieStat> = emptyList(),
    val totalCalories: Double = 0.0,
    val averageCalories: Double = 0.0,
    val recordedDays: Int = 0,
    val isLoading: Boolean = true,
    val error: String? = null
)

class StatisticsViewModel(
    appContainer: AppContainer,
    profileId: Int
) : ViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState = currentDateFlow()
        .flatMapLatest { today ->
            val firstDay = today.minusDays(6)
            val startDateTime = firstDay.atStartOfDay().toString()
            val endDateTime = today.plusDays(1).atStartOfDay().toString()

            appContainer.foodRepository
                .getFoodsByDate(profileId, startDateTime, endDateTime)
                .map { entries -> createStatistics(entries, firstDay) }
        }
        .catch { exception ->
            emit(
                StatisticsUiState(
                    isLoading = false,
                    error = exception.message ?: "Gagal memuat statistik."
                )
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = StatisticsUiState()
        )

    private fun createStatistics(
        entries: List<FoodEntryEntity>,
        firstDay: LocalDate
    ): StatisticsUiState {
        // Entri dengan format tanggal rusak dilewati, tidak membuat seluruh layar error.
        val entriesByDate = entries
            .mapNotNull { entry ->
                runCatching { LocalDateTime.parse(entry.consumedAt).toLocalDate() }
                    .getOrNull()
                    ?.let { date -> date to entry }
            }
            .groupBy({ it.first }, { it.second })

        val dailyStats = (0L..6L).map { offset ->
            val date = firstDay.plusDays(offset)
            val foods = entriesByDate[date].orEmpty()

            DailyCalorieStat(
                date = date,
                totalCalories = foods.sumOf { it.totalCalories },
                foodCount = foods.size,
                hasEntries = foods.isNotEmpty()
            )
        }

        val recordedDays = dailyStats.filter { it.hasEntries }
        val totalCalories = dailyStats.sumOf { it.totalCalories }

        // Hari tanpa catatan tidak dianggap sebagai konsumsi 0 kkal.
        // Rata-rata dihitung hanya dari hari yang memiliki catatan makanan.
        val averageCalories = if (recordedDays.isNotEmpty()) {
            recordedDays.sumOf { it.totalCalories } / recordedDays.size
        } else {
            0.0
        }

        return StatisticsUiState(
            dailyStats = dailyStats,
            totalCalories = totalCalories,
            averageCalories = averageCalories,
            recordedDays = recordedDays.size,
            isLoading = false
        )
    }
}

class StatisticsViewModelFactory(
    private val appContainer: AppContainer,
    private val profileId: Int
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(StatisticsViewModel::class.java)) {
            return StatisticsViewModel(appContainer, profileId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
