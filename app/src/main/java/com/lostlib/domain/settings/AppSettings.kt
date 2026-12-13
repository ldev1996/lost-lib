package com.lostlib.domain.settings

data class AppSettings(
    val igdbClientId: String = "",
    val hasIgdbClientSecret: Boolean = false
)
