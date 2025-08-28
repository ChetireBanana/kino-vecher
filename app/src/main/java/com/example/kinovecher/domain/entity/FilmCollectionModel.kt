package com.example.kinovecher.domain.entity

import com.example.kinovecher.data.models.FilmDto

interface FilmCollectionModel {
    var total: Int
    var totalPages: Int?
    var items: List<FilmDto>
    val title: String?
    val filters: Map<String, String?>?
    val tag: String?
}