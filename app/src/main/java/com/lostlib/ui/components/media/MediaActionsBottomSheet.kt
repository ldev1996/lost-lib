package com.lostlib.ui.components.media

import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.*

import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.text.input.KeyboardCapitalization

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

    val hasChanges = editedMedia != media
    val errorColor = MaterialTheme.colorScheme.error

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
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
                value = editedMedia.alias.orEmpty(),
                onValueChange = { value ->
                    editedMedia = editedMedia.copy(
                        alias = value.ifBlank { null }
                    )
                },
                label = {
                    Text("Alias")
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            ListItem(
                leadingContent = {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        expandedSection =
                            if (expandedSection == ExpandedSection.STATUS) {
                                null
                            } else {
                                ExpandedSection.STATUS
                            }
                    }
            ) {
                Text("Update status")
            }

            if (expandedSection == ExpandedSection.STATUS) {
                MediaStatus.entries.forEach { status ->
                    ListItem(
                        leadingContent = {
                            Icon(
                                imageVector = status.displayIcon,
                                contentDescription = null,
                                tint = status.displayColor
                            )
                        },
                        supportingContent = {
                            if (editedMedia.status == status) {
                                Text("Selected")
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                editedMedia = editedMedia.copy(
                                    status = status
                                )
                            }
                    ) {
                        Text(status.displayName)
                    }
                }
            }

            ListItem(
                leadingContent = {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        expandedSection =
                            if (expandedSection == ExpandedSection.RATING) {
                                null
                            } else {
                                ExpandedSection.RATING
                            }
                    }
            ) {
                Text("Update rating")
            }

            if (expandedSection == ExpandedSection.RATING) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    (1..5).forEach { rating ->
                        IconButton(
                            onClick = {
                                editedMedia = editedMedia.copy(
                                    rating = rating
                                )
                            }
                        ) {
                            val currentRating = editedMedia.rating

                            Icon(
                                imageVector = if (
                                    currentRating != null && rating <= currentRating
                                ) {
                                    Icons.Default.Star
                                } else {
                                    Icons.Default.StarBorder
                                },
                                contentDescription = "$rating stars",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                ListItem(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            editedMedia = editedMedia.copy(
                                rating = null
                            )
                        }
                ) {
                    Text("Remove rating")
                }
            }

            ListItem(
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
            ) {
                Text("Delete")
            }

            Button(
                onClick = {
                    onSave(editedMedia)
                },
                enabled = hasChanges,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Text("Save")
            }
        }
    }
}
