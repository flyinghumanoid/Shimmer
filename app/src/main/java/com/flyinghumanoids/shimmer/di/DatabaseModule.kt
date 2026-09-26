package com.flyinghumanoids.shimmer.di

import android.content.Context
import androidx.room.Room
import com.flyinghumanoids.shimmer.data.local.ShimmerDatabase
import com.flyinghumanoids.shimmer.data.local.dao.CategoryDao
import com.flyinghumanoids.shimmer.data.local.dao.ItemDao
import com.flyinghumanoids.shimmer.data.local.dao.LocationDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): ShimmerDatabase =
        Room.databaseBuilder(context, ShimmerDatabase::class.java, ShimmerDatabase.DATABASE_NAME)
            .build()

    @Provides
    fun provideItemDao(database: ShimmerDatabase): ItemDao = database.itemDao()

    @Provides
    fun provideCategoryDao(database: ShimmerDatabase): CategoryDao = database.categoryDao()

    @Provides
    fun provideLocationDao(database: ShimmerDatabase): LocationDao = database.locationDao()
}
