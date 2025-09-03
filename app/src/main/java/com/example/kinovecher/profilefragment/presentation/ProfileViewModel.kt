package com.example.kinovecher.profilefragment.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kinovecher.localdatabase.data.LocalBaseCollections
import com.example.kinovecher.localdatabase.entities.LocalCollectionEntity
import com.example.kinovecher.localdatabase.entities.LocalItemEntity
import com.example.kinovecher.profilefragment.data.LocalDataBaseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val localDataBaseRepository: LocalDataBaseRepository,
) : ViewModel() {

    private val _interestingItems = MutableStateFlow<List<LocalItemEntity>>(emptyList())
    val interestingItems: StateFlow<List<LocalItemEntity>> = _interestingItems

    private val _viewedItems = MutableStateFlow<List<LocalItemEntity>>(emptyList())
    val viewedItems: StateFlow<List<LocalItemEntity>> = _viewedItems

    private val _otherCollections = MutableStateFlow<List<LocalCollectionEntity>>(emptyList())
    val otherCollections: StateFlow<List<LocalCollectionEntity>> = _otherCollections

    init {
        observeInterestingItems()
        observeViewedItems()
        observeOtherCollections()
    }

    private fun observeInterestingItems() {
        viewModelScope.launch {
            localDataBaseRepository
                .getAllItemsFlowForCollection(LocalBaseCollections.INTERESTING_ID)
                .collect { _interestingItems.value = it }
        }
    }

    private fun observeViewedItems() {
        viewModelScope.launch {
            localDataBaseRepository
                .getAllItemsFlowForCollection(LocalBaseCollections.VIEWED_ID)
                .collect { _viewedItems.value = it }
        }
    }

    private fun observeOtherCollections() {
        viewModelScope.launch {
            localDataBaseRepository
                .getAllCollectionsFromDB()
                .map { collections ->
                    collections.filterNot {
                        it.collectionId in listOf(
                            LocalBaseCollections.INTERESTING_ID,
                            LocalBaseCollections.VIEWED_ID
                        )
                    }
                }
                .collect { _otherCollections.value = it }
        }
    }

    fun deleteCollectionFromDB(collectionId: Int) {
        viewModelScope.launch {
            localDataBaseRepository.deleteCollectionFromDBById(collectionId)
        }
    }

    fun clearCollection(collectionId: Int) {
        viewModelScope.launch {
            localDataBaseRepository.clearCollection(collectionId)
        }
    }

    fun checkIfViewed(id: Int, callback: (Boolean) -> Unit) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                localDataBaseRepository.checkIfItemIsInCollection(
                    id,
                    LocalBaseCollections.VIEWED_ID
                )
            }
            callback(result)
        }
    }
}
