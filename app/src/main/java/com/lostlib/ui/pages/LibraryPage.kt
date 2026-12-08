package com.lostlib.ui.pages

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.unit.*

import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

import com.lostlib.data.repository.*
import com.lostlib.data.provider.ProviderRegistry
import com.lostlib.domain.repository.MediaRepository
import com.lostlib.domain.model.*
import com.lostlib.ui.components.*
import com.lostlib.ui.components.media.*
import com.lostlib.ui.components.import.ImportMediaDialog

@Composable
fun LibraryPage(
    mediaRepository: MediaRepository,
    providerRegistry: ProviderRegistry
) {
    var mediaFilter by remember { mutableStateOf(MediaFilter()) }

    val mediaItems by produceState(
        initialValue = emptyList<Media>(),
        mediaRepository,
        mediaFilter
    ) {
        mediaRepository.search(mediaFilter).collect {
            value = it
        }
    }

    var showImportDialog by remember { mutableStateOf(false) }
    var selectedMedia by remember { mutableStateOf<Media?>(null) }

    val scope = rememberCoroutineScope()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            LibraryHeader(
                onImportClick = {
                    showImportDialog = true
                }
            )

            MediaFilterBar(
                filter = mediaFilter,
                onFilterChange = {
                    mediaFilter = it
                }
            )

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                items(mediaItems) { media ->
                    MediaCard(
                        media = media,
                        onLongPress = {
                            selectedMedia = media
                        }
                    )
                }
            }
        }

        if (showImportDialog) {
            ImportMediaDialog(
                providers = providerRegistry.getAll(),
                onDismiss = {
                    showImportDialog = false
                },
                onImport = { media ->
                    mediaRepository.insert(media)
                }
            )
        }

        selectedMedia?.let { media ->
            MediaActionsBottomSheet(
                media = media,
                onDismiss = {
                    selectedMedia = null
                },
                onSave = { updatedMedia ->
                    scope.launch {
                        mediaRepository.update(updatedMedia)
                        selectedMedia = null
                    }
                },
                onDelete = {
                    scope.launch {
                        mediaRepository.delete(media)
                        selectedMedia = null
                    }
                }
            )
        }
    }
}
