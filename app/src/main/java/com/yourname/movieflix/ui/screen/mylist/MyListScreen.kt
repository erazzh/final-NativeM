package com.yourname.movieflix.ui.screen.mylist

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
fun MyListScreen(
    onBack: () -> Unit,
    onOpenDetails: (Int) -> Unit,
    vm: MyListViewModel = hiltViewModel()
) {
    val ui by vm.ui.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("My List") },
            navigationIcon = { TextButton(onClick = onBack) { Text("Back") } }
        )

        TabRow(selectedTabIndex = if (ui.tab == MyListTab.FAVORITES) 0 else 1) {
            Tab(
                selected = ui.tab == MyListTab.FAVORITES,
                onClick = { vm.selectTab(MyListTab.FAVORITES) },
                text = { Text("Favorites") }
            )
            Tab(
                selected = ui.tab == MyListTab.WATCHED,
                onClick = { vm.selectTab(MyListTab.WATCHED) },
                text = { Text("Watched") }
            )
        }

        when (val st = ui.state) {
            is UiState.Loading -> CenterLoading()

            is UiState.Empty -> Text(
                text = if (ui.tab == MyListTab.FAVORITES) "No favorites yet." else "No watched movies yet.",
                modifier = Modifier.padding(16.dp)
            )

            is UiState.Error -> ErrorRow(st.message, onRetry = vm::load)

            is UiState.Success -> {
                LazyColumn(
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(st.data) { movie ->
                        MyListRowItem(movie = movie, onOpenDetails = onOpenDetails)
                    }
                }
            }
        }
    }
}

@Composable
private fun MyListRowItem(movie: Movie, onOpenDetails: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpenDetails(movie.id) },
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
            Spacer(Modifier.height(6.dp))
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
