package com.flyinghumanoids.shimmer.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "locations")
data class LocationEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val room: String,
    val storageUnit: String? = null,
    val detail: String? = null,
    val referencePhotoUri: String? = null,
    // Reserved for Phase 3 (AR/VR wayfinding) spatial anchors — unused in MVP.
    val anchorCoordinates: String? = null,
)
