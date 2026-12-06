package com.lostlib.ui.components.media

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp

import com.lostlib.domain.model.*
import com.lostlib.ui.extensions.*

private enum class ExpandedSection {
    STATUS,
    RATING
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaActionsBottomSheet(
    media: Media,
    onDismiss: () -> Unit,
    onSave: (Media) -> Unit,
    onDelete: () -> Unit
) {
    var editedMedia by remember(media.id) {
        mutableStateOf(media)
    }

    var expandedSection by remember {
        mutableStateOf<ExpandedSection?>(null)
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            MediaHeader(
                media = media,
                alias = editedMedia.alias.orEmpty(),
                onAliasChange = { alias ->
                    editedMedia = editedMedia.copy(
                        alias = alias.ifBlank { null }
                    )
                }
            )

            ExpandableSection(
                title = "Update status",
                icon = Icons.Default.Edit,
                expanded = expandedSection == ExpandedSection.STATUS,
                onClick = {
                    expandedSection =
                        if (expandedSection == ExpandedSection.STATUS) {
                            null
                        } else {
                            ExpandedSection.STATUS
                        }
                }
            ) {
                MediaStatusSelector(
                    selectedStatus = editedMedia.status,
                    onStatusSelected = { status ->
                        editedMedia = editedMedia.copy(status = status)
                    }
                )
            }

            ExpandableSection(
                title = "Update rating",
                icon = Icons.Default.Star,
                expanded = expandedSection == ExpandedSection.RATING,
                onClick = {
                    expandedSection =
                        if (expandedSection == ExpandedSection.RATING) {
                            null
                        } else {
                            ExpandedSection.RATING
                        }
                }
            ) {
                MediaRatingSelector(
                    rating = editedMedia.rating,
                    onRatingSelected = { rating ->
                        editedMedia = editedMedia.copy(rating = rating)
                    },
                    onRemoveRating = {
                        editedMedia = editedMedia.copy(rating = null)
                    }
                )
            }

            Button(
                onClick = { onSave(editedMedia) },
                enabled = editedMedia != media,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Save,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Save")
            }

            Button(
                onClick = onDelete,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Delete")
            }
        }
    }
}

@Composable
private fun MediaHeader(
    media: Media,
    alias: String,
    onAliasChange: (String) -> Unit
) {
    Text(
        text = media.name,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(
            horizontal = 16.dp,
            vertical = 8.dp
        )
    )

    OutlinedTextField(
        value = alias,
        onValueChange = onAliasChange,
        label = { Text("Alias") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    )
}

@Composable
private fun ExpandableSection(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    expanded: Boolean,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    ListItem(
        leadingContent = {
            Icon(
                imageVector = icon,
                contentDescription = null
            )
        },
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Text(title)
    }

    if (expanded) {
        content()
    }
}

@Composable
private fun MediaStatusSelector(
    selectedStatus: MediaStatus,
    onStatusSelected: (MediaStatus) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        MediaStatus.entries.forEach { status ->
            FilterChip(
                selected = selectedStatus == status,
                onClick = { onStatusSelected(status) },
                label = { Text(status.displayName) },
                leadingIcon = {
                    Icon(
                        imageVector = status.displayIcon,
                        contentDescription = null,
                        tint = status.displayColor
                    )
                }
            )
        }
    }
}

@Composable
private fun MediaRatingSelector(
    rating: Int?,
    onRatingSelected: (Int) -> Unit,
    onRemoveRating: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        (1..5).forEach { value ->
            IconButton(
                onClick = { onRatingSelected(value) }
            ) {
                Icon(
                    imageVector = if (rating != null && value <= rating) {
                        Icons.Default.Star
                    } else {
                        Icons.Default.StarBorder
                    },
                    contentDescription = "$value stars",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }

    ListItem(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onRemoveRating)
    ) {
        Text("Remove rating")
    }
}
