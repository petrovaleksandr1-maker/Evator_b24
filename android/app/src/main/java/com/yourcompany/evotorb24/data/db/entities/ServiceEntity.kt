package com.yourcompany.evotorb24.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "services")
data class ServiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val durationMinutes: Int,
    val price: Double,
    val b24ProductId: String = "",
    val isActive: Boolean = true,
    val isSynced: Boolean = false
)
