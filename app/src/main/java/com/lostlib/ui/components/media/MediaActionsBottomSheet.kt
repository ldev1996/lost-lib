package com.lostlib.ui.components.media

import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.*

import androidx.compose.runtime.*
import androidx.compose.ui.*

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
    onUpdateStatus: (MediaStatus) -> Unit,
    onUpdateRating: (Int?) -> Unit,
    onDelete: () -> Unit
) {
    var expandedSection by remember {
        mutableStateOf<ExpandedSection?>(null)
    }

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
                            if (media.status == status) {
                                Text("Current status")
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onUpdateStatus(status)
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
                                onUpdateRating(rating)
                            }
                        ) {
                            Icon(
                                imageVector = if (
                                    media.rating != null &&
                                    rating <= media.rating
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
                            onUpdateRating(null)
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
        }
    }
}
