package com.flyinghumanoids.shimmer.ui.home

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flyinghumanoids.shimmer.data.model.Category
import com.flyinghumanoids.shimmer.data.model.ItemListing
import com.flyinghumanoids.shimmer.data.repository.BackupRepository
import com.flyinghumanoids.shimmer.data.repository.CategoryRepository
import com.flyinghumanoids.shimmer.data.repository.ItemRepository
import com.flyinghumanoids.shimmer.data.repository.ItemSearch
import com.flyinghumanoids.shimmer.data.repository.LocationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    itemRepository: ItemRepository,
    categoryRepository: CategoryRepository,
    locationRepository: LocationRepository,
    private val backupRepository: BackupRepository,
) : ViewModel() {

    val query = MutableStateFlow("")
    val selectedCategoryId = MutableStateFlow<String?>(null)
    val selectedRoom = MutableStateFlow<String?>(null)

    private val sharing = SharingStarted.WhileSubscribed(5_000)
    private val activeListings = itemRepository.observeActiveListings()

    val categories: StateFlow<List<Category>> =
        categoryRepository.observeAll().stateIn(viewModelScope, sharing, emptyList())

    val rooms: StateFlow<List<String>> =
        locationRepository.observeRooms()
            .map { rooms -> rooms.distinctBy { it.lowercase() } }
            .stateIn(viewModelScope, sharing, emptyList())

    val totalCount: StateFlow<Int> =
        activeListings.map { it.size }.stateIn(viewModelScope, sharing, 0)

    val listings: StateFlow<List<ItemListing>> =
        combine(activeListings, query, selectedCategoryId, selectedRoom) { all, q, categoryId, room ->
            ItemSearch.filter(all, q, categoryId, room)
        }.stateIn(viewModelScope, sharing, emptyList())

    private val _backupBusy = MutableStateFlow(false)

    /** True while an export or import is running. */
    val backupBusy: StateFlow<Boolean> = _backupBusy.asStateFlow()

    private val _messages = Channel<String>(Channel.BUFFERED)

    /** One-off results to show the user, such as how an export or import went. */
    val messages: Flow<String> = _messages.receiveAsFlow()

    fun exportBackup(uri: Uri) = runBackup("Export failed") {
        val result = backupRepository.exportTo(uri)
        "Backed up ${result.items.plural("item")} and ${result.photos.plural("photo")}."
    }

    fun importBackup(uri: Uri) = runBackup("Import failed") {
        val result = backupRepository.importFrom(uri)
        buildString {
            append("Imported: ${result.added} new, ${result.updated} updated, ${result.unchanged} already up to date.")
            if (result.skipped > 0) append(" Skipped ${result.skipped.plural("item")} with a missing category or location.")
        }
    }

    private fun runBackup(failure: String, action: suspend () -> String) {
        if (_backupBusy.value) return
        _backupBusy.value = true
        viewModelScope.launch {
            val message = try {
                action()
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                "$failure: ${e.message ?: "unknown error"}"
            } finally {
                _backupBusy.value = false
            }
            _messages.send(message)
        }
    }

    fun toggleCategory(id: String) {
        selectedCategoryId.value = if (selectedCategoryId.value == id) null else id
    }

    fun toggleRoom(room: String) {
        selectedRoom.value = if (selectedRoom.value.equals(room, ignoreCase = true)) null else room
    }
}

private fun Int.plural(noun: String) = if (this == 1) "1 $noun" else "$this ${noun}s"
