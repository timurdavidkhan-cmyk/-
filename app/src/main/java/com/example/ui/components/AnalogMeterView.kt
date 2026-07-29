package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.RedDanger
import com.example.ui.theme.RedDangerGlow
import kotlin.math.cos
import kotlin.math.sin

/**
 * Authentic Vintage Arched Analog Meter Gauge inspired by classical radiation detectors (0..20 scale).
 * Features an off-white aged scale plate, yellow (10..15) and red (15..20) bands, pivoting needle,
 * red indicator LED, metallic bezel frame, and a SECRET TOUCH AREA on the right side of the gauge!
 */
@Composable
fun AnalogMeterView(
    usvh: Float,
    isPoweredOn: Boolean,
    isCounterBroken: Boolean,
    showSecretHint: Boolean,
    onSecretPress: () -> Unit,
    onSecretRelease: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Map radiation level to scale 0..20 (needle angle -55 deg to +55 deg)
    val displayValue = if (isPoweredOn) {
        if (isCounterBroken) 25f else usvh
    } else {
        0f
    }

    // Normalized scale mapping (0 to 20+ scale)
    val normalized = (displayValue / 20.0f).coerceIn(0f, 1.25f)
    val targetAngle = -55f + (normalized * 110f)

    val animatedAngle by animateFloatAsState(
        targetValue = targetAngle,
        animationSpec = spring(
            dampingRatio = if (isCounterBroken) Spring.DampingRatioHighBouncy else Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "meter_needle_angle"
    )

    // Needle jitter effect when broken/overloaded
    val infiniteTransition = rememberInfiniteTransition(label = "needle_shake")
    val needleJitter by infiniteTransition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(40, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "jitter"
    )

    // Red LED blink transition when overloaded or active pulse
    val ledBlink by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(150, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "led_blink"
    )

    val textMeasurer = rememberTextMeasurer()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(220.dp)
            .shadow(12.dp, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF5A5D62), // Aged metallic chrome frame gradient
                        Color(0xFF2C2F33),
                        Color(0xFF1E2024)
                    )
                )
            )
            .border(3.dp, Color(0xFF7A7E85), RoundedCornerShape(20.dp))
            .border(6.dp, Color(0xFF1A1C1E), RoundedCornerShape(20.dp))
            .padding(12.dp)
            .testTag("analog_meter_view")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val centerX = width / 2f
            val centerY = height * 1.15f
            val radius = height * 0.95f

            // 1. Heavy Metal Bezel Inner Recess Shadow
            drawRoundRect(
                color = Color(0xFF15171A),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(14.dp.toPx(), 14.dp.toPx())
            )

            // 2. Off-White Vintage Aged Dial Face Background
            val dialBounds = Rect(
                left = 12.dp.toPx(),
                top = 12.dp.toPx(),
                right = width - 12.dp.toPx(),
                bottom = height - 12.dp.toPx()
            )

            val dialPath = Path().apply {
                addRoundRect(
                    androidx.compose.ui.geometry.RoundRect(
                        dialBounds,
                        androidx.compose.ui.geometry.CornerRadius(12.dp.toPx(), 12.dp.toPx())
                    )
                )
            }

            // Aged Paper Gradient Fill
            drawPath(
                path = dialPath,
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFBF8EE), // Cream vintage paper
                        Color(0xFFECE6D3),
                        Color(0xFFD4CCB8)  // Slightly yellowed patina border
                    ),
                    center = Offset(centerX, centerY - radius * 0.5f),
                    radius = radius
                )
            )

            // Inner Dial Plate Border
            drawPath(
                path = dialPath,
                color = Color(0xFF4A463B),
                style = Stroke(width = 2.dp.toPx())
            )

            // Arc geometry bounds
            val arcRect = Size(radius * 2, radius * 2)
            val arcTopLeft = Offset(centerX - radius, centerY - radius)

            // 3. Colored Warning Bands on Scale Arc
            // Normal (0 to 10): Thin black stroke
            drawArc(
                color = Color(0xFF2A2824),
                startAngle = 215f,
                sweepAngle = 55f,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcRect,
                style = Stroke(width = 3.dp.toPx())
            )

            // Amber Warning Arc (10 to 15)
            drawArc(
                color = Color(0xFFE5A823),
                startAngle = 270f,
                sweepAngle = 27.5f,
                useCenter = true,
                topLeft = arcTopLeft,
                size = arcRect
            )
            drawArc(
                color = Color(0xFF2A2824),
                startAngle = 270f,
                sweepAngle = 27.5f,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcRect,
                style = Stroke(width = 2.dp.toPx())
            )

            // Red Danger Arc (15 to 20+)
            drawArc(
                color = Color(0xFFD32F2F),
                startAngle = 297.5f,
                sweepAngle = 27.5f,
                useCenter = true,
                topLeft = arcTopLeft,
                size = arcRect
            )
            drawArc(
                color = Color(0xFF2A2824),
                startAngle = 297.5f,
                sweepAngle = 27.5f,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcRect,
                style = Stroke(width = 2.dp.toPx())
            )

            // Cover lower center with dial inner face to hide pie chart center
            val innerMaskRadius = radius * 0.82f
            drawCircle(
                color = Color(0xFFECE6D3),
                radius = innerMaskRadius,
                center = Offset(centerX, centerY)
            )
            drawCircle(
                color = Color(0xFF2A2824),
                radius = innerMaskRadius,
                center = Offset(centerX, centerY),
                style = Stroke(width = 2.dp.toPx())
            )

            // 4. Tick Marks & Numbers (0, 5, 10, 15, 20) matching the vintage video image!
            val scaleValues = listOf(
                0f to "0",
                2.5f to "",
                5f to "5",
                7.5f to "",
                10f to "10",
                12.5f to "",
                15f to "15",
                17.5f to "",
                20f to "20"
            )

            scaleValues.forEach { (valNum, label) ->
                val norm = valNum / 20.0f
                val tickDeg = -55f + (norm * 110f)
                val tickRad = Math.toRadians((tickDeg - 90).toDouble())

                val isMajor = label.isNotEmpty()
                val tickInnerR = if (isMajor) radius * 0.82f else radius * 0.85f
                val tickOuterR = radius * 0.96f

                val startX = centerX + (tickInnerR * cos(tickRad)).toFloat()
                val startY = centerY + (tickInnerR * sin(tickRad)).toFloat()
                val endX = centerX + (tickOuterR * cos(tickRad)).toFloat()
                val endY = centerY + (tickOuterR * sin(tickRad)).toFloat()

                drawLine(
                    color = Color(0xFF1C1B18),
                    start = Offset(startX, startY),
                    end = Offset(endX, endY),
                    strokeWidth = if (isMajor) 3.dp.toPx() else 1.5.dp.toPx(),
                    cap = StrokeCap.Square
                )

                if (isMajor) {
                    val textR = radius * 0.72f
                    val textX = centerX + (textR * cos(tickRad)).toFloat()
                    val textY = centerY + (textR * sin(tickRad)).toFloat()

                    val textResult = textMeasurer.measure(
                        text = label,
                        style = TextStyle(
                            color = Color(0xFF1F1D19),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Serif
                        )
                    )

                    drawText(
                        textLayoutResult = textResult,
                        topLeft = Offset(textX - textResult.size.width / 2f, textY - textResult.size.height / 2f)
                    )
                }
            }

            // Sub-micro tick lines between numbers
            for (i in 0..40) {
                val norm = i / 40.0f
                val tickDeg = -55f + (norm * 110f)
                val tickRad = Math.toRadians((tickDeg - 90).toDouble())
                val startX = centerX + (radius * 0.90f * cos(tickRad)).toFloat()
                val startY = centerY + (radius * 0.90f * sin(tickRad)).toFloat()
                val endX = centerX + (radius * 0.96f * cos(tickRad)).toFloat()
                val endY = centerY + (radius * 0.96f * sin(tickRad)).toFloat()

                drawLine(
                    color = Color(0xFF38352F),
                    start = Offset(startX, startY),
                    end = Offset(endX, endY),
                    strokeWidth = 1.dp.toPx()
                )
            }

            // 5. Vintage Red Indicator LED Light (bottom right of dial face)
            val ledX = width - 42.dp.toPx()
            val ledY = height - 36.dp.toPx()
            val ledRadius = 7.dp.toPx()

            val isLedActive = isPoweredOn && (isCounterBroken || displayValue > 15f || (displayValue > 0.3f && System.currentTimeMillis() % 600 < 300))
            val ledColor = if (isLedActive) {
                RedDanger.copy(alpha = if (isCounterBroken) ledBlink else 1.0f)
            } else {
                Color(0xFF4A1517)
            }

            // LED Outer Bezel
            drawCircle(
                color = Color(0xFF2C2E33),
                radius = ledRadius + 2.dp.toPx(),
                center = Offset(ledX, ledY)
            )
            drawCircle(
                color = ledColor,
                radius = ledRadius,
                center = Offset(ledX, ledY)
            )

            if (isLedActive) {
                drawCircle(
                    color = RedDangerGlow.copy(alpha = 0.5f),
                    radius = ledRadius * 1.8f,
                    center = Offset(ledX, ledY)
                )
            }

            // Glass Reflection Line Accent across Dial
            val glassPath = Path().apply {
                moveTo(20.dp.toPx(), 20.dp.toPx())
                lineTo(width * 0.7f, 20.dp.toPx())
                lineTo(20.dp.toPx(), height * 0.7f)
                close()
            }
            drawPath(
                path = glassPath,
                color = Color.White.copy(alpha = 0.07f)
            )

            // 6. Pivoting Indicator Needle
            val finalAngle = if (isCounterBroken) animatedAngle + needleJitter else animatedAngle
            rotate(degrees = finalAngle, pivot = Offset(centerX, centerY)) {
                // Needle Body Path
                val needleLength = radius * 0.92f
                val needlePath = Path().apply {
                    moveTo(centerX - 3.5.dp.toPx(), centerY)
                    lineTo(centerX, centerY - needleLength)
                    lineTo(centerX + 3.5.dp.toPx(), centerY)
                    close()
                }
                drawPath(needlePath, color = Color(0xFF181715))

                // Sharp Needle Pointer Tip
                drawLine(
                    color = RedDanger,
                    start = Offset(centerX, centerY - needleLength * 0.5f),
                    end = Offset(centerX, centerY - needleLength),
                    strokeWidth = 2.dp.toPx()
                )
            }

            // Pivot Center Hub Screw
            drawCircle(
                color = Color(0xFF383B40),
                radius = 14.dp.toPx(),
                center = Offset(centerX, centerY)
            )
            drawCircle(
                color = Color(0xFF1E2024),
                radius = 9.dp.toPx(),
                center = Offset(centerX, centerY)
            )
            drawCircle(
                color = Color(0xFF6C7078),
                radius = 4.dp.toPx(),
                center = Offset(centerX, centerY)
            )

            // Faint Visual Star Hint overlay if user enabled secret hint
            if (showSecretHint) {
                val hintX = width - 35.dp.toPx()
                val hintY = 35.dp.toPx()
                drawCircle(
                    color = AmberWarning.copy(alpha = 0.35f),
                    radius = 16.dp.toPx(),
                    center = Offset(hintX, hintY),
                    style = Stroke(width = 2.dp.toPx())
                )
                drawCircle(
                    color = AmberWarning.copy(alpha = 0.7f),
                    radius = 4.dp.toPx(),
                    center = Offset(hintX, hintY)
                )
            }
        }

        // SECRET TOUCH AREA - Positioned top-right of the meter dial face
        Box(
            modifier = Modifier
                .size(64.dp)
                .align(Alignment.TopEnd)
                .testTag("secret_radiation_button")
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = {
                            onSecretPress()
                            tryAwaitRelease()
                            onSecretRelease()
                        }
                    )
                }
        )
    }
}
