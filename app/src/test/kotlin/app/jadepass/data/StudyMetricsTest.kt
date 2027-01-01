package app.jadepass.data

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StudyMetricsTest {

    @Test
    fun parseStudyDateAcceptsOnlyTrimmedIsoLocalDates() {
        assertEquals(LocalDate.of(2026, 12, 31), parseStudyDate("2026-12-31"))
        assertEquals(LocalDate.of(2026, 12, 31), parseStudyDate("  2026-12-31  "))
        assertNull(parseStudyDate(""))
        assertNull(parseStudyDate("   "))
        assertNull(parseStudyDate("not-a-date"))
        assertNull(parseStudyDate("2026-02-30"))
        assertNull(parseStudyDate("2026-13-01"))
        assertNull(parseStudyDate("2026-12-31T00:00:00"))
        assertNull(parseStudyDate("2026-1-5"))
        assertNull(parseStudyDate("20261231"))
    }

    @Test
    fun retainWeeklyStudyDatesIncludesExactSevenDayWindowEdges() {
        val today = "2026-12-31"
        // Inclusive window: 2026-12-25 .. 2026-12-31 (7 days).
        val dates = setOf(
            "2026-12-24",             // 8 days before -> excluded
            "2026-12-25",             // exact oldest edge -> kept
            "2026-12-30",             // inside
            "2026-12-31",             // exact today edge -> kept
            "2027-01-01",             // future -> excluded
            "2027-01-02",             // future -> excluded
            "garbage",                // malformed -> dropped
            " 2026-12-28 "            // trimmed + normalized -> kept
        )
        assertEquals(
            setOf("2026-12-25", "2026-12-28", "2026-12-30", "2026-12-31"),
            retainWeeklyStudyDates(dates, today)
        )
        assertEquals(4, countWeeklyActiveDays(dates, today))
    }

    @Test
    fun retainWeeklyStudyDatesReturnsEmptyForMalformedToday() {
        val dates = setOf("2026-12-31", "2026-12-30")
        assertTrue(retainWeeklyStudyDates(dates, "not-a-date").isEmpty())
        assertTrue(retainWeeklyStudyDates(dates, "").isEmpty())
        assertTrue(retainWeeklyStudyDates(dates, "2026-02-30").isEmpty())
        // Valid dates with an invalid "today" still count as zero active days.
        assertEquals(0, countWeeklyActiveDays(dates, "bad-date"))
    }

    @Test
    fun retainWeeklyStudyDatesHandlesEmptyInputAndWindowAcrossMonthAndYearBoundaries() {
        assertTrue(retainWeeklyStudyDates(emptySet(), "2026-12-31").isEmpty())

        // Window across year boundary: 2027-01-01 -> 2026-12-26..2027-01-01.
        assertEquals(
            setOf("2026-12-26", "2026-12-31", "2027-01-01"),
            retainWeeklyStudyDates(
                setOf("2026-12-25", "2026-12-26", "2026-12-31", "2027-01-01", "2027-01-02"),
                "2027-01-01"
            )
        )
        // Window across month boundary: 2027-03-02 -> 2027-02-24..2027-03-02.
        assertEquals(
            setOf("2027-02-24", "2027-02-28", "2027-03-01", "2027-03-02"),
            retainWeeklyStudyDates(
                setOf("2027-02-23", "2027-02-24", "2027-02-28", "2027-03-01", "2027-03-02"),
                "2027-03-02"
            )
        )
        // Leap day is a valid date; 2028-03-01 window includes 2028-02-24 (not 02-23).
        assertEquals(
            setOf("2028-02-24", "2028-02-29", "2028-03-01"),
            retainWeeklyStudyDates(
                setOf("2028-02-23", "2028-02-24", "2028-02-29", "2028-03-01"),
                "2028-03-01"
            )
        )
    }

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
    fun recordActiveStudyDayEdges() {
        // Empty history -> just today.
        assertEquals(setOf("2026-12-31"), recordActiveStudyDay(emptySet(), "2026-12-31"))
        // Today already present (duplicate) -> unchanged set, no extras.
        assertEquals(setOf("2026-12-31"), recordActiveStudyDay(setOf("2026-12-31"), "2026-12-31"))
        // Padded today is normalized to trimmed ISO date.
        assertEquals(setOf("2026-12-31"), recordActiveStudyDay(emptySet(), "  2026-12-31 "))
        // Future dates in existing history are pruned when a valid day is recorded.
        assertEquals(
            setOf("2026-12-30", "2026-12-31"),
            recordActiveStudyDay(setOf("2026-12-30", "2027-01-05"), "2026-12-31")
        )
        // Malformed today returns the existing set untouched (including any future/malformed entries).
        val existing = setOf("2026-12-31", "2027-01-05", "bad")
        assertEquals(existing, recordActiveStudyDay(existing, "not-a-date"))
        assertEquals(existing, recordActiveStudyDay(existing, ""))
        assertEquals(emptySet<String>(), recordActiveStudyDay(emptySet(), "bad-date"))
    }

    @Test
    fun countWeeklyActiveDaysReachesSevenForAStreakAndIgnoresFutureDates() {
        val week = (25..31).map { "2026-12-$it" }.toSet() + setOf("2027-01-02", "bad")
        // 2027-01-02 is after today -> ignored; 7 valid in-window dates remain.
        assertEquals(7, countWeeklyActiveDays(week, "2026-12-31"))
        // Duplicate/whitespace variants of the same date count once.
        assertEquals(
            2,
            countWeeklyActiveDays(setOf("2026-12-30", " 2026-12-30 ", "2026-12-31"), "2026-12-31")
        )
    }

    @Test
    fun countWeeklyActiveDaysIsZeroWhenNoDatesMatchTheWindow() {
        assertEquals(0, countWeeklyActiveDays(setOf("2026-12-01", "garbage"), "2026-12-31"))
        assertEquals(0, countWeeklyActiveDays(emptySet(), "not-a-date"))
        assertTrue(recordActiveStudyDay(setOf("2026-12-31"), "not-a-date") == setOf("2026-12-31"))
        // Future-only history yields zero.
        assertEquals(0, countWeeklyActiveDays(setOf("2027-01-01"), "2026-12-31"))
        // Oldest boundary before window (12-24) is excluded; exact boundary (12-25) counts.
        assertEquals(0, countWeeklyActiveDays(setOf("2026-12-24"), "2026-12-31"))
        assertEquals(1, countWeeklyActiveDays(setOf("2026-12-25"), "2026-12-31"))
    }

    @Test
    fun quietModeSessionDeltaCountsOnlyOffToOnTransitions() {
        assertEquals(0, quietModeSessionDelta(before = false, after = false))
        assertEquals(1, quietModeSessionDelta(before = false, after = true))
        assertEquals(0, quietModeSessionDelta(before = true, after = true))
        assertEquals(0, quietModeSessionDelta(before = true, after = false))
        // Repeated toggles: only off->on steps add a session.
        val toggles = listOf(false to true, true to false, false to true, true to true, true to false, false to true)
        assertEquals(3, toggles.sumOf { (before, after) -> quietModeSessionDelta(before, after) })
        assertEquals(0, listOf(false to false, true to true).sumOf { (b, a) -> quietModeSessionDelta(b, a) })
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

    @Test
    fun countCrossBridgeStableCardsSuffixEdgeCases() {
        // Base keys containing underscores pair by their final suffix only.
        assertEquals(
            1,
            countCrossBridgeStableCards(setOf("card_a_b_yue", "card_a_b_cmn"))
        )
        // Different bases never pair even if suffixes match.
        assertEquals(
            0,
            countCrossBridgeStableCards(setOf("card_a_yue", "card_b_cmn"))
        )
        // Non-yue/cmn suffixes and case variants are ignored.
        assertEquals(
            0,
            countCrossBridgeStableCards(
                setOf("rev_a_yue", "rev_a_cmn_v2", "rev_b_yue_extra", "rev_c_YUE", "rev_c_CMN", "rev_d_tw")
            )
        )
        // Trailing underscore has an empty suffix -> ignored.
        assertEquals(0, countCrossBridgeStableCards(setOf("rev_a_", "rev_a_yue")))
        // Extra non-bridge cards do not affect the bridged count.
        assertEquals(
            2,
            countCrossBridgeStableCards(
                setOf(
                    "rev_mgoi_yue", "rev_mgoi_cmn",
                    "rev_tudou_yue", "rev_tudou_cmn",
                    "rev_mgoi_cmn_extra", "rev_x_yue", "rev_x_", "rev_x"
                )
            )
        )
        // Multiple keys sharing a base (e.g. duplicate yue/cmn variants) count once per base.
        assertEquals(
            1,
            countCrossBridgeStableCards(setOf("rev_a_yue", "rev_a_cmn", "rev_b_cmn"))
        )
    }
}
