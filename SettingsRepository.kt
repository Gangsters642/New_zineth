package com.zenith.assistant.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.zenith.assistant.domain.model.AppSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Persists [AppSettings] in SharedPreferences and exposes them as a StateFlow.
 *
 * PROTOTYPE ONLY: SharedPreferences is app-private storage, not a vault. The
 * API key stored here can be extracted from a rooted or compromised device.
 * Before any public release, move the key to a backend you control (best), or
 * at minimum to encrypted storage backed by the Android Keystore.
 */
class SettingsRepository(context: Context) {

    private val preferences: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(load())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    fun update(newSettings: AppSettings) {
        val sanitized = newSettings.copy(
            ttsSpeechRate = newSettings.ttsSpeechRate.coerceIn(MIN_SPEECH_RATE, MAX_SPEECH_RATE)
        )
        preferences.edit()
            .putString(KEY_PROVIDER_TYPE, sanitized.providerType.name)
            .putString(KEY_API_ENDPOINT, sanitized.apiEndpoint)
            .putString(KEY_MODEL_NAME, sanitized.modelName)
            .putString(KEY_API_KEY, sanitized.apiKey)
            .putString(KEY_VOICE_LANGUAGE, sanitized.voiceLanguageTag)
            .putFloat(KEY_TTS_RATE, sanitized.ttsSpeechRate)
            .putString(KEY_THEME_MODE, sanitized.themeMode.name)
            .apply()
        _settings.value = sanitized
    }

    fun update(transform: (AppSettings) -> AppSettings) {
        update(transform(_settings.value))
    }

    private fun load(): AppSettings {
        val defaults = AppSettings()
        return AppSettings(
            providerType = enumValueOrDefault(
                preferences.getString(KEY_PROVIDER_TYPE, null),
                defaults.providerType
            ),
            apiEndpoint = preferences.getString(KEY_API_ENDPOINT, defaults.apiEndpoint)
                ?: defaults.apiEndpoint,
            modelName = preferences.getString(KEY_MODEL_NAME, defaults.modelName)
                ?: defaults.modelName,
            apiKey = preferences.getString(KEY_API_KEY, defaults.apiKey) ?: defaults.apiKey,
            voiceLanguageTag = preferences.getString(
                KEY_VOICE_LANGUAGE,
                defaults.voiceLanguageTag
            ) ?: defaults.voiceLanguageTag,
            ttsSpeechRate = preferences.getFloat(KEY_TTS_RATE, defaults.ttsSpeechRate)
                .coerceIn(MIN_SPEECH_RATE, MAX_SPEECH_RATE),
            themeMode = enumValueOrDefault(
                preferences.getString(KEY_THEME_MODE, null),
                defaults.themeMode
            )
        )
    }

    private inline fun <reified T : Enum<T>> enumValueOrDefault(
        storedName: String?,
        default: T
    ): T {
        return enumValues<T>().firstOrNull { it.name == storedName } ?: default
    }

    companion object {
        private const val PREFS_NAME = "zenith_settings"
        private const val KEY_PROVIDER_TYPE = "provider_type"
        private const val KEY_API_ENDPOINT = "api_endpoint"
        private const val KEY_MODEL_NAME = "model_name"
        private const val KEY_API_KEY = "api_key"
        private const val KEY_VOICE_LANGUAGE = "voice_language_tag"
        private const val KEY_TTS_RATE = "tts_speech_rate"
        private const val KEY_THEME_MODE = "theme_mode"

        const val MIN_SPEECH_RATE = 0.5f
        const val MAX_SPEECH_RATE = 1.5f
    }
}
