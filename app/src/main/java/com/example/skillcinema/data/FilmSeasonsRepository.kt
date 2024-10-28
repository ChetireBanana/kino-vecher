package com.example.skillcinema.data

import com.example.skillcinema.data.RetrofitInstance.kinopoiskApi
import com.example.skillcinema.data.models.Seasons
import javax.inject.Inject

class FilmSeasonsRepository @Inject constructor() {

    suspend fun getFilmSeasonsInfo(kinopoiskId: Int): Seasons? {
        val response = kinopoiskApi.getSeasonsInfo(kinopoiskId)
        return if (response.isSuccessful) {
            response.body()
        } else {
            null
        }
    }
}