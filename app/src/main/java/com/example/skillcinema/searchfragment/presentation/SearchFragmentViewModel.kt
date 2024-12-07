package com.example.skillcinema.searchfragment.presentation

import androidx.lifecycle.ViewModel
import javax.inject.Inject

class SearchFragmentViewModel @Inject constructor(

) : ViewModel() {

    var countries: Int? = null
    var genres: Int? = null
    var order: String? = null
    var type: String? = null
    var ratingFrom: Int? = null
    var ratingTo: Int? = null
    var yearFrom: Int? = null
    var yearTo: Int? = null
    var keyword: String? = null

    fun getFilters(): HashMap<String, String?> {
        return hashMapOf(
            "countries" to countries.toString(),
            "genres" to genres.toString(),
            "order" to order,
            "type" to type,
            "ratingFrom" to ratingFrom?.toString(),
            "ratingTo" to ratingTo?.toString(),
            "yearFrom" to yearFrom?.toString(),
            "yearTo" to yearTo?.toString(),
            "keyword" to keyword
        ).filterNot { it.value == null } as HashMap<String, String?>
    }
}