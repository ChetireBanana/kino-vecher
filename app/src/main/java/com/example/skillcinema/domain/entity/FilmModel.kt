package com.example.skillcinema.domain.entity

import com.example.skillcinema.data.film_model.Country
import com.example.skillcinema.data.film_model.StaffDto
import com.example.skillcinema.data.film_model.FilmDto
import com.example.skillcinema.data.film_model.Genre
import com.example.skillcinema.data.film_model.ImagesCollection
import com.example.skillcinema.data.film_model.Season
import com.example.skillcinema.data.film_model.Seasons

interface FilmModel {
    //EveryRequestInfo
    val kinopoiskId: Int
    val nameRu: String?
    val nameOriginal: String?
    val countries: List<Country>
    val genres: List<Genre>
    var year: Int?
    var posterUrl: String?
    var posterUrlPreview: String?
    //AdditionalDescription
    var ratingKinopoisk: Float?
    var ratingImdb: Float?
    var logoUrl: String?
    var filmLength: Int?
    var description: String?
    var shortDescription: String?
    var type: String?
    var ratingAgeLimits: String?
    //OtherSourcesInfo
    var images: List<ImagesCollection>
    var staff: List<StaffDto>
    var similars: List<FilmDto>
    //PremiersOnly
    var premiereRu: String?
    //SeasonsOnly
    var seasons: List<Season>
}

