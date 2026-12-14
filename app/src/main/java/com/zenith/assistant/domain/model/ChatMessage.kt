package com.zenith.assistant.domain.model

import java.util.UUID

enum class MessageRole(val apiValue: String) {
    USER("user"),
    ASSISTANT("assistant"),
    SYSTEM("system")
}

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val role: MessageRole,
    val content: String,
    val timestampMillis: Long = System.currentTimeMillis()
) {
    val isFromUser: Boolean
        get() = role == MessageRole.USER
}
