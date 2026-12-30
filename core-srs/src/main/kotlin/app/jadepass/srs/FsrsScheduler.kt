package app.jadepass.srs

import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToLong

/**
 * FSRS v6 scheduler (21 parameters, UTC epoch millis only).
 * Adapted cleanly from the official open-spaced-repetition FSRS-6 specification.
 */
class FsrsScheduler(
    private val desiredRetention: Double = 0.90,
    params: DoubleArray = DEFAULT_FSRS6_PARAMS
) {
    private val params: DoubleArray = params.clone()

    init {
        require(this.params.size == 21) { "FSRS-6 requires exactly 21 parameters, got ${this.params.size}" }
        require(this.params[20] > 0.0) { "FSRS-6 decay parameter w[20] must be > 0, got ${this.params[20]}" }
        require(desiredRetention in 0.70..0.99) { "desiredRetention must be in [0.70, 0.99]" }
    }

    private val decay: Double = -this.params[20]
    private val factor: Double = 0.9.pow(1.0 / decay) - 1.0

    fun preview(card: FsrsCardState, nowUtcMillis: Long): FsrsPreview = FsrsPreview(
        again = schedule(card, FsrsRating.AGAIN, nowUtcMillis),
        hard = schedule(card, FsrsRating.HARD, nowUtcMillis),
        good = schedule(card, FsrsRating.GOOD, nowUtcMillis),
        easy = schedule(card, FsrsRating.EASY, nowUtcMillis)
    )

    fun schedule(
        card: FsrsCardState,
        rating: FsrsRating,
        nowUtcMillis: Long
    ): FsrsScheduleResult {
        val elapsedDays = if (card.lastReviewUtcMillis != null && nowUtcMillis >= card.lastReviewUtcMillis) {
            (nowUtcMillis - card.lastReviewUtcMillis).toDouble() / DAY_MS.toDouble()
        } else {
            0.0
        }

        val (nextStability, nextDifficulty, nextPhase, nextLapses, intervalMillis) = when (card.phase) {
            CardPhase.NEW -> {
                val s = initStability(rating)
                val d = initDifficulty(rating)
                when (rating) {
                    FsrsRating.AGAIN -> Quint(s, d, CardPhase.LEARNING, card.lapses, 10L * MIN_MS)
                    FsrsRating.HARD -> Quint(s, d, CardPhase.LEARNING, card.lapses, 6L * MIN_MS * 2) // 12m
                    FsrsRating.GOOD -> {
                        val days = nextIntervalDays(s)
                        Quint(s, d, CardPhase.REVIEW, card.lapses, days * DAY_MS)
                    }
                    FsrsRating.EASY -> {
                        val days = max(nextIntervalDays(s), 4L)
                        Quint(s, d, CardPhase.REVIEW, card.lapses, days * DAY_MS)
                    }
                }
            }
            CardPhase.LEARNING, CardPhase.RELEARNING -> {
                val curS = max(card.stability, 0.1)
                val curD = card.difficulty.takeIf { it > 0 }?.coerceIn(1.0, 10.0) ?: initDifficulty(rating)
                val s = if (elapsedDays >= 1.0) {
                    val r = forgettingCurve(elapsedDays, curS)
                    if (rating == FsrsRating.AGAIN) forgetStability(curD, curS, r)
                    else recallStability(curD, curS, r, rating)
                } else {
                    sameDayStability(curS, rating)
                }
                val d = nextDifficulty(curD, rating)
                when (rating) {
                    FsrsRating.AGAIN -> Quint(s, d, card.phase, card.lapses, 10L * MIN_MS)
                    FsrsRating.HARD -> Quint(s, d, card.phase, card.lapses, 15L * MIN_MS)
                    FsrsRating.GOOD -> {
                        val days = max(nextIntervalDays(s), 1L)
                        Quint(s, d, CardPhase.REVIEW, card.lapses, days * DAY_MS)
                    }
                    FsrsRating.EASY -> {
                        val days = max(nextIntervalDays(s), 4L)
                        Quint(s, d, CardPhase.REVIEW, card.lapses, days * DAY_MS)
                    }
                }
            }
            CardPhase.REVIEW -> {
                val curS = max(card.stability, 0.1)
                val curD = card.difficulty.coerceIn(1.0, 10.0)
                val r = forgettingCurve(elapsedDays, curS)
                val d = nextDifficulty(curD, rating)
                if (elapsedDays < 1.0) {
                    val s = sameDayStability(curS, rating)
                    val intervalMs = when (rating) {
                        FsrsRating.AGAIN -> 10L * MIN_MS
                        FsrsRating.HARD -> max(1L, nextIntervalDays(s)) * DAY_MS
                        FsrsRating.GOOD -> max(1L, nextIntervalDays(s)) * DAY_MS
                        FsrsRating.EASY -> max(4L, nextIntervalDays(s)) * DAY_MS
                    }
                    val phase = if (rating == FsrsRating.AGAIN) CardPhase.RELEARNING else CardPhase.REVIEW
                    Quint(s, d, phase, card.lapses + if (rating == FsrsRating.AGAIN) 1 else 0, intervalMs)
                } else {
                    if (rating == FsrsRating.AGAIN) {
                        val s = forgetStability(curD, curS, r)
                        Quint(s, d, CardPhase.RELEARNING, card.lapses + 1, 10L * MIN_MS)
                    } else {
                        val s = recallStability(curD, curS, r, rating)
                        val days = nextIntervalDays(s)
                        Quint(s, d, CardPhase.REVIEW, card.lapses, days * DAY_MS)
                    }
                }
            }
        }

        val scheduledDays = if (intervalMillis >= DAY_MS) intervalMillis / DAY_MS else 0L
        val nextState = FsrsCardState(
            stability = nextStability,
            difficulty = nextDifficulty,
            elapsedDays = elapsedDays,
            scheduledDays = scheduledDays,
            reps = card.reps + 1,
            lapses = nextLapses,
            phase = nextPhase,
            lastReviewUtcMillis = nowUtcMillis,
            dueUtcMillis = nowUtcMillis + intervalMillis
        )
        return FsrsScheduleResult(
            nextState = nextState,
            intervalLabel = formatInterval(intervalMillis),
            intervalMillis = intervalMillis
        )
    }

    /**
     * Deterministically replays an append-only review log to rebuild card state
     * across scheduler upgrades or JSON backup restores.
     */
    fun replay(logs: List<ReviewLogRecord>): FsrsCardState {
        var state = FsrsCardState()
        logs.sortedBy { it.reviewedAtUtcMillis }.forEach { log ->
            state = schedule(state, log.rating, log.reviewedAtUtcMillis).nextState
        }
        return state
    }

    fun forgettingCurve(elapsedDays: Double, stability: Double): Double {
        if (stability <= 0.0) return 0.0
        return (1.0 + factor * elapsedDays / stability).pow(decay)
    }

    private fun initStability(rating: FsrsRating): Double =
        max(params[rating.value - 1], 0.1)

    private fun initDifficulty(rating: FsrsRating): Double =
        (params[4] - exp(params[5] * (rating.value - 1)) + 1.0).coerceIn(1.0, 10.0)

    private fun nextDifficulty(d: Double, rating: FsrsRating): Double {
        val deltaD = -params[6] * (rating.value - 3.0)
        val damped = d + deltaD * (10.0 - d) / 9.0
        val target = initDifficulty(FsrsRating.EASY)
        return (params[7] * target + (1.0 - params[7]) * damped).coerceIn(1.0, 10.0)
    }

    private fun recallStability(d: Double, s: Double, r: Double, rating: FsrsRating): Double {
        val hardPenalty = if (rating == FsrsRating.HARD) params[15] else 1.0
        val easyBonus = if (rating == FsrsRating.EASY) params[16] else 1.0
        val inc = 1.0 + exp(params[8]) *
            (11.0 - d) *
            s.pow(-params[9]) *
            (exp((1.0 - r) * params[10]) - 1.0) *
            hardPenalty *
            easyBonus
        return max(s * inc, 0.1)
    }

    private fun forgetStability(d: Double, s: Double, r: Double): Double {
        val next = params[11] *
            d.pow(-params[12]) *
            ((s + 1.0).pow(params[13]) - 1.0) *
            exp((1.0 - r) * params[14])
        return min(next, s).coerceAtLeast(0.1)
    }

    private fun sameDayStability(s: Double, rating: FsrsRating): Double {
        val mult = exp(params[17] * (rating.value - 3.0 + params[18])) * s.pow(-params[19])
        val adjusted = if (rating.value >= FsrsRating.GOOD.value) max(mult, 1.0) else mult
        return max(s * adjusted, 0.1)
    }

    private fun nextIntervalDays(stability: Double): Long {
        val raw = (stability / factor) * (desiredRetention.pow(1.0 / decay) - 1.0)
        if (!raw.isFinite()) return 36_500L
        return raw.roundToLong().coerceIn(1L, 36_500L)
    }

    private data class Quint(
        val stability: Double,
        val difficulty: Double,
        val phase: CardPhase,
        val lapses: Int,
        val intervalMillis: Long
    )

    companion object {
        const val SCHEDULER_VERSION = "fsrs-6"
        const val MIN_MS = 60_000L
        const val HOUR_MS = 3_600_000L
        const val DAY_MS = 86_400_000L

        // Official FSRS v6 default parameters (21 weights)
        val DEFAULT_FSRS6_PARAMS = doubleArrayOf(
            0.212, 1.2931, 2.3065, 8.2956, 6.4133, 0.8334, 3.0194, 0.001, 1.8722, 0.1666,
            0.796, 1.4835, 0.0614, 0.2629, 1.6483, 0.6014, 1.8729, 0.5425, 0.0912, 0.0658,
            0.1542
        )

        fun formatInterval(intervalMillis: Long): String {
            return when {
                intervalMillis < HOUR_MS -> "${max(1L, intervalMillis / MIN_MS)}m"
                intervalMillis < DAY_MS -> "${intervalMillis / HOUR_MS}h"
                intervalMillis < 30L * DAY_MS -> "${intervalMillis / DAY_MS}d"
                intervalMillis < 365L * DAY_MS -> "${max(1L, (intervalMillis / DAY_MS) / 30L)}mo"
                else -> "${max(1L, (intervalMillis / DAY_MS) / 365L)}y"
            }
        }
    }
}
