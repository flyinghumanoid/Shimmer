package com.flyinghumanoids.shimmer.data.repository

import com.flyinghumanoids.shimmer.data.model.ItemListing

/**
 * Pure, in-memory search and filtering over the active catalog.
 *
 * A household catalog is hundreds of rows, not millions, so filtering in memory is simpler
 * and more forgiving than SQL LIKE: queries can be multi-word, and punctuation is ignored, so
 * "band aid", "band-aids" and "bandaids" all find "Band-Aids".
 * Swap for an FTS table in the DAO if the catalog ever outgrows this.
 */
object ItemSearch {

    fun normalize(text: String): String = text.lowercase().filter { it.isLetterOrDigit() }

    fun filter(
        listings: List<ItemListing>,
        query: String,
        categoryId: String? = null,
        room: String? = null,
    ): List<ItemListing> {
        val tokens = query.lowercase()
            .split(Regex("[\\s,]+"))
            .map { normalize(it) }
            .filter { it.isNotEmpty() }

        return listings.filter { listing ->
            (categoryId == null || listing.item.categoryId == categoryId) &&
                (room == null || listing.location.room.equals(room, ignoreCase = true)) &&
                matchesAll(listing, tokens)
        }
    }

    private fun matchesAll(listing: ItemListing, tokens: List<String>): Boolean {
        if (tokens.isEmpty()) return true
        val item = listing.item
        val fields = (
            listOfNotNull(
                item.name,
                listing.categoryName,
                listing.location.room,
                listing.location.storageUnit,
                listing.location.detail,
                item.notes,
            ) + item.tags
            ).map { normalize(it) }
        return tokens.all { token -> fields.any { it.contains(token) } }
    }
}
