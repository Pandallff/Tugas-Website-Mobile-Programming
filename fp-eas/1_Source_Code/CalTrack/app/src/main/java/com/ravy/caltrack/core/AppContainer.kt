package com.ravy.caltrack.core



import android.content.Context
import androidx.room.withTransaction
import com.ravy.caltrack.data.local.database.DatabaseProvider
import com.ravy.caltrack.data.repository.CalorieGoalRepository
import com.ravy.caltrack.data.repository.FoodRepository
import com.ravy.caltrack.data.repository.UserProfileRepository

class AppContainer(context: Context) {

    private val database =
        DatabaseProvider.getDatabase(context)

    val userProfileRepository =
        UserProfileRepository(database.userProfileDao())

    val calorieGoalRepository =
        CalorieGoalRepository(database)

    val foodRepository =
        FoodRepository(database.foodEntryDao())

    /** Menjalankan beberapa operasi database sebagai satu kesatuan (semua berhasil atau semua batal). */
    suspend fun <T> runInTransaction(block: suspend () -> T): T =
        database.withTransaction { block() }
}
