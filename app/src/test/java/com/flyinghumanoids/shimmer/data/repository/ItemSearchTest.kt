package com.flyinghumanoids.shimmer.data.repository

import com.flyinghumanoids.shimmer.data.model.Item
import com.flyinghumanoids.shimmer.data.model.ItemListing
import com.flyinghumanoids.shimmer.data.model.Location
import org.junit.Assert.assertEquals
import org.junit.Test

class ItemSearchTest {

    private fun listing(
        id: String,
        name: String,
        category: String = "Misc",
        room: String = "Kitchen",
        unit: String? = null,
        tags: List<String> = emptyList(),
        notes: String? = null,
    ) = ItemListing(
        item = Item(
            id = id,
            name = name,
            categoryId = "cat-$category",
            locationId = "loc-$room-$unit",
            notes = notes,
            tags = tags,
            createdAt = 0L,
            updatedAt = 0L,
        ),
        categoryName = category,
        location = Location(id = "loc-$room-$unit", room = room, storageUnit = unit),
    )

    private val listings = listOf(
        listing("1", "Band-Aids", category = "First Aid", room = "Hall Closet", unit = "Top shelf"),
        listing("2", "Drill bit set", category = "Tools", room = "Garage", unit = "Red toolbox"),
        listing("3", "Bleach", category = "Cleaning Supplies", room = "Laundry", tags = listOf("disinfect", "whites")),
    )

    private fun ids(result: List<ItemListing>) = result.map { it.item.id }

    @Test
    fun emptyQueryReturnsEverything() {
        assertEquals(listOf("1", "2", "3"), ids(ItemSearch.filter(listings, "")))
    }

    @Test
    fun punctuationAndSpacingAreIgnored() {
        assertEquals(listOf("1"), ids(ItemSearch.filter(listings, "band aid")))
        assertEquals(listOf("1"), ids(ItemSearch.filter(listings, "bandaids")))
        assertEquals(listOf("1"), ids(ItemSearch.filter(listings, "BAND-AIDS")))
    }

    @Test
    fun matchesLocationCategoryAndTags() {
        assertEquals(listOf("2"), ids(ItemSearch.filter(listings, "garage")))
        assertEquals(listOf("3"), ids(ItemSearch.filter(listings, "cleaning")))
        assertEquals(listOf("3"), ids(ItemSearch.filter(listings, "whites")))
    }

    @Test
    fun allWordsMustMatch() {
        assertEquals(listOf("2"), ids(ItemSearch.filter(listings, "drill toolbox")))
        assertEquals(emptyList<String>(), ids(ItemSearch.filter(listings, "drill closet")))
    }

    @Test
    fun categoryAndRoomFiltersCombineWithQuery() {
        assertEquals(listOf("2"), ids(ItemSearch.filter(listings, "", categoryId = "cat-Tools")))
        assertEquals(listOf("3"), ids(ItemSearch.filter(listings, "", room = "laundry")))
        assertEquals(emptyList<String>(), ids(ItemSearch.filter(listings, "bleach", room = "Garage")))
    }
}
