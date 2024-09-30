package com.example.skillcinema.data.film_model.filters

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Filters(
    var type: String? = null,
    var page: Int? = null,
    var order: Int? = null,
    var ratingFrom: Int? = null,
    var ratingTo: Int? = null,
    var yearFrom: Int? = null,
    var yearTo: Int? = null,
    var keyword: String? = null,
    var countries:Int? = null,
    var genres: Int? = null
) : Parcelable {
}