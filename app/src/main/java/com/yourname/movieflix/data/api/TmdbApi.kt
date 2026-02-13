package com.yourname.movieflix.data.api

import com.yourname.movieflix.data.api.dto.MovieDto
import com.yourname.movieflix.data.api.dto.MoviesPageDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TmdbApi {

    @GET("movie/popular")
    suspend fun getPopular(@Query("page") page: Int): MoviesPageDto

    @GET("movie/top_rated")
    suspend fun getTopRated(@Query("page") page: Int): MoviesPageDto

    @GET("movie/upcoming")
    suspend fun getUpcoming(@Query("page") page: Int): MoviesPageDto

    @GET("search/movie")
    suspend fun searchMovies(
        @Query("query") query: String,
        @Query("page") page: Int
    ): MoviesPageDto

    @GET("movie/{id}")
    suspend fun getMovieDetails(@Path("id") id: Int): MovieDto
}
