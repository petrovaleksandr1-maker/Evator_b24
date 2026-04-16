package com.yourcompany.evotorb24.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.yourcompany.evotorb24.data.db.dao.*
import com.yourcompany.evotorb24.data.db.entities.*

@Database(
    entities = [
        AppointmentEntity::class,
        ClientEntity::class,
        ResourceEntity::class,
        ServiceEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appointmentDao(): AppointmentDao
    abstract fun clientDao(): ClientDao
    abstract fun resourceDao(): ResourceDao
    abstract fun serviceDao(): ServiceDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "evotor_b24.db"
                ).build().also { INSTANCE = it }
            }
    }
}
