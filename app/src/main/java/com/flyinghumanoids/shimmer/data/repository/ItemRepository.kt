package com.flyinghumanoids.shimmer.data.repository

import com.flyinghumanoids.shimmer.data.model.Item
import com.flyinghumanoids.shimmer.data.model.ItemDraft
import com.flyinghumanoids.shimmer.data.model.ItemListing
import com.flyinghumanoids.shimmer.data.model.LastUsed
import kotlinx.coroutines.flow.Flow

interface ItemRepository {
    fun observeActive(): Flow<List<Item>>
    fun observeByCategory(categoryId: String): Flow<List<Item>>
    fun observeByLocation(locationId: String): Flow<List<Item>>
    fun observeActiveListings(): Flow<List<ItemListing>>
    fun observeListing(id: String): Flow<ItemListing?>
    suspend fun getListing(id: String): ItemListing?

    /** Category and room/shelf from the most recent save, used to prefill the next new item. */
    val lastUsed: LastUsed?

    /**
     * Creates or updates an item, reusing the category and location that match the typed names
     * (ignoring case) or creating them. Returns the item's id.
     */
    suspend fun saveItem(draft: ItemDraft): String

    suspend fun setArchived(id: String, archived: Boolean)

    /** Deletes the item and its photo files for good. */
    suspend fun deleteItem(id: String)
}
