package com.example.skillcinema.data

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import com.example.skillcinema.FILMS_AND_SERIALS_BY_FILTERS_TAG
import com.example.skillcinema.PREMIERS_TAG
import com.example.skillcinema.TOP_LIST_TAG
import com.example.skillcinema.data.film_model.FilmCollection
import com.example.skillcinema.data.film_model.FilmDto
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import javax.inject.Inject

class FilmsRepository @Inject constructor(
    private val dateRepository: DateRepository
) {

    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun getPremiers(title: String): FilmCollection? {
        val months = dateRepository.getPremierMonth()
        val year = dateRepository.getPremierYear()
        val formatter = dateRepository.getFormatter()
        val todayDate = dateRepository.getTodayDate()

        val premiers = FilmCollection(
            total = 0,
            title = title,
            items = mutableListOf(),
            tag = PREMIERS_TAG
        )
        months.forEach { month ->
            val response = RetrofitInstance.kinopoiskApi.getPremiers(year, month)
            if (response.isSuccessful) {
                premiers.items += (response.body()?.items ?: emptyList())
            }
        }
        premiers.items.filter {
            ChronoUnit.DAYS.between(
                LocalDate.parse(todayDate, formatter),
                LocalDate.parse(it.premiereRu, formatter)
            ) <= 14
        }
        premiers.total = premiers.items.size
        return if (premiers.items.isNotEmpty()) {
            premiers
        } else {
            null
        }
    }

    suspend fun getFilmDescription(kinopoiskId: Int): FilmDto? {
        val response = RetrofitInstance.kinopoiskApi.getFilmDescription(kinopoiskId)
        return if (response.isSuccessful) {
            response.body()
        } else {
            null

        }
    }


    suspend fun getTopListFilmCollection(
        title: String,
        filters: Map<String, String?>,
        page: Int = 1,
    ): FilmCollection? {
        val topList = FilmCollection(
            total =0,
            title = title,
            items = listOf(),
            filters = filters,
            tag = TOP_LIST_TAG
        )
        val response = RetrofitInstance.kinopoiskApi.getTopListFilmCollection(
            filters = filters as HashMap<String, String?>, page
        )
        if (response.isSuccessful) {
            topList.total = response.body()?.total?: 0
            topList.items = response.body()?.items ?: emptyList()
        }
        return if (topList.items.isNotEmpty()) {
            topList
        } else {
            null
        }
    }

    suspend fun getFilmsAndSerialsByFilters(
        title: String,
        filters: Map<String, String?>,
        page: Int = 1,
    ): FilmCollection? {
        val filmsAndSerialsByFilters = FilmCollection(
            total = 0,
            title = title,
            items = listOf(),
            filters = filters,
            tag = FILMS_AND_SERIALS_BY_FILTERS_TAG
        )
        val response = RetrofitInstance.kinopoiskApi.getFilmsAndSerialsByFilters(
            filters = filters as HashMap<String, String?>,
            page
        )
        if (response.isSuccessful) {
            filmsAndSerialsByFilters.total = response.body()?.total?: 0
            filmsAndSerialsByFilters.items = response.body()?.items ?: emptyList()
        }
        return if (filmsAndSerialsByFilters.items.isNotEmpty()) {
            filmsAndSerialsByFilters
        } else {
            null
        }
    }
}