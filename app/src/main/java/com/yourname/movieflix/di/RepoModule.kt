package com.yourname.movieflix.di

import com.yourname.movieflix.data.repo.MoviesRepositoryImpl
import com.yourname.movieflix.domain.repo.MoviesRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepoModule {
    @Binds
    @Singleton
    abstract fun bindMoviesRepo(impl: MoviesRepositoryImpl): MoviesRepository
}
