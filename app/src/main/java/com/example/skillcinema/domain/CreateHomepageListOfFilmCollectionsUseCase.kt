package com.example.skillcinema.domain

import android.content.Context
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleCoroutineScope
import com.example.skillcinema.R
import com.example.skillcinema.data.film_model.filters.TopListTypes
import com.example.skillcinema.data.film_model.Country
import com.example.skillcinema.data.film_model.FilmCollection
import com.example.skillcinema.data.film_model.FilmDto
import com.example.skillcinema.data.film_model.Genre
import com.example.skillcinema.data.film_model.filters.FiltersTypesOfFilms
import com.example.skillcinema.data.FilmsRepository
import com.example.skillcinema.data.FiltersRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Scope

@Suppress("UNCHECKED_CAST")
class CreateHomepageListOfFilmCollectionsUseCase @Inject constructor(
    @ApplicationContext
    private val context: Context,
    private val filmsRepository: FilmsRepository,
    private val filtersRepository: FiltersRepository
) {

    private val _filmCollectionsFlow: MutableStateFlow<List<FilmCollection>> =
        MutableStateFlow(emptyList())
    val filmCollectionsFlow = _filmCollectionsFlow.asStateFlow()

    private val _errorsFlow: MutableStateFlow<List<String>> =
        MutableStateFlow(emptyList())
    val errorsFlow = _errorsFlow.asStateFlow()

    val listOfFilmsCollection = mutableListOf<FilmCollection>()
    val listOfErrors = mutableListOf<String>()



    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun execute() {
        coroutineScope {
            launch {
                getPremiers(createCallBack())
            }
            launch{
                getFilmCollection(TopListTypes.TOP_POPULAR_MOVIES)
            }
            launch {
//                repeat(2){getRandomGenreAndCountryFilmCollection()}
            }
            launch {
                getFilmCollection(TopListTypes.TOP_250_MOVIES)
            }
            launch {
                getFilmsAndSerialsByFilters(
                    FiltersTypesOfFilms.TV_SERIES,
                    ratingFrom = 8
                )
            }
        }
    }


    @RequiresApi(Build.VERSION_CODES.O)
    private suspend fun getPremiers(callback: LoadFilmCollectionCallback) {
        val title = context.getString(R.string.premiers_collection_title)
        delay(5000)
//        callback.onFailure(title)
        val premiers = filmsRepository.getPremiers(title)
        if (premiers != null) {
            Log.d("getPremiers", "${premiers.items.size} ${premiers.total}")
            callback.onSuccess(premiers)
        } else {
            callback.onFailure(title)
        }
    }

    private suspend fun getFilmCollection(
        type: String,
        page: Int = 1,
        callback: LoadFilmCollectionCallback = createCallBack()
    ) {
        val title = when (type) {
            TopListTypes.TOP_250_MOVIES -> context.getString(
                R.string.top_250_movies_collection_title
            )

            TopListTypes.TOP_POPULAR_MOVIES -> context.getString(
                R.string.top_popular_movies_collection_title
            )

            else -> {
                "Unknown collection type"
            }
        }
        val filters: HashMap<String, String?> = hashMapOf(
            "type" to type
        )
        val topMovies = filmsRepository.getTopListFilmCollection(title, filters, page)

        if (topMovies != null) {
            callback.onSuccess(topMovies)
        } else {
            callback.onFailure(title)
        }
    }


    private suspend fun getFilmsAndSerialsByFilters(
        type: String? = null,
        ratingFrom: Int? = null,
        countries: Country? = null,
        genres: Genre? = null,
        callback: LoadFilmCollectionCallback = createCallBack()
    ) {
        val title = if (type == FiltersTypesOfFilms.TV_SERIES) {
            context.getString(R.string.popular_serials_title)
        } else {
            if (countries != null && genres != null) {
                "${genres.genre.replaceFirstChar { it.uppercase() }} ${countries.country}"
            } else {
                "Рекомендуем посмотреть"
            }
        }
        callback.onFailure(title)

//        val filters: HashMap<String, String?> = hashMapOf(
//            "type" to type,
//            "ratingFrom" to ratingFrom?.toString(),
//            "countries" to countries?.id,
//            "genres" to genres?.id
//        ).filterNot { it.value == null } as HashMap<String, String?>
//
//        val collectionByFilters = filmsRepository.getFilmsAndSerialsByFilters(
//            title= title,
//            filters = filters,
//            page = 1,
//        )
//
//        if (collectionByFilters != null) {
//            if (collectionByFilters.items.isNotEmpty()) {
//                callback.onSuccess(
//                    collectionByFilters
//                )
//            }
//        } else {
//            callback.onFailure(title)
//        }

    }


    private suspend fun getRandomGenreAndCountryFilmCollection() {
        val listOfFilters = filtersRepository.getFilters()
        if (listOfFilters != null) {
            var isFilmCollectionEmpty = true
            while (isFilmCollectionEmpty) {
                val randomGenre = listOfFilters.genres.random()
                val randomCountry = listOfFilters.countries.random()
                Log.d("getFilters", "$randomGenre $randomCountry")
                getFilmsAndSerialsByFilters(
                    type = FiltersTypesOfFilms.FILM,
                    countries = randomCountry,
                    genres = randomGenre,
                    callback = object : LoadFilmCollectionCallback {
                        override fun onSuccess(filmCollection: FilmCollection) {
                            Log.d("onSuccess", "${filmCollection.title} ${filmCollection.items.size}")
                            if (filmCollection.items.isNotEmpty()) {
                                isFilmCollectionEmpty = false
                                listOfFilmsCollection.add(filmCollection)
                                _filmCollectionsFlow.value = listOfFilmsCollection
                            }
                        }

                        override fun onFailure(message: String) {
                            listOfErrors.add(context.getString(R.string.movie_api_error, message))
                        }
                    }
                )
            }
        } else {
            listOfErrors.add(context.getString(R.string.movie_api_error, "Cлучайную коллекцию"))
        }
    }


    private suspend fun getDescription(kinopoiskId: Int): FilmDto? {
        val description = filmsRepository.getFilmDescription(kinopoiskId)
        Log.d("getDescription", description.toString())
        return description
    }


    private fun createCallBack(): LoadFilmCollectionCallback {
        return object : LoadFilmCollectionCallback {
            override fun onSuccess(filmCollection: FilmCollection) {
                Log.d("onSuccess", "${filmCollection.title} ${filmCollection.items.size}")
                if (filmCollection.title == context.getString(R.string.premiers_collection_title)) {
                    listOfFilmsCollection.add(0, filmCollection)
                } else {
                    listOfFilmsCollection.add(filmCollection)
                }
                _filmCollectionsFlow.value = listOfFilmsCollection
            }

            override fun onFailure(message: String) {

                listOfErrors.add(context.getString(R.string.movie_api_error, message))
                Log.d("onFailure", "${listOfErrors.size}")
                _errorsFlow.value = listOfErrors
            }
        }
    }

    interface LoadFilmCollectionCallback {
        fun onSuccess(filmCollection: FilmCollection)
        fun onFailure(message: String)
    }
}

