package app.jadepass.dsp

import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.min
import kotlin.math.sqrt

data class PitchFrame(
    val timeMs: Double,
    val frequencyHz: Double?,
    val clarity: Double,
    val rmsEnergy: Double
)

data class VocalCalibration(
    val lowHz: Double = 110.0,
    val highHz: Double = 260.0
) {
    init {
        require(lowHz > 40.0 && highHz > lowHz + 15.0) {
            "Calibration range must satisfy 40 < lowHz and highHz > lowHz + 15"
        }
    }

    /** Maps frequency in Hz to normalized log-semitone Chao scale [1.0, 5.0]. */
    fun toChaoLevel(frequencyHz: Double): Double {
        if (frequencyHz <= 0.0) return 1.0
        val lowSt = 12.0 * ln(lowHz / 55.0) / ln(2.0)
        val highSt = 12.0 * ln(highHz / 55.0) / ln(2.0)
        val curSt = 12.0 * ln(frequencyHz / 55.0) / ln(2.0)
        val ratio = ((curSt - lowSt) / (highSt - lowSt)).coerceIn(0.0, 1.0)
        return 1.0 + ratio * 4.0
    }
}

enum class ToneGrade { PASS, CLOSE, RETRY }

data class ContourEvalResult(
    val grade: ToneGrade,
    val dtwDistance: Double,
    val userChaoPoints: List<Double>,
    val feedback: String
)

data class CheckedToneResult(
    val grade: ToneGrade,
    val voicedDurationMs: Double,
    val meanChaoLevel: Double,
    val sharpCutoffDetected: Boolean,
    val feedback: String
)

/**
 * Pure-JVM McLeod Pitch Method (MPM) pitch tracker, octave-jump hysteresis,
 * log-semitone Chao 1–5 normalizer, DTW contour matcher, and Cantonese checked-tone evaluator.
 */
object PitchEngine {
    const val DEFAULT_SAMPLE_RATE = 16000
    const val MIN_PITCH_HZ = 65.0
    const val MAX_PITCH_HZ = 520.0
    const val CLARITY_THRESHOLD = 0.80

    fun rms(samples: DoubleArray): Double {
        if (samples.isEmpty()) return 0.0
        var sum = 0.0
        for (s in samples) sum += s * s
        return sqrt(sum / samples.size)
    }

    /**
     * Normalized Square Difference Function (NSDF) peak picking with parabolic interpolation.
     * Returns Pair(frequencyHz, clarity) or null when unvoiced / noisy.
     */
    fun detectPitchMpm(
        samples: DoubleArray,
        sampleRate: Int = DEFAULT_SAMPLE_RATE,
        clarityThreshold: Double = CLARITY_THRESHOLD
    ): Pair<Double, Double>? {
        val n = samples.size
        if (n < 64) return null
        val energy = rms(samples)
        if (energy < 0.01) return null

        val minLag = (sampleRate / MAX_PITCH_HZ).toInt().coerceAtLeast(2)
        val maxLag = (sampleRate / MIN_PITCH_HZ).toInt().coerceAtMost(n / 2)
        if (maxLag <= minLag) return null

        val nsdf = DoubleArray(maxLag + 1)
        for (tau in 1..maxLag) {
            var acf = 0.0
            var m = 0.0
            val limit = n - tau
            var i = 0
            while (i < limit) {
                val a = samples[i]
                val b = samples[i + tau]
                acf += a * b
                m += a * a + b * b
                i++
            }
            nsdf[tau] = if (m > 1e-12) (2.0 * acf) / m else 0.0
        }

        // Skip only the DC lobe starting at tau=1 (never skip the true peak near minLag!)
        var tau = 1
        while (tau < maxLag && nsdf[tau] > 0.0) tau++

        val keyMaxima = mutableListOf<Pair<Int, Double>>()
        var bestLag = -1
        var bestVal = Double.NEGATIVE_INFINITY
        var inPositive = false

        while (tau < maxLag) {
            val v = nsdf[tau]
            if (v > 0.0) {
                inPositive = true
                if (v > bestVal) {
                    bestVal = v
                    bestLag = tau
                }
            } else if (inPositive) {
                if (bestLag >= minLag) keyMaxima.add(bestLag to bestVal)
                inPositive = false
                bestVal = Double.NEGATIVE_INFINITY
            }
            tau++
        }
        if (inPositive && bestLag >= minLag) {
            keyMaxima.add(bestLag to bestVal)
        }
        if (keyMaxima.isEmpty()) return null

        val highestPeak = keyMaxima.maxOf { it.second }
        if (highestPeak < clarityThreshold) return null

        // Pick FIRST key maximum above 0.93 * highestPeak (prevents sub-harmonic octave errors)
        val chosen = keyMaxima.firstOrNull { it.second >= 0.93 * highestPeak } ?: return null
        val lag = chosen.first
        val refinedLag = parabolicInterpolate(nsdf, lag, minLag, maxLag)
        val freq = sampleRate.toDouble() / refinedLag
        if (freq < MIN_PITCH_HZ || freq > MAX_PITCH_HZ) return null
        return freq to chosen.second
    }

    private fun parabolicInterpolate(arr: DoubleArray, index: Int, minIdx: Int, maxIdx: Int): Double {
        if (index <= minIdx || index >= maxIdx) return index.toDouble()
        val y0 = arr[index - 1]
        val y1 = arr[index]
        val y2 = arr[index + 1]
        val denom = 2.0 * (y0 - 2.0 * y1 + y2)
        if (abs(denom) < 1e-12) return index.toDouble()
        val shift = (y0 - y2) / denom
        return (index + shift.coerceIn(-0.5, 0.5))
    }

    /**
     * Suppresses isolated single-frame octave jumps relative to neighboring voiced frames.
     */
    fun applyOctaveHysteresis(rawFrequencies: List<Double?>): List<Double?> {
        if (rawFrequencies.size < 3) return rawFrequencies
        val out = rawFrequencies.toMutableList()
        for (i in 1 until rawFrequencies.lastIndex) {
            val prev = out[i - 1] ?: continue
            val cur = rawFrequencies[i] ?: continue
            val next = rawFrequencies[i + 1] ?: continue
            val anchor = (prev + next) * 0.5
            if (cur > anchor * 1.75 && abs(cur * 0.5 - anchor) < anchor * 0.25) {
                out[i] = cur * 0.5
            } else if (cur < anchor * 0.57 && abs(cur * 2.0 - anchor) < anchor * 0.25) {
                out[i] = cur * 2.0
            }
        }
        return out
    }

    /** Resamples a voiced curve to [targetLength] points via linear interpolation. */
    fun resample(points: List<Double>, targetLength: Int): List<Double> {
        if (points.isEmpty() || targetLength <= 0) return emptyList()
        if (points.size == 1) return List(targetLength) { points[0] }
        if (targetLength == 1) return listOf(points[points.size / 2])
        return List(targetLength) { i ->
            val pos = (i.toDouble() / (targetLength - 1)) * (points.size - 1)
            val lo = pos.toInt()
            val hi = (lo + 1).coerceAtMost(points.lastIndex)
            val frac = pos - lo
            points[lo] * (1.0 - frac) + points[hi] * frac
        }
    }

    /** Standard Dynamic Time Warping distance normalized by path length. */
    fun dtwDistance(seqA: List<Double>, seqB: List<Double>): Double {
        if (seqA.isEmpty() || seqB.isEmpty()) return Double.POSITIVE_INFINITY
        val n = seqA.size
        val m = seqB.size
        val dp = Array(n + 1) { DoubleArray(m + 1) { Double.POSITIVE_INFINITY } }
        dp[0][0] = 0.0
        for (i in 1..n) {
            for (j in 1..m) {
                val cost = abs(seqA[i - 1] - seqB[j - 1])
                dp[i][j] = cost + min(dp[i - 1][j], min(dp[i][j - 1], dp[i - 1][j - 1]))
            }
        }
        return dp[n][m] / (n + m)
    }

    /**
     * Evaluates an open-syllable contour against a reference Chao 1–5 curve (e.g. T2 [3, 4, 5]).
     */
    fun evaluateOpenContour(
        voicedFrequenciesHz: List<Double>,
        referenceChao: List<Double>,
        calibration: VocalCalibration
    ): ContourEvalResult {
        val smoothed = applyOctaveHysteresis(voicedFrequenciesHz).filterNotNull()
        if (smoothed.size < 3) {
            return ContourEvalResult(
                grade = ToneGrade.RETRY,
                dtwDistance = Double.POSITIVE_INFINITY,
                userChaoPoints = emptyList(),
                feedback = "Hold the vowel slightly longer so we can trace your pitch."
            )
        }
        val chao = smoothed.map { calibration.toChaoLevel(it) }
        val userNorm = resample(chao, 12)
        val refNorm = resample(referenceChao, 12)
        val dist = dtwDistance(userNorm, refNorm)

        return when {
            dist <= 0.42 -> ContourEvalResult(
                ToneGrade.PASS, dist, userNorm,
                "Spot on! Your pitch curve matches the target contour."
            )
            dist <= 0.78 -> ContourEvalResult(
                ToneGrade.CLOSE, dist, userNorm,
                "Close contour — exaggerate the start/end pitch height slightly."
            )
            else -> ContourEvalResult(
                ToneGrade.RETRY, dist, userNorm,
                "Different direction/height — listen to the target curve and hum along."
            )
        }
    }

    /**
     * Evaluates Cantonese checked syllables (-p / -t / -k) strictly on:
     * duration (short ~80–230ms), sharp energy cutoff, and relative height.
     * NEVER grades checked syllables on pitch slope!
     */
    fun evaluateCheckedTone(
        voicedDurationMs: Double,
        meanFreqHz: Double,
        trailingDropRatio: Double,
        targetChaoHeight: Double,
        calibration: VocalCalibration
    ): CheckedToneResult {
        val height = calibration.toChaoLevel(meanFreqHz)
        val heightError = abs(height - targetChaoHeight)
        val shortEnough = voicedDurationMs in 55.0..235.0
        val sharpCutoff = trailingDropRatio >= 0.45

        val grade = when {
            voicedDurationMs < 55.0 -> ToneGrade.RETRY
            shortEnough && sharpCutoff && heightError <= 1.1 -> ToneGrade.PASS
            voicedDurationMs <= 310.0 && heightError <= 1.6 -> ToneGrade.CLOSE
            else -> ToneGrade.RETRY
        }
        val feedback = when {
            voicedDurationMs < 55.0 -> "Too brief (${voicedDurationMs.toInt()} ms) — aim for a crisp 80–220 ms syllable."
            !shortEnough && voicedDurationMs > 235.0 -> "Too long (${voicedDurationMs.toInt()} ms) — clip the final -p/-t/-k stop crisply!"
            !sharpCutoff -> "Release stopped airflow cleanly instead of trailing off."
            heightError > 1.1 -> "Check pitch height (aim near ${targetChaoHeight.toInt()} on the 1–5 scale)."
            else -> "Crisp checked tone! Short stop (${voicedDurationMs.toInt()} ms) + right height."
        }
        return CheckedToneResult(grade, voicedDurationMs, height, sharpCutoff, feedback)
    }
}
