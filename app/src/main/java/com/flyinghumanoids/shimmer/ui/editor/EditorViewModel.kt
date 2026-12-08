package com.flyinghumanoids.shimmer.ui.editor

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flyinghumanoids.shimmer.data.model.Category
import com.flyinghumanoids.shimmer.data.model.ItemDraft
import com.flyinghumanoids.shimmer.data.model.Location
import com.flyinghumanoids.shimmer.data.photo.PhotoStorage
import com.flyinghumanoids.shimmer.data.repository.CategoryRepository
import com.flyinghumanoids.shimmer.data.repository.ItemRepository
import com.flyinghumanoids.shimmer.data.repository.LocationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

const val ITEM_ID_ARG = "itemId"

data class EditorState(
    val name: String = "",
    val category: String = "",
    val room: String = "",
    val storageUnit: String = "",
    val detail: String = "",
    val quantity: String = "1",
    val notes: String = "",
    val tags: String = "",
    val photos: List<String> = emptyList(),
)

@HiltViewModel
class EditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val itemRepository: ItemRepository,
    categoryRepository: CategoryRepository,
    locationRepository: LocationRepository,
    private val photoStorage: PhotoStorage,
) : ViewModel() {

    private val itemId: String? = savedStateHandle[ITEM_ID_ARG]

    val isNew: Boolean get() = itemId == null

    var state by mutableStateOf(EditorState())
        private set

    /** False while an existing item is still being loaded from the database. */
    var loaded by mutableStateOf(itemId == null)
        private set

    var saving by mutableStateOf(false)
        private set

    val categories: StateFlow<List<Category>> = categoryRepository.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val locations: StateFlow<List<Location>> = locationRepository.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // Photos the item had when editing began, and photos taken in this editor session.
    // Together they say which files become unreferenced on save or discard.
    private var originalPhotos: List<String> = emptyList()
    private val takenPhotos = mutableListOf<String>()

    val canSave: Boolean
        get() = !saving && loaded &&
            state.name.isNotBlank() && state.category.isNotBlank() && state.room.isNotBlank()

    init {
        if (itemId == null) {
            itemRepository.lastUsed?.let {
                state = state.copy(category = it.category, room = it.room, storageUnit = it.storageUnit)
            }
        } else {
            viewModelScope.launch {
                itemRepository.getListing(itemId)?.let { listing ->
                    val item = listing.item
                    originalPhotos = item.photoUris
                    state = EditorState(
                        name = item.name,
                        category = listing.categoryName,
                        room = listing.location.room,
                        storageUnit = listing.location.storageUnit.orEmpty(),
                        detail = listing.location.detail.orEmpty(),
                        quantity = item.quantity.toString(),
                        notes = item.notes.orEmpty(),
                        tags = item.tags.joinToString(", "),
                        photos = item.photoUris,
                    )
                }
                loaded = true
            }
        }
    }

    fun newPhotoFile(): File = photoStorage.newPhotoFile()

    fun update(transform: (EditorState) -> EditorState) {
        state = transform(state)
    }

    fun addPhoto(path: String) {
        takenPhotos += path
        state = state.copy(photos = state.photos + path)
    }

    fun removePhoto(path: String) {
        state = state.copy(photos = state.photos - path)
    }

    fun save(onDone: () -> Unit) {
        if (!canSave) return
        saving = true
        val s = state
        viewModelScope.launch {
            itemRepository.saveItem(
                ItemDraft(
                    id = itemId,
                    name = s.name,
                    photoUris = s.photos,
                    category = s.category,
                    room = s.room,
                    storageUnit = s.storageUnit,
                    detail = s.detail,
                    quantity = s.quantity.toIntOrNull() ?: 1,
                    notes = s.notes,
                    tags = s.tags,
                ),
            )
            deletePhotos((originalPhotos + takenPhotos).filterNot { it in s.photos })
            takenPhotos.clear()
            onDone()
        }
    }

    /** Leaving without saving: delete photos taken during this session. */
    fun discard() {
        // Synchronous on purpose: the screen closes right after, cancelling viewModelScope.
        takenPhotos.forEach(photoStorage::delete)
        takenPhotos.clear()
    }

    private suspend fun deletePhotos(paths: List<String>) = withContext(Dispatchers.IO) {
        paths.forEach(photoStorage::delete)
    }
}
