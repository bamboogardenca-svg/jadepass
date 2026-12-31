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
    fun shareChooserAddsNewTaskFlagOnlyForNonActivityContext() {
        assertEquals(0, ShareCardExporter.resolveChooserFlags(isActivityContext = true))
        assertEquals(Intent.FLAG_ACTIVITY_NEW_TASK, ShareCardExporter.resolveChooserFlags(isActivityContext = false))
    }
}
