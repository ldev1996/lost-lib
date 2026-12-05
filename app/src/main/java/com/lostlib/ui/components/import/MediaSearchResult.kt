package com.lostlib.ui.components.import

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

import coil3.compose.AsyncImage
import com.lostlib.domain.model.Media

@Composable
fun MediaSearchResultItem(
    media: Media,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = media.coverSmallUrl ?: media.coverLargeUrl,
            contentDescription = media.name,
            modifier = Modifier.size(width = 56.dp, height = 80.dp)
        )

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = media.name,
                style = MaterialTheme.typography.bodyLarge
            )

            media.alias?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
