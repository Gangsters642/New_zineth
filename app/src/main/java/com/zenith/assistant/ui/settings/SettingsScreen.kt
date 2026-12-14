package com.zenith.assistant.ui.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zenith.assistant.domain.model.AiProviderType
import com.zenith.assistant.domain.model.AppSettings
import com.zenith.assistant.domain.model.ThemeMode
import com.zenith.assistant.ui.components.CyberPrimaryButton
import com.zenith.assistant.ui.components.HudLabel
import com.zenith.assistant.ui.components.NeonCard
import com.zenith.assistant.ui.components.SectionHeader
import com.zenith.assistant.ui.components.StatusPill
import com.zenith.assistant.ui.components.ZenithLogo
import com.zenith.assistant.ui.theme.ZenithHackerGreen
import com.zenith.assistant.ui.theme.ZenithMagenta
import com.zenith.assistant.ui.theme.ZenithNeonCyan
import com.zenith.assistant.ui.theme.ZenithPurple
import java.util.Locale

/**
 * Clean, grouped settings. Every control from the original screen is
 * still here and wired to the same ViewModel — only the presentation
 * changed: one card per group, API fields expand only in API mode,
 * and Save stays pinned at the bottom so it is always reachable.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(viewModel: SettingsViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val draft = uiState.draft
    var apiKeyVisible by remember { mutableStateOf(false) }
    val isApi = draft.providerType == AiProviderType.API

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    HudLabel(text = "SYSTEM CONFIG // CONTROL PANEL", color = ZenithPurple)
                }
                StatusPill(
                    text = if (isApi) "API MODE" else "MOCK MODE",
                    color = if (isApi) ZenithMagenta else ZenithNeonCyan
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Configure Zenith your way. Changes apply when you tap Save.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))

            // ------------------------------------------------ AI provider
            SectionHeader(
                title = "AI Provider",
                subtitle = "Where Zenith's brain lives."
            )
            NeonCard(modifier = Modifier.fillMaxWidth(), accent = ZenithNeonCyan) {
                Column {
                    ProviderOption(
                        title = "Mock provider",
                        subtitle = "Works offline, no API key needed. " +
                            "Replies are clearly labelled mock output.",
                        icon = Icons.Filled.Star,
                        accent = ZenithNeonCyan,
                        selected = !isApi,
                        onClick = { viewModel.setProviderType(AiProviderType.MOCK) }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    ProviderOption(
                        title = "API provider",
                        subtitle = "Real AI via an OpenAI-compatible endpoint. " +
                            "You supply the endpoint, model and key.",
                        icon = Icons.Filled.Lock,
                        accent = ZenithMagenta,
                        selected = isApi,
                        onClick = { viewModel.setProviderType(AiProviderType.API) }
                    )

                    AnimatedVisibility(
                        visible = isApi,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column {
                            Spacer(modifier = Modifier.height(18.dp))

                            CyberTextField(
                                value = draft.apiEndpoint,
                                onValueChange = viewModel::setApiEndpoint,
                                label = "API endpoint",
                                placeholder = AppSettings.DEFAULT_API_ENDPOINT,
                                supportingText = "Must start with https://",
                                keyboardType = KeyboardType.Uri
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            CyberTextField(
                                value = draft.modelName,
                                onValueChange = viewModel::setModelName,
                                label = "Model name",
                                placeholder = "Enter the model name from your provider"
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = draft.apiKey,
                                onValueChange = viewModel::setApiKey,
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("API key") },
                                placeholder = { Text("Paste your key here") },
                                singleLine = true,
                                visualTransformation = if (apiKeyVisible) {
                                    VisualTransformation.None
                                } else {
                                    PasswordVisualTransformation()
                                },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Password
                                ),
                                trailingIcon = {
                                    TextButton(onClick = { apiKeyVisible = !apiKeyVisible }) {
                                        Text(if (apiKeyVisible) "Hide" else "Show")
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                colors = cyberFieldColors()
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        MaterialTheme.colorScheme.error.copy(alpha = 0.13f)
                                    )
                                    .border(
                                        1.dp,
                                        MaterialTheme.colorScheme.error.copy(alpha = 0.55f),
                                        RoundedCornerShape(14.dp)
                                    )
                                    .padding(14.dp)
                            ) {
                                Column {
                                    Text(
                                        text = "⚠ API-key security",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                    Spacer(modifier = Modifier.height(5.dp))
                                    Text(
                                        text = "The key is stored on this device in " +
                                            "app-private storage — not a secure vault. " +
                                            "Use a key with strict limits, and before any " +
                                            "public release move it to a backend you control.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = !isApi,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column {
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "✓ Offline and ready. Switch to API provider " +
                                    "any time for real AI replies.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ZenithHackerGreen
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            // ------------------------------------------------ Voice
            SectionHeader(
                title = "Voice",
                subtitle = "Language for listening and speaking, plus speech speed. " +
                    "Availability depends on the speech engines on this device."
            )
            NeonCard(modifier = Modifier.fillMaxWidth(), accent = ZenithMagenta) {
                Column {
                    HudLabel(text = "VOICE LANGUAGE", color = ZenithMagenta)
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(9.dp),
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        AppSettings.SUPPORTED_VOICE_LANGUAGES.forEach { (tag, label) ->
                            FilterChip(
                                selected = draft.voiceLanguageTag == tag,
                                onClick = { viewModel.setVoiceLanguage(tag) },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ZenithMagenta,
                                    selectedLabelColor = Color(0xFF2A0022)
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        HudLabel(text = "SPEECH RATE", color = ZenithMagenta)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(ZenithMagenta.copy(alpha = 0.16f))
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = String.format(Locale.US, "%.2fx", draft.ttsSpeechRate),
                                style = MaterialTheme.typography.labelLarge,
                                color = ZenithMagenta
                            )
                        }
                    }
                    Slider(
                        value = draft.ttsSpeechRate,
                        onValueChange = viewModel::setTtsSpeechRate,
                        valueRange = 0.5f..1.5f,
                        steps = 9,
                        colors = SliderDefaults.colors(
                            thumbColor = ZenithMagenta,
                            activeTrackColor = ZenithMagenta,
                            inactiveTrackColor = ZenithMagenta.copy(alpha = 0.25f)
                        )
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Slower",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "Normal",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "Faster",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            // ------------------------------------------------ Appearance
            SectionHeader(
                title = "Appearance",
                subtitle = "Dark is Zenith's native cyber look."
            )
            NeonCard(modifier = Modifier.fillMaxWidth(), accent = ZenithPurple) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    FilterChip(
                        selected = draft.themeMode == ThemeMode.DARK,
                        onClick = { viewModel.setThemeMode(ThemeMode.DARK) },
                        label = { Text("🌑 Dark (Zenith)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ZenithPurple,
                            selectedLabelColor = Color(0xFF1D0B3D)
                        )
                    )
                    FilterChip(
                        selected = draft.themeMode == ThemeMode.SYSTEM,
                        onClick = { viewModel.setThemeMode(ThemeMode.SYSTEM) },
                        label = { Text("Follow system") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ZenithPurple,
                            selectedLabelColor = Color(0xFF1D0B3D)
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            // ------------------------------------------------ About
            SectionHeader(title = "About")
            NeonCard(modifier = Modifier.fillMaxWidth(), accent = ZenithHackerGreen) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ZenithLogo(size = 54.dp)
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "ZENITH",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        HudLabel(
                            text = "THINK // ASSIST // AUTOMATE",
                            color = ZenithHackerGreen
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Version 0.2.0 — Cyber UI update",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Phase 1: home, chat, voice and settings are active. " +
                        "Permanent memory and phone automation are intentionally " +
                        "not implemented yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }

        // Pinned save bar — always reachable, with status feedback.
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xF2050818))
                .border(1.dp, ZenithNeonCyan.copy(alpha = 0.22f))
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            AnimatedVisibility(visible = uiState.errorMessage != null) {
                uiState.errorMessage?.let { error ->
                    Text(
                        text = "⚠ $error",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )
                }
            }
            AnimatedVisibility(visible = uiState.savedMessage != null) {
                uiState.savedMessage?.let { message ->
                    Text(
                        text = "✓ $message",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ZenithHackerGreen,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )
                }
            }
            CyberPrimaryButton(
                text = "Save settings",
                icon = Icons.Filled.Check,
                onClick = viewModel::save,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun cyberFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = Color(0xD90A1430),
    unfocusedContainerColor = Color(0xB30A1430),
    focusedBorderColor = ZenithNeonCyan,
    unfocusedBorderColor = ZenithNeonCyan.copy(alpha = 0.35f),
    cursorColor = ZenithHackerGreen
)

@Composable
private fun CyberTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    supportingText: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        supportingText = supportingText?.let { { Text(it) } },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(16.dp),
        colors = cyberFieldColors()
    )
}

@Composable
private fun ProviderOption(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                if (selected) accent.copy(alpha = 0.14f) else Color(0x660A1430)
            )
            .border(
                width = if (selected) 1.8.dp else 1.dp,
                color = if (selected) accent else accent.copy(alpha = 0.30f),
                shape = shape
            )
            .clickable { onClick() }
            .padding(15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(accent.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(23.dp)
            )
        }
        Spacer(modifier = Modifier.width(13.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(if (selected) accent else Color.Transparent)
                .border(
                    1.6.dp,
                    if (selected) accent else accent.copy(alpha = 0.5f),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = "Selected",
                    tint = Color(0xFF00141A),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
