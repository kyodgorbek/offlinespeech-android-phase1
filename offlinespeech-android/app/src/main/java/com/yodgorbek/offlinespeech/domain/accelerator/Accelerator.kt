package com.yodgorbek.offlinespeech.domain.accelerator

/** Compute backends the app may use. CPU is always available; the others are pending device verification. */
enum class Accelerator {
    CPU,
    GPU,
    NNAPI,
    QNN,
}
