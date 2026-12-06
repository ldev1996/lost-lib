package com.lostlib.ui.components

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*

import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.unit.dp

import com.lostlib.domain.model.*
import com.lostlib.ui.extensions.*

@Composable
fun MediaFilterBar(
    filter: MediaFilter,
    onFilterChange: (MediaFilter) -> Unit
) {
    val hasActiveFilters =
        filter.query.isNotBlank() ||
                filter.kinds.isNotEmpty() ||
                filter.statuses.isNotEmpty() ||
                filter.ratings.isNotEmpty() ||
                filter.unrated

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = filter.query,
            onValueChange = {
                onFilterChange(filter.copy(query = it))
            },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text("Search by name or alias")
            },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = null)
            },
            trailingIcon = {
                if (filter.query.isNotEmpty()) {
                    IconButton(
                        onClick = {
                            onFilterChange(filter.copy(query = ""))
                        }
                    ) {
                        Icon(
                            Icons.Default.Clear,
                            contentDescription = "Clear search"
                        )
                    }
                }
            },
            singleLine = true
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MediaKind.entries.forEach { kind ->
                FilterChip(
                    selected = kind in filter.kinds,
                    onClick = {
                        onFilterChange(
                            filter.copy(kinds = filter.kinds.toggle(kind))
                        )
                    },
                    label = {
                        Text(kind.name)
                    }
                )
            }

            MediaStatus.entries.forEach { status ->
                FilterChip(
                    selected = status in filter.statuses,
                    onClick = {
                        onFilterChange(
                            filter.copy(
                                statuses = filter.statuses.toggle(status)
                            )
                        )
                    },
                    label = {
                        Text(status.displayName)
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = status.displayIcon,
                            contentDescription = null,
                            tint = status.displayColor
                        )
                    }
                )
            }

            (1..5).forEach { rating ->
                FilterChip(
                    selected = rating in filter.ratings,
                    onClick = {
                        onFilterChange(
                            filter.copy(
                                ratings = filter.ratings.toggle(rating)
                            )
                        )
                    },
                    label = {
                        Text("${rating}★")
                    }
                )
            }

            FilterChip(
                selected = filter.unrated,
                onClick = {
                    onFilterChange(filter.copy(unrated = !filter.unrated))
                },
                label = {
                    Text("Unrated")
                }
            )

            if (hasActiveFilters) {
                TextButton(
                    onClick = {
                        onFilterChange(MediaFilter())
                    }
                ) {
                    Text("Clear")
                }
            }
        }
    }
}

private fun <T> Set<T>.toggle(value: T): Set<T> {
    return if (value in this) this - value else this + value
}
