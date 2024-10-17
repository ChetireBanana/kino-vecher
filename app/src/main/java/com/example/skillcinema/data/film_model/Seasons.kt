package com.example.skillcinema.data.film_model

import android.os.Parcelable
import com.squareup.moshi.JsonClass
import kotlinx.parcelize.Parcelize

@JsonClass(generateAdapter = true)
@Parcelize
data class Seasons (
    val total: Int,
    val items: List<Season>
): Parcelable {}