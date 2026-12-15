package com.yodgorbek.offlinespeech.domain.benchmark

import kotlin.math.ceil

/**
 * Computes median and 95th percentile (nearest-rank method) of latency samples.
 * Pure Kotlin, so it runs on the JVM with no device.
 */
object LatencyStatistics {

    private const val P95 = 0.95

    fun summarize(samplesMs: List<Double>): LatencyStats {
        require(samplesMs.isNotEmpty()) { "At least one latency sample is required" }
        require(samplesMs.all { it >= 0.0 && it.isFinite() }) { "Samples must be finite and non-negative" }

        val sorted = samplesMs.sorted()
        return LatencyStats(
            medianMs = median(sorted),
            p95Ms = nearestRank(sorted, P95),
        )
    }

    private fun median(sorted: List<Double>): Double {
        val mid = sorted.size / 2
        return if (sorted.size % 2 == 0) (sorted[mid - 1] + sorted[mid]) / 2.0 else sorted[mid]
    }

    private fun nearestRank(sorted: List<Double>, fraction: Double): Double {
        val rank = ceil(fraction * sorted.size).toInt().coerceIn(1, sorted.size)
        return sorted[rank - 1]
    }
}
