package com.example.skillcinema.filmpage.presentation

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skillcinema.data.models.FilmCollection
import com.example.skillcinema.data.models.FilmDto
import com.example.skillcinema.gallerylistpage.data.ImagesCollection
import com.example.skillcinema.seasonspage.data.SeasonsList
import com.example.skillcinema.data.models.StaffList
import com.example.skillcinema.filmpage.domain.CollectFilmInfoUseCase
import com.example.skillcinema.PageState
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

class FilmPageViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val collectFilmInfoUseCase: CollectFilmInfoUseCase
) : ViewModel() {

    private var mainDescription: FilmDto? = null
    private var seasonsListInfo: SeasonsList? = null
    private var actors: StaffList? = null
    private var staff: StaffList? = null
    private var images: ImagesCollection? = null
    private var similarFilms: FilmCollection? = null
    private var errors: MutableList<String> = mutableListOf()


    private val _mainDescriptionFlow = MutableStateFlow(mainDescription)
    val mainDescriptionFlow = _mainDescriptionFlow.asStateFlow()

    private val _seasonsInfoFlow = MutableStateFlow(seasonsListInfo)
    val seasonsInfoFlow = _seasonsInfoFlow.asStateFlow()

    private val _actorsFlow = MutableStateFlow(actors)
    val actorsFlow = _actorsFlow.asStateFlow()

    private val _staffFlow = MutableStateFlow(staff)
    val staffFlow = _staffFlow.asStateFlow()

    private val _imagesFlow = MutableStateFlow(images)
    val imagesFlow = _imagesFlow.asStateFlow()

    private val _similarFilmsFlow = MutableStateFlow(similarFilms)
    val similarFilmsFlow = _similarFilmsFlow.asStateFlow()

    private val _errorsFlow = MutableStateFlow<List<String>>(emptyList())
    val errorsFlow = _errorsFlow.asStateFlow()


    private val _pageState: MutableStateFlow<PageState> =
        MutableStateFlow(PageState.PageReady)
    val filmPgeState = _pageState.asStateFlow()

    init {
        if (mainDescription == null) {
            mainDescriptionObserver()
        }
        if (seasonsListInfo == null) {
            seasonsAndSeriesObserver()
        }
        if(actors == null) {
            actorsObserver()
        }
        if (staff == null) {
            staffObserver()
        }
        if (images == null) {
            imagesObserver()
        }
        if (similarFilms == null) {
            similarFilmsObserver()
        }
        errorsObserver()
    }


    suspend fun loadFilmInfo(kinopoiskId: Int) {
        viewModelScope.launch {
            collectFilmInfoUseCase.execute(kinopoiskId)
        }
    }


    private fun mainDescriptionObserver() {
        viewModelScope.launch {
            _pageState.value = PageState.PageLoading
            collectFilmInfoUseCase.mainDescriptionFlow.collectLatest { filmWithMainDescription ->
                if (filmWithMainDescription != null) {
                    mainDescription = filmWithMainDescription
                    _mainDescriptionFlow.value = mainDescription
                    _pageState.value = PageState.PageReady
                } else {
                    _pageState.value = PageState.PageError
                }
            }
        }
    }

    private fun seasonsAndSeriesObserver() {
        viewModelScope.launch {
            collectFilmInfoUseCase.seasonsInfoFlow.collectLatest { seasonsAndSeries ->
                if (seasonsAndSeries != null) {
                    seasonsListInfo = seasonsAndSeries
                    _seasonsInfoFlow.value = seasonsListInfo
                }
            }
        }
    }

    private fun actorsObserver() {
        viewModelScope.launch {
            collectFilmInfoUseCase.actorsFlow.collectLatest { actors ->
                if (actors != null) {
                    _actorsFlow.value = actors
                }
            }
        }
    }

    private fun staffObserver() {
        viewModelScope.launch {
            collectFilmInfoUseCase.staffFlow.collectLatest { staffInfo ->
                if (staffInfo != null) {
                    _staffFlow.value = staffInfo
                }
            }
        }
    }

    private fun imagesObserver() {
        viewModelScope.launch {
            collectFilmInfoUseCase.imagesFlow.collectLatest { imagesCollection ->
                if (imagesCollection != null) {
                    _imagesFlow.value = imagesCollection
                }
            }
        }
    }

    private fun similarFilmsObserver() {
        viewModelScope.launch {
            collectFilmInfoUseCase.similarFilmsFlow.collectLatest { similarFilms ->
                if (similarFilms != null) {
                    _similarFilmsFlow.value = similarFilms
                }
            }
        }
    }

    private fun errorsObserver() {
        viewModelScope.launch {
            collectFilmInfoUseCase.errorsFlow.collectLatest { error ->
                if (!error.isNullOrEmpty()) {
                    _errorsFlow.value = errors.toList()
                }
                }
            }
        }
    }

