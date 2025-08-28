package com.example.kinovecher.application.di


import com.example.kinovecher.FakeHomepageListOfFilmCollectionsUseCase
import com.example.kinovecher.FakeLocalDBRepository
import com.example.kinovecher.homepage.domain.HomepageListOfFilmCollectionsUseCase
import com.example.kinovecher.profilefragment.data.LocalDBRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import javax.inject.Singleton


@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [AppBindsModule::class]
)
object TestHomepageModule {

    @Provides
    @Singleton
    fun provideFakeHomepageUseCase(): HomepageListOfFilmCollectionsUseCase {
        return FakeHomepageListOfFilmCollectionsUseCase()
    }

    @Provides
    @Singleton
    fun provideFakeLocalDatabase(): LocalDBRepository {
        return FakeLocalDBRepository()
    }
}