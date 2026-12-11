package com.zenith.assistant.data.ai

import com.zenith.assistant.domain.model.ChatMessage

/**
 * Boundary between ZENITH and any AI backend.
 *
 * The UI and ViewModels only ever talk to this interface (through
 * ChatRepository). Swapping the direct API call for a secure backend later
 * means writing one new implementation, not touching the UI.
 */
interface AIProvider {
    /**
     * @param messages conversation history, oldest first, ending with the
     * latest user message.
     * @return the assistant reply text, or a failure with a user-readable message.
     */
    suspend fun generateResponse(messages: List<ChatMessage>): Result<String>
}

class AIProviderException(message: String, cause: Throwable? = null) :
    Exception(message, cause)
