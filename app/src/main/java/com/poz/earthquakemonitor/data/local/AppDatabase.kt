package com.poz.earthquakemonitor.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [SavedEarthquakeEntity::class, CachedEarthquakeEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun savedDao(): SavedEarthquakeDao
    abstract fun cachedDao(): CachedEarthquakeDao

    companion object {
        fun build(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "earthquakes.db").build()
    }
}
