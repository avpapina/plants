package com.rebloom.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.rebloom.app.R
import com.rebloom.app.data.Plant
import com.rebloom.app.data.PlantFilters
import com.rebloom.app.data.PlantStatusFilter
import com.rebloom.app.data.WateringSchedule
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val displayDate = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.forLanguageTag("ru"))

fun formatDate(date: String): String = LocalDate.parse(date).format(displayDate)

@Composable
fun PlantPhoto(uri: String?, modifier: Modifier = Modifier) {
    val placeholder = painterResource(R.drawable.garden_illustration)
    Box(
        modifier.clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        if (uri == null) {
            Image(placeholder, contentDescription = null, modifier = Modifier.fillMaxSize().padding(8.dp))
        } else {
            AsyncImage(
                model = uri,
                contentDescription = "Фото растения",
                placeholder = placeholder,
                error = placeholder,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
fun PlantList(plants: List<Plant>, today: LocalDate, onOpen: (Plant) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var room by rememberSaveable { mutableStateOf<String?>(null) }
    var statusName by rememberSaveable { mutableStateOf(PlantStatusFilter.ALL.name) }
    val status = PlantStatusFilter.valueOf(statusName)
    val rooms = plants.map { it.room }.filter { it.isNotBlank() }.distinct().sorted()
    val filtered = PlantFilters.apply(plants, query, room, status, today)
    LaunchedEffect(rooms) { if (room != null && room !in rooms) room = null }
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { GardenOverview(plants.size, plants.count { WateringSchedule.isDue(it.nextWatering, today) }) }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Найти растение") },
                leadingIcon = { Icon(painterResource(R.drawable.ic_search), contentDescription = null) },
                shape = RoundedCornerShape(24.dp),
                colors =
                    OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = Color.White,
                        focusedContainerColor = Color.White,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    ),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                trailingIcon = { if (query.isNotEmpty()) TextButton(onClick = { query = "" }) { Text("×") } },
            )
            Spacer(Modifier.height(8.dp))
            PlantFilterControls(status, { statusName = it.name }, rooms, room, { room = it })
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Коллекция", style = MaterialTheme.typography.titleLarge)
                Text(
                    "${filtered.size} из ${plants.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (filtered.isEmpty())
            item {
                if (plants.isEmpty()) {
                    EmptyMessage(
                        "Пока нет растений",
                        "Добавьте первое растение и укажите, как часто его нужно поливать.",
                    )
                } else {
                    EmptyMessage("Ничего не найдено", "Измените запрос или фильтры.")
                    TextButton(
                        onClick = {
                            query = ""
                            room = null
                            statusName = PlantStatusFilter.ALL.name
                        }
                    ) {
                        Text("Сбросить фильтры")
                    }
                }
            }
        items(filtered, key = { it.id }) { plant ->
            Card(onClick = { onOpen(plant) }, modifier = Modifier.fillMaxWidth()) {
                Row(
                    Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PlantPhoto(plant.photoUri, Modifier.size(90.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(plant.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        val subtitle = listOf(plant.species, plant.room).filter { it.isNotBlank() }.joinToString(" · ")
                        if (subtitle.isNotBlank())
                            Text(
                                subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        Text("Полив каждые ${plant.intervalDays} дн.", style = MaterialTheme.typography.bodySmall)
                        DueLabel(plant, today)
                    }
                    Text("›", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
fun DueLabel(plant: Plant, today: LocalDate) {
    val days = WateringSchedule.daysUntil(plant.nextWatering, today)
    val label =
        when {
            days < 0 -> "Просрочено на ${-days} дн."
            days == 0L -> "Полить сегодня"
            else -> "Следующий полив: ${formatDate(plant.nextWatering)}"
        }
    Surface(
        color =
            when {
                days < 0 -> MaterialTheme.colorScheme.errorContainer
                days == 0L -> Peach
                else -> MaterialTheme.colorScheme.surfaceVariant
            },
        shape = RoundedCornerShape(12.dp),
    ) {
        Text(
            label,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            color =
                when {
                    days < 0 -> MaterialTheme.colorScheme.onErrorContainer
                    days == 0L -> MaterialTheme.colorScheme.onSecondaryContainer
                    else -> Forest
                },
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
fun WateringList(
    plants: List<Plant>,
    today: LocalDate,
    onWater: (Plant) -> Unit,
    onNotifications: () -> Unit,
    onOpen: (Plant) -> Unit,
) {
    val due = plants.filter { WateringSchedule.isDue(it.nextWatering, today) }
    val wateredToday = plants.filter { it.lastWatered == today.toString() }
    val upcoming = plants.filter { !WateringSchedule.isDue(it.nextWatering, today) }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Text(today.format(displayDate), color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            Card(colors = CardDefaults.cardColors(containerColor = Forest)) {
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(painterResource(R.drawable.ic_notification), null, tint = Lime)
                        Text("План на сегодня", color = Lime, style = MaterialTheme.typography.titleMedium)
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            "${due.size}",
                            color = Color.White,
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            "растений\nожидают полива",
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                    LinearProgressIndicator(
                        progress = {
                            if (due.size + wateredToday.size == 0) 1f
                            else wateredToday.size.toFloat() / (due.size + wateredToday.size)
                        },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(20.dp)),
                        color = Lime,
                        trackColor = Color.White.copy(alpha = 0.18f),
                    )
                    Text(
                        "Полито сегодня: ${wateredToday.size}",
                        color = Lime,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
            TextButton(onClick = onNotifications) { Text("Настроить уведомления") }
            SectionTitle("Нужно полить")
        }
        if (due.isEmpty())
            item {
                EmptyMessage(
                    "Нет срочных задач",
                    if (plants.isEmpty()) "Сначала добавьте растение." else "Все поливы по расписанию выполнены.",
                )
            }
        items(due, key = { "due-${it.id}" }) { plant ->
            Card(onClick = { onOpen(plant) }, modifier = Modifier.fillMaxWidth()) {
                Row(
                    Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    PlantPhoto(plant.photoUri, Modifier.size(56.dp))
                    Column(Modifier.weight(1f)) {
                        Text(plant.name, style = MaterialTheme.typography.titleMedium)
                        DueLabel(plant, today)
                    }
                    Button(onClick = { onWater(plant) }) { Text("Полито") }
                }
            }
        }
        if (wateredToday.isNotEmpty()) item { SectionTitle("Выполнено сегодня") }
        items(wateredToday, key = { "done-${it.id}" }) { plant ->
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(plant.name, modifier = Modifier.weight(1f))
                Text("Готово", color = MaterialTheme.colorScheme.primary)
            }
        }
        if (upcoming.isNotEmpty()) item { SectionTitle("Предстоящие поливы") }
        items(upcoming, key = { "next-${it.id}" }) { plant ->
            Card(onClick = { onOpen(plant) }, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(plant.name, style = MaterialTheme.typography.titleMedium)
                    DueLabel(plant, today)
                }
            }
        }
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(top = 8.dp, bottom = 2.dp),
    )
}

@Composable
fun EmptyMessage(title: String, description: String) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(shape = RoundedCornerShape(16.dp), color = Lime) {
                Icon(
                    painterResource(R.drawable.ic_garden),
                    contentDescription = null,
                    modifier = Modifier.padding(12.dp).size(24.dp),
                    tint = Forest,
                )
            }
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun GardenOverview(total: Int, due: Int) {
    Card(shape = RoundedCornerShape(26.dp)) {
        Row(
            Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Forest, Color(0xFF28764B)))).padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "Обзор коллекции",
                modifier = Modifier.weight(1f),
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium,
            )
            Image(
                painterResource(R.drawable.garden_illustration),
                contentDescription = null,
                modifier = Modifier.width(110.dp).height(132.dp),
            )
        }
    }
    Spacer(Modifier.height(12.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        GardenStat(total.toString(), "В коллекции", Lime, Forest, Modifier.weight(1f))
        GardenStat(due.toString(), "Нужно полить", Peach, Color(0xFF70350E), Modifier.weight(1f))
    }
}

@Composable
private fun GardenStat(value: String, label: String, bg: Color, fg: Color, modifier: Modifier) {
    Surface(modifier, RoundedCornerShape(20.dp), color = bg) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = fg)
            Text(label, style = MaterialTheme.typography.bodyMedium, color = fg)
        }
    }
}
