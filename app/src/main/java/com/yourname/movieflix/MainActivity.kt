package com.yourname.movieflix

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.google.firebase.database.FirebaseDatabase
import dagger.hilt.android.AndroidEntryPoint
import com.yourname.movieflix.ui.navigation.MovieFlixRoot
import com.yourname.movieflix.ui.theme.MovieFlixTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Firebase quick test
        FirebaseDatabase.getInstance().reference.child("test").setValue("hello")

        val db = com.google.firebase.database.FirebaseDatabase.getInstance()
        db.reference.child("test").setValue("hello firebase")
            .addOnSuccessListener { android.util.Log.d("FB_TEST", "WRITE OK") }
            .addOnFailureListener { e -> android.util.Log.e("FB_TEST", "WRITE FAIL", e) }

        enableEdgeToEdge()
        setContent {
            MovieFlixTheme {
                MovieFlixRoot()
            }
        }
    }
}
