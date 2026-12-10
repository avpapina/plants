package com.rebloom.app.assistant

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AssistantState(
    val messages: List<ChatMessage> = emptyList(),
    val online: Boolean = false,
    val loading: Boolean = false,
    val notice: String? = null,
)

class AssistantViewModel : ViewModel() {
    private var apiKey = ""
    private val _state = MutableStateFlow(AssistantState())
    val state = _state.asStateFlow()

    fun setKey(value: String) {
        if (_state.value.loading) return
        apiKey = value.trim()
        _state.update { it.copy(online = apiKey.isNotEmpty(), notice = null) }
    }

    fun clear() {
        if (!_state.value.loading) _state.update { it.copy(messages = emptyList(), notice = null) }
    }

    fun send(text: String) {
        val question = text.trim()
        if (question.isEmpty() || question.length > 1000 || _state.value.loading) return
        val key = apiKey
        val message = ChatMessage(question, true)
        val chat = (_state.value.messages + message).takeLast(40)
        _state.update { it.copy(messages = chat, loading = true, notice = null) }
        viewModelScope.launch {
            var notice: String? = null
            val reply =
                if (key.isEmpty()) {
                    ChatMessage(PlantGuide.answer(question), false, "Справочник")
                } else {
                    try {
                        ChatMessage(AssistantClient.ask(key, chat), false, "AI · OpenRouter")
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        notice =
                            if (e is AssistantException) e.message
                            else "Не удалось подключиться к AI. Проверьте интернет."
                        ChatMessage(PlantGuide.answer(question), false, "Справочник · AI недоступен")
                    }
                }
            _state.update { it.copy(messages = (it.messages + reply).takeLast(40), loading = false, notice = notice) }
        }
    }
}
