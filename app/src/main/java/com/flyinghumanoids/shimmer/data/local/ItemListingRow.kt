package com.flyinghumanoids.shimmer.data.local

import androidx.room.Embedded
import com.flyinghumanoids.shimmer.data.local.entity.ItemEntity
import com.flyinghumanoids.shimmer.data.local.entity.LocationEntity

/** An item joined with its category name and location, for lists, search and detail. */
data class ItemListingRow(
    @Embedded val item: ItemEntity,
    val categoryName: String,
    @Embedded(prefix = "loc_") val location: LocationEntity,
)
