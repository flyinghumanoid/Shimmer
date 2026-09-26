package com.flyinghumanoids.shimmer.data.repository

import com.flyinghumanoids.shimmer.data.model.Category
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    fun observeAll(): Flow<List<Category>>
    suspend fun getById(id: String): Category?
    suspend fun upsert(category: Category)
}
