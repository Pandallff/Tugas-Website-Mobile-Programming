package com.ravy.caltrack.data.repository



import com.ravy.caltrack.core.isValidDateTime
import com.ravy.caltrack.data.local.dao.FoodEntryDao
import com.ravy.caltrack.data.local.entity.FoodEntryEntity

class FoodRepository(
    private val dao: FoodEntryDao
) {
    suspend fun saveFood(food: FoodEntryEntity) {
        require(food.foodName.isNotBlank()) {
            "Nama makanan tidak boleh kosong"
        }
        require(food.caloriesPerServing > 0) {
            "Kalori harus lebih dari 0"
        }
        require(food.quantity > 0) {
            "Jumlah porsi harus lebih dari 0"
        }
        require(isValidDateTime(food.consumedAt)) {
            "Format tanggal dan waktu tidak valid (contoh: 2026-12-14T08:30)"
        }

        val expectedCalories =
            food.caloriesPerServing * food.quantity

        dao.saveFood(
            food.copy(totalCalories = expectedCalories)
        )
    }

    suspend fun deleteFood(food: FoodEntryEntity) {
        dao.deleteFood(food)
    }

    suspend fun getFoodById(id: Int) =
        dao.getFoodById(id)

    fun getFoodsByDate(
        profileId: Int,
        startDate: String,
        endDate: String
    ) = dao.getFoodsByDate(profileId, startDate, endDate)

    fun searchFoodHistory(
        profileId: Int,
        keyword: String
    ) = dao.searchFoodHistory(profileId, keyword)
}
