package nl.ibs.gym8020.core.stats

import java.time.LocalDate
import kotlin.test.*

class VolumeTest {
    private val sunday = TrainingVolume(LocalDate.of(2026, 12, 13), "A", 100.0)
    private val monday = sunday.copy(date = sunday.date.plusDays(1), workout = "B")

    @Test fun thresholdsAndJumps() {
        assertEquals(59, VolumeBadge.thresholds.size)
        VolumeBadge.thresholds.forEachIndexed { index, kg ->
            assertEquals(index, VolumeBadge(kg - 0.01).level)
            assertEquals(index + 1, VolumeBadge(kg.toDouble()).level)
        }
        assertTrue(VolumeBadge.thresholds.zipWithNext().all { (a, b) -> b > a && b <= a * 1.4 })
        assertEquals(1.0, VolumeBadge(99.0).remaining)
        assertNull(VolumeBadge(10100000.0).remaining)
        assertTrue(VolumeBadge(160.0, 100.0).newLevel)
        assertFalse(VolumeBadge(159.0, 160.0).newLevel)
    }

    @Test fun weeklyAndSessionRecordsAreIndependent() {
        val history = listOf(sunday, monday)
        assertTrue(history.take(1).volumeSummary().training.newLevel)
        assertFalse(history.volumeSummary().week.newLevel)
        val summary = (history + monday).volumeSummary()
        assertEquals(200.0, summary.week.kg)
        assertTrue(summary.week.newLevel)
        assertFalse(summary.training.newLevel)
        assertFalse((history + monday + monday.copy(kg = 1.0)).volumeSummary().week.newLevel)
    }

    @Test fun averageUsesCalendarDays() {
        val points = listOf(0L, 27L, 28L).map { Point(sunday.date.plusDays(it), it.toDouble()) }
        assertEquals(listOf(0.0, 13.5, 27.5), points.volumeTrend().map { it.value })
    }
}
