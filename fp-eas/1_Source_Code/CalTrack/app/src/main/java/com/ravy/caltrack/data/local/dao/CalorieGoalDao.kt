package com.ravy.caltrack.data.local.dao



import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.ravy.caltrack.data.local.entity.CalorieGoalEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CalorieGoalDao {

    @Upsert
    suspend fun saveGoal(goal: CalorieGoalEntity)

    @Query("""
        SELECT * FROM calorie_goals
        WHERE isActive = 1
        ORDER BY createdAt DESC
        LIMIT 1
    """)
    fun getActiveGoal(): Flow<CalorieGoalEntity?>

    @Query("""
        UPDATE calorie_goals
        SET isActive = 0
        WHERE isActive = 1
    """)
    suspend fun deactivateAllGoals()

}
