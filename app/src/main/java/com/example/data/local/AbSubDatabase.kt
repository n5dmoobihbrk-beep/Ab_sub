package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [CartItemEntity::class, OrderEntity::class, FavoriteEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AbSubDatabase : RoomDatabase() {
    abstract fun abSubDao(): AbSubDao

    companion object {
        @Volatile
        private var INSTANCE: AbSubDatabase? = null

        fun getInstance(context: Context): AbSubDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AbSubDatabase::class.java,
                    "absub_store.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
