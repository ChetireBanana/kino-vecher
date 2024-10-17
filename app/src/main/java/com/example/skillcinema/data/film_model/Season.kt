package com.example.skillcinema.data.film_model

import android.os.Parcelable
import com.squareup.moshi.JsonClass
import kotlinx.parcelize.Parcelize

@JsonClass(generateAdapter = true)
@Parcelize
data class Season(
    val number: Int,
    val episodes: List<Episodes>
): Parcelable {
}