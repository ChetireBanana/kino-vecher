package com.example.skillcinema.presentation.listpage

sealed class ListPageState {
    data object ListPageLoading : ListPageState()
    data object ListPageReady : ListPageState()
}