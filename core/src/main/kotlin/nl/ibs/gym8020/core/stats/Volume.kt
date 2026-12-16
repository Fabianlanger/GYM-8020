package nl.ibs.gym8020.core.stats

import java.time.LocalDate

/** Chronological, finished sessions only. Week keys are local Mondays. */
data class TrainingVolume(val date: LocalDate, val workout: String, val kg: Double) {
    val monday: LocalDate get() = date.minusDays(date.dayOfWeek.value - 1L)
}

data class VolumeBadge(val kg: Double, val previousBest: Double = kg) {
    val level = thresholds.count { kg >= it }
    val newLevel = level > thresholds.count { previousBest >= it }
    val remaining = thresholds.getOrNull(level)?.minus(kg)

    companion object {
        // docs/research/volume-ladder-v2.md, in drawable order
        val thresholds = listOf(
            100, 115, 140, 160, 180, 230, 270, 300, 400, 480,
            590, 650, 800, 1000, 1200, 1500, 2000, 2300, 2900, 3500,
            4200, 5400, 6000, 8000, 9000, 11100, 12500, 15000, 18000, 22000,
            30000, 41000, 50000, 65000, 78000, 86000, 100000, 130000, 175000, 204000,
            275000, 380000, 420000, 500000, 600000, 690000, 750000, 1000000, 1250000, 1600000,
            2100000, 2500000, 2800000, 3500000, 4500000, 5000000, 6800000, 8500000, 10100000,
        )
    }
}

data class VolumeSummary(val training: VolumeBadge, val week: VolumeBadge)

fun List<TrainingVolume>.weeklyKg() = groupBy { it.monday }.mapValues { (_, rows) -> rows.sumOf { it.kg } }

/** Pass only the history up to and including the selected session. */
fun List<TrainingVolume>.volumeSummary(): VolumeSummary {
    val current = last()
    val prior = dropLast(1)
    val weeks = prior.weeklyKg()
    val thisWeek = weeks[current.monday] ?: 0.0
    return VolumeSummary(
        VolumeBadge(current.kg, prior.maxOfOrNull { it.kg } ?: 0.0),
        VolumeBadge(thisWeek + current.kg, weeks.values.maxOrNull() ?: 0.0),
    )
}

/** Trailing 28 calendar days, including the current training. */
fun List<Point>.volumeTrend(): List<Point> {
    var start = 0
    var sum = 0.0
    return mapIndexed { i, point ->
        sum += point.value
        while (this[start].date < point.date.minusDays(27)) sum -= this[start++].value
        Point(point.date, sum / (i - start + 1))
    }
}
