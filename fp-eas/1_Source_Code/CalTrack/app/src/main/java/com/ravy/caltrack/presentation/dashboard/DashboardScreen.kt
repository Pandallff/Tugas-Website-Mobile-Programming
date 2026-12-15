package com.ravy.caltrack.presentation.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ravy.caltrack.core.formatAmount
import com.ravy.caltrack.data.local.entity.FoodEntryEntity

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onAddFood: () -> Unit = {},
    onOpenDiary: () -> Unit = {},
    onOpenStatistics: () -> Unit = {},
    onOpenProfile: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    when {
        state.isLoading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        state.error != null -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(state.error ?: "Terjadi kesalahan.")
            }
        }

        else -> {
            DashboardContent(
                state = state,
                onAddFood = onAddFood,
                onOpenDiary = onOpenDiary,
                onOpenStatistics = onOpenStatistics,
                onOpenProfile = onOpenProfile
            )
        }
    }
}


@Composable
private fun DashboardContent(
    state: DashboardUiState,
    onAddFood: () -> Unit,
    onOpenDiary: () -> Unit,
    onOpenStatistics: () -> Unit,
    onOpenProfile: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(vertical = 24.dp)
    ) {
        item {
            Text(
                text = "Selamat datang, ${state.profileName}!",
                style = MaterialTheme.typography.headlineSmall
            )

            Text(
                text = "Pantau asupan kalori harianmu.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            CalorieSummaryCard(state)
        }

        item {
            Button(
                onClick = onAddFood,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("+ Tambah Makanan")
            }
        }

        item {
            OutlinedButton(
                onClick = onOpenDiary,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Lihat Riwayat Makanan")
            }
        }

        item {
            OutlinedButton(
                onClick = onOpenStatistics,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Lihat Statistik")
            }
        }

        item {
            OutlinedButton(
                onClick = onOpenProfile,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Profil & Pengaturan")
            }
        }

        item {
            Text(
                text = "Ringkasan Makanan Hari Ini",
                style = MaterialTheme.typography.titleLarge
            )
        }

        val mealTypes = listOf(
            "BREAKFAST" to "Breakfast",
            "LUNCH" to "Lunch",
            "DINNER" to "Dinner",
            "SNACKS" to "Snacks"
        )

        items(mealTypes) { (type, label) ->
            val foods = state.foodEntries.filter {
                it.mealType.equals(type, ignoreCase = true)
            }

            MealSummaryCard(
                title = label,
                foods = foods
            )
        }
    }
}

@Composable
private fun CalorieSummaryCard(
    state: DashboardUiState
) {
    val target = state.dailyTarget
    val consumed = state.consumedCalories

    val progress = if (target > 0) {
        (consumed / target).toFloat().coerceIn(0f, 1f)
    } else {
        0f
    }

    val remaining = state.remainingCalories

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Kalori Hari Ini",
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                text = "${consumed.toInt()} kkal",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = "dari ${target.toInt()} kkal",
                style = MaterialTheme.typography.bodyLarge
            )

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surface
            )

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        "Dikonsumsi",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Text("${consumed.toInt()} kkal")
                }

                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        if (remaining >= 0) "Sisa Kalori"
                        else "Kelebihan Kalori",
                        style = MaterialTheme.typography.labelMedium
                    )

                    Text("${kotlin.math.abs(remaining).toInt()} kkal")
                }
            }
        }
    }
}

@Composable
private fun MealSummaryCard(
    title: String,
    foods: List<FoodEntryEntity>
) {
    val totalCalories = foods.sumOf { it.totalCalories }

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    "${totalCalories.toInt()} kkal",
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (foods.isEmpty()) {
                Text(
                    "Belum ada makanan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                foods.forEach { food ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${food.foodName} × ${food.quantity.formatAmount()}")
                        Text("${food.totalCalories.toInt()} kkal")
                    }
                }
            }
        }
    }
}
