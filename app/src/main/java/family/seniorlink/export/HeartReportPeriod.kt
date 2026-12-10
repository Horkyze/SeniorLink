package family.seniorlink.export

import family.seniorlink.core.Event
import family.seniorlink.core.WearableMetric
import family.seniorlink.core.WearableMetricSummary
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

internal data class HeartReportPeriod(val zone: ZoneId, val from: LocalDate? = null, val through: LocalDate? = null) {
    init {
        require((from == null && through == null) || (from != null && through != null && from <= through))
    }

    val label: String get() = if (from == null) "All saved dates" else "$from to $through"

    fun includesHeart(event: Event): Boolean {
        val heart = event.wearable?.metrics?.firstOrNull { it.metric == WearableMetric.HEART_RATE } ?: return false
        val day = Instant.ofEpochMilli(heart.lastAt).atZone(zone).toLocalDate()
        return from == null || (day >= from && day <= requireNotNull(through))
    }
}

/** Give each represented day one vote per local clock hour, even on a clock-change day. */
internal fun averageDay(days: Collection<List<WearableMetricSummary>>, zone: ZoneId): Map<Int, Double> {
    val hourlyMeans = mutableMapOf<Int, MutableList<Double>>()
    for (day in days) {
        val hours = day.groupBy { Instant.ofEpochMilli(it.lastAt).atZone(zone).hour }
        for ((hour, readings) in hours) {
            hourlyMeans.getOrPut(hour) { mutableListOf() }.add(heartStats(readings).mean)
        }
    }
    return hourlyMeans.mapValues { (_, means) -> means.average() }
}
