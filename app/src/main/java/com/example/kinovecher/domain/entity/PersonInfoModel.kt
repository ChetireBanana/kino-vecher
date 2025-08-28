package com.example.kinovecher.domain.entity

import com.example.kinovecher.data.models.PersonInfoFilmDto

interface PersonInfoModel {
    val personId: Int
    val nameRu: String?
    val nameEn: String?
    val posterUrl: String?
    val profession: String?
    val films: List<PersonInfoFilmDto>?
}