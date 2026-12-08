package com.flyinghumanoids.shimmer.data.backup

import com.flyinghumanoids.shimmer.data.local.entity.CategoryEntity
import com.flyinghumanoids.shimmer.data.local.entity.ItemEntity
import com.flyinghumanoids.shimmer.data.local.entity.ItemStatus
import com.flyinghumanoids.shimmer.data.local.entity.LocationEntity
import org.json.JSONArray
import org.json.JSONObject

/**
 * Reads and writes a backup's catalog.json. The format is versioned separately from the Room
 * schema so old backups stay importable after migrations: bump [FORMAT_VERSION] only when the
 * JSON shape changes, and keep reading older versions.
 */
object BackupJson {
    const val FORMAT_VERSION = 1

    fun encode(catalog: CatalogSnapshot, exportedAt: Long): String = JSONObject()
        .put("app", "Shimmer")
        .put("formatVersion", FORMAT_VERSION)
        .put("exportedAt", exportedAt)
        .put("categories", JSONArray(catalog.categories.map { it.toJson() }))
        .put("locations", JSONArray(catalog.locations.map { it.toJson() }))
        .put("items", JSONArray(catalog.items.map { it.toJson() }))
        .toString(2)

    /** Throws [IllegalArgumentException] if [json] isn't a Shimmer backup this version can read. */
    fun decode(json: String): CatalogSnapshot {
        val root = runCatching { JSONObject(json) }.getOrNull()
        require(root != null && root.optString("app") == "Shimmer") { "This isn't a Shimmer backup." }
        val version = root.optInt("formatVersion")
        require(version in 1..FORMAT_VERSION) {
            "This backup is from a newer version of Shimmer. Update the app, then import again."
        }
        return CatalogSnapshot(
            categories = root.getJSONArray("categories").objects().map { it.toCategory() },
            locations = root.getJSONArray("locations").objects().map { it.toLocation() },
            items = root.getJSONArray("items").objects().map { it.toItem() },
        )
    }

    private fun CategoryEntity.toJson() = JSONObject()
        .put("id", id)
        .put("name", name)
        .putOpt("icon", icon)
        .putOpt("color", color)

    private fun JSONObject.toCategory() = CategoryEntity(
        id = getString("id"),
        name = getString("name"),
        icon = stringOrNull("icon"),
        color = stringOrNull("color"),
    )

    // referencePhotoUri is a device path and its photo isn't exported, so it isn't backed up.
    private fun LocationEntity.toJson() = JSONObject()
        .put("id", id)
        .put("room", room)
        .putOpt("storageUnit", storageUnit)
        .putOpt("detail", detail)
        .putOpt("anchorCoordinates", anchorCoordinates)

    private fun JSONObject.toLocation() = LocationEntity(
        id = getString("id"),
        room = getString("room"),
        storageUnit = stringOrNull("storageUnit"),
        detail = stringOrNull("detail"),
        anchorCoordinates = stringOrNull("anchorCoordinates"),
    )

    /** Photo URIs are written as given; the exporter passes bare file names. */
    private fun ItemEntity.toJson() = JSONObject()
        .put("id", id)
        .put("name", name)
        .put("photos", JSONArray(photoUris))
        .put("categoryId", categoryId)
        .put("locationId", locationId)
        .put("quantity", quantity)
        .putOpt("notes", notes)
        .put("tags", JSONArray(tags))
        .put("status", status.name)
        .putOpt("suggestedName", suggestedName)
        .put("createdAt", createdAt)
        .put("updatedAt", updatedAt)

    private fun JSONObject.toItem() = ItemEntity(
        id = getString("id"),
        name = getString("name"),
        photoUris = getJSONArray("photos").strings(),
        categoryId = getString("categoryId"),
        locationId = getString("locationId"),
        quantity = optInt("quantity", 1),
        notes = stringOrNull("notes"),
        tags = optJSONArray("tags")?.strings().orEmpty(),
        status = ItemStatus.entries.firstOrNull { it.name == optString("status") } ?: ItemStatus.ACTIVE,
        suggestedName = stringOrNull("suggestedName"),
        createdAt = getLong("createdAt"),
        updatedAt = getLong("updatedAt"),
    )

    private fun JSONObject.stringOrNull(key: String): String? =
        if (has(key) && !isNull(key)) getString(key) else null

    private fun JSONArray.objects(): List<JSONObject> = List(length()) { getJSONObject(it) }

    private fun JSONArray.strings(): List<String> = List(length()) { getString(it) }
}
