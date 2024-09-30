package com.example.skillcinema.domain.entity

import com.example.skillcinema.data.film_model.Country
import com.example.skillcinema.data.film_model.Genre

interface FilmModel {
    val kinopoiskId: Int
    val nameRu: String?
    val nameOriginal: String?
    val posterUrl: String?
    val posterUrlPreview: String?
    val logoUrl: String?
    val ratingKinopoisk: Float?
    val ratingImdb: Float?
    val year: Int?
    val description: String?
    val countries: List<Country>
    val genres: List<Genre>
    val haveSeenMarker: Boolean
    val premiereRu: String?
}