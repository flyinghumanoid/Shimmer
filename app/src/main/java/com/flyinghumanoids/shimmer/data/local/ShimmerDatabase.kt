package com.flyinghumanoids.shimmer.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.flyinghumanoids.shimmer.data.local.dao.CategoryDao
import com.flyinghumanoids.shimmer.data.local.dao.ItemDao
import com.flyinghumanoids.shimmer.data.local.dao.LocationDao
import com.flyinghumanoids.shimmer.data.local.entity.CategoryEntity
import com.flyinghumanoids.shimmer.data.local.entity.ItemEntity
import com.flyinghumanoids.shimmer.data.local.entity.LocationEntity

@Database(
    entities = [ItemEntity::class, CategoryEntity::class, LocationEntity::class],
    version = 1,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class ShimmerDatabase : RoomDatabase() {
    abstract fun itemDao(): ItemDao
    abstract fun categoryDao(): CategoryDao
    abstract fun locationDao(): LocationDao

    companion object {
        const val DATABASE_NAME = "shimmer.db"
    }
}
