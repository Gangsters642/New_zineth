package com.zenith.assistant.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zenith.assistant.ui.components.CyberPrimaryButton
import com.zenith.assistant.ui.components.GlitchText
import com.zenith.assistant.ui.components.HudLabel
import com.zenith.assistant.ui.components.HudRing
import com.zenith.assistant.ui.components.NeonCard
import com.zenith.assistant.ui.components.OrbState
import com.zenith.assistant.ui.components.SectionHeader
import com.zenith.assistant.ui.components.StatusPill
import com.zenith.assistant.ui.components.VoiceOrb
import com.zenith.assistant.ui.components.WaveformBars
import com.zenith.assistant.ui.components.ZenithLogo
import com.zenith.assistant.ui.theme.ZenithElectricBlue
import com.zenith.assistant.ui.theme.ZenithHackerGreen
import com.zenith.assistant.ui.theme.ZenithMagenta
import com.zenith.assistant.ui.theme.ZenithNeonCyan
import com.zenith.assistant.ui.theme.ZenithPurple
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onTalkToZenith: () -> Unit,
    onOpenChat: () -> Unit,
    onOpenVoice: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Staggered entrance so the dashboard assembles like a HUD.
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(80)
        entered = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top HUD row: system status + settings shortcut.
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            StatusPill(text = "SYS.ONLINE")
            IconButton(onClick = onOpenSettings) {
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = "Open settings",
                    tint = ZenithNeonCyan
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        AnimatedVisibility(
            visible = entered,
            enter = fadeIn() + slideInVertically(initialOffsetY = { it / 4 })
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                ZenithLogo(size = 72.dp)
                GlitchText(
                    text = "ZENITH",
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                HudLabel(text = "THINK // ASSIST // AUTOMATE", color = ZenithHackerGreen)
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = uiState.greeting,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Text(
            text = "I am Zenith, your personal AI companion.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(14.dp))

        StatusPill(
            text = uiState.statusText.uppercase(),
            color = if (uiState.isMockMode) ZenithNeonCyan else ZenithHackerGreen
        )

        Spacer(modifier = Modifier.height(8.dp))

        // AI core: HUD ring + animated orb. Tapping opens voice.
        Box(contentAlignment = Alignment.Center) {
            HudRing(modifier = Modifier.size(228.dp))
            VoiceOrb(
                state = OrbState.IDLE,
                size = 196.dp,
                onClick = onTalkToZenith
            )
        }

        WaveformBars(
            active = false,
            color = ZenithNeonCyan,
            modifier = Modifier.padding(horizontal = 26.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        CyberPrimaryButton(
            text = "Talk to Zenith",
            icon = Icons.Filled.Mic,
            onClick = onTalkToZenith,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(26.dp))

        SectionHeader(title = "Quick Actions")

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickActionCard(
                title = "Text Chat",
                subtitle = "Type to Zenith",
                icon = Icons.Filled.Send,
                accent = ZenithHackerGreen,
                modifier = Modifier.weight(1f),
                onClick = onOpenChat
            )
            QuickActionCard(
                title = "Voice",
                subtitle = "Speak and listen",
                icon = Icons.Filled.Mic,
                accent = ZenithMagenta,
                modifier = Modifier.weight(1f),
                onClick = onOpenVoice
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickActionCard(
                title = "AI Provider",
                subtitle = if (uiState.isMockMode) "Mock mode active" else "API mode active",
                icon = Icons.Filled.Star,
                accent = ZenithPurple,
                modifier = Modifier.weight(1f),
                onClick = onOpenSettings
            )
            QuickActionCard(
                title = "Settings",
                subtitle = "Voice, theme, API",
                icon = Icons.Filled.Settings,
                accent = ZenithNeonCyan,
                modifier = Modifier.weight(1f),
                onClick = onOpenSettings
            )
        }

        Spacer(modifier = Modifier.height(26.dp))

        SectionHeader(
            title = "System Modules",
            subtitle = "Planned for later phases — clearly marked, never faked."
        )

        PlaceholderCard(
            title = "Memory",
            body = "Long-term memory is planned for a later phase. " +
                "In Phase 1, Zenith does not store your conversations permanently.",
            accent = ZenithElectricBlue
        )
        Spacer(modifier = Modifier.height(12.dp))
        PlaceholderCard(
            title = "Automation",
            body = "Android automation is planned for a later phase. " +
                "Nothing on your phone is controlled automatically in Phase 1.",
            accent = ZenithMagenta
        )

        Spacer(modifier = Modifier.height(22.dp))

        HudLabel(
            text = "ZENITH CORE v0.2.0 // CYBER UI ONLINE",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(18.dp))
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    NeonCard(
        modifier = modifier,
        accent = accent,
        onClick = onClick,
        contentPadding = 16.dp
    ) {
        Column {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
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
    }
}

@Composable
private fun PlaceholderCard(title: String, body: String, accent: Color) {
    NeonCard(
        modifier = Modifier.fillMaxWidth(),
        accent = accent.copy(alpha = 0.6f),
        contentPadding = 16.dp
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Build,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.width(9.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.width(10.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(accent.copy(alpha = 0.16f))
                        .padding(horizontal = 9.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "NOT ACTIVE YET",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
