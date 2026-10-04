package com.example.drivingcompanion

import android.Manifest
import android.content.Intent
import android.content.ActivityNotFoundException
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Build
import android.os.SystemClock
import android.os.Handler
import android.os.Looper
import android.net.Uri
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf

class MainActivity : ComponentActivity() {
    private val spectrumGateway by lazy { AndroidOutputMixSpectrumGateway(this) }
    private val audioPermissionGranted = mutableStateOf(false)
    private val spectrumLifecycle by lazy {
        ForegroundSpectrumCapture(!BuildConfig.DEMO_MODE, spectrumGateway::start, spectrumGateway::stop)
    }
    private val runtime get() = (application as DrivingCompanionApplication).runtime
    private val uiClock = mutableLongStateOf(SystemClock.elapsedRealtime())
    private val uiHandler = Handler(Looper.getMainLooper())
    private val uiClockTick = object : Runnable {
        override fun run() {
            uiClock.longValue = SystemClock.elapsedRealtime()
            uiHandler.postDelayed(this, 500)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val spectrum = spectrumGateway.bands.collectAsState().value
            val spectrumDiagnostics = spectrumGateway.diagnostics.collectAsState().value
            val obdConnection = runtime.obdController.state.collectAsState().value
            val obdTelemetry = runtime.obdController.telemetry.collectAsState().value
            val obdDiagnostics = runtime.obdController.diagnostics.collectAsState().value
            val session = runtime.sessionStore.state.collectAsState().value
            // Read after taking the telemetry snapshot: a fresh emission may be newer than the last UI tick.
            val now = TelemetryRenderTime.current(uiClock.longValue, SystemClock.elapsedRealtime())
            val performance = if (BuildConfig.DEMO_MODE) PerformanceState.preview() else
                PerformanceState.fromTelemetry(obdTelemetry, now, 5_000)
            val home = if (BuildConfig.DEMO_MODE) HomeState.preview() else HomeState.fromTelemetry(
                snapshot = obdTelemetry,
                nowElapsedRealtimeMs = now,
                maximumAgeMs = 5_000L, // provisional until OPEN-008 approves the age policy
                intent = Capability.Unavailable,
                spectrum = spectrum,
                media = MediaState(null, null)
            )
            DrivingCompanionApp(
                state = home,
                performance = performance,
                spectrumDiagnostics = spectrumDiagnostics,
                session = session,
                demoMode = BuildConfig.DEMO_MODE,
                onStartSession = runtime::startSession,
                onStopSession = ::stopSession,
                audioPermissionGranted = audioPermissionGranted.value,
                onAudioPermissionChanged = ::refreshAudioPermission,
                obdConnection = obdConnection,
                obdDiagnostics = obdDiagnostics,
                onScanDiagnostics = runtime.obdController::scanDiagnostics,
                onRefreshPairedDevices = runtime.obdController::refreshPairedDevices,
                onConnectObd = ::connectObd,
                onConnectSimulator = ::connectSimulator,
                onDisconnectObd = ::disconnectObd,
                onOpenSpotify = ::openSpotify,
                onOpenNavigation = ::openNavigation,
                onToggleOrientation = ::toggleOrientation
            )
        }
    }

    override fun onStart() {
        super.onStart()
        uiHandler.removeCallbacks(uiClockTick)
        uiClockTick.run()
        audioPermissionGranted.value = hasAudioPermission()
        spectrumLifecycle.onForeground(audioPermissionGranted.value)
    }

    override fun onResume() {
        super.onResume()
        refreshAudioPermission()
    }

    override fun onStop() {
        uiHandler.removeCallbacks(uiClockTick)
        // Simulator has no foreground service and must not survive a backgrounded Activity.
        if (!isChangingConfigurations) runtime.obdController.disconnectSimulatorIfActive()
        // Spectrum capture belongs to this visible screen. The Bluetooth OBD service owns its own lifecycle.
        spectrumLifecycle.onBackground()
        super.onStop()
    }

    override fun onDestroy() {
        spectrumLifecycle.onBackground()
        super.onDestroy()
    }

    private fun hasAudioPermission() =
        checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED

    private fun refreshAudioPermission() {
        audioPermissionGranted.value = hasAudioPermission()
        spectrumLifecycle.onPermissionChanged(audioPermissionGranted.value)
    }

    private fun toggleOrientation() {
        requestedOrientation = if (resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE)
            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT else ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
    }

    private fun openSpotify() {
        val intent = packageManager.getLaunchIntentForPackage("com.spotify.music")
        if (intent == null) Toast.makeText(this, "Spotify não está disponível", Toast.LENGTH_SHORT).show()
        else startActivity(intent)
    }

    private fun openNavigation(provider: String, destination: String): String {
        val query = destination.trim().take(300)
        if (query.isEmpty()) return "Informe um destino"
        val target = if (provider == "Waze") "com.waze" else "com.google.android.apps.maps"
        val uri = if (provider == "Waze") Uri.parse("https://waze.com/ul?q=${Uri.encode(query)}&navigate=yes")
            else Uri.parse("geo:0,0?q=${Uri.encode(query)}")
        return try {
            startActivity(Intent(Intent.ACTION_VIEW, uri).setPackage(target))
            "Destino enviado ao $provider; a rota será definida nele"
        } catch (_: ActivityNotFoundException) {
            "$provider não está disponível; instale o aplicativo ou escolha outro provedor"
        } catch (_: SecurityException) {
            "O Android não permitiu abrir $provider"
        }
    }

    private fun stopSession() {
        runtime.stopSession()
        stopService(Intent(this, ObdForegroundService::class.java))
    }

    private fun disconnectObd() {
        runtime.obdController.disconnect()
        stopService(Intent(this, ObdForegroundService::class.java))
    }

    private fun connectObd(candidateId: String) {
        if (BuildConfig.DEMO_MODE) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED
        ) {
            runtime.obdController.refreshPairedDevices()
            return
        }
        try {
            startForegroundService(ObdForegroundService.connectIntent(this, candidateId))
        } catch (_: RuntimeException) {
            runtime.obdController.reportStartFailure("Não foi possível iniciar o serviço OBD")
        }
    }

    private fun connectSimulator() {
        if (!BuildConfig.DEBUG || BuildConfig.DEMO_MODE) return
        stopService(Intent(this, ObdForegroundService::class.java))
        runtime.startSession()
        runtime.obdController.connectSimulator(LocalObdSimulatorGateway::connect)
    }
}
