package app.jadepass.data

import java.time.DateTimeException
import java.time.LocalDate

/**
 * Pure helpers behind the "Jade Companion" real-mastery metrics:
 * - weekly active study days (ISO local dates, last 7 days inclusive of today)
 * - quiet-mode session counter (off → on toggle transition)
 * - cross-bridge milestones (a review card stable in BOTH Cantonese `_yue` and Mandarin `_cmn` decks)
 *
 * Stored in [PrefsStore] (never Room — `user_data.db` stays at version = 1) and exported by [BackupManager].
 */
internal const val WEEKLY_ACTIVE_WINDOW_DAYS = 7L

/** Parses an ISO local date (`yyyy-MM-dd`), returning null for blank or malformed values. */
internal fun parseStudyDate(iso: String): LocalDate? = try {
    val trimmed = iso.trim()
    if (trimmed.isEmpty()) null else LocalDate.parse(trimmed)
} catch (e: DateTimeException) {
    null
}

/**
 * Drops malformed dates and anything outside the 7-day window ending on [todayIso].
 * Future dates are ignored so a device clock change cannot inflate the rhythm bonus.
 */
internal fun retainWeeklyStudyDates(dates: Collection<String>, todayIso: String): Set<String> {
    val today = parseStudyDate(todayIso) ?: return emptySet()
    val windowStart = today.minusDays(WEEKLY_ACTIVE_WINDOW_DAYS - 1)
    return dates.mapNotNull { parseStudyDate(it) }
        .filter { !it.isBefore(windowStart) && !it.isAfter(today) }
        .map { it.toString() }
        .toSortedSet()
}

/**
 * Records [todayIso] as an active study day and prunes dates older than the 7-day window.
 * Returns a new sorted set; callers persist it via `PrefsStore.setActiveStudyDates`.
 */
internal fun recordActiveStudyDay(existing: Set<String>, todayIso: String): Set<String> {
    val today = parseStudyDate(todayIso) ?: return existing
    return (retainWeeklyStudyDates(existing, todayIso) + today.toString()).toSortedSet()
}

/** Number of distinct active study days in the 7-day window ending on [todayIso] (0..7). */
internal fun countWeeklyActiveDays(dates: Set<String>, todayIso: String): Int =
    retainWeeklyStudyDates(dates, todayIso).size

/** 1 when Quiet / Ear-Only Mode was just switched on (a new quiet session), else 0. */
internal fun quietModeSessionDelta(before: Boolean, after: Boolean): Int =
    if (!before && after) 1 else 0

/**
 * Counts "cross-bridge milestones": review cards whose Cantonese (`_yue`) AND Mandarin (`_cmn`)
 * FSRS sides are both stable. Other suffixes (or keys without a track suffix) are ignored.
 */
internal fun countCrossBridgeStableCards(stableCardKeys: Set<String>): Int =
    stableCardKeys
        .mapNotNull { fullKey ->
            val tid = fullKey.substringAfterLast('_', "")
            if (tid == "yue" || tid == "cmn") fullKey.substringBeforeLast('_', "") to tid else null
        }
        .groupBy({ it.first }, { it.second })
        .count { (_, tids) -> "yue" in tids && "cmn" in tids }
