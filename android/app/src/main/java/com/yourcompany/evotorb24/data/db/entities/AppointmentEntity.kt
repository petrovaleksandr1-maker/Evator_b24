package com.yourcompany.evotorb24.data.db.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "appointments",
    foreignKeys = [
        ForeignKey(entity = ClientEntity::class, parentColumns = ["id"], childColumns = ["clientId"]),
        ForeignKey(entity = ResourceEntity::class, parentColumns = ["id"], childColumns = ["resourceId"]),
        ForeignKey(entity = ServiceEntity::class, parentColumns = ["id"], childColumns = ["serviceId"])
    ],
    indices = [Index("clientId"), Index("resourceId"), Index("serviceId")]
)
data class AppointmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val clientId: Long,
    val resourceId: Long,
    val serviceId: Long,
    val startTime: Long,   // Unix timestamp ms
    val endTime: Long,     // Unix timestamp ms
    val status: String = "pending",   // pending / done / cancelled
    val paymentStatus: String = "unpaid", // unpaid / paid / refunded
    val totalAmount: Double,
    val b24DealId: String = "",
    val evotorReceiptId: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val isSynced: Boolean = false
)
