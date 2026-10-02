package com.flyinghumanoids.shimmer.data.repository

import com.flyinghumanoids.shimmer.data.model.Item
import kotlinx.coroutines.flow.Flow

interface ItemRepository {
    fun observeActive(): Flow<List<Item>>
    fun observeByCategory(categoryId: String): Flow<List<Item>>
    fun observeByLocation(locationId: String): Flow<List<Item>>
    fun search(query: String): Flow<List<Item>>
    suspend fun getById(id: String): Item?
    suspend fun addItem(item: Item)
    suspend fun updateItem(item: Item)
    suspend fun archiveItem(id: String)
}
