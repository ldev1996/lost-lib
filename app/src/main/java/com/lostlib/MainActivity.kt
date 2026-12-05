package com.lostlib

import android.os.*
import androidx.activity.*
import androidx.activity.compose.*
import androidx.core.view.WindowCompat
import android.graphics.Color

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.unit.*

import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

import com.lostlib.data.repository.*
import com.lostlib.domain.model.*
import com.lostlib.ui.components.*
import com.lostlib.ui.components.media.*
import com.lostlib.ui.components.import.ImportMediaDialog

import com.lostlib.data.provider.ProviderRegistry
import com.lostlib.data.provider.anilist.AniListAnimeProvider

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val mediaRepository = RepositoryProvider
            .getMediaRepository(this)

        val providerRegistry = ProviderRegistry().apply {
            register(AniListAnimeProvider())
        }

        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT

        WindowCompat.setDecorFitsSystemWindows(window, false)

        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme()
            ) {

                val mediaItems by produceState(
                    initialValue = emptyList<Media>(),
                    mediaRepository
                ) {
                    mediaRepository.getAll().collect {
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
                            onUpdateStatus = { status ->
                                scope.launch {
                                    mediaRepository.update(media.copy(status = status))
                                    selectedMedia = null
                                }
                            },
                            onUpdateRating = { rating ->
                                scope.launch {
                                    mediaRepository.update(media.copy(rating = rating))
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
        }
    }
}
