package com.example.skillcinema.searchfragment.data


import android.util.Log
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.example.skillcinema.data.models.FilmDto
import javax.inject.Inject

class SearchFilmsPagingSource @Inject constructor(
    private val filters: Map<String, String?>,
    private val filmRepository: SearchResultsRepository

): PagingSource<Int, FilmDto>() {
    override fun getRefreshKey(state: PagingState<Int, FilmDto>): Int? {
        return state.anchorPosition?.let {
            state.closestPageToPosition(it)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(it)?.nextKey?.minus(1)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, FilmDto> {
        Log.d("SearchFragment", "${params.key}")
        val page = params.key ?: FIRST_PAGE

        return kotlin.runCatching {
            filmRepository.getSearchResults(
                filters = filters,
                page = page,
            )
        }.fold(
            onSuccess = {
                LoadResult.Page(
                    data = it?.items ?: emptyList(),
                    prevKey = if (page > 1) page - 1 else null,
                    nextKey = if (it?.items?.isEmpty() == true) null else page + 1
                )
            },
            onFailure = {
                LoadResult.Error(it)
            }
        )
    }


private companion object {
        private const val FIRST_PAGE = 1
    }
}