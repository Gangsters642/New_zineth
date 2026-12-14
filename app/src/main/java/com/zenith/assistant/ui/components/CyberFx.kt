package com.zenith.assistant.ui.components

import android.graphics.Paint
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zenith.assistant.ui.theme.ZenithBackground
import com.zenith.assistant.ui.theme.ZenithElectricBlue
import com.zenith.assistant.ui.theme.ZenithHackerGreen
import com.zenith.assistant.ui.theme.ZenithMagenta
import com.zenith.assistant.ui.theme.ZenithNeonCyan
import com.zenith.assistant.ui.theme.ZenithPurple
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import kotlin.random.Random

/**
 * Shared "Cyber Core" visual effects for ZENITH v0.2.0:
 * animated matrix-rain / VR-grid background, boot splash, neon glass
 * cards, HUD section headers, hacker loader and waveform bars.
 * Pure UI — no app logic lives here.
 */

@Composable
fun CyberBackground(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "cyber-bg")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 60_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bg-phase"
    )

    // Deterministic pseudo-random layout so the scene is stable.
    val stars = remember {
        val random = Random(42)
        List(80) { Triple(random.nextFloat(), random.nextFloat(), 0.3f + random.nextFloat() * 0.7f) }
    }
    val columns = remember {
        val random = Random(7)
        val glyphs = "01<>/\\#\$%&@*+=Σπλ"
        List(18) {
            Triple(
                random.nextFloat(),                 // x position (fraction)
                0.25f + random.nextFloat() * 0.75f, // fall speed factor
                buildString {
                    repeat(10) { append(glyphs[random.nextInt(glyphs.length)]) }
                }
            )
        }
    }

    Box(
        modifier = modifier.background(
            Brush.verticalGradient(
                colors = listOf(
                    ZenithBackground,
                    Color(0xFF070B22),
                    Color(0xFF0D0524),
                    ZenithBackground
                )
            )
        )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val t = phase * 60f // seconds in the loop

            // Nebula glows
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x553A0CA3), Color.Transparent),
                    center = Offset(w * 0.15f, h * 0.14f),
                    radius = w * 0.55f
                ),
                radius = w * 0.55f,
                center = Offset(w * 0.15f, h * 0.14f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x44006B7A), Color.Transparent),
                    center = Offset(w * 0.92f, h * 0.36f),
                    radius = w * 0.5f
                ),
                radius = w * 0.5f,
                center = Offset(w * 0.92f, h * 0.36f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x335E0B4D), Color.Transparent),
                    center = Offset(w * 0.5f, h * 0.98f),
                    radius = w * 0.6f
                ),
                radius = w * 0.6f,
                center = Offset(w * 0.5f, h * 0.98f)
            )

            // Twinkling stars
            for ((sx, sy, depth) in stars) {
                val twinkle = 0.4f + 0.6f * abs(sin(t * 1.6f + sx * 24f))
                drawCircle(
                    color = Color(0xFFBFF3FF).copy(alpha = 0.55f * twinkle * depth),
                    radius = 2.6f * depth,
                    center = Offset(sx * w, sy * h)
                )
            }

            // Matrix rain
            val glyphPaint = Paint().apply {
                isAntiAlias = true
                typeface = android.graphics.Typeface.MONOSPACE
                textSize = 30f
                textAlign = Paint.Align.CENTER
            }
            for ((fx, speed, glyphs) in columns) {
                val x = fx * w
                val trail = glyphs.length * 34f
                val headY = ((t * speed * 130f) % (h + trail)) - trail
                for (i in glyphs.indices) {
                    val y = headY - i * 34f
                    if (y < -20f || y > h + 20f) continue
                    val alpha = (1f - i.toFloat() / glyphs.length) * 0.30f
                    glyphPaint.color = (if (i == 0) ZenithHackerGreen else Color(0xFF00C853))
                        .copy(alpha = alpha.coerceIn(0.03f, 0.4f)).toArgb()
                    drawContext.canvas.nativeCanvas.drawText(
                        glyphs[i].toString(), x, y, glyphPaint
                    )
                }
            }

            // VR perspective grid floor rushing toward the viewer
            val horizon = h * 0.46f
            val vanishX = w / 2f
            for (i in -8..8) {
                drawLine(
                    color = ZenithNeonCyan.copy(alpha = 0.10f),
                    start = Offset(vanishX, horizon),
                    end = Offset(w / 2f + i * w * 0.16f, h),
                    strokeWidth = 1.6f
                )
            }
            val gridPhase = (t * 0.5f) % 1f
            for (i in 0 until 12) {
                val p = (i + gridPhase) / 12f
                val y = horizon + p * p * (h - horizon)
                drawLine(
                    color = ZenithMagenta.copy(alpha = 0.03f + 0.13f * p),
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1.6f
                )
            }
            drawLine(
                color = ZenithNeonCyan.copy(alpha = 0.28f),
                start = Offset(0f, horizon),
                end = Offset(w, horizon),
                strokeWidth = 2f
            )
        }
    }
}

/** Boot sequence overlay shown once when the app opens. */
@Composable
fun BootSplash() {
    var visible by remember { mutableStateOf(true) }
    var progress by remember { mutableStateOf(0f) }

    LaunchedEffect(Unit) {
        val steps = 26
        repeat(steps) {
            progress = (it + 1) / steps.toFloat()
            delay(52)
        }
        delay(220)
        visible = false
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut(animationSpec = tween(420))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ZenithBackground.copy(alpha = 0.97f)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 36.dp)
            ) {
                ZenithLogo(size = 92.dp)
                Spacer(modifier = Modifier.height(14.dp))
                GlitchText(
                    text = "ZENITH",
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(22.dp))
                val lines = listOf(
                    "> BOOTING NEURAL CORE...",
                    "> LOADING VOICE ENGINE...",
                    "> HACKER MODE: ON"
                )
                lines.forEachIndexed { index, line ->
                    if (progress > index / lines.size.toFloat()) {
                        Text(
                            text = line,
                            style = MaterialTheme.typography.labelLarge,
                            color = ZenithHackerGreen,
                            modifier = Modifier.padding(vertical = 3.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50)),
                    color = ZenithHackerGreen,
                    trackColor = ZenithNeonCyan.copy(alpha = 0.18f),
                    strokeCap = StrokeCap.Round
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = ZenithNeonCyan
                )
            }
        }
    }
}

/** Title text with a periodic RGB-split glitch. */
@Composable
fun GlitchText(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "glitch")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "glitch-phase"
    )
    val glitching = phase < 0.035f
    Box(modifier = modifier) {
        if (glitching) {
            Text(
                text = text,
                style = style,
                color = ZenithMagenta.copy(alpha = 0.8f),
                modifier = Modifier.offset(x = 2.dp)
            )
            Text(
                text = text,
                style = style,
                color = ZenithNeonCyan.copy(alpha = 0.8f),
                modifier = Modifier.offset(x = (-2).dp)
            )
        }
        Text(text = text, style = style, color = color)
    }
}

/** Neon glass card used across every screen. */
@Composable
fun NeonCard(
    modifier: Modifier = Modifier,
    accent: Color = ZenithNeonCyan,
    onClick: (() -> Unit)? = null,
    contentPadding: Dp = 18.dp,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xE6111E42),
                        Color(0xD90A0F2B)
                    )
                )
            )
            .border(
                width = 1.2.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.85f),
                        ZenithPurple.copy(alpha = 0.45f),
                        accent.copy(alpha = 0.25f)
                    )
                ),
                shape = shape
            )
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(contentPadding)
    ) {
        content()
    }
}

/** HUD-style section header: `// TITLE` with a fading rule. */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "// ${title.uppercase()}",
                style = MaterialTheme.typography.labelLarge,
                color = ZenithNeonCyan
            )
            Spacer(modifier = Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                ZenithNeonCyan.copy(alpha = 0.7f),
                                Color.Transparent
                            )
                        )
                    )
            )
        }
        if (subtitle != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}

/** Blinking status pill, e.g. `● SYS.ONLINE`. */
@Composable
fun StatusPill(
    text: String,
    color: Color = ZenithHackerGreen,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "status-pill")
    val alpha by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 750, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pill-alpha"
    )
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(Color(0xCC0A1430))
            .border(1.dp, color.copy(alpha = 0.55f), RoundedCornerShape(50))
            .padding(horizontal = 13.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .graphicsLayer { this.alpha = alpha }
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

/** Terminal-style loading indicator with animated dots and scan bar. */
@Composable
fun HackerLoader(
    text: String = "ZENITH IS THINKING",
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "hacker-loader")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "loader-phase"
    )
    val dots = ".".repeat(1 + (phase * 3).toInt().coerceIn(0, 2))
    Column(modifier = modifier) {
        Text(
            text = "> $text$dots",
            style = MaterialTheme.typography.labelLarge,
            color = ZenithHackerGreen
        )
        Spacer(modifier = Modifier.height(7.dp))
        Box(
            modifier = Modifier
                .width(168.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(50))
                .background(ZenithNeonCyan.copy(alpha = 0.15f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.38f)
                    .height(4.dp)
                    .graphicsLayer {
                        translationX = (phase * 1.9f - 0.45f) * size.width * 1.65f
                    }
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(ZenithHackerGreen, ZenithNeonCyan)
                        )
                    )
            )
        }
    }
}

/** Animated equalizer bars for voice states. */
@Composable
fun WaveformBars(
    active: Boolean,
    color: Color = ZenithNeonCyan,
    modifier: Modifier = Modifier,
    barCount: Int = 24
) {
    val transition = rememberInfiniteTransition(label = "waveform")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (active) 900 else 2600,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave-phase"
    )
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
    ) {
        val slot = size.width / barCount
        val barWidth = slot * 0.52f
        for (i in 0 until barCount) {
            val wave = abs(sin(phase + i * 0.55f))
            val wave2 = abs(sin(phase * 1.7f + i * 1.15f))
            val amplitude = if (active) 0.25f + 0.75f * wave * wave2 else 0.14f + 0.2f * wave
            val barHeight = size.height * amplitude
            val x = i * slot + (slot - barWidth) / 2f
            val y = (size.height - barHeight) / 2f
            drawRoundRect(
                color = if (i % 5 == 4) ZenithMagenta.copy(alpha = 0.85f)
                else color.copy(alpha = 0.55f + 0.45f * amplitude),
                topLeft = Offset(x, y),
                size = androidx.compose.ui.geometry.Size(barWidth, barHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(barWidth / 2f)
            )
        }
    }
}

/** Primary call-to-action with the signature cyan→green gradient. */
@Composable
fun CyberPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(56.dp),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = ZenithNeonCyan,
            contentColor = Color(0xFF00222B),
            disabledContainerColor = ZenithNeonCyan.copy(alpha = 0.30f),
            disabledContentColor = Color(0xFF00222B).copy(alpha = 0.6f)
        )
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null)
            Spacer(modifier = Modifier.width(10.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

/** Small monospace HUD label. */
@Composable
fun HudLabel(
    text: String,
    color: Color = ZenithNeonCyan,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = TextStyle(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            letterSpacing = 1.6.sp
        ),
        color = color,
        modifier = modifier
    )
}

/** Rotating HUD ring decoration, drawn behind hero elements. */
@Composable
fun HudRing(
    modifier: Modifier = Modifier,
    color: Color = ZenithNeonCyan
) {
    val transition = rememberInfiniteTransition(label = "hud-ring")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "hud-rotation"
    )
    Canvas(modifier = modifier) {
        val maxRadius = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)
        drawArc(
            color = color.copy(alpha = 0.55f),
            startAngle = rotation,
            sweepAngle = 100f,
            useCenter = false,
            topLeft = Offset(center.x - maxRadius, center.y - maxRadius),
            size = androidx.compose.ui.geometry.Size(maxRadius * 2, maxRadius * 2),
            style = Stroke(width = 3f, cap = StrokeCap.Round)
        )
        drawArc(
            color = ZenithMagenta.copy(alpha = 0.45f),
            startAngle = rotation + 190f,
            sweepAngle = 70f,
            useCenter = false,
            topLeft = Offset(center.x - maxRadius * 0.88f, center.y - maxRadius * 0.88f),
            size = androidx.compose.ui.geometry.Size(maxRadius * 1.76f, maxRadius * 1.76f),
            style = Stroke(width = 2.4f, cap = StrokeCap.Round)
        )
        // Tick marks
        for (i in 0 until 24) {
            val angle = Math.toRadians((i * 15f + rotation * 0.4f).toDouble())
            val inner = maxRadius * 0.94f
            val outer = maxRadius * 1.0f
            drawLine(
                color = color.copy(alpha = 0.35f),
                start = Offset(
                    center.x + (inner * kotlin.math.cos(angle)).toFloat(),
                    center.y + (inner * kotlin.math.sin(angle)).toFloat()
                ),
                end = Offset(
                    center.x + (outer * kotlin.math.cos(angle)).toFloat(),
                    center.y + (outer * kotlin.math.sin(angle)).toFloat()
                ),
                strokeWidth = 2f,
                cap = StrokeCap.Round
            )
        }
    }
}
