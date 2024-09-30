package com.example.skillcinema.presentation.homepage

sealed class HomePageState{
    data object HomepageReady: HomePageState()
    data object HomepageLoading: HomePageState()
}
