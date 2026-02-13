package com.yourname.movieflix.domain.repo

interface UserMoviesRepository {
    suspend fun toggleFavorite(movieId: Int): Boolean // returns isFavorite after toggle
    suspend fun toggleWatched(movieId: Int): Boolean  // returns isWatched after toggle
    suspend fun isFavorite(movieId: Int): Boolean
    suspend fun isWatched(movieId: Int): Boolean
    suspend fun getFavoriteIds(): List<Int>
    suspend fun getWatchedIds(): List<Int>

}
