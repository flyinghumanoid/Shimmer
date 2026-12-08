package com.flyinghumanoids.shimmer.data.model

/** An item with its category name and location resolved, as lists, search and detail show it. */
data class ItemListing(
    val item: Item,
    val categoryName: String,
    val location: Location,
)
