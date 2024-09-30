package com.example.skillcinema.presentation

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.skillcinema.data.FilmsRepository
import com.example.skillcinema.data.FilmCollectionPagingSource
import com.example.skillcinema.data.film_model.FilmCollection
import com.example.skillcinema.data.film_model.FilmDto
import com.example.skillcinema.domain.CreateHomepageListOfFilmCollectionsUseCase
import com.example.skillcinema.presentation.homepage.HomePageState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@RequiresApi(Build.VERSION_CODES.O)
class MainViewModel @Inject constructor(
//    @ApplicationContext private val context: Context,
    private val createHomepageListOfFilmCollectionsUseCase: CreateHomepageListOfFilmCollectionsUseCase,
    private val filmsRepository: FilmsRepository
) : ViewModel() {

    private var listOfFilmCollections: List<FilmCollection> = emptyList()
    private var errorList: List<String> = emptyList()
    private var isItFirstLaunch: Boolean = true

    private val _homePageState: MutableStateFlow<HomePageState> =
        MutableStateFlow(HomePageState.HomepageReady)
    val homePageState = _homePageState.asStateFlow()

    private val _filmCollectionsFlow: MutableStateFlow<List<FilmCollection>> =
        MutableStateFlow(emptyList())
    val mainFilmCollectionsFlow = _filmCollectionsFlow.asStateFlow()

    private val _errorsFlow: MutableStateFlow<List<String>> =
        MutableStateFlow(emptyList())
    val errorsFlow = _errorsFlow.asStateFlow()



    init {
        if (isItFirstLaunch) {
            _homePageState.value = HomePageState.HomepageLoading
            isItFirstLaunch = false
            creatingFilmCollectionsErrorsObserver()
            createListOfFilmCollections()
        }
    }



    fun getPagedCollection(filmsCollection: FilmCollection):Flow<PagingData<FilmDto>> {
        val pagedMovies: Flow<PagingData<FilmDto>> = Pager(
            config = PagingConfig(pageSize = 10),
            pagingSourceFactory = {
                FilmCollectionPagingSource(
                    filmsCollection,
                    filmsRepository
                )
            }
        ).flow.cachedIn(viewModelScope)
        return pagedMovies
    }




    @RequiresApi(Build.VERSION_CODES.O)
    private fun createListOfFilmCollections() {
        viewModelScope.launch {
            createHomepageListOfFilmCollectionsUseCase.execute()
            createHomepageListOfFilmCollectionsUseCase.filmCollectionsFlow.collect {
                if (it.isNotEmpty()) {
                    Log.d("createListOfFilmCollections", "${it.size}")
                    listOfFilmCollections = it
                    _filmCollectionsFlow.value = listOfFilmCollections
                    _homePageState.value = HomePageState.HomepageReady
                }
            }
        }
    }

    private fun creatingFilmCollectionsErrorsObserver() {
        viewModelScope.launch {
            createHomepageListOfFilmCollectionsUseCase.errorsFlow.collect {
                if (it.isNotEmpty()) {
                    Log.d("creatingFilmCollectionsErrorsObserver", "${it.size}")
                    errorList = it
                    _errorsFlow.value = errorList
                }
            }
        }
    }
}