package com.flyinghumanoids.shimmer.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flyinghumanoids.shimmer.data.model.Category
import com.flyinghumanoids.shimmer.data.model.ItemListing
import com.flyinghumanoids.shimmer.data.repository.CategoryRepository
import com.flyinghumanoids.shimmer.data.repository.ItemRepository
import com.flyinghumanoids.shimmer.data.repository.ItemSearch
import com.flyinghumanoids.shimmer.data.repository.LocationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    itemRepository: ItemRepository,
    categoryRepository: CategoryRepository,
    locationRepository: LocationRepository,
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

    fun toggleCategory(id: String) {
        selectedCategoryId.value = if (selectedCategoryId.value == id) null else id
    }

    fun toggleRoom(room: String) {
        selectedRoom.value = if (selectedRoom.value.equals(room, ignoreCase = true)) null else room
    }
}
