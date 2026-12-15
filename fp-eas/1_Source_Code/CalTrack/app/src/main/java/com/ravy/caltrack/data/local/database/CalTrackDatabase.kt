package com.ravy.caltrack.data.local.database



import androidx.room.Database
import androidx.room.RoomDatabase
import com.ravy.caltrack.data.local.dao.CalorieGoalDao
import com.ravy.caltrack.data.local.dao.FoodEntryDao
import com.ravy.caltrack.data.local.dao.UserProfileDao
import com.ravy.caltrack.data.local.entity.CalorieGoalEntity
import com.ravy.caltrack.data.local.entity.FoodEntryEntity
import com.ravy.caltrack.data.local.entity.UserProfileEntity

@Database(
    entities = [
        UserProfileEntity::class,
        CalorieGoalEntity::class,
        FoodEntryEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class CalTrackDatabase : RoomDatabase() {

    abstract fun userProfileDao(): UserProfileDao

    abstract fun calorieGoalDao(): CalorieGoalDao

    abstract fun foodEntryDao(): FoodEntryDao

}
