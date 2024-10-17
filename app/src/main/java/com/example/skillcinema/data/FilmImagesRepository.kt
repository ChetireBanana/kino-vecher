package com.example.skillcinema.data

import com.example.skillcinema.data.film_model.ImagesCollection
import javax.inject.Inject

class FilmImagesRepository @Inject constructor() {

    private val possibleTypeOfImages = listOf(
        "STILL",
        "SHOOTING",
        "POSTER",
        "FAN_ART",
        "PROMO",
        "CONCEPT",
        "WALLPAPER",
        "COVER",
        "SCREENSHOT"
    )


    suspend fun getBasicFilmImagesCollection(filmId: Int): List<ImagesCollection>? {
        val imagesCollection = mutableListOf<ImagesCollection>()
        while (imagesCollection.size != 21) {
            possibleTypeOfImages.forEach { imageType ->
                val response = RetrofitInstance.kinopoiskApi.getFilmImages(filmId, imageType, 1)
                if (response.isSuccessful) {
                    val images = response.body()?.images
                    if (images != null) {
                        imagesCollection.addAll(images)
                    }
                }
            }

        }

        return imagesCollection
    }
}
