package com.zenith.assistant.data.ai

import com.zenith.assistant.domain.model.ChatMessage
import com.zenith.assistant.domain.model.MessageRole
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Offline provider so the app is fully usable with no API key.
 *
 * This is deliberately simple keyword logic, and every reply is labelled as
 * mock output so it is never mistaken for a real AI response.
 */
class MockAIProvider(
    private val simulatedDelayMillis: Long = 700L
) : AIProvider {

    override suspend fun generateResponse(messages: List<ChatMessage>): Result<String> {
        if (simulatedDelayMillis > 0) delay(simulatedDelayMillis)

        val lastUserMessage = messages.lastOrNull { it.role == MessageRole.USER }
            ?.content
            ?.trim()
            .orEmpty()

        if (lastUserMessage.isEmpty()) {
            return Result.failure(AIProviderException("Please type a message first."))
        }

        val lower = lastUserMessage.lowercase(Locale.US)
        val reply = when {
            lower.startsWith("hello") || lower == "hi" || lower.startsWith("hi ") ||
                lower.startsWith("hey") ->
                "Hello. I am ZENITH, running in mock mode. Connect an AI provider in Settings when you are ready for real answers."

            lower.contains("your name") || lower.contains("who are you") ->
                "I am ZENITH. Think. Assist. Automate. Right now I am answering from the built-in mock provider."

            lower.contains("time") || lower.contains("date") -> {
                val now = SimpleDateFormat("EEEE, d MMMM yyyy, h:mm a", Locale.US).format(Date())
                "It is currently $now on this device."
            }

            lower.contains("forex") || lower.contains("trading") || lower.contains("trade") ->
                "Trading note from mock mode: define your risk before you enter, use a stop loss, and follow your plan. Connect a real provider in Settings for a proper discussion."

            lower.contains("help") || lower.contains("what can you do") ->
                "In Phase 1 you can chat with me, talk to me on the Voice screen, and configure an AI provider in Settings. Memory and phone automation arrive in later phases."

            lower.contains("thank") ->
                "You are welcome."

            else ->
                "Mock mode received: \"$lastUserMessage\". Add an API endpoint, model, and key in Settings to get real AI replies."
        }

        return Result.success("[Mock] $reply")
    }
}
