package com.flyinghumanoids.shimmer.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.flyinghumanoids.shimmer.data.local.entity.LocationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LocationDao {
    @Query("SELECT * FROM locations ORDER BY room ASC, storageUnit ASC")
    fun observeAll(): Flow<List<LocationEntity>>

    @Query("SELECT * FROM locations WHERE id = :id")
    suspend fun getById(id: String): LocationEntity?

    @Query("SELECT DISTINCT room FROM locations ORDER BY room ASC")
    fun observeRooms(): Flow<List<String>>

    @Upsert
    suspend fun upsert(location: LocationEntity)
}
