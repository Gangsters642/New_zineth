package com.zenith.assistant.di

import android.content.Context
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.zenith.assistant.data.repository.ChatRepository
import com.zenith.assistant.data.repository.SettingsRepository
import com.zenith.assistant.data.speech.SpeechRecognitionService
import com.zenith.assistant.data.speech.TextToSpeechService
import com.zenith.assistant.ui.chat.ChatViewModel
import com.zenith.assistant.ui.home.HomeViewModel
import com.zenith.assistant.ui.settings.SettingsViewModel
import com.zenith.assistant.ui.voice.VoiceViewModel

/**
 * Manual dependency container for Phase 1.
 *
 * Deliberately no DI framework yet: the object graph is small, and manual
 * wiring keeps every dependency visible. If the graph grows in later phases,
 * this class is the single place to migrate to Hilt/Koin.
 *
 * All services are built with the application context, so nothing here leaks
 * an Activity.
 */
class AppContainer(context: Context) {

    private val appContext: Context = context.applicationContext

    val settingsRepository: SettingsRepository by lazy {
        SettingsRepository(appContext)
    }

    val chatRepository: ChatRepository by lazy {
        ChatRepository(settingsRepository)
    }

    val speechRecognitionService: SpeechRecognitionService by lazy {
        SpeechRecognitionService(appContext)
    }

    val textToSpeechService: TextToSpeechService by lazy {
        TextToSpeechService(appContext)
    }

    fun homeViewModelFactory(): ViewModelProvider.Factory = viewModelFactory {
        initializer { HomeViewModel(settingsRepository) }
    }

    fun chatViewModelFactory(): ViewModelProvider.Factory = viewModelFactory {
        initializer {
            ChatViewModel(
                chatRepository = chatRepository,
                settingsRepository = settingsRepository,
                speechRecognitionService = speechRecognitionService,
                textToSpeechService = textToSpeechService
            )
        }
    }

    fun voiceViewModelFactory(): ViewModelProvider.Factory = viewModelFactory {
        initializer {
            VoiceViewModel(
                chatRepository = chatRepository,
                settingsRepository = settingsRepository,
                speechRecognitionService = speechRecognitionService,
                textToSpeechService = textToSpeechService
            )
        }
    }

    fun settingsViewModelFactory(): ViewModelProvider.Factory = viewModelFactory {
        initializer { SettingsViewModel(settingsRepository) }
    }
}
