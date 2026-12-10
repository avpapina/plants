package com.rebloom.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rebloom.app.R
import com.rebloom.app.assistant.AssistantViewModel
import com.rebloom.app.assistant.ChatMessage

@Composable
fun AssistantScreen(model: AssistantViewModel = viewModel()) {
    val state by model.state.collectAsStateWithLifecycle()
    var input by rememberSaveable { mutableStateOf("") }
    var settings by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    LaunchedEffect(state.messages, state.loading) {
        if (state.messages.isNotEmpty()) listState.animateScrollToItem(state.messages.lastIndex)
    }

    Column(Modifier.fillMaxSize().imePadding().padding(horizontal = 16.dp)) {
        Surface(color = Lavender, shape = RoundedCornerShape(22.dp)) {
            Row(
                Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(color = MaterialTheme.colorScheme.tertiary, shape = RoundedCornerShape(14.dp)) {
                    Icon(
                        painterResource(R.drawable.ic_spark),
                        null,
                        modifier = Modifier.padding(12.dp).size(24.dp),
                        tint = Color.White,
                    )
                }
                Column(Modifier.weight(1f)) {
                    Text("Советы по уходу", style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (state.online) "AI · OpenRouter" else "Офлайн · справочник",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                }
                TextButton(onClick = { settings = true }, enabled = !state.loading) { Text("Настройки") }
            }
        }
        if (state.messages.isEmpty()) {
            Column(
                Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(top = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Задать вопрос", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Вопросы о поливе, освещении и уходе за растениями.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    "Примеры вопросов",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.tertiary,
                )
                listOf("Почему желтеют листья?", "Как поливать кактус?", "Как выбрать место для растения?").forEach {
                    question ->
                    Card(
                        onClick = { model.send(question) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                painterResource(R.drawable.ic_spark),
                                null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(question, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                            Text("›", color = MaterialTheme.colorScheme.tertiary)
                        }
                    }
                }
                if (!state.online)
                    Text(
                        "Для подключения AI введите API-ключ в настройках.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(state.messages) { message -> MessageBubble(message) }
            }
        }
        if (state.loading) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                Text(
                    if (state.online) "Ожидание ответа…" else "Поиск в справочнике…",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
        state.notice?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
        if (state.messages.isNotEmpty())
            TextButton(onClick = { model.clear() }, enabled = !state.loading) { Text("Очистить чат") }
        Row(
            Modifier.fillMaxWidth().padding(vertical = 8.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                input,
                { if (it.length <= 1000) input = it },
                placeholder = { Text("Ваш вопрос") },
                modifier = Modifier.weight(1f),
                maxLines = 4,
                shape = RoundedCornerShape(24.dp),
                colors =
                    OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = Color.White,
                        focusedContainerColor = Color.White,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    ),
            )
            FilledIconButton(
                onClick = {
                    model.send(input)
                    input = ""
                },
                enabled = input.isNotBlank() && !state.loading,
                modifier = Modifier.size(56.dp),
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = MaterialTheme.colorScheme.tertiary),
            ) {
                Icon(painterResource(R.drawable.ic_send), contentDescription = "Отправить")
            }
        }
    }
    if (settings)
        AssistantSettings(
            state.online,
            onClose = { settings = false },
            onSave = { key ->
                model.setKey(key)
                settings = false
            },
        )
}

@Composable
private fun MessageBubble(message: ChatMessage) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (message.fromUser) Arrangement.End else Arrangement.Start) {
        Column(
            Modifier.fillMaxWidth(0.88f),
            horizontalAlignment = if (message.fromUser) Alignment.End else Alignment.Start,
        ) {
            if (!message.fromUser)
                Text(
                    message.source,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 4.dp),
                )
            Surface(
                shape =
                    if (message.fromUser) RoundedCornerShape(20.dp, 20.dp, 5.dp, 20.dp)
                    else RoundedCornerShape(5.dp, 20.dp, 20.dp, 20.dp),
                color = if (message.fromUser) Forest else Color.White,
                contentColor = if (message.fromUser) Color.White else MaterialTheme.colorScheme.onSurface,
            ) {
                Text(message.text, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun AssistantSettings(connected: Boolean, onClose: () -> Unit, onSave: (String) -> Unit) {
    var key by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("Подключение AI") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Создайте ключ на openrouter.ai/keys и вставьте его сюда. Используется бесплатный маршрут моделей."
                )
                Text(
                    "Ключ хранится только до закрытия процесса. При отправке AI получает до 8 последних сообщений чата; данные дневника и фотографии не отправляются.",
                    style = MaterialTheme.typography.bodySmall,
                )
                OutlinedTextField(
                    key,
                    { key = it },
                    label = { Text("API-ключ") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                )
                if (connected) TextButton(onClick = { onSave("") }) { Text("Отключить AI") }
            }
        },
        confirmButton = { TextButton(onClick = { onSave(key) }, enabled = key.isNotBlank()) { Text("Подключить") } },
        dismissButton = { TextButton(onClick = onClose) { Text("Закрыть") } },
    )
}
