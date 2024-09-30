package com.example.skillcinema.data.film_model.filters

import com.example.skillcinema.data.film_model.Country
import com.example.skillcinema.data.film_model.Genre
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class FiltersGenresCountries(
    val genres: List<Genre>,
    val countries: List<Country>
) {
}