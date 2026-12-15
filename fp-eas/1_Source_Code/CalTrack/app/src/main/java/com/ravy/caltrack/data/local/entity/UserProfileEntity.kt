package com.ravy.caltrack.data.local.entity



import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val name: String,
    val age: Int,
    val sexParameter: String,
    val heightCm: Double,
    val weightKg: Double,
    val activityLevel: String,

    val createdAt: String,
    val updatedAt: String
)

