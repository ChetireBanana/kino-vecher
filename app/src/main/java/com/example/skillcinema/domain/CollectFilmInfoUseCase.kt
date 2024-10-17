package com.example.skillcinema.domain

import android.util.Log
import com.example.skillcinema.data.FilmImagesRepository
import com.example.skillcinema.data.FilmInfoRepository
import com.example.skillcinema.data.StaffRepository
import com.example.skillcinema.data.film_model.FilmDto
import com.example.skillcinema.data.film_model.ImagesCollection
import com.example.skillcinema.data.film_model.StaffDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

class CollectFilmInfoUseCase @Inject constructor(
    private val filmInfoRepository: FilmInfoRepository,
    private val filmImagesRepository: FilmImagesRepository,
    private val staffRepository: StaffRepository
) {

    private val _mainDescriptionFlow = MutableStateFlow<FilmDto?>(null)
    val mainDescriptionFlow = _mainDescriptionFlow.asStateFlow()

    private val _staffFlow = MutableStateFlow<List<StaffDto>?>(null)
    val staffFlow = _staffFlow.asStateFlow()

    private val _imagesFlow = MutableStateFlow<List<ImagesCollection>?>(null)
    val imagesFlow = _imagesFlow.asStateFlow()

    private val _errorsFlow = MutableStateFlow<String?>(null)
    val errorsFlow = _errorsFlow.asStateFlow()

    suspend fun execute(film: FilmDto) {
        Log.d("CollectFilmInfoUseCase execute", film.kinopoiskId.toString())
        getDescription(film)
//        getStaff(film.kinopoiskId)
//        getImages(film.kinopoiskId)
    }

    private suspend fun getDescription(film: FilmDto) {
        val filmInWork: FilmDto = film
        val description = filmInfoRepository.getFilmDescription(film.kinopoiskId)
        if (description != null) {
            if (description.ratingKinopoisk != null) {
                filmInWork.ratingKinopoisk = description.ratingKinopoisk
            }
            if (description.ratingImdb != null) {
                filmInWork.ratingImdb = description.ratingImdb
            }
            if (description.year != null) {
                filmInWork.year = description.year
            }
            if (description.logoUrl != null) {
                filmInWork.logoUrl = description.logoUrl
            }
            if (description.filmLength != null) {
                filmInWork.filmLength = description.filmLength
            }
            if (description.description != null) {
                filmInWork.description = description.description
            }
            if (description.shortDescription != null) {
                filmInWork.shortDescription = description.shortDescription
            }
            if (description.type != null) {
                filmInWork.type = description.type
            }
        } else {
            _errorsFlow.value = "Не удалось получить описание фильма"
        }
        _mainDescriptionFlow.value = filmInWork
    }

    private suspend fun getStaff(kinopoiskId: Int) {
        val staff = staffRepository.getStaff(kinopoiskId)
        if (staff != null) {
            _staffFlow.value = staff
        } else {
            _errorsFlow.value = "Не удалось получить список актеров и режиссеров"
        }
    }

    private suspend fun getImages(kinopoiskId: Int) {
        val imageCollection = filmImagesRepository.getBasicFilmImagesCollection(kinopoiskId)
        if (imageCollection != null) {
            _imagesFlow.value = imageCollection
        } else {
            _errorsFlow.value = "Не удалось получить кадры из фильма"
        }
    }


}
