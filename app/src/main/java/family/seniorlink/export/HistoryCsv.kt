package family.seniorlink.export

import family.seniorlink.core.Event
import family.seniorlink.core.Kind
import family.seniorlink.core.WearableMetric
import java.io.Writer
import java.time.Instant

internal enum class ExportData(val label: String, val kind: Kind) {
    HEART("Heart rate", Kind.WEARABLE),
    WEARABLE("Other wearable data", Kind.WEARABLE),
    BATTERY("Phone battery", Kind.PHONE_BATTERY),
    CHECK_INS("Check-ins", Kind.CHECK_IN),
    UNLOCKS("Phone unlocks", Kind.UNLOCK),
    LOCATION("Location", Kind.LOCATION),
    SMS("Messages (sender and saved text)", Kind.SMS),
}

private fun ExportData.includes(metric: WearableMetric) =
    this == if (metric == WearableMetric.HEART_RATE) ExportData.HEART else ExportData.WEARABLE

internal fun hasExportData(events: List<Event>, selected: Set<ExportData>): Boolean = events.any { event ->
    val wearable = event.wearable
    if (wearable == null) selected.any { it.kind == event.kind }
    else wearable.metrics.any { m -> selected.any { it.includes(m.metric) } } ||
        (ExportData.WEARABLE in selected && (wearable.notes.isNotEmpty() || wearable.information.isNotEmpty()))
}

internal fun writeHistoryCsv(events: List<Event>, selected: Set<ExportData>, writer: Writer) {
    val columns = buildList {
        addAll(listOf("event_sequence", "event_time_utc", "type"))
        if (selected.any { it.kind == Kind.WEARABLE }) addAll(listOf("device", "device_id", "metric", "unit",
            "first_receipt_utc", "last_receipt_utc", "reading_count", "minimum", "maximum", "mean", "latest"))
        if (ExportData.WEARABLE in selected) addAll(listOf("info_key", "info_value", "note"))
        if (ExportData.BATTERY in selected) addAll(listOf("battery_percent", "charging"))
        if (ExportData.LOCATION in selected) addAll(listOf("latitude", "longitude", "accuracy_m"))
        if (ExportData.SMS in selected) addAll(listOf("sender", "body"))
    }
    fun row(cells: List<Any?>) {
        writer.write(cells.joinToString(",") { cell ->
            var value = cell?.toString().orEmpty()
            // Treat free-form phone, device and message strings as text in spreadsheets.
            if (cell is String && (value.trimStart().firstOrNull() in listOf('=', '+', '-', '@') ||
                    value.startsWith('\t') || value.startsWith('\r') || value.startsWith('\n'))) value = "'$value"
            if (value.any { it == ',' || it == '"' || it == '\r' || it == '\n' })
                "\"" + value.replace("\"", "\"\"") + "\"" else value
        })
        writer.write("\r\n")
    }
    row(columns)
    for (event in events) {
        if (selected.none { it.kind == event.kind }) continue
        val base = mapOf("event_sequence" to event.sequence, "event_time_utc" to Instant.ofEpochMilli(event.occurredAt),
            "type" to event.kind.name, "device" to event.wearable?.deviceName, "device_id" to event.wearable?.deviceId)
        fun record(vararg fields: Pair<String, Any?>) {
            val values = base + fields
            row(columns.map(values::get))
        }
        when (event.kind) {
            Kind.WEARABLE -> {
                val wearable = requireNotNull(event.wearable)
                for (m in wearable.metrics) {
                    if (selected.none { it.includes(m.metric) }) continue
                    record("metric" to m.metric.name, "unit" to m.metric.unit, "first_receipt_utc" to Instant.ofEpochMilli(m.firstAt),
                        "last_receipt_utc" to Instant.ofEpochMilli(m.lastAt), "reading_count" to m.count,
                        "minimum" to m.minimum, "maximum" to m.maximum, "mean" to m.average, "latest" to m.latest)
                }
                if (ExportData.WEARABLE in selected) {
                    wearable.information.forEach { (key, value) -> record("info_key" to key, "info_value" to value) }
                    wearable.notes.forEach { record("note" to it) }
                }
            }
            Kind.PHONE_BATTERY -> record("battery_percent" to event.phoneBattery?.percent, "charging" to event.phoneBattery?.charging)
            Kind.LOCATION -> record("latitude" to event.latitude, "longitude" to event.longitude, "accuracy_m" to event.accuracy)
            Kind.SMS -> record("sender" to event.sender, "body" to event.body)
            Kind.UNLOCK, Kind.CHECK_IN -> record()
        }
    }
}
