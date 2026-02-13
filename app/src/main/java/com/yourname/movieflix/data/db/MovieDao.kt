package com.yourname.movieflix.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface MovieDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<MovieEntity>)

    @Query("SELECT * FROM movies WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): MovieEntity?

    // Простая offline выдача: последние закэшированные
    @Query("SELECT * FROM movies ORDER BY cachedAt DESC LIMIT :limit")
    suspend fun latest(limit: Int): List<MovieEntity>

    // Опционально: очистка старого кэша
    @Query("DELETE FROM movies WHERE cachedAt < :olderThan")
    suspend fun deleteOlderThan(olderThan: Long)
}
