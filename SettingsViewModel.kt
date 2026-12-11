package com.zenith.assistant.ui.settings

import androidx.lifecycle.ViewModel
import com.zenith.assistant.data.repository.SettingsRepository
import com.zenith.assistant.domain.model.AiProviderType
import com.zenith.assistant.domain.model.AppSettings
import com.zenith.assistant.domain.model.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SettingsUiState(
    val draft: AppSettings = AppSettings(),
    val savedMessage: String? = null,
    val errorMessage: String? = null
)

class SettingsViewModel(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SettingsUiState(draft = settingsRepository.settings.value)
    )
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun setProviderType(providerType: AiProviderType) {
        updateDraft { it.copy(providerType = providerType) }
    }

    fun setApiEndpoint(value: String) {
        updateDraft { it.copy(apiEndpoint = value) }
    }

    fun setModelName(value: String) {
        updateDraft { it.copy(modelName = value) }
    }

    fun setApiKey(value: String) {
        updateDraft { it.copy(apiKey = value) }
    }

    fun setVoiceLanguage(languageTag: String) {
        updateDraft { it.copy(voiceLanguageTag = languageTag) }
    }

    fun setTtsSpeechRate(rate: Float) {
        updateDraft { it.copy(ttsSpeechRate = rate) }
    }

    fun setThemeMode(themeMode: ThemeMode) {
        updateDraft { it.copy(themeMode = themeMode) }
    }

    fun save() {
        val draft = _uiState.value.draft

        if (draft.providerType == AiProviderType.API) {
            if (!draft.apiEndpoint.trim().startsWith("https://", ignoreCase = true)) {
                _uiState.update {
                    it.copy(
                        savedMessage = null,
                        errorMessage = "API endpoint must start with https://"
                    )
                }
                return
            }
            if (draft.modelName.isBlank()) {
                _uiState.update {
                    it.copy(
                        savedMessage = null,
                        errorMessage = "Enter a model name, or switch back to Mock mode."
                    )
                }
                return
            }
        }

        val toSave = draft.copy(
            apiEndpoint = draft.apiEndpoint.trim(),
            modelName = draft.modelName.trim(),
            apiKey = draft.apiKey.trim()
        )
        settingsRepository.update(toSave)
        _uiState.update {
            it.copy(
                draft = toSave,
                savedMessage = "Settings saved.",
                errorMessage = null
            )
        }
    }

    private fun updateDraft(transform: (AppSettings) -> AppSettings) {
        _uiState.update {
            it.copy(
                draft = transform(it.draft),
                savedMessage = null,
                errorMessage = null
            )
        }
    }
}
