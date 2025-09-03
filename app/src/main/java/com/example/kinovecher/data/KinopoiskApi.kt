package com.example.kinovecher.data

import android.util.Log
import com.example.kinovecher.data.models.StaffDto
import com.example.kinovecher.data.models.FilmCollection
import com.example.kinovecher.data.models.FilmDto
import com.example.kinovecher.gallerylistpage.data.ImagesCollection
import com.example.kinovecher.seasonspage.data.SeasonsList
import com.example.kinovecher.data.models.SimilarFilmsCollection
import com.example.kinovecher.data.models.FiltersGenresCountries
import com.example.kinovecher.personalpage.data.PersonInfoDto
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.QueryMap

private const val BASE_URL = "https://kinopoiskapiunofficial.tech"

//private const val API_KEY = "fec4ea7d-8b5e-4d70-a4c8-9d79e4710dbb"
private const val API_KEY = "3a1eebec-bea5-4f52-95fb-6ee13ff6314a"
//private const val API_KEY = "0a4e812d-0297-4049-b955-008516188f6e"
//private const val API_KEY = "364fb70f-c8dc-467d-b3e3-67188f2dc69c"
//private const val API_KEY = "47cc9ccb-030a-4c11-a021-f12f1eb068ea"
//private const val API_KEY = "47cc9ccb-030a-4c11-a021-f12f1eb068ea"
//private const val API_KEY = "a15f1bd3-de14-4d96-9d64-74bdcbc215da"
//private const val API_KEY = "75d78882-0db2-4502-8719-5b7de9029d3d"

object RetrofitInstance {

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(MoshiConverterFactory.create())
        .build()

    val kinopoiskApi: KinopoiskApi = retrofit.create(KinopoiskApi::class.java)
}

interface KinopoiskApi {


    @Headers("X-API-KEY:$API_KEY")
    @GET("/api/v2.2/films/premieres")
    suspend fun getPremiers(
        @Query("year") year: Int,
        @Query("month") month: String
    ): Response<FilmCollection>


    @Headers("X-API-KEY:$API_KEY")
    @GET("/api/v2.2/films/collections")
    suspend fun getTopListFilmCollection(
        @QueryMap filters: HashMap<String, String?>,
        @Query("page") page: Int,
    ): Response<FilmCollection>

    @Headers("X-API-KEY:$API_KEY")
    @GET("/api/v2.2/films")
    suspend fun getFilmsAndSerialsByFilters(
        @QueryMap filters: HashMap<String, String?>,
        @Query("page") page: Int,
    ): Response<FilmCollection>

    @Headers("X-API-KEY:$API_KEY")
    @GET("/api/v2.2/films/filters")
    suspend fun getFilters(): Response<FiltersGenresCountries>

    @Headers("X-API-KEY:$API_KEY")
    @GET("/api/v2.2/films/{id}")
    suspend fun getFilmInfo(
        @Path("id") id: Int
    ): Response<FilmDto>

    @Headers("X-API-KEY:$API_KEY")
    @GET("/api/v2.2/films/{id}/seasons")
    suspend fun getSeasonsInfo(
        @Path("id") id: Int
    ): Response<SeasonsList>

    @Headers("X-API-KEY:$API_KEY")
    @GET("/api/v1/staff")
    suspend fun getStaff(
        @Query("filmId") filmId: Int
    ): Response<List<StaffDto>>


    @Headers("X-API-KEY:$API_KEY")
    @GET("/api/v1/staff/{id}")
    suspend fun getPersonInfo(
        @Path("id") id: Int
    ): Response<PersonInfoDto>

    @Headers("X-API-KEY:$API_KEY")
    @GET("/api/v2.2/films/{id}/images")
    suspend fun getFilmImages(
        @Path("id") id: Int,
        @Query("type") type: String,
        @Query("page") page: Int
    ): Response<ImagesCollection>


    @Headers("X-API-KEY:$API_KEY")
    @GET("/api/v2.2/films/{id}/similars")
    suspend fun getSimilarFilms(
        @Path("id") id: Int,
    ):Response<SimilarFilmsCollection>
}