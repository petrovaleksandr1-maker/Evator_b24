package com.yourcompany.evotorb24.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "resources")
data class ResourceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: String, // "master" или "cabinet"
    val b24UserId: String = "",
    val isActive: Boolean = true,
    val workStart: String = "09:00", // HH:mm
    val workEnd: String = "18:00",   // HH:mm
    val isSynced: Boolean = false
)
