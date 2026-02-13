package com.yourname.movieflix.di

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.yourname.movieflix.data.firebase.UserMoviesRepositoryImpl
import com.yourname.movieflix.domain.repo.UserMoviesRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import com.yourname.movieflix.data.firebase.CommentsRepositoryImpl
import com.yourname.movieflix.domain.repo.CommentsRepository
@Module
@InstallIn(SingletonComponent::class)
object FirebaseModule {

    @Provides @Singleton
    fun provideAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides @Singleton
    fun provideDb(): FirebaseDatabase = FirebaseDatabase.getInstance()

    @Provides @Singleton
    fun provideUserMoviesRepo(
        auth: FirebaseAuth,
        db: FirebaseDatabase
    ): UserMoviesRepository = UserMoviesRepositoryImpl(auth, db)

    @Provides @Singleton
    fun provideCommentsRepo(auth: FirebaseAuth, db: FirebaseDatabase): CommentsRepository =
        CommentsRepositoryImpl(auth, db)

}
