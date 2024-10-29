package com.example.skillcinema.presentation.filmpage

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skillcinema.data.models.FilmCollection
import com.example.skillcinema.data.models.FilmDto
import com.example.skillcinema.data.models.ImagesCollection
import com.example.skillcinema.data.models.Seasons
import com.example.skillcinema.data.models.StaffList
import com.example.skillcinema.domain.CollectFilmInfoUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

class FilmPageViewModel @Inject constructor(
    private val collectFilmInfoUseCase: CollectFilmInfoUseCase
) : ViewModel() {

    private var mainDescription: FilmDto? = null
    private var seasonsInfo: Seasons? = null
    private var actors: StaffList? = null
    private var staff: StaffList? = null
    private var images: List<ImagesCollection>? = null
    private var similarFilms: FilmCollection? = null


    private val _mainDescriptionFlow = MutableStateFlow(mainDescription)
    val mainDescriptionFlow = _mainDescriptionFlow.asStateFlow()

    private val _seasonsInfoFlow = MutableStateFlow(seasonsInfo)
    val seasonsInfoFlow = _seasonsInfoFlow.asStateFlow()

    private val _actorsFlow = MutableStateFlow(actors)
    val actorsFlow = _actorsFlow.asStateFlow()

    private val _staffFlow = MutableStateFlow(staff)
    val staffFlow = _staffFlow.asStateFlow()

    private val _imagesFlow = MutableStateFlow(images)
    val imagesFlow = _imagesFlow.asStateFlow()

    private val _similarFilmsFlow = MutableStateFlow(similarFilms)
    val similarFilmsFlow = _similarFilmsFlow.asStateFlow()

    private val _errorsFlow = MutableStateFlow<String?>(null)
    val errorsFlow = _errorsFlow.asStateFlow()


    private val _filmPageState: MutableStateFlow<FilmPageState> =
        MutableStateFlow(FilmPageState.FilmPageReady)
    val filmPgeState = _filmPageState.asStateFlow()

    init {
        if (mainDescription == null) {
            mainDescriptionObserver()
        }
        if (seasonsInfo == null) {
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
            _filmPageState.value = FilmPageState.FilmPageLoading
            collectFilmInfoUseCase.mainDescriptionFlow.collectLatest { filmWithMainDescription ->
                if (filmWithMainDescription != null) {
                    mainDescription = filmWithMainDescription
                    _mainDescriptionFlow.value = mainDescription
                    _filmPageState.value = FilmPageState.FilmPageReady
                }
            }
        }
    }

    private fun seasonsAndSeriesObserver() {
        viewModelScope.launch {
            collectFilmInfoUseCase.seasonsInfoFlow.collectLatest { seasonsAndSeries ->
                if (seasonsAndSeries != null) {
                    Log.d("seasonsAndSeries", seasonsAndSeries.total.toString())
                    seasonsInfo = seasonsAndSeries
                    _seasonsInfoFlow.value = seasonsInfo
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
                    Log.d("similarFilms", "view model ${similarFilms.items.size}")
                    _similarFilmsFlow.value = similarFilms
                }
            }
        }
    }

    private fun errorsObserver() {
        viewModelScope.launch {
            collectFilmInfoUseCase.errorsFlow.collectLatest { error ->
                if (error != null) {
                    _errorsFlow.value = error
                }
            }
        }
    }
}

