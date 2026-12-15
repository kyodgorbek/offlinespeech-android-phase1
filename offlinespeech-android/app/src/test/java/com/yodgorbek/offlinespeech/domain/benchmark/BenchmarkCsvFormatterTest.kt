package com.yodgorbek.offlinespeech.domain.benchmark

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class BenchmarkCsvFormatterTest {

    @Test
    fun emptyInput_producesHeaderOnly() {
        assertEquals("${BenchmarkCsvFormatter.HEADER}\n", BenchmarkCsvFormatter.format(emptyList()))
    }

    @Test
    fun record_isWrittenAsRow() {
        val record = BenchmarkRecord(
            deviceModel = "Pixel Test",
            androidVersion = "16",
            backend = "CPU",
            medianMs = 12.5,
            p95Ms = 20.0,
            sampleCount = 10,
        )

        val csv = BenchmarkCsvFormatter.format(listOf(record))

        assertEquals("${BenchmarkCsvFormatter.HEADER}\nPixel Test,16,CPU,12.5,20.0,10\n", csv)
    }

    @Test
    fun fieldWithComma_isQuoted() {
        assertEquals("\"a,b\"", BenchmarkCsvFormatter.escape("a,b"))
    }

    @Test
    fun fieldWithQuote_isQuotedAndDoubled() {
        assertEquals("\"say \"\"hi\"\"\"", BenchmarkCsvFormatter.escape("say \"hi\""))
    }
}
