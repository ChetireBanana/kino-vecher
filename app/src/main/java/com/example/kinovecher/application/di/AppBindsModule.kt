package com.example.kinovecher.application.di

import com.example.kinovecher.homepage.domain.CreateHomepageListOfFilmCollectionsUseCase
import com.example.kinovecher.homepage.domain.HomepageListOfFilmCollectionsUseCase
import com.example.kinovecher.profilefragment.data.LocalDBRepository
import com.example.kinovecher.profilefragment.data.LocalDataBaseRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class AppBindsModule {

    @Binds
    abstract fun bindHomepageFilmCollectionsUseCase(
        impl: CreateHomepageListOfFilmCollectionsUseCase
    ): HomepageListOfFilmCollectionsUseCase

    @Binds
    abstract fun bindLocalDatabase(
        impl: LocalDataBaseRepository
    ): LocalDBRepository
}