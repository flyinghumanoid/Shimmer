package com.flyinghumanoids.shimmer.data.photo

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

// Item photos live in app-private storage; the database only stores their paths.
@Singleton
class PhotoStorage @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val photoDir = File(context.filesDir, "photos")

    fun newPhotoFile(): File = fileFor("${UUID.randomUUID()}.jpg")

    /** The file a photo named [name] (a bare file name, no folders) is stored at. */
    fun fileFor(name: String): File {
        photoDir.mkdirs()
        return File(photoDir, name)
    }

    fun delete(path: String) {
        File(path).delete()
    }
}
