package com.example.skillcinema.searchfragment.domain

import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.skillcinema.data.models.FilmDto
import com.example.skillcinema.searchfragment.data.SearchFilmsPagingSource
import com.example.skillcinema.searchfragment.data.SearchResultsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SearchResultsUseCase @Inject constructor(
    private val searchResultsRepository: SearchResultsRepository
) {

    fun getSearchResultsPagedCollection(filters: Map<String, String?>): Flow<PagingData<FilmDto>> {
        return Pager(
            config = PagingConfig(pageSize = 10),
            pagingSourceFactory = {
                SearchFilmsPagingSource(
                    filters = filters,
                    searchResultsRepository
                )
            }
        ).flow
    }
}
