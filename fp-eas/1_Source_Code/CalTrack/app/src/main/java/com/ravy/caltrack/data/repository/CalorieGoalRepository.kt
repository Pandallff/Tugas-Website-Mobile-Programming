package com.ravy.caltrack.data.repository



import androidx.room.withTransaction
import com.ravy.caltrack.data.local.database.CalTrackDatabase
import com.ravy.caltrack.data.local.entity.CalorieGoalEntity

class CalorieGoalRepository(
    private val database: CalTrackDatabase
) {
    private val dao = database.calorieGoalDao()

    fun getActiveGoal() = dao.getActiveGoal()

    suspend fun saveGoal(goal: CalorieGoalEntity) {
        require(goal.durationWeeks > 0)
        require(goal.dailyCalorieTarget > 0)
        require(goal.bmr > 0 && goal.tdee > 0)

        database.withTransaction {
            if (goal.isActive) {
                dao.deactivateAllGoals()
            }
            dao.saveGoal(goal)
        }
    }
}
