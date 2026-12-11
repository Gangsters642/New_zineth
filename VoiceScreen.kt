package com.zenith.assistant.ui.voice

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zenith.assistant.ui.components.OrbState
import com.zenith.assistant.ui.components.VoiceOrb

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
        Text(
            text = "Natural voice conversation, powered by your device speech engine.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(28.dp))

        VoiceOrb(
            state = orbState,
            size = 240.dp,
            onClick = { onOrbClick() }
        )

        Spacer(modifier = Modifier.height(20.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            if (uiState.status == VoiceStatus.PROCESSING) {
                CircularProgressIndicator(
                    modifier = Modifier.height(20.dp),
                    color = MaterialTheme.colorScheme.primary,
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
            }
            Text(
                text = statusText,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (!uiState.isRecognizerAvailable) {
            InfoCard(
                title = "Speech recognition unavailable",
                body = "This device does not provide a speech recognition service. " +
                    "Text chat still works fully."
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        uiState.errorMessage?.let { error ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Row(
                    modifier = Modifier.padding(
                        start = 14.dp,
                        end = 6.dp,
                        top = 8.dp,
                        bottom = 8.dp
                    ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = error,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = viewModel::dismissError) {
                        Text("Dismiss")
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        if (uiState.recognizedText.isNotBlank()) {
            InfoCard(
                title = "You said",
                body = uiState.recognizedText
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (uiState.aiResponse.isNotBlank()) {
            InfoCard(
                title = "Zenith",
                body = uiState.aiResponse
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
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
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp),
                shape = RoundedCornerShape(26.dp)
            ) {
                Icon(imageVector = Icons.Filled.Mic, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    when (uiState.status) {
                        VoiceStatus.LISTENING -> "Stop listening"
                        VoiceStatus.SPEAKING -> "Stop speaking"
                        VoiceStatus.PROCESSING -> "Processing"
                        VoiceStatus.IDLE -> "Start listening"
                    }
                )
            }

            OutlinedButton(
                onClick = viewModel::speakResponseAgain,
                enabled = uiState.aiResponse.isNotBlank() &&
                    uiState.status != VoiceStatus.PROCESSING,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp),
                shape = RoundedCornerShape(26.dp)
            ) {
                Icon(imageVector = Icons.Filled.VolumeUp, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Hear again")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(onClick = onOpenChat) {
            Icon(imageVector = Icons.Filled.Send, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Open text chat")
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun InfoCard(title: String, body: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
