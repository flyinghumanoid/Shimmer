package com.flyinghumanoids.shimmer.data.model

data class Location(
    val id: String,
    val room: String,
    val storageUnit: String? = null,
    val detail: String? = null,
    val referencePhotoUri: String? = null,
) {
    /** Human-readable form, e.g. "Garage → Red toolbox → left bin". */
    val displayName: String
        get() = listOfNotNull(room, storageUnit, detail).joinToString(" → ")
}
