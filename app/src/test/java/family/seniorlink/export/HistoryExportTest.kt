package family.seniorlink.export

import family.seniorlink.core.*
import org.junit.Assert.*
import org.junit.Test
import java.io.StringWriter

class HistoryExportTest {
    private val heart = WearableMetricSummary(WearableMetric.HEART_RATE, 1000, 2000, 3, 60.0, 90.0, 75.0, 90.0)
    private val events = listOf(
        Event(1, Kind.WEARABLE, 3000, wearable = WearableSummary("Watch, \"A\"", listOf(heart,
            heart.copy(metric = WearableMetric.BATTERY)), mapOf("Model" to "Test model"), listOf("Battery note"))),
        Event(2, Kind.LOCATION, 4000, latitude = 49.0, longitude = -90.0, accuracy = 12f),
        Event(3, Kind.SMS, 5000, sender = "+12345", body = "=text,\"quoted\"\nsecond line"),
        Event(4, Kind.PHONE_BATTERY, 6000, phoneBattery = PhoneBattery(25, null)),
        Event(5, Kind.UNLOCK, 7000),
        Event(6, Kind.CHECK_IN, 8000),
    )

    private fun csv(vararg selected: ExportData) = StringWriter().also {
        writeHistoryCsv(events, selected.toSet(), it)
    }.toString()

    @Test fun heartOnlyIncludesOriginalSummaryAndReceiptTimes() {
        val content = csv(ExportData.HEART)
        assertEquals(2, content.trimEnd().lines().size)
        assertTrue(content.contains("\"Watch, \"\"A\"\"\""))
        assertTrue(content.contains("HEART_RATE,bpm,1970-01-01T00:00:01Z,1970-01-01T00:00:02Z,3,60.0,90.0,75.0,90.0"))
        listOf("LOCATION", "sender", "Battery note", "BATTERY", "Test model").forEach { assertFalse(content.contains(it)) }
    }

    @Test fun mixedExportQuotesTextAndPreservesMeasurements() {
        val content = csv(*ExportData.entries.filter { it != ExportData.HEART }.toTypedArray())
        listOf("BATTERY", "Test model", "Battery note", "'+12345", "\"'=text,\"\"quoted\"\"\nsecond line\"",
            "49.0,-90.0,12.0", "UNLOCK", "CHECK_IN", "PHONE_BATTERY").forEach { assertTrue(it, it in content) }
        assertFalse("HEART_RATE" in content)
        assertFalse("false" in content)
    }

    @Test fun noHeartDataAndUnequalIntervals() {
        assertFalse(hasExportData(events.drop(1), setOf(ExportData.HEART)))
        assertFalse(hasExportData(listOf(events.first().copy(wearable = WearableSummary("Test",
            notes = listOf("No contact")))), setOf(ExportData.HEART)))
        val stats = heartStats(listOf(heart, heart.copy(count = 1, minimum = 51.0, maximum = 51.0, average = 51.0, latest = 51.0)))
        assertEquals(HeartStats(4, 51.0, 90.0, 69.0), stats)
    }
}
