package com.example.skillcinema.data.film_model

import android.os.Parcelable
import com.squareup.moshi.JsonClass
import kotlinx.parcelize.Parcelize

@JsonClass(generateAdapter = true)
@Parcelize
data class ImagesCollection(
    val type: String,
    val total: Int,
    val totalPages: Int,
    val items: List<Images>
): Parcelable{}
