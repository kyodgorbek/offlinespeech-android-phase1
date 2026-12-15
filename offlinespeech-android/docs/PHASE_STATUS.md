# OfflineSpeech: phase status

Last updated: 2026-12-15

## Summary

Phase 0 is **not complete**. The code is written and has been statically reviewed. It has not been compiled, and its unit tests have not been run. Phase 1 has not started.

## Status

| Item | Status |
|---|---|
| Phase 0 implementation | Written |
| Static review | Completed |
| Gradle wrapper | Missing (`gradlew`, `gradlew.bat`, and `gradle/wrapper/gradle-wrapper.jar` are not generated; `gradle-wrapper.properties` points to Gradle 9.9.1) |
| Compilation | Not verified |
| Unit tests | Not executed |
| AGP/Kotlin compatibility | Unresolved (AGP 9.5.3 with Kotlin 2.4.21 is not verified; AGP 9.5's default Kotlin version is not documented) |
| Detekt compatibility | Unresolved (`dev.detekt` 2.0.0-alpha.4 and its extension names are not verified) |
| ktlint compatibility | Unresolved (plugin 14.0.1 and the `version.set` property for engine 1.8.0 are not verified) |
| Phase 1 | Not started |

## Known limitations

- SharedFlow effects are dropped when no screen is collecting. This is documented in `docs/DECISIONS.md`. It must be fixed before Phase 1 adds error messages.
- There are two screen reducers, not one, as documented in `docs/DECISIONS.md`.

## Build command

Run from the project root once the Gradle wrapper exists and the build hosts are reachable:

```
./gradlew assembleDebug testDebugUnitTest
```

Required hosts: `dl.google.com`, `maven.google.com`, `repo1.maven.org`, `repo.maven.apache.org`, `services.gradle.org`, `plugins.gradle.org`.

Phase 0 is complete only after this command succeeds.

## Generating the Gradle wrapper

Run once on a machine with network access:

```
gradle wrapper --gradle-version 9.9.1
```

## Phase 1 (partial, not verified)

Status: code written, **not compiled, not tested**.

Implemented in code:
- Plain text import: pasted text and .txt files opened with the system file picker.
- Text chunking for the speech engine (`TextChunker`, with unit tests).
- Android TextToSpeech behind a domain interface (`SpeechEngine` / `AndroidSpeechEngine`).
- Play, pause, stop, and speech rate (0.5x to 2x).
- Progress percentage as chunks complete.

Not implemented (needs your approval first, per the master spec):
- PDF import and text extraction. This needs a PDF library outside the current stack.
- Local persistence with Room and DataStore. This needs the KSP version and needs to be verified.
- Voice selection and reading progress saved between sessions.

Known behavior:
- Pause restarts the current chunk when resumed. Position inside a chunk is not kept.
- Effects are still delivered through SharedFlow, which drops messages when no screen is collecting.

Phase 1 is not complete. It needs the Phase 0 build to pass first.

## Phases 2-5 status (authored, not compiled, not tested unless stated)

Reported by the project owner (not verified by the assistant): Phase 0 and Phase 1 work on their machine.

Phase 2 (dictation, Whisper):
- Authored: `domain/transcription/Transcriber.kt` (interface, audio stays on device).
- Authored: `data/model/Sha256Verifier.kt` and its unit tests. Fails closed on an empty or malformed expected hash.
- Pending: whisper.cpp JNI engine, model download, real SHA-256 for the model file, dictation screen, audio recording.

Phase 3 (runtimes): pending. Needs approved LiteRT/ONNX dependencies and their current versions verified.

Phase 4 (accelerators):
- Authored: `domain/accelerator/Accelerator.kt`, `AcceleratorSelector.kt` and its unit tests. CPU is the only backend that is always available.
- Pending: GPU, NNAPI and QNN delegates. None are implemented. Device verification is required for each.

Phase 5 (benchmarks):
- Authored: `domain/benchmark/LatencyStats.kt`, `LatencyStatistics.kt` (median and nearest-rank p95) and their unit tests.
- Pending: benchmark runner, CSV export, device metadata. No benchmark numbers exist. Any figure must come from a measured device run.

Not done: CI workflow, secret scan of the repository, model download, all native code.

## Build and CI status (updated)

- Build environment in this sandbox: no Android SDK, Gradle distribution download blocked, installed Gradle 8.14.3 is too old for AGP 9.5. **No build or test has run in the sandbox.**
- Kotlin compiler not available in the sandbox, so Kotlin files were not compiled.
- Secret scan (pattern-based, `grep` for keys, tokens, passwords, keystores, `local.properties`): no matches. This does not prove the repository is clean.
- CI workflow authored: `.github/workflows/android-ci.yml` (build, unit tests, ktlint, detekt). **Unverified until a GitHub Actions run passes.** The version of `gradle/actions/setup-gradle` is unverified.
- Authored, not compiled: `domain/benchmark/BenchmarkRecord.kt`, `BenchmarkCsvFormatter.kt` (CSV with quoting) and `BenchmarkCsvFormatterTest.kt`.
- Phase 1 status: reported as working by the project owner. Not verified by the assistant.
- Pending: dictation screen, audio recording, persistence (Room/DataStore need approved KSP and versions), Phase 3 runtime interfaces, Whisper engine, model download, GPU/NNAPI/QNN delegates, benchmark runner, physical-device benchmarks.
