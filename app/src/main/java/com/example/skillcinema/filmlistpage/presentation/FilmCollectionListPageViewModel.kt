package com.example.skillcinema.filmlistpage.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.skillcinema.filmlistpage.data.FilmCollectionPagingSource
import com.example.skillcinema.data.FilmCollectionsRepository
import com.example.skillcinema.data.models.FilmCollection
import com.example.skillcinema.data.models.FilmDto
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class FilmCollectionListPageViewModel @Inject constructor(
    private val filmCollectionsRepository: FilmCollectionsRepository
): ViewModel(){

    fun getPagedMovieCollection(filmsCollection: FilmCollection): Flow<PagingData<FilmDto>> {
        val pagedMovies: Flow<PagingData<FilmDto>> = Pager(
            config = PagingConfig(pageSize = 10),
            pagingSourceFactory = {
                FilmCollectionPagingSource(
                    filmsCollection,
                    filmCollectionsRepository
                )
            }
        ).flow.cachedIn(viewModelScope)
        return pagedMovies
    }
}