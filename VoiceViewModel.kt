package com.zenith.assistant.ui.voice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zenith.assistant.data.repository.ChatRepository
import com.zenith.assistant.data.repository.SettingsRepository
import com.zenith.assistant.data.speech.SpeechRecognitionEvent
import com.zenith.assistant.data.speech.SpeechRecognitionService
import com.zenith.assistant.data.speech.TextToSpeechService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class VoiceStatus {
    IDLE,
    LISTENING,
    PROCESSING,
    SPEAKING
}

data class VoiceUiState(
    val status: VoiceStatus = VoiceStatus.IDLE,
    val recognizedText: String = "",
    val aiResponse: String = "",
    val errorMessage: String? = null,
    val isRecognizerAvailable: Boolean = true
)

class VoiceViewModel(
    private val chatRepository: ChatRepository,
    private val settingsRepository: SettingsRepository,
    private val speechRecognitionService: SpeechRecognitionService,
    private val textToSpeechService: TextToSpeechService
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        VoiceUiState(isRecognizerAvailable = speechRecognitionService.isAvailable)
    )
    val uiState: StateFlow<VoiceUiState> = _uiState.asStateFlow()

    // Guards the speaking -> idle transition against the brief moment where
    // TTS has been asked to speak but has not started yet.
    private var speakingHasStarted: Boolean = false

    init {
        viewModelScope.launch {
            speechRecognitionService.events.collect { event ->
                when (event) {
                    is SpeechRecognitionEvent.PartialResult ->
                        _uiState.update {
                            it.copy(
                                status = VoiceStatus.LISTENING,
                                recognizedText = event.text
                            )
                        }

                    is SpeechRecognitionEvent.Result -> processRecognizedText(event.text)

                    is SpeechRecognitionEvent.Error ->
                        _uiState.update {
                            it.copy(status = VoiceStatus.IDLE, errorMessage = event.message)
                        }

                    SpeechRecognitionEvent.Finished -> {
                        if (_uiState.value.status == VoiceStatus.LISTENING) {
                            _uiState.update { it.copy(status = VoiceStatus.IDLE) }
                        }
                    }

                    SpeechRecognitionEvent.Ready,
                    SpeechRecognitionEvent.ListeningStarted ->
                        _uiState.update { it.copy(status = VoiceStatus.LISTENING) }
                }
            }
        }

        viewModelScope.launch {
            textToSpeechService.isSpeaking.collect { isSpeaking ->
                if (isSpeaking) {
                    speakingHasStarted = true
                } else if (speakingHasStarted && _uiState.value.status == VoiceStatus.SPEAKING) {
                    speakingHasStarted = false
                    _uiState.update { it.copy(status = VoiceStatus.IDLE) }
                }
            }
        }
    }

    /** Permission must already be granted; the screen requests it. */
    fun startListening() {
        if (_uiState.value.status == VoiceStatus.PROCESSING) return

        textToSpeechService.stop()
        speakingHasStarted = false

        if (!speechRecognitionService.isAvailable) {
            _uiState.update {
                it.copy(
                    status = VoiceStatus.IDLE,
                    isRecognizerAvailable = false,
                    errorMessage = "Speech recognition is not available on this device. You can still use text chat."
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                status = VoiceStatus.LISTENING,
                recognizedText = "",
                errorMessage = null,
                isRecognizerAvailable = true
            )
        }
        speechRecognitionService.startListening(
            settingsRepository.settings.value.voiceLanguageTag
        )
    }

    fun stopListening() {
        speechRecognitionService.stopListening()
        if (_uiState.value.status == VoiceStatus.LISTENING) {
            _uiState.update { it.copy(status = VoiceStatus.IDLE) }
        }
    }

    fun stopSpeaking() {
        textToSpeechService.stop()
        speakingHasStarted = false
        if (_uiState.value.status == VoiceStatus.SPEAKING) {
            _uiState.update { it.copy(status = VoiceStatus.IDLE) }
        }
    }

    fun speakResponseAgain() {
        val response = _uiState.value.aiResponse
        if (response.isBlank()) return
        speak(response)
    }

    fun onMicrophonePermissionDenied() {
        _uiState.update {
            it.copy(
                status = VoiceStatus.IDLE,
                errorMessage = "Microphone permission denied. Enable it in Android Settings to talk to Zenith."
            )
        }
    }

    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private fun processRecognizedText(text: String) {
        _uiState.update {
            it.copy(
                status = VoiceStatus.PROCESSING,
                recognizedText = text,
                errorMessage = null
            )
        }

        viewModelScope.launch {
            // Voice turns go through the same repository as text chat, so the
            // conversation stays in one place.
            val result = chatRepository.sendMessage(text)
            result.fold(
                onSuccess = { assistantMessage ->
                    _uiState.update { it.copy(aiResponse = assistantMessage.content) }
                    speak(assistantMessage.content)
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            status = VoiceStatus.IDLE,
                            errorMessage = error.message
                                ?: "Something went wrong while getting a response."
                        )
                    }
                }
            )
        }
    }

    private fun speak(text: String) {
        val settings = settingsRepository.settings.value
        speakingHasStarted = false
        _uiState.update { it.copy(status = VoiceStatus.SPEAKING) }
        val queued = textToSpeechService.speak(
            text = text,
            languageTag = settings.voiceLanguageTag,
            speechRate = settings.ttsSpeechRate
        )
        if (!queued) {
            _uiState.update { it.copy(status = VoiceStatus.IDLE) }
        }
    }

    override fun onCleared() {
        speechRecognitionService.cancel()
        textToSpeechService.stop()
        super.onCleared()
    }
}
