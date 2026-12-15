package com.ravy.caltrack.core

import java.time.LocalDate
import java.time.LocalDateTime
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow

/**
 * Mengubah teks angka menjadi Double.
 * Menerima koma desimal ("1,5") yang umum dipakai pengguna Indonesia.
 */
fun String.toDecimalOrNull(): Double? =
    trim().replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() }

/** Menampilkan angka tanpa ".0" yang tidak perlu: 1.0 -> "1", 1.5 -> "1.5". */
fun Double.formatAmount(): String =
    if (this % 1.0 == 0.0) toLong().toString() else toString()

/** True jika teks bisa dibaca sebagai LocalDateTime ISO, mis. 2026-12-14T08:30. */
fun isValidDateTime(text: String): Boolean =
    runCatching { LocalDateTime.parse(text.trim()) }.isSuccess

/**
 * Tanggal hari ini yang ikut berganti saat lewat tengah malam,
 * sehingga Dashboard/Statistik tidak "terkunci" di tanggal lama.
 */
fun currentDateFlow(checkIntervalMillis: Long = 60_000L): Flow<LocalDate> =
    flow {
        while (true) {
            emit(LocalDate.now())
            delay(checkIntervalMillis)
        }
    }.distinctUntilChanged()
