package com.ravy.caltrack.presentation.food



import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.Alignment
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ravy.caltrack.core.toDecimalOrNull
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun AddFoodScreen(
    viewModel: FoodViewModel,
    profileId: Int,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // Batal/Back mengosongkan form, supaya saat dibuka lagi waktu default-nya baru.
    val cancel = {
        viewModel.resetForm()
        onBack()
    }

    BackHandler { cancel() }

    LaunchedEffect(state.saved) {
        if (state.saved) {
            viewModel.resetForm()
            onBack()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "Tambah Makanan",
            style = MaterialTheme.typography.headlineMedium
        )

        OutlinedTextField(
            value = state.foodName,
            onValueChange = {
                viewModel.updateState { copy(foodName = it) }
            },
            label = { Text("Nama makanan") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = state.calories,
            onValueChange = {
                viewModel.updateState { copy(calories = it) }
            },
            label = { Text("Kalori per porsi (kkal)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = state.quantity,
            onValueChange = {
                viewModel.updateState { copy(quantity = it) }
            },
            label = { Text("Jumlah porsi") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Text("Kategori makanan")

        val categories = listOf(
            "BREAKFAST" to "Breakfast",
            "LUNCH" to "Lunch",
            "DINNER" to "Dinner",
            "SNACKS" to "Snacks"
        )

        categories.forEach { (value, label) ->
            // Seluruh baris (radio + teks) bisa diketuk.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = state.mealType == value,
                        onClick = {
                            viewModel.updateState { copy(mealType = value) }
                        }
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = state.mealType == value,
                    onClick = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(label)
            }
        }

        OutlinedTextField(
            value = state.consumedAt,
            onValueChange = {
                viewModel.updateState { copy(consumedAt = it) }
            },
            label = { Text("Tanggal dan waktu (ISO)") },
            supportingText = {
                Text("Format: yyyy-MM-ddTHH:mm, contoh 2026-12-14T08:30")
            },
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            "Total: ${
                ((state.calories.toDecimalOrNull() ?: 0.0) *
                        (state.quantity.toDecimalOrNull() ?: 0.0)).toInt()
            } kkal"
        )

        state.error?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        Button(
            onClick = { viewModel.saveFood(profileId) },
            enabled = !state.isSaving,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (state.isSaving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text("Simpan Makanan")
            }
        }

        OutlinedButton(
            onClick = cancel,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Batal")
        }
    }
}
