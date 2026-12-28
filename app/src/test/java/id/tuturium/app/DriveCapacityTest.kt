package id.tuturium.app

import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import java.io.File
import java.util.UUID

class DriveCapacityTest {
    @Test fun indexAcceptsAggregateAboveFourGiBAndDeduplicatesAssets() {
        val file = File.createTempFile("drive-capacity", ".json")
        try {
            val size = 100L * 1024 * 1024
            val assets = (0 until 50).map { i ->
                val sha = i.toString(16).padStart(64, '0')
                IncrementalDriveArchive.Asset("books/${UUID.randomUUID()}.pdf",
                    sha, i.toString(16).padStart(32, '0'), size, "file-$i")
            }
            val duplicate = assets.first().copy(path = "books/${UUID.randomUUID()}.pdf")
            val index = IncrementalDriveArchive.Index(JSONObject().put("schema", 1), assets + duplicate)
            IncrementalDriveArchive.writeIndex(file, index)
            val parsed = IncrementalDriveArchive.readIndex(file)
            assertEquals(50 * size, parsed.assetBytes)
            assertTrue(parsed.assetBytes > 4L * 1024 * 1024 * 1024)
            assertEquals(51, parsed.assets.size)
        } finally { file.delete() }
    }

    @Test fun quotaUsesLongValuesAndOnlyAdditionalBytes() {
        val quota = JSONObject().put("limit", "15000000000").put("usage", "10000000000")
        assertEquals(5000000000L, remainingDriveBytes(quota))
        requireDriveSpace(remainingDriveBytes(quota), 5000000000L)
        assertThrows(CloudAccessException::class.java) { requireDriveSpace(remainingDriveBytes(quota), 5000000001L) }
        assertEquals(0L, remainingDriveBytes(quota.put("usage", "16000000000")))
        requireDriveSpace(0L, 0L)
        assertNull(remainingDriveBytes(JSONObject().put("usage", "16000000000")))
        requireDriveSpace(null, Long.MAX_VALUE)
    }
}
