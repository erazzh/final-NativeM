package com.yourname.movieflix

import com.yourname.movieflix.data.api.dto.MovieDto
import com.yourname.movieflix.data.mapper.toEntity
import org.junit.Assert.*
import org.junit.Test

class MovieMapperTest {

    @Test
    fun `MovieDto toEntity fills defaults`() {
        val dto = MovieDto(
            id = 1,
            title = null,
            overview = null,
            posterPath = "/p.jpg",
            backdropPath = null,
            voteAverage = null,
            releaseDate = null
        )

        val entity = dto.toEntity(now = 123L)

        assertEquals(1, entity.id)
        assertEquals("", entity.title)
        assertEquals("", entity.overview)
        assertEquals("/p.jpg", entity.posterPath)
        assertNull(entity.backdropPath)
        assertEquals(0.0, entity.voteAverage, 0.0)
        assertNull(entity.releaseDate)
        assertEquals(123L, entity.cachedAt)
    }
}
