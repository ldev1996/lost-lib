package com.lostlib.data.settings

import com.lostlib.domain.settings.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class DefaultAppSettingsRepository(
    private val settingsDataStore: SettingsDataStore,
    private val secureStorage: SecureStorage
) : AppSettingsRepository {

    override fun observeSettings(): Flow<AppSettings> {
        return combine(
            settingsDataStore.clientId,
            settingsDataStore.hasIgdbClientSecret
        ) { clientId, hasSecret ->
            AppSettings(
                igdbClientId = clientId,
                hasIgdbClientSecret = hasSecret
            )
        }
    }

    override suspend fun saveIgdbCredentials(
        clientId: String,
        clientSecret: String?
    ) {
        require(clientId.isNotBlank()) {
            "Client ID cannot be blank."
        }

        val encryptedSecret = clientSecret
            ?.takeIf { it.isNotBlank() }
            ?.let(secureStorage::encrypt)

        settingsDataStore.saveIgdbCredentials(
            clientId = clientId.trim(),
            encryptedSecret = encryptedSecret
        )
    }

    override suspend fun getIgdbClientSecret(): String? {
        val encryptedSecret = settingsDataStore.getEncryptedSecret()
            ?: return null

        return try {
            secureStorage.decrypt(encryptedSecret)
        } catch (exception: Exception) {
            settingsDataStore.clearEncryptedSecret()

            throw IllegalStateException(
                "Stored IGDB credentials could not be decrypted.",
                exception
            )
        }
    }

    override suspend fun clearIgdbCredentials() {
        settingsDataStore.clearIgdbCredentials()
    }
}
