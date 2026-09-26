package com.flyinghumanoids.shimmer.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

enum class ItemStatus {
    ACTIVE,
    ARCHIVED,
}

@Entity(
    tableName = "items",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
        ),
        ForeignKey(
            entity = LocationEntity::class,
            parentColumns = ["id"],
            childColumns = ["locationId"],
        ),
    ],
    indices = [Index("categoryId"), Index("locationId")],
)
data class ItemEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val photoUris: List<String> = emptyList(),
    val categoryId: String,
    val locationId: String,
    val quantity: Int = 1,
    val notes: String? = null,
    val tags: List<String> = emptyList(),
    val status: ItemStatus = ItemStatus.ACTIVE,
    // Phase 2: what AI suggested, if different from the confirmed name.
    val suggestedName: String? = null,
    val createdAt: Long,
    val updatedAt: Long,
)
