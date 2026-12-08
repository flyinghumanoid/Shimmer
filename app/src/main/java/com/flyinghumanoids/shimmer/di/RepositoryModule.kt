package com.flyinghumanoids.shimmer.di

import com.flyinghumanoids.shimmer.data.backup.BackupRepositoryImpl
import com.flyinghumanoids.shimmer.data.repository.BackupRepository
import com.flyinghumanoids.shimmer.data.repository.CategoryRepository
import com.flyinghumanoids.shimmer.data.repository.ItemRepository
import com.flyinghumanoids.shimmer.data.repository.LocationRepository
import com.flyinghumanoids.shimmer.data.repository.impl.CategoryRepositoryImpl
import com.flyinghumanoids.shimmer.data.repository.impl.ItemRepositoryImpl
import com.flyinghumanoids.shimmer.data.repository.impl.LocationRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindItemRepository(impl: ItemRepositoryImpl): ItemRepository

    @Binds
    @Singleton
    abstract fun bindCategoryRepository(impl: CategoryRepositoryImpl): CategoryRepository

    @Binds
    @Singleton
    abstract fun bindLocationRepository(impl: LocationRepositoryImpl): LocationRepository

    @Binds
    @Singleton
    abstract fun bindBackupRepository(impl: BackupRepositoryImpl): BackupRepository
}
