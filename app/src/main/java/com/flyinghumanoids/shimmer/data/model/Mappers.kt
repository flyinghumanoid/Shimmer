package com.flyinghumanoids.shimmer.data.model

import com.flyinghumanoids.shimmer.data.local.ItemListingRow
import com.flyinghumanoids.shimmer.data.local.entity.CategoryEntity
import com.flyinghumanoids.shimmer.data.local.entity.ItemEntity
import com.flyinghumanoids.shimmer.data.local.entity.ItemStatus as EntityItemStatus
import com.flyinghumanoids.shimmer.data.local.entity.LocationEntity

fun CategoryEntity.toDomain() = Category(id = id, name = name, icon = icon, color = color)

fun Category.toEntity() = CategoryEntity(id = id, name = name, icon = icon, color = color)

fun LocationEntity.toDomain() = Location(
    id = id,
    room = room,
    storageUnit = storageUnit,
    detail = detail,
    referencePhotoUri = referencePhotoUri,
)

fun Location.toEntity() = LocationEntity(
    id = id,
    room = room,
    storageUnit = storageUnit,
    detail = detail,
    referencePhotoUri = referencePhotoUri,
)

fun ItemEntity.toDomain() = Item(
    id = id,
    name = name,
    photoUris = photoUris,
    categoryId = categoryId,
    locationId = locationId,
    quantity = quantity,
    notes = notes,
    tags = tags,
    status = if (status == EntityItemStatus.ACTIVE) ItemStatus.ACTIVE else ItemStatus.ARCHIVED,
    suggestedName = suggestedName,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun Item.toEntity() = ItemEntity(
    id = id,
    name = name,
    photoUris = photoUris,
    categoryId = categoryId,
    locationId = locationId,
    quantity = quantity,
    notes = notes,
    tags = tags,
    status = if (status == ItemStatus.ACTIVE) EntityItemStatus.ACTIVE else EntityItemStatus.ARCHIVED,
    suggestedName = suggestedName,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun ItemListingRow.toDomain() = ItemListing(
    item = item.toDomain(),
    categoryName = categoryName,
    location = location.toDomain(),
)
