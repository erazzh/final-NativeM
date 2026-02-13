package com.yourname.movieflix.ui.screen.details

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.rememberAsyncImagePainter
import com.yourname.movieflix.domain.model.Movie
import com.yourname.movieflix.util.UiState

@Composable
fun DetailsScreen(
    onBack: () -> Unit,
    onOpenComments: (Int) -> Unit,
    vm: DetailsViewModel = hiltViewModel()
) {
    val ui by vm.ui.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Details") },
            navigationIcon = { TextButton(onClick = onBack) { Text("Back") } }
        )

        when (val st = ui.movieState) {
            is UiState.Loading -> CenterLoading()
            is UiState.Empty -> Text("Not found", modifier = Modifier.padding(16.dp))
            is UiState.Error -> ErrorRow(st.message, onRetry = vm::load)
            is UiState.Success -> {
                val movie = st.data
                DetailsContent(
                    movie = movie,
                    isFavorite = ui.isFavorite,
                    isWatched = ui.isWatched,
                    onToggleFavorite = vm::toggleFavorite,
                    onToggleWatched = vm::toggleWatched,
                    onOpenComments = { onOpenComments(movie.id) }
                )
            }
        }
    }
}

@Composable
private fun DetailsContent(
    movie: Movie,
    isFavorite: Boolean,
    isWatched: Boolean,
    onToggleFavorite: () -> Unit,
    onToggleWatched: () -> Unit,
    onOpenComments: () -> Unit
) {
    // Backdrop + overlay
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
    ) {
        Image(
            painter = rememberAsyncImagePainter(movie.backdropUrl ?: movie.posterUrl),
            contentDescription = movie.title,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f)))
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        // Poster
        Box(
            modifier = Modifier
                .size(width = 120.dp, height = 180.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.DarkGray)
        ) {
            Image(
                painter = rememberAsyncImagePainter(movie.posterUrl),
                contentDescription = movie.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(movie.title, style = MaterialTheme.typography.titleLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(6.dp))
            Text("⭐ ${"%.1f".format(movie.voteAverage)}" + (movie.releaseDate?.let { " • $it" } ?: ""))

            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(onClick = onToggleFavorite) {
                    Text(if (isFavorite) "In My List" else "Add to My List")
                }
                FilledTonalButton(onClick = onToggleWatched) {
                    Text(if (isWatched) "Watched" else "Mark Watched")
                }
            }

            Spacer(Modifier.height(10.dp))

            OutlinedButton(onClick = onOpenComments) {
                Text("Comments")
            }
        }
    }

    Text(
        text = movie.overview.ifBlank { "No overview." },
        modifier = Modifier.padding(horizontal = 12.dp),
        style = MaterialTheme.typography.bodyMedium
    )
}

@Composable
private fun CenterLoading() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun ErrorRow(msg: String, onRetry: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(msg, modifier = Modifier.weight(1f))
        TextButton(onClick = onRetry) { Text("Retry") }
    }
}
