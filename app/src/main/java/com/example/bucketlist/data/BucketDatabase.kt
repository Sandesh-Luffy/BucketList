package com.example.bucketlist.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(entities = [CategoryEntity::class, BucketItemEntity::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class BucketDatabase : RoomDatabase() {
    abstract fun dao(): BucketDao

    companion object {
        @Volatile
        private var INSTANCE: BucketDatabase? = null

        fun get(context: Context): BucketDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BucketDatabase::class.java,
                    "bucket_list.db"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
        }
    }
}
