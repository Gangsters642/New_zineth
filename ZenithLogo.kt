package com.zenith.assistant.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.zenith.assistant.ui.theme.ZenithGold
import com.zenith.assistant.ui.theme.ZenithNeonCyan

/**
 * Original ZENITH mark drawn in code: a small crown above a bold "Z".
 * No image assets and no third-party branding.
 */
@Composable
fun ZenithLogo(
    modifier: Modifier = Modifier,
    size: Dp = 84.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val width = this.size.width
        val height = this.size.height
        val strokeWidth = width * 0.075f

        // Crown: three points with a base line, sitting above the Z.
        val crown = Path().apply {
            moveTo(width * 0.24f, height * 0.30f)
            lineTo(width * 0.20f, height * 0.08f)
            lineTo(width * 0.38f, height * 0.20f)
            lineTo(width * 0.50f, height * 0.04f)
            lineTo(width * 0.62f, height * 0.20f)
            lineTo(width * 0.80f, height * 0.08f)
            lineTo(width * 0.76f, height * 0.30f)
            close()
        }
        drawPath(
            path = crown,
            color = ZenithGold,
            style = Stroke(
                width = strokeWidth * 0.8f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        // Z: top bar, diagonal, bottom bar.
        val left = width * 0.24f
        val right = width * 0.76f
        val top = height * 0.42f
        val bottom = height * 0.94f

        drawLine(
            color = ZenithNeonCyan,
            start = Offset(left, top),
            end = Offset(right, top),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
        drawLine(
            color = ZenithNeonCyan,
            start = Offset(right, top),
            end = Offset(left, bottom),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
        drawLine(
            color = ZenithNeonCyan,
            start = Offset(left, bottom),
            end = Offset(right, bottom),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
    }
}
