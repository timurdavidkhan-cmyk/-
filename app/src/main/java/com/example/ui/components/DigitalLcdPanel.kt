package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dangerous
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.LcdBackground
import com.example.ui.theme.RadioactiveGreen
import com.example.ui.theme.RedDanger
import com.example.ui.theme.SteelGray
import com.example.viewmodel.DangerLevel
import java.util.Locale

/**
 * Main Digital LCD Display panel featuring real-time radiation readout, status LED,
 * and the Secret Easter Egg Overload Button positioned to the right of the counter.
 */
@Composable
fun DigitalLcdPanel(
    usvh: Float,
    cpm: Float,
    accumulatedDose: Float,
    dangerLevel: DangerLevel,
    isPoweredOn: Boolean,
    isSecretButtonHeld: Boolean,
    secretProgress: Float,
    showSecretHint: Boolean,
    onSecretPress: () -> Unit,
    onSecretRelease: () -> Unit,
    modifier: Modifier = Modifier
) {
    var displayInCpm by remember { mutableStateOf(false) }

    val lcdTextColor by animateColorAsState(
        targetValue = if (!isPoweredOn) SteelGray.copy(alpha = 0.4f) else when (dangerLevel) {
            DangerLevel.NORMAL -> RadioactiveGreen
            DangerLevel.ELEVATED -> AmberWarning
            DangerLevel.HIGH_DANGER -> RedDanger
            DangerLevel.CRITICAL_OVERLOAD -> RedDanger
        },
        animationSpec = tween(300),
        label = "lcd_text_color"
    )

    val lcdBorderColor by animateColorAsState(
        targetValue = if (!isPoweredOn) Color(0xFF1E2621) else when (dangerLevel) {
            DangerLevel.NORMAL -> Color(0xFF1B4D2E)
            DangerLevel.ELEVATED -> Color(0xFF805B00)
            DangerLevel.HIGH_DANGER -> Color(0xFF990000)
            DangerLevel.CRITICAL_OVERLOAD -> Color(0xFFFF0033)
        },
        label = "lcd_border_color"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(10.dp, RoundedCornerShape(16.dp))
            .border(3.dp, lcdBorderColor, RoundedCornerShape(16.dp))
            .testTag("digital_lcd_panel"),
        shape = RoundedCornerShape(16.dp),
        color = LcdBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Top LCD Status Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Status Indicator LED
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(lcdTextColor)
                            .shadow(4.dp, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (!isPoweredOn) "ВЫКЛЮЧЕН" else when (dangerLevel) {
                            DangerLevel.NORMAL -> "НОРМА"
                            DangerLevel.ELEVATED -> "ВНИМАНИЕ!"
                            DangerLevel.HIGH_DANGER -> "ОПАСНОСТЬ!"
                            DangerLevel.CRITICAL_OVERLOAD -> "ПРОТЕЧКА!"
                        },
                        color = lcdTextColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp
                    )
                }

                // Accumulated Dose badge
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xFF092916),
                    modifier = Modifier.border(1.dp, Color(0xFF144D29), RoundedCornerShape(6.dp))
                ) {
                    Text(
                        text = "ДОЗА: ${String.format(Locale.US, "%.3f", accumulatedDose)} µSv",
                        color = SteelGray,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Main Counter Readout Row (with SECRET BUTTON TO THE RIGHT)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Numeric Radiation Value
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .pointerInput(Unit) {
                            detectTapGestures {
                                displayInCpm = !displayInCpm
                            }
                        }
                ) {
                    val formattedValue = if (!isPoweredOn) {
                        "- - . - -"
                    } else if (displayInCpm) {
                        String.format(Locale.US, "%d", cpm.toInt())
                    } else {
                        if (usvh >= 100f) {
                            String.format(Locale.US, "%.1f", usvh)
                        } else {
                            String.format(Locale.US, "%.2f", usvh)
                        }
                    }

                    Text(
                        text = formattedValue,
                        color = lcdTextColor,
                        fontSize = 44.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = (-1).sp
                    )

                    Text(
                        text = if (displayInCpm) "CPM (ОТСЧЁТ/МИН)" else "µSv/h (МКЗВ/ЧАС)",
                        color = SteelGray,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // SECRET OVERLOAD EASTER EGG BUTTON (Positioned right to the counter display!)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    if (isSecretButtonHeld) RedDanger else Color(0xFF1A2620),
                                    Color(0xFF0E1612)
                                )
                            )
                        )
                        .border(
                            width = 2.dp,
                            color = if (showSecretHint) RedDanger.copy(alpha = 0.7f) else Color(0xFF2E3D35),
                            shape = CircleShape
                        )
                        .testTag("secret_leak_button")
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onPress = {
                                    onSecretPress()
                                    tryAwaitRelease()
                                    onSecretRelease()
                                }
                            )
                        }
                ) {
                    // Overload Progress Ring
                    if (secretProgress > 0f) {
                        CircularProgressIndicator(
                            progress = { secretProgress },
                            modifier = Modifier.size(54.dp),
                            color = RedDanger,
                            strokeWidth = 3.dp,
                            trackColor = Color.Transparent
                        )
                    }

                    Icon(
                        imageVector = if (dangerLevel == DangerLevel.CRITICAL_OVERLOAD) {
                            Icons.Default.Dangerous
                        } else {
                            Icons.Default.Science
                        },
                        contentDescription = "Секретная кнопка утечки радиации",
                        tint = if (isSecretButtonHeld || secretProgress > 0f) RedDanger else SteelGray,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            if (showSecretHint) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = AmberWarning,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Секретная кнопка справа: Зажми для тест-утечки!",
                        color = AmberWarning,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}
