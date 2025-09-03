package com.example.kinovecher.filmlistpage.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.kinovecher.filmlistpage.data.FilmCollectionPagingSource
import com.example.kinovecher.data.FilmCollectionsRepository
import com.example.kinovecher.data.models.FilmCollection
import com.example.kinovecher.data.models.FilmDto
import com.example.kinovecher.localdatabase.data.LocalBaseCollections
import com.example.kinovecher.profilefragment.data.LocalDataBaseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class FilmCollectionListPageViewModel @Inject constructor(
    private val filmCollectionsRepository: FilmCollectionsRepository,
    private val localDataBaseRepository: LocalDataBaseRepository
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

    fun checkIfViewed(id: Int, callback: (Boolean) -> Unit) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                localDataBaseRepository.checkIfItemIsInCollection(
                    id,
                    LocalBaseCollections.VIEWED_ID
                )
            }
            callback(result)
        }
    }
}