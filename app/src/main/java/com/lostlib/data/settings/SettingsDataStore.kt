package com.lostlib.data.settings

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(
    name = "app_settings"
)

class SettingsDataStore(context: Context) {

    private val dataStore = context.settingsDataStore

    private object Keys {
        val IGDB_CLIENT_ID = stringPreferencesKey("igdb_client_id")
        val IGDB_ENCRYPTED_SECRET =
            stringPreferencesKey("igdb_encrypted_secret")
    }

    val clientId: Flow<String> = dataStore.data.map { preferences ->
        preferences[Keys.IGDB_CLIENT_ID] ?: ""
    }

    val hasIgdbClientSecret: Flow<Boolean> =
        dataStore.data.map { preferences ->
            !preferences[Keys.IGDB_ENCRYPTED_SECRET].isNullOrBlank()
        }

    suspend fun saveIgdbCredentials(
        clientId: String,
        encryptedSecret: String?
    ) {
        dataStore.edit { preferences ->
            preferences[Keys.IGDB_CLIENT_ID] = clientId

            if (encryptedSecret != null) {
                preferences[Keys.IGDB_ENCRYPTED_SECRET] = encryptedSecret
            }
        }
    }

    suspend fun getEncryptedSecret(): String? {
        return dataStore.data.first()[Keys.IGDB_ENCRYPTED_SECRET]
    }

    suspend fun clearEncryptedSecret() {
        dataStore.edit { preferences ->
            preferences.remove(Keys.IGDB_ENCRYPTED_SECRET)
        }
    }

    suspend fun clearIgdbCredentials() {
        dataStore.edit { preferences ->
            preferences.remove(Keys.IGDB_CLIENT_ID)
            preferences.remove(Keys.IGDB_ENCRYPTED_SECRET)
        }
    }
}
