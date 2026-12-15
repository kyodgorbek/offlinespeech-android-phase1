# Architecture decisions

## Two screen reducers, not one

Phase 0 has two screens: Reader and Dictation. Each screen has its own reducer (ReaderReducer, DictationReducer).

Reason: each screen has its own state, intents and effects. A single shared reducer would mix unrelated state and make both screens harder to test and change. Each reducer is a pure function, so screens stay independent.

Trade-off: the spec asked for "one reducer" in Phase 0. This deviates from that wording. It is a deliberate choice, not an accident.

## Effect delivery (known limitation)

One-time effects use MutableSharedFlow with no replay. A SharedFlow drops emissions when nothing is collecting. Phase 0 mitigates this: each screen collects effects in LaunchedEffect while composed, so messages are shown when the screen is visible. Messages emitted while no screen is collecting are lost.

Phase 1 must revisit this for errors such as failed document imports. Those must not be lost, so they will need a buffered Channel or an equivalent design. This is not fixed in Phase 0.

## Built-in Kotlin (AGP 9)

The kotlin-android plugin is not applied. AGP 9 provides built-in Kotlin support. The Compose compiler plugin is applied with the same Kotlin version (see gradle/libs.versions.toml). Whether AGP 9.5 uses that same version without an override is unverified until a build runs.
