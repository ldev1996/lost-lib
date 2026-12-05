package com.lostlib.ui.components.import

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lostlib.domain.model.Media

@Composable
fun MediaSearchResults(
    results: List<Media>,
    hasSearched: Boolean,
    isSearching: Boolean,
    isImporting: Boolean,
    onMediaClick: (Media) -> Unit
) {
    if (results.isNotEmpty()) {
        HorizontalDivider()

        LazyColumn(
            modifier = Modifier.heightIn(max = 300.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(results) { media ->
                MediaSearchResultItem(
                    media = media,
                    enabled = !isImporting,
                    onClick = { onMediaClick(media) }
                )
            }
        }
    } else if (hasSearched && !isSearching) {
        Text(
            text = "No results.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
