package com.lostlib.ui.pages

import androidx.compose.foundation.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp

import com.lostlib.domain.settings.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
fun SettingsPage(
    settingsRepository: AppSettingsRepository,
    onBack: () -> Unit
) {
    val settings by settingsRepository
        .observeSettings()
        .collectAsState(initial = AppSettings())

    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var clientId by remember(settings.igdbClientId) {
        mutableStateOf(settings.igdbClientId)
    }

    var clientSecret by remember {
        mutableStateOf("")
    }

    val canSave = clientId.isNotBlank() &&
            (clientSecret.isNotBlank() || settings.hasIgdbClientSecret)

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            SettingsHeader(onBack = onBack)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Game providers",
                    style = MaterialTheme.typography.titleLarge
                )

                Text(
                    text = "IGDB",
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = "Configure your Twitch application credentials to enable game search.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = clientId,
                    onValueChange = { clientId = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Client ID") },
                    singleLine = true
                )

                OutlinedTextField(
                    value = clientSecret,
                    onValueChange = { clientSecret = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Client Secret") },
                    placeholder = {
                        Text(
                            if (settings.hasIgdbClientSecret) {
                                "Leave blank to keep current secret"
                            } else {
                                "Enter your Client Secret"
                            }
                        )
                    },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password
                    ),
                    singleLine = true
                )

                if (settings.hasIgdbClientSecret) {
                    Text(
                        text = "Client Secret is configured.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Button(
                    onClick = {
                        scope.launch {
                            try {
                                settingsRepository.saveIgdbCredentials(
                                    clientId = clientId,
                                    clientSecret = clientSecret.ifBlank { null }
                                )

                                clientSecret = ""
                                snackbarHostState.showSnackbar(
                                    "IGDB credentials saved."
                                )
                            } catch (exception: CancellationException) {
                                throw exception
                            } catch (exception: Exception) {
                                snackbarHostState.showSnackbar(
                                    "Unable to save IGDB credentials."
                                )
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = canSave
                ) {
                    Text("Save credentials")
                }

                OutlinedButton(
                    onClick = {
                        scope.launch {
                            try {
                                settingsRepository.clearIgdbCredentials()
                                clientId = ""
                                clientSecret = ""

                                snackbarHostState.showSnackbar(
                                    "IGDB credentials removed."
                                )
                            } catch (exception: CancellationException) {
                                throw exception
                            } catch (exception: Exception) {
                                snackbarHostState.showSnackbar(
                                    "Unable to remove IGDB credentials."
                                )
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = settings.igdbClientId.isNotBlank() ||
                            settings.hasIgdbClientSecret
                ) {
                    Text("Remove credentials")
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun SettingsHeader(
    onBack: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primaryContainer)
            .padding(horizontal = 8.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }

        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}
