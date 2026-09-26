package com.flyinghumanoids.shimmer.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.flyinghumanoids.shimmer.data.local.entity.ItemEntity
import com.flyinghumanoids.shimmer.data.local.entity.ItemStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface ItemDao {
    @Query("SELECT * FROM items WHERE status = :status ORDER BY updatedAt DESC")
    fun observeByStatus(status: ItemStatus = ItemStatus.ACTIVE): Flow<List<ItemEntity>>

    @Query("SELECT * FROM items WHERE id = :id")
    suspend fun getById(id: String): ItemEntity?

    @Query("SELECT * FROM items WHERE categoryId = :categoryId AND status = :status ORDER BY name ASC")
    fun observeByCategory(categoryId: String, status: ItemStatus = ItemStatus.ACTIVE): Flow<List<ItemEntity>>

    @Query("SELECT * FROM items WHERE locationId = :locationId AND status = :status ORDER BY name ASC")
    fun observeByLocation(locationId: String, status: ItemStatus = ItemStatus.ACTIVE): Flow<List<ItemEntity>>

    // Simple substring match for MVP; replace with an FTS5 virtual table once the
    // Search screen is built (see Roadmap "Build Search flow").
    @Query(
        """
        SELECT * FROM items
        WHERE status = :status
        AND (name LIKE '%' || :query || '%' OR notes LIKE '%' || :query || '%' OR tags LIKE '%' || :query || '%')
        ORDER BY updatedAt DESC
        """
    )
    fun search(query: String, status: ItemStatus = ItemStatus.ACTIVE): Flow<List<ItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: ItemEntity)

    @Update
    suspend fun update(item: ItemEntity)

    @Query("UPDATE items SET status = :status, updatedAt = :updatedAt WHERE id = :id")
    suspend fun setStatus(id: String, status: ItemStatus, updatedAt: Long)
}
