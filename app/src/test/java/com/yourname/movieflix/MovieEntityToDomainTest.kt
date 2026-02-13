package com.yourname.movieflix

import com.yourname.movieflix.data.db.MovieEntity
import com.yourname.movieflix.data.mapper.toDomain
import org.junit.Assert.*
import org.junit.Test

class MovieEntityToDomainTest {

    @Test
    fun `MovieEntity toDomain builds poster and backdrop URLs`() {
        val entity = MovieEntity(
            id = 7,
            title = "A",
            overview = "B",
            posterPath = "/poster.png",
            backdropPath = "/back.png",
            voteAverage = 8.5,
            releaseDate = "2025-01-01",
            cachedAt = 1L
        )

        val movie = entity.toDomain()

        assertTrue(movie.posterUrl!!.contains("image.tmdb.org"))
        assertTrue(movie.posterUrl!!.contains("w500"))
        assertTrue(movie.posterUrl!!.endsWith("/poster.png"))

        assertTrue(movie.backdropUrl!!.contains("w780"))
        assertTrue(movie.backdropUrl!!.endsWith("/back.png"))
    }
}
