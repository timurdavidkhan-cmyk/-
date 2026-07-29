package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.theme.RedDanger
import com.example.ui.theme.RedDangerGlow

/**
 * 3D Vintage Industrial Metallic Power Push Button matching the original Geiger counter design in the video!
 * Features a heavy metal bezel with 4 perimeter screws and a large glowing red center button.
 */
@Composable
fun PowerButtonView(
    isPoweredOn: Boolean,
    onTogglePower: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glowScale by animateFloatAsState(
        targetValue = if (isPoweredOn) 1.0f else 0.0f,
        animationSpec = tween(durationMillis = 300),
        label = "power_button_glow"
    )

    Box(
        modifier = modifier
            .size(160.dp)
            .shadow(
                elevation = if (isPoweredOn) 14.dp else 6.dp,
                shape = CircleShape
            )
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF52565C),
                        Color(0xFF2C2F33),
                        Color(0xFF16181A)
                    )
                )
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onTogglePower
            )
            .testTag("power_button"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(160.dp)) {
            val width = size.width
            val height = size.height
            val centerX = width / 2f
            val centerY = height / 2f
            val outerRadius = width / 2f - 4.dp.toPx()

            // 1. Heavy Metal Bezel Rim
            drawCircle(
                color = Color(0xFF6B7077),
                radius = outerRadius,
                center = Offset(centerX, centerY),
                style = Stroke(width = 6.dp.toPx())
            )
            drawCircle(
                color = Color(0xFF1E2023),
                radius = outerRadius - 3.dp.toPx(),
                center = Offset(centerX, centerY),
                style = Stroke(width = 4.dp.toPx())
            )

            // 2. 4 Metal Rivets / Screws around the bezel ring
            val rivetRadius = 4.5.dp.toPx()
            val rivetDist = outerRadius - 12.dp.toPx()
            val rivetAngles = listOf(45f, 135f, 225f, 315f)

            rivetAngles.forEach { angleDeg ->
                val rad = Math.toRadians(angleDeg.toDouble())
                val rx = centerX + (rivetDist * Math.cos(rad)).toFloat()
                val ry = centerY + (rivetDist * Math.sin(rad)).toFloat()

                drawCircle(
                    color = Color(0xFF888D96),
                    radius = rivetRadius,
                    center = Offset(rx, ry)
                )
                drawCircle(
                    color = Color(0xFF222428),
                    radius = rivetRadius - 1.5.dp.toPx(),
                    center = Offset(rx, ry)
                )
                // Screw Slot Line
                drawLine(
                    color = Color(0xFF111214),
                    start = Offset(rx - rivetRadius * 0.6f, ry),
                    end = Offset(rx + rivetRadius * 0.6f, ry),
                    strokeWidth = 1.5.dp.toPx()
                )
            }

            // 3. Inner Push Button Base Recess
            val buttonRadius = outerRadius - 26.dp.toPx()
            drawCircle(
                color = Color(0xFF0F1012),
                radius = buttonRadius + 2.dp.toPx(),
                center = Offset(centerX, centerY)
            )

            // 4. Large Circular Red Push Button Surface
            val buttonColors = if (isPoweredOn) {
                listOf(
                    Color(0xFFFF5252), // Bright illuminated red center
                    Color(0xFFD32F2F),
                    Color(0xFF8B0000)
                )
            } else {
                listOf(
                    Color(0xFF7A1C1C), // Dark unlit metallic red
                    Color(0xFF4A0F0F),
                    Color(0xFF260505)
                )
            }

            drawCircle(
                brush = Brush.radialGradient(
                    colors = buttonColors,
                    center = Offset(centerX - buttonRadius * 0.25f, centerY - buttonRadius * 0.25f),
                    radius = buttonRadius * 1.2f
                ),
                radius = buttonRadius,
                center = Offset(centerX, centerY)
            )

            // Button Outer Silver Ring Accent
            drawCircle(
                color = Color(0xFFD6DADF),
                radius = buttonRadius,
                center = Offset(centerX, centerY),
                style = Stroke(width = 2.5.dp.toPx())
            )

            // 5. Active Power Glow Halo when turned ON
            if (glowScale > 0f) {
                drawCircle(
                    color = RedDangerGlow.copy(alpha = 0.45f * glowScale),
                    radius = buttonRadius * 1.15f,
                    center = Offset(centerX, centerY)
                )
            }

            // 6. 3D Curved Light Reflection Highlight (top left curvature)
            val highlightRadius = buttonRadius * 0.70f
            drawCircle(
                color = Color.White.copy(alpha = if (isPoweredOn) 0.35f else 0.15f),
                radius = highlightRadius,
                center = Offset(centerX - buttonRadius * 0.22f, centerY - buttonRadius * 0.22f)
            )
        }
    }
}
