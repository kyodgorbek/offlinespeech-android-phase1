package com.yodgorbek.offlinespeech.domain.accelerator

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class AcceleratorSelectorTest {

    @Test
    fun requestedAvailable_isUsed() {
        assertEquals(Accelerator.NNAPI, AcceleratorSelector.select(Accelerator.NNAPI, setOf(Accelerator.CPU, Accelerator.NNAPI)))
    }

    @Test
    fun requestedUnavailable_fallsBackToCpu() {
        assertEquals(Accelerator.CPU, AcceleratorSelector.select(Accelerator.QNN, setOf(Accelerator.CPU)))
    }
}
