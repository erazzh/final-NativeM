package com.yourname.movieflix.data.firebase

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import com.yourname.movieflix.domain.model.Comment
import com.yourname.movieflix.domain.repo.CommentsRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class CommentsRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth,
    private val db: FirebaseDatabase
) : CommentsRepository {

    private fun commentsRef(movieId: Int) =
        db.reference.child("comments").child(movieId.toString())

    override fun observeComments(movieId: Int): Flow<List<Comment>> = callbackFlow {
        val ref = commentsRef(movieId)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = snapshot.children.mapNotNull { snap ->
                    val id = snap.key ?: return@mapNotNull null
                    val userId = snap.child("userId").getValue(String::class.java) ?: ""
                    val text = snap.child("text").getValue(String::class.java) ?: ""
                    val ts = snap.child("timestamp").getValue(Long::class.java) ?: 0L
                    Comment(id = id, movieId = movieId, userId = userId, text = text, timestamp = ts)
                }.sortedByDescending { it.timestamp }
                trySend(list)
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    override suspend fun sendComment(movieId: Int, text: String) {
        val uid = auth.currentUser?.uid ?: error("Not authenticated")
        val trimmed = text.trim()
        require(trimmed.isNotEmpty()) { "Empty comment" }
        require(trimmed.length <= 300) { "Too long" }

        val ref = commentsRef(movieId).push()
        val payload = mapOf(
            "userId" to uid,
            "text" to trimmed,
            "timestamp" to System.currentTimeMillis()
        )
        ref.setValue(payload).await()
    }
}
