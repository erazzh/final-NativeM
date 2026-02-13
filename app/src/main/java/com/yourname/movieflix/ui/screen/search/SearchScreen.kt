package com.yourname.movieflix.ui.screen.search

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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

@Composable
fun SearchScreen(
    onBack: () -> Unit,
    onOpenDetails: (Int) -> Unit,
    vm: SearchViewModel = hiltViewModel()
) {
    val ui by vm.ui.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {

        TopAppBar(
            title = { Text("Search") },
            navigationIcon = {
                TextButton(onClick = onBack) { Text("Back") }
            }
        )

        OutlinedTextField(
            value = ui.query,
            onValueChange = vm::onQueryChange,
            placeholder = { Text("Search movies...") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        )

        when (val st = ui.state) {
            is UiState.Empty -> {
                Text(
                    text = if (ui.query.trim().isEmpty()) "Type to search" else "No results",
                    modifier = Modifier.padding(16.dp)
                )
            }

            is UiState.Loading -> {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.Center
                ) { CircularProgressIndicator() }
            }

            is UiState.Error -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(st.message, modifier = Modifier.weight(1f))
                    TextButton(onClick = vm::retry) { Text("Retry") }
                }
            }

            is UiState.Success -> {
                val items = st.data
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(items) { index, movie ->
                        // pagination: когда дошли до конца списка — подгружаем следующую страницу
                        if (index == items.lastIndex) {
                            LaunchedEffect(items.size) { vm.loadNextPage() }
                        }
                        SearchRowItem(movie = movie, onOpenDetails = onOpenDetails)
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchRowItem(movie: Movie, onOpenDetails: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpenDetails(movie.id) }
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(width = 90.dp, height = 130.dp)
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

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = movie.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "⭐ ${"%.1f".format(movie.voteAverage)}" +
                        (movie.releaseDate?.let { " • $it" } ?: ""),
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = movie.overview.ifBlank { "No overview." },
                style = MaterialTheme.typography.bodySmall,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
