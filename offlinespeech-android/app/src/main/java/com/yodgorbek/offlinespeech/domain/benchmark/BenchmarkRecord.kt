package com.yodgorbek.offlinespeech.domain.benchmark

/**
 * One measured benchmark run. Only real device measurements may be stored here.
 * [deviceModel] and [androidVersion] are the device metadata reported by the platform.
 */
data class BenchmarkRecord(
    val deviceModel: String,
    val androidVersion: String,
    val backend: String,
    val medianMs: Double,
    val p95Ms: Double,
    val sampleCount: Int,
)
