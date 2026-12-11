package com.zenith.assistant.data.speech

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

sealed interface SpeechRecognitionEvent {
    data object Ready : SpeechRecognitionEvent
    data object ListeningStarted : SpeechRecognitionEvent
    data class PartialResult(val text: String) : SpeechRecognitionEvent
    data class Result(val text: String) : SpeechRecognitionEvent
    data class Error(val message: String) : SpeechRecognitionEvent
    data object Finished : SpeechRecognitionEvent
}

/**
 * Thin, lifecycle-aware wrapper around Android's [SpeechRecognizer].
 *
 * Important platform rules honoured here:
 * - SpeechRecognizer must be created and used on the main thread. All public
 *   methods of this class must therefore be called from the main thread
 *   (ViewModels using viewModelScope satisfy this).
 * - RECORD_AUDIO permission must be granted before [startListening]; the UI
 *   owns requesting it.
 * - Call [destroy] when the owner is done for good. [startListening] recreates
 *   the recognizer if it was destroyed, so a shared instance stays usable.
 */
class SpeechRecognitionService(context: Context) {

    private val appContext: Context = context.applicationContext

    private var recognizer: SpeechRecognizer? = null
    private var isListening: Boolean = false

    private val _events = MutableSharedFlow<SpeechRecognitionEvent>(
        replay = 0,
        extraBufferCapacity = 16
    )
    val events: SharedFlow<SpeechRecognitionEvent> = _events.asSharedFlow()

    val isAvailable: Boolean
        get() = SpeechRecognizer.isRecognitionAvailable(appContext)

    fun startListening(languageTag: String) {
        if (!isAvailable) {
            _events.tryEmit(
                SpeechRecognitionEvent.Error(
                    "Speech recognition is not available on this device. You can still type your message."
                )
            )
            return
        }
        if (isListening) return

        val speechRecognizer = ensureRecognizer()
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageTag)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, appContext.packageName)
        }

        try {
            isListening = true
            speechRecognizer.startListening(intent)
        } catch (e: SecurityException) {
            isListening = false
            _events.tryEmit(
                SpeechRecognitionEvent.Error(
                    "Microphone permission is required for voice input."
                )
            )
        } catch (e: Exception) {
            isListening = false
            _events.tryEmit(
                SpeechRecognitionEvent.Error(
                    "Could not start listening: ${e.message ?: e.javaClass.simpleName}"
                )
            )
        }
    }

    fun stopListening() {
        if (!isListening) return
        isListening = false
        recognizer?.stopListening()
    }

    fun cancel() {
        isListening = false
        recognizer?.cancel()
    }

    fun destroy() {
        isListening = false
        recognizer?.destroy()
        recognizer = null
    }

    private fun ensureRecognizer(): SpeechRecognizer {
        val existing = recognizer
        if (existing != null) return existing

        val created = SpeechRecognizer.createSpeechRecognizer(appContext)
        created.setRecognitionListener(recognitionListener)
        recognizer = created
        return created
    }

    private val recognitionListener = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {
            _events.tryEmit(SpeechRecognitionEvent.Ready)
        }

        override fun onBeginningOfSpeech() {
            _events.tryEmit(SpeechRecognitionEvent.ListeningStarted)
        }

        override fun onRmsChanged(rmsdB: Float) {
            // Reserved for a future waveform/orb reaction to volume.
        }

        override fun onBufferReceived(buffer: ByteArray?) = Unit

        override fun onEndOfSpeech() {
            // Final result or error follows; keep isListening until then.
        }

        override fun onError(error: Int) {
            isListening = false
            _events.tryEmit(SpeechRecognitionEvent.Error(errorMessage(error)))
            _events.tryEmit(SpeechRecognitionEvent.Finished)
        }

        override fun onResults(results: Bundle?) {
            isListening = false
            val text = results
                ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                ?.firstOrNull()
                ?.trim()
                .orEmpty()
            if (text.isEmpty()) {
                _events.tryEmit(
                    SpeechRecognitionEvent.Error("I did not catch that. Please try again.")
                )
            } else {
                _events.tryEmit(SpeechRecognitionEvent.Result(text))
            }
            _events.tryEmit(SpeechRecognitionEvent.Finished)
        }

        override fun onPartialResults(partialResults: Bundle?) {
            val text = partialResults
                ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                ?.firstOrNull()
                ?.trim()
                .orEmpty()
            if (text.isNotEmpty()) {
                _events.tryEmit(SpeechRecognitionEvent.PartialResult(text))
            }
        }

        override fun onEvent(eventType: Int, params: Bundle?) = Unit
    }

    private fun errorMessage(error: Int): String {
        return when (error) {
            SpeechRecognizer.ERROR_AUDIO -> "Audio recording error. Please try again."
            SpeechRecognizer.ERROR_CLIENT -> "Speech recognition was cancelled."
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                "Microphone permission is required for voice input."
            SpeechRecognizer.ERROR_NETWORK -> "Network error during speech recognition."
            SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                "Speech recognition timed out. Check your connection and try again."
            SpeechRecognizer.ERROR_NO_MATCH -> "I did not catch that. Please try again."
            SpeechRecognizer.ERROR_RECOGNIZER_BUSY ->
                "Speech recognizer is busy. Wait a moment and try again."
            SpeechRecognizer.ERROR_SERVER -> "Speech recognition server error."
            SpeechRecognizer.ERROR_SPEECH_TIMEOUT ->
                "No speech heard. Tap the microphone and speak."
            else -> "Speech recognition error (code $error)."
        }
    }
}
