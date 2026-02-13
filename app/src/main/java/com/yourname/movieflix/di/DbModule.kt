package com.yourname.movieflix.di

import android.content.Context
import androidx.room.Room
import com.yourname.movieflix.data.db.AppDb
import com.yourname.movieflix.data.db.MovieDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DbModule {

    @Provides
    @Singleton
    fun provideDb(@ApplicationContext ctx: Context): AppDb =
        Room.databaseBuilder(ctx, AppDb::class.java, "movieflix.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideMovieDao(db: AppDb): MovieDao = db.movieDao()
}
