package com.yourcompany.evotorb24.data.db.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.yourcompany.evotorb24.data.db.entities.ClientEntity

@Dao
interface ClientDao {
    @Query("SELECT * FROM clients ORDER BY name ASC")
    fun getAll(): LiveData<List<ClientEntity>>

    @Query("SELECT * FROM clients WHERE name LIKE '%' || :query || '%' OR phone LIKE '%' || :query || '%'")
    suspend fun search(query: String): List<ClientEntity>

    @Query("SELECT * FROM clients WHERE id = :id")
    suspend fun getById(id: Long): ClientEntity?

    @Query("SELECT * FROM clients WHERE b24ContactId = :b24Id")
    suspend fun getByB24Id(b24Id: String): ClientEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(client: ClientEntity): Long

    @Update
    suspend fun update(client: ClientEntity)

    @Query("SELECT * FROM clients WHERE isSynced = 0")
    suspend fun getUnsynced(): List<ClientEntity>
}
