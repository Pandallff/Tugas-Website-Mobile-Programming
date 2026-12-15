package com.ravy.caltrack.data.local.entity




import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "food_entries",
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
data class FoodEntryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val profileId: Int,
    val foodName: String,
    val caloriesPerServing: Double,
    val quantity: Double,
    val totalCalories: Double,
    val mealType: String,

    val consumedAt: String,
    val createdAt: String,
    val updatedAt: String
)
