package com.lostlib.domain.provider

import com.lostlib.domain.model.Media
import com.lostlib.domain.model.MediaKind

interface MediaProvider {
    val id: String
    val name: String
    val kind: MediaKind

    suspend fun search(query: String): List<Media>
}
