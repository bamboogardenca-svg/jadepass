package app.jadepass.vm

import android.content.Intent
import app.jadepass.data.ShareCardExporter
import org.junit.Assert.assertEquals
import org.junit.Test

class Rc3RegressionTest {

    @Test
    fun undoRollbackDecrementsNewCardQuotaOnlyForTodayNewCards() {
        assertEquals(
            Triple("2026-12-30", 7, 0),
            rollbackNewCardQuota("2026-12-30", "2026-12-30", studiedToday = 8, extraGranted = 0, wasNew = true)
        )
        assertEquals(
            Triple("2026-12-30", 0, 5),
            rollbackNewCardQuota("2026-12-30", "2026-12-30", studiedToday = 0, extraGranted = 5, wasNew = true)
        )
        assertEquals(
            Triple("2026-12-30", 4, 0),
            rollbackNewCardQuota("2026-12-30", "2026-12-30", studiedToday = 4, extraGranted = 0, wasNew = false)
        )
        assertEquals(
            Triple("2026-12-29", 8, 0),
            rollbackNewCardQuota("2026-12-30", "2026-12-29", studiedToday = 8, extraGranted = 0, wasNew = true)
        )
    }

    @Test
    fun undoRollbackSameDayClampsUsedAtZeroAndPreservesExtraGranted() {
        // Single new card studied today with granted extras: used 1 -> 0, extras untouched.
        assertEquals(
            Triple("2026-12-31", 0, 5),
            rollbackNewCardQuota("2026-12-31", "2026-12-31", studiedToday = 1, extraGranted = 5, wasNew = true)
        )
        // Already at zero: clamp stays at zero and extra budget is not consumed by undo.
        assertEquals(
            Triple("2026-12-31", 0, 5),
            rollbackNewCardQuota("2026-12-31", "2026-12-31", studiedToday = 0, extraGranted = 5, wasNew = true)
        )
        // Negative stored count is clamped to zero on decrement.
        assertEquals(
            Triple("2026-12-31", 0, 3),
            rollbackNewCardQuota("2026-12-31", "2026-12-31", studiedToday = -2, extraGranted = 3, wasNew = true)
        )
        // Extra granted is preserved exactly regardless of how large it is.
        assertEquals(
            Triple("2026-12-31", 11, 15),
            rollbackNewCardQuota("2026-12-31", "2026-12-31", studiedToday = 12, extraGranted = 15, wasNew = true)
        )
    }

    @Test
    fun undoRollbackOnDifferentQuotaDateLeavesQuotaUntouched() {
        // Quota belongs to yesterday (new day rolled over): rollback must not touch old day's counters.
        assertEquals(
            Triple("2026-12-30", 8, 5),
            rollbackNewCardQuota("2026-12-31", "2026-12-30", studiedToday = 8, extraGranted = 5, wasNew = true)
        )
        // Empty quota date (never studied before) also stays untouched.
        assertEquals(
            Triple("", 0, 0),
            rollbackNewCardQuota("2026-12-31", "", studiedToday = 0, extraGranted = 0, wasNew = true)
        )
    }

    @Test
    fun undoRollbackForReviewCardNeverChangesQuota() {
        // wasNew = false (card already existed): review undo must leave quota counters unchanged.
        assertEquals(
            Triple("2026-12-31", 4, 2),
            rollbackNewCardQuota("2026-12-31", "2026-12-31", studiedToday = 4, extraGranted = 2, wasNew = false)
        )
        assertEquals(
            Triple("2026-12-31", 0, 5),
            rollbackNewCardQuota("2026-12-31", "2026-12-31", studiedToday = 0, extraGranted = 5, wasNew = false)
        )
        assertEquals(
            Triple("2026-12-30", 8, 3),
            rollbackNewCardQuota("2026-12-31", "2026-12-30", studiedToday = 8, extraGranted = 3, wasNew = false)
        )
    }

    @Test
    fun shareChooserAddsNewTaskFlagOnlyForNonActivityContext() {
        assertEquals(0, ShareCardExporter.resolveChooserFlags(isActivityContext = true))
        assertEquals(Intent.FLAG_ACTIVITY_NEW_TASK, ShareCardExporter.resolveChooserFlags(isActivityContext = false))
    }
}
