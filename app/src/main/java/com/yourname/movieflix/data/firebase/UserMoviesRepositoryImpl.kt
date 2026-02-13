package com.yourname.movieflix.data.firebase

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.yourname.movieflix.domain.repo.UserMoviesRepository
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class UserMoviesRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth,
    private val db: FirebaseDatabase
) : UserMoviesRepository {

    private fun uid(): String = auth.currentUser?.uid ?: error("Not authenticated")

    private fun favRef(movieId: Int) =
        db.reference.child("users").child(uid()).child("favorites").child(movieId.toString())

    private fun watchedRef(movieId: Int) =
        db.reference.child("users").child(uid()).child("watched").child(movieId.toString())

    override suspend fun isFavorite(movieId: Int): Boolean {
        val snap = favRef(movieId).get().await()
        return snap.exists()
    }

    override suspend fun isWatched(movieId: Int): Boolean {
        val snap = watchedRef(movieId).get().await()
        return snap.exists()
    }

    override suspend fun toggleFavorite(movieId: Int): Boolean {
        val ref = favRef(movieId)
        val exists = ref.get().await().exists()
        if (exists) ref.removeValue().await() else ref.setValue(true).await()
        return !exists
    }

    override suspend fun toggleWatched(movieId: Int): Boolean {
        val ref = watchedRef(movieId)
        val exists = ref.get().await().exists()
        if (exists) ref.removeValue().await() else ref.setValue(true).await()
        return !exists
    }
    override suspend fun getFavoriteIds(): List<Int> {
        val snap = db.reference.child("users").child(uid()).child("favorites").get().await()
        return snap.children.mapNotNull { it.key?.toIntOrNull() }
    }

    override suspend fun getWatchedIds(): List<Int> {
        val snap = db.reference.child("users").child(uid()).child("watched").get().await()
        return snap.children.mapNotNull { it.key?.toIntOrNull() }
    }

}
