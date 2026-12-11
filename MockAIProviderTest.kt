package com.zenith.assistant

import com.zenith.assistant.data.ai.MockAIProvider
import com.zenith.assistant.domain.model.ChatMessage
import com.zenith.assistant.domain.model.MessageRole
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Test

class MockAIProviderTest {

    private val provider = MockAIProvider(simulatedDelayMillis = 0)

    @Test
    fun `greeting gets a labelled mock reply`() = runTest {
        val result = provider.generateResponse(
            listOf(ChatMessage(role = MessageRole.USER, content = "Hello Zenith"))
        )

        assertTrue(result.isSuccess)
        val reply = result.getOrThrow()
        assertTrue(reply.startsWith("[Mock]"))
        assertTrue(reply.contains("ZENITH"))
    }

    @Test
    fun `empty user message fails with a readable error`() = runTest {
        val result = provider.generateResponse(
            listOf(ChatMessage(role = MessageRole.USER, content = "   "))
        )

        assertTrue(result.isFailure)
        assertTrue(
            result.exceptionOrNull()?.message?.contains("type a message") == true
        )
    }

    @Test
    fun `unknown prompt is echoed as mock output, never as real AI`() = runTest {
        val result = provider.generateResponse(
            listOf(ChatMessage(role = MessageRole.USER, content = "Plan my morning"))
        )

        assertTrue(result.isSuccess)
        assertTrue(result.getOrThrow().contains("Mock mode received"))
    }
}
