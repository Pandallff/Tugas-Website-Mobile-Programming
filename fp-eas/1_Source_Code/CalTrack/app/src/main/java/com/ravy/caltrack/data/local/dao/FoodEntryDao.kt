package com.ravy.caltrack.data.local.dao


import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import com.ravy.caltrack.data.local.entity.FoodEntryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodEntryDao {

    @Upsert
    suspend fun saveFood(food: FoodEntryEntity)

    @Delete
    suspend fun deleteFood(food: FoodEntryEntity)

    @Query("""
        SELECT * FROM food_entries
        WHERE id = :foodId
        LIMIT 1
    """)
    suspend fun getFoodById(foodId: Int): FoodEntryEntity?

    @Query("""
        SELECT * FROM food_entries
        WHERE profileId = :profileId
        AND consumedAt >= :startDate
        AND consumedAt < :endDate
        ORDER BY consumedAt DESC
    """)
    fun getFoodsByDate(
        profileId: Int,
        startDate: String,
        endDate: String
    ): Flow<List<FoodEntryEntity>>

    @Query("""
        SELECT * FROM food_entries
        WHERE profileId = :profileId
        AND foodName LIKE '%' || :keyword || '%'
        ORDER BY consumedAt DESC
    """)
    fun searchFoodHistory(
        profileId: Int,
        keyword: String
    ): Flow<List<FoodEntryEntity>>

}
