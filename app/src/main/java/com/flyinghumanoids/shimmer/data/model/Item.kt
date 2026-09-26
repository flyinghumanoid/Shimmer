package com.flyinghumanoids.shimmer.data.model

enum class ItemStatus { ACTIVE, ARCHIVED }

data class Item(
    val id: String,
    val name: String,
    val photoUris: List<String> = emptyList(),
    val categoryId: String,
    val locationId: String,
    val quantity: Int = 1,
    val notes: String? = null,
    val tags: List<String> = emptyList(),
    val status: ItemStatus = ItemStatus.ACTIVE,
    val suggestedName: String? = null,
    val createdAt: Long,
    val updatedAt: Long,
)
