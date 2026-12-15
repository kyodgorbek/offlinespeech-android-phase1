package com.yodgorbek.offlinespeech.domain.accelerator

/**
 * Chooses a compute backend from those a device reports as usable.
 * Falls back to CPU whenever a requested accelerator is not in the available set.
 */
object AcceleratorSelector {

    fun select(requested: Accelerator, available: Set<Accelerator>): Accelerator =
        if (requested in available) requested else Accelerator.CPU
}
