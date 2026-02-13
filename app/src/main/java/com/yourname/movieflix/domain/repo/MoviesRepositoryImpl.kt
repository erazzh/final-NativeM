package com.yourname.movieflix.data.repo

import com.yourname.movieflix.data.api.TmdbApi
import com.yourname.movieflix.data.db.MovieDao
import com.yourname.movieflix.data.mapper.toDomain
import com.yourname.movieflix.data.mapper.toEntity
import com.yourname.movieflix.domain.model.Movie
import com.yourname.movieflix.domain.repo.MoviesRepository
import javax.inject.Inject

class MoviesRepositoryImpl @Inject constructor(
    private val api: TmdbApi,
    private val dao: MovieDao
) : MoviesRepository {

    override suspend fun getPopular(page: Int): List<Movie> {
        val now = System.currentTimeMillis()
        val res = api.getPopular(page)
        val list = (res.results ?: emptyList())
        dao.upsertAll(list.map { it.toEntity(now) })
        return list.map { it.toDomain() }
    }

    override suspend fun getTopRated(page: Int): List<Movie> {
        val now = System.currentTimeMillis()
        val res = api.getTopRated(page)
        val list = (res.results ?: emptyList())
        dao.upsertAll(list.map { it.toEntity(now) })
        return list.map { it.toDomain() }
    }

    override suspend fun getUpcoming(page: Int): List<Movie> {
        val now = System.currentTimeMillis()
        val res = api.getUpcoming(page)
        val list = (res.results ?: emptyList())
        dao.upsertAll(list.map { it.toEntity(now) })
        return list.map { it.toDomain() }
    }

    override suspend fun getMovieDetails(id: Int): Movie? {
        // Сначала пробуем кэш
        dao.getById(id)?.let { return it.toDomain() }

        // Потом сеть + сохранить
        val now = System.currentTimeMillis()
        val dto = api.getMovieDetails(id)
        dao.upsertAll(listOf(dto.toEntity(now)))
        return dto.toDomain()
    }

    override suspend fun getCachedFallback(limit: Int): List<Movie> =
        dao.latest(limit).map { it.toDomain() }

    override suspend fun searchMovies(query: String, page: Int): List<Movie> {
        val now = System.currentTimeMillis()
        val res = api.searchMovies(query = query, page = page)
        val list = (res.results ?: emptyList())
        dao.upsertAll(list.map { it.toEntity(now) })
        return list.map { it.toDomain() }
    }

}
