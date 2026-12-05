package com.lostlib.ui.components.media

import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material3.ExperimentalMaterial3Api

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

import com.lostlib.domain.model.Media

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaActionsBottomSheet(
    media: Media,
    onDismiss: () -> Unit,
    onDelete: () -> Unit
) {
    val errorColor = MaterialTheme.colorScheme.error

    ModalBottomSheet(
        onDismissRequest = onDismiss
    ) {
        Text(
            text = media.name,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        ListItem(
            headlineContent = {
                Text("Delete")
            },
            leadingContent = {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = null
                )
            },
            colors = ListItemDefaults.colors(
                headlineColor = errorColor,
                leadingIconColor = errorColor
            ),
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    onDelete()
                }
        )
    }
}
