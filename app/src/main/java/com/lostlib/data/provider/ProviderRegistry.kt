package com.lostlib.data.provider

import com.lostlib.domain.provider.MediaProvider

class ProviderRegistry {
    private val providers = linkedMapOf<String, MediaProvider>()

    fun register(provider: MediaProvider) {
        require(provider.id !in providers) {
            "A provider with ID '${provider.id}' is already registered."
        }

        providers[provider.id] = provider
    }

    fun get(id: String): MediaProvider? {
        return providers[id]
    }

    fun getAll(): List<MediaProvider> {
        return providers.values.toList()
    }
}
