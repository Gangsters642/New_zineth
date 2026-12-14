package com.zenith.assistant.domain.model

enum class AiProviderType {
    MOCK,
    API
}

enum class ThemeMode {
    DARK,
    SYSTEM
}

/**
 * User-configurable settings for Phase 1.
 *
 * [apiKey] is never hardcoded. In this prototype it is stored by
 * SettingsRepository in SharedPreferences, which is NOT secure secret storage.
 * See README.md ("API-key security") before shipping anything public.
 */
data class AppSettings(
    val providerType: AiProviderType = AiProviderType.MOCK,
    val apiEndpoint: String = DEFAULT_API_ENDPOINT,
    val modelName: String = "",
    val apiKey: String = "",
    val voiceLanguageTag: String = "en-US",
    val ttsSpeechRate: Float = 1.0f,
    val themeMode: ThemeMode = ThemeMode.DARK
) {
    val isApiConfigured: Boolean
        get() = apiEndpoint.isNotBlank() && modelName.isNotBlank()

    companion object {
        const val DEFAULT_API_ENDPOINT = "https://api.openai.com/v1/chat/completions"

        /** Languages offered in Settings. Availability depends on the device engines. */
        val SUPPORTED_VOICE_LANGUAGES: List<Pair<String, String>> = listOf(
            "en-US" to "English (US)",
            "en-IN" to "English (India)",
            "hi-IN" to "Hindi (India)"
        )
    }
}
