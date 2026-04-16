package com.yourcompany.evotorb24.data.db.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.yourcompany.evotorb24.data.db.entities.ResourceEntity

@Dao
interface ResourceDao {
    @Query("SELECT * FROM resources WHERE isActive = 1 ORDER BY name ASC")
    fun getActive(): LiveData<List<ResourceEntity>>

    @Query("SELECT * FROM resources WHERE isActive = 1 ORDER BY name ASC")
    suspend fun getActiveList(): List<ResourceEntity>

    @Query("SELECT * FROM resources WHERE id = :id")
    suspend fun getById(id: Long): ResourceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(resource: ResourceEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(resources: List<ResourceEntity>)

    @Update
    suspend fun update(resource: ResourceEntity)

    @Query("SELECT * FROM resources WHERE isSynced = 0")
    suspend fun getUnsynced(): List<ResourceEntity>
}
