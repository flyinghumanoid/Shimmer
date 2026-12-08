package com.flyinghumanoids.shimmer.data.backup

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import com.flyinghumanoids.shimmer.data.local.ShimmerDatabase
import com.flyinghumanoids.shimmer.data.local.dao.CategoryDao
import com.flyinghumanoids.shimmer.data.local.dao.ItemDao
import com.flyinghumanoids.shimmer.data.local.dao.LocationDao
import com.flyinghumanoids.shimmer.data.photo.PhotoStorage
import com.flyinghumanoids.shimmer.data.repository.BackupRepository
import com.flyinghumanoids.shimmer.data.repository.ExportSummary
import com.flyinghumanoids.shimmer.data.repository.ImportSummary
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.util.zip.Deflater
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import javax.inject.Inject

// Backup layout: catalog.json first, then every item photo under photos/.
private const val CATALOG_ENTRY = "catalog.json"
private const val PHOTOS_DIR = "photos/"

class BackupRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val database: ShimmerDatabase,
    private val categoryDao: CategoryDao,
    private val locationDao: LocationDao,
    private val itemDao: ItemDao,
    private val photoStorage: PhotoStorage,
) : BackupRepository {

    override suspend fun exportTo(uri: Uri): ExportSummary = withContext(Dispatchers.IO) {
        val catalog = database.withTransaction { readCatalog() }
        val photos = catalog.items.flatMap { it.photoUris }.map(::File).filter { it.isFile }.distinctBy { it.name }
        // In the backup, photos are referenced by file name rather than by this device's paths.
        val portable = catalog.copy(
            items = catalog.items.map { item -> item.copy(photoUris = item.photoUris.map { File(it).name }) },
        )

        val output = context.contentResolver.openOutputStream(uri)
            ?: throw IOException("Couldn't open the backup file for writing.")
        ZipOutputStream(output.buffered()).use { zip ->
            // Photos are already-compressed JPEGs; recompressing them is slow for no gain.
            zip.setLevel(Deflater.BEST_SPEED)
            zip.putNextEntry(ZipEntry(CATALOG_ENTRY))
            zip.write(BackupJson.encode(portable, exportedAt = System.currentTimeMillis()).toByteArray())
            zip.closeEntry()
            for (photo in photos) {
                zip.putNextEntry(ZipEntry(PHOTOS_DIR + photo.name))
                photo.inputStream().use { it.copyTo(zip) }
                zip.closeEntry()
            }
        }
        ExportSummary(items = catalog.items.size, photos = photos.size)
    }

    override suspend fun importFrom(uri: Uri): ImportSummary = withContext(Dispatchers.IO) {
        val input = context.contentResolver.openInputStream(uri)
            ?: throw IOException("Couldn't open the backup file.")
        var incoming: CatalogSnapshot? = null
        ZipInputStream(input.buffered()).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                when {
                    entry.isDirectory -> Unit
                    entry.name == CATALOG_ENTRY -> incoming = BackupJson.decode(zip.readBytes().decodeToString())
                    // Checking the catalog first means a random zip never drops files into photo storage.
                    incoming == null -> throw IllegalArgumentException("This isn't a Shimmer backup.")
                    entry.name.startsWith(PHOTOS_DIR) -> restorePhoto(entry.name.removePrefix(PHOTOS_DIR), zip)
                }
            }
        }
        val catalog = incoming ?: throw IllegalArgumentException("This isn't a Shimmer backup.")

        database.withTransaction {
            val plan = BackupMerge.plan(readCatalog(), catalog) { name -> photoStorage.fileFor(name).absolutePath }
            categoryDao.insertAll(plan.newCategories)
            locationDao.insertAll(plan.newLocations)
            itemDao.upsertAll(plan.itemsToWrite)
            ImportSummary(
                added = plan.itemsAdded,
                updated = plan.itemsUpdated,
                unchanged = plan.itemsUnchanged,
                skipped = plan.itemsSkipped,
            )
        }
    }

    private suspend fun readCatalog() = CatalogSnapshot(
        categories = categoryDao.getAll(),
        locations = locationDao.getAll(),
        items = itemDao.getAll(),
    )

    private fun restorePhoto(name: String, zip: ZipInputStream) {
        // Only bare file names: a path like "../x" must not escape photo storage.
        if (name.isEmpty() || name == "." || name == ".." || '/' in name || '\\' in name) return
        val target = photoStorage.fileFor(name)
        if (target.exists()) return // Photo names are random UUIDs, so an existing file is the same photo.
        // Write to a temporary name first so an interrupted import never leaves a half-written photo.
        val partial = File(target.parentFile, "$name.part")
        partial.outputStream().use { zip.copyTo(it) }
        if (!partial.renameTo(target)) {
            partial.delete()
            throw IOException("Couldn't save photo $name.")
        }
    }
}
