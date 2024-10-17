package com.example.skillcinema.data.film_model

import android.os.Parcelable
import com.squareup.moshi.JsonClass
import kotlinx.parcelize.Parcelize

@JsonClass(generateAdapter = true)
@Parcelize
data class FilmCollection(
    var total: Int,
    var items: List<FilmDto>,
    val title: String? = null,
    val filters: Map<String, String?>? = null,
    val tag: String? = null
): Parcelable {}
