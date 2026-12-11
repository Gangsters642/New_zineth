package com.zenith.assistant.data.repository

import com.zenith.assistant.data.ai.AIProviderFactory
import com.zenith.assistant.domain.model.ChatMessage
import com.zenith.assistant.domain.model.MessageRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Owns the in-memory conversation for Phase 1 and routes each message to the
 * currently configured AI provider.
 *
 * The conversation is intentionally NOT persisted yet: permanent memory is a
 * later phase, so nothing here pretends to remember across app restarts.
 */
class ChatRepository(
    private val settingsRepository: SettingsRepository
) {

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    /**
     * Appends the user message, asks the provider for a reply, appends the
     * reply on success, and returns it. On failure the user message stays in
     * the conversation and the failure is returned for the UI to display.
     */
    suspend fun sendMessage(userText: String): Result<ChatMessage> {
        val trimmed = userText.trim()
        if (trimmed.isEmpty()) {
            return Result.failure(IllegalArgumentException("Message is empty."))
        }

        val userMessage = ChatMessage(role = MessageRole.USER, content = trimmed)
        _messages.value = _messages.value + userMessage

        val provider = AIProviderFactory.create(settingsRepository.settings.value)
        val reply = provider.generateResponse(_messages.value)

        return reply.map { replyText ->
            val assistantMessage = ChatMessage(
                role = MessageRole.ASSISTANT,
                content = replyText
            )
            _messages.value = _messages.value + assistantMessage
            assistantMessage
        }
    }

    fun clearConversation() {
        _messages.value = emptyList()
    }
}
