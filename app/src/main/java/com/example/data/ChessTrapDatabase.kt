package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CategoryEntity::class,
        OpeningEntity::class,
        TrapEntity::class,
        TrapProgressEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ChessTrapDatabase : RoomDatabase() {
    abstract fun chessTrapDao(): ChessTrapDao

    companion object {
        @Volatile
        private var INSTANCE: ChessTrapDatabase? = null

        fun getInstance(context: Context): ChessTrapDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ChessTrapDatabase::class.java,
                    "chesstrap_encyclopedia.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
