package com.lostlib.data.repository

import android.content.Context
import com.lostlib.data.database.DatabaseProvider
import com.lostlib.domain.repository.MediaRepository

object RepositoryProvider {
    @Volatile
    private var mediaRepository: MediaRepository? = null

    fun getMediaRepository(context: Context): MediaRepository {
        return mediaRepository ?: synchronized(this) {
            mediaRepository ?: RoomMediaRepository(
                DatabaseProvider.getDatabase(context).mediaDao()
            ).also {
                mediaRepository = it
            }
        }
    }
}
