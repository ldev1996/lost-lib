package com.lostlib

import android.os.*
import androidx.activity.*
import androidx.activity.compose.*
import androidx.core.view.WindowCompat
import android.graphics.Color
import androidx.compose.material3.*

import com.lostlib.ui.pages.*
import com.lostlib.data.repository.*
import com.lostlib.data.provider.ProviderRegistry
import com.lostlib.data.provider.anilist.AniListAnimeProvider
import com.lostlib.data.provider.anilist.AniListMangaProvider

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val mediaRepository = RepositoryProvider
            .getMediaRepository(this)

        val providerRegistry = ProviderRegistry().apply {
            register(AniListAnimeProvider())
            register(AniListMangaProvider())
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
                LibraryPage(
                    mediaRepository = mediaRepository,
                    providerRegistry = providerRegistry
                )
            }
        }
    }
}
