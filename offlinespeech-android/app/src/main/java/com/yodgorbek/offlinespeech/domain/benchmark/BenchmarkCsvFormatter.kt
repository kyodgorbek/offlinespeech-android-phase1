package com.yodgorbek.offlinespeech.domain.benchmark

/** Formats benchmark records as CSV text. Pure Kotlin, so it is testable on the JVM. */
object BenchmarkCsvFormatter {

    const val HEADER = "device_model,android_version,backend,median_ms,p95_ms,sample_count"

    fun format(records: List<BenchmarkRecord>): String =
        buildString {
            append(HEADER).append('\n')
            records.forEach { append(row(it)).append('\n') }
        }

    private fun row(record: BenchmarkRecord): String =
        listOf(
            escape(record.deviceModel),
            escape(record.androidVersion),
            escape(record.backend),
            record.medianMs.toString(),
            record.p95Ms.toString(),
            record.sampleCount.toString(),
        ).joinToString(",")

    /** Quotes a field when it contains a comma, quote or newline, doubling any inner quotes. */
    internal fun escape(field: String): String =
        if (field.any { it == ',' || it == '"' || it == '\n' || it == '\r' }) {
            "\"" + field.replace("\"", "\"\"") + "\""
        } else {
            field
        }
}
