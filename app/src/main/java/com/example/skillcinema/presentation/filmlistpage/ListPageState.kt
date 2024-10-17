package com.example.skillcinema.presentation.filmlistpage

sealed class ListPageState {
    data object ListPageLoading : ListPageState()
    data object ListPageReady : ListPageState()
}