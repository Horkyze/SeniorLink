package family.seniorlink.export

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import family.seniorlink.core.Event
import family.seniorlink.core.WearableMetric
import family.seniorlink.core.WearableMetricSummary
import java.io.OutputStream
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.floor

internal data class HeartStats(val count: Long, val low: Double, val high: Double, val mean: Double)

internal fun heartStats(samples: List<WearableMetricSummary>): HeartStats {
    val count = samples.sumOf { it.count.toLong() }
    return HeartStats(count, samples.minOf { it.minimum }, samples.maxOf { it.maximum },
        samples.sumOf { it.average * it.count } / count)
}

private fun bpm(value: Double): String = String.format(Locale.US, "%.1f", value).removeSuffix(".0")
private val dateTime = DateTimeFormatter.ofPattern("dd MMM uuuu HH:mm", Locale.ENGLISH)
private val clockTime = DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH)
private val dayLabel = DateTimeFormatter.ofPattern("EEE, dd MMM uuuu", Locale.ENGLISH)
private val ink = 0xff203433.toInt()
private val muted = 0xff4b6260.toInt()
private val teal = 0xff126358.toInt()
private val grid = 0xffcbd9d6.toInt()
private const val DAYS_PER_PAGE = 3

internal fun writeHeartReport(events: List<Event>, phone: String, zone: ZoneId, output: OutputStream) {
    val devices = events.mapNotNull { event ->
        val wearable = event.wearable ?: return@mapNotNull null
        val heart = wearable.metrics.firstOrNull { it.metric == WearableMetric.HEART_RATE } ?: return@mapNotNull null
        Triple(wearable.deviceId, wearable.deviceName, heart)
    }.groupBy { it.first }
    require(devices.isNotEmpty()) { "No saved heart-rate readings" }
    val document = PdfDocument()
    try {
        var number = 0
        for ((index, entries) in devices.values.withIndex()) {
            val samples = entries.map { it.third }.sortedBy { it.lastAt }
            val total = heartStats(samples)
            val days = samples.groupBy { Instant.ofEpochMilli(it.lastAt).atZone(zone).toLocalDate() }.toSortedMap()
            val device = entries.last().second
            val start = Instant.ofEpochMilli(samples.minOf { it.firstAt }).atZone(zone)
            val end = Instant.ofEpochMilli(samples.maxOf { it.lastAt }).atZone(zone)
            for (chunk in days.entries.chunked(DAYS_PER_PAGE)) {
                val page = document.startPage(PdfDocument.PageInfo.Builder(595, 842, ++number).create())
                try {
                    val draw = ReportPage(page.canvas)
                    with(draw) {
                        label("SeniorLink   /   Wearable readings", 40, 37, 11, teal, true)
                        label("Heart-rate overview", 40, 77, 29, ink, true)
                        label("Sharing phone   $phone", 40, 103, 13)
                        val deviceLabel = if (devices.size == 1) "Wearable" else "Wearable ${index + 1} of ${devices.size}"
                        label("$deviceLabel   $device", 40, 123, 12)
                        label("${dateTime.format(start)}  to  ${dateTime.format(end)}   ·   ${zone.id}", 40, 145, 11, muted)
                        val columns = listOf("Mean" to "${bpm(total.mean)} bpm", "Minimum" to "${bpm(total.low)} bpm",
                            "Maximum" to "${bpm(total.high)} bpm", "Readings" to total.count.toString())
                        columns.forEachIndexed { column, (name, value) ->
                            val x = 40 + column * 132
                            label(name, x, 178, 11, muted)
                            label(value, x, 202, 19, ink, true)
                        }
                        label("${days.size} recorded ${if (days.size == 1) "day" else "days"}   ·   ${samples.size} saved intervals", 40, 226, 11)
                        label("Each dot shows an interval mean. Vertical marks show its minimum and maximum in bpm.", 40, 246, 10, muted)
                        chunk.forEachIndexed { row, (day, readings) -> chart(day, readings, total, zone, 279 + row * 143) }
                        label("Wearable pulse measurements. Means are weighted by reading count.", 40, 739, 11)
                        label("Intervals are placed at their last receipt on the sharing phone. Gaps have no recorded values.", 40, 758, 10, muted)
                        label("These summaries contain no ECG waveform or rhythm classification.", 40, 775, 10, muted)
                        line(40f, 796f, 555f, 796f, grid)
                        label("SeniorLink   /   Heart-rate overview", 40, 815, 10, muted)
                        label("Page $number", 494, 815, 10, muted)
                    }
                } finally {
                    document.finishPage(page)
                }
            }
        }
        document.writeTo(output)
    } finally {
        document.close()
    }
}

private class ReportPage(private val canvas: Canvas) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    fun label(value: String, x: Int, y: Int, size: Int, color: Int = ink, bold: Boolean = false) {
        paint.color = color
        paint.textSize = size.toFloat()
        paint.typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        val clean = value.replace(Regex("[\\p{Cntrl}]"), " ")
        val width = 555f - x
        val text = if (paint.measureText(clean) <= width) clean
            else clean.take(paint.breakText(clean, true, width - paint.measureText("…"), null)) + "…"
        canvas.drawText(text, x.toFloat(), y.toFloat(), paint)
    }

    fun line(x1: Float, y1: Float, x2: Float, y2: Float, color: Int, width: Float = 0.7f) {
        paint.color = color
        paint.strokeWidth = width
        canvas.drawLine(x1, y1, x2, y2, paint)
    }

    fun chart(date: LocalDate, readings: List<WearableMetricSummary>, total: HeartStats, zone: ZoneId, top: Int) {
        val daily = heartStats(readings)
        label(dayLabel.format(date), 40, top, 14, ink, true)
        label("${daily.count} readings   ·   Mean ${bpm(daily.mean)}   ·   Range ${bpm(daily.low)}–${bpm(daily.high)} bpm",
            40, top + 18, 11, muted)
        val start = date.atStartOfDay(zone).toInstant().toEpochMilli()
        val end = date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        fun x(at: Long) = 80f + 455f * ((at - start).toDouble() / (end - start)).toFloat()
        val low = floor(total.low / 10) * 10
        val high = maxOf(low + 10, ceil(total.high / 10) * 10)
        fun y(value: Double) = top + 94f - 58f * ((value - low) / (high - low)).toFloat()
        listOf(high, (low + high) / 2, low).forEach { value ->
            label(bpm(value), 40, y(value).toInt() + 3, 9, muted)
            line(80f, y(value), 535f, y(value), grid)
        }
        for (hour in listOf(0, 6, 12, 18, 24)) {
            val at = date.atStartOfDay().plusHours(hour.toLong()).atZone(zone).toInstant().toEpochMilli()
            label(String.format(Locale.US, "%02d:00", hour), x(at).toInt() - 11, top + 110, 9, muted)
        }
        // A summary retains extrema but no individual timestamp for either extreme.
        fun window(sample: WearableMetricSummary): String {
            val first = Instant.ofEpochMilli(sample.firstAt).atZone(zone)
            val last = Instant.ofEpochMilli(sample.lastAt).atZone(zone)
            val start = if (first.toLocalDate() == date) clockTime.format(first) else dateTime.format(first)
            return "$start–${clockTime.format(last)}"
        }
        label("First interval with minimum   ${window(readings.minBy { it.minimum })}      " +
            "with maximum   ${window(readings.maxBy { it.maximum })}", 40, top + 126, 9, muted)
        for (summary in readings) {
            val x = x(summary.lastAt)
            line(x, y(summary.minimum), x, y(summary.maximum), teal, 1.2f)
            paint.color = teal
            canvas.drawCircle(x, y(summary.average), 1.9f, paint)
        }
    }
}
