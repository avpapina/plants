package com.rebloom.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rebloom.app.data.CalendarPlan
import com.rebloom.app.data.Plant
import com.rebloom.app.data.WateringRecord
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun CalendarScreen(plants: List<Plant>, history: List<WateringRecord>, today: LocalDate, onOpen: (Plant) -> Unit) {
    var monthText by rememberSaveable { mutableStateOf(YearMonth.from(today).toString()) }
    var selectedText by rememberSaveable { mutableStateOf(today.toString()) }
    val month = YearMonth.parse(monthText)
    val selected = LocalDate.parse(selectedText)
    val days = CalendarPlan.daysOfMonth(month)
    val plannedByDay =
        remember(plants, month, today) {
            days.filterNotNull().associateWith { date -> plants.filter { CalendarPlan.isPlanned(it, date, today) } }
        }
    val doneByDate =
        remember(history, plants) {
            val byId = plants.associateBy { it.id }
            history.groupBy { it.date }.mapValues { (_, entries) -> entries.mapNotNull { byId[it.plantId] } }
        }
    val planned = plannedByDay[selected].orEmpty()
    val done = doneByDate[selectedText].orEmpty()

    fun changeMonth(offset: Long) {
        val next = month.plusMonths(offset)
        monthText = next.toString()
        selectedText = if (next == YearMonth.from(today)) today.toString() else next.atDay(1).toString()
    }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                OutlinedButton(onClick = { changeMonth(-1) }) { Text("‹") }
                Text(
                    month
                        .format(DateTimeFormatter.ofPattern("LLLL yyyy", Locale.forLanguageTag("ru")))
                        .replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                OutlinedButton(onClick = { changeMonth(1) }) { Text("›") }
            }
            TextButton(
                onClick = {
                    monthText = YearMonth.from(today).toString()
                    selectedText = today.toString()
                }
            ) {
                Text("Сегодня")
            }
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(Modifier.fillMaxWidth()) {
                        listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс").forEach { day ->
                            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                Text(
                                    day,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                    days.chunked(7).forEach { week ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            week.forEach { date ->
                                if (date == null) {
                                    Spacer(Modifier.weight(1f).height(48.dp))
                                } else {
                                    DayCell(
                                        date,
                                        date == selected,
                                        date == today,
                                        plannedByDay[date].orEmpty().size,
                                        doneByDate[date.toString()].orEmpty().size,
                                        onClick = { selectedText = date.toString() },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                CalendarLegend(MaterialTheme.colorScheme.secondary, "План")
                CalendarLegend(MaterialTheme.colorScheme.primary, "Полито")
            }
            Text(
                "Будущие даты предварительные: после полива график пересчитывается.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            Text(formatDate(selectedText), style = MaterialTheme.typography.titleLarge)
        }
        if (planned.isEmpty() && done.isEmpty())
            item { EmptyMessage("Нет поливов", "На выбранную дату нет записей или запланированного полива.") }
        if (planned.isNotEmpty()) item { SectionTitle("Запланировано (${planned.size})") }
        items(planned, key = { "plan-${it.id}" }) { plant ->
            CalendarPlantRow(
                plant,
                if (LocalDate.parse(plant.nextWatering).isBefore(today)) "Просрочено" else "По графику",
                onOpen,
            )
        }
        if (done.isNotEmpty()) item { SectionTitle("Полито (${done.size})") }
        items(done, key = { "done-${it.id}" }) { plant -> CalendarPlantRow(plant, "Выполнено", onOpen) }
    }
}

@Composable
private fun DayCell(
    date: LocalDate,
    selected: Boolean,
    isToday: Boolean,
    planned: Int,
    done: Int,
    onClick: () -> Unit,
    modifier: Modifier,
) {
    val color =
        when {
            selected -> Forest
            isToday -> MaterialTheme.colorScheme.surfaceVariant
            else -> Color.Transparent
        }
    Column(
        modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(color)
            .clickable(onClick = onClick)
            .semantics { contentDescription = "${formatDate(date.toString())}, запланировано $planned, полито $done" },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            date.dayOfMonth.toString(),
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
            fontWeight = if (selected || isToday) FontWeight.Bold else FontWeight.Normal,
            style = MaterialTheme.typography.bodyMedium,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            if (planned > 0)
                Box(
                    Modifier.size(6.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) Peach else MaterialTheme.colorScheme.secondary)
                )
            if (done > 0)
                Box(
                    Modifier.size(6.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) Lime else MaterialTheme.colorScheme.primary)
                )
        }
    }
}

@Composable
private fun CalendarLegend(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(Modifier.size(8.dp).clip(RoundedCornerShape(50)).background(color))
        Text(label, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun CalendarPlantRow(plant: Plant, description: String, onOpen: (Plant) -> Unit) {
    Card(onClick = { onOpen(plant) }, modifier = Modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PlantPhoto(plant.photoUri, Modifier.size(48.dp))
            Column(Modifier.weight(1f)) {
                Text(plant.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    description,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Text("›", color = MaterialTheme.colorScheme.primary)
        }
    }
}
