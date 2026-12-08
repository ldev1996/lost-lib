package com.lostlib.ui.pages

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

import com.lostlib.data.provider.ProviderRegistry
import com.lostlib.domain.model.Media
import com.lostlib.domain.model.MediaFilter
import com.lostlib.domain.repository.MediaRepository
import com.lostlib.ui.components.LibraryHeader
import com.lostlib.ui.components.MediaFilterBar
import com.lostlib.ui.components.import.ImportMediaDialog
import com.lostlib.ui.components.media.MediaActionsBottomSheet
import com.lostlib.ui.components.media.MediaCard

import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

@Composable
fun LibraryPage(
    mediaRepository: MediaRepository,
    providerRegistry: ProviderRegistry,
    onSettingsClick: () -> Unit
) {
    var mediaFilter by remember {
        mutableStateOf(MediaFilter())
    }

    val mediaItems by produceState(
        initialValue = emptyList<Media>(),
        mediaRepository,
        mediaFilter
    ) {
        mediaRepository.search(mediaFilter).collect {
            value = it
        }
    }

    var showImportDialog by remember {
        mutableStateOf(false)
    }

    var selectedMedia by remember {
        mutableStateOf<Media?>(null)
    }

    val scope = rememberCoroutineScope()

    Column {
        LibraryHeader(
            onImportClick = {
                showImportDialog = true
            },
            onSettingsClick = onSettingsClick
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
