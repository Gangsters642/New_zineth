package com.zenith.assistant

import com.zenith.assistant.data.ai.AIProviderFactory
import com.zenith.assistant.data.ai.ApiAIProvider
import com.zenith.assistant.data.ai.MockAIProvider
import com.zenith.assistant.domain.model.AiProviderType
import com.zenith.assistant.domain.model.AppSettings
import com.zenith.assistant.domain.model.ChatMessage
import com.zenith.assistant.domain.model.MessageRole
import com.zenith.assistant.domain.model.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppSettingsTest {

    @Test
    fun `defaults launch in mock mode with no api key`() {
        val settings = AppSettings()

        assertEquals(AiProviderType.MOCK, settings.providerType)
        assertEquals("", settings.apiKey)
        assertEquals("en-US", settings.voiceLanguageTag)
        assertEquals(1.0f, settings.ttsSpeechRate)
        assertEquals(ThemeMode.DARK, settings.themeMode)
        assertFalse(settings.isApiConfigured)
    }

    @Test
    fun `api is configured only with endpoint and model`() {
        val configured = AppSettings(
            providerType = AiProviderType.API,
            apiEndpoint = "https://example.com/v1/chat/completions",
            modelName = "example-model"
        )

        assertTrue(configured.isApiConfigured)
        assertFalse(configured.copy(modelName = "").isApiConfigured)
        assertFalse(configured.copy(apiEndpoint = "").isApiConfigured)
    }

    @Test
    fun `factory returns the provider matching the settings`() {
        assertTrue(
            AIProviderFactory.create(AppSettings()) is MockAIProvider
        )
        assertTrue(
            AIProviderFactory.create(
                AppSettings(providerType = AiProviderType.API)
            ) is ApiAIProvider
        )
    }

    @Test
    fun `chat message roles map to api role values`() {
        assertEquals("user", MessageRole.USER.apiValue)
        assertEquals("assistant", MessageRole.ASSISTANT.apiValue)
        assertEquals("system", MessageRole.SYSTEM.apiValue)

        val message = ChatMessage(
            role = MessageRole.USER,
            content = "Hello",
            timestampMillis = 1234L
        )
        assertTrue(message.isFromUser)
        assertEquals(1234L, message.timestampMillis)
    }
}
