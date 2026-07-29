package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CompassCalibration
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.location.LocationData
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.RadioactiveGreen
import com.example.ui.theme.RedDanger
import com.example.ui.theme.SteelGray
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

/**
 * Radar scanner displaying real-time geographic radiation hotspots and GPS telemetry.
 */
@Composable
fun RadiationRadarView(
    locationData: LocationData,
    usvh: Float,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "radar_sweep")
    val sweepAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sweep_angle"
    )

    // Generate procedural anomaly blips based on lat/lon
    val blips = remember(locationData.latitude, locationData.longitude) {
        val lat = locationData.latitude
        val lon = locationData.longitude
        listOf(
            Offset(
                (sin(lat * 800) * 0.55f).toFloat(),
                (cos(lon * 800) * 0.55f).toFloat()
            ),
            Offset(
                (cos(lat * 1500) * 0.75f).toFloat(),
                (sin(lon * 1500) * 0.40f).toFloat()
            ),
            Offset(
                (sin(lat * 2400 + 1.0) * 0.35f).toFloat(),
                (cos(lon * 2400 + 1.0) * 0.70f).toFloat()
            )
        )
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(16.dp))
            .border(2.dp, Color(0xFF2B3A33), RoundedCornerShape(16.dp))
            .testTag("radiation_radar_view"),
        shape = RoundedCornerShape(16.dp),
        color = DarkSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Radar Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CompassCalibration,
                        contentDescription = null,
                        tint = RadioactiveGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "GPS РАДИАЦИОННЫЙ СКАНЕР",
                        color = RadioactiveGreen,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = if (locationData.isGpsActive) Color(0xFF0F361E) else Color(0xFF332900)
                ) {
                    Text(
                        text = if (locationData.isGpsActive) "GPS: АКТИВЕН" else if (locationData.isSimulationMode) "GPS: ТЕСТ МЕСТНОСТИ" else "GPS: ПОИСК...",
                        color = if (locationData.isGpsActive) RadioactiveGreen else AmberWarning,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Radar Display & Telemetry Side-by-Side
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Radar Scope Canvas
                Box(
                    modifier = Modifier
                        .size(130.dp)
                        .clip(RoundedCornerShape(65.dp))
                        .background(Color(0xFF07120B))
                        .border(2.dp, RadioactiveGreen.copy(alpha = 0.4f), RoundedCornerShape(65.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val centerX = size.width / 2f
                        val centerY = size.height / 2f
                        val maxRadius = size.width / 2f - 4.dp.toPx()

                        // Concentric grid circles
                        drawCircle(
                            color = RadioactiveGreen.copy(alpha = 0.25f),
                            radius = maxRadius,
                            style = Stroke(width = 1.dp.toPx())
                        )
                        drawCircle(
                            color = RadioactiveGreen.copy(alpha = 0.20f),
                            radius = maxRadius * 0.66f,
                            style = Stroke(width = 1.dp.toPx())
                        )
                        drawCircle(
                            color = RadioactiveGreen.copy(alpha = 0.15f),
                            radius = maxRadius * 0.33f,
                            style = Stroke(width = 1.dp.toPx())
                        )

                        // Crosshairs
                        drawLine(
                            color = RadioactiveGreen.copy(alpha = 0.25f),
                            start = Offset(centerX, 0f),
                            end = Offset(centerX, size.height),
                            strokeWidth = 1.dp.toPx()
                        )
                        drawLine(
                            color = RadioactiveGreen.copy(alpha = 0.25f),
                            start = Offset(0f, centerY),
                            end = Offset(size.width, centerY),
                            strokeWidth = 1.dp.toPx()
                        )

                        // Radar Rotating Sweep Beam
                        drawArc(
                            brush = Brush.sweepGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    RadioactiveGreen.copy(alpha = 0.35f)
                                )
                            ),
                            startAngle = sweepAngle - 45f,
                            sweepAngle = 45f,
                            useCenter = true,
                            topLeft = Offset(centerX - maxRadius, centerY - maxRadius),
                            size = Size(maxRadius * 2, maxRadius * 2)
                        )

                        // Center User Position Blip
                        drawCircle(
                            color = RadioactiveGreen,
                            radius = 4.dp.toPx(),
                            center = Offset(centerX, centerY)
                        )

                        // Radiation Anomaly Blips
                        blips.forEach { blip ->
                            val blipX = centerX + blip.x * maxRadius * 0.85f
                            val blipY = centerY + blip.y * maxRadius * 0.85f

                            val blipColor = if (usvh > 2.0f) RedDanger else AmberWarning
                            drawCircle(
                                color = blipColor,
                                radius = 3.5.dp.toPx(),
                                center = Offset(blipX, blipY)
                            )
                            drawCircle(
                                color = blipColor.copy(alpha = 0.3f),
                                radius = 7.dp.toPx(),
                                center = Offset(blipX, blipY)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                // Location Telemetry Info
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = locationData.zoneName,
                        color = if (usvh >= 2.0f) RedDanger else AmberWarning,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = SteelGray,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${String.format(Locale.US, "%.4f", locationData.latitude)}, ${String.format(Locale.US, "%.4f", locationData.longitude)}",
                            color = SteelGray,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    val speedKmh = locationData.speedMps * 3.6f
                    Text(
                        text = "СКОРОСТЬ: ${String.format(Locale.US, "%.1f", speedKmh)} КМ/Ч",
                        color = SteelGray,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )

                    Text(
                        text = "ПРОЙДЕНО: ${locationData.totalDistanceMeters.toInt()} МЕТРОВ",
                        color = SteelGray,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}
