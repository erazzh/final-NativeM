package com.yourname.movieflix.domain.repo

import com.yourname.movieflix.domain.model.Movie

interface MoviesRepository {
    suspend fun getPopular(page: Int): List<Movie>
    suspend fun getTopRated(page: Int): List<Movie>
    suspend fun getUpcoming(page: Int): List<Movie>

    suspend fun getMovieDetails(id: Int): Movie?
    suspend fun getCachedFallback(limit: Int = 60): List<Movie>

    suspend fun searchMovies(query: String, page: Int): List<Movie>

}
