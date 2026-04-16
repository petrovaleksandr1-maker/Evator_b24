package com.yourcompany.evotorb24.data.db.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.yourcompany.evotorb24.data.db.entities.AppointmentEntity

@Dao
interface AppointmentDao {
    @Query("""
        SELECT * FROM appointments 
        WHERE startTime >= :dayStart AND startTime < :dayEnd 
        ORDER BY startTime ASC
    """)
    fun getByDay(dayStart: Long, dayEnd: Long): LiveData<List<AppointmentEntity>>

    @Query("""
        SELECT * FROM appointments 
        WHERE resourceId = :resourceId AND startTime >= :dayStart AND startTime < :dayEnd
        ORDER BY startTime ASC
    """)
    suspend fun getByResourceAndDay(resourceId: Long, dayStart: Long, dayEnd: Long): List<AppointmentEntity>

    @Query("SELECT * FROM appointments WHERE id = :id")
    suspend fun getById(id: Long): AppointmentEntity?

    @Query("SELECT * FROM appointments WHERE clientId = :clientId ORDER BY startTime DESC")
    fun getByClient(clientId: Long): LiveData<List<AppointmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(appointment: AppointmentEntity): Long

    @Update
    suspend fun update(appointment: AppointmentEntity)

    @Query("UPDATE appointments SET paymentStatus = :status, evotorReceiptId = :receiptId, isSynced = 0 WHERE id = :id")
    suspend fun updatePayment(id: Long, status: String, receiptId: String)

    @Query("SELECT * FROM appointments WHERE isSynced = 0")
    suspend fun getUnsynced(): List<AppointmentEntity>

    @Query("SELECT * FROM appointments WHERE b24DealId = :dealId LIMIT 1")
    suspend fun getByB24DealId(dealId: String): AppointmentEntity?

    @Query("""
        SELECT COUNT(*) FROM appointments 
        WHERE resourceId = :resourceId 
        AND startTime < :endTime AND endTime > :startTime
        AND status != 'cancelled'
        AND id != :excludeId
    """)
    suspend fun countOverlapping(resourceId: Long, startTime: Long, endTime: Long, excludeId: Long = -1): Int
}
