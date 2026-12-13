package com.lostlib

import android.graphics.Color
import android.os.Bundle

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat

import com.lostlib.data.provider.ProviderRegistry
import com.lostlib.data.provider.anilist.AniListAnimeProvider
import com.lostlib.data.provider.anilist.AniListMangaProvider
import com.lostlib.data.provider.igdb.IGDBGameProvider

import com.lostlib.data.repository.RepositoryProvider
import com.lostlib.domain.repository.MediaRepository
import com.lostlib.ui.pages.*

import com.lostlib.data.settings.SettingsRepositoryProvider
import com.lostlib.domain.settings.AppSettingsRepository
import com.lostlib.domain.settings.AppSettings

enum class AppPage {
    LIBRARY,
    SETTINGS
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        configureSystemBars()

        val mediaRepository = RepositoryProvider
            .getMediaRepository(this)

        val settingsRepository = SettingsRepositoryProvider
            .getSettingsRepository(this)

        setContent {
            LostLibApp(
                mediaRepository = mediaRepository,
                settingsRepository = settingsRepository
            )
        }
    }

    private fun configureSystemBars() {
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT

        WindowCompat.setDecorFitsSystemWindows(window, false)

        WindowCompat.getInsetsController(
            window,
            window.decorView
        ).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }
    }

    private fun createProviderRegistry(): ProviderRegistry {
        return ProviderRegistry().apply {
            register(AniListAnimeProvider())
            register(AniListMangaProvider())
        }
    }
}

@Composable
private fun LostLibApp(
    mediaRepository: MediaRepository,
    settingsRepository: AppSettingsRepository
) {
    val settings by settingsRepository
        .observeSettings()
        .collectAsState(initial = AppSettings())

    val providerRegistry = remember(
        settings.igdbClientId,
        settings.hasIgdbClientSecret
    ) {
        ProviderRegistry().apply {
            register(AniListAnimeProvider())
            register(AniListMangaProvider())

            if (
                settings.igdbClientId.isNotBlank() &&
                settings.hasIgdbClientSecret
            ) {
                register(IGDBGameProvider(settingsRepository))
            }
        }
    }

    var currentPage by remember {
        mutableStateOf(AppPage.LIBRARY)
    }

    MaterialTheme(
        colorScheme = darkColorScheme()
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
            ) {
                when (currentPage) {
                    AppPage.LIBRARY -> LibraryPage(
                        mediaRepository = mediaRepository,
                        providerRegistry = providerRegistry,
                        onSettingsClick = {
                            currentPage = AppPage.SETTINGS
                        }
                    )

                    AppPage.SETTINGS -> SettingsPage(
                        settingsRepository = settingsRepository,
                        onBack = {
                            currentPage = AppPage.LIBRARY
                        }
                    )
                }
            }
        }
    }
}
