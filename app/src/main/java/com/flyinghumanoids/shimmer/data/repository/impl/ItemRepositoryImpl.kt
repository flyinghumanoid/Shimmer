package com.flyinghumanoids.shimmer.data.repository.impl

import com.flyinghumanoids.shimmer.data.local.dao.CategoryDao
import com.flyinghumanoids.shimmer.data.local.dao.ItemDao
import com.flyinghumanoids.shimmer.data.local.dao.LocationDao
import com.flyinghumanoids.shimmer.data.local.entity.CategoryEntity
import com.flyinghumanoids.shimmer.data.local.entity.ItemEntity
import com.flyinghumanoids.shimmer.data.local.entity.ItemStatus as EntityItemStatus
import com.flyinghumanoids.shimmer.data.local.entity.LocationEntity
import com.flyinghumanoids.shimmer.data.model.Item
import com.flyinghumanoids.shimmer.data.model.ItemDraft
import com.flyinghumanoids.shimmer.data.model.ItemListing
import com.flyinghumanoids.shimmer.data.model.LastUsed
import com.flyinghumanoids.shimmer.data.model.toDomain
import com.flyinghumanoids.shimmer.data.photo.PhotoStorage
import com.flyinghumanoids.shimmer.data.repository.ItemRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject

class ItemRepositoryImpl @Inject constructor(
    private val itemDao: ItemDao,
    private val categoryDao: CategoryDao,
    private val locationDao: LocationDao,
    private val photoStorage: PhotoStorage,
) : ItemRepository {
    override fun observeActive(): Flow<List<Item>> =
        itemDao.observeByStatus().map { list -> list.map { it.toDomain() } }

    override fun observeByCategory(categoryId: String): Flow<List<Item>> =
        itemDao.observeByCategory(categoryId).map { list -> list.map { it.toDomain() } }

    override fun observeByLocation(locationId: String): Flow<List<Item>> =
        itemDao.observeByLocation(locationId).map { list -> list.map { it.toDomain() } }

    override fun observeActiveListings(): Flow<List<ItemListing>> =
        itemDao.observeListings().map { list -> list.map { it.toDomain() } }

    override fun observeListing(id: String): Flow<ItemListing?> =
        itemDao.observeListing(id).map { it?.toDomain() }

    override suspend fun getListing(id: String): ItemListing? = itemDao.getListing(id)?.toDomain()

    @Volatile
    override var lastUsed: LastUsed? = null
        private set

    override suspend fun saveItem(draft: ItemDraft): String {
        val categoryName = draft.category.trim()
        val room = draft.room.trim()
        val storageUnit = draft.storageUnit.trim()
        val detail = draft.detail.trim()

        val category = categoryDao.findByName(categoryName)
            ?: CategoryEntity(name = categoryName).also { categoryDao.upsert(it) }
        val location = locationDao.find(room, storageUnit, detail)
            ?: LocationEntity(
                room = room,
                storageUnit = storageUnit.ifEmpty { null },
                detail = detail.ifEmpty { null },
            ).also { locationDao.upsert(it) }

        val now = System.currentTimeMillis()
        val existing = draft.id?.let { itemDao.getById(it) }
        val entity = ItemEntity(
            id = existing?.id ?: UUID.randomUUID().toString(),
            name = draft.name.trim(),
            photoUris = draft.photoUris,
            categoryId = category.id,
            locationId = location.id,
            quantity = draft.quantity.coerceAtLeast(0),
            notes = draft.notes.trim().ifEmpty { null },
            tags = parseTags(draft.tags),
            status = existing?.status ?: EntityItemStatus.ACTIVE,
            suggestedName = existing?.suggestedName,
            createdAt = existing?.createdAt ?: now,
            updatedAt = now,
        )
        itemDao.upsert(entity)
        lastUsed = LastUsed(category.name, location.room, location.storageUnit.orEmpty())
        return entity.id
    }

    override suspend fun setArchived(id: String, archived: Boolean) = itemDao.setStatus(
        id = id,
        status = if (archived) EntityItemStatus.ARCHIVED else EntityItemStatus.ACTIVE,
        updatedAt = System.currentTimeMillis(),
    )

    override suspend fun deleteItem(id: String) {
        val photos = itemDao.getById(id)?.photoUris.orEmpty()
        itemDao.deleteById(id)
        withContext(Dispatchers.IO) { photos.forEach(photoStorage::delete) }
    }

    private fun parseTags(raw: String): List<String> =
        raw.split(',').map { it.trim() }.filter { it.isNotEmpty() }.distinctBy { it.lowercase() }
}
