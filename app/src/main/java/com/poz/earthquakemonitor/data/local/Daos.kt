package com.poz.earthquakemonitor.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedEarthquakeDao {

    @Query("SELECT * FROM saved_earthquakes ORDER BY time_millis DESC")
    fun observeAll(): Flow<List<SavedEarthquakeEntity>>

    @Query(
        "SELECT * FROM saved_earthquakes " +
            "WHERE place LIKE '%' || :query || '%' OR note LIKE '%' || :query || '%' " +
            "ORDER BY time_millis DESC"
    )
    fun search(query: String): Flow<List<SavedEarthquakeEntity>>

    @Query("SELECT * FROM saved_earthquakes WHERE id = :id")
    fun observeById(id: String): Flow<SavedEarthquakeEntity?>

    @Query("SELECT * FROM saved_earthquakes WHERE id = :id")
    suspend fun getById(id: String): SavedEarthquakeEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(entity: SavedEarthquakeEntity): Long

    @Update
    suspend fun update(entity: SavedEarthquakeEntity)

    @Query("UPDATE saved_earthquakes SET note = :note WHERE id = :id")
    suspend fun updateNote(id: String, note: String)

    @Delete
    suspend fun delete(entity: SavedEarthquakeEntity)

    @Query("DELETE FROM saved_earthquakes WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface CachedEarthquakeDao {

    @Query("SELECT * FROM cached_earthquakes ORDER BY time_millis DESC")
    fun observeAll(): Flow<List<CachedEarthquakeEntity>>

    @Query("SELECT * FROM cached_earthquakes WHERE id = :id")
    suspend fun getById(id: String): CachedEarthquakeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<CachedEarthquakeEntity>)

    @Query("DELETE FROM cached_earthquakes")
    suspend fun clear()

    @Transaction
    suspend fun replaceAll(items: List<CachedEarthquakeEntity>) {
        clear()
        insertAll(items)
    }
}
