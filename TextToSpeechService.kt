package com.zenith.assistant.data.speech

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

/**
 * Wrapper around Android's [TextToSpeech] engine.
 *
 * Phase 1 uses whatever voice the device provides; there is no custom or
 * cloned voice. Language and speech rate come from Settings on every call.
 *
 * Lifecycle: created once with the application context (no Activity leak).
 * [shutdown] releases the engine; a later [speak] call re-initialises it, so
 * a shared instance remains safe to use.
 */
class TextToSpeechService(context: Context) {

    private val appContext: Context = context.applicationContext

    private var textToSpeech: TextToSpeech? = null

    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    // A request made before the engine finished initialising.
    private var pendingUtterance: Triple<String, String, Float>? = null

    init {
        initialise()
    }

    /**
     * Speaks [text]. Returns false only if the text is empty; if the engine is
     * still initialising, the request is queued and spoken when ready.
     */
    fun speak(text: String, languageTag: String, speechRate: Float): Boolean {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return false

        val engine = textToSpeech
        if (engine == null || !_isReady.value) {
            pendingUtterance = Triple(trimmed, languageTag, speechRate)
            if (engine == null) initialise()
            return true
        }

        speakNow(engine, trimmed, languageTag, speechRate)
        return true
    }

    fun stop() {
        pendingUtterance = null
        textToSpeech?.stop()
        _isSpeaking.value = false
    }

    fun shutdown() {
        pendingUtterance = null
        textToSpeech?.stop()
        textToSpeech?.shutdown()
        textToSpeech = null
        _isReady.value = false
        _isSpeaking.value = false
    }

    private fun initialise() {
        textToSpeech = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                textToSpeech?.setOnUtteranceProgressListener(progressListener)
                _isReady.value = true
                pendingUtterance?.let { (text, languageTag, rate) ->
                    pendingUtterance = null
                    textToSpeech?.let { engine -> speakNow(engine, text, languageTag, rate) }
                }
            } else {
                _isReady.value = false
                pendingUtterance = null
            }
        }
    }

    private fun speakNow(
        engine: TextToSpeech,
        text: String,
        languageTag: String,
        speechRate: Float
    ) {
        val locale = Locale.forLanguageTag(languageTag)
        val languageResult = engine.setLanguage(locale)
        if (languageResult == TextToSpeech.LANG_MISSING_DATA ||
            languageResult == TextToSpeech.LANG_NOT_SUPPORTED
        ) {
            // Fall back to the device default voice rather than staying silent.
            engine.language = Locale.getDefault()
        }
        engine.setSpeechRate(speechRate.coerceIn(0.5f, 1.5f))
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, UTTERANCE_ID)
    }

    private val progressListener = object : UtteranceProgressListener() {
        override fun onStart(utteranceId: String?) {
            _isSpeaking.value = true
        }

        override fun onDone(utteranceId: String?) {
            _isSpeaking.value = false
        }

        @Deprecated("Deprecated in Java")
        override fun onError(utteranceId: String?) {
            _isSpeaking.value = false
        }

        override fun onError(utteranceId: String?, errorCode: Int) {
            _isSpeaking.value = false
        }
    }

    private companion object {
        const val UTTERANCE_ID = "zenith-utterance"
    }
}
