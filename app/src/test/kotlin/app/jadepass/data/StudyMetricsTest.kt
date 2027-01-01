package app.jadepass.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StudyMetricsTest {

    @Test
    fun recordActiveStudyDayAddsTodayAndPrunesOutsideTheSevenDayWindow() {
        val existing = setOf("2026-12-24", "2026-12-25", "2026-12-30", "not-a-date", "2026-12-31")
        val updated = recordActiveStudyDay(existing, "2026-12-31")

        // 2026-12-24 is 7 days before today -> outside the inclusive 7-day window; 25/30/31 kept.
        assertEquals(setOf("2026-12-25", "2026-12-30", "2026-12-31"), updated)
        assertEquals(3, countWeeklyActiveDays(updated, "2026-12-31"))
    }

    @Test
    fun recordActiveStudyDayOnNewDayKeepsWindowBoundaryDay() {
        val nextDay = recordActiveStudyDay(setOf("2026-12-25", "2026-12-31"), "2027-01-01")
        // Window for 2027-01-01 is 2026-12-26..2027-01-01 -> 12-25 drops, 12-31 + 01-01 stay.
        assertEquals(setOf("2026-12-31", "2027-01-01"), nextDay)
        assertEquals(2, countWeeklyActiveDays(nextDay, "2027-01-01"))
    }

    @Test
    fun countWeeklyActiveDaysReachesSevenForAStreakAndIgnoresFutureDates() {
        val week = (25..31).map { "2026-12-$it" }.toSet() + setOf("2027-01-02", "bad")
        // 2027-01-02 is after today -> ignored; 7 valid in-window dates remain.
        assertEquals(7, countWeeklyActiveDays(week, "2026-12-31"))
    }

    @Test
    fun countWeeklyActiveDaysIsZeroWhenNoDatesMatchTheWindow() {
        assertEquals(0, countWeeklyActiveDays(setOf("2026-12-01", "garbage"), "2026-12-31"))
        assertEquals(0, countWeeklyActiveDays(emptySet(), "not-a-date"))
        assertTrue(recordActiveStudyDay(setOf("2026-12-31"), "not-a-date") == setOf("2026-12-31"))
    }

    @Test
    fun quietModeSessionDeltaCountsOnlyOffToOnTransitions() {
        assertEquals(0, quietModeSessionDelta(before = false, after = false))
        assertEquals(1, quietModeSessionDelta(before = false, after = true))
        assertEquals(0, quietModeSessionDelta(before = true, after = true))
        assertEquals(0, quietModeSessionDelta(before = true, after = false))
    }

    @Test
    fun countCrossBridgeStableCardsRequiresBothLanguageSides() {
        val stableKeys = setOf(
            "rev_mgoi_yue", "rev_mgoi_cmn",       // bridged
            "rev_tudou_yue", "rev_tudou_cmn",     // bridged
            "rev_wan_yue",                        // only Cantonese side
            "rev_xing_cmn",                       // only Mandarin side
            "rev_orphan"                          // no track suffix
        )
        assertEquals(2, countCrossBridgeStableCards(stableKeys))
        assertEquals(0, countCrossBridgeStableCards(emptySet()))
    }
}
