package id.tuturium.app

import org.junit.Assert.*
import org.junit.Test

class BackupPolicyTest {
    @Test fun manualModeIsNeverDueButMayStillUseTheAllowedNetwork() {
        val manual = BackupPolicy(BackupFrequency.MANUAL, cellular = true)
        assertFalse(manual.due(0, Long.MAX_VALUE))
        assertTrue(manual.allows(online = true, unmetered = false))
        assertFalse(manual.allows(online = false, unmetered = true))
    }

    @Test fun weeklyModeAndNetworkPreferencesAreIndependent() {
        val weekly = BackupPolicy(BackupFrequency.WEEKLY, cellular = false)
        assertFalse(weekly.due(1, BackupFrequency.WEEKLY.interval))
        assertTrue(weekly.due(1, 1 + BackupFrequency.WEEKLY.interval))
        assertFalse(weekly.allows(online = true, unmetered = false))
        assertTrue(weekly.allows(online = true, unmetered = true))
    }
}
