# CalTrack

Aplikasi Android untuk menghitung kebutuhan kalori harian dan mencatat asupan makanan.
Final Project (EAS) mata kuliah Pemrograman Perangkat Bergerak.

## Fitur
- **Onboarding 3 langkah**: profil, tingkat aktivitas, dan target berat badan. Target kalori dihitung dengan rumus Mifflin-St Jeor (BMR), dikalikan faktor aktivitas (TDEE), lalu disesuaikan dengan target (7700 kkal per kg).
- **Dashboard**: kalori hari ini, target, sisa/kelebihan kalori, dan ringkasan per waktu makan.
- **Tambah Makanan**: nama, kalori per porsi, jumlah porsi, kategori (Breakfast/Lunch/Dinner/Snacks), dan waktu konsumsi.
- **Food Diary**: riwayat per tanggal dengan navigasi hari, serta edit dan hapus makanan (dengan konfirmasi).
- **Statistik 7 hari**: total, rata-rata per hari tercatat, dan grafik batang harian.
- **Profil & Pengaturan**: ubah data diri dan target. Target kalori dihitung ulang otomatis.

## Teknologi
Kotlin · Jetpack Compose (Material 3) · Room (SQLite) + KSP · ViewModel + StateFlow · Coroutines/Flow
minSdk 24 (dengan core library desugaring untuk `java.time`), targetSdk 37.

## Struktur
```
app/src/main/java/com/ravy/caltrack/
  core/          AppContainer (dependency container), InputUtils
  data/local/    entity, dao, database (Room)
  data/repository/  validasi dan akses data
  domain/        model + CalorieCalculator
  presentation/  dashboard, diary, food, onboarding, profile, statistics (Screen + ViewModel)
  ui/theme/      warna, tipografi, tema
```

## Menjalankan
1. Buka folder ini di Android Studio, lalu tunggu Gradle sync selesai.
2. Jalankan konfigurasi `app` ke emulator atau HP (Android 7.0+).

Lewat terminal:
```
./gradlew testDebugUnitTest   # 10 unit test
./gradlew assembleDebug       # APK di app/build/outputs/apk/debug/
```
