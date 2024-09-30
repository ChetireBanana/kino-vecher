package com.example.skillcinema.data

import android.content.Context
import android.util.Log
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.example.skillcinema.R
import com.example.skillcinema.data.film_model.FilmCollection
import com.example.skillcinema.data.film_model.FilmDto
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject


class FilmCollectionPagingSource @Inject constructor(
    private val filmCollection: FilmCollection,
    private val filmRepository: FilmsRepository,

    ) : PagingSource<Int, FilmDto>() {
    override fun getRefreshKey(state: PagingState<Int, FilmDto>): Int = FIRST_PAGE


    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, FilmDto> {
        Log.d("TopListFilmCollectionPagingSource", "load")
        val title = filmCollection.title
        val filters = filmCollection.filters
        val page = params.key ?: FIRST_PAGE


        if (filmCollection.tag == com.example.skillcinema.TOP_LIST_TAG ) {
            Log.d("getPagedCollection", "НЕ ТО")
            return kotlin.runCatching {
                        filmRepository.getTopListFilmCollection(
                            title!!,
                            filters!!,
                            page
                        )
            }.fold(
                onSuccess = {
                    LoadResult.Page(
                        data = it?.items ?: emptyList(),
                        prevKey = null,
                        nextKey = if (it?.items?.isEmpty() == true) null else page + 1

                    )
                },
                onFailure = { error ->
                    LoadResult.Error(error)
                }
            )
        } else {
            return kotlin.runCatching {
                filmRepository.getFilmsAndSerialsByFilters(
                    title = title!!,
                    filters!!,
                    page
                )
            }. fold(
                onSuccess = {
                    LoadResult.Page(
                        data = it?.items ?: emptyList(),
                        prevKey = null,
                        nextKey = if (it?.items?.isEmpty() == true) null else page + 1
                    )
                },
                onFailure = { error ->
                    LoadResult.Error(error)
                }
            )
        }
    }


    private companion object {
        private const val FIRST_PAGE = 1
    }

}