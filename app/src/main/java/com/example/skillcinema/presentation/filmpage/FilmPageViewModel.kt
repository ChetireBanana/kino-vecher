package com.example.skillcinema.presentation.filmpage

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skillcinema.data.film_model.FilmDto
import com.example.skillcinema.data.film_model.ImagesCollection
import com.example.skillcinema.data.film_model.StaffDto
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
    private var staff: List<StaffDto>? = null
    private var images: List<ImagesCollection>? = null

    private val _mainDescriptionFlow = MutableStateFlow<FilmDto?>(null)
    val mainDescriptionFlow = _mainDescriptionFlow.asStateFlow()

    private val _staffFlow = MutableStateFlow<List<StaffDto>?>(null)
    val staffFlow = _staffFlow.asStateFlow()

    private val _imagesFlow = MutableStateFlow<List<ImagesCollection>?>(null)
    val imagesFlow = _imagesFlow.asStateFlow()

    private val _errorsFlow = MutableStateFlow<String?>(null)
    val errorsFlow = _errorsFlow.asStateFlow()


    private val _filmPageState: MutableStateFlow<FilmPageState> =
        MutableStateFlow(FilmPageState.FilmPageReady)
    val filmPgeState = _filmPageState.asStateFlow()

    init {
        mainDescriptionObserver()
        staffObserver()
        imagesObserver()
        errorsObserver()

    }


    suspend fun loadFilmInfo(film: FilmDto) {
            viewModelScope.launch {
                collectFilmInfoUseCase.execute(film)
            }
    }

    private fun mainDescriptionObserver() {
        viewModelScope.launch {
            collectFilmInfoUseCase.mainDescriptionFlow.collectLatest { filmWithMainDescription ->
                if (filmWithMainDescription != null) {
                    _mainDescriptionFlow.value = filmWithMainDescription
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
