package com.flyinghumanoids.shimmer.data.backup

import com.flyinghumanoids.shimmer.data.local.entity.CategoryEntity
import com.flyinghumanoids.shimmer.data.local.entity.ItemEntity
import com.flyinghumanoids.shimmer.data.local.entity.LocationEntity

/** The whole catalog as one snapshot: what a backup holds, or what is on the device. */
data class CatalogSnapshot(
    val categories: List<CategoryEntity>,
    val locations: List<LocationEntity>,
    val items: List<ItemEntity>,
)

/** The writes that merge a backup into the device's catalog, and what they amount to. */
data class MergePlan(
    val newCategories: List<CategoryEntity>,
    val newLocations: List<LocationEntity>,
    val itemsToWrite: List<ItemEntity>,
    val itemsAdded: Int,
    val itemsUpdated: Int,
    val itemsUnchanged: Int,
    /** Items whose category or location is missing from the backup, so they can't be stored. */
    val itemsSkipped: Int,
)

/**
 * Decides how a backup merges into the device's catalog. Pure, so the rules are unit-tested.
 *
 * Importing never deletes anything. Categories and locations are matched by id, then by name
 * (ignoring case), so restoring onto a fresh install doesn't duplicate the starter categories.
 * An item that exists on both sides keeps whichever copy was edited most recently.
 */
object BackupMerge {

    fun plan(
        existing: CatalogSnapshot,
        incoming: CatalogSnapshot,
        /** Turns a photo's file name in the backup into its path on this device. */
        photoPath: (String) -> String,
    ): MergePlan {
        val newCategories = mutableListOf<CategoryEntity>()
        val categoryIds = resolve(
            existing = existing.categories,
            incoming = incoming.categories,
            id = { it.id },
            key = { it.name.trim().lowercase() },
            onNew = { newCategories += it },
        )

        val newLocations = mutableListOf<LocationEntity>()
        val locationIds = resolve(
            existing = existing.locations,
            incoming = incoming.locations,
            id = { it.id },
            key = { listOf(it.room, it.storageUnit.orEmpty(), it.detail.orEmpty()).joinToString("\u0000") { part -> part.trim().lowercase() } },
            onNew = { newLocations += it },
        )

        val existingItems = existing.items.associateBy { it.id }
        val itemsToWrite = mutableListOf<ItemEntity>()
        var added = 0
        var updated = 0
        var unchanged = 0
        var skipped = 0
        for (item in incoming.items) {
            val categoryId = categoryIds[item.categoryId]
            val locationId = locationIds[item.locationId]
            if (categoryId == null || locationId == null) {
                skipped++
                continue
            }
            val local = existingItems[item.id]
            if (local != null && local.updatedAt >= item.updatedAt) {
                unchanged++
                continue
            }
            itemsToWrite += item.copy(
                categoryId = categoryId,
                locationId = locationId,
                photoUris = item.photoUris.map(photoPath),
            )
            if (local == null) added++ else updated++
        }

        return MergePlan(newCategories, newLocations, itemsToWrite, added, updated, unchanged, skipped)
    }

    /** Maps each incoming id to the local id it should use, collecting rows that need inserting. */
    private fun <T> resolve(
        existing: List<T>,
        incoming: List<T>,
        id: (T) -> String,
        key: (T) -> String,
        onNew: (T) -> Unit,
    ): Map<String, String> {
        val existingIds = existing.map(id).toSet()
        val idsByKey = existing.associate { key(it) to id(it) }.toMutableMap()
        val localIds = HashMap<String, String>()
        for (row in incoming) {
            val rowId = id(row)
            val match = if (rowId in existingIds) rowId else idsByKey[key(row)]
            if (match != null) {
                localIds[rowId] = match
            } else {
                onNew(row)
                idsByKey[key(row)] = rowId
                localIds[rowId] = rowId
            }
        }
        return localIds
    }
}
