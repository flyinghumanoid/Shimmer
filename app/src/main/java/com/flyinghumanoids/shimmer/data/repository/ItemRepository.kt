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

    // Phase 2 seam (see Architecture.md): AI-assisted identification plugs in here
    // without the UI/ViewModel layer needing to know the suggestion's source.
    // suspend fun suggestLabel(photoUri: String): LabelSuggestion
}
