package com.example.drivingcompanion

import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.ln1p

data class SpectrumFrame(
    val bands: List<Float>,
    val peakMagnitude: Double,
    val dominantFrequencyHz: Double?,
    val samplingRateHz: Double
)

/** Converts Android Visualizer's signed 8-bit complex FFT to low-to-high log-frequency bands. */
object SpectrumAnalyzer {
    private const val noiseFloor = 4.0 // provisional; calibrate with output-mix captures on the reference phone
    private val maximumMagnitude = hypot(128.0, 128.0)

    fun bands(fft: ByteArray, samplingRateMilliHz: Int, count: Int = 24): List<Float> =
        analyze(fft, samplingRateMilliHz, count).bands

    fun analyze(fft: ByteArray, samplingRateMilliHz: Int, count: Int = 24): SpectrumFrame {
        require(fft.size >= 4 && fft.size % 2 == 0)
        require(samplingRateMilliHz > 0 && count > 0)
        val sampleRateHz = samplingRateMilliHz / 1000.0
        val upperHz = minOf(20_000.0, sampleRateHz / 2.0)
        if (upperHz <= 20.0) return SpectrumFrame(List(count) { 0f }, 0.0, null, sampleRateHz)
        val magnitudes = DoubleArray(count)
        val logRange = ln(upperHz / 20.0)
        var peakMagnitude = 0.0
        var peakFrequencyHz: Double? = null

        for (bin in 1 until fft.size / 2) {
            val frequencyHz = bin * sampleRateHz / fft.size
            if (frequencyHz < 20.0 || frequencyHz > upperHz) continue
            val index = (ln(frequencyHz / 20.0) / logRange * count).toInt().coerceIn(0, count - 1)
            val magnitude = hypot(fft[bin * 2].toDouble(), fft[bin * 2 + 1].toDouble())
            magnitudes[index] = maxOf(magnitudes[index], magnitude)
            if (magnitude > peakMagnitude) {
                peakMagnitude = magnitude
                peakFrequencyHz = frequencyHz
            }
        }

        // A fixed log scale preserves differences between quiet and loud frames; per-frame
        // normalization would turn tiny quantization noise into a full-height spectrum.
        val denominator = ln1p(maximumMagnitude - noiseFloor)
        val bars = magnitudes.map { magnitude ->
            (ln1p((magnitude - noiseFloor).coerceAtLeast(0.0)) / denominator).toFloat().coerceIn(0f, 1f)
        }
        return SpectrumFrame(bars, peakMagnitude, peakFrequencyHz.takeIf { peakMagnitude > noiseFloor }, sampleRateHz)
    }
}
