package com.example.skillcinema.data.film_model

import android.os.Parcelable
import com.example.skillcinema.domain.entity.EpisodesModel
import com.squareup.moshi.JsonClass
import kotlinx.parcelize.Parcelize

@JsonClass(generateAdapter = true)
@Parcelize
data class EpisodesDto(
    override val seasonNumber: Int,
    override val episodeNumber: Int,
    override val nameRu: String?,
    override val nameEn: String?,
    override val synopsis: String?,
    override val releaseDate: String?,
) : EpisodesModel, Parcelable {
}