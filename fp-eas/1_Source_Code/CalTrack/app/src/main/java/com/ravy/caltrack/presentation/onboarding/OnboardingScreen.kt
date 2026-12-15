package com.ravy.caltrack.presentation.onboarding



import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ravy.caltrack.domain.model.*

@Composable
fun OnboardingScreen(
    viewModel: OnboardingViewModel,
    onCompleted: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                if (state.completed) {
                    ResultScreen(
                        result = state.result,
                        onStart = onCompleted
                    )
                } else {
                    Text(
                        text = "CalTrack",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    LinearProgressIndicator(
                        progress = { (state.step + 1) / 3f },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = "Langkah ${state.step + 1} dari 3",
                        style = MaterialTheme.typography.labelLarge
                    )

                    when (state.step) {
                        0 -> ProfileStep(state, viewModel)
                        1 -> ActivityStep(state, viewModel)
                        2 -> GoalStep(state, viewModel)
                    }

                    state.error?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (state.step > 0) {
                            OutlinedButton(
                                onClick = viewModel::previousStep,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Kembali")
                            }
                        }

                        Button(
                            onClick = {
                                if (state.step < 2) {
                                    viewModel.nextStep()
                                } else {
                                    viewModel.completeOnboarding()
                                }
                            },
                            enabled = !state.isSaving,
                            modifier = Modifier.weight(1f)
                        ) {
                            if (state.isSaving) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(
                                    if (state.step == 2) "Hitung Kalori"
                                    else "Lanjutkan"
                                )
                            }
                        }
                    }
                }
            }
        }
}

@Composable
private fun ProfileStep(
    state: OnboardingUiState,
    viewModel: OnboardingViewModel
) {
    Text(
        "Lengkapi Profil",
        style = MaterialTheme.typography.headlineSmall
    )

    Text("Informasi ini digunakan untuk menghitung kebutuhan kalori harianmu.")

    OutlinedTextField(
        value = state.name,
        onValueChange = {
            viewModel.updateForm { copy(name = it) }
        },
        label = { Text("Nama") },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true
    )

    OutlinedTextField(
        value = state.age,
        onValueChange = {
            viewModel.updateForm { copy(age = it) }
        },
        label = { Text("Usia (tahun)") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth(),
        singleLine = true
    )

    Text("Jenis kelamin untuk perhitungan BMR")

    SelectionItem(
        title = "Laki-laki",
        selected = state.sexParameter == SexParameter.MALE
    ) {
        viewModel.updateForm { copy(sexParameter = SexParameter.MALE) }
    }

    SelectionItem(
        title = "Perempuan",
        selected = state.sexParameter == SexParameter.FEMALE
    ) {
        viewModel.updateForm { copy(sexParameter = SexParameter.FEMALE) }
    }

    OutlinedTextField(
        value = state.height,
        onValueChange = {
            viewModel.updateForm { copy(height = it) }
        },
        label = { Text("Tinggi badan (cm)") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = Modifier.fillMaxWidth(),
        singleLine = true
    )

    OutlinedTextField(
        value = state.weight,
        onValueChange = {
            viewModel.updateForm { copy(weight = it) }
        },
        label = { Text("Berat badan (kg)") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = Modifier.fillMaxWidth(),
        singleLine = true
    )
}

@Composable
private fun ActivityStep(
    state: OnboardingUiState,
    viewModel: OnboardingViewModel
) {
    Text(
        "Aktivitas Harian",
        style = MaterialTheme.typography.headlineSmall
    )

    Text("Pilih tingkat aktivitas yang paling menggambarkan keseharianmu.")

    val activities = listOf(
        ActivityLevel.SEDENTARY to
                "Sedentary — jarang berolahraga",
        ActivityLevel.LIGHTLY_ACTIVE to
                "Lightly Active — olahraga ringan 1–3 hari/minggu",
        ActivityLevel.MODERATELY_ACTIVE to
                "Moderately Active — olahraga 3–5 hari/minggu",
        ActivityLevel.VERY_ACTIVE to
                "Very Active — olahraga berat 6–7 hari/minggu",
        ActivityLevel.EXTRA_ACTIVE to
                "Extra Active — aktivitas fisik sangat berat"
    )

    activities.forEach { (activity, description) ->
        SelectionItem(
            title = description,
            selected = state.activityLevel == activity
        ) {
            viewModel.updateForm {
                copy(activityLevel = activity)
            }
        }
    }
}

@Composable
private fun GoalStep(
    state: OnboardingUiState,
    viewModel: OnboardingViewModel
) {
    Text(
        "Target Berat Badan",
        style = MaterialTheme.typography.headlineSmall
    )

    Text("Tentukan tujuan yang ingin kamu capai.")

    SelectionItem(
        title = "Menurunkan berat badan",
        selected = state.goalType == GoalType.LOSE_WEIGHT
    ) {
        viewModel.updateForm {
            copy(goalType = GoalType.LOSE_WEIGHT)
        }
    }

    SelectionItem(
        title = "Menaikkan berat badan",
        selected = state.goalType == GoalType.GAIN_WEIGHT
    ) {
        viewModel.updateForm {
            copy(goalType = GoalType.GAIN_WEIGHT)
        }
    }

    Text("Target perubahan berat badan: 1 kg")

    Text("Pilih durasi target")

    val durations = listOf(2, 3, 4, 6, 8, 12)

    durations.forEach { duration ->
        SelectionItem(
            title = "$duration minggu",
            selected = state.durationWeeks == duration
        ) {
            viewModel.updateForm {
                copy(durationWeeks = duration)
            }
        }
    }

    Text(
        "Rekomendasi kalori merupakan estimasi, bukan pengganti saran tenaga kesehatan.",
        style = MaterialTheme.typography.bodySmall
    )
}

@Composable
private fun SelectionItem(
    title: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = ButtonDefaults.outlinedButtonBorder(enabled = true)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = selected,
                onClick = onClick
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(title)
        }
    }
}

@Composable
private fun ResultScreen(
    result: CalorieCalculationResult?,
    onStart: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "Profil Berhasil Dibuat!",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )

        Text("Berikut estimasi kebutuhan kalori harianmu.")

        result?.let {
            ResultItem("BMR", "${it.bmr.toInt()} kkal")
            ResultItem("TDEE", "${it.tdee.toInt()} kkal")

            HorizontalDivider()

            Text(
                "${it.dailyCalorieTarget.toInt()} kkal",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                "Target kalori harian",
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                "Target ini merupakan estimasi berdasarkan data profil dan aktivitas yang dimasukkan."
            )
        }

        Button(
            onClick = onStart,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Mulai Menggunakan CalTrack")
        }
    }
}

@Composable
private fun ResultItem(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label)
        Text(
            value,
            style = MaterialTheme.typography.titleMedium
        )
    }
}
