package com.lostlib

import android.os.*

import androidx.activity.*
import androidx.activity.compose.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.ui.*
import androidx.compose.ui.unit.*

import com.lostlib.domain.model.*
import com.lostlib.ui.components.*

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                Surface {
                    val frieren = Media(
                        kind = MediaKind.ANIME,
                        name = "Sousou no Frieren",
                        coverUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx154587-qQTzQnEJJ3oB.jpg",
                        rating = 5
                    )

                    val bocchi = Media(
                        kind = MediaKind.ANIME,
                        name = "Bocchi the Rock!",
                        coverUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx130003-HTDmeL4RGeJ4.png",
                        rating = 4,
                        alias = "Guitar Hero (Bocchi)"
                    )

                    val mediaItems = listOf(frieren, bocchi)

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .safeDrawingPadding()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            Text(
                                text = "Lost Lib",
                                style = MaterialTheme.typography.headlineMedium
                            )
                        }

                        items(mediaItems) { media ->
                            MediaCard(media = media)
                        }
                    }
                }
            }
        }
    }
}
