package com.example.drivingcompanion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SpectrumAnalyzerTest {
    @Test fun `silence remains silent`() {
        val frame = SpectrumAnalyzer.analyze(ByteArray(2048), 48_000_000)
        assertTrue(frame.bands.all { it == 0f })
        assertEquals(0.0, frame.peakMagnitude, .0001)
        assertEquals(null, frame.dominantFrequencyHz)
    }

    @Test fun `one kilohertz FFT energy peaks near one kilohertz`() {
        val fft = ByteArray(2048)
        val bin = 43 // 43 * 48000 / 2048 = 1007.8 Hz
        fft[bin * 2] = 100
        val frame = SpectrumAnalyzer.analyze(fft, 48_000_000)
        val bands = frame.bands
        val peakIndex = bands.indices.maxBy { bands[it] }
        assertTrue(peakIndex in 12..15)
        assertTrue(bands[peakIndex] in .8f..1f)
        assertEquals(1, bands.count { it > 0f })
        assertEquals(1007.8125, frame.dominantFrequencyHz!!, .01)
    }

    @Test fun `low quantization noise is not promoted to a visible peak`() {
        val fft = ByteArray(2048)
        fft[86] = 2
        val frame = SpectrumAnalyzer.analyze(fft, 48_000_000)
        assertTrue(frame.bands.all { it == 0f })
        assertEquals(null, frame.dominantFrequencyHz)
    }

    @Test fun `fixed scale preserves level difference between frames`() {
        val quiet = ByteArray(2048).also { it[86] = 20 }
        val loud = ByteArray(2048).also { it[86] = 100 }
        assertTrue(SpectrumAnalyzer.bands(quiet, 48_000_000).max() < SpectrumAnalyzer.bands(loud, 48_000_000).max())
    }
}
