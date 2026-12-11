package com.zenith.assistant.data.ai

import com.zenith.assistant.domain.model.AiProviderType
import com.zenith.assistant.domain.model.AppSettings

/** Picks the provider implementation for the current settings. */
object AIProviderFactory {

    fun create(settings: AppSettings): AIProvider {
        return when (settings.providerType) {
            AiProviderType.MOCK -> MockAIProvider()
            AiProviderType.API -> ApiAIProvider(settings)
        }
    }
}
