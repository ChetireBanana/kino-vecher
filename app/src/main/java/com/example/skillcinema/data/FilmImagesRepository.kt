package com.example.skillcinema.data

import com.example.skillcinema.data.models.ImagesCollection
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


    suspend fun getBasicFilmImagesCollection(kinopoiskId: Int): List<ImagesCollection>? {
        val imagesCollection = mutableListOf<ImagesCollection>()
        possibleTypeOfImages.forEach { imageType ->
                val response = RetrofitInstance.kinopoiskApi.getFilmImages(kinopoiskId, imageType, 1)
                if (response.isSuccessful){
                    val images = response.body()
                    if (images != null) {
                        images.type =  imageType
                        imagesCollection.add(images)
                    }
                }
            }
        return imagesCollection
    }
}
