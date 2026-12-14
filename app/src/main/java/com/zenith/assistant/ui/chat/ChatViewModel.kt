package com.zenith.assistant.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zenith.assistant.data.repository.ChatRepository
import com.zenith.assistant.data.repository.SettingsRepository
import com.zenith.assistant.data.speech.SpeechRecognitionEvent
import com.zenith.assistant.data.speech.SpeechRecognitionService
import com.zenith.assistant.data.speech.TextToSpeechService
import com.zenith.assistant.domain.model.ChatMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val input: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isListening: Boolean = false
)

class ChatViewModel(
    private val chatRepository: ChatRepository,
    private val settingsRepository: SettingsRepository,
    private val speechRecognitionService: SpeechRecognitionService,
    private val textToSpeechService: TextToSpeechService
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            chatRepository.messages.collect { messages ->
                _uiState.update { it.copy(messages = messages) }
            }
        }
        viewModelScope.launch {
            speechRecognitionService.events.collect { event ->
                when (event) {
                    is SpeechRecognitionEvent.PartialResult ->
                        _uiState.update { it.copy(input = event.text, isListening = true) }

                    is SpeechRecognitionEvent.Result ->
                        _uiState.update {
                            it.copy(input = event.text, isListening = false, errorMessage = null)
                        }

                    is SpeechRecognitionEvent.Error ->
                        _uiState.update {
                            it.copy(isListening = false, errorMessage = event.message)
                        }

                    SpeechRecognitionEvent.Finished ->
                        _uiState.update { it.copy(isListening = false) }

                    SpeechRecognitionEvent.Ready,
                    SpeechRecognitionEvent.ListeningStarted ->
                        _uiState.update { it.copy(isListening = true) }
                }
            }
        }
    }

    fun onInputChange(value: String) {
        _uiState.update { it.copy(input = value) }
    }

    fun sendMessage() {
        val text = _uiState.value.input.trim()
        if (text.isEmpty() || _uiState.value.isLoading) return

        _uiState.update { it.copy(input = "", isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            val result = chatRepository.sendMessage(text)
            _uiState.update { state ->
                state.copy(
                    isLoading = false,
                    errorMessage = result.exceptionOrNull()?.message
                )
            }
        }
    }

    fun clearConversation() {
        chatRepository.clearConversation()
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    /** Permission must already be granted; the screen requests it. */
    fun startVoiceInput() {
        val settings = settingsRepository.settings.value
        _uiState.update { it.copy(isListening = true, errorMessage = null) }
        speechRecognitionService.startListening(settings.voiceLanguageTag)
    }

    fun stopVoiceInput() {
        speechRecognitionService.stopListening()
        _uiState.update { it.copy(isListening = false) }
    }

    fun onMicrophonePermissionDenied() {
        _uiState.update {
            it.copy(
                isListening = false,
                errorMessage = "Microphone permission denied. Enable it in Android Settings to use voice input, or type your message."
            )
        }
    }

    fun speakMessage(message: ChatMessage) {
        val settings = settingsRepository.settings.value
        textToSpeechService.speak(
            text = message.content,
            languageTag = settings.voiceLanguageTag,
            speechRate = settings.ttsSpeechRate
        )
    }

    override fun onCleared() {
        speechRecognitionService.cancel()
        textToSpeechService.stop()
        super.onCleared()
    }
}
