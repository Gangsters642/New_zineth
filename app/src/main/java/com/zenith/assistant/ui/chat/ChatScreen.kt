package com.zenith.assistant.ui.chat

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zenith.assistant.domain.model.ChatMessage
import com.zenith.assistant.ui.components.HackerLoader
import com.zenith.assistant.ui.components.HudLabel
import com.zenith.assistant.ui.components.NeonCard
import com.zenith.assistant.ui.components.StatusPill
import com.zenith.assistant.ui.components.WaveformBars
import com.zenith.assistant.ui.components.ZenithLogo
import com.zenith.assistant.ui.theme.ZenithElectricBlue
import com.zenith.assistant.ui.theme.ZenithHackerGreen
import com.zenith.assistant.ui.theme.ZenithMagenta
import com.zenith.assistant.ui.theme.ZenithNeonCyan
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val SUGGESTIONS = listOf(
    "Hello Zenith",
    "What can you do?",
    "Tell me a joke",
    "Motivate me",
    "Explain AI simply"
)

@Composable
fun ChatScreen(viewModel: ChatViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val listState = rememberLazyListState()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.startVoiceInput()
        } else {
            viewModel.onMicrophonePermissionDenied()
        }
    }

    fun onMicClick() {
        if (uiState.isListening) {
            viewModel.stopVoiceInput()
            return
        }
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            viewModel.startVoiceInput()
        } else {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    // Keep the newest message (and the loading row) in view.
    LaunchedEffect(uiState.messages.size, uiState.isLoading) {
        val itemCount = uiState.messages.size + if (uiState.isLoading) 1 else 0
        if (itemCount > 0) {
            listState.animateScrollToItem(itemCount - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // Terminal-style header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ZenithLogo(size = 42.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Chat with Zenith",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                HudLabel(text = "SECURE CHANNEL // TEXT LINK", color = ZenithHackerGreen)
            }
            IconButton(
                onClick = viewModel::clearConversation,
                enabled = uiState.messages.isNotEmpty()
            ) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Clear conversation",
                    tint = if (uiState.messages.isNotEmpty()) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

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
            Spacer(modifier = Modifier.height(12.dp))
        }

        Box(modifier = Modifier.weight(1f)) {
            if (uiState.messages.isEmpty() && !uiState.isLoading) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    ZenithLogo(size = 84.dp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Say hello to Zenith",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Type below, tap the microphone, or pick a starter. " +
                            "Without an API key, Zenith answers in clearly labelled mock mode.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        items(SUGGESTIONS) { suggestion ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(Color(0xCC0A1430))
                                    .border(
                                        1.dp,
                                        ZenithNeonCyan.copy(alpha = 0.55f),
                                        RoundedCornerShape(50)
                                    )
                                    .clickable { viewModel.onInputChange(suggestion) }
                                    .padding(horizontal = 15.dp, vertical = 9.dp)
                            ) {
                                Text(
                                    text = suggestion,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.messages, key = { it.id }) { message ->
                        MessageBubble(
                            message = message,
                            onSpeak = { viewModel.speakMessage(message) },
                            modifier = Modifier.animateItem()
                        )
                    }
                    if (uiState.isLoading) {
                        item(key = "loading") {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.radialGradient(
                                                colors = listOf(
                                                    ZenithMagenta,
                                                    ZenithElectricBlue,
                                                    Color(0xFF050A24)
                                                )
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    ZenithLogo(size = 22.dp)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                HackerLoader()
                            }
                        }
                    }
                }
            }
        }

        AnimatedVisibility(visible = uiState.isListening) {
            Column {
                WaveformBars(active = true, color = ZenithHackerGreen)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    StatusPill(text = "LISTENING", color = ZenithHackerGreen)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Tap the microphone again to stop.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Input bar: glass field + gradient send orb
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { onMicClick() },
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(
                        if (uiState.isListening) {
                            MaterialTheme.colorScheme.error.copy(alpha = 0.22f)
                        } else {
                            Color(0xCC0A1430)
                        }
                    )
                    .border(
                        1.dp,
                        if (uiState.isListening) {
                            MaterialTheme.colorScheme.error
                        } else {
                            ZenithMagenta.copy(alpha = 0.6f)
                        },
                        CircleShape
                    )
            ) {
                Icon(
                    imageVector = Icons.Filled.Mic,
                    contentDescription = if (uiState.isListening) {
                        "Stop voice input"
                    } else {
                        "Voice input"
                    },
                    tint = if (uiState.isListening) {
                        MaterialTheme.colorScheme.error
                    } else {
                        ZenithMagenta
                    }
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            OutlinedTextField(
                value = uiState.input,
                onValueChange = viewModel::onInputChange,
                modifier = Modifier.weight(1f),
                placeholder = { Text("Message Zenith...") },
                shape = RoundedCornerShape(26.dp),
                maxLines = 4,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0xD90A1430),
                    unfocusedContainerColor = Color(0xB30A1430),
                    focusedBorderColor = ZenithNeonCyan,
                    unfocusedBorderColor = ZenithNeonCyan.copy(alpha = 0.35f),
                    cursorColor = ZenithHackerGreen
                )
            )

            Spacer(modifier = Modifier.width(10.dp))

            val canSend = uiState.input.isNotBlank() && !uiState.isLoading
            IconButton(
                onClick = viewModel::sendMessage,
                enabled = canSend,
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(
                            colors = if (canSend) {
                                listOf(ZenithHackerGreen, ZenithNeonCyan)
                            } else {
                                listOf(
                                    ZenithHackerGreen.copy(alpha = 0.30f),
                                    ZenithNeonCyan.copy(alpha = 0.30f)
                                )
                            }
                        )
                    )
            ) {
                Icon(
                    imageVector = Icons.Filled.Send,
                    contentDescription = "Send message",
                    tint = Color(0xFF00222B)
                )
            }
        }
    }
}

@Composable
private fun MessageBubble(
    message: ChatMessage,
    onSpeak: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isUser = message.isFromUser
    val bubbleShape = RoundedCornerShape(
        topStart = 20.dp,
        topEnd = 20.dp,
        bottomStart = if (isUser) 20.dp else 5.dp,
        bottomEnd = if (isUser) 5.dp else 20.dp
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        if (!isUser) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                ZenithMagenta,
                                ZenithElectricBlue,
                                Color(0xFF050A24)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                ZenithLogo(size = 20.dp)
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Column(
            modifier = Modifier.widthIn(max = 300.dp),
            horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .clip(bubbleShape)
                    .background(
                        if (isUser) {
                            Brush.horizontalGradient(
                                colors = listOf(ZenithElectricBlue, ZenithNeonCyan)
                            )
                        } else {
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xE6111E42),
                                    Color(0xD90A0F2B)
                                )
                            )
                        }
                    )
                    .then(
                        if (isUser) {
                            Modifier
                        } else {
                            Modifier.border(
                                1.dp,
                                ZenithMagenta.copy(alpha = 0.45f),
                                bubbleShape
                            )
                        }
                    )
                    .padding(horizontal = 15.dp, vertical = 11.dp)
            ) {
                Text(
                    text = message.content,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (isUser) {
                        Color(0xFF00141A)
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (isUser) "YOU" else "ZENITH",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isUser) ZenithNeonCyan else ZenithMagenta
                )
                Spacer(modifier = Modifier.width(7.dp))
                Text(
                    text = formatTimestamp(message.timestampMillis),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!isUser) {
                    IconButton(
                        onClick = onSpeak,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.VolumeUp,
                            contentDescription = "Speak this response",
                            tint = ZenithNeonCyan,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun formatTimestamp(timestampMillis: Long): String {
    return SimpleDateFormat("h:mm a", Locale.US).format(Date(timestampMillis))
}
