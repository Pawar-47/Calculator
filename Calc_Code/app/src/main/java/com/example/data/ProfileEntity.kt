package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "profiles")
data class ProfileEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val dateOfBirthMillis: Long,
    val timeOfBirth: String = "",
    val relation: String = "Family", // Family, Friend, Colleague, Self
    val groupName: String = "General",
    val notes: String = "",
    val isFavorite: Boolean = false,
    val reminderEnabled: Boolean = true,
    val reminderHour: Int = 9,
    val reminderMinute: Int = 0,
    val reminderLeadDays: Int = 0,
)
