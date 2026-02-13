package com.yourname.movieflix.ui.screen.comments

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.yourname.movieflix.domain.model.Comment
import com.yourname.movieflix.util.UiState
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun CommentsScreen(
    onBack: () -> Unit,
    vm: CommentsViewModel = hiltViewModel()
) {
    val ui by vm.ui.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Comments") },
            navigationIcon = { TextButton(onClick = onBack) { Text("Back") } }
        )

        when (val st = ui.listState) {
            is UiState.Loading -> CenterLoading()
            is UiState.Error -> ErrorText(st.message)
            is UiState.Empty -> Text("No comments yet. Be the first!", modifier = Modifier.padding(16.dp))
            is UiState.Success -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(st.data) { c -> CommentItem(c) }
                }
            }
        }

        if (ui.sendError != null) {
            Text(
                text = ui.sendError!!,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = ui.input,
                onValueChange = vm::onInputChange,
                placeholder = { Text("Write a comment...") },
                modifier = Modifier.weight(1f),
                singleLine = false,
                maxLines = 3
            )
            Spacer(Modifier.width(8.dp))
            Button(onClick = vm::send) { Text("Send") }
        }
    }
}

@Composable
private fun CommentItem(c: Comment) {
    val df = remember { SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()) }
    Card {
        Column(modifier = Modifier.padding(12.dp)) {
            Text("User: ${c.userId.take(8)}...", style = MaterialTheme.typography.labelMedium)
            Text(df.format(Date(c.timestamp)), style = MaterialTheme.typography.labelSmall)
            Spacer(Modifier.height(6.dp))
            Text(c.text, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun CenterLoading() {
    Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun ErrorText(msg: String) {
    Text(msg, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp))
}
