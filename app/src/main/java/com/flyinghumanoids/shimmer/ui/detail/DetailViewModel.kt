package com.flyinghumanoids.shimmer.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flyinghumanoids.shimmer.data.model.ItemListing
import com.flyinghumanoids.shimmer.data.model.ItemStatus
import com.flyinghumanoids.shimmer.data.repository.ItemRepository
import com.flyinghumanoids.shimmer.ui.editor.ITEM_ID_ARG
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val itemRepository: ItemRepository,
) : ViewModel() {

    val itemId: String = checkNotNull(savedStateHandle[ITEM_ID_ARG])

    val listing: StateFlow<ItemListing?> = itemRepository.observeListing(itemId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun toggleArchived() {
        val item = listing.value?.item ?: return
        viewModelScope.launch { itemRepository.setArchived(item.id, item.status != ItemStatus.ARCHIVED) }
    }

    fun delete(onDeleted: () -> Unit) {
        viewModelScope.launch {
            itemRepository.deleteItem(itemId)
            onDeleted()
        }
    }
}
