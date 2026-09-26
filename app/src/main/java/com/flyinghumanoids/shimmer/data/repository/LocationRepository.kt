package com.flyinghumanoids.shimmer.data.repository

import com.flyinghumanoids.shimmer.data.model.Location
import kotlinx.coroutines.flow.Flow

interface LocationRepository {
    fun observeAll(): Flow<List<Location>>
    fun observeRooms(): Flow<List<String>>
    suspend fun getById(id: String): Location?
    suspend fun upsert(location: Location)
}
