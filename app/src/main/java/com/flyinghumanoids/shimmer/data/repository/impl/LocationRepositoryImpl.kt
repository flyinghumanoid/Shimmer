package com.flyinghumanoids.shimmer.data.repository.impl

import com.flyinghumanoids.shimmer.data.local.dao.LocationDao
import com.flyinghumanoids.shimmer.data.model.Location
import com.flyinghumanoids.shimmer.data.model.toDomain
import com.flyinghumanoids.shimmer.data.model.toEntity
import com.flyinghumanoids.shimmer.data.repository.LocationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class LocationRepositoryImpl @Inject constructor(
    private val locationDao: LocationDao,
) : LocationRepository {
    override fun observeAll(): Flow<List<Location>> =
        locationDao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeRooms(): Flow<List<String>> = locationDao.observeRooms()

    override suspend fun getById(id: String): Location? = locationDao.getById(id)?.toDomain()

    override suspend fun upsert(location: Location) = locationDao.upsert(location.toEntity())
}
