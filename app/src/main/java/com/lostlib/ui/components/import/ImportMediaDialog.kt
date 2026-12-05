package com.lostlib.ui.components.import

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.lostlib.domain.model.Media
import com.lostlib.domain.provider.MediaProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
fun ImportMediaDialog(
    providers: List<MediaProvider>,
    onDismiss: () -> Unit,
    onImport: suspend (Media) -> Unit
) {
    val scope = rememberCoroutineScope()

    var selectedProvider by remember {
        mutableStateOf(providers.firstOrNull())
    }
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<Media>>(emptyList()) }
    var hasSearched by remember { mutableStateOf(false) }
    var isSearching by remember { mutableStateOf(false) }
    var isImporting by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = {
            if (!isImporting) onDismiss()
        }
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Import media",
                    style = MaterialTheme.typography.headlineSmall
                )

                ProviderSelector(
                    providers = providers,
                    selectedProvider = selectedProvider,
                    enabled = !isSearching && !isImporting,
                    onProviderSelected = {
                        selectedProvider = it
                        results = emptyList()
                        hasSearched = false
                        error = null
                    }
                )

                MediaSearchField(
                    query = query,
                    onQueryChange = {
                        query = it
                        results = emptyList()
                        hasSearched = false
                        error = null
                    },
                    onSearch = {
                        val provider = selectedProvider ?: return@MediaSearchField

                        scope.launch {
                            isSearching = true
                            hasSearched = true
                            error = null
                            results = emptyList()

                            try {
                                results = provider.search(query)
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                error = e.message ?: "Search failed."
                            } finally {
                                isSearching = false
                            }
                        }
                    },
                    isSearching = isSearching,
                    enabled = !isImporting
                )

                error?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                MediaSearchResults(
                    results = results,
                    hasSearched = hasSearched,
                    isSearching = isSearching,
                    isImporting = isImporting,
                    onMediaClick = { media ->
                        scope.launch {
                            isImporting = true
                            error = null

                            try {
                                onImport(media)
                                onDismiss()
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                error = e.message ?: "Import failed."
                            } finally {
                                isImporting = false
                            }
                        }
                    }
                )

                if (isImporting) {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.End),
                    enabled = !isImporting
                ) {
                    Text("Cancel")
                }
            }
        }
    }
}
