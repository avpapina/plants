package com.rebloom.app.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rebloom.app.data.PlantStatusFilter

@Composable
fun PlantFilterControls(
    status: PlantStatusFilter,
    onStatus: (PlantStatusFilter) -> Unit,
    rooms: List<String>,
    room: String?,
    onRoom: (String?) -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        PlantStatusFilter.entries.forEach { option ->
            FilterChip(
                selected = status == option,
                onClick = { onStatus(option) },
                label = { Text(option.label) },
                shape = MaterialTheme.shapes.large,
                colors =
                    FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Forest,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
            )
        }
    }
    if (rooms.isNotEmpty()) {
        var expanded by remember { mutableStateOf(false) }
        Box {
            OutlinedButton(onClick = { expanded = true }) {
                Text(room?.let { "Место: $it" } ?: "Все места")
                Spacer(Modifier.width(6.dp))
                Text("⌄")
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                DropdownMenuItem(
                    text = { Text("Все места") },
                    onClick = {
                        onRoom(null)
                        expanded = false
                    },
                )
                rooms.forEach { place ->
                    DropdownMenuItem(
                        text = { Text(place) },
                        onClick = {
                            onRoom(place)
                            expanded = false
                        },
                    )
                }
            }
        }
    }
}
