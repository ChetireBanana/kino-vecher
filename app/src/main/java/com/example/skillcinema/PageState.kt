package com.example.skillcinema

sealed class PageState {
    data object PageLoading : PageState()
    data object PageReady : PageState()
    data object PageError : PageState()
}