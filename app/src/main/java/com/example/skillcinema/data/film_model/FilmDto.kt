package com.example.skillcinema.data.film_model

import android.os.Parcelable
import com.example.skillcinema.domain.entity.FilmModel
import com.squareup.moshi.JsonClass
import kotlinx.parcelize.Parcelize

@JsonClass(generateAdapter = true)
@Parcelize
data class FilmDto(
    override val kinopoiskId: Int,
    override val nameRu: String? = null,
    override val nameOriginal: String? = null,
    override val posterUrl: String? = null,
    override val posterUrlPreview: String? = null,
    override val logoUrl: String? = null,
    override var ratingKinopoisk: Float? = null,
    override val ratingImdb: Float?,
    override var year: Int? = null,
    override var description: String? = null,
    override val countries: List<Country>,
    override val genres: List<Genre>,
    override var haveSeenMarker: Boolean = false,
    override val premiereRu: String? = null,
):FilmModel, Parcelable {

}