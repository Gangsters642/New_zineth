package com.zenith.assistant.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.zenith.assistant.ui.theme.ZenithElectricBlue
import com.zenith.assistant.ui.theme.ZenithHackerGreen
import com.zenith.assistant.ui.theme.ZenithMagenta
import com.zenith.assistant.ui.theme.ZenithNeonCyan
import com.zenith.assistant.ui.theme.ZenithPurple
import kotlin.math.cos
import kotlin.math.sin

enum class OrbState {
    IDLE,
    LISTENING,
    PROCESSING,
    SPEAKING
}

/**
 * Animated central orb — Zenith's presence. Idle breathes slowly;
 * listening pulses fast in hacker green; processing spins its HUD rings;
 * speaking pulses magenta/cyan. Orbiting particles and tick rings give
 * it the future-tech reactor feel.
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
        OrbState.LISTENING -> 650
        OrbState.PROCESSING -> 1100
        OrbState.SPEAKING -> 850
    }
    val pulseScale by transition.animateFloat(
        initialValue = 0.96f,
        targetValue = when (state) {
            OrbState.IDLE -> 1.02f
            OrbState.LISTENING -> 1.11f
            OrbState.PROCESSING -> 1.04f
            OrbState.SPEAKING -> 1.09f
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
                durationMillis = if (state == OrbState.PROCESSING) 1600 else 9000,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb-ring-rotation"
    )
    val glowAlpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = pulseDuration, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb-glow"
    )

    val coreColors = when (state) {
        OrbState.IDLE -> listOf(ZenithElectricBlue, ZenithPurple)
        OrbState.LISTENING -> listOf(ZenithHackerGreen, ZenithNeonCyan)
        OrbState.PROCESSING -> listOf(ZenithPurple, ZenithElectricBlue)
        OrbState.SPEAKING -> listOf(ZenithMagenta, ZenithNeonCyan)
    }
    val ringColor = when (state) {
        OrbState.IDLE -> ZenithElectricBlue
        OrbState.LISTENING -> ZenithHackerGreen
        OrbState.PROCESSING -> ZenithPurple
        OrbState.SPEAKING -> ZenithMagenta
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val maxRadius = this.size.minDimension / 2f

            // Soft outer glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ringColor.copy(alpha = 0.34f * glowAlpha),
                        Color.Transparent
                    ),
                    center = center,
                    radius = maxRadius
                ),
                radius = maxRadius,
                center = center
            )
            // Outer glow ring
            drawCircle(
                color = ringColor.copy(alpha = 0.20f),
                radius = maxRadius * 0.98f,
                center = center,
                style = Stroke(width = maxRadius * 0.045f)
            )
            // Tick ring
            for (i in 0 until 36) {
                val angle = Math.toRadians((i * 10f - ringRotation * 0.35f).toDouble())
                val inner = maxRadius * 0.90f
                val outer = maxRadius * if (i % 3 == 0) 0.97f else 0.94f
                drawLine(
                    color = ringColor.copy(alpha = if (i % 3 == 0) 0.75f else 0.35f),
                    start = Offset(
                        center.x + (inner * cos(angle)).toFloat(),
                        center.y + (inner * sin(angle)).toFloat()
                    ),
                    end = Offset(
                        center.x + (outer * cos(angle)).toFloat(),
                        center.y + (outer * sin(angle)).toFloat()
                    ),
                    strokeWidth = 2.4f,
                    cap = StrokeCap.Round
                )
            }
            // Rotating arc rings (counter-rotating)
            drawArc(
                color = ringColor.copy(alpha = 0.9f),
                startAngle = ringRotation,
                sweepAngle = 115f,
                useCenter = false,
                topLeft = Offset(center.x - maxRadius * 0.84f, center.y - maxRadius * 0.84f),
                size = Size(maxRadius * 1.68f, maxRadius * 1.68f),
                style = Stroke(width = maxRadius * 0.035f, cap = StrokeCap.Round)
            )
            drawArc(
                color = ZenithMagenta.copy(alpha = 0.65f),
                startAngle = -ringRotation + 180f,
                sweepAngle = 85f,
                useCenter = false,
                topLeft = Offset(center.x - maxRadius * 0.76f, center.y - maxRadius * 0.76f),
                size = Size(maxRadius * 1.52f, maxRadius * 1.52f),
                style = Stroke(width = maxRadius * 0.03f, cap = StrokeCap.Round)
            )
            drawArc(
                color = ZenithNeonCyan.copy(alpha = 0.55f),
                startAngle = ringRotation * 1.6f + 60f,
                sweepAngle = 55f,
                useCenter = false,
                topLeft = Offset(center.x - maxRadius * 0.68f, center.y - maxRadius * 0.68f),
                size = Size(maxRadius * 1.36f, maxRadius * 1.36f),
                style = Stroke(width = maxRadius * 0.028f, cap = StrokeCap.Round)
            )
            // Orbiting particles
            for (i in 0 until 7) {
                val angle = Math.toRadians(
                    (ringRotation * (1f + i * 0.13f) + i * 51.4f).toDouble()
                )
                val orbit = maxRadius * (0.80f + (i % 3) * 0.07f)
                drawCircle(
                    color = if (i % 3 == 0) ZenithMagenta else ZenithNeonCyan,
                    radius = maxRadius * 0.022f,
                    center = Offset(
                        center.x + (orbit * cos(angle)).toFloat(),
                        center.y + (orbit * sin(angle)).toFloat()
                    )
                )
            }
        }

        Box(
            modifier = Modifier
                .size(size * 0.58f)
                .scale(pulseScale)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = coreColors + Color(0xFF050A24)
                    )
                )
                .border(1.6.dp, ringColor.copy(alpha = 0.85f), CircleShape)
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
