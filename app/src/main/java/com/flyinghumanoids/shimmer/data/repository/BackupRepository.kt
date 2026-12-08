package com.flyinghumanoids.shimmer.data.repository

import android.net.Uri

data class ExportSummary(val items: Int, val photos: Int)

data class ImportSummary(
    val added: Int,
    val updated: Int,
    val unchanged: Int,
    /** Items the backup couldn't place because their category or location was missing. */
    val skipped: Int,
)

/** Saves the whole catalog, photos included, to a .zip file and merges one back in. */
interface BackupRepository {
    suspend fun exportTo(uri: Uri): ExportSummary

    /** Merges a backup into the catalog without deleting anything. Throws if the file isn't a backup. */
    suspend fun importFrom(uri: Uri): ImportSummary
}
