package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.RadioactiveGreen
import com.example.ui.theme.RedDanger
import com.example.ui.theme.SteelGray

/**
 * Tactical Control Panel Deck for Toggling Sound, Vibration, GPS Simulation Walk, and Spikes.
 */
@Composable
fun ControlDeck(
    isMuted: Boolean,
    isHapticsEnabled: Boolean,
    isSimulationMode: Boolean,
    showSecretHint: Boolean,
    onToggleMute: () -> Unit,
    onToggleHaptics: () -> Unit,
    onToggleSimulation: (Boolean) -> Unit,
    onSimulateWalkStep: (bearing: Float) -> Unit,
    onTriggerSpike: () -> Unit,
    onToggleSecretHint: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(16.dp))
            .border(2.dp, Color(0xFF2B3A33), RoundedCornerShape(16.dp))
            .testTag("control_deck"),
        shape = RoundedCornerShape(16.dp),
        color = DarkSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Text(
                text = "ПАНЕЛЬ УПРАВЛЕНИЯ И НАСТРОЕК",
                color = RadioactiveGreen,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Audio & Haptic Toggles Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Audio Toggle
                OutlinedButton(
                    onClick = onToggleMute,
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (!isMuted) Color(0xFF0D2D1B) else DarkSurfaceVariant,
                        contentColor = if (!isMuted) RadioactiveGreen else SteelGray
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (!isMuted) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (!isMuted) "ЗВУК ВКЛ" else "ЗВУК ВЫКЛ",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Vibration Toggle
                OutlinedButton(
                    onClick = onToggleHaptics,
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (isHapticsEnabled) Color(0xFF0D2D1B) else DarkSurfaceVariant,
                        contentColor = if (isHapticsEnabled) RadioactiveGreen else SteelGray
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Vibration,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isHapticsEnabled) "ВИБРО ВКЛ" else "ВИБРО ВЫКЛ",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Simulation Walk Toggle Switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.DirectionsWalk,
                        contentDescription = null,
                        tint = AmberWarning,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = "ИМИТАЦИЯ ПРОГУЛКИ",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "Тестирование зон без перемещения",
                            color = SteelGray,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Switch(
                    checked = isSimulationMode,
                    onCheckedChange = onToggleSimulation,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = RadioactiveGreen,
                        checkedTrackColor = Color(0xFF0D3D22)
                    )
                )
            }

            // Directional Walk Controller (Visible when Simulation Mode is active)
            if (isSimulationMode) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF131A17),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFF26332C), RoundedCornerShape(10.dp))
                        .padding(8.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "УПРАВЛЕНИЕ ШАГАМИ (СЕКТОРЫ)",
                            color = AmberWarning,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onSimulateWalkStep(0f) }, // North
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E2B25)),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text("СЕВЕР ⬆️", fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                            }
                            Button(
                                onClick = { onSimulateWalkStep(180f) }, // South
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E2B25)),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text("ЮГ ⬇️", fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                            }
                            Button(
                                onClick = { onSimulateWalkStep(90f) }, // East
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E2B25)),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text("ВОСТОК ➡️", fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                            }
                            Button(
                                onClick = { onSimulateWalkStep(270f) }, // West
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E2B25)),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text("ЗАПАД ⬅️", fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Action Buttons (Instant Test Spike & Secret Hint Toggle)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Instant Overload Spike Button
                Button(
                    onClick = onTriggerSpike,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF3B0B0E),
                        contentColor = RedDanger
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.FlashOn,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "ВСПЫШКА АВАРИИ",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Secret Hint Toggle
                IconButton(
                    onClick = onToggleSecretHint,
                    modifier = Modifier
                        .background(
                            if (showSecretHint) Color(0xFF2E2405) else DarkSurfaceVariant,
                            RoundedCornerShape(10.dp)
                        )
                        .border(
                            1.dp,
                            if (showSecretHint) AmberWarning else Color.Transparent,
                            RoundedCornerShape(10.dp)
                        )
                ) {
                    Icon(
                        imageVector = Icons.Default.HelpOutline,
                        contentDescription = "Подсказка к секрету",
                        tint = if (showSecretHint) AmberWarning else SteelGray
                    )
                }
            }
        }
    }
}
