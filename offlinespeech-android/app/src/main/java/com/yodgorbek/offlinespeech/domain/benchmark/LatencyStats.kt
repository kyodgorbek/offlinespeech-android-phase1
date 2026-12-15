package com.yodgorbek.offlinespeech.domain.benchmark

/** Summary of repeated latency measurements, in milliseconds. */
data class LatencyStats(
    val medianMs: Double,
    val p95Ms: Double,
)
