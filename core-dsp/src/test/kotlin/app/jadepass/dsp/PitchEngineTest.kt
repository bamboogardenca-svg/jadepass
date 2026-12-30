package app.jadepass.dsp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

class PitchEngineTest {

    private fun sineWave(freqHz: Double, sampleRate: Int = 16000, size: Int = 1024, amp: Double = 0.6): DoubleArray =
        DoubleArray(size) { i -> amp * sin(2.0 * PI * freqHz * i / sampleRate) }

    @Test
    fun detectPitchMpmTracksPureSineAccurately() {
        for (target in listOf(110.0, 165.0, 220.0, 330.0, 440.0)) {
            val hit = PitchEngine.detectPitchMpm(sineWave(target))
            assertNotNull("Expected pitch for $target Hz", hit)
            val errPct = abs(hit!!.first - target) / target * 100.0
            assertTrue("Expected < 1.5% error for $target Hz, got $errPct%", errPct < 1.5)
            assertTrue("Expected high clarity for pure sine", hit.second > 0.9)
        }
    }

    @Test
    fun detectPitchMpmReturnsNullOnSilence() {
        assertNull(PitchEngine.detectPitchMpm(DoubleArray(1024)))
    }

    @Test
    fun octaveHysteresisSuppressesSingleFrameSpike() {
        val raw = listOf(150.0, 152.0, 304.0, 151.0, 150.0)
        val smoothed = PitchEngine.applyOctaveHysteresis(raw)
        assertEquals(152.0, smoothed[2]!!, 0.5)
    }

    @Test
    fun vocalCalibrationMapsLogSemitonesToChao1To5() {
        val cal = VocalCalibration(lowHz = 100.0, highHz = 400.0)
        assertEquals(1.0, cal.toChaoLevel(100.0), 0.01)
        assertEquals(3.0, cal.toChaoLevel(200.0), 0.01) // exact geometric midpoint (1 octave up)
        assertEquals(5.0, cal.toChaoLevel(400.0), 0.01)
    }

    @Test
    fun evaluateOpenContourDistinguishesRisingFromFalling() {
        val cal = VocalCalibration(lowHz = 100.0, highHz = 300.0)
        val risingHz = listOf(130.0, 150.0, 175.0, 200.0, 235.0, 270.0, 295.0)
        val targetRising = listOf(2.0, 3.0, 4.0, 5.0)
        val targetFalling = listOf(5.0, 4.0, 2.0, 1.0)

        val pass = PitchEngine.evaluateOpenContour(risingHz, targetRising, cal)
        val retry = PitchEngine.evaluateOpenContour(risingHz, targetFalling, cal)

        assertEquals(ToneGrade.PASS, pass.grade)
        assertEquals(ToneGrade.RETRY, retry.grade)
    }

    @Test
    fun evaluateCheckedToneGradesDurationEnergyAndHeightNotSlope() {
        val cal = VocalCalibration(lowHz = 100.0, highHz = 300.0)
        val good = PitchEngine.evaluateCheckedTone(
            voicedDurationMs = 120.0,
            meanFreqHz = 200.0, // Chao ~3.5 (mid checked -t like baat3)
            trailingDropRatio = 0.72,
            targetChaoHeight = 3.5,
            calibration = cal
        )
        val tooLong = PitchEngine.evaluateCheckedTone(
            voicedDurationMs = 420.0,
            meanFreqHz = 200.0,
            trailingDropRatio = 0.25,
            targetChaoHeight = 3.5,
            calibration = cal
        )
        val tooShort = PitchEngine.evaluateCheckedTone(
            voicedDurationMs = 20.0,
            meanFreqHz = 200.0,
            trailingDropRatio = 0.80,
            targetChaoHeight = 3.5,
            calibration = cal
        )
        assertEquals(ToneGrade.PASS, good.grade)
        assertEquals(ToneGrade.RETRY, tooLong.grade)
        assertEquals(ToneGrade.RETRY, tooShort.grade)
    }
}
