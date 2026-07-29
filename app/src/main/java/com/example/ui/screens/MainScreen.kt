package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.AnalogMeterView
import com.example.ui.components.ControlDeck
import com.example.ui.components.DigitalLcdPanel
import com.example.ui.components.EmergencyLeakOverlay
import com.example.ui.components.PowerButtonView
import com.example.ui.components.RadiationRadarView
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.RadioactiveGreen
import com.example.ui.theme.SteelGray
import com.example.viewmodel.GeigerViewModel

@Composable
fun MainScreen(
    viewModel: GeigerViewModel = viewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        hasLocationPermission = granted
        if (granted) {
            viewModel.startGpsUpdates()
        }
    }

    LaunchedEffect(Unit) {
        if (!hasLocationPermission) {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        } else {
            viewModel.startGpsUpdates()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.stopGpsUpdates()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = DarkBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(DarkBackground)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding(),
                        bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                    )
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header Title Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "СЧЁТЧИК РАДИАЦИИ ДП-5В",
                            color = RadioactiveGreen,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "ДЕТЕКТОР ИЗЛУЧЕНИЯ НА МЕСТНОСТИ",
                            color = SteelGray,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFF132B1D)
                    ) {
                        Text(
                            text = "v2.5 PRO",
                            color = RadioactiveGreen,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                // Location Permission Banner (if not granted)
                if (!hasLocationPermission) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF2E2405),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = AmberWarning,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Для сканирования зон улицы включите доступ к GPS",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                            Button(
                                onClick = {
                                    permissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = AmberWarning),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("ВКЛ", color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // 1. Vintage Arched Analog Meter Gauge View (with Secret Button on top-right)
                AnalogMeterView(
                    usvh = uiState.usvh,
                    isPoweredOn = uiState.isPoweredOn,
                    isCounterBroken = uiState.isCounterBroken,
                    showSecretHint = uiState.showSecretHint,
                    onSecretPress = { viewModel.onSecretButtonPressed() },
                    onSecretRelease = { viewModel.onSecretButtonReleased() }
                )

                // 2. Large Vintage 3D Metallic Power Push Button (Centerpiece from Video!)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    PowerButtonView(
                        isPoweredOn = uiState.isPoweredOn,
                        onTogglePower = { viewModel.togglePower() }
                    )
                }

                // 3. Digital LCD Counter Display Panel (with secondary Secret Button)
                DigitalLcdPanel(
                    usvh = uiState.usvh,
                    cpm = uiState.cpm,
                    accumulatedDose = uiState.accumulatedDoseUsv,
                    dangerLevel = uiState.dangerLevel,
                    isPoweredOn = uiState.isPoweredOn,
                    isSecretButtonHeld = uiState.isSecretButtonHeld,
                    secretProgress = uiState.secretOverloadProgress,
                    showSecretHint = uiState.showSecretHint,
                    onSecretPress = { viewModel.onSecretButtonPressed() },
                    onSecretRelease = { viewModel.onSecretButtonReleased() }
                )

                // 3. Tactical GPS Radiation Radar
                RadiationRadarView(
                    locationData = uiState.locationData,
                    usvh = uiState.usvh
                )

                // 4. Settings & Simulation Control Deck
                ControlDeck(
                    isMuted = uiState.isMuted,
                    isHapticsEnabled = uiState.isHapticsEnabled,
                    isSimulationMode = uiState.locationData.isSimulationMode,
                    showSecretHint = uiState.showSecretHint,
                    onToggleMute = { viewModel.toggleMute() },
                    onToggleHaptics = { viewModel.toggleHaptics() },
                    onToggleSimulation = { enabled -> viewModel.toggleSimulationMode(enabled) },
                    onSimulateWalkStep = { bearing -> viewModel.setSimulatedWalking(true, bearing) },
                    onTriggerSpike = { viewModel.triggerCounterBreak() },
                    onToggleSecretHint = { viewModel.toggleSecretHint() }
                )
            }

            // 5. Fullscreen Emergency Leak Overlay Alert (Triggered when counter breaks!)
            AnimatedVisibility(
                visible = uiState.isCounterBroken,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                EmergencyLeakOverlay(
                    onResetCounter = { viewModel.resetCounter() }
                )
            }
        }
    }
}
