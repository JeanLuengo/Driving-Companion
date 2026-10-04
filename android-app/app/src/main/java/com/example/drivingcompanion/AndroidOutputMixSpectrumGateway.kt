package com.example.drivingcompanion

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.audiofx.Visualizer
import android.os.SystemClock
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Aggregate only; never stores audio buffers or claims which app produced the output mix. */
data class SpectrumCaptureDiagnostics(
    val frames: Int = 0,
    val framesAboveNoiseFloor: Int = 0,
    val lastPeakFrequencyHz: Double? = null,
    val lastPeakMagnitude: Double = 0.0,
    val sampleRateHz: Double? = null,
    val lastFrameElapsedRealtimeMs: Long? = null,
    val capturing: Boolean = false
)

/** Experimental digital output-mix capture; availability must be checked on the target phone/player. */
class AndroidOutputMixSpectrumGateway(private val context: Context) {
    private val mutableBands = MutableStateFlow<Capability<List<Float>>>(Capability.Unavailable)
    val bands: StateFlow<Capability<List<Float>>> = mutableBands.asStateFlow()
    private val mutableDiagnostics = MutableStateFlow(SpectrumCaptureDiagnostics())
    val diagnostics: StateFlow<SpectrumCaptureDiagnostics> = mutableDiagnostics.asStateFlow()
    private val generation = AtomicInteger(0)
    private var visualizer: Visualizer? = null

    @Synchronized
    fun start() {
        val permissionGranted = context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        if (permissionGranted && visualizer != null && mutableDiagnostics.value.capturing) return
        stop()
        mutableDiagnostics.value = SpectrumCaptureDiagnostics()
        if (!permissionGranted) {
            mutableBands.value = Capability.Limited("Permissão de áudio necessária")
            return
        }

        val run = generation.incrementAndGet()
        mutableDiagnostics.value = SpectrumCaptureDiagnostics(capturing = true)
        var created: Visualizer? = null
        try {
            created = Visualizer(0)
            val range = Visualizer.getCaptureSizeRange()
            val size = 2048.coerceIn(range[0], range[1])
            check(created.setCaptureSize(size) == Visualizer.SUCCESS)
            // Default NORMALIZED mode amplifies quiet content. AS_PLAYED retains level differences.
            check(created.setScalingMode(Visualizer.SCALING_MODE_AS_PLAYED) == Visualizer.SUCCESS)
            val rate = minOf(20_000, Visualizer.getMaxCaptureRate())
            check(rate > 0)
            val listener = object : Visualizer.OnDataCaptureListener {
                override fun onWaveFormDataCapture(visualizer: Visualizer?, waveform: ByteArray?, samplingRate: Int) = Unit

                override fun onFftDataCapture(visualizer: Visualizer?, fft: ByteArray?, samplingRate: Int) {
                    if (run != generation.get() || fft == null) return
                    try {
                        val frame = SpectrumAnalyzer.analyze(fft, samplingRate)
                        synchronized(this@AndroidOutputMixSpectrumGateway) {
                            if (run != generation.get()) return
                            mutableBands.value = Capability.Available(frame.bands)
                            mutableDiagnostics.update { previous ->
                                if (run != generation.get()) previous else previous.copy(
                                    frames = previous.frames + 1,
                                    framesAboveNoiseFloor = previous.framesAboveNoiseFloor + if (frame.dominantFrequencyHz == null) 0 else 1,
                                    lastPeakFrequencyHz = frame.dominantFrequencyHz,
                                    lastPeakMagnitude = frame.peakMagnitude,
                                    sampleRateHz = frame.samplingRateHz,
                                    lastFrameElapsedRealtimeMs = SystemClock.elapsedRealtime()
                                )
                            }
                        }
                    } catch (_: IllegalArgumentException) {
                        synchronized(this@AndroidOutputMixSpectrumGateway) {
                            if (run == generation.get()) mutableBands.value = Capability.Limited("FFT inválida")
                        }
                    }
                }
            }
            check(created.setDataCaptureListener(listener, rate, false, true) == Visualizer.SUCCESS)
            mutableBands.value = Capability.Limited("Aguardando áudio digital")
            check(created.setEnabled(true) == Visualizer.SUCCESS)
            visualizer = created
        } catch (_: SecurityException) {
            generation.incrementAndGet()
            runCatching { created?.release() }
            mutableDiagnostics.update { it.copy(capturing = false) }
            mutableBands.value = Capability.Limited("Permissão de áudio necessária")
        } catch (_: RuntimeException) {
            generation.incrementAndGet()
            runCatching { created?.release() }
            mutableDiagnostics.update { it.copy(capturing = false) }
            mutableBands.value = Capability.Limited("Captura digital indisponível neste aparelho")
        }
    }

    @Synchronized
    fun stop() {
        generation.incrementAndGet()
        val previous = visualizer
        visualizer = null
        try {
            previous?.setEnabled(false)
        } catch (_: RuntimeException) {
            // A dead audio effect still needs to be released.
        } finally {
            runCatching { previous?.release() }
        }
        mutableDiagnostics.update { it.copy(capturing = false) }
        mutableBands.value = Capability.Unavailable
    }
}
