package com.example.tugas_9

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tugas_9.ui.theme.Tugas9Theme

/**
 * MainActivity merupakan titik masuk (entry point) utama dari aplikasi Kalkulator Jetpack Compose.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Tugas9Theme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        // Header Top Bar Oranye sesuai desain gambar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                                .background(Color(0xFFFF5722)),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            Text(
                                text = "Kalkulator Jetpack Compose",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(start = 16.dp),
                            )
                        }
                    },
                ) { innerPadding ->
                    CalculatorScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

/**
 * CalculatorScreen adalah fungsi Composable utama yang menyusun tampilan UI
 * dan mengelola State serta logika perhitungan kalkulator.
 *
 * @param modifier Modifier untuk tata letak elemen Compose.
 */
@Composable
fun CalculatorScreen(modifier: Modifier = Modifier) {
    // ----------------------------------------------------------------------------------
    // 1. STATE MANAGEMENT (FONDASI & MANAJEMEN STATE)
    // ----------------------------------------------------------------------------------
    // Variabel state untuk menyimpan nilai input angka 1, angka 2, dan hasil perhitungan.
    // 'remember' memastikan nilai variabel tetap tersimpan saat Recomposition.
    // 'mutableStateOf' membuat nilai variabel menjadi observable agar UI diperbarui otomatis
    // ketika terjadi perubahan data input.
    // ----------------------------------------------------------------------------------
    var number1Text by remember { mutableStateOf("") }
    var number2Text by remember { mutableStateOf("") }
    var resultText by remember { mutableStateOf("") }

    // Warna oranye tema aplikasi
    val orangeColor = Color(0xFFFF5722)

    // ----------------------------------------------------------------------------------
    // 2. LOGIKA OPERASI ARITMATIKA & FUNGSI CLEAR
    // ----------------------------------------------------------------------------------
    /**
     * Melakukan kalkulasi matematika (+, -, *, /) dari input pengguna.
     * Termasuk penanganan error jika input kosong atau pembagian dengan nol.
     */
    fun calculate(operator: String) {
        val num1 = number1Text.toDoubleOrNull()
        val num2 = number2Text.toDoubleOrNull()

        if ((num1 == null) || (num2 == null)) {
            resultText = "Error: Masukkan angka yang valid!"
            return
        }

        val res = when (operator) {
            "+" -> num1 + num2
            "-" -> num1 - num2
            "*" -> num1 * num2
            "/" -> {
                if (num2 != 0.0) {
                    num1 / num2
                } else {
                    resultText = "Error: Tidak bisa dibagi dengan nol!"
                    return
                }
            }
            else -> 0.0
        }

        // Memformat hasil agar tidak menampilkan desimal berlebih jika angka bulat
        resultText = if ((res % 1.0) == 0.0) {
            res.toLong().toString()
        } else {
            res.toString()
        }
    }

    /**
     * Mereset seluruh input angka dan hasil perhitungan.
     */
    fun clearAll() {
        number1Text = ""
        number2Text = ""
        resultText = ""
    }

    // ----------------------------------------------------------------------------------
    // 3. STRUKTUR UI (CONTAINER VIEW & INPUT TEXTFIELD)
    // ----------------------------------------------------------------------------------
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // TextField untuk Input Angka 1
        OutlinedTextField(
            value = number1Text,
            onValueChange = { number1Text = it },
            label = { Text("Input Angka 1") },
            placeholder = { Text("Masukkan angka pertama...") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
        )

        // TextField untuk Input Angka 2
        OutlinedTextField(
            value = number2Text,
            onValueChange = { number2Text = it },
            label = { Text("Input Angka 2") },
            placeholder = { Text("Masukkan angka kedua...") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
        )

        // TextField untuk Tampilan Hasil (Read-only)
        OutlinedTextField(
            value = resultText,
            onValueChange = {},
            readOnly = true,
            label = { Text("Result / Tampilan Hasil") },
            placeholder = { Text("Hasil Perhitungan") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
        )

        Spacer(modifier = Modifier.height(8.dp))

        // ------------------------------------------------------------------------------
        // 4. TOMBOL ARITMATIKA & FUNGSI CLEAR
        // ------------------------------------------------------------------------------
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val operations = listOf("+", "-", "*", "/")

            // Tombol operasi matematika (+, -, *, /)
            operations.forEach { op ->
                Button(
                    onClick = { calculate(op) },
                    colors = ButtonDefaults.buttonColors(containerColor = orangeColor),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp)
                        .height(48.dp),
                ) {
                    Text(
                        text = op,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }
            }

            // Tombol Clear untuk mereset input
            Button(
                onClick = { clearAll() },
                colors = ButtonDefaults.buttonColors(containerColor = orangeColor),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .weight(1.2f)
                    .padding(horizontal = 4.dp)
                    .height(48.dp),
            ) {
                Text(
                    text = "Clear 🗑",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CalculatorScreenPreview() {
    Tugas9Theme {
        CalculatorScreen()
    }
}
