package com.ravy.caltrack.presentation.diary



import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ravy.caltrack.core.formatAmount
import com.ravy.caltrack.core.toDecimalOrNull
import com.ravy.caltrack.data.local.entity.FoodEntryEntity
import java.time.format.DateTimeFormatter
private val mealTypes = listOf(
    "BREAKFAST" to "Breakfast",
    "LUNCH" to "Lunch",
    "DINNER" to "Dinner",
    "SNACKS" to "Snacks"
)

@Composable
fun FoodDiaryScreen(
    viewModel: FoodDiaryViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(message) {
        message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    // Menangani tombol Back Android dan gesture kembali.
    BackHandler(enabled = true) {
        onBack()
    }

    var editingFood by remember {
        mutableStateOf<FoodEntryEntity?>(null)
    }

    var deletingFood by remember {
        mutableStateOf<FoodEntryEntity?>(null)
    }

    Box(modifier = Modifier.fillMaxSize()) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) {
                Text("Kembali")
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "Riwayat Makanan",
                style = MaterialTheme.typography.titleLarge
            )
        }

        // Navigasi tanggal.
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = viewModel::previousDay) {
                    Text("‹", style = MaterialTheme.typography.headlineMedium)
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = state.selectedDate.format(
                            DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", java.util.Locale.forLanguageTag("id-ID"))
                        ),
                        style = MaterialTheme.typography.titleMedium
                    )

                    TextButton(onClick = viewModel::goToToday) {
                        Text("Hari Ini")
                    }
                }

                TextButton(onClick = viewModel::nextDay) {
                    Text("›", style = MaterialTheme.typography.headlineMedium)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Total kalori harian.
        val totalCalories = state.foodEntries.sumOf {
            it.totalCalories
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    "Total Kalori",
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    "${totalCalories.toInt()} kkal",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    "${state.foodEntries.size} makanan tercatat",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (state.foodEntries.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Belum ada makanan pada tanggal ini.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {

                mealTypes.forEach { (type, label) ->

                    val foods = state.foodEntries.filter {
                        it.mealType.equals(type, ignoreCase = true)
                    }

                    if (foods.isNotEmpty()) {
                        item(key = type) {
                            MealDiarySection(
                                title = label,
                                foods = foods,
                                onEdit = { editingFood = it },
                                onDelete = { deletingFood = it }
                            )
                        }
                    }
                }

            }
        }
    }

    SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier.align(Alignment.BottomCenter)
    )
    }

    // Dialog edit makanan.
    editingFood?.let { food ->
        EditFoodDialog(
            food = food,
            onDismiss = {
                editingFood = null
            },
            onSave = { name, calories, quantity, mealType, consumedAt ->
                viewModel.updateFood(
                    food = food,
                    foodName = name,
                    calories = calories,
                    quantity = quantity,
                    mealType = mealType,
                    consumedAt = consumedAt
                )
                editingFood = null
            }
        )
    }

    // Dialog konfirmasi hapus.
    deletingFood?.let { food ->
        AlertDialog(
            onDismissRequest = {
                deletingFood = null
            },
            title = {
                Text("Hapus Makanan?")
            },
            text = {
                Text("Apakah kamu yakin ingin menghapus ${food.foodName}?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteFood(food)
                        deletingFood = null
                    }
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        deletingFood = null
                    }
                ) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun MealDiarySection(
    title: String,
    foods: List<FoodEntryEntity>,
    onEdit: (FoodEntryEntity) -> Unit,
    onDelete: (FoodEntryEntity) -> Unit
) {
    val total = foods.sumOf { it.totalCalories }

    Column(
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
                "${total.toInt()} kkal",
                color = MaterialTheme.colorScheme.primary
            )
        }

        foods.forEach { food ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                food.foodName,
                                style = MaterialTheme.typography.titleSmall
                            )

                            Text(
                                "${food.quantity.formatAmount()} porsi × ${food.caloriesPerServing.formatAmount()} kkal",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Text(
                            "${food.totalCalories.toInt()} kkal",
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = { onEdit(food) }
                        ) {
                            Text("Edit")
                        }

                        TextButton(
                            onClick = { onDelete(food) }
                        ) {
                            Text(
                                "Hapus",
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditFoodDialog(
    food: FoodEntryEntity,
    onDismiss: () -> Unit,
    onSave: (
        String,
        Double,
        Double,
        String,
        String
    ) -> Unit
) {
    var name by remember(food.id) {
        mutableStateOf(food.foodName)
    }

    var calories by remember(food.id) {
        mutableStateOf(food.caloriesPerServing.formatAmount())
    }

    var quantity by remember(food.id) {
        mutableStateOf(food.quantity.formatAmount())
    }

    var mealType by remember(food.id) {
        mutableStateOf(food.mealType)
    }

    var consumedAt by remember(food.id) {
        mutableStateOf(food.consumedAt)
    }

    var error by remember {
        mutableStateOf<String?>(null)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Edit Makanan")
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama makanan") },
                    singleLine = true
                )

                OutlinedTextField(
                    value = calories,
                    onValueChange = { calories = it },
                    label = { Text("Kalori per porsi") },
                    singleLine = true
                )

                OutlinedTextField(
                    value = quantity,
                    onValueChange = { quantity = it },
                    label = { Text("Jumlah porsi") },
                    singleLine = true
                )

                Text("Kategori", style = MaterialTheme.typography.labelLarge)
                mealTypes.chunked(2).forEach { rowTypes ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowTypes.forEach { (type, label) ->
                            FilterChip(
                                selected = mealType.equals(type, ignoreCase = true),
                                onClick = { mealType = type },
                                label = { Text(label) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = consumedAt,
                    onValueChange = { consumedAt = it },
                    label = { Text("Waktu konsumsi (ISO)") },
                    singleLine = true
                )

                if (error != null) {
                    Text(
                        error!!,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val parsedCalories = calories.toDecimalOrNull()
                    val parsedQuantity = quantity.toDecimalOrNull()

                    if (name.isBlank()) {
                        error = "Nama makanan wajib diisi."
                    } else if (
                        parsedCalories == null ||
                        !parsedCalories.isFinite() ||
                        parsedCalories <= 0
                    ) {
                        error = "Kalori harus lebih dari 0."
                    } else if (
                        parsedQuantity == null ||
                        !parsedQuantity.isFinite() ||
                        parsedQuantity <= 0
                    ) {
                        error = "Jumlah porsi harus lebih dari 0."
                    } else if (
                        mealTypes.none {
                            it.first.equals(mealType.trim(), ignoreCase = true)
                        }
                    ) {
                        error = "Kategori makanan tidak valid."
                    } else if (runCatching {
                            java.time.LocalDateTime.parse(consumedAt.trim())
                        }.isFailure) {
                        error = "Format waktu tidak valid."
                    } else {
                        val normalizedMealType = mealTypes.first {
                            it.first.equals(mealType.trim(), ignoreCase = true)
                        }.first

                        onSave(
                            name,
                            parsedCalories,
                            parsedQuantity,
                            normalizedMealType,
                            consumedAt.trim()
                        )
                    }
                }
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
