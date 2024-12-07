package com.example.skillcinema.data.models

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
data class PersonInfoFilmDtoCollection(
    var title: String,
    var films: List<PersonInfoFilmDto>
): Parcelable {
}