package com.ravy.caltrack.data.local.entity




import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "calorie_goals",
    foreignKeys = [
        ForeignKey(
            entity = UserProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["profileId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("profileId")]
)
data class CalorieGoalEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val profileId: Int,
    val goalType: String,
    val targetChangeKg: Double = 1.0,
    val durationWeeks: Int,

    val bmr: Double,
    val tdee: Double,
    val dailyCalorieTarget: Double,

    val createdAt: String,
    val isActive: Boolean
)
