package com.lostlib.data.settings

import android.content.Context
import com.lostlib.domain.settings.AppSettingsRepository

object SettingsRepositoryProvider {

    @Volatile
    private var instance: AppSettingsRepository? = null

    fun getSettingsRepository(context: Context): AppSettingsRepository {
        return instance ?: synchronized(this) {
            instance ?: DefaultAppSettingsRepository(
                settingsDataStore = SettingsDataStore(
                    context.applicationContext
                ),
                secureStorage = SecureStorage()
            ).also {
                instance = it
            }
        }
    }
}
