package com.example.kinovecher.createcollectiondialogfragment.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kinovecher.localdatabase.entities.NewLocalCollectionEntity
import com.example.kinovecher.profilefragment.data.LocalDataBaseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class CreateCollectionViewModel @Inject constructor(
    private val localDataBaseRepository: LocalDataBaseRepository
): ViewModel() {

    fun insertCollectionToDB(collection: NewLocalCollectionEntity) {
        viewModelScope.launch {
            localDataBaseRepository.insertCollectionToDB(collection)
        }
    }

    fun checkIfLocalCollectionExistByTitle(title: String, callback: (Boolean) -> Unit) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO){
                localDataBaseRepository.checkIfLocalCollectionExistByTitle(title)
            }
            callback(result)
        }
    }
}