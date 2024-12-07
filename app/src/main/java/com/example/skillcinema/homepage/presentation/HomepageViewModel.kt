package com.example.skillcinema.homepage.presentation

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skillcinema.PageState
import com.example.skillcinema.data.models.FilmCollection
import com.example.skillcinema.homepage.domain.CreateHomepageListOfFilmCollectionsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@RequiresApi(Build.VERSION_CODES.O)
class HomepageViewModel @Inject constructor(
    private val createHomepageListOfFilmCollectionsUseCase: CreateHomepageListOfFilmCollectionsUseCase,
) : ViewModel() {

    private var listOfFilmCollections: List<FilmCollection> = emptyList()
    private var errorList: List<String>? = null


    private val _pageState: MutableStateFlow<PageState> =
        MutableStateFlow(PageState.PageReady)
    val pageState = _pageState.asStateFlow()

    private val _filmCollectionsFlow: MutableStateFlow<List<FilmCollection>> =
        MutableStateFlow(listOfFilmCollections)
    val filmCollectionsFlow = _filmCollectionsFlow.asStateFlow()

    private val _errorsFlow: MutableStateFlow<List<String>?> =
        MutableStateFlow(null)
    val errorsFlow = _errorsFlow.asStateFlow()


    init {
        creatingFilmCollectionsErrorsObserver()

        if (listOfFilmCollections.isEmpty()) {
            createListOfFilmCollections()
        }

    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun createListOfFilmCollections() {
        viewModelScope.launch {
            _pageState.value = PageState.PageLoading
            createHomepageListOfFilmCollectionsUseCase.execute()
            createHomepageListOfFilmCollectionsUseCase.filmCollectionsFlow.collect {
                if (it.isNotEmpty()) {
                    listOfFilmCollections = it
                    _filmCollectionsFlow.value = it
                    _pageState.value = PageState.PageReady
                }
            }
        }
    }

    private fun creatingFilmCollectionsErrorsObserver() {
        viewModelScope.launch {
            createHomepageListOfFilmCollectionsUseCase.errorsFlow.collect { errorsCollected ->
                if (errorsCollected.isNotEmpty()) {
                    if (errorList != errorsCollected) {
                        errorList = errorsCollected
                        _errorsFlow.value = errorsCollected
                    } else {
                        _errorsFlow.value = null
                    }
                    if (errorsCollected.size == 6) {
                        _pageState.value = PageState.PageError
                    }
                }
            }
        }
    }
}