
package com.ravy.caltrack.presentation.profile

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ravy.caltrack.core.formatAmount

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onBack: () -> Unit
) {
    BackHandler {
        onBack()
    }

    val state by viewModel.uiState.collectAsState()

    var name by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var sex by remember { mutableStateOf("MALE") }
    var height by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var activity by remember { mutableStateOf("SEDENTARY") }
    var goalType by remember { mutableStateOf("LOSE_WEIGHT") }
    var duration by remember { mutableStateOf(8) }

    LaunchedEffect(
        state.profile?.id,
        state.profile?.updatedAt,
        state.activeGoal?.id
    ) {
        state.profile?.let { profile ->
            name = profile.name
            age = profile.age.toString()
            sex = profile.sexParameter
            height = profile.heightCm.formatAmount()
            weight = profile.weightKg.formatAmount()
            activity = profile.activityLevel
        }

        state.activeGoal?.let { goal ->
            goalType = goal.goalType
            duration = goal.durationWeeks
        }
    }

    Scaffold { padding ->
        when {
            state.isLoading -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            state.profile == null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("Data profil tidak ditemukan.")
                    OutlinedButton(onClick = onBack) {
                        Text("Kembali")
                    }
                }
            }

            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Profil & Pengaturan",
                        style = MaterialTheme.typography.headlineMedium
                    )

                    Text(
                        text = "Perbarui informasi pribadi dan target kalori kamu.",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    ProfileSection(title = "Informasi Pribadi") {
                        ProfileInput(
                            value = name,
                            onValueChange = { name = it },
                            label = "Nama"
                        )

                        ProfileInput(
                            value = age,
                            onValueChange = { age = it },
                            label = "Usia",
                            numeric = true
                        )

                        Text("Jenis Kelamin")
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = sex == "MALE",
                                onClick = { sex = "MALE" }
                            )
                            Text("Laki-laki")

                            RadioButton(
                                selected = sex == "FEMALE",
                                onClick = { sex = "FEMALE" }
                            )
                            Text("Perempuan")
                        }

                        ProfileInput(
                            value = height,
                            onValueChange = { height = it },
                            label = "Tinggi Badan (cm)",
                            numeric = true
                        )

                        ProfileInput(
                            value = weight,
                            onValueChange = { weight = it },
                            label = "Berat Badan (kg)",
                            numeric = true
                        )
                    }

                    ProfileSection(title = "Aktivitas Harian") {
                        SelectionField(
                            label = "Tingkat Aktivitas",
                            value = activity,
                            options = listOf(
                                "SEDENTARY" to "Jarang beraktivitas",
                                "LIGHTLY_ACTIVE" to "Aktivitas ringan",
                                "MODERATELY_ACTIVE" to "Aktivitas sedang",
                                "VERY_ACTIVE" to "Sangat aktif",
                                "EXTRA_ACTIVE" to "Ekstra aktif"
                            ),
                            onSelected = { activity = it }
                        )
                    }

                    ProfileSection(title = "Target Kalori") {
                        Text("Tujuan berat badan")

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = goalType == "LOSE_WEIGHT",
                                onClick = { goalType = "LOSE_WEIGHT" }
                            )
                            Text("Menurunkan")

                            RadioButton(
                                selected = goalType == "GAIN_WEIGHT",
                                onClick = { goalType = "GAIN_WEIGHT" }
                            )
                            Text("Menaikkan")
                        }

                        Text("Target perubahan berat: 1 kg")

                        SelectionField(
                            label = "Durasi Target",
                            value = "${duration} minggu",
                            options = listOf(
                                2 to "2 minggu",
                                3 to "3 minggu",
                                4 to "4 minggu",
                                6 to "6 minggu",
                                8 to "8 minggu",
                                12 to "12 minggu"
                            ).map { it.first.toString() to it.second },
                            onSelected = { duration = it.toInt() }
                        )
                    }

                    state.error?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    state.message?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Button(
                        onClick = {
                            viewModel.saveChanges(
                                name = name,
                                ageText = age,
                                sexParameter = sex,
                                heightText = height,
                                weightText = weight,
                                activityLevel = activity,
                                goalType = goalType,
                                durationWeeks = duration
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !state.isSaving
                    ) {
                        if (state.isSaving) {
                            CircularProgressIndicator()
                        } else {
                            Text("Simpan Perubahan")
                        }
                    }

                    OutlinedButton(
                        onClick = onBack,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Kembali")
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun ProfileSection(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium
            )
            content()
        }
    }
}

@Composable
private fun ProfileInput(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    numeric: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
            keyboardType = if (numeric) {
                androidx.compose.ui.text.input.KeyboardType.Decimal
            } else {
                androidx.compose.ui.text.input.KeyboardType.Text
            }
        )
    )
}

@Composable
private fun SelectionField(
    label: String,
    value: String,
    options: List<Pair<String, String>>,
    onSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column {
        Text(label)

        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(options.firstOrNull { it.first == value }?.second ?: value)
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { (key, display) ->
                DropdownMenuItem(
                    text = { Text(display) },
                    onClick = {
                        onSelected(key)
                        expanded = false
                    }
                )
            }
        }
    }
}
