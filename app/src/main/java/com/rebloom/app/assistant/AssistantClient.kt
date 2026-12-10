package com.rebloom.app.assistant

import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class AssistantException(message: String) : Exception(message)

data class ChatMessage(val text: String, val fromUser: Boolean, val source: String = "")

object AssistantClient {
    private const val endpoint = "https://openrouter.ai/api/v1/chat/completions"
    private const val model = "openrouter/free"

    suspend fun ask(apiKey: String, chat: List<ChatMessage>): String =
        withContext(Dispatchers.IO) {
            val messages = JSONArray()
            messages.put(
                JSONObject()
                    .put("role", "system")
                    .put(
                        "content",
                        "Ты помощник по уходу за комнатными растениями. Отвечай на русском языке, кратко, по делу, без рекламных фраз. " +
                            "Учитывай вид растения и условия содержания. Если данных мало, попроси уточнить. " +
                            "Не ставь точный диагноз по одному симптому и не давай опасных советов. " +
                            "Если вопрос не связан с растениями, предложи задать вопрос об уходе.",
                    )
            )
            chat
                .takeLast(8)
                .dropWhile { !it.fromUser }
                .forEach { message ->
                    messages.put(
                        JSONObject()
                            .put("role", if (message.fromUser) "user" else "assistant")
                            .put("content", message.text)
                    )
                }
            val request =
                JSONObject().put("model", model).put("messages", messages).put("max_tokens", 600).put("stream", false)
            val connection = URL(endpoint).openConnection() as HttpURLConnection
            try {
                connection.requestMethod = "POST"
                connection.connectTimeout = 12_000
                connection.readTimeout = 45_000
                connection.instanceFollowRedirects = false
                connection.doOutput = true
                connection.setRequestProperty("Authorization", "Bearer $apiKey")
                connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                connection.setRequestProperty("Accept", "application/json")
                connection.outputStream.use { it.write(request.toString().toByteArray(Charsets.UTF_8)) }
                val code = connection.responseCode
                if (code !in 200..299) {
                    val error =
                        when (code) {
                            401,
                            403 -> "Проверьте API-ключ и доступ к OpenRouter."
                            429 -> "Лимит бесплатных запросов исчерпан или модель занята."
                            402 -> "Сервис требует доступного лимита; платные модели не используются."
                            else -> "Сервис AI недоступен (HTTP $code)."
                        }
                    throw AssistantException(error)
                }
                val response = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                val content =
                    JSONObject(response)
                        .optJSONArray("choices")
                        ?.optJSONObject(0)
                        ?.optJSONObject("message")
                        ?.optString("content")
                        ?.trim()
                        .orEmpty()
                if (content.isBlank() || content == "null") throw AssistantException("Модель вернула пустой ответ.")
                content
            } finally {
                connection.disconnect()
            }
        }
}
