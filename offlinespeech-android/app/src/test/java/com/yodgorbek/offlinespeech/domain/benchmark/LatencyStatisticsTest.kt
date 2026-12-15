package com.yodgorbek.offlinespeech.domain.benchmark

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

class LatencyStatisticsTest {

    @Test
    fun evenCount_usesAverageOfMiddleTwoForMedian() {
        val stats = LatencyStatistics.summarize(listOf(1.0, 2.0, 3.0, 4.0))

        assertEquals(2.5, stats.medianMs, 1e-9)
    }

    @Test
    fun oddCount_usesMiddleValueForMedian() {
        val stats = LatencyStatistics.summarize(listOf(9.0, 1.0, 5.0))

        assertEquals(5.0, stats.medianMs, 1e-9)
    }

    @Test
    fun p95_usesNearestRank() {
        // ceil(0.95 * 4) = 4, so the 4th sorted value.
        val stats = LatencyStatistics.summarize(listOf(1.0, 2.0, 3.0, 4.0))

        assertEquals(4.0, stats.p95Ms, 1e-9)
    }

    @Test
    fun singleSample_isItsOwnMedianAndP95() {
        val stats = LatencyStatistics.summarize(listOf(42.0))

        assertEquals(42.0, stats.medianMs, 1e-9)
        assertEquals(42.0, stats.p95Ms, 1e-9)
    }

    @Test
    fun emptyInput_isRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            LatencyStatistics.summarize(emptyList())
        }
    }

    @Test
    fun negativeOrNonFiniteSample_isRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            LatencyStatistics.summarize(listOf(1.0, -2.0))
        }
        assertThrows(IllegalArgumentException::class.java) {
            LatencyStatistics.summarize(listOf(Double.NaN))
        }
    }
}
