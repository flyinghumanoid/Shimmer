package com.flyinghumanoids.shimmer.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import com.flyinghumanoids.shimmer.data.local.entity.LocationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LocationDao {
    @Query("SELECT * FROM locations ORDER BY room COLLATE NOCASE ASC, storageUnit COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<LocationEntity>>

    @Query("SELECT * FROM locations WHERE id = :id")
    suspend fun getById(id: String): LocationEntity?

    @Query("SELECT * FROM locations")
    suspend fun getAll(): List<LocationEntity>

    @Query("SELECT DISTINCT room FROM locations ORDER BY room COLLATE NOCASE ASC")
    fun observeRooms(): Flow<List<String>>

    // Optional parts are stored as NULL when empty, so compare them as empty strings.
    @Query(
        """
        SELECT * FROM locations
        WHERE room = :room COLLATE NOCASE
        AND IFNULL(storageUnit, '') = :storageUnit COLLATE NOCASE
        AND IFNULL(detail, '') = :detail COLLATE NOCASE
        LIMIT 1
        """
    )
    suspend fun find(room: String, storageUnit: String, detail: String): LocationEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(locations: List<LocationEntity>)

    @Upsert
    suspend fun upsert(location: LocationEntity)
}
