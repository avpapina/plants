package com.rebloom.app.ui

import android.app.DatePickerDialog
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.rebloom.app.data.Plant
import java.time.LocalDate

@Composable
fun PlantEditor(plant: Plant?, today: LocalDate, onSave: (Plant) -> Unit, onDelete: (() -> Unit)?) {
    val context = LocalContext.current
    var name by rememberSaveable { mutableStateOf(plant?.name.orEmpty()) }
    var species by rememberSaveable { mutableStateOf(plant?.species.orEmpty()) }
    var room by rememberSaveable { mutableStateOf(plant?.room.orEmpty()) }
    var notes by rememberSaveable { mutableStateOf(plant?.notes.orEmpty()) }
    var interval by rememberSaveable { mutableStateOf((plant?.intervalDays ?: 7).toString()) }
    var nextWatering by rememberSaveable { mutableStateOf(plant?.nextWatering ?: today.toString()) }
    var photoUri by rememberSaveable { mutableStateOf(plant?.photoUri) }
    var photoError by rememberSaveable { mutableStateOf(false) }
    var showDelete by rememberSaveable { mutableStateOf(false) }
    val intervalValue = interval.toIntOrNull()
    val validDate = plant?.lastWatered?.let { nextWatering > it } ?: true
    val valid = name.isNotBlank() && intervalValue != null && intervalValue in 1..365 && validDate
    val picker =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                photoError =
                    runCatching {
                            context.contentResolver.takePersistableUriPermission(
                                uri,
                                Intent.FLAG_GRANT_READ_URI_PERMISSION,
                            )
                        }
                        .isFailure
                if (!photoError) photoUri = uri.toString()
            }
        }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).imePadding().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Card(Modifier.fillMaxWidth()) {
            Row(
                Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PlantPhoto(photoUri, Modifier.size(112.dp))
                Column(Modifier.weight(1f)) {
                    Text("Фото растения", style = MaterialTheme.typography.titleMedium)
                    OutlinedButton(onClick = { picker.launch(arrayOf("image/*")) }) { Text("Выбрать фото") }
                    if (photoUri != null)
                        TextButton(
                            onClick = {
                                photoUri = null
                                photoError = false
                            }
                        ) {
                            Text("Убрать фото")
                        }
                }
            }
        }
        if (photoError)
            Text(
                "Не удалось сохранить доступ к фото. Выберите другое изображение.",
                color = MaterialTheme.colorScheme.error,
            )
        Text("Основная информация", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(
            name,
            { name = it },
            label = { Text("Название *") },
            shape = MaterialTheme.shapes.medium,
            colors =
                OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            species,
            { species = it },
            label = { Text("Вид растения") },
            shape = MaterialTheme.shapes.medium,
            colors =
                OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            room,
            { room = it },
            label = { Text("Место (например, кухня)") },
            shape = MaterialTheme.shapes.medium,
            colors =
                OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            notes,
            { notes = it },
            label = { Text("Заметки по уходу") },
            shape = MaterialTheme.shapes.medium,
            colors =
                OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                ),
            minLines = 2,
            maxLines = 4,
            modifier = Modifier.fillMaxWidth(),
        )
        Text("График полива", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(
            interval,
            { input -> if (input.length <= 3 && input.all { it.isDigit() }) interval = input },
            label = { Text("Интервал, дней *") },
            shape = MaterialTheme.shapes.medium,
            colors =
                OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            isError = intervalValue == null || intervalValue !in 1..365,
            supportingText = { Text("От 1 до 365 дней") },
        )
        OutlinedButton(
            onClick = {
                val date = LocalDate.parse(nextWatering)
                DatePickerDialog(
                        context,
                        { _, y, m, d -> nextWatering = LocalDate.of(y, m + 1, d).toString() },
                        date.year,
                        date.monthValue - 1,
                        date.dayOfMonth,
                    )
                    .show()
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Ближайший полив: ${formatDate(nextWatering)}")
        }
        if (!validDate) Text("Следующий полив должен быть позже последнего.", color = MaterialTheme.colorScheme.error)
        plant?.lastWatered?.let {
            Text("Последний полив: ${formatDate(it)}", style = MaterialTheme.typography.bodySmall)
        }
        Button(
            onClick = {
                val days = intervalValue ?: return@Button
                onSave(
                    Plant(
                        id = plant?.id ?: 0,
                        name = name.trim(),
                        species = species.trim(),
                        room = room.trim(),
                        notes = notes.trim(),
                        intervalDays = days,
                        nextWatering = nextWatering,
                        lastWatered = plant?.lastWatered,
                        photoUri = photoUri,
                    )
                )
            },
            enabled = valid,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Сохранить")
        }
        if (onDelete != null)
            TextButton(onClick = { showDelete = true }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text("Удалить растение", color = MaterialTheme.colorScheme.error)
            }
    }
    if (showDelete && onDelete != null) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            title = { Text("Удалить растение?") },
            text = { Text("Растение, расписание и история полива будут удалены.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDelete = false
                        onDelete()
                    }
                ) {
                    Text("Удалить", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { showDelete = false }) { Text("Отмена") } },
        )
    }
}
