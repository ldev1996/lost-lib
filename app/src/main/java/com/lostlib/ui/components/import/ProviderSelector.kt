package com.lostlib.ui.components.import

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.lostlib.domain.provider.MediaProvider

@Composable
fun ProviderSelector(
    providers: List<MediaProvider>,
    selectedProvider: MediaProvider?,
    enabled: Boolean = true,
    onProviderSelected: (MediaProvider) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled
        ) {
            Text(
                text = selectedProvider?.let {
                    "${it.name} (${it.kind})"
                } ?: "Select provider",
                modifier = Modifier.weight(1f)
            )
            Text("▾")
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            providers.forEach { provider ->
                DropdownMenuItem(
                    text = {
                        Text("${provider.name} (${provider.kind})")
                    },
                    onClick = {
                        expanded = false
                        onProviderSelected(provider)
                    }
                )
            }
        }
    }
}
