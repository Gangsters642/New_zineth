package com.zenith.assistant.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.zenith.assistant.ui.theme.ZenithElectricBlue
import com.zenith.assistant.ui.theme.ZenithNeonCyan
import com.zenith.assistant.ui.theme.ZenithPurple

enum class OrbState {
    IDLE,
    LISTENING,
    PROCESSING,
    SPEAKING
}

/**
 * Animated central orb. Idle breathes slowly; listening pulses faster and
 * brighter; processing rotates its rings; speaking pulses in purple/blue.
 */
@Composable
fun VoiceOrb(
    state: OrbState,
    modifier: Modifier = Modifier,
    size: Dp = 180.dp,
    onClick: (() -> Unit)? = null
) {
    val transition = rememberInfiniteTransition(label = "voice-orb")

    val pulseDuration = when (state) {
        OrbState.IDLE -> 2400
        OrbState.LISTENING -> 700
        OrbState.PROCESSING -> 1200
        OrbState.SPEAKING -> 900
    }
    val pulseScale by transition.animateFloat(
        initialValue = 0.96f,
        targetValue = when (state) {
            OrbState.IDLE -> 1.02f
            OrbState.LISTENING -> 1.10f
            OrbState.PROCESSING -> 1.04f
            OrbState.SPEAKING -> 1.08f
        },
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = pulseDuration, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb-pulse"
    )
    val ringRotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (state == OrbState.PROCESSING) 1800 else 9000,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb-ring-rotation"
    )

    val coreColors = when (state) {
        OrbState.IDLE -> listOf(ZenithElectricBlue, ZenithPurple)
        OrbState.LISTENING -> listOf(ZenithNeonCyan, ZenithElectricBlue)
        OrbState.PROCESSING -> listOf(ZenithPurple, ZenithElectricBlue)
        OrbState.SPEAKING -> listOf(ZenithPurple, ZenithNeonCyan)
    }
    val ringColor = when (state) {
        OrbState.IDLE -> ZenithElectricBlue
        OrbState.LISTENING -> ZenithNeonCyan
        OrbState.PROCESSING -> ZenithPurple
        OrbState.SPEAKING -> ZenithNeonCyan
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val maxRadius = this.size.minDimension / 2f

            // Outer glow ring.
            drawCircle(
                color = ringColor.copy(alpha = 0.18f),
                radius = maxRadius * 0.98f,
                center = center,
                style = Stroke(width = maxRadius * 0.05f)
            )
            // Rotating arc ring.
            drawArc(
                color = ringColor.copy(alpha = 0.85f),
                startAngle = ringRotation,
                sweepAngle = 110f,
                useCenter = false,
                topLeft = Offset(center.x - maxRadius * 0.86f, center.y - maxRadius * 0.86f),
                size = androidx.compose.ui.geometry.Size(
                    maxRadius * 1.72f,
                    maxRadius * 1.72f
                ),
                style = Stroke(width = maxRadius * 0.035f)
            )
            drawArc(
                color = ZenithPurple.copy(alpha = 0.65f),
                startAngle = ringRotation + 180f,
                sweepAngle = 80f,
                useCenter = false,
                topLeft = Offset(center.x - maxRadius * 0.86f, center.y - maxRadius * 0.86f),
                size = androidx.compose.ui.geometry.Size(
                    maxRadius * 1.72f,
                    maxRadius * 1.72f
                ),
                style = Stroke(width = maxRadius * 0.035f)
            )
        }

        Box(
            modifier = Modifier
                .size(size * 0.58f)
                .scale(pulseScale)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = coreColors + Color(0xFF0A1030)
                    )
                )
                .then(
                    if (onClick != null) Modifier.clickable { onClick() } else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Mic,
                contentDescription = when (state) {
                    OrbState.IDLE -> "Tap to talk to Zenith"
                    OrbState.LISTENING -> "Listening. Tap to stop"
                    OrbState.PROCESSING -> "Zenith is processing"
                    OrbState.SPEAKING -> "Zenith is speaking. Tap to stop"
                },
                tint = Color.White,
                modifier = Modifier.size(size * 0.24f)
            )
        }
    }
}
