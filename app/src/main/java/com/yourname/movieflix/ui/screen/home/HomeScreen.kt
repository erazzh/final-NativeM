package com.yourname.movieflix.ui.screen.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.rememberAsyncImagePainter
import com.yourname.movieflix.domain.model.Movie
import com.yourname.movieflix.util.UiState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Text
import androidx.compose.material.icons.filled.List


@Composable
fun HomeScreen(
    onOpenDetails: (Int) -> Unit,
    onOpenSearch: () -> Unit,
    onLogout: () -> Unit,
    onOpenMyList: () -> Unit,
    vm: HomeViewModel = hiltViewModel()
) {
    val ui by vm.ui.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {

        TopAppBar(
            title = { Text("MovieFlix") },
            actions = {
                IconButton(onClick = onOpenSearch) {
                    Icon(Icons.Filled.Search, contentDescription = "Search")
                }
                IconButton(onClick = onLogout) {
                    Icon(Icons.Filled.ExitToApp, contentDescription = "Logout")
                }
                IconButton(onClick = onOpenMyList) {
                    Icon(Icons.Default.List, contentDescription = "My List")
                }
            }
        )


        // Hero banner
        HeroBanner(movie = ui.hero, onOpenDetails = onOpenDetails)

        // Rows
        SectionRow(
            title = ui.popular.title,
            state = ui.popular.state,
            onEndReached = { vm.loadPopular(reset = false) },
            onRetry = { vm.loadPopular(reset = true) },
            onOpenDetails = onOpenDetails
        )

        SectionRow(
            title = ui.topRated.title,
            state = ui.topRated.state,
            onEndReached = { vm.loadTopRated(reset = false) },
            onRetry = { vm.loadTopRated(reset = true) },
            onOpenDetails = onOpenDetails
        )

        SectionRow(
            title = ui.upcoming.title,
            state = ui.upcoming.state,
            onEndReached = { vm.loadUpcoming(reset = false) },
            onRetry = { vm.loadUpcoming(reset = true) },
            onOpenDetails = onOpenDetails
        )
    }
}

@Composable
private fun HeroBanner(movie: Movie?, onOpenDetails: (Int) -> Unit) {
    if (movie == null) return
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(190.dp)
            .clickable { onOpenDetails(movie.id) }
    ) {
        Image(
            painter = rememberAsyncImagePainter(movie.backdropUrl ?: movie.posterUrl),
            contentDescription = movie.title,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.35f))
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp)
        ) {
            Text(
                text = movie.title,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "⭐ ${"%.1f".format(movie.voteAverage)}",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White
            )
        }
    }
}

@Composable
private fun SectionRow(
    title: String,
    state: UiState<List<Movie>>,
    onEndReached: () -> Unit,
    onRetry: () -> Unit,
    onOpenDetails: (Int) -> Unit
) {
    Column(modifier = Modifier.padding(top = 12.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        when (state) {
            is UiState.Loading -> {
                Row(modifier = Modifier.padding(12.dp)) {
                    CircularProgressIndicator()
                }
            }
            is UiState.Error -> {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(state.message, modifier = Modifier.weight(1f))
                    TextButton(onClick = onRetry) { Text("Retry") }
                }
            }
            is UiState.Empty -> {
                Text("Nothing here", modifier = Modifier.padding(12.dp))
            }
            is UiState.Success -> {
                val items = state.data
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(items.size) { idx ->
                        val m = items[idx]
                        if (idx == items.lastIndex) {
                            // когда дошли до конца списка — подгружаем следующую страницу
                            LaunchedEffect(items.size) { onEndReached() }
                        }
                        PosterCard(movie = m, onOpenDetails = onOpenDetails)
                    }
                }
            }
        }
    }
}

@Composable
private fun PosterCard(movie: Movie, onOpenDetails: (Int) -> Unit) {
    Column(
        modifier = Modifier
            .width(110.dp)
            .clickable { onOpenDetails(movie.id) }
    ) {
        Box(
            modifier = Modifier
                .height(165.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color.DarkGray)
        ) {
            Image(
                painter = rememberAsyncImagePainter(movie.posterUrl),
                contentDescription = movie.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = movie.title,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(horizontal = 2.dp)
        )
    }
}
