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
    override val countries: List<Country> = emptyList(),
    override val genres: List<Genre> = emptyList(),
    override var posterUrl: String? = null,
    override var posterUrlPreview: String? = null,
    //Additional fields
    override var ratingKinopoisk: Float? = null,
    override var ratingImdb: Float? = null,
    override var year: Int? = null,
    override var logoUrl: String? = null,
    override var filmLength: Int? = null,
    override var description: String? = null,
    override var shortDescription: String? = null,
    override var type: String? = null,
    override var ratingAgeLimits: String? = null,
    //Other fields
    override var images: List<ImagesCollection> = emptyList(),
    override var staff: List<StaffDto> = emptyList(),
    override var similars: List<FilmDto> = emptyList(),
    //Rare fields
    override var premiereRu: String?,
    override var seasons: List<Season> = emptyList()

):FilmModel, Parcelable {


}