package com.zenith.assistant.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zenith.assistant.domain.model.AiProviderType
import com.zenith.assistant.domain.model.AppSettings
import com.zenith.assistant.domain.model.ThemeMode
import java.util.Locale

@Composable
fun SettingsScreen(viewModel: SettingsViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val draft = uiState.draft
    var apiKeyVisible by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Configure Zenith. Changes apply when you tap Save.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(24.dp))

        SectionTitle("AI Provider")

        ProviderOption(
            title = "Mock provider",
            subtitle = "Works offline with no API key. Replies are clearly labelled mock output.",
            selected = draft.providerType == AiProviderType.MOCK,
            onClick = { viewModel.setProviderType(AiProviderType.MOCK) }
        )
        ProviderOption(
            title = "API provider",
            subtitle = "OpenAI-compatible chat-completions endpoint. You supply endpoint, model, and key.",
            selected = draft.providerType == AiProviderType.API,
            onClick = { viewModel.setProviderType(AiProviderType.API) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = draft.apiEndpoint,
            onValueChange = viewModel::setApiEndpoint,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("API endpoint") },
            placeholder = { Text(AppSettings.DEFAULT_API_ENDPOINT) },
            supportingText = { Text("Must start with https://") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            enabled = draft.providerType == AiProviderType.API
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = draft.modelName,
            onValueChange = viewModel::setModelName,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Model name") },
            placeholder = { Text("Enter the model name from your provider") },
            singleLine = true,
            enabled = draft.providerType == AiProviderType.API
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = draft.apiKey,
            onValueChange = viewModel::setApiKey,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("API key") },
            placeholder = { Text("Paste your key here. Never hardcode it in source.") },
            singleLine = true,
            visualTransformation = if (apiKeyVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            trailingIcon = {
                TextButton(onClick = { apiKeyVisible = !apiKeyVisible }) {
                    Text(if (apiKeyVisible) "Hide" else "Show")
                }
            },
            enabled = draft.providerType == AiProviderType.API
        )

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.errorContainer
            )
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "API-key security warning",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "In this prototype the key is stored on this device in " +
                        "app-private storage. That is not a secure vault: anyone who " +
                        "controls the device or extracts the app data may recover it. " +
                        "Use a key with strict limits, and before any public release " +
                        "move the key to a backend server you control.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        SectionTitle("Voice Language")
        Text(
            text = "Used for speech recognition and text-to-speech. " +
                "Actual availability depends on the speech engines installed on this device.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AppSettings.SUPPORTED_VOICE_LANGUAGES.forEach { (tag, label) ->
                FilterChip(
                    selected = draft.voiceLanguageTag == tag,
                    onClick = { viewModel.setVoiceLanguage(tag) },
                    label = { Text(label) }
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        SectionTitle("Text-to-Speech Rate")
        Text(
            text = String.format(Locale.US, "%.2fx", draft.ttsSpeechRate),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Slider(
            value = draft.ttsSpeechRate,
            onValueChange = viewModel::setTtsSpeechRate,
            valueRange = 0.5f..1.5f,
            steps = 9
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Slower", style = MaterialTheme.typography.bodyMedium)
            Text("Normal", style = MaterialTheme.typography.bodyMedium)
            Text("Faster", style = MaterialTheme.typography.bodyMedium)
        }

        Spacer(modifier = Modifier.height(28.dp))

        SectionTitle("Theme")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = draft.themeMode == ThemeMode.DARK,
                onClick = { viewModel.setThemeMode(ThemeMode.DARK) },
                label = { Text("Dark (Zenith)") }
            )
            FilterChip(
                selected = draft.themeMode == ThemeMode.SYSTEM,
                onClick = { viewModel.setThemeMode(ThemeMode.SYSTEM) },
                label = { Text("Follow system") }
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        uiState.errorMessage?.let { error ->
            Text(
                text = error,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
            Spacer(modifier = Modifier.height(10.dp))
        }
        uiState.savedMessage?.let { message ->
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        Button(
            onClick = viewModel::save,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(27.dp)
        ) {
            Text("Save settings", style = MaterialTheme.typography.titleMedium)
        }

        Spacer(modifier = Modifier.height(28.dp))

        SectionTitle("About")
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "ZENITH",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Think. Assist. Automate.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Phase 1 prototype, version 0.1.0. Home, chat, voice, " +
                        "and settings are active. Permanent memory and phone " +
                        "automation are intentionally not implemented yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(bottom = 10.dp)
    )
}

@Composable
private fun ProviderOption(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
