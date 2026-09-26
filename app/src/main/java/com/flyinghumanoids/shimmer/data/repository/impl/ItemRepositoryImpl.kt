package com.flyinghumanoids.shimmer.data.repository.impl

import com.flyinghumanoids.shimmer.data.local.dao.ItemDao
import com.flyinghumanoids.shimmer.data.local.entity.ItemStatus as EntityItemStatus
import com.flyinghumanoids.shimmer.data.model.Item
import com.flyinghumanoids.shimmer.data.model.toDomain
import com.flyinghumanoids.shimmer.data.model.toEntity
import com.flyinghumanoids.shimmer.data.repository.ItemRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ItemRepositoryImpl @Inject constructor(
    private val itemDao: ItemDao,
) : ItemRepository {
    override fun observeActive(): Flow<List<Item>> =
        itemDao.observeByStatus().map { list -> list.map { it.toDomain() } }

    override fun observeByCategory(categoryId: String): Flow<List<Item>> =
        itemDao.observeByCategory(categoryId).map { list -> list.map { it.toDomain() } }

    override fun observeByLocation(locationId: String): Flow<List<Item>> =
        itemDao.observeByLocation(locationId).map { list -> list.map { it.toDomain() } }

    override fun search(query: String): Flow<List<Item>> =
        itemDao.search(query).map { list -> list.map { it.toDomain() } }

    override suspend fun getById(id: String): Item? = itemDao.getById(id)?.toDomain()

    override suspend fun addItem(item: Item) = itemDao.upsert(item.toEntity())

    override suspend fun updateItem(item: Item) = itemDao.update(item.toEntity())

    override suspend fun archiveItem(id: String) = itemDao.setStatus(
        id = id,
        status = EntityItemStatus.ARCHIVED,
        updatedAt = System.currentTimeMillis(),
    )
}
