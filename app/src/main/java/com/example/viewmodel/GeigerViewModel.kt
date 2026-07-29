package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.GeigerAudioEngine
import com.example.haptics.GeigerHapticsEngine
import com.example.location.LocationData
import com.example.location.RadiationLocationManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class DangerLevel {
    NORMAL,
    ELEVATED,
    HIGH_DANGER,
    CRITICAL_OVERLOAD
}

data class GeigerUiState(
    val isPoweredOn: Boolean = true,
    val usvh: Float = 0.14f,
    val cpm: Float = 17f,
    val accumulatedDoseUsv: Float = 0.002f,
    val dangerLevel: DangerLevel = DangerLevel.NORMAL,
    val isCounterBroken: Boolean = false,
    val isSecretButtonHeld: Boolean = false,
    val secretOverloadProgress: Float = 0f,
    val isMuted: Boolean = false,
    val isHapticsEnabled: Boolean = true,
    val showSecretHint: Boolean = true,
    val locationData: LocationData = LocationData()
)

class GeigerViewModel(application: Application) : AndroidViewModel(application) {
    private val locationManager = RadiationLocationManager(application)
    private val audioEngine = GeigerAudioEngine()
    private val hapticsEngine = GeigerHapticsEngine(application)

    private val _uiState = MutableStateFlow(GeigerUiState())
    val uiState: StateFlow<GeigerUiState> = _uiState.asStateFlow()

    private var loopJob: Job? = null
    private var secretRampJob: Job? = null
    private var simulatedWalkJob: Job? = null

    private var secretExtraUsvh = 0f
    private var isSimulatingWalking = false
    private var simBearing = 0f

    init {
        // Collect location updates
        viewModelScope.launch {
            locationManager.locationData.collect { locData ->
                _uiState.value = _uiState.value.copy(locationData = locData)
            }
        }

        startMonitoringLoop()
        audioEngine.startTicking { _uiState.value.cpm }
    }

    private fun startMonitoringLoop() {
        loopJob?.cancel()
        loopJob = viewModelScope.launch {
            var lastTime = System.currentTimeMillis()

            while (true) {
                delay(100L) // 10Hz update rate
                val now = System.currentTimeMillis()
                val dtSec = (now - lastTime) / 1000.0f
                lastTime = now

                val currentState = _uiState.value

                if (!currentState.isPoweredOn) {
                    _uiState.value = currentState.copy(
                        usvh = 0f,
                        cpm = 0f,
                        dangerLevel = DangerLevel.NORMAL
                    )
                    continue
                }

                if (currentState.isCounterBroken) {
                    // Counter is broken / overload leak alert state
                    _uiState.value = currentState.copy(
                        usvh = 999.99f + Random.nextFloat() * 50f,
                        cpm = 99999f,
                        dangerLevel = DangerLevel.CRITICAL_OVERLOAD
                    )
                    continue
                }

                // Base geographic radiation level from GPS or simulation coordinates
                val loc = currentState.locationData
                val baseUsvh = locationManager.calculateGeographicRadiationUsvh(loc.latitude, loc.longitude)

                // Add small micro-fluctuations for realistic geiger meter needle twitch
                val jitter = (Random.nextFloat() - 0.5f) * 0.03f * baseUsvh
                val targetUsvh = (baseUsvh + secretExtraUsvh + jitter).coerceAtLeast(0.08f)

                // Smooth exponential filter for realistic meter response delay
                val currentUsvh = currentState.usvh + (targetUsvh - currentState.usvh) * 0.25f

                // Convert µSv/h to Counts Per Minute (CPM) (~120 CPM per 1 µSv/h)
                val currentCpm = (currentUsvh * 120.0f + (Random.nextFloat() - 0.5f) * 4f).coerceAtLeast(10f)

                // Update accumulated dose (µSv = µSv/h * hours)
                val newDose = currentState.accumulatedDoseUsv + (currentUsvh * (dtSec / 3600.0f))

                // Determine danger level
                val danger = when {
                    currentUsvh >= 25.0f || secretExtraUsvh > 10.0f -> DangerLevel.CRITICAL_OVERLOAD
                    currentUsvh >= 4.0f -> DangerLevel.HIGH_DANGER
                    currentUsvh >= 0.5f -> DangerLevel.ELEVATED
                    else -> DangerLevel.NORMAL
                }

                // Trigger sirens or vibration patterns if in danger mode
                if (danger == DangerLevel.CRITICAL_OVERLOAD && !currentState.isCounterBroken) {
                    if (secretExtraUsvh > 200f) {
                        triggerCounterBreak()
                    } else {
                        hapticsEngine.triggerWarningVibration()
                    }
                }

                _uiState.value = currentState.copy(
                    usvh = currentUsvh,
                    cpm = currentCpm,
                    accumulatedDoseUsv = newDose,
                    dangerLevel = danger
                )
            }
        }
    }

    /**
     * Secret Easter Egg Button handler: Pressed / Held by user.
     * Smoothly raises radiation level until counter breaks and shows leak danger alert!
     */
    fun onSecretButtonPressed() {
        if (_uiState.value.isCounterBroken) return

        _uiState.value = _uiState.value.copy(isSecretButtonHeld = true)

        secretRampJob?.cancel()
        secretRampJob = viewModelScope.launch {
            var progress = _uiState.value.secretOverloadProgress

            while (progress < 1.0f && _uiState.value.isSecretButtonHeld) {
                delay(60L)
                progress += 0.035f
                val nextProgress = progress.coerceAtMost(1.0f)

                // Smooth exponential surge of radiation value
                secretExtraUsvh = (Math.pow(10.0, nextProgress * 2.8) - 1.0).toFloat() * 1.5f

                hapticsEngine.triggerClickVibration()

                _uiState.value = _uiState.value.copy(
                    secretOverloadProgress = nextProgress
                )

                if (nextProgress >= 1.0f || secretExtraUsvh > 450f) {
                    triggerCounterBreak()
                    break
                }
            }
        }
    }

    fun onSecretButtonReleased() {
        _uiState.value = _uiState.value.copy(isSecretButtonHeld = false)

        if (!_uiState.value.isCounterBroken) {
            // Gradually cool down extra radiation if not broken
            secretRampJob?.cancel()
            secretRampJob = viewModelScope.launch {
                var progress = _uiState.value.secretOverloadProgress
                while (progress > 0.0f && !_uiState.value.isSecretButtonHeld) {
                    delay(50L)
                    progress -= 0.05f
                    val currentProg = progress.coerceAtLeast(0.0f)
                    secretExtraUsvh = (Math.pow(10.0, currentProg * 2.8) - 1.0).toFloat() * 1.5f
                    _uiState.value = _uiState.value.copy(secretOverloadProgress = currentProg)
                }
                secretExtraUsvh = 0f
                _uiState.value = _uiState.value.copy(secretOverloadProgress = 0f)
            }
        }
    }

    /**
     * Triggers the "Counter Broken / Radiation Leak" emergency mode!
     * Sounds siren, starts emergency vibration, displays critical alert overlay.
     */
    fun triggerCounterBreak() {
        if (_uiState.value.isCounterBroken) return

        secretExtraUsvh = 999.99f
        _uiState.value = _uiState.value.copy(
            isCounterBroken = true,
            dangerLevel = DangerLevel.CRITICAL_OVERLOAD,
            usvh = 999.99f,
            cpm = 99999f
        )

        audioEngine.playBeepTone(freqHz = 1200.0, durationMs = 300)
        audioEngine.startSirenAlarm()
        hapticsEngine.startSirenVibration()
    }

    /**
     * Emergency Purge / Reset button to repair the counter.
     */
    fun resetCounter() {
        secretRampJob?.cancel()
        secretExtraUsvh = 0f
        audioEngine.stopSirenAlarm()
        hapticsEngine.stopSirenVibration()

        _uiState.value = _uiState.value.copy(
            isCounterBroken = false,
            isSecretButtonHeld = false,
            secretOverloadProgress = 0f,
            usvh = 0.14f,
            cpm = 17f,
            dangerLevel = DangerLevel.NORMAL
        )

        audioEngine.playBeepTone(freqHz = 600.0, durationMs = 150)
        hapticsEngine.triggerWarningVibration()
    }

    fun togglePower() {
        val newPowerState = !_uiState.value.isPoweredOn
        _uiState.value = _uiState.value.copy(isPoweredOn = newPowerState)
        audioEngine.playBeepTone(freqHz = if (newPowerState) 800.0 else 400.0, durationMs = 100)
        hapticsEngine.triggerClickVibration()

        if (!newPowerState && _uiState.value.isCounterBroken) {
            resetCounter()
        }
    }

    fun startGpsUpdates() {
        locationManager.startLocationUpdates()
    }

    fun stopGpsUpdates() {
        locationManager.stopLocationUpdates()
    }

    fun toggleSimulationMode(enabled: Boolean) {
        locationManager.toggleSimulationMode(enabled)
    }

    fun setSimulatedWalking(walking: Boolean, bearingDegrees: Float = 0f) {
        isSimulatingWalking = walking
        simBearing = bearingDegrees

        simulatedWalkJob?.cancel()
        if (walking) {
            simulatedWalkJob = viewModelScope.launch {
                while (isSimulatingWalking) {
                    locationManager.simulateStep(simBearing, speedMps = 1.4f) // 1.4 m/s walking speed
                    delay(300L)
                }
            }
        }
    }

    fun toggleMute() {
        val newMute = !_uiState.value.isMuted
        _uiState.value = _uiState.value.copy(isMuted = newMute)
        audioEngine.setMuted(newMute)
    }

    fun toggleHaptics() {
        val newHaptics = !_uiState.value.isHapticsEnabled
        _uiState.value = _uiState.value.copy(isHapticsEnabled = newHaptics)
        hapticsEngine.setHapticsEnabled(newHaptics)
    }

    fun toggleSecretHint() {
        _uiState.value = _uiState.value.copy(showSecretHint = !_uiState.value.showSecretHint)
    }

    override fun onCleared() {
        super.onCleared()
        loopJob?.cancel()
        secretRampJob?.cancel()
        simulatedWalkJob?.cancel()
        locationManager.stopLocationUpdates()
        audioEngine.release()
        hapticsEngine.stopSirenVibration()
    }
}
