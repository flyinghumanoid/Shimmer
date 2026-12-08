package com.flyinghumanoids.shimmer.data.backup

import com.flyinghumanoids.shimmer.data.local.entity.CategoryEntity
import com.flyinghumanoids.shimmer.data.local.entity.ItemEntity
import com.flyinghumanoids.shimmer.data.local.entity.LocationEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class BackupMergeTest {

    private val firstAid = CategoryEntity(id = "cat-backup", name = "First Aid")
    private val closet = LocationEntity(id = "loc-backup", room = "Hall Closet", storageUnit = "Top shelf")

    private fun item(id: String, updatedAt: Long, photos: List<String> = emptyList()) = ItemEntity(
        id = id,
        name = "Band-Aids",
        photoUris = photos,
        categoryId = firstAid.id,
        locationId = closet.id,
        createdAt = 0L,
        updatedAt = updatedAt,
    )

    private val empty = CatalogSnapshot(emptyList(), emptyList(), emptyList())

    private fun plan(existing: CatalogSnapshot, incoming: CatalogSnapshot) =
        BackupMerge.plan(existing, incoming) { name -> "/photos/$name" }

    @Test
    fun restoringIntoEmptyCatalogAddsEverything() {
        val result = plan(empty, CatalogSnapshot(listOf(firstAid), listOf(closet), listOf(item("1", 10))))

        assertEquals(listOf(firstAid), result.newCategories)
        assertEquals(listOf(closet), result.newLocations)
        assertEquals(listOf("1"), result.itemsToWrite.map { it.id })
        assertEquals(1, result.itemsAdded)
    }

    @Test
    fun categoryWithSameNameIsReusedNotDuplicated() {
        // A fresh install seeds "First Aid" with its own random id.
        val seeded = CategoryEntity(id = "cat-seeded", name = "first aid")
        val existing = CatalogSnapshot(listOf(seeded), emptyList(), emptyList())

        val result = plan(existing, CatalogSnapshot(listOf(firstAid), listOf(closet), listOf(item("1", 10))))

        assertEquals(emptyList<CategoryEntity>(), result.newCategories)
        assertEquals("cat-seeded", result.itemsToWrite.single().categoryId)
    }

    @Test
    fun locationMatchesByAllPartsIgnoringCase() {
        val sameSpot = LocationEntity(id = "loc-local", room = "hall closet", storageUnit = "TOP SHELF")
        val otherShelf = closet.copy(id = "loc-other", storageUnit = "Bottom shelf")
        val existing = CatalogSnapshot(emptyList(), listOf(sameSpot), emptyList())

        val result = plan(existing, CatalogSnapshot(listOf(firstAid), listOf(closet, otherShelf), listOf(item("1", 10))))

        assertEquals(listOf(otherShelf), result.newLocations)
        assertEquals("loc-local", result.itemsToWrite.single().locationId)
    }

    @Test
    fun newerCopyOfAnItemWins() {
        val existing = CatalogSnapshot(listOf(firstAid), listOf(closet), listOf(item("old", 5), item("new", 50)))
        val incoming = CatalogSnapshot(listOf(firstAid), listOf(closet), listOf(item("old", 10), item("new", 20)))

        val result = plan(existing, incoming)

        assertEquals(listOf("old"), result.itemsToWrite.map { it.id })
        assertEquals(1, result.itemsUpdated)
        assertEquals(1, result.itemsUnchanged)
    }

    @Test
    fun photoNamesBecomeLocalPaths() {
        val result = plan(empty, CatalogSnapshot(listOf(firstAid), listOf(closet), listOf(item("1", 10, listOf("a.jpg")))))

        assertEquals(listOf("/photos/a.jpg"), result.itemsToWrite.single().photoUris)
    }

    @Test
    fun itemWithMissingCategoryIsSkipped() {
        val orphan = item("1", 10).copy(categoryId = "cat-missing")

        val result = plan(empty, CatalogSnapshot(listOf(firstAid), listOf(closet), listOf(orphan)))

        assertEquals(emptyList<ItemEntity>(), result.itemsToWrite)
        assertEquals(1, result.itemsSkipped)
    }
}
