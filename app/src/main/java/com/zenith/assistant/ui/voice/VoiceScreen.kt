package com.zenith.assistant.ui.voice

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zenith.assistant.ui.components.CyberPrimaryButton
import com.zenith.assistant.ui.components.HackerLoader
import com.zenith.assistant.ui.components.HudLabel
import com.zenith.assistant.ui.components.HudRing
import com.zenith.assistant.ui.components.NeonCard
import com.zenith.assistant.ui.components.OrbState
import com.zenith.assistant.ui.components.StatusPill
import com.zenith.assistant.ui.components.VoiceOrb
import com.zenith.assistant.ui.components.WaveformBars
import com.zenith.assistant.ui.theme.ZenithHackerGreen
import com.zenith.assistant.ui.theme.ZenithMagenta
import com.zenith.assistant.ui.theme.ZenithNeonCyan
import com.zenith.assistant.ui.theme.ZenithPurple

@Composable
fun VoiceScreen(
    viewModel: VoiceViewModel,
    onOpenChat: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.startListening()
        } else {
            viewModel.onMicrophonePermissionDenied()
        }
    }

    fun requestStartListening() {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            viewModel.startListening()
        } else {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    fun onOrbClick() {
        when (uiState.status) {
            VoiceStatus.IDLE -> requestStartListening()
            VoiceStatus.LISTENING -> viewModel.stopListening()
            VoiceStatus.SPEAKING -> viewModel.stopSpeaking()
            VoiceStatus.PROCESSING -> Unit
        }
    }

    val orbState = when (uiState.status) {
        VoiceStatus.IDLE -> OrbState.IDLE
        VoiceStatus.LISTENING -> OrbState.LISTENING
        VoiceStatus.PROCESSING -> OrbState.PROCESSING
        VoiceStatus.SPEAKING -> OrbState.SPEAKING
    }

    val statusText = when (uiState.status) {
        VoiceStatus.IDLE -> "Tap the orb and speak"
        VoiceStatus.LISTENING -> "Listening..."
        VoiceStatus.PROCESSING -> "Zenith is thinking..."
        VoiceStatus.SPEAKING -> "Zenith is speaking"
    }
    val statusPill = when (uiState.status) {
        VoiceStatus.IDLE -> "VOICE LINK READY" to ZenithNeonCyan
        VoiceStatus.LISTENING -> "● REC — LISTENING" to ZenithHackerGreen
        VoiceStatus.PROCESSING -> "NEURAL CORE BUSY" to ZenithPurple
        VoiceStatus.SPEAKING -> "AUDIO OUTPUT LIVE" to ZenithMagenta
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Talk to Zenith",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        HudLabel(text = "VOICE INTERFACE // NEURAL LINK", color = ZenithMagenta)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Natural voice conversation, powered by your device speech engine.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        StatusPill(text = statusPill.first, color = statusPill.second)

        Spacer(modifier = Modifier.height(6.dp))

        Box(contentAlignment = Alignment.Center) {
            HudRing(
                modifier = Modifier.size(272.dp),
                color = statusPill.second
            )
            VoiceOrb(
                state = orbState,
                size = 238.dp,
                onClick = { onOrbClick() }
            )
        }

        WaveformBars(
            active = uiState.status == VoiceStatus.LISTENING ||
                uiState.status == VoiceStatus.SPEAKING,
            color = statusPill.second,
            modifier = Modifier.padding(horizontal = 18.dp)
        )

        Spacer(modifier = Modifier.height(14.dp))

        if (uiState.status == VoiceStatus.PROCESSING) {
            HackerLoader()
        } else {
            Text(
                text = statusText,
                style = MaterialTheme.typography.titleLarge,
                color = statusPill.second,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (!uiState.isRecognizerAvailable) {
            InfoCard(
                title = "⚠ SPEECH RECOGNITION UNAVAILABLE",
                body = "This device does not provide a speech recognition service. " +
                    "Text chat still works fully.",
                accent = MaterialTheme.colorScheme.error
            )
            Spacer(modifier = Modifier.height(14.dp))
        }

        AnimatedVisibility(
            visible = uiState.errorMessage != null,
            enter = fadeIn() + slideInVertically(initialOffsetY = { -it / 2 })
        ) {
            uiState.errorMessage?.let { error ->
                NeonCard(
                    modifier = Modifier.fillMaxWidth(),
                    accent = MaterialTheme.colorScheme.error,
                    contentPadding = 6.dp
                ) {
                    Row(
                        modifier = Modifier.padding(start = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "⚠ $error",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = viewModel::dismissError) {
                            Text("Dismiss")
                        }
                    }
                }
            }
        }
        if (uiState.errorMessage != null) {
            Spacer(modifier = Modifier.height(14.dp))
        }

        AnimatedVisibility(
            visible = uiState.recognizedText.isNotBlank(),
            enter = fadeIn() + slideInVertically(initialOffsetY = { it / 3 })
        ) {
            Column {
                InfoCard(
                    title = "> YOU SAID",
                    body = uiState.recognizedText,
                    accent = ZenithHackerGreen
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        AnimatedVisibility(
            visible = uiState.aiResponse.isNotBlank(),
            enter = fadeIn() + slideInVertically(initialOffsetY = { it / 3 })
        ) {
            Column {
                InfoCard(
                    title = "> ZENITH",
                    body = uiState.aiResponse,
                    accent = ZenithMagenta
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CyberPrimaryButton(
                text = when (uiState.status) {
                    VoiceStatus.LISTENING -> "Stop listening"
                    VoiceStatus.SPEAKING -> "Stop speaking"
                    VoiceStatus.PROCESSING -> "Processing"
                    VoiceStatus.IDLE -> "Start listening"
                },
                icon = Icons.Filled.Mic,
                onClick = {
                    when (uiState.status) {
                        VoiceStatus.LISTENING -> viewModel.stopListening()
                        VoiceStatus.SPEAKING -> viewModel.stopSpeaking()
                        VoiceStatus.IDLE -> requestStartListening()
                        VoiceStatus.PROCESSING -> Unit
                    }
                },
                enabled = uiState.status != VoiceStatus.PROCESSING &&
                    uiState.isRecognizerAvailable,
                modifier = Modifier.weight(1f)
            )

            OutlinedButton(
                onClick = viewModel::speakResponseAgain,
                enabled = uiState.aiResponse.isNotBlank() &&
                    uiState.status != VoiceStatus.PROCESSING,
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = ZenithNeonCyan
                )
            ) {
                Icon(imageVector = Icons.Filled.VolumeUp, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Hear again")
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedButton(
            onClick = onOpenChat,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = ZenithHackerGreen
            )
        ) {
            Icon(imageVector = Icons.Filled.Send, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Open text chat")
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun InfoCard(title: String, body: String, accent: Color) {
    NeonCard(
        modifier = Modifier.fillMaxWidth(),
        accent = accent,
        contentPadding = 16.dp
    ) {
        Column {
            HudLabel(text = title, color = accent)
            Spacer(modifier = Modifier.height(7.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
