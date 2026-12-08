package com.flyinghumanoids.shimmer.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.flyinghumanoids.shimmer.data.local.ItemListingRow
import com.flyinghumanoids.shimmer.data.local.entity.ItemEntity
import com.flyinghumanoids.shimmer.data.local.entity.ItemStatus
import kotlinx.coroutines.flow.Flow

// Column aliases must match ItemListingRow: the location is embedded with a "loc_" prefix.
private const val LISTING_SQL = """
    SELECT items.*, categories.name AS categoryName,
           locations.id AS loc_id, locations.room AS loc_room,
           locations.storageUnit AS loc_storageUnit, locations.detail AS loc_detail,
           locations.referencePhotoUri AS loc_referencePhotoUri,
           locations.anchorCoordinates AS loc_anchorCoordinates
    FROM items
    JOIN categories ON categories.id = items.categoryId
    JOIN locations ON locations.id = items.locationId
"""

@Dao
interface ItemDao {
    @Query("SELECT * FROM items WHERE status = :status ORDER BY updatedAt DESC")
    fun observeByStatus(status: ItemStatus = ItemStatus.ACTIVE): Flow<List<ItemEntity>>

    @Query("SELECT * FROM items")
    suspend fun getAll(): List<ItemEntity>

    @Query("SELECT * FROM items WHERE id = :id")
    suspend fun getById(id: String): ItemEntity?

    @Query("SELECT * FROM items WHERE categoryId = :categoryId AND status = :status ORDER BY name ASC")
    fun observeByCategory(categoryId: String, status: ItemStatus = ItemStatus.ACTIVE): Flow<List<ItemEntity>>

    @Query("SELECT * FROM items WHERE locationId = :locationId AND status = :status ORDER BY name ASC")
    fun observeByLocation(locationId: String, status: ItemStatus = ItemStatus.ACTIVE): Flow<List<ItemEntity>>

    @Query("$LISTING_SQL WHERE items.status = :status ORDER BY items.updatedAt DESC")
    fun observeListings(status: ItemStatus = ItemStatus.ACTIVE): Flow<List<ItemListingRow>>

    @Query("$LISTING_SQL WHERE items.id = :id")
    fun observeListing(id: String): Flow<ItemListingRow?>

    @Query("$LISTING_SQL WHERE items.id = :id")
    suspend fun getListing(id: String): ItemListingRow?

    @Upsert
    suspend fun upsert(item: ItemEntity)

    @Upsert
    suspend fun upsertAll(items: List<ItemEntity>)

    @Query("UPDATE items SET status = :status, updatedAt = :updatedAt WHERE id = :id")
    suspend fun setStatus(id: String, status: ItemStatus, updatedAt: Long)

    @Query("DELETE FROM items WHERE id = :id")
    suspend fun deleteById(id: String)
}
