package com.rebloom.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rebloom.app.data.Plant
import com.rebloom.app.data.WateringRecord
import java.time.LocalDate

@Composable
fun PlantDetailsScreen(
    plant: Plant,
    records: List<WateringRecord>,
    today: LocalDate,
    onWater: () -> Unit,
    onEdit: () -> Unit,
) {
    val history = records.filter { it.plantId == plant.id }
    val wateredToday = plant.lastWatered == today.toString()
    var confirmEarly by rememberSaveable { mutableStateOf(false) }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    PlantPhoto(plant.photoUri, Modifier.fillMaxWidth().height(204.dp))
                    Column(
                        Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(plant.name, style = MaterialTheme.typography.headlineMedium)
                        val subtitle = listOf(plant.species, plant.room).filter { it.isNotBlank() }.joinToString(" · ")
                        if (subtitle.isNotBlank()) Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        DueLabel(plant, today)
                    }
                }
            }
        }
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Расписание полива", style = MaterialTheme.typography.titleMedium)
                    DetailValue("Интервал", "${plant.intervalDays} дн.")
                    DetailValue("Ближайшая дата", formatDate(plant.nextWatering))
                    DetailValue("Последний полив", plant.lastWatered?.let(::formatDate) ?: "Не отмечен")
                    Button(
                        onClick = {
                            if (LocalDate.parse(plant.nextWatering).isAfter(today)) confirmEarly = true else onWater()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !wateredToday,
                    ) {
                        Text(if (wateredToday) "Сегодня уже полито" else "Отметить полив")
                    }
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Lavender), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "Заметки по уходу",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                    Text(
                        plant.notes.ifBlank { "Заметок пока нет." },
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                }
            }
            OutlinedButton(onClick = onEdit, modifier = Modifier.fillMaxWidth()) { Text("Редактировать растение") }
        }
        item {
            HorizontalDivider()
            SectionTitle("История полива")
            Text("Всего отмечено: ${history.size}", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (history.isEmpty()) item { EmptyMessage("Поливов пока нет", "После отметки полива здесь появится дата.") }
        items(history, key = { it.date }) { record ->
            Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(formatDate(record.date))
                Text("Полито", color = MaterialTheme.colorScheme.primary)
            }
            HorizontalDivider()
        }
    }
    if (confirmEarly)
        AlertDialog(
            onDismissRequest = { confirmEarly = false },
            title = { Text("Полить раньше срока?") },
            text = { Text("Следующая дата будет рассчитана от сегодняшнего дня.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmEarly = false
                        onWater()
                    }
                ) {
                    Text("Полито")
                }
            },
            dismissButton = { TextButton(onClick = { confirmEarly = false }) { Text("Отмена") } },
        )
}

@Composable
private fun DetailValue(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(label, Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.Medium)
    }
}
