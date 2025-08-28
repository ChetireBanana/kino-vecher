package com.example.kinovecher.application.presentation

import androidx.annotation.DrawableRes
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.example.kinovecher.data.models.PersonInfoFilmDto
import com.example.kinovecher.personalpage.data.PersonInfoDto

class PersonInfoDtoProvider(): PreviewParameterProvider<PersonInfoDto> {
    override val values: Sequence<PersonInfoDto> = sequenceOf(
        PersonInfoDto(
            personId = 1,
            nameRu = "Василий Иванов",
            nameEn = "Ivan Ivanov",
            posterUrl = null,
            profession = "Актёр",
            films = List(20) {
                PersonInfoFilmDto(
                    filmId = it,
                    nameRu = "Фильм $it",
                    rating = "$it.0",
                    posterUrl = null,
                    year = 2000 + it,
                    nameEn = "Film $it",
                    description = "description it",
                    professionKey = "Акртёр $it",
                    posterUrlPreview = null,
                    genre = "Драмма",
                )
            }
        )
    )
}