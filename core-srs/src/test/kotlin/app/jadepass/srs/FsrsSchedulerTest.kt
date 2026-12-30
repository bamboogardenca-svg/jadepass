package app.jadepass.srs

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FsrsSchedulerTest {
    private val scheduler = FsrsScheduler()
    private val baseTimeUtc = 1_767_052_800_000L // 2025-12-30T00:00:00Z

    @Test
    fun newCardPreviewShowsMonotonicIntervals() {
        val preview = scheduler.preview(FsrsCardState(), baseTimeUtc)
        assertTrue(preview.again.intervalMillis < preview.good.intervalMillis)
        assertTrue(preview.hard.intervalMillis < preview.good.intervalMillis)
        assertTrue(preview.good.intervalMillis <= preview.easy.intervalMillis)
        assertEquals(CardPhase.LEARNING, preview.again.nextState.phase)
        assertEquals(CardPhase.REVIEW, preview.good.nextState.phase)
        assertEquals(CardPhase.REVIEW, preview.easy.nextState.phase)
        assertEquals("10m", preview.again.intervalLabel)
    }

    @Test
    fun reviewCardAgainIncrementsLapsesAndEntersRelearning() {
        val initial = scheduler.schedule(FsrsCardState(), FsrsRating.GOOD, baseTimeUtc).nextState
        val later = baseTimeUtc + initial.scheduledDays * FsrsScheduler.DAY_MS
        val lapsed = scheduler.schedule(initial, FsrsRating.AGAIN, later).nextState
        assertEquals(CardPhase.RELEARNING, lapsed.phase)
        assertEquals(1, lapsed.lapses)
        assertTrue(lapsed.stability <= initial.stability)
        assertTrue(lapsed.difficulty > initial.difficulty)
    }

    @Test
    fun repeatedGoodReviewsExpandIntervalStrictly() {
        var state = FsrsCardState()
        var now = baseTimeUtc
        var prevDays = 0L
        repeat(4) {
            val res = scheduler.schedule(state, FsrsRating.GOOD, now)
            assertTrue("Expected interval to grow: ${res.nextState.scheduledDays} > $prevDays", res.nextState.scheduledDays > prevDays)
            prevDays = res.nextState.scheduledDays
            state = res.nextState
            now = state.dueUtcMillis
        }
    }

    @Test
    fun forgettingCurveStartsAtOneAndDecaysOverTime() {
        val r0 = scheduler.forgettingCurve(0.0, 5.0)
        val r5 = scheduler.forgettingCurve(5.0, 5.0)
        val r20 = scheduler.forgettingCurve(20.0, 5.0)
        assertEquals(1.0, r0, 1e-6)
        assertEquals(0.90, r5, 1e-3)
        assertTrue(r20 < r5)
    }

    @Test
    fun utcMillisArithmeticHandlesDstBoundaryCleanly() {
        // March spring-forward window: no calendar-day drift because math is pure UTC millis
        val before = 1_741_485_600_000L
        val res = scheduler.schedule(FsrsCardState(), FsrsRating.GOOD, before)
        assertEquals(before + res.intervalMillis, res.nextState.dueUtcMillis)
        assertEquals(before, res.nextState.lastReviewUtcMillis)
    }

    @Test
    fun replayReconstructsExactCardStateRegardlessOfInputOrder() {
        val t0 = baseTimeUtc
        val r1 = scheduler.schedule(FsrsCardState(), FsrsRating.GOOD, t0)
        val t1 = r1.nextState.dueUtcMillis
        val r2 = scheduler.schedule(r1.nextState, FsrsRating.HARD, t1)
        val t2 = r2.nextState.dueUtcMillis
        val r3 = scheduler.schedule(r2.nextState, FsrsRating.EASY, t2)

        val shuffledLogs = listOf(
            ReviewLogRecord("c1", t2, FsrsRating.EASY, t2 - t1),
            ReviewLogRecord("c1", t0, FsrsRating.GOOD, 0L),
            ReviewLogRecord("c1", t1, FsrsRating.HARD, t1 - t0)
        )
        val replayed = scheduler.replay(shuffledLogs)
        assertEquals(r3.nextState.stability, replayed.stability, 1e-9)
        assertEquals(r3.nextState.difficulty, replayed.difficulty, 1e-9)
        assertEquals(r3.nextState.dueUtcMillis, replayed.dueUtcMillis)
        assertEquals(3, replayed.reps)
        assertEquals(0, replayed.lapses)
    }

    @Test
    fun fsrs6InitialStabilityMatchesGoldenParameters() {
        val again = scheduler.schedule(FsrsCardState(), FsrsRating.AGAIN, baseTimeUtc).nextState
        val hard = scheduler.schedule(FsrsCardState(), FsrsRating.HARD, baseTimeUtc).nextState
        val good = scheduler.schedule(FsrsCardState(), FsrsRating.GOOD, baseTimeUtc).nextState
        val easy = scheduler.schedule(FsrsCardState(), FsrsRating.EASY, baseTimeUtc).nextState
        assertEquals(0.212, again.stability, 1e-6)
        assertEquals(1.2931, hard.stability, 1e-6)
        assertEquals(2.3065, good.stability, 1e-6)
        assertEquals(8.2956, easy.stability, 1e-6)
    }

    @Test
    fun formatIntervalCoversMinutesHoursDaysMonthsYears() {
        assertEquals("10m", FsrsScheduler.formatInterval(10 * FsrsScheduler.MIN_MS))
        assertEquals("3h", FsrsScheduler.formatInterval(3 * FsrsScheduler.HOUR_MS))
        assertEquals("7d", FsrsScheduler.formatInterval(7 * FsrsScheduler.DAY_MS))
        assertEquals("2mo", FsrsScheduler.formatInterval(65 * FsrsScheduler.DAY_MS))
        assertEquals("2y", FsrsScheduler.formatInterval(740 * FsrsScheduler.DAY_MS))
    }
}
