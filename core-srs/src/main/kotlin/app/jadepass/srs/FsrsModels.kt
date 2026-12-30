package app.jadepass.srs

/**
 * Pure UTC epoch-millis FSRS v6 state (never uses LocalDateTime to prevent DST/timezone bugs).
 */
enum class FsrsRating(val value: Int) {
    AGAIN(1),
    HARD(2),
    GOOD(3),
    EASY(4)
}

enum class CardPhase {
    NEW,
    LEARNING,
    REVIEW,
    RELEARNING
}

data class FsrsCardState(
    val stability: Double = 0.0,
    val difficulty: Double = 0.0,
    val elapsedDays: Double = 0.0,
    val scheduledDays: Long = 0L,
    val reps: Int = 0,
    val lapses: Int = 0,
    val phase: CardPhase = CardPhase.NEW,
    val lastReviewUtcMillis: Long? = null,
    val dueUtcMillis: Long = 0L
)

data class FsrsScheduleResult(
    val nextState: FsrsCardState,
    val intervalLabel: String,
    val intervalMillis: Long
)

data class FsrsPreview(
    val again: FsrsScheduleResult,
    val hard: FsrsScheduleResult,
    val good: FsrsScheduleResult,
    val easy: FsrsScheduleResult
) {
    fun forRating(rating: FsrsRating): FsrsScheduleResult = when (rating) {
        FsrsRating.AGAIN -> again
        FsrsRating.HARD -> hard
        FsrsRating.GOOD -> good
        FsrsRating.EASY -> easy
    }
}

/**
 * Immutable append-only review log record so scheduler upgrades (e.g., FSRS-7)
 * can deterministically replay user history.
 */
data class ReviewLogRecord(
    val cardKey: String,
    val reviewedAtUtcMillis: Long,
    val rating: FsrsRating,
    val elapsedMillis: Long,
    val schedulerVersion: String = FsrsScheduler.SCHEDULER_VERSION
)
