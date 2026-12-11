package com.zenith.assistant.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zenith.assistant.data.repository.SettingsRepository
import com.zenith.assistant.domain.model.AiProviderType
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.util.Calendar

data class HomeUiState(
    val greeting: String = "Hello",
    val statusText: String = "Mock mode • Ready",
    val isMockMode: Boolean = true
)

class HomeViewModel(
    settingsRepository: SettingsRepository
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = settingsRepository.settings
        .map { settings ->
            val isMock = settings.providerType == AiProviderType.MOCK
            HomeUiState(
                greeting = greetingForHour(Calendar.getInstance().get(Calendar.HOUR_OF_DAY)),
                statusText = when {
                    isMock -> "Mock mode • Ready offline"
                    settings.isApiConfigured -> "API mode • ${settings.modelName}"
                    else -> "API mode • Setup needed in Settings"
                },
                isMockMode = isMock
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeUiState(
                greeting = greetingForHour(Calendar.getInstance().get(Calendar.HOUR_OF_DAY))
            )
        )

    private fun greetingForHour(hour: Int): String {
        return when (hour) {
            in 5..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            in 17..21 -> "Good evening"
            else -> "Hello"
        }
    }
}
