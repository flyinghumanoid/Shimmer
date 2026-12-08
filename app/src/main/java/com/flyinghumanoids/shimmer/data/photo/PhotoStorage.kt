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

    fun newPhotoFile(): File {
        photoDir.mkdirs()
        return File(photoDir, "${UUID.randomUUID()}.jpg")
    }

    fun delete(path: String) {
        File(path).delete()
    }
}
