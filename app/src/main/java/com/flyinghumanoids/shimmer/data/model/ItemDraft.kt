package com.flyinghumanoids.shimmer.data.model

/**
 * Everything the editor collects, as typed. Category and location are names rather than ids:
 * the repository reuses a matching row or creates one on save, so new places never need a
 * separate step.
 */
data class ItemDraft(
    /** Null for a new item. */
    val id: String?,
    val name: String,
    val photoUris: List<String>,
    val category: String,
    val room: String,
    val storageUnit: String,
    val detail: String,
    val quantity: Int,
    val notes: String,
    val tags: String,
)

/** Remembered between adds so putting several things away in one spot takes fewer taps. */
data class LastUsed(
    val category: String,
    val room: String,
    val storageUnit: String,
)
