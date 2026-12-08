package com.flyinghumanoids.shimmer.data.repository.impl

import com.flyinghumanoids.shimmer.data.local.dao.CategoryDao
import com.flyinghumanoids.shimmer.data.local.entity.CategoryEntity
import com.flyinghumanoids.shimmer.data.model.Category
import com.flyinghumanoids.shimmer.data.model.toDomain
import com.flyinghumanoids.shimmer.data.model.toEntity
import com.flyinghumanoids.shimmer.data.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class CategoryRepositoryImpl @Inject constructor(
    private val categoryDao: CategoryDao,
) : CategoryRepository {
    override fun observeAll(): Flow<List<Category>> =
        categoryDao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun getById(id: String): Category? = categoryDao.getById(id)?.toDomain()

    override suspend fun upsert(category: Category) = categoryDao.upsert(category.toEntity())

    override suspend fun seedIfEmpty() {
        if (categoryDao.count() > 0) return
        categoryDao.insertAll(STARTER_CATEGORIES.map { CategoryEntity(name = it) })
    }

    private companion object {
        val STARTER_CATEGORIES = listOf(
            "First Aid",
            "Tools",
            "Cleaning Supplies",
            "Project Materials",
            "Kitchen",
            "Batteries & Electronics",
            "Office & School",
            "Seasonal",
        )
    }
}
