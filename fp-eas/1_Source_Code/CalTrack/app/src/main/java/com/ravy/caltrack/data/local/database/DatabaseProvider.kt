package com.ravy.caltrack.data.local.database




import android.content.Context
import androidx.room.Room

object DatabaseProvider {

    @Volatile
    private var INSTANCE: CalTrackDatabase? = null

    fun getDatabase(context: Context): CalTrackDatabase {
        return INSTANCE ?: synchronized(this) {
            val instance = Room.databaseBuilder(
                context.applicationContext,
                CalTrackDatabase::class.java,
                "caltrack_database"
            ).build()

            INSTANCE = instance
            instance
        }
    }
}
