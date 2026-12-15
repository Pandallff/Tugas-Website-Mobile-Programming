package com.ravy.caltrack.data.repository




import com.ravy.caltrack.data.local.dao.UserProfileDao
import com.ravy.caltrack.data.local.entity.UserProfileEntity

class UserProfileRepository(
    private val dao: UserProfileDao
) {
    fun getProfile() = dao.getProfile()

    suspend fun getProfileOnce() = dao.getProfileOnce()

    suspend fun saveProfile(profile: UserProfileEntity) {
        require(profile.name.isNotBlank()) {
            "Nama tidak boleh kosong"
        }
        require(profile.age >= 18) {
            "CalTrack hanya memberikan rekomendasi kalori untuk usia 18 tahun ke atas"
        }
        require(profile.heightCm > 0 && profile.weightKg > 0) {
            "Tinggi dan berat badan harus lebih dari 0"
        }

        dao.saveProfile(profile)
    }
}
