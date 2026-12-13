package com.lostlib.domain.settings

import kotlinx.coroutines.flow.Flow

interface AppSettingsRepository {
    fun observeSettings(): Flow<AppSettings>

    suspend fun saveIgdbCredentials(
        clientId: String,
        clientSecret: String?
    )

    suspend fun getIgdbClientSecret(): String?

    suspend fun clearIgdbCredentials()
}
