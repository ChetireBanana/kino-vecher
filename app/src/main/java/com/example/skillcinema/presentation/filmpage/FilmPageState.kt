package com.example.skillcinema.presentation.filmpage

sealed class FilmPageState {
    data object FilmPageLoading : FilmPageState()
    data object FilmPageReady : FilmPageState()
}